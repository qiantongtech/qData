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
      :table-ref="sharedTableRef1"
      v-model:show-search="showSearch"
      :config="{ actions: { table: { columns: false } } }"
    >
      <template #search>
        <qt-search-bar
          :params="queryParams"
          ref="queryRef"
          :config="{ form: { class: 'btn-style' } }"
        >
          <template #fields>
            <el-form-item :label="td('sys.client.clientId')" prop="id">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.id"
                :placeholder="td('sys.client.clientIdPlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.client.clientName')" prop="name" :label-position="labelPosition">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.name"
                :placeholder="td('sys.client.clientNamePlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
          </template>
          <template #actions>
            <el-form-item>
              <el-button
                plain
                type="primary"
                @click="handleQuery"
                @mousedown="(e) => e.preventDefault()"
              >
                <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
              </el-button>
              <el-button @click="resetQuery" @mousedown="e => e.preventDefault()">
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
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['auth:client:add']"
        >{{ td('common.button.add') }}</el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="sharedTableRef1"
        stripe
        height="60vh"
        :loading="loading"
        :data="clientList"
        @selection-change="handleSelectionChange"
        :refresh="getList"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #icon="scope">
          <qt-image-preview :src="scope.row.icon" :width="50" :height="50" />
        </template>
        <template #actions="scope">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['auth:client:edit']"
          >{{ td('common.button.update') }}</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['auth:client:remove']"
          >{{ td('common.button.delete') }}</el-button>
        </template>

        <template #dictType="{ row }">
          <qt-dict-tag :options="auth_app_type" :value="row.type" />
        </template>
        <template #dictPublicFlag="{ row }">
          <qt-dict-tag :options="auth_public" :value="row.publicFlag" />
        </template>
        <template #dictValidFlag="{ row }">
          <qt-dict-tag :options="sys_valid" :value="row.validFlag" />
        </template>
      </qt-table>
    </qt-wrap>

    <!-- Add or modify the application management dialog box -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form
        ref="clientRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        :label-position="labelPosition"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('sys.client.clientHomepage')" prop="homeUrl" :label-position="labelPosition">
              <el-input v-model="form.homeUrl" :placeholder="td('sys.client.clientHomepagePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.client.syncUrl')" prop="syncUrl" :label-position="labelPosition">
              <el-input v-model="form.syncUrl" :placeholder="td('sys.client.syncUrlPlaceholder')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('sys.client.clientName')" prop="name">
              <el-input v-model="form.name" :placeholder="td('sys.client.clientNamePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.client.clientType')" prop="type" :label-position="labelPosition">
              <el-select v-model="form.type" :placeholder="td('sys.client.selectClientType')">
                <el-option
                  v-for="dict in auth_app_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="parseInt(dict.value)"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('sys.client.isPublic')" prop="publicFlag" :label-position="labelPosition">
              <el-radio-group v-model="form.publicFlag">
                <el-radio
                    v-for="dict in auth_public"
                    :key="dict.value"
                    :value="dict.value"
                >{{ dict.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.client.isActive')" prop="validFlag" :label-position="labelPosition">
              <el-radio-group v-model="form.validFlag">
                <el-radio
                    v-for="dict in sys_valid"
                    :key="dict.value"
                    :value="dict.value"
                >{{ dict.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('sys.client.clientIcon')" prop="icon" :label-position="labelPosition">
              <div class="xgtpcont">
                  <qt-image-upload class="sctplist" v-model="form.icon">
                  </qt-image-upload>
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('sys.client.authorizedUrl')" prop="redirectUrl" :label-position="labelPosition">
              <el-input v-model="form.redirectUrl" type="textarea" :placeholder="td('sys.client.inputContent')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
              <el-input v-model="form.remark" type="textarea" :placeholder="td('sys.client.inputContent')" />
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

<script setup name="Client">
import useDefaultLang from "@/composables/useDefaultLang";
import { listClient, getClient, delClient, addClient, updateClient } from "@/api/system/auth/client.js";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { auth_app_type } = proxy.useDict('auth_app_type');
const { sys_valid } = proxy.useDict('sys_valid');
const { auth_public } = proxy.useDict('auth_public');

const clientList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {
  },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    id: null,
    secretKey: null,
    name: null,
    type: null,
    icon: null,
    homeUrl: null,
    syncUrl: null,
    redirectUrl: null,
    publicFlag: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null
  },
  rules: {
    secretKey: [
      { required: true, message: td('sys.client.clientSecretRequired'), trigger: "blur" }
    ],
    name: [
      { required: true, message: td('sys.client.clientNameRequired'), trigger: "blur" }
    ],
    type: [
      { required: true, message: td('sys.client.clientTypeRequired'), trigger: "change" }
    ],
    redirectUrl: [
      { required: true, message: td('sys.client.authorizedUrlRequired'), trigger: "blur" }
    ],
    publicFlag: [
      { required: true, message: td('sys.client.isPublicRequired'), trigger: "blur" }
    ],
    validFlag: [
      { required: true, message: td('sys.client.isActiveRequired'), trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** Query application management list */
function getList() {
  loading.value = true;
  listClient(queryParams.value).then(response => {
    clientList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// Cancel button
function cancel() {
  open.value = false;
  reset();
}

// form reset
function reset() {
  form.value = {
    id: null,
    secretKey: null,
    name: null,
    type: null,
    icon: null,
    homeUrl: null,
    syncUrl: null,
    redirectUrl: null,
    publicFlag: '1',
    validFlag: '1',
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null
  };
  proxy.resetForm("clientRef");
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
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Add button operation */
function handleAdd() {
  reset();
  open.value = true;
  title.value = td('sys.client.addTitle');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getClient(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = td('sys.client.editTitle');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["clientRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateClient(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
          submitLoading.value = false;
        });
      } else {
        addClient(form.value).then(response => {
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
  const _ids = row.id || ids.value;
  proxy.$modal.confirm(td('sys.client.confirmDelete', { id: _ids })).then(function() {
    return delClient(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
  }).catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download('auth/client/export', {
    ...queryParams.value
  }, `client_${new Date().getTime()}.xlsx`)
}

getList();

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: unref(td)('sys.client.clientId'),
    align: "center",
    prop: "id",
  },
  {
    label: unref(td)('sys.client.clientSecret'),
    align: "center",
    prop: "secretKey",
    width: 300,
    minWidth: 300,
  },
  {
    label: unref(td)('sys.client.clientName'),
    align: "center",
    prop: "name",
    width: 120,
    minWidth: 120,
  },
  {
    label: unref(td)('sys.client.clientType'),
    align: "center",
    columnKey: "type",
    slot: "dictType",
  },
  {
    label: unref(td)('sys.client.clientIcon'),
    align: "center",
    width: 100,
    columnKey: "icon",
    slot: "icon",
    minWidth: 100,
  },
  {
    label: unref(td)('sys.client.clientHomepage'),
    align: "center",
    prop: "homeUrl",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('sys.client.authorizedUrl'),
    align: "center",
    prop: "redirectUrl",
    width: 150,
    minWidth: 150,
  },
  {
    label: unref(td)('sys.client.isPublic'),
    align: "center",
    columnKey: "publicFlag",
    slot: "dictPublicFlag",
  },
  {
    label: unref(td)('sys.client.isActive'),
    align: "center",
    columnKey: "validFlag",
    slot: "dictValidFlag",
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    date: "{y}-{m}-{d}",
    minWidth: 180,
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "center",
    prop: "remark",
    formatter: formatTableCell,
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

<style scoped lang="scss">

</style>
