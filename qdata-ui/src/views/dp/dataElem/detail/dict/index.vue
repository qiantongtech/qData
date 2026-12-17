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
  <div class="app-container" ref="app-container">
    <qt-detail-info
      :show="showSearch"
      :data="dpDataElemDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: sys_disable,
      }"
      :items="detailItems"
    />
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <qt-tab-pane label="关联逻辑模型" name="0" lazy :tip="{content:'引用了该代码表的所有逻辑模型'}">
          <logical-model-list
            query-type="codeTable"
            :query-value="id"
            :show-unbind="false"
          />
        </qt-tab-pane>
        <qt-tab-pane label="关联资产" name="3" lazy :tip="{content:'查看引用了该代码表的所有资产'}">
          <asset data-elem-type="2" />
        </qt-tab-pane>
        <qt-tab-pane label="代码字典" name="1" :tip="{content:'查看和管理该代码表的所有枚举值'}">
          <codeDict />
        </qt-tab-pane>
        <qt-tab-pane label="代码映射" name="2" :tip="{content:'查看该代码表与其他系统或标准之间的映射关系'}">
          <codeMap />
        </qt-tab-pane>
        <el-tab-pane label="详细信息" name="5" lazy>
          <info :daDiscoveryTaskDetail="dpDataElemDetail" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="DpDataElem">
import { getDpDataElem } from "@/api/dp/dataElem/dataElem";
import { useRoute, useRouter } from "vue-router";
import codeDict from "@/views/dp/dataElem/detail/dict/codeDict.vue";
import codeMap from "@/views/dp/dataElem/detail/dict/codeMap.vue";
import asset from "@/views/dp/dataElem/detail/components/asset.vue";
import info from "@/views/dp/dataElem/detail/column/info.vue";
import logicalModelList from "@/views/dp/document/detail/model.vue";
const { proxy } = getCurrentInstance();
const { column_type, sys_disable, dp_data_elem_code_type } = proxy.useDict(
  "column_type",
  "sys_disable",
  "dp_data_elem_code_type"
);
const router = useRouter();
const activeName = ref("0"); // 默认选中"关联逻辑模型"tab

const handleClick = (tab, event) => {
  console.log(tab, event);
};

const showSearch = ref(true);
const route = useRoute();
let id = route.query.id || 1;
// 监听 id 变化
watch(
  () => route.query.id,
  (newId) => {
    id = newId || -1; // 如果 id 为空，使用默认值 1
    getDpDataElemDetailById();
  },
  { immediate: true } // `immediate` 为 true 表示页面加载时也会立即执行一次 watch
);
const data = reactive({
  dpDataElemDetail: {},
  form: {},
});

const { dpDataElemDetail, form } = toRefs(data);
const detailItems = computed(() => [
  { label: "标准数据元类目", key: "catName" },
  { label: "字段类型", key: "columnType" },
  { label: "类型", key: "type", dictOptions: dp_data_elem_code_type.value },
]);
/** 复杂详情页面上方表单查询 */
function getDpDataElemDetailById() {
  const _id = id;
  if (!id || id == -1) return;
  getDpDataElem(_id).then((response) => {
    if (!response.data) return;
    dpDataElemDetail.value = response.data;
    console.log(dpDataElemDetail.value);
  });
}
// 页面加载时获取数据
onMounted(() => {
  getDpDataElemDetailById();
});
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0px 15px;

  .pagecont-bottom {
    min-height: calc(100vh - 380px) !important;
  }
}
</style>
