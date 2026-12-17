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
    <qt-detail-info
      :show="showSearch"
      :data="form"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: sys_disable,
      }"
      :items="detailItems"
    />
    <!-- 标签页部分 -->
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <qt-tab-pane label="关联逻辑模型" name="0" lazy :tip="{content:'引用了该数据元的所有逻辑模型'}">
          <logical-model-list
            query-type="dataElem"
            :query-value="dataElemId"
            :show-unbind="false"
          />
        </qt-tab-pane>
        <qt-tab-pane label="关联资产" name="3" lazy :tip="{content:'查看引用了该数据元的所有资产'}">
          <asset />
        </qt-tab-pane>
        <qt-tab-pane label="关联清洗规则" name="1" lazy :tip="{content:'查看和管理该数据元相关的数据清洗规则，如“数值边界调整”、“空值填充”等，用于提升数据质量'}">
          <cleanRule :dataElemId="dataElemId" dataType="2" />
        </qt-tab-pane>
        <qt-tab-pane label="关联稽查规则" name="2" lazy :tip="{content:'查看该数据元参与的数据质量稽查规则，如“必填性检查”、“格式校验”等，确保数据一致性'}">
          <auditRule :dataElemId="dataElemId" dataType="1" />
        </qt-tab-pane>
        <el-tab-pane label="详细信息" name="5" lazy>
          <info :daDiscoveryTaskDetail="form" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="dataElemDetailDialog">
import { useRoute } from "vue-router";
import { getDpDataElem } from "@/api/dp/dataElem/dataElem";
import cleanRule from "@/views/dp/dataElem/detail/column/cleanRule";
import auditRule from "@/views/dp/dataElem/detail/column/auditRule";
import asset from "@/views/dp/dataElem/detail/components/asset.vue";
import info from "@/views/dp/dataElem/detail/column/info.vue";
import logicalModelList from "@/views/dp/document/detail/model.vue";
const { proxy } = getCurrentInstance();

const { sys_disable, dp_data_elem_code_type } = proxy.useDict(
  "sys_disable",
  "dp_data_elem_code_type"
);
const data = reactive({
  form: {},
  activeName: "0", // 默认选中"关联逻辑模型"tab
});
const { form, activeName } = toRefs(data);
const dataElemId = ref("");
const route = useRoute();
dataElemId.value = route.query.id;
const detailItems = computed(() => [
  {
    label: "英文名称",
    key: "engName",
  },
  {
    label: "标准数据元类目",
    key: "catName",
  },
  {
    label: "类型",
    key: "type",
    dictOptions: dp_data_elem_code_type.value,
  },
]);
// 监听 id 变化
watch(
  () => route.query.id,
  (newId) => {
    getDetail(newId);
  },
  { immediate: true }
);
/** 详情按钮操作 */
function getDetail(newId) {
  if (!newId) return;
  getDpDataElem(newId).then((response) => {
    form.value = response.data;
  });
}
</script>
