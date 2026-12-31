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
    label-width="120px"
    class="column-form"
    @submit.prevent
  >
    <div class="h2-titles row-full">目标配置</div>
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
      tip="输出端按文件路径写入，目录不存在时由后端创建。"
    >
      <div class="datasource-line">
        <el-select
          v-bind="bind('datasourceId')"
          filterable
          clearable
          :loading="datasource.loading"
          placeholder="请选择目标数据源"
          @change="handleDatasourceChange"
        >
          <el-option
            v-for="item in datasource.options"
            :key="item.id"
            :label="item.datasourceName"
            :value="item.id"
          />
        </el-select>
        <el-button
          type="primary"
          class="qt-btn-theme"
          icon="Connection"
          :disabled="!config.datasourceId"
          :loading="testing"
          @click="handleTestConnection"
        >
          测试连接
        </el-button>
      </div>
      <div
        v-if="testResult"
        class="datasource-status"
        :class="testResult.ok ? 'is-ok' : 'is-fail'"
      >
        {{ testResult.ok ? "连接正常" : "连接异常" }}
        <span v-if="testResult.message" class="datasource-status__message">
          {{ testResult.message }}
        </span>
      </div>
    </qt-form-item>

    <div class="h2-titles row-full">目标对象配置</div>
    <el-form-item label="文件路径" prop="path" :rules="rules.path">
      <el-input v-bind="bind('path')" placeholder="请输入文件路径" />
    </el-form-item>
    <el-form-item
      label="文件类型"
      prop="file_format_type"
      :rules="rules.file_format_type"
    >
      <el-select
        :model-value="config.file_format_type"
        placeholder="请选择文件类型"
        @update:model-value="changeFileFormat"
      >
        <el-option
          v-for="item in fileFormatOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>
    <el-form-item
      label="写入文件名"
      prop="custom_filename"
      :rules="rules.custom_filename"
    >
      <el-input
        v-bind="bind('custom_filename')"
        placeholder="请输入写入文件名"
      />
    </el-form-item>
    <el-form-item
      label="写入模式"
      prop="write_pattern"
      :rules="rules.write_pattern"
    >
      <el-select v-bind="bind('write_pattern')" placeholder="请选择写入模式">
        <el-option
          v-for="item in writePatternOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>
    <qt-form-item
      v-if="config.file_format_type === 'parquet'"
      label="文件结构"
      prop="schema"
      :rules="rules.schema"
      tip="按「字段名 类型」填写，多个字段用逗号或换行分隔；填写的结构即输出字段。"
    >
      <el-input v-bind="bind('schema')" placeholder="请输入文件结构" />
    </qt-form-item>
    <el-form-item
      v-if="config.file_format_type !== 'parquet'"
      label="文件压缩方式"
      prop="compress_codec"
      :rules="rules.compress_codec"
    >
      <el-select
        v-bind="bind('compress_codec')"
        placeholder="请选择文件压缩方式"
      >
        <el-option
          v-for="item in compressOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>
    <el-form-item
      v-if="config.file_format_type === 'text'"
      label="字段分隔符"
      prop="field_delimiter"
      :rules="rules.field_delimiter"
    >
      <el-input
        v-bind="bind('field_delimiter')"
        placeholder="请输入字段分隔符"
      />
    </el-form-item>
    <el-form-item label="文件编码">
      <el-input v-bind="bind('encoding')" placeholder="请输入文件编码" />
    </el-form-item>
    <el-form-item
      label="Kerberos认证"
      prop="kerberos_enabled"
      :rules="rules.kerberos_enabled"
    >
      <el-radio-group
        v-bind="bind('kerberos_enabled')"
        @change="handleKerberosChange"
      >
        <el-radio value="yes">是</el-radio>
        <el-radio value="no">否</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item
      v-if="config.kerberos_enabled === 'yes'"
      label="Keytab文件路径"
    >
      <el-input
        v-bind="bind('kerberos_keytab')"
        placeholder="请输入Keytab文件路径"
      />
    </el-form-item>
    <el-form-item label="Principal名">
      <el-input
        v-bind="bind('kerberos_principal')"
        placeholder="请输入Principal名"
      />
    </el-form-item>
    <el-form-item
      v-if="config.file_format_type === 'parquet'"
      label="ParquetMode"
      prop="parquet_mode"
      :rules="rules.parquet_mode"
    >
      <el-select v-bind="bind('parquet_mode')" placeholder="请选择ParquetMode">
        <el-option
          v-for="item in parquetModeOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>
    <div class="row-full">
      <el-form-item label="HadoopConfig">
        <el-input
          v-bind="bind('hadoop_conf')"
          type="textarea"
          :rows="3"
          maxlength="1000字符"
          show-word-limit
          placeholder="请输入HadoopConfig，如 fs.defaultFS=hdfs://nameservice1"
        />
      </el-form-item>
    </div>

    <div class="h2-titles row-full">目标与写入配置</div>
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
      label="主键配置"
      prop="primary_keys"
      :rules="rules.primary_keys"
    >
      <qt-select
        v-bind="bind('primary_keys')"
        multiple
        filterable
        placeholder="请选择主键字段"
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
        tip="写入前在目标端执行的语句，例如先清空目标目录下的历史文件再写入；无需要可留空。"
      >
        <el-input
          v-bind="bind('pre_sql')"
          type="textarea"
          :rows="3"
          maxlength="1000字符"
          show-word-limit
          placeholder="请输入写入前执行的语句"
        />
      </qt-form-item>
    </div>

    <div class="h2-titles row-full">
      扩展参数
      <span class="form-item-description">
        不同输出端支持的参数不同，未列出的可不配置。
      </span>
    </div>
    <div class="row-full">
      <AdvancedConfigTable
        :model-value="config.advancedConfig"
        :presets="advancedConfigPresets"
        :readonly="readonly"
        @update:model-value="update({ advancedConfig: $event })"
      />
    </div>
  </el-form>
</template>

<script setup name="HdfsSinkForm">
import { computed, ref, watch } from "vue";

import { diagnoseDatasource } from "@/api/da/dataSource/dataSource.js";

import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  parseDatasourceConfig,
} from "../shared/datasource.js";
import { parseSchemaFields } from "../shared/schema.js";
import { useDatasourceOptions } from "../shared/useDatasourceOptions.js";
import { useModelForm } from "../shared/useModelForm.js";
import meta from "./meta.js";

/**
 * HDFS 输出配置: parquet 的文件结构决定输出字段, 其余格式沿用上游字段
 * @props modelValue 本端配置, 由父层持有
 * @props readonly 是否只读
 * @props upstreamFields 输入端字段, 未填文件结构时作为输出字段
 */
const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:modelValue", "schemaChange"]);

// 原型限定输出只有这三种文件类型
const fileFormatOptions = ["text", "orc", "parquet"];
const writePatternOptions = ["append", "nonConflict"];
const parquetModeOptions = ["fields", "columns"];
// 压缩编码取后端 compress_codec 枚举
const compressOptions = [
  "none",
  "gzip",
  "snappy",
  "lzo",
  "lz4",
  "zlib",
  "brotli",
  "zstd",
];
const DEFAULT_CONFIG = {
  datasourceId: null,
  path: "",
  file_format_type: "text",
  custom_filename: "",
  write_pattern: "append",
  schema: "",
  compress_codec: "none",
  field_delimiter: "",
  encoding: "UTF-8",
  kerberos_enabled: "no",
  kerberos_keytab: "",
  kerberos_principal: "",
  parquet_mode: "fields",
  hadoop_conf: "",
  write_mode: "insert",
  primary_keys: [],
  batch_size: 30000,
  batch_bytes: 128,
  batch_interval: 10,
  retry_times: 3,
  retry_interval: 30,
  pre_sql: "",
  advancedConfig: [],
};

const advancedConfigPresets = [
  {
    name: "stream_load_buffer_size",
    value: "10485760",
    description:
      "Stream Load 写入缓冲区大小，单位 Byte，建议 10485760（10*1024*1024）",
  },
  {
    name: "sink.label_prefix",
    value: "qdata_sync_",
    description: "写入任务的 Label 前缀，用于标识批次",
  },
  {
    name: "sink.max_retries",
    value: "3",
    description: "写入失败时的最大重试次数",
  },
  {
    name: "rewriteBatchedStatements",
    value: "true",
    description: "是否启用批量重写，提升写入性能",
  },
];

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
const rules = {
  datasourceId: required("请选择目标数据源"),
  path: required("请输入文件路径", "blur"),
  file_format_type: required("请选择文件类型"),
  custom_filename: required("请输入写入文件名", "blur"),
  write_pattern: required("请选择写入模式"),
  schema: required("请输入文件结构", "blur"),
  compress_codec: required("请选择文件压缩方式"),
  field_delimiter: required("请输入字段分隔符", "blur"),
  kerberos_enabled: required("请选择是否启用Kerberos认证"),
  parquet_mode: required("请选择ParquetMode"),
  write_mode: required("请选择写入方式"),
  primary_keys: required("请选择主键字段"),
};

// 攒批与重试参数结构一致, 按数组渲染, 前两项原型标了必填
const batchFields = [
  {
    key: "batch_size",
    label: "写入批次大小",
    unit: "行",
    min: 1,
    rules: required("请输入写入批次大小"),
  },
  {
    key: "batch_bytes",
    label: "批次写入字节数",
    unit: "MB",
    min: 1,
    rules: required("请输入批次写入字节数"),
  },
  { key: "batch_interval", label: "批次刷新间隔", unit: "秒", min: 0 },
  { key: "retry_times", label: "重试次数", unit: "次", min: 0 },
  { key: "retry_interval", label: "重试间隔", unit: "秒", min: 0 },
];

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);
const datasource = useDatasourceOptions(meta.datasourceTypes);

const formRef = ref(null);
const testing = ref(false);
const testResult = ref(null);

const currentDatasourceType = computed(
  () => config.value.datasourceType || meta.datasourceTypes[0]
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

// 只有 parquet 用得上手填结构, 其余格式的目标字段一律沿用上游字段
const sinkFields = computed(() =>
  config.value.file_format_type === "parquet"
    ? parseSchemaFields(config.value.schema)
    : []
);
const outputFields = computed(() =>
  sinkFields.value.length ? sinkFields.value : props.upstreamFields
);
const fieldNames = computed(() => outputFields.value.map((item) => item.name));

// 文件结构为空时输出字段等于上游字段, 两种来源变化都要回传
watch(outputFields, () => emit("schemaChange", outputFields.value), {
  immediate: true,
});

/**
 * 换目标数据源: 带出连接参数与 fsDefaultFs, 主键选择不再成立
 * @param {Number|String|null} value 数据源 ID
 */
function handleDatasourceChange(value) {
  const target = datasource.find(value);
  const connection = parseDatasourceConfig(target);
  const fsDefaultFs =
    connection.fsDefaultFs ||
    connection.fs_defaultFS ||
    connection.defaultFS ||
    "";
  testResult.value = null;
  update({
    datasourceId: value ?? null,
    datasourceName: target?.datasourceName || "",
    datasourceType: target?.datasourceType || "",
    datasourceConfig: {
      ...connection,
      fsDefaultFs,
      username: connection.username || connection.user || "",
      password: connection.password || "",
    },
    primary_keys: [],
  });
}

/**
 * 关闭 Kerberos 时清掉认证参数
 * @param {String} value yes | no
 */
function handleKerberosChange(value) {
  if (value === "yes") return;
  update({ kerberos_keytab: "", kerberos_principal: "" });
}

/**
 * 切换文件类型: 新类型下不再展示的格式相关参数一并清空;
 * 有默认值且必填的下拉(compress_codec/parquet_mode)恢复默认值
 * @param {String} format 文件类型
 */
function changeFileFormat(format) {
  const patch = { file_format_type: format };
  if (format !== "parquet") {
    patch.schema = DEFAULT_CONFIG.schema;
    patch.parquet_mode = DEFAULT_CONFIG.parquet_mode;
    patch.compress_codec = DEFAULT_CONFIG.compress_codec;
  } else {
    patch.compress_codec = "";
  }
  if (format !== "text") patch.field_delimiter = DEFAULT_CONFIG.field_delimiter;
  update(patch);
}

/**
 * 切换写入方式: 切离更新写入后主键配置不再成立, 置空防止残留失效选择
 * @param {String} mode 写入方式
 */
function changeWriteMode(mode) {
  update(
    mode === "upsert"
      ? { write_mode: mode }
      : { write_mode: mode, primary_keys: [] }
  );
}

/**
 * 测试连接: 只传连接 ID, 由后端按已保存的连接配置诊断
 */
async function handleTestConnection() {
  testing.value = true;
  try {
    const res = await diagnoseDatasource({
      datasourceId: config.value.datasourceId,
    });
    const result = res?.data || {};
    testResult.value = {
      ok: result.overallStatus !== "FAIL",
      message: result.overallStatus === "FAIL" ? result.message || "" : "",
    };
  } catch (error) {
    testResult.value = { ok: false, message: error?.message || "" };
  } finally {
    testing.value = false;
  }
}

/**
 * 本端校验
 * @returns {Promise<Boolean>} 是否通过
 */
async function validate() {
  if (!formRef.value) return false;
  return formRef.value.validate().then(
    () => true,
    () => false
  );
}

/**
 * 本端有效提交参数: 隐藏的分支不提交对应字段
 * @returns {Object} 提交配置
 */
function getData() {
  const data = { ...config.value };
  if (data.kerberos_enabled !== "yes") {
    delete data.kerberos_keytab;
    delete data.kerberos_principal;
  }
  if (data.file_format_type === "parquet") {
    delete data.compress_codec;
    delete data.field_delimiter;
  } else {
    delete data.schema;
    delete data.parquet_mode;
    if (data.file_format_type === "orc") delete data.field_delimiter;
  }
  if (data.write_mode !== "upsert") delete data.primary_keys;
  return data;
}

defineExpose({ validate, getData });
</script>

