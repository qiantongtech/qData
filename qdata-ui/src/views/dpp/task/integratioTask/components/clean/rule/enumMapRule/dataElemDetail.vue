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
  <el-dialog :title="td('dpp.cleanRule.detail', 'Details')" v-model="visible" width="800px" draggable>
    <el-table
      stripe
      height="65vh"
      v-loading="loading"
      :data="dpDataElemCodeList"
      :default-sort="defaultSort"
    >
      <el-table-column :label="td('common.texts.number', 'No.')" align="left" prop="id" width="80" />
      <el-table-column :label="td('dpp.cleanRule.codeValue', 'Code Value')" align="left" prop="codeValue" width="160">
        <template #default="scope">
          {{ scope.row.codeValue || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        :label="td('dpp.cleanRule.codeName', 'Code Name')"
        align="left"
        prop="codeName"
        width="350"
      >
        <template #default="scope">
          {{ scope.row.codeName || "-" }}
        </template>
      </el-table-column>
      <el-table-column :label="td('common.texts.createdBy', 'Created By')" align="left" prop="createBy" width="160">
        <template #default="scope">
          {{ scope.row.createBy || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        :label="td('common.texts.createdTime', 'Created Time')"
        align="left"
        prop="createTime"
        width="220"
      >
        <template #default="scope">
          <span>{{
            parseTime(scope.row.createTime, "{y}-{m}-{d} {h}:{i}")
          }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="td('common.texts.remark', 'Remark')"
        align="left"
        prop="remark"
        width="360"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="scope">
          {{ scope.row.remark || "-" }}
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg">
          <img
            src="../../../../../../../../assets/images/system/no_data/empty-nodata.png"
            alt=""
          />
          <p>{{ td('dpp.cleanRule.noData', 'No Data') }}</p>
        </div>
      </template>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
    <template #footer>
      <div class="dialog-footer">
        <el-button size="mini" @click="handleClose">{{ td('common.button.close', 'Close') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="ComponentOne">
import useDefaultLang from "@/composables/useDefaultLang"
import {
  listDpDataElemCode,
  validateCodeValue,
} from "@/api/dp/dataElem/dataElem.js";

const { td } = useDefaultLang();
const route = useRoute();
const { proxy } = getCurrentInstance();

const dpDataElemCodeList = ref([]);

const open = ref(false);
const openDetail = ref(false);
const loading = ref(true);
const total = ref(0);
const defaultSort = ref({ prop: "createTime", order: "desc" });

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dataElemId: null,
    codeValue: null,
    codeName: null,
    createTime: null,
  },
});

let id = route.query.id;

const { queryParams, form } = toRefs(data);

/** Query the data element code list */
function getList(id) {
  if (id == -1) {
    return;
  }
  loading.value = true;
  queryParams.value.dataElemId = id;
  listDpDataElemCode(queryParams.value).then((response) => {
    dpDataElemCodeList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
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
    dataElemId: null,
    codeValue: null,
    codeName: null,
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
  proxy.resetForm("dpDataElemCodeRef");
}

const visible = ref(false);

function openDialog(row) {
  visible.value = true;
  getList(row.id);
}
function handleClose() {
  visible.value = false;
  reset();
}
defineExpose({ openDialog });
</script>
