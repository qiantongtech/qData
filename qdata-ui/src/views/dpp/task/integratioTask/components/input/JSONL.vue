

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
      <div class="h2-title mb15">属性字段</div>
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
              placeholder="请输入描述（可选），如：从JSONL文件读取结构化数据，要求每行一个JSON对象且结构一致"
            />
            <div v-else class="form-readonly textarea">
              {{ form.description || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <div class="h2-title mb15">
        <span>上传文件</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item
            label="上传文件"
            prop="taskParams.file"
            :rules="[
              { required: true, message: '请上传文件', trigger: 'change' },
            ]"
          >
            <div v-if="!info" class="jsonl-upload-box">
              <div class="jsonl-upload-main">
                <div class="jsonl-upload-left">
                  <div class="jsonl-upload-row">
                    <FileUploadbtn
                      :limit="1"
                      v-model="form.taskParams.file"
                      :dragFlag="false"
                      :file-type="['jsonl']"
                      :fileSize="50"
                      :isShowTip="false"
                      @handleRemove="handleRemove"
                      :showDelete="!info"
                    />
                    <!-- <span v-if="!form.taskParams.file" class="jsonl-file-empty">
                      未选择文件
                    </span> -->
                  </div>
                  <div class="jsonl-upload-tips">
                    <p>
                      仅支持上传单个
                      <span class="danger-text">.jsonl</span>
                      文件
                    </p>
                    <p>
                      要求文件中每行均为一条 JSON 记录，且每条 JSON
                      的字段结构保持一致
                    </p>
                    <p>
                      文件大小不超过
                      <span class="danger-text">50MB</span>
                    </p>
                  </div>
                </div>
              </div>
              <div class="jsonl-parse-button-container">
                <el-tooltip
                  effect="light"
                  placement="left"
                  content="解析上传的JSONL文件，并生成属性字段"
                >
                  <el-button
                    type="primary"
                    @click="parseJsonl"
                    :disabled="isButtonDisabled"
                  >
                    解析JSONL
                  </el-button>
                </el-tooltip>
              </div>
            </div>
            <div v-else class="form-readonly">
              {{ form.taskParams.file ? "已上传" : "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <div class="h2-title mb15">格式说明</div>
      <div class="hint-div">
        <div style="display: flex; align-items: center">
          <div class="jsonl-format-rules">
            <p>
              <el-icon><CircleCheckFilled /></el-icon>
              每行一条 JSON 记录
            </p>
            <p>
              <el-icon><CircleCheckFilled /></el-icon>
              文件内各行 JSON 字段结构需保持一致
            </p>
            <p>
              <el-icon><CircleCheckFilled /></el-icon>
              示例字段：station_code、obs_time、water_level、quality_flag
            </p>
          </div>
        </div>
        <div class="refresh-info">
          <div class="jsonl-format-samples">
            <p>
              {"station_code":"ST001","obs_time":"2025-05-20
              08:00:00","water_level":12.345,"quality_flag":"1"}
            </p>
            <p>
              {"station_code":"ST002","obs_time":"2025-05-20
              08:00:00","water_level":10.872,"quality_flag":"0"}
            </p>
            <span class="mt20">(示例仅供参考)</span>
          </div>
        </div>
      </div>

      <div class="h2-title mt15 mb15">属性字段</div>
      <el-table
        stripe
        height="180px"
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
        <el-table-column label="中文名称" align="left" prop="columnCnName">
          <template #default="scope">
            {{ scope.row.columnCnName || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          label="JSON路径"
          align="left"
          prop="jsonPath"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.jsonPath || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="字段类型" align="left" prop="columnType">
          <template #default="scope">
            {{ scope.row.columnType || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="字段长度" align="left" prop="columnLength" sortable>
          <template #default="scope">
            {{ scope.row.columnLength || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="小数精度" align="left" prop="decimalPrecision" sortable>
          <template #default="scope">
            {{ scope.row.decimalPrecision || "-" }}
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
        <el-button
          type="primary"
          @click="saveData"
          v-if="!info"
          :loading="loading"
        >
          保存
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>
<script setup>
import { getJsonlColumn, getNodeUniqueKey } from "@/api/dpp/task/index.js";
import FileUploadbtn from "@/components/QtFileUploadbtn/index1.vue";
import { CircleCheckFilled } from "@element-plus/icons-vue";
const { proxy } = getCurrentInstance();
import useUserStore from "@/store/system/user.js";
import { verifyEtlComponent } from "@/api/dpp/componentVerify/componentVerify.js";
const userStore = useUserStore();
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
});
const emit = defineEmits(["update", "confirm"]);

// 控制对话框的显示与隐藏
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});

// 已解析的文件ID
const parsedFileId = ref("");
// 文件是否已解析
const isFileParsed = ref(false);
// 是否正在初始化
const isInitializing = ref(false);

// 变量定义
// 加载状态
let loading = ref(false);
// 列表加载状态
let loadingList = ref(false);
// 数据源表列表
let TablesByDataSource = ref([]);
// 资产表列
let ColumnByAssettab = ref();
// 表单引用
let dpModelRefs = ref();
// 表单数据
let form = ref({});
// 表字段
const tableFields = ref([]);
// 判断按钮是否禁用
const isButtonDisabled = computed(() => {
  return !form.value.taskParams.file;
});
// 解析JSONL文件
const parseJsonl = async () => {
  if (!form.value.taskParams.file) {
    ElMessage.warning("解析失败，请添加附件");
    return;
  }
  loading.value = true;
  try {
    const res = await getJsonlColumn({
      file: form.value.taskParams.file,
    });
    if (!res?.data?.jsonlFile || !Array.isArray(res.data.columnList)) {
      ElMessage.warning("JSONL解析失败，未获取到有效字段！");
      return;
    }
    form.value.taskParams.jsonlFile = res.data.jsonlFile;
    ColumnByAssettab.value = res.data.columnList.map((columnName, index) => ({
      id: index,
      columnName,
      columnType: "string",
    }));
    parsedFileId.value = form.value.taskParams.file;
    isFileParsed.value = true;
    ElMessage.success("JSONL 解析成功，请确认属性字段类型！");
  } finally {
    loading.value = false;
  }
};

// 重置弹窗全部数据和解析标记
const off = () => {
  proxy.resetForm("dpModelRefs");
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
  parsedFileId.value = "";
  isFileParsed.value = false;
};
// 保存数据
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;

    // 核心校验：有文件但未解析/文件和解析记录不匹配则拦截
    const currentUploadFile = form.value?.taskParams?.file;
    if (
      currentUploadFile &&
      (!isFileParsed.value || parsedFileId.value !== currentUploadFile)
    ) {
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
    delete taskParams.previewRows;
    delete taskParams.rawJsonlPreview;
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
      jsonPath: item.jsonPath,
      columnCnName: item.columnCnName,
      columnLength: item.columnLength,
      decimalPrecision: item.decimalPrecision,
    }));
    emit("confirm", form.value);
  } catch (error) {
    loading.value = false;
  } finally {
    loading.value = false;
  }
};

// 关闭对话框
const closeDialog = () => {
  off();
  emit("update", false);
};

// 深度拷贝数据
function deepCopy(data) {
  if (data === undefined || data === null) {
    return {};
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch {
    return {};
  }
}

// 监听弹窗可见性，进行初始化或重置数据
watchEffect(() => {
  if (props.visible) {
    isInitializing.value = true;
    const currentData = deepCopy(props.currentNode.data);
    const tableData = props.currentNode?.data.taskParams.tableFields;
    const fileVal = currentData?.taskParams?.file || "";
    form.value = currentData;
    ColumnByAssettab.value = tableData;
    // 编辑回显时判断是否存在有效解析结果
    const hasParseResult =
      !!currentData?.taskParams?.jsonlFile &&
      Array.isArray(tableData) &&
      tableData.length > 0;
    parsedFileId.value = hasParseResult ? fileVal : "";
    isFileParsed.value = !!fileVal && hasParseResult;

    nextTick(() => {
      isInitializing.value = false;
    });
  } else {
    off();
  }
});

// 监听文件字段变化，当文件更换时重置解析状态和数据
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

// 删除文件
function handleRemove() {
  ColumnByAssettab.value = [];
  form.value.taskParams.file = undefined;
  parsedFileId.value = "";
  isFileParsed.value = false;
}
</script>
<style scoped lang="less">
@danger-color: #f56c6c;
@brand-blue: #2666fb;
@border-color-light: #d8e4f5;
@border-color-medium: #c8d0dc;
@text-color-primary: #303133;
@text-color-secondary: #606266;
@text-color-tertiary: #909399;

.jsonl-upload-box {
  width: 100%;
  min-height: 120px;
  padding: 14px var(--qt-space-4);
  border: 1px dashed @border-color-medium;
  border-radius: var(--qt-radius-medium);
  box-sizing: border-box;
  position: relative;

  .jsonl-upload-main {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 24px;
  }

  .jsonl-parse-button-container {
    position: absolute;
    bottom: 14px;
    right: 16px;
  }

  .jsonl-upload-left {
    min-width: 0;
    flex: 1;
  }

  .jsonl-upload-row {
    display: flex;
    align-items: center;
    gap: var(--qt-space-3);
    min-height: 32px;
  }

  .jsonl-upload-tips {
    margin-top: var(--qt-space-3);
    color: @text-color-primary;
    line-height: 1.8;

    p {
      margin: 0;
    }
  }
}

.danger-text {
  color: @danger-color;
}

.hint-div {
  margin: 0;
  width: 100%;
  display: flex;
  justify-content: space-between;

  .refresh-info {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: var(--qt-font-size-base);
    color: @text-color-secondary;
  }

  .jsonl-format-rules {
    flex: 1;
    padding-right: var(--qt-space-4);
    border-right: 1px solid @border-color-light;

    p {
      display: flex;
      align-items: center;
      gap: var(--qt-space-2);
      margin: 0 0 var(--qt-space-2);
      color: @text-color-primary;
    }

    .el-icon {
      color: @brand-blue;
    }
  }

  .jsonl-format-samples {
    flex-shrink: 0;
    min-width: 320px;
    color: #666666;
    font-size: 12px;
    line-height: 1.8;
    letter-spacing: 1px;
    word-spacing: 10px;

    p {
      margin: 0;
      word-break: break-all;
    }

    span {
      display: block;
      color: @text-color-tertiary;
      text-align: right;
    }
  }
}

.jsonl-parse-button-container {
  :deep(.el-button) {
    &:focus,
    &:focus-visible {
      outline: none;
      box-shadow: none;
    }
  }
}

@media (max-width: 768px) {
  .jsonl-upload-main {
    display: block;
  }

  .hint-div {
    flex-wrap: nowrap;
    overflow-x: auto;
  }

  .jsonl-upload-main .el-button {
    margin-top: var(--qt-space-3);
  }

  .jsonl-format-rules {
    margin-bottom: 0;
  }

  .jsonl-format-samples {
    min-width: 280px;
  }
}
</style>
