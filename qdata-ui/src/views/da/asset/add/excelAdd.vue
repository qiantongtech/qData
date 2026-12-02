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
  <!-- vector data -->
  <div v-if="visible">
    <template
        v-if="
        form.daAssetFiles.url != undefined &&
        form.daAssetFiles.url.indexOf('.xls') == -1 &&
        form.daAssetFiles.url.indexOf('.xlsx') == -1
      "
    >
      <el-form-item
          :label="td('dpp.asset.add.excel.uploadAttachment')"
          prop="daAssetFiles.url"
          :rules="[{ required: true, message: td('dpp.asset.add.excel.uploadAttachmentRequired'), trigger: 'change' }]"
      >
        <FileUploadbtn
            :limit="1"
            v-model="form.daAssetFiles.url"
            :dragFlag="false"
            :file-type="[]"
            :fileSize="50"
            @handleRemove="handleRemove"
            @customEvent="dataFileName"
        />
      </el-form-item>
      <div style="display: flex; align-items: center; padding-left: 20px">
        <el-button
            v-if="form.daAssetFiles.url.indexOf('.csv') != -1"
            type="primary"
            plain
            @click="parseExcel"
            :disabled="isButtonDisabled"
        >
          {{ td('dpp.asset.add.excel.parseCsv') }}
        </el-button>
      </div>
    </template>
    <template
        v-if="
        form.daAssetFiles.url == undefined ||
        form.daAssetFiles.url.indexOf('.xls') != -1 ||
        form.daAssetFiles.url.indexOf('.xlsx') != -1
      "
    >
      <el-form-item
          :label="td('dpp.asset.add.excel.uploadAttachment')"
          prop="daAssetFiles.url"
          :rules="[{ required: true, message: td('dpp.asset.add.excel.uploadAttachmentRequired'), trigger: 'change' }]"
      >
        <FileUploadbtn
            :limit="1"
            v-model="form.daAssetFiles.url"
            :dragFlag="false"
            :file-type="[]"
            :fileSize="50"
            @handleRemove="handleRemove"
            @customEvent="dataFileName"
        />
      </el-form-item>
      <el-form-item
          :label="td('dpp.asset.add.excel.startRow')"
          prop="daAssetFiles.startData"
          :rules="[{ required: true, message: td('dpp.asset.add.excel.startRowRequired'), trigger: 'change' }]"
      >
        <el-input-number
            :step="1"
            step-strictly
            :placeholder="td('dpp.asset.add.excel.startRowPlaceholder')"
            v-model="form.daAssetFiles.startData"
            style="width: 100%"
            controls-position="right"
            :min="1"
            value-on-clear="min"
        />
      </el-form-item>
    </template>
    <template
        v-if="
        form.daAssetFiles.url == undefined ||
        form.daAssetFiles.url.indexOf('.xls') != -1 ||
        form.daAssetFiles.url.indexOf('.xlsx') != -1
      "
    >
      <el-form-item
          :label="td('dpp.asset.add.excel.startColumn')"
          prop="daAssetFiles.startColumn"
          :rules="[{ required: true, message: td('dpp.asset.add.excel.startColumnRequired'), trigger: 'change' }]"
      >
        <el-input-number
            :step="1"
            step-strictly
            :placeholder="td('dpp.asset.add.excel.startColumnPlaceholder')"
            v-model="form.daAssetFiles.startColumn"
            style="width: 100%"
            controls-position="right"
            :min="1"
            value-on-clear="min"
        />
      </el-form-item>
      <div style="display: flex; align-items: center; padding-left: 20px">
        <el-button
            type="primary"
            plain
            @click="parseExcel"
            :disabled="isButtonDisabled"
        >
          {{ td('dpp.asset.add.excel.parseExcel') }}
        </el-button>
      </div>
    </template>
    <el-divider
        class="row-full"
        content-position="center"
        v-if="
        form.daAssetFiles.url &&
        (form.daAssetFiles.url.indexOf('.csv') != -1 ||
          form.daAssetFiles.url.indexOf('.xls') != -1 ||
          form.daAssetFiles.url.indexOf('.xlsx') != -1)
      "
    >
      <span class="blue-text">{{ td('dpp.asset.add.excel.attributeFields') }}</span>
    </el-divider>
    <el-table
        class="row-full"
        stripe
        height="310px"
        v-loading="loadingList"
        :data="ColumnByAssettab"
        v-if="
        form.daAssetFiles.url &&
        (form.daAssetFiles.url.indexOf('.csv') != -1 ||
          form.daAssetFiles.url.indexOf('.xls') != -1 ||
          form.daAssetFiles.url.indexOf('.xlsx') != -1)
      "
    >
      <el-table-column :label="td('dpp.asset.add.excel.index')" type="index" width="80" align="left">
        <template #default="scope">
          <span>{{ scope.$index + 1 }}</span>
        </template>
      </el-table-column>
      <el-table-column
          :label="td('dpp.asset.add.excel.fieldName')"
          align="left"
          prop="columnName"
          :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="scope">
          {{ scope.row.columnName || "-" }}
        </template>
      </el-table-column>
      <el-table-column :label="td('dpp.asset.add.excel.fieldType')" align="left" prop="columnType">
        <template #default="scope">
          {{ scope.row.columnType || "-" }}
        </template>
      </el-table-column>
      <el-table-column :label="td('dpp.asset.add.excel.dateFormat')" align="left" prop="format">
        <template #default="scope">
          {{ scope.row.format || "-" }}
        </template>
      </el-table-column>
      <el-table-column
          :label="td('common.texts.operation')"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
      >
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="openDialog(scope.row)"
          >{{ td('common.button.update') }}</el-button
          >
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script setup>
import useDefaultLang from "@/composables/useDefaultLang"
import { getToken } from '@/utils/auth.js';
import { typeList } from '@/utils/graph.js';
import { getNodeUniqueKey, getExcelColumn, getCsvColumn } from '@/api/dpp/task/index.js';
const { proxy } = getCurrentInstance();
import useUserStore from '@/store/system/user.js';

const { td } = useDefaultLang();
const userStore = useUserStore();
const props = defineProps({
  title: { type: String, default: '' },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  objData: { type: Object, default: () => ({}) }
});
const emit = defineEmits(['update', 'confirm']);
const visible = ref(false);
// variable definition
let loading = ref(false);
let loadingList = ref(false);
let TablesByDataSource = ref([]);
let ColumnByAssettab = ref();
// Modify
const open = ref(false);
let row = ref({});
const openDialog = (obj) => {
  row.value = obj;
  open.value = true;
};
// Attribute fields modified and added
const handletaskConfig = (form) => {
  ColumnByAssettab.value = ColumnByAssettab.value.map((column) => {
    if (column.id == form.id) {
      return { ...column, ...form };
    }
    return column;
  });
};

let dpModelRefs = ref();
let form = ref();
const tableFields = ref([]); // Source form
// Computed property: determine whether the button is disabled
const isButtonDisabled = computed(() => {
  console.log(form.value.daAssetFiles.url);
  return (
      !form.value.daAssetFiles.startData ||
      !form.value.daAssetFiles.startColumn ||
      !form.value.daAssetFiles.url
  );
});
// Get column data
const parseExcel = async (id) => {
  if (form.value.daAssetFiles.url.indexOf('.csv') != -1) {
    if (!form.value.daAssetFiles.url) {
      ElMessage.warning(td('dpp.asset.add.excel.addAttachment'));
      return;
    }

    loading.value = true; // Assuming 'loading' is a global loading state variable
    try {
      let res = await getCsvColumn({
        file: form.value.daAssetFiles.url
      });

      if (res?.data?.csvFile) {
        form.value.daAssetFiles.csvFile = res.data.csvFile;
        ColumnByAssettab.value = res.data.columnList.map((item, index) => ({
          id: index,
          columnName: item,
          columnType: 'string'
        }));
        ElMessage.success(td('dpp.asset.add.excel.csvParseSuccess'));
      } else {
        ElMessage.warning(td('dpp.asset.add.excel.csvParseFailed'));
      }
    } catch (error) {
      ElMessage.warning(td('dpp.asset.add.excel.parseError'));
      console.error(error);
    } finally {
      loading.value = false; // Ensure loading is turned off regardless of success or failure
    }
  } else {
    if (!form.value.daAssetFiles.startData) {
      ElMessage.warning(td('dpp.asset.add.excel.addStartRow'));
      return;
    }
    if (!form.value.daAssetFiles.startColumn) {
      ElMessage.warning(td('dpp.asset.add.excel.addStartColumn'));
      return;
    }
    if (!form.value.daAssetFiles.url) {
      ElMessage.warning(td('dpp.asset.add.excel.addAttachment'));
      return;
    }
    loadingList.value = true;
    try {
      let res = await getExcelColumn({
        startData: form.value.daAssetFiles.startData,
        startColumn: form.value.daAssetFiles.startColumn,
        excelFile: form.value.daAssetFiles.url
      });

      if (res?.data?.csvFile) {
        form.value.daAssetFiles.csvFile = res.data.csvFile;
        ColumnByAssettab.value = res.data.columnList.map((item, index) => ({
          id: index,
          columnName: item,
          columnType: 'string'
        }));

        ElMessage.success(td('dpp.asset.add.excel.excelParseSuccess'));
      } else {
        ElMessage.warning(td('dpp.asset.add.excel.excelParseFailed'));
      }
    } catch (error) {
      if (response.code == 200) ElMessage.warning(td('dpp.asset.add.excel.excelParseFailedCheck'));
    } finally {
      loadingList.value = false;
    }
  }
};

const off = () => {
  proxy.resetForm('dpModelRefs');
  // Clear table field data
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
};
// save data
const saveData = async () => {
  try {
    // Asynchronous validation form
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    if (
        form.value?.daAssetFiles.type == '1' &&
        (!ColumnByAssettab.value || ColumnByAssettab.value.length == 0)
    ) {
      return proxy.$message.warning(td('dpp.asset.add.excel.validateSelectFields'));
    }
    // If there is no code, call the interface to get the unique code
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode || '133545087166112',
        projectId: userStore.projectId
      });
      loading.value = false; // end loading state
      form.value.code = response.data; // Set unique code
    }
    const daAssetFiles = form.value?.daAssetFiles;
    daAssetFiles.tableFields = ColumnByAssettab.value;
    daAssetFiles.columnsList = ColumnByAssettab.value.map(({ columnName, columnType }) => ({
      colName: columnName,
      dataType: columnType
    }));
    daAssetFiles.columns = daAssetFiles.tableFields.map((item) => {
      return {
        index: item.id,
        columnName: item.columnName,
        type: item.columnType,
        format: item.format
      };
    });
    emit('confirm', form.value);
    emit('update', false);
  } finally {
    loadingList.value = false;
  }
};

function dataFileName(file) {
  form.value.daAssetFiles.name = file.originalFilename;
  form.value.daAssetFiles.type = file.ext;
  console.log(form.value, '451561649861');
}
const closeDialog = () => {
  off();
  // Close dialog
  emit('update', false);
};

// Listen for property changes
function deepCopy(data) {
  if (data === undefined || data === null) {
    return {}; // Or return a default value
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {}; // Or return a default value
  }
}
const show = (data) => {
  visible.value = false;
  console.log(data, "File type:");
  if (data.createType == '2' && data.type == '6') {
    visible.value = true;
    form.value = deepCopy(data);
    ColumnByAssettab.value = data.daAssetFiles.tableFields;
  }
  if (data.id != undefined && data.type == '6') {
    visible.value = true;
    if (data.daAssetFiles == undefined) {
      data.daAssetFiles = {
        url: null,
        startData: '',
        tableFields: [],
        startColumn: ''
      };
    }
    form.value = deepCopy(data);
    ColumnByAssettab.value = data.daAssetFiles.tableFields;
  }
};
// Listen for property changes
// watchEffect(() => {
//   console.log(userStore)
//   if (props.visible) {
//     // data source
//     console.log(props.objData,'==========')
//     form.value = deepCopy(props.data);
//     ColumnByAssettab.value = props.data.daAssetFiles.tableFields;
//   } else {
//     off();
//   }
// });
// File deletion
function handleRemove() {
  ColumnByAssettab.value = [];
  form.value.daAssetFiles.url = undefined;
}
defineExpose({ show, form });
</script>
<style scoped lang="scss">
.blue-text {
  color: #2666fb;
}
</style>
