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
 * 数据源字段配置 (Datasource Fields Configuration)
 *
 * 职责:
 * 定义了平台支持的每种数据源类型（如 MySQL, Oracle, Hive, TDengine 等）需要显示的表单字段、占位符、必填规则以及默认值。
 *
 * ---------------------------------------------------------------------------
 * 【如何添加新的数据源？】
 *
 * 步骤 1: 确定数据源所属类别。
 *         - 如果是标准关系型数据库（有 IP、端口、账号、密码、库名等）：
 *           直接在 `datasourceFieldsConfig` 对应分类下，调用 `standardRelationalConfig('你的数据源Type', { ...options })` 即可。
 *         - 如果是非常规数据源（例如需要特殊的认证方式、特定参数）：
 *           通过 `withDefaults([ ...你的自定义字段数组 ], { 你的默认值映射 })` 进行定义。
 *
 * 步骤 2: 编写配置项。
 *
 * 示例 1: 添加一个新的关系型数据库 (例如 PostgreSQL)
 * ```javascript
 * PostgreSQL: standardRelationalConfig('PostgreSQL', {
 *   hasSid: true,     // 是否需要展示 '模式名称 (sid)' 字段
 *   hasDbName: true,  // 是否需要展示 '数据库名称 (dbname)' 字段
 *   hasSsl: false,    // 是否支持 SSL 认证
 *   defaults: {       // [重要] 默认值映射，这些值会在新增数据源时自动填充到输入框中
 *     ip: 'localhost',
 *     port: '5432',
 *     username: 'postgres',
 *     dbname: 'postgres',
 *     sid: 'public'
 *   }
 * })
 * ```
 *
 * 示例 2: 添加一个自定义字段结构的数据源 (例如 InfluxDB)
 * ```javascript
 * InfluxDB: withDefaults([
 *   ...baseFields,      // 数据源名称（基础字段）
 *   ...ipPortFields,    // IP 和 端口字段
 *   {
 *     key: 'username',
 *     label: '账号',
 *     prop: 'username',
 *     required: true,
 *     component: 'input',
 *     placeholder: '请输入 MinIO Access Key',
 *     colSpan: 12
 *   },
 *   // ... 其他自定义字段
 *   ...commonConfigFields // 通用配置（状态、描述等）
 * ], {
 *   ip: 'localhost',
 *   port: '9000',
 *   username: 'minioadmin'
 * })
 * ```
 * ---------------------------------------------------------------------------
 */

// 基础字段配置（所有数据源共用）
const baseFields = [
  {
    key: 'datasourceName',
    label: '数据连接名称',
    prop: 'datasourceName',
    required: true,
    component: 'input',
    placeholder: '请输入数据连接名称',
    colSpan: 24
  }
];

// IP 和端口字段
const ipPortFields = [
  {
    key: 'ip',
    label: 'IP',
    prop: 'ip',
    required: true,
    component: 'input',
    placeholder: '请输入IP',
    tip: '数据连接服务器的 IP 地址，支持IPv4',
    colSpan: 12
  },
  {
    key: 'port',
    label: '端口号',
    prop: 'port',
    required: true,
    component: 'input',
    placeholder: '请输入端口号',
    colSpan: 12
  }
];

// 账号密码字段
const authFields = [
  {
    key: 'username',
    label: '账号',
    prop: 'username',
    required: true,
    component: 'input',
    placeholder: '请输入账号',
    tip: '连接数据连接所用的账号，需要具有访问权限',
    colSpan: 12
  },
  {
    key: 'password',
    label: '密码',
    prop: 'password',
    required: true,
    component: 'password',
    placeholder: '请输入密码',
    tip: '对应账号的登录密码，系统会加密存储',
    colSpan: 12
  }
];

// OceanBase 账号由用户直接填写完整登录名。
// 直连 Observer：user@tenant；通过 ODP：user@tenant#cluster。
const oceanBaseAuthFields = authFields.map((field) => {
  if (field.key !== 'username') {
    return { ...field };
  }

  return {
    ...field,
    placeholder: '用户名@租户名 或 用户名@租户名#集群名',
    tip: '请填写完整 OceanBase 账号'
  };
});

// 数据库名称字段
const dbNameField = [
  {
    key: 'dbname',
    label: '数据库名称',
    prop: 'dbname',
    required: true,
    component: 'input',
    placeholder: '请输入数据库名称',
    disabledOnEdit: true,
    colSpan: 12
  }
];

// catalog名称字段
const catalogNameField = [
  {
    key: 'catalogName',
    label: 'catalog名称',
    prop: 'catalogName',
    required: false,
    component: 'input',
    placeholder: '请输入catalog名称',
    disabledOnEdit: true,
    colSpan: 12
  }
];

// SID/模式名称字段
const sidField = [
  {
    key: 'sid',
    label: '模式名称',
    prop: 'sid',
    required: true,
    component: 'input',
    placeholder: '请输入模式名称',
    disabledOnEdit: true,
    colSpan: 12
  }
];

// 通用配置字段（限制操作、状态、描述、）
const commonConfigFields = [
  {
    key: 'allowOperate',
    label: '限制操作',
    prop: 'allowOperate',
    required: false,
    component: 'radio',
    options: [
      { label: '不限制', value: 0 },
      { label: '限制', value: 1 }
    ],
    defaultValue: 0,
    colSpan: 12
  },
  {
    key: 'validFlag',
    label: '状态',
    prop: 'validFlag',
    required: false,
    component: 'dict-radio',
    dictType: 'sys_disable',
    defaultValue: 1,
    colSpan: 12
  },
  {
    key: 'description',
    label: '描述',
    prop: 'description',
    required: false,
    component: 'textarea',
    placeholder: '请输入描述',
    maxlength: 500,
    colSpan: 24
  },
];

//

// ODPS/MaxCompute 不走 IP、端口、账号、密码。
const odpsFields = [
  ...baseFields,
  {
    key: 'dbname',
    label: '项目名称',
    prop: 'dbname',
    required: true,
    component: 'input',
    placeholder: '请输入MaxCompute项目名称',
    disabledOnEdit: true,
    colSpan: 12
  },
  {
    key: 'endpoint',
    label: '接入地址',
    prop: 'endpoint',
    required: true,
    component: 'input',
    placeholder: '请输入EndPoint',
    colSpan: 12
  },
  {
    key: 'accessId',
    label: '密钥标识',
    prop: 'accessId',
    required: true,
    component: 'input',
    placeholder: '请输入阿里云 AccessKey ID',
    colSpan: 12
  },
  {
    key: 'accessKey',
    label: '密钥密码',
    prop: 'accessKey',
    required: true,
    component: 'password',
    placeholder: '请输入阿里云 AccessKey Secret',
    colSpan: 12
  },
  ...commonConfigFields
];

// Hive Kerberos 字段配置
const hiveKerberosFields = [
  {
    key: 'useKerberos',
    label: 'Kerberos 认证',
    prop: 'useKerberos',
    required: false,
    component: 'radio',
    options: [
      { label: '否', value: 0 },
      { label: '是', value: 1 }
    ],
    defaultValue: 0,
    colSpan: 24,
    triggersChildFields: true
  },
  {
    key: 'kerberosConfig.realm',
    label: 'Kerberos 域',
    prop: 'kerberosConfig.realm',
    required: true,
    component: 'input',
    placeholder: '请输入Kerberos域，例：EXAMPLE.COM',
    colSpan: 12,
    showWhen: (form) => form.useKerberos === 1
  },
  {
    key: 'kerberosConfig.kdc',
    label: 'KDC 地址',
    prop: 'kerberosConfig.kdc',
    required: true,
    component: 'input',
    placeholder: '请输入KDC地址，例：kdc01.example.com:88',
    colSpan: 12,
    showWhen: (form) => form.useKerberos === 1
  },
  {
    key: 'kerberosConfig.clientPrincipal',
    label: '客户端 Principal',
    prop: 'kerberosConfig.clientPrincipal',
    required: true,
    component: 'input',
    placeholder: '请输入客户端Principal，例：user@EXAMPLE.COM',
    colSpan: 12,
    showWhen: (form) => form.useKerberos === 1
  },
  {
    key: 'kerberosConfig.keytabPath',
    label: 'Keytab 文件路径',
    prop: 'kerberosConfig.keytabPath',
    required: true,
    component: 'input',
    placeholder: '请输入文件路径，例：xxx.keytab',
    colSpan: 12,
    showWhen: (form) => form.useKerberos === 1
  },
  {
    key: 'kerberosConfig.principal',
    label: '服务 Principal',
    prop: 'kerberosConfig.principal',
    required: true,
    component: 'input',
    placeholder: '请输入服务Principal，例：hive/host@EXAMPLE.COM',
    colSpan: 12,
    showWhen: (form) => form.useKerberos === 1
  }
];

// SSL 认证字段配置
const sslFieldsConfig = {
  MySql: [
    {
      key: 'sslConfig.trustCertificateKeyStoreUrl',
      label: '信任证书路径',
      prop: 'sslConfig.trustCertificateKeyStoreUrl',
      required: true,
      component: 'input',
      placeholder: '请输入信任证书路径',
      colSpan: 12
    },
    {
      key: 'sslConfig.trustCertificateKeyStorePassword',
      label: '信任证书密码',
      prop: 'sslConfig.trustCertificateKeyStorePassword',
      required: true,
      component: 'password',
      placeholder: '请输入信任证书密码',
      colSpan: 12
    }
  ],
  SQL_Server: [
    {
      key: 'sslConfig.trustStore',
      label: '信任证书路径',
      prop: 'sslConfig.trustStore',
      required: true,
      component: 'input',
      placeholder: '请输入信任证书路径',
      colSpan: 12
    },
    {
      key: 'sslConfig.trustStorePassword',
      label: '信任证书密码',
      prop: 'sslConfig.trustStorePassword',
      required: true,
      component: 'password',
      placeholder: '请输入信任证书密码',
      colSpan: 12
    }
  ],
  DM8: [
    {
      key: 'sslConfig.sslFilesPath',
      label: 'SSL 目录',
      prop: 'sslConfig.sslFilesPath',
      required: true,
      component: 'input',
      placeholder: '请输入SSL目录',
      tip: '低版本jdk请使用jks格式并指定.keystore.jks',
      colSpan: 12
    },
    {
      key: 'sslConfig.sslKeystorePass',
      label: 'SSL 验证密码',
      prop: 'sslConfig.sslKeystorePass',
      required: true,
      component: 'password',
      placeholder: '请输入SSL验证密码',
      colSpan: 12
    }
  ]
};

// 生成 SSL 字段配置
const generateSslFields = (type) => {
  return [
    {
      key: 'useSSL',
      label: 'SSL 认证',
      prop: 'useSSL',
      required: false,
      component: 'radio',
      options: [
        { label: '否', value: 0 },
        { label: '是', value: 1 }
      ],
      defaultValue: 0,
      colSpan: 24,
      triggersChildFields: true
    },
    ...(sslFieldsConfig[type] || []).map(field => ({
      ...field,
      showWhen: (form) => form.useSSL === 1
    }))
  ];
};

// 为字段列表添加默认值
const withDefaults = (fields, defaults = {}) => {
  return fields.map(field => {
    if (defaults[field.key] !== undefined && field.defaultValue === undefined) {
      return { ...field, defaultValue: defaults[field.key] };
    }
    return field;
  });
};

// 标准关系型数据库配置
const standardRelationalConfig = (type, options = {}) => {
  const { hasSid = false, hasSsl = false, hasDbName = true, defaults = {} } = options;
  const fields = [...baseFields, ...ipPortFields];

  // Hive 特殊处理
  if (type === 'Hive') {
    fields.push(...hiveKerberosFields);
    // 只有非 Kerberos 模式才显示账号密码
    fields.push(...authFields.map(field => ({
      ...field,
      showWhen: (form) => form.useKerberos !== 1
    })));
  } else if (type === 'StarRocks') {
    authFields[1]['required'] = false;
    fields.push(...authFields);
  } else {
    fields.push(...authFields);
  }

  if (hasDbName) {
    fields.push(...dbNameField);
  }

  if (hasSid) {
    fields.push(['Oracle', 'Oracle11'].includes(type)
      ? { ...sidField[0], label: '服务名', placeholder: '请输入服务名' }
      : sidField[0]);
  }

  if (hasSsl) {
    fields.push(...generateSslFields(type));
  }

  fields.push(...commonConfigFields);
  return withDefaults(fields, defaults);
};

// 数据源字段配置
export const datasourceFieldsConfig = {
  // 关系型数据库
  MySql: standardRelationalConfig('MySql', {
    hasDbName: true,
    hasSsl: true,
    defaults: { ip: 'localhost', port: '3306', username: 'root' }
  }),
  Oracle: standardRelationalConfig('Oracle', {
    hasSid: true,
    hasDbName: true,
    defaults: { ip: 'localhost', port: '1521', username: 'system', sid: 'orcl' }
  }),
  Oracle11: standardRelationalConfig('Oracle11', {
    hasSid: true,
    hasDbName: true,
    defaults: { ip: 'localhost', port: '1521', username: 'system', sid: 'orcl' }
  }),
  PostgreSQL: standardRelationalConfig('PostgreSQL', {
    hasSid: true,
    hasDbName: true,
    defaults: { ip: 'localhost', port: '5432', username: 'postgres', dbname: 'postgres', sid: 'public' }
  }),
  SQL_Server: standardRelationalConfig('SQL_Server', {
    hasSid: true,
    hasDbName: true,
    hasSsl: true,
    defaults: { ip: 'localhost', port: '1433', username: 'sa', dbname: 'master', sid: 'dbo' }
  }),
  SQL_Server2008: standardRelationalConfig('SQL_Server2008', {
    hasSid: true,
    hasDbName: true,
    defaults: { ip: 'localhost', port: '1433', username: 'sa', dbname: 'master', sid: 'dbo' }
  }),
  DB2: standardRelationalConfig('DB2', {
    hasSid: true,
    hasDbName: true,
    defaults: { ip: 'localhost', port: '50000', username: 'db2inst1' }
  }),
  openGauss: standardRelationalConfig('openGauss', { hasSid: true, hasDbName: true }),
  GaussDB: standardRelationalConfig('GaussDB', { hasSid: true, hasDbName: true }),

    StarRocks: withDefaults([
    ...baseFields,
    ...ipPortFields,
    {
      key: 'username',
      label: '账号',
      prop: 'username',
      required: true,
      component: 'input',
      placeholder: '请输入账号',
      tip: '连接数据连接所用的账号，需要具有访问权限',
      colSpan: 12
    },
    {
      key: 'password',
      label: '密码',
      prop: 'password',
      required: false,
      component: 'password',
      placeholder: '请输入密码',
      tip: '对应账号的登录密码，系统会加密存储',
      colSpan: 12
    },
    ...catalogNameField,
    ...dbNameField,
    {
      key: 'feHttpPort',
      label: 'FE HTTP 端口',
      prop: 'feHttpPort',
      component: 'input',
      placeholder: '离线集成需要填写 FE HTTP 端口',
      tip: 'StarRocks 离线读取和 Stream Load 使用的 FE HTTP 端口',
      colSpan: 12
    },
    ...commonConfigFields
    ], { ip: 'localhost', port: '9030', username: 'root' }),

  // 国产数据库
  DM8: standardRelationalConfig('DM8', {
    hasDbName: true,
    hasSsl: true,
    defaults: { ip: 'localhost', port: '5236', username: 'SYSDBA' }
  }),
  Kingbase8: standardRelationalConfig('Kingbase8', {
    hasSid: true,
    hasDbName: true,
    defaults: { ip: 'localhost', port: '54321', username: 'SYSTEM', dbname: 'TEST', sid: 'public' }
  }),
  GBase: standardRelationalConfig('GBase', {
    hasDbName: true,
    defaults: { ip: 'localhost', port: '5258', username: 'gbase' }
  }),
  OSCAR: standardRelationalConfig('OSCAR', {
    hasSid: true,
    hasDbName: true,
    defaults: { ip: 'localhost', port: '2003', username: 'SYSDBA', dbname: 'OSRDB' }
  }),
  GBase8c: standardRelationalConfig('GBase8c', { hasSid: true, hasDbName: true }),
  HighGo: standardRelationalConfig('HighGo', {
    hasSid: true,
    hasDbName: true,
    defaults: { ip: 'localhost', port: '5866', sid: 'public' }
  }),
    OCEANBASE: withDefaults([
    ...baseFields,
    ...ipPortFields,
    ...oceanBaseAuthFields,
    {
      key: 'dbname',
      label: '数据库名称',
      prop: 'dbname',
      required: true,
      component: 'input',
      placeholder: '请输入数据库名称',
      colSpan: 12
    },
    ...commonConfigFields
  ], { ip: 'localhost', port: '2883', username: 'root@sys' }),
  OCEANBASE_ORACLE: withDefaults([
    ...baseFields,
    ...ipPortFields,
    ...oceanBaseAuthFields,
    {
      key: 'dbname',
      label: 'Schema',
      prop: 'dbname',
      required: true,
      component: 'input',
      placeholder: '请输入 Schema',
      colSpan: 12
    },
    ...commonConfigFields
  ], { ip: 'localhost', port: '2883', username: 'root@sys' }),

  // 大数据/数仓
  Hive: standardRelationalConfig('Hive', {
    hasDbName: true,
    defaults: { ip: 'localhost', port: '10000', username: 'hive', dbname: 'default' }
  }),
  ClickHouse: withDefaults([
    ...baseFields,
    ...ipPortFields,
    ...authFields,
    ...dbNameField,
    {
      key: 'protocol',
      label: '连接模式',
      prop: 'protocol',
      required: true,
      component: 'radio',
      options: [
        { label: 'HTTP', value: 'HTTP' },
        { label: 'NATIVE', value: 'NATIVE' }
      ],
      defaultValue: 'HTTP',
      colSpan: 12
    },
    ...commonConfigFields
  ], { ip: 'localhost', port: '8123', username: 'default', dbname: 'default' }),
  Doris: withDefaults([
    ...baseFields,
    ...ipPortFields,
    ...authFields,
    ...dbNameField,
    {
      key: 'feHttpPort',
      label: 'FE HTTP 端口',
      prop: 'feHttpPort',
      // Doris Stream Load 使用 FE HTTP 地址，基础管理和数据研发共用此配置，必须填写。
      required: true,
      component: 'input',
      placeholder: '请输入FE HTTP端口',
      colSpan: 12
    },
    ...commonConfigFields
  ], { ip: 'localhost', port: '9030', username: 'root' }),

  // 计算引擎和其他类型
  ODPS: odpsFields,
  TDengine: standardRelationalConfig('TDengine', {
    hasDbName: true,
    defaults: { ip: 'localhost', port: '6041', username: 'root' }
  }),
  InfluxDB: withDefaults([
    ...baseFields,
    ...ipPortFields,
    {
      key: 'username',
      label: '组织（Org）',
      prop: 'username',
      required: true,
      component: 'input',
      placeholder: '请输入 InfluxDB Org',
      colSpan: 12
    },
    {
      key: 'password',
      label: 'Token',
      prop: 'password',
      required: true,
      component: 'password',
      placeholder: '请输入 InfluxDB Token',
      colSpan: 12
    },
    {
      key: 'dbname',
      label: 'Bucket',
      prop: 'dbname',
      required: true,
      component: 'input',
      placeholder: '请输入 InfluxDB Bucket',
      disabledOnEdit: true,
      colSpan: 12
    },
    ...commonConfigFields
  ], { ip: 'localhost', port: '8086' }),
  Phoenix: standardRelationalConfig('Phoenix', {
    hasDbName: true,
    defaults: { ip: 'localhost', port: '2181' }
  })
};

// 获取指定数据源类型的字段配置
export function getDatasourceFields(type) {
  return datasourceFieldsConfig[type] || standardRelationalConfig(type, { hasDbName: true });
}
