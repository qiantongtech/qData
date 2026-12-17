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
   <el-dialog
     :title="td('sys.system.roleAuth.selectUser')"
     v-model="visible"
     width="830px"
     top="5vh"
     append-to-body
   >
      <qt-wrap
        :columns="tableColumns"
        :table-ref="refTable"
        :config="{ fullContent: false, search: true, actions: { table: { columns: false } } }"
      >
        <template #search>
          <qt-search-bar
            :params="queryParams"
            ref="queryRef"
          >
            <template #fields>
              <el-form-item :label="td('sys.system.roleAuth.userName')" prop="userName">
                 <el-input
                   v-model="queryParams.userName"
                   :placeholder="td('sys.system.roleAuth.userNamePlaceholder')"
                   clearable
                   style="width: 180px"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('sys.system.roleAuth.phone')" prop="phonenumber">
                 <el-input
                   v-model="queryParams.phonenumber"
                   :placeholder="td('sys.system.roleAuth.phonePlaceholder')"
                   clearable
                   style="width: 180px"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
            </template>
            <template #actions>
              <el-form-item>
                 <el-button type="primary" icon="Search" @click="handleQuery">{{ td('sys.system.roleAuth.searchBtn') }}</el-button>
                 <el-button icon="Refresh" @click="resetQuery">{{ td('common.button.reset') }}</el-button>
              </el-form-item>
            </template>
          </qt-search-bar>
        </template>
        <qt-table
          :columns="tableColumns"
          @row-click="clickRow"
          ref="refTable"
          :data="userList"
          @selection-change="handleSelectionChange"
          height="260px"
          :refresh="getList"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          :total="total"
          @pagination="getList"
        >
          <template #dictStatus="{ row }">
            <qt-dict-tag :options="sys_normal_disable" :value="row.status" />
          </template>
        </qt-table>
      </qt-wrap>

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
      type: [Number, String],
      default: undefined
   }
});

const { proxy } = getCurrentInstance();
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
   proxy.$refs["refTable"].elTableRef.toggleRowSelection(row);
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

// Table instances and pagination state for the shared list components.
const refTable = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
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
  }
]));

// Keep dictionary refs in the page while using configured table columns.
const { sys_normal_disable } = getCurrentInstance().proxy.useDict("sys_normal_disable");
</script>
