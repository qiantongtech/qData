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

export default {
    released: {
        structured: {
            column: {
                impactAnalysis: '影响分析',
                versionManagement: '版本与变更',
                lineageAnalysis: '血缘分析',
                dbName: '所属库名',
                tableName: '所属表名',
                columnName: '字段名称',
                columnComment: '字段注释',
                businessDomain: '业务域',
                dataStandard: '数据标准',
                dataQuality: '数据质量',
                columnLength: '字段长度',
                columnPrecision: '字段精度',
                columnScale: '字段小数',
                defaultValue: '默认值',
                pkFlag: '是否主键',
                fkFlag: '是否外键',
                nullableFlag: '是否可空'
            },
            database: {
                tableList: '表列表',
                versionManagement: '版本与变更',
                dbName: '库名',
                dbType: '数据库类型',
                tableCount: '表数量',
                version: '版本号'
            },
            table: {
                tableInfo: '表信息',
                columnList: '字段列表',
                versionManagement: '版本与变更',
                tableName: '表名称',
                tableComment: '表注释',
                sourceSystem: '来源系统',
                dbName: '所属库名',
                version: '版本号'
            }
        }
    },
    unreleased: {
        structured: {
            table: {
                detail: {
                    baseInfo: '基本信息',
                    columnList: '字段列表',
                    versionManagement: '版本与变更',
                    sourceSystem: '来源系统',
                    dbType: '数据库类型',
                    version: '版本号',
                    dbName: '所属库名',
                    tableComment: '表注释',
                    basicInfo: '基础信息',
                    techInfo: '技术信息',
                    businessInfo: '业务信息',
                    belongingLayer: '所属分层',
                    belongingSystem: '所属系统',
                    datasourceName: '数据源名称',
                    ip: 'IP',
                    port: '端口号',
                    username: '账号',
                    storageType: '存储类型',
                    storageSize: '存储大小',
                    techLeader: '技术负责人',
                    techLeaderPhone: '技术负责人电话',
                    isMasterTable: '是否主表',
                    masterFlag: '是否主表',
                    tempFlag: '是否临时表',
                    businessLeader: '业务负责人',
                    businessLeaderPhone: '业务负责人电话',
                    columnName: '字段名称',
                    columnComment: '字段注释',
                    dataElem: '标准数据元',
                    columnType: '字段类型',
                    columnLength: '字段长度',
                    columnPrecision: '字段精度',
                    columnPrecisionPlaceholder: '请输入字段精度',
                    columnScale: '字段小数位',
                    columnScalePlaceholder: '请输入字段小数',
                    businessDefinition: '业务定义',
                    businessDefinitionPlaceholder: '请输入业务定义',
                    measuringUnit: '度量单位',
                    measuringUnitPlaceholder: '请输入度量单位',
                    nullableFlag: '是否必填',
                    defaultValue: '默认值',
                    defaultValuePlaceholder: '请输入默认值',
                    pkFlag: '是否主键',
                    fkFlag: '是否外键',
                    updateMsg: '变更说明',
                    columnScaleColumn: '字段小数',
                    fieldDetailTitle: '字段元数据详情',
                    editFieldTitle: '修改字段元数据',
                    fieldUpdateSuccess: '修改字段元数据成功！',
                    fieldListTip: '展示当前元数据表详细的字段信息，包括字段名称、注释、类型、长度、精度及主外键约束等。',
                    fieldsLocked: '元数据已发布，字段信息及字段状态不可修改。',
                    linkCodeTable: '关联代码表',
                    selectCodeTable: '选择代码表',
                    codeTable: '代码表',
                    linkDataElem: '关联数据元',
                    selectDataElem: '选择数据元',
                    dataElement: '数据元',
                    viewDataElem: '查看标准数据元',
                    viewSensitiveLevel: '查看安全等级',
                    sensitiveLevelDetail: '安全等级详情',
                    levelName: '级别名称',
                    replaceRule: '替换规则',
                    startCharLoc: '起始字符位置',
                    endCharLoc: '截止字符位置',
                    replaceContent: '替换内容',
                    restore: '恢复',
                    compareVersion: '版本对比',
                    cancelFinal: '撤销定版',
                    cancelFinalConfirm: '确认撤销定版该版本吗？',
                    setFinal: '确认定版',
                    setFinalConfirm: '确认定版该版本吗？',
                    changeDetail: '变更详情',
                    operatorName: '操作人',
                    changeLog: {
                        initial: '首次采集',
                        added: '新增 {first} 个字段：{second}',
                        deleted: '删除 {first} 个字段：{second}',
                        updated: '更新 {first} 个字段：{second}',
                        comment: '表注释变更：{first} → {second}',
                        indexes: '表索引变更：{first} → {second}',
                        storage: '表存储大小变更：{first} → {second}',
                    },
                    versionTime: '版本生成时间',
                    actions: '操作',
                    baseVersion: '基准版本',
                    targetVersion: '对比版本',
                    selectVersion: '请选择版本',
                    fieldCount: '字段数',
                    allFields: '全部字段',
                    filterFields: '请输入字段名称',
                    versionOrderWarning: '基准版本不能比对比版本新，请重新选择版本',
                    red: '红色',
                    green: '绿色',
                    yellow: '黄色',
                    deletedField: '代表删除，',
                    addedField: '代表新增，',
                    modifiedField: '代表修改',
                    flagYes: '是',
                    flagNo: '否',
                    versionDetail: '版本详情',
                    updateType: '变更类型',
                    activeVersion: '当前版本',
                    createdBy: '创建人',
                    createdTime: '创建时间',
                    createByPlaceholder: '请输入创建人',
                    createTimePlaceholder: '请输入创建时间',
                    rollback: '回滚'
                },
                handle: {
                    selectDbName: '请选择所属库名',
                    autoGetSourceSystem: '自动获取来源系统',
                    inputTableName: '请输入表名称',
                    inputTableComment: '请输入表注释',
                    selectBelongingLayer: '请选择所属分层',
                    inputBelongingSystem: '请输入所属系统',
                    datasourceName: '数据连接名称',
                    selectDatasourceName: '请选择数据连接名称',
                    inputDbType: '请输入数据库类型',
                    inputIp: '请输入IP',
                    inputPort: '请输入端口号',
                    inputUsername: '请输入账号',
                    inputStorageType: '请输入存储类型',
                    selectTechLeader: '请选择技术负责人',
                    inputTechLeaderPhone: '请输入技术负责人电话',
                    businessLeader: '业务负责人',
                    selectBusinessLeader: '请选择业务负责人',
                    businessLeaderPhone: '业务负责人电话',
                    inputBusinessLeaderPhone: '请输入业务负责人电话',
                    isTempTable: '是否临时表',
                    saveDraft: '暂存',
                    backToList: '返回列表',
                    confirmAndExit: '确认并退出',
                    tableMetadataSuccess: '表元数据成功！',
                    draftSuccess: '暂存表元数据成功！',
                    sourceSystemRequired: '来源系统不能为空',
                    inputUpdateMsg: '请输入变更说明'
                },
                list: {
                    confirmBatchDelete: '可删除{canDelete}个，不可删除{cannotDelete}个，是否删除可删部分',
                    confirmDelete: '是否确认删除编号为{id}的数据项？',
                    confirmStatusChange: '是否确认{action}数据编号为{id}的表元数据吗？',
                    statusChangeSuccess: '编号为{id}的表元数据{action}成功!',
                    publish: '发布',
                    unpublish: '取消发布'
                }
            }
        }
    }
}