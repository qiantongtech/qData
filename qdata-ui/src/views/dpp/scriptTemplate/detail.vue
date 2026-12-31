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
  <div class="app-container" ref="app-container" v-loading="loading">
    <DetailInfo
      mode="free"
      :data="detail"
      :header="{ nameKey: 'name', className: 'clearfixs' }"
      :items="items"
      time-format="{y}-{m}-{d} {h}:{i}:{s}"
    >
      <template #header-status>
        <el-tag v-if="detail.id" :type="detail.validFlag ? 'success' : 'warning'" size="small">{{ detail.validFlag ? '启用' : '禁用' }}</el-tag>
      </template>
      <template #templateType>
        <el-tag v-if="detail.id">
          <span class="flex items-center">
            <img :src="getScriptTypeIcon(detail.type)" width="16" class="mr5" alt="" />
            {{ detail.typeName }}
          </span>
        </el-tag>
      </template>
    </DetailInfo>

    <div v-if="detail.id" class="pagecont-bottom">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="代码信息" name="code">
          <div class="code-actions qt-actions-sm">
            <el-button plain icon="CopyDocument" :disabled="!detail.content" @click="copyCode">复制代码</el-button>
            <el-button type="warning" icon="Download" :disabled="!detail.content" @click="downloadCode">下载代码</el-button>
          </div>
          <div v-if="detail.content" class="code-preview">
            <CodeShow
              line-numbers="on"
              :model-value="detail.content"
              :language="language"
              :read-only="true"
              :config="{ domReadOnly: true, renderLineHighlight: 'none', folding: false }"
              :enable-suggestions="false"
            />
          </div>
          <div v-else class="empty-bg code-empty">
            <span class="empty-bg-image" aria-hidden="true"></span>
            <p>暂无模板代码</p>
          </div>
        </el-tab-pane>
        <el-tab-pane label="配置详情" name="config" lazy>
          <qt-wrap :columns="columns" :table-ref="parameterTable"
            :config="{ fullContent: false, actions: { table: { search: false } } }">
            <template #actions-data>
              <QtGuideTipPanel type="plain" title="本页支持查看脚本模板及其参数。如需修改，请返回脚本模板列表。" />
            </template>
            <qt-table ref="parameterTable" :columns="columns"
              :config="{ autoPagination: true }" :func="loadParameters" />
          </qt-wrap>
        </el-tab-pane>
      </el-tabs>
    </div>
    <div v-else-if="!loading" class="empty-bg code-empty">
      <span class="empty-bg-image" aria-hidden="true"></span>
      <p>未找到脚本模板</p>
    </div>
  </div>
</template>

<script setup>
import { computed, getCurrentInstance, ref, watch } from "vue";
import { useRoute } from "vue-router";
import { saveAs } from "file-saver";
import DetailInfo from "@/components/QtDetailInfo/index.vue";
import CodeShow from "@/components/QtSqlEditor/editorShow/index.vue";
import { getScriptTypeIcon } from "@/views/dpp/task/developTask/taskIcon";
import { writeClipboardText } from "@/directive/common/copyText.js";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
import { getTemplate, types } from "@/api/dpp/scriptTemplate";

const { proxy } = getCurrentInstance();
const route = useRoute();
const loading = ref(false);
const detail = ref({});
const activeTab = ref("code");
const parameterTable = ref();
const columns = ref([
  { label: "编号", prop: "number", width: 80, align: "left" },
  { label: "参数名称", prop: "name", align: "left", showOverflowTooltip: true },
  { label: "参数值", prop: "value", align: "left", showOverflowTooltip: true },
]);

async function loadParameters() {
  const { id, projectCode } = route.query;
  const { data } = await getTemplate(id, projectCode);
  try {
    const rows = JSON.parse(data?.parameters || "[]");
    return { data: Array.isArray(rows) ? rows.map((row, index) => ({ ...row, number: index + 1 })) : [] };
  } catch {
    proxy.$modal.msgError("模板参数格式错误");
    return { data: [] };
  }
}
const items = [
  { label: "模板类型", key: "typeName", slot: "templateType" },
  { label: "任务类目", key: "catName" },
  { label: "负责人", key: "ownerName" },
  { label: "描述", key: "description", span: 24 },
  { label: "创建人", key: "createBy" },
  { label: "创建时间", key: "createTime", type: "time" },
  { label: "修改时间", key: "updateTime", type: "time" },
];

const language = computed(() => ({ 6: "shell", 7: "python" }[detail.value.type] || "flinksql"));

function categoryPath(categories, id) {
  const byId = new Map(categories.map(item => [String(item.id), item]));
  const names = [];
  let node = byId.get(String(id));
  while (node) {
    names.unshift(node.name);
    byId.delete(String(node.id));
    node = byId.get(String(node.parentId));
  }
  return names.join(" / ");
}

watch(() => route.fullPath, async (_, previous, onCleanup) => {
  if (route.path !== "/dpp/scriptTemplate/detail") return;
  const { id, projectCode } = route.query;
  let current = true;
  onCleanup(() => { current = false; });
  detail.value = {};
  activeTab.value = "code";
  loading.value = true;
  try {
    const { data } = await getTemplate(id, projectCode);
    if (!current || !data) return;
    detail.value = {
      ...data, typeName: types[data.type], catName: data.catCode,
      createBy: proxy.formatPersonContact(data.createBy, data.createPhone),
      ownerName: proxy.formatPersonContact(data.ownerName, data.contactNumber),
    };
    const cats = await listAttTaskCat({ projectId: data.projectId, projectCode, validFlag: true });
    if (current) detail.value.catName = categoryPath(cats.data || [], data.catId) || data.catCode;
  } finally {
    if (current) loading.value = false;
  }
}, { immediate: true });

async function copyCode(event) {
  try {
    await writeClipboardText(detail.value.content, event.currentTarget.parentElement);
    proxy.$modal.msgSuccess("复制成功");
  } catch {
    proxy.$modal.msgError("复制失败，请手动复制");
  }
}

function downloadCode() {
  const { type, name, content } = detail.value;
  const extension = { 6: "sh", 7: "py" }[type] || "sql";
  saveAs(new Blob([content], { type: "text/plain;charset=utf-8" }), name + "." + extension);
}
</script>

<style scoped>
.code-actions {
  display: flex;
  align-items: center;
  margin: 0 0 12px;
}
.code-preview {
  height: max(320px, calc(100vh - 465px));
}
.code-preview :deep(.monaco-editor-background),
.code-preview :deep(.monaco-editor .margin) {
  background-color: var(--qt-control-disabled-background);
}
.empty-bg p {
  color: var(--qt-text-secondary, #909399);
  font-size: var(--qt-font-size-base, 14px);
}
.code-empty {
  padding: 40px 0;
}
</style>
