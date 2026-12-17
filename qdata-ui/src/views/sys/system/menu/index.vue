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
              <el-form-item :label="td('sys.system.menu.menuName')" prop="menuName" :label-position="labelPosition">
                 <el-input
                   v-model="queryParams.menuName"
                   :placeholder="td('sys.system.menu.menuNamePlaceholder')"
                   clearable
                   class="el-form-input-width"
                   @keyup.enter="handleQuery"
                 />
              </el-form-item>
              <el-form-item :label="td('common.texts.status')" prop="status">
                 <el-select
                   v-model="queryParams.status"
                   :placeholder="td('sys.system.menu.menuStatus')"
                   clearable
                   class="el-form-input-width"
                 >
                    <el-option
                      v-for="dict in sys_normal_disable"
                      :key="dict.value"
                      :label="dict.label"
                      :value="dict.value"
                    />
                 </el-select>
              </el-form-item>
            </template>
          </qt-search-bar>
        </template>
        <template #actions-data>
          <el-button
            type="primary"
            plain
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['system:menu:add']"
          >{{ td('common.button.add') }}</el-button>
          <el-button
            type="info"
            plain
            icon="Sort"
            @click="toggleExpandAll"
          >{{ td('common.button.un_fold') }}</el-button>
        </template>
        <qt-table
          :columns="tableColumns"
          ref="listTableRef"
          v-if="refreshTable"
          height="60vh"
          :data="menuList"
          row-key="menuId"
          :default-expand-all="isExpandAll"
          :tree-props="{ children: 'children', hasChildren: 'hasChildren'}"
          :refresh="getList"
          :loading="loading"
        >
          <template #icon="scope">
             <qt-svg-icon :icon-class="scope.row.icon" />
          </template>
          <template #actions="scope">
             <el-button
               link
               type="primary"
               icon="Edit"
               @click="handleUpdate(scope.row)"
               v-hasPermi="['system:menu:edit']"
             >{{ td('common.button.update') }}</el-button>
             <el-button
               link
               type="primary"
               icon="Plus"
               @click="handleAdd(scope.row)"
               v-hasPermi="['system:menu:add']"
             >{{ td('common.button.add') }}</el-button>
             <el-button
               link
               type="danger"
               icon="Delete"
               @click="handleDelete(scope.row)"
               v-hasPermi="['system:menu:remove']"
             >{{ td('common.button.delete') }}</el-button>
          </template>

          <template #dictStatus="{ row }">
            <qt-dict-tag :options="sys_normal_disable" :value="row.status" />
          </template>
        </qt-table>
      </qt-wrap>

      <!-- Add or modify menu dialog box -->
      <el-dialog
        :title="title"
        v-model="open"
        width="800px"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
      >
         <el-form
           ref="menuRef"
           :model="form"
           :rules="rules"
           label-width="100px"
           :label-position="labelPosition"
         >
            <el-row :gutter="20">
               <el-col :span="24">
                  <el-form-item :label="td('sys.system.menu.parentMenu')" :label-position="labelPosition">
                     <el-tree-select
                       v-model="form.parentId"
                       :data="menuOptions"
                       :props="{ value: 'menuId', label: 'menuName', children: 'children' }"
                       value-key="menuId"
                       :placeholder="td('sys.system.menu.selectParentMenu')"
                       check-strictly
                     />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.menu.menuType')" prop="menuType" :label-position="labelPosition">
                     <el-radio-group v-model="form.menuType">
                        <el-radio value="M">{{ td('sys.system.menu.directory') }}</el-radio>
                        <el-radio value="C">{{ td('sys.system.menu.menu') }}</el-radio>
                        <el-radio value="F">{{ td('sys.system.menu.button') }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.menuType != 'F'">
                  <el-form-item :label="td('sys.system.menu.menuIcon')" prop="icon" :label-position="labelPosition">
                     <el-popover
                        placement="bottom-start"
                        :width="540"
                        trigger="click"
                     >
                        <template #reference>
                           <el-input
                             v-model="form.icon"
                             :placeholder="td('sys.system.menu.selectIcon')"
                             @blur="showSelectIcon"
                             readonly
                           >
                              <template #prefix>
                                 <qt-svg-icon
                                   v-if="form.icon"
                                   :icon-class="form.icon"
                                   class="el-input__icon"
                                   style="height: var(--qt-control-height);width: 16px;"
                                 />
                                 <el-icon v-else style="height: 32px;width: 16px;"><search /></el-icon>
                              </template>
                           </el-input>
                        </template>
                        <qt-icon-select ref="iconSelectRef" @selected="selected" :active-icon="form.icon" />
                     </el-popover>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.menu.showSort')" prop="orderNum" :label-position="labelPosition">
                     <el-input-number
                       style="width:100%"
                       v-model="form.orderNum"
                       controls-position="right"
                       :min="0"
                     />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item :label="td('sys.system.menu.menuName')" prop="menuName">
                     <el-input v-model="form.menuName" :placeholder="td('sys.system.menu.menuNamePlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.menuType == 'C'">
                  <el-form-item prop="routeName" :label-position="labelPosition">
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.routeNameTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.routeName') }}
                        </span>
                     </template>
                     <el-input v-model="form.routeName" :placeholder="td('sys.system.menu.routeNamePlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.menuType != 'F'">
                  <el-form-item prop="path" :label-position="labelPosition">
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.routePathTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.routePath') }}
                        </span>
                     </template>
                     <el-input v-model="form.path" :placeholder="td('sys.system.menu.routePathPlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.menuType != 'F'">
                  <el-form-item :label-position="labelPosition">
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.isExternalLinkTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.isExternalLink') }}
                        </span>
                     </template>
                     <el-radio-group v-model="form.isFrame">
                        <el-radio value="0">{{ td('sys.system.menu.yes') }}</el-radio>
                        <el-radio value="1">{{ td('sys.system.menu.no') }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>

               <el-col :span="12" v-if="form.menuType == 'C'">
                  <el-form-item prop="component" :label-position="labelPosition">
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.componentPathTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.componentPath') }}
                        </span>
                     </template>
                     <el-input v-model="form.component" :placeholder="td('sys.system.menu.componentPathPlaceholder')" />
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.menuType != 'M'">
                  <el-form-item :label-position="labelPosition">
                     <el-input v-model="form.perms" :placeholder="td('sys.system.menu.permissionPlaceholder')" maxlength="100" />
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.permissionTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.permissionChar') }}
                        </span>
                     </template>
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.menuType == 'C'">
                  <el-form-item :label-position="labelPosition">
                     <el-input v-model="form.query" :placeholder="td('sys.system.menu.routeParamPlaceholder')" maxlength="255" />
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.routeParamTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.routeParam') }}
                        </span>
                     </template>
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.menuType == 'C'">
                  <el-form-item :label-position="labelPosition">
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.isCacheTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.isCache') }}
                        </span>
                     </template>
                     <el-radio-group v-model="form.isCache">
                        <el-radio value="0">{{ td('sys.system.menu.cache') }}</el-radio>
                        <el-radio value="1">{{ td('sys.system.menu.noCache') }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
               <el-col :span="12" v-if="form.menuType != 'F'">
                  <el-form-item :label-position="labelPosition">
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.showStatusTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.showStatus') }}
                        </span>
                     </template>
                     <el-radio-group v-model="form.visible">
                        <el-radio
                           v-for="dict in sys_show_hide"
                           :key="dict.value"
                           :value="dict.value"
                        >{{ dict.label }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item>
                     <template #label>
                        <span>
                           <el-tooltip :content="td('sys.system.menu.menuStatusTooltip')" placement="top">
                              <el-icon style="color: var(--qt-text-secondary);"><InfoFilled /></el-icon>
                           </el-tooltip>
                           {{ td('sys.system.menu.menuStatus') }}
                        </span>
                     </template>
                     <el-radio-group v-model="form.status">
                        <el-radio
                           v-for="dict in sys_normal_disable"
                           :key="dict.value"
                           :value="dict.value"
                        >{{ dict.label }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
            </el-row>
         </el-form>
         <template #footer>
            <div class="dialog-footer">
               <el-button @click="cancel">{{ td('common.button.cancel') }}</el-button>
               <el-button type="primary" :loading="submitLoading" @click="submitForm">{{ td('common.button.confirm') }}</el-button>
            </div>
         </template>
      </el-dialog>
   </div>
</template>

<script setup name="Menu">
import useDefaultLang from "@/composables/useDefaultLang";
import { addMenu, delMenu, getMenu, listMenu, updateMenu } from "@/api/system/system/menu.js";
import QtSvgIcon from "@/components/QtSvgIcon/index.vue";
import QtIconSelect from "@/components/QtIconSelect/index.vue";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { sys_show_hide, sys_normal_disable } = proxy.useDict("sys_show_hide", "sys_normal_disable");

const menuList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const title = ref("");
const menuOptions = ref([]);
const isExpandAll = ref(false);
const refreshTable = ref(true);
const iconSelectRef = ref(null);

const data = reactive({
  form: {},
  queryParams: {
    menuName: undefined,
    visible: undefined
  },
  rules: {
    menuName: [{ required: true, message: td('sys.system.menu.menuNameRequired'), trigger: "blur" }],
    orderNum: [{ required: true, message: td('sys.system.menu.menuSortRequired'), trigger: "blur" }],
    path: [{ required: true, message: td('sys.system.menu.routePathRequired'), trigger: "blur" }]
  },
});

const { queryParams, form, rules } = toRefs(data);

/** Query menu list */
function getList() {
  loading.value = true;
  listMenu(queryParams.value).then(response => {
    menuList.value = proxy.handleTree(response.data, "menuId");
    loading.value = false;
  });
}

/** Query menu drop-down tree structure */
function getTreeselect() {
  menuOptions.value = [];
  listMenu().then(response => {
    const menu = { menuId: 0, menuName: td('sys.system.menu.rootCategory'), children: [] };
    menu.children = proxy.handleTree(response.data, "menuId");
    menuOptions.value.push(menu);
  });
}

/** Cancel button */
function cancel() {
  open.value = false;
  reset();
}

/** form reset */
function reset() {
  form.value = {
    menuId: undefined,
    parentId: 0,
    menuName: undefined,
    icon: undefined,
    menuType: "M",
    orderNum: 0,
    isFrame: "1",
    isCache: "0",
    visible: "0",
    status: "0"
  };
  proxy.resetForm("menuRef");
}

/** Show dropdown icon */
function showSelectIcon() {
  iconSelectRef.value.reset();
}

/** Select icon */
function selected(name) {
  form.value.icon = name;
}

/** Search button action */
function handleQuery() {
  getList();
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

/** Add button operation */
function handleAdd(row) {
  reset();
  getTreeselect();
  if (row != null && row.menuId) {
    form.value.parentId = row.menuId;
  } else {
    form.value.parentId = 0;
  }
  open.value = true;
  title.value = td('sys.system.menu.addTitle');
}

/** Expand/collapse operations */
function toggleExpandAll() {
  refreshTable.value = false;
  isExpandAll.value = !isExpandAll.value;
  nextTick(() => {
    refreshTable.value = true;
  });
}

/** Modify button actions */
async function handleUpdate(row) {
  reset();
  await getTreeselect();
  getMenu(row.menuId).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = td('sys.system.menu.editTitle');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["menuRef"].validate(valid => {
    if (valid) {
      if (form.value.menuId != undefined) {
        updateMenu(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
          submitLoading.value = false;
        });
      } else {
        addMenu(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.addSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
          submitLoading.value = false;
        });
      }
    } else {
      submitLoading.value = false;
    }
  });
}

/** Delete button action */
function handleDelete(row) {
  proxy.$modal.confirm(td('sys.system.menu.confirmDelete', '', { name: row.menuName })).then(function() {
    return delMenu(row.menuId);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
  }).catch(() => {});
}

getList();

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    prop: "menuName",
    label: unref(td)('sys.system.menu.menuName'),
    showOverflowTooltip: true,
    width: 160,
    minWidth: 160,
  },
  {
    label: unref(td)('sys.system.menu.icon'),
    align: "center",
    width: 100,
    columnKey: "icon",
    slot: "icon",
    minWidth: 100,
  },
  {
    prop: "orderNum",
    label: unref(td)('sys.system.menu.sort'),
    align: "center",
    width: 60,
    minWidth: 60,
  },
  {
    prop: "perms",
    label: unref(td)('sys.system.menu.permission'),
    align: "center",
    showOverflowTooltip: true,
    formatter: formatTableCell,
  },
  {
    prop: "component",
    label: unref(td)('sys.system.menu.componentPath'),
    align: "center",
    showOverflowTooltip: true,
    formatter: formatTableCell,
  },
  {
    columnKey: "status",
    label: unref(td)('common.texts.status'),
    width: 80,
    align: "center",
    slot: "dictStatus",
    minWidth: 80,
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    width: 160,
    prop: "createTime",
    date: "{y}-{m}-{d} {h}:{i}:{s}",
    minWidth: 160,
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
