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
              <el-form-item :label="td('sys.system.dictType.dictName')" prop="dictName" :label-position="labelPosition">
                 <el-input
                   v-model="queryParams.dictName"
                   :placeholder="td('sys.system.dictType.dictNamePlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('sys.system.dictType.dictType')" prop="dictType" :label-position="labelPosition">
                 <el-input
                   v-model="queryParams.dictType"
                   :placeholder="td('sys.system.dictType.dictTypePlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('common.texts.status')" prop="status" :label-position="labelPosition">
                 <el-select
                   v-model="queryParams.status"
                   :placeholder="td('sys.system.dictType.dictStatus')"
                   clearable
                   class="el-form-input-width"
                 >
                    <el-option
                      v-for="dict in sys_normal_disable"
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
            v-hasPermi="['system:dict:add']"
          >{{ td('common.button.add') }}</el-button>
          <el-button
            type="primary"
            plain
            icon="Edit"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['system:dict:edit']"
          >{{ td('common.button.update') }}</el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['system:dict:remove']"
          >{{ td('common.button.delete') }}</el-button>
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['system:dict:export']"
          >{{ td('common.button.export') }}</el-button>
          <el-button
            type="primary"
            plain
            icon="Download"
            :disabled="multiple"
            @click="handleEnum"
          >{{ td('common.button.download') }}</el-button>
          <el-button
            type="danger"
            plain
            icon="Refresh"
            @click="handleRefreshCache"
            v-hasPermi="['system:dict:remove']"
          >{{ td('sys.system.dictType.refreshCache') }}</el-button>
        </template>
        <qt-table
          :columns="tableColumns"
          ref="listTableRef"
          stripe
          height="60vh"
          :data="typeList"
          @selection-change="handleSelectionChange"
          :refresh="getList"
          :loading="loading"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          :total="total"
          @pagination="getList"
        >
          <template #column4="scope">
             <router-link
               v-if="$router.hasRoute('Data')"
               :to="{ name: 'Data', params: { dictId: scope.row.dictId } }"
               class="link-type"
             >
                <span>{{ scope.row.dictType }}</span>
             </router-link>
             <span v-else>{{ scope.row.dictType }}</span>
          </template>
          <template #actions="scope">
             <el-button
               link
               type="primary"
               icon="Edit"
               @click="handleUpdate(scope.row)"
               v-hasPermi="['system:dict:edit']"
             >{{ td('common.button.update') }}</el-button>
             <el-button
               link
               type="danger"
               icon="Delete"
               @click="handleDelete(scope.row)"
               v-hasPermi="['system:dict:remove']"
             >{{ td('common.button.delete') }}</el-button>
             <el-button
               link
               type="primary"
               icon="Download"
               @click="handleEnum(scope.row)"
             >{{ td('common.button.download') }}</el-button>
          </template>

          <template #dictStatus="{ row }">
            <qt-dict-tag :options="sys_normal_disable" :value="row.status" />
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
           ref="dictRef"
           :model="form"
           :rules="rules"
           label-width="80px"
           :label-position="labelPosition"
         >
            <el-row :gutter="20">
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.dictType.dictName')" prop="dictName">
                     <el-input v-model="form.dictName" :placeholder="td('sys.system.dictType.dictNamePlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.dictType.dictType')" prop="dictType">
                     <el-input v-model="form.dictType" :placeholder="td('sys.system.dictType.dictTypePlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('common.texts.status')" prop="status">
                     <el-radio-group v-model="form.status">
                        <el-radio
                           v-for="dict in sys_normal_disable"
                           :key="dict.value"
                           :value="dict.value"
                        >{{ dict.label }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
                     <el-input v-model="form.remark" type="textarea" :placeholder="td('sys.dictType.inputContent')"></el-input>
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

<script setup name="Dict">
import useDictStore from '@/store/system/dict.js'
import { listType, getType, delType, addType, updateType, refreshCache } from "@/api/system/system/dict/type.js";
import {genCode} from "@/api/system/tool/gen.js";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");

const typeList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const dateRange = ref([]);
const dictTypes = ref([]);

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dictName: undefined,
    dictType: undefined,
    status: undefined
  },
  rules: {
    dictName: [{ required: true, message: td('sys.system.dictType.dictNameRequired'), trigger: "blur" }],
    dictType: [{ required: true, message: td('sys.system.dictType.dictTypeRequired'), trigger: "blur" }]
  },
});

const { queryParams, form, rules } = toRefs(data);

/** Query dictionary type list */
function getList() {
  loading.value = true;
  listType(proxy.addDateRange(queryParams.value, dateRange.value)).then(response => {
    typeList.value = response.rows;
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
    dictId: undefined,
    dictName: undefined,
    dictType: undefined,
    status: "0",
    remark: undefined
  };
  proxy.resetForm("dictRef");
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

/** Add button operation */
function handleAdd() {
  reset();
  open.value = true;
  title.value = td('sys.system.dictType.addTitle');
}

/** Multiple selection box selected data */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.dictId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
  dictTypes.value = selection.map(item => item.dictType);

}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const dictId = row.dictId || ids.value;
  getType(dictId).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = td('sys.system.dictType.editTitle');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["dictRef"].validate(valid => {
    if (valid) {
      if (form.value.dictId != undefined) {
        updateType(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
          submitLoading.value = false;
        });
      } else {
        addType(form.value).then(response => {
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
  const dictIds = row.dictId || ids.value;
  proxy.$modal.confirm(td('sys.system.dictType.confirmDelete', '', { id: dictIds })).then(function() {
    return delType(dictIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
  }).catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download("system/dict/type/export", {
    ...queryParams.value
  }, `dict_${new Date().getTime()}.xlsx`);
}

/** Refresh cache button action */
function handleRefreshCache() {
  refreshCache().then(() => {
    proxy.$modal.msgSuccess(td('sys.system.dictType.refreshSuccess'));
    useDictStore().cleanDict();
  });
}

/** Generate enumeration class operation */
function handleEnum(row) {
  const dtNames = row.dictType || dictTypes.value;
  if (dtNames == "") {
    proxy.$modal.msgError(td('sys.system.dictType.selectDictToGenerate'));
    return;
  }

    proxy.$download.zip("/system/dict/type/batchDictData?dictTypes=" + dtNames, "anivia.zip");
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
    label: unref(td)('sys.system.dictType.dictNo'),
    align: "center",
    prop: "dictId",
  },
  {
    label: unref(td)('sys.system.dictType.dictName'),
    align: "center",
    prop: "dictName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.system.dictType.dictType'),
    align: "center",
    showOverflowTooltip: true,
    slot: "column4",
  },
  {
    label: unref(td)('common.texts.status'),
    align: "center",
    columnKey: "status",
    slot: "dictStatus",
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
