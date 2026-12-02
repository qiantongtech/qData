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

// Data model module translation
export default {
  businessCategory: {
    // Business classification
    name: '业务分类名称',
    namePlaceholder: '请输入业务分类名称',
    nameRequired: '业务分类名称不能为空',
    engName: '英文缩写',
    engNamePlaceholder: '请输入英文缩写',
    engNameRequired: '英文缩写不能为空',
    engNamePattern: '只能包含英文字母和下划线',
    parentId: '上级业务分类',
    parentIdPlaceholder: '请选择上级业务分类',
    ownerId: '负责人',
    ownerIdPlaceholder: '请选择负责人',
    dataDomain: '关联数据域',
    dataDomainPlaceholder: '请选择数据域',
    description: '描述',
    descriptionPlaceholder: '请输入描述',
    remark: '备注',
    remarkPlaceholder: '请输入备注',
    addTitle: '新增业务分类',
    editTitle: '修改业务分类',
    detailTitle: '业务分类详情',
    confirmDelete: '是否确认删除业务分类名称为"{name}"的数据项？',
    confirmStatusChange: '确认要"{text}","{name}"业务分类吗？',
    enableText: '启用',
    disableText: '禁用',
    ownerPhone: '负责人电话',
    parentCategory: '上级分类',
    parentPlaceholder: '请选择上级',
    dataDomainIds: '关联数据域',
    dataDomainIdsPlaceholder: '请选择关联数据域',
    ownerPhonePlaceholder: '请输入负责人电话',
    categoryEmpty: '上级分类不能为空',
    dataDomainRequired: '请选择关联数据域',
    englishAbbr: '英文简写',
    upperCategory: '上级业务分类',
    relatedDataDomain: '关联数据域',
    detailInfo: '详细信息'
  },
  dataDomain: {
    // Data domain
    name: '数据分域名称',
    namePlaceholder: '请输入数据分域名称',
    nameRequired: '数据分域名称不能为空',
    engName: '英文缩写',
    engNamePlaceholder: '请输入英文缩写',
    engNameRequired: '英文缩写不能为空',
    engNamePattern: '只能包含英文字母和下划线',
    parentId: '上级数据分域',
    parentIdPlaceholder: '请选择上级数据分域',
    ownerId: '负责人',
    ownerIdPlaceholder: '请选择负责人',
    ownerPhone: '负责人电话',
    ownerPhonePlaceholder: '请输入负责人电话',
    businessCategoryId: '所属业务分类',
    businessCategoryIdPlaceholder: '请选择所属业务分类',
    description: '描述',
    descriptionPlaceholder: '请输入描述',
    remark: '备注',
    remarkPlaceholder: '请输入备注',
    addTitle: '新增数据分域',
    editTitle: '修改数据分域',
    detailTitle: '数据分域详情',
    confirmDelete: '是否确认删除数据分域编号为"{id}"的数据项？',
    confirmStatusChange: '确认要"{text}","{name}"数据分域吗？',
    enableText: '启用',
    disableText: '禁用',
    importTitle: '数据域导入',
    importResult: '导入结果',
    ownerRequired: '负责人不能为空',
    englishOnly: '只能输入英文字符',
    dataDomain: '数据域',
    updateExistingData: '是否更新已经存在的数据域数据',
    confirmDeleteByName: '是否确认删除数据域名称为"{name}"的数据项？'
  },
  dataLayer: {
    // Data warehouse stratification
    name: '数仓分层名称',
    namePlaceholder: '请输入数仓分层名称',
    nameRequired: '数仓分层名称不能为空',
    engName: '英文缩写',
    engNamePlaceholder: '请输入英文缩写',
    engNameRequired: '英文缩写不能为空',
    engNamePattern: '只能包含英文字母和下划线',
    parentId: '上级数仓分层',
    parentIdPlaceholder: '请选择上级数仓分层',
    description: '描述',
    descriptionPlaceholder: '请输入描述',
    remark: '备注',
    remarkPlaceholder: '请输入备注',
    addTitle: '新增数仓分层',
    editTitle: '修改数仓分层',
    detailTitle: '数仓分层详情',
    confirmDelete: '是否确认删除数仓分层编号为"{id}"的数据项？',
    confirmStatusChange: '确认要"{text}","{name}"数仓分层吗？',
    enableText: '启用',
    disableText: '禁用',
    layerInfo: '分层信息',
    title: '数仓分层',
    prefixName: '表前缀',
    prefixNamePlaceholder: '请输入表前缀',
    prefixNameRequired: '表前缀不能为空',
    businessEngName: '业务英文缩写',
    businessEngNamePlaceholder: '请输入业务英文缩写',
    businessEngNameRequired: '业务英文缩写不能为空',
    ownerUserId: '负责人',
    ownerUserIdPlaceholder: '请选择负责人',
    ownerUserIdRequired: '负责人不能为空',
    ownerUserPhoneNumber: '负责人电话',
    ownerUserPhoneNumberPlaceholder: '请输入负责人电话',
    specificationDetail: '规范详情',
    addSpecification: '添加规范',
    editSpecification: '修改规范',
    confirmDeleteSpecification: '是否确认删除规范编号为"{id}"的数据项？',
    confirmStatusChangeSpecification: '确认要"{text}"规范"{id}"吗？',
    pleaseSelectLayer: '请先选择左侧数仓分层',
    operationDataLayer: '操作数据层',
    englishOnly: '只能输入英文字符',
    businessDefinition: '业务定义',
    namingStandard: '命名核心标准',
    tablePrefixFixed: '表名前缀固定为'
  },
  themeDomain: {
    // subject area
    name: '主题域名称',
    namePlaceholder: '请输入主题域名称',
    nameRequired: '主题域名称不能为空',
    engName: '英文缩写',
    engNamePlaceholder: '请输入英文缩写',
    engNameRequired: '英文缩写不能为空',
    engNamePattern: '只能包含英文字母和下划线',
    parentId: '上级主题域',
    parentIdPlaceholder: '请选择上级主题域',
    parentIdRequired: '上级主题域不能为空',
    ownerId: '负责人',
    ownerIdPlaceholder: '请选择负责人',
    ownerRequired: '负责人不能为空',
    ownerPhone: '负责人电话',
    ownerPhonePlaceholder: '请输入负责人电话',
    dataLayerId: '数仓分层',
    dataLayerIdPlaceholder: '请选择数仓分层',
    dataLayerIdRequired: '数仓分层不能为空',
    description: '描述',
    descriptionPlaceholder: '请输入描述',
    remark: '备注',
    remarkPlaceholder: '请输入备注',
    addTitle: '新增主题域',
    editTitle: '修改主题域',
    detailTitle: '主题域详情',
    confirmDelete: '是否确认删除主题域管理编号为"{name}"的数据项？',
    confirmStatusChange: '确认要"{text}","{name}"主题域吗？',
    enableText: '启用',
    disableText: '禁用',
    topNode: '顶级节点',
    englishOnly: '只能输入英文字符'
  },
  common: {
    query: '查询',
    reset: '重置',
    add: '新增',
    edit: '修改',
    delete: '删除',
    details: '详情',
    confirm: '确定',
    cancel: '取消',
    enable: '启用',
    disable: '禁用'
  },
  dm: {
    tag:'数据分类',
    subTable: '${subTable.functionName}',
    title: {
      add: '新增数据分类',
      edit: '修改数据分类',
      detail: '数据分类详情',
      import: '数据分类导入'
    },
    placeholder: {
      catId: '请输入类目id',
      catCode: '请输入类目编码',
      name: '请输入分类名称',
      shortName: '请输入分类名称缩写名',
      dataLevelId: '请输入数据分级',
      priority: '请输入任务优先级',
      description: '请输入描述',
      validFlag: '请输入是否有效',
      createTime: '请选择创建时间',
      remark: '请输入备注',
    },
    column: {
      id: 'ID',
      catId: '类目id',
      catCode: '类目编码',
      name: '分类名称',
      shortName: '分类名称缩写名',
      dataLevelId: '数据分级',
      priority: '任务优先级',
      description: '描述',
      validFlag: '是否有效',
      delFlag: '删除标志',
      createBy: '创建人',
      creatorId: '创建人id',
      createTime: '创建时间',
      updateBy: '更新人',
      updaterId: '更新人id',
      updateTime: '更新时间',
      remark: '备注',
    },
    validations: {
    },
    message: {
      confirmDelete: '是否确认删除编号为_ids的数据项？',
      selectRecord: '请先选择要删除的${subTable.functionName}数据'

    }
  }

}
