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
  chat: {
    // === ConversationList ===
    newConversation: 'New Conversation',
    searchHistory: 'Search History',
    pinTop: 'Pin to Top',
    unpinTop: 'Unpin',
    renameTitle: 'Rename Title',
    titleLabel: 'Title',
    titlePlaceholder: 'Please enter title',
    titleRequired: 'Title cannot be empty',
    renameSuccess: 'Rename successful',
    confirmDeleteConversation: 'Are you sure to delete conversation - {title}?',
    conversationDeleted: 'Conversation deleted',
    pinned: 'Pinned',
    today: 'Today',
    oneDayAgo: '1 day ago',
    threeDaysAgo: '3 days ago',
    sevenDaysAgo: '7 days ago',
    thirtyDaysAgo: '30 days ago',

    // === DataScopeConfig ===
    newChat: 'New Chat',
    dimensionTablesCount: '+ {count} dimension tables',
    dataScope: 'Data Scope',
    configureDataScope: 'Please configure the current data scope',
    dataSource: 'Data Source',
    selectDataSource: 'Please select data source',
    factTable: 'Fact Table',
    selectFactTable: 'Please select fact table',
    dimensionTable: 'Dimension Table',
    selectDimensionTable: 'Please select dimension table',
    confirmScopeAndStart: 'Confirm Scope and Start Q&A',
    setAssociation: 'Set Association',
    setAssociationTitle: 'Set Association',
    selectDimensionTableName: 'Please select dimension table',
    selectDimensionColumn: 'Please select dimension column',
    fieldName: 'Field Name',
    chineseName: 'Chinese Name',
    dataType: 'Data Type',
    dimensionTableShort: 'Dim Table',
    dimensionColumn: 'Dim Column',
    cannotIdentifyAssociation: 'Association cannot be auto-identified. Set manually?',
    cannotConfirmSession: 'Cannot determine current session ID. Please save config and start Q&A.',
    selectDimensionColumnForField: 'Field [{name}] has selected a dimension table, please select the corresponding dimension column',
    setAtLeastOneAssociation: 'Please set at least one association',
    setAssociationSuccess: 'Association set successfully',

    // === Message ===
    insight: 'Smart Insight',
    analyzing: 'Analyzing...',
    suggestedAsk: 'Try asking',
    relationshipNotIdentified: 'Association cannot be auto-identified',
    dialogError: 'Dialog error',
    analyzingData: 'Analyzing data and generating report, please wait...',
    thinking: 'Thinking...',
    visualization: 'Visualization',
    detailData: 'Detail Data',
    data: 'Data',
    dataLabel: 'Data {n}',
    downloadChart: 'Download Chart',
    copySuccess: 'Copied successfully!',
    exportSuccess: 'Exported successfully!',
    exportFailed: 'Export failed, please retry!',
    exporting: 'Exporting, please wait...',
    chartFile: 'Chart_{time}',
    detailFile: 'Detail Data_{time}',
    confirmDeleteMessage: 'Are you sure to delete?',

    // === MessageListEmpty ===
    welcomeGreeting: 'Hello, I am qData Smart Q&A, nice to meet you!',
    welcomeSubheading: 'Simplifying complexity, making data analysis more efficient.',
    inputPlaceholder: 'Ask qData Smart Q&A... (Shift+Enter for newline, Enter to send)',
    selectModel: 'Select Model',
    answerType: 'Answer Type',
    disclaimer: 'This feature is powered by qData Smart Q&A. Answers may not always be accurate.',
    configureDataScopeFirst: 'Please configure the current data scope first!',

    // === MessageListEmpty2 ===
    lingtongAI: 'Lingtong AI',

    // === MessageNewConversation ===
    startConversation: 'Click the button below to start your conversation',

    // === Chat Index ===
    clearSession: 'Clear Session',
    navDown: 'Down',
    navUp: 'Up',
    send: 'Send',
    stop: 'Stop',
    cannotSwitchDuringConversation: 'Cannot switch during conversation!',
    cannotDeleteDuringAnswer: 'Cannot delete during answer!',
    confirmClearMessages: 'Are you sure to clear all messages?',
    sendFailedEmpty: 'Send failed: content is empty!',
    selectAnswerType: 'Please select answer type (Smart Q&A or Smart Chart) first!',

    // === AssistantReportCard ===
    quantity: 'Quantity',

    // === MessageListEmpty2 prompt ===
    promptWeather: 'What\'s the weather today?',
    promptPoem: 'Write a nice poem?',

    // === constants.js ===
    smartChart: 'Smart Chart',
    smartQA: 'Smart Q&A'
  },
  model: {
    modelName: 'Model Name',
    modelNamePlaceholder: 'Please enter model name',
    platform: 'Platform',
    selectPlatform: 'Please select platform',
    apiUrl: 'API URL',
    apiUrlPlaceholder: 'Please enter API URL',
    apiKey: 'API Key',
    apiKeyPlaceholder: 'Please enter API key',
    sortOrder: 'Sort Order',
    maxLengthChars: '500 characters',
    addModel: 'Add Model',
    editModel: 'Edit Model',
    modelDetail: 'Model Detail',
    modelNameRequired: 'Model name cannot be empty',
    platformRequired: 'Platform cannot be empty',
    apiAtLeastOne: 'At least one of API URL and API Key must be filled',
    modelImport: 'Model Import',
    importResult: 'Import Result',
    clickUpload: 'Click to Upload',
    updateExistingModels: 'Update existing model data',
    confirmDeleteModel: 'Are you sure to delete model with ID "{ids}"?',
    confirmStatusChange: 'Are you sure to "{status}" topic "{name}"?',
    statusSuccess: '{status} successful'
  }
}

