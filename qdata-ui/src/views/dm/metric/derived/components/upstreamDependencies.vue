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
  <qt-wrap
    :columns="tableStore.columns"
    :table-ref="tableRef"
    :config="{ actions: { table: { search: false } } }"
  >
    <template #actions-data>
      <qt-guide-tip-panel
        type="plain"
        title="展示当前派生指标依赖的逻辑表，便于追溯指标计算所需的数据来源。"
      />
    </template>
    <qt-table ref="tableRef" v-bind="tableStore">
      <template #belongInfo="{ row }">
        <div class="flex-column flex-column-gap">
          <div class="flex-center text-ellipsis">
            <img
              :src="getIcon(row.dataSectionIcon)"
              alt=""
              class="spark-icon"
            />
            <span
              class="mr5 text-ellipsis"
              :title="row.dataSectionName || '-'"
              >{{ row.dataSectionName || "-" }}</span
            >
          </div>
          <div class="flex-center text-ellipsis">
            <span class="text-ellipsis" :title="row.themeDomainName || '-'">{{
              row.themeDomainName || "-"
            }}</span>
          </div>
        </div>
      </template>
      <template #modelType="{ row }">
        <qt-dict-tag
          v-if="row.tableType === 'DIM'"
          :options="dm_entity_obj_type"
          :value="row.objType"
        />
        <qt-dict-tag
          v-else-if="row.tableType === 'DWD'"
          :options="dm_entity_business_type"
          :value="row.businessType"
        />
        <span v-else>{{ row.tableType || "-" }}</span>
      </template>
      <template #timelinessAndRelation="{ row }">
        <div class="flex-column flex-column-gap">
          <div class="flex-center text-ellipsis">
            <qt-dict-tag
              size="small"
              :options="dm_model_data_timeliness"
              :value="row.dataTimeliness"
            />
          </div>
          <div class="flex-center text-ellipsis">
            <qt-tag-clamp
              :max-lines="1"
              :tags="[row.entityName || '-']"
            />
          </div>
        </div>
      </template>
      <template #status="{ row }">
        <el-tooltip :content="row.status ? '已启用' : '已停用'" placement="top">
          <el-switch
            v-model="row.status"
            active-color="#13ce66"
            inactive-color="#ff4949"
            :disabled="!checkPermi([modelPermission(row, 'edit')])"
            :loading="statusLoadingIds.has(row.id)"
            :before-change="() => handleStatusChange(row)"
          />
        </el-tooltip>
      </template>
      <template #owner="{ row }">
        <div>{{ row.ownerName || "-" }}</div>
        <div>{{ row.ownerPhone || "-" }}</div>
      </template>
      <template #action="{ row }">
        <template v-if="modelPaths[row.tableType]">
          <el-button
            v-hasPermi="[modelPermission(row, 'list')]"
            type="primary"
            link
            icon="View"
            @click="openModel(row)"
            >详情</el-button
          >
          <el-button
            v-hasPermi="[modelPermission(row, 'edit')]"
            type="primary"
            link
            icon="Edit"
            :disabled="row.status"
            @click="openModel(row, 'edit')"
            >修改</el-button
          >
          <el-button
            v-hasPermi="[modelPermission(row, 'edit')]"
            type="primary"
            link
            icon="Menu"
            @click="openModel(row, 'detail', 'fields')"
            >属性字段</el-button
          >
        </template>
      </template>
    </qt-table>
  </qt-wrap>
</template>

<script setup name="DmMetricDerivedUpstreamDependencies">
import { getCurrentInstance, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import QtWrap from "@/components/QtWrap/index.vue";
import QtTable from "@/components/QtTable/index.vue";
import QtTagClamp from "@/components/QtTagClamp/index.vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { checkPermi } from "@/utils/permission";
import defaultSectionIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";
import { updateDmModelStatus } from "@/api/dm/model/model";
import { getDerivedUpstreamDependencies } from "@/api/dm/metric/derived";

const props = defineProps({
  derivedId: { type: [String, Number], required: true },
});
const router = useRouter();
const { proxy } = getCurrentInstance();
const {
  dm_entity_obj_type,
  dm_entity_business_type,
  dm_model_data_timeliness,
} = proxy.useDict(
  "dm_entity_obj_type",
  "dm_entity_business_type",
  "dm_model_data_timeliness"
);
const tableRef = ref(null);
const loadError = ref(false);
const modelPaths = { DIM: "/dm/model/dimensionModel", DWD: "/dm/model/fact" };
const statusLoadingIds = ref(new Set());
function modelPermission(row, action) {
  return `dm:${row.tableType === "DIM" ? "dim" : "dwd"}:model:${action}`;
}
// 与逻辑表列表一致，数据板块使用已配置图标，未配置时显示默认图标。
function getIcon(icon) {
  if (!icon || icon === "default") return defaultSectionIcon;
  if (/^(https?:)?\/\//.test(icon)) return icon;
  return `${import.meta.env.VITE_APP_BASE_API}${
    icon.startsWith("/") ? "" : "/"
  }${icon}`;
}
const tableStore = reactive({
  config: {
    table: { stripe: true, rowKey: "id" },
    autoPagination: true,
    pagination: { notAutoScroll: true },
  },
  columns: [
    { label: "编号", prop: "id", width: 80 },
    {
      label: "逻辑表信息",
      prop: "modelComment",
      minWidth: 260,
      align: "left",
      info: {
        title: (row) =>
          `${row.modelComment || "-"}（${
            row.tableNameNotation || row.modelName || "-"
          }）`,
        desc: "description",
      },
    },
    { label: "类型", prop: "tableType", width: 110, slot: "modelType" },
    {
      label: "归属信息",
      prop: "dataSectionName",
      minWidth: 160,
      align: "left",
      slot: "belongInfo",
    },
    {
      label: "统计时效/关联业务对象",
      prop: "dataTimeliness",
      minWidth: 200,
      align: "left",
      slot: "timelinessAndRelation",
    },
    { label: "状态", prop: "status", width: 90, slot: "status" },
    {
      label: "负责人",
      prop: "ownerName",
      minWidth: 120,
      align: "left",
      slot: "owner",
    },
    { label: "操作", width: 270, fixed: "right", slot: "action" },
  ],
  // 后端返回完整去重集合，使用系统表格的本地分页。
  func: async () => {
    loadError.value = false;
    try {
      const response = await getDerivedUpstreamDependencies(props.derivedId);
      // 逻辑表启停使用 status 字段，不能用 validFlag 替代；开关统一转换成布尔值。
      return {
        data: (response.data || []).map((row) => ({
          ...row,
          status: row.status === true || String(row.status) === "1",
        })),
      };
    } catch (error) {
      loadError.value = true;
      throw error;
    }
  },
});
function openModel(row, action = "detail", tab) {
  const path = `${modelPaths[row.tableType]}/${action}`;
  // 进入修改页前清除旧缓存，避免复用上一条记录的表单数据
  if (action === "edit") proxy.$tab.clearRouteCache(path);
  router.push({
    path,
    query: { id: row.id, ...(tab ? { tab } : {}) },
  });
}

// 复用逻辑表列表的确认及状态接口，写入成功后才允许开关变更。
async function handleStatusChange(row) {
  const nextStatus = !row.status;
  try {
    await ElMessageBox.confirm(
      `确认${nextStatus ? "启用" : "禁用"}“${
        row.modelComment || row.modelName
      }”吗？`,
      "状态变更确认",
      { type: "warning" }
    );
  } catch {
    return false;
  }
  statusLoadingIds.value = new Set([...statusLoadingIds.value, row.id]);
  try {
    await updateDmModelStatus(row.id, nextStatus ? "1" : "0");
    ElMessage.success(nextStatus ? "已启用" : "已禁用");
    return true;
  } finally {
    const nextIds = new Set(statusLoadingIds.value);
    nextIds.delete(row.id);
    statusLoadingIds.value = nextIds;
  }
}
</script>

<style scoped lang="scss">
// 复用页签已有的间距，容器不再叠加顶部及左右内边距，使工具栏和表格与分隔线对齐。
:deep(.qt-wrap--content.full) {
  padding-top: 0;
  padding-left: 0;
  padding-right: 0;
}
.spark-icon {
  width: 16px;
  height: 16px;
  margin-right: 5px;
}
</style>
