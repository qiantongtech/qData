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
<!-- 修改字段属性 -->
<template>
  <el-dialog
    v-model="localVisible"
    draggable
    class="large-dialog field-attribute-dialog"
    width="980px"
    destroy-on-close
    @close="closeDialog"
  >
    <template #header="{ close, titleId, titleClass }">
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{
          info
            ? "查看字段详情"
            : props.row && props.row.index !== undefined
            ? "修改字段属性"
            : "新增字段属性"
        }}
      </span>
    </template>
    <el-form
      ref="dpModelRefs"
      :model="form"
      :rules="rules"
      label-width="110px"
      @submit.prevent
      class="column-form"
      :disabled="info"
    >
      <el-form-item label="中文名称" prop="cnName">
        <el-input
          v-if="!info"
          v-model="form.cnName"
          placeholder="请输入中文名称"
        />
        <div v-else class="form-readonly">{{ form.cnName || "-" }}</div>
      </el-form-item>
      <el-form-item label="英文名称" prop="engName">
        <el-input
          v-if="!info"
          v-model="form.engName"
          placeholder="请输入英文名称"
          @input="convertToUpperCase('engName', form.engName)"
        />
        <div v-else class="form-readonly">{{ form.engName || "-" }}</div>
      </el-form-item>
      <el-form-item label="数据类型" prop="columnType">
        <el-select
          v-if="!info"
          v-model="form.columnType"
          placeholder="请选择数据类型"
          :disabled="form.dataElemFlag === '1' && form.dataElemId"
          @change="handleColumnTypeChange"
        >
          <el-option
            v-for="dict in column_type"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          ></el-option>
        </el-select>
        <qt-dict-tag
          class="form-readonly"
          v-else
          :options="column_type"
          :value="form.columnType"
        />
      </el-form-item>
      <el-form-item
        label="属性长度"
        prop="columnLength"
        :rules="
          !defaultColumnLength || info
            ? []
            : [
                {
                  required: true,
                  message: '请输入属性长度',
                  trigger: 'change',
                },
              ]
        "
      >
        <el-input-number
          v-if="!info"
          :step="1"
          step-strictly
          v-model="form.columnLength"
          style="width: 100%"
          controls-position="right"
          :min="1"
          :max="9999999999"
          placeholder="请输入属性长度"
          @change="handleColumnLengthChange"
        />
        <div v-else class="form-readonly">{{ form.columnLength || "-" }}</div>
      </el-form-item>
      <el-form-item label="小数位数" prop="columnScale">
        <el-input-number
          v-if="!info"
          :step="1"
          :disabled="
            form.columnType !== 'DECIMAL' &&
            form.columnType !== 'NUMBER' &&
            form.columnType !== 'NUMERIC' &&
            form.columnType !== 'FLOAT' &&
            form.columnType !== 'DOUBLE'
          "
          step-strictly
          v-model="form.columnScale"
          style="width: 100%"
          controls-position="right"
          :min="0"
          :max="9999999999"
          placeholder="请输入小数长度"
        />
        <div v-else class="form-readonly">{{ form.columnScale || "-" }}</div>
      </el-form-item>

      <el-form-item label="标准数据元状态" prop="dataElemFlag">
        <el-radio-group
          v-if="!info"
          v-model="form.dataElemFlag"
          @change="handleDataElemFlagChange"
        >
          <el-radio :value="'0'">禁用</el-radio>
          <el-radio :value="'1'" :disabled="form.codeFlag === '1'">启用</el-radio>
        </el-radio-group>
        <div v-else class="form-readonly">
          {{ form.dataElemFlag === "1" ? "启用" : "禁用" }}
        </div>
      </el-form-item>

      <el-form-item
        label="标准数据元"
        prop="dataElemId"
        v-if="form.dataElemFlag == 1"
      >
        <el-select
          v-if="!info"
          v-model="form.dataElemId"
          placeholder="请选择标准数据元"
          @change="handleDatasourceChange"
          filterable
          clearable
          style="width: 100%"
          :disabled="form.dataElemFlag === '0'"
        >
          <el-option
            v-for="dict in DpData"
            :key="dict.id"
            :label="dict.name"
            :value="dict.id"
          ></el-option>
        </el-select>
        <div v-else class="form-readonly">{{ form.dataElemName || "-" }}</div>
      </el-form-item>
      <el-form-item label="默认值" prop="defaultValue" class="has-msg">
        <el-select
          v-if="!info && form.dataElemFlag == '1' && form.dataElemId"
          v-model="form.defaultValue"
          placeholder="请选择默认值"
          clearable
          style="width: 100%"
        >
          <el-option
            v-for="item in dataElemCodeList"
            :key="item.codeValue"
            :label="item.codeValue"
            :value="'\'' + String(item.codeValue).replaceAll('\'', '\'\'') + '\''"
          ></el-option>
        </el-select>
        <el-input
          v-else-if="!info"
          v-model="form.defaultValue"
          :placeholder="integerDefaultRange ? '请输入整数' : isNumericColumn ? '请输入数字' : '请输入默认值'"
        />
        <span
          v-if="!info && !defaultValueError && ['CHAR', 'VARCHAR', 'VARCHAR2', 'TEXT'].includes(normalizedColumnType)"
          class="msg"
        >
          文本字段默认值必须加单引号，例如 'Y'。
        </span>
        <div v-if="info" class="form-readonly">
          {{ form.defaultValue || "-" }}
        </div>
      </el-form-item>
      <div v-if="form.dataElemId" class="row-full">
        <el-table
          :data="dataElemCodeList"
          style="width: 100%"
          v-loading="dataElemLoading"
        >
          <el-table-column label="源数据值" min-width="150">
            <template #default>
              {{ selectedDataElem?.engName }}
            </template>
          </el-table-column>
          <el-table-column
            label="标准字典值"
            prop="codeValue"
            min-width="150"
          ></el-table-column>
          <el-table-column
            label="字典翻译值"
            prop="codeName"
            min-width="150"
          ></el-table-column>
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
      </div>

      <el-form-item label="编码规则状态" prop="codeFlag">
        <el-radio-group
          v-model="form.codeFlag"
          @change="handleCodeFlagChange"
          v-if="!info"
        >
          <el-radio :value="'0'">禁用</el-radio>
          <el-radio :value="'1'" :disabled="form.dataElemFlag === '1'">启用</el-radio>
        </el-radio-group>
        <div v-else class="form-readonly">
          {{ form.codeFlag === "1" ? "启用" : "禁用" }}
        </div>
      </el-form-item>
      <el-form-item
        v-if="form.codeFlag === '1'"
        label="编码规则"
        prop="codeGenType"
      >
        <el-radio-group v-if="!info" v-model="form.codeGenType">
          <el-radio :value="'1'">默认自动生成</el-radio>
          <el-radio :value="'2'" disabled>手工录入</el-radio>
        </el-radio-group>
        <qt-dict-tag
          v-else
          :options="mdm_model_column_code_gen_type"
          :value="form.codeGenType"
        />
      </el-form-item>

      <el-form-item
        v-if="form.codeFlag === '1'"
        label="固定前缀"
        prop="codeFixedPrefix"
      >
        <el-input
          v-if="!info"
          v-model="form.codeFixedPrefix"
          placeholder="请输入固定前缀"
        />
        <div v-else class="form-readonly">
          {{ form.codeFixedPrefix || "-" }}
        </div>
      </el-form-item>

      <el-form-item
        v-if="form.codeFlag === '1'"
        label="日期段"
        prop="codeDateFormat"
      >
        <el-select
          v-if="!info"
          v-model="form.codeDateFormat"
          placeholder="请选择日期段"
          clearable
        >
          <el-option value="">不使用日期</el-option>
          <el-option
            v-for="dict in mdm_model_column_code_date_format"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
        <qt-dict-tag
          v-else
          :options="mdm_model_column_code_date_format"
          :value="form.codeDateFormat"
        />
      </el-form-item>

      <el-form-item
        v-if="form.codeFlag === '1'"
        label="流水号"
        prop="codeSerialLength"
      >
        <el-input-number
          v-if="!info"
          v-model="form.codeSerialLength"
          :min="1"
          :max="20"
          :precision="0"
          placeholder="位数"
          style="width: 100%"
        />
        <div v-else class="form-readonly">
          {{ form.codeSerialLength || "-" }}
        </div>
      </el-form-item>
      <el-form-item
        v-if="form.codeFlag === '1'"
        label="流水号重置类型"
        prop="codeRestType"
      >
        <el-select
          v-if="!info"
          v-model="form.codeRestType"
          placeholder="请选择重置类型"
        >
          <el-option
            v-for="dict in mdm_model_column_code_time"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          ></el-option>
        </el-select>
        <qt-dict-tag
          v-else
          :options="mdm_model_column_code_time"
          :value="form.codeRestType"
        />
      </el-form-item>

      <el-form-item
        v-if="form.codeFlag === '1'"
        label="编码预览"
        class="row-full"
      >
        <el-input
          :model-value="codePreviewValue"
          readonly
        >
          <template #append v-if="!info">
            <el-button
              type="primary"
              @click="refreshCodePreview"
              class="qt-btn-theme"
            >
              刷新
              <i class="el-icon-time el-icon--right"></i>
            </el-button>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item label="是否主键" prop="pkFlag">
        <el-radio-group
          v-if="!info"
          v-model="form.pkFlag"
          @change="handlePkFlagChange"
        >
          <el-radio
            v-for="dict in sys_is_or_not"
            :key="dict.value"
            :value="dict.value"
            >{{ dict.label }}</el-radio
          >
        </el-radio-group>
        <div v-else class="form-readonly">
          {{ form.pkFlag === "1" ? "是" : "否" }}
        </div>
      </el-form-item>
      <el-form-item label="是否必填" prop="nullableFlag">
        <el-radio-group
          v-if="!info"
          v-model="form.nullableFlag"
          :disabled="form.pkFlag == 1"
        >
          <el-radio
            v-for="dict in sys_is_or_not"
            :key="dict.value"
            :value="dict.value"
            >{{ dict.label }}</el-radio
          >
        </el-radio-group>
        <div v-else class="form-readonly">
          {{ form.nullableFlag === "1" ? "是" : "否" }}
        </div>
      </el-form-item>
      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-if="!info"
          v-model="form.description"
          type="textarea"
          maxlength="500个字符"
          show-word-limit
          placeholder="请输入描述"
          :rows="3"
        />
        <div v-else class="form-readonly textarea">
          {{ form.description || "-" }}
        </div>
      </el-form-item>
      <el-form-item label="创建人" prop="createBy" v-if="info">
        <div class="form-readonly">
          {{ form.createBy }}
        </div>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime" v-if="info">
        <div class="form-readonly">
          {{ parseTime(form.createTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
        </div>
      </el-form-item>
      <el-form-item label="更新人" prop="createBy" v-if="info">
        <div class="form-readonly">
          {{ form.updateBy }}
        </div>
      </el-form-item>
      <el-form-item label="更新时间" prop="updateTime" v-if="info">
        <div class="form-readonly">
          {{ parseTime(form.updateTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">{{ info ? "关闭" : "取消" }}</el-button>
        <el-button
          v-if="!info"
          type="primary"
          :loading="submitLoading"
          @click="confirmDialog"
        >
          确认
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {
  getDpDataElemList,
  listDpDataElemCode,
} from "@/api/dp/dataElem/dataElem";
import { getDefaultLengthAndScale } from "@/utils/dm/utils";

const { proxy } = getCurrentInstance();
const {
  column_type,
  sys_is_or_not,
  dp_model_column_nullable_flag,
  mdm_model_column_code_gen_type,
  mdm_model_column_code_date_format,
  mdm_model_column_code_time,
} = proxy.useDict(
  "column_type",
  "sys_is_or_not",
  "dp_model_column_nullable_flag",
  "mdm_model_column_code_gen_type",
  "mdm_model_column_code_date_format",
  "mdm_model_column_code_time"
);

const props = defineProps({
  // 弹窗显示控制
  visible: { type: Boolean, default: true },
  // 部门选项列表（暂未使用）
  deptOptions: { type: Array, default: () => [] },
  // 列类型字典（与全局字典重复，保留用于兼容）
  column_type: { type: Array, default: () => [] },
  // 用户列表（暂未使用）
  userList: { type: Array, default: () => [] },
  // 部门列表（暂未使用）
  deptList: { type: Array, default: () => [] },
  // 编辑模式下传入的行数据对象
  row: { type: Object, default: () => ({}) },
  // 所属模型数据对象
  data: { type: Object, default: () => {} },
  // 提交按钮加载状态
  submitLoading: { type: Boolean, default: false },
  // 确认后是否自动关闭弹窗
  autoClose: { type: Boolean, default: true },
  // 是否是详情模式
  info: { type: Boolean, default: false },
});

// Emits定义 - 组件触发的事件
const emit = defineEmits(["update:dialogFormVisible", "confirm"]);

// 表单数据 - 响应式数据对象
const form = ref({
  id: "",
  dataElemId: "",
  dataElemName: "",
  dataElemFlag: "0",
  cnName: "",
  engName: "",
  columnType: "",
  columnLength: null,
  pkFlag: "",
  authorityDept: null,
  modelComment: "",
  nullableFlag: "",
  defaultValue: "",
  columnScale: "",
  codeFlag: "0",
  codeGenType: "1",
  codeFixedPrefix: "",
  codeDateFormat: "",
  codeSerialLength: 4,
  codeRestType: "1",
  presetFlag: "0",
  validFlag: true,
  description: "",
  updatorId: null,
  creatorId: null,
  createBy: "",
  createTime: "",
  updateBy: "",
  updateTime: "",
  remark: "",
  params: {},
  modelId: null,
  modelCode: "",
  sortOrder: 0,
});
const rules = ref({
  cnName: [{ required: true, message: "中文名称不能为空", trigger: "blur" }],
  engName: [
    { required: true, message: "英文名称不能为空", trigger: "blur" },
    {
      pattern: /^[A-Za-z][A-Za-z0-9_]*$/,
      message: "表名只能包含字母、数字和下划线，且必须以字母开头",
      trigger: "blur",
    },
  ],
  // 数据类型必填
  columnType: [
    { required: true, message: "数据类型不能为空", trigger: "blur" },
  ],
  defaultValue: [
    {
      validator: (rule, value, callback) => {
        const error = getDefaultValueError(value);
        defaultValueError.value = Boolean(error);
        callback(error ? new Error(error) : undefined);
      },
      trigger: ["blur", "change"],
    },
  ],
});

// 弹窗显示状态（双向绑定）
const localVisible = computed({
  // 读取：返回props.visible
  get() {
    return props.visible;
  },
  // 写入：触发update事件实现v-model双向绑定
  set(value) {
    emit("update:dialogFormVisible", value);
  },
});

let title = ref(); // 弹窗标题
let isAddMode = ref(false); // 是否新增模式
let DpData = ref([]); // 数据元列表
let dataElemCodeList = ref([]); // 数据元代码映射列表
let codePreviewValue = ref("-"); // 编码预览值
let dataElemLoading = ref(false); // 数据元代码加载状态
let defaultValueError = ref(false); // 默认值校验错误状态

const integerRanges = {
  TINYINT: [-128n, 127n],
  INTEGER: [-2147483648n, 2147483647n],
  BIGINT: [-9223372036854775808n, 9223372036854775807n],
};
const normalizedColumnType = computed(() => form.value.columnType?.trim().toUpperCase());
const integerDefaultRange = computed(() => {
  const type = normalizedColumnType.value;
  return integerRanges[type === "INT" ? "INTEGER" : type];
});
const isNumericColumn = computed(() =>
  Boolean(integerDefaultRange.value) ||
  ["DECIMAL", "NUMERIC", "FLOAT", "DOUBLE", "NUMBER"].includes(normalizedColumnType.value)
);

function getDefaultValueError(value) {
  const input = String(value ?? "").trim();
  if (!input || (isNumericColumn.value && /^NULL$/i.test(input))) {
    return;
  }
  const literal = input.replace(/^'((?:[^']|'')*)'$/, (_, text) => text.replaceAll("''", "'"));
  if (integerDefaultRange.value) {
    if (!/^[+-]?[0-9]+$/.test(literal)) {
      return "默认值必须是整数";
    }
    const number = BigInt(literal);
    const [min, max] = integerDefaultRange.value;
    if (number < min || number > max) {
      return `默认值必须在 ${min} 到 ${max} 之间`;
    }
  } else if (isNumericColumn.value && !/^[+-]?(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?$/.test(literal)) {
    return "默认值必须是数字";
  }
  const length = isNumericColumn.value && !integerDefaultRange.value
    ? literal.replace(".", "").length
    : literal.length;
  if (form.value.columnLength != null && length > form.value.columnLength) {
    return `默认值长度不能超过属性长度${form.value.columnLength}`;
  }
}

const defaultColumnLength = computed(() => {
  const type = normalizedColumnType.value;
  return getDefaultLengthAndScale(type === "VARCHAR2" ? "VARCHAR" : type).columnLength;
});

const selectedDataElem = computed(() => {
  return DpData.value.find((item) => item.id === form.value.dataElemId);
});
//生成编码预览   组合规则：固定前缀 + 日期段 + 流水号
const generateCodePreview = () => {
  if (form.value.codeFlag !== "1") {
    codePreviewValue.value = "-";
    return;
  }
  const parts = [];
  // 1. 添加固定前缀
  if (form.value.codeFixedPrefix) {
    parts.push(form.value.codeFixedPrefix);
  }
  // 2. 添加日期段（根据格式选择）
  if (form.value.codeDateFormat) {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");
    if (form.value.codeDateFormat === "yyyy") {
      parts.push(year);
    } else if (form.value.codeDateFormat === "yyyyMM") {
      parts.push(year + month);
    } else if (form.value.codeDateFormat === "yyyyMMdd") {
      parts.push(year + month + day);
    }
  }
  // 3. 添加流水号（用1填充示例）
  if (form.value.codeSerialLength) {
    parts.push("1".padStart(form.value.codeSerialLength, "0"));
  }
  // 拼接各部分
  codePreviewValue.value = parts.join("-") || "-";
};

// 主键标识变化处理当设为主键时，自动设置为必填
const handlePkFlagChange = (value) => {
  if (value == 1) {
    form.value.nullableFlag = "1";
  }
};

// 标准数据元状态变化处理  启用时禁用编码规则状态
const handleDataElemFlagChange = (value) => {
  // 状态改变时清空默认值
  form.value.defaultValue = null;
  if (value === "1") {
    form.value.codeFlag = "0";
    form.value.codeGenType = "1";
    form.value.codeFixedPrefix = "";
    form.value.codeDateFormat = "";
    form.value.codeSerialLength = 4;
    form.value.codeRestType = "1";
    codePreviewValue.value = "-";
  } else {
    // 禁用标准数据元时，清空标准数据元和表格数据
    form.value.dataElemId = null;
    form.value.dataElemName = "";
    loadDataElemCodeList(null);
  }
};

// 编码规则状态变化处理  禁用时重置所有编码相关修改，启用时禁用标准数据元状态
const handleCodeFlagChange = (value) => {
  if (value === "1") {
    form.value.dataElemFlag = "0";
  }
  if (value === "0") {
    form.value.codeGenType = "1";
    form.value.codeFixedPrefix = "";
    form.value.codeDateFormat = "";
    form.value.codeSerialLength = 4;
    form.value.codeRestType = "1";
    codePreviewValue.value = "-";
  }
};

// 获取数据元列表
const getDpDataElem = async () => {
  try {
    const response = await getDpDataElemList({ type: "2" });
    DpData.value = response.data;
  } catch (error) {
    console.error("请求失败:", error);
  }
};

// 加载数据元代码映射列表
const loadDataElemCodeList = async (dataElemId) => {
  dataElemCodeList.value = [];
  if (!dataElemId) {
    dataElemLoading.value = false;
    return;
  }
  dataElemLoading.value = true;
  try {
    const response = await listDpDataElemCode({ dataElemId, pageSize: -1 });
    if (form.value.dataElemId === dataElemId) {
      dataElemCodeList.value = response.data?.rows || response.data || [];
    }
  } catch {
    // 请求错误由统一拦截器显示。
  } finally {
    if (form.value.dataElemId === dataElemId) {
      dataElemLoading.value = false;
    }
  }
};

// 数据元选择变化处理
const handleDatasourceChange = (value) => {
  // 选择变化时清空默认值
  form.value.defaultValue = "";
  if (value) {
    const selected = DpData.value.find((item) => item.id === value);
    form.value.dataElemName = selected ? selected.name : "";
    // 选择标准数据元时，设置数据类型为 VARCHAR2
    if (form.value.columnType !== "VARCHAR2") {
      form.value.columnType = "VARCHAR2";
      handleColumnTypeChange();
    }
  } else {
    form.value.dataElemName = "";
  }
  loadDataElemCodeList(value);
};

// 刷新编码预览
const refreshCodePreview = () => {
  generateCodePreview();
};

// 监听器 - 编码规则修改变化时自动更新预览
watch(
  () => [
    form.value.codeFlag,
    form.value.codeFixedPrefix,
    form.value.codeDateFormat,
    form.value.codeSerialLength,
  ],
  () => {
    generateCodePreview();
  },
  { immediate: true }
);

// 字段长度变化时，重新验证默认值
const handleColumnLengthChange = () => {
  if (form.value.defaultValue) {
    proxy.$refs["dpModelRefs"]?.validateField("defaultValue", () => {});
  }
};

const handleColumnTypeChange = () => {
  form.value.columnLength = defaultColumnLength.value;
  handleColumnLengthChange();
};

function getColumnConfigurationError() {
  const {
    dataElemFlag, dataElemId, codeFlag, codeGenType, columnType,
    columnLength, codeSerialLength,
  } = form.value;
  if (dataElemFlag === "1" && codeFlag === "1") {
    return "标准数据元和编码规则只能启用一个，请关闭其中一项。";
  }
  if (dataElemFlag === "1" && !dataElemId) {
    return "启用标准数据元时，请选择标准数据元。";
  }
  if (codeFlag === "1" && codeGenType === "1") {
    const type = columnType?.trim().toUpperCase();
    if (!["CHAR", "VARCHAR", "VARCHAR2", "TEXT"].includes(type)) {
      return "自动生成的编码需要保存到文本字段，请修改数据类型。";
    }
    if (!Number.isInteger(codeSerialLength) || codeSerialLength < 1 || codeSerialLength > 20) {
      return "流水号位数应为 1 到 20 的整数，请修改流水号位数。";
    }
    const requiredLength = codePreviewValue.value.length;
    if (columnLength == null ? type !== "TEXT" : columnLength < requiredLength) {
      return `当前编码需要至少 ${requiredLength} 个字符，请增大属性长度或缩短编码规则。`;
    }
  }
  if (dataElemFlag === "1" && dataElemId) {
    const requiredLength = dataElemCodeList.value.reduce(
      (length, item) => Math.max(length, String(item.codeValue ?? "").length),
      1
    );
    if (columnLength == null || columnLength < requiredLength) {
      return `标准数据元的字典值需要至少 ${requiredLength} 个字符，请增大属性长度。`;
    }
  }
}

// 关闭弹窗 - 重置表单和状态
const closeDialog = () => {
  proxy.resetForm("dpModelRefs");
  localVisible.value = false;
  defaultValueError.value = false;
  // 重置表单数据
  form.value = {
    id: "",
    dataElemId: "",
    dataElemName: "",
    dataElemFlag: "0",
    cnName: "",
    engName: "",
    columnType: "",
    columnLength: null,
    pkFlag: "",
    authorityDept: null,
    modelComment: "",
    nullableFlag: "",
    defaultValue: "",
    columnScale: "",
    codeFlag: "0",
    codeGenType: "1",
    codeFixedPrefix: "",
    codeDateFormat: "",
    codeSerialLength: 4,
    codeRestType: "1",
    presetFlag: "0",
    validFlag: true,
    description: "",
    updatorId: null,
    creatorId: null,
    createBy: "",
    createTime: "",
    updateBy: "",
    updateTime: "",
    remark: "",
    params: {},
    modelId: null,
    modelCode: "",
    sortOrder: 0,
  };
  dataElemCodeList.value = [];
};

// 英文名称转大写
const convertToUpperCase = (key, value) => {
  const uppercasedValue = value.replace(/[a-z]/g, (char) => char.toUpperCase());
  form.value[key] = uppercasedValue;
};

// 确认提交 - 表单验证通过后触发confirm事件
const confirmDialog = () => {
  const error = getColumnConfigurationError();
  if (error) {
    proxy.$modal.alertWarning(error);
    return;
  }
  proxy.$refs["dpModelRefs"].validate((valid) => {
    if (valid) {
      emit("confirm", form.value);
      if (props.autoClose) {
        closeDialog();
      }
    } else {
      console.log("表单验证失败");
    }
  });
};

// 监听器 - 弹窗显示变化时初始化数据
watch(
  () => props.visible,
  (newVal) => {
    console.log("Object.keys(props.row).length === 0", props.row.index);
    if (newVal) {
      // 打开弹窗时加载数据元列表
      getDpDataElem();
      // 判断是编辑模式还是新增模式（通过row.index是否存在判断）
      if (props.row && props.row.index !== undefined) {
        // 编辑模式：填充表单数据
        title.value = "编辑表字段";
        Object.assign(form.value, props.row, {
          codeFlag: String(props.row.codeFlag ?? "0"),
          dataElemFlag: String(props.row.dataElemFlag ?? (props.row.dataElemId ? "1" : "0")),
          codeGenType: String(props.row.codeGenType ?? "1"),
          codeSerialLength: Number(props.row.codeSerialLength ?? 4),
        });
        form.value.authorityDept = Number(form.value.authorityDept);
        // 编辑时有数据元时，加载对应的代码列表
        if (form.value.dataElemId) {
          loadDataElemCodeList(form.value.dataElemId);
          // 使用nextTick确保DpData加载完成后设置dataElemName
          nextTick(() => {
            const selected = DpData.value.find(
              (item) => item.id === form.value.dataElemId
            );
            if (selected) {
              form.value.dataElemName = selected.name;
            }
          });
        }
      } else {
        // 新增模式：初始化表单默认值
        title.value = "新增表字段";
        form.value = {
          id: "",
          dataElemId: "",
          dataElemName: "",
          dataElemFlag: "0",
          cnName: "",
          engName: "",
          columnType: "",
          columnLength: null,
          pkFlag: "0",
          authorityDept: null,
          modelComment: "",
          nullableFlag: "0",
          defaultValue: "",
          columnScale: "",
          modelId: props.data?.id,
          codeFlag: "0",
          codeGenType: "1",
          codeFixedPrefix: "",
          codeDateFormat: "",
          codeSerialLength: 4,
          codeRestType: "1",
          presetFlag: "0",
          validFlag: true,
          description: "",
          updatorId: null,
          creatorId: null,
          createBy: "",
          createTime: "",
          updateBy: "",
          updateTime: "",
          remark: "",
          params: {},
          modelCode: "",
          sortOrder: 0,
        };
      }
    }
  },
  { immediate: true }
);
</script>

<style scoped lang="less">
:global(.el-dialog.field-attribute-dialog .el-dialog__footer) {
  padding-block: 15px;
}

.column-form {
  .has-msg {
    position: relative;
    margin-bottom: 6px !important;
  }
}
</style>
