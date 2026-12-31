/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

/**
 * 数据源类型
 * key: 数据源类型标识跟config关联 不要改...
 * label: 数据源类型名称 用于展示
 * value: 数据源类型标识 用于传给后端
 * description: 数据源描述 用于卡片展示
 * category: 数据源分类 用于分类展示
 */
// 合并后的数据源配置：包含分类信息和具体数据源类型
export const DatasourceConfig = [
    {
        key: 'relational',
        label: '关系型数据库',
        icon: 'datasource/db/relational.svg',
        types: {
            MySql: { key: 'MySql', label: 'MySQL', value: 'MySql', type: 'primary', description: '常用开源关系型数据库，适用于业务系统数据接入。', category: 'relational', icon: 'datasource/db/type/MySQL.svg', canDiagnose: true },
            Oracle: { key: 'Oracle', label: 'Oracle', value: 'Oracle', type: 'primary', description: '企业级关系型数据库，适用于核心业务数据接入。', category: 'relational', icon: 'datasource/db/type/Oracle.svg', canDiagnose: true },
            Oracle11: { key: 'Oracle11', label: 'Oracle11', value: 'Oracle11', type: 'primary', description: 'Oracle 11g 版本数据库，适用于历史系统数据接入。', category: 'relational', icon: 'datasource/db/type/Oracle.svg', canDiagnose: true },
            PostgreSQL: { key: 'PostgreSQL', label: 'PostgreSQL', value: 'PostgreSQL', type: 'primary', description: '开源关系型数据库，适用于业务库与分析场景。', category: 'relational', icon: 'datasource/db/type/postgresql.svg', tagType: 'info', canDiagnose: true },
            SQL_Server: { key: 'SQL_Server', label: 'SQL Server', value: 'SQL_Server', type: 'info', description: 'Microsoft SQL Server 数据库，适用于企业业务系统。', category: 'relational', icon: 'datasource/db/type/sqlserver.svg', canDiagnose: true },
            SQL_Server2008: {
                key: 'SQL_Server2008',
                label: 'SQL Server 2008',
                value: 'SQL_Server2008',
                type: 'info',
                description: 'SQL Server 2008 版本数据库，适用于旧系统兼容接入。',
                category: 'relational',
                icon: 'datasource/db/type/sqlserver.svg',
                canDiagnose: true
            },
            DB2: { key: 'DB2', label: 'DB2', value: 'DB2', type: 'primary', description: 'IBM DB2 关系型数据库，适用于企业级业务数据接入。', category: 'relational', icon: 'datasource/db/type/db2.svg', tagType: 'info' },
            DM8: { key: 'DM8', label: 'DM8', value: 'DM8', type: 'info', description: '达梦数据库，适用于国产化业务系统数据接入。', category: 'relational', icon: 'datasource/db/type/DM8.svg' },
            Kingbase8: { key: 'Kingbase8', label: 'Kingbase8', value: 'Kingbase8', type: 'info', description: '人大金仓数据库，适用于国产化数据库场景。', category: 'relational', icon: 'datasource/db/type/Kingbase8.svg', tagType: 'info' },
            GBase: { key: 'GBase', label: 'GBase', value: 'GBase', type: 'primary', description: '南大通用数据库，适用于国产数据库数据接入。', category: 'relational', icon: 'datasource/db/type/GBase.svg', tagType: 'info' },
            GBase8a: { key: 'GBase8a', label: 'GBase 8a', value: 'GBase8a', type: 'primary', description: '南大通用分析型数据库，兼容 MySQL 协议，适用于海量数据分析场景。', category: 'relational', icon: 'datasource/db/type/GBase.svg', tagType: 'info' },
            OSCAR: { key: 'OSCAR', label: 'OSCAR', value: 'OSCAR', type: 'primary', description: '神通数据库，适用于国产化业务系统接入。', category: 'relational', icon: 'datasource/db/type/oscar.svg', tagType: 'info' },
            OCEAN_BASE: { key: 'OCEAN_BASE', label: 'OceanBase（MySQL模式）', value: 'OCEANBASE', type: 'primary', description: 'OceanBase MySQL 兼容租户。', category: 'relational', icon: 'datasource/db/type/OceanBase.svg', tagType: 'info' },
            OCEAN_BASE_ORACLE: { key: 'OCEAN_BASE_ORACLE', label: 'OceanBase（Oracle模式）', value: 'OCEANBASE_ORACLE', type: 'primary', description: 'OceanBase Oracle 兼容租户。', category: 'relational', icon: 'datasource/db/type/OceanBase.svg', tagType: 'info' },
            TIDB: { key: 'TIDB', label: 'TIDB', value: 'TIDB', type: 'primary', description: '分布式关系型数据库，支撑实时采集、离线计算与数据治理各类任务。', category: 'relational', icon: 'datasource/db/type/tidb.svg', tagType: 'info' },
            OPEN_GAUSS: { key: 'openGauss', label: 'openGauss', value: 'openGauss', type: 'primary', description: '开源企业级关系型数据库，适用于业务系统与分析场景。', category: 'relational', icon: 'datasource/db/type/openGauss.svg', canDiagnose: true },
            GBASE8C: { key: 'GBase8c', label: 'GBase 8c', value: 'GBase 8c', type: 'primary', description: '分布式关系型数据库，适用于企业级业务与数据分析。', category: 'relational', icon: 'datasource/db/type/GBase8c.svg', canDiagnose: true },
            GAUSS_DB: { key: 'GaussDB', label: 'GaussDB', value: 'GaussDB', type: 'primary', description: '分布式数据仓库，适用于海量数据分析与数仓场景。', category: 'relational', icon: 'datasource/db/type/GaussDB.png', canDiagnose: true },
            HIGHGO: { key: 'HighGo', label: '瀚高数据库', value: 'HighGo', type: 'primary', description: '瀚高国产关系型数据库，按 PostgreSQL 兼容模式接入。', category: 'relational', icon: 'datasource/db/type/HighGo.png', tagType: 'info', canDiagnose: true },
            SAP_HANA: { key: 'SAP-HANA', label: 'SAP HANA', value: 'SAP-HANA', type: 'primary', description: 'SAP 内存列式数据库，适用于 SAP ERP、S/4HANA 及企业实时数仓业务接入。', category: 'relational', icon: 'datasource/db/type/saphana.svg', tagType: 'info', canDiagnose: true },
            // MariaDB: {key: 'MariaDB', label: 'MariaDB', value: 'MariaDB', type: 'primary', description: 'MySQL 分支开源关系型数据库，中小型业务、网站系统广泛部署。', category: 'relational', icon: 'datasource/db/type/MariaDB.svg', tagType: 'info' },
        }
    },
    {
        key: 'analytics',
        label: '分析型数据库 / 数据仓库',
        icon: 'datasource/db/bigdata.svg',
        types: {
            Doris: { key: 'Doris', label: 'Doris', value: 'Doris', type: 'info', description: '实时分析型数据库，适用于高性能 OLAP 查询。', category: 'analytics', icon: 'datasource/db/type/Doris.svg', canDiagnose: true },
            ClickHouse: { key: 'ClickHouse', label: 'ClickHouse', value: 'ClickHouse', type: 'primary', description: '列式分析数据库，适用于大规模明细数据分析。', category: 'analytics', icon: 'datasource/db/type/clickhouse.svg', canDiagnose: true },
            Hive: { key: 'Hive', label: 'Hive', value: 'Hive', type: 'warning', description: '大数据离线数仓，适用于海量数据查询与分析。', category: 'analytics', icon: 'datasource/db/type/Hive.svg', tagType: 'warning', canDiagnose: true },
            ODPS: { key: 'ODPS', label: 'ODPS', value: 'ODPS', type: 'primary', description: '阿里云大数据计算服务，适用于云上数仓数据接入。', category: 'analytics', icon: 'datasource/db/type/odps.svg', tagType: 'success', canDiagnose: true },
            Phoenix: { key: 'Phoenix', label: 'Phoenix', value: 'Phoenix', type: 'primary', description: '基于 HBase 的 SQL 引擎，适用于大数据查询场景。', category: 'analytics', icon: 'datasource/db/type/phoenix.svg', tagType: 'success', canDiagnose: true },
            StarRocks: { key: 'StarRocks', label: 'StarRocks', value: 'StarRocks', type: 'primary', description: 'StarRocks 新一代极速全场景 MPP 分析型数据库，适用于实时数仓与大数据分析场景。', category: 'analytics', icon: 'datasource/db/type/starrocks.svg', tagType: 'info', canDiagnose: true },
            // PRESTO: {key: 'PRESTO', label: 'PRESTO', value: 'PRESTO', type: 'primary', description: '分布式联邦查询引擎，可跨MySQL/Hive/CK等多数据源关联查询，数据中台异构查询通用组件。', category: 'analytics', icon: 'datasource/db/type/Presto.svg', tagType: 'info'
            // }
        }
    },
    {
        key: 'timeseries',
        label: '时序数据库',
        icon: 'datasource/db/tdengine.svg',
        types: {
            TDengine: { key: 'TDengine', label: 'TDengine', value: 'TDengine', type: 'warning', description: '时序数据库，适用于物联网和监控数据接入。', category: 'timeseries', icon: 'datasource/db/type/TDengine.svg', tagType: 'info', canDiagnose: true },
            InfluxDB: {key: 'InfluxDB', label: 'InfluxDB', value: 'InfluxDB', type: 'primary', description: '全球最通用时序数据库，生态完善，适配运维监控、IoT设备采集场景。', category: 'timeseries', icon: 'datasource/db/type/influxdb.svg', tagType: 'info'}
        }
    }
];

// 从 DatasourceConfig 生成旧的 DatasourceCategories（保持向后兼容）
export const DatasourceCategories = DatasourceConfig.map(({ key, label, icon }) => ({ key, label, icon }));

// 从 DatasourceConfig 生成旧的 DatasourceTypesByCategory（保持向后兼容）
const DatasourceTypesByCategory = {};
DatasourceConfig.forEach(({ key, types }) => {
    DatasourceTypesByCategory[key] = types;
});
export { DatasourceTypesByCategory };

// 将配置扁平化，保持向后兼容（只包含真实的数据源，不包含重复别名）
const flattenDatasourceTypes = (config) => {
    const result = {};
    config.forEach(({ types }) => {
        Object.assign(result, types);
    });
    return result;
};

export const DatasourceTypes = flattenDatasourceTypes(DatasourceConfig);

// 向后兼容：别名只用于查找功能，不添加到 DatasourceTypes 中（避免重复显示）
// 从 DatasourceConfig 构建一个完整的查找表，包含所有别名
const buildTypeMap = () => {
    const typeMap = {};

    // 先添加标准类型
    DatasourceConfig.forEach(category => {
        Object.entries(category.types).forEach(([key, config]) => {
            typeMap[key.toUpperCase()] = config;
            // 同时也用 value（转为大写）作为 key，以便支持通过 value 查找
            if (config.value) {
                typeMap[config.value.toUpperCase()] = config;
            }
        });
    });

    // 添加向后兼容的别名（只用于查找，不会导致显示重复）
    // 格式：别名 -> 真实 key
    const aliasMappings = [
        ['PHOENIX', 'Phoenix'],
        ['DM', 'DM8'],
        ['TD', 'TDengine'],
        ['SQLERVER', 'SQL_Server'],
        ['SQLSERVER', 'SQL_Server'],
        ['KINGBASE', 'Kingbase8'],
    ];

    // 为别名建立映射
    aliasMappings.forEach(([aliasKey, targetKey]) => {
        const targetConfig = typeMap[targetKey.toUpperCase()];
        if (targetConfig) {
            typeMap[aliasKey.toUpperCase()] = targetConfig;
        }
    });

    return typeMap;
};

const TYPE_MAP = buildTypeMap();

/**
 * 判断数据源类型是否支持新的诊断接口
 * @param {string} type 数据源类型标识
 * @returns {boolean}
 */
export const isDatasourceSupportDiagnosis = (type) => {
    if (!type) return false;
    const str = String(type).toUpperCase();
    
    // 优先尝试完全匹配
    let config = TYPE_MAP[str];

    // 模糊匹配（向下兼容部分特殊的类型别名）
    if (!config) {
        const sortedKeys = Object.keys(TYPE_MAP).sort((a, b) => b.length - a.length);
        const matchKey = sortedKeys.find(key => str.includes(key));
        if (matchKey) {
            config = TYPE_MAP[matchKey];
        }
    }

    return Boolean(config && config.canDiagnose);
};

/**
 * 获取分类图标
 * @param {string} iconPath 图标路径
 * @returns {string} 图标URL
 */
const datasourceAssets = {
    ...import.meta.glob("../../assets/common/icons/datasource/**/*.{svg,png}", { eager: true, import: "default" }),
    ...import.meta.glob("../../assets/common/images/datasource/**/*.{svg,png}", { eager: true, import: "default" })
};

const resolveDatasourceAsset = (iconPath) => {
    const assetType = /\.(png|jpe?g|gif|webp)$/i.test(iconPath) ? "images" : "icons";
    return datasourceAssets[`../../assets/common/${assetType}/${iconPath}`] || "";
};

export const getCategoryIcon = (iconPath) => {
    if (!iconPath) return "";
    return resolveDatasourceAsset(iconPath);
};

/**
 * 获取数据源图标
 * @param {string} type 数据源类型
 * @returns {string} 图标URL
 */
export const getDatasourceIcon = (type) => {
    if (!type) return "";
    const str = String(type).toUpperCase();

    // 1. 尝试完全匹配
    let config = TYPE_MAP[str];

    // 2. 如果没有完全匹配，尝试模糊匹配 (判断是否包含关键字)
    if (!config) {
        // 按关键字长度降序排序，优先匹配长关键字（如 SQLSERVER 优先于 SQL）
        const sortedKeys = Object.keys(TYPE_MAP).sort((a, b) => b.length - a.length);
        const matchKey = sortedKeys.find(key => str.includes(key));
        if (matchKey) {
            config = TYPE_MAP[matchKey];
        }
    }

    if (!config || !config.icon) return "";

    return resolveDatasourceAsset(config.icon);
};

/**
 * 获取数据源标签类型
 * @param {string} type 数据源类型
 * @returns {string} 标签类型 (info, warning, success, etc.)
 */
export const getDatasourceTagType = (type) => {
    if (!type) return "success"; // 默认返回 success
    const key = type.toUpperCase();
    const config = TYPE_MAP[key];
    return (config && config.tagType) || "success";
};

/**
 * 数据源类型配置
 * key: 数据源类型标识
 * value: 1正常 2禁用 3隐藏
 */
const globalConfig = {
    InfluxDB: 3,
    // GBase 8a 暂仅在整库实时同步新增弹窗开放
    GBase8a: 3,
};
export const config = {
    datasource: {
        ...globalConfig,
        InfluxDB: 1
    },
    // 数据集成任务新增弹窗的类型口径: 仅集成侧额外隐藏 OceanBase（Oracle模式）
    dppIntegrationTask: {
        ...globalConfig,
        OCEAN_BASE_ORACLE: 3
    },
    // 整库实时同步新增弹窗: 单独放开 GBase 8a
    dppRealtimeSyncTask: {
        ...globalConfig,
        OCEAN_BASE_ORACLE: 3,
        GBase8a: 1
    },
    daAsset: {
        Phoenix: 2,
        ...globalConfig,
        ClickHouse: 1
    },
    daAssetUnstructured: {
        Oracle11: 3,
        MySql: 3,
        Oracle: 3,
        PostgreSQL: 3,
        SQL_Server2008: 3,
        SQL_Server: 3,
        DM8: 3,
        Kingbase8: 3,
        OSCAR: 3,
        DB2: 3,
        Hive: 3,
        ClickHouse: 3,
        Doris: 3,
        Phoenix: 3,
        ...globalConfig
    },
    daDataQuery: {
        Phoenix: 3,
        ...globalConfig
    },
    daDiscovery: {
        OSCAR: 2,
        DB2: 2,
        Hive: 2,
        ClickHouse: 2,
        Phoenix: 2,
        ...globalConfig
    },
    // 物化表 逻辑模型的东西
    dpModel: {
        // 时序数据库（隐藏）
        TDengine: 3,
        ...globalConfig
    },

    daQuality: {
        // 时序数据库（隐藏）
        TDengine: 3,
        ...globalConfig
    },
    dppIntegratioTaskInSPARK: {
        Phoenix: 2,
        Hive: 3,
        TDengine: 3,
        ...globalConfig
    },
    dppIntegratioTaskOutSPARK: {
        Phoenix: 2,
        TDengine: 3,
        ...globalConfig
    },
    dppIntegratioTaskOdpsInSPARK: {
        MySql: 3,
        Oracle: 3,
        Oracle11: 3,
        PostgreSQL: 3,
        SQL_Server: 3,
        SQL_Server2008: 3,
        DB2: 3,
        DM8: 3,
        Kingbase8: 3,
        GBase: 3,
        OSCAR: 3,
        Hive: 3,
        ClickHouse: 3,
        Doris: 3,
        TDengine: 3,
        Phoenix: 3,
        ...globalConfig
    },
    dppIntegratioTaskOdpsOutSPARK: {
        MySql: 3,
        Oracle: 3,
        Oracle11: 3,
        PostgreSQL: 3,
        SQL_Server: 3,
        SQL_Server2008: 3,
        DB2: 3,
        DM8: 3,
        Kingbase8: 3,
        GBase: 3,
        OSCAR: 3,
        Hive: 3,
        ClickHouse: 3,
        Doris: 3,
        TDengine: 3,
        Phoenix: 3,
        ...globalConfig
    },
    dppIntegratioTaskInFLINK: {
        SQL_Server2008: 2,
        OSCAR: 2,
        DB2: 2,
        Hive: 2,
        ClickHouse: 2,
        Doris: 2,
        Phoenix: 2,
        ...globalConfig
    },
    dppIntegratioTaskOutFLINK: {
        SQL_Server2008: 2,
        OSCAR: 2,
        DB2: 2,
        Hive: 2,
        ClickHouse: 2,
        // 实时数据集成已支持 Doris Flink Connector 输出，放开表输出组件的数据源选择。
        Doris: 1,
        Phoenix: 2,
        ...globalConfig
    },
    dsApi: {
        // 时序数据库（隐藏）
        TDengine: 3,
        ...globalConfig
    },
    dppIntegratioTaskInTDengine: {
        MySql: 3,
        DM8: 3,
        Oracle: 3,
        Oracle11: 3,
        Kingbase8: 3,
        SQL_Server: 3,
        SQL_Server2008: 3,
        Hive: 3,
        Doris: 3,
        Phoenix: 3,
        PostgreSQL: 3,
        ClickHouse: 3,
        DB2: 3,
        OSCAR: 3,
        InfluxDB: 3
    },
    mcStructuredTask: {
        ...globalConfig,
        ClickHouse: 3,
        ODPS: 3,
        Phoenix: 3,
        TDengine: 1
    },
    mcStructuredTaskFile: {
        MySql: 3,
        Oracle: 3,
        Oracle11: 3,
        PostgreSQL: 3,
        SQL_Server: 3,
        SQL_Server2008: 3,
        DB2: 3,
        DM8: 3,
        Kingbase8: 3,
        GBase: 3,
        OSCAR: 3,
        Hive: 3,
        ClickHouse: 3,
        Doris: 3,
        ODPS: 3,
        TDengine: 3,
        Phoenix: 3,
        ...globalConfig
    },
    dmSqlParse: {
        MySql: 1,
        Oracle: 1,
        Oracle11: 1,
        PostgreSQL: 1,
        DB2: 1,
        DM8: 1,
        Kingbase8: 1,
        GBase: 1,
        OSCAR: 1,
        OCEAN_BASE: 1,
        Doris: 1,
        Hive: 1,
        Phoenix: 1,

        SQL_Server: 3,
        SQL_Server2008: 3,
        OCEAN_BASE_ORACLE: 3,
        TIDB: 3,
        openGauss: 3,
        GBase8c: 3,
        GaussDB: 3,
        HighGo: 3,
        ClickHouse: 3,
        ODPS: 3,
        StarRocks: 3,
        'SAP-HANA': 3,
        TDengine: 3,
        ...globalConfig
    }
};

