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

<!--
  Schedule selection: a read-only input plus a blue button. Clicking the button opens a
  dialog that reuses the user-selection dialog layout, with data maintained in schedule management.
-->
<template>
  <div class="qt-schedule-select">
    <el-input :model-value="label" disabled :placeholder="placeholder" />
    <el-button type="primary" class="qt-btn-theme" @click="visible = true">
      {{ buttonText }}
    </el-button>
  </div>

  <el-dialog
    v-model="visible"
    title="调度选择"
    modal-class="qt-schedule-overlay"
    width="min(1160px, 95vw)"
    class="schedule-select-table"
    draggable
    append-to-body
    destroy-on-close
    @open="handleOpen"
  >
    <el-form
      class="btn-style"
      :model="queryParams"
      :inline="true"
      label-width="68px"
      @submit.prevent
    >
      <el-form-item label="调度名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入调度名称"
          clearable
          style="width: 210px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="创建人" prop="creatorId">
        <el-select
          v-model="queryParams.creatorId"
          placeholder="请选择创建人"
          clearable
          style="width: 210px"
        >
          <el-option
            v-for="user in users"
            :key="user.userId"
            :label="user.nickName"
            :value="user.userId"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button
          plain
          type="primary"
          @click="handleQuery"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
        </el-button>
        <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
          <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
        </el-button>
      </el-form-item>
    </el-form>
    <el-table
      ref="tableRef"
      stripe
      v-loading="loading"
      :data="pagedOptions"
      row-key="id"
      @row-click="handleRowClick"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="70" align="center" />
      <el-table-column label="编号" prop="id" width="80" align="center" />
      <el-table-column label="调度信息" prop="name" align="left" min-width="210">
        <template #default="{ row }">
          <div class="text-ellipsis" :title="row.name">{{ row.name }}</div>
          <div v-if="row.description" class="text-muted text-ellipsis" :title="row.description">{{ row.description }}</div>
        </template>
      </el-table-column>
      <el-table-column
        label="调度周期"
        prop="cronExpression"
        align="left"
        min-width="160"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="{ row }">
          <button v-if="row.cronExpression" type="button" class="period-link flex-center fz14 grey-black-text" @click.stop="openPreview(row)">
            <el-icon class="mr5 blue-text"><Clock /></el-icon>
            <span class="text-ellipsis">{{ formatScheduleTime(row.cronExpression) || row.cronExpression }}</span>
          </button>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="validFlag" width="75" align="center">
        <template #default="{ row }">
          <el-tag :type="row.validFlag ? 'success' : 'info'">
            {{ row.validFlag ? "启用" : "禁用" }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        label="负责人"
        prop="ownerName"
        align="left"
        min-width="128"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="{ row }">
          {{ row.ownerName || "-" }}
          <div v-if="row.contactNumber" class="text-muted">{{ row.contactNumber }}</div>
        </template>
      </el-table-column>
      <el-table-column
        label="创建人"
        prop="creatorName"
        align="left"
        min-width="128"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="{ row }">
          {{ row.creatorName || row.createBy || "-" }}
          <div v-if="row.creatorContact" class="text-muted">{{ row.creatorContact }}</div>
        </template>
      </el-table-column>
      <el-table-column
        label="创建时间"
        prop="createTime"
        min-width="165"
        align="left"
      />
    </el-table>
    <qt-pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      :auto-scroll="false"
    />
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">取 消</el-button>
        <el-button type="primary" @click="confirm">确 定</el-button>
      </div>
    </template>
  </el-dialog>
  <el-dialog
    v-model="previewOpen"
    destroy-on-close
    title="执行时间预览"
    modal-class="qt-schedule-overlay"
    width="min(620px, 95vw)"
    append-to-body
    align-center
    draggable
  >
    <ExecutionTimes :name="previewRow.name" :content="previewRow.cronExpression" />
    <template #footer>
      <el-button type="primary" @click="previewOpen = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup name="QtScheduleSelect">
/**
 * @file index.vue
 * @description Existing schedule picker: read-only input + blue button. The dialog reuses
 *              the user-selection dialog style, with content replaced by the schedule list.
 */
import { computed, nextTick, reactive, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import { deptUserTree } from "@/api/system/system/user";
import { Clock } from "@element-plus/icons-vue";
import ExecutionTimes from "@/views/att/schedulerTemp/ExecutionTimes.vue";
import { formatScheduleTime } from "@/utils/cronUtils";

const props = defineProps({
  modelValue: {
    type: [Number, String],
    default: null,
  },
  options: {
    type: Array,
    default: () => [],
  },
  label: {
    type: String,
    default: "",
  },
  placeholder: {
    type: String,
    default: "请选择调度周期",
  },
  buttonText: {
    type: String,
    default: "选择",
  },
  loading: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["select"]);

const visible = ref(false);
const previewRow = ref({});
const previewOpen = ref(false);

function openPreview(row) {
  previewRow.value = row;
  previewOpen.value = true;
}

const tableRef = ref(null);
const selectedRow = ref(null);
const users = ref([]);
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: "",
  creatorId: undefined,
});

// Reset to the first page when filters change
watch(
  [() => queryParams.name, () => queryParams.creatorId],
  () => {
    queryParams.pageNum = 1;
  }
);

// Only enabled schedule templates are shown
const filteredOptions = computed(() => {
  const name = queryParams.name?.trim().toLowerCase();
  return props.options.filter((item) => {
    if (item.validFlag !== true) return false;
    if (name && !String(item.name || "").toLowerCase().includes(name)) {
      return false;
    }
    if (
      queryParams.creatorId !== undefined &&
      queryParams.creatorId !== null &&
      queryParams.creatorId !== "" &&
      String(item.creatorId) !== String(queryParams.creatorId)
    ) {
      return false;
    }
    return true;
  });
});
const total = computed(() => filteredOptions.value.length);
const pagedOptions = computed(() => {
  const start = (queryParams.pageNum - 1) * queryParams.pageSize;
  return filteredOptions.value.slice(start, start + queryParams.pageSize);
});

/**
 * Creator options, loaded from the same source as the scheduler management page
 */
async function loadUsers() {
  try {
    const res = await deptUserTree();
    users.value = (res.data || []).filter((user) => user.nickName);
  } catch {
    users.value = [];
  }
}

/**
 * Reset the query and highlight the current selection when the dialog opens
 */
function handleOpen() {
  queryParams.name = "";
  queryParams.creatorId = undefined;
  queryParams.pageNum = 1;
  if (!users.value.length) loadUsers();
  selectedRow.value =
    props.options.find(
      (item) => String(item.id) === String(props.modelValue)
    ) || null;
  nextTick(() => {
    const row = pagedOptions.value.find(
      (item) => String(item.id) === String(props.modelValue)
    );
    if (row) tableRef.value?.toggleRowSelection(row, true);
  });
}

function handleQuery() {
  queryParams.pageNum = 1;
}

function resetQuery() {
  queryParams.name = "";
  queryParams.creatorId = undefined;
  queryParams.pageNum = 1;
}

function handleRowClick(row, column, event) {
  if (event.target.closest(".el-checkbox")) return;
  tableRef.value?.toggleRowSelection(row, true);
}

/**
 * Single selection: clear the previous selection when a new row is checked
 * @param {Array<Object>} selection currently selected rows
 */
function handleSelectionChange(selection) {
  if (selection.length > 1) {
    const latest = selection[selection.length - 1];
    tableRef.value?.clearSelection();
    nextTick(() => tableRef.value?.toggleRowSelection(latest, true));
    selectedRow.value = latest;
    return;
  }
  selectedRow.value = selection[0] || null;
}

function confirm() {
  if (!selectedRow.value) {
    ElMessage.warning("请选择调度周期");
    return;
  }
  emit("select", selectedRow.value.id);
  visible.value = false;
}
</script>

<style scoped>
.period-link {
  max-width: 100%;
  padding: 0;
  border: none;
  background: none;
  color: inherit;
  cursor: pointer;
}

.qt-schedule-select {
  display: flex;
  width: 100%;
  min-width: 0;
}

.qt-schedule-select > .el-input {
  flex: 1;
  min-width: 0;
}

.qt-schedule-select > .el-button {
  flex: none;
}
</style>

<style lang="scss">
.schedule-select-table {
  .el-dialog__body {
    height: 600px !important;
    overflow: auto;
  }
}
</style>
