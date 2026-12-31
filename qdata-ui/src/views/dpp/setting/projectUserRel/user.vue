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
    :config="{ searchShadow: searchShadow }"
  >
    <template #search>
      <qt-search-bar
        v-bind="searchStore"
        :params="tableStore.params"
        @query="handleQuery"
        @reset="resetQuery"
      />
    </template>
    <template #actions-data>
      <el-button
        type="primary"
        plain
        icon="Plus"
        @click="handleAdd"
        v-hasPermi="['att:projectUserRel:add']"
      >
        新增
      </el-button>
      <el-button
        type="danger"
        plain
        icon="Delete"
        :disabled="multiple"
        @click="handleDelete"
        v-hasPermi="['att:projectUserRel:remove']"
      >
        移除
      </el-button>
    </template>

    <qt-table v-bind="tableStore" ref="tableRef">
      <template #userId="{ row }">
        {{ row.userId || "-" }}
      </template>
      <template #action="{ row }">
        <el-button
          link
          type="primary"
          icon="Edit"
          @click="handleUpdate(row)"
          v-hasPermi="['att:projectUserRel:edit']"
          >修改</el-button
        >
        <el-button
          link
          type="danger"
          icon="Delete"
          @click="handleDelete(row)"
          v-hasPermi="['att:projectUserRel:remove']"
          >移除</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>

  <!-- Add or modify project-user association dialog box -->
  <el-dialog
    :title="title"
    v-model="open"
    :append-to-body="false"
    class="warn-dialog-23012"
    width="700px"
    :append-to="$refs['app-container']"
    draggable
  >
    <template #header="{ close, titleId, titleClass }">
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ title }}
      </span>
    </template>
    <el-form
      ref="AttProjectUserRelRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col :span="24" v-if="form.id == null">
          <QtGuideTipPanel
            type="hint"
            class="mb15"
            title="如需添加新用户，请先点击‘<a href='/sys/user'>用户管理</a>’进行添加</span>。"
          />
        </el-col>
        <el-col :span="24" v-if="form.id == null">
          <el-form-item label="系统用户" prop="userNameList">
            <el-input
              style="width: 76%"
              v-model="form.userNameList"
              placeholder="请选择用户"
              disabled
            >
            </el-input>
            <el-button
              style="margin-left: var(--qt-space-3)"
              type="primary"
              @click="getListUser"
              >选择用户</el-button
            >
          </el-form-item>
        </el-col>
        <el-col :span="24" v-if="form.id != null">
          <el-form-item label="系统用户" prop="nickName">
            <el-input v-model="form.nickName" placeholder="请选择用户" disabled>
            </el-input>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="用户角色" prop="roleIdList">
            <el-checkbox-group
              v-model="form.roleIdList"
              class="checkbox-vertical"
            >
              <div
                v-for="item in roleList"
                :key="item.roleId"
                style="margin-bottom: 15px; height: 40px"
              >
                <el-checkbox :label="item.roleId">
                  {{ item.roleName }}
                </el-checkbox>
                <p
                  style="
                    display: flex;
                    align-items: center;
                    line-height: 1;
                    font-size: 12px;
                    color: #888;
                    margin-left: 23px;
                    margin-top: 10px;
                  "
                >
                  {{ item.remark }}
                </p>
              </div>
            </el-checkbox-group>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>

  <el-dialog
    title="用户选择"
    v-model="openTwo"
    width="1000px"
    class="user-select-tatble"
    draggable
  >
    <template>
      <span role="heading" aria-level="2" class="el-dialog__title">
        用户选择
      </span>
    </template>
    <!--User data-->
    <el-form
      class="btn-style"
      :model="queryParamsUser"
      ref="queryRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="登录账号" prop="userName">
        <el-input
          v-model="queryParamsUser.userName"
          placeholder="请输入登录账号"
          clearable
          class="el-form-input-width"
          @keyup.enter="handleQueryUser"
        />
      </el-form-item>
      <el-form-item label="手机号码" prop="phonenumber">
        <el-input
          v-model="queryParamsUser.phonenumber"
          placeholder="请输入手机号码"
          clearable
          class="el-form-input-width"
          @keyup.enter="handleQueryUser"
        />
      </el-form-item>
      <el-form-item>
        <el-button
          plain
          type="primary"
          @click="handleQueryUser"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
        </el-button>
        <el-button
          @click="resetQueryUser"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
        </el-button>
      </el-form-item>
    </el-form>
    <el-table
      ref="userTableRef"
      stripe
      v-loading="loadingUser"
      :data="userList"
      @selection-change="handleSelectionChangeUser"
      @sort-change="handleSortChangeUser"
    >
      <el-table-column type="selection" width="70" align="center" />
      <el-table-column
        label="编号"
        width="100"
        align="center"
        key="userId"
        prop="userId"
        sortable="custom"
      />
      <el-table-column
        label="登录账号"
        align="center"
        key="userName"
        prop="userName"
        :show-overflow-tooltip="{ effect: 'light' }"
      />
      <el-table-column
        label="用户姓名"
        align="center"
        key="nickName"
        prop="nickName"
        :show-overflow-tooltip="{ effect: 'light' }"
      />
      <el-table-column
        label="部门"
        width="180"
        align="center"
        key="deptName"
        prop="dept.deptName"
        :show-overflow-tooltip="{ effect: 'light' }"
      />
      <el-table-column
        label="手机号码"
        width="180"
        align="center"
        key="phonenumber"
        prop="phonenumber"
      />
      <el-table-column
        label="创建人"
        :show-overflow-tooltip="true"
        align="left"
        prop="createBy"
      >
        <template #default="scope">
          {{ scope.row.createBy || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        label="创建时间"
        align="center"
        prop="createTime"
        width="150"
      >
        <template #default="scope">
          <span>
            {{scope.row.createTime}}
          </span>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="totalUser > 0"
      :total="totalUser"
      v-model:page="queryParamsUser.pageNum"
      v-model:limit="queryParamsUser.pageSize"
      @pagination="getListUser"
    />
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="openTwo = false">取 消</el-button>
        <el-button type="primary" @click="submitFormUser"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="AttProjectUserRel">
import { listUser } from "@/api/system/system/user.js";
import {
  listAttProjectUserRel,
  getAttProjectUserRel,
  delAttProjectUserRel,
  checkAttProjectUserRelDelete,
  addAttProjectUserRel,
  updateAttProjectUserRel,
  editUserListAndRoleList,
  listRole,
  getRoleUser,
  addUserListAndRoleList,
} from "@/api/att/projectUserRel/attProjectUserRel";
import { getToken } from "@/utils/auth.js";
import useUserStore from "@/store/system/user";
import { addUserAndProject, noProjectUser } from "@/api/att/project/project.js";
import { ref } from "vue";

const props = defineProps({
  searchShadow: {
    type: Boolean,
    default: true,
  },
});

const { proxy } = getCurrentInstance();
const { sys_normal_disable, sys_user_sex } = proxy.useDict(
  "sys_normal_disable",
  "sys_user_sex"
);
const userList = ref([]);
const userStore = useUserStore();
const open = ref(false);
const openTwo = ref(false);
const openDetail = ref(false);
const loadingUser = ref(true);
const ids = ref([]);
const userIds = ref([]);
const idsUser = ref([]);
const userName = ref([]);
const single = ref(true);
const multiple = ref(true);
const totalUser = ref(0);
const title = ref("");
const router = useRouter();
const roleList = ref([]);
/*** User import parameters */
const upload = reactive({
  // Whether to display the pop-up layer (user import)
  open: false,
  // Popup layer title (user imported)
  title: "",
  // Whether to disable uploading
  isUploading: false,
  // Whether to update existing user data
  updateSupport: 0,
  // Set upload request headers
  headers: { Authorization: "Bearer " + getToken() },
  // Upload address
  url: import.meta.env.VITE_APP_BASE_API + "/att/AttProjectUserRel/importData",
});
const data = reactive({
  form: {
    userIdList: [],
    userNameList: [],
    roleIdList: [],
  },
  queryParamsUser: {
    pageNum: 1,
    pageSize: 10,
    projectId: null,
    userName: undefined,
    phoneNumber: undefined,
    status: undefined,
    deptId: undefined,
  },
  rules: {
    userNameList: [
      { required: true, message: "请选择用户", trigger: "change" },
    ],
    roleIdList: [
      { required: true, message: "请选择用户角色", trigger: "change" },
    ],
  },
});

const { queryParamsUser, form, rules } = toRefs(data);
let addUserAdnProject = ref(false);

const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    search: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    { type: "selection", width: 55, align: "center" },
    {
      label: "编号",
      width: 80,
      prop: "id",
      align: "center",
      sortable: true,
      sortableKey: "id",
      slot: "userId",
    },
    { label: "用户姓名", prop: "nickName", align: "center" },
    {
      label: "角色",
      prop: "roleStr",
      align: "center",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "部门", prop: "deptName", align: "center" },
    { label: "手机号", prop: "phoneNumber", align: "center" },
    { label: "创建人", prop: "createBy", align: "center" },
    {
      label: "创建时间",
      prop: "createTime",
      align: "center",
      width: 160,
      sortable: true,
      sortableKey: "create_time",
      date: true,
    },
    {
      label: "操作",
      align: "center",
      class: "small-padding fixed-width",
      fixed: "right",
      width: 240,
      slot: "action",
    },
  ],
  func: listWrapper,
  params: {
    projectId: null,
    nickName: undefined,
    phoneNumber: undefined,
  },
});

function listWrapper(params) {
  const p = { ...params };
  if (p.createTime && p.createTime.length === 2) {
    p.startTime = p.createTime[0];
    p.endTime = p.createTime[1] + " 23:59:59";
  }
  delete p.createTime;

  if (!p.projectId) {
    return Promise.resolve({ data: { rows: [], total: 0 } });
  }

  addUserAndProject(p.projectId).then((response) => {
    addUserAdnProject.value = response.data;
  });

  return listAttProjectUserRel(p).then((res) => {
    return {
      data: res.data,
    };
  });
}

const searchStore = reactive({
  items: [
    {
      label: "用户姓名",
      prop: "nickName",
      component: {
        is: "input",
        placeholder: "请输入用户姓名",
      },
    },
    {
      label: "手机号码",
      prop: "phoneNumber",
      component: {
        is: "input",
        placeholder: "请输入手机号码",
      },
    },
    {
      label: "创建时间",
      prop: "createTime",
      component: {
        is: "date-picker",
        type: "daterange",
        valueFormat: "YYYY-MM-DD",
        startPlaceholder: "开始日期",
        endPlaceholder: "结束日期",
      },
    },
  ],
});

// Monitor projectId changes in userStore
watch(
  () => userStore.projectId,
  (newValue, oldValue) => {
    if (newValue !== oldValue) {
      console.log(userStore.projectCode, "userStore.projectCode");

      tableStore.params.projectId = newValue;
      queryParamsUser.value.projectId = newValue;
      handleQuery();
    }
  },
  { immediate: true }
);

/** Query the list of relationships between projects and users */
function getList() {
  tableRef.value && tableRef.value.getList();
}

// 暴露 getList 给 qt-wrap 的刷新按钮使用
defineExpose({
  getList,
});

function getListUser() {
  loadingUser.value = true;
  noProjectUser(queryParamsUser.value).then((response) => {
    userList.value = response.rows;
    openTwo.value = true;
    totalUser.value = response.total;
    loadingUser.value = false;
    console.log(userList.value, "userList");

    // After the table is loaded, set the previously selected user
    nextTick(() => {
      userList.value.forEach((user) => {
        if (form.value.userIdList.includes(user.userId)) {
          proxy.$refs.userTableRef.toggleRowSelection(user, true);
        }
      });
    });
  });
}
/** Search button action */
function handleQueryUser() {
  queryParamsUser.value.pageNum = 1;
  getListUser();
}
/** reset button action */
function resetQueryUser() {
  queryParamsUser.value = {
    pageNum: 1,
    pageSize: 10,
    projectId: userStore.projectId,
    userName: undefined,
    phoneNumber: undefined,
    status: undefined,
    deptId: undefined,
  };
  handleQueryUser();
}
/** Submit button action */
function submitFormUser() {
  form.value.userIdList = idsUser.value;
  form.value.userNameList = userName.value;
  openTwo.value = false;
}
// Multiple selection box selected data
function handleSelectionChangeUser(selection) {
  idsUser.value = selection.map((item) => item.userId);
  userName.value = selection.map((item) => item.nickName);
}
function getRoleList() {
  if (tableStore.params.projectId) {
    listRole({ projectId: tableStore.params.projectId }).then((response) => {
      roleList.value = response.rows;
      console.log(roleList.value, "roleList");
    });
  }
}
// Cancel button
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// form reset
function reset() {
  form.value = {
    id: null,
    projectId: null,
    userId: null,
    userIdList: [],
    userName: null,
    userNameList: [],
    roleIdList: [],
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
  proxy.resetForm("AttProjectUserRelRef");
}

/** Search button action */
function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

/** reset button action */
function resetQuery() {
  tableStore.params.createTime = [];
  handleQuery();
}

// Multiple selection box selected data
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  userIds.value = selection.map((item) => item.userId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Sorting trigger events */
function handleSortChangeUser(column, prop, order) {
  queryParamsUser.value.orderByColumn = column.columnKey || column.prop;
  queryParamsUser.value.isAsc = column.order;
  getListUser();
}

/** Add button operation */
function handleAdd() {
  getRoleList();
  reset();
  open.value = true;
  title.value = "新增项目成员";
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value;
  getRoleList();
  getRoleUser(_id).then((response) => {
    form.value = response.data;
    console.log(form.value, "form");
    open.value = true;
    title.value = "修改项目成员";
  });
}

/** Detail button operation */
function handleDetail(row) {
  reset();
  const _id = row.id || ids.value;
  getAttProjectUserRel(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = "项目与用户关联关系详情";
  });
}

/** submit button */
function submitForm() {
  proxy.$refs["AttProjectUserRelRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        proxy.$modal
          .confirm("修改角色后，该成员可能无法继续维护部分任务，请确认。")
          .then(() => {
            // 加箭头函数，只有点确认才执行
            editUserListAndRoleList(form.value)
              .then((response) => {
                proxy.$modal.msgSuccess("修改成功");
                open.value = false;
                getList();
              })
              .catch((error) => {});
          })
          .catch((error) => {});
      } else {
        // Add additional verification when adding
        if (!form.value.userIdList || form.value.userIdList.length === 0) {
          proxy.$modal.msgWarning("未选择用户，请选择用户后重试");
          return;
        }
        form.value.projectId = userStore.projectId;
        addUserListAndRoleList(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            getList();
          })
          .catch((error) => {});
      }
    }
  });
}

/** Delete button action */
async function handleDelete(row = {}) {
  const _ids = row.id || ids.value;
  const selectedIds = Array.isArray(_ids) ? [..._ids] : [_ids];
  if (selectedIds.length === 0) {
    proxy.$modal.msgWarning("请选择要移除的成员");
    return;
  }
  const _userId =
    row.userId || userIds.value;
  // 根据条件区分弹窗文案
  let confirmText = "";
  if (_ids.length > 0 && Array.isArray(_ids)) {
    confirmText =
      "本次将移除" +
      _ids.length +
      "名成员，请确认。";
  } else if (userStore.id == row.creatorId) {
    confirmText = "确认移除该成员的项目权限吗？操作后可能无法继续管理项目。";
  } else {
    confirmText = '是否确认移除编号为"' + _userId + '"的数据项？';
  }
  try {
    const response = await checkAttProjectUserRelDelete(selectedIds);
    if (response.data === true) {
      confirmText = selectedIds.length === 1
        ? "这是项目中最后一个成员，确认删除？"
        : "本次操作将移除项目全部剩余成员，确认删除？";
    }
  } catch {
    proxy.$modal.msgWarning("成员删除校验失败，请刷新后重试");
    return;
  }
  proxy.$modal
    .confirm(confirmText)
    .then(function () {
      return delAttProjectUserRel(selectedIds);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess("移除成功");
    })
    .catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download(
    "att/AttProjectUserRel/export",
    {
      ...tableStore.params,
    },
    `AttProjectUserRel_${new Date().getTime()}.xlsx`
  );
}

/** ---------------- Import related operations ------------------**/
/** Import button actions */
function handleImport() {
  upload.title = "项目与用户关联关系导入";
  upload.open = true;
}

/** Download template operation */
function importTemplate() {
  proxy.download(
    "system/user/importTemplate",
    {},
    `AttProjectUserRel_template_${new Date().getTime()}.xlsx`
  );
}

/** Submit upload file */
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
}

/**File upload is being processed */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
};

/** File upload successfully processed */
const handleFileSuccess = (response, file, fileList) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert(
    "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
      response.msg +
      "</div>",
    "导入结果",
    { dangerouslyUseHTMLString: true }
  );
  getList();
};
/** ---------------------------------**/

function routeTo(link, row) {
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row.id,
        },
      });
    }
  }
}
</script>
<style lang="scss" scoped>
</style>
<style scoped lang="scss">
.app-container {
  .pagecont-bottom {
    min-height: calc(100vh - 240px);
  }
}

.member-role-hint-alert {
  width: calc(100% + 80px);
  margin: 0 -40px 18px;
  border: 1px solid rgba(42, 123, 253, 0.16);
  background-color: #eef5ff;
  box-shadow: 0 0 12px rgba(42, 123, 253, 0.16);
  color: #2a7bfd;

  :deep(.el-alert__icon) {
    color: #2a7bfd;
  }

  :deep(.el-alert__content) {
    width: 100%;
  }
}

.member-role-hint-text {
  color: #1f2937;
}

.member-role-hint-link {
  color: #2a7bfd;
}
</style>
<style lang="scss">
.warn-dialog-23012 {
  .el-dialog__body {
    overflow: auto;
    height: 500px !important;
    padding: var(--qt-space-5) 40px !important;
  }
}

.user-select-tatble {
  .el-dialog__body {
    height: 600px !important;
  }
}

.checkbox-vertical {
  display: flex;
  flex-direction: column;
  /* Vertical */
  margin-top: var(--qt-space-2);
}

.checkbox-vertical .el-checkbox {
  display: block;
  margin-bottom: 0px;
  height: 15px !important;
}
</style>
