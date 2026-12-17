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
      <qt-wrap
        :columns="tableColumns"
        :table-ref="listTableRef"
        :config="{ actions: { table: { columns: false } } }"
      >
        <template #search>
          <qt-search-bar
            :params="queryParams"
            ref="queryRef"
            :config="{ form: { class: 'btn-style' } }"
            @query="handleQuery"
            @reset="resetQuery"
          >
            <template #fields>
              <el-form-item :label="td('sys.monitor.online.loginAddr')" prop="ipaddr">
                 <el-input
                   v-model="queryParams.ipaddr"
                   :placeholder="td('sys.monitor.online.loginAddrPlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('sys.monitor.online.userName')" prop="userName">
                 <el-input
                   v-model="queryParams.userName"
                   :placeholder="td('sys.monitor.online.userNamePlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
            </template>
          </qt-search-bar>
        </template>
        <qt-table
          :columns="tableColumns"
          ref="listTableRef"
          height="60vh"
          stripe
          :data="onlineList.slice((pageNum - 1) * pageSize, pageNum * pageSize)"
          style="width: 100%;"
          :refresh="getList"
          :loading="loading"
          v-model:page="pageNum"
          v-model:limit="pageSize"
          :total="total"
        >
          <template #actions="scope">
             <el-button
               link
               type="danger"
               icon="Delete"
               @click="handleForceLogout(scope.row)"
               v-hasPermi="['monitor:online:forceLogout']"
             >{{ td('sys.monitor.online.forceLogout') }}</el-button>
          </template>
        </qt-table>
      </qt-wrap>
   </div>
</template>

<script setup name="Online">
import useDefaultLang from "@/composables/useDefaultLang";
import { forceLogout, list as initData } from "@/api/system/monitor/online.js";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();

const onlineList = ref([]);
const loading = ref(true);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);

const queryParams = ref({
   ipaddr: undefined,
   userName: undefined
});

/** Query login log list */
function getList() {
   loading.value = true;
   initData(queryParams.value).then(response => {
      onlineList.value = response.rows;
      total.value = response.total;
      loading.value = false;
   });
}

/** Search button action */
function handleQuery() {
   pageNum.value = 1;
   getList();
}

/** reset button action */
function resetQuery() {
   proxy.resetForm("queryRef");
   handleQuery();
}

/** Forced back button operation */
function handleForceLogout(row) {
   proxy.$modal.confirm(td('sys.monitor.online.confirmForceLogout', '', { name: row.userName })).then(function () {
      return forceLogout(row.tokenId);
   }).then(() => {
      getList();
      proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
   }).catch(() => { });
}

getList();

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    type: "index",
    align: "center",
    index: (index) => ((unref(pageNum) - 1) * unref(pageSize) + index + 1),
    minWidth: 80,
  },
  {
    label: unref(td)('sys.monitor.online.sessionId'),
    align: "center",
    prop: "tokenId",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.online.loginName'),
    align: "center",
    prop: "userName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.online.dept'),
    align: "center",
    prop: "deptName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.online.host'),
    align: "center",
    prop: "ipaddr",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.online.loginLocation'),
    align: "center",
    prop: "loginLocation",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.online.os'),
    align: "center",
    prop: "os",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.online.browser'),
    align: "center",
    prop: "browser",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.monitor.online.loginTime'),
    align: "center",
    prop: "loginTime",
    width: 180,
    date: "{y}-{m}-{d} {h}:{i}:{s}",
    minWidth: 180,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 240,
    slot: "actions",
    minWidth: 240,
  }
]));
</script>

<style scoped lang="scss"></style>
