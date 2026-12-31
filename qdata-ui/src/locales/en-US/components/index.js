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
  catEditDialog: {
    parentIdLabel: 'Parent Category',
    parentIdPlaceholder: 'Please select parent',
    enable: 'Enable',
    disable: 'Disable',
    sortOrder: 'Sort Order',
    charLimit: '500 characters',
    nameLabel: 'Category Name',
    namePlaceholder: 'Please enter {nameLabel}',
    parentIdRequired: 'Parent category cannot be empty',
    codeRequired: 'Code cannot be empty',
    nameRequired: '{nameLabel} cannot be empty',
    addTitle: 'Add {nameLabel}',
    modifyTitle: 'Edit {nameLabel}',
    editTitle: 'Edit'
  },
  catPage: {
    nameLabel: 'Category Name',
    titleBase: 'Category',
    sortOrder: 'Sort Order',
    parentCat: 'Parent Category',
    enable: 'Enable',
    disable: 'Disable',
    confirmEnableDisable: 'Confirm to "{text}" "{name}" {titleBase}?',
    operationSuccess: '{text} successful',
    addTitle: 'Add {titleBase}',
    modifyTitle: 'Modify {titleBase}',
    deleteConfirm: 'Are you sure to delete the {titleBase} data item with ID "{id}"?',
    batchDeleteConfirm: '{canDeleteCount} can be deleted, {cannotDeleteCount} cannot be deleted. Delete deletable items?',
    executeSuccess: 'Execution successful',
    batchDeleteAllConfirm: '{count} can be deleted, 0 cannot be deleted. Delete deletable items?'
  },
  crontab: {
    second: 'Second',
    minute: 'Minute',
    hour: 'Hour',
    day: 'Day',
    month: 'Month',
    week: 'Week',
    year: 'Year',
    timeExpression: 'Time Expression',
    cronExpression: 'Cron Expression',
    secondLevelError: 'Second-level scheduling is not allowed!'
  },
  crontabSecond: {
    wildcard: 'Second, allowed wildcards[, - * /]',
    cycleFrom: 'Cycle from',
    cycleTo: '-',
    seconds: 'seconds',
    startFrom: 'From',
    executeEvery: 'seconds, execute every',
    executeOnce: 'seconds',
    specify: 'Specify'
  },
  deleteConfirmDialog: {
    itemVerificationText: "{name} item {id}",
    delete: 'Delete',
    warning: 'Warning:',
    cannotUndo: 'Deletion cannot be undone! Please proceed with caution!',
    deletePrompt: 'This operation will permanently delete the data item with ID',
    deletePromptSuffix: ', and may cancel associated relationships.',
    confirmInputPrompt: 'To prevent accidental deletion, please enter the following to confirm:',
    inputPlaceholder: 'Please enter {verificationText} to confirm',
    confirmDelete: 'Confirm Delete',
    inputError: 'Please enter the correct verification text: {verificationText}',
    defaultVerifyText: 'Delete Now'
  },
  deptTree: {
    searchPlaceholder: 'Please enter department name',
    defaultTitle: 'Category',
    addChild: 'Add Child',
    addSibling: 'Add Sibling',
    edit: 'Edit',
    deleteConfirm: 'Are you sure to delete "{name}"?'
  },
  logDialog: {
    title: 'Log Details',
    copySuccess: 'Copy successful!'
  },
  qtWrap: {
    hideSearch: 'Hide Search',
    showSearch: 'Show Search',
    showHideColumns: 'Show/Hide Columns'
  },
  qtSearchBar: {
    inputPlaceholder: 'Please enter {label}',
    selectPlaceholder: 'Please select {label}'
  },
  rightToolbar: {
    hideSearch: 'Hide Search',
    showSearch: 'Show Search',
    showHideColumns: 'Show/Hide Columns',
    show: 'Show',
    hide: 'Hide',
    dialogTitle: 'Show/Hide',
    collapse: 'Collapse',
    expand: 'Expand'
  },
  fileUploadbtn: {
    fileFormatError: 'Invalid file format. Please upload {fileTypes} files',
    fileSizeError: 'File size cannot exceed {fileSize}MB',
    uploadError: 'File upload failed',
    exceedLimit: 'Maximum {limit} files allowed'
  },
  fileUpload2: {
    fileFormatError: 'Invalid file format. Please upload {fileTypes} files!',
    exceedLimit: 'Cannot upload more than {limit} files!',
    uploadError: 'File upload failed',
    uploading: 'Uploading file, please wait...'
  },
  sqlEditorConfigView: {
    basicConfig: 'Basic Configuration',
    taskPriority: 'Task Priority:',
    taskPriorityPlaceholder: 'Please select task priority',
    workerGroup: 'Worker Group:',
    workerGroupPlaceholder: 'Please enter Worker group',
    failRetryTimes: 'Retry Times:',
    failRetryTimesPlaceholder: 'Please enter retry times',
    times: 'times',
    failRetryInterval: 'Retry Interval:',
    failRetryIntervalPlaceholder: 'Please enter retry interval',
    minutes: 'min',
    delayTime: 'Delay Time:',
    delayTimePlaceholder: 'Please enter delay time',
    jobManagerMemory: 'JobManager Memory',
    jobManagerMemoryPlaceholder: 'Please enter JobManager memory',
    taskManagerMemory: 'TaskManager Memory',
    taskManagerMemoryPlaceholder: 'Please enter TaskManager memory',
    slot: 'Slot Count',
    slotPlaceholder: 'Please enter slot count',
    taskManager: 'TaskManager Count',
    taskManagerPlaceholder: 'Please enter TaskManager count',
    parallelism: 'Parallelism',
    parallelismPlaceholder: 'Please enter parallelism',
    yarnQueue: 'Yarn Queue',
    yarnQueuePlaceholder: 'Please enter Yarn queue (optional)',
    driverCores: 'Driver Cores',
    driverCoresPlaceholder: 'Please enter driver cores',
    driverMemory: 'Driver Memory',
    driverMemoryPlaceholder: 'Please enter driver memory',
    numExecutors: 'Executor Count',
    numExecutorsPlaceholder: 'Please enter executor count',
    executorMemory: 'Executor Memory',
    executorMemoryPlaceholder: 'Please enter executor memory',
    executorCores: 'Executor Cores',
    executorCoresPlaceholder: 'Please enter executor cores',
    otherConfig: 'Other Configuration',
    dataConnectionType: 'Data Connection Type:',
    datasourceConnection: 'Datasource Connection:',
    datasourceConnectionPlaceholder: 'Please select datasource connection',
    sqlType: 'SQL Type:',
    segmentSymbol: 'Segment Symbol:',
    segmentSymbolPlaceholder: 'Please enter segment symbol',
    paramsConfig: 'Parameter Configuration',
    customParams: 'Custom Parameters:',
    paramNamePlaceholder: 'Parameter Name',
    paramTypePlaceholder: 'Please select parameter type',
    paramValuePlaceholder: 'Value',
    addConfigItem: 'Add Configuration Item',
    nonQuery: 'Non-Query',
    storedProcedure: 'Stored Procedure',
    sparkSql: 'SparkSql Development',
    flinkSql: 'FlinkSql Development',
    taskPriorityRequired: 'Task priority cannot be empty',
    workerGroupRequired: 'Worker group cannot be empty',
    datasourceIdRequired: 'Datasource connection cannot be empty',
    sqlTypeRequired: 'SQL type cannot be empty'
  },
  datasource: {
    ossAliyun: 'OSS (Alibaba Cloud)',
    api: 'API Interface',
    file: 'Excel, CSV Files',
    flinkBatch: 'Flink Batch',
    flinkStream: 'Flink Stream'
  },
  crontabResult: {
    lastFiveRunTimes: 'Last 5 Run Times',
    calculating: 'Calculating...',
    noResults: 'No results meet the conditions!',
    limitedResults: 'Only {count} results in the last 100 years!'
  },
  markdownView: {
    reference: 'Reference',
    copy: 'Copy',
    thinking: 'Thinking...',
    copySuccess: 'Copy successful!'
  },
  filePreview: {
    loading: 'Loading file…',
    retry: 'Retry',
    loadFailed: 'Failed to load the file: {reason}',
    notFound: 'The file does not exist or has been deleted'
  },
  sqlEditorConsole: {
    fetchLatestData: 'Fetch Latest Data',
    checkJob: 'Check Job',
    executeJob: 'Execute Job',
    buildConfig: 'Build Configuration'
  },
  topNav: {
    moreMenus: 'More Menus'
  },
  editor: {
    placeholder: 'Please enter content',
    save: 'Save',
    text: 'Text',
    heading1: 'Heading 1',
    heading2: 'Heading 2',
    heading3: 'Heading 3',
    heading4: 'Heading 4',
    heading5: 'Heading 5',
    heading6: 'Heading 6',
    standardFont: 'Standard Font',
    serifFont: 'Serif Font',
    monospaceFont: 'Monospace Font',
    linkPlaceholder: 'Enter link address:',
    videoPlaceholder: 'Enter video address:',
    imageFormatError: 'Invalid image format!',
    fileSizeError: 'File size cannot exceed {size} MB!',
    imageUploadFailed: 'Image upload failed'
  },
  settings: {
    themeSettings: 'Theme Settings',
    themeColor: 'Theme Color',
    layoutSettings: 'Layout Settings',
    tagsView: 'Enable Tags-Views',
    fixedHeader: 'Fixed Header',
    showLogo: 'Show Logo',
    dynamicTitle: 'Dynamic Title',
    saveSettings: 'Save Settings',
    resetSettings: 'Reset Settings',
    savingLoading: 'Saving to local storage, please wait...',
    resetLoading: 'Clearing settings cache and refreshing, please wait...'
  },
  tagsView: {
    refreshPage: 'Refresh Page',
    closeCurrent: 'Close Current',
    closeOthers: 'Close Others',
    closeLeft: 'Close Left',
    closeRight: 'Close Right',
    closeAll: 'Close All'
  },
  cleanRule: {
    numberBoundary: 'Number Boundary Adjustment',
    decimalFormatter: 'Decimal Places',
    affixEditor: 'Field Prefix/Suffix Standardization',
    enumMap: 'Enum Value Mapping Standardization',
    combinerFieldUnique: 'Deduplication by Combined Fields',
    regexReplace: 'Regular Expression Replacement',
    cleanExpiredData: 'Clean Expired Records',
    longFieldTruncator: 'Long Field Truncation',
    emptyRule: 'Delete Empty Combined Fields',
    fieldToLower: 'Convert Field to Lowercase',
    dateFormatter: 'Date Format Standardization',
    trimSpace: 'Remove Field Spaces',
    placeholder: 'Placeholder Rule'
  }
}
