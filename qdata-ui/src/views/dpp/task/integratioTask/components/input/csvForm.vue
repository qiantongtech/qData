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
            prop="taskParams.file"
            :rules="[
              { required: true, message: '请上传附件', trigger: 'change' },
            ]"
          >
            <FileUploadbtn
              v-if="!info"
              :limit="1"
              v-model="form.taskParams.file"
              :dragFlag="false"
              :file-type="['csv']"
              :fileSize="50"
              @handleRemove="handleRemove"
              :showDelete="!info"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.file ? "已上传" : "-" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
            <el-tooltip
                effect="light"
                placement="right-start"
                content="自动解析上传的CSV文件，识别其字段、类型、分隔符等信息，并生成“属性字段”列表。<br/>解析完成后，可在下方查看字段映射<br/>支持手动修改字段类型、日期格式等<br/>默认分隔符为逗号 ,，若需其他分隔符（如分号 ;），请提前确认文件格式"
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
                    解析csv
                </el-button>
          </el-tooltip>
        </el-col>
      </el-row>

      <div class="h2-title mb15">属性字段</div>
      <!-- <div class="justify-between mb15">
        <el-row :gutter="15" class="btn-style">
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              @click="parseExcel"
              v-hasPermi="['dpp:etl:etltask:add']"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i> 解析Excel
            </el-button>
          </el-col>
        </el-row>
      </div> -->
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
import {
  getNodeUniqueKey,
  getCsvColumn,
} from "@/api/dpp/task/index.js";
import excelUploadDialog from "../excelUpload.vue";
import FileUploadbtn from "@/components/QtFileUploadButton/index.vue";
const { proxy } = getCurrentInstance();
import useUserStore from "@/store/system/user.js";
import {verifyEtlComponent} from "../../../../../../api/dpp/componentVerify/componentVerify.js";
const userStore = useUserStore();
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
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

// 完全复刻样例三个核心标记变量
const parsedFileId = ref("");
const isFileParsed = ref(false);
const isInitializing = ref(false);

// variable definition
let loading = ref(false);
let loadingList = ref(false);
let TablesByDataSource = ref([]);
let ColumnByAssettab = ref();
const uploadFileUrl = ref(import.meta.env.VITE_APP_BASE_API + "/upload");
const upload = reactive({
  isUploading: false,
  headers: { Authorization: "Bearer " + getToken() },
});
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
const tableFields = ref([]);
const isButtonDisabled = computed(() => {
  return !form.value.taskParams.file;
});

// 解析CSV
const parseExcel = async () => {
  if (!form.value.taskParams.file) {
    ElMessage.warning("解析失败，请添加附件");
    return;
  }
  loading.value = true;
  try {
    let res = await getCsvColumn({
      file: form.value.taskParams.file,
    });
    if (res?.data?.csvFile) {
      form.value.taskParams.csvFile = res.data.csvFile;
      ColumnByAssettab.value = res.data.columnList.map((item, index) => ({
        id: index,
        columnName: item,
        columnType: "string",
      }));
      // 解析成功，记录当前文件标识，标记已解析
      parsedFileId.value = form.value.taskParams.file;
      isFileParsed.value = true;
      ElMessage.success("CSV 解析成功，请确认属性字段类型！");
    } else {
      ElMessage.warning("CSV 解析失败，未获取到有效数据！");
    }
  } catch (error) {
    ElMessage.warning("解析文件时发生错误，请检查后重试");
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// 重置弹窗全部数据+解析标记
const off = () => {
  proxy.resetForm("dpModelRefs");
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
  parsedFileId.value = "";
  isFileParsed.value = false;
};
// save data
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;

    // 核心校验：有文件但未解析/文件和解析记录不匹配则拦截
    const currentUploadFile = form.value?.taskParams?.file;
    if (currentUploadFile && (!isFileParsed.value || parsedFileId.value !== currentUploadFile)) {
      return proxy.$message.warning("文件已变更，请重新解析并确认属性字段。");
    }

    if (
        form.value?.taskParams.type == "1" &&
        (!ColumnByAssettab.value || ColumnByAssettab.value.length == 0)
    ) {
      return proxy.$message.warning("解析失败，请选择属性字段");
    }
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      loading.value = false;
      form.value.code = response.data;
    }
    const taskParams = form.value?.taskParams;
    taskParams.tableFields = ColumnByAssettab.value.map((item) => ({
      ...item,
      code: form.value.code,
    }));
    taskParams.columnsList = ColumnByAssettab.value.map(
        ({ columnName, columnType }) => ({
          colName: columnName,
          dataType: columnType,
        })
    );
    taskParams.columns = taskParams.tableFields.map((item) => ({
      index: item.id,
      columnName: item.columnName,
      type: item.columnType,
      format: item.format,
    }));
    emit("confirm", form.value);
  } catch (error) {
    console.error("保存数据失败:", error);
    loading.value = false;
  } finally {
    loading.value = false;
  }
};

const closeDialog = () => {
  off();
  emit("update", false);
};

function deepCopy(data) {
  if (data === undefined || data === null) {
    return {};
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {};
  }
}

// 弹窗打开初始化，复刻样例watchEffect逻辑
watchEffect(() => {
  if (props.visible) {
    isInitializing.value = true;
    const currentData = deepCopy(props.currentNode.data);
    const tableData = props.currentNode?.data.taskParams.tableFields;
    const fileVal = currentData?.taskParams?.file || "";
    form.value = currentData;
    ColumnByAssettab.value = tableData;

    // 编辑回显时判断是否存在有效解析结果
    const hasParseResult = !!currentData?.taskParams?.csvFile && Array.isArray(tableData) && tableData.length > 0;
    parsedFileId.value = hasParseResult ? fileVal : "";
    isFileParsed.value = !!fileVal && hasParseResult;

    nextTick(() => {
      isInitializing.value = false;
    });
  } else {
    off();
  }
});

// 监听文件字段变化，复刻样例watch，无uploadSuccess也能捕获文件更换
watch(
    () => form.value?.taskParams?.file,
    (newFile, oldFile) => {
      if (isInitializing.value || newFile === oldFile) return;
      if (newFile !== parsedFileId.value) {
        isFileParsed.value = false;
        parsedFileId.value = "";
        ColumnByAssettab.value = [];
      }
    }
);

// Verify file type before uploading
function handleBeforeUpload(file) {
  let fileType = ["csv"];
  const fileName = file.name.split(".");
  const fileExt = fileName[fileName.length - 1];
  const isTypeOk = fileType.indexOf(fileExt) >= 0;
  if (!isTypeOk) {
    proxy.$modal.msgWarning(`文件格式不正确, 请上传csv格式文件!`);
    return false;
  }
  const maxSize = 50;
  const fileSize = file.size / 1024 / 1024;
  if (fileSize > maxSize) {
    proxy.$modal.msgWarning(`大小超出限制，文件大小不能超过 ${maxSize}MB!`);
    return false;
  }
  return true;
}

// File deletion
function handleRemove() {
  ColumnByAssettab.value = [];
  form.value.taskParams.file = undefined;
  parsedFileId.value = "";
  isFileParsed.value = false;
}
</script>
<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}

.upload-file {
  width: 100%;
}

.upload-file-uploader {
  margin-bottom: 5px;
}

.filelistcont {
  display: flex;
  align-items: center;

  .filelistcont-name {
    margin-right: 10px;
  }
}
</style>
