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
  <div class="container">
    <qt-wrap
      :columns="tableStore.columns"
      :table-ref="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <template #actions-data>
        <qt-guide-tip-panel type="plain" :title="label('fieldListTip')" />
      </template>
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #status="{ row }">
          <span class="locked-action-wrapper" @click="warnIfLocked">
            <el-switch
              v-if="row.status != null"
              v-model="row.status"
              :disabled="isMetadataLocked"
              active-value="1"
              inactive-value="0"
              @change="handleStatusChange(row, $event)"
            />
          </span>
        </template>
        <template #handle="{ row }">
          <div class="column-action-group">
            <el-button link type="primary" icon="view" @click="openDetails(row)">
              {{ td("common.button.details") }}
            </el-button>
            <el-button
              link
              type="primary"
              icon="Edit"
              :disabled="isMetadataLocked"
              @click="openColumn(row, true)"
            >
              {{ td("common.button.update") }}
            </el-button>
          </div>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog v-model="dialog.open" :title="dialog.title" width="1200" draggable>
      <el-form
        :model="dialog.form"
        :label-position="labelPosition"
        class="column-form"
        label-width="110px"
        :disabled="isMetadataLocked"
      >
        <el-form-item v-for="field in fields" :key="field.key" :label="label(field.key)">
          <div v-if="!dialog.edit" class="form-readonly">
            {{ displayField(field) }}
          </div>
          <el-input-number
            v-else-if="field.type === 'number'"
            v-model="dialog.form[field.key]"
            disabled
            :min="0"
            :placeholder="t('components.qtSearchBar.inputPlaceholder', { label: label(field.key) })"
            class="number-input"
            controls-position="right"
          />
          <el-select
            v-else-if="field.type === 'columnType'"
            v-model="dialog.form[field.key]"
            disabled
            :placeholder="t('components.qtSearchBar.selectPlaceholder', { label: label(field.key) })"
          >
            <el-option v-for="item in column_type" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-radio-group v-else-if="field.type === 'flag'" v-model="dialog.form[field.key]" disabled>
            <el-radio v-for="item in table_yes_no" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
          <el-input
            v-else
            v-model="dialog.form[field.key]"
            :disabled="!field.editable"
            :placeholder="t('components.qtSearchBar.inputPlaceholder', { label: label(field.key) })"
            clearable
          />
        </el-form-item>

        <el-form-item :label="label('linkCodeTable')">
          <div v-if="!dialog.edit" class="form-readonly">
            {{ dictLabel(table_yes_no, dialog.form.dataElemCodeFlag) }}
          </div>
          <el-radio-group v-else v-model="dialog.form.dataElemCodeFlag">
            <el-radio v-for="item in table_yes_no" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="label('selectCodeTable')">
          <div v-if="!dialog.edit" class="form-readonly">
            {{ dialog.form.dataElemCodeFlag === "1" ? optionName(codeTables, dialog.form.dataElemCodeId) : "-" }}
          </div>
          <el-select
            v-else
            v-model="dialog.form.dataElemCodeId"
            :disabled="dialog.form.dataElemCodeFlag !== '1'"
            :placeholder="t('components.qtSearchBar.selectPlaceholder', { label: label('codeTable') })"
            clearable
            filterable
          >
            <el-option v-for="item in codeTables" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>

        <el-form-item :label="label('linkDataElem')">
          <div v-if="!dialog.edit" class="form-readonly">
            {{ dictLabel(table_yes_no, dialog.form.relDataElmeFlag) }}
          </div>
          <el-radio-group v-else v-model="dialog.form.relDataElmeFlag">
            <el-radio v-for="item in table_yes_no" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="label('selectDataElem')">
          <div v-if="!dialog.edit" class="form-readonly">
            {{ dialog.form.relDataElmeFlag === "1" ? dialog.elementIds.map(id => optionName(dataElements, id)).join(", ") || "-" : "-" }}
          </div>
          <el-select
            v-else
            v-model="dialog.elementIds"
            :disabled="dialog.form.relDataElmeFlag !== '1'"
            :placeholder="t('components.qtSearchBar.selectPlaceholder', { label: label('dataElement') })"
            clearable
            filterable
            multiple
          >
            <el-option v-for="item in dataElements" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>

        <template v-if="!dialog.edit">
          <el-form-item :label="td('common.texts.createdBy')">
            <div class="form-readonly">{{ dialog.form.createBy || "-" }}</div>
          </el-form-item>
          <el-form-item :label="td('common.texts.createdTime')">
            <div class="form-readonly">{{ formatTime(dialog.form.createTime) }}</div>
          </el-form-item>
          <el-form-item :label="td('common.texts.updatedBy')">
            <div class="form-readonly">{{ dialog.form.updateBy || "-" }}</div>
          </el-form-item>
          <el-form-item :label="td('common.texts.updatedTime')">
            <div class="form-readonly">{{ formatTime(dialog.form.updateTime) }}</div>
          </el-form-item>
        </template>

        <el-form-item :label="td('common.texts.description')" class="row-full">
          <div v-if="!dialog.edit" class="form-readonly textarea">{{ dialog.form.description || "-" }}</div>
          <el-input
            v-else
            v-model="dialog.form.description"
            type="textarea"
            :placeholder="t('components.qtSearchBar.inputPlaceholder', { label: td('common.texts.description') })"
            :rows="4"
            :maxlength="256"
            show-word-limit
          />
        </el-form-item>
        <el-form-item v-if="dialog.edit" :label="label('updateMsg')" class="row-full">
          <el-input
            v-model="dialog.updateMsg"
            type="textarea"
            :placeholder="t('components.qtSearchBar.inputPlaceholder', { label: label('updateMsg') })"
            :rows="4"
            :maxlength="256"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialog.open = false">
            {{ td(dialog.edit ? "common.button.cancel" : "common.button.close") }}
          </el-button>
          <el-button v-if="dialog.edit" type="primary" :loading="dialog.saving" @click="saveColumn">
            {{ td("common.button.confirm") }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ColumnList">
import { computed, getCurrentInstance, nextTick, reactive, ref, watch } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";
import { useRoute } from "vue-router";
import useDefaultLang from "@/composables/useDefaultLang";
import { getColumn, listColumn, updateColumn, updateColumnStatus } from "@/api/mc/unreleased/column.js";
import { getDpDataElemList } from "@/api/dp/dataElem/dataElem";

const props = defineProps({
  detail: { type: Object, required: true },
});

const { td, t } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { column_type, table_yes_no } = proxy.useDict("column_type", "table_yes_no");
const route = useRoute();
const tableRef = ref();
const isMetadataLocked = computed(() => String(props.detail.status) === "1");

const label = (field) => td("meta.unreleased.structured.table.detail." + field);
const fields = [
  { key: "columnName" },
  { key: "columnComment" },
  { key: "columnType", type: "columnType" },
  { key: "columnLength", type: "number" },
  { key: "columnPrecision", type: "number" },
  { key: "columnScale", type: "number" },
  { key: "businessDefinition", editable: true },
  { key: "measuringUnit", editable: true },
  { key: "nullableFlag", type: "flag" },
  { key: "defaultValue" },
  { key: "pkFlag", type: "flag" },
  { key: "fkFlag", type: "flag" },
];
const dialog = reactive({
  open: false,
  edit: false,
  form: {},
  elementIds: [],
  updateMsg: "",
  title: "",
  saving: false,
});
const dataElements = ref([]);
const codeTables = ref([]);
let columnRequest = 0;

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onRowDblclick: openDetails,
    },
  },
  columns: [
    {
      label: td("common.texts.number"),
      prop: "id",
      sortable: true,
      width: 70,
    },
    {
      label: label("columnName"),
      prop: "columnName",
      showOverflowTooltip: {
        effect: "light",
      },
      minWidth: 140,
      link: {
        external: openDetails,
      },
    },
    {
      label: label("columnComment"),
      prop: "columnComment",
      showOverflowTooltip: {
        effect: "light",
      },
      minWidth: 140,
    },

    {
      label: label("columnType"),
      prop: "columnType",
      width: 110,
      dict: "column_type",
    },

    {
      label: label("columnLength"),
      prop: "columnLength",
      width: 100,
      sortable: true,
    },
    {
      label: label("columnPrecision"),
      prop: "columnPrecision",
      width: 100,
      sortable: true,
    },
    {
      label: label("columnScaleColumn"),
      prop: "columnScale",
      width: 100,
      sortable: true,
    },

    {
      label: label("nullableFlag"),
      prop: "nullableFlag",
      width: 90,
      dict: "table_yes_no",
    },
    {
      label: label("pkFlag"),
      prop: "pkFlag",
      width: 90,
      dict: "table_yes_no",
    },
    {
      label: label("fkFlag"),
      prop: "fkFlag",
      width: 90,
      dict: "table_yes_no",
    },
    {
      label: td("common.texts.status"),
      prop: "status",
      width: 90,
      slot: "status",
      hide: true,
    },

    {
      label: td("common.texts.updatedBy"),
      prop: "updateBy",
      width: 120,
    },
    {
      label: td("common.texts.updatedTime"),
      prop: "updateTime",
      sortable: true,
      width: 160,
      date: true,
    },
    {
      label: td("common.texts.createdBy"),
      prop: "createBy",
      width: 120,
    },
    {
      label: td("common.texts.createdTime"),
      prop: "createTime",
      sortable: true,
      width: 160,
      date: true,
    },
    {
      label: td("common.texts.operation"),
      width: 220,
      fixed: "right",
      slot: "handle",
    },
  ],
  func: listColumn,
  params: {
    tableId: props.detail.id,
    status: route.query.table_status ? "" : props.detail.status,
    dataType: 1,
  },
});

watch(
  () => [props.detail.id, props.detail.status, route.query.table_status],
  async ([tableId, status, allStatuses]) => {
    tableStore.params.tableId = tableId;
    tableStore.params.status = allStatuses ? "" : status;
    await nextTick();
    tableRef.value?.getList();
  }
);

function dictLabel(options, value) {
  return options.find((item) => String(item.value) === String(value))?.label || value || "-";
}

function displayField(field) {
  const value = dialog.form[field.key];
  if (field.type === "columnType") return dictLabel(column_type.value, value);
  if (field.type === "flag") return dictLabel(table_yes_no.value, value);
  return value ?? "-";
}

function formatTime(value) {
  return proxy.parseTime(value, "{y}-{m}-{d} {h}:{i}") || "-";
}

function optionName(options, id) {
  return options.find((item) => item.id === id)?.name || id || "-";
}

async function loadOptions(type, options) {
  const { data } = await getDpDataElemList({ type });
  options.value = (data?.rows ?? data ?? []).map((item) => ({
    ...item,
    id: String(item.id),
  }));
}

function warnIfLocked() {
  if (!isMetadataLocked.value) return false;
  proxy.$modal.msgWarning(label("fieldsLocked"));
  return true;
}

function openDetails(row) {
  return openColumn(row, false);
}

async function openColumn(row, edit) {
  if (dialog.saving || (edit && warnIfLocked())) return;
  const request = ++columnRequest;
  const { data } = await getColumn(row.id);
  if (request !== columnRequest || !data) return;

  const { dataElemId, dataElemIds, dataElemCodeId, ...form } = data;
  const ids = String(dataElemIds || dataElemId || "").split(",").map(id => id.trim()).filter(Boolean);
  dialog.form = {
    ...form,
    dataElemCodeId: dataElemCodeId == null ? null : String(dataElemCodeId),
    dataElemCodeFlag: String(form.dataElemCodeFlag ?? (dataElemCodeId == null ? "0" : "1")),
    relDataElmeFlag: String(form.relDataElmeFlag ?? (ids.length ? "1" : "0")),
  };
  dialog.elementIds = ids;
  dialog.updateMsg = "";
  dialog.edit = edit;
  dialog.title = label(edit ? "editFieldTitle" : "fieldDetailTitle");
  dialog.open = true;
  void Promise.allSettled([loadOptions("1", dataElements), loadOptions("2", codeTables)]);
}

async function saveColumn() {
  if (dialog.saving || warnIfLocked()) return;
  const {
    id, businessDefinition, measuringUnit, description,
    dataElemCodeFlag, dataElemCodeId, relDataElmeFlag,
  } = dialog.form;
  const dataElemIds = relDataElmeFlag === "1" ? dialog.elementIds.join(",") : "";

  dialog.saving = true;
  try {
    await updateColumn({
      id,
      businessDefinition,
      measuringUnit,
      description,
      dataElemCodeFlag,
      dataElemCodeId: dataElemCodeFlag === "1" ? dataElemCodeId : null,
      relDataElmeFlag,
      dataElemIds: dataElemIds || null,
      updateMsg: dialog.updateMsg,
    });
    proxy.$modal.msgSuccess(label("fieldUpdateSuccess"));
    dialog.open = false;
    tableRef.value?.getList();
  } finally {
    dialog.saving = false;
  }
}

async function handleStatusChange(row, status) {
  const previous = status === "1" ? "0" : "1";
  if (warnIfLocked()) {
    row.status = previous;
    return;
  }
  const action = td(status === "1" ? "common.button.release" : "common.button.cancelRelease");
  try {
    await ElMessageBox.confirm(
      `${td("common.message.confirm")}${action}${td("common.texts.number")}${row.id}${label("fieldDetailTitle")}${td("common.message.question")}`,
      td("common.message.systemPrompt"),
      {
        confirmButtonText: td("common.button.confirm"),
        cancelButtonText: td("common.button.cancel"),
        type: "warning",
      }
    );
    await updateColumnStatus({ id: row.id, status });
    ElMessage.success(action + td("common.message.success"));
  } catch {
    row.status = previous;
  }
}
</script>

<style lang="scss" scoped>
.column-action-group {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;

  :deep(.el-button) {
    margin-left: 0;
  }
}

.locked-action-wrapper {
  display: inline-flex;

  :deep(.el-switch.is-disabled) {
    pointer-events: none;
  }
}
</style>
