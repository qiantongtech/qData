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
  task: {
    structured: {
      deleteSelected: 'Delete selected',
      taskInfo: 'Task information',
      collectionSource: 'Collection source',
      taskScheduleStatus: 'Task / schedule status',
      scheduleAndLastRun: 'Schedule / last run time',
      collectionInfo: 'Collection details',
      tableCountValue: 'Tables: {count}',
      durationValue: 'Duration: {seconds} s',
      taskName: 'Task Name',
      taskNamePlaceholder: 'Please enter task name',
      sourceSystem: 'Source System',
      sourceSystemPlaceholder: 'Please select source system',
      datasourceName: 'Data Connection Name',
      datasourceNamePlaceholder: 'Please select data connection name',
      dbType: 'Database Type',
      dbTypePlaceholder: 'Please enter database type',
      ip: 'IP Address',
      ipPlaceholder: 'Please enter IP address',
      port: 'Port',
      portPlaceholder: 'Please enter port',
      username: 'Account',
      usernamePlaceholder: 'Please enter account',
      cronExpression: 'Schedule Period',
      cronExpressionPlaceholder: 'Please configure schedule period',
      cronConfig: 'Configure',
      cronGenerator: 'Cron Expression Generator',
      cronTip: 'Supports Cron expressions, e.g. 0 0 * * * means execute at midnight daily',
      leader: 'Responsible Person',
      leaderPlaceholder: 'Please select responsible person',
      leaderPhone: 'Responsible Person Phone',
      leaderPhonePlaceholder: 'Please enter responsible person phone',
      leaderInfo: 'Contact number of the responsible person, automatically displayed along with the responsible person',
      contactPhoneInfo: 'The person in charge for task maintenance, used for abnormal follow-up and traceability',
      collectionMode: 'Collection Mode',
      collectionScope: 'Collection Scope',
      selectSourceDb: 'Source DB',
      selectSelectedDb: 'Selected Source DB',
      inputDbName: 'Please enter physical database name',
      description: 'Description',
      descriptionPlaceholder: 'Please enter description',
      remark: 'Remark',
      remarkPlaceholder: 'Please enter remark',
      sourceSystemDescription: 'Specifies the source system the collection task belongs to for categorized management',
      taskNameDescription: 'Unique task identifier used to search for and distinguish collection tasks',
      datasourceDescription: 'Selects the database connection whose metadata will be collected',
      dbTypeDescription: 'Database type, filled automatically from the selected data source',
      ipDescription: 'Database server address, filled automatically from the selected data source',
      portDescription: 'Database service port, filled automatically from the selected data source',
      usernameDescription: 'Database connection account, filled automatically from the selected data source',
      leaderDescription: 'Person responsible for task maintenance, exception follow-up, and traceability',
      leaderPhoneDescription: 'Phone number of the responsible person, filled automatically when selected',
      collectionModeDescription: 'Defines how the task collects metadata',
      schedulerDescription: 'Selects the scheduler that triggers collection tasks as planned',
      cronExpressionDescription: 'Defines when and how often the task collects data automatically',
      collectionScopeDescription: 'Collects all databases or only selected databases',
      descriptionDescription: 'Records the task objective, collected content, and business purpose',
      remarkDescription: 'Records any other supplementary information',
      sourceSystemName: 'Source System',
      taskStatus: 'Task Status',
      schedulerStatus: 'Schedule Status',
      personCharge: 'Responsible Person',
      lastExecuteTime: 'Last Execution Time',
      nextExecuteTime: 'Next Execution Time',
      publish: 'Publish',
      cancelPublish: 'Cancel Publish',
      online: 'Online',
      offline: 'Offline',
      addTask: 'Add Collection Task',
      editTask: 'Edit Task',
      collectInstance: 'Collection Instance',
      executeOnce: 'Execute Once',
      executeSuccess: 'Execution Successful',
      collectInstanceTab: 'Collection Instance',
      baseInfoTab: 'Basic Info',
      taskId: 'Task ID',
      confirmDelete: 'Are you sure to delete item with ID {id}?',
      confirmDeleteSelected: 'Can delete {count}, cannot delete {notDeleteCount}. Delete the deletable items?',
      confirmPublish: 'Are you sure to {action} task {name}?',
      confirmScheduler: 'Are you sure to {action} schedule task for {name}?',
      publishSuccess: '{name} {action} task successful!',
      schedulerSuccess: '{name} {action} schedule task successful!',
      sourceSystemRequired: 'Please select source system',
      taskNameRequired: 'Please enter task name',
      taskNameLength: 'Length must be between 2 and 20 characters',
      datasourceRequired: 'Please select data connection name',
      dbTypeRequired: 'Please enter database type',
      ipRequired: 'Please enter database IP',
      portRequired: 'Please enter database port',
      usernameRequired: 'Please enter database username',
      cronRequired: 'Please configure schedule period',
      collectionModeRequired: 'Please select collection mode',
      collectionScopeRequired: 'Please select collection scope',
      selectedDbRequired: 'Please select source database',
      viewLog: 'View Log',
      downloadLog: 'Download Log',
      collectTableCount: 'Collected Table Count',
      collectStatus: 'Collection Status',
      collectDuration: 'Collection Duration (s)',
      collectTimeRange: 'Collection Time Range',
      changeCount: 'Change Count',
      runStatus: 'Run Status',
      failCause: 'Failure Cause',
      add: 'Add',
      delete: 'Delete',
      change: 'Change',
      fail: 'Failed'
    }
  },
  instance: {
    structured: {
      taskName: 'Task Name',
      taskNamePlaceholder: 'Please enter task name',
      sourceSystem: 'Source System',
      collectTableCount: 'Collected Table Count',
      collectStatus: 'Collection Status',
      collectDuration: 'Collection Duration (s)',
      collectDateRange: 'Collection Date Range',
      viewLog: 'View Log',
      logDetail: 'Log Details',
      downloadLog: 'Download Log',
      logFileName: '{name}_{id}_log.log',
      tableCount: 'Collected Table Count',
      tableCountDetail: 'Total {total} (Success {success}, Failed {fail})',
      changeCount: 'Change Count',
      changeCountDetail: 'Added {add}, Deleted {del}, Changed {update}',
      failCause: 'Failure Cause',
      id: 'ID'
    }
  }
}
