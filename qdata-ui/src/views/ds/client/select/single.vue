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
  <el-dialog :title="td('ds.client.singleTitle')" v-model="visible" width="1200px" :append-to="$refs['app-container']" draggable
    destroy-on-close @close="cancel">
    <el-form class="btn-style" :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch"
       :label-position="labelPosition">
      <el-form-item label="ID" prop="id" :label-position="labelPosition">
        <el-input style="width:240px" v-model="queryParams.id" :placeholder="td('ds.client.idPlaceholder')" clearable
          @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item :label="td('ds.client.appName')" prop="name" :label-position="labelPosition">
        <el-input style="width:240px" v-model="queryParams.name" :placeholder="td('ds.client.appNamePlaceholder')" clearable
          @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item :label="td('ds.client.appType')" prop="type" :label-position="labelPosition">
        <el-select style="width:240px" v-model="queryParams.type" :placeholder="td('ds.client.appTypePlaceholder')" clearable>
          <el-option v-for="dict in auth_app_type" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item :label="td('ds.client.appSecret')" prop="secret" :label-position="labelPosition">
        <el-input style="width:240px" v-model="queryParams.secret" :placeholder="td('ds.client.appSecretPlaceholder')" clearable
          @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item :label="td('ds.client.homepageUrl')" prop="homepageUrl" :label-position="labelPosition">
        <el-input style="width:240px" v-model="queryParams.homepageUrl" :placeholder="td('ds.client.homepageUrlPlaceholder')" clearable
          @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item :label="td('ds.client.syncUrl')" prop="syncUrl" :label-position="labelPosition">
        <el-input style="width:240px" v-model="queryParams.syncUrl" :placeholder="td('ds.client.syncUrlPlaceholder')" clearable
          @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item :label="td('ds.client.isPublic')" prop="publicFlag" :label-position="labelPosition">
        <el-select style="width:240px" v-model="queryParams.publicFlag" :placeholder="td('ds.client.isPublicPlaceholder')" clearable>
          <el-option v-for="dict in auth_public" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item :label="td('common.texts.createdTime')" prop="createTime" :label-position="labelPosition">
        <el-date-picker style="width:240px" clearable v-model="queryParams.createTime" type="date"
          value-format="YYYY-MM-DD" :placeholder="td('ds.client.createTimePlaceholder')">
        </el-date-picker>
      </el-form-item>
      <el-form-item :label-position="labelPosition">
        <el-button plain type="primary" @click="handleQuery" @mousedown="(e) => e.preventDefault()">
          <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
        </el-button>
        <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
          <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('common.button.reset') }}
        </el-button>
      </el-form-item>
    </el-form>

    <el-table ref="tableRef" stripe height="300px" v-loading="loading" :data="dataList" highlight-current-row
      row-key="id" @current-change="handleCurrentChange">
      <el-table-column label="ID" align="center" prop="id" />
      <el-table-column :label="td('ds.client.appName')" align="center" prop="name">
        <template #default="scope">
          {{ scope.row.name || '-' }}
        </template>
      </el-table-column>
      <el-table-column :label="td('ds.client.appType')" align="center" prop="type">
        <template #default="scope">
          <dict-tag :options="auth_app_type" :value="scope.row.type" />
        </template>
      </el-table-column>
      <el-table-column :label="td('ds.client.authPath')" align="center" prop="allowUrl">
        <template #default="scope">
          {{ scope.row.allowUrl || '-' }}
        </template>
      </el-table-column>
      <el-table-column :label="td('ds.client.syncUrl')" align="center" prop="syncUrl">
        <template #default="scope">
          {{ scope.row.syncUrl || '-' }}
        </template>
      </el-table-column>
      <el-table-column :label="td('ds.client.appIcon')" align="center" prop="logo" width="100">
        <template #default="scope">
          <image-preview :src="scope.row.logo" :width="50" :height="50" />
        </template>
      </el-table-column>
      <el-table-column :label="td('common.texts.description')" align="center" prop="description">
        <template #default="scope">
          {{ scope.row.description || '-' }}
        </template>
      </el-table-column>
      <el-table-column :label="td('ds.client.isPublic')" align="center" prop="publicFlag">
        <template #default="scope">
          <dict-tag :options="auth_public" :value="scope.row.publicFlag" />
        </template>
      </el-table-column>
      <el-table-column :label="td('common.texts.createdBy')" align="center" prop="createBy">
        <template #default="scope">
          {{ scope.row.createBy || '-' }}
        </template>
      </el-table-column>
      <el-table-column :label="td('common.texts.createdTime')" align="center" prop="createTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="td('common.texts.remark')" align="center" prop="remark">
        <template #default="scope">
          {{ scope.row.remark || '-' }}
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <template #footer>
      <div class="dialog-footer">
        <el-button size="mini" @click="cancel">{{ td('common.button.cancel') }}</el-button>
        <el-button type="primary" size="mini" @click="confirm">
          {{ td('common.button.confirm') }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="ClientSingle">
import useDefaultLang from "@/composables/useDefaultLang";
import { listClient } from "@/api/ds/client/client";
import { ref } from "vue";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();

const { auth_public, auth_app_type } = proxy.useDict('auth_public', 'auth_app_type');

const dataList = ref([]);
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    id: null,
    name: null,
    type: null,
    secret: null,
    homepageUrl: null,
    allowUrl: null,
    syncUrl: null,
    logo: null,
    description: null,
    publicFlag: null,
    createTime: null,
  }
});
const { queryParams, form } = toRefs(data);

// -------------------------------------------
const visible = ref(false);
// Define radio data
const single = ref();
// Current interface table
const tableRef = ref();

const emit = defineEmits(["open", "confirm", "cancel"]);

/** radio selected event */
function handleCurrentChange(selection) {
  if (selection) {
    single.value = selection;
  }
}

/**
 * Set current row
 * @param {Object} row row object
 * @returns changes the selected object
 */
function setCurrentRow(row) {
  if (row) {
    let data = dataList.value.filter((item) => item.id == row.id);
    tableRef.value?.setCurrentRow(data[0]);
  }
}

/**
 * Open selection box
 * @param {Array} val array of selected objects
 */
function open(val) {
  visible.value = true;
  single.value = val;
  resetQuery();
  getList();
}

/**
 * Cancel button
 * @description When canceling the button, reset all states
 */
function cancel() {
  queryParams.value.pageNum = 1;
  proxy.resetForm("queryRef");
  visible.value = false;
}

/**
 * OK button
 * @description When confirming the button, emit the confirm event so that the parent component receives the selected data
 */
function confirm() {
  if (!single.value) {
    proxy.$modal.msgWarning(td('ds.client.noDataSelected'));
    return;
  }
  emit("confirm", single.value);
  visible.value = false;
}

/** Query dictionary type list */
function getList() {
  loading.value = true;
  listClient(proxy.addDateRange(queryParams.value, daterangeCreateTime.value)).then(
    async (response) => {
      dataList.value = response.data.rows;
      total.value = response.data.total;
      loading.value = false;
      // Initialization and paging switching selection logic
      await nextTick();
      setCurrentRow(single.value);
    }
  );
}

/** Search button action */
function handleQuery() {
  getList();
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  queryParams.value.pageNum = 1;
  handleQuery();
}

defineExpose({ open });
</script>
