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
  <section v-loading="loading">
    <header class="pagecont-top pb15">
      <div class="infotop">
        <div class="infotop-title clearfixs mb15">
          <div class="task-item resource-heading">
            <span class="task-id" :class="{ 'long-id': String(resource.id).length > 12 }">{{ resource.id }}</span>
            <span class="ellipsis" :title="resource.name">{{ resource.name }}</span>
            <el-tag size="small" :type="resource.validFlag ? 'success' : 'info'">{{ resource.validFlag ? t('att.resource.enabled') : t('att.resource.disabled') }}</el-tag>
          </div>
          <el-button class="fh_btn" type="primary" plain @click="$emit('back')">
            <SvgIcon icon-class="fhs" />{{ t('att.resource.back') }}
          </el-button>
        </div>
      </div>
      <DescriptionsInfo :data="resource" :items="summary" :column="3" placeholder="—">
        <template #fileType>
          <div class="file-name" :title="resource.fileType">
            <ResourceFileIcon v-if="resource.fileType" :type="resource.fileType" />
            <span class="ellipsis">{{ resource.fileType || '—' }}</span>
          </div>
        </template>
      </DescriptionsInfo>
    </header>

    <div class="pagecont-bottom">
      <el-tabs v-model="tab" class="demo-tabs">
        <el-tab-pane v-for="pane in detailTabs" :key="pane.name" :label="pane.label" :name="pane.name">
          <template v-if="tab === pane.name">
            <DescriptionsInfo v-if="tab === 'basic'" :data="resource" :items="basic" :column="3" placeholder="—">
              <template #storagePath>
                <div class="file-name">
                  <span class="ellipsis" :title="resource.referencePath">{{ resource.referencePath || '—' }}</span>
                  <el-button v-if="resource.referencePath" link icon="CopyDocument" :aria-label="t('att.resource.copyPath')" @click="copyPath(resource.referencePath)" />
                </div>
              </template>
            </DescriptionsInfo>
            <QtWrap v-else :config="tableLayout" :table-ref="tableActions">
              <template #actions-data>
                <QtSearchBar class="detail-search" :items="searchItems" :params="filters" :table-ref="searchActions"
                             :collapsible="tab === 'versions'"
                />
              </template>
              <div v-if="tab === 'versions'" class="qt-table">
                <div class="qt-table--main" :class="{ 'is-empty': !pageRows.length }">
                  <el-table :data="pageRows" stripe>
                    <el-table-column :label="t('att.resource.id')" width="85">
                      <template #default="{ row }">{{ resource.id }}-{{ row.versionNo }}</template>
                    </el-table-column>
                    <el-table-column :label="t('att.resource.versionNo')" width="147">
                      <template #default="{ row }">
                        V{{ row.versionNo }}
                        <el-tag v-if="row.id === resource.currentVersionId" size="small">{{ t('att.resource.current') }}</el-tag>
                        <el-tag v-else-if="row.status !== 'READY'" size="small" type="info">{{ row.status === 'UPLOADING' ? t('att.resource.uploading') : t('att.resource.failure') }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column :label="t('att.resource.fileName')" min-width="165">
                      <template #default="{ row }">
                        <div class="file-name">
                          <ResourceFileIcon :type="resource.resourceType === 'JAR' ? 'JAR' : (row.fileType || detectFileType(row.fileName))" />
                          <span class="ellipsis" :title="row.fileName">{{ row.fileName }}</span>
                        </div>
                      </template>
                    </el-table-column>
                    <el-table-column :label="t('att.resource.fileSize')" width="106">
                      <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
                    </el-table-column>
                    <el-table-column :label="t('att.resource.fileSource')" width="106">
                      <template #default="{ row }">{{ t('att.resource.local') }}</template>
                    </el-table-column>
                    <el-table-column :label="t('att.resource.operator')" prop="operatorName" width="110" show-overflow-tooltip />
                    <el-table-column :label="t('att.resource.versionCreated')" width="166">
                      <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
                    </el-table-column>
                    <el-table-column :label="t('att.resource.changeNote')" prop="changeNote" min-width="150" show-overflow-tooltip />
                    <el-table-column :label="t('att.resource.action')" width="82" fixed="right">
                      <template #default="{ row }">
                        <el-button v-hasPermi="['att:resource:download']" link type="primary" icon="Download" :disabled="row.status !== 'READY'"
                                   @click="downloadAttResource(row.id, row.fileName)"
                        >{{ t('att.resource.download') }}</el-button>
                      </template>
                    </el-table-column>
                    <template #empty>
                      <div class="empty-bg">
                        <span class="empty-bg-image" aria-hidden="true"></span>
                        <p>{{ t('att.resource.emptyVersions') }}</p>
                      </div>
                    </template>
                  </el-table>
                </div>
              </div>
              <QtTable v-else :key="tab" ref="taskTables" :config="taskTableConfig" :columns="taskColumns" :func="getTaskRows">
                <template #taskId="{ row }">{{ row.id }}</template>
                <template #lastRun="{ row }">
                  <LastRunInfo :status="row.executionStatus === 'notrun' ? 'idle' : row.executionStatus" :duration-text="duration(row)" />
                  <div v-if="row.lastExecuteTime" class="desc-text">{{ formatTime(row.lastExecuteTime) }}</div>
                </template>
                <template #runControl="{ row }">
                  <div class="flex-column fz12">
                    <div class="flex-center" :class="{ mb2: tab === 'offline' }">
                      <span class="black-label mr5">{{ t('att.resource.taskStatusLabel') }}</span>
                      <el-switch :model-value="row.status === '1'" disabled :aria-label="row.status === '1' ? t('att.resource.taskEnabled') : t('att.resource.taskDisabled')" />
                    </div>
                    <div v-if="tab === 'offline'" class="flex-center">
                      <span class="black-label mr5">{{ t('att.resource.scheduleStatusLabel') }}</span>
                      <el-switch :model-value="row.schedulerState === '1'" disabled :aria-label="row.schedulerState === '1' ? t('att.resource.scheduleOnline') : t('att.resource.scheduleOffline')" />
                    </div>
                  </div>
                </template>
                <template #execution="{ row }">
                  <div class="flex-column fz14 grey-black-text">
                    <div class="flex-center">
                      <el-tag v-if="row.executionType" size="small">{{ executionPolicies[row.executionType] || row.executionType }}</el-tag>
                      <span v-else>—</span>
                    </div>
                    <div v-if="row.cronExpression" class="flex-center mt7">
                      <el-icon class="mr5 blue-text"><Clock /></el-icon>
                      <span class="text-ellipsis" :title="row.cronExpression">{{ formatScheduleTime(row.cronExpression) }}</span>
                    </div>
                  </div>
                </template>
                <template #createdAt="{ row }">{{ formatTime(row.createTime) }}</template>
                <template #action="{ row }">
                  <el-button link type="primary" icon="View" @click="openTask(row)">{{ t('att.resource.detail') }}</el-button>
                </template>
                <template #empty>
                  <div class="empty-bg">
                    <span class="empty-bg-image" aria-hidden="true"></span>
                    <p>{{ emptyTasksText }}</p>
                  </div>
                </template>
              </QtTable>
              <div v-if="filtered.length" class="qt-table--pagination">
                <el-pagination v-model:current-page="page" v-model:page-size="size" background
                               :total="filtered.length" :page-sizes="[5, 10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
                />
              </div>
            </QtWrap>
          </template>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-if="task" align-center :model-value="true" :title="t('att.resource.taskDetail')" width="min(830px, 92vw)" @close="task = null">
      <DescriptionsInfo :data="task" :items="taskInfo" :column="2" placeholder="—" />
      <div class="h2-titles row-full mt15 mb15">{{ t('att.resource.referencedResources') }}</div>
      <div class="qt-table">
        <div class="qt-table--main" :class="{ 'is-empty': !task.resources?.length }">
          <el-table :data="task.resources || []">
            <el-table-column :label="t('att.resource.name')" prop="name" show-overflow-tooltip />
            <el-table-column :label="t('att.resource.path')" min-width="200" show-overflow-tooltip>
              <template #default="{ row }">{{ linkedStoragePath(row) }}</template>
            </el-table-column>
            <el-table-column :label="t('att.resource.referencedVersion')" width="150">
              <template #default="{ row }">
                V{{ row.versionNo }}
                <el-tag v-if="row.resourceId === resource.id" size="small">{{ t('att.resource.currentResource') }}</el-tag>
              </template>
            </el-table-column>
            <template #empty>
              <div class="empty-bg">
                <span class="empty-bg-image" aria-hidden="true"></span>
                <p>{{ t('att.resource.emptyReferences') }}</p>
              </div>
            </template>
          </el-table>
        </div>
      </div>
      <template #footer>
        <el-button @click="task = null">{{ t('att.resource.close') }}</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { useI18n } from 'vue-i18n';
import { computed, reactive, ref, watch } from 'vue';
import moment from 'moment';
import { Clock } from '@element-plus/icons-vue';
import DescriptionsInfo from '@/components/QtDescriptionsInfo/index.vue';
import QtSearchBar from '@/components/QtSearchBar/index.vue';
import QtTable from '@/components/QtTable/index.vue';
import QtWrap from '@/components/QtWrap/index.vue';
import SvgIcon from '@/components/QtSvgIcon/index.vue';
import { useDict } from '@/utils/dict';
import { formatScheduleTime } from '@/utils/cronUtils';
import LastRunInfo from '@/views/dpp/task/components/lastRunInfo.vue';
import { getScriptTypeIcon } from '@/views/dpp/task/developTask/taskIcon';
import ResourceFileIcon from './ResourceFileIcon.vue';
import { downloadAttResource, getAttResourceTask } from '@/api/att/resource/resource';
import { copyPath, detectFileType, getEngines, getExecutionStates, formatSize, formatTime, getTaskTabs } from './resourceDisplay';

const { t } = useI18n();
const { dpp_script_type } = useDict('dpp_script_type');
const taskTypeLabel = type => dpp_script_type.value?.find(item => item.value === type)?.label || type;
const executionStates = computed(() => getExecutionStates(t));
const taskTabs = computed(() => getTaskTabs(t));
const engines = computed(() => getEngines(t));

const props = defineProps({
  resource: { type: Object, required: true },
  initialTab: { type: String, default: 'offline' },
  loading: Boolean,
});
const emit = defineEmits(['back', 'refresh']);
const detailTabs = computed(() => [
  { name: 'offline', label: t('att.resource.taskOffline') },
  { name: 'realtime', label: t('att.resource.taskRealtime') },
  { name: 'basic', label: t('att.resource.basic') },
  { name: 'versions', label: t('att.resource.versions') },
]);
const tableLayout = { fullContent: false, actions: { table: { search: false, columns: false } } };
const tableActions = { getList: () => emit('refresh') };
const searchActions = { getList: search, resetQuery: reset };
const tab = ref(props.initialTab);
const filters = reactive({});
const applied = ref({});
const page = ref(1);
const size = ref(10);
const task = ref(null);
const taskTables = ref([]);
const taskTableConfig = { notPagination: true, table: { stripe: true, rowKey: 'id' } };
const taskColumns = computed(() => [
  { label: t('att.resource.id'), slot: 'taskId', minWidth: 80 },
  {
    label: t('att.resource.taskInfo'), minWidth: tab.value === 'offline' ? 300 : 450, align: 'left',
    info: {
      icon: row => getScriptTypeIcon(row.taskType),
      title: 'name',
      click: openTask,
      desc: row => [taskTypeLabel(row.taskType), row.description].filter(Boolean).join(' · '),
    },
  },
  { label: t('att.resource.lastRun'), slot: 'lastRun', minWidth: 180, align: 'left' },
  { label: t('att.resource.runControl'), slot: 'runControl', minWidth: 140, align: 'left' },
  ...(tab.value === 'offline' ? [{ label: t('att.resource.strategySchedule'), slot: 'execution', minWidth: 180, align: 'left' }] : []),
  { label: t('att.resource.owner'), minWidth: 130, align: 'left', list: [{ prop: 'ownerName' }, { prop: 'ownerPhone' }] },
  { label: t('att.resource.creator'), minWidth: 130, align: 'left', list: [{ prop: 'creatorName' }, { prop: 'creatorPhone' }] },
  { label: t('att.resource.createdAt'), slot: 'createdAt', minWidth: 160, align: 'left' },
  { label: t('att.resource.action'), slot: 'action', width: 82, fixed: 'right' },
]);
const executionPolicies = { PARALLEL: t('att.resource.parallel'), SERIAL_WAIT: t('att.resource.serialWait'), SERIAL_DISCARD: t('att.resource.serialDiscard'), SERIAL_PRIORITY: t('att.resource.serialPriority') };
const summary = computed(() => [
  { label: t('att.resource.resourceType'), value: props.resource.resourceType === 'JAR' ? 'JAR' : 'File' },
  ...(props.resource.resourceType === 'JAR' ? [] : [{ label: t('att.resource.fileType'), slot: 'fileType' }]),
  { label: t('att.resource.engineType'), value: engines.value[props.resource.engineType] },
  { label: t('att.resource.currentVersion'), value: props.resource.versionNo ? 'V' + props.resource.versionNo : '—' },
  { label: t('att.resource.fileName'), key: 'fileName' },
  { label: t('att.resource.fileSize'), value: formatSize(props.resource.fileSize) },
  { label: t('att.resource.owner'), key: 'ownerName' },
]);
const basic = computed(() => {
  const resource = props.resource;
  return [
    { label: t('att.resource.fileSource'), value: !resource.currentVersionId ? '—' : t('att.resource.localUpload') },
    { label: t('att.resource.ownerContact'), key: 'ownerPhone' },
    { label: t('att.resource.creator'), value: [resource.creatorName, resource.creatorPhone].filter(Boolean).join(' / ') },
    { label: t('att.resource.createdAt'), value: formatTime(resource.createTime) },
    { label: t('att.resource.updatedAt'), value: formatTime(resource.updateTime) },
    { label: t('att.resource.path'), slot: 'storagePath', span: 3 },
    { label: t('att.resource.description'), key: 'description', span: 3 },
  ];
});
const taskInfo = computed(() => [
  { label: t('att.resource.taskName'), key: 'name' },
  { label: t('att.resource.taskType'), value: taskTypeLabel(task.value.taskType) },
  { label: t('att.resource.taskStatus'), value: task.value.status === '1' ? t('att.resource.enabled') : t('att.resource.disabled') },
  { label: t('att.resource.executionStatus'), value: executionStates.value[task.value.executionStatus] },
  { label: t('att.resource.owner'), key: 'ownerName' },
  { label: t('att.resource.contact'), key: 'ownerPhone' },
  { label: t('att.resource.creator'), key: 'creatorName' },
  { label: t('att.resource.createdAt'), value: formatTime(task.value.createTime) },
  ...(task.value.kind === 'offline' ? [
    { label: t('att.resource.executionPolicy'), value: executionPolicies[task.value.executionType] || task.value.executionType },
    { label: t('att.resource.executionPlan'), key: 'cronExpression' },
  ] : []),
  { label: t('att.resource.taskDescription'), key: 'description', span: 2 },
]);
const versions = computed(() => props.resource.versions || []);
const operators = computed(() => [...new Set(versions.value.map(version => version.operatorName).filter(Boolean))]);
const searchItems = computed(() => tab.value === 'versions' ? [
  { label: t('att.resource.versionNo'), prop: 'version', component: { is: 'input' } },
  { label: t('att.resource.operator'), prop: 'operator', component: {
    is: 'select', options: operators.value.map(name => ({ label: name, value: name })),
  } },
  { label: t('att.resource.versionCreated'), prop: 'date', component: { is: 'date-picker', placeholder: t('att.resource.pickDate') } },
] : [
  { label: t('att.resource.taskName'), prop: 'name', component: { is: 'input' } },
  { label: t('att.resource.taskStatus'), prop: 'status', component: {
    is: 'select', options: [{ label: t('att.resource.enabled'), value: '1' }, { label: t('att.resource.disabled'), value: '0' }],
  } },
  { label: t('att.resource.executionStatus'), prop: 'execution', component: {
    is: 'select', options: Object.entries(executionStates.value).map(([value, label]) => ({ value, label })),
  } },
]);
const tasks = computed(() => (props.resource.tasks || []).filter(row => row.kind === tab.value));
const emptyTasksText = computed(() => tasks.value.length ? t('att.resource.emptyMatchingTasks') : t('att.resource.emptyTaskRefs', { type: taskTabs.value[tab.value] }));
const filtered = computed(() => {
  const query = applied.value;
  if (tab.value === 'versions') {
    return versions.value.filter(row =>
      (!query.version || ('V' + row.versionNo).toLowerCase().includes(query.version.toLowerCase()))
      && (!query.operator || row.operatorName === query.operator)
      && (!query.date || formatTime(row.createTime, 'YYYY-MM-DD') === query.date));
  }
  return tasks.value.filter(row => (!query.name || row.name?.toLowerCase().includes(query.name.toLowerCase()))
    && (!query.status || (row.status === '1' ? '1' : '0') === query.status)
    && (!query.execution || row.executionStatus === query.execution));
});
const pageRows = computed(() => filtered.value.slice((page.value - 1) * size.value, page.value * size.value));
watch(tab, reset);
watch(pageRows, () => taskTables.value[0]?.getList(), { flush: 'post' });
watch(size, () => { page.value = 1; });
watch(filtered, rows => { page.value = Math.min(page.value, Math.max(1, Math.ceil(rows.length / size.value))); });

function getTaskRows() {
  return Promise.resolve({ data: pageRows.value });
}

function search() {
  applied.value = { ...filters, name: filters.name?.trim(), version: filters.version?.trim() };
  page.value = 1;
}
function reset() { Object.keys(filters).forEach(key => delete filters[key]); search(); }

function duration(row) {
  if (!row.lastExecuteTime || !row.lastExecuteEndTime) return '';
  const seconds = moment(row.lastExecuteEndTime).diff(moment(row.lastExecuteTime), 'seconds');
  if (!Number.isFinite(seconds) || seconds < 0) return '';
  return seconds >= 60 ? t('att.resource.minutesSeconds', { minutes: Math.floor(seconds / 60), seconds: seconds % 60 }) : t('att.resource.seconds', { seconds });
}

function linkedStoragePath(row) {
  if (row.resourceId !== props.resource.id) return '—';
  if (row.versionId && row.versionId === props.resource.currentVersionId) return props.resource.referencePath || '—';
  return versions.value.find(version => version.id === row.versionId)?.storagePath || '—';
}

async function openTask(row) {
  const { data } = await getAttResourceTask(props.resource.id, row.id);
  task.value = data;
}
</script>

<style scoped>
.resource-heading {
  min-width: 0;
  margin-right: var(--qt-space-4);
}

.task-id {
  flex-shrink: 0;
}

.infotop-title .task-id.long-id {
  aspect-ratio: auto;
}

.detail-search {
  width: 100%;
  min-width: 0;
}

.detail-search :deep(.el-form) {
  row-gap: var(--qt-space-3);
}

.detail-search :deep(.el-form-item) {
  margin-bottom: 0;
}

.detail-search :deep(.search-btns .el-form-item__content) {
  gap: var(--qt-space-3);
}

.file-name {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

.file-name :deep(.resource-file-icon) {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.ellipsis {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  min-width: 0;
}

.ellipsis :deep(span) {
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
