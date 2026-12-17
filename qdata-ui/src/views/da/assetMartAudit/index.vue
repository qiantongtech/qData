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
    <GuideTip tip-id="/da/assetMartAudit.list" />
    <el-container>
      <el-main>
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #status="{ row }">
              <qt-dict-tag
                :options="toValue(dicts.da_assetmart_apply_status)"
                :value="row.status"
              />
            </template>
            <template #applyType="{ row }">
              <qt-dict-tag
                :options="toValue(dicts.da_assetmart_apply_type)"
                :value="row.applyType"
              />
            </template>
            <template #martType="{ row }">
              <qt-dict-tag
                :options="toValue(dicts.da_asset_mart_type)"
                :value="row.martType"
              />
            </template>
            <template #frequency="{ row }">
              <qt-dict-tag
                :options="toValue(dicts.da_asset_mart_type)"
                :value="row.frequency"
              />
            </template>
            <template #validityPeriod="{ row }">
              <template> </template>
              <template v-if="row.applyType == '1'">
                <qt-dict-tag
                  type="primary"
                  :options="toValue(dicts.da_assetmart_apply_type)"
                  :value="row.applyType"
                />
              </template>
              <template v-else-if="row.applyType == '2'">
                {{ row.starttime ? row.starttime.split(" ")[0] : "" }}~{{
                  row.endtime ? row.endtime.split(" ")[0] : ""
                }}
              </template>
              <template v-else> - </template>
            </template>
            <template #action="{ row }">
              <el-button
                link
                :disabled="row.status > 2"
                type="primary"
                :loading="editLoading[row.id]"
                @click="handleReject(row)"
                v-hasPermi="['da:assetmartapply:edit']"
                style="margin-right: 3px"
                ><qt-svg-icon icon-class="da-refuse" />驳回</el-button
              >
              <el-button
                link
                :disabled="row.status > 2"
                type="primary"
                :loading="editLoading[row.id]"
                @click="handleApprove(row)"
                v-hasPermi="['da:assetmartapply:edit']"
                ><qt-svg-icon
                  icon-class="da-agree"
                  style="margin-right: 3px"
                />同意</el-button
              >
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetail(row)"
                v-hasPermi="['da:assetmartapply:edit']"
                :disabled="row.status == '5'"
                >详情</el-button
              >
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>

    <el-dialog
      v-model="open"
      :title="title"
      width="800px"
      append-to-body
      :append-to="$refs['app-container']"
      draggable
    >
      <el-form
        ref="daAssetMartApplyRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="集市资产名称">
          <el-input v-model="form.martName" disabled />
        </el-form-item>
        <el-form-item label="申请周期" v-if="form.applyType == '1'">
          <el-select v-model="form.applyType" disabled>
            <el-option
              v-for="item in toValue(dicts.da_assetmart_apply_type)"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="申请周期" v-else-if="form.applyType == '2'">
          <el-input
            :value="
              (form.starttime ? form.starttime.split(' ')[0] : '') +
              '~' +
              (form.endtime ? form.endtime.split(' ')[0] : '')
            "
            disabled
          />
        </el-form-item>
        <el-form-item label="申请周期" v-else>
          <el-input value="-" disabled />
        </el-form-item>
        <el-form-item
          label="驳回理由"
          prop="approvalReason"
          v-if="form.status === 4"
        >
          <el-input
            v-model.trim="form.approvalReason"
            type="textarea"
            :rows="4"
            placeholder="请填写驳回理由, 驳回后申请人不会获得该资产权限，工单将保留驳回原因"
            maxlength="256个字符"
            show-word-limit
          />
        </el-form-item>
        <el-form-item
          label="审批意见"
          prop="approvalReason"
          v-if="form.status === 3"
        >
          <el-input
            v-model.trim="form.approvalReason"
            type="textarea"
            :rows="4"
            placeholder="请填写审批意见,通过后申请人将获得该资产使用权限，资产会出现在“我的资产”中"
            maxlength="256个字符"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm"
            >确 定</el-button
          >
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="openDetail" :title="title" width="800px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="编号">{{ form.id }}</el-descriptions-item>
        <el-descriptions-item label="集市资产名称">{{
          form.martName
        }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{
          form.createBy
        }}</el-descriptions-item>
        <el-descriptions-item label="申请周期">
          <qt-dict-tag
            :options="toValue(dicts.da_assetmart_apply_type)"
            :value="form.applyType"
          />
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{
          form.createTime
        }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <qt-dict-tag
            :options="toValue(dicts.da_assetmart_apply_status)"
            :value="form.status"
          />
        </el-descriptions-item>
        <el-descriptions-item label="申请理由" :span="2">{{
          form.applyReason
        }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2">{{
          form.approvalReason
        }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AssetMartApply">
import {
  ref,
  getCurrentInstance,
  toValue,
  reactive,
  toRefs,
  onMounted,
} from "vue";
import {
  listAssetMartApply,
  getAssetMartApply,
  updateAssetMartApply,
  listAssetMartApplyManager,
} from "@/api/da/assetMartApply/assetMartApply";
import { deptUserTree } from "@/api/system/system/user.js";
import { useRouter } from "vue-router";

const { proxy } = getCurrentInstance();
const dicts = proxy.useDict(
  "da_assetmart_apply_status",
  "da_assetmart_apply_type",
  "da_asset_mart_type",
  "da_assetmart_apply_type",
  "da_asset_mart_frequency"
);

const tableRef = ref(null);
const open = ref(false);
const openDetail = ref(false);
const submitLoading = ref(false);
const editLoading = reactive({});
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const managerOptions = ref([]);

const data = reactive({
  form: {},
  rules: {
    status: [{ required: true, message: "请选择审核结果", trigger: "change" }],
    approvalReason: [
      { required: true, message: "请输入审批意见", trigger: "blur" },
    ],
  },
});

const { form, rules } = toRefs(data);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    { label: "编号", prop: "id", width: "55", sortable: true },

    {
      label: "集市资产名称",
      align: "left",
      width: 200,
      info: {
        title: "martName",
        click: (row) => handleDetail(row),
      },
    },
    { label: "申请人", prop: "createBy", width: 120 },
    {
      label: "申请周期",
      prop: "applyType",
      width: 220,
      slot: "validityPeriod",
    },
    {
      label: "申请时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      width: 170,
      date: true,
    },
    {
      label: "申请理由",
      prop: "applyReason",
      width: 200,
      showOverflowTooltip: { effect: "light" },
      align: "left",
    },
    {
      label: "审批意见",
      prop: "approvalReason",
      width: 200,
      showOverflowTooltip: { effect: "light" },
      align: "left",
    },
    { label: "状态", prop: "status", minWidth: 120, slot: "status" },
    { label: "操作", width: 220, slot: "action", fixed: "right" },
  ],
  func: listAssetMartApplyManager,
  params: {
    orderByColumn: "create_time",
    isAsc: "descending",
  },
});

const searchStore = reactive({
  items: [
    {
      label: "集市资产名称",
      prop: "martName",
      align: "left",
      component: { is: "input" },
    },
    {
      label: "状态",
      prop: "status",
      type: "select",
      component: {
        is: "select",
        options: dicts.da_assetmart_apply_status,
      },
    },
    {
      label: "申请人",
      prop: "applyPersonId",
      component: {
        is: "select",
        placeholder: "请选择申请人",
        filterable: true,
        options: [],
      },
    },
  ],
});

function handleStatusChange(value) {
  form.value.status = value;
}

// 取消按钮
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    assetId: null,
    assetMartId: null,
    applyPersonId: null,
    applyType: null,
    starttime: null,
    endtime: null,
    status: null,
    sortOrder: null,
    applyReason: null,
    approvalReason: null,
    description: null,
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
  proxy.resetForm("daAssetMartApplyRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

/** 重置按钮操作 */
function resetQuery() {
  tableRef.value && tableRef.value.resetQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 驳回按钮操作 */
function handleReject(row) {
  reset();
  const _id = row.id || ids.value;
  getAssetMartApply(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "数据集市资产审批- 驳回";
    form.value.status = 4;
  });
}

/** 同意按钮操作 */
function handleApprove(row) {
  reset();
  const _id = row.id || ids.value;
  getAssetMartApply(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "数据集市资产审批 -同意";
    form.value.status = 3;
  });
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value;
  getAssetMartApply(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "数据集市资产审核";
    form.value.status = null;
  });
}

/** 详情按钮操作 */
function handleDetail(row) {
  router.push({
    path: "/da/assetMartAudit/detail",
    query: {
      id: row.assetMartId,
      applyId: row.id,
    },
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["daAssetMartApplyRef"].validate((valid) => {
    if (valid) {
      submitLoading.value = true;
      const submitData = {
        id: form.value.id,
        status: form.value.status,
        approvalReason: form.value.approvalReason,
      };
      updateAssetMartApply(submitData)
        .then((response) => {
          proxy.$modal.msgSuccess("操作成功");
          open.value = false;
          handleQuery();
        })
        .catch((error) => {
          console.error("提交失败:", error);
        })
        .finally(() => {
          submitLoading.value = false;
        });
    }
  });
}

onMounted(() => {
  deptUserTree().then((response) => {
    const options = response.data.map((item) => ({
      label: item.nickName,
      value: item.userId,
      ...item,
    }));
    managerOptions.value = options;
    const item = searchStore.items.find((i) => i.prop === "applyPersonId");
    if (item && item.component) {
      item.component.options = options;
    }
  });
});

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

<style scoped lang="scss">
.app-container {
  margin: 13px 15px;
}

.el-main {
  padding: 0px 0px;
}
</style>
