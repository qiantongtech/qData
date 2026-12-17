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
  <div class="endpoint-detail basicInfo">
    <div v-if="!connectorId" class="emptyBg">
      <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
      <p>该任务未选择数据源类型</p>
    </div>

    <template v-else>
      <section
        v-for="(group, index) in groups"
        :key="group.title"
        :class="index > 0 ? 'mt15' : ''"
      >
        <template v-if="group.items">
          <div class="h2-titles row-full mb15">
            {{ group.title }}
          </div>
          <QtDescriptionsInfo
            :data="{}"
            :items="displayItems(group.items)"
            :column="2"
            :border="true"
          />
        </template>

        <!-- 扩展参数复用新增页同一个表格组件, 只读态自带显隐列与工具栏左侧说明 -->
        <template v-else>
          <div class="h2-titles row-full mb15">
            {{ group.title }}
          </div>
          <AdvancedConfigTable
            readonly
            :tip="group.tip"
            :model-value="group.rows(ctx)"
          />
        </template>
      </section>
    </template>
  </div>
</template>

<script setup name="RealtimeSyncEndpointDetail">
import { computed } from "vue";

import { getConnector, getDetailGroups } from "../../connectors/index.js";
import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";

/**
 * 端点只读配置详情: 分组口径由连接器的 detail.js 声明, 本组件只做取值与渲染
 * @props connectorId 数据源标识
 * @props direction source | sink
 * @props endpoint 端点业务结构 { connectorId, config, fields }
 * @props task 任务业务结构
 * @props raw 详情接口原始返回
 */
const props = defineProps({
  connectorId: { type: String, default: "" },
  direction: { type: String, required: true },
  endpoint: { type: Object, default: () => ({ config: {}, fields: [] }) },
  task: { type: Object, default: () => ({}) },
  raw: { type: Object, default: () => ({}) },
});

const groups = computed(() =>
  props.connectorId ? getDetailGroups(props.connectorId, props.direction) : []
);

// 展示描述按这份上下文取数, 平台数据源类型缺失时退回连接器声明的第一种
const ctx = computed(() => ({
  endpoint: props.endpoint,
  config: props.endpoint.config || {},
  fields: props.endpoint.fields || [],
  datasourceType:
    props.endpoint.config?.datasourceType ||
    getConnector(props.connectorId, props.direction)?.datasourceTypes?.[0] ||
    "",
  task: props.task,
  raw: props.raw,
}));

const DESCRIPTION_COLUMNS = 2;

/**
 * el-descriptions 会把超出当前行剩余列数的描述项压缩到行尾:
 * 整行项(span=2)紧跟在半行项之后时会被压成半行。
 * 这里把整行项前的半行项拉满整行, 保证整行项从行首开始;
 * 分组末尾落单的半行项由 el-descriptions 自动补齐整行, 不再补空白占位格。
 * @param {Array<Object>} items 已取值的描述项
 * @returns {Array<Object>} 调整 span 后的描述项
 */
function evenRows(items) {
  let used = 0;
  let prev = null;
  items.forEach((item) => {
    const span = item.span || 1;
    if (span > 1 && used !== 0) {
      // 把上一个半行项拉满整行, 避免行尾留下空白占位格
      prev.span = DESCRIPTION_COLUMNS;
      used = 0;
    }
    prev = item;
    used = (used + Math.min(span, DESCRIPTION_COLUMNS)) % DESCRIPTION_COLUMNS;
  });
  return items;
}

/**
 * 描述项取值: 先按 show 收回当前读取方式/字段选择下不成立的项,
 * 数组按顿号拼接, 标签项与字典项保持数组交给 QtDescriptionsInfo 渲染
 * @param {Array<Object>} items 展示描述里的描述项
 * @returns {Array<Object>} QtDescriptionsInfo 的 items
 */
function displayItems(items) {
  const list = items
    .filter((item) => !item.show || item.show(ctx.value))
    .map((item) => {
      const value = item.get ? item.get(ctx.value) : item.value;
      const dictOptions = resolveDictOptions(item.dictOptions);
      return {
        label: item.label,
        value:
          item.type === "tags" || dictOptions
            ? value
            : Array.isArray(value)
            ? value.join("、")
            : value,
        type: item.type,
        span: item.span,
        dictOptions,
      };
    });
  return evenRows(list);
}

/**
 * 字典项解析: 支持按上下文动态取的字典项, 如数据源类型标签
 * @param {Array|Function} dictOptions 字典项或字典项取值函数
 * @returns {Array|undefined} QtDescriptionsInfo 的 dictOptions
 */
function resolveDictOptions(dictOptions) {
  if (typeof dictOptions === "function") return dictOptions(ctx.value);
  return dictOptions;
}
</script>
