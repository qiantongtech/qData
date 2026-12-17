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
    <div class="h2-titles row-full">来源数据源配置</div>
    <el-form-item label="数据来源类型">
      <QtDictTag
        :value="dataCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item label="数据来源库">
      <QtDictTag
        :value="dataTypeLabel"
        :type="dataTypeTagColor"
        :datasource-type="currentDatasourceType"
      />
    </el-form-item>
    <qt-form-item
      label="来源数据源"
      prop="datasourceId"
      :rules="rules.datasourceId"
    >
      <datasource-select
        v-model="config.datasourceId"
        :options="datasource.options"
        :loading="datasource.loading"
        @change="handleDatasourceChange"
      />
    </qt-form-item>

    <div class="h2-titles row-full">数据对象配置</div>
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
    <qt-form-item
      v-if="config.file_format_type === 'parquet'"
      label="文件结构"
      prop="schema"
      :rules="rules.schema"
      tip="按「字段名 类型」填写，多个字段用逗号或换行分隔，例如 id bigint, user_name string。"
    >
      <el-input v-bind="bind('schema')" placeholder="请输入文件结构" />
    </qt-form-item>
    <el-form-item
      v-if="config.file_format_type === 'csv'"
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
    <el-form-item label="字段分隔符">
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
      label="是否忽略(文件不存在时)"
      prop="skip_file_not_exist"
      :rules="rules.skip_file_not_exist"
    >
      <el-radio-group v-bind="bind('skip_file_not_exist')">
        <el-radio value="yes">是</el-radio>
        <el-radio value="no">否</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item label="Null值" prop="null_format" :rules="rules.null_format">
      <el-radio-group
        :model-value="config.null_format"
        @update:model-value="changeNullFormat"
      >
        <el-radio value="none">不处理</el-radio>
        <el-radio value="visible">可见字符</el-radio>
        <el-radio value="invisible">不可见字符</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item v-if="config.null_format === 'invisible'" label="不可见字符">
      <el-input
        v-bind="bind('null_charset_value')"
        placeholder="请输入不可见字符"
      />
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

    <div class="h2-titles row-full">数据读取配置</div>
    <qt-form-item
      label="读取批次大小"
      prop="fetch_size"
      :rules="rules.fetch_size"
      tip="一次从文件读取的行数。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('fetch_size')"
          :min="1"
          controls-position="right"
          placeholder="请输入读取批次大小"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行</span>
      </div>
    </qt-form-item>
    <qt-form-item
      label="分片方式"
      prop="split_mode"
      :rules="rules.split_mode"
      tip="自动分片由引擎按文件大小切分；手动分片需要指定分片字段。"
    >
      <el-radio-group v-bind="bind('split_mode')">
        <el-radio value="auto">自动分片</el-radio>
        <el-radio value="manual">手动分片</el-radio>
        <el-radio value="none">不分片</el-radio>
      </el-radio-group>
    </qt-form-item>
    <template v-if="config.split_mode !== 'none'">
      <qt-form-item label="分片字段" tip="按文件结构里声明的字段切分。">
        <el-select
          v-bind="bind('split_field')"
          filterable
          clearable
          placeholder="请选择分片字段"
        >
          <el-option
            v-for="item in fieldOptions"
            :key="item"
            :label="item"
            :value="item"
          />
        </el-select>
      </qt-form-item>
      <qt-form-item label="分片大小" tip="每个分片包含的行数。">
        <div class="unit-input">
          <el-input-number
            v-bind="bind('split_size')"
            :min="1"
            controls-position="right"
            placeholder="请输入分片大小，默认8096"
            class="unit-input__control"
          />
          <span class="unit-input__unit">行</span>
        </div>
      </qt-form-item>
    </template>
    <div class="row-full">
      <qt-form-item
        label="数据过滤"
        tip="支持使用动态参数，如 ${biz_date}、${start_time}等，运行时将自动替换。"
      >
        <el-input
          v-bind="bind('where_condition')"
          type="textarea"
          :rows="3"
          maxlength="1000字符"
          show-word-limit
          placeholder="输入 where 条件，例如 dt >= '${biz_date}'"
        />
      </qt-form-item>
    </div>

    <div class="h2-titles row-full">
      扩展参数
      <span class="form-item-description">
        如果数据源不支持可留空，不同数据源支持的参数不同，具体请参考对应的数据源文档。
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

<script setup name="HdfsSourceForm">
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
import { parseSchemaFields } from "../shared/schema.js";
import { useDatasourceOptions } from "../shared/useDatasourceOptions.js";
import { useModelForm } from "../shared/useModelForm.js";
import meta from "./meta.js";

/**
 * HDFS 输入配置: parquet 的文件结构即本端字段来源, 其余格式等后端「获取字段」
 * @props modelValue 本端配置, 由父层持有
 * @props readonly 是否只读
 * @props upstreamFields 上游字段, 输入端不使用
 */
const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:modelValue", "schemaChange"]);

// 原型给的完整文件类型, 前六项 TXT/CSV/JSON/Excel/Parquet/ORC 为优先支持
const fileFormatOptions = [
  "text",
  "csv",
  "parquet",
  "orc",
  "json",
  "excel",
  "xml",
  "binary",
  "markdown",
  "pdf",
];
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
  schema: "",
  field_delimiter: "",
  compress_codec: "none",
  encoding: "UTF-8",
  kerberos_enabled: "no",
  kerberos_keytab: "",
  kerberos_principal: "",
  skip_file_not_exist: "no",
  null_format: "none",
  null_charset_value: "",
  hadoop_conf: "",
  fetch_size: 20000,
  split_mode: "auto",
  split_field: "",
  split_size: 8096,
  where_condition: "",
  advancedConfig: [],
};

const advancedConfigPresets = [
  {
    name: "snapshot.fetch_size",
    value: "2000",
    description: "每次从源端获取的数据量大小",
  },
  {
    name: "snapshot.split.size",
    value: "8096",
    description: "快照读取时的分片大小",
  },
  {
    name: "partition.lower-bound",
    value: "",
    description: "分区下界(仅分片读取时生效)",
  },
  {
    name: "partition.upper-bound",
    value: "",
    description: "分区上界(仅分片读取时生效)",
  },
];

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
const rules = {
  datasourceId: required("请选择数据源"),
  path: required("请输入文件路径", "blur"),
  file_format_type: required("请选择文件类型"),
  schema: required("请输入文件结构", "blur"),
  compress_codec: required("请选择文件压缩方式"),
  kerberos_enabled: required("请选择是否启用Kerberos认证"),
  skip_file_not_exist: required("请选择文件不存在时是否忽略"),
  null_format: required("请选择Null值处理方式"),
  fetch_size: required("请输入读取批次大小", "blur"),
  split_mode: required("请选择分片方式"),
};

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

// 只有 parquet 用文件结构声明字段, 其余格式的文件结构不参与字段来源
const schemaFields = computed(() =>
  config.value.file_format_type === "parquet"
    ? parseSchemaFields(config.value.schema)
    : []
);
const fieldOptions = computed(() =>
  schemaFields.value.map((item) => item.name)
);

watch(schemaFields, (fields) => emit("schemaChange", fields), {
  immediate: true,
});

/**
 * 换数据源: 带出连接参数并清空 Kerberos 配置
 * @param {Number|String|null} value 数据源 ID
 */
function handleDatasourceChange(value) {
  const target = datasource.find(value);
  update({
    datasourceId: value ?? null,
    datasourceName: target?.datasourceName || "",
    datasourceType: target?.datasourceType || "",
    datasourceConfig: parseDatasourceConfig(target),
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
 * compress_codec 仅 csv 展示且有默认值, 离开 csv 清空, 进入 csv 恢复默认值
 * @param {String} format 文件类型
 */
function changeFileFormat(format) {
  const patch = { file_format_type: format };
  if (format === "parquet") patch.compress_codec = "";
  else {
    patch.schema = DEFAULT_CONFIG.schema;
    patch.compress_codec =
      format === "csv" ? DEFAULT_CONFIG.compress_codec : "";
  }
  update(patch);
}

/**
 * 切换Null值处理方式: 不可见字符仅 invisible 生效, 切离后清空
 * @param {String} mode Null值处理方式
 */
function changeNullFormat(mode) {
  update(
    mode === "invisible"
      ? { null_format: mode }
      : { null_format: mode, null_charset_value: "" }
  );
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
  if (data.file_format_type !== "csv") delete data.compress_codec;
  if (data.file_format_type !== "parquet") delete data.schema;
  if (!["text", "csv"].includes(data.file_format_type)) {
    delete data.field_delimiter;
  }
  if (data.null_format !== "invisible") delete data.null_charset_value;
  if (data.split_mode === "none") {
    delete data.split_field;
    delete data.split_size;
  } else if (data.split_mode === "auto") {
    delete data.split_field;
  }
  return data;
}

defineExpose({ validate, getData });
</script>

