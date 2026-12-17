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
 * ==================================================
 * 资产类型配置文件（包含所有配置）
 * 
 * 配置结构说明：
 * - label: 资产类型名称
 * - hint: 页面顶部提示文字
 * - tableColumns: 表格列配置
 * - batchFormItems: 批量设置表单项配置
 * - tableFormSlots: 表格表单插槽列表
 * - metadataSelectModal: 元数据选择弹窗组件名
 * - rowInit: 行数据初始化函数（处理元数据选择后的传参）
 * - submitData: 提交数据格式化函数
 * - metadata: 元数据选择弹窗配置
 *   - title: 弹窗标题
 *   - searchPlaceholder: 搜索框占位文字
 *   - leftTreeTitle: 左侧树标题
 *   - rightTableTitle: 右侧表格标题
 *   - tableColumns: 表格列配置
 *   - queryParams: 查询参数配置
 * 
 * 如何添加新的资产类型：
 * 1. 在 assetTypeConfig 对象中添加新的配置项，key 为资产类型ID
 * 2. 配置上述各字段
 * 3. 在 index.vue 中添加对应的插槽模板（如需要）
 * 4. 元数据选择后的传参变化：通过修改 rowInit 函数处理
 * ==================================================
 */

import { WarningFilled, InfoFilled } from "@element-plus/icons-vue";

const DEFAULT_ASSET_TYPE = "1";

const assetTypeConfig = {
  "1": {
    label: "表资产",
    hint: "请完善资产的基本信息，明确来源表、所属业务域和命名规范等内容，便于资产管理、检索和后续使用。",
    taskType: 1,
    tableColumns: [
      { type: "selection", width: 55 },
      { label: "编号", prop: "tableId", sortable: true, width: 60 },
      {
        label: "来源信息",
        prop: "sourceTableName",
        align: "left",
        width: 200,
        list: [
          { prop: "sourceTableName" },
          { prop: "sourceTableComment", class: "color999 fz12" },
        ],
      },
      { label: "资产中文名称", width: 200, slot: "name" },
      { label: "资产英文名称", width: 200, slot: "tableName" },
      { label: "表类型", width: 180, slot: "tableType" },
      { label: "数仓分层", width: 180, slot: "dataLayerId" },
      { label: "业务板块", width: 180, slot: "dataSectionId" },
      { label: "主题域", width: 180, slot: "themeDomainId" },
      { label: "业务实体", width: 200, slot: "entityId" },
      { label: "数据时效", width: 140, slot: "dataTimeliness" },
      { label: "统计粒度", width: 200, slot: "statisticsGranularity" },
      { label: "表命名规范", width: 140, slot: "tableCase" },
      { label: "描述", width: 200, slot: "description" },
      { label: "操作", width: 100, slot: "action" },
    ],
    batchFormItems: [
      { key: "tableType", label: "表类型", type: "select" },
      {
        key: "dataLayerId",
        label: "数仓分层",
        type: "treeSelect",
        condition: (batchForm) => batchForm.tableType !== "ODS" && batchForm.tableType !== "ADS",
      },
      {
        key: "dataSectionId",
        label: "业务板块",
        type: "treeSelect",
        condition: (batchForm) => batchForm.tableType !== "ODS" && batchForm.tableType !== "ADS",
      },
      {
        key: "themeDomainId",
        label: "主题域",
        type: "treeSelect",
        condition: (batchForm) => batchForm.tableType !== "ODS" && batchForm.tableType !== "ADS",
      },
      {
        key: "entityId",
        label: "业务实体",
        type: "select",
        condition: (batchForm) =>
          batchForm.tableType === "DIM" || batchForm.tableType === "DWD",
      },
      {
        key: "dataTimeliness",
        label: "数据时效",
        type: "select",
        condition: (batchForm) => batchForm.tableType !== "ODS" && batchForm.tableType !== "ADS",
      },
      {
        key: "statisticsGranularity",
        label: "统计粒度",
        type: "select",
        condition: (batchForm) => batchForm.tableType === "DWS",
      },
      { key: "tableCase", label: "表命名规范", type: "select" },
    ],
    tableFormSlots: [
      "name",
      "tableName",
      "tableType",
      "dataLayerId",
      "entityId",
      "dataSectionId",
      "themeDomainId",
      "dataTimeliness",
      "statisticsGranularity",
      "tableCase",
      "description",
      "action",
    ],
    metadataSelectModal: "MetadataSelectModal",
    rowInit: (table) => ({
      tableId: table.id,
      name: table.tableComment || table.tableName,
      tableName: table.tableName,
      sourceTableName: table.tableName,
      sourceTableComment: table.tableComment || table.tableName,
      tableComment: table.tableComment,
      datasourceId: table.datasourceId,
      dataSectionId: null,
      themeDomainId: null,
      entityId: null,
      businessType: null,
      tableType: null,
      dataLayerId: null,
      dataTimeliness: null,
      statisticsGranularity: [],
      tableCase: 2,
      themeDomainCode: "",
      description: table.description || "",
      isCustomized: false,
    }),
    submitData: (row, assetType) => ({
      name: row.name,
      tableName: row.tableName,
      type: assetType,
      dataSectionId: row.dataSectionId,
      themeDomainId: row.themeDomainId,
      entityId: row.entityId,
      businessCategoryCode: row.businessCategoryCode,
      themeDomainCode: row.themeDomainCode,
      tableType: row.tableType,
      dataLayerId: row.dataLayerId,
      dataTimeliness: row.dataTimeliness,
      statisticsGranularity: row.statisticsGranularity ? row.statisticsGranularity.join(",") : null,
      tableCase: String(row.tableCase),
      tableId: row.tableId,
      datasourceId: row.datasourceId,
      tableComment: row.tableComment,
      description: row.description,
    }),
    metadata: {
      title: "选择元数据",
      searchPlaceholder: "请输入元数据名称或表注释搜索",
      leftTreeTitle: "来源系统架构",
      leftTreeSearchPlaceholder: "请输入来源系统/数据源名称/库名",
      rightTableTitle: "表列表",
      tableColumns: [
        {
          type: "selection",
          width: 50,
          // 资产注册只允许选择已发布的元数据表。
          selectable: (row) => !row.dssetFlag && String(row.status) === "1",
          "reserve-selection": true,
        },
        {
          label: "库名",
          prop: "dbName",
          align: "left",
          minWidth: 100,
          showOverflowTooltip: true,
        },
        {
          label: "表名称",
          prop: "tableName",
          align: "left",
          minWidth: 150,
          showOverflowTooltip: true,
        },
        {
          label: "表注释",
          prop: "tableComment",
          align: "left",
          minWidth: 150,
          showOverflowTooltip: true,
        },
        {
          label: "描述",
          prop: "description",
          align: "left",
          minWidth: 150,
          showOverflowTooltip: true,
        },
        {
          label: "注册状态",
          width: 100,
          slot: "dssetFlag",
        },
      ],
      queryParams: {
        dataType: 1,
        status: "1",
      },
    },
  },
  "7": {
    label: "非结构化数据",
    hint: "请完善资产的基本信息，明确来源表、所属业务域和命名规范等内容，便于资产管理、检索和后续使用。",
    taskType: 2,
    tableColumns: [
      { type: "selection", width: 55 },
      { label: "编号", prop: "tableId", sortable: true, width: 60 },
      {
        label: "来源信息",
        prop: "fileName",
        align: "left",
        width: 300,
        info: {
          title: "fileName",
          tags: [
            {
              dict: "mc_task_type",
              value: "fileType",
            },
          ],
        },
      },
      { label: "资产中文名称", width: 200, slot: "name" },
      { label: "业务板块", width: 180, slot: "dataSectionId" },
      { label: "主题域", width: 180, slot: "themeDomainId" },
      { label: "描述", width: 200, slot: "description" },
      { label: "操作", width: 100, slot: "action" },
    ],

    batchFormItems: [
      {
        key: "dataSectionId",
        label: "业务板块",
        type: "treeSelect",
      },
      {
        key: "themeDomainId",
        label: "主题域",
        type: "treeSelect",
      },
    ],
    tableFormSlots: [
      "name",
      "dataSectionId",
      "themeDomainId",
      "description",
      "action",
    ],
    metadataSelectModal: "MetadataSelectModal",
    rowInit: (table) => {
      const fileName = table.fileName || "-";
      const nameWithoutExt = fileName.replace(/\.[^/.]+$/, "");
      return {
        tableId: table.id,
        name: nameWithoutExt,
        fileName: fileName,
        fileSource: table.fileSource,
        fileType: table.fileType ? table.fileType.toUpperCase() : table.fileType,
        fileUrl: table.fileUrl,
        fileSize: table.fileSize,
        fileUpdateTime: table.fileUpdateTime,
        datasourceId: table.datasourceId,
        datasourceName: table.datasourceName,
        datasourceType: table.datasourceType,
        sourceSystemId: table.sourceSystemId,
        sourceSystemName: table.sourceSystemName,
        dataSectionId: null,
        themeDomainId: null,
        themeDomainCode: "",
        businessCategoryCode: "",
        fileInfo: {},
        filePath: "",
        description: table.description || "",
        isCustomized: false,
      };
    },
    submitData: (row, assetType) => ({
      name: row.name,
      type: assetType,
      dataSectionId: row.dataSectionId,
      themeDomainId: row.themeDomainId,
      themeDomainCode: row.themeDomainCode,
      businessCategoryCode: row.businessCategoryCode,
      tableId: row.tableId,
      fileId: row.tableId,
      datasourceId: row.datasourceId,
      fileInfo: {
        name: row.fileName,
        path: row.fileUrl || "",
        size: row.fileSize,
        lastModified: row.fileUpdateTime,
        type: row.fileType,
      },
      filePath: row.fileUrl || "",
      description: row.description,
    }),
    metadata: {
      title: "选择元数据",
      searchPlaceholder: "请输入文件名搜索",
      leftTreeTitle: "来源系统架构",
      leftTreeSearchPlaceholder: "请输入来源系统/数据源名称",
      rightTableTitle: "文件列表",

      tableColumns: [
        {
          type: "selection",
          width: 55,
          selectable: (row) => !row.dssetFlag,
          "reserve-selection": true,
        },
        {
          label: "编号",
          prop: "id",
          sortable: true,
          width: 60,
        },

        {
          label: "来源信息",
          prop: "fileName",
          align: "left",
          info: {
            title: "fileName",
            tags: [
              {
                dict: "mc_task_type",
                value: "fileType",
              },
            ],
          },
        },
        {
          label: "注册状态",
          slot: "dssetFlag",
        },
      ],
      queryParams: {
        dataType: 2,
      },
      events: {
        formatData: function (data) {
          data.forEach((item) => {
            if (item.fileType) {
              item.fileType = item.fileType.toUpperCase();
            }
          });
          return data;
        },
      },
    },
  },

};

export function getAssetTypeConfig(assetType) {
  return assetTypeConfig[assetType] || assetTypeConfig[DEFAULT_ASSET_TYPE];
}

export function getAllAssetTypeConfigs() {
  return assetTypeConfig;
}

export { DEFAULT_ASSET_TYPE };
