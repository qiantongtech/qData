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
  <div class="view-con">
    <qt-table v-if="dataReady" v-bind="tableStore" ref="tableRef">
      <template #fileName="{ row }">
        {{ (row.name ?? "-") + (row.ext ? "." + row.ext : "") }}
      </template>
      <template #fileType="{ row }">
        <img
          v-if="row.ext == 'xlsx' || row.ext == 'xls' || row.fileType == '1'"
          src="@/assets/modules/dpp/icons/asset/xlsx.svg"
        />
        <img
          v-else-if="row.ext == 'csv' || row.fileType == '2'"
          src="@/assets/modules/dpp/icons/asset/csv.svg"
        />
        <span v-else>{{ row.fileTypeName || row.ext || "-" }}</span>
      </template>
      <template #action="{ row }">
        <el-button
          link
          type="primary"
          icon="Download"
          @click="handleDownload(row)"
        >
          下载
        </el-button>
      </template>
    </qt-table>
  </div>
</template>
<script setup name="fileDownload">
const { proxy } = getCurrentInstance();
import { assetFileDownload } from "@/api/da/assetMart/assetMart.js";
import { computed, onMounted, watch, nextTick } from "vue";

const props = defineProps({
  form1: {
    type: Object,
    default: () => ({}),
  },
  assetId: {
    type: [String, Number],
    default: undefined,
  },
});

const tableRef = ref(null);
const loading = ref(false);
const { da_asset_download_filetype } = proxy.useDict(
  "da_asset_download_filetype"
);

// 字典缺失时的兜底导出格式，与 handleDownload 的 extMap 保持一致
const DEFAULT_DOWNLOAD_FILETYPES = [
  { value: "1", label: "Excel" },
  { value: "2", label: "CSV" },
];

// 数据是否准备好：form1 数据存在（至少有 name 或 id）即可渲染，
// 导出格式优先取字典，字典为空时用兜底格式
const dataReady = computed(() => {
  return !!(props.form1 && (props.form1.name || props.form1.id));
});

const fileList = computed(() => {
  if (!dataReady.value) return [];

  const fileTypes =
    da_asset_download_filetype.value && da_asset_download_filetype.value.length
      ? da_asset_download_filetype.value
      : DEFAULT_DOWNLOAD_FILETYPES;

  return fileTypes.map((item, index) => ({
    id: index + 1,
    fileType: item.value,
    fileTypeName: item.label,
    name: props.form1?.name || "文件",
  }));
});

const listLocalData = () => {
  return Promise.resolve({
    data: fileList.value,
    total: fileList.value.length,
  });
};

const tableStore = computed(() => {
  const baseColumns = [
    {
      label: "编号",
      prop: "id",
      width: 55,
      align: "center",
      sortable: true,
    },
    {
      label: "文件名称",
      align: "center",
      slot: "fileName",
    },
    {
      label: "文件类型",
      align: "center",
      slot: "fileType",
    },
    {
      label: "操作",
      width: 120,
      align: "center",
      slot: "action",
      fixed: "right",
    },
  ];

  return {
    config: {
      notPagination: true,
      sort: true,
      table: {
        rowKey: "id",
        defaultExpandAll: true,
      },
    },
    columns: baseColumns,
    func: listLocalData,
    loading: loading.value,
  };
});

// 只在数据准备好时才渲染表格；qt-table 不会自动加载，
// 需监听 dataReady 在表格挂载后主动触发 getList
watch(
  dataReady,
  (ready) => {
    if (ready) {
      nextTick(() => tableRef.value?.getList());
    }
  },
  { immediate: true }
);

const handleDownload = async (item) => {
  const loadingInstance = ElLoading.service({
    lock: true,
    text: "文件下载中，请稍候...",
    background: "rgba(0, 0, 0, 0.7)",
    target: document.body,
  });

  try {
    const data = {
      assetName: props.form1?.name || "",
      assetId: props.assetId || props.form1?.id,
      fileType: item.fileType,
    };
    const blobData = await assetFileDownload(data);

    const extMap = {
      1: "xlsx",
      2: "csv",
      3: "pdf",
    };
    const ext = extMap[item.fileType] || "xlsx";
    const fileName = `${
      props.form1?.name || "dataAsset"
    }_${new Date().getTime()}.${ext}`;

    const blob = new Blob([blobData], { type: "application/octet-stream" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = fileName;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);

    ElMessage.success("下载成功");
  } catch (err) {
    console.error("下载失败", err);
    ElMessage.warning("下载失败");
  } finally {
    loadingInstance.close();
  }
};
</script>
