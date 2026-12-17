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
  <qt-wrap
    :columns="tableStore.columns"
    :tableRef="tableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
  >
    <template #actions-data>
      <el-button
        type="primary"
        plain
        @click="openRuleSelector"
        @mousedown="(e) => e.preventDefault()"
      >
        <i class="iconfont-mini icon-xinzeng mr5"></i>关联
      </el-button>
    </template>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #index="{ $index }">
        <span>{{
          (tableStore.params.pageNum - 1) * tableStore.params.pageSize +
          $index +
          1
        }}</span>
      </template>
      <template #status="{ row }">
        {{ row.status == "1" ? "上线" : "下线" }}
      </template>
      <template #action="{ row, $index }">
        <el-button
          link
          type="primary"
          icon="view"
          @click="openRuleDialog(row, $index + 1, true)"
          >详情</el-button
        >
        <el-button
          link
          type="primary"
          icon="Edit"
          @click="openRuleDialog(row, $index + 1)"
          >修改</el-button
        >
        <el-button
          link
          type="danger"
          icon="Delete"
          @click="handleRuleDelete(row)"
          >删除</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>
  <RuleSelectorDialog
    ref="ruleSelectorDialog"
    @confirm="RuleSelectorconfirm"
    :type="3"
  />
</template>

<script setup name="dataElemClean">
import RuleSelectorDialog from "@/views/dpp/task/integratioTask/components/clean/rule/ruleBase.vue";
import {
  listDpDataElemRuleRel,
  dpDataElemRuleRel,
  putDpDataElemRuleRel,
  DlEPutDpDataElemRuleRel,
} from "@/api/dp/dataElem/dataElem";
const { proxy } = getCurrentInstance();

const props = defineProps({
  dataElemId: {
    required: true,
    type: String,
  },
  ruleType: {
    required: true,
    type: String,
    default: 2,
  },
});
const { att_rule_clean_type, att_rule_level } = proxy.useDict(
  "att_rule_clean_type",
  "att_rule_level"
);

const showSearch = ref(true);
const typeName = ref(null);

const data = reactive({
  form: {
    name: null,
    level: null,
    type: null,
  },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dataElemId: null,
    type: 2,
  },
});
const { queryParams, form } = toRefs(data);
queryParams.value.dataElemId = props.dataElemId;
/** 删除按钮操作 */
function handleRuleDelete(row) {
  const _ids = row.id;
  proxy.$modal
    .confirm("是否确认删除关联的清洗规则数据？")
    .then(function () {
      return DlEPutDpDataElemRuleRel(_ids);
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}
let ruleSelectorDialog = ref();
const openRuleSelector = (row) => {
  ruleSelectorDialog.value.openDialog(row);
};
function RuleSelectorconfirm(obj, mode) {
  let api = obj?.id ? putDpDataElemRuleRel : dpDataElemRuleRel;
  api({
    ...obj,
    rule: obj.ruleConfig,
    dataElemId: props.dataElemId,
    type: 2,
    ruleId: obj.ruleCode,
    ruleDescription: obj.ruleDesc,
    dimensionType: obj.parentName,
  }).then((res) => {
    if (res.code == 200) {
      proxy.$message.success(res.msg);
      open.value = false;
      handleQueryClick();
    } else {
      proxy.$message.warning(res.msg);
    }
  });
  ruleSelectorDialog.value.closeDialog();
}
// 表单重置
function reset() {
  form.value = {
    name: null,
    level: null,
    type: null,
    qualityDim: null,
  };
  typeName.value = null;
}
const openRuleDialog = (row, index, falg) => {
  ruleSelectorDialog.value.openDialog(
    {
      ...row,
      ruleDesc: row.ruleDescription,
      dimensionType: row.parentName,
      ruleConfig: row.rule,
    },
    index,
    falg
  );
};
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { type: "index", label: "编号", width: 60, sortable: true },
    { label: "清洗名称", prop: "name", align: "left", width: 200 },
    {
      label: "描述",
      prop: "ruleDescription",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "清洗规则",
      prop: "ruleName",
      align: "left",
      width: 200,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "维度",
      prop: "dimensionType",
      align: "left",
      width: 150,
      showOverflowTooltip: { effect: "light" },
    },
    { label: "状态", prop: "status", slot: "status" },
    {
      label: "创建人",
      prop: "createBy",
      align: "left",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      width: 160,
      date: true,
    },

    { label: "操作", width: 250, fixed: "right", slot: "action" },
  ],
  func: listDpDataElemRuleRel,
  params: queryParams.value,
});

function handleQueryClick() {
  tableRef.value && tableRef.value.getList();
}
</script>
