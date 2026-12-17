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
              <el-form-item :label="td('sys.system.dictData.dictName')" prop="dictType">
                 <el-select v-model="queryParams.dictType" class="el-form-input-width">
                    <el-option
                      v-for="item in typeOptions"
                      :key="item.dictId"
                      :label="item.dictName"
                      :value="item.dictType"
                    />
                 </el-select>
              </el-form-item>
              <el-form-item :label="td('sys.system.dictData.dictLabel')" prop="dictLabel">
                 <el-input
                   v-model="queryParams.dictLabel"
                   :placeholder="td('sys.system.dictData.dictLabelPlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('common.texts.status')" prop="status" :label-position="labelPosition">
                 <el-select
                   v-model="queryParams.status"
                   :placeholder="td('sys.dictData.dataStatus')"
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
            type="warning"
            plain
            icon="Close"
            @click="handleClose"
          >{{ td('common.button.close') }}</el-button>
          <!-- <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange"> -->
        </template>
        <qt-table
          :columns="tableColumns"
          ref="listTableRef"
          stripe
          height="60vh"
          :data="dataList"
          @selection-change="handleSelectionChange"
          :refresh="getList"
          :loading="loading"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          :total="total"
          @pagination="getList"
        >
          <template #dictLabel="scope">
             <span v-if="(scope.row.listClass == '' || scope.row.listClass == 'default') && (scope.row.cssClass == '' || scope.row.cssClass == null)">{{ scope.row.dictLabel }}</span>
             <el-tag v-else :type="scope.row.listClass == 'primary' ? '' : scope.row.listClass" :class="scope.row.cssClass">{{ scope.row.dictLabel }}</el-tag>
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
           ref="dataRef"
           :model="form"
           :rules="rules"
           label-width="80px"
           :label-position="labelPosition"
         >
            <el-row :gutter="20">
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.dictData.dictType')" :label-position="labelPosition">
                     <el-input v-model="form.dictType" :disabled="true" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.dictData.dataLabel')" prop="dictLabel" :label-position="labelPosition">
                     <el-input v-model="form.dictLabel" :placeholder="td('sys.system.dictData.dataLabelPlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.dictData.dataValue')" prop="dictValue" :label-position="labelPosition">
                     <el-input v-model="form.dictValue" :placeholder="td('sys.system.dictData.dataValuePlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.dictData.styleAttr')" prop="cssClass" :label-position="labelPosition">
                     <el-input v-model="form.cssClass" :placeholder="td('sys.system.dictData.styleAttrPlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.dictData.showSort')" prop="dictSort" :label-position="labelPosition">
                     <el-input-number
                       style="width:100%"
                       v-model="form.dictSort"
                       controls-position="right"
                       :min="0"
                     />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.dictData.echoStyle')" prop="listClass" :label-position="labelPosition">
                     <el-select v-model="form.listClass">
                        <el-option
                          v-for="item in listClassOptions"
                          :key="item.value"
                          :label="item.label + '(' + item.value + ')'"
                          :value="item.value"
                        ></el-option>
                     </el-select>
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
                     <el-input v-model="form.remark" type="textarea" :placeholder="td('sys.dictData.inputContent')"></el-input>
                  </el-form-item>
               </el-col>
            </el-row>
         </el-form>
         <template #footer>
            <div class="dialog-footer">
               <el-button @click="cancel">{{ td('common.button.cancel') }}</el-button>
               <el-button type="primary" @click="submitForm">{{ td('common.button.confirm') }}</el-button>
            </div>
         </template>
      </el-dialog>
   </div>
</template>

<script setup name="Data">
import useDefaultLang from "@/composables/useDefaultLang";
import useDictStore from '@/store/system/dict.js'
import { optionselect as getDictOptionselect, getType } from "@/api/system/system/dict/type.js";
import { listData, getData, delData, addData, updateData } from "@/api/system/system/dict/data.js";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");

const dataList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const defaultDictType = ref("");
const typeOptions = ref([]);
const route = useRoute();
// Data label echo style
const listClassOptions = ref([
  { value: "default", label: td('sys.system.dictData.default') },
  { value: "primary", label: td('sys.system.dictData.primary') },
  { value: "success", label: td('sys.system.dictData.success') },
  { value: "info", label: td('sys.system.dictData.info') },
  { value: "warning", label: td('sys.system.dictData.warning') },
  { value: "danger", label: td('sys.system.dictData.danger') }
]);

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dictType: undefined,
    dictLabel: undefined,
    status: undefined
  },
  rules: {
    dictLabel: [{ required: true, message: td('sys.system.dictData.dataLabelRequired'), trigger: "blur" }],
    dictValue: [{ required: true, message: td('sys.system.dictData.dataValueRequired'), trigger: "blur" }],
    dictSort: [{ required: true, message: td('sys.system.dictData.dataSortRequired'), trigger: "blur" }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** Query dictionary type details */
function getTypes(dictId) {
  getType(dictId).then(response => {
    queryParams.value.dictType = response.data.dictType;
    defaultDictType.value = response.data.dictType;
    getList();
  });
}

/** Query dictionary type list */
function getTypeList() {
  getDictOptionselect().then(response => {
    typeOptions.value = response.data;
  });
}

/** Query dictionary data list */
function getList() {
  loading.value = true;
  listData(queryParams.value).then(response => {
    dataList.value = response.rows;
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
    dictCode: undefined,
    dictLabel: undefined,
    dictValue: undefined,
    cssClass: undefined,
    listClass: "default",
    dictSort: 0,
    status: "0",
    remark: undefined
  };
  proxy.resetForm("dataRef");
}

/** Search button action */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** Back button action */
function handleClose() {
  const obj = { path: "/sys/dict" };
  proxy.$tab.closeOpenPage(obj);
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  queryParams.value.dictType = defaultDictType.value;
  handleQuery();
}

/** Add button operation */
function handleAdd() {
  reset();
  open.value = true;
  title.value = td('sys.system.dictData.addTitle');
  form.value.dictType = queryParams.value.dictType;
}

/** Multiple selection box selected data */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.dictCode);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const dictCode = row.dictCode || ids.value;
  getData(dictCode).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = td('sys.system.dictData.editTitle');
  });
}

/** submit button */
function submitForm() {
  proxy.$refs["dataRef"].validate(valid => {
    if (valid) {
      if (form.value.dictCode != undefined) {
        updateData(form.value).then(response => {
          useDictStore().removeDict(queryParams.value.dictType);
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          getList();
        });
      } else {
        addData(form.value).then(response => {
          useDictStore().removeDict(queryParams.value.dictType);
          proxy.$modal.msgSuccess(td('common.message.addSuccess'));
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** Delete button action */
function handleDelete(row) {
  const dictCodes = row.dictCode || ids.value;
  proxy.$modal.confirm(td('sys.system.dictData.confirmDelete', '', { code: dictCodes })).then(function() {
    return delData(dictCodes);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
    useDictStore().removeDict(queryParams.value.dictType);
  }).catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download("system/dict/data/export", {
    ...queryParams.value
  }, `dict_data_${new Date().getTime()}.xlsx`);
}

getTypes(route.params && route.params.dictId);
getTypeList();

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    align: "center",
    minWidth: 55,
  },
  {
    label: unref(td)('sys.system.dictData.dictCode'),
    align: "center",
    prop: "dictCode",
  },
  {
    label: unref(td)('sys.system.dictData.dictLabel'),
    align: "center",
    columnKey: "dictLabel",
    slot: "dictLabel",
  },
  {
    label: unref(td)('sys.dictData.dictValue'),
    align: "center",
    prop: "dictValue",
  },
  {
    label: unref(td)('sys.dictData.dictSort'),
    align: "center",
    prop: "dictSort",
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
