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
<!-- 新增修改推送配置 -->
<template>
  <el-dialog
      v-model="visibleDialog"
      draggable
      class="large-dialog"
      width="980px"
      destroy-on-close
      @close="reset"
  >
    <template #header="{ close, titleId, titleClass }">
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ title }}
      </span>
    </template>
    <el-form
        ref="pushRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        @submit.prevent
        class="column-form"
    >
      <div class="h2-title row-full section-title section-title-basic">
        基础配置
      </div>
      <el-form-item label="下游系统" prop="name">
        <!-- 新增失焦去空格 -->
        <el-input
            v-model="form.name"
            placeholder="请输入下游系统"
            :disabled="simpleMode"
            @blur="trimName"
            maxlength="50个字符"
        />
      </el-form-item>

      <el-form-item label="主数据对象" prop="modelId">
        <el-select
            v-model="selectedModelId"
            placeholder="请选择主数据对象"
            clearable
            @change="handleModelChange"
            :disabled="simpleMode"
            filterable
        >
          <el-option
              v-for="item in modelList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="推送范围" prop="pushScope">
        <el-select
            v-model="form.pushScope"
            placeholder="请选择推送范围"
            clearable
            :disabled="simpleMode || form.id"
        >
          <el-option
              v-for="dict in toValue(dicts.dmd_push_scope)"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="推送模式" prop="pushMode">
        <el-select
            v-model="form.pushMode"
            placeholder="请选择推送模式"
            clearable
            :disabled="simpleMode || form.id"
        >
          <el-option
              v-for="dict in toValue(dicts.dmd_push_mode)"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <qt-form-item
          v-if="!simpleMode"
          label="状态"
          prop="validFlag"
          :tip="{
          content: '启用状态表示该主数据推送可用于后续操作；禁用后无法被引用。',
        }"
      >
        <el-radio-group v-model="form.validFlag">
          <el-radio v-model="form.validFlag" :label="true">启用</el-radio>
          <el-radio v-model="form.validFlag" :label="false">禁用</el-radio>
        </el-radio-group>
      </qt-form-item>
      <div
          v-if="!simpleMode"
          class="h2-title row-full section-title section-title-rest"
      >
        REST 接收配置
      </div>

      <el-form-item
          v-if="!simpleMode"
          label="下游接收地址"
          prop="receiverUrl"
          class="row-full"
      >
        <el-input
            v-model="form.receiverUrl"
            placeholder="请输入下游接收地址 "
        />
      </el-form-item>

      <el-form-item v-if="!simpleMode" label="请求方式" prop="httpMethod">
        <el-select v-model="form.httpMethod" placeholder="请选择请求方式">
          <el-option
              v-for="dict in toValue(dicts.dmd_push_http_method)"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item v-if="!simpleMode" label="认证方式" prop="authType">
        <el-select v-model="form.authType" placeholder="请选择认证方式">
          <el-option label="Token" value="1" />
        </el-select>
      </el-form-item>

      <el-form-item v-if="!simpleMode" label="超时时间(秒)" prop="timeOut">
        <el-input-number
            v-model="form.timeOut"
            :min="0"
            placeholder="请输入超时时间"
            class="full-width-input"
        />
      </el-form-item>

      <el-form-item
          v-if="!simpleMode && form.authType === '1'"
          label="Token"
          prop="authToken"
      >
        <el-input
            v-model="form.authToken"
            placeholder="请输入Token"
            type="password"
            show-password
        />
      </el-form-item>

      <div
          v-if="!simpleMode"
          class="h2-title row-full section-title section-title-retry"
      >
        重试机制配置
      </div>

      <el-form-item
          v-if="!simpleMode"
          label="失败自动重试"
          prop="failRetryFlag"
      >
        <el-select
            v-model="form.failRetryFlag"
            placeholder="请选择失败自动重试"
            clearable
        >
          <el-option label="否" value="0" />
          <el-option label="是" value="1" />
        </el-select>
      </el-form-item>

      <el-form-item
          v-if="!simpleMode"
          label="失败重试次数"
          prop="failRetryTimes"
      >
        <el-input-number
            v-model="form.failRetryTimes"
            :min="0"
            placeholder="请输入重试次数"
            class="full-width-input"
        />
      </el-form-item>

      <el-form-item
          v-if="!simpleMode && form.failRetryFlag === '1'"
          label="重试间隔(分钟)"
          prop="failRetryInterval"
      >
        <el-input-number
            v-model="form.failRetryInterval"
            :min="0"
            placeholder="请输入重试间隔"
            class="full-width-input"
        />
      </el-form-item>

      <el-form-item
          v-if="!simpleMode && form.failRetryFlag === '1'"
          label="超出次数处理"
          prop="failRetryOutType"
      >
        <el-select
            v-model="form.failRetryOutType"
            placeholder="请选择超出次数处理"
            clearable
        >
          <el-option
              v-for="dict in toValue(dicts.dmd_push_retry_out_type)"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item
          v-if="!simpleMode"
          label="描述"
          prop="description"
          class="row-full"
      >
        <el-input
            v-model="form.description"
            placeholder="请输入描述"
            type="textarea"
            maxlength="256个字符"
            show-word-limit
            :rows="3"
        />
      </el-form-item>

      <div class="h2-title row-full section-title section-title-mapping">
        字段映射
      </div>
      <el-button
          class="add-mapping-button"
          type="primary"
          plain
          @click="handleAddMapping"
          size="small"
          @mousedown="(e) => e.preventDefault()"
      >
        <i class="iconfont-mini icon-xinzeng mr5"></i>添加映射
      </el-button>
      <el-table :data="form.columnList" class="row-full full-width-table">
        <el-table-column label="是否推送" width="100" align="center">
          <template #default="{ row }">
            <el-checkbox
                v-model="row.pushFlag"
                :true-value="'1'"
                :false-value="'0'"
            />
          </template>
        </el-table-column>
        <el-table-column label="模型字段" min-width="180">
          <template #default="{ row, $index }">
            <el-form-item
                :prop="'columnList.' + $index + '.columnId'"
                :rules="[
                {
                  required: true,
                  message: '请选择模型字段',
                  trigger: 'change',
                },
              ]"
                label-width="0"
                class="no-margin-form-item"
            >
              <el-select
                  v-model="row.columnId"
                  placeholder="请选择模型字段"
                  class="full-width-select"
                  @change="handleColumnChange(row)"
              >
                <el-option
                    v-for="field in columnList"
                    :key="field.id"
                    :label="field.cnName + ' (' + field.engName + ')'"
                    :value="field.id"
                />
              </el-select>
            </el-form-item>
          </template>
        </el-table-column>
        <el-table-column label="下游字段" min-width="150">
          <template #default="{ row, $index }">
            <el-form-item
                :prop="'columnList.' + $index + '.targetColumn'"
                :rules="[
                {
                  required: true,
                  message: '请输入下游字段',
                  trigger: 'blur',
                },
              ]"
                label-width="0"
                class="no-margin-form-item"
            >
              <el-input
                  v-model="row.targetColumn"
                  placeholder="请输入下游字段名"
              />
            </el-form-item>
          </template>
        </el-table-column>
        <el-table-column label="转换规则" width="180">
          <template #default="{ row, $index }">
            <el-form-item
                :prop="'columnList.' + $index + '.transformRule'"
                :rules="[
                {
                  required: true,
                  message: '请选择转换规则',
                  trigger: 'change',
                },
              ]"
                label-width="0"
                class="no-margin-form-item"
            >
              <el-select
                  v-model="row.transformRule"
                  placeholder="请选择转换规则"
                  class="full-width-select"
              >
                <el-option
                    v-for="dict in toValue(dicts.mdm_push_column_mapping_transform_rule)"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </template>
        </el-table-column>
        <el-table-column label="默认值" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.defaultValue" placeholder="请输入默认值" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ $index }">
            <el-button link type="danger" @click="handleDeleteMapping"
            >删除</el-button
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
      <div class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" :loading="btnLoading" @click="confirmDialog"
        >确定</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {
  ref,
  reactive,
  toRefs,
  getCurrentInstance,
  toValue,
  computed,
  watch,
  onMounted,
} from "vue";
import { listModel } from "@/api/mdm/model/model";
import { listByModelId } from "@/api/mdm/model/column";
import { getPush, addPush, updatePush } from "@/api/mdm/push/push";

const { proxy } = getCurrentInstance();

const dicts = proxy.useDict(
    "dmd_push_scope",
    "dmd_push_mode",
    "dmd_push_http_method",
    "dmd_push_retry_out_type",
    "dmd_push_transform_rule",
    "mdm_push_column_mapping_transform_rule",
    "dp_model_status"
);

const props = defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: "新增主数据推送" },
  row: { type: Object, default: () => ({}) },
  simpleMode: { type: Boolean, default: false },
});

const emit = defineEmits(["update:visible", "confirm"]);

const pushRef = ref(null);
const modelList = ref([]);
const columnList = ref([]);
const selectedModelId = ref(null);
const btnLoading = ref(false);

/**
 * 获取默认表单数据
 * @returns {Object} 包含所有默认值的表单对象
 */
function getDefaultForm() {
  return {
    id: null,
    modelId: null,
    modelCode: null,
    name: null,
    pushScope: "1",
    pushMode: "1",
    receiverUrl: null,
    httpMethod: "POST",
    timeOut: 30,
    authType: "1",
    authToken: null,
    failRetryFlag: "1",
    failRetryTimes: 3,
    failRetryInterval: 5,
    failRetryOutType: null,
    description: null,
    validFlag: true,
    columnList: [],
  };
}

const data = reactive({
  form: getDefaultForm(),
  rules: {
    name: [
      { required: true, message: "请输入下游系统", trigger: ["blur", "submit"] },
      {
        validator: (rule, val, callback) => {
          const trimVal = val ? val.trim() : "";
          if (trimVal === "") callback(new Error("请输入下游系统"));
          else callback();
        },
        trigger: ["blur", "submit"]
      }
    ],
    modelId: [
      { required: true, message: "请选择主数据对象", trigger: "change" },
    ],
    receiverUrl: [
      { required: true, message: "请输入下游接收地址", trigger: ["blur", "submit"] },
      {
        pattern: /^(https?):\/\/([a-zA-Z0-9_\-.]+|\d{1,3}\.\d{1,3}\.\d{1,3})(:\d{1,5})?(\/[a-zA-Z0-9_\/\-&?=.]*)?$/,
        message: "请输入有效的URL，以http/https开头，支持带端口",
        trigger: ["blur", "submit"]
      }
    ],
    httpMethod: [
      { required: true, message: "请选择请求方式", trigger: "change" },
    ],
    // 新增：authToken 条件必填
    authToken: [
      {
        validator: (rule, value, callback) => {
          // 认证方式为Token(1)时必须填写
          if (data.form.authType === "1") {
            const tokenVal = value ? value.trim() : "";
            if (tokenVal === "") {
              return callback(new Error("选择Token认证时，请填写Token"));
            }
          }
          callback();
        },
        trigger: "submit"
      }
    ]
  },
});

const { form } = toRefs(data);

const rules = computed(() => {
  if (props.simpleMode) {
    return {};
  }
  return data.rules;
});

const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

// 下游系统名称去空格（和之前统一极简写法，不赋值不渲染冲突）
const trimName = () => {
  if (data.form.name) data.form.name.trim();
};

watch(
    () => [props.row, props.visible],
    async ([newRow, newVisible]) => {
      if (newVisible && newRow && newRow.id) {
        try {
          const res = await getPush(newRow.id);
          const fullData = res.data;
          data.form = {
            ...fullData,
            columnList: fullData.columnList || [],
          };
          if (fullData.modelId) {
            selectedModelId.value = fullData.modelId;
            await loadColumnList(fullData.modelId);
            data.form.columnList.forEach((item) => {
              if (item.sourceColumn && columnList.value.length > 0) {
                const field = columnList.value.find(
                    (f) => f.engName === item.sourceColumn
                );
                if (field) {
                  item.columnId = field.id;
                }
              }
            });
          }
        } catch (error) {
          console.error("获取推送详情失败", error);
        }
      }
    },
    { immediate: true, deep: true }
);

/**
 * 加载模型列表数据
 */
async function loadModelList() {
  try {
    const res = await listModel({
      pageNum: 1,
      pageSize: 1000,
      orderByColumn: "create_time",
      isAsc: "descending",
      status: 3,
    });
    modelList.value = res.data?.rows || res.data || [];
  } catch (error) {
    console.error("加载模型列表失败", error);
  }
}

/**
 * 根据模型ID加载字段列表
 * @param {string|number} modelId - 模型ID
 */
async function loadColumnList(modelId) {
  if (!modelId) {
    columnList.value = [];
    return;
  }
  try {
    const res = await listByModelId(modelId);
    columnList.value = res.data || [];
  } catch (error) {
    console.error("加载字段列表失败", error);
  }
}

/**
 * 处理主数据对象选择变化
 * @param {string|number} modelId - 选中的模型ID
 */
function handleModelChange(modelId) {
  const selectedModel = modelList.value.find((item) => item.id === modelId);
  if (selectedModel) {
    data.form.modelId = modelId;
    data.form.modelCode = selectedModel.code;
  }
  loadColumnList(modelId);
}

/**
 * 添加新的字段映射行
 */
function handleAddMapping() {
  data.form.columnList.push({
    pushFlag: "1",
    columnId: null,
    sourceColumn: "",
    targetColumn: "",
    transformRule: "1",
    defaultValue: "",
    sortOrder: data.form.columnList.length + 1,
    validFlag: true,
  });
}

/**
 * 删除指定索引的字段映射
 * @param {number} index - 要删除的映射项索引
 */
function handleDeleteMapping(index) {
  data.form.columnList.splice(index, 1);
  data.form.columnList.forEach((item, idx) => {
    item.sortOrder = idx + 1;
  });
}

/**
 * 处理qData字段选择变化
 * @param {Object} row - 当前行数据
 */
function handleColumnChange(row) {
  const selectedField = columnList.value.find(
      (field) => field.id === row.columnId
  );
  if (selectedField) {
    row.sourceColumn = selectedField.engName;
  }
}

/**
 * 重置表单和相关状态
 */
function reset() {
  data.form = getDefaultForm();
  selectedModelId.value = null;
  columnList.value = [];
  btnLoading.value = false;
  if (pushRef.value) {
    pushRef.value.resetFields();
  }
}

/**
 * 关闭对话框
 */
function closeDialog() {
  emit("update:visible", false);
}

/**
 * 保存推送配置
 */
async function savePush() {
  data.form.columnList.forEach((item, idx) => {
    item.sortOrder = idx + 1;
  });
  btnLoading.value = true;
  try {
    if (data.form.id != null) {
      await updatePush(data.form);
      proxy.$modal.msgSuccess("配置成功");
    } else {
      await addPush(data.form);
      proxy.$modal.msgSuccess("新增成功");
    }
    emit("confirm", data.form);
    closeDialog();
  } catch (error) {
    console.error("保存失败", error);
  } finally {
    btnLoading.value = false;
  }
}

/**
 * 确认对话框操作，进行表单验证并保存
 */
async function confirmDialog() {
  // 前置校验：字段映射不能为空（md需求）
  if (!data.form.columnList || data.form.columnList.length === 0) {
    proxy.$modal.msgWarning("请至少添加一条字段映射");
    return;
  }

  if (props.simpleMode) {
    await savePush();
  } else {
    pushRef.value?.validate(async (valid) => {
      if (valid) {
        await savePush();
      }
    });
  }
}

/**
 * 组件挂载时初始化数据
 */
onMounted(() => {
  loadModelList();
});
</script>

<style scoped lang="less">
.section-title-basic {
  margin: 0;
}

.section-title-rest,
.section-title-retry,
.section-title-mapping {
  margin: var(--qt-space-2) 0 var(--qt-space-2) 0;
}

.full-width-input,
.full-width-select {
  width: 100%;
}

.add-mapping-button {
  margin-top: -5px;
  width: 100px;
}

.full-width-table {
  width: 100%;
}

.no-margin-form-item {
  margin-bottom: 0;
}
</style>
