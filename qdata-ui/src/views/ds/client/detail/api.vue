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
  <div ref="app-container">
    <qt-wrap
      :columns="tableColumns"
      :table-ref="sharedTableRef1"
      :config="{ fullContent: false, actions: { table: { columns: false } } }"
    >
      <template #actions-data>
        <el-button
          type="primary"
          plain
          @click="handleAdd"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>{{ td('common.button.add') }}
        </el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="sharedTableRef1"
        stripe
        :loading="loading"
        :data="clientApiRelList"
        @selection-change="handleSelectionChange"
        :default-sort="defaultSort"
        @sort-change="handleSortChange"
        :refresh="getList"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #startTime="scope">
          <span v-if="scope.row.pvFlag == 1">{{ td('ds.client.details.permanent') }}</span>
          <div v-else>
            <span>{{ parseTime(scope.row.startTime, "{y}-{m}-{d} ") }}</span>
            <span>- </span>
            <span>{{ parseTime(scope.row.endTime, "{y}-{m}-{d} ") }}</span>
          </div>
        </template>
        <template #status="scope">
          <el-switch style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949;"
            v-model="scope.row.status"
            active-value="1"
            inactive-value="0"
            @change="(e) => handleStatusChange(scope.row.id, scope.row, e)"
          />
        </template>
        <template #actions="scope">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(scope.row)"
          >{{ td('common.button.update') }}</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(scope.row)"
          >{{ td('common.button.delete') }}</el-button>
        </template>
        <template #empty>
          <div class="empty-bg">
            <span class="empty-bg-image" aria-hidden="true"></span>
            <p>{{td('common.noData')}}</p>
          </div>
        </template>

        <template #dictReqMethod="{ row }">
          <qt-dict-tag :options="ds_api_bas_info_api_method_type" :value="row.reqMethod" />
        </template>
      </qt-table>
    </qt-wrap>

  </div>

  <!-- Add or modify application API service association dialog box -->
  <el-dialog
    :title="title"
    v-model="open"
    class="dialog"
    :append-to="$refs['app-container']"
    draggable
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ title }}
      </span>
    </template>
    <el-form
      ref="clientApiRelRef"
      :model="form"
      :rules="rules"
      @submit.prevent
      :label-position="labelPosition"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item :label="td('ds.client.details.apiService')" prop="apiName" :label-position="labelPosition">
            <el-autocomplete
              :disabled="form.id"
              v-model="form.apiName"
              :fetch-suggestions="remoteMethod"
              :placeholder="td('ds.client.details.apiServicePlaceholder')"
              @select="handleApiIdSelect"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item :label="td('ds.client.details.permanentValid')" prop="pvFlag" :label-position="labelPosition">
            <el-radio-group v-model="form.pvFlag" @change="handlePvFlagChange">
              <el-radio v-for="dict in sys_is_or_not" :key="dict.value" :value="dict.value">{{ dict.label }}</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="form.pvFlag == 0">
          <el-form-item :label="td('ds.client.details.validPeriod')" prop="dateRange" :label-position="labelPosition">
            <el-date-picker
              class="el-form-input-width"
              v-model="form.dateRange"
              value-format="YYYY-MM-DD"
              type="daterange"
              range-separator="-"
              :start-placeholder="td('common.form.startDatePlaceholder')"
              :end-placeholder="td('common.form.endDatePlaceholder')"
            ></el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item :label="td('common.texts.description')" :label-position="labelPosition">
            <el-input
              type="textarea"
              :placeholder="td('common.form.descriptionPlaceholder')"
              v-model="form.description"
              :min-height="192"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item :label="td('common.texts.remark')" :label-position="labelPosition">
            <el-input
              type="textarea"
              :placeholder="td('common.form.remarkPlaceholder')"
              v-model="form.remark"
              :min-height="192"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button size="default" @click="cancel">{{td('common.button.cancel')}}</el-button>
        <el-button
          type="primary"
          size="default"
          :loading="submitLoading"
          @click="submitForm"
        >{{td('common.button.confirm')}}</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- Application API service association details dialog box -->
  <el-dialog
    :title="title"
    v-model="openDetail"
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
      ref="clientApiRelRef"
      :model="form"
      label-width="80px"
      :label-position="labelPosition"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item :label="td('ds.client.details.appId')" prop="clientId" :label-position="labelPosition">
            <div>
              {{ form.clientId }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item :label="td('ds.client.details.apiServiceId')" prop="apiId" :label-position="labelPosition">
            <div>
              {{ form.apiId }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item :label="td('ds.client.details.permanentValid')" prop="pvFlag" :label-position="labelPosition">
            <qt-dict-tag :options="sys_is_or_not" :value="form.pvFlag" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item :label="td('ds.client.details.startTime')" prop="startTime" :label-position="labelPosition">
            <el-date-picker
              clearable
              style="width: 100%"
              v-model="form.startTime"
              type="date"
              value-format="YYYY-MM-DD"
              :placeholder="td('ds.client.details.startTimePlaceholder')"
            > </el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item :label="td('ds.client.details.endTime')" prop="endTime" :label-position="labelPosition">
            <el-date-picker
              clearable
              style="width: 100%"
              v-model="form.endTime"
              type="date"
              value-format="YYYY-MM-DD"
              :placeholder="td('ds.client.details.endTimePlaceholder')"
            > </el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item :label="td('ds.client.details.authStatus')" prop="status" :label-position="labelPosition">
            <div>
              {{ form.status }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button size="default" @click="cancel">{{ td('common.button.close') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="ClientApiRel">
import { listClientApiRel, getClientApiRel, delClientApiRel, addClientApiRel, updateClientApiRel } from "@/api/ds/client/clientApiRel";
import { selectByName } from "@/api/ds/api/api.js";

import { status } from "nprogress";

import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { sys_is_or_not } = proxy.useDict("sys_is_or_not");

const props = defineProps({
  clientDetail: {
    type: Object,
    default: () => { },
  },
});
const clientId = ref(null);
watch(
  () => props.clientDetail,
  (newValue) => {
    clientId.value = newValue.id;
    getList();
  }
);
const clientApiRelList = ref([]);

const open = ref(false);
const openDetail = ref(false);
const loading = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const defaultSort = ref({ prop: "createTime", order: "desc" });
const router = useRouter();

const data = reactive({
  form: {
    pvFlag: "0",
    dateRange: [],
  },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    clientId: null,
    apiId: null,
    pvFlag: null,
    startTime: null,
    endTime: null,
    status: null,
  },
  rules: {
    apiName: [{ required: true, message: td('ds.client.details.apiServiceRequired'), trigger: "change" }],
    pvFlag: [{ required: true, message: td('ds.client.details.permanentRequired'), trigger: "blur" }],
    dateRange: [{ required: true, message: td('ds.client.details.validPeriodRequired'), trigger: "blur" }],
  },
});

const { queryParams, form, rules } = toRefs(data);

/** Query application API service association list */
function getList() {
  queryParams.value.clientId = clientId.value;
  loading.value = true;
  listClientApiRel(queryParams.value)
    .then((response) => {
      clientApiRelList.value = response.data.rows;
      total.value = response.data.total;
    })
    .finally(() => {
      loading.value = false;
    });
}

/** Change enabled status value */
function handleStatusChange(id, row, e) {
  console.log(e);
  const text = row.status == "1" ? td('ds.client.details.authorize') : td('ds.client.details.deauthorize');
  // Confirmation box pops up
  proxy.$modal
    .confirm(td('ds.client.details.confirmStatusChange') + text + td('ds.client.details.confirmStatusSuffix') + row.apiName + td('ds.client.details.confirmStatusSuffix2'))
    .then(function () {
      loading.value = true; // Start loading
      // Call the background interface to update the publishing status
      updateClientApiRel({ ...row })
        .then((res) => {
          if (res.code == 200) {
            proxy.$modal.msgSuccess(td('common.message.msgOpSuccess'));
          }
        })
        .catch((error) => {
          console.log(error);
          // Restoring state on failure
          row.status = row.status === "1" ? "0" : "1";
        })
        .finally(() => {
          loading.value = false; // Stop loading regardless of success or failure
        });
    })
    .catch((error) => {
      // Restoring state on failure
      row.status = row.status === "1" ? "0" : "1";
    });
}

const handlePvFlagChange = (e) => {
  if (e == "1") {
    form.value.dateRange = [];
  }
};
const apiIdloading = ref(false);
const handleApiIdSelect = (row) => {
  form.value.apiId = row.id;
  form.value.reqMethod = row.reqMethod;
  form.value.apiUrl = row.apiUrl;
};
const remoteMethod = (queryString, cb) => {
  apiIdloading.value = true;
  selectByName(queryString || "")
    .then((res) => {
      if (res.code === 200 && Array.isArray(res.data)) {
        const results = res.data.map((item) => ({
          ...item,
          value: item.name,
        }));
        cb(results);
      } else {
        cb([]);
      }
    })
    .catch(() => {
      cb([]);
    })
    .finally(() => {
      apiIdloading.value = false;
    });
};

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
    clientId: null,
    apiId: null,
    pvFlag: "0",
    dateRange: [],
    startTime: null,
    endTime: null,
    status: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    REMARK: null,
  };
  proxy.resetForm("clientApiRelRef");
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
  title.value = td('ds.client.details.addApiAuth');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  form.value = JSON.parse(JSON.stringify(row));
  form.value.dateRange = [form.value.startTime, form.value.endTime];
  open.value = true;
  title.value = td('ds.client.details.editApiAuth');
}

/** Detail button operation */
function handleDetail(row) {
  reset();
  const _id = row.id || ids.value;
  getClientApiRel(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = td('ds.client.details.detailApiAuth');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["clientApiRelRef"].validate((valid) => {
    if (valid) {
      form.value.clientId = clientId.value;
      form.value.startTime = form.value.dateRange[0];
      form.value.endTime = form.value.dateRange[1];
      if (form.value.id != null) {
        updateClientApiRel(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess(td('common.message.editSuccess'));
            open.value = false;
            getList();
            submitLoading.value = false;
          })
          .catch((error) => {
            submitLoading.value = false;
          });
      } else {
        addClientApiRel(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess(td('common.message.addSuccess'));
            open.value = false;
            getList();
            submitLoading.value = false;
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
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm(td('ds.client.details.deleteApiRelConfirm') + _ids + td('ds.client.details.deleteApiRelConfirmSuffix'))
    .then(function () {
      return delClientApiRel(_ids);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
    })
    .catch(() => { });
}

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

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: unref(td)('common.texts.number'),
    type: "index",
    align: "center",
    width: 50,
    showOverflowTooltip: { effect: 'light' },
    minWidth: 50,
  },
  {
    label: unref(td)('ds.client.details.apiCode'),
    align: "center",
    prop: "apiId",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('ds.client.details.apiName'),
    align: "center",
    prop: "apiName",
    showOverflowTooltip: { effect: 'light' },
    width: 150,
    formatter: formatTableCell,
    minWidth: 150,
  },
  {
    label: unref(td)('ds.client.details.apiPath'),
    align: "center",
    prop: "apiUrl",
    showOverflowTooltip: { effect: 'light' },
    width: 150,
    formatter: formatTableCell,
    minWidth: 150,
  },
  {
    label: unref(td)('ds.client.details.requestMethod'),
    align: "center",
    columnKey: "reqMethod",
    showOverflowTooltip: { effect: 'light' },
    slot: "dictReqMethod",
  },
  {
    label: unref(td)('ds.client.details.validPeriod'),
    align: "center",
    width: 260,
    showOverflowTooltip: { effect: 'light' },
    columnKey: "startTime",
    slot: "startTime",
    minWidth: 260,
  },
  {
    label: unref(td)('common.texts.description'),
    align: "left",
    prop: "description",
    showOverflowTooltip: { effect: 'light' },
    width: 250,
    formatter: formatTableCell,
    minWidth: 250,
  },
  {
    label: unref(td)('common.texts.createdBy'),
    align: "center",
    prop: "createBy",
    showOverflowTooltip: { effect: 'light' },
    width: 100,
    formatter: formatTableCell,
    minWidth: 100,
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    showOverflowTooltip: { effect: 'light' },
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 180,
  },
  {
    label: unref(td)('ds.client.details.authStatus'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    width: 160,
    columnKey: "status",
    slot: "status",
    minWidth: 160,
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "left",
    prop: "remark",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 140,
    slot: "actions",
    minWidth: 140,
  }
]));

// Keep dictionary refs in the page while using configured table columns.
const { ds_api_bas_info_api_method_type } = getCurrentInstance().proxy.useDict("ds_api_bas_info_api_method_type");
</script>

<style lang="scss" scoped></style>
