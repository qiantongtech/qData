**DAG 多数据库集成测试**

在 Docker 中启动多种数据库，把前端格式的 DAG 请求经严格解析、`datasourceId` 数据源解析和编译生成 SeaTunnel conf，用指定的 3.0.0 发行包先跑 `--check`，再实际运行并核对目标端数据。

**依赖**

- Docker（约 16 GB 内存可用），本地已有或可拉取 `start_env.sh` 中的镜像；Oracle XE 只有 amd64 镜像，以模拟方式运行
- JDK 8、Maven（默认离线 `-o`，可用 `MVN_ARGS` 覆盖）、Python 3
- 本地 Maven 仓库中有 PostgreSQL、Oracle ojdbc8、达梦 DmJdbcDriver18 驱动，版本见 `env.sh`

**用法**

在仓库任意目录执行，`SEATUNNEL_HOME` 指向 SeaTunnel 3.0.0 发行包：

```bash
export SEATUNNEL_HOME=/path/to/apache-seatunnel-3.0.0
qdata-module-dpp/qdata-module-dpp-seatunnel/tools/it/start_env.sh
```

等待 1～3 分钟数据库就绪后运行全量回归（会先重置全部测试数据）：

```bash
qdata-module-dpp/qdata-module-dpp-seatunnel/tools/it/run_all.sh
```

只重跑部分场景时传入逗号分隔的场景名，此时不重置数据；实时场景依赖初始数据，单独重跑前先执行 `setup.sh`：

```bash
qdata-module-dpp/qdata-module-dpp-seatunnel/tools/it/run_all.sh o08_analytic_fanout,o09_kafka_to_mysql
```

结束后删除容器与网络：

```bash
qdata-module-dpp/qdata-module-dpp-seatunnel/tools/it/stop_env.sh
```

**文件**

| 文件 | 作用 |
|---|---|
| `env.sh` | 公共配置：发行包、工作目录、镜像仓库、驱动路径 |
| `start_env.sh` / `stop_env.sh` | 启动、删除容器与 `st-net` 网络；准备运行目录 |
| `setup.sh` | 初始化各库的源表、目标表和本地文件样例，可重复执行 |
| `scenarios.py` | 20 个场景：前端请求、实时场景的增删改步骤和数据核对项 |
| `ItGen.java` | 读取请求 JSON，经 `SeaTunnelDagJson` 和 DAG 配置服务 生成 conf；数据源 id 对应各容器 |
| `harness.py` | 在运行容器中执行作业：离线等待结束，实时启动后执行 DML、轮询目标端，最后停止作业 |
| `run_all.sh` | 构建类路径、编译 ItGen、生成 conf、全部 `--check`、运行场景 |

场景名以 `o` 开头为离线（BATCH），以 `r` 开头为实时（STREAMING）。新增场景时在 `scenarios.py` 追加一项，需要新数据源时在 `ItGen.java` 的 `api()` 中登记 id。

**工作目录与环境说明**

- 工作目录默认 `qdata-module-dpp-seatunnel/target/it`，可用 `IT_WORK` 覆盖：其中有请求、conf、`--check` 与运行日志、`results.json`（逐项期望与实际值）。`mvn clean` 会删除默认工作目录，测试期间不要清理，否则运行容器的挂载失效。
- 发行包以只读方式挂载到运行容器；运行目录 `seatunnel-home` 只复制 `bin`、`config`，在 `jvm_client_options` 追加 Oracle 11g 所需的 `-Doracle.jdbc.timezoneAsRegion=false`，`lib` 中放入上述驱动。
- SeaTunnel 在 `st-net` 网络内运行，Doris、StarRocks 的 Stream Load 重定向地址才可访问；StarRocks 一体镜像的 BE 注册为 127.0.0.1，因此数据源 7 的 `nodeUrls` 直接使用 BE 端口 8040。
- MySQL 8 容器使用 `mysql_native_password`：平台生成的 URL 不含 `allowPublicKeyRetrieval=true`，默认认证方式会连接失败。

场景覆盖范围及测试中确认的配置要求见 [后端接口说明](../../docs/dag-backend-api.md)。
