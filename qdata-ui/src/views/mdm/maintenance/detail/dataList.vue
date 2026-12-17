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
  <qt-wrap :columns="tableStore.columns" :tableRef="tableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }">
    <template #actions-data>
      <el-button type="primary" :disabled="!canMaintain" @click="handleAdd">
        <i class="iconfont-mini icon-xinzeng mr5"></i>新增
      </el-button>
      <el-button type="primary" plain :disabled="!canMaintain" @click="handleImport">
        <i class="iconfont-mini icon-daoru mr5"></i>导入
      </el-button>
      <el-button type="primary" plain :disabled="!canMaintain" @click="handleDedupe">
        <qt-svg-icon :iconClass="'mdm-cc'" className="svg-icon-mini" color="--el-color-primary" />
        查重
      </el-button>
    </template>

    <qt-table v-bind="tableStore" ref="tableRef">
      <template #status="{ row }">
        <el-switch v-model="row.STATUS" active-color="#13ce66" inactive-color="#ff4949" active-value="1"
          inactive-value="0" :disabled="!canMaintain" @click="(e) => handleToggleStatus(row)" />
      </template>
      <template #action="{ row }">
        <el-button link type="primary" icon="View" @click="handleDetail(row)">详情</el-button>
        <el-button link type="primary" icon="Edit" :disabled="!canMaintain || row.STATUS === '1'"
          @click="handleUpdate(row)">修改</el-button>
        <el-button link type="danger" icon="Delete" :disabled="!canMaintain || row.STATUS === '1'"
          @click="handleDelete(row)">删除</el-button>
      </template>
    </qt-table>
  </qt-wrap>

  <!-- 添加或修改主数据对话框 -->
  <Add v-model:visible="open" :title="title" :model-info="currentModel" :data-list="formData"
    :field-config="fieldConfig" @confirm="handleConfirm" />

  <!-- 主数据详情对话框 -->
  <el-dialog title="主数据详情" v-model="openDetail" width="800px" draggable>
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">
        主数据详情
      </span>
    </template>
    <el-form :model="detailForm" label-width="150px">
      <el-row :gutter="20">
        <el-col v-for="field in detailFields" :key="field.engName" :span="24">
          <el-form-item :label="field.cnName || field.engName">
            <div class="form-readonly">{{ formatFieldValue(detailForm, field) }}</div>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="openDetail = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="MaintenanceDataList">
import Add from "../components/add.vue";
import { listByModelId } from "@/api/mdm/model/column";
import { getModelData, deleteModelData, updateModelDataStatus } from "@/api/mdm/model/model";
import { ref, reactive, getCurrentInstance, watch, toRefs, computed } from "vue";

const { proxy } = getCurrentInstance();
const { mdm_model_maintain_type } = proxy.useDict("mdm_model_maintain_type");

const tableRef = ref(null);

const props = defineProps({
  modelId: {
    type: [String, Number],
    required: true,
  },
  canMaintain: {
    type: Boolean,
    default: false,
  },
  currentModel: {
    type: Object,
    default: () => ({}),
  },
});

const emit = defineEmits(["refresh"]);

const open = ref(false);
const openDetail = ref(false);
const title = ref("");
const formData = ref({});
const fieldConfig = ref([]); // 字段配置

const data = reactive({
  detailForm: {},
});

const { detailForm } = toRefs(data);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "MDM_ID",
      defaultSort: { prop: "UPDATE_TIME", order: "descending" },
    },
  },
  columns: [
    { label: "序号", type: "index", width: 60, align: "center" },
    {
      label: "状态",
      prop: "STATUS",
      width: 100,
      align: "center",
      slot: "status",
    },
    {
      label: "更新时间",
      prop: "UPDATE_TIME",
      width: 180,
      sortable: true,
      date: true,
    },
    {
      label: "操作",
      width: 200,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listModelDataWrapper,
  params: {
    modelId: props.modelId,
  },
});

/** 新增按钮操作 */
function handleAdd() {
  if (!props.canMaintain) {
    proxy.$modal.msgWarning("当前模型未发布，无法新增数据");
    return;
  }
  formData.value = {};
  open.value = true;
  title.value = `新增${props.currentModel?.name || ""}数据`;
}

/** 修改按钮操作 */
function handleUpdate(row) {
  if (!props.canMaintain) {
    proxy.$modal.msgWarning("当前模型未发布，无法修改数据");
    return;
  }
  // 过滤掉后端返回的_dictLabel显示字段，只保留原始数据
  const cleanData = {};
  Object.keys(row).forEach(key => {
    if (!key.endsWith('_dictLabel')) {
      cleanData[key] = row[key];
    }
  });
  formData.value = cleanData;
  open.value = true;
  title.value = `修改${props.currentModel?.name || ""}数据`;
}

/** 确认提交按钮操作 */
function handleConfirm() {
  handleQuery();
  emit("refresh");
}

/** 详情按钮操作 */
function handleDetail(row) {
  // 直接使用行数据
  detailForm.value = { ...row };
  openDetail.value = true;
}

/** 删除按钮操作 */
function handleDelete(row) {
  if (!props.canMaintain) {
    proxy.$modal.msgWarning("当前模型未发布，无法删除数据");
    return;
  }
  if (row.STATUS === '1') {
    proxy.$modal.msgWarning("数据已启用，请先停用后再删除");
    return;
  }
  proxy.$modal
    .confirm('是否确认删除该数据项？')
    .then(function () {
      return deleteModelData(props.modelId, row.MDM_ID);
    })
    .then(() => {
      handleQuery();
      emit("refresh");
      proxy.$modal.msgSuccess("删除成功");
    }).catch((err) => {
      console.error('删除失败:', err);
    });
}

/** 停用/启用滑块操作 */
function handleToggleStatus(row) {
  if (!props.canMaintain) {
    proxy.$modal.msgWarning("当前模型未发布，无法操作数据");
    return;
  }
  const text = row.STATUS === '1' ? '启用' : '停用';
  proxy.$modal
    .confirm('是否确认' + text + '该数据项？')
    .then(function () {
      return updateModelDataStatus(props.modelId, row.MDM_ID, row.STATUS);
    })
    .then(() => {
      handleQuery();
      proxy.$modal.msgSuccess(text + "成功");
    })
    .catch(function (err) {
      console.error(text + '失败:', err);
      row.STATUS = row.STATUS === '1' ? '0' : '1';
    });
}

/** 搜索按钮操作 */
function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

/** 导入按钮操作 */
function handleImport() {
  proxy.$modal.msgWarning("功能正在开发中");
}

/** 查重按钮操作 */
function handleDedupe() {
  proxy.$modal.msgWarning("功能正在开发中");
}

/** 获取动态字段配置 */
function fetchDynamicFields() {
  return listByModelId(props.modelId).then((response) => {
    const fields = response.data || [];

    // 保存字段配置供表单使用
    fieldConfig.value = fields;

    // 根据返回的字段配置动态生成表格列
    const dynamicColumns = buildColumnsFromFields(fields);

    // 保留序号列和操作列，替换中间的动态字段列
    tableStore.columns = [
      { label: "编号", type: "MDM_ID", width: 60, align: "center" },
      ...dynamicColumns,
      {
        label: "状态",
        prop: "STATUS",
        width: 100,
        align: "center",
        slot: "status",
      },
      {
        label: "数据来源",
        prop: "DATA_SOURCE",
        width: 120,
        align: "center",
        dict: "mdm_model_maintain_type",
      },
      {
        label: "更新时间",
        prop: "UPDATE_TIME",
        width: 180,
        sortable: true,
        date: true,
      },
      {
        label: "备注",
        prop: "REMARK",
        width: 200,
        showOverflowTooltip: { effect: "light" },
      },
      {
        label: "操作",
        width: 250,
        align: "center",
        fixed: "right",
        slot: "action",
      },
    ];

    console.log('动态字段加载成功，共', fields.length, '个字段');
  }).catch((error) => {
    console.error('获取字段配置失败:', error);
    // 失败时使用默认配置
    proxy.$modal.msgError('获取字段配置失败');
  });
}

/** 根据字段配置构建表格列 */
function buildColumnsFromFields(fields) {
  return fields
    .filter(field => field.validFlag === true) // 只显示有效字段
    .filter(field => field.presetFlag !== '1') // 排除预制字段
    .sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0)) // 按排序号排序
    .map(field => ({
      label: field.cnName || field.engName,
      // 有数据元ID的字段，后端已返回_dictLabel，直接用它显示
      prop: field.dataElemId ? field.engName + '_dictLabel' : field.engName,
      minWidth: 150,
      align: "left",
      showOverflowTooltip: { effect: "light" },
      date: field.columnType === 'DATE' || field.columnType === 'TIMESTAMP' || field.columnType === 'DATETIME',
    }));
}

/** 获取详情展示的字段列表 */
const detailFields = computed(() => {
  const list = (fieldConfig.value || [])
    .filter(field => field.validFlag === true)
    .sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0));
  // 在最后追加"状态"字段（格式化显示启用/停用）
  return list;
});

/** 格式化字段值 */
function formatFieldValue(row, field) {
  // 优先使用后端返回的_dictLabel（数据元字典已由后端解析）
  if (field.dataElemId && row[field.engName + '_dictLabel']) {
    return row[field.engName + '_dictLabel'];
  }

  const value = row[field.engName];

  if (value === null || value === undefined || value === '') {
    return '-';
  }

  // 预置字段特殊格式化
  if (field.engName === 'STATUS') {
    return value === '1' ? '启用' : '停用';
  }
  if (field.engName === 'DATA_SOURCE') {
    if (mdm_model_maintain_type.value && mdm_model_maintain_type.value.length > 0) {
      const dict = mdm_model_maintain_type.value.find(item => item.value === value);
      if (dict) return dict.label;
    }
  }

  // 如果是字典字段，解析字典标签
  if (field.dictType && mdm_model_maintain_type.value && mdm_model_maintain_type.value.length > 0) {
    const dict = mdm_model_maintain_type.value.find(item => item.value === value);
    if (dict) {
      return dict.label;
    }
  }

  // 如果是日期类型，格式化显示
  if (isDateField(field) && value) {
    return proxy.parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
  }

  return value;
}

/** 判断字段类型 */
function isDateField(field) {
  const type = field.columnType?.toLowerCase();
  return type?.includes('date') || type?.includes('time');
}

/** 包装查询函数，适配qt-table */
function listModelDataWrapper(params) {
  const { pageNum, pageSize, ...otherParams } = params;
  return getModelData(props.modelId, {
    pageNum: pageNum || 1,
    pageSize: pageSize || 10,
    ...otherParams
  });
}

// 监听modelId变化，重新加载数据
watch(
  () => props.modelId,
  (newVal) => {
    if (newVal) {
      tableStore.params.modelId = newVal;
      // 先获取动态字段配置，再加载数据
      fetchDynamicFields().then(() => {
        handleQuery();
      });
    }
  },
  { immediate: true }
);
</script>

<style scoped lang="scss"></style>
