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
    <section class="pagecont-top">
      <h4 class="form-header h4">{{ td('sys.system.user.basicInfo') }}</h4>
      <el-form :model="form" class="btn-style">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item :label="td('sys.system.user.userNameLabel')" prop="nickName">
              <el-input v-model="form.nickName" disabled />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item :label="td('sys.system.user.loginAccount')" prop="userName">
              <el-input v-model="form.userName" disabled />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </section>

    <section class="pagecont-bottom">
      <qt-wrap
        :config="{ fullContent: false, actions: { show: false } }"
        :columns="columns"
        :table-ref="roleRef"
      >
        <h4 class="form-header h4">{{ td('sys.system.user.roleInfo') }}</h4>
        <qt-table
          :columns="tableColumns"
          stripe
          height="500px"
          :loading="loading"
          :row-key="getRowKey"
          @row-click="clickRow"
          ref="roleRef"
          @selection-change="handleSelectionChange"
          :data="roles.slice((pageNum - 1) * pageSize, pageNum * pageSize)"
          :refresh="() => (roles.slice((pageNum - 1) * pageSize, pageNum * pageSize))"
          v-model:page="pageNum"
          v-model:limit="pageSize"
          :total="total"
        >
      </qt-table>
      <el-form label-width="100px">
        <div style="text-align: center; margin-left: -120px; margin-top: 30px">
          <el-button type="primary" @click="submitForm()">{{ td('common.button.confirm') }}</el-button>
          <el-button @click="close()">{{ td('common.button.return') }}</el-button>
        </div>
      </el-form>
      </qt-wrap>
    </section>
  </div>
</template>

<script setup name="AuthRole">
import useDefaultLang from "@/composables/useDefaultLang";
import { getAuthRole, updateAuthRole } from "@/api/system/system/user.js";

const { td } = useDefaultLang();
const route = useRoute();
const { proxy } = getCurrentInstance();

const loading = ref(true);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);
const roleIds = ref([]);
const roles = ref([]);
const form = ref({
  nickName: undefined,
  userName: undefined,
  userId: undefined,
});

/** Click to select row data */
function clickRow(row) {
  proxy.$refs["roleRef"].elTableRef.toggleRowSelection(row);
}

/** Multiple selection box selected data */
function handleSelectionChange(selection) {
  roleIds.value = selection.map((item) => item.roleId);
}

/** Save selected data number */
function getRowKey(row) {
  return row.roleId;
}

/** close button */
function close() {
  const obj = { path: "/sys/user" };
  proxy.$tab.closeOpenPage(obj);
}

/** submit button */
function submitForm() {
  const userId = form.value.userId;
  const rIds = roleIds.value.join(",");
  updateAuthRole({ userId: userId, roleIds: rIds }).then((response) => {
    proxy.$modal.msgSuccess(td('sys.system.user.authSuccess'));
    close();
  });
}

(() => {
  const userId = route.params && route.params.userId;
  if (userId) {
    loading.value = true;
    getAuthRole(userId).then((response) => {
      form.value = response.user;
      roles.value = response.roles;
      total.value = roles.value.length;
      nextTick(() => {
        roles.value.forEach((row) => {
          if (row.flag) {
            proxy.$refs["roleRef"].elTableRef.toggleRowSelection(row);
          }
        });
      });
      loading.value = false;
    });
  }
})();

// Table instances and pagination state for the shared list components.
const roleRef = ref(null);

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
    type: "selection",
    reserveSelection: true,
    width: 55,
    minWidth: 55,
  },
  {
    label: unref(td)('sys.system.role.roleNo'),
    align: "center",
    prop: "roleId",
  },
  {
    label: unref(td)('sys.system.role.roleName'),
    align: "center",
    prop: "roleName",
  },
  {
    label: unref(td)('sys.system.role.permissionChar'),
    align: "center",
    prop: "roleKey",
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    date: "{y}-{m}-{d} {h}:{i}:{s}",
    minWidth: 180,
  }
]));
</script>
