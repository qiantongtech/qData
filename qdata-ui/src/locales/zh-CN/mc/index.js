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
      deleteSelected: '批量删除',
      taskInfo: '任务信息',
      collectionSource: '采集来源',
      taskScheduleStatus: '任务/调度状态',
      scheduleAndLastRun: '调度周期/最近运行时间',
      collectionInfo: '采集信息',
      tableCountValue: '采集表数：{count}',
      durationValue: '耗时：{seconds} 秒',
      taskName: '任务名称',
      taskNamePlaceholder: '请输入任务名称',
      sourceSystem: '来源系统',
      sourceSystemPlaceholder: '请选择来源系统',
      datasourceName: '数据连接名称',
      datasourceNamePlaceholder: '请选择数据连接名称',
      dbType: '数据库类型',
      dbTypePlaceholder: '请输入数据库类型',
      ip: 'IP地址',
      ipPlaceholder: '请输入IP地址',
      port: '端口号',
      portPlaceholder: '请输入端口号',
      username: '账号',
      usernamePlaceholder: '请输入账号',
      cronExpression: '调度周期',
      cronExpressionPlaceholder: '请配置调度周期',
      cronConfig: '配置',
      cronGenerator: 'Cron表达式生成器',
      cronTip: '支持Cron表达式，如 0 0 * * * 表示每天0点执行',
      leader: '责任人',
      leaderPlaceholder: '请选择责任人',
      leaderPhone: '责任人电话',
      leaderPhonePlaceholder: '请输入责任人电话',
      leaderInfo: '责任人联系电话，随责任人自动带出',
      contactPhoneInfo: '任务维护责任人，用于异常跟进和追溯',
      collectionMode: '采集模式',
      collectionScope: '采集范围',
      selectSourceDb: '来源库',
      selectSelectedDb: '已选来源库',
      inputDbName: '请输入物理库名称',
      description: '描述',
      descriptionPlaceholder: '请输入描述',
      remark: '备注',
      remarkPlaceholder: '请输入备注',
      sourceSystemDescription: '指定采集任务所属的源系统，便于归类管理',
      taskNameDescription: '任务唯一标识，用于检索和区分采集任务',
      datasourceDescription: '选择待采集元数据的数据库连接',
      dbTypeDescription: '数据库类型，随所选数据源自动带出',
      ipDescription: '数据库服务器地址，随所选数据源自动带出',
      portDescription: '数据库服务端口，随所选数据源自动带出',
      usernameDescription: '数据库连接账号，随所选数据源自动带出',
      leaderDescription: '任务维护负责人，用于异常跟进和责任追溯',
      leaderPhoneDescription: '负责人联系电话，随负责人自动带出',
      collectionModeDescription: '定义任务采集元数据的方式',
      schedulerDescription: '选择负责按计划触发采集任务的调度器',
      cronExpressionDescription: '定义任务自动采集的时间和执行频率',
      collectionScopeDescription: '设置采集全部数据库或仅采集指定数据库',
      descriptionDescription: '记录任务目标、采集内容和业务用途',
      remarkDescription: '补充记录其他需要说明的信息',
      sourceSystemName: '来源系统',
      taskStatus: '任务状态',
      schedulerStatus: '调度状态',
      personCharge: '负责人',
      lastExecuteTime: '最近执行时间',
      nextExecuteTime: '下次执行时间',
      publish: '发布',
      cancelPublish: '取消发布',
      online: '上线',
      offline: '下线',
      addTask: '新增采集任务',
      editTask: '修改任务',
      collectInstance: '采集实例',
      executeOnce: '执行一次',
      executeSuccess: '执行成功',
      collectInstanceTab: '采集实例',
      baseInfoTab: '基本信息',
      taskId: '任务编号',
      confirmDelete: '是否确认删除编号为{id}的数据项？',
      confirmDeleteSelected: '可删除{count}个，不可删除{notDeleteCount}个，是否删除可删部分',
      confirmPublish: '是否确认{action}{name}任务？',
      confirmScheduler: '是否确认{action}{name}的调度任务？',
      publishSuccess: '{name}{action}任务成功！',
      schedulerSuccess: '{name}{action}调度任务成功！',
      sourceSystemRequired: '请选择来源系统',
      taskNameRequired: '请输入任务名称',
      taskNameLength: '长度在 2 到 20 个字符',
      datasourceRequired: '请选择数据连接名称',
      dbTypeRequired: '请输入数据库类型',
      ipRequired: '请输入数据库IP',
      portRequired: '请输入数据库端口',
      usernameRequired: '请输入数据库用户名',
      cronRequired: '请配置调度周期',
      collectionModeRequired: '请选择采集模式',
      collectionScopeRequired: '请选择采集范围',
      selectedDbRequired: '请选择已选来源库',
      viewLog: '查看日志',
      downloadLog: '下载日志',
      collectTableCount: '采集表数量',
      collectStatus: '采集状态',
      collectDuration: '采集耗时(s)',
      collectTimeRange: '采集起止时间',
      changeCount: '变更数量',
      runStatus: '运行状态',
      failCause: '失败原因',
      add: '新增',
      delete: '删减',
      change: '变更',
      fail: '失败'
    }
  },
  instance: {
    structured: {
      taskName: '任务名称',
      taskNamePlaceholder: '请输入任务名称',
      sourceSystem: '来源系统',
      collectTableCount: '采集表数量',
      collectStatus: '采集状态',
      collectDuration: '采集耗时(s)',
      collectDateRange: '采集起止时间',
      viewLog: '查看日志',
      logDetail: '日志详情',
      downloadLog: '下载日志',
      logFileName: '{name}_{id}_日志.log',
      tableCount: '采集表数量',
      tableCountDetail: '总数 {total}（成功 {success}，失败 {fail}）',
      changeCount: '变更数量',
      changeCountDetail: '新增 {add}，删减 {del}，变更 {update}',
      failCause: '失败原因',
      id: '编号'
    }
  }
}
