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
    <QtGuideTipPanel
      type="primary"
      class="mb15 row-full"
      title="增量同步说明"
      :content="readGuide"
    />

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
    <el-form-item label="消息群组ID">
      <el-input
        v-bind="bind('consumer_group')"
        placeholder="请输入消息群组ID"
      />
    </el-form-item>
    <div class="row-full">
      <qt-form-item
        label="字段结构"
        prop="schema"
        :rules="rules.schema"
        tip="消息没有元数据接口，按「字段名 类型」填写，多个字段用逗号或换行分隔，字段映射步骤按此结构取数。"
      >
        <el-input
          v-bind="bind('schema')"
          type="textarea"
          :rows="3"
          maxlength="1000个字符"
          show-word-limit
          placeholder="请输入字段结构"
        />
      </qt-form-item>
    </div>
    <el-form-item
      label="读取起始位点"
      prop="start_point"
      :rules="rules.start_point"
    >
      <el-radio-group
        :model-value="config.start_point"
        @update:model-value="changeStartPoint"
      >
        <el-radio value="timestamp">指定时间</el-radio>
        <el-radio value="earliest">分区起始位点</el-radio>
        <el-radio value="group_current">群组当前位点</el-radio>
      </el-radio-group>
    </el-form-item>
    <qt-form-item
      v-if="config.start_point === 'timestamp'"
      label="起始时间"
      prop="start_time"
      :rules="rules.start_time"
      tip="时间范围（左闭右开）的左边界，格式 yyyyMMddHHmmss；可填固定时间，也可先声明调度参数变量名，再在调度设置里配置具体值。"
    >
      <el-input
        v-bind="bind('start_time')"
        placeholder="请输入起始时间：yyyyMMddHHmmss"
      />
    </qt-form-item>
    <el-form-item
      label="读取结束位点"
      prop="end_point"
      :rules="rules.end_point"
    >
      <el-radio-group
        :model-value="config.end_point"
        @update:model-value="changeEndPoint"
      >
        <el-radio value="timestamp">指定时间</el-radio>
        <el-radio value="latest">分区最新位点</el-radio>
      </el-radio-group>
    </el-form-item>
    <qt-form-item
      v-if="config.end_point === 'timestamp'"
      label="结束时间"
      prop="end_time"
      :rules="rules.end_time"
      tip="时间范围（左闭右开）的右边界，格式 yyyyMMddHHmmss；可填固定时间，也可使用调度参数。"
    >
      <el-input
        v-bind="bind('end_time')"
        placeholder="请输入结束时间：yyyyMMddHHmmss"
      />
    </qt-form-item>
    <el-form-item label="时区">
      <el-select v-bind="bind('timezone')" placeholder="请选择时区">
        <el-option
          v-for="item in timezoneOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>
    <el-form-item label="键类型">
      <el-select v-bind="bind('key_type')" placeholder="请选择键类型">
        <el-option
          v-for="item in dataTypeOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>
    <el-form-item label="值类型">
      <el-select v-bind="bind('value_type')" placeholder="请选择值类型">
        <el-option
          v-for="item in dataTypeOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>
    <qt-form-item
      v-if="showEncoding"
      label="编码"
      tip="键类型或值类型为 string 时才需要编码，默认 UTF-8。"
    >
      <el-select v-bind="bind('encoding')" placeholder="请选择编码">
        <el-option
          v-for="item in encodingOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </qt-form-item>
    <el-form-item label="同步结束策略">
      <el-radio-group v-bind="bind('finish_strategy')">
        <el-radio value="no_new_data">1分钟读取不到新数据</el-radio>
        <el-radio value="reach_end">到达指定结束位点</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item label="位点重置策略">
      <el-radio-group v-bind="bind('reset_strategy')">
        <el-radio value="exception">异常退出</el-radio>
        <el-radio value="earliest">回到起始位点</el-radio>
        <el-radio value="latest">跳到最新位点</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item label="单次最小读取大小">
      <el-select
        v-bind="bind('min_read_size')"
        placeholder="请选择单次最小读取大小"
      >
        <el-option
          v-for="item in minReadSizeOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </el-form-item>
    <qt-form-item
      label="单次读取时间"
      tip="通过控制 kafka 消费者的 fetch.max.wait.ms 参数控制单次读取时间。"
    >
      <el-select
        v-bind="bind('fetch_max_wait')"
        placeholder="请选择单次读取时间"
      >
        <el-option
          v-for="item in fetchMaxWaitOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </qt-form-item>
    <qt-form-item
      label="单次超时时间"
      tip="通过控制 kafka 消费者的 session.timeout.ms 参数控制读取超时时间。"
    >
      <el-select
        v-bind="bind('session_timeout')"
        placeholder="请选择单次超时时间"
      >
        <el-option
          v-for="item in sessionTimeoutOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </qt-form-item>

    <div class="h2-titles row-full">数据读取配置</div>
    <qt-form-item
      label="读取批次大小"
      prop="fetch_size"
      :rules="rules.fetch_size"
      tip="一次从主题读取的消息条数。适当增大可提高读取效率，但会增加内存占用，建议优先使用默认值。"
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
      tip="自动分片按主题分区数拆分读取任务；不分片则单路读取。"
    >
      <el-radio-group v-bind="bind('split_mode')">
        <el-radio value="auto">自动分片</el-radio>
        <el-radio value="manual">手动分片</el-radio>
        <el-radio value="none">不分片</el-radio>
      </el-radio-group>
    </qt-form-item>
    <template v-if="config.split_mode !== 'none'">
      <qt-form-item label="分片字段" tip="按字段结构里声明的字段切分。">
        <el-select
          v-bind="bind('split_field')"
          filterable
          clearable
          placeholder="请选择分片字段"
        >
          <el-option
            v-for="item in fieldNames"
            :key="item"
            :label="item"
            :value="item"
          />
        </el-select>
      </qt-form-item>
      <qt-form-item label="分片大小" tip="每个分片包含的消息条数。">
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
          maxlength="1000个字符"
          show-word-limit
          placeholder="请输入 where 条件，例如 dt >= '${biz_date}'"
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
  </el-form>
</template>

<script setup name="KafkaSourceForm">
import { computed, ref, watch } from "vue";

import { diagnoseDatasource } from "@/api/da/dataSource/dataSource.js";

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
 * Kafka 输入配置: 消息字段来自表单里填写的字段结构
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

// TODO(接口未就绪): 主题列表待接入按数据源查 Topic 的接口, 先用可手输的选择框
const topicOptions = ["ods_order", "ods_user", "ods_product"];
const timezoneOptions = ["Asia/Shanghai", "UTC"];
const dataTypeOptions = ["string", "bytearray", "double", "long"];
const encodingOptions = ["UTF-8", "GBK", "ISO-8859-1"];
// 三项拉取参数按原型给的档位取选项, 值即 Kafka 参数的字节数或毫秒数
const minReadSizeOptions = [
  { label: "1B", value: 1 },
  { label: "512 KB", value: 524288 },
  { label: "1 MB", value: 1048576 },
  { label: "2MB", value: 2097152 },
  { label: "5MB", value: 5242880 },
];
const fetchMaxWaitOptions = [
  { label: "500毫秒", value: 500 },
  { label: "1秒", value: 1000 },
  { label: "2秒", value: 2000 },
  { label: "5秒", value: 5000 },
  { label: "10秒", value: 10000 },
];
const sessionTimeoutOptions = [
  { label: "30秒", value: 30000 },
  { label: "1分钟", value: 60000 },
  { label: "1分钟30秒", value: 90000 },
  { label: "3分钟", value: 180000 },
  { label: "5分钟", value: 300000 },
];

const DEFAULT_CONFIG = {
  datasourceId: null,
  topic: "",
  consumer_group: "",
  schema: "",
  start_point: "timestamp",
  start_time: "",
  end_point: "timestamp",
  end_time: "",
  timezone: "Asia/Shanghai",
  key_type: "string",
  value_type: "string",
  encoding: "UTF-8",
  finish_strategy: "no_new_data",
  reset_strategy: "latest",
  min_read_size: 1048576,
  fetch_max_wait: 1000,
  session_timeout: 60000,
  fetch_size: 2000,
  split_mode: "auto",
  split_field: "",
  split_size: 8096,
  where_condition: "",
  advancedConfig: [],
};

const advancedConfigPresets = [
  {
    name: "start_timestamp",
    value: "",
    description: "起始消费时间戳, 单位毫秒",
  },
  { name: "end_timestamp", value: "", description: "结束消费时间戳, 单位毫秒" },
  {
    name: "kafka.config",
    value: "",
    description: "原生 Kafka 消费者参数, JSON 格式",
  },
  {
    name: "commit_on_checkpoints",
    value: "true",
    description: "是否在检查点时提交消费位点",
  },
];

const readGuide = [
  "请根据实际业务场景选择消费位点与结束条件，合理设置拉取参数，确保数据同步的准确性与执行效率。",
  ...[
    [
      "按位点区间",
      "读取起始位点可选指定时间、分区起始位点或群组当前位点；读取结束位点可选指定时间或分区最新位点，任务只消费该区间内的消息。",
    ],
    [
      "按指定时间",
      "起始时间与结束时间取 yyyyMMddHHmmss 格式，可填固定时间，也可使用调度参数实现动态时间区间。",
    ],
    [
      "消息群组",
      "填写消息群组ID后由 Kafka 记录消费位点，位点重置策略决定异常退出后从何处续读。",
    ],
    [
      "读取优化",
      "单次最小读取大小、单次读取时间与单次超时时间控制每次拉取的批量与阻塞时长，建议优先使用默认值。",
    ],
    [
      "数据过滤",
      "消息按字段结构解析后再执行过滤条件，可引用任务配置中的动态参数，如 ${biz_date}、${start_time}。",
    ],
  ].map(
    ([title, text], index) =>
      `<b><span class="blue-text">${index + 1}. </span>${title}：</b>${text}`
  ),
].join("<br/>");

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
// 校验规则按配置字段名给, 与 el-form-item 的 prop 同名
const rules = {
  datasourceId: required("请选择来源数据源"),
  topic: required("请选择主题"),
  schema: required("请输入字段结构", "blur"),
  start_point: required("请选择读取起始位点"),
  start_time: required("请输入起始时间", "blur"),
  end_point: required("请选择读取结束位点"),
  end_time: required("请输入结束时间", "blur"),
  fetch_size: required("请输入读取批次大小"),
  split_mode: required("请选择分片方式"),
};

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);
const datasource = useDatasourceOptions(meta.source.datasourceTypes);

const formRef = ref(null);
const advancedTableRef = ref(null);

// 新增时未选连接, 按表单声明的平台数据源类型兜底展示
const currentDatasourceType = computed(
  () => config.value.datasourceType || meta.source.datasourceTypes[0]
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

// 原型要求: 键类型或值类型有一个为 string 才展示编码
const showEncoding = computed(
  () =>
    config.value.key_type === "string" || config.value.value_type === "string"
);

const fieldNames = computed(() =>
  parseSchemaFields(config.value.schema).map((item) => item.name)
);

// 消息没有表结构接口, 字段完全由字段结构文本决定
watch(
  () => config.value.schema,
  (schema) => emit("schemaChange", parseSchemaFields(schema)),
  { immediate: true }
);

/**
 * 切换起始位点: 切离指定时间后起始时间不再成立, 置空
 * @param {String} value 位点方式
 */
function changeStartPoint(value) {
  update(
    value === "timestamp"
      ? { start_point: value }
      : { start_point: value, start_time: "" }
  );
}

/**
 * 切换结束位点: 切离指定时间后结束时间不再成立, 置空
 * @param {String} value 位点方式
 */
function changeEndPoint(value) {
  update(
    value === "timestamp"
      ? { end_point: value }
      : { end_point: value, end_time: "" }
  );
}

/**
 * 换数据源: 带出连接参数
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
 * 本端有效提交参数: 隐藏的分支不提交对应字段
 * @returns {Object} 提交配置
 */
function getData() {
  const data = { ...config.value };
  if (data.start_point !== "timestamp") delete data.start_time;
  if (data.end_point !== "timestamp") delete data.end_time;
  if (!showEncoding.value) delete data.encoding;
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
