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
  <!-- Apply for service pop-up box -->
  <el-dialog
    title="步骤里的字段和其来源"
    v-model="open"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
  >
    <div class="info-line">
      <span class="label">步骤名称：</span>
      <span class="value">{{ form.name || "-" }}</span>
    </div>
    <el-divider content-position="center">
      <span class="blue-text">{{ title }}</span>
    </el-divider>
    <el-table stripe height="420px" :data="tableFields">
      <el-table-column label="序号" type="index" width="80" align="left">
        <template #default="scope">
          <span>{{ scope.$index + 1 }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="字段名称"
        align="left"
        prop="columnName"
        :show-overflow-tooltip="{ effect: 'light' }"
      />
      <!-- <el-table-column label="字段注释"  align="left" prop="description" :show-overflow-tooltip="{effect: 'light'}">
                <template #default="scope">
                    {{ scope.row.description || "-" }}
                </template>
            </el-table-column> -->
      <el-table-column
        label="字段类型"
        align="left"
        prop="columnType"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="scope">
          {{ scope.row.columnType || "-" }}
        </template>
      </el-table-column>
      <el-table-column label="字段长度" align="left" prop="length" width="70" sortable>
        <template #default="scope">
          {{ scope.row.length || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        label="字段精度"
        align="left"
        prop="precision"
        width="70"
        sortable
      >
        <template #default="scope">
          {{ scope.row.precision || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        label="步骤来源"
        align="left"
        prop="source"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="scope">
          {{ scope.row.source || "-" }}
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg">
          <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
          <p>暂无记录</p>
        </div>
      </template>
    </el-table>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">关 闭</el-button>
        <!-- <el-button type="primary" @click="submitForm">确 定</el-button> -->
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="RpApplyDialog">
const emit = defineEmits(["setLoading"]);
const open = ref(false);
const cancel = () => {
  open.value = false;
  reset();
};
const tableFields = ref({});

let title = ref();
let form = ref({});
const show = async (data, node, tit) => {
  console.log("🚀 ~ show ~ node:", node.data.name);
  form.value.name = node.data.name;
  console.log("🚀 ~ show ~     form.value.name :", form.value.name);
  tableFields.value = data;
  title.value = tit;
  open.value = true;
};
defineExpose({ show });
// #endregion
</script>
<style lang="scss" scoped>
.blue-text {
  color: var(--qt-primary);
}

.info-line {
  // padding: 8px 12px;
  font-size: var(--qt-font-size-base);
}

.label {
  color: var(--qt-text-secondary);
  font-weight: var(--qt-font-weight-bold);
  margin-right: var(--qt-space-2);
}

.value {
  color: #303133;
}
</style>
