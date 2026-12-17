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
  <qt-wrap :columns="tableStore.columns" :tableRef="tableRef" :config="{ searchShadow: searchShadow }">
    <template #search>
      <qt-search-bar
        v-bind="searchStore"
        :params="tableStore.params"
        @query="handleQuery"
        @reset="resetQuery"
      />
    </template>
    
    <template #actions-data>
      <el-button type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
      <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete">批量删除</el-button>
    </template>

    <qt-table v-bind="tableStore" ref="tableRef">
      <template #status="{ row }">
        <el-switch
          v-model="row.status"
          active-value="0"
          inactive-value="1"
          @change="handleStatusChange(row)"
        ></el-switch>
      </template>
      <template #action="{ row }">
        <el-button
          link
          type="primary"
          icon="Edit"
          @click="handleUpdate(row)"
          v-if="row.roleId !== 1 || row.builtInOrNot"
          >修改</el-button
        >
        <el-button
          link
          type="danger"
          icon="Delete"
          @click="handleDelete(row)"
          v-if="(row.roleId !== 1 && row.roleId !== 3) || row.builtInOrNot"
          >删除</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>

  <!-- Add or modify role configuration dialog box -->
  <el-dialog
    :title="title"
    v-model="open"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
  >
    <el-form ref="roleRef" :model="form" :rules="rules" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="角色名称" prop="roleName">
            <el-input v-model="form.roleName" placeholder="请输入角色名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item prop="roleKey">
            <template #label>
              <span>
                <el-tooltip
                  content="控制器中定义的权限字符，如：@PreAuthorize(`@ss.hasRole('admin')`)"
                  placement="top"
                >
                  <!-- <el-icon style="color: #909399;"><InfoFilled /></el-icon> -->
                  <!--                  <el-icon style="color: #909399">-->
                  <!--                    <InfoFilled />-->
                  <!--                  </el-icon>-->
                </el-tooltip>
                权限字符
              </span>
            </template>
            <el-input v-model="form.roleKey" placeholder="请输入权限字符" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="角色顺序" prop="roleSort">
            <el-input-number
              style="width: 100%"
              v-model="form.roleSort"
              controls-position="right"
              :min="0"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio
                v-for="dict in sys_normal_disable"
                :key="dict.value"
                :value="dict.value"
                >{{ dict.label }}</el-radio
              >
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="菜单权限">
        <el-checkbox
          v-model="menuExpand"
          @change="handleCheckedTreeExpand($event, 'menu')"
          >展开/折叠</el-checkbox
        >
        <el-checkbox
          v-model="menuNodeAll"
          @change="handleCheckedTreeNodeAll($event, 'menu')"
          >全选/全不选</el-checkbox
        >
        <el-checkbox
          v-model="form.menuCheckStrictly"
          @change="handleCheckedTreeConnect($event, 'menu')"
          >父子联动</el-checkbox
        >
        <el-tree
          class="tree-border"
          :data="menuOptions"
          show-checkbox
          ref="menuRef"
          node-key="id"
          :default-expanded-keys="expandedKeys"
          :check-strictly="!form.menuCheckStrictly"
          empty-text="加载中，请稍候"
          :props="{ label: 'label', children: 'children' }"
        ></el-tree>
      </el-form-item>
      <el-form-item label="权限描述">
        <el-input
          v-model="form.remark"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入权限描述"
        ></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button
          type="primary"
          :loading="submitFormLoading"
          @click="submitForm"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>

  <!-- Assign role data permissions dialog box -->
  <el-dialog
    :title="title"
    v-model="openDataScope"
    width="500px"
    append-to-body
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="角色名称">
        <el-input v-model="form.roleName" :disabled="true" />
      </el-form-item>
      <el-form-item label="权限字符">
        <el-input v-model="form.roleKey" :disabled="true" />
      </el-form-item>
      <el-form-item label="权限范围">
        <el-select v-model="form.dataScope" @change="dataScopeSelectChange">
          <el-option
            v-for="item in dataScopeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="数据权限" v-show="form.dataScope == 2">
        <el-checkbox
          v-model="deptExpand"
          @change="handleCheckedTreeExpand($event, 'dept')"
          >展开/折叠</el-checkbox
        >
        <el-checkbox
          v-model="deptNodeAll"
          @change="handleCheckedTreeNodeAll($event, 'dept')"
          >全选/全不选</el-checkbox
        >
        <el-checkbox
          v-model="form.deptCheckStrictly"
          @change="handleCheckedTreeConnect($event, 'dept')"
          >父子联动</el-checkbox
        >
        <el-tree
          class="tree-border"
          :data="deptOptions"
          show-checkbox
          default-expand-all
          ref="deptRef"
          node-key="id"
          :expanded-keys="expandedKeys"
          :check-strictly="!form.deptCheckStrictly"
          empty-text="加载中，请稍候"
          :props="{ label: 'label', children: 'children' }"
        ></el-tree>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button
          type="primary"
          :loading="submitDataScopeLoading"
          @click="submitDataScope"
          >确 定</el-button
        >
        <el-button @click="cancelDataScope">取 消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="Role">
import {
  addRole,
  changeRoleStatus,
  dataScope,
  delRole,
  getRole,
  listRole,
  updateRole,
  deptTreeSelect,
} from "@/api/att/projectUserRel/attProjectUserRel.js";
import {
  roleMenuTreeselectDpp,
  treeselectDpp as menuTreeselect,
} from "@/api/system/system/menu.js";
import useUserStore from "@/store/system/user";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";

const props = defineProps({
  searchShadow: {
    type: Boolean,
    default: true
  }
});

const router = useRouter();
const { proxy } = getCurrentInstance();
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");
const userStore = useUserStore();
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "roleId",
        searchShadow: true ,
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    { type: "selection", width: 55, align: "center" },
    { label: "编号", width: 60, prop: "roleId", align: "center", sortable: true },
    { label: "角色名称", prop: "roleName", align: "left", showOverflowTooltip: { effect: "light" } },
    { label: "权限描述", prop: "remark", align: "left", showOverflowTooltip: { effect: "light" }, width: 250 },
    { label: "权限字符", prop: "roleKey", align: "center", showOverflowTooltip: { effect: "light" } },
    { label: "显示顺序", prop: "roleSort", align: "center", sortable: true },
    { label: "状态", prop: "status", align: "center", slot: "status" },
    { label: "创建人", align: "center", prop: "createBy" },
    { label: "创建时间", align: "center", prop: "createTime", width: 160, sortable: true, sortableKey: "createTime", date: true },
    { label: "操作", align: "center", class: "small-padding fixed-width", fixed: "right", width: 240, slot: "action" },
  ],
  func: listWrapper,
  params: {
    projectId: null,
    roleName: undefined,
    roleKey: undefined,
    status: undefined,
  },
});

function listWrapper(params) {
  const p = { ...params };
  if (p.createTime && p.createTime.length === 2) {
    p.beginTime = p.createTime[0];
    p.endTime = p.createTime[1];
  }
  delete p.createTime;
  
  return listRole(p).then((res) => {
    return {
      data: res
    };
  });
}

const searchStore = reactive({
  items: [
    {
      label: "角色名称",
      prop: "roleName",
      component: {
        is: "input",
        placeholder: "请输入角色名称",
      },
    },
    {
      label: "权限字符",
      prop: "roleKey",
      component: {
        is: "input",
        placeholder: "请输入权限字符",
      },
    },
    {
      label: "状态",
      prop: "status",
      component: {
        is: "select",
        placeholder: "角色状态",
        options: sys_normal_disable,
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

const open = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const menuOptions = ref([]);
const menuExpand = ref(false);
const menuNodeAll = ref(false);
const deptExpand = ref(true);
const deptNodeAll = ref(false);
const deptOptions = ref([]);
const openDataScope = ref(false);
const menuRef = ref(null);
const deptRef = ref(null);
const expandedKeys = ref([]);
const submitFormLoading = ref(false);
const submitDataScopeLoading = ref(false);
/** Data range options*/
const dataScopeOptions = ref([
  { value: "1", label: "全部数据权限" },
  { value: "2", label: "自定数据权限" },
  { value: "3", label: "本部门数据权限" },
  { value: "4", label: "本部门及以下数据权限" },
  { value: "5", label: "仅本人数据权限" },
]);

const data = reactive({
  form: {},
  rules: {
    roleName: [
      { required: true, message: "角色名称不能为空", trigger: "blur" },
    ],
    roleKey: [
      { required: true, message: "权限字符不能为空", trigger: "blur" },
      {
        validator: (rule, value, callback) => {
          const val = String(value).trim();
          // 检测首尾空格
          if (value !== val) {
            return callback(
              new Error("权限字符首部或尾部不能包含空格，请清理。")
            );
          }
          callback();
        },
        trigger: "blur",
      },
    ],
    roleSort: [
      { required: true, message: "角色顺序不能为空", trigger: "blur" },
    ],
  },
});

const { form, rules } = toRefs(data);
// Monitor projectId changes in userStore
watch(
  () => userStore.projectId,
  (newValue, oldValue) => {
    if (newValue !== oldValue) {
      tableStore.params.projectId = newValue;
      handleQuery();
    }
  },
  { immediate: true }
);

/** Query role list */
function getList() {
  tableRef.value && tableRef.value.getList();
}

// 暴露 getList 给 qt-wrap 的刷新按钮使用
defineExpose({
  getList
});

/** Search button action */
function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

/** reset button action */
function resetQuery() {
  tableStore.params.createTime = [];
  handleQuery();
}

/** Delete button action */
// 确认文案与结果提示统一走 @/utils/batchDelete
function handleDelete(row) {
  const isSingle = !!row?.roleId;
  return batchDelete({
    rows: isSingle ? [{ id: row.roleId }] : ids.value.map((id) => ({ id })),
    remove: (list) => delRole(list.join(",")),
    onSuccess: () => getList(),
    // 单条删除时改用系统统一提示文案
    texts: isSingle ? singleDeleteTexts("角色", row.roleId) : undefined,
  });
}

/** Export button action */
function handleExport() {
  proxy.download(
    "system/role/export",
    {
      ...tableStore.params,
    },
    `role_${new Date().getTime()}.xlsx`
  );
}

/** Multiple selection box selected data */
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.roleId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Character status modification */
function handleStatusChange(row) {
  let text = row.status === "0" ? "启用" : "停用";
  proxy.$modal
    .confirm('确认要"' + text + '""' + row.roleName + '"角色吗?')
    .then(function () {
      return changeRoleStatus(row.roleId, row.status);
    })
    .then(() => {
      proxy.$modal.msgSuccess(text + "成功");
    })
    .catch(function () {
      row.status = row.status === "0" ? "1" : "0";
    });
}

/** More actions */
function handleCommand(command, row) {
  switch (command) {
    case "handleDataScope":
      handleDataScope(row);
      break;
    case "handleAuthUser":
      handleAuthUser(row);
      break;
    default:
      break;
  }
}

/** Assign users */
function handleAuthUser(row) {
  router.push({ name: "AuthUser", params: { roleId: row.roleId } });
}

/** Query menu tree structure */
function getMenuTreeselect() {
  menuTreeselect().then((response) => {
    menuOptions.value = response.data;
    expandedKeys.value = response.data.map((item) => item.id);
  });
}

/** All department node data */
function getDeptAllCheckedKeys() {
  // The currently selected department node
  let checkedKeys = deptRef.value.getCheckedKeys();
  // Half-selected department node
  let halfCheckedKeys = deptRef.value.getHalfCheckedKeys();
  checkedKeys.unshift.apply(checkedKeys, halfCheckedKeys);
  return checkedKeys;
}

/** Reset newly added forms and other data  */
function reset() {
  if (menuRef.value != undefined) {
    menuRef.value.setCheckedKeys([]);
  }
  menuExpand.value = false;
  menuNodeAll.value = false;
  deptExpand.value = true;
  deptNodeAll.value = false;
  form.value = {
    roleId: undefined,
    projectId: undefined,
    roleName: undefined,
    roleKey: undefined,
    roleSort: 0,
    status: "0",
    menuIds: [],
    deptIds: [],
    menuCheckStrictly: true,
    deptCheckStrictly: true,
    remark: undefined,
  };
  proxy.resetForm("roleRef");
}

/** Add new role */
function handleAdd() {
  reset();
  getMenuTreeselect();
  open.value = true;
  title.value = "新增角色";
}

/** Modify role */
function handleUpdate(row) {
  reset();
  const roleId = row.roleId || ids.value;
  const roleMenu = getRoleMenuTreeselect(roleId);
  getRole(roleId).then((response) => {
    form.value = response.data;
    form.value.roleSort = Number(form.value.roleSort);
    open.value = true;
    nextTick(() => {
      roleMenu.then((res) => {
        let checkedKeys = res.checkedKeys;
        checkedKeys.forEach((v) => {
          nextTick(() => {
            menuRef.value.setChecked(v, true, false);
          });
        });
      });
    });
    title.value = "修改角色";
  });
}

/** Query the menu tree structure based on role ID */
function getRoleMenuTreeselect(roleId) {
  return roleMenuTreeselectDpp(roleId).then((response) => {
    menuOptions.value = response.menus;
    expandedKeys.value = response.menus.map((item) => item.id);
    console.log(expandedKeys.value, "expandedKeys");
    return response;
  });
}

/** Query department tree structure based on role ID */
function getDeptTree(roleId) {
  return deptTreeSelect(roleId).then((response) => {
    deptOptions.value = response.depts;
    return response;
  });
}

/** Tree permissions (expand/collapse)*/
function handleCheckedTreeExpand(value, type) {
  if (type == "menu") {
    let treeList = menuOptions.value;
    for (let i = 0; i < treeList.length; i++) {
      menuRef.value.store.nodesMap[treeList[i].id].expanded = value;
    }
  } else if (type == "dept") {
    let treeList = deptOptions.value;
    for (let i = 0; i < treeList.length; i++) {
      deptRef.value.store.nodesMap[treeList[i].id].expanded = value;
    }
  }
}

/** Tree permissions (select all/unselect all) */
function handleCheckedTreeNodeAll(value, type) {
  if (type == "menu") {
    menuRef.value.setCheckedNodes(value ? menuOptions.value : []);
  } else if (type == "dept") {
    deptRef.value.setCheckedNodes(value ? deptOptions.value : []);
  }
}

/** Tree permissions (parent-child linkage) */
function handleCheckedTreeConnect(value, type) {
  if (type == "menu") {
    form.value.menuCheckStrictly = value ? true : false;
  } else if (type == "dept") {
    form.value.deptCheckStrictly = value ? true : false;
  }
}

/** All menu node data */
function getMenuAllCheckedKeys() {
  // The currently selected menu node
  let checkedKeys = menuRef.value.getCheckedKeys();
  // Half-selected menu node
  let halfCheckedKeys = menuRef.value.getHalfCheckedKeys();
  checkedKeys.unshift.apply(checkedKeys, halfCheckedKeys);
  return checkedKeys;
}

/** submit button */
function submitForm() {
  proxy.$refs["roleRef"].validate((valid) => {
    if (valid) {
      submitFormLoading.value = true; // Set loading to true
      if (form.value.roleId != undefined) {
        form.value.projectId = userStore.projectId;
        form.value.menuIds = getMenuAllCheckedKeys();
        updateRole(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            getList();
          })
          .finally(() => {
            submitFormLoading.value = false; // Set loading to false
          });
      } else {
        form.value.menuIds = getMenuAllCheckedKeys();
        form.value.projectId = userStore.projectId;
        addRole(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            getList();
          })
          .finally(() => {
            submitFormLoading.value = false; // Set loading to false
          });
      }
    }
  });
}

/** Cancel button */
function cancel() {
  open.value = false;
  reset();
}

/** Select role permission scope to trigger */
function dataScopeSelectChange(value) {
  if (value !== "2") {
    deptRef.value.setCheckedKeys([]);
  }
}

/** Assign data permission actions */
function handleDataScope(row) {
  reset();
  const deptTreeSelect = getDeptTree(row.roleId);
  getRole(row.roleId).then((response) => {
    form.value = response.data;
    openDataScope.value = true;
    nextTick(() => {
      deptTreeSelect.then((res) => {
        nextTick(() => {
          if (deptRef.value) {
            deptRef.value.setCheckedKeys(res.checkedKeys);
          }
        });
      });
    });
    title.value = "分配数据权限";
  });
}

/** Submit button (data permissions) */
function submitDataScope() {
  if (form.value.roleId != undefined) {
    submitDataScopeLoading.value = true; // Set loading to true
    form.value.deptIds = getDeptAllCheckedKeys();
    dataScope(form.value)
      .then((response) => {
        proxy.$modal.msgSuccess("修改成功");
        openDataScope.value = false;
        getList();
      })
      .finally(() => {
        submitDataScopeLoading.value = false; // Set loading to false
      });
  }
}

/** Cancel button (data permissions)*/
function cancelDataScope() {
  openDataScope.value = false;
  reset();
}
</script>

<style scoped lang="scss">
.app-container {
  .pagecont-bottom {
    min-height: calc(100vh - 240px);
  }
}
</style>
