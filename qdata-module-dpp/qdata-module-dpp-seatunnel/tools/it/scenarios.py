"""集成测试场景：请求为前端 DAG 格式，o_ 开头离线（BATCH），r_ 开头实时（STREAMING）。

数据源 id：1 MySQL8(shop) 2 PG(shop) 3 MySQL5.7(legacy) 4 Oracle XE 5 DM8 6 Doris 7 StarRocks
8 Kafka 9 MongoDB 10 Redis。检查项为 (库, 查询, 期望) 或 (库, 查询, 判定函数)。
"""
import os

# 本地文件样例目录；运行容器按相同路径挂载工作目录。
FILES = os.path.join(os.environ["IT_WORK"], "files")

COLS = ["id", "order_no", "amount", "status"]
SCHEMA = {"fields": {"id": "bigint", "order_no": "string", "amount": "decimal(10,2)", "status": "string"}}


def node(nid, ntype, plugin, ds=None, db=None, table=None, fields=None, config=None, output=None):
    n = {"id": nid, "type": ntype, "connectorType": plugin}
    if ds is not None:
        n["datasourceId"] = ds
    if db is not None:
        n["dataSourceOption"] = {"databases": [db], "tables": [table]}
    if fields is not None:
        n["selectTableFields"] = {"all": False, "tableFields": fields}
    if config is not None:
        n["config"] = config
    if output is not None:
        n["outputName"] = output
    return n


def dag(nodes, edges, env=None, placeholders=None):
    req = {"schemaVersion": 1, "env": env or {"parallelism": 1}, "nodes": nodes,
           "edges": [{"id": "e%d" % i, "sourceNodeId": a, "targetNodeId": b} for i, (a, b) in enumerate(edges)]}
    if placeholders:
        req["placeholderValues"] = placeholders
    return req


def ids_amount(sql_table):
    return "select group_concat(concat(id,':',ifnull(amount,'null')) order by id) from " + sql_table


def pg_ids_amount(table):
    return "select string_agg(id||':'||coalesce(amount::text,'null'), ',' order by id) from " + table


SCENARIOS = []

# 离线 1：MySQL 选字段 → FieldMapper 改名 → Sql（FROM 真实表名）→ MySQL；源头分支写入 PG 带 schema 的表，并输出到 Console。
SCENARIOS.append({
    "name": "o01_mysql_mapper_sql_branch",
    "desc": "MySQL→FieldMapper→Sql→MySQL，分支→PG(app schema)+Console",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 1, "shop", "orders"),
        node("mapper", "TRANSFORM", "FieldMapper", config={"field_mapper": {"id": "id", "order_no": "order_code", "amount": "amount"}}),
        node("clean", "TRANSFORM", "Sql", config={"query": "SELECT id, order_code, amount FROM orders WHERE amount > 0"}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_clean"),
        node("to_pg", "SINK", "Jdbc", 2, "shop", "app.t_branch"),
        node("console", "SINK", "Console"),
    ], [("src", "mapper"), ("mapper", "clean"), ("clean", "to_mysql"), ("src", "to_pg"), ("clean", "console")]),
    "checks": [
        ("mysql", "select group_concat(concat(id,':',order_code) order by id) from shop.t_clean", "1:A001,4:A004"),
        ("pg", pg_ids_amount("app.t_branch"), "1:10.50,2:-3.00,3:0.00,4:99.90,5:null"),
    ],
})

# 离线 2：MySQL → Oracle（schema.table 目标表）
SCENARIOS.append({
    "name": "o02_mysql_to_oracle",
    "desc": "MySQL→Oracle(SYSTEM.T_FROM_MYSQL)",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 1, "shop", "orders"),
        node("to_ora", "SINK", "Jdbc", 4, "XE", "SYSTEM.T_FROM_MYSQL", config={"field_ide": "UPPERCASE"}),
    ], [("src", "to_ora")]),
    "checks": [("oracle", "select listagg(id||':'||nvl(to_char(amount,'FM990.00'),'null'), ',') within group (order by id) from T_FROM_MYSQL",
                "1:10.50,2:-3.00,3:0.00,4:99.90,5:null")],
})

# 离线 3：Oracle → DM8
SCENARIOS.append({
    "name": "o03_oracle_to_dm",
    "desc": "Oracle→DM8(SYSDBA.T_FROM_ORA)",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 4, "XE", "SYSTEM.ORDERS"),
        node("to_dm", "SINK", "Jdbc", 5, "SYSDBA", "SYSDBA.T_FROM_ORA"),
    ], [("src", "to_dm")]),
    "checks": [("dm", "select listagg(id||':'||amount, ',') within group (order by id) from SYSDBA.T_FROM_ORA", "31:3.10,32:-1.20")],
})

# 离线 4：DM8 → PG
SCENARIOS.append({
    "name": "o04_dm_to_pg",
    "desc": "DM8→PG(app.t_from_dm)",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 5, "SYSDBA", "SYSDBA.ORDERS"),
        node("to_pg", "SINK", "Jdbc", 2, "shop", "app.t_from_dm", config={"field_ide": "LOWERCASE"}),
    ], [("src", "to_pg")]),
    "checks": [("pg", pg_ids_amount("app.t_from_dm"), "41:4.10,42:4.20")],
})

# 离线 5：MySQL5.7 → Replace → Copy → MySQL8（多个转换串联）
SCENARIOS.append({
    "name": "o05_mysql57_replace_copy",
    "desc": "MySQL5.7→Replace→Copy→MySQL8",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 3, "legacy", "orders"),
        node("replace", "TRANSFORM", "Replace", config={"replace_fields": ["order_no"], "pattern": "A", "replacement": "X", "is_regex": False}),
        node("copy", "TRANSFORM", "Copy", config={"fields": {"status_copy": "status"}}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_from57"),
    ], [("src", "replace"), ("replace", "copy"), ("copy", "to_mysql")]),
    "checks": [("mysql", "select group_concat(concat(id,':',order_no,':',status_copy) order by id) from shop.t_from57",
                "1:X001:PAID,2:X002:REFUND,3:X003:NEW,4:X004:PAID,5:X005:NEW")],
})

# 离线 6：跨库汇聚 MySQL + PG → Sql（多输入）→ MySQL
SCENARIOS.append({
    "name": "o06_fanin_mysql_pg_union",
    "desc": "MySQL+PG 两个来源汇聚→Sql→MySQL",
    "request": dag([
        node("my", "SOURCE", "Jdbc", 1, "shop", "orders", fields=COLS),
        node("pg", "SOURCE", "Jdbc", 2, "shop", "app.orders", fields=COLS),
        node("merge", "TRANSFORM", "Sql", config={"query": "SELECT id, order_no, amount, status FROM orders WHERE amount IS NOT NULL"}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_union"),
    ], [("my", "merge"), ("pg", "merge"), ("merge", "to_mysql")]),
    "checks": [("mysql", ids_amount("shop.t_union"), "1:10.50,2:-3.00,3:0.00,4:99.90,21:1.00,22:2.00")],
})

# 离线 7：两条分支汇聚到同一个 Jdbc Sink（Sink 多输入）
SCENARIOS.append({
    "name": "o07_fanin_sink_union",
    "desc": "MySQL→两条 Sql 分支→同一个 Sink",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 1, "shop", "orders"),
        node("pos", "TRANSFORM", "Sql", config={"query": "SELECT * FROM orders WHERE amount > 0"}),
        node("neg", "TRANSFORM", "Sql", config={"query": "SELECT * FROM orders WHERE amount <= 0"}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_sinkunion"),
    ], [("src", "pos"), ("src", "neg"), ("pos", "to_mysql"), ("neg", "to_mysql")]),
    "checks": [("mysql", ids_amount("shop.t_sinkunion"), "1:10.50,2:-3.00,3:0.00,4:99.90")],
})

# 离线 8：截图场景 MySQL → Sql → Doris + StarRocks + Kafka
SCENARIOS.append({
    "name": "o08_analytic_fanout",
    "desc": "MySQL→Sql→Doris+StarRocks+Kafka",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 1, "shop", "orders"),
        node("clean", "TRANSFORM", "Sql", config={"query": "SELECT id, order_no, amount, status FROM orders WHERE amount IS NOT NULL"}),
        node("doris", "SINK", "Doris", 6, config={"database": "dw", "table": "orders_doris", "sink.label-prefix": "it_o08",
                                                   "sink.enable-2pc": False, "doris.config": {"format": "json", "read_json_by_line": "true"}}),
        node("starrocks", "SINK", "StarRocks", 7, config={"database": "dw", "table": "orders_sr"}),
        node("kafka", "SINK", "Kafka", 8, config={"topic": "t_kafka_out", "format": "json"}),
    ], [("src", "clean"), ("clean", "doris"), ("clean", "starrocks"), ("clean", "kafka")]),
    "checks": [
        ("doris", "select group_concat(cast(id as string) order by id) from dw.orders_doris", "1,2,3,4,51,52"),
        ("starrocks", "select group_concat(cast(id as string) order by id) from dw.orders_sr", "1,2,3,4"),
        ("kafka_count", "t_kafka_out", "4"),
    ],
})

# 离线 9：Kafka（有界读取）→ MySQL，读取离线 8 写入的消息
SCENARIOS.append({
    "name": "o09_kafka_to_mysql",
    "desc": "Kafka(BATCH)→MySQL",
    "request": dag([
        node("src", "SOURCE", "Kafka", 8, config={"topic": "t_kafka_out", "format": "json", "start_mode": "earliest", "schema": SCHEMA}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_kafka", config={"primary_keys": ["id"], "enable_upsert": True}),
    ], [("src", "to_mysql")]),
    "checks": [("mysql", ids_amount("shop.t_kafka"), "1:10.50,2:-3.00,3:0.00,4:99.90")],
})

# 离线 10：一个作业两条独立管道：MongoDB → MySQL，MySQL → MongoDB
SCENARIOS.append({
    "name": "o10_mongo_both_ways",
    "desc": "MongoDB→MySQL 与 MySQL→MongoDB 两条独立管道",
    "request": dag([
        node("mongo_src", "SOURCE", "MongoDB", 9, config={"database": "shop", "collection": "orders", "schema": {"fields": {"id": "bigint", "order_no": "string", "amount": "double", "status": "string"}}}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_mongo"),
        node("my_src", "SOURCE", "Jdbc", 1, "shop", "orders"),
        node("to_mongo", "SINK", "MongoDB", 9, config={"database": "shop", "collection": "t_from_mysql"}),
    ], [("mongo_src", "to_mysql"), ("my_src", "to_mongo")]),
    "checks": [
        ("mysql", ids_amount("shop.t_mongo"), "61:6.10,62:6.20"),
        ("mongo", "db.t_from_mysql.countDocuments()", "5"),
    ],
})

# 离线 11：MySQL → Redis + 本地 CSV 文件
SCENARIOS.append({
    "name": "o11_redis_and_file",
    "desc": "MySQL→Redis+LocalFile(csv)",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 1, "shop", "orders"),
        node("redis", "SINK", "Redis", 10, config={"key": "order_no", "data_type": "key"}),
        node("file", "SINK", "LocalFile", config={"path": FILES + "/out_csv", "file_format_type": "csv"}),
    ], [("src", "redis"), ("src", "file")]),
    "checks": [
        ("redis", "EXISTS A001 A002 A003 A004 A005", "5"),
        ("file_lines", FILES + "/out_csv", "5"),
    ],
})

# 离线 12：本地 JSON 文件 → PG
SCENARIOS.append({
    "name": "o12_file_to_pg",
    "desc": "LocalFile(json)→PG",
    "request": dag([
        node("src", "SOURCE", "LocalFile", config={"path": FILES + "/in_json", "file_format_type": "json", "schema": SCHEMA}),
        node("to_pg", "SINK", "Jdbc", 2, "shop", "app.t_file"),
    ], [("src", "to_pg")]),
    "checks": [("pg", pg_ids_amount("app.t_file"), "71:7.10,72:7.20")],
})

# 离线 13：Doris 来源 → MySQL（读取离线 8 写入后的 Doris 表）
SCENARIOS.append({
    "name": "o13_doris_to_mysql",
    "desc": "Doris→MySQL",
    "request": dag([
        node("src", "SOURCE", "Doris", 6, config={"database": "dw", "table": "orders_doris"}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_doris"),
    ], [("src", "to_mysql")]),
    "checks": [("mysql", "select group_concat(id order by id) from shop.t_doris", "1,2,3,4,51,52")],
})

# 离线 14：Sql 表达式（CASE、计算）→ MySQL；Calcite（FROM 第一上游别名）→ PG
SCENARIOS.append({
    "name": "o14_sql_expr_and_calcite",
    "desc": "Sql 表达式→MySQL，Calcite→PG",
    "request": dag([
        node("src", "SOURCE", "Jdbc", 1, "shop", "orders", output="t_src"),
        node("expr", "TRANSFORM", "Sql", config={"query": "SELECT id, order_no, CAST(amount * 100 AS DECIMAL(12,0)) AS amount_cent, "
                                                          "CASE WHEN amount > 50 THEN 'HIGH' WHEN amount > 0 THEN 'LOW' ELSE 'NONE' END AS level FROM orders"}),
        node("calc", "TRANSFORM", "Calcite", config={"sql": "SELECT id, order_no, amount, status FROM t_src WHERE amount < 0"}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_expr"),
        node("to_pg", "SINK", "Jdbc", 2, "shop", "app.t_calc"),
    ], [("src", "expr"), ("src", "calc"), ("expr", "to_mysql"), ("calc", "to_pg")]),
    "checks": [
        ("mysql", "select group_concat(concat(id,':',ifnull(amount_cent,'null'),':',level) order by id) from shop.t_expr",
         "1:1050:LOW,2:-300:NONE,3:0:NONE,4:9990:HIGH,5:null:NONE"),
        ("pg", pg_ids_amount("app.t_calc"), "2:-3.00"),
    ],
})

# 离线 15：平台占位符 + 一个作业两条独立管道（MySQL→MySQL、PG→PG）
SCENARIOS.append({
    "name": "o15_placeholder_pipelines",
    "desc": "占位符 ${min_amount} + 两条独立管道",
    "request": dag([
        node("my", "SOURCE", "Jdbc", 1, "shop", "orders"),
        node("filter", "TRANSFORM", "Sql", config={"query": "SELECT * FROM orders WHERE amount > ${min_amount}"}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "t_pipe1"),
        node("pg", "SOURCE", "Jdbc", 2, "shop", "app.orders"),
        node("to_pg", "SINK", "Jdbc", 2, "shop", "app.t_pipe2"),
    ], [("my", "filter"), ("filter", "to_mysql"), ("pg", "to_pg")], placeholders={"min_amount": "1"}),
    "checks": [
        ("mysql", ids_amount("shop.t_pipe1"), "1:10.50,4:99.90"),
        ("pg", pg_ids_amount("app.t_pipe2"), "21:1.00,22:2.00"),
    ],
})

# 实时 1：MySQL-CDC → Sql → MySQL + Doris + Kafka（增删改）
SCENARIOS.append({
    "name": "r01_mysql_cdc_fanout",
    "desc": "MySQL-CDC→Sql→MySQL+Doris+Kafka，增删改",
    "request": dag([
        node("cdc", "SOURCE", "MySQL-CDC", 1, "shop", "orders", config={"server-id": "6101-6104"}),
        node("pos", "TRANSFORM", "Sql", config={"query": "SELECT id, order_no, amount, status FROM orders WHERE amount > 0"}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "r_cdc"),
        node("doris", "SINK", "Doris", 6, config={"database": "dw", "table": "r_doris", "sink.label-prefix": "it_r01",
                                                   "sink.enable-delete": True, "doris.config": {"format": "json", "read_json_by_line": "true"}}),
        node("kafka", "SINK", "Kafka", 8, config={"topic": "r_kafka_in", "format": "json"}),
    ], [("cdc", "pos"), ("pos", "to_mysql"), ("pos", "doris"), ("pos", "kafka")],
        env={"parallelism": 1, "checkpoint.interval": 5000}),
    "ready": [("mysql", "select count(*) from shop.r_cdc", "2")],
    "dml": [("mysql", "insert into shop.orders values (6,'A006',60.00,'PAID'),(7,'A007',-1.00,'NEW'); "
                      "update shop.orders set amount=55.00 where id=1; delete from shop.orders where id=4;")],
    "checks": [
        ("mysql", ids_amount("shop.r_cdc"), "1:55.00,6:60.00"),
        ("doris", "select group_concat(concat(cast(id as string),':',cast(amount as string)) order by id) from dw.r_doris", "1:55.00,6:60.00"),
    ],
})

# 实时 2：Kafka（持续消费）→ Sql → PG，读取实时 1 的消息后再追加一条
SCENARIOS.append({
    "name": "r02_kafka_stream_to_pg",
    "desc": "Kafka(STREAMING)→Sql→PG，追加消息",
    "request": dag([
        node("src", "SOURCE", "Kafka", 8, config={"topic": "r_kafka_in", "format": "json", "start_mode": "earliest", "schema": SCHEMA}),
        node("upper", "TRANSFORM", "Sql", config={"query": "SELECT id, UPPER(order_no) AS order_no, amount, status FROM r_kafka_in"}),
        node("to_pg", "SINK", "Jdbc", 2, "shop", "app.r_kafka", config={"primary_keys": ["id"], "enable_upsert": True}),
    ], [("src", "upper"), ("upper", "to_pg")], env={"parallelism": 1, "checkpoint.interval": 5000}),
    "ready": [("pg", "select count(*) from app.r_kafka where id = 6", "1")],
    "dml": [("kafka_produce", "r_kafka_in", '{"id":99,"order_no":"k099","amount":9.90,"status":"NEW"}')],
    "checks": [("pg", "select order_no||':'||amount from app.r_kafka where id = 99", "K099:9.90")],
})

# 实时 3：Postgres-CDC → MySQL（增删改）
SCENARIOS.append({
    "name": "r03_pg_cdc_to_mysql",
    "desc": "Postgres-CDC→MySQL，增删改",
    "request": dag([
        node("cdc", "SOURCE", "Postgres-CDC", 2, "shop", "app.orders", config={"slot.name": "st_r03"}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "r_pgcdc"),
    ], [("cdc", "to_mysql")], env={"parallelism": 1, "checkpoint.interval": 5000}),
    "ready": [("mysql", "select count(*) from shop.r_pgcdc", "2")],
    "dml": [("pg", "insert into app.orders values (23,'P023',3.00,'NEW'); update app.orders set amount=21.50 where id=21; delete from app.orders where id=22;")],
    "checks": [("mysql", ids_amount("shop.r_pgcdc"), "21:21.50,23:3.00")],
})

# 实时 4：MongoDB-CDC → Filter（去掉 _id）→ MySQL（增删改）
SCENARIOS.append({
    "name": "r04_mongo_cdc_to_mysql",
    "desc": "MongoDB-CDC→FieldMapper(_id→id)→MySQL，增删改",
    "request": dag([
        node("cdc", "SOURCE", "MongoDB-CDC", 9, "shop", "orders",
             config={"schema": {"fields": {"_id": "string", "id": "bigint", "order_no": "string", "amount": "double", "status": "string"}}}),
        node("cols", "TRANSFORM", "FieldMapper", config={"field_mapper": {"_id": "id", "order_no": "order_no", "amount": "amount", "status": "status"}}),
        node("to_mysql", "SINK", "Jdbc", 1, "shop", "r_mongocdc", config={"primary_keys": ["id"], "enable_upsert": True}),
    ], [("cdc", "cols"), ("cols", "to_mysql")], env={"parallelism": 1, "checkpoint.interval": 5000}),
    "ready": [("mysql", "select count(*) from shop.r_mongocdc", "2")],
    "dml": [("mongo", 'db.orders.insertOne({_id:"63",id:NumberLong("63"),order_no:"M063",amount:6.30,status:"NEW"}); '
                      'db.orders.updateOne({_id:"61"},{$set:{amount:61.50}}); db.orders.deleteOne({_id:"62"})')],
    "checks": [("mysql", ids_amount("shop.r_mongocdc"), "61:61.50,63:6.30")],
})

# 实时 5：MySQL-CDC + Postgres-CDC 汇聚 → FilterRowKind（丢弃删除）→ PG
SCENARIOS.append({
    "name": "r05_cdc_union_no_delete",
    "desc": "MySQL-CDC+PG-CDC 汇聚→FilterRowKind→PG，删除不下发",
    "request": dag([
        node("my", "SOURCE", "MySQL-CDC", 1, "shop", "orders_b", config={"server-id": "6201-6204"}),
        node("pg", "SOURCE", "Postgres-CDC", 2, "shop", "app.orders", config={"slot.name": "st_r05"}),
        node("nodel", "TRANSFORM", "FilterRowKind", config={"exclude_kinds": ["DELETE"]}),
        node("to_pg", "SINK", "Jdbc", 2, "shop", "app.r_nodelete"),
    ], [("my", "nodel"), ("pg", "nodel"), ("nodel", "to_pg")], env={"parallelism": 1, "checkpoint.interval": 5000}),
    "ready": [("pg", "select count(*) from app.r_nodelete", "4")],
    "dml": [("mysql", "insert into shop.orders_b values (13,'B013',13.00,'NEW'); delete from shop.orders_b where id=11;")],
    "checks": [("pg", "select string_agg(id::text, ',' order by id) from app.r_nodelete", "11,12,13,21,23")],
})
