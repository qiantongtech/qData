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
  <!-- 通用描述信息组件：基于 Element Plus el-descriptions，支持字典、时间、标签、格式化 -->
  <div class="descriptions-info">
    <el-descriptions :title="title" :column="column" :border="border">
      <el-descriptions-item
        v-for="(item, index) in normalizedItems"
        :key="index"
        :label-class-name="labelClass"
        :class-name="contentClass"
        :span="item.span ?? 1"
      >
        <template #label>
          <div class="cell-item">
            {{ item.label }}
          </div>
        </template>

        <!-- 自定义插槽: 仅保持单行展示, 完整内容提示由插槽自身负责 -->
        <span v-if="item.slot" class="cell-value">
          <slot :name="item.slot" :item="item" :data="data" />
        </span>

        <!-- 其余类型: 单行省略, 超出时通过原生 title 悬浮展示全部 -->
        <span v-else class="cell-value" :title="tooltipText(item)">
          <!-- 标签类型 -->
          <template v-if="item.type === 'tags'">
            <template
              v-if="
                Array.isArray(resolveValue(item)) && resolveValue(item).length
              "
            >
              <el-tag
                v-for="tag in resolveValue(item)"
                :key="String(tag)"
                class="mr10"
              >
                {{ String(tag) }}
              </el-tag>
            </template>
            <template v-else>{{ placeholder }}</template>
          </template>

          <!-- 字典类型 -->
          <template v-else-if="item.dictOptions">
            <qt-dict-tag
              v-if="hasValue(item)"
              :options="item.dictOptions"
              :value="resolveValue(item)"
            />
            <template v-else>{{ placeholder }}</template>
          </template>

          <!-- 文本类型: 时间 / 自定义格式化 / 普通文本 -->
          <template v-else>{{ displayText(item) }}</template>
        </span>
      </el-descriptions-item>
    </el-descriptions>
  </div>
  <!-- 使用示例：
    <DescriptionsInfo
      title="基础信息"
      :data="detail"
      :items="[
        { label: '文件名称', key: 'fileName' },
        { label: '状态', key: 'status', dictOptions: dp_document_status },
        { label: '标签', key: 'tags', type: 'tags' },
        { label: '创建时间', key: 'createTime', type: 'time' },
        { label: '创建人', key: 'createBy' },
        { label: '更新时间', key: 'updateTime', type: 'time' },
        { label: '备注', key: 'remark', span: 2 },
        { label: '创建类型', key: 'createType', formatter: (v) => v === 1 ? '虚拟资产创建' : '完整资产创建' },
      ]"
    />
  -->
</template>

<script setup name="DescriptionsInfo">
/**
 * 设计说明：
 * - 通用全局组件，统一封装 el-descriptions 的常见展示能力；
 * - 支持四类展示：tags 标签、字典 dictOptions、时间 type='time'、自定义 formatter、普通文本；
 * - items 支持 span、className、key（支持嵌套 a.b.c）、value（直接传值）、dictOptions、formatter；
 * - 通过 props.placeholder 控制空值展示占位符（默认 "-"）；
 * - 通过 props.timeFormat 控制时间格式（默认 "{y}-{m}-{d} {h}:{i}"）；
 * - 布局内置两条统一规则，使用方无需再写覆盖样式：
 *   1. 列均分：表格固定布局，标签列按 labelClass 宽度计，剩余宽度由各内容列均分；
 *   2. 值单行：内容超出显示省略号，悬浮通过原生 title 展示全部。
 */

const { proxy } = getCurrentInstance();

const props = defineProps({
  // 标题（与 el-descriptions 保持一致）
  title: { type: String, default: "" },
  // 数据源对象
  data: { type: Object, default: () => ({}) },
  // 配置项
  items: { type: Array, default: () => [] },
  // 列数
  column: { type: Number, default: 2 },
  // 是否显示边框
  border: { type: Boolean, default: true },
  // 标签类名
  labelClass: { type: String, default: "base-label" },
  // 内容类名
  contentClass: { type: String, default: "base-content" },
  // 空值占位
  placeholder: { type: String, default: "-" },
  // 默认时间格式
  timeFormat: { type: String, default: "{y}-{m}-{d} {h}:{i}" },
});

// 归一化配置项, 防御外部传入非数组
const normalizedItems = computed(() => {
  return Array.isArray(props.items) ? props.items : [];
});

/**
 * 按路径从对象取值, 支持 a.b.c 嵌套路径
 * @param {Object} obj 数据源对象
 * @param {string|number} path 取值路径或直接的键
 * @returns {*} 路径对应的值, 中间层缺失时返回 undefined
 */
function getByPath(obj, path) {
  if (!obj || !path) return undefined;
  if (typeof path !== "string") return obj[path];
  return path.split(".").reduce((acc, k) => (acc ? acc[k] : undefined), obj);
}

/**
 * 解析描述项的原始值: 优先取直接传入的 value, 否则按 key 从数据源取值
 * @param {Object} item 描述项配置
 * @returns {*} 原始值, 未配置 key/value 时返回 undefined
 */
function resolveValue(item) {
  if (typeof item?.value !== "undefined") return item.value;
  if (item?.key) return getByPath(props.data, item.key);
  return undefined;
}

/**
 * 判断描述项的值是否非空
 * @param {Object} item 描述项配置
 * @returns {boolean} 值存在且非空字符串时为 true
 */
function hasValue(item) {
  const val = resolveValue(item);
  return val !== null && val !== undefined && val !== "";
}

/**
 * 文本类描述项的展示值（时间 / 自定义 formatter / 普通文本）
 * @param {Object} item 描述项配置
 * @returns {string} 展示文本, 空值返回占位符
 */
function displayText(item) {
  if (isTimeItem(item)) return formatTime(resolveValue(item)) || props.placeholder;
  if (item.formatter) return stringify(resolveFormatted(item)) || props.placeholder;
  return stringify(resolveValue(item)) || props.placeholder;
}

/**
 * 描述项值对应的完整文本, 供原生 title 悬浮展示全部; 空值/占位符不展示
 * @param {Object} item 描述项配置
 * @returns {string} 完整文本, 无需提示时返回空串
 */
function tooltipText(item) {
  if (item.type === "tags") {
    const val = resolveValue(item);
    return Array.isArray(val)
      ? val.map((tag) => String(tag)).join(", ")
      : stringify(val);
  }
  if (item.dictOptions) {
    if (!hasValue(item)) return "";
    const val = resolveValue(item);
    const list = Array.isArray(val) ? val : String(val).split(",");
    return list
      .map(
        (v) =>
          item.dictOptions.find((opt) => String(opt.value) === String(v))
            ?.label ?? String(v)
      )
      .join(", ");
  }
  const text = displayText(item);
  return text === props.placeholder ? "" : text;
}

/**
 * 判断描述项是否按时间格式展示: 显式 type='time' 或 key 以 time/date 结尾
 * @param {Object} item 描述项配置
 * @returns {boolean} 是否按时间处理
 */
function isTimeItem(item) {
  return (
    item?.type === "time" ||
    (typeof item?.key === "string" && /(time|date)$/i.test(item.key))
  );
}

/**
 * 格式化时间值
 * @param {*} val 原始时间值
 * @returns {string} 按 timeFormat 格式化后的文本, 空值返回空串
 */
function formatTime(val) {
  return val === null || val === undefined
    ? ""
    : proxy.parseTime?.(val, props.timeFormat) ?? val;
}

/**
 * 执行自定义 formatter, formatter 抛错时降级为原始值
 * @param {Object} item 描述项配置
 * @returns {*} formatter 返回值或原始值
 */
function resolveFormatted(item) {
  try {
    const val = resolveValue(item);
    if (item.formatter) {
      return item.formatter(val, props.data, proxy);
    }
    return val;
  } catch {
    return resolveValue(item);
  }
}

/**
 * 将任意值转为可展示文本: 对象转 JSON, 空值转空串
 * @param {*} val 原始值
 * @returns {string} 展示文本
 */
function stringify(val) {
  if (val === null || val === undefined) return "";
  if (typeof val === "object") {
    try {
      return JSON.stringify(val);
    } catch {
      return "";
    }
  }
  return String(val);
}
</script>

<style lang="scss" scoped>
/* 字典多值: 同一项内的多个标签之间留出间距, 避免紧贴在一起 */
:deep(.dict-tag-el + .dict-tag-el),
:deep(.dict-tag-span + .dict-tag-span) {
  margin-left: var(--qt-space-2);
}
/* 标签列固定宽度, 与内容列均分策略配套 */
:deep(.base-label) {
  width: 200px;
  .cell-item {
    display: flex;
    align-items: center;
    gap: var(--qt-space-1);
    font-weight: var(--qt-font-weight-medium);
  }
}
:deep(.el-descriptions__table) {
  table-layout: fixed;
}
.cell-value {
  display: block;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  word-break: normal;
}
</style>
