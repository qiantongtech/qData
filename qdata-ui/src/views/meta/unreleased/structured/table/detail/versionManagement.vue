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
  <div class="version-management">
    <qt-wrap
      :columns="tableStore.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #handle="{ row }">
          <el-button
            link
            type="primary"
            icon="view"
            @click="handleCompareClick(row)"
          >
            {{ label("compareVersion") }}
          </el-button>
          <el-button
            v-if="row.finalFlag != '1'"
            link
            type="primary"
            :disabled="hasFinalVersion && row.finalFlag != '1'"
            :loading="finalLoading[row.id]"
            @click="handleSetActiveVersion(row)"
          >
            <qt-svg-icon icon-class="meta-finalize" class="handle-svg-icon" />
            {{ label("setFinal") }}
          </el-button>
          <el-button
            v-if="row.finalFlag == '1'"
            link
            type="primary"
            :loading="finalLoading[row.id]"
            @click="handleCancelActiveVersion(row)"
          >
            <qt-svg-icon icon-class="meta-cancel" class="handle-svg-icon" />
            {{ label("cancelFinal") }}
          </el-button>
        </template>

        <template #updateMsg="{ row }">
          <div class="change-detail">
            {{ formatChangeLog(row.updateMsg) }}
          </div>
        </template>
      </qt-table>
    </qt-wrap>
  </div>
</template>

<script setup name="VersionManagement">
import useDefaultLang from "@/composables/useDefaultLang";
import { reactive, watch, ref, getCurrentInstance, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { listMcTableLog, updateFinalFlag } from "@/api/mc/tableLog/tableLog.js";
const { td } = useDefaultLang();
const label = (key) => td("meta.unreleased.structured.table.detail." + key);

const changePatterns = [
  ["initial", /^Initial collection$/],
  ["added", /^Added: (\d+) columns?: (.+)$/],
  ["deleted", /^Deleted: (\d+) columns?: (.+)$/],
  ["updated", /^Updated: (\d+) columns?: (.+)$/],
  ["comment", /^Table comment changed; previous comment: ([\s\S]*?), new comment: ([\s\S]*)$/],
  ["indexes", /^Table index fields changed; previous indexes: (.*?), new index fields: (.*)$/],
  ["storage", /^Table storage size changed; previous size: (\d+), new size: (\d+)$/],
];

function formatChangeLog(message) {
  if (!message) return "-";
  // Collection entries end in a semicolon and a newline. Values can contain semicolons.
  return message.split(/(?<=;)\r?\n/).map((entry) => {
    const text = entry.replace(/;$/, "");
    for (const [key, pattern] of changePatterns) {
      const match = text.match(pattern);
      if (match) {
        return td("meta.unreleased.structured.table.detail.changeLog." + key, entry, {
          first: match[1],
          second: match[2],
        });
      }
    }
    return entry;
  }).join("\n");
}

const { proxy } = getCurrentInstance();
const tableRef = ref(null);
const router = useRouter();
const route = useRoute();
const finalLoading = reactive({});
const props = defineProps({
  detail: {
    type: Object,
    required: true,
  },
});

const emit = defineEmits(["refreshDetail"]);

const hasFinalVersion = computed(() => {
  return props.detail?.finalVersion != null && props.detail.finalVersion !== "";
});

function handleCompareClick(row) {
  router.push({
    path: route.path.replace(/detail$/, "compare"),
    query: { id: row.id, tableId: props.detail.id },
  });
}

async function handleSetActiveVersion(row) {
  finalLoading[row.id] = true;
  try {
    await proxy.$modal.confirm(label("setFinalConfirm"));
    await updateFinalFlag({
      id: row.id,
      tableId: props.detail.id,
      finalFlag: "1",
    });
    emit("refreshDetail");
  } catch (error) {
  } finally {
    finalLoading[row.id] = false;
  }
}

async function handleCancelActiveVersion(row) {
  finalLoading[row.id] = true;
  try {
    await proxy.$modal.confirm(label("cancelFinalConfirm"));
    await updateFinalFlag({
      id: row.id,
      tableId: props.detail.id,
      finalFlag: "0",
    });
    emit("refreshDetail");
  } catch (error) {
  } finally {
    finalLoading[row.id] = false;
  }
}

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  params: {
    tableId: "",
  },
  columns: [
    {
      label: label("version"),
      prop: "version",
      align: "left",
    },
    {
      label: label("changeDetail"),
      prop: "updateMsg",
      showOverflowTooltip: false,
      slot: "updateMsg",
      minWidth: 160,
      align: "left",
    },
    {
      label: label("operatorName"),
      prop: "createBy",
      align: "left",
    },
    {
      label: label("versionTime"),
      prop: "createTime",
      sortable: true,
      date: true,
    },
    {
      label: label("actions"),
      slot: "handle",
      fixed: "right",
      width: 250,
    },
  ],
  func: listMcTableLog,
});

watch(
  () => props.detail.id,
  (newId) => {
    if (newId) {
      tableStore.params.tableId = newId;
      tableRef.value?.getList();
    }
  },
  { immediate: true }
);

</script>
<style scoped>
.change-detail {
  white-space: pre-line;
  word-break: break-all;
  line-height: 1.5;
}
</style>
