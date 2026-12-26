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
    <qt-guide-tip tip-id="mc/task/structured" />
    <el-container>
      <!-- <SourceSystemTree
        ref="sourceSystemTreeRef"
        @node-click="handleNodeClick"
        @data-loaded="handleTreeDataLoaded"
      /> -->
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
            <el-button type="primary" plain @click="handleAddClick">
              <i class="iconfont-mini icon-xinzeng mr5"></i
              >{{ td("mc.task.structured.addTask") }}
            </el-button>
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="!store.rows.length"
              @click="handleDeleteColumnClick"
            >
              {{ td("mc.task.structured.deleteSelected") }}
            </el-button>
          </template>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #source="{ row }">
              <CollectionSourceCell :row="row" />
            </template>

            <template #statuses="{ row }">
              <div class="task-statuses">
                <span>{{ td("mc.task.structured.taskStatus") }}</span>
                <el-switch
                  v-if="row.status != null"
                  v-model="row.status"
                  :aria-label="td('mc.task.structured.taskStatus')"
                  active-value="1"
                  inactive-value="0"
                  @change="handleTaskStatusChange(row, $event)"
                />
                <span v-else>–</span>
                <span>{{ td("mc.task.structured.schedulerStatus") }}</span>
                <el-switch
                  v-if="row.schedulerStatus != null"
                  v-model="row.schedulerStatus"
                  :aria-label="td('mc.task.structured.schedulerStatus')"
                  active-value="1"
                  inactive-value="0"
                  @change="handleSchedulerStatusChange(row, $event)"
                />
                <span v-else>–</span>
              </div>
            </template>

            <template #handle="{ row }">
              <el-button
                link
                type="primary"
                icon="Edit"
                :disabled="row.status == '1'"
                @click="handleEditClick(row)"
              >
                {{ td("common.button.update") }}
              </el-button>
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetailClick(row)"
              >
                {{ td("common.button.details") }}
              </el-button>
              <el-popover
                placement="bottom"
                :width="150"
                trigger="click"
                popper-class="handle-popover"
              >
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown">
                    {{ td("common.button.more") }}
                  </el-button>
                </template>
                <div class="task-action-list">
                  <el-button
                    link
                    type="primary"
                    icon="Document"
                    @click="handleInstanceClick(row)"
                  >
                    {{ td("mc.task.structured.collectInstance") }}
                  </el-button>
                  <el-button
                    link
                    type="primary"
                    icon="VideoPlay"
                    :disabled="row.status == '0'"
                    :loading="runClickLoading"
                    @click="handleRunClick(row)"
                  >
                    {{ td("mc.task.structured.executeOnce") }}
                  </el-button>
                  <el-button
                    link
                    type="danger"
                    icon="Delete"
                    :disabled="row.status == '1'"
                    @click="handleDeleteClick(row)"
                  >
                    {{ td("common.button.delete") }}
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>

    <!-- Scheduling cycle pop-up window -->
    <el-dialog
      :title="td('mc.task.structured.cronGenerator')"
      v-model="cronDialog.open"
      :append-to="$refs['app-container']"
      destroy-on-close
    >
      <qt-cron-editor
        @hide="handleCloseCronClick"
        @fill="handleConfirmCronClick"
        :expression="cronDialog.data"
      />
    </el-dialog>

    <!-- Add/modify pop-up window -->
    <el-dialog
      v-model="dialog.open"
      :title="dialog.title"
      width="1200"
      :loading="dialog.loading"
      @close="handleCancelClick"
    >
      <el-form
        :model="dialog.form"
        :rules="rules"
        ref="formRef"
        label-width="110px"
        :label-position="labelPosition"
        class="column-form"
      >
        <el-form-item
          :label="td('mc.task.structured.sourceSystem')"
          prop="sourceSystemId"
          :label-position="labelPosition"
        >
          <el-tree-select
            filterable
            v-model="dialog.form.sourceSystemId"
            :data="store.sourceSystems"
            :props="{ value: 'id', label: 'name', children: 'children' }"
            value-key="id"
            :placeholder="td('mc.task.structured.sourceSystemPlaceholder')"
            check-strictly
            @change="handleDomainChange"
            default-expand-all
          />
        </el-form-item>

        <el-form-item
          :label="td('mc.task.structured.taskName')"
          prop="name"
          :label-position="labelPosition"
        >
          <el-input
            v-model="dialog.form.name"
            :placeholder="td('mc.task.structured.taskNamePlaceholder')"
          />
        </el-form-item>

        <el-form-item
          :label="td('mc.task.structured.datasourceName')"
          prop="datasourceId"
          :label-position="labelPosition"
        >
          <DatasourceList
            v-model="dialog.form.datasourceId"
            :placeholder="td('mc.task.structured.datasourceNamePlaceholder')"
            @change="handleDatasourceChange"
            :data="store.datasources"
            flag="mcStructuredTask"
          />
        </el-form-item>

        <el-form-item
          :label="td('mc.task.structured.dbType')"
          prop="dbType"
          :label-position="labelPosition"
        >
          <el-input
            v-model="dialog.form.dbType"
            disabled
            :placeholder="td('mc.task.structured.dbTypePlaceholder')"
          />
        </el-form-item>
        <el-form-item
          :label="td('mc.task.structured.ip')"
          prop="ip"
          :label-position="labelPosition"
        >
          <el-input
            v-model="dialog.form.ip"
            disabled
            :placeholder="td('mc.task.structured.ipPlaceholder')"
          />
        </el-form-item>

        <el-form-item
          :label="td('mc.task.structured.port')"
          prop="port"
          :label-position="labelPosition"
        >
          <el-input
            v-model="dialog.form.port"
            disabled
            :placeholder="td('mc.task.structured.portPlaceholder')"
          />
        </el-form-item>
        <el-form-item
          :label="td('mc.task.structured.username')"
          prop="username"
          :label-position="labelPosition"
        >
          <el-input
            v-model="dialog.form.username"
            disabled
            :placeholder="td('mc.task.structured.usernamePlaceholder')"
          />
        </el-form-item>

        <el-form-item
          :label="td('mc.task.structured.leader')"
          prop="leader"
          :label-position="labelPosition"
        >
          <el-tree-select
            filterable
            v-model="dialog.form.leader"
            :data="store.userList"
            :props="{
              value: 'userId',
              label: 'nickName',
              children: 'children',
            }"
            value-key="userId"
            :placeholder="td('mc.task.structured.leaderInfo')"
            check-strictly
            @change="handleUserChange"
          />
        </el-form-item>
        <el-form-item
          :label="td('mc.task.structured.leaderPhone')"
          prop="leaderPhone"
          :label-position="labelPosition"
        >
          <el-input
            v-model="dialog.form.leaderPhone"
            disabled
            :placeholder="td('mc.task.structured.contactPhoneInfo')"
          />
        </el-form-item>

        <el-form-item
          v-if="false"
          :label="td('mc.task.structured.collectionMode')"
          prop="collectionMode"
          :label-position="labelPosition"
          class="row-full"
        >
          <el-radio-group v-model="dialog.form.collectionMode">
            <el-radio
              v-for="dict in toValue(dicts.mc_collect_mode)"
              :key="dict.value"
              :value="dict.value"
            >
              {{ dict.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <ScheduleConfig v-if="dialog.open" v-model="dialog.form.cronExpression" prop="cronExpression">
          <el-form-item
            :label="td('mc.task.structured.cronExpression')"
            prop="cronExpression"
            :tip="{
              content: td('mc.task.structured.cronTip'),
            }"
            class="cron-expression-form-item"
          >
            <el-input
              v-model="dialog.form.cronExpression"
              :placeholder="td('mc.task.structured.cronExpressionPlaceholder')"
            >
              <template #append>
                <el-button
                  type="primary"
                  @click="handleOpenCronClick"
                  style="
                    background-color: var(--qt-primary);
                    color: var(--qt-text-inverse);
                  "
                >
                  {{ td("mc.task.structured.cronConfig") }}
                  <el-icon class="el-icon--right"><Clock /></el-icon>
                </el-button>
              </template>
            </el-input>
            <p
              v-if="showCronExpressionDescription"
              class="form-item-description cron-expression-description"
            >
              {{
                td(
                  "mc.task.structured.cronExpressionDescription",
                  "定义任务自动采集的时间和执行频率"
                )
              }}
            </p>
          </el-form-item>
        </ScheduleConfig>

        <el-form-item
          :label="td('mc.task.structured.collectionScope')"
          prop="collectionScope"
          :label-position="labelPosition"
          class="row-full"
        >
          <div class="collection-wrap">
            <el-radio-group v-model="dialog.form.collectionScope">
              <el-radio
                v-for="dict in toValue(dicts.mc_collect_scope)"
                :key="dict.value"
                :value="dict.value"
              >
                {{ dict.label }}
              </el-radio>
            </el-radio-group>

            <el-form-item
              v-if="dialog.form.collectionScope == 1"
              prop="tables"
              label-width="0"
              :label-position="labelPosition"
              style="margin-bottom: 0"
            >
              <el-transfer
                v-model="dialog.form.tables"
                :data="dialog.tableList"
                :props="{ label: 'label', key: 'dbName' }"
                filterable
                :filter-method="onFilterTransfer"
                :filter-placeholder="td('mc.task.structured.inputDbName')"
                :titles="[
                  td('mc.task.structured.selectSourceDb'),
                  td('mc.task.structured.selectSelectedDb'),
                ]"
                style="--el-transfer-panel-width: 320px"
              />
            </el-form-item>
          </div>
        </el-form-item>

        <el-form-item
          :label="td('common.texts.description')"
          prop="description"
          :label-position="labelPosition"
          class="row-full"
        >
          <el-input
            v-model="dialog.form.description"
            type="textarea"
            :placeholder="td('common.form.descriptionPlaceholder')"
            :min-height="192"
            show-word-limit
            :maxlength="500"
          />
        </el-form-item>

        <el-form-item
          :label="td('common.texts.remark')"
          prop="remark"
          :label-position="labelPosition"
          class="row-full"
        >
          <el-input
            v-model="dialog.form.remark"
            type="textarea"
            :placeholder="td('common.form.remarkPlaceholder')"
            :min-height="192"
            show-word-limit
            :maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="handleCancelClick">{{
            td("common.button.cancel")
          }}</el-button>
          <el-button
            type="primary"
            :loading="dialog.loading"
            @click="handleConfirmClick"
          >
            {{ td("common.button.confirm") }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="McTaskStructured">
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

import {
  reactive,
  ref,
  getCurrentInstance,
  toValue,
  computed,
  watch,
} from "vue";

import QtCronEditor from "@/components/QtCronEditor/index.vue";
import DatasourceList from "@/components/QtDatasource/List.vue";
import SourceSystemTree from "./components/sourceSystemTree.vue";
import { getParentLabelPath, parseTime } from "@/utils/anivia.js";
import {
  listTask,
  addTask,
  getTask,
  updateTask,
  delTask,
  getRealtimeMcTaskScopeList,
  updateReleaseJobTask,
  updateReleaseSchedule,
  runJobOnce,
  sourceSystemTree,
  batchDeleteCheck,
} from "@/api/mc/task/task";
import { listDaDatasource } from "@/api/mc/dataSource/dataSource";
import { deptUserTree } from "@/api/system/system/user.js";
import { listValidSourceSystem } from "@/api/att/sourceSystem/sourceSystem";
import useDefaultLang from "@/composables/useDefaultLang";
import { cronToZh } from "@/utils/cronUtils";
import { contactColumn } from "@/views/meta/tableColumns";
import CollectionSourceCell from "@/views/meta/components/CollectionSourceCell.vue";
import { checkApi } from "@/api/ds/api/api.js";

import { ElMessage } from "element-plus";

const { td } = useDefaultLang();

const showCronExpressionDescription = ref(true);
const validateCronExpression = (_rule, value, callback) => {
  showCronExpressionDescription.value = Boolean(value);
  if (!value) {
    callback(
      new Error(td("mc.task.structured.cronRequired", "请配置调度周期"))
    );
    return;
  }
  callback();
};

const rules = {
  sourceSystemId: [
    {
      required: true,
      message: td("mc.task.structured.sourceSystemRequired"),
      trigger: "change",
    },
  ],
  name: [
    {
      required: true,
      message: td("mc.task.structured.taskNameRequired"),
      trigger: "blur",
    },
    {
      min: 2,
      max: 20,
      message: td("mc.task.structured.taskNameLength"),
      trigger: "blur",
    },
  ],
  datasourceId: [
    {
      required: true,
      message: td("mc.task.structured.datasourceRequired"),
      trigger: "change",
    },
  ],
  dbType: [
    {
      required: true,
      message: td("mc.task.structured.dbTypeRequired"),
      trigger: ["blur", "change"],
    },
  ],
  ip: [
    {
      required: true,
      message: td("mc.task.structured.ipRequired"),
      trigger: ["blur", "change"],
    },
  ],
  port: [
    {
      required: true,
      message: td("mc.task.structured.portRequired"),
      trigger: ["blur", "change"],
    },
  ],
  username: [
    {
      required: true,
      message: td("mc.task.structured.usernameRequired"),
      trigger: ["blur", "change"],
    },
  ],
  cronExpression: [
    {
      required: true,
      validator: validateCronExpression,
      trigger: "blur",
    },
  ],
  collectionMode: [
    {
      required: true,
      message: td("mc.task.structured.collectionModeRequired"),
      trigger: "change",
    },
  ],
  collectionScope: [
    {
      required: true,
      message: td("mc.task.structured.collectionScopeRequired"),
      trigger: "change",
    },
  ],
  tables: [
    {
      required: true,
      validator: (rule, value, callback) => {
        if (
          dialog.form.collectionScope == "1" &&
          (!value || value.length === 0)
        ) {
          callback(new Error(td("mc.task.structured.selectedDbRequired")));
        } else {
          callback();
        }
      },
      trigger: "change",
    },
  ],
};

const DETAIL_PATH = "/dg/meta/task/detail";

const { proxy } = getCurrentInstance();
const runClickLoading = ref(false);
const dicts = proxy.useDict(
  "datasource_type",
  "mc_collect_scope",
  "mc_collect_mode"
);

const router = useRouter();

const formRef = ref();
const sourceSystemTreeRef = ref();
const store = reactive({
  loading: false,
  rows: [],
  domains: [],
  treeDomains: [],
  sourceSystems: [],
  flatSourceSystems: [],
  datasources: [],
  userList: [],
});

function getAllSourceSystems() {
  listValidSourceSystem().then((res) => {
    store.sourceSystems = res.data;
    // Flatten data for lookups
    const flatten = (list) => {
      if (!Array.isArray(list)) return [];
      let result = [];
      list.forEach((item) => {
        result.push(item);
        if (item.children && item.children.length > 0) {
          result = result.concat(flatten(item.children));
        }
      });
      return result;
    };
    store.flatSourceSystems = flatten(res.data);
  });
}

function handleTreeDataLoaded({ treeData, flatData }) {
  store.treeDomains = treeData;
  store.domains = flatData;
}

// Node click event
function handleNodeClick(data) {
  // Clear previous filters
  tableStore.params.sourceSystemId = undefined;
  tableStore.params.datasourceId = undefined;
  tableStore.params.id = undefined;
  tableStore.params.type = undefined;

  if (data.type === "SOURCE") {
    tableStore.params.sourceSystemId = data.id;
  } else if (data.type === "DATASOURCE") {
    tableStore.params.datasourceId = data.id;
    tableStore.params.type = data.type;
  } else if (data.type === "DATABASE") {
    tableStore.params.id = data.taskId;
  }
  tableRef.value.getList();
}

// list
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
      onRowDblclick: handleDetailClick,
    },
  },
  columns: [
    {
      type: "selection",
      width: 55,
    },
    {
      label: td("common.texts.number"),
      prop: "id",
      sortable: true,
      width: 60,
    },
    {
      label: td("mc.task.structured.taskInfo"),
      prop: "name",
      minWidth: 240,
      align: "left",
      showOverflowTooltip: false,
      info: {
        title: "name",
        desc: "description",
        click: handleDetailClick,
      },
    },
    {
      label: td("mc.task.structured.collectionSource"),
      prop: "sourceSystemName",
      slot: "source",
      align: "left",
      minWidth: 180,
      showOverflowTooltip: false,
    },
    {
      label: td("mc.task.structured.taskScheduleStatus"),
      prop: "status",
      slot: "statuses",
      align: "left",
      width: 165,
      showOverflowTooltip: false,
    },
    {
      label: td("mc.task.structured.scheduleAndLastRun"),
      prop: "lastExecuteTime",
      align: "left",
      width: 235,
      list: [
        { prop: (row) => cronToZh(row.cronExpression) },
        { prop: (row) => parseTime(row.lastExecuteTime, "{y}-{m}-{d} {h}:{i}") },
      ],
    },
    contactColumn(td("mc.task.structured.personCharge"), "personChargeName", "leaderPhone"),
    contactColumn(td("common.texts.createdBy"), "createBy", "createPhoneNumber"),
    {
      label: td("common.texts.createdTime"),
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      width: 160,
      date: true,
    },
    {
      label: td("common.texts.operation"),
      width: 210,
      fixed: "right",
      slot: "handle",
    },
  ],
  func: listTask,
  params: {},
  events: {
    formatParams(params) {
      if (!params.time || !params.time.length) return params;
      const { time, ...other } = { ...params };
      other.createTimeStart = time[0];
      other.createTimeEnd = time[1];
      return other;
    },
  },
});

// search terms
const searchStore = reactive({
  items: [
    {
      label: td("mc.task.structured.taskName"),
      prop: "name",
      component: {
        is: "input",
      },
    },

    {
      label: td("common.texts.createdTime"),
      prop: "time",
      style: { width: "320px" },
      component: {
        is: "date-picker",
        type: "daterange",
        startPlaceholder: computed(() =>
          td("common.form.startDatePlaceholder")
        ),
        endPlaceholder: computed(() => td("common.form.endDatePlaceholder")),
      },
    },
  ],
});

// Add/modify pop-up window
const DEFAULT_FORM = {
  collectionMode: "1",
  collectionScope: "2",
  scheduler: "DOLPHINSCHEDULER",
  tables: [],
};
const dialog = reactive({
  open: false,
  title: "",
  loading: false,
  tableList: [],
  form: {
    ...DEFAULT_FORM,
  },
});

// Scheduling cycle pop-up window
const cronDialog = reactive({
  open: false,
  data: "",
});

// Get the source system path
const getDomainPath = computed(() => {
  return function (id) {
    let domainName = getParentLabelPath(store.sourceSystems, id, {
      idKey: "id",
      labelKey: "name",
      childrenKey: "children",
    });
    const idx = domainName.indexOf("/");
    return idx == -1 ? domainName : domainName.slice(idx + 1);
  };
});

// Get a list of data sources
function getDatasources() {
  listDaDatasource().then((res) => {
    res.data.rows.forEach((item) => {
      item.datasourceConfig = item.datasourceConfig
        ? JSON.parse(item.datasourceConfig)
        : {};
    });
    store.datasources = res.data.rows;
  });
}

// Search button action
function handleQueryClick() {
  tableRef.value?.resetQuery();
}

// reset button action
function handleResetQueryClick() {
  if (sourceSystemTreeRef.value?.resetTree) {
    sourceSystemTreeRef.value.resetTree();
  }
  tableStore.params.sourceSystemId = null;
  tableStore.params.datasourceId = null;
  tableStore.params.id = null;
  tableRef.value?.resetQuery();
}

// Get user list
function getUserList() {
  deptUserTree().then((res) => {
    store.userList = res.data;
  });
}

// Switch user
function handleUserChange(id) {
  const data = store.userList.find((item) => item.userId === id);
  dialog.form.leaderPhone = data.phonenumber;
}

// Switch data source
function handleDatasourceChange(id, falg = true) {
  const data = store.datasources.find((item) => item.id === id);
  dialog.form.ip = data.ip;
  dialog.form.port = data.port;
  dialog.form.username = data.datasourceConfig?.username;
  dialog.form.dbType = data.datasourceType;
  if (falg) {
    dialog.form.tables = [];
  }
  getRealtimeMcTaskScopeList(id).then((res) => {
    dialog.tableList = res.data.map((item) => ({
      ...item,
      label: item.schemaName
        ? `${item.dbName}.${item.schemaName}`
        : item.dbName,
    }));
  });
}

// Switch source system
function handleDomainChange(id) {
  const data = store.flatSourceSystems.find((item) => item.id === id);
  if (data) {
    dialog.form.sourceSystemId = data.id;
    dialog.form.sourceSystemName = data.name;
  }
}
function handleRunClick(val) {
  if (runClickLoading.value) return;
  runClickLoading.value = true;
  runJobOnce({ id: val.id })
    .then((res) => {
      runClickLoading.value = false;
      if (res.code == 200) {
        ElMessage.success(td("mc.task.structured.executeSuccess"));
      }
    })
    .catch(() => {
      runClickLoading.value = false;
    });
}
// Open the scheduling cycle pop-up window
function handleOpenCronClick() {
  cronDialog.data = dialog.form.cronExpression;
  cronDialog.open = true;
}

// Close the scheduling cycle pop-up window
function handleCloseCronClick() {
  cronDialog.open = false;
  cronDialog.data = "";
}

// Confirm scheduling cycle pop-up window
function handleConfirmCronClick(data) {
  dialog.form.cronExpression = data;
  formRef.value?.validateField("cronExpression");
  cronDialog.open = false;
}

// Click for details
function handleDetailClick(row) {
  router.push({
    path: DETAIL_PATH,
    query: {
      id: row.id,
    },
  });
}

// Click to add
function handleAddClick() {
  dialog.title = td("mc.task.structured.addTask");
  dialog.form.scheduler = DEFAULT_FORM.scheduler;
  dialog.open = true;
  dialog.func = addTask;
}

// Cancel addition/modification
function handleCancelClick() {
  formRef.value.resetFields();
  showCronExpressionDescription.value = true;
  dialog.form = {
    ...DEFAULT_FORM,
  };
  dialog.tableList = [];
  dialog.loading = false;
  dialog.open = false;
}

// Confirm addition/modification
async function handleConfirmClick() {
  if (dialog.loading) return;

  let valid = false;
  try {
    valid = await formRef.value.validate();
  } catch (err) {
    return;
  }
  if (!valid) {
    return;
  }

  dialog.loading = true;
  const { tables, ...params } = dialog.form;
  if (params.collectionScope == "1") {
    params.scopeSaveReqVOS = dialog.tableList.filter((item) =>
      tables.includes(item.dbName)
    );
  }
  try {
    if (!(await checkDolphinScheduler(params.scheduler))) {
      return;
    }
    await dialog.func(params);
    handleCancelClick();
    tableRef.value.getList();
  } catch (err) {
    console.error(err);
  } finally {
    dialog.loading = false;
  }
}

// Open the modification pop-up window
function handleEditClick(row) {
  dialog.open = true;
  dialog.func = updateTask;
  dialog.title = td("mc.task.structured.editTask");
  getTask(row.id).then((res) => {
    if (res.data.scopeSaveReqVOS) {
      res.data.tables = res.data.scopeSaveReqVOS.map((item) => item.dbName);
    }
    // Make sure the source system name is included in the echo
    if (res.data.sourceSystemId && !res.data.sourceSystemName) {
      const system = store.flatSourceSystems.find(
        (item) => item.id === res.data.sourceSystemId
      );
      if (system) {
        res.data.sourceSystemName = system.name;
      }
    }
    dialog.form = {
      ...res.data,
      scheduler: res.data.scheduler || DEFAULT_FORM.scheduler,
    };
    handleDatasourceChange(res.data.datasourceId, false);
  });
}

// Delete
function handleDeleteClick(row) {
  ElMessageBox.confirm(
    td("mc.task.structured.confirmDelete", "", { id: row.id }),
    td("common.message.systemPrompt"),
    {
      confirmButtonText: td("common.button.confirm"),
      cancelButtonText: td("common.button.cancel"),
      type: "warning",
    }
  )
    .then(() => {
      return delTask(row.id);
    })
    .then(() => {
      ElMessage.success(td("common.message.deleteSuccess"));
      tableRef.value.getList();
    });
}

// Collection examples
function handleInstanceClick(row) {
  router.push({
    path: DETAIL_PATH,
    query: {
      id: row.id,
      tab: "CollectInstance",
    },
  });
}

// Delete selected row
function handleDeleteColumnClick() {
  if (!store.rows.length) return;
  const ids = store.rows.map((item) => item.id);
  store.loading = true;
  batchDeleteCheck(ids).then((res) => {
    const { canDeleteCount, cannotDeleteCount, canDeleteIds } = res.data;
    store.loading = false;
    ElMessageBox.confirm(
      td("mc.task.structured.confirmDeleteSelected", {
        count: canDeleteCount,
        notDeleteCount: cannotDeleteCount,
      }),
      td("common.message.systemPrompt"),
      {
        confirmButtonText: td("common.button.confirm"),
        cancelButtonText: td("common.button.cancel"),
        type: "warning",
      }
    )
      .then(() => {
        if (!canDeleteIds.length) {
          ElMessage.success(td("common.message.deleteSuccess"));
          return;
        }
        return delTask(canDeleteIds);
      })
      .then((res) => {
        if (!res) return;
        ElMessage.success(td("common.message.deleteSuccess"));
        tableRef.value.getList();
      });
  });
}

// filter table
function onFilterTransfer(value, item) {
  if (!value) return item;
  const txt = (item.label || item.dbName || "").toLowerCase();
  return txt.includes(value.toLowerCase());
}

// Switch task status
function handleTaskStatusChange(row, status) {
  const action =
    status == 1
      ? td("mc.task.structured.publish")
      : td("mc.task.structured.cancelPublish");
  ElMessageBox.confirm(
    td("mc.task.structured.confirmPublish", "", {
      action,
      name: row.name,
    }),
    td("common.message.systemPrompt"),
    {
      confirmButtonText: td("common.button.confirm"),
      cancelButtonText: td("common.button.cancel"),
      type: "warning",
    }
  )
    .then(() => {
      return updateReleaseJobTask({
        id: row.id,
        status,
      });
    })
    .then(() => {
      ElMessage.success(
        td("mc.task.structured.publishSuccess", "", {
          name: row.name,
          action,
        })
      );
      row.status = status;
    })
    .catch(() => {
      row.status = status == "1" ? "0" : "1";
    });
}

// Switch scheduling status
function handleSchedulerStatusChange(row, status) {
  const action =
    status == 1
      ? td("mc.task.structured.online")
      : td("mc.task.structured.offline");
  ElMessageBox.confirm(
    td("mc.task.structured.confirmScheduler", "", {
      action,
      name: row.name,
    }),
    td("common.message.systemPrompt"),
    {
      confirmButtonText: td("common.button.confirm"),
      cancelButtonText: td("common.button.cancel"),
      type: "warning",
    }
  )
    .then(() => {
      return updateReleaseSchedule({
        id: row.id,
        status,
      });
    })
    .then(() => {
      ElMessage.success(
        td("mc.task.structured.schedulerSuccess", "", {
          name: row.name,
          action,
        })
      );
      row.schedulerStatus = status;
    })
    .catch(() => {
      row.schedulerStatus = status == "1" ? "0" : "1";
    });
}

async function checkDolphinScheduler(scheduler) {
  if (scheduler !== "QUARTZ") {
    const resp = await checkApi();
    if (!resp.data) {
      proxy.$modal.msgWarning(
        td(
          "dpp.integratioTask.upDs",
          "Please start the DolphinScheduler scheduler！"
        )
      );
    }
    return resp.data;
  }
  return true;
}

getDatasources();
getUserList();
getAllSourceSystems();
</script>

<style lang="scss" scoped>
.task-statuses {
  display: grid;
  grid-template-columns: max-content auto;
  align-items: center;
  gap: 2px var(--qt-space-2);
  font-size: 12px;
}

.form-item-description {
  display: flex;
  align-items: center;
  color: #888;
  font-size: 12px;
  line-height: 1.5;
  margin: 0;
}

.cron-expression-form-item :deep(.el-form-item__content) {
  padding-bottom: 18px;
}

.cron-expression-description,
.cron-expression-form-item :deep(.el-form-item__error) {
  position: absolute;
  top: auto;
  bottom: 0;
  left: 0;
  box-sizing: border-box;
  height: 18px;
  padding-top: 0;
  line-height: 18px;
}

.engine-config-grid {
  margin-top: 2px;

  :deep(.el-form-item) {
    margin-bottom: var(--qt-space-3);
  }
}
</style>
