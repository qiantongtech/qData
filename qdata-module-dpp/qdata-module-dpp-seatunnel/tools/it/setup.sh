#!/bin/bash
# 初始化各数据库的源表与目标表及本地文件样例；可重复执行（先删后建）。
set -u
source "$(dirname "$0")/env.sh"
ROWS="(1,'A001',10.50,'PAID'),(2,'A002',-3.00,'REFUND'),(3,'A003',0,'NEW'),(4,'A004',99.90,'PAID'),(5,'A005',NULL,'NEW')"
my() { docker exec -i st-it-mysql mysql -uroot -proot123 "$@" 2>&1 | grep -v Warning; }
my <<SQL
DROP DATABASE IF EXISTS shop; CREATE DATABASE shop; USE shop;
CREATE TABLE orders (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
INSERT INTO orders VALUES $ROWS;
CREATE TABLE orders_b (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
INSERT INTO orders_b VALUES (11,'B011',5.00,'PAID'),(12,'B012',7.00,'NEW');
CREATE TABLE t_clean (id BIGINT PRIMARY KEY, order_code VARCHAR(32), amount DECIMAL(10,2));
CREATE TABLE t_from57 (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16), status_copy VARCHAR(16));
CREATE TABLE t_union (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE t_sinkunion (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE t_mongo (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE t_kafka (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE t_doris (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE t_pipe1 (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE t_expr (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount_cent DECIMAL(12,0), level VARCHAR(16));
CREATE TABLE r_cdc (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE r_pgcdc (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE r_mongocdc (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE r_union (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
SQL
docker exec -i st-it-mysql57 mysql -uroot -proot123 2>&1 <<SQL | grep -v Warning
DROP DATABASE IF EXISTS legacy; CREATE DATABASE legacy; USE legacy;
CREATE TABLE orders (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
INSERT INTO orders VALUES $ROWS;
SQL
docker exec -i st-it-pg bash -c "PGPASSWORD=pg123 psql -q -U postgres -d shop" <<SQL
SELECT pg_drop_replication_slot(slot_name) FROM pg_replication_slots WHERE NOT active;
DROP SCHEMA IF EXISTS app CASCADE; CREATE SCHEMA app;
CREATE TABLE app.orders (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
ALTER TABLE app.orders REPLICA IDENTITY FULL;
INSERT INTO app.orders VALUES (21,'P021',1.00,'PAID'),(22,'P022',2.00,'NEW');
CREATE TABLE app.t_branch (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE app.t_calc (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE app.t_from_dm (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE app.t_file (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE app.t_pipe2 (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE app.r_kafka (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
CREATE TABLE app.r_nodelete (id BIGINT PRIMARY KEY, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16));
SQL
ora() { docker exec -i st-it-oracle bash -c "export ORACLE_HOME=/u01/app/oracle/product/11.2.0/xe; \$ORACLE_HOME/bin/sqlplus -s system/oracle@localhost:1521/XE"; }
ora <<SQL
BEGIN FOR t IN (SELECT table_name FROM user_tables WHERE table_name IN ('ORDERS','T_FROM_MYSQL')) LOOP EXECUTE IMMEDIATE 'DROP TABLE '||t.table_name; END LOOP; END;
/
CREATE TABLE ORDERS (ID NUMBER(19) PRIMARY KEY, ORDER_NO VARCHAR2(32), AMOUNT NUMBER(10,2), STATUS VARCHAR2(16));
INSERT INTO ORDERS VALUES (31,'O031',3.10,'PAID');
INSERT INTO ORDERS VALUES (32,'O032',-1.20,'REFUND');
CREATE TABLE T_FROM_MYSQL (ID NUMBER(19) PRIMARY KEY, ORDER_NO VARCHAR2(32), AMOUNT NUMBER(10,2), STATUS VARCHAR2(16));
COMMIT;
SQL
docker exec -i st-it-dm8 bash -c "cd /home/dmdba/dmdbms/bin && ./disql -S SYSDBA/SYSDBA@localhost:5236" <<SQL
DROP TABLE IF EXISTS SYSDBA.ORDERS;
DROP TABLE IF EXISTS SYSDBA.T_FROM_ORA;
CREATE TABLE SYSDBA.ORDERS (ID BIGINT PRIMARY KEY, ORDER_NO VARCHAR(32), AMOUNT DECIMAL(10,2), STATUS VARCHAR(16));
INSERT INTO SYSDBA.ORDERS VALUES (41,'D041',4.10,'PAID'),(42,'D042',4.20,'NEW');
CREATE TABLE SYSDBA.T_FROM_ORA (ID BIGINT PRIMARY KEY, ORDER_NO VARCHAR(32), AMOUNT DECIMAL(10,2), STATUS VARCHAR(16));
COMMIT;
SQL
dor() { docker exec -i st-it-mysql mysql -h st-it-doris-fe -P9030 -uroot "$@" 2>&1 | grep -v Warning; }
dor <<SQL
DROP DATABASE IF EXISTS dw; CREATE DATABASE dw;
CREATE TABLE dw.orders_doris (id BIGINT, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16)) UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 1 PROPERTIES ("replication_num"="1");
CREATE TABLE dw.r_doris (id BIGINT, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16)) UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 1 PROPERTIES ("replication_num"="1");
INSERT INTO dw.orders_doris VALUES (51,'R051',5.10,'PAID'),(52,'R052',5.20,'NEW');
SQL
docker exec -i st-it-mysql mysql -h st-it-starrocks -P9030 -uroot 2>&1 <<SQL | grep -v Warning
DROP DATABASE IF EXISTS dw; CREATE DATABASE dw;
CREATE TABLE dw.orders_sr (id BIGINT, order_no VARCHAR(32), amount DECIMAL(10,2), status VARCHAR(16)) PRIMARY KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 1 PROPERTIES ("replication_num"="1");
SQL
docker exec st-it-mongo mongosh --quiet shop --eval 'db.orders.drop(); db.t_from_mysql.drop(); db.orders.insertMany([{_id:"61",id:NumberLong(61),order_no:"M061",amount:6.10,status:"PAID"},{_id:"62",id:NumberLong(62),order_no:"M062",amount:6.20,status:"NEW"}]).insertedIds.length'
docker exec st-it-redis redis-cli FLUSHALL
for t in orders_json t_kafka_out r_kafka_in; do docker exec st-it-kafka kafka-topics.sh --bootstrap-server localhost:9092 --delete --topic $t >/dev/null 2>&1; done; true
rm -rf "$IT_WORK/files"; mkdir -p "$IT_WORK/files/in_json" "$IT_WORK/files/out_csv"
printf '{"id":71,"order_no":"F071","amount":7.10,"status":"PAID"}\n{"id":72,"order_no":"F072","amount":7.20,"status":"NEW"}\n' > "$IT_WORK/files/in_json/orders.json"
echo SETUP_DONE
