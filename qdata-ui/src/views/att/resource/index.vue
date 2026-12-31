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
  <div class="app-container">
    <div v-if="projectScope && !projectId" class="pagecont-bottom emptyBg">
      <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
      <p>{{ t('att.resource.projectRequired') }}</p>
    </div>
    <template v-else>
      <el-tabs v-if="!projectScope" v-model="activeTab" class="pagecont-top demo-tabs">
        <el-tab-pane :label="t('att.resource.resourceList')" name="resource" />
        <el-tab-pane :label="t('att.resource.udfFunctions')" name="functions" />
      </el-tabs>
      <ResourceFunctions v-if="activeTab === 'functions'" :key="projectId ?? 'public'" :project-id="projectId" />
      <template v-else>
        <GuideTip tip-id="att/resource.list" />
        <QtWrap :columns="columns" :table-ref="tableActions">
          <template #search>
            <QtSearchBar :items="searchItems" :params="filters" :table-ref="searchActions">
              <template #fileType>
                <div class="search-content">
                  <ResourceFileTypeSelect v-model="filters.fileType" :placeholder="t('att.resource.pickFileType')"
                                          :disabled="filters.resourceType === 'JAR'" :additional-types="filterFileTypes"
                  />
                </div>
              </template>
            </QtSearchBar>
          </template>
          <template #actions-data>
            <el-button v-if="canCreate" v-hasPermi="['att:resource:add']" type="primary" plain @click="openForm()">
              <i class="iconfont-mini icon-xinzeng mr5"></i>{{ t('att.resource.add') }}
            </el-button>
            <el-button v-hasPermi="['att:resource:edit']" type="success" plain icon="CircleCheck" :disabled="!selected.length || mutating" @click="changeStatus(selected, true, true)">{{ t('att.resource.batchEnable') }}</el-button>
            <el-button v-hasPermi="['att:resource:edit']" type="warning" plain icon="CircleClose" :disabled="!selected.length || mutating" @click="changeStatus(selected, false, true)">{{ t('att.resource.batchDisable') }}</el-button>
            <el-button v-hasPermi="['att:resource:remove']" type="danger" plain icon="Delete" :disabled="!selected.length || mutating" @click="remove(selected, true)">{{ t('att.resource.batchDelete') }}</el-button>
            <span v-if="selected.length" class="secondary">{{ t('att.resource.selectedCount', { count: selected.length }) }}</span>
          </template>
          <div class="qt-table">
            <div class="qt-table--main" :class="{ 'is-empty': !rows.length }">
              <el-table ref="table" v-loading="loading" :data="rows" stripe row-key="id" class="resource-table"
                        :default-sort="{ prop: sort.orderByColumn, order: sort.isAsc === 'asc' ? 'ascending' : 'descending' }"
                        @selection-change="selectRows" @sort-change="sortRows"
              >
                <el-table-column v-if="canCreate" type="selection" width="55" align="center" :selectable="row => row.writable" />
                <el-table-column v-if="visible('id')" :label="t('att.resource.id')" prop="id" width="80" align="center" sortable="custom" />
                <el-table-column v-if="visible('info')" :label="t('att.resource.info')" min-width="220">
                  <template #default="{ row }">
                    <div class="qt-table-info">
                      <div class="qt-table-info__main">
                        <ResourceFileIcon :type="row.resourceType === 'JAR' ? 'JAR' : row.fileType" />
                        <el-button v-if="canQuery" link type="primary" class="info-title truncate" :title="row.name" @click="openDetail(row)">{{ row.name }}</el-button>
                        <span v-else class="info-title truncate">{{ row.name }}</span>
                      </div>
                      <div class="info-desc" :title="row.description">
                        {{ row.resourceType === 'JAR' ? 'JAR' : row.fileType ? 'File（' + row.fileType + '）' : 'File' }}{{ row.description ? ' · ' + row.description : '' }}
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column v-if="visible('path')" :label="t('att.resource.path')" min-width="145">
                  <template #default="{ row }">
                    <div v-if="row.referencePath" class="resource-name">
                      <span class="truncate" :title="row.referencePath">{{ row.referencePath }}</span>
                      <el-button link icon="CopyDocument" :aria-label="t('att.resource.copyPath')" @click="copyPath(row.referencePath)" />
                    </div>
                    <span v-else>—</span>
                  </template>
                </el-table-column>
                <el-table-column v-if="visible('refs')" :label="t('att.resource.refCount')" min-width="205">
                  <template #default="{ row }">
                    <div class="reference-counts">
                      <button v-for="(label, kind) in taskTabs" :key="kind" type="button" class="reference-link"
                              :disabled="!canQuery" @click="openDetail(row, kind)">
                        <el-tag size="small" :type="kind === 'offline' ? 'primary' : 'success'">
                          {{ label }} {{ row[kind + 'Count'] ?? 0 }}
                        </el-tag>
                      </button>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column v-if="visible('size')" :label="t('att.resource.size')" width="76" align="center">
                  <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
                </el-table-column>
                <el-table-column v-if="visible('engine')" :label="t('att.resource.engineType')" width="104" align="center">
                  <template #default="{ row }">
                    <el-tag v-if="engines[row.engineType]" size="small" :type="engineIcons[row.engineType] ? 'primary' : 'info'">
                      <span class="engine-tag">
                        <img v-if="engineIcons[row.engineType]" :src="engineIcons[row.engineType]" alt="" />
                        {{ engines[row.engineType] }}
                      </span>
                    </el-tag>
                    <span v-else>—</span>
                  </template>
                </el-table-column>
                <el-table-column v-if="visible('status')" :label="t('att.resource.status')" width="65" align="center">
                  <template #default="{ row }">
                    <el-switch :model-value="Boolean(row.validFlag)" :disabled="!row.writable || !canEdit || mutating"
                               :aria-label="t('att.resource.statusLabel', { name: row.name })" :before-change="() => changeRowStatus(row)"
                    />
                  </template>
                </el-table-column>
                <el-table-column v-if="visible('owner')" :label="t('att.resource.owner')" width="120" align="left">
                  <template #default="{ row }">
                    <div class="truncate" :title="row.ownerName">{{ row.ownerName || '—' }}</div>
                    <div class="secondary truncate" :title="row.ownerPhone">{{ row.ownerPhone || '—' }}</div>
                  </template>
                </el-table-column>
                <el-table-column v-if="visible('creator')" :label="t('att.resource.creator')" width="120" align="left">
                  <template #default="{ row }">
                    <div class="truncate" :title="row.creatorName">{{ row.creatorName || '—' }}</div>
                    <div class="secondary truncate" :title="row.creatorPhone">{{ row.creatorPhone || '—' }}</div>
                  </template>
                </el-table-column>
                <el-table-column v-if="visible('created')" :label="t('att.resource.createdAt')" prop="createTime" width="165" align="center" sortable="custom">
                  <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
                </el-table-column>
                <el-table-column :label="t('att.resource.action')" width="240" align="center" class-name="small-padding fixed-width resource-actions" fixed="right">
                  <template #default="{ row }">
                    <el-button v-hasPermi="['att:resource:query']" link type="primary" icon="View" @click="openDetail(row)">{{ t('att.resource.detail') }}</el-button>
                    <el-button v-hasPermi="['att:resource:download']" link type="primary" icon="Download" :disabled="!row.currentVersionId"
                               @click="downloadAttResource(row.currentVersionId, row.fileName)"
                    >{{ t('att.resource.download') }}</el-button>
                    <el-popover v-if="row.writable && (canEdit || canRemove)" placement="bottom" :width="100" trigger="click">
                      <template #reference>
                        <el-button link type="primary" icon="ArrowDown">{{ t('att.resource.more') }}</el-button>
                      </template>
                      <div class="butgdlist">
                        <el-button v-if="canEdit" link type="primary" icon="Edit" @click="openForm(row)">{{ t('att.resource.editResource') }}</el-button>
                        <el-button v-if="canRemove" link type="danger" icon="Delete" @click="remove([row])">{{ t('att.resource.deleteResource') }}</el-button>
                      </div>
                    </el-popover>
                  </template>
                </el-table-column>
                <template #empty>
                  <div class="emptyBg">
                    <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                    <p>{{ t('att.resource.emptyResources') }}</p>
                  </div>
                </template>
              </el-table>
            </div>
            <div v-if="total" class="qt-table--pagination">
              <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" background
                             :total="total" :page-sizes="[5, 10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
              />
            </div>
          </div>
        </QtWrap>
      </template>
      <ResourceForm v-if="formModel" :key="formModel.id ?? 'new'" :resource="formModel" :project-id="projectId"
                    @close="formModel = null" @saved="saved"
      />
    </template>
  </div>
</template>

<script setup name="AttResource">
import { useI18n } from 'vue-i18n';
import { computed, h, reactive, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import useUserStore from '@/store/system/user';
import auth from '@/plugins/auth';
import GuideTip from '@/components/QtGuideTip/index.vue';
import QtSearchBar from '@/components/QtSearchBar/index.vue';
import QtWrap from '@/components/QtWrap/index.vue';
import {
  checkAttResourceDelete, checkAttResourceStatus, delAttResource, downloadAttResource, listAttResource, setAttResourceStatus,
} from '@/api/att/resource/resource';
import { batchDelete } from '@/utils/batchDelete';
import flinkIcon from '@/assets/common/icons/flink.svg';
import sparkIcon from '@/assets/common/icons/spark.svg';
import ResourceForm from './ResourceForm.vue';
import ResourceFileIcon from './ResourceFileIcon.vue';
import ResourceFileTypeSelect from './ResourceFileTypeSelect.vue';
import ResourceFunctions from './ResourceFunctions.vue';
import { copyPath, getEngines, formatSize, formatTime, normalizeFileType, getTaskTabs, validFileType } from './resourceDisplay';

const { t } = useI18n();
const taskTabs = computed(() => getTaskTabs(t));
const engines = computed(() => getEngines(t));

const engineIcons = { FLINK: flinkIcon, SPARK: sparkIcon };
const route = useRoute();
const router = useRouter();
const user = useUserStore();
const projectScope = computed(() => route.query.scope === 'PROJECT');
const projectId = computed(() => projectScope.value ? user.projectId || undefined : undefined);
const canCreate = computed(() => projectScope.value || String(user.id) === '1');
const canQuery = computed(() => auth.hasPermi('att:resource:query'));
const canEdit = computed(() => auth.hasPermi('att:resource:edit'));
const canRemove = computed(() => auth.hasPermi('att:resource:remove'));
const activeTab = ref('resource');
const formModel = ref(null);
const rows = ref([]);
const table = ref();
const selected = ref([]);
const total = ref(0);
const loading = ref(false);
const mutating = ref(false);
const pageNum = ref(1);
const pageSize = ref(10);
const filters = reactive({});
const searchItems = computed(() => [
  { label: t('att.resource.resourceName'), prop: 'name', component: { is: 'input' } },
  { label: t('att.resource.resourceType'), prop: 'resourceType', component: {
    is: 'select', options: [{ label: 'File', value: 'FILE' }, { label: 'JAR', value: 'JAR' }],
    onChange: () => { filters.fileType = ''; },
  } },
  { label: t('att.resource.fileType'), prop: 'fileType', component: {} },
  { label: t('att.resource.engineType'), prop: 'engineType', component: {
    is: 'select', options: Object.entries(engines.value).map(([value, label]) => ({ value, label })),
  } },
  { label: t('att.resource.status'), prop: 'validFlag', component: {
    is: 'select', placeholder: t('att.resource.all'), options: [{ label: t('att.resource.enabled'), value: true }, { label: t('att.resource.disabled'), value: false }],
  } },
]);
const searchActions = { getList: search, resetQuery: reset };
const applied = ref({});
const sort = ref({ orderByColumn: 'createTime', isAsc: 'desc' });
const columnLabels = computed(() => ({ id: t('att.resource.id'), info: t('att.resource.info'), path: t('att.resource.path'), refs: t('att.resource.refCount'), size: t('att.resource.size'),
  engine: t('att.resource.engineType'), status: t('att.resource.status'), owner: t('att.resource.owner'), creator: t('att.resource.creator'), created: t('att.resource.createdAt') }));
const columns = reactive(Object.keys(columnLabels.value).map(prop => ({ prop, label: '', hide: false })));
watch(columnLabels, labels => {
  columns.forEach(column => { column.label = labels[column.prop]; });
}, { immediate: true });
const visible = key => !columns.find(column => column.prop === key)?.hide;
const tableActions = { getList: load };
const seenFileTypes = ref(new Set());
const filterFileTypes = computed(() => [...seenFileTypes.value].sort());
let loadId = 0;

watch([projectScope, projectId], () => {
  if (projectScope.value) activeTab.value = 'resource';
  formModel.value = null;
  rows.value = [];
  total.value = 0;
  reset();
});
watch([activeTab, pageNum, pageSize, applied, sort], load, { immediate: true });

async function load() {
  const id = ++loadId;
  if (activeTab.value !== 'resource' || (projectScope.value && !projectId.value)) return;
  loading.value = true;
  table.value?.clearSelection();
  try {
    const { data } = await listAttResource({
      ...applied.value, ...sort.value, pageNum: pageNum.value, pageSize: pageSize.value, projectId: projectId.value,
    });
    if (id !== loadId) return;
    rows.value = data.rows;
    for (const row of rows.value) {
      const type = normalizeFileType(row.fileType);
      if (validFileType(type)) seenFileTypes.value.add(type);
    }
    total.value = data.total;
    const lastPage = Math.max(1, Math.ceil(data.total / pageSize.value));
    if (pageNum.value > lastPage) pageNum.value = lastPage;
  } catch {
    // The request interceptor shows the server error.
  } finally {
    if (id === loadId) loading.value = false;
  }
}

function selectRows(selection) { selected.value = selection; }
function search() {
  const fileType = filters.resourceType === 'JAR' ? '' : normalizeFileType(filters.fileType);
  if (fileType && !validFileType(fileType)) return ElMessage.warning(t('att.resource.invalidFileType'));
  pageNum.value = 1;
  applied.value = { ...filters, name: filters.name?.trim(), fileType: fileType || undefined };
}
function reset() {
  Object.keys(filters).forEach(key => delete filters[key]);
  search();
}
function sortRows({ prop, order }) {
  pageNum.value = 1;
  sort.value = order ? { orderByColumn: prop, isAsc: order === 'ascending' ? 'asc' : 'desc' }
    : { orderByColumn: 'createTime', isAsc: 'desc' };
}

function openDetail(row, tab = 'offline') {
  table.value?.clearSelection();
  return router.push({
    name: 'AttResourceDetail',
    query: { id: row.id, tab, scope: route.query.scope, menuPath: route.path },
  });
}
function openForm(row) { formModel.value = row || {}; }
function saved(isNew) {
  formModel.value = null;
  if (isNew) reset();
  else load();
}

async function changeRowStatus(row) {
  await changeStatus([row], !row.validFlag);
  return false;
}

async function changeStatus(selection, enabled, batch = false) {
  if (mutating.value) return;
  const action = t(enabled ? 'att.resource.enableAction' : 'att.resource.disableAction');
  mutating.value = true;
  try {
    const ids = selection.map(row => row.id);
    const { data } = await checkAttResourceStatus(ids, enabled);
    const eligibleIds = checkedIds(ids, data?.eligibleIds);
    const hasReferences = data?.hasReferences;
    if (!eligibleIds.length) {
      ElMessage.warning(hasReferences ? t('att.resource.disableHasRefs') : t('att.resource.noEligibleStatus', { action }));
      return;
    }
    const skipped = selection.length - eligibleIds.length;
    const target = t('att.resource.namedTarget', { name: selection[0].name });
    const question = batch
      ? t('att.resource.batchStatusQuestion', { action, count: eligibleIds.length })
      : t(enabled ? 'att.resource.enableQuestion' : 'att.resource.disableQuestion', { target });
    const lines = [question];
    if (skipped) lines.push(t('att.resource.statusSkipped', { action, count: skipped }));
    if (hasReferences) lines.push(t('att.resource.disableHasRefs'));
    await ElMessageBox.confirm(
      h('p', { style: 'white-space: pre-wrap; margin: 0;' }, lines.join('\n')),
      t(batch
        ? (enabled ? 'att.resource.batchEnable' : 'att.resource.batchDisable')
        : (enabled ? 'att.resource.enableResource' : 'att.resource.disableResource')),
      { type: 'warning', confirmButtonText: t('att.resource.confirmStatus', { action }), cancelButtonText: t('att.resource.cancel') },
    );
    const { data: result } = await setAttResourceStatus(eligibleIds, enabled);
    const changed = operationCount(result, eligibleIds.length);
    const failed = eligibleIds.length - changed;
    if (!changed) ElMessage.warning(t('att.resource.statusFailed', { action }));
    else if (failed) ElMessage.warning(t('att.resource.statusPartial', { action, count: changed, failed }));
    else ElMessage.success(t(enabled ? 'att.resource.enabledCount' : 'att.resource.disabledCount', { count: changed }));
    await load();
  } catch {
    // Request errors are shown by the interceptor.
  } finally {
    mutating.value = false;
  }
}

function checkedIds(requested, allowed) {
  if (!Array.isArray(allowed)) {
    ElMessage.warning(t('att.resource.operationCheckFailed'));
    throw new Error('Invalid resource precheck response');
  }
  const allowedIds = new Set(allowed.map(String));
  return requested.filter(id => allowedIds.has(String(id)));
}

function operationCount(count, requestedCount) {
  if (!Number.isInteger(count) || count < 0 || count > requestedCount) {
    ElMessage.warning(t('att.resource.operationResultFailed'));
    throw new Error('Invalid resource operation count');
  }
  return count;
}

async function remove(selection, batch = false) {
  if (mutating.value) return;
  try {
    const result = await batchDelete({
      rows: selection,
      checkApi: async ids => {
        const { data } = await checkAttResourceDelete(ids);
        const allowed = checkedIds(ids, data);
        if (!allowed.length) {
          ElMessage.warning(t('att.resource.noEligibleDelete'));
          throw new Error('No resources can be deleted');
        }
        return { data: allowed };
      },
      remove: async ids => {
        const { data } = await delAttResource(ids.join(','));
        return { data: { deletedCount: operationCount(data, ids.length) } };
      },
      loading: mutating,
      onSuccess: load,
      texts: {
        title: t(batch ? 'att.resource.batchDelete' : 'att.resource.deleteResource'),
        confirmButtonText: t('att.resource.confirmDelete'),
        cancelButtonText: t('att.resource.cancel'),
        confirm: (count, blocked) => !batch && count
          ? t('att.resource.singleDeleteQuestion', { name: selection[0].name })
          : [t('att.resource.batchDeleteQuestion', { count }), t('att.resource.deleteRetained', { count: blocked })].join('\n'),
        success: count => t(batch ? 'att.resource.batchDeleteSuccess' : 'att.resource.deleteSuccess', { count }),
        partial: (count, failed) => t('att.resource.deletePartial', { count, failed }),
        fail: () => t(batch ? 'att.resource.batchDeleteFailed' : 'att.resource.deleteFailed'),
      },
    });
    if (result.status === 'fail') await load();
  } catch {
    // Request errors are shown by the interceptor.
  }
}
</script>

<style scoped>
.resource-table :deep(.cell) {
  white-space: nowrap;
}

.resource-name,
.reference-counts {
  display: flex;
  align-items: center;
  gap: 6px;
}

.reference-link {
  border: 0;
  padding: 0;
  background: none;
  cursor: pointer;
}

.reference-link:disabled {
  cursor: default;
}

.engine-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.engine-tag img {
  width: 14px;
  height: 14px;
  object-fit: contain;
}

.secondary {
  color: var(--qt-text-secondary, var(--el-text-color-secondary));
  font-size: 12px;
}

.truncate {
  min-width: 0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.truncate :deep(span) {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
}

.resource-table :deep(td.resource-actions > .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--qt-space-3);
}

.resource-table :deep(.resource-actions .el-button + .el-button),
.butgdlist .el-button {
  margin-left: 0;
}
</style>
