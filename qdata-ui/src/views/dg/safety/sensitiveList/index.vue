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
    <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
      <template #search>
        <qt-search-bar
          v-bind="searchStore"
          :params="tableStore.params"
          @query="handleQueryClick"
          @reset="handleResetQueryClick"
        />
      </template>
      <template #actions-data>
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['dg:dgdesensitizelist:add']"
        >
          {{ td('common.button.add') }}
        </el-button>
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="!store.rows.length"
          @click="handleDelete"
          v-hasPermi="['dg:dgdesensitizelist:remove']"
        >
          {{ td('common.button.delete') }}
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #assetNameDesc="{ row }">
          <div class="name-label task-title">
            <div class="task-title-row">
              <div class="task-name-ellipsis">
                <span
                  class="task-name-ellipsis__inner"
                  :title="row.assetName || '-'"
                >
                  {{ row.assetName || "-" }}
                </span>
              </div>
            </div>
            <div class="desc-text" :title="row.assetDescription">
              {{ row.assetDescription }}
            </div>
          </div>
        </template>

        <template #dataLevel="{ row }">
          <div
            style="display: flex; align-items: center"
            v-if="row.dataLevelName"
          >
            <LevelBadge :levelData="row.dataLevelName" />
          </div>
          <span v-else>-</span>
        </template>

        <template #validFlag="{ row }">
          <el-switch style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949;"
            v-model="row.validFlag"
            :active-value="true"
            :inactive-value="false"
            @change="(e) => handleStatusChange(row.id, row, e)"
          />
        </template>

        <template #handle="{ row }">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(row)"
            :disabled="row.validFlag === true"
            v-hasPermi="['dg:dgdesensitizelist:edit']"
          >
            {{ td('common.button.update') }}
          </el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            :disabled="row.validFlag === true"
            @click="handleDelete(row)"
            v-hasPermi="['dg:dgdesensitizelist:remove']"
          >
            {{ td('common.button.delete') }}
          </el-button>
          <el-button
            link
            type="primary"
            icon="View"
            @click="handleDetail(row)"
            v-hasPermi="['dg:dgdesensitizelist:query']"
          >
            {{ td('common.button.details') }}
          </el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="sensitiveRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        @submit.prevent
        :label-position="labelPosition"
      >
        <AssetColumnSelect v-model="form" />
        <qt-form-item :label="td('common.texts.status')" prop="validFlag">
          <el-radio-group v-model="form.validFlag">
            <el-radio
              v-for="opt in validFlagOptions"
              :key="opt.label"
              :value="opt.value"
            >
              {{ opt.label }}
            </el-radio>
          </el-radio-group>
        </qt-form-item>
        <el-form-item
          :label="td('common.texts.description')"
          prop="assetDescription"
          :label-position="labelPosition"
          class="row-full"
        >
          <el-input
            v-model="form.assetDescription"
            type="textarea"
            :placeholder="td('common.form.descriptionPlaceholder')"
            :min-height="192"
            show-word-limit
            maxlength="500"
          />
        </el-form-item>
        <el-form-item
          :label="td('common.texts.remark')"
          prop="remark"
          :label-position="labelPosition"
          class="row-full"
        >
          <el-input
            v-model="form.remark"
            type="textarea"
            :placeholder="td('common.form.remarkPlaceholder')"
            :min-height="192"
            show-word-limit
            maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">{{ td('common.button.cancel') }}</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm">{{ td('common.button.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      :title="title"
      v-model="openDetail"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="sensitiveDetailRef"
        :model="form"
        label-width="110px"
        :label-position="labelPosition"
        class="column-form"
      >
        <el-form-item :label="td('common.texts.number') + ':'" prop="id" :label-position="labelPosition">
          <div class="form-readonly">{{ form.id ?? "-" }}</div>
        </el-form-item>
        <el-form-item :label="td('dg.sensitiveList.assetName')" prop="assetName" :label-position="labelPosition">
          <div class="form-readonly">{{ form.assetName ?? "-" }}</div>
        </el-form-item>
        <el-form-item :label="td('dg.sensitiveList.dataCategory')" prop="dataCategoryName" :label-position="labelPosition">
          <div class="form-readonly">
            {{ form.dataCategoryName ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item :label="td('dg.sensitiveList.dataLevel')" prop="dataLevelName" :label-position="labelPosition">
          <div v-if="form.dataLevelName">
            <LevelBadge :levelData="form.dataLevelName" />
          </div>
          <div v-else class="form-readonly">-</div>
        </el-form-item>

        <el-form-item :label="td('dg.sensitiveList.tableNameLabel')" prop="assetTableName" :label-position="labelPosition">
          <div class="form-readonly">
            {{ form.assetTableName || "-" }}
          </div>
        </el-form-item>
        <el-form-item :label="td('dg.sensitiveList.fieldNameLabel')" prop="assetcolumnName" :label-position="labelPosition">
          <div class="form-readonly">
            {{ form.assetcolumnName || "-" }}
          </div>
        </el-form-item>
        <el-form-item :label="td('common.texts.status')" prop="validFlag" :label-position="labelPosition">
          <el-tag v-if="form.validFlag === true" type="primary">{{ td('dg.sensitiveList.enabled') }}</el-tag>
          <el-tag v-else-if="form.validFlag === false" type="danger">{{ td('dg.sensitiveList.disabled') }}</el-tag>
        </el-form-item>
        <el-form-item
          :label="td('common.texts.description')"
          prop="assetDescription"
          :label-position="labelPosition"
          class="row-full"
        >
          <div class="form-readonly textarea">
            {{ form.assetDescription ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item
          :label="td('common.texts.remark')"
          prop="remark"
          :label-position="labelPosition"
          class="row-full"
        >
          <div class="form-readonly textarea">{{ form.remark ?? "-" }}</div>
        </el-form-item>
        <el-form-item :label="td('common.texts.createdBy')" prop="createBy" :label-position="labelPosition">
          <div class="form-readonly">{{ form.createBy ?? "-" }}</div>
        </el-form-item>
        <el-form-item :label="td('common.texts.createdTime')" prop="createTime" :label-position="labelPosition">
          <div class="form-readonly">
            {{ parseTime(form.createTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
          </div>
        </el-form-item>

        <el-form-item :label="td('common.texts.updatedBy')" prop="updateBy" :label-position="labelPosition">
          <div class="form-readonly">
            {{ form.updateBy ?? "-" }}
          </div>
        </el-form-item>

        <el-form-item :label="td('common.texts.updatedTime')" prop="updateTime" :label-position="labelPosition">
          <div class="form-readonly">
            {{ parseTime(form.updateTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">{{ td('common.button.close') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="SensitiveList">
import useDefaultLang from "@/composables/useDefaultLang"
import {
  listDgDesensitizeList,
  getDgDesensitizeList,
  addDgDesensitizeList,
  updateDgDesensitizeList,
  delDgDesensitizeList,
} from "@/api/dg/safety/DgDesensitizeList";
import AssetColumnSelect from "./components/assetColumnSelect.vue";
import { selectTreeDataCategory } from "@/api/dg/safety/dataCategory/dataCategory";
import LevelBadge from "@/views/dg/safety/dataLevel/components/levelBadge.vue";

import { getCurrentInstance, onMounted, reactive, ref, toRefs } from "vue";

import {delDesensitizeWhitelist} from "@/api/dg/safety/whitelist/desensitizeWhitelist.js";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { dp_model_status } = proxy.useDict("dp_model_status");

const store = reactive({
  rows: [],
});

const dataCategoryList = ref([]);
const allDataCategoryList = ref([]);

function getStatusLabel(v) {
  if (v === true) return td('dg.sensitiveList.enabled');
  if (v === false) return td('dg.sensitiveList.disabled');
  const vv = v === 0 || v ? String(v) : "";
  const found = (dp_model_status.value || []).find(
    (d) => String(d.value) === vv
  );
  return found?.label || (vv ? vv : "-");
}

function initDataCategoryOptions() {
  selectTreeDataCategory().then((res) => {
    const rawData = res?.data || [];
    allDataCategoryList.value = rawData;
    const processTree = (nodes) => {
      return nodes.map((node) => {
        const newNode = { ...node };
        newNode.disabled = String(node.type) === "1";
        if (node.children && node.children.length > 0) {
          newNode.children = processTree(node.children);
        }
        return newNode;
      });
    };
    dataCategoryList.value = processTree(rawData);
  });
}

onMounted(() => {
  initDataCategoryOptions();
});

const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: function (rows) {
        store.rows = rows;
      },
      onRowDblclick: handleDetail,
    },
  },
  columns: [
    { type: "selection", width: 55, align: "left" },
    { label: td('common.texts.number'), prop: "id", width: 60, sortable: true },
    {
      label: td('dg.sensitiveList.nameDesc'),
      prop: "assetName",
      align: "left",
      width: 260,
      slot: "assetNameDesc",
    },
    {
      label: td('dg.sensitiveList.dataCategory'),
      prop: "dataCategoryName",
      align: "left",
      width: 180,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('dg.sensitiveList.dataLevel'),
      prop: "dataLevelName",
      slot: "dataLevel",
      align: "left",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('dg.sensitiveList.tableName'),
      prop: "assetTableName",
      align: "left",
      width: 200,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('dg.sensitiveList.fieldName'),
      prop: "assetcolumnName",
      align: "left",
      width: 180,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('common.texts.status'),
      slot: "validFlag",
    },
    {
      label: td('common.texts.createdBy'),
      prop: "createBy",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('common.texts.createdTime'),
      prop: "createTime",
      width: 150,
      sortable: true,
      sortableKey: "create_time",
      date: true,
    },
    {
      label: td('common.texts.operation'),
      width: 220,
      fixed: "right",
      slot: "handle",
    },
  ],
  func: listDgDesensitizeList,
  params: {
    orderByColumn: "create_time",
    isAsc: "descending",
  },
});
const validFlagOptions = [
  { label: td('dg.sensitiveList.disabled'), value: false },
  { label: td('dg.sensitiveList.enabled'), value: true },
];
const searchStore = reactive({
  items: [
    {
      label: td('dg.sensitiveList.assetName'),
      prop: "assetName",
      align: "left",
      component: { is: "input", placeholder: td('dg.sensitiveList.assetNamePlaceholder') },
    },
    {
      label: td('dg.sensitiveList.dataCategory'),
      prop: "dataCategoryId",
      component: {
        is: "tree-select",
        data: allDataCategoryList,
        props: { value: "id", label: "name", children: "children" },
        valueKey: "id",
        placeholder: td('dg.sensitiveList.dataCategoryPlaceholder'),
        checkStrictly: true,
      },
    },
    {
      label: td('common.texts.status'),
      prop: "validFlag",
      component: {
        is: "select",
        placeholder: td('common.form.statusPlaceholder'),
        options: validFlagOptions,
      },
    },
  ],
});

function handleQueryClick() {
  tableRef.value?.resetQuery();
}
function handleResetQueryClick() {
  tableRef.value.resetQuery();
}

/** Enable disable switch */
function handleStatusChange(id, row, e) {
  const text = e === true ? td('dg.sensitiveList.enabled') : td('dg.sensitiveList.disabled');
  proxy.$modal
    .confirm(td('dg.sensitiveList.confirmStatus', 'Are you sure to "{text}" "{name}"?', { text: text, name: row.assetName || "-" }))
    .then(function () {
      updateDgDesensitizeList({ id, validFlag: row.validFlag }).then(() => {
        proxy.$modal.msgSuccess(td('common.message.msgOpSuccess'));
        tableRef.value.getList();
      });
    })
    .catch(function () {
      row.validFlag = row.validFlag === true ? false : true;
    });
}

const open = ref(false);
const openDetail = ref(false);
const title = ref("");
const data = reactive({
  form: {},
  rules: {
    validFlag: [{ required: true, message: td('common.form.statusRequired'), trigger: "change" }],
  },
});

const { form, rules } = toRefs(data);

// Cancel button
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// form reset
function reset() {
  form.value = {
    id: null,
    assetId: null,
    assetcolumnId: null,
    assetcolumnName: null,
    assetcolumnComment: null,
    dataCategoryId: null,
    assetName: null,
    assetDescription: null,
    dataCategoryCode: null,
    dataCategoryName: null,
    dataLevelName: null,
    assetTableName: null,
    assetTableComment: null,
    validFlag: false,
    remark: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
  };
  proxy.resetForm("sensitiveRef");
}

/** Add button operation */
function handleAdd() {
  reset();
  initDataCategoryOptions();
  open.value = true;
  title.value = td('dg.sensitiveList.addTitle');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  initDataCategoryOptions();
  const _id = row?.id;
  getDgDesensitizeList(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = td('dg.sensitiveList.editTitle');
  });
}
/** Detail button operation */
function handleDetail(row) {
  reset();
  initDataCategoryOptions();
  const _id = row?.id;
  getDgDesensitizeList(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = td('dg.sensitiveList.detailTitle');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["sensitiveRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateDgDesensitizeList(form.value).then(() => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          tableRef.value.getList();
          submitLoading.value = false;
        });
      } else {
        addDgDesensitizeList(form.value).then(() => {
          proxy.$modal.msgSuccess(td('common.message.addSuccess'));
          open.value = false;
          tableRef.value.getList();
          submitLoading.value = false;
        });
      }
    } else {
      submitLoading.value = false;
    }
  });
}

/** Delete button action */
/*function handleDelete(row) {
  let _ids = null;
  if (row?.id) {
    _ids = row.id;
  } else {
    _ids = store.rows.map((item) => item.id).join(",");

  }
  if (!_ids) return;

  proxy.$modal
    .confirm('Are you sure to delete the data item numbered "' + _ids + '"?')
    .then(() => {
      delDgDesensitizeList(_ids).then(() => {
        tableRef.value.getList();
        proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
      });
    })
    .catch(() => {
      //User cancels deletion operation
    });
}*/
function handleDelete(row) {
  const invalidIds = [];
  const message=ref(td('dg.sensitiveList.confirmDeleteSimple'));
  if (row?.id) {
    invalidIds.push(row.id);
    message.value=td('dg.sensitiveList.confirmDeleteId', 'Are you sure to delete item with ID "{id}"?', { id: row.id })
  }else {
    store.rows.forEach(item => {
      // When validFlag is false, record id
      if (item.validFlag === false) {
        invalidIds.push(item.id);
      }
    });
    message.value=td('dg.sensitiveList.confirmDeleteCount', 'Can delete {canDelete}, cannot delete {cannotDelete}. Delete the deletable items?', { canDelete: invalidIds.length, cannotDelete: store.rows.length-invalidIds.length })
  }
  proxy.$modal
      .confirm(message.value)
      .then(() => {
        delDgDesensitizeList(invalidIds).then(() => {
          tableRef.value.getList();
          proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
        });
      })
      .catch(() => {
        // User cancels deletion operation
      });
}

</script>
