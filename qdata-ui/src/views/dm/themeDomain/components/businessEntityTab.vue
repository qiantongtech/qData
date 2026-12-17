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
  <div class="business-entity-tab">
    <div v-show="showEntitySearch" class="entity-filter">
      <span class="filter-label">实体信息</span>
      <el-input
        v-model="entityQuery.keyword"
        placeholder="请输入实体名称或实体编码"
      />
      <span class="filter-label">实体类型</span>
      <el-select
        v-model="entityQuery.entitySubtypes"
        multiple
        collapse-tags
        collapse-tags-tooltip
        clearable
        placeholder="请选择实体类型"
      >
        <el-option
          v-for="item in entitySubtypeOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
      <!-- 状态筛选：使用 Boolean 与后端 validFlag 类型对齐 -->
      <span class="filter-label">状态</span>
      <el-select
        v-model="entityQuery.validFlag"
        placeholder="请选择状态"
        clearable
      >
        <el-option label="已上线" :value="true" />
        <el-option label="未上线" :value="false" />
      </el-select>
      <el-button
        class="query-button"
        plain
        type="primary"
        @click="handleEntityQuery"
      >
        <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
      </el-button>
      <el-button class="reset-button" @click="handleEntityReset">
        <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
      </el-button>
    </div>

    <div class="entity-actions-bar">
      <div class="entity-actions">
        <el-button
          class="batch-table-action-button"
          type="primary"
          plain
          @click="openEntityDialog"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>
          新增
        </el-button>
        <el-button
          class="batch-table-action-button toggle-expand-all"
          type="primary"
          plain
          @click="toggleEntityRows"
        >
          <qt-svg-icon
            :icon-class="hasExpandedEntityRows ? 'toggle' : 'expand'"
            class="batch-action-icon"
          />
          {{ hasExpandedEntityRows ? "收起" : "展开" }}
        </el-button>
        <!-- 批量上线：传 Boolean true -->
        <el-button
          class="batch-table-action-button"
          type="primary"
          plain
          :loading="batchActionLoading"
          :disabled="batchActionLoading || !selectedEntityRows.length"
          @click="handleBatchStatus(true)"
        >
          <qt-svg-icon icon-class="meta-publish" class="batch-action-icon" />
          批量上线
        </el-button>
        <!-- 批量下线：传 Boolean false -->
        <el-button
          class="batch-table-action-button"
          type="warning"
          plain
          :loading="batchActionLoading"
          :disabled="batchActionLoading || !selectedEntityRows.length"
          @click="handleBatchStatus(false)"
        >
          <qt-svg-icon icon-class="meta-unpublish" class="batch-action-icon" />
          批量下线
        </el-button>
        <el-button
          class="batch-table-action-button"
          type="danger"
          plain
          icon="Delete"
          :loading="batchActionLoading"
          :disabled="batchActionLoading || !selectedEntityRows.length"
          @click="handleBatchDelete"
        >
          批量删除
        </el-button>
      </div>
      <div class="entity-tools" aria-label="业务实体工具">
        <el-tooltip
          effect="dark"
          :content="showEntitySearch ? '隐藏搜索' : '显示搜索'"
          placement="top"
        >
          <el-button circle @click="showEntitySearch = !showEntitySearch">
            <i class="iconfont icon-a-chaxunxianxing"></i>
          </el-button>
        </el-tooltip>
        <el-tooltip effect="dark" content="刷新" placement="top">
          <el-button circle @click="loadEntityList">
            <i class="iconfont icon-a-shuaxinxianxing"></i>
          </el-button>
        </el-tooltip>
        <el-tooltip effect="dark" content="显隐列" placement="top">
          <el-dropdown
            trigger="click"
            :hide-on-click="false"
            popper-class="columns-popper"
          >
            <el-button circle icon="Menu" />
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-for="column in entityTableColumns"
                  :key="column.key"
                >
                  <el-checkbox
                    :checked="!column.hide"
                    :label="column.label"
                    @change="setEntityColumnVisibility($event, column)"
                  />
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-tooltip>
      </div>
    </div>

    <el-table
      ref="entityTableRef"
      v-loading="entityLoading"
      :data="entityRows"
      row-key="treeKey"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      :indent="24"
      stripe
      class="entity-table"
      @selection-change="handleEntitySelection"
      @sort-change="handleEntitySortChange"
      @expand-change="handleEntityExpandChange"
    >
      <el-table-column type="selection" width="46" align="center" />
      <el-table-column
        v-if="isEntityColumnVisible('entityInfo')"
        label="实体信息"
        min-width="340"
        align="left"
        class-name="entity-info-column"
      >
        <template #default="{ row }">
          <div class="entity-name-cell">
            <div class="entity-name-content">
              <div class="entity-name-line">
                <el-tooltip :content="row.type" placement="top">
                  <img
                    class="entity-icon"
                    :src="row.entityIcon"
                    :alt="row.type"
                  />
                </el-tooltip>
                <button
                  class="entity-name"
                  type="button"
                  @click="openEntityDetail(row)"
                >
                  {{ row.name }}
                </button>
                <div
                  v-if="row.relationType === 'ROOT'"
                  class="entity-relation-tags"
                >
                  <el-tag
                    v-if="
                      row.displayRelationType === 'INHERIT' &&
                      row.displayRelationCount > 0
                    "
                    type="primary"
                    effect="light"
                    size="small"
                    class="entity-relation-tag"
                  >
                    继承关系
                  </el-tag>
                  <el-tag
                    v-if="
                      row.displayRelationType === 'CONTAIN' &&
                      row.displayRelationCount > 0
                    "
                    type="success"
                    effect="light"
                    size="small"
                    class="entity-relation-tag"
                  >
                    包含关系
                  </el-tag>
                </div>
              </div>
              <el-tooltip
                :content="row.code"
                :disabled="!row.code"
                placement="top"
                popper-class="entity-description-tooltip"
              >
                <div class="entity-code">{{ row.code }}</div>
              </el-tooltip>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column
        v-if="isEntityColumnVisible('description')"
        label="描述"
        min-width="150"
        align="left"
      >
        <template #default="{ row }">
          <el-tooltip
            :content="row.description || '-'"
            :disabled="!row.description"
            placement="top"
            popper-class="entity-description-tooltip"
          >
            <div class="entity-description">{{ row.description || "-" }}</div>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column
        v-if="isEntityColumnVisible('domain')"
        prop="domain"
        label="所属主题域"
        min-width="120"
        align="left"
      />
      <el-table-column
        v-if="isEntityColumnVisible('type')"
        label="实体类型"
        min-width="120"
        align="left"
      >
        <template #default="{ row }">
          <div class="entity-type-name">{{ row.entityTypeText }}</div>
          <div class="entity-subtype-name">{{ row.type }}</div>
        </template>
      </el-table-column>
      <el-table-column
        v-if="isEntityColumnVisible('relationCount')"
        label="相关逻辑表"
        min-width="110"
        align="left"
      >
        <template #default="{ row }">{{ row.relationCount }}张</template>
      </el-table-column>
      <el-table-column
        v-if="isEntityColumnVisible('status')"
        label="状态"
        min-width="90"
        align="left"
      >
        <template #default="{ row }">
          <!-- 使用 el-switch 默认 Boolean 语义，与后端 validFlag 对齐 -->
          <el-switch
            v-model="row.validFlag"
            @change="handleEntityStatus(row, $event)"
          />
        </template>
      </el-table-column>
      <el-table-column
        v-if="isEntityColumnVisible('owner')"
        label="负责人"
        min-width="130"
        align="left"
      >
        <template #default="{ row }">
          <div class="entity-owner-cell">
            <div>{{ row.owner }}</div>
            <div class="entity-owner-contact">{{ row.contact }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column
        v-if="isEntityColumnVisible('creator')"
        label="创建人"
        min-width="130"
        align="left"
      >
        <template #default="{ row }">
          <div class="entity-owner-cell">
            <div>{{ row.creator }}</div>
            <div class="entity-owner-contact">{{ row.creatorContact }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column
        v-if="isEntityColumnVisible('createTime')"
        label="创建时间"
        prop="createTime"
        width="170"
        align="center"
        sortable="custom"
      >
        <template #default="{ row }">
          <span>{{ formatDate(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        v-if="isEntityColumnVisible('actions')"
        label="操作"
        width="250"
        fixed="right"
        align="center"
        class-name="entity-operation-column"
      >
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            class="entity-operation-button"
            @click="openEntityDetail(row)"
          >
            <el-icon><View /></el-icon>
            详情
          </el-button>
          <el-button
            link
            type="primary"
            class="entity-operation-button"
            :disabled="row.validFlag"
            @click="openEditEntityDialog(row)"
          >
            <el-icon><Edit /></el-icon>
            修改
          </el-button>
          <el-dropdown
            class="entity-more-dropdown"
            trigger="click"
            popper-class="entity-operation-dropdown"
          >
            <el-button link type="primary" class="entity-operation-button">
              更多<el-icon class="more-arrow"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  class="entity-primary-item"
                  @click="handleOpenVersionDialog(row)"
                >
                  <img class="dropdown-image-icon" :src="versionIcon" alt="" />
                  版本
                </el-dropdown-item>
                <el-dropdown-item
                  class="entity-primary-item"
                  @click="handleEntityStatus(row, !row.validFlag)"
                >
                  <qt-svg-icon
                    :icon-class="
                      row.validFlag ? 'meta-unpublish' : 'meta-publish'
                    "
                    class="dropdown-image-icon"
                  />
                  {{ row.validFlag ? "下线" : "上线" }}
                </el-dropdown-item>
                <el-dropdown-item
                  class="entity-delete-item"
                  :disabled="row.validFlag"
                  @click="handleEntityDelete(row)"
                >
                  <el-icon><Delete /></el-icon>
                  删除
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg entity-empty-state">
          <img
            src="@/assets/common/images/empty-state/empty-nodata.png"
            alt="暂无记录"
          />
          <p>暂无记录</p>
        </div>
      </template>
    </el-table>

    <qt-pagination
      v-show="entityTotal > 0"
      :total="entityTotal"
      v-model:page="entityQuery.pageNum"
      v-model:limit="entityQuery.pageSize"
      @pagination="loadEntityList"
    />
    <!-- 传原始树形数据，供 Dialog 用 el-tree-select 按层级展示 -->
    <business-entity-dialog
      v-model="entityDialogVisible"
      :mode="entityDialogMode"
      :theme-domain="detailData"
      :data-board-name="detailData.dataSectionName || ''"
      :data-section-id="detailData.dataSectionId"
      :theme-domain-options="themeDomainOptions"
      :entity="editingEntity"
      :entity-options="entityOptions"
      :unavailable-flow-event-ids="relationConstraints.unavailableFlowEventIds"
      :unavailable-before-entity-ids="
        relationConstraints.unavailableBeforeEntityIds
      "
      :submitting="entitySubmitting"
      @confirm="handleEntityConfirm"
    />
    <business-entity-detail-dialog
      v-model="entityDetailDialogVisible"
      :entity="detailEntity"
      :entity-options="entityOptions"
      :data-board-name="detailData.dataSectionName || dataSectionName"
      :data-board-icon="detailData.dataSectionIcon"
    />
    <business-entity-version-dialog ref="versionDialogRef" />
  </div>
</template>

<script setup name="BusinessEntityTab">
import { computed, getCurrentInstance, onMounted, ref, watch } from "vue";
import { useRoute } from "vue-router";
import { ArrowDown, Delete, Edit, View } from "@element-plus/icons-vue";
import { deptUserTree } from "@/api/system/system/user.js";
import { getDicts } from "@/api/system/system/dict/data";
// 引入新增的 updateEntityStatus（PUT /dm/entity 仍保留给编辑对话框使用）
import {
  addDmEntity,
  delDmEntity,
  getDmEntity,
  getDmEntityRelationConstraints,
  listDmEntity,
  updateDmEntity,
  updateEntityStatus,
} from "@/api/dm/entity/entity";
import BusinessEntityDialog from "./businessEntityDialog.vue";
import BusinessEntityDetailDialog from "./businessEntityDetailDialog.vue";
import BusinessEntityVersionDialog from "./businessEntityVersionDialog.vue";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain.js";
import { formatDate } from "@/utils";
import { batchDelete } from "@/utils/batchDelete";
import versionIcon from "@/assets/modules/dm/icons/businessEntity/version.svg";
import {
  getEntityIcon,
  getEntityInfoByCat,
} from "@/views/dm/model/components/businessEntitySelector.vue";

const props = defineProps({
  dataSectionId: { type: [String, Number], required: true },
  dataSectionName: { type: String, default: "" },
  themeDomain: { type: Object, default: () => ({}) },
  defaultEntitySubtypes: { type: Array, default: () => [] },
});

const showEntitySearch = ref(true);
const detailData = computed(() =>
  props.themeDomain?.id
    ? props.themeDomain
    : {
        id: null,
        dataSectionId: props.dataSectionId,
        dataSectionName: props.dataSectionName,
        name: props.dataSectionName,
      }
);
const selectedEntityRows = ref([]);
const entityDialogVisible = ref(false);
const entityDialogMode = ref("create");
const editingEntity = ref(null);
const entityDetailDialogVisible = ref(false);
const detailEntity = ref({});
const versionDialogRef = ref(null);
const themeDomainOptions = ref([]);
const entitySubmitting = ref(false);
const entityRows = ref([]);
const entityTableRef = ref(null);
const expandedEntityKeys = ref(new Set());
const hasExpandedEntityRows = computed(() => expandedEntityKeys.value.size > 0);
const entityOptions = ref([]);
const relationConstraints = ref({
  unavailableFlowEventIds: [],
  unavailableBeforeEntityIds: [],
});
const managerOptions = ref([]);
const entityTotal = ref(0);
const entityLoading = ref(false);
const batchActionLoading = ref(false);
const entityTableColumns = ref([
  { key: "entityInfo", label: "实体信息" },
  { key: "description", label: "描述" },
  { key: "domain", label: "所属主题域" },
  { key: "type", label: "实体类型" },
  { key: "relationCount", label: "相关逻辑表" },
  { key: "status", label: "状态" },
  { key: "owner", label: "负责人" },
  { key: "creator", label: "创建人" },
  { key: "createTime", label: "创建时间" },
  { key: "actions", label: "操作" },
]);
// validFlag 使用 Boolean 类型与后端 DmEntityPageReqVO/DmEntitySaveReqVO 对齐
const entityQuery = ref({
  pageNum: 1,
  pageSize: 10,
  keyword: null,
  entityType: null,
  entitySubtypes: [],
  validFlag: null,
  orderByColumn: "create_time",
  isAsc: "descending",
});
const route = useRoute();
const { proxy } = getCurrentInstance();
const entitySubtypeDicts = ref({ object: [], activity: [] });
const entitySubtypeOptions = computed(() => [
  ...entitySubtypeDicts.value.object.map((item) => ({
    label: item.label,
    value: `object:${item.value}`,
  })),
  ...entitySubtypeDicts.value.activity.map((item) => ({
    label: item.label,
    value: `activity:${item.value}`,
  })),
]);
let dictsPromise = null;
onMounted(() => {
  if (!dictsPromise) {
    dictsPromise = loadEntitySubtypeDicts();
  }
});

async function loadEntitySubtypeDicts() {
  try {
    const [objectResponse, activityResponse] = await Promise.all([
      getDicts("dm_entity_obj_type"),
      getDicts("dm_entity_business_type"),
    ]);
    const normalize = (response) =>
      (Array.isArray(response?.data) ? response.data : []).map((item) => ({
        label: item.dictLabel,
        value: String(item.dictValue),
      }));
    entitySubtypeDicts.value = {
      object: normalize(objectResponse),
      activity: normalize(activityResponse),
    };
  } catch {
    entitySubtypeDicts.value = { object: [], activity: [] };
  }
}
watch(
  () => [props.dataSectionId, props.themeDomain?.id],
  async ([dataSectionId]) => {
    if (!dataSectionId) return;
    entityQuery.value.pageNum = 1;
    if (route.query.entityType) {
      entityQuery.value.entityType = route.query.entityType;
    }
    // 数据板块列表"板块规划"跳转带入的默认实体类型筛选（业务对象/业务活动）
    entityQuery.value.entitySubtypes = props.defaultEntitySubtypes.length
      ? [...props.defaultEntitySubtypes]
      : [];
    if (!dictsPromise) {
      dictsPromise = loadEntitySubtypeDicts();
    }
    await dictsPromise;
    await loadSupportData();
    await loadEntityList();
  },
  { immediate: true }
);

// 板块 id 不变、仅切换"业务对象/业务活动"标签进入时，同步重置实体类型筛选并刷新列表
watch(
  () => props.defaultEntitySubtypes,
  (subtypes) => {
    if (!props.dataSectionId) return;
    const next = [...subtypes];
    const current = entityQuery.value.entitySubtypes;
    const isSame =
      next.length === current.length &&
      next.every((value) => current.includes(value));
    // 板块 id 同时变化时由上方 watch 统一初始化，避免重复请求
    if (isSame) return;
    entityQuery.value.pageNum = 1;
    entityQuery.value.entitySubtypes = next;
    // 同步 entityType（1=业务对象 2=业务活动），避免残留上一次的过滤条件导致查询无数据
    const subtypePrefix = next[0]?.split(":")[0];
    if (subtypePrefix === "object") {
      entityQuery.value.entityType = "1";
    } else if (subtypePrefix === "activity") {
      entityQuery.value.entityType = "2";
    }
    loadEntityList();
  }
);

async function loadSupportData() {
  themeDomainOptions.value = [];
  managerOptions.value = [];
  try {
    const [optionsResponse, usersResponse] = await Promise.all([
      listThemeDomain({ dataSectionId: props.dataSectionId }),
      deptUserTree(),
    ]);
    const domains = Array.isArray(optionsResponse?.data)
      ? optionsResponse.data
      : [];
    themeDomainOptions.value = domains;
    managerOptions.value = flattenUsers(usersResponse?.data || []);
  } catch {
    themeDomainOptions.value = [];
    managerOptions.value = [];
  }
}

async function openEntityDialog() {
  entityDialogMode.value = "create";
  editingEntity.value = null;
  entitySubmitting.value = false;
  await loadEntityOptions(null);
  entityDialogVisible.value = true;
}

async function loadEntityOptions(entityId) {
  try {
    const [response, constraintsResponse] = await Promise.all([
      listDmEntity({
        pageNum: 1,
        pageSize: 1000,
        dataSectionId: detailData.value.dataSectionId,
      }),
      getDmEntityRelationConstraints(entityId),
    ]);
    const page = response?.data || {};
    entityOptions.value = (page.rows || page.list || []).map(
      normalizeEntityRow
    );
    relationConstraints.value = constraintsResponse?.data || {
      unavailableFlowEventIds: [],
      unavailableBeforeEntityIds: [],
    };
  } catch {
    entityOptions.value = [];
    relationConstraints.value = {
      unavailableFlowEventIds: [],
      unavailableBeforeEntityIds: [],
    };
  }
}

function handleEntitySelection(rows) {
  selectedEntityRows.value = rows;
}

function handleEntitySortChange({ prop, order }) {
  if (!order) {
    entityQuery.value.orderByColumn = "create_time";
    entityQuery.value.isAsc = "descending";
  } else {
    const columnMap = { createTime: "create_time" };
    entityQuery.value.orderByColumn = columnMap[prop] || prop;
    entityQuery.value.isAsc = order;
  }
  entityQuery.value.pageNum = 1;
  loadEntityList();
}

function showUnderDevelopment() {
  proxy.$modal.msg("功能开发中");
}

function handleOpenVersionDialog(row) {
  versionDialogRef.value?.open({
    data: row,
  });
}

function isEntityColumnVisible(key) {
  return !entityTableColumns.value.find((column) => column.key === key)?.hide;
}

function setEntityColumnVisibility(visible, column) {
  column.hide = !visible;
}

async function loadEntityList() {
  if (!props.dataSectionId) {
    entityRows.value = [];
    entityTotal.value = 0;
    return;
  }
  entityLoading.value = true;
  try {
    const scope = detailData.value.id
      ? { themeDomainId: detailData.value.id }
      : { dataSectionId: props.dataSectionId };
    const query = {
      ...entityQuery.value,
      view: "relationTree",
      entitySubtypes: entityQuery.value.entitySubtypes.join(",") || null,
    };
    const response = await listDmEntity({ ...query, ...scope });
    const page = response?.data || {};
    entityRows.value = (page.rows || page.list || []).map(normalizeEntityRow);
    expandedEntityKeys.value = new Set();
    entityTotal.value = Number(page.total) || entityRows.value.length;
  } catch (error) {
    entityRows.value = [];
    expandedEntityKeys.value = new Set();
    entityTotal.value = 0;
    proxy.$modal.msgError(error?.message || "业务实体列表加载失败");
  } finally {
    entityLoading.value = false;
  }
}

function normalizeEntityRow(row) {
  const entityType = String(row.entityType ?? "");
  const businessType = String(row.businessType ?? "");
  const entityTypeText = entityType === "2" ? "业务活动" : "业务对象";
  const typeText =
    entityType === "2"
      ? businessType === "2"
        ? "业务流程"
        : "业务事件"
      : String(row.objType) === "2"
      ? "层级对象"
      : "普通对象";

  let entityIcon = "";
  if (entityType === "2") {
    // 业务活动
    if (businessType === "2") {
      // 业务流程
      entityIcon = getEntityInfoByCat("6").icon;
    } else {
      // 业务事件
      entityIcon = getEntityInfoByCat("5").icon;
    }
  } else {
    // 业务对象
    if (String(row.objType) === "2") {
      // 层级对象
      entityIcon = getEntityIcon("layer-object.svg");
    } else {
      // 普通对象
      entityIcon = getEntityInfoByCat("1").icon;
    }
  }

  // validFlag 保持 Boolean 类型（后端 DmEntityRespVO 为 Boolean）
  // 兼容后端可能返回的 0/1 数字：强制转换为 Boolean
  const validFlag =
    typeof row.validFlag === "boolean"
      ? row.validFlag
      : Boolean(row.validFlag && Number(row.validFlag) !== 0);
  const children = Array.isArray(row.children)
    ? row.children.map(normalizeEntityRow)
    : [];
  return {
    ...row,
    // relationTree supplies treeKey. Keep a stable fallback for flat/legacy
    // responses so Element Plus can still track expansion state.
    treeKey: row.treeKey || (row.id != null ? `entity-${row.id}` : undefined),
    validFlag,
    kind:
      entityType === "2"
        ? businessType === "2"
          ? "process"
          : "event"
        : "object",
    kindText: entityType === "2" ? typeText : "业务对象",
    code: row.engName || "-",
    domain: row.themeDomainName || findThemeDomainName(row.themeDomainId),
    entityTypeText,
    type: typeText,
    entityIcon,
    relationCount: Number(row.relationCount ?? row.logicalTableCount ?? 0),
    owner:
      row.ownerUserName ||
      row.ownerName ||
      findManager(row.ownerUserId)?.nickName ||
      "-",
    contact:
      row.ownerUserContactNumber ||
      findManager(row.ownerUserId)?.phonenumber ||
      findManager(row.ownerUserId)?.phoneNumber ||
      "-",
    creator: row.creatorName || row.createBy || "-",
    creatorContact:
      findManager(row.creatorId)?.phonenumber ||
      findManager(row.creatorId)?.phoneNumber ||
      "-",
    // `hasChildren` is Element Plus' lazy-load marker. This list already
    // contains loaded `children`; leaving the backend marker true makes
    // Element Plus treat every parent as an unloaded lazy node, so its tree
    // state is not built correctly and the expand control is missing or inert.
    hasChildren: false,
    children,
  };
}

function getExpandableEntityRows(rows, result = []) {
  for (const row of rows || []) {
    if (!row.children?.length) continue;
    result.push(row);
    getExpandableEntityRows(row.children, result);
  }
  return result;
}

function toggleEntityRows() {
  const shouldExpand = !hasExpandedEntityRows.value;
  const rows = getExpandableEntityRows(entityRows.value);
  for (const row of rows) {
    entityTableRef.value?.toggleRowExpansion(row, shouldExpand);
  }
  expandedEntityKeys.value = shouldExpand
    ? new Set(rows.map((row) => row.treeKey))
    : new Set();
}

function handleEntityExpandChange(row, expanded) {
  const keys = new Set(expandedEntityKeys.value);
  if (expanded) keys.add(row.treeKey);
  else keys.delete(row.treeKey);
  expandedEntityKeys.value = keys;
}

function flattenUsers(nodes, result = []) {
  for (const node of nodes || []) {
    if (node.userId != null) result.push(node);
    if (Array.isArray(node.children)) flattenUsers(node.children, result);
  }
  return result;
}

function findManager(userId) {
  return managerOptions.value.find(
    (item) => String(item.userId) === String(userId)
  );
}

function findThemeDomainName(id) {
  if (String(id) === String(detailData.value.id))
    return detailData.value.name || "-";

  const visit = (items) => {
    for (const item of items || []) {
      if (String(item.id) === String(id)) return item.name;
      const match = visit(item.children);
      if (match) return match;
    }
    return "";
  };

  return visit(themeDomainOptions.value) || "-";
}

function handleEntityQuery() {
  entityQuery.value.pageNum = 1;
  loadEntityList();
}

function handleEntityReset() {
  entityQuery.value = {
    pageNum: 1,
    pageSize: 10,
    keyword: null,
    entityType: null,
    entitySubtypes: [],
    validFlag: null,
  };
  loadEntityList();
}

function toLong(value) {
  if (value === null || value === undefined || value === "") return null;
  const number = Number(value);
  return Number.isSafeInteger(number) ? number : null;
}

function buildEntityPayload(form) {
  const objectTypes = { 普通对象: "1", 层级对象: "2" };
  const businessTypes = { 业务事件: "1", 业务流程: "2" };
  // 继承实体保存到主表，其余多选关系写入对应 REL 表
  const arrOrEmpty = (val) => (Array.isArray(val) && val.length ? val : null);
  return {
    id: form.id,
    version: form.version,
    dataSectionId: toLong(form.dataSectionId ?? detailData.value.dataSectionId),
    themeDomainId: toLong(form.themeDomainId ?? detailData.value.id),
    themeDomainCode: form.themeDomainCode ?? detailData.value.code,
    name: form.name,
    engName: form.engName,
    entityType: form.entityType === "activity" ? "2" : "1",
    objType:
      form.entityType === "object"
        ? objectTypes[form.objectType] || form.objectType
        : null,
    businessType:
      form.entityType === "activity"
        ? businessTypes[form.objectType] || form.objectType
        : null,
    ownerUserId: toLong(form.ownerUserId),
    ownerUserContactNumber: form.contact,
    description: form.description,
    parentEntityId: toLong(form.parentEntityId),
    relEntityIds: arrOrEmpty(form.relEntityIds),
    beforeEntityIds: arrOrEmpty(form.beforeEntityIds),
    flowEventIds: arrOrEmpty(form.processEvents),
    // 新增时默认下线(validFlag=0)；修改时不传，状态变更走专用 updateEntityStatus 接口
    ...(form.mode === "edit" ? {} : { validFlag: form.validFlag ?? 0 }),
  };
}

async function handleEntityConfirm(form) {
  if (entitySubmitting.value) return;
  entitySubmitting.value = true;
  try {
    if (form.mode === "edit") await updateDmEntity(buildEntityPayload(form));
    else await addDmEntity(buildEntityPayload(form));
    entityDialogVisible.value = false;
    proxy.$modal.msgSuccess(form.mode === "edit" ? "修改成功" : "新增成功");
    await loadEntityList();
  } catch {
    // 请求拦截器已统一展示错误，保留弹窗内容即可。
  } finally {
    entitySubmitting.value = false;
  }
}

async function openEditEntityDialog(row) {
  try {
    const [response] = await Promise.all([
      getDmEntity(row.id),
      loadEntityOptions(row.id),
    ]);
    editingEntity.value = normalizeEntityRow(response?.data || row);
  } catch {
    editingEntity.value = row;
  }
  entityDialogMode.value = "edit";
  entitySubmitting.value = false;
  entityDialogVisible.value = true;
}

async function openEntityDetail(row) {
  try {
    const [response] = await Promise.all([
      getDmEntity(row.id),
      loadEntityOptions(row.id),
    ]);
    detailEntity.value = normalizeEntityRow(response?.data || row);
  } catch (error) {
    detailEntity.value = row;
    proxy.$modal.msgError(error?.message || "业务实体详情加载失败");
  }
  entityDetailDialogVisible.value = true;
}

async function handleEntityDelete(row) {
  if (row.validFlag) {
    proxy.$modal.msg("在线状态的业务实体不可删除，请先下线");
    return;
  }
  try {
    await proxy.$modal.confirm(`确认删除业务实体“${row.name || ""}”吗？`);
    await delDmEntity(row.id);
    proxy.$modal.msgSuccess("删除成功");
    await loadEntityList();
  } catch (error) {
    if (!isConfirmCancelled(error))
      proxy.$modal.msgError(error?.message || "删除失败");
  }
}

function isConfirmCancelled(error) {
  return (
    error === "cancel" ||
    error === "close" ||
    error?.action === "cancel" ||
    error?.action === "close"
  );
}

/**
 * 上线/下线状态切换
 * 调用专用接口 POST /dm/entity/updateStatus/{id}/{status}
 * 参考 /dm/model/updateStatus/{id}/{status} 的风格
 * @param row    实体行数据
 * @param value  Boolean：true=上线，false=下线（el-switch 和批量按钮都传 Boolean）
 */
async function handleEntityStatus(row, value) {
  // el-switch 在触发 change 前已更新 v-model；操作链接则仍保留原状态。
  const previousStatus = row.validFlag === value ? !value : row.validFlag;
  try {
    const action = value ? "上线" : "下线";
    await proxy.$modal.confirm(`确认${action}业务实体“${row.name || ""}”吗？`);
    // Boolean → "1"/"0" 字符串，与后端 Controller @PathVariable String status 对齐
    const statusStr = value ? "1" : "0";
    await updateEntityStatus(row.id, statusStr);
    proxy.$modal.msgSuccess(value ? "上线成功" : "下线成功");
    await loadEntityList();
  } catch (error) {
    // 取消时不提示失败；若由开关触发，则还原其已经变更的展示状态。
    row.validFlag = previousStatus;
    if (!isConfirmCancelled(error)) {
      proxy.$modal.msgError(error?.message || "状态更新失败");
      loadEntityList();
    }
  }
}

// 批量上线/下线：targetStatus 为 Boolean true(上线) / false(下线)
async function handleBatchStatus(targetStatus) {
  const rows = [...selectedEntityRows.value];
  if (!rows.length || batchActionLoading.value) return;
  const action = targetStatus ? "上线" : "下线";
  batchActionLoading.value = true;
  try {
    await proxy.$modal.confirm(
      `确认${action}选中的 ${rows.length} 条业务实体吗？`
    );
    // 串行调用：每次状态变更都会触发 Neo4j 概念模型同步，并发会导致 Neo4j 死锁
    for (const row of rows) {
      await updateEntityStatus(row.id, targetStatus ? "1" : "0");
    }
    proxy.$modal.msgSuccess(`批量${action}成功`);
    selectedEntityRows.value = [];
    await loadEntityList();
  } catch (error) {
    if (!isConfirmCancelled(error))
      proxy.$modal.msgError(error?.message || `批量${action}失败`);
  } finally {
    batchActionLoading.value = false;
  }
}

// 前端校验: 已启用的业务实体不可删除; 确认文案与结果提示统一走 @/utils/batchDelete
async function handleBatchDelete() {
  await batchDelete({
    rows: selectedEntityRows.value,
    blocked: (row) => row.validFlag,
    remove: (ids) => delDmEntity(ids.join(",")),
    loading: batchActionLoading,
    onSuccess: async () => {
      selectedEntityRows.value = [];
      await loadEntityList();
    },
  });
}
</script>

<style scoped lang="scss">
.business-entity-tab {
  width: 100%;
  background: var(--qt-surface-background);
}
.entity-filter {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 48px;
  padding: 0 0 15px;
  background: var(--qt-surface-background);
}
.entity-filter .el-input + .filter-label,
.entity-filter .el-select + .filter-label,
.entity-filter .el-select + .query-button {
  margin-left: var(--qt-space-5);
}
.filter-label {
  color: var(--el-text-color-primary);
  font-size: var(--qt-font-size-base);
  white-space: nowrap;
}
.entity-filter .el-input,
.entity-filter .el-select {
  width: 200px;
}
.entity-filter :deep(.el-input__wrapper),
.entity-filter :deep(.el-select__wrapper) {
  min-height: var(--qt-control-height);
  border-radius: var(--qt-radius-small);
  box-shadow: 0 0 0 1px var(--qt-border-color) inset;
}
.entity-filter .query-button,
.entity-filter .reset-button {
  height: 30px;
  padding: var(--qt-space-2) 11px;
  border-radius: var(--qt-radius-small);
  font-size: 12px;
}
.entity-filter .reset-button {
  margin-left: 0;
}
.entity-actions-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 44px;
  padding: 0 0 15px;
  background: var(--qt-surface-background);
}
.entity-actions {
  display: flex;
  gap: var(--qt-space-3);
}
.entity-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}
.batch-table-action-button {
  height: 28px;
  padding: 6px 11px;
  border-radius: var(--qt-radius-small);
  font-size: 12px;
  line-height: 14px;

  :deep(span) {
    display: inline-flex;
    align-items: center;
    line-height: 1;
  }

  :deep(.el-icon) {
    width: 14px;
    height: 14px;
    font-size: var(--qt-font-size-base);
    line-height: 1;
  }
}
.entity-actions .batch-table-action-button:nth-child(1),
.entity-actions .batch-table-action-button:nth-child(2) {
  width: 66px;
  min-width: 66px;
}
.batch-action-icon {
  width: 14px;
  height: 14px;
  margin-right: var(--qt-space-1);
  font-size: var(--qt-font-size-base);
  line-height: 1;
  vertical-align: middle;
}
// 展开/折叠图标与主题域页签保持一致：12px
.toggle-expand-all :deep(.svg-icon) {
  width: 12px;
  height: 12px;
  margin-right: 6px;
  font-size: 12px;
}
.entity-tools {
  display: flex;
  gap: var(--qt-space-3);
  align-items: center;
}
.entity-tools :deep(.el-button + .el-button) {
  margin-left: 0;
}
.entity-table {
  width: 100%;
  font-size: var(--qt-font-size-base);
}
.entity-empty-state {
  min-height: 260px;
  justify-content: center;
}
.entity-empty-state img {
  margin-top: 0;
}
.entity-name-cell {
  display: inline-flex;
  align-items: center;
  max-width: calc(100% - 20px);
  vertical-align: top;
}
.entity-icon {
  width: 14px;
  height: 14px;
  flex: 0 0 14px;
  object-fit: contain;
}
.entity-name-content {
  min-width: 0;
  flex: 1;
}
.entity-name-line {
  display: flex;
  align-items: center;
  gap: 5px;
  min-width: 0;
  user-select: none;
}
.entity-name {
  min-width: 0;
  overflow: hidden;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--el-color-primary);
  font: inherit;
  line-height: 20px;
  text-align: left;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}
.entity-name:hover {
  color: var(--el-color-primary-light-3);
}
.entity-name-relation {
  display: inline-flex;
  width: 16px;
  height: 20px;
  flex: 0 0 16px;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: 0;
  background: transparent;
  cursor: pointer;
}
.entity-name-relation img {
  width: 14px;
  height: 14px;
  opacity: 0.85;
}
.entity-name-relation:hover img,
.entity-name-relation:focus-visible img {
  opacity: 1;
}
.entity-relation-tags {
  display: inline-flex;
  min-width: 0;
  flex: 0 1 auto;
  gap: var(--qt-space-1);
  margin-left: 3px;
}
.entity-relation-tag {
  height: 20px;
  padding: 0 6px;
  border-radius: var(--qt-radius-small);
  font-size: 12px;
  line-height: 18px;
  white-space: nowrap;
}
.entity-code {
  margin-top: 2px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  display: -webkit-box;
  overflow: hidden;
  line-height: 18px;
  overflow-wrap: anywhere;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
.entity-description {
  display: -webkit-box;
  overflow: hidden;
  line-height: 20px;
  overflow-wrap: anywhere;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
.entity-type-name {
  color: var(--el-text-color-primary);
  line-height: 20px;
}
.entity-subtype-name {
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 18px;
}
.entity-owner-cell {
  line-height: 20px;
}
.entity-owner-contact {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
:deep(.entity-table .el-table__cell) {
  padding: var(--qt-space-2) 0;
  border-bottom: 0;
}
:deep(.entity-table .entity-info-column > .cell) {
  white-space: nowrap;
}
:deep(.entity-table .el-table__indent) {
  display: inline-block;
  height: 20px;
  vertical-align: top;
}
:deep(.entity-table .el-table__expand-icon) {
  display: inline-flex;
  width: 20px;
  height: 20px;
  align-items: center;
  justify-content: center;
  user-select: none;
  vertical-align: top;
}
:deep(.entity-table .el-table__placeholder) {
  height: 20px;
  vertical-align: top;
}
:deep(.entity-table th.el-table__cell) {
  background: #f2f3f7;
  color: #303133;
  font-weight: var(--qt-font-weight-medium);
}
:deep(.entity-table .el-table__inner-wrapper::before) {
  height: 0;
}
:deep(.entity-operation-column .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
  white-space: nowrap;
}
:deep(.entity-operation-column .el-button) {
  margin-left: var(--qt-space-2);
  white-space: nowrap;
}
:deep(.entity-operation-column .el-button:first-child) {
  margin-left: 0;
}
.entity-operation-button :deep(span) {
  display: inline-flex;
  align-items: center;
  gap: var(--qt-space-1);
}
.operation-image-icon,
.operation-svg-icon,
.dropdown-image-icon {
  width: 14px;
  height: 14px;
  flex: 0 0 14px;
}
.operation-svg-icon {
  color: var(--qt-primary);
}
.entity-more-dropdown {
  margin-left: var(--qt-space-2);
}
.entity-more-dropdown .el-button,
.entity-more-dropdown .el-button:hover,
.entity-more-dropdown .el-button:focus {
  margin-left: 0;
  background: transparent;
}
.more-arrow {
  margin-left: 2px;
  font-size: 12px;
}
:global(.entity-operation-dropdown .el-dropdown-menu__item) {
  background: transparent !important;
}
:global(.entity-operation-dropdown .el-dropdown-menu__item:hover),
:global(.entity-operation-dropdown .el-dropdown-menu__item:focus) {
  background: transparent !important;
}
:global(.entity-operation-dropdown .entity-primary-item) {
  color: var(--el-color-primary);
}
:global(.entity-operation-dropdown .entity-primary-item:hover),
:global(.entity-operation-dropdown .entity-primary-item:focus) {
  color: var(--el-color-primary-light-3);
}
:global(.entity-operation-dropdown .entity-primary-item .dropdown-image-icon) {
  opacity: 0.85;
  transition: opacity 0.15s ease;
}
:global(
    .entity-operation-dropdown .entity-primary-item:hover .dropdown-image-icon
  ),
:global(
    .entity-operation-dropdown .entity-primary-item:focus .dropdown-image-icon
  ) {
  opacity: 1;
}
:global(.entity-operation-dropdown .entity-primary-item.is-disabled),
:global(.entity-operation-dropdown .entity-primary-item.is-disabled:hover),
:global(.entity-operation-dropdown .entity-primary-item.is-disabled:focus) {
  color: var(--el-color-primary-light-5);
  cursor: not-allowed;
}
:global(
    .entity-operation-dropdown
      .entity-primary-item.is-disabled
      .dropdown-image-icon
  ) {
  opacity: 0.4;
}
:global(.entity-operation-dropdown .entity-delete-item) {
  color: var(--el-color-danger);
}
:global(.entity-operation-dropdown .entity-delete-item:hover),
:global(.entity-operation-dropdown .entity-delete-item:focus) {
  color: var(--el-color-danger-light-3);
}
:global(.entity-operation-dropdown .entity-delete-item.is-disabled),
:global(.entity-operation-dropdown .entity-delete-item.is-disabled:hover),
:global(.entity-operation-dropdown .entity-delete-item.is-disabled:focus) {
  color: var(--el-color-danger-light-5);
  cursor: not-allowed;
}
:global(.entity-operation-dropdown .el-dropdown-menu__item .el-icon),
:global(
    .entity-operation-dropdown .el-dropdown-menu__item .dropdown-image-icon
  ) {
  margin-right: 6px;
}
:global(.entity-description-tooltip) {
  max-width: 420px;
  white-space: normal;
  overflow-wrap: anywhere;
}
</style>
