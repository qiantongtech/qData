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

<!--
    qt-table component
    Description: An Element Plus table wrapper with pagination, sorting, dictionaries, icons, links, and other features.
    Note: Do not modify this component without authorization. Contact wy first if there are any issues.
-->
<template>
  <div class="qt-table" v-loading="controlled ? loading : store.loading">
    <div :class="['qt-table--main', config.table?.class, { 'is-empty': tableData?.length === 0 }]">
      <el-table
        ref="elTableRef"
        :data="tableData"
        v-bind="controlled ? $attrs : config.table"
        :default-sort="controlled ? $attrs['default-sort'] ?? $attrs.defaultSort : defaultTableSort"
        @sort-change="handleSortChange"
        v-if="store.showTable"
      >
        <slot name="columns">
          <template v-for="(column, index) in props.columns" :key="index">
            <el-table-column
                v-bind="getElColumnData(column)"
                v-if="!column.hide"
                :align="column.align || 'center'"
            >
              <template
                  #header
                  v-if="
                    column.tip ||
                    (column.headerTooltip && column.showHeaderTooltip) ||
                    column.required
                  "
              >
                <div class="tip-wrap">
                  <div class="tip-label" :class="{ 'is-required': column.required }">
                    {{ column.label }}
                  </div>
                  <el-tooltip
                      v-if="column.tip"
                      v-bind="column.tip"
                      :effect="column.tip.effect || 'light'"
                      :placement="column.tip.placement || 'top'"
                  >
                    <template #content v-if="column.tip.custom">
                      <div class="tip-content" v-html="column.tip.content"></div>
                    </template>
                    <slot :name="column.tip.slot || 'tip'">
                      <el-icon><InfoFilled /></el-icon>
                    </slot>
                  </el-tooltip>
                  <el-tooltip
                      v-else-if="column.headerTooltip && column.showHeaderTooltip"
                      effect="light"
                      placement="top"
                  >
                    <template #content>
                      <div v-html="column.headerTooltip"></div>
                    </template>
                    <el-icon><InfoFilled /></el-icon>
                  </el-tooltip>
                </div>
              </template>
              <template #default="scope">
                <!-- Empty data processing -->
                <template
                    v-if="
                    column.prop &&
                    !column.slot &&
                    !column.info &&
                    !column.list &&
                    [undefined, null, ''].includes(getPropValue(column.prop, scope.row))
                  "
                >
                  {{ getFormatValue(getPropValue(column.prop, scope.row)) || "-" }}
                </template>

                <!-- dictionary -->
                <qt-dict-tag
                    :options="getDictOptions(column.dict)"
                    v-if="column.dict"
                    :value="getPropValue(column.prop, scope.row)"
                />

                <!-- label -->
                <qt-dict-tag
                  v-if="column.tag && getPropValue(column.prop, scope.row)"
                  v-bind="typeof column.tag === 'object' ? column.tag : {}"
                  :type="
                    (typeof column.tag === 'object' ? column.tag.type : '') ||
                    'primary'
                  "
                  :class="[
                    'qt-table-tag-ellipsis',
                    typeof column.tag === 'object' ? column.tag.class : '',
                  ]"
                  :title="getPropValue(column.prop, scope.row)"
                >
                  {{ getPropValue(column.prop, scope.row) }}
                </qt-dict-tag>

                <!-- link -->
                <el-link
                  v-bind="column.link"
                  :underline="column.link?.underline || 'never'"
                  :type="column.link?.type || 'primary'"
                  v-if="column.link"
                  :class="{ 'qt-table-link-ellipsis': column.showOverflowTooltip }"
                  @click="handleLinkClick(column, scope.row)"
                >
                  {{ getPropValue(column.prop, scope.row) }}
                </el-link>

                <!-- icon -->
                <qt-svg-icon
                    v-bind="column.svg"
                    v-if="column.svg"
                    :icon-class="getPropValue(column.prop, scope.row)"
                />

                <!-- Uniform processing time -->
                <template v-if="column.date">
                  {{
                    [undefined, null, ""].includes(
                      getPropValue(column.prop, scope.row)
                    )
                      ? "-"
                      : parseTime(
                          getPropValue(column.prop, scope.row),
                          column.date === true
                            ? "{y}-{m}-{d} {h}:{i}"
                            : column.date
                        )
                  }}
                </template>

                <!-- Multi-field display -->
                <div
                    v-if="column.list"
                    :class="['flex-column', 'flex-column-gap', column.listClass || 'fz14']"
                    :style="{ alignItems: column.align || 'center' }"
                >
                  <template v-for="(item, i) in column.list" :key="i">
                    <div
                        :class="['flex-center', item.class]"
                        :title="
                        item.title
                          ? getPropValue(item.title, scope.row)
                          : getPropValue(item.prop, scope.row)
                      "
                    >
                      <span v-if="item.label" class="mr5">{{ item.label }}</span>
                      <qt-dict-tag
                        v-if="item.dict"
                        :options="getDictOptions(item.dict)"
                        :value="getPropValue(item.prop, scope.row)"
                      />
                      <span v-else class="text-ellipsis">
                        {{ getPropValue(item.prop, scope.row) || "-" }}
                      </span>
                    </div>
                  </template>
                </div>
                <!-- Information column (icon + title + label / description) -->
                <div v-if="column.info" class="qt-table-info">
                  <div class="qt-table-info__main">
                    <template v-if="column.info.iconSlot">
                      <slot :name="column.info.iconSlot" v-bind="scope" />
                    </template>
                    <img
                      v-else-if="column.info.icon"
                      v-show="getPropValue(column.info.icon, scope.row)"
                      :src="getPropValue(column.info.icon, scope.row)"
                      class="info-icon"
                    />
                    <template v-if="column.info.title">
                      <el-link
                        v-if="column.info.click"
                        type="primary"
                        :underline="false"
                        :title="getPropValue(column.info.title, scope.row)"
                        @click="
                          column.info.click &&
                          column.info.click(scope.row, scope.$index)
                        "
                        class="info-title text-ellipsis"
                      >
                        {{ getPropValue(column.info.title, scope.row) || "-" }}
                      </el-link>
                      <span
                        v-else
                        class="info-title text-ellipsis"
                        :title="getPropValue(column.info.title, scope.row)"
                      >
                        {{ getPropValue(column.info.title, scope.row) || "-" }}
                      </span>
                    </template>
                    <template v-if="column.info.tagGroup">
                      <QtTagGroup
                        v-bind="column.info.tagGroup"
                        :items="getPropValue(column.info.tagGroup.items, scope.row)"
                      />
                    </template>
                    <template v-if="column.info.custom">
                      <slot :name="column.info.custom" v-bind="scope" />
                    </template>
                    <template v-else-if="column.info.tags">
                      <qt-dict-tag
                        v-for="(tag, idx) in column.info.tags"
                        :key="idx"
                        :options="tag.options || getDictOptions(tag.dict)"
                        :value="getPropValue(tag.value, scope.row)"
                        :size="tag.size || 'small'"
                        :type="tag.type || 'primary'"
                        :class="[tag.class || '', idx > 0 ? 'ml4' : '']"
                      />
                    </template>
                    <qt-dict-tag
                      v-else-if="typeof column.info.tag === 'object'"
                      :options="column.info.tag.options || getDictOptions(column.info.tag.dict)"
                      :value="getPropValue(column.info.tag.value, scope.row)"
                      :size="column.info.tag.size || 'small'"
                      :type="column.info.tag.type || 'primary'"
                      :class="['info-tag', column.info.tag.class || '']"
                    />
                    <el-tag
                      v-else-if="
                        column.info.tag &&
                        (typeof column.info.tag === 'function'
                          ? column.info.tag(scope.row)
                          : scope.row[column.info.tag])
                      "
                      type="primary"
                      size="small"
                      class="info-tag"
                    >
                      {{
                        typeof column.info.tag === "function"
                            ? column.info.tag(scope.row)
                            : scope.row[column.info.tag]
                      }}
                    </el-tag>
                  </div>
                  <div
                      v-if="column.info.desc"
                      class="info-desc text-ellipsis"
                      :title="getPropValue(column.info.desc, scope.row)"
                  >
                    {{ getPropValue(column.info.desc, scope.row) || "-" }}
                  </div>
                </div>

                <!-- Custom slot -->
                <slot
                  v-if="scope.$index > -1 && column.slot"
                  :name="column.slot"
                  v-bind="scope"
                  :column_data="column"
                />
              </template>
            </el-table-column>
          </template>
        </slot>

        <template #empty>
          <slot name="empty">
            <div class="empty-bg">
              <span class="empty-bg-image" aria-hidden="true"></span>
              <p>{{ td("common.noData") }}</p>
            </div>
          </slot>
        </template>
      </el-table>
    </div>
    <qt-pagination
      v-if="controlled && total !== undefined"
      v-show="!hideEmptyPagination || total > 0"
      v-model:page="page"
      v-model:limit="limit"
      :total="total"
      v-bind="config.pagination"
      @pagination="emit('pagination', $event)"
    />
    <div
        :class="['qt-table--pagination', config.pagination?.class]"
        v-if="!controlled && !config.notPagination"
    >
      <!-- 分页区上方独立提示行: 悬浮定位, 不占分页布局空间 -->
      <div class="qt-table--tip" v-if="$slots['pagination-tip']">
        <slot name="pagination-tip" />
      </div>
      <el-pagination
        layout="total, sizes, prev, pager, next, jumper"
        :total="store.total"
        v-model:current-page="store.params.pageNum"
        v-model:page-size="store.params.pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        v-bind="config.pagination"
        :background="config.pagination?.background || true"
        :pager-count="config.pagination?.pagerCount || store.pagerCount"
      >
      </el-pagination>
    </div>
  </div>
</template>

<script setup name="QtTable">
import { reactive, computed, nextTick, toRaw } from "vue";

import { useRouter } from "vue-router";

import QtSvgIcon from "@/components/QtSvgIcon/index.vue";
import QtTagGroup from "@/components/QtTagGroup/index.vue";
import { scrollTo } from "@/utils/scroll-to";
import useDefaultLang from "@/composables/useDefaultLang";

defineOptions({
  inheritAttrs: false,
});

/**
 * props
 * @param {columns} table items
 * @param {Function} Method to obtain table data Parameters: params Need to return a Promise
 * @param {Object} config.table table configuration, please see el-table for details
 * @param {Object} config.pagination paging configuration. Please see el-pagination for details.
 * @param {Bollean} config.pagination.notAutoScroll The function specified after turning off paging
 * @param {Bollean} config.initResquest whether to initialize the request
 * @param {Boolean} config.notPagination does not use paging
 * @param {Boolean} config.notPaginationParams does not use the default pagination parameters
 * @param {Boolean} config.autoPagination front-end paging
 * @param {Object|Boolean} config.sort The key required for backend sorting. If true, use the default value.
 * @param {Object|Boolean} config.sort.prop The key of the sort field defaults to: orderByColumn
 * @param {Object|Boolean} config.sort.order The key of the sorting method defaults to: isAsc
 * @param {Array} column.dict dictionary data
 * @param {Object} column.svg svg icon data
 * @param {String} column.svg.color icon color
 * @param {String} column.svg.className icon class name
 * @param {Object} column.link jump parameter The specific parameters integrate el-link+router.push
 * @param {Object} column.slot Custom slot
 * @param {Object} column.date time parameter will automatically format the time and also supports custom formatting
 * @param {events} event callback
 * @param {Function} events.onLinkClick triggered when link is clicked
 * @param {Function} events.onPageSizeChange Pagination - number of items per page
 * @param {Function} events.onPageCurrentChange Pagination - current page
 * @param {Function} events.onSortChange triggered when sorting
 * @param {Function} events.formatParams The last params processed before the request must have a return value
 * @param {Function} events.formatData processing data must have a return value
 */
const props = defineProps({
  config: {
    type: Object,
    default: () => {
      return {};
    },
  },
  columns: {
    type: Array,
    default: () => [],
  },
  func: {
    type: Function,
    default: undefined,
  },
  // Controlled lists retain their page-specific request and sorting logic.
  data: {
    type: Array,
    default: undefined,
  },
  loading: {
    type: Boolean,
    default: false,
  },
  total: {
    type: Number,
    default: undefined,
  },
  refresh: {
    type: Function,
    default: undefined,
  },
  hideEmptyPagination: {
    type: Boolean,
    default: true,
  },
  params: {
    type: Object,
    default: () => {
      return {};
    },
  },
  events: {
    type: Object,
    default: () => {
      return {};
    },
  },
});

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const router = useRouter();

const page = defineModel("page", { type: Number, default: 1 });
const limit = defineModel("limit", { type: Number, default: 10 });
const emit = defineEmits(["pagination"]);
const elTableRef = ref(null);
const controlled = computed(() => typeof props.refresh === "function");

const DEFAULT_PAGE_PARAMS = {
  pageNum: 1,
  pageSize: 10,
};

const store = reactive({
  loading: false,
  params: {},
  total: 0,
  data: [],
  rows: [],
  defaultSort: {},
  sort: {
    prop: "orderByColumn",
    order: "isAsc",
  },
  dict: {},
  showTable: true,
  pagerCount: document.body.clientWidth < 1300 ? 4 : 7,
});

const config = computed(() => {
  // Reserved for subsequent collection and merging of default configuration items...
  return props.config || {};
});

const defaultTableSort = computed(() => {
  const { table } = config.value;
  return table?.defaultSort || store.defaultSort;
});

// tabular data
const tableData = computed(() => {
  if (controlled.value) return props.data ?? [];
  const { notPagination, autoPagination } = config.value;
  if (notPagination) return store.data;
  const { pageNum, pageSize } = store.params;
  if (autoPagination) {
    return store.data.slice((pageNum - 1) * pageSize, pageNum * pageSize);
  }
  return store.data;
});

// Get data
function getList() {
  if (controlled.value) return props.refresh?.();
  if (!props.func) return;
  store.loading = true;
  const { formatParams, formatData } = props.events;
  const { notPagination, autoPagination } = config.value;
  let params = Object.assign({}, store.params, props.params);
  params = formatParams ? formatParams(params) : params;
  props
      .func(params)
      .then((res) => {
        let data = Array.isArray(res.data) ? res.data : res.data.rows;
        if (!notPagination) {
          store.total = res.data.total;
        }
        if (autoPagination) {
          store.total = data.length;
        }
        store.total = store.total || 0;
        data = formatData ? formatData(data, params) : data;
        store.data = data;
        store.loading = false;
        // 列表加载完成后通知业务页面，用于恢复依赖当前行数据的状态同步任务。
        props.events?.onDataLoaded?.(store.data);
      })
      .catch(() => {
        store.loading = false;
        store.data = [];
        store.total = 0;
      });
}

// 按表格 rowKey 更新当前数据行，避免列表刷新后轮询仍只修改旧行对象。
function updateRow(rowKey, patch) {
  const key = props.config?.table?.rowKey || "id";
  const target = store.data.find((item) => String(item?.[key]) === String(rowKey));
  if (target) Object.assign(target, patch);
  return target;
}

// 对多行建立一次索引，避免整库同步批量更新时逐行扫描表格。
function updateRows(rows = []) {
  if (!rows.length) return;
  const key = props.config?.table?.rowKey || "id";
  const index = new Map();
  for (const row of toRaw(store.data)) {
    if (!row) continue;
    const id = String(row[key]);
    if (!index.has(id)) index.set(id, row);
  }
  for (const patch of rows) {
    const row = index.get(String(patch[key]));
    if (row) Object.assign(reactive(row), patch);
  }
}

// Reset data
function resetQuery() {
  if (controlled.value) {
    page.value = 1;
    return getList();
  }
  setupDefaultPageParams();
  getList();
}

// Pagination change-number of pages
function handleSizeChange(pageSize) {
  const { onPageSizeChange } = props.events;
  const { pageNum } = store.params;
  if (pageNum * pageSize > store.total) {
    store.params.pageNum = 1;
  }
  const { pagination } = config.value;
  onPageSizeChange && onPageSizeChange({ ...store.params });
  getList();
  if (pagination?.notAutoScroll) return;
  scrollTo(0, 800);
}

// Pagination change-current page
function handleCurrentChange() {
  const { onPageCurrentChange } = props.events;
  const { pagination } = config.value;
  onPageCurrentChange && onPageCurrentChange({ ...store.params });
  getList();
  if (pagination?.notAutoScroll) return;
  scrollTo(0, 800);
}

// Sort change
function handleSortChange({ column, order, prop }) {
  if (controlled.value) return;
  const { onSortChange } = props.events;
  const index = column.getColumnIndex();
  const data = props.columns[index];
  const sort = store.sort;
  store.params[sort.prop] = data.sortableKey || prop;
  store.params[sort.order] = order;
  onSortChange &&
  onSortChange({ ...store.params, ...props.params }, { ...sort });
  getList();
}

// Filter Column data
function getElColumnData(column) {
  const { hide, dict, link, headerTooltip, showHeaderTooltip, ...otherData } = column;
  // 必填标识仅用于表头渲染, 不透传给 el-table-column
  delete otherData.required;
  if (otherData.width && !otherData.minWidth) {
    otherData.minWidth = otherData.width;
    delete otherData.width;
  }
  // 标签列缩略悬浮提示由 dict-tag 原生 title 实现, 剔除 el-table 气泡避免双重提示
  if (otherData.tag) {
    delete otherData.showOverflowTooltip;
  } else if (
    otherData.prop &&
    otherData.showOverflowTooltip === undefined
  ) {
    // 数据列默认开启超出省略 + 悬浮展示全部, 页面显式配 false 可关闭
    otherData.showOverflowTooltip = { effect: "light" };
  }
  return otherData;
}

// link click event
function handleLinkClick(column, row) {
  const { onLinkClick } = props.events;
  const { type, path, name, external, ...other } = column.link;
  onLinkClick && onLinkClick(column, row);
  if (external) return external(row);
  const params = other.params ? other.params(row) : undefined;
  const query = other.query ? other.query(row) : undefined;
  router.push({
    name,
    path,
    params,
    query,
  });
}

// Get dictionary data
function getDictOptions(key) {
  if (store.dict[key]) return store.dict[key];
  const value = proxy.useDict(key)[key];
  store.dict[key] = value;
  return value;
}

// 获取列字段值, 支持函数
function getPropValue(prop, row) {
  return typeof prop === "function" ? prop(row) : row[prop];
}

// reload
function reload() {
  store.showTable = false;
  nextTick(() => {
    store.showTable = true;
  });
}

// Set paging parameters
function setupDefaultPageParams() {
  const { notPagination, pagination } = config.value;
  if (pagination?.params) {
    const { notPaginationParams } = config.value;
    const defaultParams = notPaginationParams ? { ...DEFAULT_PAGE_PARAMS } : {};
    const params = Object.assign(
        {},
        defaultParams,
        config.value.pagination.params
    );
    for (let key in params) {
      store.params[key] = params[key];
    }
    return;
  }

  if (notPagination) return;

  for (let key in DEFAULT_PAGE_PARAMS) {
    store.params[key] = DEFAULT_PAGE_PARAMS[key];
  }
}

// Initialize sorting parameters
setupDefaultPageParams();

// Initialize sorting parameters
if (config.value.sort) {
  let sort = config.value.sort;
  if (typeof sort == "boolean") {
    sort = { ...store.sort };
  }
  store.sort = { ...sort };
  let defaultSort = defaultTableSort.value;
  if (!Object.keys(defaultSort).length) {
    defaultSort = { prop: "createTime", order: "descending" };
    store.defaultSort = { ...defaultSort };
  }
  store.params[sort.prop] = defaultSort.prop;
  store.params[sort.order] = defaultSort.order;
}

if (!controlled.value && (config.value.initResquest || config.value.initResquest === undefined)) {
  getList();
}

defineExpose({
  getList,
  updateRow,
  updateRows,
  resetQuery,
  reload,
  elTableRef,
});
</script>

