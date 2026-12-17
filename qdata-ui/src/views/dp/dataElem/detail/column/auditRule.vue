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
        @click="openRuleSelector(undefined)"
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
    :dppQualityTaskObjSaveReqVO="[]"
    :type="3"
  />
</template>

<script setup name="dataElemAudit">
import { ref, watch } from "vue";

const { proxy } = getCurrentInstance();

const props = defineProps({
  dataElemId: {
    required: true,
    type: String,
  },
  ruleType: {
    required: true,
    type: String,
    default: 1,
  },
});

import {
  listDpDataElemRuleRel,
  dpDataElemRuleRel,
  putDpDataElemRuleRel,
  DlEPutDpDataElemRuleRel,
} from "@/api/dp/dataElem/dataElem";
import RuleSelectorDialog from "@/views/da/quality/qualityTask/components/ruleBase.vue";

const { att_rule_audit_q_dimension, att_rule_audit_type, att_rule_level } =
  proxy.useDict(
    "att_rule_audit_q_dimension",
    "att_rule_audit_type",
    "att_rule_level"
  );

const showSearch = ref(true);
const typeName = ref(null);

const data = reactive({
  form: {
    name: null,
    level: null,
    type: null,
    qualityDim: null,
  },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dataElemId: null,
    type: 1,
  },
  defaultProps: {
    children: "children",
    label: "name",
    isLeaf: "isLeaf",
  },
});
const { queryParams } = toRefs(data);
const open = ref(false);
const sourceName = ref("");
queryParams.value.dataElemId = props.dataElemId;

watch(sourceName, (val) => {
  proxy.$refs.tree.filter(val);
});

let ruleSelectorDialog = ref();
const openRuleSelector = (row) => {
  ruleSelectorDialog.value.openDialog(undefined, undefined, undefined);
};
const openRuleDialog = (row, index, falg) => {
  ruleSelectorDialog.value.openDialog(
    { ...row, ruleConfig: row.rule },
    index,
    falg
  );
};
function RuleSelectorconfirm(obj, mode) {
  let api = obj?.id ? putDpDataElemRuleRel : dpDataElemRuleRel;
  api({
    ...obj,
    dataElemId: props.dataElemId,
    type: 1,
    ruleId: obj.ruleCode,
  }).then((res) => {
    if (res.code == 200) {
      proxy.$message.success(res.msg);
      open.value = false;
      handleQueryClick();
    }
  });
  ruleSelectorDialog.value.closeDialog();
}

/** 删除按钮操作 */
function handleRuleDelete(row) {
  const _ids = row.id;
  proxy.$modal
    .confirm("是否确认删除关联稽查规则数据？")
    .then(function () {
      return DlEPutDpDataElemRuleRel(_ids);
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      height: 400,
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { type: "index", label: "编号", width: 60, sortable: true },
    { label: "稽查名称", prop: "name", align: "left", width: 200 },
    {
      label: "描述",
      prop: "ruleDescription",

      showOverflowTooltip: { effect: "light" },
    },
    { label: "稽查规则", prop: "ruleName", width: 200 },

    {
      label: "质量维度",
      prop: "dimensionType",
      dict: "att_rule_audit_q_dimension",

      width: 100,
    },
    { label: "状态", prop: "status", slot: "status" },

    {
      label: "创建人",
      prop: "createBy",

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
<style lang="scss" scoped>
</style>
