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
      v-model:show-search="showSearch"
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
            <el-form-item :label="td('sys.system.roleAuth.userName')" prop="userName">
              <el-input
                v-model="queryParams.userName"
                :placeholder="td('sys.system.roleAuth.userNamePlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.system.roleAuth.phone')" prop="phonenumber">
              <el-input
                v-model="queryParams.phonenumber"
                :placeholder="td('sys.system.roleAuth.phonePlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <template #actions-data>
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="openSelectUser"
          v-hasPermi="['system:role:add']"
        >{{ td('sys.system.roleAuth.addUser') }}</el-button>
        <el-button
          type="danger"
          plain
          icon="CircleClose"
          :disabled="multiple"
          @click="cancelAuthUserAll"
          v-hasPermi="['system:role:remove']"
        >{{ td('sys.system.roleAuth.batchCancelAuth') }}</el-button>
        <el-button
          type="warning"
          plain
          icon="Close"
          @click="handleClose"
        >{{ td('common.button.close') }}</el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="listTableRef"
        stripe
        height="60vh"
        :data="userList"
        @selection-change="handleSelectionChange"
        :refresh="getList"
        :loading="loading"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
        :hide-empty-pagination="false"
      >
        <template #actions="scope">
          <el-button
            link
            type="primary"
            icon="CircleClose"
            @click="cancelAuthUser(scope.row)"
            v-hasPermi="['system:role:remove']"
          >{{ td('sys.system.roleAuth.cancelAuth') }}</el-button>
        </template>

        <template #dictStatus="{ row }">
          <qt-dict-tag :options="sys_normal_disable" :value="row.status" />
        </template>
      </qt-table>
    </qt-wrap>
    <select-user ref="selectRef" :roleId="queryParams.roleId" @ok="handleQuery" />
  </div>
</template>

<script setup name="AuthUser">
import useDefaultLang from "@/composables/useDefaultLang";
import selectUser from "./selectUser.vue";
import { allocatedUserList, authUserCancel, authUserCancelAll } from "@/api/system/system/role.js";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const route = useRoute();
const { proxy } = getCurrentInstance();
const userList = ref([]);
const loading = ref(true);
const showSearch = ref(true);
const multiple = ref(true);
const total = ref(0);
const userIds = ref([]);

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleId: route.params.roleId,
  userName: undefined,
  phonenumber: undefined,
});

/** Query the list of authorized users */
function getList() {
  loading.value = true;
  allocatedUserList(queryParams).then((response) => {
    userList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

/** back button */
function handleClose() {
  const obj = { path: "/sys/role" };
  proxy.$tab.closeOpenPage(obj);
}

/** Search button action */
function handleQuery() {
  queryParams.pageNum = 1;
  getList();
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

/** Multiple selection box selected data */
function handleSelectionChange(selection) {
  userIds.value = selection.map((item) => item.userId);
  multiple.value = !selection.length;
}

/** Open the authorized user table pop-up window */
function openSelectUser() {
  proxy.$refs["selectRef"].show();
}

/** Cancel authorization button operation */
function cancelAuthUser(row) {
  proxy.$modal
    .confirm(td('sys.system.roleAuth.confirmCancelAuth', '', { name: row.userName }))
    .then(function () {
      return authUserCancel({ userId: row.userId, roleId: queryParams.roleId });
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(td('sys.system.roleAuth.cancelAuthSuccess'));
    })
    .catch(() => { });
}

/** Batch deauthorization button operation */
function cancelAuthUserAll(row) {
  const roleId = queryParams.roleId;
  const uIds = userIds.value.join(",");
  proxy.$modal
    .confirm(td('sys.system.roleAuth.confirmBatchCancel'))
    .then(function () {
      return authUserCancelAll({ roleId: roleId, userIds: uIds });
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(td('sys.system.roleAuth.cancelAuthSuccess'));
    })
    .catch(() => { });
}

getList();

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    align: "center",
    minWidth: 55,
  },
  {
    label: unref(td)('sys.system.roleAuth.userName'),
    prop: "userName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.system.roleAuth.userNickName'),
    prop: "nickName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.system.roleAuth.email'),
    prop: "email",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.system.roleAuth.mobile'),
    prop: "phonenumber",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('common.texts.status'),
    align: "center",
    columnKey: "status",
    slot: "dictStatus",
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    date: "{y}-{m}-{d} {h}:{i}:{s}",
    minWidth: 180,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    slot: "actions",
  }
]));

// Keep dictionary refs in the page while using configured table columns.
const { sys_normal_disable } = getCurrentInstance().proxy.useDict("sys_normal_disable");
</script>
