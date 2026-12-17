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
    <qt-guide-tip tip-id="att/attProject.list" />

    <qt-wrap
      :table-ref="listTableRef"
      :columns="columns"
      v-model:show-search="showSearch"
    >
      <template #search>
        <qt-search-bar
          :params="queryParams"
          ref="queryRef"
          :config="{ form: { class: 'btn-style' } }"
        >
          <template #fields>
            <el-form-item :label="td('att.common.projectName')" prop="name" :label-position="labelPosition">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.name"
                :placeholder="td('att.common.projectNamePlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('att.common.manager')" prop="managerId" :label-position="labelPosition">
              <el-select
                v-model="queryParams.managerId"
                class="el-form-input-width"
                @change="handleChange"
                filterable
                :placeholder="td('att.common.pleaseSelectManager')"
              >
                <el-option
                  v-for="item in managerOptions"
                  :key="item.userId"
                  :label="item.nickName"
                  :value="item.userId"
                >
                </el-option>
              </el-select>
            </el-form-item>
          </template>
          <template #actions>
            <el-form-item>
              <el-button
                plain
                type="primary"
                @click="handleQuery"
                @mousedown="(e) => e.preventDefault()"
                v-hasPermi="['att:project:query']"
              >
                <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
              </el-button>
              <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('common.button.reset') }}
              </el-button>
            </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <template #actions-data>
        <el-button
          type="primary"
          plain
          @click="handleAdd"
          v-hasPermi="['att:project:add']"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>{{ td('common.button.add') }}
        </el-button>
        <!-- <el-col :span="1.5">
                      <el-button
                          type="primary"
                          plain
                          :disabled="single"
                          @click="handleUpdate"
                          v-hasPermi="['att:project:edit']"
                          @mousedown="(e) => e.preventDefault()"
                      >
                          <i class="iconfont-mini icon-xiugai--copy mr5"></i>{{ td('common.button.update') }}
                      </el-button>
                  </el-col>
                  <el-col :span="1.5">
                      <el-button type="danger" plain :disabled="multiple" @click="handleDelete"
                          v-hasPermi="['att:project:remove']" @mousedown="(e) => e.preventDefault()">
                          <i class="iconfont-mini icon-shanchu-huise mr5"></i>{{ td('common.button.delete') }}
                      </el-button>
                  </el-col> -->
      </template>
      <qt-table
        ref="listTableRef"
        :columns="columns"
        stripe
        :data="attProjectList"
        :default-sort="defaultSort"
        @sort-change="handleSortChange"
        :refresh="getList"
        :loading="loading"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #status="{ row }">
          <el-switch
            v-model="row.validFlag"
            style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949;"
            @change="handleStatusChange(row)"
          />
        </template>
        <template #actions="{ row }">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(row)"
            v-hasPermi="['att:project:edit']"
          >{{ td('common.button.update') }}</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(row)"
            v-hasPermi="['att:project:remove']"
          >{{ td('common.button.delete') }}</el-button>
          <el-button
            link
            type="primary"
            icon="view"
            v-hasPermi="['att:project:query']"
            @click="handleDetail(row)"
          >{{ td('common.button.details') }}</el-button>
        </template>
        <template #empty>
          <div class="empty-bg">
            <span class="empty-bg-image" aria-hidden="true"></span>
            <p>{{td('common.noData')}}</p>
          </div>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- Add or modify project dialog box -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header="{ close, titleId, titleClass }">
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="attProjectRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        @submit.prevent
        :label-position="labelPosition"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('att.common.projectName')" prop="name">
              <el-input v-model="form.name" :placeholder="td('common.form.namePlaceholder')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('att.common.manager')" prop="managerId">
              <!--                <el-input v-model="form.managerId" placeholder="Please select the person in charge" />-->
              <el-select
                v-model="form.managerId"
                @change="handleChange"
                filterable
                :placeholder="td('att.common.pleaseSelectManager')"
              >
                <el-option
                  v-for="item in managerOptions"
                  :key="item.userId"
                  :label="item.nickName"
                  :value="item.userId"
                >
                </el-option>
              </el-select>
              <!--                <el-cascader :options="managerOptions" :show-all-levels="false"></el-cascader>-->
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('att.common.contactWay')" prop="managerPhone" :label-position="labelPosition">
              <el-input
                v-model="form.managerPhone"
                :placeholder="td('att.common.contactWayPlaceholder')"
                disabled
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item :label="td('common.texts.description')" prop="description" :label-position="labelPosition">
              <el-input
                v-model="form.description"
                type="textarea"
                :placeholder="td('common.form.descriptionPlaceholder')"
                :min-height="192"
                show-word-limit
                maxlength="500"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('common.texts.status')" prop="validFlag" :label-position="labelPosition">
              <el-radio-group v-model="form.validFlag">
                <el-radio :value="true">{{ td('att.common.enable') }}</el-radio>
                <el-radio :value="false">{{ td('att.common.disable') }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
              <el-input
                type="textarea"
                v-model="form.remark"
                :placeholder="td('common.form.remarkPlaceholder')"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="default" @click="cancel">{{ td('common.button.cancel') }}</el-button>
          <el-button
            type="primary"
            size="default"
            :loading="submitLoading"
            @click="submitForm"
          >{{ td('common.button.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Project">
import {
  listAttProject,
  getAttProject,
  delAttProject,
  addAttProject,
  updateAttProject,
  editProjectStatus,
} from "@/api/att/project/project.js";
// import { deptUserTree } from "@/api/system/system/user.js";
import { getToken } from "@/utils/auth.js";
import { deptUserTree } from "@/api/system/system/user.js";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { dp_model_status } = proxy.useDict("dp_model_status");

const attProjectList = ref([]);

/** 普通列统一处理空值。 */
function formatProjectCell(row, column) {
  return row[column.property] || "-";
}

// QtWrap 和 QtTable 共用列配置，列显隐由 hide 字段控制。
const columns = ref([
  {
    label: td('common.texts.number'),
    prop: "id",
    width: 80,
    minWidth: 80,
    align: "center",
    formatter: formatProjectCell,
  },
  {
    label: td('att.common.projectName'),
    prop: "name",
    width: 200,
    minWidth: 200,
    align: "left",
    formatter: formatProjectCell,
  },
  {
    label: td('common.texts.description'),
    prop: "description",
    width: 300,
    minWidth: 300,
    align: "left",
    showOverflowTooltip: { effect: "light" },
    formatter: formatProjectCell,
  },
  {
    label: td('att.common.manager'),
    prop: "nickName",
    align: "center",
    formatter: formatProjectCell,
  },
  {
    label: td('att.common.contactWay'),
    prop: "managerPhone",
    width: 120,
    minWidth: 120,
    align: "center",
    formatter: formatProjectCell,
  },
  {
    label: td('common.texts.createdBy'),
    prop: "createBy",
    width: 120,
    minWidth: 120,
    align: "left",
    showOverflowTooltip: { effect: "light" },
    formatter: formatProjectCell,
  },
  {
    label: td('att.common.createTime'),
    prop: "createTime",
    width: 150,
    minWidth: 150,
    align: "center",
    date: true,
  },
  {
    label: td('common.texts.status'),
    prop: "validFlag",
    align: "center",
    slot: "status",
  },
  {
    label: td('common.texts.remark'),
    prop: "remark",
    width: 200,
    minWidth: 200,
    align: "left",
    showOverflowTooltip: { effect: "light" },
    formatter: formatProjectCell,
  },
  {
    label: td('common.texts.operation'),
    width: 240,
    minWidth: 240,
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    slot: "actions",
  },
]);

const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const defaultSort = ref({ prop: "createTime", order: "desc" });
const router = useRouter();
const managerOptions = ref([]);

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
  url: import.meta.env.VITE_APP_BASE_API + "/att/attProject/importData",
});

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: null,
  },
  rules: {
    managerId: [{ required: true, message: td('att.project.validations.managerRequired'), trigger: "blur" }],
    name: [{ required: true, message: td('att.project.validations.nameRequired'), trigger: "blur" }],
    // managerId: [{ required: true, message: "Responsible person cannot be empty", trigger: "blur" }],
    // validFlag: [{ required: true, message: 'Is it valid and cannot be empty', trigger: 'change' }]
  },
});

const { queryParams, form, rules } = toRefs(data);

/** Query project list */
function getList() {
  loading.value = true;
  listAttProject(queryParams.value).then((response) => {
    attProjectList.value = response.data.rows;
    console.log(response.data.rows, "response.data.rows");
    total.value = response.data.total;
    loading.value = false;
  });
  deptUserTree().then((response) => {
    managerOptions.value = response.data;
  });
}
function handleChange(value) {
  const selectedManager = managerOptions.value.find(
    (item) => item.userId === form.value.managerId
  );
  form.value.managerPhone = selectedManager.phonenumber; // Store the complete object into form
}
// function getUserTree(){
//    deptUserTree().then(response => {
//     managerOptions.value = response.data;
//   })
// }

// Cancel button
function cancel() {
  open.value = false;
  reset();
}
/** Change enabled status value */
function handleStatusChange(row) {
  const text = row.validFlag === true ? td('att.common.enable') : td('att.common.disable');
  const status = row.validFlag === true ? 1 : 0;
  proxy.$modal
    .confirm(td('att.common.confirmStatusChangeGeneric', '', { status: text, name: row.name, type: td('att.common.projectName') }))
    .then(function () {
      editProjectStatus(row.id, status).then((response) => {
        proxy.$modal.msgSuccess(td('att.common.statusSuccess', '', { status: text }));
        getList();
      });
    })
    .catch(function () {
      row.validFlag = !row.validFlag;
    });
}

// form reset
function reset() {
  form.value = {
    id: null,
    name: null,
    managerId: null,
    managerPhone: null,
    description: null,
    validFlag: true,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
  proxy.resetForm("attProjectRef");
}

/** Search button action */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

// Multiple selection box selected data
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Sorting trigger events */
function handleSortChange(column, prop, order) {
  queryParams.value.orderByColumn = column.prop;
  queryParams.value.isAsc = column.order;
  getList();
}

/** Add button operation */
function handleAdd() {
  reset();
  open.value = true;
  title.value = td('att.project.title.add');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value;
  console.log(_id, "22");
  getAttProject(_id).then((response) => {
    delete response.data.createTime;
    delete response.data.updateTime;
    form.value = response.data;
    open.value = true;
    title.value = td('att.project.title.edit');
  });
}

/** Detail button operation */
function handleDetail(row) {
  router.push({
    path: "/att/project/detail",
    query: { id: row.id },
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["attProjectRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateAttProject(form.value)
          .then((response) => {
            submitLoading.value = false;
            proxy.$modal.msgSuccess(td('common.message.editSuccess'));

            open.value = false;
            getList();
          })
          .catch((error) => {
            submitLoading.value = false;
          });
      } else {
        addAttProject(form.value)
          .then((response) => {
            submitLoading.value = false;
            if (response.code === 200) {
              proxy.$modal.msgSuccess(td('common.message.addSuccess'));
              open.value = false;
              getList();
            }
          })
          .catch((error) => {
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
  const _ids = row?.id || ids.value;
  if (!_ids || (Array.isArray(_ids) && _ids.length === 0)) {
    return proxy.$modal.msgWarning(td('common.message.selectRecord'));
  }
  proxy.$modal
    .confirm(td('att.project.message.confirmDelete', '', { ids: Array.isArray(_ids) ? _ids.join(',') : _ids }))
    .then(function () {
      return delAttProject(_ids);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
    })
    .catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download(
    "att/attProject/export",
    {
      ...queryParams.value,
    },
    `attProject_${new Date().getTime()}.xlsx`
  );
}

/** ---------------- Import related operations ------------------**/
/** Import button actions */
function handleImport() {
  upload.title = td('att.project.importTitle');
  upload.open = true;
}

/** Download template operation */
function importTemplate() {
  proxy.download(
    "system/user/importTemplate",
    {},
    `attProject_template_${new Date().getTime()}.xlsx`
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
    td('att.project.importResult'),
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

getList();
// getUserTree();
</script>
