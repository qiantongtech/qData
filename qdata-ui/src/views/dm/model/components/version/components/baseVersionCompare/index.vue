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
  <div class="app-container stagingIndex" v-loading="loading">
    <div class="version-info">
      <div class="border-item" v-for="item in data" :key="item.key">
        <div class="border-item-head">
          <div class="head-left">
            <span class="head-title">{{
              item.key == "current" ? "基准版本" : "对比版本"
            }}</span>
            <span v-if="item.key == 'current'" class="legend-text legend-colors">
              <span class="legend-danger">红色</span>代表删除，<span class="legend-success">绿色</span>代表新增，<span class="legend-warning">黄色</span>代表修改
            </span>
          </div>
          <div class="version">
            <el-select
              :model-value="item.selectedVersion"
              placeholder="请选择版本"
              class="version-select"
              @update:model-value="handleVersionChange(item, $event)"
            >
              <el-option
                v-for="version in versionOptions"
                :key="version.value"
                :label="version.label"
                :value="version.value"
              />
            </el-select>
          </div>
        </div>
        <div class="border-item-body">
          <qt-detail-header
            :data="item"
            :items="detailItems"
            mode="free"
            type="dialog"
            style="padding-bottom: 0"
          >
            <!-- 动态透传父组件传入的插槽 -->
            <template
              v-for="col in detailItems"
              :key="col.slot"
              #[col.slot]="{ data: rowData }"
            >
              <slot
                :name="col.slot"
                :data="rowData"
                :item="item"
                :changeClass="getInfoChangeClass(col.key, item)"
              >
                <span
                  :class="getInfoChangeClass(col.key, item)"
                  :data="rowData[col.key]"
                >
                  {{ rowData[col.key] ?? "-" }}
                </span>
              </slot>
            </template>
          </qt-detail-header>
        </div>
      </div>
    </div>

    <div class="version-body" v-if="showTable">
      <div class="border-item flex-1-hidden">
        <div class="border-item-head" style="flex-shrink: 0">
          <div class="head-left">
            <span class="head-title">全部字段</span>
          </div>
          <div class="table-search-bar">
            <el-input
              v-model="searchKeyword"
              placeholder="请输入字段名称"
              clearable
              class="search-input"
              @input="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
        </div>
        <div class="border-item-body flex-1-hidden">
          <div class="version-compare">
            <!-- 左边：基准版本 -->
            <div class="table-wrap">
              <qt-table
                ref="currentTableRef"
                v-if="!loading"
                v-bind="currentTable"
                :key="tableKey"
              >
                <template #engName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('engName', row),
                    }"
                  >
                    {{ row.engName || "-" }}
                  </span>
                </template>
                <template #cnName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('cnName', row),
                    }"
                  >
                    {{ row.cnName || "-" }}
                  </span>
                </template>
                <template #columnType="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('columnType', row),
                    }"
                  >
                    <qt-dict-tag
                      v-if="row.columnType"
                      dict="column_type"
                      :value="row.columnType"
                    />
                    <span v-else>-</span>
                  </span>
                </template>
                <template #columnCat="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('columnCat', row),
                    }"
                  >
                    {{ columnCategoryLabel(row.columnCat) }}
                  </span>
                </template>
                <template #dimensionName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom':
                        isCellChanged('dimensionName', row) ||
                        isCellChanged('dimensionRelations', row),
                    }"
                  >
                    <qt-collapse-tag-list
                      v-if="getDimensionRelations(row).length > 0"
                      :tags="getDimensionRelations(row)"
                      :label-key="dimensionRelationLabel"
                      :closable="false"
                      :show-tooltip="true"
                    />
                    <span v-else>-</span>
                  </span>
                </template>
                <template #columnLength="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('columnLength', row),
                    }"
                  >
                    {{
                      row.columnLength || row.columnLength === 0
                        ? row.columnLength
                        : "-"
                    }}
                  </span>
                </template>
                <template #columnScale="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('columnScale', row),
                    }"
                  >
                    {{
                      row.columnScale || row.columnScale === 0
                        ? row.columnScale
                        : "-"
                    }}
                  </span>
                </template>
                <template #defaultValue="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('defaultValue', row),
                    }"
                  >
                    {{
                      row.defaultValue || row.defaultValue === 0
                        ? row.defaultValue
                        : "-"
                    }}
                  </span>
                </template>
                <template #fieldConstraint="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom':
                        isCellChanged('remark', row) ||
                        isCellChanged('nullableFlag', row) ||
                        isCellChanged('pkFlag', row),
                    }"
                  >
                    {{ fieldConstraintLabel(row) }}
                  </span>
                </template>
                <template #dataElemName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('dataElemName', row),
                    }"
                  >
                    <span v-if="row.dataElemName">{{ row.dataElemName }}</span>
                    <span v-else class="empty-placeholder">-</span>
                  </span>
                </template>
                <template #dataElemCodeName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged(
                        'dataElemCodeName',
                        row
                      ),
                    }"
                  >
                    <span v-if="row.dataElemCodeName">{{
                      row.dataElemCodeName
                    }}</span>
                    <span v-else class="empty-placeholder">-</span>
                  </span>
                </template>
                <template #nullableFlag="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('nullableFlag', row),
                    }"
                  >
                    {{
                      row.nullableFlag === "1" ||
                      row.nullableFlag === "是" ||
                      row.nullableFlag === true
                        ? "是"
                        : "否"
                    }}
                  </span>
                </template>
                <template #pkFlag="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('pkFlag', row),
                    }"
                  >
                    {{
                      row.pkFlag === "1" ||
                      row.pkFlag === "是" ||
                      row.pkFlag === true
                        ? "是"
                        : "否"
                    }}
                  </span>
                </template>
                <template #description="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('description', row),
                    }"
                  >
                    {{ row.description || "-" }}
                  </span>
                </template>
                <template #objName="{ row }">
                  <div
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom':
                        isCellChanged('entityName', row) ||
                        isCellChanged('metricName', row),
                    }"
                  >
                    <div class="obj-name-wrapper" v-if="getDisplayObjName(row)">
                      <span class="obj-icon-slot">
                        <el-tooltip
                          v-if="getObjInfo(row).icon"
                          :content="getObjInfo(row).label"
                          placement="top"
                        >
                          <img :src="getObjInfo(row).icon" class="obj-icon" />
                        </el-tooltip>
                      </span>
                      <span class="obj-name-text">{{
                        getDisplayObjName(row)
                      }}</span>
                    </div>
                    <span v-else>-</span>
                  </div>
                </template>
              </qt-table>
            </div>

            <div class="compare-divider"></div>

            <!-- 右边：对比版本 -->
            <div class="table-wrap">
              <qt-table
                ref="compareTableRef"
                v-if="!loading"
                v-bind="compareTable"
                :key="'compare-' + tableKey"
              >
                <template #engName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('engName', row),
                    }"
                  >
                    {{ row.engName || "-" }}
                  </span>
                </template>
                <template #cnName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('cnName', row),
                    }"
                  >
                    {{ row.cnName || "-" }}
                  </span>
                </template>
                <template #columnType="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('columnType', row),
                    }"
                  >
                    <qt-dict-tag
                      v-if="row.columnType"
                      dict="column_type"
                      :value="row.columnType"
                    />
                    <span v-else>-</span>
                  </span>
                </template>
                <template #columnCat="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('columnCat', row),
                    }"
                  >
                    {{ columnCategoryLabel(row.columnCat) }}
                  </span>
                </template>
                <template #dimensionName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom':
                        isCellChanged('dimensionName', row) ||
                        isCellChanged('dimensionRelations', row),
                    }"
                  >
                    <qt-collapse-tag-list
                      v-if="getDimensionRelations(row).length > 0"
                      :tags="getDimensionRelations(row)"
                      :label-key="dimensionRelationLabel"
                      :closable="false"
                      :show-tooltip="true"
                    />
                    <span v-else>-</span>
                  </span>
                </template>
                <template #columnLength="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('columnLength', row),
                    }"
                  >
                    {{
                      row.columnLength || row.columnLength === 0
                        ? row.columnLength
                        : "-"
                    }}
                  </span>
                </template>
                <template #columnScale="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('columnScale', row),
                    }"
                  >
                    {{
                      row.columnScale || row.columnScale === 0
                        ? row.columnScale
                        : "-"
                    }}
                  </span>
                </template>
                <template #defaultValue="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('defaultValue', row),
                    }"
                  >
                    {{
                      row.defaultValue || row.defaultValue === 0
                        ? row.defaultValue
                        : "-"
                    }}
                  </span>
                </template>
                <template #fieldConstraint="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom':
                        isCellChanged('remark', row) ||
                        isCellChanged('nullableFlag', row) ||
                        isCellChanged('pkFlag', row),
                    }"
                  >
                    {{ fieldConstraintLabel(row) }}
                  </span>
                </template>
                <template #dataElemName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('dataElemName', row),
                    }"
                  >
                    <span v-if="row.dataElemName">{{ row.dataElemName }}</span>
                    <span v-else class="empty-placeholder">-</span>
                  </span>
                </template>
                <template #dataElemCodeName="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged(
                        'dataElemCodeName',
                        row
                      ),
                    }"
                  >
                    <span v-if="row.dataElemCodeName">{{
                      row.dataElemCodeName
                    }}</span>
                    <span v-else class="empty-placeholder">-</span>
                  </span>
                </template>
                <template #nullableFlag="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('nullableFlag', row),
                    }"
                  >
                    {{
                      row.nullableFlag === "1" ||
                      row.nullableFlag === "是" ||
                      row.nullableFlag === true
                        ? "是"
                        : "否"
                    }}
                  </span>
                </template>
                <template #pkFlag="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('pkFlag', row),
                    }"
                  >
                    {{
                      row.pkFlag === "1" ||
                      row.pkFlag === "是" ||
                      row.pkFlag === true
                        ? "是"
                        : "否"
                    }}
                  </span>
                </template>
                <template #description="{ row }">
                  <span
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom': isCellChanged('description', row),
                    }"
                  >
                    {{ row.description || "-" }}
                  </span>
                </template>
                <template #objName="{ row }">
                  <div
                    v-if="!row.isEmpty"
                    :class="{
                      'cell-changed-custom':
                        isCellChanged('entityName', row) ||
                        isCellChanged('metricName', row),
                    }"
                  >
                    <div class="obj-name-wrapper" v-if="getDisplayObjName(row)">
                      <span class="obj-icon-slot">
                        <el-tooltip
                          v-if="getObjInfo(row).icon"
                          :content="getObjInfo(row).label"
                          placement="top"
                        >
                          <img :src="getObjInfo(row).icon" class="obj-icon" />
                        </el-tooltip>
                      </span>
                      <span class="obj-name-text">{{
                        getDisplayObjName(row)
                      }}</span>
                    </div>
                    <span v-else>-</span>
                  </div>
                </template>
              </qt-table>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="BaseVersionCompare">
import {
  reactive,
  computed,
  ref,
  onMounted,
  onActivated,
  getCurrentInstance,
} from "vue";
import { useRoute } from "vue-router";
import { Search } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import { formatVersion } from "@/utils/anivia";
import { getEntityInfoByCat } from "@/views/dm/model/components/businessEntitySelector.vue";

const { proxy } = getCurrentInstance();
const { dim_column_cat, dwd_column_cat, dws_column_cat } = proxy.useDict(
  "dim_column_cat",
  "dwd_column_cat",
  "dws_column_cat"
);

const columnCategoryOptions = computed(() => {
  if (route.path.includes("/dimension")) return dim_column_cat.value || [];
  if (route.path.includes("/fact")) return dwd_column_cat.value || [];
  if (route.path.includes("/summaryLogicTable"))
    return dws_column_cat.value || [];
  return [{ label: "普通字段", value: "2" }];
});

const columnCategoryLabel = (value) => {
  return (
    columnCategoryOptions.value.find(
      (item) => String(item.value) === String(value)
    )?.label || "-"
  );
};

const getObjInfo = (row) => {
  return getEntityInfoByCat(row.columnCat);
};

const getDisplayObjName = (row) => {
  return row.entityName || row.metricName || "";
};

const dimensionRelationLabel = (dim) => {
  if (!dim) return "";
  if (typeof dim === "string") return dim;
  return dim.name || "";
};

const getDimensionRelations = (row) => {
  if (!row.dimensionRelations) return [];
  try {
    let rels = row.dimensionRelations;
    if (typeof rels === "string") {
      // 尝试解析，如果解析失败则作为普通字符串处理
      if (rels.startsWith("[") || rels.startsWith("{")) {
        rels = JSON.parse(rels);
      } else {
        return [{ name: rels }];
      }
    }
    if (Array.isArray(rels)) {
      return rels;
    } else if (typeof rels === "object" && rels !== null) {
      return [rels];
    }
  } catch (e) {
    return [{ name: row.dimensionRelations }];
  }
  return [];
};

const fieldConstraintOptions = [
  { label: "非空", value: "NOT_NULL" },
  { label: "唯一性", value: "UNIQUE" },
];

const parseFieldConstraints = (field) => {
  const constraints = [];
  if (String(field.nullableFlag) === "1" || field.required)
    constraints.push("NOT_NULL");
  const match = String(field.remark || "").match(
    /__FIELD_CONSTRAINTS__=([^;]*);?/
  );
  if (match?.[1]) {
    match[1].split(",").forEach((value) => {
      if (value && !constraints.includes(value)) constraints.push(value);
    });
  }
  if (
    (String(field.pkFlag) === "1" || field.primaryKey) &&
    !constraints.includes("UNIQUE")
  )
    constraints.push("UNIQUE");
  return constraints;
};

const fieldConstraintLabel = (field) => {
  const labels = parseFieldConstraints(field).map(
    (value) =>
      fieldConstraintOptions.find((item) => item.value === value)?.label ||
      value
  );
  if (String(field.pkFlag) === "1" || field.primaryKey) labels.unshift("主键");
  return [...new Set(labels)].join(" / ") || "无";
};

const props = defineProps({
  detailItems: {
    type: Array,
    required: true,
  },
  fetchApi: {
    type: Function,
    required: true,
  },
  // 版本列表查询接口，需返回分页格式的日志版本数据
  versionListApi: {
    type: Function,
    default: null,
  },
  // 版本比对接口
  compareApi: {
    type: Function,
    default: null,
  },
  sessionKey: {
    type: String,
    default: "",
  },
  compareValueGetter: {
    type: Function,
    default: (prop, data) => data[prop],
  },
  // 暂时保留用于假数据的生成逻辑，后续可替换为标准 API
  getMockVersionData: {
    type: Function,
    default: null,
  },
  showTable: {
    type: Boolean,
    default: true,
  },
});

const route = useRoute();

const loading = ref(true);
const data = ref([]);
const tableKey = ref(0);
const realTableInfoRef = ref({});

const currentTableRef = ref(null);
const compareTableRef = ref(null);
const searchKeyword = ref("");

// 无版本列表接口时的兜底选项
const FALLBACK_VERSION_OPTIONS = [
  { label: `${formatVersion(2)} (最新)`, value: "2" },
  { label: formatVersion(1), value: "1" },
  { label: formatVersion(0), value: "0" },
];

const versionOptions = ref([...FALLBACK_VERSION_OPTIONS]);

/**
 * 拉取当前模型的版本下拉选项
 * @returns {Promise<void>}
 */
const fetchVersionOptions = async () => {
  if (!props.versionListApi) return;
  const modelId = route.query.tableId || route.query.id;
  if (!modelId) return;
  try {
    const res = await props.versionListApi({
      modelId,
      pageNum: 1,
      pageSize: 100,
    });
    const rows = res?.data?.rows || [];
    if (!rows.length) return;
    versionOptions.value = rows
      .slice()
      .sort((a, b) => Number(b.version) - Number(a.version))
      .map((row, index) => ({
        label: `${formatVersion(row.version)}${index === 0 ? " (最新)" : ""}`,
        value: String(row.version),
      }));
  } catch (e) {
    console.error(e);
  }
};

/**
 * 解析基准版本：固定取最新版本
 * @returns {string}
 */
const resolveCurrentVersion = () => {
  return versionOptions.value[0]?.value || "1.0.2";
};

/**
 * 解析对比版本：优先取路由选中的版本，兜底取基准版本的上一历史版本
 * @param {string} currentVersion 基准版本值
 * @returns {string}
 */
const resolveCompareVersion = (currentVersion) => {
  const queryVersion =
    route.query.version != null && route.query.version !== ""
      ? String(route.query.version)
      : "";
  const matched = versionOptions.value.find(
    (item) => item.value === queryVersion
  );
  if (matched) return matched.value;

  const currentIndex = versionOptions.value.findIndex(
    (item) => item.value === currentVersion
  );
  if (currentIndex >= 0 && currentIndex + 1 < versionOptions.value.length) {
    return versionOptions.value[currentIndex + 1].value;
  }
  return (
    versionOptions.value[versionOptions.value.length - 1]?.value || "1.0.0"
  );
};

const initData = async () => {
  loading.value = true;

  let realTableInfo = {};
  const targetId = route.query.tableId || route.query.id;
  if (targetId) {
    try {
      const sessionData = props.sessionKey
        ? sessionStorage.getItem(props.sessionKey)
        : null;
      if (sessionData) {
        realTableInfo = JSON.parse(sessionData);
      } else if (props.fetchApi) {
        const res = await props.fetchApi(targetId);
        if (res && res.data) {
          realTableInfo = res.data;
        }
      }
    } catch (e) {
      console.error(e);
    }
  }
  realTableInfoRef.value = realTableInfo;

  await fetchVersionOptions();

  const currentVersion = resolveCurrentVersion();
  const targetCompareVersion = resolveCompareVersion(currentVersion);

  await loadCompareData(currentVersion, targetCompareVersion);
};

const loadCompareData = async (currentVersion, compareVersion) => {
  let currentData = null;
  let compareData = null;
  const realTableInfo = realTableInfoRef.value || {};

  if (props.compareApi) {
    const targetId = route.query.tableId || route.query.id;
    try {
      const res = await props.compareApi({
        id: targetId,
        version: currentVersion,
        compareVersion: compareVersion,
      });
      if (res && res.data) {
        // Merge realTableInfo to keep fields like dataSectionName that might not be in the log API
        currentData = { ...realTableInfo, ...(res.data.current || {}) };
        compareData = { ...realTableInfo, ...(res.data.compare || {}) };

        // Ensure columnLogList exists
        currentData.columnLogList = res.data.current?.columnLogList || [];
        compareData.columnLogList = res.data.compare?.columnLogList || [];
      }
    } catch (e) {
      console.error(e);
    }
  }

  if (!currentData || !compareData) {
    if (props.getMockVersionData) {
      currentData = props.getMockVersionData(currentVersion, realTableInfo);
      compareData = props.getMockVersionData(compareVersion, realTableInfo);
    } else {
      currentData = { columnLogList: [] };
      compareData = { columnLogList: [] };
    }
  }

  alignColumns(currentData.columnLogList, compareData.columnLogList);

  data.value = [
    { key: "current", selectedVersion: currentVersion, ...currentData },
    { key: "compare", selectedVersion: compareVersion, ...compareData },
  ];

  tableKey.value++;
  loading.value = false;
};

const alignColumns = (currentList, compareList) => {
  // columnId 是字段的逻辑唯一标识，不同版本的同一个字段 columnId 相同
  const currentMap = new Map(
    currentList.map((c) => [c.columnId || c.cnName, c])
  );
  const compareMap = new Map(
    compareList.map((c) => [c.columnId || c.cnName, c])
  );

  // 同步两边的 changeType 和 changedFields (与 meta 保持一致，使用后端的 changeType)
  currentList.forEach((col) => {
    const compareCol = compareMap.get(col.columnId || col.cnName);
    if (compareCol) {
      col.changeType = compareCol.changeType || col.changeType || "0";
      col.changedFields = compareCol.changedFields || col.changedFields;
    } else {
      col.changeType = "1"; // 新增
    }
  });

  compareList.forEach((col) => {
    const currentCol = currentMap.get(col.columnId || col.cnName);
    if (currentCol) {
      col.changeType = currentCol.changeType || col.changeType || "0";
      col.changedFields = currentCol.changedFields || col.changedFields;
    } else {
      col.changeType = "3"; // 删除
    }
  });

  // 获取所有出现的字段 ID 集合，并计算出每个字段最终的 changeType（优先级："0"无变化 < "2"修改 < "1"新增 < "3"删除）
  const allIds = Array.from(
    new Set([
      ...currentList.map((c) => c.columnId || c.cnName),
      ...compareList.map((c) => c.columnId || c.cnName),
    ])
  );

  const getSortWeight = (id) => {
    const curr = currentMap.get(id);
    const comp = compareMap.get(id);
    const type = curr ? curr.changeType : comp ? comp.changeType : "0";
    // 排序权重：无变化 (0) -> 修改 (2) -> 新增 (1) -> 删除 (3)
    if (type === "0") return 0;
    if (type === "2") return 1;
    if (type === "1") return 2;
    if (type === "3") return 3;
    return 0;
  };

  // 根据最终的 changeType 权重进行排序
  allIds.sort((a, b) => getSortWeight(a) - getSortWeight(b));

  // 左右不要空行占位，那就不用强行补齐长度，各自只保留自己真实拥有的字段，但顺序都按 allIds 排
  const sortedCurrentList = [];
  const sortedCompareList = [];

  allIds.forEach((id) => {
    const currItem = currentMap.get(id);
    const compItem = compareMap.get(id);

    if (currItem) {
      sortedCurrentList.push(currItem);
    }

    if (compItem) {
      sortedCompareList.push(compItem);
    }
  });

  currentList.splice(0, currentList.length, ...sortedCurrentList);
  compareList.splice(0, compareList.length, ...sortedCompareList);
};

const handleVersionChange = (item, value) => {
  const currentItem = data.value.find((d) => d.key === "current");
  const compareItem = data.value.find((d) => d.key === "compare");
  if (!currentItem || !compareItem) return;

  // 用候选值模拟选择后的配对进行校验，校验失败则不更新下拉框的值
  const currentVal =
    item.key === "current" ? value : currentItem.selectedVersion;
  const compareVal =
    item.key === "compare" ? value : compareItem.selectedVersion;
  const currentIndex = versionOptions.value.findIndex(
    (v) => v.value === currentVal
  );
  const compareIndex = versionOptions.value.findIndex(
    (v) => v.value === compareVal
  );

  if (currentIndex > compareIndex) {
    ElMessage.warning("基准版本不能比对比版本新，请重新选择版本");
    return;
  }

  item.selectedVersion = value;
  loading.value = true;

  // We fetch data based on the new selected versions
  loadCompareData(currentVal, compareVal).then(() => {
    setTimeout(() => {
      currentTableRef.value?.getList?.();
      compareTableRef.value?.getList?.();
    }, 0);
  });
};

const getInfoChangeClass = (prop, row) => {
  const currentData = data.value.find((item) => item.key === "current");
  const compareData = data.value.find((item) => item.key === "compare");

  if (!currentData || !compareData || !row) return "";

  let currentVal = props.compareValueGetter(prop, currentData);
  let compareVal = props.compareValueGetter(prop, compareData);

  const strCurrent = String(currentVal ?? "").trim();
  const strCompare = String(compareVal ?? "").trim();

  if (strCurrent !== strCompare) {
    if (strCurrent && !strCompare) {
      return "cell-added-custom";
    } else if (!strCurrent && strCompare) {
      return "cell-deleted-custom";
    } else {
      return "cell-changed-custom";
    }
  }
  return "";
};

const isCellChanged = (prop, row) => {
  if (row.isEmpty) return false;
  
  // 如果这一行是新增或删除的，那么整行已经是绿色/红色了，不需要再把里面的单元格标记为黄色（修改）
  if (row.changeType === "1" || row.changeType === "3") {
    return false;
  }

  // 直接比较两边的数据是否不同
  const currentData = data.value.find((item) => item.key === "current");
  const compareData = data.value.find((item) => item.key === "compare");

  if (!currentData || !compareData) return false;

  const currentCol = currentData.columnLogList.find(
    (col) => (col.columnId || col.cnName) === (row.columnId || row.cnName)
  );
  const compareCol = compareData.columnLogList.find(
    (col) => (col.columnId || col.cnName) === (row.columnId || row.cnName)
  );

  if (!currentCol || !compareCol || currentCol.isEmpty || compareCol.isEmpty)
    return false;

  return currentCol[prop] !== compareCol[prop];
};

const handleSearch = () => {
  tableKey.value++;
  setTimeout(() => {
    currentTableRef.value?.getList?.();
    compareTableRef.value?.getList?.();
  }, 0);
};

const filterData = (list) => {
  if (!searchKeyword.value) return list;
  const keyword = searchKeyword.value.toLowerCase();
  return list.filter(
    (item) =>
      (item.cnName && item.cnName.toLowerCase().includes(keyword)) ||
      (item.engName && item.engName.toLowerCase().includes(keyword))
  );
};

const currentTableData = computed(() => {
  return data.value.find((item) => item.key === "current")?.columnLogList || [];
});

const compareTableData = computed(() => {
  return data.value.find((item) => item.key === "compare")?.columnLogList || [];
});

const isSourceTable = computed(() => route.path.includes("/sourceTable"));
const isSummaryLogicTable = computed(() =>
  route.path.includes("/summaryLogicTable")
);
const isDimensionTable = computed(() => route.path.includes("/dimension"));
const isFactTable = computed(() => route.path.includes("/fact"));

const tableColumns = computed(() => {
  if (isSourceTable.value) {
    return [
      { label: "中文名称", align: "left", minWidth: 125, slot: "cnName" },
      {
        label: "英文名称",
        align: "left",
        minWidth: 150,
        slot: "engName",
        showOverflowTooltip: { effect: "light" },
      },
      { label: "字段类型", width: 145, slot: "columnType", align: "left" },
      { label: "字段长度", width: 120, slot: "columnLength" },
      { label: "是否可空", width: 100, slot: "nullableFlag" },
      { label: "是否主键", width: 100, slot: "pkFlag" },
    ];
  }

  if (isSummaryLogicTable.value) {
    return [
      {
        label: "字段英文名",
        align: "left",
        minWidth: 150,
        slot: "engName",
        showOverflowTooltip: { effect: "light" },
      },
      { label: "字段中文名", align: "left", minWidth: 125, slot: "cnName" },
      {
        label: "描述",
        align: "left",
        minWidth: 200,
        slot: "description",
        showOverflowTooltip: { effect: "light" },
      },
      { label: "字段类型", width: 120, slot: "columnCat" },
      { label: "数据类型", width: 120, slot: "columnType", align: "left" },
      {
        label: "对应对象/指标",
        width: 150,
        slot: "objName",
        align: "left",
        showOverflowTooltip: { effect: "light" },
      },
      { label: "是否主键", width: 100, slot: "pkFlag" },
    ];
  }

  if (isDimensionTable.value || isFactTable.value) {
    return [
      {
        label: "字段英文名称",
        align: "left",
        minWidth: 150,
        slot: "engName",
        showOverflowTooltip: { effect: "light" },
      },
      { label: "字段中文名称", align: "left", minWidth: 125, slot: "cnName" },
      { label: "数据类型", width: 145, slot: "columnType", align: "left" },
      { label: "字段类别", width: 90, slot: "columnCat" },
      { label: "关联维度", minWidth: 130, slot: "dimensionName" },
      { label: "属性长度", width: 180, slot: "columnLength" },
      { label: "小数位数", width: 180, slot: "columnScale" },
      {
        label: "默认值",
        width: 130,
        slot: "defaultValue",
        showOverflowTooltip: { effect: "light" },
      },
      { label: "字段约束", minWidth: 260, slot: "fieldConstraint" },
      {
        label: "标准数据元",
        minWidth: 180,
        align: "left",
        slot: "dataElemName",
      },
      {
        label: "标准代码表",
        minWidth: 180,
        align: "left",
        slot: "dataElemCodeName",
      },
    ];
  }

  return [];
});

const currentTable = reactive({
  config: {
    notPagination: true,
    table: {
      height: "100%",
      style: { width: "100%", height: "100%" },
      rowClassName: ({ row }) => {
        if (row.isEmpty) return "";
        if (row.changeType === "1") return "row-state-1";
        if (row.changeType === "3") return "row-state-3";
        return "";
      },
    },
  },
  columns: tableColumns,
  func: () => {
    return new Promise((resolve) => {
      resolve({ data: filterData(currentTableData.value) });
    });
  },
});

const compareTable = reactive({
  config: {
    notPagination: true,
    table: {
      height: "100%",
      style: { width: "100%", height: "100%" },
      rowClassName: ({ row }) => {
        if (row.isEmpty) return "";
        if (row.changeType === "1") return "row-state-1";
        if (row.changeType === "3") return "row-state-3";
        return "";
      },
    },
  },
  columns: tableColumns,
  func: () => {
    return new Promise((resolve) => {
      resolve({ data: filterData(compareTableData.value) });
    });
  },
});

onMounted(() => {
  initData();
});

onActivated(() => {
  initData();
});
</script>

<style lang="scss" scoped>
@import "@/views/dm/model/components/version/compare.scss";

.obj-name-wrapper {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  max-width: 100%;
  vertical-align: middle;

  .obj-icon-slot {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: 0 0 16px;
    width: 16px;
    height: 16px;
  }

  .obj-icon {
    display: block;
    width: 16px;
    height: 16px;
    object-fit: contain;
  }

  .obj-name-text {
    line-height: 20px;
  }
}
</style>
