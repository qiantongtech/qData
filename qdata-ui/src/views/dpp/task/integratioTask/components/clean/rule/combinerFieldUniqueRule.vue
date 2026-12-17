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
  <!--  Combination field deduplication  -->
  <el-form ref="formRef" :model="form" label-width="130px" :disabled="falg">
    <div class="deduplication-config">
      <div class="justify-between mb15">
        <el-row :gutter="15" class="btn-style">
          <el-col :span="1.5">
            <el-button type="primary" plain @click="addtypecolumns">
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增排序字段
            </el-button>
          </el-col>
        </el-row>
      </div>
      <el-table
        :data="form.stringValue"
        btype
        stripe
        style="width: 100%"
        row-key="sort"
        ref="dragTable"
      >
        <el-table-column label="序号" width="80" align="left">
          <template #default="{ $index }">
            <div
              class="allowDrag"
              style="
                cursor: move;
                display: flex;
                justify-content: center;
                align-items: center;
              "
            >
              <el-icon>
                <Operation />
              </el-icon>
              <span style="margin-left: var(--qt-space-1)">{{ $index + 1 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="columns" label="字段名称" align="left">
          <template #default="{ row }">
            <template v-if="!falg">
              <el-select
                v-model="row.columns"
                placeholder="请选择清洗字段"
                clearable
              >
                <el-option
                  v-for="dict in inputFields"
                  :key="dict.columnName"
                  :label="dict.label"
                  :value="dict.columnName"
                  :disabled="iscolumnsDisabled(dict.columnName, row.id)"
                />
              </el-select>
            </template>
            <div v-else class="form-readonly">
              {{
                inputFields.find((d) => d.columnName === row.columns)?.label ||
                row.columns ||
                "-"
              }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="type" label="排序顺序" align="left">
          <template #default="{ row }">
            <template v-if="!falg">
              <el-select v-model="row.type" placeholder="请选择" size="default">
                <el-option label="升序" value="1"></el-option>
                <el-option label="降序" value="0"></el-option>
              </el-select>
            </template>
            <div v-else class="form-readonly">
              {{ row.type === "1" ? "升序" : row.type === "0" ? "降序" : "-" }}
            </div>
          </template>
        </el-table-column>
        <el-table-column v-if="!falg" label="操作" align="center" width="100">
          <template #default="scope">
            <el-button
              link
              type="danger"
              icon="Delete"
              @click="handleDeletetypecolumns(scope.$index)"
              >删除</el-button
            >
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table>
    </div>
    <el-form-item label="去重策略" prop="handleType" style="margin-top: var(--qt-space-5)">
      <el-radio-group
        v-model="form.handleType"
        class="strategy-radio-group"
        :disabled="falg"
      >
        <el-radio label="1" class="radio-item">
          <span class="radio-label">保留首条记录</span>
        </el-radio>
        <p class="strategy-0ription">
          系统将根据去重条件保留满足去重规则记录中的第一条记录。
        </p>
        <el-radio label="2" class="radio-item">
          <span class="radio-label">保留最新记录</span>
        </el-radio>
        <p class="strategy-0ription">
          系统将根据去重条件保留满足去重规则记录中的最新记录。
        </p>
      </el-radio-group>
    </el-form-item>
  </el-form>
</template>

<script setup name="columnsCombiner">
import Sortable from "sortablejs";
const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
});
const form = reactive({ ...props.form });
const exposedcolumnss = ["stringValue", "handleType"];
const data = Object.fromEntries(exposedcolumnss.map((key) => [key, form[key]])); // Add a sorting field, the default sort order is descending

let dragTable = ref(null);
let sortableInstance = null;
function setSort() {
  nextTick(() => {
    const tbody = dragTable.value?.$el.querySelector(
      ".el-table__body-wrapper tbody"
    );
    if (!tbody) {
      console.warn("tbody 找不到，拖拽初始化失败");
      return;
    }

    if (sortableInstance) {
      sortableInstance.destroy();
    }

    sortableInstance = Sortable.create(tbody, {
      handle: ".allowDrag",
      animation: 150,
      onEnd: (evt) => {
        const movedItem = form.stringValue.splice(evt.oldIndex, 1)[0];
        form.stringValue.splice(evt.newIndex, 0, movedItem);
        console.log(
          "拖拽后顺序:",
          form.stringValue.map((f) => f.sort)
        );
      },
    });
  });
}
const addtypecolumns = () => {
  form.stringValue.push({
    sort: form.stringValue.length,
    columns: "", // Field name
    type: "0", // Default descending order
  });
  setSort();
};
// Remove sort field
const handleDeletetypecolumns = (index) => {
  form.stringValue.splice(index, 1);
  setSort();
};
// Determine whether the field has been selected by other rows, disable the duplicate option
const iscolumnsDisabled = (columnsName, currentRowId) => {
  return form.stringValue.some(
    (item) => item.columns === columnsName && item.id !== currentRowId
  );
};
const formRef = ref(null);
function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (!valid) {
        resolve({ valid: false });
        return;
      }

      // If no sorting field is added, directly pass
      if (!form.stringValue || form.stringValue.length === 0) {
        resolve({
          valid: true,
          data,
        });
        return;
      }

      // Verify that each field name is not empty
      for (const item of form.stringValue) {
        if (!item.columns) {
          ElMessage.warning("排序字段名称不能为空");
          resolve({ valid: false });
          return;
        }
      }

      // Check that field names are not repeated
      const columnss = form.stringValue.map((item) => item.columns);
      const hasDuplicate = new Set(columnss).size !== columnss.length;
      if (hasDuplicate) {
        ElMessage.warning("排序字段名称不能重复");
        resolve({ valid: false });
        return;
      }

      // Sort is updated only if the array has a value
      if (form.stringValue && form.stringValue.length > 0) {
        form.stringValue.forEach((item, index) => {
          item.sort = index + 1;
        });
      }

      resolve({
        valid: true,
        data,
      });
    });
  });
}

setSort();
defineExpose({ validate });
</script>

<style scoped lang="scss">
.deduplication-config {
  padding-left: 57px;
}
</style>
