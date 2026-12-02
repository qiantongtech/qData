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
   <!-- authorized user -->
   <el-dialog :title="td('sys.system.roleAuth.selectUser')" v-model="visible" width="830px" top="5vh" append-to-body>
      <el-form :model="queryParams" ref="queryRef" :inline="true">
         <el-form-item :label="td('sys.system.roleAuth.userName')" prop="userName">
            <el-input v-model="queryParams.userName" :placeholder="td('sys.system.roleAuth.userNamePlaceholder')" clearable style="width: 180px"
               @keyup.enter="handleQuery" />
         </el-form-item>
         <el-form-item :label="td('sys.system.roleAuth.phone')" prop="phonenumber">
            <el-input v-model="queryParams.phonenumber" :placeholder="td('sys.system.roleAuth.phonePlaceholder')" clearable style="width: 180px"
               @keyup.enter="handleQuery" />
         </el-form-item>
         <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">{{ td('sys.system.roleAuth.searchBtn') }}</el-button>
            <el-button icon="Refresh" @click="resetQuery">{{ td('common.button.reset') }}</el-button>
         </el-form-item>
      </el-form>
      <el-row>
         <el-table @row-click="clickRow" ref="refTable" :data="userList" @selection-change="handleSelectionChange"
            height="260px">
            <el-table-column type="selection" width="55"></el-table-column>
            <el-table-column :label="td('sys.system.roleAuth.userName')" prop="userName" :show-overflow-tooltip="true" />
            <el-table-column :label="td('sys.system.roleAuth.userNickName')" prop="nickName" :show-overflow-tooltip="true" />
            <el-table-column :label="td('sys.system.roleAuth.email')" prop="email" :show-overflow-tooltip="true" />
            <el-table-column :label="td('sys.system.roleAuth.mobile')" prop="phonenumber" :show-overflow-tooltip="true" />
            <el-table-column :label="td('common.texts.status')" align="center" prop="status">
               <template #default="scope">
                  <dict-tag :options="sys_normal_disable" :value="scope.row.status" />
               </template>
            </el-table-column>
            <el-table-column :label="td('common.texts.createdTime')" align="center" prop="createTime" width="180">
               <template #default="scope">
                  <span>{{ parseTime(scope.row.createTime) }}</span>
               </template>
            </el-table-column>
         </el-table>
      </el-row>
      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
         v-model:limit="queryParams.pageSize" @pagination="getList" />
      <template #footer>
         <div class="dialog-footer">
            <el-button type="primary" @click="handleSelectUser">{{ td('common.button.confirm') }}</el-button>
            <el-button @click="visible = false">{{ td('common.button.cancel') }}</el-button>
         </div>
      </template>
   </el-dialog>
</template>

<script setup name="SelectUser">
import useDefaultLang from "@/composables/useDefaultLang";
import { authUserSelectAll, unallocatedUserList } from "@/api/system/system/role.js";

const { td } = useDefaultLang();
const props = defineProps({
   roleId: {
      type: [Number, String]
   }
});

const { proxy } = getCurrentInstance();
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");

const userList = ref([]);
const visible = ref(false);
const total = ref(0);
const userIds = ref([]);

const queryParams = reactive({
   pageNum: 1,
   pageSize: 10,
   roleId: undefined,
   userName: undefined,
   phonenumber: undefined
});

// Show popup
function show() {
   queryParams.roleId = props.roleId;
   getList();
   visible.value = true;
}

/**Select row */
function clickRow(row) {
   proxy.$refs["refTable"].toggleRowSelection(row);
}

// Multiple selection box selected data
function handleSelectionChange(selection) {
   userIds.value = selection.map(item => item.userId);
}

// Query table data
function getList() {
   unallocatedUserList(queryParams).then(res => {
      userList.value = res.rows;
      total.value = res.total;
   });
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

const emit = defineEmits(["ok"]);
/** Select authorized user operations */
function handleSelectUser() {
   const roleId = queryParams.roleId;
   const uIds = userIds.value.join(",");
   if (uIds == "") {
      proxy.$modal.msgError(td('sys.system.roleAuth.selectAssignUser'));
      return;
   }
   authUserSelectAll({ roleId: roleId, userIds: uIds }).then(res => {
      proxy.$modal.msgSuccess(res.msg);
      visible.value = false;
      emit("ok");
   });
}

defineExpose({
   show,
});
</script>
