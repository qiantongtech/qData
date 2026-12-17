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
  <div class="basic-info">
    <el-descriptions title="" :column="2" border>
      <el-descriptions-item
        v-for="(item, index) in fileDesc"
        :key="index"
        label-class-name="base-label"
        :span="item.span || 1"
        class-name="base-content"
      >
        <template #label>
          <div class="cell-item">{{ item.label }}</div>
        </template>
        <span v-if="item.key == 'tags'">
          <template v-if="item.value.length != 0">
            <el-tag v-for="tag in item.value" :key="tag" class="mr10">
              {{ tag }}
            </el-tag>
          </template>
          <template v-else>-</template>
        </span>
        <span v-else-if="item.key == 'status'">
          <qt-dict-tag :options="dp_document_status" :value="getDescValue(item)" />
        </span>
        <div v-else-if="item.key == 'updateTime'">
          {{
            parseTime(
              form1.updateTime,
              "{y}-{m}-{d} {h}:{i}"
            ) || "-"
          }}
        </div>
        <div v-else-if="item.key == 'createTime'">
          {{
            parseTime(
              form1.createTime,
              "{y}-{m}-{d} {h}:{i}"
            ) || "-"
          }}
        </div>
        <div v-else-if="item.key == 'releaseDate'">
          {{
            parseTime(
              form1.releaseDate,
              "{y}-{m}-{d} {h}:{i}"
            ) || "-"
          }}

        </div>
        <div v-else-if="item.key == 'implementationDate'">
          {{
            parseTime(
              form1.implementationDate,
              "{y}-{m}-{d} {h}:{i}"
            ) || "-"
          }}

        </div>
        <div v-else-if="item.key == 'abolitionDate'">
          {{
            parseTime(
              form1.abolitionDate,
              "{y}-{m}-{d} {h}:{i}"
            ) || "-"
          }}

        </div>
        <span v-else-if="item.key == 'createType'">{{ item.value == 1 ? td('dp.document.virtualAssetCreate') : td('dp.document.fullAssetCreate') }}</span>
        <span v-else>{{ getDescValue(item) }}</span>
      </el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup name="BasicInfo">
import useDefaultLang from "@/composables/useDefaultLang"

const { td } = useDefaultLang();
const props = defineProps({
  form1: {
    type: Object,
    default: () => { },
  },
});
const { proxy } = getCurrentInstance();
const { column_type, sys_disable, dp_document_status } = proxy.useDict(
  "column_type",
  "sys_disable",
  "dp_document_status"
);
const fileDesc = ref([
  { key: "releaseDate", label: td('dp.document.releaseDate') },
  { key: "implementationDate", label: td('dp.document.implementationDate') },
  { key: "abolitionDate", label: td('dp.document.abolitionDate') },
  // { key: "fileName", label: "filename" },
  { key: "fileUrl", label: td('dp.document.file') },
  { key: "createBy", label: td('common.texts.createdBy') },
  { key: "createTime", label: td('common.texts.createdTime') },
  {
    key: "updateBy",
    label: td('common.texts.updatedBy'),
    value: "",
  },
  {
    key: "updateTime",
    label: td('common.texts.updatedTime'),
    value: "",
    type: "time",
  },
  { key: "remark", label: td('common.texts.remark'), span: 2 },]);
const getDescValue = (row) => {
  let detail = { ...props.form1 };
  if (props.form1) {
    if (props.form1.type == 2) {
      detail = { ...detail, ...props.form1.daAssetApi };
    }
    if (props.form1.type == 7) {
      detail = {
        ...detail,
        ...{
          fileName: props.form1.fileInfo?.name,
          filePath: props.form1.fileInfo?.path,
          fileType: props.form1.fileInfo?.type,
          fileSize: props.form1.fileInfo?.size,
          fileCreateTime: props.form1.fileInfo?.createTime,
          fileLastModified: props.form1.fileInfo?.lastModified,
          fileTime: props.form1.fileInfo?.time,
        },
      };
    }
    row.value = detail[row.key];
  }
  return row.value !== null && row.value !== undefined ? row.value : "-";
};
</script>

<style lang="scss" scoped>
:deep(.base-label) {
  width: 200px;

  .cell-item {
    font-weight: var(--qt-font-weight-medium);
  }
}
</style>
