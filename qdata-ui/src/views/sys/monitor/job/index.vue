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
              <el-form-item :label="td('sys.monitor.job.taskName')" prop="jobName" :label-position="labelPosition">
                 <el-input
                   v-model="queryParams.jobName"
                   :placeholder="td('sys.monitor.job.taskNamePlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('sys.monitor.job.taskGroup')" prop="jobGroup">
                 <el-select
                   v-model="queryParams.jobGroup"
                   :placeholder="td('sys.monitor.job.taskGroupPlaceholder')"
                   clearable
                   class="el-form-input-width"
                 >
                    <el-option
                      v-for="dict in sys_job_group"
                      :key="dict.value"
                      :label="dict.label"
                      :value="dict.value"
                    />
                 </el-select>
              </el-form-item>
              <el-form-item :label="td('sys.monitor.job.taskStatus')" prop="status">
                 <el-select
                   v-model="queryParams.status"
                   :placeholder="td('sys.monitor.job.taskStatusPlaceholder')"
                   clearable
                   class="el-form-input-width"
                 >
                    <el-option
                      v-for="dict in sys_job_status"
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
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['monitor:job:add']"
          >{{ td('common.button.add') }}</el-button>
          <el-button
            type="primary"
            plain
            icon="Edit"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['monitor:job:edit']"
          >{{ td('common.button.update') }}</el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['monitor:job:remove']"
          >{{ td('common.button.delete') }}</el-button>
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['monitor:job:export']"
          >{{ td('common.button.export') }}</el-button>
          <el-button
            type="info"
            plain
            icon="Operation"
            @click="handleJobLog"
            v-hasPermi="['monitor:job:query']"
          >{{ td('sys.monitor.job.log') }}</el-button>
        </template>
        <qt-table
          :columns="tableColumns"
          ref="listTableRef"
          stripe
          height="60vh"
          :data="jobList"
          @selection-change="handleSelectionChange"
          :refresh="getList"
          :loading="loading"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          :total="total"
          @pagination="getList"
        >
          <template #column7="scope">
             <el-switch
               v-model="scope.row.status"
               active-value="0"
               inactive-value="1"
               @change="handleStatusChange(scope.row)"
             ></el-switch>
          </template>
          <template #actions="scope">
             <!-- <el-tooltip :content="td('common.button.update')" placement="top">
                <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['monitor:job:edit']"></el-button>
             </el-tooltip>
             <el-tooltip :content="td('common.button.delete')" placement="top">
                <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['monitor:job:remove']"></el-button>
             </el-tooltip>
             <el-tooltip :content="td('sys.monitor.job.executeOnce')" placement="top">
                <el-button link type="primary" icon="CaretRight" @click="handleRun(scope.row)" v-hasPermi="['monitor:job:changeStatus']"></el-button>
             </el-tooltip>
             <el-tooltip :content="td('sys.monitor.job.taskDetail')" placement="top">
                <el-button link type="primary" icon="View" @click="handleView(scope.row)" v-hasPermi="['monitor:job:query']"></el-button>
             </el-tooltip>
             <el-tooltip :content="td('sys.monitor.job.scheduleLog')" placement="top">
                <el-button link type="primary" icon="Operation" @click="handleJobLog(scope.row)" v-hasPermi="['monitor:job:query']"></el-button>
             </el-tooltip> -->
             <el-button
               link
               type="primary"
               icon="Edit"
               @click="handleUpdate(scope.row)"
               v-hasPermi="['monitor:job:edit']"
             >{{ td('common.button.update') }}</el-button>
             <el-button
               link
               type="danger"
               icon="Delete"
               @click="handleDelete(scope.row)"
               v-hasPermi="['monitor:job:remove']"
             >{{ td('common.button.delete') }}</el-button>
             <el-popover  placement="bottom" :width="150" trigger="click">
                <template #reference>
                   <el-button link type="primary"  icon="View">{{ td('common.button.more') }}</el-button>
                </template>
                <div style="width: 90px;" class="butgdlist">
                   <el-button
                     style="padding-left: 14px;"
                     link
                     type="primary"
                     icon="CaretRight"
                     @click="handleRun(scope.row)"
                     v-hasPermi="['monitor:job:changeStatus']"
                   >{{ td('sys.monitor.job.executeOnce') }}</el-button>
                   <el-button
                     link
                     type="primary"
                     icon="View"
                     @click="handleView(scope.row)"
                     v-hasPermi="['monitor:job:query']"
                   >{{ td('sys.monitor.job.taskDetail') }}</el-button>
                   <el-button
                     link
                     type="primary"
                     icon="Operation"
                     @click="handleJobLog(scope.row)"
                     v-hasPermi="['monitor:job:query']"
                   >{{ td('sys.monitor.job.scheduleLog') }}</el-button>
                </div>
             </el-popover>
          </template>

          <template #dictJobGroup="{ row }">
            <qt-dict-tag :options="sys_job_group" :value="row.jobGroup" />
          </template>
        </qt-table>
      </qt-wrap>

      <!-- Add or modify scheduled task dialog box -->
      <el-dialog
        :title="title"
        v-model="open"
        width="850px"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
      >
         <el-form
           ref="jobRef"
           :model="form"
           :rules="rules"
           label-width="100px"
           :label-position="labelPosition"
         >
            <el-row :gutter="20">
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.taskName')" prop="jobName">
                     <el-input v-model="form.jobName" :placeholder="td('sys.monitor.job.taskNamePlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.taskGroupLabel')" prop="jobGroup" :label-position="labelPosition">
                     <el-select v-model="form.jobGroup" :placeholder="td('sys.monitor.job.selectPlaceholder')">
                        <el-option
                          v-for="dict in sys_job_group"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        ></el-option>
                     </el-select>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item prop="invokeTarget" :label-position="labelPosition">
                     <template #label>
                        <span>
                           {{ td('sys.monitor.job.invokeMethod') }}
                           <el-tooltip placement="top">
                              <template #content>
                                 <div>
                                    {{ td('sys.monitor.job.beanExample') }}
                                    <br />{{ td('sys.monitor.job.classExample') }}
                                    <br />{{ td('sys.monitor.job.paramDesc') }}
                                 </div>
                              </template>
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                        </span>
                     </template>
                     <el-input v-model="form.invokeTarget" :placeholder="td('sys.monitor.job.invokeTargetPlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.cronExprLabel')" prop="cronExpression" :label-position="labelPosition">
                     <el-input v-model="form.cronExpression" :placeholder="td('sys.monitor.job.cronExprPlaceholder')">
                        <template #append>
                           <el-button type="primary" @click="handleShowCron">
                              {{ td('sys.monitor.job.generate') }}
                              <el-icon class="el-icon--right"><Clock /></el-icon>
                           </el-button>
                        </template>
                     </el-input>
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.jobId !== undefined">
                  <el-form-item :label="td('common.texts.status')" :label-position="labelPosition">
                     <el-radio-group v-model="form.status">
                        <el-radio
                           v-for="dict in sys_job_status"
                           :key="dict.value"
                           :value="dict.value"
                        >{{ dict.label }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.execStrategy')" prop="misfirePolicy" :label-position="labelPosition">
                     <el-radio-group v-model="form.misfirePolicy">
                        <el-radio-button value="1">{{ td('sys.monitor.job.immediateExec') }}</el-radio-button>
                        <el-radio-button value="2">{{ td('sys.monitor.job.executeOnce') }}</el-radio-button>
                        <el-radio-button value="3">{{ td('sys.monitor.job.giveUpExec') }}</el-radio-button>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.concurrent')" prop="concurrent" :label-position="labelPosition">
                     <el-radio-group v-model="form.concurrent">
                        <el-radio-button value="0">{{ td('sys.monitor.job.allow') }}</el-radio-button>
                        <el-radio-button value="1">{{ td('sys.monitor.job.forbid') }}</el-radio-button>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
            </el-row>
         </el-form>
         <template #footer>
            <div class="dialog-footer">
               <el-button @click="cancel">{{ td('common.button.cancel') }}</el-button>
               <el-button type="primary" :loading="submitLoading" @click="submitForm">{{ td('common.button.confirm') }}</el-button>
            </div>
         </template>
      </el-dialog>

     <el-dialog
       :title="td('sys.monitor.job.cronGenerator')"
       v-model="openCron"
       :append-to="$refs['app-container']"
       destroy-on-close
     >
       <qt-cron-editor
         ref="crontabRef"
         @hide="openCron=false"
         @fill="crontabFill"
         :expression="expression"
       ></qt-cron-editor>
     </el-dialog>

      <!-- Task log details -->
      <el-dialog
        :title="td('sys.monitor.job.taskDetail')"
        v-model="openView"
        width="800px"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
      >
         <el-form :model="form" label-width="120px" :label-position="labelPosition">
            <el-row :gutter="20">
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.taskNoLabel')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.jobId }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.taskNameLabel')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.jobName }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.taskGroupLabel2')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ jobGroupFormat(form) }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('common.display.createTime') + '：'" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.createTime }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.cronExprLabel2')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.cronExpression }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.nextExecTime')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ parseTime(form.nextValidTime) }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item :label="td('sys.monitor.job.invokeTargetMethod')" :label-position="labelPosition">
                     <div class="form-value-ifon">{{ form.invokeTarget }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.taskStatusLabel')" :label-position="labelPosition">
                     <div class="form-value-ifon" v-if="form.status == 0">{{ td('sys.monitor.job.normal') }}</div>
                     <div class="form-value-ifon" v-else-if="form.status == 1">{{ td('sys.monitor.job.paused') }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.concurrentLabel')" :label-position="labelPosition">
                     <div class="form-value-ifon" v-if="form.concurrent == 0">{{ td('sys.monitor.job.allow') }}</div>
                     <div class="form-value-ifon" v-else-if="form.concurrent == 1">{{ td('sys.monitor.job.forbid') }}</div>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.monitor.job.execStrategy') + '：'" :label-position="labelPosition">
                     <div class="form-value-ifon" v-if="form.misfirePolicy == 0">{{ td('sys.monitor.job.defaultStrategy') }}</div>
                     <div class="form-value-ifon" v-else-if="form.misfirePolicy == 1">{{ td('sys.monitor.job.immediateExec') }}</div>
                     <div class="form-value-ifon" v-else-if="form.misfirePolicy == 2">{{ td('sys.monitor.job.executeOnce') }}</div>
                     <div class="form-value-ifon" v-else-if="form.misfirePolicy == 3">{{ td('sys.monitor.job.giveUpExec') }}</div>
                  </el-form-item>
               </el-col>
            </el-row>
         </el-form>
         <template #footer>
            <div class="dialog-footer">
               <el-button @click="openView = false">{{ td('common.button.close') }}</el-button>
            </div>
         </template>
      </el-dialog>
   </div>
</template>

<script setup name="Job">
import useDefaultLang from "@/composables/useDefaultLang";
import { listJob, getJob, delJob, addJob, updateJob, runJob, changeJobStatus } from "@/api/system/monitor/job.js";
import QtCronEditor from '@/components/QtCronEditor/index.vue'

const listTableRef = ref(null);

const { td } = useDefaultLang();
const router = useRouter();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { sys_job_group, sys_job_status } = proxy.useDict("sys_job_group", "sys_job_status");

const jobList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const openView = ref(false);
const openCron = ref(false);
const expression = ref("");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    jobName: undefined,
    jobGroup: undefined,
    status: undefined
  },
  rules: {
    jobName: [{ required: true, message: td('sys.monitor.job.taskNameRequired'), trigger: "blur" }],
    invokeTarget: [{ required: true, message: td('sys.monitor.job.invokeTargetRequired'), trigger: "blur" }],
    cronExpression: [{ required: true, message: td('sys.monitor.job.cronExprRequired'), trigger: "change" }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** Query scheduled task list */
function getList() {
  loading.value = true;
  listJob(queryParams.value).then(response => {
    jobList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

/** Task team name dictionary translation */
function jobGroupFormat(row, column) {
  return proxy.selectDictLabel(sys_job_group.value, row.jobGroup);
}

/** Cancel button */
function cancel() {
  open.value = false;
  reset();
}

/** form reset */
function reset() {
  form.value = {
    jobId: undefined,
    jobName: undefined,
    jobGroup: undefined,
    invokeTarget: undefined,
    cronExpression: undefined,
    misfirePolicy: 1,
    concurrent: 1,
    status: "0"
  };
  proxy.resetForm("jobRef");
}

/** Search button action */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

// Multiple selection box selected data
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.jobId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

// More action triggers
function handleCommand(command, row) {
  switch (command) {
    case "handleRun":
      handleRun(row);
      break;
    case "handleView":
      handleView(row);
      break;
    case "handleJobLog":
      handleJobLog(row);
      break;
    default:
      break;
  }
}

// Task status modification
function handleStatusChange(row) {
  let text = row.status === "0" ? td('sys.monitor.job.enable') : td('sys.monitor.job.disable');
  proxy.$modal.confirm(td('sys.monitor.job.confirmStatusChange', '', { text: text, name: row.jobName })).then(function () {
    return changeJobStatus(row.jobId, row.status);
  }).then(() => {
    proxy.$modal.msgSuccess(text + td('common.message.success'));
  }).catch(function () {
    row.status = row.status === "0" ? "1" : "0";
  });
}

/* Execute once immediately */
function handleRun(row) {
  proxy.$modal.confirm(td('sys.monitor.job.confirmImmediateExec', '', { name: row.jobName })).then(function () {
    return runJob(row.jobId, row.jobGroup);
  }).then(() => {
    proxy.$modal.msgSuccess(td('sys.monitor.job.execSuccess'));})
  .catch(() => {});
}

/** Task details */
function handleView(row) {
  getJob(row.jobId).then(response => {
    form.value = response.data;
    openView.value = true;
  });
}

/** cron expression button action */
function handleShowCron() {
  expression.value = form.value.cronExpression;
  openCron.value = true;
}

/** Return value after confirmation */
function crontabFill(value) {
  form.value.cronExpression = value;
}

/** Task log list query */
function handleJobLog(row) {
  const jobId = row.jobId || 0;
  router.push('/monitor/job/log/' + jobId)
}

/** Add button operation */
function handleAdd() {
  reset();
  open.value = true;
  title.value = td('sys.monitor.job.addTitle');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const jobId = row.jobId || ids.value;
  getJob(jobId).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = td('sys.monitor.job.editTitle');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["jobRef"].validate(valid => {
    if (valid) {
      if (form.value.jobId != undefined) {
        updateJob(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
          submitLoading.value = false;
        });
      } else {
        addJob(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.addSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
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
  const jobIds = row.jobId || ids.value;
  proxy.$modal.confirm(td('sys.monitor.job.confirmDelete', '', { ids: jobIds })).then(function () {
    return delJob(jobIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
  }).catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download("monitor/job/export", {
    ...queryParams.value,
  }, `job_${new Date().getTime()}.xlsx`);
}

getList();

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    align: "center",
    minWidth: 55,
  },
  {
    label: unref(td)('sys.monitor.job.taskNo'),
    width: 100,
    align: "center",
    prop: "jobId",
    minWidth: 100,
  },
  {
    label: unref(td)('sys.monitor.job.taskName'),
    align: "center",
    prop: "jobName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.job.taskGroup'),
    align: "center",
    columnKey: "jobGroup",
    slot: "dictJobGroup",
  },
  {
    label: unref(td)('sys.monitor.job.invokeTarget'),
    align: "center",
    prop: "invokeTarget",
    showOverflowTooltip: true,
    width: "300px",
    minWidth: "300px",
  },
  {
    label: unref(td)('sys.monitor.job.cronExpression'),
    align: "center",
    prop: "cronExpression",
    showOverflowTooltip: true,
    width: "300px",
    minWidth: "300px",
  },
  {
    label: unref(td)('common.display.status'),
    align: "center",
    slot: "column7",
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
</script>
