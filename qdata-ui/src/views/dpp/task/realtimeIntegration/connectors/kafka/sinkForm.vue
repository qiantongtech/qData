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
  <el-form
    ref="formRef"
    :model="config"
    :disabled="readonly"
    label-width="130px"
    class="column-form"
    @submit.prevent
  >
    <div class="h2-titles row-full">目标源配置</div>
    <el-form-item label="数据目标类型">
      <QtDictTag
        :value="dataCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item label="数据目标库">
      <QtDictTag
        :value="dataTypeLabel"
        :type="dataTypeTagColor"
        :datasource-type="currentDatasourceType"
      />
    </el-form-item>
    <qt-form-item
      label="目标数据源"
      prop="datasourceId"
      :rules="rules.datasourceId"
      tip="消息没有表结构，写入字段即字段映射后的上游字段。"
    >
      <datasource-select
        v-bind="bind('datasourceId')"
        :options="datasource.options"
        :loading="datasource.loading"
        placeholder="请选择目标数据源"
        @change="handleDatasourceChange"
      />
    </qt-form-item>

    <div class="h2-titles row-full">目标对象配置</div>
    <el-form-item label="主题" prop="topic" :rules="rules.topic">
      <el-select
        v-bind="bind('topic')"
        filterable
        allow-create
        default-first-option
        placeholder="请选择主题"
      >
        <el-option
          v-for="item in topicOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>
    <qt-form-item
      label="键取值列"
      tip="从上游字段中选择作为消息 Key 的列，不选则整条消息不设 Key。"
    >
      <div class="flex items-center w100">
        <el-input
          :model-value="keyColumnsText"
          readonly
          placeholder="请配置键取值列"
          class="form-item-fill"
        />
        <el-button
          type="primary"
          class="qt-btn-theme"
          icon="Setting"
          :disabled="!fieldNames.length"
          @click="handleOpenKeyDialog"
        >
          配置
        </el-button>
      </div>
    </qt-form-item>
    <el-form-item label="写入模式" prop="format" :rules="rules.format">
      <el-radio-group
        :model-value="config.format"
        @update:model-value="changeFormat"
      >
        <el-radio value="text">text</el-radio>
        <el-radio value="json">json</el-radio>
      </el-radio-group>
    </el-form-item>
    <qt-form-item
      v-if="config.format === 'text'"
      label="分隔符"
      prop="field_delimiter"
      :rules="rules.field_delimiter"
      tip="写入模式为 text 时必填，默认 \t。"
    >
      <el-input
        v-bind="bind('field_delimiter')"
        placeholder="请输入分隔符，例如 \t 或 ,"
      />
    </qt-form-item>
    <el-form-item
      label="Null值替代字符串"
      prop="null_value_mode"
      :rules="rules.null_value_mode"
    >
      <el-radio-group
        :model-value="config.null_value_mode"
        @update:model-value="changeNullValueMode"
      >
        <el-radio value="null">Null</el-radio>
        <el-radio value="empty">空字符串</el-radio>
        <el-radio value="custom">自定义字符串</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item
      v-if="config.null_value_mode === 'custom'"
      label="自定义字符串"
      prop="null_value_string"
      :rules="rules.null_value_string"
    >
      <el-input
        v-bind="bind('null_value_string')"
        placeholder="请输入自定义字符串"
      />
    </el-form-item>
    <el-form-item label="写入成功确认方式">
      <el-select v-bind="bind('acks')" placeholder="请选择值写入成功确认方式">
        <el-option
          v-for="item in acksOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </el-form-item>
    <el-form-item label="单次写入大小">
      <el-select
        v-bind="bind('single_write_size')"
        placeholder="请选择单次写入大小"
      >
        <el-option
          v-for="item in sizeFactorOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </el-form-item>
    <el-form-item label="写入超时时间">
      <el-select
        v-bind="bind('write_timeout')"
        placeholder="请选择写入超时时间"
      >
        <el-option
          v-for="item in sizeFactorOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </el-form-item>

    <div class="row-full header-block">
      <div class="flex items-center gap-2 mb10">
        <span class="black-label">自定义Header</span>
        <el-button type="primary" plain icon="Plus" @click="handleAddHeader">
          添加Header头
        </el-button>
      </div>
      <el-table :data="config.custom_headers" height="250" size="small">
        <el-table-column label="header" min-width="220">
          <template #default="{ row, $index }">
            <el-input
              :model-value="row.name"
              placeholder="请输入 Header 名"
              @update:model-value="handleHeaderChange($index, 'name', $event)"
            />
          </template>
        </el-table-column>
        <el-table-column label="参数值" min-width="260">
          <template #default="{ row, $index }">
            <el-input
              :model-value="row.value"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入 Header 值"
              @update:model-value="handleHeaderChange($index, 'value', $event)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="left">
          <template #default="{ $index }">
            <el-button
              link
              type="danger"
              icon="Delete"
              @click="handleDeleteHeader($index)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table>
    </div>

    <div class="h2-titles row-full">目标写入配置</div>
    <el-form-item label="写入方式" prop="write_mode" :rules="rules.write_mode">
      <el-radio-group
        :model-value="config.write_mode"
        @update:model-value="changeWriteMode"
      >
        <el-radio value="insert">追加写入（INSERT）</el-radio>
        <el-radio value="overwrite">覆盖写入（OVERWRITE）</el-radio>
        <el-radio value="upsert">更新写入（UPSERT）</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item
      v-if="config.write_mode === 'upsert'"
      label="更新匹配键"
      prop="update_keys"
      :rules="rules.update_keys"
    >
      <qt-select
        v-bind="bind('update_keys')"
        multiple
        filterable
        placeholder="请选择更新匹配键"
      >
        <el-option
          v-for="item in fieldNames"
          :key="item"
          :label="item"
          :value="item"
        />
      </qt-select>
    </el-form-item>
    <el-form-item
      v-for="item in batchFields"
      :key="item.key"
      :label="item.label"
      :prop="item.key"
      :rules="item.rules"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind(item.key)"
          :min="item.min"
          controls-position="right"
          :placeholder="`请输入${item.label}`"
          class="unit-input__control"
        />
        <span class="unit-input__unit">{{ item.unit }}</span>
      </div>
    </el-form-item>
    <div class="row-full">
      <qt-form-item
        label="写入前执行语句"
        tip="消息队列没有可预先执行的语句，一般留空；确有需要时按目标集群的实际操作填写。"
      >
        <el-input
          v-bind="bind('pre_sql')"
          type="textarea"
          :rows="3"
          maxlength="1000个字符"
          show-word-limit
          placeholder="请输入写入前执行的语句"
        />
      </qt-form-item>
    </div>

    <div class="row-full">
      <advanced-config-table
        collapsible
        ref="advancedTableRef"
        :model-value="config.advancedConfig"
        :presets="advancedConfigPresets"
        :readonly="readonly"
        @update:model-value="update({ advancedConfig: $event })"
      />
    </div>

    <el-dialog v-model="keyDialogVisible" title="键取值列配置" width="680px">
      <el-transfer
        v-model="keyDraft"
        :data="keyTransferData"
        filterable
        filter-placeholder="请输入字段名称"
        :titles="['可选字段', '已选键取值列']"
      />
      <template #footer>
        <el-button @click="keyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmKey">确认</el-button>
      </template>
    </el-dialog>
  </el-form>
</template>

<script setup name="KafkaSinkForm">
import { computed, ref, watch } from "vue";

import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  parseDatasourceConfig,
} from "../shared/datasource.js";
import { useDatasourceOptions } from "../shared/useDatasourceOptions.js";
import { useModelForm } from "../shared/useModelForm.js";
import meta from "./meta.js";

/**
 * Kafka 输出配置: 写入字段沿用输入端字段, 消息 Key 从这些字段里选
 * @props modelValue 本端配置, 由父层持有
 * @props readonly 是否只读
 * @props upstreamFields 输入端字段, 决定键取值列与更新匹配键的可选范围
 */
const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:modelValue", "schemaChange"]);

// TODO(接口未就绪): 主题列表待接入按数据源查 Topic 的接口, 先用可手输的选择框
const topicOptions = ["ods_order", "ods_user", "ods_product"];
const acksOptions = [
  { label: "主副本写入成功", value: "leader" },
  { label: "所有副本写入成功", value: "all" },
  { label: "不确认", value: "none" },
];
// 单次写入大小与写入超时时间都按相对默认值的倍数给档位
const sizeFactorOptions = [
  { label: "默认", value: "default" },
  { label: "默认x2", value: "default_x2" },
  { label: "默认x3", value: "default_x3" },
  { label: "默认x5", value: "default_x5" },
  { label: "默认x10", value: "default_x10" },
];

const DEFAULT_CONFIG = {
  datasourceId: null,
  topic: "",
  key_columns: [],
  format: "text",
  field_delimiter: "\\t",
  null_value_mode: "custom",
  null_value_string: "",
  acks: "",
  single_write_size: "default",
  write_timeout: "default",
  custom_headers: [],
  write_mode: "insert",
  update_keys: [],
  batch_size: 3000,
  batch_bytes: 128,
  batch_interval: 10,
  retry_times: 3,
  retry_interval: 30,
  pre_sql: "",
  advancedConfig: [],
};

const advancedConfigPresets = [
  {
    name: "kafka.config",
    value: "",
    description: "原生 Kafka 生产者参数, JSON 格式",
  },
  {
    name: "sink.partitioner",
    value: "",
    description:
      "分区策略, 可选 FixedPartitioner / RoundRobinPartitioner / CustomPartitioner",
  },
  {
    name: "semantics",
    value: "at-least-once",
    description: "写入语义, 可选 at-least-once / exactly-once",
  },
  {
    name: "transaction.timeout.ms",
    value: "60000",
    description: "事务超时时间, 单位毫秒, exactly-once 时生效",
  },
];

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
// 校验规则按配置字段名给, 与 el-form-item 的 prop 同名
const rules = {
  datasourceId: required("请选择目标数据源"),
  topic: required("请选择主题"),
  format: required("请选择写入模式"),
  field_delimiter: required("请输入分隔符", "blur"),
  null_value_mode: required("请选择Null值替代字符串"),
  null_value_string: required("请输入自定义字符串", "blur"),
  write_mode: required("请选择写入方式"),
  update_keys: required("请选择更新匹配键"),
};

// 攒批与重试参数结构一致, 按数组渲染, 首项原型标了必填
const batchFields = [
  {
    key: "batch_size",
    label: "写入批次大小",
    unit: "行",
    min: 1,
    rules: required("请输入写入批次大小"),
  },
  { key: "batch_bytes", label: "批次最大字节数", unit: "MB", min: 1 },
  { key: "batch_interval", label: "批次刷新间隔", unit: "秒", min: 0 },
  { key: "retry_times", label: "重试次数", unit: "次", min: 0 },
  { key: "retry_interval", label: "重试间隔", unit: "秒", min: 0 },
];

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);
const datasource = useDatasourceOptions(meta.sink.datasourceTypes);

const formRef = ref(null);
const advancedTableRef = ref(null);
const keyDialogVisible = ref(false);
const keyDraft = ref([]);

// 新增时未选连接, 按表单声明的平台数据源类型兜底展示
const currentDatasourceType = computed(
  () => config.value.datasourceType || meta.sink.datasourceTypes[0]
);
const dataTypeLabel = computed(() =>
  getDatasourceTypeLabel(currentDatasourceType.value)
);
const dataCategoryLabel = computed(() =>
  getDatasourceCategoryLabel(currentDatasourceType.value)
);
const dataCategoryIcon = computed(() =>
  getDatasourceCategoryIcon(currentDatasourceType.value)
);
const dataTypeTagColor = computed(() =>
  getDatasourceTypeTagColor(currentDatasourceType.value)
);

// 输出端字段即上游字段, 键取值列与更新匹配键都从这里取
const fieldNames = computed(() =>
  props.upstreamFields.map((item) => item.name)
);
const keyTransferData = computed(() =>
  fieldNames.value.map((name) => ({ key: name, label: name }))
);
const keyColumnsText = computed(() => config.value.key_columns.join(", "));

// 输出端没有自己的字段结构, 上游字段变化即本端字段
watch(
  () => props.upstreamFields,
  (fields) => emit("schemaChange", fields),
  { immediate: true }
);

/**
 * 打开键取值列配置弹窗: 每次从已提交的选择开始编辑
 */
function handleOpenKeyDialog() {
  keyDraft.value = [...config.value.key_columns];
  keyDialogVisible.value = true;
}

/**
 * 确认键取值列
 */
function handleConfirmKey() {
  update({ key_columns: [...keyDraft.value] });
  keyDialogVisible.value = false;
}

/**
 * 新增一行自定义 Header
 */
function handleAddHeader() {
  update({
    custom_headers: [...config.value.custom_headers, { name: "", value: "" }],
  });
}

/**
 * 改一行自定义 Header
 * @param {Number} index 行下标
 * @param {String} key name 或 value
 * @param {String} value 新值
 */
function handleHeaderChange(index, key, value) {
  update({
    custom_headers: config.value.custom_headers.map((item, i) =>
      i === index ? { ...item, [key]: value } : item
    ),
  });
}

/**
 * 删除一行自定义 Header
 * @param {Number} index 行下标
 */
function handleDeleteHeader(index) {
  update({
    custom_headers: config.value.custom_headers.filter(
      (item, i) => i !== index
    ),
  });
}

/**
 * 切换写入方式: 切离更新写入后匹配键不再成立, 置空防止残留失效选择
 * @param {String} mode 写入方式
 */
function changeWriteMode(mode) {
  update(
    mode === "upsert"
      ? { write_mode: mode }
      : { write_mode: mode, update_keys: [] }
  );
}

/**
 * 切换写入模式: 分隔符仅 text 生效, 切离后清空, 切回 text 时恢复默认值
 * @param {String} format 写入模式
 */
function changeFormat(format) {
  update(
    format === "text"
      ? {
          format,
          field_delimiter:
            config.value.field_delimiter || DEFAULT_CONFIG.field_delimiter,
        }
      : { format, field_delimiter: "" }
  );
}

/**
 * 切换Null值替代方式: 自定义字符串仅 custom 生效, 切离后清空
 * @param {String} mode 替代方式
 */
function changeNullValueMode(mode) {
  update(
    mode === "custom"
      ? { null_value_mode: mode }
      : { null_value_mode: mode, null_value_string: "" }
  );
}

/**
 * 换数据源: 带出连接参数, 键取值列与更新匹配键不再成立
 * @param {Number|String|null} value 数据源 ID
 */
function handleDatasourceChange(value) {
  const target = datasource.find(value);
  update({
    datasourceId: value ?? null,
    datasourceName: target?.datasourceName || "",
    datasourceType: target?.datasourceType || "",
    datasourceConfig: parseDatasourceConfig(target),
    key_columns: [],
    update_keys: [],
  });
}

/**
 * 本端校验
 * @returns {Promise<Boolean>} 是否通过
 */
async function validate() {
  // 扩展参数行内校验: 存在空参数行时标红拦截
  if (advancedTableRef.value && !advancedTableRef.value.validate()) {
    return false;
  }
  if (!formRef.value) return false;
  return formRef.value.validate().then(
    () => true,
    () => false
  );
}

/**
 * 本端有效提交参数: 隐藏的分支不提交对应字段, 空 Header 行不提交
 * @returns {Object} 提交配置
 */
function getData() {
  const data = { ...config.value };
  data.custom_headers = data.custom_headers.filter((item) => item.name);
  if (data.format !== "text") delete data.field_delimiter;
  if (data.null_value_mode !== "custom") delete data.null_value_string;
  if (data.write_mode !== "upsert") delete data.update_keys;
  return data;
}

defineExpose({ validate, getData });
</script>
