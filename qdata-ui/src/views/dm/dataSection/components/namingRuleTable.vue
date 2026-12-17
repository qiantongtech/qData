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
  <div class="naming-rule-table">
    <qt-wrap
      v-if="wrap"
      :columns="columns"
      :table-ref="wrapRef"
      :config="wrapConfig"
    >
      <template #actions-data>
        <slot name="actions-data" />
      </template>
      <naming-rule-qt-table />
    </qt-wrap>
    <naming-rule-qt-table v-else />
  </div>
</template>

<script setup name="NamingRuleTable">
import { defineComponent, h, nextTick, ref, watch } from "vue";
import { ElButton, ElInput, ElTag, ElSwitch, ElTooltip } from "element-plus";
import QtWrap from "@/components/QtWrap/index.vue";
import QtTable from "@/components/QtTable/index.vue";

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => [],
  },
  readonly: {
    type: Boolean,
    default: false,
  },
  engName: {
    type: String,
    default: "",
  },
  themeDomainCode: {
    type: String,
    default: "",
  },
  showOperation: {
    type: Boolean,
    default: false,
  },
  wrap: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["update:modelValue", "edit", "refresh"]);
const rules = ref([]);
const tableRef = ref(null);
// 供 QtWrap「刷新」按钮调用：命名规则来自详情接口（无独立刷新接口），
// 刷新时通知父级重新拉取详情数据，再经 modelValue 回流刷新表格。
const wrapRef = {
  getList: () => emit("refresh"),
};
const wrapConfig = {
  fullContent: false,
  actions: {
    table: {
      search: false,
      refresh: true,
      columns: true,
    },
  },
};
const tableConfig = {
  notPagination: true,
  table: {
    rowKey: "type",
    stripe: true,
  },
};
// 用 ref（响应式数组）而非 computed：显隐列需要 item.hide 可响应，
// QtWrap 勾选后 QtTable 的 v-if="!column.hide" 才能触发重渲染。
const columns = ref(buildColumns(props.showOperation));

watch(
  () => props.showOperation,
  () => {
    columns.value = buildColumns(props.showOperation);
  }
);

function buildColumns(showOperation) {
  const baseColumns = [
    { label: "逻辑表名", prop: "typeName", width: 120 },
    { label: "表前缀", prop: "tableNamePrefix", slot: "tableNamePrefix", minWidth: 130 },
    { label: "天（T+1）", slot: "dayPrefix", minWidth: 110 },
    { label: "小时（T+h）", slot: "hourPrefix", minWidth: 110 },
    { label: "分钟（T+h）", slot: "minutesPrefix", minWidth: 110 },
    { label: "主题域缩写", slot: "themeDomainFlag", width: 130 },
    { label: "推荐表名预览", slot: "previewName", minWidth: 190, align: "left" },
  ];
  return showOperation
    ? [...baseColumns, { label: "操作", slot: "operation", width: 90 }]
    : baseColumns;
}

const NamingRuleQtTable = defineComponent({
  name: "NamingRuleQtTable",
  setup() {
    return () =>
      h(
        QtTable,
        {
          ref: tableRef,
          columns: columns.value,
          config: tableConfig,
          func: queryNamingRules,
          params: {},
        },
        {
          tableNamePrefix: ({ row }) =>
            props.readonly
              ? h("span", displayValue(row.tableNamePrefix))
              : h(ElInput, {
                  modelValue: row.tableNamePrefix,
                  disabled: true,
                }),
          dayPrefix: ({ row }) => renderSuffixColumn(row, "dayPrefix"),
          hourPrefix: ({ row }) => renderSuffixColumn(row, "hourPrefix"),
          minutesPrefix: ({ row }) => renderSuffixColumn(row, "minutesPrefix"),
          themeDomainFlag: ({ row }) =>
            !isFactRule(row.type)
              ? h("span", "-")
              : props.readonly
                ? h(ElTag, { type: row.themeDomainFlag === "1" ? "success" : "info" }, () => row.themeDomainFlag === "1" ? "是" : "否")
                : h(ElSwitch, {
                  modelValue: row.themeDomainFlag,
                  activeValue: "1",
                  inactiveValue: "0",
                  disabled: props.readonly,
                  "onUpdate:modelValue": (value) =>
                    updateRule(row, "themeDomainFlag", value),
                }),
          previewName: ({ row }) =>
            h(ElTooltip, { content: buildPreview(row), placement: "top" }, {
              default: () => h("span", { class: "preview-name" }, buildPreview(row)),
            }),
          operation: () =>
            h(
              ElButton,
              {
                link: true,
                type: "primary",
                onClick: () => emit("edit"),
              },
              () => "修改"
            ),
        }
      );
  },
});

watch(
  () => props.modelValue,
  (value) => {
    rules.value = normalizeRules(value);
    nextTick(() => tableRef.value?.getList());
  },
  { immediate: true, deep: true }
);

function queryNamingRules() {
  return Promise.resolve({
    data: rules.value,
  });
}

function normalizeRules(value) {
  const source = Array.isArray(value) ? value : [];
  return source.map((item) => ({
    ...item,
    type: Number(item.type),
    tableNamePrefix: String(item.tableNamePrefix ?? ""),
    dayPrefix: normalizeSuffix(item.dayPrefix, ""),
    hourPrefix: normalizeSuffix(item.hourPrefix, ""),
    minutesPrefix: normalizeSuffix(item.minutesPrefix, ""),
    themeDomainFlag: isFactRule(item.type) ? String(item.themeDomainFlag ?? "0") : "0",
  }));
}

function normalizeSuffix(value, fallback) {
  if (value === null || value === undefined) return fallback;
  const suffix = String(value).trim();
  return suffix === "-" ? fallback : suffix;
}

function isFactRule(type) {
  return Number(type) === 2 || Number(type) === 3;
}

function updateRule(row, key, value) {
  if (props.readonly) return;
  row[key] = value;
  emit(
    "update:modelValue",
    rules.value.map(toPayloadRule)
  );
  nextTick(() => tableRef.value?.getList());
}

function toPayloadRule(item) {
  return {
    id: item.id,
    dataSectionId: item.dataSectionId,
    type: item.type,
    typeName: item.typeName,
    tableNamePrefix: item.tableNamePrefix,
    dayPrefix: item.dayPrefix,
    hourPrefix: item.hourPrefix,
    minutesPrefix: item.minutesPrefix,
    themeDomainFlag: item.themeDomainFlag,
    description: item.description,
    remark: item.remark,
  };
}

function displayValue(value) {
  return value || "-";
}

function isSuffixEditable(type, key) {
  return [1, 2, 3, 4].includes(Number(type)) &&
    ["dayPrefix", "hourPrefix", "minutesPrefix"].includes(key);
}

function renderSuffixColumn(row, key) {
  if (props.readonly) return h("span", displayValue(row[key]));
  const editable = isSuffixEditable(row.type, key);
  const inputProps = {
    modelValue: row[key],
    maxlength: 512,
    placeholder: "-",
    disabled: !editable,
  };
  if (editable) {
    inputProps["onUpdate:modelValue"] = (value) => updateRule(row, key, value);
  }
  return h(ElInput, inputProps);
}

function normalizeDaySuffix(value) {
  const suffix = String(value || "").trim();
  return suffix === "-" ? "" : suffix;
}

function buildPreview(rule) {
  const prefix = String(rule.tableNamePrefix ?? "");
  const daySuffix = normalizeDaySuffix(rule.dayPrefix);

  switch (Number(rule.type)) {
    case 5:
      return `${prefix}order`;
    case 6:
      return `${prefix}order_dashboard`;
    case 1:
      return `${prefix}customer${daySuffix}`;
    case 2:
      return `${prefix}${rule.themeDomainFlag === "1" ? "order_" : ""}fulfillment${daySuffix}`;
    case 3:
      return `${prefix}${rule.themeDomainFlag === "1" ? "trade_" : ""}payment${daySuffix}`;
    case 4:
      return `${prefix}order${daySuffix}`;
    default:
      return "-";
  }
}

defineExpose({
  getList: () => tableRef.value?.getList(),
  resetQuery: () => tableRef.value?.resetQuery(),
  reload: () => tableRef.value?.reload(),
});
</script>

<style scoped lang="scss">
.naming-rule-table :deep(.qt-wrap--content.full) {
  padding: 0;
  min-height: auto;
  box-shadow: none;
}

.naming-rule-table :deep(.preview-name) {
  display: block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--el-text-color-regular);
}

.rule-tip {
  margin-top: 10px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>
