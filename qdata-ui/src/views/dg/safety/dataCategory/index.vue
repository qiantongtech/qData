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
    <el-container>
      <qt-tree
        ref="DeptTreeRef"
        :leftWidth="leftWidth"
        :title="td('dg.dataCategory.treeTitle')"
        type="dataCategory"
        :placeholder="td('dg.dataCategory.treePlaceholder')"
        editable
        :api="tagCatTreeApi"
        :extraParams="tagCatExtraParams"
        @node-click="handleNodeClick"
        @tree-change="handleTreeChange"
      />
      <el-main class="main-content">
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
              v-hasPermi="['dg:dataCategory:add']"
            >
              {{ td('common.button.add') }}
            </el-button>

            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="!store.rows.length"
              @click="handleDelete"
              v-hasPermi="['dg:dataCategory:remove']"
            >
              {{ td('common.button.delete') }}
            </el-button>

            <el-button
              type="primary"
              plain
              icon="Operation"
              :disabled="!store.rows.length"
              @click="handleBatchLevel"
            >
              {{ td('dg.dataCategory.assignLevel') }}
            </el-button>
          </template>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #nameDesc="{ row }">
              <div class="name-label task-title">
                <div class="task-title-row">
                  <div class="task-name-ellipsis">
                    <span
                      class="task-name-ellipsis__inner"
                      :title="row.name || '-'"
                    >
                      {{ row.name || "-" }}
                    </span>
                  </div>
                </div>
                <div class="desc-text" :title="row.description || '-'">
                  {{ row.description || "-" }}
                </div>
              </div>
            </template>
            <template #dataLevel="{ row }">
              <div
                style="display: flex; align-items: center"
                v-if="row.dataLevelShortName"
              >
                <LevelBadge :levelData="row.dataLevelShortName" />
              </div>
              <span v-else>-</span>
            </template>
            <template #priority="{ row }">
              <qt-dict-tag :options="dg_data_priority" :value="row.priority" />
            </template>
            <template #desensitizationRulesFlag="{ row }">
              <el-tag
                :type="row.desensitizationRulesFlag == 1 ? 'primary' : 'danger'"
                :style="
                  row.desensitizationRulesFlag == 1 ? 'cursor: pointer' : ''
                "
                @click="handleViewRule(row)"
              >
                {{ row.desensitizationRulesFlag == 1 ? td('dg.dataCategory.configured') : td('dg.dataCategory.notConfigured') }}
              </el-tag>
            </template>
            <template #status="scope">
              <el-switch style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949;"
                v-model="scope.row.validFlag"
                :active-value="true"
                :inactive-value="false"
                @change="(e) => handleStatusChange(scope.row.id, scope.row, e)"
              />
            </template>
            <template #handle="{ row }">
              <el-button
                link
                type="primary"
                icon="View"
                @click="handleDetail(row)"
                v-hasPermi="['dg:dataCategory:query']"
              >
                {{ td('common.button.details') }}
              </el-button>
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(row)"
                :disabled="row.status == 1"
                v-hasPermi="['dg:dataCategory:edit']"
              >
                {{ td('common.button.update') }}
              </el-button>

              <el-popover placement="bottom" :width="150" trigger="click">
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown">
                    {{ td('common.button.more') }}
                  </el-button>
                </template>
                <div style="width: 100px" class="butgdlist">
                  <el-button
                    link
                    type="danger"
                    icon="Delete"
                    :disabled="row.status == 1"
                    @click="handleDelete(row)"
                    v-hasPermi="['dg:dataCategory:remove']"
                  >
                    {{ td('common.button.delete') }}
                  </el-button>
                  <el-button
                    link
                    type="primary"
                    icon="Setting"
                    @click="handleMapping(row)"
                    style="padding-left: 14px"
                  >
                    {{ td('dg.dataCategory.setDesensitization') }}
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>

    <!-- New or detailed data classification dialog box -->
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
        ref="DataCategoryRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        @submit.prevent
        :label-position="labelPosition"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('dg.dataCategory.catCode')" prop="catCode" :label-position="labelPosition">
              <el-tree-select
                filterable
                v-model="form.catCode"
                :data="deptOptions"
                :props="{ value: 'code', label: 'name', children: 'children' }"
                value-key="id"
                :placeholder="td('dg.dataCategory.catCodePlaceholder')"
                check-strictly
                @change="handleCatChange"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('dg.dataCategory.categoryName')" prop="name" :label-position="labelPosition">
              <el-input v-model="form.name" :placeholder="td('dg.dataCategory.categoryNamePlaceholder')" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('dg.dataCategory.dataLevel')" prop="dataLevelId" :label-position="labelPosition">
              <el-select
                v-model="form.dataLevelId"
                :placeholder="td('dg.dataCategory.dataLevelPlaceholder')"
              >
                <el-option
                  v-for="opt in dataLevelOptions"
                  :key="opt.value"
                  :label="opt.label"
                  :value="opt.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <qt-form-item
              :label="td('dg.dataCategory.priority')"
              prop="priority"
              :tip="{ content: td('dg.dataCategory.priorityTip') }"
            >
              <el-select v-model="form.priority" :placeholder="td('dg.dataCategory.priorityPlaceholder')">
                <el-option
                  v-for="dict in dg_data_priority"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </qt-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('dg.dataCategory.shortName')" :label-position="labelPosition">
              <el-input v-model="form.shortName" :placeholder="td('dg.dataCategory.shortNamePlaceholder')" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <qt-form-item
              :label="td('common.texts.status')"
              prop="validFlag"
              :tip="{
                content: td('dg.dataCategory.statusTip'),
              }"
            >
              <el-radio-group v-model="form.validFlag">
                <el-radio :value="false">{{ td('dg.dataCategory.disabledLabel') }}</el-radio>
                <el-radio :value="true">{{ td('dg.dataCategory.enabledLabel') }}</el-radio>
              </el-radio-group>
            </qt-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('common.texts.description')" prop="description" :label-position="labelPosition">
              <el-input
                v-model="form.description"
                type="textarea"
                :placeholder="td('common.form.descriptionPlaceholder')"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
              <el-input
                v-model="form.remark"
                type="textarea"
                maxlength="500"
                show-word-limit
                :placeholder="td('common.form.remarkPlaceholder')"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button size="default" @click="cancel">{{ td('common.button.cancel') }}</el-button>
          <el-button
            type="primary"
            size="default"
            :loading="submitLoading"
            @click="submitForm"
          >
            {{ td('common.button.confirm') }}
          </el-button>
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
        ref="DataCategoryDetailRef"
        :model="form"
        label-width="110px"
        :label-position="labelPosition"
        class="column-form"
      >
        <el-form-item :label="td('common.texts.number') + ':'" prop="id" :label-position="labelPosition">
          <div class="form-readonly">{{ form.id ?? "-" }}</div>
        </el-form-item>
        <el-form-item :label="td('dg.dataCategory.categoryName')" prop="name" :label-position="labelPosition">
          <div class="form-readonly">{{ form.name ?? "-" }}</div>
        </el-form-item>
        <el-form-item :label="td('dg.dataCategory.catCode')" prop="catName" :label-position="labelPosition">
          <div class="form-readonly">
            {{ form.catName ?? form.catCode ?? "-" }}
          </div>
        </el-form-item>

        <el-form-item :label="td('dg.dataCategory.dataLevel')" prop="dataLevelId" :label-position="labelPosition">
          <div v-if="form.dataLevelId">
            <LevelBadge :levelData="form.dataLevelShortName" />
          </div>
          <div class="form-readonly" v-else>-</div>
        </el-form-item>
        <el-form-item :label="td('dg.dataCategory.priority')" prop="priority" :label-position="labelPosition">
          <qt-dict-tag :options="dg_data_priority" :value="form.priority" />
        </el-form-item>
        <el-form-item :label="td('dg.dataCategory.desensitizationConfig')" prop="desensitizationRulesFlag" :label-position="labelPosition">
          <el-tag
            v-if="form.desensitizationRulesFlag == 1"
            type="primary"
            @click="handleViewRule(form)"
            style="cursor: pointer"
          >
            {{ td('dg.dataCategory.configured') }}
          </el-tag>
          <el-tag v-else type="danger">{{ td('dg.dataCategory.notConfigured') }}</el-tag>
        </el-form-item>
        <el-form-item :label="td('common.texts.status')" prop="validFlag" :label-position="labelPosition">
          <el-tag v-if="form.validFlag === true" type="primary">{{ td('dg.dataCategory.enabledLabel') }}</el-tag>
          <el-tag v-else-if="form.validFlag === false" type="danger">{{ td('dg.dataCategory.disabledLabel') }}</el-tag>
        </el-form-item>

        <el-form-item
          :label="td('common.texts.description')"
          prop="description"
          :label-position="labelPosition"
          class="row-full"
        >
          <div class="form-readonly textarea">
            {{ form.description ?? "-" }}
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
          <div class="form-readonly">{{ form.updateBy ?? "-" }}</div>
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

    <el-dialog
      :title="td('dg.dataCategory.assignLevel')"
      class="tag-view"
      v-model="batchLevelOpen"
      width="600px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form-item :label="td('dg.dataCategory.dataLevel')" :label-position="labelPosition">
        <el-select
          v-model="batchDataLevel"
          :placeholder="td('dg.dataCategory.dataLevelPlaceholder')"
          style="width: calc(100% - 117px)"
        >
          <el-option
            v-for="opt in dataLevelOptions"
            :key="String(opt.value)"
            v-bind="opt"
          />
        </el-select>
        <el-button
          type="primary"
          plain
          @click="openDataLevelDialog"
          @mousedown="(e) => e.preventDefault()"
          style="margin-left: 14px"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>{{ td('dg.dataCategory.addLevel') }}
        </el-button>
      </el-form-item>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="batchLevelOpen = false">{{ td('common.button.cancel') }}</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitBatchLevel">{{ td('common.button.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <RuleFormDialog
      ref="ruleDialogRef"
      :append-to="$refs['app-container']"
      :maskRuleOptions="dg_replace_rule"
      :get="getDesensitizeRules"
      :add="addDesensitizeRules"
      :update="updateDesensitizeRules"
      @success="handleDialogSuccess"
    />
    <DataLevelDialog
      v-model:open="dataLevelDialogOpen"
      :title="dataLevelDialogTitle"
      @success="loadDataLevelOptions"
    />
  </div>
</template>

<script setup name="DataCategory">
import useDefaultLang from "@/composables/useDefaultLang"
import {
  listDataCategory,
  getDataCategory,
  delDataCategory,
  addDataCategory,
  updateDataCategory,
  batchDataLevel as batchDataLevelApi,
} from "@/api/dg/safety/dataCategory/dataCategory.js";
import QtTree from "@/components/QtTree/index.vue";
import {
  listDataCategoryCat,
  getDataCategoryCat,
  addDataCategoryCat,
  updateDataCategoryCat,
  delDataCategoryCat,
} from "@/api/dg/safety/dataCategory/dataCategoryCat.js";
import LevelBadge from "@/views/dg/safety/dataLevel/components/levelBadge.vue";
import DataLevelDialog from "@/views/dg/safety/dataLevel/components/dataLevelDialog.vue";
import { listAllDataLevel } from "@/api/dg/dataLevel/dataLevel";
import {
  listDesensitizeRules,
  getDesensitizeRules,
  addDesensitizeRules,
  updateDesensitizeRules,
  delDesensitizeRules,
} from "@/api/dg/safety/desensitizeRules";
import RuleFormDialog from "@/views/dg/safety/desensitizationRules/components/ruleFormDialog.vue";

import { getCurrentInstance, ref, reactive, toRefs, onMounted } from "vue";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { dg_data_priority, dg_replace_rule } = proxy.useDict(
  "dg_data_priority",
  "dg_replace_rule"
);

const deptOptions = ref([]);
const leftWidth = ref(300); // Initial left width
const store = reactive({
  rows: [],
});
const dataLevelOptions = ref([]);
const dataLevelLoading = ref(false);

const tagCatExtraParams = reactive({ validFlag: true });
const tagCatTreeApi = {
  list: listDataCategoryCat,
  get: getDataCategoryCat,
  add: addDataCategoryCat,
  update: updateDataCategoryCat,
  del: delDataCategoryCat,
};

function handleTreeChange(treeData) {
  if (!Array.isArray(treeData)) {
    deptOptions.value = [];
    return;
  }
  deptOptions.value = treeData.map((node) =>
    String(node?.id) === "0" ? { ...node, code: node?.code ?? "" } : node
  );
}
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
    },
  },
  columns: [
    { type: "selection", width: 45 },
    { label: td('common.texts.number'), prop: "id", width: 60, sortable: true },
    {
      label: td('dg.dataCategory.nameDesc'),
      prop: "name",
      slot: "nameDesc",
      align: "left",
      minWidth: 220,
    },

    {
      label: td('dg.dataCategory.shortName'),
      prop: "shortName",
      align: "left",
      width: 150,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('dg.dataCategory.catCode'),
      prop: "catName",
      align: "left",
      width: 150,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('dg.dataCategory.dataLevel'),
      prop: "dataLevelId",
      slot: "dataLevel",
      align: "left",
      width: 150,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('dg.dataCategory.priority'),
      prop: "priority",
      slot: "priority",
      align: "left",
      width: 150,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('dg.dataCategory.desensitizationConfig'),
      prop: "desensitizationRulesFlag",
      slot: "desensitizationRulesFlag",
      align: "left",
      width: 150,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: td('common.texts.status'),
      prop: "validFlag",
      slot: "status",
      minWidth: 120,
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
  func: listDataCategory,
  params: {
    orderByColumn: "create_time",
    isAsc: "descending",
  },
});

const searchStore = reactive({
  items: [
    {
      label: td('dg.dataCategory.categoryName'),
      prop: "name",
      align: "left",
      component: { is: "input", placeholder: td('dg.dataCategory.categoryNamePlaceholder') },
    },
    {
      label: td('dg.dataCategory.dataLevel'),
      prop: "dataLevelId",
      component: {
        is: "select",
        placeholder: td('dg.dataCategory.dataLevelPlaceholder'),
        options: dataLevelOptions,
      },
    },
    // {
    //   label: "priority",
    //   prop: "priority",
    //   component: {
    //     is: "select",
    //     placeholder: "Please select priority",
    //     options: dg_data_priority,
    //   },
    // },
    {
      label: td('common.texts.status'),
      prop: "validFlag",
      component: {
        is: "select",
        placeholder: td('common.form.statusPlaceholder'),
        options: [
          { label: td('dg.dataCategory.enabledLabel'), value: true },
          { label: td('dg.dataCategory.disabledLabel'), value: false },
        ],
      },
    },
  ],
});

// New handleNodeClick function
function handleNodeClick(data) {
  if (!data || String(data.id) === "0") {
    tableStore.params.catCode = null;
  } else {
    const code = data?.code ?? data?.value ?? null;
    tableStore.params.catCode = code ? code : null;
  }
  tableRef.value.getList();
}

function handleQueryClick() {
  tableRef.value?.resetQuery();
}
let DeptTreeRef = ref(null);
function handleResetQueryClick() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = null;
  tableRef.value.resetQuery();
}

/** Enable disable switch */
function handleStatusChange(id, row, e) {
  const text = e ? td('dg.dataCategory.enabledLabel') : td('dg.dataCategory.disabledLabel');
  let dataForm = {
    id: id,
    validFlag: row.validFlag,
  };
  proxy.$modal
    .confirm(td('dg.dataCategory.confirmStatus', 'Are you sure to "{text}" data category "{name}"?', { text: text, name: row.name }))
    .then(function () {
      updateDataCategory(dataForm).then(() => {
        proxy.$modal.msgSuccess(td('common.message.msgOpSuccess'));
        tableRef.value.getList();
      });
    })
    .catch(function () {
      row.validFlag = !row.validFlag;
    });
}

const open = ref(false);
const openDetail = ref(false);
const title = ref("");
const batchLevelOpen = ref(false);
const batchDataLevel = ref(null);
const ruleDialogRef = ref(null);
const dataLevelDialogOpen = ref(false);
const dataLevelDialogTitle = ref(td('dg.dataCategory.addLevel'));
const data = reactive({
  form: { icon: null },
  rules: {
    name: [{ required: true, message: td('dg.dataCategory.categoryNameRequired'), trigger: "blur" }],
    catCode: [
      { required: true, message: td('dg.dataCategory.catCodeRequired'), trigger: "change" },
    ],
    dataLevelId: [
      { required: true, message: td('dg.dataCategory.dataLevelRequired'), trigger: "change" },
    ],
    priority: [
      { required: true, message: td('dg.dataCategory.priorityRequired'), trigger: "change" },
    ],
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
    catId: null,
    catCode: null,
    name: null,
    dataLevelId: null,
    priority: null,
    validFlag: false,
    description: null,
    remark: null,
  };
  proxy.resetForm("DataCategoryRef");
}

function handleCatChange(code) {
  const findNode = (nodes, code) => {
    for (const node of nodes) {
      if (node.code === code) return node;
      if (node.children) {
        const found = findNode(node.children, code);
        if (found) return found;
      }
    }
    return null;
  };
  const selectedNode = findNode(deptOptions.value, code);
  if (selectedNode) {
    form.value.catId = selectedNode.id;
  } else {
    form.value.catId = null;
  }
}

/** Add button operation */
function handleAdd() {
  reset();
  // If a node is selected in the left tree, prefill the category it belongs to.
  if (tableStore.params.catCode) {
    form.value.catCode = tableStore.params.catCode;
    // You need to find the corresponding catId. You may need to find it from deptOptions.
    const findNode = (nodes, code) => {
      for (const node of nodes) {
        if (node.code === code) return node;
        if (node.children) {
          const found = findNode(node.children, code);
          if (found) return found;
        }
      }
      return null;
    };
    const selectedNode = findNode(deptOptions.value, tableStore.params.catCode);
    if (selectedNode) {
      form.value.catId = selectedNode.id;
    }
  }
  open.value = true;
  title.value = td('dg.dataCategory.addTitle');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const _id = row.id;
  getDataCategory(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = td('dg.dataCategory.editTitle');
  });
}
/** Detail button operation */
function handleDetail(row) {
  reset();
  const _id = row?.id;
  if (!_id) return;
  getDataCategory(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = td('dg.dataCategory.detailTitle');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["DataCategoryRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateDataCategory(form.value).then(() => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          tableRef.value.getList();
          submitLoading.value = false;
        });
      } else {
        addDataCategory(form.value).then(() => {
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
function handleDelete(row) {
  let _ids = null;
  if (row?.id) {
    _ids = row.id;
  } else {
    _ids = store.rows.map((item) => item.id).join(",");
  }
  if (!_ids) return;

  proxy.$modal
    .confirm(td('dg.dataCategory.confirmDeleteId', 'Are you sure to delete item with ID "{id}"?', { id: _ids }))
    .then(function () {
      return delDataCategory(_ids);
    })
    .then(() => {
      tableRef.value.getList();
      proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
    })
    .catch(() => {});
}

async function loadDataLevelOptions() {
  dataLevelLoading.value = true;
  try {
    const res = await listAllDataLevel({});
    const rows = res?.data || res?.data?.rows || [];
    dataLevelOptions.value = rows.map((r) => ({
      ...r,
      label: r?.shortName || r?.name || "-",
      value: r?.id,
    }));
  } finally {
    dataLevelLoading.value = false;
  }
}

function openDataLevelDialog() {
  dataLevelDialogTitle.value = td('dg.dataCategory.addLevel');
  dataLevelDialogOpen.value = true;
}

function handleBatchLevel() {
  if (!store.rows.length) return;
  batchDataLevel.value = null;
  batchLevelOpen.value = true;
  loadDataLevelOptions();
}

async function submitBatchLevel() {
  if (submitLoading.value) return;
  if (!batchDataLevel.value) {
    proxy.$modal.msgWarning(td('dg.dataCategory.selectLevelRequired'));
    return;
  }
  submitLoading.value = true;
  try {
    await batchDataLevelApi({
      ids: store.rows.map((r) => r.id),
      dataLevelId: batchDataLevel.value,
    });
    proxy.$modal.msgSuccess(td('dg.dataCategory.setSuccess'));
    batchLevelOpen.value = false;
    tableRef.value.getList();
  } finally {
    submitLoading.value = false;
  }
}

function handleMapping(row) {
  if (!row?.id) return;
  if (row.desensitizationRulesId) {
    ruleDialogRef.value?.open({
      id: row.desensitizationRulesId,
      title: td('dg.desensitizationRules.editTitle'),
    });
  } else {
    ruleDialogRef.value?.open({
      title: td('dg.dataCategory.setDesensitization'),
      form: { dataCategoryId: row.id },
    });
  }
}

function handleViewRule(row) {
  if (row.desensitizationRulesFlag != 1 || !row.desensitizationRulesId) return;
  ruleDialogRef.value?.open({
    id: row.desensitizationRulesId,
    title: td('dg.dataCategory.viewDesensRule'),
    readonly: true,
  });
}

function handleDialogSuccess() {
  tableRef.value.getList();
}

loadDataLevelOptions();
</script>

<style scoped lang="scss">
</style>
