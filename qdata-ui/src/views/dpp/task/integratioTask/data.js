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
 * 使用说明：
 *
 * 1. 组件配置结构：
 *    每个组件对象包含以下关键字段：
 *    - label: 组件显示名称
 *    - key: 组件唯一标识
 *    - componentType: 组件类型标识（用于校验和渲染）
 *    - form: 组件配置表单路径
 *    - defaultParams: 组件默认参数
 *    - needValidate: 是否需要校验（布尔值，新增字段）
 *    - validate: 校验函数，接收 taskParams 参数，返回 true 表示校验失败
 *    - connectionRule: 连接规则配置（对象类型，用于控制组件间的连接关系）
 *      * targetOnlyFromInput: 布尔值，true 表示该组件只能被输入组件(type=1)连接
 *      * sourceOnlyToOutput: 布尔值，true 表示该组件只能连接到输出组件(type=2)
 *      * maxInputConnections: 数字，表示该组件最多允许的输入连接数
 *      * allowOutputAsSource: 布尔值，true 表示允许输出组件(type=2)连接到该组件
 *
 * 2. 添加新组件校验规则：
 *    在组件配置对象中添加：
 *    needValidate: true,
 *    validate: (taskParams) => !taskParams.requiredField
 *    校验函数返回 true 表示校验不通过，会触发错误提示
 *
 * 3. 添加新组件连接规则：
 *    在组件配置对象中添加：
 *    connectionRule: {
 *        targetOnlyFromInput: true,  // 只能被输入组件连接
 *        sourceOnlyToOutput: true,   // 只能连接到输出组件
 *    }
 *    连接规则会在组件连线时自动生效，不满足规则的连接会被拒绝并提示错误
 *
 * 4. 内置函数：
 *    - getComponentIcon(componentType): 根据组件类型获取图标
 *    - getComponentDefaultParams(componentType): 根据组件类型获取默认参数
 *    - getComponentValidator(componentType): 根据组件类型获取校验函数
 *    - getComponentConnectionRule(componentType): 根据组件类型获取连接规则配置
 *    - validateConnection(source, target): 验证组件连接是否合法，返回校验结果对象
 *
 * 5. 校验逻辑流程：
 *    opBase.js 中的 validateGraph 函数会调用 getComponentValidator 获取校验器，
 *    只有当组件配置了 needValidate: true 时才会进行自定义校验
 *
 * 6. 连接规则生效流程：
 *    edit/index.vue 中的 handleEdgeConnected 函数会在每次连线时调用 validateConnection，
 *    该函数会执行所有连接校验规则，包括基础规则和配置化的连接规则，不符合规则的连接会被自动移除
 */

// treeData.js
export const treeData = [
    {
        label: '输入',
        level: 1,
        type: 1,
        engine: ['SPARK', 'FLINK', 'DATAX'],
        icon: new URL('@/assets/modules/dpp/icons/input/tbl.svg', import.meta.url).href,
        children: [
            {
                label: '表输入组件',
                key: 'input-table',
                type: 1,
                level: 2,
                taskType: 'DATAX',
                componentType: '1',
                engine: ['SPARK', 'FLINK', 'DATAX'],
                icon: new URL('@/assets/modules/dpp/icons/input/tbl.svg', import.meta.url).href, // Dynamically obtain path
                form: 'input/tableForm.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                    batchFlag: "0",
                    batchConfig: {
                        batchType: "1",
                        column: null,
                        stepSize: null,
                        startValue: null,
                        endValue: null,
                        stepType: "1",
                        failRetryTimes: 3,
                        failRetryInterval: 60
                    }
                },
            },
            {
                label: 'ODPS输入组件',
                key: 'input-odps',
                type: 1,
                level: 2,
                taskType: 'DATAX',
                componentType: 'ODPS_READER',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/odps.svg', import.meta.url).href,
                form: 'input/odpsForm.vue',
                defaultParams: {
                    querySql: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    where: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            {
                label: 'Excel文件输入组件',
                key: 'input-excel',
                type: 1,
                level: 2,
                componentType: '2',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/xls.svg', import.meta.url).href, // Dynamically obtain path
                form: 'input/excelForm.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                    startColumn: ""
                },
            },
            {
                label: 'CSV输入组件',
                key: 'input-csv',
                type: 1,
                level: 2,
                componentType: '4',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/csv.svg', import.meta.url).href, // Dynamically obtain path
                form: 'input/csvForm.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            {
                label: 'JSONL输入组件',
                key: 'input-JSONL',
                type: 1,
                level: 2,
                componentType: 'JSONL_READER',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/JSONL.svg', import.meta.url).href, // 动态获取路径
                form: 'input/JSONL.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },

            {
                label: 'Kafka输入组件',
                key: 'input-Kafka',
                type: 1,
                level: 2,
                componentType: '3',
                taskType: 'DATAX',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/input/kaf.svg', import.meta.url).href, // 动态获取路径
                form: 'input/kafkaForm.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            {
                label: 'Hive输入组件',
                key: 'input-hive',
                type: 1,
                level: 2,
                componentType: '5',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/hive.svg', import.meta.url).href,
                form: 'input/hiveForm.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            {
                label: 'HDFS输入组件',
                key: 'input-hdfs',
                type: 1,
                level: 2,
                componentType: '6',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/hdfs.svg', import.meta.url).href,
                form: 'input/hdfsForm.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",

                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                    path: "",
                    fileType: "csv",
                    fieldDelimiter: ",",
                    encoding: "UTF-8",
                    compression: "",
                    hadoopConfig: "",
                    haveKerberos: false,
                    kerberosKeytabFilePath: "",
                    kerberosPrincipal: "",
                },
            },
            {
                label: 'API输入组件',
                key: 'input-api',
                type: 1,
                level: 2,
                componentType: '7',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/api.svg', import.meta.url).href,
                form: 'input/apiForm.vue',
                defaultParams: {
                    name: "API输入组件",
                    typeName: "API输入组件",
                    apiUrl: window.location.origin + import.meta.env.VITE_APP_BASE_API,
                    apiMethod: "GET",
                    returnFormat: 1,
                    returnDataLine: ["$.data.rows"],
                    pageFlag: 0,
                    page: { pageNoKey: "pageNo", maxPage: 10 },
                    interval: 0,
                    description: "",
                    apiHeaders: [{ name: "Accept", value: "*/*" }],
                    inParams: { urlParams: [], type: 1, bodyParams: "" },
                    outParams: [],
                    outputFields: [],
                    readModeType: "1",
                    dateIncrementConfig: {
                        logic: "and",
                        dateFormat: "yyyy-MM-dd HH:mm:ss",
                        endTimeParam: "endTime",
                        column: [{
                            incrementColumn: "startTime",
                            type: "2",
                            cursorTime: ""
                        }]
                    },
                },
            },
            {
                label: 'MongoDB输入组件',
                key: 'input-MongoDB',
                type: 1,
                level: 2,
                componentType: '8',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/mgo.svg', import.meta.url).href,
                form: 'input/mongoDBForm.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            {
                label: 'Redis输入组件',
                key: 'input-redis',
                type: 1,
                level: 2,
                componentType: '9',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/rds.svg', import.meta.url).href,
                form: 'input/Redis.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            {
                label: 'RabbitMQ输入组件',
                key: 'input-rabbitMQ',
                type: 1,
                level: 2,
                componentType: '10',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/rmq.svg', import.meta.url).href,
                form: 'input/RabbitMQForm.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            {
                label: 'TDengine输入组件',
                key: 'input-TDengine',
                type: 1,
                level: 2,
                componentType: 'TDENGINE_READER',
                taskType: 'DATAX',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/input/TDengine.svg', import.meta.url).href,
                form: 'input/TDengine.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    groupId: "",
                    offsetReset: "earliest",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: 1,
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            {
                label: 'RocketMQ输入组件',
                key: 'input-rocketMQ',
                type: 1,
                level: 2,
                componentType: '11',
                taskType: 'DATAX',
                engine: ['SPARK'],
                form: 'input/RocketMQ.vue',
                icon: new URL('@/assets/modules/dpp/icons/input/RocketMQ.svg', import.meta.url).href, // 动态获取路径

                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                },
            },
            // 'FTP输入组件',
            {
                label: 'FTP输入组件',
                key: 'input-ftp',
                type: 1,
                level: 2,
                componentType: 'FTP_READER',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/FTP.svg', import.meta.url).href, // 动态获取路径
                form: 'input/FTP.vue',
                defaultParams: {
                    querySql: "",
                    csvFile: "",
                    topic: "",
                    clmt: "0",
                    logicOperator: "and",
                    datasource_id: "",
                    asset_id: "",
                    table_name: "",
                    columns: "",
                    readModeType: "1",
                    idIncrementConfig: { incrementColumn: "", incrementStart: "" },
                    dateIncrementConfig: { logic: "and", dateFormat: "yyyy-MM-dd", column: [] },
                    path: "",
                    fileType: "csv",
                    fieldDelimiter: ",",
                    encoding: "UTF-8",
                    compression: "",
                    ftpConfig: "",
                    haveKerberos: false,
                    readerDatasource: { datasourceId: "" },
                },
            },
            {
                label: 'WebService输入组件',
                key: 'input-webServer',
                type: 1,
                level: 2,
                componentType: 'WEBSERVICE_READER',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/input/WebService.svg', import.meta.url).href,
                form: 'input/webServerForm.vue',
            }
        ]
    },
    {
        label: '脚本执行',
        type: 4,
        level: 1,
        engine: ['SPARK', 'FLINK'],
        icon: new URL('@/assets/modules/dpp/icons/script/file.svg', import.meta.url).href,
        children: [
            {
                label: '执行Java脚本',
                key: 'output-table',
                type: 3,
                level: 2,
                taskType: 'JAVA_SCRIPT',
                componentType: 'JAVA_SCRIPT',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/script/java.svg', import.meta.url).href,
                form: 'script/java.vue',
                defaultParams: { code: "", hasSetDefaultCode: false, outputFields: [], tableFields: [] },
                needValidate: true,
                validate: (taskParams) => !String(taskParams?.code || '').trim(),
                connectionRule: {
                    allowStandalone: true,
                    allowTargetInput: true,
                    allowOutputAsSource: true,
                },
            },
             {
                label: '自定义token认证',
                key: 'output-table',
                type: 3,
                level: 2,
                taskType: 'CUSTOM_AUTH',
                componentType: 'CUSTOM_AUTH',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/script/token.svg', import.meta.url).href,
                form: 'script/customAuth.vue',
                defaultParams: {
                    code: "",
                    hasSetDefaultCode: false,
                    outputFields: [],
                    tableFields: [],
                    tokenKey: ""
                },
                needValidate: true,
                validate: (taskParams, { node, graph }) => {
                    if (!String(taskParams?.code || '').trim() || !String(taskParams?.tokenKey || '').trim()) return true;
                    if (graph && node) {
                        const outgoingEdges = graph.getOutgoingEdges(node);
                        if (!outgoingEdges || outgoingEdges.length === 0) {
                            return "自定义token认证不能作为最后一个节点，请连接下游组件";
                        }
                    }
                    return false;
                },
                connectionRule: {
                    allowStandalone: true,
                    allowTargetInput: true,
                    allowOutputAsSource: true,
                },
            },
        ]
    },
    {
        label: '转换',
        type: 3,
        level: 1,
        engine: ['SPARK'],
        icon: new URL('@/assets/modules/dpp/icons/transform/tran.svg', import.meta.url).href,
        children: [
            {
                label: '转换组件',
                key: 'transform-desensitization',
                type: 3,
                level: 2,
                taskType: 'SPARK',
                componentType: '31',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/tran.svg', import.meta.url).href, // Dynamically obtain path
                form: 'clean/cleanForm.vue',
                defaultParams: { mainArgs: {} },
            },
            {
                label: 'Join组件',
                key: 'transform-desensitization',
                type: 3,
                level: 2,
                taskType: 'SPARK',
                componentType: '60',
                component: 'joinForm',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/join.svg', import.meta.url).href,
                form: 'transform/joinForm.vue',
                defaultParams: {
                    parameter: {
                        joinType: 'LEFT',
                        sourceA: null,
                        sourceB: null,
                        joinCondition: [],
                        joinLogic: 'AND',
                        fieldsA: [],
                        fieldsB: [],
                    },
                },
                needValidate: true,
                validate: (taskParams) => !taskParams.parameter?.sourceB,
                connectionRule: {
                    maxInputConnections: 2,  // 最多只能有两个输入连接
                },
            },
            {
                label: '排序记录',
                key: 'transform-cleaning',
                type: 4,
                level: 2,
                taskType: 'SORT_RECORD',
                componentType: '34',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/sort.svg', import.meta.url).href, // Dynamically obtain path
                form: 'transform/orderConfig.vue',
                defaultParams: { sortFields: [], datasortFields: [] },
            },
            {
                label: '字段拆分',
                key: 'transform-cleaning',
                type: 4,
                level: 2,
                taskType: 'FIELD_SPLIT',
                componentType: '35',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/splt.svg', import.meta.url).href, // 动态获取路径
                form: 'transform/fieldSplit.vue',
                defaultParams: {
                    splitField: "",
                    address: "",
                    splitType: "delimiter",
                    delimiter: "",
                    regex: "",
                    enclosure: "",
                    selectedSourceField: "",
                    targetFieldName: "",
                    defaultValueWhenUnmatched: "",
                },
            },
            {
                label: '字段派生器',
                key: 'transform-cleaning',
                type: 4,
                level: 2,
                taskType: 'FIELD_DERIVATION',
                componentType: '39',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/drv.svg', import.meta.url).href, // Dynamically obtain path
                form: 'transform/fieldBuilder.vue',
                defaultParams: {
                    fieldDerivationType: "FIELD_DERIVE_CONCAT",
                    fieldDerivationName: "",
                    fieldDerivationPrefix: "",
                    fieldDerivationSuffix: "",
                },
            },
            {
                label: '去除重复记录',
                key: 'transform-cleaning',
                type: 4,
                level: 2,
                taskType: 'DATA_DEDUPLICATION',
                componentType: '40',
                engine: ['SPARK', 'FLINK', 'DATAX'],
                icon: new URL('@/assets/modules/dpp/icons/transform/dedu.svg', import.meta.url).href, // Dynamically obtain path
                form: 'transform/dedupFilter.vue',
                defaultParams: {},
            },
            {
                label: '行转列',
                key: 'transform-cleaning',
                type: 4,
                level: 2,
                taskType: 'PIVOT',
                componentType: '42',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/pvt.svg', import.meta.url).href, // Dynamically obtain path
                form: 'transform/rowToColumn.vue',
                defaultParams: { keyField: null, groupFields: [] },
            },
            {
                label: '列转行',
                key: 'transform-cleaning',
                type: 3,
                level: 2,
                taskType: 'UNPIVOT',
                componentType: '43',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/upvt.svg', import.meta.url).href, // Dynamically obtain path
                form: 'transform/columnToRow.vue',
                defaultParams: { keyField: null, groupTableFields: [] },
            },
            {
                label: '字段加密',
                key: 'transform-cleaning',
                type: 4,
                level: 2,
                taskType: 'FIELD_ENCRYPTION',
                componentType: '44',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/enc.svg', import.meta.url).href,
                form: 'transform/cryptoBox.vue',
                defaultParams: { algorithm: "AES", secretKey: "", plaintextField: "", encryptedField: "" },
                needValidate: true,
                validate: (taskParams) => !taskParams.plaintextField,
            },
            {
                label: '字段解密',
                key: 'transform-cleaning',
                type: 3,
                level: 2,
                taskType: 'FIELD_DECRYPTION',
                componentType: '45',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/dec.svg', import.meta.url).href,
                form: 'transform/decryptForm.vue',
                defaultParams: { algorithm: "AES", secretKey: "", plaintextField: "", encryptedField: "" },
                needValidate: true,
                validate: (taskParams) => !taskParams.plaintextField,
            },
            {
                label: 'ID生成器',
                key: 'transform-cleaning',
                type: 41,
                level: 2,
                taskType: 'ADD_SEQUENCE',
                componentType: '41',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/id.svg', import.meta.url).href,
                form: 'transform/addField.vue',
                defaultParams: { idGenerateType: '1' },
                needValidate: true,
                validate: (taskParams) => !taskParams.sequenceFieldName,
            },
            {
                label: '计算器',
                key: 'transform-cleaning',
                type: 3,
                level: 2,
                taskType: 'FIELD_CALCULATOR',
                componentType: '46',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/calc.svg', import.meta.url).href, // 动态获取路径
                form: 'transform/calcWidget.vue',
                defaultParams: {},
            },
            {
                label: '值映射',
                key: 'transform-cleaning',
                type: 6,
                level: 2,
                taskType: 'VALUE_MAP',
                componentType: '47',
                engine: ['SPARK', 'FLINK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/map.svg', import.meta.url).href, // Dynamically obtain path
                form: 'transform/valueMapping.vue',
                defaultParams: { selectedSourceField: "", targetFieldName: "", defaultValueWhenUnmatched: "" },
            },
            {
                label: '增加常量',
                key: 'transform-cleaning',
                type: 48,
                level: 2,
                taskType: 'ADD_CONSTANT',
                componentType: '48',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/add.svg', import.meta.url).href, // 动态获取路径
                form: 'transform/addConstants.vue',
                defaultParams: {
                    columnName: null,
                    columnType: "string",
                    format: null,
                    length: null,
                    precision: null,
                    currencySymbol: null,
                    decimalSymbol: null,
                    groupingSymbol: null,
                    defaultValue: null,
                    nullIf: null,
                },
            },
            {
                label: '数值范围',
                key: 'transform-cleaning',
                type: 49,
                level: 2,
                taskType: 'VALUE_RANGE',
                componentType: '49',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/rng.svg', import.meta.url).href, // 动态获取路径
                form: 'transform/numericRange.vue',
                defaultParams: { input: "", output: "", unKnown: "" },
            },
            {
                label: '字符串操作',
                key: 'transform-cleaning',
                type: 50,
                level: 2,
                taskType: 'STRING_OPERATION',
                componentType: '50',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/str.svg', import.meta.url).href, // 动态获取路径
                form: 'transform/stringOperation.vue',
                defaultParams: {},
            },
            {
                label: '字符串替换',
                key: 'transform-cleaning',
                type: 3,
                level: 2,
                taskType: 'STRING_REPLACE',
                componentType: '21',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/rep.svg', import.meta.url).href, // 动态获取路径
                form: 'transform/stringReplace.vue',
                defaultParams: {},
            },
            {
                label: '字段选择、修改',
                key: 'transform-cleaning',
                type: 3,
                level: 2,
                taskType: 'SELECT_FIELDS',
                componentType: '22',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/sel.svg', import.meta.url).href, // 动态获取路径
                form: 'transform/fieldSelectAndmodificat.vue',
                defaultParams: {},
            },
            {
                label: '设置字段值',
                key: 'transform-cleaning',
                type: 3,
                level: 2,
                taskType: 'SET_FIELD_VALUE',
                componentType: '23',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/set.svg', import.meta.url).href, // 动态获取路径
                form: 'transform/setFieldValues.vue',
                defaultParams: {},
            },

            // {
            //     label: '列拆分为多行',
            //     key: 'transform-cleaning',
            //     type: 3,
            //     level: 2,
            //     taskType: 'SPARK',
            //     componentType: '',
            //     engine: ['SPARK'],
            //     icon: new URL('@/assets/modules/dpp/icons/transform/rows.svg', import.meta.url).href, // 动态获取路径
            //     form: '',
            //     defaultParams: {},
            // },
            // {
            //     label: '剪切字符串',
            //     key: 'transform-transform',
            //     type: 3,
            //     level: 2,
            //     taskType: 'SPARK',
            //     componentType: '',
            //     engine: ['SPARK'],
            //     icon: new URL('@/assets/modules/dpp/icons/transform/cut.svg', import.meta.url).href, // 动态获取路径
            //     form: 'transform/cut.vue',
            //     defaultParams: {},
            // },

            // {
            //     label: '将字段值设为常量',
            //     key: 'transform-cleaning',
            //     type: 3,
            //     level: 2,
            //     taskType: 'SPARK',
            //     componentType: '',
            //     engine: ['SPARK'],
            //     icon: new URL('@/assets/modules/dpp/icons/transform/cst.svg', import.meta.url).href, // 动态获取路径
            //     form: '',
            //     defaultParams: {},
            // },
            // {
            //     label: '根据字段值改变序列',
            //     key: 'transform-cleaning',
            //     type: 3,
            //     level: 2,
            //     taskType: 'SPARK',
            //     componentType: '',
            //     engine: ['SPARK'],
            //     icon: new URL('@/assets/modules/dpp/icons/transform/seq.svg', import.meta.url).href, // 动态获取路径
            //     form: '',
            //     defaultParams: {},
            // },
            // {
            //     label: '行扁平化',
            //     key: 'transform-cleaning',
            //     type: 3,
            //     level: 2,
            //     taskType: 'SPARK',
            //     componentType: '',
            //     engine: ['SPARK'],
            //     icon: new URL('@/assets/modules/dpp/icons/transform/flat.svg', import.meta.url).href, // 动态获取路径
            //     form: '',
            //     defaultParams: {},
            // },

        ]
    },
    {
        label: '流程控制',
        type: 3,
        level: 1,
        engine: ['SPARK'],
        icon: new URL('@/assets/modules/dpp/icons/transform/cond.svg', import.meta.url).href,
        children: [
            {
                label: '条件分发',
                key: 'transform-cond',
                type: 3,
                level: 2,
                taskType: 'SPARK',
                componentType: 'CONDITION_DISTRIBUTE',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/cond.svg', import.meta.url).href,
                form: 'transform/cond/index.vue',
                defaultParams: {
                    trueTaskTaskCode: '',
                    falseTaskTaskCode: '',
                    inputFields: [],
                    trueOutputFields: [],
                    falseOutputFields: [],
                    conditionalRelation: '1',
                    conditions: [],
                },
                needValidate: true,
                validate: (taskParams) => !taskParams?.outputFields,
                connectionRule: {
                    targetOnlyFromInput: true,
                    sourceOnlyToOutput: true,
                    maxOutputConnections: 2,
                },
            },
            {
                label: '子流程',
                key: 'transform-subprocess',
                type: 3,
                level: 2,
                taskType: 'SPARK',
                componentType: 'SUB_TASK',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/transform/subprocess.svg', import.meta.url).href,
                form: 'transform/subprocess.vue',
                defaultParams: { subTaskTaskCode: '', subTaskTaskName: '', mainArgs: '', description: '' },
                needValidate: true,
                validate: (taskParams) => !taskParams.subTaskTaskCode,
                connectionRule: {
                    // 子流程组件作为源时，只能连接到输入组件(type=1)
                    sourceOnlyToType: 1,
                    sourceOnlyToTypeMessage: '当前子流程组件仅支持接在表输入组件前，中间链路编排能力将在后续版本中开放。',
                    // 子流程组件作为目标时，只能被输出组件(type=2)连接
                    targetOnlyFromType: 2,
                    targetOnlyFromTypeMessage: '当前子流程组件仅支持接在表输出组件后，中间链路编排能力将在后续版本中开放。',
                    // 允许子流程作为源时连接到输入组件(type=1)
                    allowTargetInput: true,
                    // 允许输出组件(type=2)作为源连接到子流程
                    allowOutputAsSource: true,
                    // 子流程组件只能有输入或输出其中一种，不能同时有
                    exclusiveConnection: true,
                    exclusiveConnectionMessage: '当前子流程组件不能同时作为输入前置任务和输出后置任务使用。如需同时配置，请分别添加两个子流程组件。',
                },
            },
        ]
    },
    {
        label: '输出',
        type: 2,
        level: 1,
        engine: ['SPARK', 'FLINK', 'DATAX'],
        icon: new URL('@/assets/modules/dpp/icons/output/tbl.svg', import.meta.url).href,
        children: [
            {
                label: '表输出组件',
                key: 'output-table',
                type: 2,
                level: 2,
                taskType: 'DATAX',
                componentType: '91',
                engine: ['SPARK', 'FLINK', 'DATAX'],
                icon: new URL('@/assets/modules/dpp/icons/output/tbl.svg', import.meta.url).href, // Dynamically obtain path
                form: 'output/tableForm.vue',
                defaultParams: {
                    target_datasource_id: "",
                    target_asset_id: "",
                    target_table_name: "",
                    target_columns: [],
                    columns: [],
                    inputFields: [],
                    toColumnsList: [],
                    postSql: "",
                    selectedColumns: [],
                    selectedColumn: "",
                    writeModeType: 2,
                    preSql: "",
                    failRetryFlag: "0",
                    failRetryConfig: {
                        failRetryTimes: 3,
                        failRetryInterval: 60
                    }
                },
            },
            {
                label: 'ODPS输出组件',
                key: 'output-odps',
                type: 2,
                level: 2,
                taskType: 'DATAX',
                componentType: 'ODPS_WRITER',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/output/odps.svg', import.meta.url).href,
                form: 'output/odpsForm.vue',
                defaultParams: {
                    target_datasource_id: "",
                    target_asset_id: "",
                    target_table_name: "",
                    target_columns: [],
                    columns: [],
                    inputFields: [],
                    toColumnsList: [],
                    postSql: "",
                    selectedColumns: [],
                    selectedColumn: "",
                    writeModeType: 2,
                    preSql: "",
                },
            },
            {
                label: 'Hive输出组件',
                key: 'output-table',
                type: 2,
                level: 2,
                taskType: 'DATAX',
                componentType: '92',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/output/hive.svg', import.meta.url).href, // 动态获取路径
                form: 'output/hiveForm.vue',
                defaultParams: {},
            },
            {
                label: 'HDFS输出组件',
                key: 'output-hdfs',
                type: 2,
                level: 2,
                componentType: '93',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/output/hdfs.svg', import.meta.url).href, // 动态获取路径
                form: 'output/hdfsForm.vue',
                defaultParams: {
                    target_datasource_id: "",
                    target_asset_id: "",
                    target_table_name: "",
                    target_columns: [],
                    columns: [],
                    inputFields: [],
                    toColumnsList: [],
                    postSql: "",
                    selectedColumns: [],
                    selectedColumn: "",
                    writeModeType: 2,
                    preSql: "",
                    path: "",
                    fileName: "",
                    fileType: "csv",
                    fieldDelimiter: ",",
                    encoding: "UTF-8",
                    compression: "",
                    hadoopConfig: "",
                    haveKerberos: false,
                    kerberosKeytabFilePath: "",
                    kerberosPrincipal: "",
                },
            },
            {
                label: 'MongoDB输出组件',
                key: 'output-MongoDB',
                type: 2,
                level: 2,
                componentType: '94',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/output/mgo.svg', import.meta.url).href,
                form: 'output/mongoDBForm.vue',
                defaultParams: {},
            },
            {
                label: 'Redis输出组件',
                key: 'output-Redi',
                type: 2,
                level: 2,
                componentType: '95',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/output/rds.svg', import.meta.url).href,
                form: 'output/Redis.vue',
                defaultParams: { topic: "", config: "" },
                needValidate: true,
                validate: (taskParams) => !Array.isArray(taskParams.target_columns) || taskParams.target_columns.length === 0,
            },
            {
                label: 'RabbitMQ输出组件',
                key: 'output-RabbitMQ',
                type: 2,
                level: 2,
                componentType: '96',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/output/rmq.svg', import.meta.url).href,
                form: 'output/RabbitMQForm.vue',
                defaultParams: { topic: "", config: "" },
                needValidate: true,
                validate: (taskParams) => !Array.isArray(taskParams.target_columns) || taskParams.target_columns.length === 0,
            },
            {
                label: 'kafka输出组件',
                key: 'output-kafka',
                type: 2,
                level: 2,
                componentType: 'KAFKA_WRITER',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/output/kafka.svg', import.meta.url).href,
                form: 'output/kafka.vue',
                defaultParams: {
                    topic: "",
                    config: "",
                    batchSize: "10000",
                    writerDatasource: { datasourceId: "" },
                    toColumnsList: [],
                },
                needValidate: true,
                validate: (taskParams) => !Array.isArray(taskParams.target_columns) || taskParams.target_columns.length === 0,
            },
            {
                label: 'RocketMQ输出组件',
                key: 'output-rocketMQ',
                type: 2,
                level: 2,
                componentType: 'ROCKETMQ_WRITER',
                taskType: 'DATAX',
                engine: ['SPARK'],
                form: 'output/RocketMQ.vue',
                icon: new URL('@/assets/modules/dpp/icons/output/RocketMQ.svg', import.meta.url).href,
                defaultParams: { topic: "", config: "" },
                needValidate: true,
                validate: (taskParams) => !Array.isArray(taskParams.target_columns) || taskParams.target_columns.length === 0,
            },
            {
                label: 'FTP输出组件',
                key: 'output-ftp',
                type: 2,
                level: 2,
                componentType: 'FTP_WRITER',
                taskType: 'DATAX',
                engine: ['SPARK'],
                icon: new URL('@/assets/modules/dpp/icons/output/FTP.svg', import.meta.url).href,
                form: 'output/FTP.vue',
                defaultParams: {
                    target_datasource_id: "",
                    target_asset_id: "",
                    target_table_name: "",
                    target_columns: [],
                    columns: [],
                    inputFields: [],
                    toColumnsList: [],
                    postSql: "",
                    selectedColumns: [],
                    selectedColumn: "",
                    writeModeType: 2,
                    preSql: "",
                    path: "",
                    fileName: "",
                    fileType: "csv",
                    fieldDelimiter: ",",
                    encoding: "UTF-8",
                    compression: "",
                    ftpConfig: "",
                    haveKerberos: false,
                    writerDatasource: { datasourceId: "" },
                },
            },
        ]
    }
];

/**
 * 根据任务类型获取组件树数据
 * @param {string} taskType - 任务类型（如 'SPARK'、'FLINK'）
 * @returns {Array} 组件树数据数组，每个节点包含 disabled 属性表示是否禁用
 * @description 根据指定的任务类型过滤组件，不支持该任务类型的组件会被标记为禁用
 */
export const getTreeData = (taskType) => {
    // 深拷贝原始数据，避免修改原数组
    var data = [...treeData];

    // 遍历所有组件分类和子组件，根据任务类型设置禁用状态
    data.map(item => {
        if (item.children) {
            item.children.map(child => {
                // 如果组件不支持当前任务类型，则禁用
                if (!child.engine.includes(taskType)) {
                    child.disabled = true;
                } else {
                    child.disabled = false;
                }
            })
        }
        // 设置分类级别的禁用状态
        if (!item.engine.includes(taskType)) {
            item.disabled = true;
        } else {
            item.disabled = false;
        }
    })
    return data;
}

/**
 * 根据组件类型获取图标路径
 * @param {string} componentType - 组件类型标识
 * @returns {string|null} 图标路径字符串，未找到时返回 null
 * @description 在组件配置树中查找指定类型的组件，并返回其图标路径
 */
export const getComponentIcon = (componentType) => {
    // 参数校验：如果 componentType 为空，直接返回 null
    if (!componentType) return null;

    // 标准化组件类型：转换为字符串并去除首尾空格
    const ct = String(componentType).trim();

    // 遍历组件分类树查找匹配的组件配置
    for (const category of treeData) {
        if (category.children) {
            // 在当前分类的子组件中查找匹配的组件
            const found = category.children.find(child => String(child.componentType).trim() == ct);
            if (found) return found.icon;
        }
    }

    // 未找到匹配的组件，返回 null
    return null;
}

/**
 * 根据组件类型获取默认参数配置
 * @param {string} componentType - 组件类型标识
 * @returns {Object} 默认参数对象，未找到时返回空对象 {}
 * @description 在组件配置树中查找指定类型的组件，并返回其默认参数配置
 */
export const getComponentDefaultParams = (componentType) => {
    // 参数校验：如果 componentType 为空，直接返回空对象
    if (!componentType) return {};

    // 标准化组件类型：转换为字符串并去除首尾空格
    const ct = String(componentType).trim();

    // 遍历组件分类树查找匹配的组件配置
    for (const category of treeData) {
        if (category.children) {
            // 在当前分类的子组件中查找匹配的组件
            const found = category.children.find(child => String(child.componentType).trim() == ct);
            if (found) return found.defaultParams || {};
        }
    }

    // 未找到匹配的组件，返回空对象
    return {};
}

/**
 * 根据组件类型获取校验函数
 * @param {string} componentType - 组件类型标识
 * @returns {Function|null} 校验函数，接收 taskParams 参数，返回 true 表示校验失败；未找到时返回 null
 * @description 在组件配置树中查找指定类型的组件，只有当组件配置了 needValidate: true 且存在 validate 函数时才返回
 */
export const getComponentValidator = (componentType) => {
    // 参数校验：如果 componentType 为空，直接返回 null
    if (!componentType) return null;

    // 标准化组件类型：转换为字符串并去除首尾空格
    const ct = String(componentType).trim();

    // 遍历组件分类树查找匹配的组件配置
    for (const category of treeData) {
        if (category.children) {
            // 在当前分类的子组件中查找匹配的组件
            const found = category.children.find(child => String(child.componentType).trim() == ct);

            // 只有当组件配置了 needValidate: true 且存在 validate 函数时才返回
            if (found && found.needValidate && found.validate) return found.validate;
        }
    }

    // 未找到匹配的组件或组件未配置校验，返回 null
    return null;
}

/**
 * 根据组件类型获取连接规则配置
 * @param {string} componentType - 组件类型标识（如 'CONDITION_DISTRIBUTE'、'SUB_TASK'）
 * @returns {Object} 连接规则对象，包含以下可选属性：
 *                   - targetOnlyFromInput: Boolean - 是否只能被输入组件连接
 *                   - sourceOnlyToOutput: Boolean - 是否只能连接到输出组件
 *                   - sourceOnlyToType: Number|Array - 限定源组件只能连接到特定类型的组件（支持单个值或数组）
 *                   - sourceOnlyToTypeMessage: String - sourceOnlyToType 对应的错误提示
 *                   - targetOnlyFromType: Number|Array - 限定目标组件只能被特定类型的组件连接（支持单个值或数组）
 *                   - targetOnlyFromTypeMessage: String - targetOnlyFromType 对应的错误提示
 *                   - maxInputConnections: Number - 组件最多允许的输入连接数
 *                   - maxOutputConnections: Number - 组件最多允许的输出连接数
 *                   返回空对象 {} 表示该组件无连接规则限制
 * @example
 * // 获取条件分发组件的连接规则
 * const rule = getComponentConnectionRule('CONDITION_DISTRIBUTE');
 * // 返回: { targetOnlyFromInput: true, sourceOnlyToOutput: true, maxOutputConnections: 2 }
 */
export const getComponentConnectionRule = (componentType) => {
    // 参数校验：如果 componentType 为空，直接返回空规则
    if (!componentType) return {};

    // 标准化组件类型：转换为字符串并去除首尾空格
    const ct = String(componentType).trim();

    // 遍历组件分类树查找匹配的组件配置
    for (const category of treeData) {
        if (category.children) {
            // 在当前分类的子组件中查找匹配的组件
            const found = category.children.find(child => String(child.componentType).trim() == ct);

            // 如果找到组件且配置了连接规则，返回规则对象
            if (found && found.connectionRule) return found.connectionRule;
        }
    }

    // 未找到匹配的组件或组件未配置连接规则，返回空规则
    return {};
}

/**
 * 验证组件连接是否合法
 * @param {Object} source - 源节点对象
 * @param {Object} target - 目标节点对象
 * @param {Object} graph - 图形对象（可选，用于检查现有连接数）
 * @param {Object} currentEdge - 当前正在创建的边对象（可选）
 * @returns {Object} 校验结果对象，包含以下属性：
 *                   - valid: Boolean - 连接是否合法
 *                   - message: String - 错误信息，合法时为空字符串
 * @description 执行所有连接校验规则，包括基础规则和配置化的连接规则
 */
export const validateConnection = (source, target, graph = null, currentEdge = null) => {
    // 1. 检查源节点和目标节点是否相同
    if (source === target) {
        return {
            valid: false,
            message: "连接错误，节点不能连接到自己"
        };
    }

    // 获取源节点和目标节点的 taskParams.type
    const sourceType = source.data?.taskParams?.type;
    const targetType = target.data?.taskParams?.type;
    const sourceComponentType = source.data?.componentType;
    const targetComponentType = target.data?.componentType;

    const sourceRule = getComponentConnectionRule(sourceComponentType);
    const targetRule = getComponentConnectionRule(targetComponentType);

    // 2. 检查源组件的自定义输出连接规则
    // sourceOnlyToType: 限定源组件只能连接到特定类型的组件（支持单个值或数组）
    if (sourceRule.sourceOnlyToType !== undefined) {
        let isValid = false;
        if (Array.isArray(sourceRule.sourceOnlyToType)) {
            isValid = sourceRule.sourceOnlyToType.includes(targetType);
        } else {
            isValid = targetType === sourceRule.sourceOnlyToType;
        }
        if (!isValid) {
            return {
                valid: false,
                message: sourceRule.sourceOnlyToTypeMessage || "连接错误，该组件只能连接到指定类型的组件"
            };
        }
    }

    // 3. 检查目标组件的自定义输入连接规则
    // targetOnlyFromType: 限定目标组件只能被特定类型的组件连接（支持单个值或数组）
    if (targetRule.targetOnlyFromType !== undefined) {
        let isValid = false;
        if (Array.isArray(targetRule.targetOnlyFromType)) {
            isValid = targetRule.targetOnlyFromType.includes(sourceType);
        } else {
            isValid = sourceType === targetRule.targetOnlyFromType;
        }
        if (!isValid) {
            return {
                valid: false,
                message: targetRule.targetOnlyFromTypeMessage || "连接错误，该组件只能被指定类型的组件连接"
            };
        }
    }

    // 4. 类型 1 不能作为目标节点（输入组件不能被连接），除非源组件配置了 allowTargetInput
    if (targetType == 1 && !sourceRule.allowTargetInput) {
        return {
            valid: false,
            message: "连接错误，输入组件不能被连接"
        };
    }

    // 5. 类型 2 不能作为输入节点（源节点），除非目标组件配置了 allowOutputAsSource
    if (sourceType == 2 && !targetRule.allowOutputAsSource) {
        return {
            valid: false,
            message: "连接错误，输出组件不能连接到其他组件"
        };
    }

    // 6. 检查目标组件的配置化连接规则
    // 6.1 检查最大输入连接数限制
    if (targetRule.maxInputConnections && graph && currentEdge) {
        const edges = graph.getEdges();
        const targetEdges = edges.filter(
            (e) => e.getTargetCell() === target && e !== currentEdge
        );
        if (targetEdges.length >= targetRule.maxInputConnections) {
            return {
                valid: false,
                message: `连接错误，该组件最多只能有${targetRule.maxInputConnections}个输入连接`
            };
        }
    }

    // 6.2 检查源组件的最大输出连接数限制
    if (sourceRule.maxOutputConnections && graph && currentEdge) {
        const edges = graph.getEdges();
        const sourceEdges = edges.filter(
            (e) => e.getSourceCell() === source && e !== currentEdge
        );
        if (sourceEdges.length >= sourceRule.maxOutputConnections) {
            return {
                valid: false,
                message: `连接错误，该组件最多只能有${sourceRule.maxOutputConnections}个输出连接`
            };
        }
    }

    // 6.3 检查目标组件是否只能被输入组件连接
    if (targetRule.targetOnlyFromInput && sourceType != 1) {
        return {
            valid: false,
            message: "连接错误，该组件只能被输入组件连接"
        };
    }

    // 7. 检查源组件的配置化连接规则
    if (sourceRule.sourceOnlyToOutput && targetType != 2) {
        return {
            valid: false,
            message: "连接错误，该组件只能连接到输出组件"
        };
    }

    // 8. 检查排他性连接规则（只能有输入或输出其中一种）
    if (graph && currentEdge) {
        const edges = graph.getEdges();

        // 检查源组件是否有排他性连接规则
        if (sourceRule.exclusiveConnection) {
            // 检查源组件是否已有输入连接
            const hasInputConnection = edges.some(
                (e) => e.getTargetCell() === source && e !== currentEdge
            );
            if (hasInputConnection) {
                return {
                    valid: false,
                    message: sourceRule.exclusiveConnectionMessage || "该组件有输入连接时不能有输出连接"
                };
            }
        }

        // 检查目标组件是否有排他性连接规则
        if (targetRule.exclusiveConnection) {
            // 检查目标组件是否已有输出连接
            const hasOutputConnection = edges.some(
                (e) => e.getSourceCell() === target && e !== currentEdge
            );
            if (hasOutputConnection) {
                return {
                    valid: false,
                    message: targetRule.exclusiveConnectionMessage || "该组件有输出连接时不能有输入连接"
                };
            }
        }
    }

    // 所有校验通过
    return {
        valid: true,
        message: ""
    };
}
