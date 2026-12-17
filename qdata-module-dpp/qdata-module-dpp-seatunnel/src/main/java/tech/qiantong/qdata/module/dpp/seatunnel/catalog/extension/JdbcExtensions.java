/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package tech.qiantong.qdata.module.dpp.seatunnel.catalog.extension;

import org.apache.seatunnel.shade.com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.apache.seatunnel.shade.com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.seatunnel.shade.org.apache.commons.lang3.StringUtils;

import org.apache.seatunnel.api.common.SeaTunnelAPIErrorCode;
import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;
import org.apache.seatunnel.common.exception.SeaTunnelErrorCode;
import org.apache.seatunnel.common.exception.SeaTunnelRuntimeException;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * JDBC 连接器（connector-jdbc）扩展条件的移植实现。
 *
 * <p>对应官方类：
 * <ul>
 *   <li>{@code org.apache.seatunnel.connectors.seatunnel.jdbc.sink.JdbcSinkFactory$OracleAppendValuesValidator}</li>
 *   <li>{@code org.apache.seatunnel.connectors.seatunnel.jdbc.sink.JdbcSinkFactory$ExactlyOnceMaxRetriesValidator}</li>
 *   <li>{@code org.apache.seatunnel.connectors.seatunnel.jdbc.sink.JdbcTableOptionsConditionExtension}</li>
 *   <li>{@code org.apache.seatunnel.connectors.seatunnel.jdbc.source.JdbcSourceFactory$TableListExclusiveValidator}</li>
 *   <li>{@code org.apache.seatunnel.connectors.seatunnel.jdbc.source.JdbcSourceFactory$WhereConditionPrefixValidator}</li>
 * </ul>
 *
 * <p>table_options 校验依赖官方 JdbcDialectLoader 按 SPI 选择方言，这里按官方 3.0.0 jar 中
 * {@code META-INF/services} 的登记顺序重建全部 28 个方言工厂的名称、URL 匹配和创建逻辑，以及各方言的
 * {@code dialectName()} 与 {@code validateTableOptions}。MySQL 方言（含 StarRocks 兼容模式）按官方运行环境
 * （类路径中存在 MySQL 驱动）的行为移植；官方 jar 自身不带驱动，缺少驱动时官方会抛出
 * {@code NoClassDefFoundError: com/mysql/cj/MysqlType}，该环境相关的错误不做模拟。
 */
final class JdbcExtensions {

    private static final String SINK_FACTORY =
            "org.apache.seatunnel.connectors.seatunnel.jdbc.sink.JdbcSinkFactory";
    private static final String SOURCE_FACTORY =
            "org.apache.seatunnel.connectors.seatunnel.jdbc.source.JdbcSourceFactory";
    private static final String DIALECT_PACKAGE =
            "org.apache.seatunnel.connectors.seatunnel.jdbc.internal.dialect.";

    private JdbcExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(SINK_FACTORY + "$OracleAppendValuesValidator", OracleAppendValuesValidator::new);
        registrar.add(SINK_FACTORY + "$ExactlyOnceMaxRetriesValidator", ExactlyOnceMaxRetriesValidator::new);
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.jdbc.sink.JdbcTableOptionsConditionExtension",
                TableOptionsConditionExtension::new);
        registrar.add(SOURCE_FACTORY + "$TableListExclusiveValidator", TableListExclusiveValidator::new);
        registrar.add(SOURCE_FACTORY + "$WhereConditionPrefixValidator", WhereConditionPrefixValidator::new);
    }

    // ---------------------------------------------------------------- 官方参数（JdbcCommonOptions / JdbcSinkOptions / JdbcSourceOptions）

    private static final Option<String> URL =
            Options.key("url").stringType().noDefaultValue().withFallbackKeys("base-url").withDescription("url");
    private static final Option<String> DRIVER =
            Options.key("driver").stringType().noDefaultValue().withDescription("driver");
    private static final Option<Integer> CONNECTION_CHECK_TIMEOUT_SEC =
            Options.key("connection_check_timeout_sec").intType().defaultValue(30)
                    .withDescription("connection check time second");
    private static final Option<Integer> SOCKET_TIMEOUT_MS =
            Options.key("socket_timeout_ms").intType().defaultValue(1000 * 60 * 60 * 24)
                    .withDescription("socket_timeout_ms");
    private static final Option<Integer> CONNECT_TIMEOUT_MS =
            Options.key("connect_timeout_ms").intType().defaultValue(1000 * 60 * 60 * 24)
                    .withDescription("connect_timeout_ms");
    private static final Option<String> COMPATIBLE_MODE =
            Options.key("compatible_mode").stringType().noDefaultValue().withFallbackKeys("compatibleMode")
                    .withDescription("compatible_mode");
    private static final Option<String> DIALECT =
            Options.key("dialect").stringType().noDefaultValue().withDescription("dialect");
    private static final Option<String> USERNAME =
            Options.key("username").stringType().noDefaultValue().withFallbackKeys("user").withDescription("user");
    private static final Option<String> PASSWORD =
            Options.key("password").stringType().noDefaultValue().withDescription("password");
    private static final Option<String> QUERY =
            Options.key("query").stringType().noDefaultValue().withDescription("query");
    private static final Option<Boolean> DECIMAL_TYPE_NARROWING =
            Options.key("decimal_type_narrowing").booleanType().defaultValue(true)
                    .withDescription("decimal_type_narrowing");
    private static final Option<Boolean> INT_TYPE_NARROWING =
            Options.key("int_type_narrowing").booleanType().defaultValue(true)
                    .withDescription("int_type_narrowing");
    private static final Option<Boolean> HANDLE_BLOB_AS_STRING =
            Options.key("handle_blob_as_string").booleanType().defaultValue(false)
                    .withDescription("handle_blob_as_string");
    private static final Option<Boolean> USE_KERBEROS =
            Options.key("use_kerberos").booleanType().defaultValue(false).withDescription("use_kerberos");
    private static final Option<String> KERBEROS_PRINCIPAL =
            Options.key("kerberos_principal").stringType().noDefaultValue().withDescription("kerberos_principal");
    private static final Option<String> KERBEROS_KEYTAB_PATH =
            Options.key("kerberos_keytab_path").stringType().noDefaultValue()
                    .withDescription("kerberos_keytab_path");
    private static final Option<String> KRB5_PATH =
            Options.key("krb5_path").stringType().defaultValue("/etc/krb5.conf").withDescription("krb5_path");
    private static final Option<Map<String, String>> PROPERTIES =
            Options.key("properties").mapType().noDefaultValue()
                    .withDescription("additional connection configuration parameters");
    private static final Option<String> ACCESS_KEY_ID =
            Options.key("access_key_id").stringType().noDefaultValue().withDescription("access_key_id");
    private static final Option<String> SECRET_ACCESS_KEY =
            Options.key("secret_access_key").stringType().noDefaultValue().withDescription("secret_access_key");
    private static final Option<String> REGION =
            Options.key("region").stringType().noDefaultValue().withDescription("region");

    private static final Option<String> DATABASE =
            Options.key("database").stringType().noDefaultValue().withDescription("database");
    private static final Option<String> TABLE =
            Options.key("table").stringType().noDefaultValue().withDescription("table");
    private static final Option<Boolean> GENERATE_SINK_SQL =
            Options.key("generate_sink_sql").booleanType().defaultValue(false)
                    .withDescription("generate sql using the database table");
    private static final Option<Boolean> IS_EXACTLY_ONCE =
            Options.key("is_exactly_once").booleanType().defaultValue(false).withDescription("exactly once");
    private static final Option<Boolean> AUTO_COMMIT =
            Options.key("auto_commit").booleanType().defaultValue(true).withDescription("auto commit");
    private static final Option<Integer> MAX_RETRIES =
            Options.key("max_retries").intType().defaultValue(0).withDescription("max_retries");
    private static final Option<String> XA_DATA_SOURCE_CLASS_NAME =
            Options.key("xa_data_source_class_name").stringType().noDefaultValue()
                    .withDescription("data source class name");
    private static final Option<Integer> MAX_COMMIT_ATTEMPTS =
            Options.key("max_commit_attempts").intType().defaultValue(3).withDescription("max commit attempts");
    private static final Option<Integer> BATCH_SIZE =
            Options.key("batch_size").intType().defaultValue(1000).withDescription("batch size");
    private static final Option<Long> BATCH_INTERVAL_MS =
            Options.key("batch_interval_ms").longType().defaultValue(0L).withDescription("batch_interval_ms");
    private static final Option<Integer> TRANSACTION_TIMEOUT_SEC =
            Options.key("transaction_timeout_sec").intType().defaultValue(-1)
                    .withDescription("transaction timeout (second)");
    private static final Option<Boolean> ENABLE_UPSERT =
            Options.key("enable_upsert").booleanType().defaultValue(true)
                    .withDescription("enable upsert by primary_keys exist");
    private static final Option<List<String>> PRIMARY_KEYS =
            Options.key("primary_keys").listType().noDefaultValue().withDescription("primary keys");
    private static final Option<Boolean> IS_PRIMARY_KEY_UPDATED =
            Options.key("is_primary_key_updated").booleanType().defaultValue(true)
                    .withDescription("is the primary key updated when performing an update operation");
    private static final Option<Boolean> SUPPORT_UPSERT_BY_INSERT_ONLY =
            Options.key("support_upsert_by_insert_only").booleanType().defaultValue(false)
                    .withDescription("support upsert by insert only");
    private static final Option<Boolean> USE_COPY_STATEMENT =
            Options.key("use_copy_statement").booleanType().defaultValue(false)
                    .withDescription("support copy in statement (postgresql)");
    private static final Option<Boolean> CREATE_INDEX =
            Options.key("create_index").booleanType().defaultValue(true)
                    .withDescription("Create index or not when auto create table");

    /** 官方 {@code JdbcSinkOptions.ORACLE_INSERT_MODE}，值类型为镜像枚举。 */
    private static final MirroredOption<OracleInsertMode> ORACLE_INSERT_MODE =
            new MirroredOption<>(
                    Options.key("oracle_insert_mode")
                            .enumType(OracleInsertMode.class)
                            .defaultValue(OracleInsertMode.CONVENTIONAL)
                            .withDescription("oracle_insert_mode"),
                    OracleInsertMode.class,
                    "org.apache.seatunnel.connectors.seatunnel.jdbc.config.JdbcSinkConfig$OracleInsertMode");

    /** 官方 {@code JdbcSinkOptions.FIELD_IDE}，值类型为镜像枚举。 */
    private static final MirroredOption<FieldIdeEnum> FIELD_IDE =
            new MirroredOption<>(
                    Options.key("field_ide")
                            .enumType(FieldIdeEnum.class)
                            .noDefaultValue()
                            .withDescription("Whether case conversion is required"),
                    FieldIdeEnum.class,
                    DIALECT_PACKAGE + "dialectenum.FieldIdeEnum");

    private static final Option<String> TABLE_PATH =
            Options.key("table_path").stringType().noDefaultValue().withDescription("table full path");

    /** 官方 {@code JdbcSourceOptions.TABLE_LIST}（{@code listType(JdbcSourceTableConfig.class)}），值类型为镜像对象。 */
    private static final MirroredOption<List<JdbcSourceTableConfig>> TABLE_LIST =
            new MirroredOption<>(
                    Options.key("table_list")
                            .listType(JdbcSourceTableConfig.class)
                            .noDefaultValue()
                            .withDescription("table list config"),
                    JdbcSourceTableConfig.class,
                    "org.apache.seatunnel.connectors.seatunnel.jdbc.config.JdbcSourceTableConfig");

    // ---------------------------------------------------------------- 扩展条件

    /**
     * 移植自 {@code JdbcSinkFactory$OracleAppendValuesValidator}：APPEND_VALUES 模式与若干选项冲突。
     */
    static final class OracleAppendValuesValidator extends PortedExtension {
        OracleAppendValuesValidator() {
            super("oracle_insert_mode=APPEND_VALUES conflicts with certain options",
                    "oracle_insert_mode=APPEND_VALUES 与部分参数冲突");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object runtimeValue) {
            // 官方取得的是枚举值；运行时为字符串，按官方枚举转换规则重新读取。
            OracleInsertMode value = ORACLE_INSERT_MODE.get(config);
            if (value != OracleInsertMode.APPEND_VALUES) {
                return true;
            }
            if (config.get(USE_COPY_STATEMENT)) {
                throw new OptionValidationException(
                        "oracle_insert_mode=APPEND_VALUES 不支持 copy 语句");
            }
            if (config.get(IS_EXACTLY_ONCE)) {
                throw new OptionValidationException(
                        "oracle_insert_mode=APPEND_VALUES 不支持精确一次（exactly-once）");
            }
            if (!config.get(AUTO_COMMIT)) {
                throw new OptionValidationException(
                        "oracle_insert_mode=APPEND_VALUES 要求 auto_commit=true");
            }
            if (!config.get(GENERATE_SINK_SQL)) {
                throw new OptionValidationException(
                        "oracle_insert_mode=APPEND_VALUES 不支持自定义 query");
            }
            if (config.get(SUPPORT_UPSERT_BY_INSERT_ONLY)) {
                throw new OptionValidationException(
                        "oracle_insert_mode=APPEND_VALUES 不支持仅插入方式的 upsert");
            }
            return true;
        }
    }

    /**
     * 移植自 {@code JdbcSinkFactory$ExactlyOnceMaxRetriesValidator}：精确一次要求 max_retries 为 0。
     */
    static final class ExactlyOnceMaxRetriesValidator extends PortedExtension {
        ExactlyOnceMaxRetriesValidator() {
            super("is_exactly_once=true requires max_retries=0", "is_exactly_once=true 时要求 max_retries=0");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            if (Boolean.TRUE.equals(value)) {
                int maxRetries = config.get(MAX_RETRIES);
                if (maxRetries != 0) {
                    throw new OptionValidationException(
                            "is_exactly_once=true 时 JDBC XA sink 要求 max_retries 为 0，否则可能产生重复数据");
                }
            }
            return true;
        }
    }

    /**
     * 移植自 {@code JdbcTableOptionsConditionExtension}（委托 {@code JdbcTableOptionsValidator}）：
     * 先按官方 {@code JdbcSinkConfig.of} 的顺序读取全部连接参数，再按 JdbcDialectLoader 规则选出方言，
     * 由方言校验 table_options。方言抛出的 JdbcConnectorException 转为 OptionValidationException，
     * 其他异常原样抛出。
     */
    static final class TableOptionsConditionExtension extends PortedExtension {
        TableOptionsConditionExtension() {
            super("must use dialect-specific keys supported by the JDBC sink (see JDBC connector docs)",
                    "只能使用 JDBC sink 对当前方言支持的参数名（详见 JDBC 连接器文档）");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            Map<String, String> tableOptions = (Map<String, String>) value;
            if (tableOptions == null || tableOptions.isEmpty()) {
                return true;
            }
            try {
                validate(config, tableOptions);
                return true;
            } catch (JdbcConnectorException e) {
                throw new OptionValidationException(e.getMessage());
            }
        }

        /**
         * 对应官方 {@code JdbcTableOptionsValidator.validate(ReadonlyConfig, Map)}。
         */
        private static void validate(ReadonlyConfig config, Map<String, String> tableOptions) {
            if (tableOptions == null || tableOptions.isEmpty()) {
                return;
            }
            ConnectionSettings connection = sinkConfigOf(config);
            FieldIdeEnum fieldIdeEnum = FIELD_IDE.get(config);
            Dialect dialect =
                    loadDialect(
                            connection.url,
                            connection.compatibleMode,
                            connection.dialect,
                            fieldIdeEnum == null ? null : fieldIdeEnum.getValue());
            dialect.validateTableOptions(tableOptions);
        }
    }

    /**
     * 移植自 {@code JdbcSourceFactory$TableListExclusiveValidator}：table_list 与 table_path/query 互斥。
     */
    static final class TableListExclusiveValidator extends PortedExtension {
        TableListExclusiveValidator() {
            super("'table_list' and 'table_path'/'query' are mutually exclusive",
                    "table_list 与 table_path/query 不能同时配置");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object runtimeValue) {
            // 官方取值时把 table_list 转换为 JdbcSourceTableConfig 列表，转换失败即抛出；用镜像对象重现该转换。
            TABLE_LIST.get(config);
            return !config.getOptional(TABLE_PATH).isPresent()
                    && !config.getOptional(QUERY).isPresent();
        }
    }

    /**
     * 移植自 {@code JdbcSourceFactory$WhereConditionPrefixValidator}：where_condition 必须以 where 开头。
     */
    static final class WhereConditionPrefixValidator extends PortedExtension {
        WhereConditionPrefixValidator() {
            super("'where_condition' must start with 'where'", "where_condition 必须以 where 开头");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            return value == null || ((String) value).toLowerCase().startsWith("where");
        }
    }

    // ---------------------------------------------------------------- JdbcSinkConfig.of / JdbcConnectionConfig.of

    /**
     * 方言选择所需的连接参数。
     */
    private static final class ConnectionSettings {
        private String url;
        private String compatibleMode;
        private String dialect;
    }

    /**
     * 按官方 {@code JdbcSinkConfig.of} 与 {@code JdbcConnectionConfig.of} 的顺序读取全部参数，
     * 使类型转换异常以相同顺序、相同信息出现。
     */
    private static ConnectionSettings sinkConfigOf(ReadonlyConfig config) {
        ConnectionSettings settings = new ConnectionSettings();
        // JdbcConnectionConfig.of
        settings.url = config.get(URL);
        settings.compatibleMode = config.get(COMPATIBLE_MODE);
        config.get(DRIVER);
        config.get(AUTO_COMMIT).booleanValue();
        config.get(MAX_RETRIES).intValue();
        config.get(CONNECTION_CHECK_TIMEOUT_SEC).intValue();
        config.get(SOCKET_TIMEOUT_MS).intValue();
        config.get(CONNECT_TIMEOUT_MS).intValue();
        config.get(BATCH_SIZE).intValue();
        config.get(BATCH_INTERVAL_MS).longValue();
        config.get(HANDLE_BLOB_AS_STRING).booleanValue();
        config.get(IS_EXACTLY_ONCE).booleanValue();
        if (config.get(IS_EXACTLY_ONCE)) {
            config.get(XA_DATA_SOURCE_CLASS_NAME);
            config.get(MAX_COMMIT_ATTEMPTS).intValue();
            config.get(TRANSACTION_TIMEOUT_SEC).intValue();
        }
        if (config.get(USE_KERBEROS)) {
            config.get(USE_KERBEROS).booleanValue();
            config.get(KERBEROS_PRINCIPAL);
            config.get(KERBEROS_KEYTAB_PATH);
            config.get(KRB5_PATH);
        }
        config.getOptional(USERNAME);
        config.getOptional(PASSWORD);
        config.getOptional(PROPERTIES);
        config.getOptional(DECIMAL_TYPE_NARROWING);
        config.getOptional(INT_TYPE_NARROWING);
        settings.dialect = config.getOptional(DIALECT).orElse(null);
        config.getOptional(ACCESS_KEY_ID);
        config.getOptional(SECRET_ACCESS_KEY);
        config.getOptional(REGION);
        // JdbcSinkConfig.of
        config.get(IS_EXACTLY_ONCE).booleanValue();
        config.getOptional(PRIMARY_KEYS);
        config.getOptional(DATABASE);
        config.getOptional(TABLE);
        config.get(ENABLE_UPSERT).booleanValue();
        config.get(IS_PRIMARY_KEY_UPDATED).booleanValue();
        config.get(SUPPORT_UPSERT_BY_INSERT_ONLY).booleanValue();
        config.get(QUERY);
        config.get(USE_COPY_STATEMENT).booleanValue();
        config.get(CREATE_INDEX).booleanValue();
        ORACLE_INSERT_MODE.get(config);
        return settings;
    }

    // ---------------------------------------------------------------- JdbcDialectLoader

    /**
     * 对应官方 {@code JdbcDialectLoader.load(url, compatibleMode, dialect, fieldIde)}：
     * 指定 dialect 时按工厂名忽略大小写匹配，否则按 URL 匹配；多个匹配时排除 Generic，仍多于一个即报歧义，
     * 没有匹配时与官方一样在取第一个元素时抛出 IndexOutOfBoundsException。
     */
    private static Dialect loadDialect(String url, String compatibleMode, String dialect, String fieldIde) {
        List<DialectFactory> matchingFactories;
        if (dialect != null) {
            matchingFactories =
                    FACTORIES.stream()
                            .filter(f -> f.name.equalsIgnoreCase(dialect))
                            .collect(Collectors.toList());
        } else {
            matchingFactories =
                    FACTORIES.stream().filter(f -> f.acceptsURL(url)).collect(Collectors.toList());
        }
        if (matchingFactories.size() > 1) {
            matchingFactories =
                    matchingFactories.stream().filter(f -> !f.generic).collect(Collectors.toList());
        }
        if (matchingFactories.size() > 1) {
            throw new JdbcConnectorException(
                    NO_SUITABLE_DIALECT_FACTORY,
                    String.format(
                            "类路径中有多个实现 '%2$s' 的 JDBC 方言工厂都能处理 url '%1$s'。\n\n"
                                    + "存在歧义的工厂类：\n\n"
                                    + "%3$s",
                            url,
                            DIALECT_PACKAGE + "JdbcDialectFactory",
                            matchingFactories.stream()
                                    .map(f -> f.className)
                                    .sorted()
                                    .collect(Collectors.joining("\n"))));
        }
        return matchingFactories.get(0).create.apply(compatibleMode, fieldIde);
    }

    /**
     * 官方 {@code JdbcConnectorErrorCode.NO_SUITABLE_DIALECT_FACTORY}。
     */
    private static final SeaTunnelErrorCode NO_SUITABLE_DIALECT_FACTORY =
            new SeaTunnelErrorCode() {
                @Override
                public String getCode() {
                    return "JDBC-06";
                }

                @Override
                public String getDescription() {
                    return "找不到合适的方言工厂";
                }
            };

    private static final Pattern DSQL_PATTERN = Pattern.compile(".*dsql\\.[a-z0-9-]+\\.on\\.aws.*");

    /**
     * 官方 jar 中 {@code META-INF/services/...JdbcDialectFactory} 的登记顺序（即 ServiceLoader 的发现顺序）。
     */
    private static final List<DialectFactory> FACTORIES =
            Arrays.asList(
                    new DialectFactory("GenericDialectFactory", "Generic", url -> true,
                            (mode, ide) -> Dialect.unsupported("Generic")),
                    new DialectFactory("db2.DB2DialectFactory", "DB2", url -> url.startsWith("jdbc:db2:"),
                            (mode, ide) -> Dialect.unsupported("DB2")),
                    new DialectFactory("dm.DmdbDialectFactory", "Dameng", url -> url.startsWith("jdbc:dm:"),
                            (mode, ide) -> Dialect.dameng()),
                    new DialectFactory("dsql.DsqlDialectFactory", "Dsql",
                            url -> url.startsWith("jdbc:postgresql:") && DSQL_PATTERN.matcher(url).matches(),
                            (mode, ide) -> Dialect.postgresFamily("Dsql")),
                    new DialectFactory("duckdb.DuckDBDialectFactory", "DuckDB",
                            url -> url.startsWith("jdbc:duckdb:"),
                            (mode, ide) -> Dialect.unsupported("DuckDB")),
                    new DialectFactory("gbase8a.Gbase8aDialectFactory", "Gbase8a",
                            url -> url.startsWith("jdbc:gbase:"),
                            (mode, ide) -> Dialect.unsupported("Gbase8a")),
                    new DialectFactory("greenplum.GreenplumDialectFactory", "Greenplum",
                            url -> nonNull(url).startsWith("jdbc:pivotal:greenplum:"),
                            (mode, ide) -> Dialect.postgresFamily("Postgres")),
                    new DialectFactory("highgo.HighGoDialectFactory", "Highgo",
                            url -> url.startsWith("jdbc:highgo:"),
                            // 继承 PostgresDialectFactory.create：postgresLow 为 PostgresLowDialect，否则 PostgresDialect。
                            (mode, ide) -> Dialect.postgresFamily("Postgres")),
                    new DialectFactory("hive.HiveDialectFactory", "HIVE", url -> url.startsWith("jdbc:hive2:"),
                            (mode, ide) -> "inceptor".equals(mode)
                                    ? Dialect.unsupported("Inceptor")
                                    : Dialect.unsupported("HIVE")),
                    new DialectFactory("iris.IrisDialectFactory", "IRIS", url -> url.startsWith("jdbc:IRIS:"),
                            (mode, ide) -> Dialect.unsupported("IRIS")),
                    new DialectFactory("kingbase.KingbaseDialectFactory", "KingBase",
                            url -> url.startsWith("jdbc:kingbase8:"),
                            (mode, ide) -> Dialect.postgresFamily("KingBase")),
                    new DialectFactory("mysql.MySqlDialectFactory", "MySQL", url -> url.startsWith("jdbc:mysql:"),
                            // StarRocks 兼容模式为 StarRocksDialect，继承 MysqlDialect 的名称和校验。
                            (mode, ide) -> Dialect.mysqlFamily("MySQL")),
                    new DialectFactory("oceanbase.OceanBaseDialectFactory", "OceanBase",
                            url -> url.startsWith("jdbc:oceanbase:"),
                            (mode, ide) -> "oracle".equalsIgnoreCase(mode)
                                    ? Dialect.oracle()
                                    : Dialect.mysqlFamily("OceanBase")),
                    new DialectFactory("opengauss.OpenGaussDialectFactory", "OpenGauss",
                            url -> url.startsWith("jdbc:opengauss:"),
                            (mode, ide) -> Dialect.postgresFamily("Postgres")),
                    new DialectFactory("oracle.OracleDialectFactory", "Oracle",
                            url -> url.startsWith("jdbc:oracle:thin:"),
                            (mode, ide) -> Dialect.oracle()),
                    new DialectFactory("phoenix.PhoenixDialectFactory", "Phoenix",
                            url -> nonNull(url).startsWith("jdbc:phoenix:"),
                            (mode, ide) -> Dialect.unsupported("Phoenix")),
                    new DialectFactory("presto.PrestoDialectFactory", "Presto",
                            url -> nonNull(url).startsWith("jdbc:presto:") || url.startsWith("jdbc:trino:"),
                            (mode, ide) -> Dialect.unsupported("Presto")),
                    new DialectFactory("psql.PostgresDialectFactory", "Postgres",
                            url -> url.startsWith("jdbc:postgresql:"),
                            (mode, ide) -> Dialect.postgresFamily("Postgres")),
                    new DialectFactory("redshift.RedshiftDialectFactory", "Redshift",
                            url -> url.startsWith("jdbc:redshift:"),
                            (mode, ide) -> Dialect.unsupported("Redshift")),
                    new DialectFactory("saphana.SapHanaDialectFactory", "SapHana",
                            url -> url.startsWith("jdbc:sap://"),
                            (mode, ide) -> Dialect.unsupported("SapHana")),
                    new DialectFactory("snowflake.SnowflakeDialectFactory", "Snowflake",
                            url -> url.startsWith("jdbc:snowflake:"),
                            (mode, ide) -> Dialect.unsupported("Snowflake")),
                    new DialectFactory("sqlite.SqliteDialectFactory", "Sqlite",
                            url -> url.startsWith("jdbc:sqlite:"),
                            (mode, ide) -> Dialect.unsupported("Sqlite")),
                    new DialectFactory("sqlserver.SqlServerDialectFactory", "SqlServer",
                            url -> url.startsWith("jdbc:sqlserver:"),
                            (mode, ide) -> Dialect.unsupported("SqlServer")),
                    new DialectFactory("tablestore.TablestoreDialectFactory", "Tablestore",
                            url -> url.startsWith("jdbc:ots:https:"),
                            (mode, ide) -> Dialect.unsupported("Tablestore")),
                    new DialectFactory("teradata.TeradataDialectFactory", "Teradata",
                            url -> url.startsWith("jdbc:teradata:"),
                            (mode, ide) -> Dialect.unsupported("Teradata")),
                    new DialectFactory("vertica.VerticaDialectFactory", "Vertica",
                            url -> url.startsWith("jdbc:vertica:"),
                            (mode, ide) -> Dialect.unsupported("Vertica")),
                    new DialectFactory("xugu.XuguDialectFactory", "XUGU", url -> url.startsWith("jdbc:xugu:"),
                            (mode, ide) -> Dialect.unsupported("XUGU")),
                    new DialectFactory("yashandb.YashanDbDialectFactory", "YashanDB",
                            url -> url.startsWith("jdbc:yasdb:"),
                            (mode, ide) -> Dialect.unsupported("YashanDB")));

    /**
     * 官方 Greenplum、Phoenix、Presto 工厂的 acceptsURL 参数带 Lombok {@code @NonNull}。
     */
    private static String nonNull(String url) {
        if (url == null) {
            throw new NullPointerException("url 不能为 null");
        }
        return url;
    }

    /**
     * 方言工厂：官方类名、{@code dialectFactoryName()}、{@code acceptsURL} 和
     * {@code create(compatibleMode, fieldIde, null)}。
     */
    private static final class DialectFactory {
        private final String className;
        private final String name;
        private final boolean generic;
        private final Predicate<String> accepts;
        private final BiFunction<String, String, Dialect> create;

        DialectFactory(String simpleName, String name, Predicate<String> accepts,
                       BiFunction<String, String, Dialect> create) {
            this.className = DIALECT_PACKAGE + simpleName;
            this.name = name;
            this.generic = "GenericDialectFactory".equals(simpleName);
            this.accepts = accepts;
            this.create = create;
        }

        boolean acceptsURL(String url) {
            return accepts.test(url);
        }
    }

    // ---------------------------------------------------------------- 方言的 table_options 校验

    /**
     * 方言：{@code dialectName()} 与 {@code validateTableOptions} 的实现方式。
     */
    private static final class Dialect {
        private static final Set<String> MYSQL_KEYS = orderedSet("engine", "charset", "collate");
        private static final Set<String> ORACLE_KEYS = orderedSet("tablespace", "pctfree");
        private static final Set<String> FILLFACTOR_KEYS = orderedSet("tablespace", "fillfactor");

        private final String name;
        private final Kind kind;

        private enum Kind {
            /** 官方 JdbcDialect 默认实现：不支持任何 table_options。 */
            UNSUPPORTED,
            /** MysqlDialect / OceanBaseMysqlDialect（MysqlFamilyTableOptions）。 */
            MYSQL_FAMILY,
            /** OracleDialect。 */
            ORACLE,
            /** PostgresDialect 及其子类、KingbaseDialect。 */
            POSTGRES_FAMILY,
            /** DmdbDialect。 */
            DAMENG
        }

        private Dialect(String name, Kind kind) {
            this.name = name;
            this.kind = kind;
        }

        static Dialect unsupported(String name) {
            return new Dialect(name, Kind.UNSUPPORTED);
        }

        static Dialect mysqlFamily(String name) {
            return new Dialect(name, Kind.MYSQL_FAMILY);
        }

        static Dialect oracle() {
            return new Dialect("Oracle", Kind.ORACLE);
        }

        static Dialect postgresFamily(String name) {
            return new Dialect(name, Kind.POSTGRES_FAMILY);
        }

        static Dialect dameng() {
            return new Dialect("Dameng", Kind.DAMENG);
        }

        void validateTableOptions(Map<String, String> tableOptions) {
            if (tableOptions == null || tableOptions.isEmpty()) {
                return;
            }
            switch (kind) {
                case UNSUPPORTED:
                    throw new JdbcConnectorException(
                            SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                            String.format(
                                    "方言 '%s' 暂不支持 JDBC table_options", name));
                case MYSQL_FAMILY:
                    checkSupportedKeys(tableOptions, MYSQL_KEYS);
                    return;
                case ORACLE:
                    validateKeyed(tableOptions, ORACLE_KEYS, "pctfree", 0, 99);
                    return;
                case POSTGRES_FAMILY:
                    validateKeyed(tableOptions, FILLFACTOR_KEYS, "fillfactor", 10, 100);
                    return;
                case DAMENG:
                    validateKeyed(tableOptions, FILLFACTOR_KEYS, "fillfactor", 0, 100);
                    return;
                default:
                    throw new IllegalStateException("未知的方言种类：" + kind);
            }
        }

        private void checkSupportedKeys(Map<String, String> tableOptions, Set<String> supported) {
            Set<String> unsupportedOptions = new LinkedHashSet<>(tableOptions.keySet());
            unsupportedOptions.removeAll(supported);
            if (!unsupportedOptions.isEmpty()) {
                throw new JdbcConnectorException(
                        SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                        String.format(
                                "方言 '%s' 不支持以下 JDBC table_options：%s。支持的参数：%s",
                                name,
                                String.join(", ", unsupportedOptions),
                                String.join(", ", supported)));
            }
        }

        private void validateKeyed(
                Map<String, String> tableOptions, Set<String> supported, String numericKey, int min, int max) {
            checkSupportedKeys(tableOptions, supported);
            for (Map.Entry<String, String> entry : tableOptions.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                if (StringUtils.isBlank(value)) {
                    throw new JdbcConnectorException(
                            SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                            String.format(
                                    "方言 '%s' 的 JDBC table_options 不合法：%s 的值不能为空白",
                                    name, key));
                }
                String trimmed = value.trim();
                if (numericKey.equals(key)) {
                    validateRange(trimmed, numericKey, min, max);
                } else if ("tablespace".equals(key)) {
                    validateTablespace(trimmed);
                }
            }
        }

        private void validateRange(String value, String key, int min, int max) {
            int number;
            try {
                number = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw rangeError(value, key, min, max);
            }
            if (number < min || number > max) {
                throw rangeError(value, key, min, max);
            }
        }

        private JdbcConnectorException rangeError(String value, String key, int min, int max) {
            return new JdbcConnectorException(
                    SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                    String.format(
                            "方言 '%s' 的 JDBC table_options 不合法：%s 必须是 %d 到 %d 之间的整数，实际为 '%s'",
                            name, key, min, max, value));
        }

        private void validateTablespace(String value) {
            boolean illegal;
            if (kind == Kind.DAMENG) {
                // DmdbDialect.normalizeTablespaceForDdl：再次 trim，拒绝引号、分号和任意控制字符。
                value = value.trim();
                illegal = value.indexOf('"') >= 0 || value.indexOf(';') >= 0;
                for (int i = 0; !illegal && i < value.length(); i++) {
                    illegal = Character.isISOControl(value.charAt(i));
                }
            } else {
                illegal = value.indexOf('"') >= 0
                        || value.indexOf('\n') >= 0
                        || value.indexOf('\r') >= 0
                        || value.indexOf(';') >= 0;
            }
            if (illegal) {
                throw new JdbcConnectorException(
                        SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                        String.format(
                                "方言 '%s' 的 JDBC table_options 不合法：%s 包含非法字符：'%s'",
                                name, "tablespace", value));
            }
        }

        private static Set<String> orderedSet(String... values) {
            return Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(values)));
        }
    }

    /**
     * 对应官方 {@code JdbcConnectorException}：只有这一类异常会被转换为 OptionValidationException。
     */
    private static final class JdbcConnectorException extends SeaTunnelRuntimeException {
        private static final long serialVersionUID = 1L;

        JdbcConnectorException(SeaTunnelErrorCode errorCode, String errorMessage) {
            super(errorCode, errorMessage);
        }
    }

    // ---------------------------------------------------------------- 镜像类型

    /**
     * 镜像 {@code JdbcSinkConfig.OracleInsertMode}（常量名、顺序与官方一致）。
     */
    enum OracleInsertMode {
        CONVENTIONAL,
        APPEND_VALUES
    }

    /**
     * 镜像 {@code org.apache.seatunnel.connectors.seatunnel.jdbc.internal.dialect.dialectenum.FieldIdeEnum}。
     */
    enum FieldIdeEnum {
        ORIGINAL("original"),
        UPPERCASE("uppercase"),
        LOWERCASE("lowercase");

        private final String value;

        FieldIdeEnum(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * 镜像 {@code org.apache.seatunnel.connectors.seatunnel.jdbc.config.JdbcSourceTableConfig}：
     * 属性名、属性类型与 Jackson 注解与官方一致，使 table_list 的转换（含失败）行为相同。
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class JdbcSourceTableConfig {
        @JsonProperty("table_path")
        private String tablePath;

        @JsonProperty("query")
        private String query;

        @JsonProperty("partition_column")
        private String partitionColumn;

        @JsonProperty("partition_num")
        private Integer partitionNumber;

        @JsonProperty("partition_lower_bound")
        private String partitionStart;

        @JsonProperty("partition_upper_bound")
        private String partitionEnd;

        @JsonProperty("use_select_count")
        private Boolean useSelectCount;

        @JsonProperty("skip_analyze")
        private Boolean skipAnalyze;

        @JsonProperty("use_regex")
        private Boolean useRegex;

        public JdbcSourceTableConfig() {
        }

        public String getTablePath() {
            return tablePath;
        }

        public void setTablePath(String tablePath) {
            this.tablePath = tablePath;
        }

        public String getQuery() {
            return query;
        }

        public void setQuery(String query) {
            this.query = query;
        }

        public String getPartitionColumn() {
            return partitionColumn;
        }

        public void setPartitionColumn(String partitionColumn) {
            this.partitionColumn = partitionColumn;
        }

        public Integer getPartitionNumber() {
            return partitionNumber;
        }

        public void setPartitionNumber(Integer partitionNumber) {
            this.partitionNumber = partitionNumber;
        }

        public String getPartitionStart() {
            return partitionStart;
        }

        public void setPartitionStart(String partitionStart) {
            this.partitionStart = partitionStart;
        }

        public String getPartitionEnd() {
            return partitionEnd;
        }

        public void setPartitionEnd(String partitionEnd) {
            this.partitionEnd = partitionEnd;
        }

        public Boolean getUseSelectCount() {
            return useSelectCount;
        }

        public void setUseSelectCount(Boolean useSelectCount) {
            this.useSelectCount = useSelectCount;
        }

        public Boolean getSkipAnalyze() {
            return skipAnalyze;
        }

        public void setSkipAnalyze(Boolean skipAnalyze) {
            this.skipAnalyze = skipAnalyze;
        }

        public Boolean getUseRegex() {
            return useRegex;
        }

        public void setUseRegex(Boolean useRegex) {
            this.useRegex = useRegex;
        }
    }
}
