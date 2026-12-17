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
      <qt-wrap
        :columns="tableColumns"
        :table-ref="listTableRef"
        v-model:show-search="showSearch"
        :config="{ actions: { table: { columns: false } } }"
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
              <el-form-item :label="td('sys.monitor.jobLog.taskName')" prop="jobName">
                 <el-input
                   v-model="queryParams.jobName"
                   :placeholder="td('sys.monitor.jobLog.taskNamePlaceholder')"
                   clearable
                   style="width: 240px"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('sys.monitor.jobLog.taskGroup')" prop="jobGroup">
                 <el-select
                   v-model="queryParams.jobGroup"
                   :placeholder="td('sys.monitor.jobLog.taskGroupPlaceholder')"
                   clearable
                   style="width: 240px"
                 >
                    <el-option
                      v-for="dict in sys_job_group"
                      :key="dict.value"
                      :label="dict.label"
                      :value="dict.value"
                    />
                 </el-select>
              </el-form-item>
              <el-form-item :label="td('sys.monitor.jobLog.execStatus')" prop="status">
                 <el-select
                   v-model="queryParams.status"
                   :placeholder="td('sys.monitor.jobLog.execStatusPlaceholder')"
                   clearable
                   style="width: 240px"
                 >
                    <el-option
                      v-for="dict in sys_common_status"
                      :key="dict.value"
                      :label="dict.label"
                      :value="dict.value"
                    />
                 </el-select>
              </el-form-item>
              <el-form-item :label="td('sys.monitor.jobLog.execTime')" style="width: 308px">
                 <el-date-picker
                   v-model="dateRange"
                   value-format="YYYY-MM-DD"
                   type="daterange"
                   range-separator="-"
                   :start-placeholder="td('common.form.startDatePlaceholder')"
                   :end-placeholder="td('common.form.endDatePlaceholder')"
                 ></el-date-picker>
              </el-form-item>
            </template>
          </qt-search-bar>
        </template>
        <template #actions-data>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['monitor:job:remove']"
          >{{ td('common.button.delete') }}</el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            @click="handleClean"
            v-hasPermi="['monitor:job:remove']"
          >{{ td('sys.monitor.jobLog.clearAll') }}</el-button>
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['monitor:job:export']"
          >{{ td('common.button.export') }}</el-button>
          <el-button
            type="warning"
            plain
            icon="Close"
            @click="handleClose"
          >{{ td('common.button.close') }}</el-button>
        </template>
        <qt-table
          :columns="tableColumns"
          ref="listTableRef"
          stripe
          height="60vh"
          :data="jobLogList"
          @selection-change="handleSelectionChange"
          :refresh="getList"
          :loading="loading"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          :total="total"
          @pagination="getList"
        >
          <template #actions="scope">
             <el-button
               link
               type="primary"
               icon="View"
               @click="handleView(scope.row)"
               v-hasPermi="['monitor:job:query']"
             >{{ td('sys.monitor.jobLog.detail') }}</el-button>
          </template>

          <template #dictJobGroup="{ row }">
            <qt-dict-tag :options="sys_job_group" :value="row.jobGroup" />
          </template>
          <template #dictStatus="{ row }">
            <qt-dict-tag :options="sys_common_status" :value="row.status" />
          </template>
        </qt-table>
      </qt-wrap>

      <!-- Scheduling log details -->
      <el-dialog
        :title="td('sys.monitor.jobLog.scheduleLogDetail')"
        v-model="open"
        width="800px"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
      >
         <el-form :model="form" label-width="80px" :label-position="labelPosition">
            <el-row :gutter="20">
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.jobLog.logIndex')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.jobLogId }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.jobLog.taskName')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.jobName }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.jobLog.taskGroupLabel')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.jobGroup }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.jobLog.execTime')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.createTime }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item :label="td('sys.monitor.jobLog.invokeMethod')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.invokeTarget }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item :label="td('sys.monitor.jobLog.logInfo')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.jobMessage }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item :label="td('sys.monitor.jobLog.execStatus')" :label-position="labelPosition">
                     <div class="form-value-ifon" v-if="form.status == 0">{{ td('sys.monitor.jobLog.normal') }}</div>
                     <div class="form-value-ifon" v-else-if="form.status == 1">{{ td('sys.monitor.jobLog.failed') }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item :label="td('sys.monitor.jobLog.exceptionInfo')" v-if="form.status == 1" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.exceptionInfo }}</div>
                  </el-form-item>
               </el-col>
            </el-row>
         </el-form>
         <template #footer>
            <div class="dialog-footer">
               <el-button @click="open = false">{{ td('common.button.close') }}</el-button>
            </div>
         </template>
      </el-dialog>
   </div>
</template>

<script setup name="JobLog">
import { getJob } from "@/api/system/monitor/job.js";
import { listJobLog, delJobLog, cleanJobLog } from "@/api/system/monitor/jobLog.js";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { sys_common_status, sys_job_group } = proxy.useDict("sys_common_status", "sys_job_group");

const jobLogList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const multiple = ref(true);
const total = ref(0);
const dateRange = ref([]);
const route = useRoute();

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dictName: undefined,
    dictType: undefined,
    status: undefined
  }
});

const { queryParams, form, rules } = toRefs(data);

/** Query scheduling log list */
function getList() {
  loading.value = true;
  listJobLog(proxy.addDateRange(queryParams.value, dateRange.value)).then(response => {
    jobLogList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// back button
function handleClose() {
  const obj = { path: "/monitor/job" };
  proxy.$tab.closeOpenPage(obj);
}

/** Search button action */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** reset button action */
function resetQuery() {
  dateRange.value = [];
  proxy.resetForm("queryRef");
  handleQuery();
}

// Multiple selection box selected data
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.jobLogId);
  multiple.value = !selection.length;
}

/** Detailed button operations */
function handleView(row) {
  open.value = true;
  form.value = row;
}

/** Delete button action */
function handleDelete(row) {
  proxy.$modal.confirm(td('sys.monitor.jobLog.confirmDelete', '', { ids: ids.value })).then(function () {
    return delJobLog(ids.value);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
  }).catch(() => {});
}

/** Clear button action */
function handleClean() {
  proxy.$modal.confirm(td('sys.monitor.jobLog.confirmClearAll')).then(function () {
    return cleanJobLog();
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('sys.monitor.jobLog.clearSuccess'));
  }).catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download("monitor/jobLog/export", {
    ...queryParams.value,
  }, `job_log_${new Date().getTime()}.xlsx`);
}

(() => {
  const jobId = route.params && route.params.jobId;
  if (jobId !== undefined && jobId != 0) {
    getJob(jobId).then(response => {
      queryParams.value.jobName = response.data.jobName;
      queryParams.value.jobGroup = response.data.jobGroup;
      getList();
    });
  } else {
    getList();
  }
})();

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    align: "center",
    minWidth: 55,
  },
  {
    label: unref(td)('sys.monitor.jobLog.logNo'),
    width: 80,
    align: "center",
    prop: "jobLogId",
    minWidth: 80,
  },
  {
    label: unref(td)('sys.monitor.jobLog.taskName'),
    align: "center",
    prop: "jobName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.jobLog.taskGroup'),
    align: "center",
    columnKey: "jobGroup",
    showOverflowTooltip: true,
    slot: "dictJobGroup",
  },
  {
    label: unref(td)('sys.monitor.jobLog.invokeTarget'),
    align: "center",
    prop: "invokeTarget",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.jobLog.logInfo'),
    align: "center",
    prop: "jobMessage",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.jobLog.execStatus'),
    align: "center",
    columnKey: "status",
    slot: "dictStatus",
  },
  {
    label: unref(td)('sys.monitor.jobLog.execTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    date: "{y}-{m}-{d} {h}:{i}:{s}",
    minWidth: 180,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    slot: "actions",
  }
]));
</script>

<style scoped lang="scss">
.form-value-ifon{
   width:100%;
   border:1px solid #c0c4cc;
   padding: 0px 10px;
   min-height: 34px;
}

</style>
