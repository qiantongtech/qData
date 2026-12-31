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
  resource: {
    enableAction: "启用",
    disableAction: "禁用",
    resourceName: "资源名称",
    resourceType: "资源类型",
    fileType: "文件类型",
    engineType: "计算类型",
    status: "状态",
    id: "编号",
    info: "资源信息",
    path: "存储路径",
    refCount: "任务引用数",
    size: "大小",
    owner: "责任人",
    creator: "创建人",
    createdAt: "创建时间",
    updatedAt: "更新时间",
    action: "操作",
    enabled: "启用",
    disabled: "禁用",
    inactive: "停用",
    all: "全部",
    add: "新增",
    edit: "修改",
    delete: "删除",
    download: "下载",
    detail: "详情",
    back: "返回",
    cancel: "取消",
    confirm: "确认",
    close: "关闭",
    save: "保存",
    more: "更多",
    taskOffline: "离线脚本",
    taskRealtime: "实时脚本",
    success: "成功",
    failure: "失败",
    running: "运行中",
    notRun: "未运行",
    noEngine: "无归属引擎",
    docs: "文档",
    dataConfig: "数据与配置",
    scriptsCode: "脚本与代码",
    archivesImages: "压缩包与图片",
    copied: "已复制存储路径",
    copyManually: "请手动复制：",
    projectRequired: "请先选择项目",
    detailLoadFailed: "未能加载资源详情",
    resourceList: "资源文件",
    udfFunctions: "UDF 函数",
    pickFileType: "请选择文件类型",
    batchEnable: "批量启用",
    batchDisable: "批量禁用",
    batchDelete: "批量删除",
    selectedCount: "已选择 {count} 条",
    copyPath: "复制存储路径",
    editResource: "修改资源",
    deleteResource: "删除资源",
    emptyResources: "暂无符合条件的资源",
    invalidFileType: "请输入有效的文件类型",
    disableHasRefs: "已被任务引用的资源不能禁用，请先解除引用。",
    newResource: "新增资源",
    formHelp: "资源用于管理数据开发过程中所需的脚本、依赖包、配置文件及其他文件资源，创建后可在列表查看和复制当前版本的存储路径。",
    enterName: "请输入资源名称",
    pickResourceType: "请选择资源类型",
    jarUsage: "JAR 用途",
    taskJar: "任务 JAR",
    functionJar: "函数 JAR",
    detectedType: "识别结果 {type}",
    autoDetect: "选择文件后会尝试识别，也可以手动输入。",
    useDetected: "使用识别结果",
    projectEngine: "Spark（当前项目计算引擎）",
    anyEngineHelp: "不限定计算引擎，使用时需符合任务运行环境要求。",
    engineHelp: "资源归属于该计算引擎，使用时需符合该引擎的运行要求。",
    upload: "上传文件",
    dropFile: "点击或拖拽文件至此处上传",
    currentVersionTag: "当前版本 V{version}",
    fileSelected: "已选择",
    replaceFile: "更换文件",
    removeFile: "移除文件",
    changeNote: "变更说明",
    changeNotePlaceholder: "选填。文件内容变化时记录到新版本。",
    pickOwner: "请选择责任人",
    contact: "联系方式",
    autoContact: "选择责任人后自动填入",
    description: "描述",
    descriptionPlaceholder: "可填写资源用途、适用任务和使用说明",
    jarHelp: "Java 归档文件，用于任务依赖、函数包引用。",
    fileHelp: "普通文件，用于存放配置文件、脚本、业务字典、压缩包等。",
    resourceTypeHelp: "请选择资源类型，平台将根据类型校验文件格式。",
    jarFiles: "支持 .jar",
    anyFileFormat: "支持任意格式，上传后自动识别文件类型",
    resourceTypeFirst: "请先选择资源类型",
    versionHelp: "更换文件且内容发生变化时生成新版本，原文件版本保留。",
    uploadLimit: "单个资源对应一个文件，文件大小上限为 500 MB。",
    selectRequired: "请选择",
    fileTypeLength: "请输入有效的文件类型，最多 20 个字符",
    selectFileType: "请选择文件类型",
    characterUnit: "个字符",
    dropFileLead: "将文件拖到此处，或",
    selectUpload: "点击上传",
    resourceInfo: "资源信息",
    operationCheckFailed: "未能确认哪些资源可操作，请刷新后重试。",
    operationResultFailed: "未能确认操作结果，请刷新后查看资源状态。",
    noEligibleDelete: "所选资源均不可删除。资源须先禁用，并解除所有任务引用。",
    jarOnly: "JAR 类型仅支持 .jar 文件",
    fileTooLarge: "单个资源文件不能超过 500 MB",
    fileRequired: "请上传资源文件",
    saved: "资源已保存",
    created: "资源已创建，生成版本 1.0.0",
    fileTypeDialog: "选择文件类型",
    fileTypeInput: "请输入文件类型",
    fileTypeSearch: "搜索文件类型",
    fileTypeCategories: "文件类型分类",
    customType: "使用自定义类型“{type}”",
    emptyTypes: "暂无匹配的文件类型",
    typeCount: "共 {count} 种文件类型",
    clear: "清空",
    fileTypePlaceholder: "选择文件后自动识别，支持选择或输入",
    versionNo: "版本号",
    current: "当前",
    uploading: "上传中",
    fileName: "文件名称",
    fileSize: "文件大小",
    fileSource: "文件来源",
    local: "本地",
    operator: "操作人",
    versionCreated: "版本生成时间",
    emptyVersions: "暂无版本记录",
    taskStatusLabel: "任务状态：",
    taskEnabled: "任务已启用",
    taskDisabled: "任务已禁用",
    scheduleStatusLabel: "调度状态：",
    scheduleOnline: "调度已上线",
    scheduleOffline: "调度未上线",
    taskDetail: "任务详情",
    referencedResources: "引用资源",
    name: "名称",
    referencedVersion: "引用版本",
    currentResource: "当前资源",
    emptyReferences: "暂无引用资源",
    basic: "基本信息",
    versions: "版本与变更",
    taskInfo: "任务信息",
    lastRun: "最近执行信息",
    runControl: "运行控制",
    strategySchedule: "策略与调度",
    parallel: "并行",
    serialWait: "串行等待",
    serialDiscard: "串行抛弃",
    serialPriority: "串行优先",
    currentVersion: "当前版本",
    localUpload: "本地上传",
    ownerContact: "责任人联系方式",
    taskName: "任务名称",
    taskType: "任务类型",
    taskStatus: "任务状态",
    executionStatus: "执行状态",
    executionPolicy: "执行策略",
    executionPlan: "执行计划",
    taskDescription: "任务描述",
    pickDate: "请选择日期",
    emptyMatchingTasks: "暂无符合条件的任务",
    emptyTaskRefs: "暂无引用当前资源的{type}",
    minutesSeconds: "{minutes}分{seconds}秒",
    seconds: "{seconds}秒",
    functionName: "函数名称",
    engine: "引擎",
    functionType: "函数类型",
    resourceId: "资源 ID",
    versionId: "版本 ID",
    className: "实现类名",
    example: "调用示例",
    remark: "备注",
    function: "函数",
    scalar: "标量函数",
    table: "表函数",
    aggregate: "聚合函数",
    class: "实现类",
    enterRequired: "请输入",
    validId: "请输入有效 ID",
    saveSuccess: "保存成功",
    deleteSuccess: "删除成功",
    statusLabel: "{name}状态",
    namedTarget: "资源「{name}」",
    enableQuestion: "确认启用{target}？",
    disableQuestion: "确认禁用{target}？",
    enableResource: "启用资源",
    disableResource: "禁用资源",
    enabledCount: "已启用 {count} 条",
    disabledCount: "已禁用 {count} 条",
    noEligibleStatus: "所选资源中没有可{action}的记录。",
    batchStatusQuestion: "确认{action}符合条件的 {count} 条记录吗？",
    statusSkipped: "不可{action}的 {count} 条记录将保留原状态。",
    confirmStatus: "确认{action}",
    statusFailed: "{action}失败，所选资源的状态均未变更，请刷新后重试。",
    statusPartial: "{action}完成，成功 {count} 条，失败 {failed} 条。",
    confirmDelete: "确认删除",
    singleDeleteQuestion: "确认删除资源「{name}」及其历史版本吗？此操作不可撤销。",
    batchDeleteQuestion: "确认删除符合条件的 {count} 条记录吗？",
    deleteRetained: "不可删除的 {count} 条记录将保留，不影响本次删除操作。",
    batchDeleteSuccess: "批量删除成功，已成功删除 {count} 条记录。",
    deletePartial: "批量删除完成，成功删除 {count} 条，删除失败 {failed} 条。",
    batchDeleteFailed: "批量删除失败，所选记录均未删除，请修改后重试。",
    deleteFailed: "删除失败，资源未被删除，请检查资源状态和任务引用后重试。",
    addFunction: "新增函数",
    editFunction: "修改函数",
    deleteFunction: "删除函数",
  },
  common: {
    edit: '修改',
    nameRequired: '{name}不能为空',
    confirmDeleteItem: '是否确认删除编号为"{ids}"的数据项？',
    dataAssetCatName: '数据资产类目名称',
    dataAssetCatNamePlaceholder: '请输入数据资产类目名称',
    dataDocCatName: '数据文档名称',
    cleanCatName: '清洗规则类目名称',
    cleanCatNamePlaceholder: '请输入清洗规则类目名称',
    dataElemCatName: '数据元类目名称',
    dataElemCatNamePlaceholder: '请输入数据元类目名称',
    documentCatName: '标准类目名称',
    modelCatName: '逻辑模型类目名称',
    modelCatNamePlaceholder: '请输入逻辑模型类目名称',
    qualityCatName: '数据质量类目名称',
    qualityCatNamePlaceholder: '请输入数据质量类目名称',
    tagCatName: '标签管理类目名称',
    tagCatNamePlaceholder: '请输入标签管理类目名称',
    parentCat: '上级类目',
    parentCatRequired: '上级类目不能为空',
    categoryName: '类目名称',
    sortOrder: '排序',
    upperCat: '上级类目',
    ruleName: '规则名称',
    ruleNameRequired: '规则名称不能为空',
    ruleType: '规则类型',
    ruleTypeRequired: '规则类型不能为空',
    ruleLevel: '规则级别',
    ruleLevelRequired: '规则级别不能为空',
    useCase: '使用场景',
    example: '示例',
    projectName: '项目名称',
    projectNamePlaceholder: '请输入项目名称',
    projectNameRequired: '项目名称不能为空',
    manager: '负责人',
    managerRequired: '负责人不能为空',
    contactWay: '联系方式',
    systemName: '系统名称',
    systemType: '系统类型',
    responsiblePerson: '负责人',
    contactPerson: '对接人',
    tagName: '标签名称',
    tagNameRequired: '标签名称不能为空',
    nearSynonyms: '近义词',
    synonyms: '同义词',
    themeName: '主题名称',
    themeNameRequired: '主题名称不能为空',
    icon: '图标',
    creator: '创建人',
    createTime: '创建时间',
    status: '状态',
    remark: '备注',
    description: '描述',
    code: '编号',
    codeRequired: '编号不能为空',
    operation: '操作',
    query: '查询',
    reset: '重置',
    add: '新增',
    update: '修改',
    delete: '删除',
    detail: '详情',
    addSuccess: '新增成功',
    updateSuccess: '修改成功',
    deleteSuccess: '删除成功',
    noData: '暂无数据',
    pleaseEnter: '请输入',
    pleaseSelect: '请选择',
    confirmDelete: '确认删除',
    deleteTip: '确定要删除选中的数据吗？',
    disable: '禁用',
    enable: '启用',
    dataDoc: '数据文档',
    importResult: '导入结果',
    pleaseEnterName: '请输入名称',
    pleaseSelectParent: '请选择上级',
    pleaseSelectManager: '请选择负责人',
    catCode: '类目编码',
    assetCount: '资产数量',
    assetInfo: '资产信息',
    detailInfo: '详细信息',
    extendAlias: '扩展信息别名',
    nearSynonymsTip: '如果有多个请用英文逗号分隔',
    synonymsTip: '如果有多个请用英文逗号分隔',
    codePlaceholder: '请输入编号',
    ruleTypePlaceholder: '请选择规则类型',
    useCasePlaceholder: '请输入使用场景',
    examplePlaceholder: '请输入示例',
    qualityDimPlaceholder: '请选择质量维度',
    namePlaceholder: '请输入名称',
    sortOrderPlaceholder: '请输入排序',
    statusPlaceholder: '请输入状态',
    catCodePlaceholder: '请输入类目编码',
    assetCountPlaceholder: '请输入资产数量',
    extendAliasPlaceholder: '请输入扩展信息别名',
    nearSynonymsPlaceholder: '请输入近义词',
    synonymsPlaceholder: '请输入同义词',
    parentCatPlaceholder: '请选择上级',
    tagCatPlaceholder: '请选择标签管理类目',
    cleanRuleCatPlaceholder: '请输入稽查规则类目',
    ruleNamePlaceholder: '请输入规则名称',
    tagManagementCategory: '标签管理类目',
    assetCountTip: '当前已关联此标签的数据资产总数',
    statusTip: '启用状态表示该标签可用于打标数据资产；禁用后无法再被使用，但已有标签仍保留。',
    createdByPlaceholder: '请输入创建人',
    confirmStatusChange: '确认要"{status}""{name}"标签吗？',
    confirmDeleteTag: '是否确认删除标签编号为"{ids}"的数据项？',
    tagCatRequired: '标签管理类目不能为空',
    addTag: '新增标签',
    editTag: '修改标签',
    tagDetail: '标签详情',
    ruleCategoryPlaceholder: '请输入稽查规则类目',
    confirmDeleteCat: '是否确认删除{titleBase}编号为"{id}"的数据项？',
    deleteConfirmCount: '可删除{canDeleteCount}个，不可删除{cannotDeleteCount}个，是否删除可删部分',
    addTitle: '新增{title}',
    editTitle: '修改{title}',
    detailTitle: '{title}详情',
    importTitle: '{title}导入',
    confirmStatusChangeGeneric: '确认要"{status}","{name}"{type}吗？',
    statusSuccess: '{status}成功',
    contactWayPlaceholder: '请输入联系方式'
  },
  assetCat: {
    table: {
      name: '数据资产类目名称',
      sortOrder: '排序'
    },
    validations: {
      nameRequired: '数据资产类目名称不能为空',
      parentIdRequired: '上级类目不能为空'
    },
    messages: {
      confirmDelete: '是否确认删除数据资产类目管理编号为"{name}"的数据项？'
    },
    title: {
      add: '新增数据资产类目',
      edit: '修改数据资产类目'
    }
  },
  attDocCat: {
    table: {
      name: '文档类目名称',
      sortOrder: '排序'
    },
    validations: {
      nameRequired: '文档类目名称不能为空'
    },
    title: {
      add: '新增数据文档类目',
      edit: '修改数据文档类目'
    },
    messages: {
      confirmDelete: '是否确认删除数据文档管理编号为"{name}"的数据项？'
    }
  },
  auditRule: {
    listHint: '稽查规则用于发现数据质量问题，例如必填项缺失、日期格式错误或主键重复。',
    table: {
      code: '编号',
      name: '规则名称',
      type: '规则类型',
      qualityDim: '质量维度',
      useCase: '使用场景',
      example: '示例'
    },
    texts: {
      name: '规则名称',
      qualityDim: '质量维度',
      scenario: '使用场景',
      example: '示例'
    },
    form:{
      codePlaceholder: '请输入编号',
      descriptionPlaceholder: '请输入描述'
    },
    qualityDimRequired: '质量维度不能为空',
    title: {
      add: '新增稽查规则',
      edit: '修改稽查规则',
      detail: '稽查规则详情'
    },
    importTitle: '稽查规则导入',
    deleteConfirm: '是否确认删除稽查规则编号为"{ids}"的数据项？',
    treeRootName: '质量维度'
  },
  cleanCat: {
    table: {
      name: '清洗类目名称',
      sortOrder: '排序'
    },
    texts: {
      name: '类别名称',
      parentId: '关联上级ID',
      sortOrder: '类别排序',
      hierarchyCode: '层级编码'
    },
    validations: {
      nameRequired: '清洗规则类目名称不能为空',
      parentIdRequired: '上级类目不能为空'
    },
    title: {
      add: '添加清洗规则类目',
      edit: '修改清洗规则类目',
      detail: '清洗规则类目详情'
    },
    importTitle: '清洗规则类目导入',
    messages: {
      confirmDelete: '是否确认删除清洗规则类目编号为"{ids}"的数据项？'
    }
  },
  cleanRule: {
    listHint: '清洗规则用于修正和规范数据，例如填充空值、统一日期格式或按主键去重。',
    table: {
      code: '编号',
      name: '规则名称',
      type: '规则类型',
      useCase: '使用场景',
      example: '示例'
    },
    texts: {
      name: '规则名称',
      type: '规则类型',
      level: '规则级别'
    },
    title: {
      add: '新增清洗规则',
      edit: '修改清洗规则',
      detail: '清洗规则详情'
    },
    importTitle: '清洗规则导入',
    deleteConfirm: '是否确认删除编号为"{ids}"的数据项？',
    cleanRuleCategory: '清洗规则类目'
  },
  dataElemCat: {
    table: {
      name: '数据元类目名称',
      sortOrder: '排序'
    },
    validations: {
      nameRequired: '数据元类目名称不能为空',
      parentIdRequired: '上级类目不能为空'
    },
    title: {
      add: '新增数据元类目',
      edit: '修改数据元类目'
    },
    messages: {
      confirmDelete: '是否确认删除数据元类目管理编号为"{name}"的数据项？'
    }
  },
  documentCat: {
    table: {
      name: '标准信息分类名称',
      sortOrder: '排序'
    },
    validations: {
      nameRequired: '标准信息分类名称不能为空',
      parentIdRequired: '上级类目不能为空'
    },
    title: {
      add: '新增标准信息分类管理',
      edit: '修改标准信息分类管理'
    },
    messages: {
      confirmDelete: '是否确认删除标准信息分类管理编号为"{ids}"的数据项？'
    }
  },
  modelCat: {
    table: {
      name: '模型类目名称',
      sortOrder: '排序'
    },
    validations: {
      nameRequired: '逻辑模型类目名称不能为空',
      parentIdRequired: '上级类目不能为空'
    },
    title: {
      add: '新增逻辑模型类目',
      edit: '修改逻辑模型类目'
    },
    messages: {
      confirmDelete: '是否确认删除逻辑模型类目管理编号为"{name}"的数据项？'
    }
  },
  project: {
    table: {
      name: '项目名称',
      manager: '项目负责人'
    },
    texts: {
      name: '项目名称',
      description: '项目描述',
      manager: '负责人',
      contact: '联系方式'
    },
    validations: {
      nameRequired: '项目名称不能为空',
      managerRequired: '负责人不能为空'
    },
    title: {
      add: '新增项目',
      edit: '修改项目',
      detail: '项目详情'
    },
    importTitle: '项目导入',
    message: {
      confirmDelete: '是否确认删除项目编号为"{ids}"的数据项？'
    },
    importResult: '导入结果'
  },
  qualityCat: {
    table: {
      name: '质量类目名称',
      sortOrder: '排序'
    },
    validations: {
      nameRequired: '数据质量类目名称不能为空'
    },
    title: {
      add: '新增数据质量类目',
      edit: '修改数据质量类目'
    },
    messages: {
      confirmDelete: '是否确认删除数据质量类目管理编号为"{name}"的数据项？'
    }
  },
  tag: {
    table: {
      name: '标签名称',
      catName: '类目名称',
      nearSynonyms: '近义标签',
      synonyms: '同义标签'
    },
    detail: {
      catName: '类目名称',
      nearSynonyms: '近义标签',
      synonyms: '同义标签'
    },
    title: {
      add: '添加标签管理',
      edit: '修改标签管理',
      detail: '标签管理详情'
    },
    message: {
      deleteConfirm: '是否确认删除为"{ids}"的数据项？',
      batchDeleteConfirm: '是否确认批量删除选中的数据项？'
    }
  },
  tagCat: {
    table: {
      name: '标签管理类目名称'
    }
  },
  theme: {
    table: {
      name: '主题名称',
      icon: '图标',
      sortOrder: '排序'
    },
    texts: {
      name: '主题名称',
      icon: '图标',
      sortOrder: '排序'
    },
    title: {
      add: '新增主题',
      edit: '修改主题',
      detail: '主题详情'
    },
    importTitle: '主题导入',
    deleteConfirm: '是否确认删除主题编号为"{ids}"的数据项？',
    themeWord: '主题'
  },
  sourceSystem: {
    table: {
      name: '系统名称',
      type: '系统类型',
      responsiblePerson: '负责人',
      contactPerson: '对接人',
      sortOrder: '排序'
    },
    form: {
      name: '系统名称',
      type: '系统类型',
      responsiblePerson: '负责人',
      contactPerson: '对接人',
      sortOrder: '排序',
      namePlaceholder: '请输入系统名称',
      typePlaceholder: '请选择系统类型',
      responsiblePersonPlaceholder: '请选择负责人',
      contactPersonPlaceholder: '请选择对接人',
      enable: '启用',
      disable: '禁用'
    },
    title: {
      add: '新增来源系统',
      edit: '修改来源系统',
      detail: '来源系统详情'
    },
    message: {
      nameRequired: '系统名称不能为空',
      typeRequired: '系统类型不能为空',
      confirmStatus: '确认要"{status}<{name}"来源系统吗？',
      statusSuccess: '{status}"成功',
      deleteConfirm: '可删除{deletable}个，不可删除{undeletable}个，是否删除可删部分'
    },
    textareaLimit: '500个字符'
  }
}