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
    label-width="150px"
    class="column-form"
    @submit.prevent
  >
    <div class="h2-titles row-full">
      {{ source ? "来源数据源配置" : "目标库配置" }}
    </div>
    <el-form-item label="数据类型">
      <QtDictTag
        :value="dataCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item label="服务类型">
      <QtDictTag
        :value="dataTypeLabel"
        :type="dataTypeTagColor"
        :datasource-type="currentDatasourceType"
      />
    </el-form-item>
    <el-form-item
      :label="source ? '来源数据源' : '目标数据源'"
      prop="datasourceId"
      :rules="required('请选择来源数据源')"
    >
      <DatasourceSelect
        :model-value="config.datasourceId"
        :options="datasource.options"
        :loading="datasource.loading"
        @update:model-value="update({ datasourceId: $event })"
        @change="changeDatasource"
      />
    </el-form-item>
    <template v-for="group in groups" :key="group">
      <div class="h2-titles row-full">{{ group }}</div>
      <template
        v-for="item in items.filter(
          (i) => i.group === group && visible(i, config, side)
        )"
        :key="item.key"
      >
        <el-form-item
          v-if="item.key === 'schema' && source"
          label="字段结构"
          class="row-full"
        >
          <div class="w100">
            <div class="mb10">
              <el-button
                type="primary"
                plain
                icon="Plus"
                @click="
                  setColumns([
                    ...columns,
                    { id: newId(), name: '', type: 'string', nullable: true },
                  ])
                "
              >
                新增字段
              </el-button>
              <el-button
                type="primary"
                plain
                icon="Edit"
                @click="schemaJsonVisible = !schemaJsonVisible"
              >
                {{ schemaJsonVisible ? "收起" : "编辑" }}结构 JSON
              </el-button>
            </div>
            <el-input
              v-if="schemaJsonVisible"
              class="mb15"
              :model-value="schemaJson"
              type="textarea"
              :rows="5"
              @update:model-value="schemaJson = $event"
              @blur="applySchemaJson"
            />
            <el-table :data="columns" height="250">
              <el-table-column label="字段名称"
                ><template #default="{ row, $index }"
                  ><el-input
                    :model-value="row.name"
                    placeholder="请输入字段名称"
                    @update:model-value="
                      editColumn($index, 'name', $event)
                    " /></template
              ></el-table-column>
              <el-table-column label="字段类型"
                ><template #default="{ row, $index }"
                  ><el-select
                    :model-value="row.type"
                    placeholder="请选择字段类型"
                    filterable
                    allow-create
                    @update:model-value="editColumn($index, 'type', $event)"
                    ><el-option
                      v-for="t in fieldTypes"
                      :key="t"
                      :value="t"
                      :label="t" /></el-select></template
              ></el-table-column>
              <el-table-column label="允许为空" width="100"
                ><template #default="{ row, $index }"
                  ><el-checkbox
                    :model-value="row.nullable !== false"
                    @update:model-value="
                      editColumn($index, 'nullable', $event)
                    " /></template
              ></el-table-column>
              <el-table-column label="操作" width="240" align="center"
                ><template #default="{ $index }"
                  ><el-button
                    link
                    icon="ArrowUp"
                    :disabled="$index === 0"
                    @click="moveColumn($index, -1)"
                    >上移</el-button
                  ><el-button
                    link
                    icon="ArrowDown"
                    :disabled="$index === columns.length - 1"
                    @click="moveColumn($index, 1)"
                    >下移</el-button
                  ><el-button
                    link
                    type="danger"
                    icon="Delete"
                    @click="setColumns(columns.filter((_, i) => i !== $index))"
                    >删除</el-button
                  ></template
                ></el-table-column
              >
              <template #empty>
                <div class="emptyBg">
                  <img
                    src="@/assets/common/images/empty-state/empty-nodata.png"
                    alt=""
                  />
                  <p>暂无字段</p>
                </div>
              </template>
            </el-table>
            <div class="qt-hint w100">
              可输入 decimal(18,2)、array&lt;int&gt;
              等完整类型。当前没有文件元数据接口，Parquet/ORC也需提供实际结构后才能进行字段映射。
            </div>
          </div>
        </el-form-item>
        <el-form-item
          v-else-if="item.key !== 'schema'"
          :label="labelOf(item)"
          :class="
            ['tables_configs', 'path'].includes(item.key) ? 'row-full' : ''
          "
          :prop="item.key"
          :rules="
            item.key === 'file_format_type'
              ? required('请选择' + item.label)
              : item.key === 'path' && !(source && config.tables_configs)
              ? required('请输入' + item.label, 'blur')
              : []
          "
        >
          <el-select
            v-if="item.key === 'file_format_type'"
            :model-value="config.file_format_type"
            placeholder="请选择文件格式"
            @update:model-value="changeFileFormat"
            ><el-option v-for="f in formats" :key="f" :value="f" :label="f"
          /></el-select>
          <el-radio-group
            v-else-if="typeOf(item.key) === 'boolean'"
            v-bind="bind(item.key)"
            ><el-radio :value="true">开启</el-radio
            ><el-radio
              v-if="item.key !== 'is_enable_transaction'"
              :value="false"
              >关闭</el-radio
            ></el-radio-group
          >
          <qt-select
            v-else-if="
              ['read_columns', 'sink_columns', 'partition_by'].includes(
                item.key
              )
            "
            v-bind="bind(item.key)"
            multiple
            filterable
            clearable
            :placeholder="'请选择' + labelOf(item)"
            ><el-option v-for="f in fieldNames" :key="f" :value="f" :label="f"
          /></qt-select>
          <el-select
            v-else-if="optionsFor(item.key, config.file_format_type, side)"
            v-bind="bind(item.key)"
            :placeholder="'请选择' + labelOf(item)"
            clearable
            filterable
            :allow-create="
              [
                'encoding',
                'date_format',
                'datetime_format',
                'time_format',
              ].includes(item.key)
            "
            ><el-option
              v-for="o in optionsFor(item.key, config.file_format_type, side)"
              :key="o.value"
              v-bind="o"
          /></el-select>
          <el-input-number
            v-else-if="typeOf(item.key) === 'number'"
            class="number-input"
            v-bind="bind(item.key)"
            :placeholder="'请输入' + labelOf(item)"
            :min="
              item.key === 'file_split_size' || item.key === 'batch_size'
                ? 1
                : 0
            "
            controls-position="right"
          />
          <el-input
            v-else
            v-bind="bind(item.key)"
            :type="item.key === 'tables_configs' ? 'textarea' : 'text'"
            :rows="4"
            :placeholder="
              item.key === 'tables_configs'
                ? '可空；填写JSON数组，每项包含path、schema.table和schema.columns，各项字段结构须相同'
                : '请输入' + labelOf(item)
            "
          />
          <div class="qt-hint w100">{{ item.description }}</div>
        </el-form-item>
      </template>
    </template>
    <div class="h2-titles row-full">
      扩展参数
      <span class="form-item-description"
        >参数值默认空；支持新增、删除。压缩、格式和模式条件不满足的项不提交。</span
      >
    </div>
    <div class="row-full">
      <AdvancedConfigTable
        ref="advancedTableRef"
        :model-value="advancedRows"
        :readonly="readonly"
        @update:model-value="updateAdvanced"
      >
        <template #value="{ row, commit }">
          <span v-if="readonly">{{ row.value === "" ? "-" : row.value }}</span>
          <el-select
            v-else-if="
              typeOf(row.name) === 'boolean' ||
              optionsFor(row.name, config.file_format_type, side)
            "
            v-model="row.value"
            placeholder="请选择参数值"
            clearable
            @change="commit"
          >
            <template v-if="typeOf(row.name) === 'boolean'"
              ><el-option label="开启" value="true" /><el-option
                label="关闭"
                value="false"
            /></template>
            <template v-else
              ><el-option
                v-for="o in optionsFor(row.name, config.file_format_type, side)"
                :key="o.value"
                v-bind="o"
            /></template>
          </el-select>
          <el-input
            v-else
            v-model="row.value"
            placeholder="请输入参数值，对象/数组请填JSON"
            @change="commit"
          />
        </template>
      </AdvancedConfigTable>
    </div>
  </el-form>
</template>
<script setup>
import { computed, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import { useDatasourceOptions } from "../shared/useDatasourceOptions.js";
import { useModelForm } from "../shared/useModelForm.js";
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  parseDatasourceConfig,
} from "../shared/datasource.js";
import {
  definitions,
  formats,
  typeOf,
  optionsFor,
  visible,
  schemaColumns,
} from "./adapter.js";
import adapter from "./adapter.js";
const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: Boolean,
  upstreamFields: { type: Array, default: () => [] },
});
const emit = defineEmits(["update:modelValue", "schemaChange"]);
const side = "source";
const source = computed(() => side === "source");
const { config, update, bind } = useModelForm(props, emit, {
  file_format_type: "text",
  path: "",
  advancedConfig: [],
});
const datasource = useDatasourceOptions(["HDFS"]);
// 新增时未选连接, 按表单声明的平台数据源类型兜底展示
const currentDatasourceType = computed(
  () => config.value.datasourceType || "HDFS"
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
// 标签配色按平台数据源类型定义走, 与 Datasource 的类型标签同一口径
const dataTypeTagColor = computed(() =>
  getDatasourceTypeTagColor(currentDatasourceType.value)
);
const formRef = ref(null),
  advancedTableRef = ref(null),
  schemaJsonVisible = ref(false),
  schemaJson = ref("");
const columns = computed(() => schemaColumns(config.value.schema));
const items = computed(() =>
  definitions[side].filter((i) => i.group !== "扩展参数")
);
const groups = computed(() => [...new Set(items.value.map((i) => i.group))]);
// 部分字段按页面口径改写展示名, 标签与 placeholder 共用
function labelOf(item) {
  const aliases = {
    batch_size: "单文件最大行数",
    file_split_size: "文件切分大小（Byte）",
  };
  return aliases[item.key] || item.label;
}
const fieldTypes = [
  "string",
  "boolean",
  "tinyint",
  "smallint",
  "int",
  "bigint",
  "float",
  "double",
  "decimal(18,2)",
  "date",
  "time",
  "timestamp",
  "bytes",
  "array<int>",
  "map<string,string>",
];
const fieldNames = computed(() => {
  let fields = source.value ? columns.value : props.upstreamFields;
  if (source.value && config.value.tables_configs) {
    try {
      const entries =
        typeof config.value.tables_configs === "string"
          ? JSON.parse(config.value.tables_configs)
          : config.value.tables_configs;
      fields = schemaColumns(entries[0]?.schema);
    } catch {
      fields = [];
    }
  }
  return fields.map((f) => f.name).filter(Boolean);
});
const advancedRows = computed(() =>
  (config.value.advancedConfig || []).filter((row) => {
    const item = definitions[side].find((i) => i.key === row.name);
    return !item || visible(item, config.value, side);
  })
);
function updateAdvanced(rows) {
  const shown = new Set(advancedRows.value);
  const hidden = (config.value.advancedConfig || []).filter(
    (r) => !shown.has(r)
  );
  update({
    advancedConfig: [...hidden, ...rows],
    hdfsAdvancedInitialized: true,
  });
}
watch(
  () => [config.value.file_format_type, config.value.hdfsAdvancedInitialized],
  () => {
    if (props.readonly || config.value.hdfsAdvancedInitialized) return;
    const saved = config.value.advancedConfig || [];
    const names = new Set(saved.map((r) => r.name));
    update({
      hdfsAdvancedInitialized: true,
      advancedConfig: [
        ...saved,
        ...definitions[side]
          .filter((i) => i.group === "扩展参数" && !names.has(i.key))
          .map((i) => ({
            name: i.key,
            value: "",
            description: i.label + "；" + i.description,
          })),
      ],
    });
  },
  { immediate: true }
);
watch(
  () => [
    config.value.schema,
    config.value.read_columns,
    config.value.tables_configs,
    props.upstreamFields,
  ],
  () => {
    let fields = source.value ? columns.value : props.upstreamFields;
    if (source.value && config.value.tables_configs) {
      try {
        const entries =
          typeof config.value.tables_configs === "string"
            ? JSON.parse(config.value.tables_configs)
            : config.value.tables_configs;
        fields = schemaColumns(entries[0]?.schema);
      } catch {
        fields = [];
      }
    }
    if (source.value && config.value.read_columns?.length)
      fields = config.value.read_columns
        .map((name) => fields.find((f) => f.name === name))
        .filter(Boolean);
    emit(
      "schemaChange",
      fields.map((f) => ({ ...f, id: f.id || f.name, primaryKey: false }))
    );
  },
  { deep: true, immediate: true }
);
function required(message, trigger = "change") {
  return [{ required: true, message, trigger }];
}
function newId() {
  return "field_" + Date.now() + "_" + Math.random().toString(36).slice(2);
}
function setColumns(value) {
  update({
    schema: {
      ...((typeof config.value.schema === "object" && config.value.schema) ||
        {}),
      columns: value,
    },
  });
}
function editColumn(index, key, value) {
  setColumns(
    columns.value.map((f, i) => (i === index ? { ...f, [key]: value } : f))
  );
}
function moveColumn(index, step) {
  const next = [...columns.value];
  [next[index], next[index + step]] = [next[index + step], next[index]];
  setColumns(next);
}
watch(
  () => config.value.schema,
  () => {
    schemaJson.value = JSON.stringify({ columns: columns.value }, null, 2);
  },
  { deep: true, immediate: true }
);
function applySchemaJson() {
  try {
    const value = JSON.parse(schemaJson.value);
    if (!Array.isArray(value.columns) && !value.fields) throw Error();
    update({ schema: value });
  } catch {
    ElMessage.error("Schema必须为包含columns数组或fields对象的JSON");
  }
}
// 格式相关参数的可见性随 file_format_type 变化: 切换格式后新格式不再展示的参数不再成立, 一并清空
// (扩展参数行的残留值提交组装时本就会跳过, 这里只清顶层配置键)
function changeFileFormat(format) {
  const next = { ...config.value, file_format_type: format };
  const cleared = {};
  definitions[side].forEach((item) => {
    if (item.group === "扩展参数" || item.key === "file_format_type") return;
    if (visible(item, config.value, side) && !visible(item, next, side))
      cleared[item.key] = typeOf(item.key) === "array" ? [] : "";
  });
  update({ file_format_type: format, ...cleared });
}
function changeDatasource(id) {
  const d = datasource.find(id);
  update({
    datasourceId: id,
    datasourceName: d?.datasourceName || "",
    datasourceType: "HDFS",
    datasourceConfig: parseDatasourceConfig(d),
  });
}
function getData() {
  if (schemaJsonVisible.value) {
    const value = JSON.parse(schemaJson.value);
    if (!Array.isArray(value.columns) && !value.fields)
      throw Error("Schema JSON结构不正确");
    return { ...config.value, schema: value };
  }
  return { ...config.value };
}
async function validate() {
  if (advancedTableRef.value && !advancedTableRef.value.validate())
    return false;
  if (
    !(await formRef.value?.validate().then(
      () => true,
      () => false
    ))
  )
    return false;
  try {
    adapter[side](getData(), {
      fields: props.upstreamFields,
      pending: () => {},
    });
    return true;
  } catch (e) {
    ElMessage.error(e.message);
    return false;
  }
}
defineExpose({ validate, getData });
</script>
