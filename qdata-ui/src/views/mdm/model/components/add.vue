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
  <!-- 实体模型添加/编辑对话框 -->
  <el-dialog
      v-model="visibleDialog"
      draggable
      class="large-dialog"
      destroy-on-close
      @close="reset"
      :append-to="$refs['app-container']"
  >
    <template #header="{ close, titleId, titleClass }">
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ title }}
      </span>
    </template>

    <!-- 基础信息表单 -->
    <el-form
        ref="dpModelRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        @submit.prevent
        class="column-form"
    >
      <div class="h2-title row-full section-title section-title-basic">
        基础信息
      </div>

      <el-form-item label="所属类目" prop="catCode">
        <el-tree-select
            filterable
            v-model="form.catCode"
            :data="deptOptions"
            :props="{ value: 'code', label: 'name', children: 'children' }"
            value-key="ID"
            placeholder="请选择所属类目"
            check-strictly
            @change="handleCatChange"
        />
      </el-form-item>

      <el-form-item label="实体模型名称" prop="name">
        <el-input
            v-model="form.name"
            placeholder="请输入实体模型名称"
            maxlength="50个字符"
            @blur="trimNameSpace"
        />
      </el-form-item>

      <el-form-item label="实体模型编码" prop="code">
        <el-input
            v-model="form.code"
            placeholder="仅允许字母、数字、下划线"
            maxlength="50个字符"
            @change="handleCodeChange"
        />
      </el-form-item>

      <el-form-item label="表英文名" prop="tableName" class="hidden-field">
        <el-input v-model="form.tableName" placeholder="请输入表英文名" />
      </el-form-item>

      <el-form-item label="状态" prop="status">
        <el-select v-model="form.status" placeholder="请选择状态" disabled>
          <el-option
              v-for="dict in mdm_model_status"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
            v-model="form.description"
            type="textarea"
            maxlength="500个字符"
            show-word-limit
            placeholder="请输入描述"
        />
      </el-form-item>
    </el-form>

    <div class="h2-title row-full section-title section-title-preset">
      系统预置字段
    </div>
    <el-table
        :data="presetTableData"
        v-loading="presetLoading"
        stripe
        class="full-width-table"
        @sort-change="handleSortChange"
    >
      <el-table-column label="编号" prop="index" align="left" width="60">
        <template #default="scope">
          {{ scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="中文名" prop="cnName" align="left">
        <template #default="{ row }">
          <span class="text-ellipsis">{{ row.cnName }}</span>
        </template>
      </el-table-column>

      <el-table-column label="英文名" prop="engName" align="left">
        <template #default="{ row }">
          <span class="text-ellipsis">{{ row.engName }}</span>
        </template>
      </el-table-column>

      <el-table-column
          label="类型"
          prop="columnType"
          align="center"
          width="100"
      >
        <template #default="{ row }">
          <span class="text-ellipsis">{{ row.columnType }}</span>
        </template>
      </el-table-column>

      <el-table-column
          label="长度"
          prop="columnLength"
          align="center"
          width="80"
      >
        <template #default="{ row }">
          <span class="text-ellipsis">{{ row.columnLength }}</span>
        </template>
      </el-table-column>

      <el-table-column
          label="必填"
          prop="nullableFlag"
          align="center"
          width="80"
      >
        <template #default="{ row }">
          <qt-dict-tag :options="sys_is_or_not" :value="row.nullableFlag" />
        </template>
      </el-table-column>

      <el-table-column label="是否主键" prop="pkFlag" align="center" width="80">
        <template #default="{ row }">
          <qt-dict-tag :options="sys_is_or_not" :value="row.pkFlag" />
        </template>
      </el-table-column>
      <el-table-column label="说明" align="center" width="200">
        <template #default="{ row }">
          <span class="text-ellipsis">{{
              row.description || "系统内置，不可修改/删除"
            }}</span>
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg">
          <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
          <p>暂无记录</p>
        </div>
      </template>
    </el-table>

    <!-- 业务字段配置区域 -->
    <div class="h2-title row-full section-title section-title-business">
      业务字段配置
    </div>
    <!-- 删除无效prop="columnList"的el-form-item，直接放按钮 -->
    <el-button
        class="add-button"
        type="primary"
        plain
        @click="handleAdd"
        size="small"
        @mousedown="(e) => e.preventDefault()"
    >
      <i class="iconfont-mini icon-xinzeng mr5"></i>新增
    </el-button>

    <!-- 业务字段表格 -->
    <el-table :data="tableData" stripe class="full-width-table">
      <el-table-column label="中文名" prop="cnName" align="left">
        <template #default="{ row }">
          <span class="text-ellipsis">{{ row.cnName }}</span>
        </template>
      </el-table-column>
      <el-table-column label="英文名" prop="engName" align="left">
        <template #default="{ row }">
          <span class="text-ellipsis">{{ row.engName }}</span>
        </template>
      </el-table-column>
      <el-table-column
          label="类型"
          prop="columnType"
          align="center"
          width="100"
      >
        <template #default="{ row }">
          <span class="text-ellipsis">{{ row.columnType }}</span>
        </template>
      </el-table-column>
      <el-table-column
          label="长度"
          prop="columnLength"
          align="center"
          width="80"
      >
        <template #default="{ row }">
          <span class="text-ellipsis">{{ row.columnLength }}</span>
        </template>
      </el-table-column>
      <el-table-column
          label="必填"
          prop="nullableFlag"
          align="center"
          width="80"
      >
        <template #default="{ row }">
          <qt-dict-tag :options="sys_is_or_not" :value="row.nullableFlag" />
        </template>
      </el-table-column>
      <el-table-column label="是否主键" prop="pkFlag" align="center" width="80">
        <template #default="{ row }">
          <qt-dict-tag :options="sys_is_or_not" :value="row.pkFlag" />
        </template>
      </el-table-column>
      <el-table-column
          label="标准数据元"
          prop="dataElemId"
          align="center"
          width="120"
      >
        <template #default="{ row }">
          <span>{{ row.dataElemName || "-" }}</span>
        </template>
      </el-table-column>
      <el-table-column label="编码规则" align="left">
        <template #default="{ row }">
          <qt-dict-tag
              v-if="String(row.codeFlag) === '1'"
              :options="mdm_model_column_code_gen_type"
              :value="row.codeGenType"
          />
          <qt-dict-tag v-else type="info">禁用</qt-dict-tag>
        </template>
      </el-table-column>

      <!-- 操作列 -->
      <el-table-column label="操作" width="150" align="center" fixed="right">
        <template #default="{ row, $index }">
          <el-button
              link
              type="primary"
              icon="Edit"
              @click="editRow(row, $index)"
          >配置</el-button>
          <el-button link type="danger" icon="Delete" @click="deleteRow(row)"
          >删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg">
          <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
          <p>暂无记录</p>
        </div>
      </template>
    </el-table>
    <!-- 对话框底部按钮 -->
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button
            type="primary"
            :loading="submitLoading"
            @click="confirmDialog"
        >确认</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 字段添加/编辑子组件 -->
  <columnAdd
      :visible="addDialog"
      @update:dialogFormVisible="addDialog = $event"
      @confirm="handleFormSubmit"
      :deptOptions="deptOptions"
      :userList="userList"
      :deptList="deptList"
      :row="selectedRow"
      :data="form"
  />
</template>

<script setup>
const { proxy } = getCurrentInstance();
import columnAdd from "./columnAdd";

// 导入 API 接口
import { listCat } from "@/api/mdm/model/cat.js";
import { listPreset } from "@/api/mdm/model/preset.js";
import { addModel, updateModel, getModel } from "@/api/mdm/model/model.js";
import { ref, watch, computed } from "vue";

// 加载字典数据
const { mdm_model_status, sys_is_or_not, mdm_model_column_code_gen_type } =
    proxy.useDict(
        "mdm_model_status",
        "sys_is_or_not",
        "mdm_model_column_code_gen_type"
    );

// 定义组件的 props
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  column_type: { type: Array, default: () => [] },
  userList: { type: Array, default: () => [] },
  deptList: { type: Array, default: () => [] },
  dataList: { type: Object, default: () => {} },
  catCode: { type: String, default: "" },
  type: { type: String, default: "" },
});

// 定义组件的自定义事件
const emit = defineEmits(["update:visible", "confirm"]);

const getDefaultForm = () => ({
  id: undefined,
  name: "",
  code: "",
  catCode: props.catCode || "",
  catId: undefined,
  description: "",
  status: "1",
  tableName: "",
});

const isPresetField = (col) => col.presetFlag === "1" || col.presetFlag === 1;
const isBusinessField = (col) => col.presetFlag === "0" || col.presetFlag === 0;

const removeId = (obj) => {
  const { id, ...rest } = obj;
  return rest;
};

const buildColumnList = (data, presetFlag) =>
    data.map((item) => ({
      ...removeId(item),
      presetFlag,
    }));

// 响应式变量定义
let deptOptions = ref([]);
let tableData = ref([]);
let presetTableData = ref([]);
let presetLoading = ref(false);
let addDialog = ref(false);
let selectedRow = ref({});
const submitLoading = ref(false);
const dpModelRef = ref(null);

// 初始化函数（新增等待预置接口加载完成，修复异步空数据问题）
const init = async (id) => {
  fetchDeptTree();
  form.value = getDefaultForm();
  dpModelRef.value?.clearValidate();
  if (id) {
    try {
      const response = await getModel(id);
      const data = response.data;
      Object.assign(form.value, data);
      // 分离预置、业务字段
      if (data.columnList && data.columnList.length > 0) {
        tableData.value = data.columnList.filter(isBusinessField);
        presetTableData.value = data.columnList
            .filter(isPresetField)
            .sort((a, b) => a.id - b.id);
      } else {
        tableData.value = [];
        presetTableData.value = [];
      }
    } catch (error) {
      console.error("获取详情失败:", error);
    }
  } else {
    // 新增：等待预置接口请求完毕再退出init
    await fetchPresetData();
    tableData.value = [];
  }
};

// 表单数据对象
const form = ref(getDefaultForm());

// 监听弹窗关闭重置
watch(
    () => props.visible,
    (newVal) => {
      if (!newVal) {
        reset();
      }
    }
);

// 预置表格排序
const handleSortChange = ({ prop, order }) => {
  if (prop === "id") {
    if (order === "ascending") {
      presetTableData.value.sort((a, b) => a.id - b.id);
    } else if (order === "descending") {
      presetTableData.value.sort((a, b) => b.id - a.id);
    }
  }
};

// 获取预置字段（返回Promise，支持await）
const fetchPresetData = async () => {
  presetLoading.value = true;
  try {
    const response = await listPreset({ pageNum: 1, pageSize: 1000 });
    let data = response.data?.rows || response.data || [];
    presetTableData.value = data.sort((a, b) => a.id - b.id);
  } catch (error) {
    presetTableData.value = [];
  } finally {
    presetLoading.value = false;
  }
};

// 对外暴露init
defineExpose({ init });

// 编码同步表名
const handleCodeChange = (newVal) => {
  form.value.tableName = newVal || "";
};

// 加载类目树
const fetchDeptTree = () => {
  listCat({ validFlag: true }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
  });
};

// 根据code查找树节点
const findNodeByCode = (nodes, code) => {
  for (let node of nodes) {
    if (node.code === code) return node;
    if (node.children?.length) {
      const childRes = findNodeByCode(node.children, code);
      if (childRes) return childRes;
    }
  }
  return null;
};

// 类目切换
const handleCatChange = (code) => {
  form.value.catId = findNodeByCode(deptOptions.value, code)?.id;
};

// 弹窗显隐计算属性
const visibleDialog = computed({
  get() { return props.visible; },
  set(val) { emit("update:visible", val); }
});

// 表单校验规则（不含columnList，已改为提交前置判断）
const rules = computed(() => {
  return {
    catCode: [
      { required: true, message: "所属类目不能为空", trigger: ["change", "submit"] }
    ],
    name: [
      { required: true, message: "实体模型名称不能为空", trigger: ["blur", "submit"] }
    ],
    code: [
      {
        required: true,
        message: "实体模型编码不能为空",
        trigger: ["blur", "submit"]
      },
      {
        pattern: /^[A-Za-z0-9_]+$/,
        message: "实体模型编码仅允许字母、数字、下划线",
        trigger: ["blur", "submit"]
      }
    ],
    status: [
      { required: true, message: "状态不能为空", trigger: ["change", "submit"] }
    ]
  };
});

// 名称自动去首尾空格
const trimNameSpace = () => {
  form.value.name = form.value.name.trim();
};

// 子组件新增/编辑字段回调
function handleFormSubmit(formData) {
  if (formData.index !== undefined && formData.index !== null) {
    tableData.value[formData.index] = { ...formData };
  } else {
    tableData.value.push({ ...formData });
  }
  addDialog.value = false;
}

// 新增业务字段弹窗
function handleAdd() {
  selectedRow.value = {};
  addDialog.value = true;
}

// 编辑业务字段
const editRow = (row, i) => {
  selectedRow.value = { ...row, index: i };
  addDialog.value = true;
};

// 删除业务字段
const deleteRow = (row) => {
  const idx = tableData.value.indexOf(row);
  if (idx > -1) tableData.value.splice(idx, 1);
};

// 重置弹窗全部数据
const reset = () => {
  form.value = getDefaultForm();
  tableData.value = [];
  presetTableData.value = [];
  if (dpModelRef.value) {
    dpModelRef.value.resetFields();
    dpModelRef.value.clearValidate();
  }
};

// 关闭弹窗
const closeDialog = () => {
  emit("update:visible", false);
};

// 【核心修复】提交函数，先判断字段再走表单校验，无嵌套异步回调
const confirmDialog = async () => {
  // 第一步：优先校验预置+业务字段是否全部为空
  const presetData = presetTableData.value || [];
  const businessData = tableData.value || [];
  if (presetData.length === 0 && businessData.length === 0) {
    proxy.$message.warning("操作失败，请添加属性字段");
    return;
  }

  if (!dpModelRef.value) return;
  // 第二步：基础表单同步校验
  await dpModelRef.value.validate(async (valid) => {
    if (!valid) return;

    const catId = findNodeByCode(deptOptions.value, form.value.catCode)?.id ?? form.value.catId;
    if (catId == null) {
      proxy.$message.warning("请从类目列表中选择所属类目");
      return;
    }

    submitLoading.value = true;
    try {
      const columnList = [...buildColumnList(presetData, "1"), ...buildColumnList(businessData, "0")];
      form.value.tableName = form.value.code || "";
      const submitData = { ...form.value, catId, columnList };
      let res;
      if (!form.value.id) {
        res = await addModel(submitData);
      } else {
        res = await updateModel(submitData);
      }
      if (res.code === 200) {
        emit("confirm", res);
        closeDialog();
      }
    } finally {
      submitLoading.value = false;
    }
  });
};
</script>

<style scoped>
.section-title-basic {
  margin: 0;
}

.section-title-preset {
  margin: 15px 0 15px 0;
}

.section-title-business {
  margin: 15px 0 15px 0;
}

.hidden-field {
  display: none;
}

.add-button {
  margin-bottom: 15px;
}

.full-width-table {
  width: 100%;
}
</style>
