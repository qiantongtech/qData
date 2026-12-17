# SeaTunnel 3.0.0 conf 统一生成

## 文档导航

| 读者 | 文档 | 内容 |
|---|---|---|
| 前端 | [docs/frontend-request.md](docs/frontend-request.md) + [docs/frontend-examples/](docs/frontend-examples/) | 四个接口传什么、字段规则、四份可直接使用的示例 |
| 后端 | [docs/backend-guide.md](docs/backend-guide.md) | 调用链、目录职责、二开场景、版本升级、报错排查、已知官方问题 |
| 全员 / 测试 | [docs/seatunnel-3.0.0-coverage.md](docs/seatunnel-3.0.0-coverage.md) | 197 个官方插件的运行模式、多表能力、参数与文档差异（自动生成） |

离线数据集成、实时数据集成和整库同步（BATCH / STREAMING）共用一个生成核心，输出 Apache SeaTunnel **3.0.0** 配置文件。
本模块只接收表单并返回 conf 文本，不查询数据库、不提交作业、不调用调度系统，也不依赖 biz 模块。

> 版本区分：qData 项目版本（`qdata.version`）恰好也是 3.0.0，与 SeaTunnel 版本无关；SeaTunnel 版本由本模块 `seatunnel.version` 单独管理。

## 架构

```text
离线表单 / 实时表单 / 整库同步表单（SeaTunnelConfForm，无 DAG）
  → SeaTunnelFormAdapter：ExecutionModeResolver 归一化运行模式；按 输入 → 转换（列表顺序）→ 输出 建立任务和引用
  → ConfGenerateRequest（统一请求）
  → SeaTunnelConfGenerator（统一生成器）
      ├─ PluginCatalog：内置 3.0.0 官方插件目录（规则 + 能力）
      ├─ endpoint/：Jdbc、CDC 专用库表策略，其余插件通用策略
      ├─ 转换：直接使用官方转换参数
      ├─ 平台占位符替换 → 官方 HOCON 渲染
      └─ validation/：用官方解析器重读最终文本，按官方 --check 步骤校验 + 运行模式/多表能力校验
  → SeaTunnel 3.0.0 conf
```

| 目录 | 职责 |
|---|---|
| `form/` | 标准表单、运行模式归一化、表单适配器、严格 JSON 解析 |
| `catalog/` | 规则目录编解码（还原为官方 `OptionRule`）、插件目录、官方扩展条件的等价实现（`catalog/extension`） |
| `endpoint/` | 输入输出插件参数生成：`JdbcEndpointStrategy`、`CdcEndpointStrategy`、`GenericEndpointStrategy` |
| `validation/` | 官方规则校验（`ConfigValidator`、`EnvOptionRule`）、拓扑检查、能力校验 |
| `src/main/resources/seatunnel/` | `plugin-mapping-3.0.0.properties`（官方原文件）、`seatunnel-3.0.0-plugin-rules.json`（规则目录）、`seatunnel-3.0.0-plugin-capabilities.json`（能力元数据） |
| `docs/` | 前端入参说明与示例、后端指南、全量覆盖清单 |
| `tools/build_seatunnel_metadata.py` | 根据 v3.0.0 标签文档与源码生成能力元数据 |
| `tools/official_check.sh` | 用官方 3.0.0 发行包的 `--check` 校验生成的 conf |

业务入口位于 biz 模块：`DppSeaTunnelConfController`（`/dpp/seatunnel/conf/offline|realtime|database-sync|supported-types`）
和 `DppSeaTunnelConfServiceImpl`。业务层只把 `datasourceId` 解析为官方连接参数（Jdbc/CDC 为 `url`、`username`、`password`，Jdbc 另加 `driver`），
其余全部调用本模块。

## 版本与依据

- Apache SeaTunnel v3.0.0 正式版：<https://github.com/apache/seatunnel/releases/tag/v3.0.0>，标签提交 `5056e3e`（2026-09-23）。
- 官方文档：<https://seatunnel.apache.org/zh-CN/docs/3.0.0/>（与标签中 `docs/` 一致，解析时使用后者）。
- 插件清单：标签中的 `plugin-mapping.properties`（91 Source、82 Sink），Transform 取自 `seatunnel-transforms-v2`（24 个）。
- 参数规则：Maven Central 上 3.0.0 官方插件 jar 中各工厂的 `optionRule()`，与官方 `--check` 使用的规则相同。
- 校验步骤：`SeaTunnelConfValidateCommand`（`--check` / `--dry-run=static`）。

## 执行模式

| 功能 | `executionMode` 未填 | 填写 | 说明 |
|---|---|---|---|
| 离线数据集成 | BATCH | STREAMING 报错 | |
| 实时数据集成 | STREAMING | BATCH 报错 | |
| 整库同步 | 报错 | BATCH 或 STREAMING | 不提供默认值，不按插件猜测 |

- `executionMode` 只生成 `env { job.mode = ... }`，不会作为连接器参数输出。
- `env` 中不能填写 `job.mode`，运行模式只有 `executionMode` 一个来源。
- 插件组合按官方能力校验，不支持时报错并给出依据：
  - BATCH 作业中无界 Source 会被官方拒绝（`FactoryUtil#ensureJobModeMatch`），例如 MQTT、RabbitMQ、GooglePubSub；
  - 恒为有界的 Source（Jdbc、Hive、MongoDB 等）在 STREAMING 下读完即结束，不构成持续增量，实时入口报错；
  - 与参数相关的 Source：CDC 批处理需要 `stop.mode` 不为 `never`（或 `startup.mode=snapshot-only`），文件类流式需要 `discovery_mode=continuous`，Pulsar 批处理需要 `cursor.stop.mode` 不为 `NEVER`。

## 整库同步参数约定

| 模式 | 含义 | 典型输入 | 生成结果 |
|---|---|---|---|
| BATCH | 一次性批量整库/多表同步 | `Jdbc` + `dataSourceOption.tables` | `table_list = [{table_path = "db.t"}, ...]` |
| STREAMING | 持续增量整库/多表同步 | `MySQL-CDC` 等 + `dataSourceOption.tables` | `database-names`、`table-names`（按各 CDC 官方写法） |

- Source 必须具备官方多表读取能力（`table_list`、`tables_configs`、`table-names` 等参数或文档声明），否则报错，不由平台拆分任务。
- 输出端不选择具体表：Jdbc 不输出 `table`，沿用官方默认（目标表与上游表同名），需要改名时使用官方 `TableRename` 转换；其他声明了 `database`/`table` 的插件使用官方运行期占位符 `${table_name}`。
- 未选择表时不生成正则：Jdbc 请在 config 中填写 `table_path` + `use_regex`，CDC 填写 `table-pattern`。
- 完整示例：`src/test/resources/seatunnel-conf/database-sync-batch.json`、`database-sync-streaming.json`。

## 表单字段

| 字段 | 说明 |
|---|---|
| `executionMode` | BATCH / STREAMING |
| `env` | 官方 env 参数（`parallelism`、`checkpoint.interval` 等），按 `EnvOptionRule` 校验；不能包含 `job.mode` |
| `sceneMode` | `SINGLE_TABLE` / `MULTIPLE_TABLE` / `SPLIT_TABLE`（生成 `dag-parsing.mode = SHARDING`） |
| `source` / `sink` | `connectorType`（官方插件名，必填）、`datasourceId`（由业务层解析）、`datasourceConfig`（连接参数）、`config`（插件参数，原生 JSON 类型）、`dataSourceOption`（库表选择）、`selectTableFields`（仅 Jdbc 输入端） |
| `transforms` | 按顺序的转换：`connectorType`（官方转换名）、`config`（官方参数） |
| `placeholderValues` | 平台占位符 `${name}`、`${name:默认值}` 的取值；`\${name}` 保留原文；`${table_name}` 等官方运行期占位符不替换 |

字段映射使用 `transforms` 中的 `FieldMapper.config.field_mapper`（源字段名 → 输出字段名）。FieldMapper 只保留显式列出的字段。

表单和 DAG 通过 `dataSourceOption` 指定目标库表时，生成器将 `database`、`table` 直接写入 Jdbc Sink。Sink 按请求连到 Source 或最后一个转换。SeaTunnel 3.0.0 的 Jdbc 运行时支持 `table`，该版本的官方 `--check` 会将其报为未知参数。

## 依赖与 JDK

| 类别 | 依赖 | 说明 |
|---|---|---|
| 参数规则与校验 | `seatunnel-api`、`seatunnel-common` 3.0.0 | `Option`、`OptionRule`、`ConfigValidator`、`EnvOptionRule`、`TablePlaceholder` |
| 配置解析与渲染 | `seatunnel-config-shade`、`seatunnel-config-base` 3.0.0 | 官方 HOCON 解析器（同名插件块转换为列表） |
| 通用辅助 | `seatunnel-shade-jackson/guava/commons-lang3`（3.0.0 重定位包）、commons-lang3、commons-collections4、slf4j | 全部排除传递依赖 |
| 插件规则发现 | 不在运行时依赖 | 官方插件 jar 只在提取规则时使用（`-Pseatunnel-plugins`） |
| 数据读写与执行引擎 | 不依赖 | 生成配置不需要 connector 实现和 Zeta 引擎 |

- 3.0.0 官方构件为 Java 8 字节码（class 版本 52），无需升级平台 JDK。
- 已删除原来的 38 个 connector fat jar（约 1.1GB），qdata-server 打包不再包含 SeaTunnel 插件实现。
- 注意：`seatunnel-shade-jackson` 3.0.0 内含未重定位的 `org.yaml.snakeyaml` 1.x 类（官方打包如此），与 Spring Boot 2.7 使用的 snakeyaml 1.x 同时存在于 classpath。

## 规则目录维护

```bash
# 下载 3.0.0 官方插件 jar（约 3GB，缓存在本地仓库）并运行全部测试，其中包含规则目录一致性校验
mvn -pl qdata-module-dpp/qdata-module-dpp-seatunnel -Pseatunnel-plugins test
```

- `PluginRuleExtractor`：从插件 jar 提取规则目录（main 参数：插件目录、输出文件）。
- `tools/build_seatunnel_metadata.py`：从 v3.0.0 标签源码生成能力元数据。
- `PluginRuleCatalogConsistencyTest`：重新提取并与已提交的规则目录逐字比较（未下载 jar 时跳过）。
- `CoverageReport` / `CoverageReportTest`：生成并校验 `docs/seatunnel-3.0.0-coverage.md`。

## 测试

在项目根目录运行全部测试（不连接外部服务，不提交作业）：

```bash
mvn -pl qdata-module-dpp/qdata-module-dpp-seatunnel,qdata-module-dpp/qdata-module-dpp-biz test
```

### 三个独立的文件生成测试

`SeaTunnelConfJsonTest` 中的三个 `@Test` 可单独运行，流程为：读取 JSON → 生产表单适配器 → 生产生成器 → 写出 conf。
直接修改方法中的 `jsonPath`、`confPath` 默认值，或用运行参数覆盖；相对路径以本模块为基准。

| 方法 | 默认 JSON | 默认 conf |
|---|---|---|
| `offlineJsonToConf` | `src/test/resources/seatunnel-conf/offline.json` | `target/seatunnel-conf-json/offline.conf` |
| `realtimeJsonToConf` | `src/test/resources/seatunnel-conf/realtime.json` | `target/seatunnel-conf-json/realtime.conf` |
| `databaseSyncJsonToConf` | `src/test/resources/seatunnel-conf/database-sync-batch.json` | `target/seatunnel-conf-json/<JSON 文件名>.conf` |

整库同步的模式取自 JSON 的 `executionMode`，换成 `database-sync-streaming.json` 即生成实时整库同步配置：

```bash
mvn -pl qdata-module-dpp/qdata-module-dpp-seatunnel '-Dtest=SeaTunnelConfJsonTest#databaseSyncJsonToConf' -Dseatunnel.verify.database-sync.input=src/test/resources/seatunnel-conf/database-sync-streaming.json test
```

其他参数：`seatunnel.verify.offline.input/output`、`seatunnel.verify.realtime.input/output`、`seatunnel.verify.database-sync.output`。

### 自动化回归

| 测试 | 内容 |
|---|---|
| `ConfGenerationRegressionTest` | 四种功能/模式组合、executionMode 缺失与非法值、env 中 job.mode 被拒绝、插件组合能力、清单覆盖、废弃参数名被拒绝、未知参数、枚举、复杂类型、转义、占位符、多个同名转换、JDBC 方言、CDC 写法、代表性输入输出组合 |
| `AllPluginsConfGenerationTest` | 全部 91 Source、82 Sink、24 Transform 逐个生成并通过官方规则校验；有必填参数的插件删除必填参数后必须被拒绝 |
| `catalog/extension/*` | 官方扩展条件的等价实现；下载插件 jar 后与官方原始类逐例对照 |
| `tools/*` | 规则目录一致性、覆盖清单同步 |
| biz：`SeaTunnelConfServiceTest`、`SeaTunnelConfWiringTest` | 平台数据源解析、三个入口与统一核心一致、Spring 装配 |

生成成功只表示“配置生成及规则校验通过”，不代表真实作业执行成功；真实执行仍需对应插件 jar、驱动和可用的数据源。

## 参数约定

全部以 SeaTunnel 3.0.0 为准，不兼容旧版本写法：

- 插件名、参数名使用 3.0.0 官方名称；官方已废弃的旧参数名（如 Jdbc 的 `user`、CDC 的 `base-url`、文件类的 `delimiter`）直接报错并提示正式参数名。
- 数组、对象使用原生 JSON，不接受以字符串编码的复杂值。
- schema 按官方 `columns` 写法在 `config.schema` 中填写。
- 表单 JSON 中出现未定义的字段（拼写错误或旧字段）直接报错。

全量覆盖清单见 [docs/seatunnel-3.0.0-coverage.md](docs/seatunnel-3.0.0-coverage.md)。
