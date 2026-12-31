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
                impactAnalysis: 'Impact Analysis',
                versionManagement: 'Version & Changes',
                dbName: 'Database Name',
                tableName: 'Table Name',
                columnName: 'Column Name',
                columnComment: 'Column Comment',
                businessDomain: 'Business Domain',
                dataStandard: 'Data Standard',
                dataQuality: 'Data Quality',
                columnLength: 'Column Length',
                columnPrecision: 'Column Precision',
                columnScale: 'Column Scale',
                defaultValue: 'Default Value',
                pkFlag: 'Is Primary Key',
                fkFlag: 'Is Foreign Key',
                nullableFlag: 'Is Nullable'
            },
            database: {
                tableList: 'Table List',
                versionManagement: 'Version & Changes',
                dbName: 'Database Name',
                dbType: 'Database Type',
                tableCount: 'Table Count',
                version: 'Version'
            },
            table: {
                tableInfo: 'Table information',
                columnList: 'Column List',
                versionManagement: 'Version & Changes',
                tableName: 'Table Name',
                tableComment: 'Table Comment',
                sourceSystem: 'Source System',
                dbName: 'Database Name',
                version: 'Version'
            }
        }
    },
    unreleased: {
        structured: {
            table: {
                detail: {
                    baseInfo: 'Basic Info',
                    columnList: 'Column List',
                    versionManagement: 'Version & Changes',
                    sourceSystem: 'Source System',
                    dbType: 'Database Type',
                    version: 'Version',
                    dbName: 'Database Name',
                    tableComment: 'Table Comment',
                    basicInfo: 'Basic Info',
                    techInfo: 'Technical Info',
                    businessInfo: 'Business Info',
                    belongingLayer: 'Layer',
                    belongingSystem: 'System',
                    datasourceName: 'Data Source Name',
                    ip: 'IP',
                    port: 'Port',
                    username: 'Account',
                    storageType: 'Storage Type',
                    storageSize: 'Storage Size',
                    techLeader: 'Technical Lead',
                    techLeaderPhone: 'Technical Lead Phone',
                    isMasterTable: 'Is Master Table',
                    masterFlag: 'Is Master Table',
                    tempFlag: 'Is Temp Table',
                    businessLeader: 'Business Lead',
                    businessLeaderPhone: 'Business Lead Phone',
                    columnName: 'Column Name',
                    columnComment: 'Column Comment',
                    dataElem: 'Data Element',
                    columnType: 'Column Type',
                    columnLength: 'Column Length',
                    columnPrecision: 'Column Precision',
                    columnPrecisionPlaceholder: 'Please enter column precision',
                    columnScale: 'Column Scale',
                    columnScalePlaceholder: 'Please enter column scale',
                    businessDefinition: 'Business Definition',
                    businessDefinitionPlaceholder: 'Please enter business definition',
                    measuringUnit: 'Measuring Unit',
                    measuringUnitPlaceholder: 'Please enter measuring unit',
                    nullableFlag: 'Is Required',
                    defaultValue: 'Default Value',
                    defaultValuePlaceholder: 'Please enter default value',
                    pkFlag: 'Is Primary Key',
                    fkFlag: 'Is Foreign Key',
                    updateMsg: 'Change Description',
                    columnScaleColumn: 'Decimal Places',
                    fieldDetailTitle: 'Column Metadata Details',
                    editFieldTitle: 'Edit Column Metadata',
                    fieldUpdateSuccess: 'Column metadata updated.',
                    fieldListTip: 'View column metadata such as names, comments, types, lengths, precision, and key constraints.',
                    fieldsLocked: 'Published metadata locks column information and status.',
                    linkCodeTable: 'Link Code Table',
                    selectCodeTable: 'Select Code Table',
                    codeTable: 'a code table',
                    linkDataElem: 'Link Data Elements',
                    selectDataElem: 'Select Data Elements',
                    dataElement: 'data elements',
                    viewDataElem: 'View Data Element',
                    viewSensitiveLevel: 'View Security Level',
                    sensitiveLevelDetail: 'Security Level Detail',
                    levelName: 'Level Name',
                    replaceRule: 'Replace Rule',
                    startCharLoc: 'Start Char Position',
                    endCharLoc: 'End Char Position',
                    replaceContent: 'Replace Content',
                    restore: 'Restore',
                    compareVersion: 'Compare versions',
                    cancelFinal: 'Undo finalization',
                    cancelFinalConfirm: 'Undo finalization of this version?',
                    setFinal: 'Finalize',
                    setFinalConfirm: 'Finalize this version?',
                    changeDetail: 'Change details',
                    operatorName: 'Operator',
                    changeLog: {
                        initial: 'Initial collection',
                        added: 'Added columns ({first}): {second}',
                        deleted: 'Deleted columns ({first}): {second}',
                        updated: 'Updated columns ({first}): {second}',
                        comment: 'Table comment changed: {first} → {second}',
                        indexes: 'Table indexes changed: {first} → {second}',
                        storage: 'Table storage size changed: {first} → {second}',
                    },
                    versionTime: 'Version created',
                    actions: 'Actions',
                    baseVersion: 'Base version',
                    targetVersion: 'Comparison version',
                    selectVersion: 'Select a version',
                    fieldCount: 'Column count',
                    allFields: 'All columns',
                    filterFields: 'Search columns',
                    versionOrderWarning: 'The base version cannot be newer than the comparison version. Please select again.',
                    red: 'Red',
                    green: 'Green',
                    yellow: 'Yellow',
                    deletedField: ' means deleted, ',
                    addedField: ' means added, ',
                    modifiedField: ' means modified',
                    flagYes: 'Yes',
                    flagNo: 'No',
                    versionDetail: 'Version Detail',
                    updateType: 'Change Type',
                    activeVersion: 'Current Version',
                    createdBy: 'Created By',
                    createdTime: 'Created Time',
                    createByPlaceholder: 'Please enter create by',
                    createTimePlaceholder: 'Please enter create time',
                    rollback: 'Rollback',
            },
                handle: {
                    selectDbName: 'Please select database name',
                    autoGetSourceSystem: 'Auto-get source system',
                    inputTableName: 'Please enter table name',
                    inputTableComment: 'Please enter table comment',
                    selectBelongingLayer: 'Please select layer',
                    inputBelongingSystem: 'Please enter system',
                    datasourceName: 'Data Connection Name',
                    selectDatasourceName: 'Please select data connection name',
                    inputDbType: 'Please enter database type',
                    inputIp: 'Please enter IP',
                    inputPort: 'Please enter port',
                    inputUsername: 'Please enter account',
                    inputStorageType: 'Please enter storage type',
                    selectTechLeader: 'Please select technical lead',
                    inputTechLeaderPhone: 'Please enter technical lead phone',
                    businessLeader: 'Business Lead',
                    selectBusinessLeader: 'Please select business lead',
                    businessLeaderPhone: 'Business Lead Phone',
                    inputBusinessLeaderPhone: 'Please enter business lead phone',
                    isTempTable: 'Is Temp Table',
                    saveDraft: 'Save Draft',
                    backToList: 'Back to List',
                    confirmAndExit: 'Confirm and Exit',
                    tableMetadataSuccess: 'Table metadata successful!',
                    draftSuccess: 'Table metadata draft saved!',
                    sourceSystemRequired: 'Source system cannot be empty',
                    inputUpdateMsg: 'Please enter change description'
                },
                list: {
                    confirmBatchDelete: 'Can delete {canDelete}, cannot delete {cannotDelete}. Delete the deletable items?',
                    confirmDelete: 'Are you sure to delete item with ID {id}?',
                    confirmStatusChange: 'Are you sure to {action} table metadata with ID {id}?',
                    statusChangeSuccess: 'Table metadata with ID {id} {action} successful!',
                    publish: 'Publish',
                    unpublish: 'Unpublish'
                }
            }
        }
    }
}
