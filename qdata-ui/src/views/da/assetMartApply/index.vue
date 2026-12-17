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
    <GuideTip tip-id="/da/assetMartApply.list" />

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
                class="mart-type-tags"
                :options="toValue(dicts.da_asset_mart_type)"
                :value="row.martType"
              />
            </template>
            <template #frequency="{ row }">
              <qt-dict-tag
                :options="toValue(dicts.da_asset_mart_frequency)"
                :value="row.frequency"
              />
            </template>
            <template #validityPeriod="{ row }">
              <template v-if="row.applyType === '1'">
                <qt-dict-tag
                  type="primary"
                  :options="toValue(dicts.da_assetmart_apply_type)"
                  :value="row.applyType"
                />
              </template>
              <template v-else-if="row.applyType === '2'">
                {{ row.starttime ? row.starttime.split(" ")[0] : "" }}~{{
                  row.endtime ? row.endtime.split(" ")[0] : ""
                }}
              </template>
              <template v-else> - </template>
            </template>
            <template #action="{ row }">
              <!-- <el-button
                link
                v-if="row.status == 2"
                type="primary"
                @click="handleReject(row)"
                v-hasPermi="['da:assetmartapply:edit']"
                style="margin-right: 3px"
                ><qt-svg-icon icon-class="da-refuse" />驳回</el-button
              >
              <el-button
                link
                v-if="row.status == 2"
                type="primary"
                @click="handleApprove(row)"
                v-hasPermi="['da:assetmartapply:edit']"
                ><qt-svg-icon
                  icon-class="da-agree"
                  style="margin-right: 3px"
                />同意</el-button
              > -->
              <el-button
                link
                type="primary"
                @click="handleDetail(row)"
                v-hasPermi="['da:assetmartapply:edit']"
                icon="view"
                >详情</el-button
              >
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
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
  delAssetMartApply,
  addAssetMartApply,
  updateAssetMartApply,
} from "@/api/da/assetMartApply/assetMartApply";
import { listAssetMart } from "@/api/da/assetMart/assetMart";
import { listAssetMartCat } from "@/api/da/assetMartCat/assetMartCat";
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
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const assetMartOptions = ref([]);
const assetMartCatOptions = ref([]);
const submitLoading = ref(false);
const editLoading = reactive({});

const data = reactive({
  form: {},
  rules: {
    status: [{ required: true, message: "请选择审核结果", trigger: "change" }],
    approvalReason: [
      { required: true, message: "请输入驳回原因", trigger: "blur" },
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
    { label: "编号", prop: "id", width: 55, sortable: true },
    {
      label: "数据集市名称",
      align: "left",
      width: 200,
      info: {
        title: "martName",
        click: (row) => handleDetail(row),
      },
    },
    {
      label: "集市类目",
      prop: "catName",
      width: 150,
      tag: true,
    },
    {
      label: "交付形态",
      prop: "martType",
      width: 260,
      slot: "martType",
      align: "left",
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
      label: "有效期",
      width: 220,
      slot: "validityPeriod",
    },
    { label: "状态", prop: "status", minWidth: 120, slot: "status" },
    { label: "数据更新周期", width: 150, slot: "frequency" },
    { label: "操作", width: 180, slot: "action", fixed: "right" },
  ],
  func: listAssetMartApply,
  params: {
    orderByColumn: "create_time",
    isAsc: "descending",
  },
});

const searchStore = reactive({
  items: [
    {
      label: "数据集市名称",
      prop: "martName",
      align: "left",
      component: { is: "input" },
    },
    {
      label: "交付形态",
      prop: "martType",
      type: "select",
      component: {
        is: "select",
        options: dicts.da_asset_mart_type,
      },
    },
    {
      label: "所属集市",
      prop: "catCode",
      type: "select",
      component: {
        is: "select",
        placeholder: "请选择所属集市",
        filterable: true,
        options: [],
      },
    },
    // {
    //   label: "申请人",
    //   prop: "createBy",
    //   align: "left",
    //   component: { is: "input" },
    // },
    // {
    //   label: "周期类型",
    //   prop: "applyType",
    //   type: "select",
    //   component: {
    //     is: "select",
    //     options: dicts.da_assetmart_apply_type,
    //   },
    // },
    // {
    //   label: "状态",
    //   prop: "status",
    //   type: "select",
    //   component: {
    //     is: "select",
    //     options: dicts.da_assetmart_apply_status,
    //   },
    // },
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

/** 修改按钮操作 */
function handleUpdate(row) {
  editLoading[row.id] = true;
  reset();
  const _id = row.id || ids.value;
  getAssetMartApply(_id)
    .then((response) => {
      form.value = response.data;
      open.value = true;
      title.value = "数据集市资产申请审核";
      form.value.status = null;
    })
    .finally(() => {
      editLoading[row.id] = false;
    });
}

/** 详情按钮操作 */
function handleDetail(row) {
  router.push({
    path: "/da/assetMartApply/detail",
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
      if (form.value.id != null) {
        updateAssetMartApply(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            handleQuery();
          })
          .catch((error) => {})
          .finally(() => {
            submitLoading.value = false;
          });
      } else {
        addAssetMartApply(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            handleQuery();
          })
          .catch((error) => {})
          .finally(() => {
            submitLoading.value = false;
          });
      }
    }
  });
}

onMounted(() => {
  listAssetMartCat().then((response) => {
    const options = response.data.map((item) => ({
      label: item.name,
      value: item.code,
      ...item,
    }));
    assetMartCatOptions.value = options;
    const item = searchStore.items.find((i) => i.prop === "catCode");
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
<style scoped lang="scss">
:deep(.mart-type-tags) {
  .dict-tag-el {
    &:not(:last-child) {
      margin-right: 5px;
    }
  }
  .dict-tag-span {
    &:not(:last-child) {
      margin-right: 5px;
    }
  }
}
</style>