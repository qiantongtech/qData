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
    :config="{ fullContent: false, actions: { table: { search: false } } }"
  >
    <template #actions-data>
      <el-button
        type="primary"
        plain
        :disabled="row.status == 0"
        @click="handleMaterialization"
        v-hasPermi="['dm:model:query']"
        @mousedown="(e) => e.preventDefault()"
      >
        <qt-svg-icon
          iconClass="wh"
          style="font-size: var(--qt-font-size-base); margin-right: 6px"
          :class="{
            'icon-disabled': single,
            'icon-normal': !single,
          }"
        />发布模型
      </el-button>
    </template>

    <qt-table v-bind="tableStore" ref="tableRef">
      <template #releaseMode="{ row }">
        <el-tag v-if="row.releaseMode == '1'" type="danger">删除重建</el-tag>
        <el-tag v-else-if="row.releaseMode == '2'" type="success"
          >增量发布</el-tag
        >
        <span v-else>{{ row.releaseMode }}</span>
      </template>
    </qt-table>
  </qt-wrap>

  <!-- 新增或修改发布模型记录对话框 -->
  <el-dialog
    :title="title"
    v-model="open"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
  >
    <el-form
      ref="dpModelMaterializedRef"
      :model="form"
      :rules="rules"
      label-width="80px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="模型编码" prop="modelName">
            <el-input v-model="form.modelName" placeholder="请输入模型编码" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="模型名称" prop="modelAlias">
            <el-input v-model="form.modelAlias" placeholder="请输入模型名称" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="模型表id" prop="modelId">
            <el-input v-model="form.modelId" placeholder="请输入模型表id" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="form.status">
              <el-radio
                v-for="dict in dp_template_build_log_build_status"
                :key="dict.value"
                :label="dict.value"
                >{{ dict.label }}</el-radio
              >
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="执行日志信息" prop="message">
            <el-input
              v-model="form.message"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入内容"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="执行sql备份" prop="sqlCommand">
            <el-input
              v-model="form.sqlCommand"
              placeholder="请输入执行sql备份"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="数据源id" prop="datasourceId">
            <el-input
              v-model="form.datasourceId"
              placeholder="请输入数据源id"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="数据连接名称" prop="datasourceName">
            <el-input
              v-model="form.datasourceName"
              placeholder="请输入数据连接名称"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="发布模式" prop="releaseMode">
            <el-radio-group v-model="form.releaseMode">
              <el-radio label="1">删除重建</el-radio>
              <el-radio label="2">增量发布</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="资产表id" prop="assetId">
            <el-input v-model="form.assetId" placeholder="请输入资产表id" />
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

  <!-- 发布模型记录详情对话框 -->
  <el-dialog
    :title="title"
    v-model="openDetail"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
  >
    <el-form ref="dpModelMaterializedRef" :model="form" label-width="80px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="模型编码" prop="modelName">
            <div>
              {{ form.modelName }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="模型名称" prop="modelAlias">
            <div>
              {{ form.modelAlias }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="模型表id" prop="modelId">
            <div>
              {{ form.modelId }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <qt-dict-tag
              :options="dp_template_build_log_build_status"
              :value="form.status"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="执行日志信息" prop="message">
            <div>
              {{ form.message }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="执行sql备份" prop="sqlCommand">
            <div>
              {{ form.sqlCommand }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="数据源id" prop="datasourceId">
            <div>
              {{ form.datasourceId }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="数据连接类型" prop="datasourceType">
            <div>
              {{ form.datasourceType }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="数据连接名称" prop="datasourceName">
            <div>
              {{ form.datasourceName }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="发布模式" prop="releaseMode">
            <el-tag v-if="form.releaseMode == '1'" type="danger"
              >删除重建</el-tag
            >
            <el-tag v-else-if="form.releaseMode == '2'" type="success"
              >增量发布</el-tag
            >
            <span v-else>{{ form.releaseMode }}</span>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="资产表id" prop="assetId">
            <div>
              {{ form.assetId }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">关 闭</el-button>
      </div>
    </template>
  </el-dialog>

  <materialization-dialog
    :title="title"
    :visible="Materialization"
    @update:dialogFormVisible="Materialization = $event"
    :ids="modelIds"
    @confirm="getList"
  />
</template>

<script setup name="ComponentOne">
import {
  listDpModelMaterialized,
  getDpModelMaterialized,
  delDpModelMaterialized,
  addDpModelMaterialized,
  updateDpModelMaterialized,
} from "@/api/dp/model/model";
import MaterializationDialog from "@/views/dm/materializedModel/publishDialog.vue";
const { proxy } = getCurrentInstance();
const { dp_template_build_log_build_status } = proxy.useDict(
  "dp_template_build_log_build_status"
);
const dpModelMaterializedList = ref([]);
const props = defineProps({
  row: { type: Object, default: () => ({}) },
  modelId: { type: [String, Number], default: null },
});

const open = ref(false);
const openDetail = ref(false);
const loading = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");

const data = reactive({
  dpModelMaterializedDetail: {},
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    modelName: null,
    modelAlias: null,
    modelId: null,
    status: null,
    message: null,
    sqlCommand: null,
    datasourceId: null,
    datasourceType: null,
    datasourceName: null,
    releaseMode: null,
    assetId: null,
    createTime: null,
  },
  rules: {},
});

const { queryParams, form, dpModelMaterializedDetail, rules } = toRefs(data);
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true,showOverflowTooltip: { effect: "light" }, },

    { label: "模型编码", prop: "modelName", width: 240, align: "left",showOverflowTooltip: { effect: "light" }, },
    {
      label: "模型名称",
      prop: "modelAlias",
      width: 240,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "描述",
      prop: "description",
      align: "left",
      width: 250,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "数据连接类型",
      prop: "datasourceType",
      width: 160,
    },
    {
      label: "数据连接名称",
      prop: "datasourceName",
      align: "left",
      width: 265,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "发布模式",
      prop: "releaseMode",
      width: 120,
      slot: "releaseMode",
    },
    {
      label: "执行日志信息",
      prop: "message",
      align: "left",
      width: 220,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "状态",
      prop: "status",
      width: 80,
      dict: "dp_template_build_log_build_status",
    },
    { label: "创建人", prop: "createBy", width: 120, align: "left" },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      width: 160,
      date: true,
    },
  ],
  func: listWrapper,
  params: {},
});
function listWrapper(params) {
  const p = { ...params, modelId: modelId.value };
  return listDpModelMaterialized(p);
}
const route = useRoute();
const modelId = ref(props.modelId ?? route.query.id ?? 1);
watch(
  () => [props.modelId, route.query.id],
  ([pId, rId]) => {
    modelId.value = pId ?? rId ?? 1;
    getList();
  },
  { immediate: true }
);
const Materialization = ref(false);

/** 查询发布模型记录列表 */
function getList() {
  tableRef.value?.getList();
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
    modelName: null,
    modelAlias: null,
    modelId: null,
    status: null,
    message: null,
    sqlCommand: null,
    datasourceId: null,
    datasourceType: null,
    datasourceName: null,
    releaseMode: null,
    assetId: null,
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
  proxy.resetForm("dpModelMaterializedRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  tableStore.params.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  tableStore.params.pageNum = 1;
  getList();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

// 排序由 qt-table 内部处理并写入 params
let modelIds = [];
/** 发布按钮操作 */
function handleMaterialization() {
  Materialization.value = true;
  title.value = "发布模型";
  console.log("🚀 ~ handleMaterialization ~ modelId:", modelId);

  modelIds = [modelId.value];
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value;
  getDpModelMaterialized(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改发布模型记录";
  });
}

/** 详情按钮操作 */
function handleDetail(row) {
  reset();
  const _id = row.id || ids.value;
  getDpModelMaterialized(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = "发布模型记录详情";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["dpModelMaterializedRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateDpModelMaterialized(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            getList();
          })
          .catch((error) => {});
      } else {
        addDpModelMaterialized(form.value)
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

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm('是否确认删除发布模型记录编号为"' + _ids + '"的数据项？')
    .then(function () {
      return delDpModelMaterialized(_ids);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download(
    "dp/model/export",
    {
      ...queryParams.value,
    },
    `dpModelMaterialized_${new Date().getTime()}.xlsx`
  );
}

getList();
</script>
