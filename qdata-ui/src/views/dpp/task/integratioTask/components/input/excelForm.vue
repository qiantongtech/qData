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
  <el-dialog
    v-model="visibleDialog"
    :draggable="true"
    class="medium-dialog"
    :title="form.taskParams.typeName"
    showCancelButton
    :show-close="false"
    destroy-on-close
    :close-on-click-modal="false"
  >
    <el-form
      ref="dpModelRefs"
      :model="form"
      label-width="110px"
      @submit.prevent
      v-loading="loading"
      :disabled="info"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="节点名称"
            prop="name"
            :rules="[
              { required: true, message: '请输入节点名称', trigger: 'change' },
              { pattern: /^(?!\s+$)/, message: '节点名称不能为空格', trigger: 'change' }
            ]"
          >
             <el-input
              v-if="!info"
              v-model="form.name"
              placeholder="请输入节点名称"
              maxlength="50个字符"
            />
            <div v-else class="form-readonly">{{ form.name }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类型" prop="typeName">
            <el-select
              v-if="!info"
              v-model="form.taskParams.typeName"
              placeholder="请输入类型"
              filterable
              disabled
            >
              <el-option
                v-for="dict in typeList"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              ></el-option>
            </el-select>
            <div v-else class="form-readonly">
              {{ form.taskParams.typeName }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述" prop="description">
            <el-input
              v-if="!info"
              v-model="form.description"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入描述"
            />
            <div v-else class="form-readonly textarea">
              {{ form.description || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="上传附件"
            prop="taskParams.excelFile"
            :rules="[
              { required: true, message: '请上传附件', trigger: 'change' },
            ]"
          >
            <!-- <FileUploadbtn :limit="1" v-model="form.taskParams.excelFile" :dragFlag="false" :file-type="['xlsx', 'xls']"
              :fileSize="50" @handleRemove="handleRemove" /> -->
            <FileUploadbtn
              v-if="!info"
              :limit="1"
              v-model="form.taskParams.excelFile"
              :dragFlag="false"
              :fileSize="50"
              @handleRemove="handleRemove"
              :file-type="['xlsx', 'xls']"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.excelFile ? "已上传" : "-" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <qt-form-item
            label="起始行"
            prop="taskParams.startData"
            :rules="[
              { required: true, message: '请输入起始行', trigger: 'change' },
            ]"
            :tip="{content:'从1开始计数，如输入2表示跳过第一行标题'}"
          >
            <el-input-number
              v-if="!info"
              :step="1"
              step-strictly
              placeholder="请输入起始行"
              v-model="form.taskParams.startData"
              style="width: 100%"
              controls-position="right"
              :min="1"
              value-on-clear="min"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.startData || "-" }}
            </div>
          </qt-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <qt-form-item
            label="起始列"
            prop="taskParams.startColumn"
            :rules="[
              { required: true, message: '请输入起始列', trigger: 'change' },
            ]"
            :tip="{content:'从1开始计数，如输入2表示跳过第一列'}"
          >
            <el-input-number
              v-if="!info"
              :step="1"
              step-strictly
              placeholder="请输入起始列"
              v-model="form.taskParams.startColumn"
              style="width: 100%"
              controls-position="right"
              :min="1"
              value-on-clear="min"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.startColumn || "-" }}
            </div>
          </qt-form-item>
        </el-col>
        <el-col :span="12">
            <el-tooltip
                effect="light"
                placement="right-start"
                content="自动解析上传的Excel文件，识别其表头、字段类型、日期格式等信息，并生成“属性字段”列表。<br/>解析完成后，可在下方查看字段映射<br/>支持手动修改字段类型、日期格式等"
                raw-content
            >
                <el-button
                    v-if="!info"
                    type="primary"
                    plain
                    @click="parseExcel"
                    style="margin-left: 60px"
                    :disabled="isButtonDisabled"
                >
                    解析Excel
                </el-button>
          </el-tooltip>
        </el-col>
      </el-row>
      <div class="h2-title mb15">属性字段</div>
      <div class="justify-between mb15" v-if="!info">
        <el-row :gutter="15" class="btn-style">
          <el-col :span="1.5">
            <el-button type="primary" plain @click="openAdd()">
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
          </el-col>
        </el-row>
      </div>
      <el-table
        stripe
        height="310px"
        v-loading="loadingList"
        :data="ColumnByAssettab"
      >
        <el-table-column label="序号" type="index" width="80" align="left">
          <template #default="scope">
            <span>{{ scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="字段名称"
          align="left"
          prop="columnName"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.columnName || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="字段类型" align="left" prop="columnType">
          <template #default="scope">
            {{ scope.row.columnType || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="日期格式" align="left" prop="format">
          <template #default="scope">
            {{ scope.row.format || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="!info"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
        >
          <template #default="scope">
            <el-button
              link
              type="primary"
              icon="Edit"
              @click="openDialog(scope.row)"
              >修改</el-button
            >
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table>
    </el-form>
    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button type="primary" @click="saveData" v-if="!info" :loading="loading"
          >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
  <excelUploadDialog
    :visible="open"
    title="属性字段编辑"
    @update:visible="open = $event"
    @confirm="handletaskConfig"
    :data="row"
  />
</template>
<script setup>
import { getToken } from "@/utils/auth.js";

import { getNodeUniqueKey, getExcelColumn } from "@/api/dpp/task/index.js";
import excelUploadDialog from "../excelUpload.vue";
import FileUploadbtn from "@/components/QtFileUploadbtn/index1.vue";
const { proxy } = getCurrentInstance();
import useUserStore from "@/store/system/user.js";
import {verifyEtlComponent} from "../../../../../../api/dpp/componentVerify/componentVerify.js";
const userStore = useUserStore();
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  graph: {},
});
const emit = defineEmits(["update", "confirm"]);
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});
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
const openAdd = () => {
  const nextId = ColumnByAssettab.value?.length || 0;
  row.value = { id: nextId, columnName: "", columnType: "string", format: "" };
  open.value = true;
};
// Attribute fields modified and added
const handletaskConfig = (form) => {
  const idx = (ColumnByAssettab.value || []).findIndex(
    (column) => column.id == form.id
  );
  if (idx >= 0) {
    ColumnByAssettab.value[idx] = { ...ColumnByAssettab.value[idx], ...form };
  } else {
    ColumnByAssettab.value = [...(ColumnByAssettab.value || []), { ...form }];
  }
};

let dpModelRefs = ref();
let form = ref({});
const tableFields = ref([]); // Source form
const parsedExcelFile = ref("");
const isExcelParsed = ref(false);
const isInitializing = ref(false);
// Computed property: determine whether the button is disabled
const isButtonDisabled = computed(() => {
  console.log(form.value.taskParams.excelFile);
  return (
    !form.value.taskParams.startData ||
    !form.value.taskParams.startColumn ||
    !form.value.taskParams.excelFile
  );
});
// Get column data
const parseExcel = async (id) => {
  if (!form.value.taskParams.startData) {
    ElMessage.warning("解析失败，请添加起始行");
    return;
  }
  if (!form.value.taskParams.startColumn) {
    ElMessage.warning("解析失败，请添加起始列");
    return;
  }
  if (!form.value.taskParams.excelFile) {
    ElMessage.warning("解析失败，请添加附件");
    return;
  }
  loadingList.value = true;
  try {
    let res = await getExcelColumn({
      startData: form.value.taskParams.startData,
      startColumn: form.value.taskParams.startColumn,
      excelFile: form.value.taskParams.excelFile,
    });

    if (res?.data?.csvFile) {
      form.value.taskParams.csvFile = res.data.csvFile;
      ColumnByAssettab.value = res.data.columnList.map((item, index) => ({
        id: index,
        columnName: item,
        columnType: "string",
      }));
      parsedExcelFile.value = form.value.taskParams.excelFile;
      isExcelParsed.value = true;

      ElMessage.success("Excel解析成功，请确认属性字段类型！");
    } else {
      ElMessage.warning("Excel解析失败，未获取到有效数据！");
    }
  } catch (error) {
    if (response.code == 200)
      ElMessage.warning("Excel解析失败，请检查文件格式或内容！");
  } finally {
    loadingList.value = false;
  }
};

const off = () => {
  proxy.resetForm("dpModelRefs");
  // Clear table field data
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
  parsedExcelFile.value = "";
  isExcelParsed.value = false;
};
// save data
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    // Asynchronous validation form
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    if (
      form.value?.taskParams?.excelFile &&
      (!isExcelParsed.value ||
        parsedExcelFile.value !== form.value.taskParams.excelFile)
    ) {
      return proxy.$message.warning("文件已变更，请重新解析并确认属性字段。");
    }
    if (
      form.value?.taskParams.type == "1" &&
      (!ColumnByAssettab.value || ColumnByAssettab.value.length == 0)
    ) {
      return proxy.$message.warning("校验未通过，请选择属性字段");
    }
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    // If there is no code, call the interface to get the unique code
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode || "133545087166112",
        projectId: userStore.projectId,
      });
      loading.value = false; // end loading state
      form.value.code = response.data; // Set unique code
    }
    const taskParams = form.value?.taskParams;
    (taskParams.tableFields = ColumnByAssettab.value.map((item) => {
      return {
        ...item,
        code: form.value.code,
      };
    })),
      (taskParams.columnsList = ColumnByAssettab.value.map(
        ({ columnName, columnType }) => ({
          colName: columnName,
          dataType: columnType,
        })
      ));
    taskParams.columns = taskParams.tableFields.map((item) => {
      return {
        index: item.id,
        columnName: item.columnName,
        type: item.columnType,
        format: item.format,
      };
    });
    emit("confirm", form.value);
  } finally {
    loadingList.value = false;
    loading.value = false;
  }
};
const closeDialog = () => {
  off();
  // Close dialog
  emit("update", false);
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
// Listen for property changes
watchEffect(() => {
  if (props.visible) {
    isInitializing.value = true;
    // 数据源
    const currentData = deepCopy(props.currentNode.data);
    const currentTableFields = props.currentNode?.data.taskParams.tableFields;
    const excelFile = currentData?.taskParams?.excelFile || "";
    form.value = currentData;
    ColumnByAssettab.value = currentTableFields;
    const hasParsedResult =
      !!currentData?.taskParams?.csvFile &&
      Array.isArray(currentTableFields) &&
      currentTableFields.length > 0;
    parsedExcelFile.value = hasParsedResult ? excelFile : "";
    isExcelParsed.value = !!excelFile && hasParsedResult;
    nextTick(() => {
      isInitializing.value = false;
    });
  } else {
    off();
  }
});
watch(
  () => form.value?.taskParams?.excelFile,
  (newFile, oldFile) => {
    if (isInitializing.value || newFile === oldFile) {
      return;
    }
    if (!newFile) {
      parsedExcelFile.value = "";
      isExcelParsed.value = false;
      return;
    }
    if (newFile !== parsedExcelFile.value) {
      isExcelParsed.value = false;
    }
  }
);
// File deletion
function handleRemove() {
  ColumnByAssettab.value = [];
  form.value.taskParams.excelFile = undefined;
  parsedExcelFile.value = "";
  isExcelParsed.value = false;
}
</script>
<style scoped lang="scss">
.blue-text {
  color: var(--qt-primary);
}
</style>
