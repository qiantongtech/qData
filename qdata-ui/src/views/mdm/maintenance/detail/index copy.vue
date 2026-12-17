<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <div class="app-container" ref="app-container">
    <!-- 详情头部信息 -->
    <QtDetailInfo
      :show="true"
      :data="currentModel"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: mdm_model_status,
      }"
      :items="detailItems"
      :mode="'detail'"
    >
      <template #datasourceType="{ data }">
        <DatasourceTag :value="data.datasourceType" />
      </template>
    </QtDetailInfo>

    <!-- 操作按钮和列表 -->
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane label="数据列表" name="dataList">
          <maintenance-data-list
            :modelId="modelId"
            :canMaintain="canMaintain"
            :currentModel="currentModel"
            @refresh="handleQuery"
          ></maintenance-data-list>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="MdmMaintenanceDetail">
import DatasourceTag from "@/components/QtDatasource/Tag.vue";
import { getDaDatasource } from "@/api/da/dataSource/dataSource";
import MaintenanceDataList from "./dataList.vue";
import { getModel } from "@/api/mdm/model/model";
import { useRoute } from "vue-router";
import { ref, getCurrentInstance, computed } from "vue";

const { proxy } = getCurrentInstance();
const { mdm_model_status } = proxy.useDict("mdm_model_status");

const route = useRoute();

const activeName = ref("dataList");

// 当前模型ID
const modelId = ref(route.query.modelId || null);
const currentModel = ref(null);

// 是否可维护
const canMaintain = computed(() => {
  return currentModel.value && currentModel.value.status === "3"; // 1表示已发布
});

// 详情字段配置
const detailItems = computed(() => [
  { label: "实体模型编码", key: "code" },
  { label: "模型表名", key: "tableName" },
  { label: "所属类目", key: "catName" },
  {
    label: "模型状态",
    key: "status",
    dictOptions: mdm_model_status.value,
  },
  { label: "字段数", key: "fieldCount", formatter: (val) => `${val || 0} 条` },
  { label: "数据量", key: "dataCount", formatter: (val) => `${val || 0} 条` },
  { label: "数据库名称", key: "dbName" },
  { label: "表注释", key: "tableComment" },
  { label: "数据源", key: "datasourceName" },
  { label: "数据库类型", key: "datasourceType", slot: "datasourceType" },
  { label: "数据库地址", key: "datasourceAddress" },
  { label: "描述", key: "description", span: 24 },
  { label: "创建人", key: "createBy" },
  { label: "创建时间", key: "createTime", type: "time" },
  { label: "更新时间", key: "updateTime", type: "time" },
]);

// tab点击事件
function handleClick(tab, event) {
  console.log(tab, event);
}

// 刷新列表（由子组件调用）
function handleQuery() {
  // 由子组件处理，这里保留接口
}

// 初始化
if (modelId.value) {
  getModel(modelId.value).then((response) => {
    currentModel.value = response.data;
    const datasourceId = currentModel.value?.datasourceId;
    if (datasourceId) {
      getDaDatasource(datasourceId).then((dsResponse) => {
        const dsData = dsResponse.data;
        if (dsData) {
          currentModel.value.datasourceName = dsData.name;
          currentModel.value.datasourceType = dsData.datasourceType;
          currentModel.value.datasourceAddress = `${dsData.ip || ""}${
            dsData.port ? ":" + dsData.port : ""
          }`;
        }
      });
    }
  });
}
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0px 15px;

  .pagecont-bottom {
    min-height: calc(100vh - 345px) !important;
  }
}
</style>
