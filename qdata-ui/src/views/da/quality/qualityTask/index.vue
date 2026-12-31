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

    <qt-guide-tip tip-id="da/dataQuality/dataQualityTasks.list" />

    <el-container style="90%">
      <qt-tree
        :deptOptions="deptOptions"
        :leftWidth="leftWidth"
        :placeholder="td('da.qualityTask.deptTreePlaceholder')"
        ref="DeptTreeRef"
        @node-click="handleNodeClick"
      />
      <el-main>
        <qt-wrap
          :table-ref="listTableRef"
          :columns="columns"
          v-model:show-search="showSearch"
        >
          <template #search>
            <qt-search-bar
              :params="queryParams"
              ref="queryRef"
              :config="{ form: { class: 'btn-style' } }"
              @query="handleQuery"
              @reset="resetQuery"
            >
              <template #fields>
                <el-form-item :label="td('da.qualityTask.taskName')" prop="taskName">
                  <el-input
                    class="el-form-input-width"
                    v-model="queryParams.taskName"
                    :placeholder="td('da.qualityTask.taskNamePlaceholder')"
                    clearable
                    @keyup.enter="handleQuery"
                  />
                </el-form-item>
                <el-form-item :label="td('da.qualityTask.taskStatus')" prop="status">
                  <el-select
                    v-model="queryParams.status"
                    :placeholder="td('da.qualityTask.taskStatusPlaceholder')"
                    clearable
                    class="el-form-input-width"
                  >
                    <el-option
                      v-for="dict in da_discovery_task_status"
                      :key="dict.value"
                      :label="dict.label"
                      :value="dict.value"
                    />
                  </el-select>
                </el-form-item>
              </template>
            </qt-search-bar>
          </template>
          <template #actions-data>
            <el-button
              type="primary"
              plain
              @click="routeTo('/dg/quality/qualityTask/add', { row: null, })"
              v-hasPermi="['da:qualityTask:add']"
              @mousedown="(e) => e.preventDefault()"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i>{{ td('common.button.add') }}
            </el-button>
          </template>
          <qt-table
            :columns="columns"
            ref="listTableRef"
            stripe
            :data="DppQualityTaskEvaluateList"
            :default-sort="defaultSort"
            @sort-change="handleSortChange"
            :refresh="getList"
            :loading="loading"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :total="total"
            @pagination="getList"
          >
            <template #status="scope">
              <el-switch
                v-model="scope.row.status"
                active-value="0"
                inactive-value="1"
                @change="handleStatusChange(scope.row)"
              >
              </el-switch>
            </template>
            <template #actions="scope">
            <!--  :disabled="scope.row.status == 1" -->
            <el-button
              link
              type="primary"
              icon="Edit"
              @click="routeTo('/dg/quality/qualityTask/edit', {
              ...scope.row,
            })"
              v-hasPermi="['da:qualityTask:edit']"
              :disabled="scope.row.status != 1"
            >
              {{ td('da.qualityTask.config') }}</el-button>
            <el-button
              link
              type="primary"
              icon="view"
              @click="
              routeTo('/dg/quality/qualityTask/detail', {
                ...scope.row,
                info: true,
              })
              "
              v-hasPermi="['da:qualityTask:info']"
            >{{ td('common.button.details') }}</el-button>

            <el-popover placement="bottom" :width="150" trigger="click">
              <template #reference>
                <el-button link type="primary" icon="ArrowDown">{{ td('common.button.more') }}</el-button>
              </template>
              <div style="width: 100px" class="butgdlist">
                <el-button
                  link
                  type="primary"
                  icon="VideoPlay"
                  style="padding-left: 14px"
                  :loading="executeOnceLoading"
                  @click="handleExecuteOnce(scope.row)"
                  v-hasPermi="['da:qualityTask:once']"
                  :disabled="scope.row.status == 1"
                >{{ td('da.qualityTask.executeOnce') }}</el-button>
                <el-button
                  link
                  type="primary"
                  icon="Stopwatch"
                  @click="handleDataView(scope.row)"
                  v-hasPermi="['da:qualityTask:edit']"
                >{{ td('da.qualityTask.executionLog') }}</el-button>
                <el-button
                  link
                  icon="Operation"
                  @click="handleJobLog(scope.row)"
                  type="primary"
                  :disabled="scope.row.status != 1"
                  v-hasPermi="['da:qualityTask:schedule']"
                >{{ td('da.qualityTask.schedulePeriodLabel') }}</el-button>
                <el-button
                    link
                    type="danger"
                    icon="Delete"
                    :disabled="scope.row.status != 1"
                    @click="handleDelete(scope.row)"
                    v-hasPermi="['da:qualityTask:remove']"
                >{{ td('da.qualityTask.deleteTask') }}</el-button>
              </div>
            </el-popover></template>
            <template #empty>
              <div class="empty-bg">
                <span class="empty-bg-image" aria-hidden="true"></span>
                <p>{{td('common.noData')}}</p>
              </div>
            </template>

            <template #dictStrategy="{ row }">
              <qt-dict-tag :options="dpp_etl_task_execution_type" :value="row.strategy" />
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <DataViewDialog
      :visible="DataView"
      :taskType="3"
      @update:visible="DataView = $event"
      :data="form"
      :title="td('da.qualityTask.executionLog')"
    />
    <el-dialog
      :title="td('da.qualityTask.cronTitle')"
      v-model="openCron"
      :append-to="$refs['app-container']"
      destroy-on-close
      :appendTo="'#app'"
    >
      <ScheduleConfig dialog :editor="QtCronEditor"
        ref="crontabRef"
        @hide="openCron = false"
        @fill="crontabFill"
        :expression="expression"
      >
      </ScheduleConfig>
      <!--      <crontab-->
      <!--        ref="crontabRef"-->
      <!--        @hide="openCron = false"-->
      <!--        @fill="crontabFill"-->
      <!--        :expression="expression"-->
      <!--        :Crontab="false"-->
      <!--      >-->
      <!--      </crontab>-->
    </el-dialog>

  </div>
</template>

<script setup name="QualityTask">
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import { treeData } from "./data.js";
import {
  createEtlTaskFront
} from "@/api/dpp/task/index.js";
import { cronToZh } from "@/utils/cronUtils";
import QtCronEditor from "@/components/QtCronEditor/index.vue";
import DataViewDialog from "./components/instance.vue";

import { useRoute, useRouter } from "vue-router";

import useUserStore from "@/store/system/user";
import QtTree from "@/components/QtTree";
import { deptUserTree } from "@/api/system/system/user.js";

import { ref } from "vue";

import { listAttQualityCat } from "@/api/att/cat/qualityCat/qualityCat.js";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const userStore = useUserStore();
const { td } = useDefaultLang();
const defaultSort = ref({ columnKey: 'create_time', order: 'desc' });
import {
  listDppQualityTask,
  delDppQualityTask,
  updateDppQualityTaskStatus,
  startDppQualityTask,
  updateDaDiscoveryTaskCronExpression
} from "@/api/da/quality/qualityTask";;

const { proxy } = getCurrentInstance();
const executeOnceLoading = ref(false);
const { da_discovery_task_status, datasource_type, dpp_etl_task_process_type } = proxy.useDict("da_discovery_task_status", "datasource_type", "dpp_etl_task_process_type");
const typaOptions = treeData.map((item) => {
  return {
    ...item,
    label: item.label,
    value: item.label
  }
})

/** Sort trigger event */
function handleSortChange({ column, prop, order }) {
  queryParams.value.orderByColumn = column?.columnKey || prop;
  queryParams.value.isAsc = column.order;
  getList();
}

const getExecutionType = (executionType) => {
  console.log(executionType);

  return typaOptions.find((item) => item.value == executionType)?.label
}
const getStatus = (status) => {
  if (status == '-1') {
    return '-1'
  } else {
    return '0'
  }
}
// Task configuration
const taskConfigDialogVisible = ref(false);
let userList = ref([]);
let taskForm = ref({});
const handleAdd = () => {
  taskConfigDialogVisible.value = true;
}
// Save and close
const handleSave = (form) => {
  const parms = {
    ...form,

    projectCode: userStore.projectCode,
    type: "3",// Data dev add identifier
  }
  createEtlTaskFront(parms).then((res) => {
    if (res.code == 200) {
      proxy.$modal.msgSuccess(td('common.message.msgOpSuccess'));
      getList();
    }
  })
}
const deptOptions = ref([]);
const leftWidth = ref(300); // Initial left width
/** Dropdown tree structure */
function getDeptTree() {
  listAttQualityCat({ validFlag: true }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: td('da.qualityTask.catRootName'),
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
  deptUserTree().then((res) => {
    userList.value = res.data;
  });
}
function handleNodeClick(data) {
  queryParams.value.catCode = data.code;
  queryParams.value.pageNum = 1;
  handleQuery();
}
const route = useRoute();
let openCron = ref(false);
const DppQualityTaskEvaluateList = ref([]);
let row = ref();
let expression = ref("");
/** Run instance button operation */
function handleJobLog(data) {
  row.value = "";
  row.value = data || "";
  openCron.value = true;
  expression.value = data.cycle || "";
}
/** Toggle enable status value */
function handleStatusChange(row, e) {
  const text = row?.status == "1" ? td('da.qualityTask.offline') : td('da.qualityTask.online');
  proxy.$modal
    .confirm(td('da.qualityTask.confirmStatusChange', '', { text, name: row.taskName }))
    .then(function () {
      loading.value = true;
      updateDppQualityTaskStatus({
        id: row.id,
        status: Number(row.status)
      })
        .then((response) => {
          proxy.$modal.msgSuccess(td('common.message.msgOpSuccess'));
        })
        .catch((error) => {
          row.status = row.status === "1" ? "0" : "1";
        })
        .finally(() => {
          loading.value = false;
        });
    })
    .catch((error) => {
      row.status = row.status === "1" ? "0" : "1";
    });
}
/** Return value after confirmation */
function crontabFill(value) {
  row.value.crontab = value;
  updateDaDiscoveryTaskCronExpression({
    cycle: row.value.cycle,
    status: '1',
    id: Number(row.value.id),
  }).then((response) => {
    proxy.$modal.msgSuccess(td('common.message.msgOpSuccess'));
    getList();
  });
}
const handleExecuteOnce = async (row) => {
  if (executeOnceLoading.value) return;
  if (!row?.id) {
    proxy.$modal.msgWarning(td('da.qualityTask.invalidTaskId'));
    return;
  }
  executeOnceLoading.value = true;
  try {
    const res = await startDppQualityTask(row.id);

    if (Number(res?.code) === 200) {
      proxy.$modal.msgSuccess(td('da.qualityTask.executeSuccess'));
    } else {
      proxy.$modal.msgWarning(res?.msg || td('da.qualityTask.executeFailed'));
    }
  } finally {
    executeOnceLoading.value = false;
  }
};
let DataView = ref(false);
/** Run instance API */
function handleDataView(row) {
  form.value = row;
  DataView.value = true;
}
// Column visibility information
const columns = computed(() => reactive([
  {
    label: unref(td)('da.qualityTask.columnVisibility.id'),
    align: "center",
    prop: "id",
    width: 80,
    minWidth: 80,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.taskName'),
    align: "left",
    prop: "taskName",
    showOverflowTooltip: { effect: 'light' },
    width: 200,
    formatter: formatTableCell,
    minWidth: 200,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.belongCat'),
    align: "center",
    prop: "catName",
    showOverflowTooltip: { effect: 'light' },
    width: 150,
    formatter: formatTableCell,
    minWidth: 150,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.description'),
    width: 200,
    align: "left",
    prop: "description",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 200,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.inspectionTargetCount'),
    align: "center",
    prop: "taskObjNum",
    width: 80,
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 80,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.inspectionRuleCount'),
    align: "center",
    prop: "taskEvaluateNum",
    width: 160,
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 160,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.executionStrategy'),
    align: "center",
    columnKey: "strategy",
    slot: "dictStrategy",
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.schedulePeriod'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    width: 240,
    columnKey: "cycle",
    formatter: (row) => (unref(cronToZh)(row.cycle) || "-"),
    minWidth: 240,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.lastExecutionTime'),
    align: "center",
    prop: "lastExecuteTime",
    width: 160,
    showOverflowTooltip: { effect: 'light' },
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 160,
  },
  {
    width: 120,
    label: unref(td)('da.qualityTask.columnVisibility.createdBy'),
    align: "center",
    prop: "createBy",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 120,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.createdTime'),
    align: "center",
    prop: "createTime",
    width: 150,
    sortable: "custom",
    columnKey: "create_time",
    sortOrders: ['descending', 'ascending'],
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 150,
  },
  {
    align: "center",
    width: 150,
    columnKey: "status",
    slot: "status",
    label: unref(td)('da.qualityTask.columnVisibility.status'),
    tip: { content: unref(td)('da.qualityTask.statusTooltip'), effect: "light", placement: "top" },
    minWidth: 150,
  },
  {
    label: unref(td)('da.qualityTask.columnVisibility.remark'),
    width: 200,
    align: "left",
    prop: "remark",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 200,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 240,
    slot: "actions",
    minWidth: 240,
  }
]));

const open = ref(false);
const loading = ref(false);
const showSearch = ref(true);
const ids = ref([]);
const total = ref(0);
const router = useRouter();
const data = reactive({
  form: {

  },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    type: null,
    taskName: null,
    status: null,
  },
  rules: {},
});

const { queryParams, form, rules } = toRefs(data);

function getList() {
  loading.value = true;
  queryParams.value.projectCode = userStore.projectCode;
  queryParams.value.projectId = userStore.projectId;
  listDppQualityTask(queryParams.value).then((response) => {
    DppQualityTaskEvaluateList.value = response.data?.rows || [];
    total.value = response.data.total;
    loading.value = false;
  });

  // getDppQualityTask(23).then(r => {
  //   console.log(r, "999999999")
  // })
}

/** Search button operation */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
const DeptTreeRef = ref(null);
/** Reset button operation */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  queryParams.value.catCode = "";
  queryParams.value.pageNum = 1;
  proxy.resetForm("queryRef");
  handleQuery();
}
/** Delete button operation */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm(td('da.qualityTask.confirmDelete', { id: _ids }))
    .then(function () {
      return delDppQualityTask(_ids);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
    })
    .catch(() => { });
}

function routeTo(link, row) {
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row?.id,
          info: row?.info,
        },
      });
    }
  }
}

// onActivated(() => {
// });
onActivated(() => {
  getList();
});
getList();
getDeptTree();

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

// Keep dictionary refs in the page while using configured table columns.
const { dpp_etl_task_execution_type } = getCurrentInstance().proxy.useDict("dpp_etl_task_execution_type");
</script>

<style scoped lang="scss">

  :deep(.selectlist .el-tag.el-tag--info) {
    background: #f3f8ff !important;
    border: 0px solid #6ba7ff !important;
    color: var(--qt-primary) !important;
  }

.app-container {
  margin: 13px 15px;
}

.el-main {
  padding: 2px 0px;
}
</style>
