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
              <el-form-item :label="td('sys.system.config.paramName')" prop="configName" :label-position="labelPosition">
                 <el-input
                   v-model="queryParams.configName"
                   :placeholder="td('sys.system.config.paramNamePlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('sys.system.config.paramKey')" prop="configKey" :label-position="labelPosition">
                 <el-input
                   v-model="queryParams.configKey"
                   :placeholder="td('sys.system.config.paramKeyPlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('sys.system.config.systemBuiltIn')" prop="configType" :label-position="labelPosition">
                 <el-select
                   class="el-form-input-width"
                   v-model="queryParams.configType"
                   :placeholder="td('sys.system.config.systemBuiltIn')"
                   clearable
                 >
                    <el-option
                      v-for="dict in sys_yes_no"
                      :key="dict.value"
                      :label="dict.label"
                      :value="dict.value"
                    />
                 </el-select>
              </el-form-item>
              <el-form-item :label="td('common.texts.createdTime')">
                 <el-date-picker
                   class="el-form-input-width"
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
            type="primary"
            plain
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['system:config:add']"
          >{{ td('common.button.add') }}</el-button>
          <el-button
            type="primary"
            plain
            icon="Edit"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['system:config:edit']"
          >{{ td('common.button.update') }}</el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['system:config:remove']"
          >{{ td('common.button.delete') }}</el-button>
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['system:config:export']"
          >{{ td('common.button.export') }}</el-button>
          <el-button
            type="danger"
            plain
            icon="Refresh"
            @click="handleRefreshCache"
            v-hasPermi="['system:config:remove']"
          >{{ td('sys.system.config.refreshCache') }}</el-button>
        </template>
        <qt-table
          :columns="tableColumns"
          ref="listTableRef"
          stripe
          height="60vh"
          :data="configList"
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
               icon="Edit"
               @click="handleUpdate(scope.row)"
               v-hasPermi="['system:config:edit']"
             >{{ td('common.button.update') }}</el-button>
             <el-button
               link
               type="danger"
               icon="Delete"
               @click="handleDelete(scope.row)"
               v-hasPermi="['system:config:remove']"
             >{{ td('common.button.delete') }}</el-button>
          </template>

          <template #dictConfigType="{ row }">
            <qt-dict-tag :options="sys_yes_no" :value="row.configType" />
          </template>
        </qt-table>
      </qt-wrap>

      <!-- Add or modify parameter configuration dialog box -->
      <el-dialog
        :title="title"
        v-model="open"
        width="800px"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
      >
         <el-form
           ref="configRef"
           :model="form"
           :rules="rules"
           label-width="80px"
           :label-position="labelPosition"
         >
            <el-row :gutter="20">
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.config.paramName')" prop="configName">
                     <el-input v-model="form.configName" :placeholder="td('sys.system.config.paramNamePlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.config.paramKey')" prop="configKey">
                     <el-input v-model="form.configKey" :placeholder="td('sys.system.config.paramKeyPlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.config.paramValue')" prop="configValue" :label-position="labelPosition">
                     <el-input v-model="form.configValue" :placeholder="td('sys.system.config.paramValuePlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.config.systemBuiltIn')" prop="configType">
                     <el-radio-group v-model="form.configType">
                        <el-radio
                           v-for="dict in sys_yes_no"
                           :key="dict.value"
                           :value="dict.value"
                        >{{ dict.label }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
                     <el-input v-model="form.remark" type="textarea" :placeholder="td('sys.config.inputContent')" />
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
   </div>
</template>

<script setup name="Config">
import { listConfig, getConfig, delConfig, addConfig, updateConfig, refreshCache } from "@/api/system/system/config.js";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { sys_yes_no } = proxy.useDict("sys_yes_no");

const configList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const dateRange = ref([]);

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    configName: undefined,
    configKey: undefined,
    configType: undefined
  },
  rules: {
    configName: [{ required: true, message: td('sys.system.config.paramNameRequired'), trigger: "blur" }],
    configKey: [{ required: true, message: td('sys.system.config.paramKeyRequired'), trigger: "blur" }],
    configValue: [{ required: true, message: td('sys.system.config.paramValueRequired'), trigger: "blur" }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** Query parameter list */
function getList() {
  loading.value = true;
  listConfig(proxy.addDateRange(queryParams.value, dateRange.value)).then(response => {
    configList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

/** Cancel button */
function cancel() {
  open.value = false;
  reset();
}

/** form reset */
function reset() {
  form.value = {
    configId: undefined,
    configName: undefined,
    configKey: undefined,
    configValue: undefined,
    configType: "Y",
    remark: undefined
  };
  proxy.resetForm("configRef");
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

/** Multiple selection box selected data */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.configId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Add button operation */
function handleAdd() {
  reset();
  open.value = true;
  title.value = td('sys.system.config.addTitle');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const configId = row.configId || ids.value;
  getConfig(configId).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = td('sys.system.config.editTitle');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["configRef"].validate(valid => {
    if (valid) {
      if (form.value.configId != undefined) {
        updateConfig(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
          submitLoading.value = false;
        });
      } else {
        addConfig(form.value).then(response => {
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
  const configIds = row.configId || ids.value;
  proxy.$modal.confirm(td('sys.system.config.confirmDelete', '', { id: configIds })).then(function () {
    return delConfig(configIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
  }).catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download("system/config/export", {
    ...queryParams.value
  }, `config_${new Date().getTime()}.xlsx`);
}

/** Refresh cache button action */
function handleRefreshCache() {
  refreshCache().then(() => {
    proxy.$modal.msgSuccess(td('sys.system.config.refreshCacheSuccess'));
  });
}

getList();

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    align: "center",
    minWidth: 55,
  },
  {
    label: unref(td)('sys.system.config.paramPrimaryKey'),
    align: "center",
    prop: "configId",
  },
  {
    label: unref(td)('sys.system.config.paramName'),
    align: "center",
    prop: "configName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.system.config.paramKey'),
    align: "center",
    prop: "configKey",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.system.config.paramValue'),
    align: "center",
    prop: "configValue",
    showOverflowTooltip: true,
    formatter: formatTableCell,
  },
  {
    label: unref(td)('sys.system.config.systemBuiltIn'),
    align: "center",
    columnKey: "configType",
    slot: "dictConfigType",
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "center",
    prop: "remark",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('common.texts.createdTime'),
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
    fixed: "right",
    width: 240,
    slot: "actions",
    minWidth: 240,
  }
]));
</script>
