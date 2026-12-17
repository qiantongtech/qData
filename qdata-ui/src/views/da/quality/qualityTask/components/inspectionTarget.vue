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
  <!-- 稽查对象信息 新增修改弹窗 第二步 -->
  <el-dialog
    v-model="dialogVisible"
    draggable
    class="dialog"
    :title="dialogTitle"
    destroy-on-close
    width="800px"
    :append-to="$refs['app-container']"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="formRules"
      label-width="120px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="稽查对象名称" prop="name">
            <el-input
              v-if="!isDetail"
              v-model="form.name"
              placeholder="请输入稽查对象名称"
              maxlength="50个字符"
              @blur="trimName"
            />
            <div v-else class="form-readonly">{{ form.name }}</div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="源数据库连接" prop="datasourceId">
            <DatasourceList
              v-if="!isDetail"
              v-model="form.datasourceId"
              placeholder="请选择源数据库连接"
              filterable
              @change="onDatasourceChange"
              flag="daQuality"
            />

            <div v-else class="form-readonly">
              {{ form.datasourceName || form.datasourceId }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="数据连接类型">
            <el-input
              v-if="!isDetail"
              v-model="form.datasourceType"
              disabled
              placeholder="数据连接类型"
            />
            <div v-else class="form-readonly">{{ form.datasourceType }}</div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="数据连接实例">
            <el-input
              v-if="!isDetail"
              v-model="form.dbname"
              disabled
              placeholder="数据连接实例"
            />
            <div v-else class="form-readonly">{{ form.dbname }}</div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="选择表" prop="tableName">
            <el-select
              v-if="!isDetail"
              v-model="form.tableName"
              filterable
              remote
              :remote-method="remoteSearchTables"
              :loading="tableLoading"
              @visible-change="handleTableSelectVisible"
              placeholder="选择表"
              @change="onTableChange"
            >
              <el-option
                v-for="item in tableOptions"
                :key="item.tableName"
                :label="item.tableName"
                :value="item.tableName"
              />
            </el-select>
            <div v-else class="form-readonly">{{ form.tableName }}</div>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">{{
          isDetail ? "关闭" : "取消"
        }}</el-button>
        <el-button v-if="!isDetail" type="primary" @click="saveData"
          >确定</el-button
        >
      </div>
    </template>
  </el-dialog>

  <el-dialog
    title="Cron表达式生成器"
    v-model="cronDialogVisible"
    :append-to="$refs['app-container']"
    destroy-on-close
  >
    <crontab
      ref="crontabRef"
      :expression="expression"
      @hide="cronDialogVisible = false"
      @fill="crontabFill"
    />
  </el-dialog>
</template>

<script setup>
import { ref, defineProps, defineEmits, getCurrentInstance } from "vue";
import Crontab from "@/components/QtCrontab/index.vue";
import {
  getTablesByDataSourceId,
  getColumnByAssetId,
} from "@/api/dpp/task/index.js";
import { getDaDatasourceList } from "@/api/dp/model/model";
import DatasourceList from '@/components/QtDatasource/List.vue'
import { getDatasourceData, getAvailableDatasource } from '@/components/QtDatasource/utils.js';

const emit = defineEmits(["confirm"]);
const { proxy } = getCurrentInstance();

const props = defineProps({
  title: { type: String, default: "表单标题" },
});

const dialogVisible = ref(false);
const cronDialogVisible = ref(false);
const isDetail = ref(false);

const formRef = ref();
const form = ref({});
const defaultForm = {
  name: "",
  datasourceId: "",
  datasourceType: "",
  datasourceName: "",
  datasourceConfig: "",
  ip: "",
  port: "",
  tableName: "",
  columnComment: "",
};

const resetForm = () => {
  Object.assign(form.value, JSON.parse(JSON.stringify(defaultForm)));
  tableOptions.value = [];
  columnList.value = [];
  formRef.value?.resetFields();
};

const formRules = {
  name: [
    { required: true, message: "请输入稽查对象名称", trigger: "blur" },
    {
      validator: (rule, value, callback) => {
        if (value && value.trim() === "") {
          callback(new Error("请输入稽查对象名称"));
        } else {
          callback();
        }
      },
      trigger: "blur"
    }
  ],
  datasourceId: [
    { required: true, message: "请选择源数据库连接", trigger: "change" },
  ],
  tableName: [{ required: true, message: "请选择表", trigger: "change" }],
};

function crontabFill(value) {
  form.value.cronExpression = value;
}

const datasourceOptions = ref([]);
const tableOptions = ref([]);
const tableLoading = ref(false);
const columnList = ref([]);

const loadDatasourceOptions = async () => {
  try {
    const data = await getDatasourceData();
    datasourceOptions.value = getAvailableDatasource(data, "daQuality");
  } catch (error) {
    console.error("获取数据源失败:", error);
  }
};

const onDatasourceChange = async (id,selected) => {
  if (selected) {
    form.value.datasourceType = selected.datasourceType;
    form.value.datasourceName = selected.datasourceName;
    form.value.datasourceConfig = selected.datasourceConfig;
    let safeJson = JSON.parse(selected.datasourceConfig);
    form.value.dbname = safeJson.dbname;

    console.log("🚀 ~ onDatasourceChange ~ selected:", selected);
  }
  form.value.tableName = "";
  tableOptions.value = [];
  await remoteSearchTables("");
};

const onTableChange = async (val) => {
  const selectedTable = tableOptions.value.find(
    (item) => item.tableName == val
  );
  if (selectedTable) {
    form.value.columnComment = selectedTable?.tableComment; // 保存中文名
    if (!form.value.name) {
      form.value.name = selectedTable?.tableComment;
    }
  } else {
    form.value.columnComment = "";
  }
};

const remoteSearchTables = async (query) => {
  tableLoading.value = true;
  if (!form.value.datasourceId) {
    tableOptions.value = [];
    tableLoading.value = false;
    return;
  }
  const res = await getTablesByDataSourceId({
    datasourceId: form.value.datasourceId,
    tableName: query,
  });
  tableOptions.value = res?.data || [];
  tableLoading.value = false;
};

const handleTableSelectVisible = (visible) => {
  if (visible) {
    remoteSearchTables("");
  }
};
let mode = ref();
const dialogTitle = ref("");
const openDialog = async (record, index, detail = false) => {
  mode.value = index;
  isDetail.value = detail;
  console.log("🚀 ~ openDialog ~ mode.value:", mode.value);
  if (isDetail.value) {
    dialogTitle.value = "稽查对象详情";
  } else {
    dialogTitle.value = mode.value ? "修改稽查对象" : "新增稽查对象";
  }
  await loadDatasourceOptions();
  resetForm();
  dialogVisible.value = true;

  if (record) {
    const temp = JSON.parse(JSON.stringify(record));
    Object.assign(form.value, temp);
    if (temp.datasourceId && !isDetail.value) {
      form.value.datasourceId = temp.datasourceId;
      await remoteSearchTables("");
    }
    // If detail, we might want to ensure datasourceName is available
    if (isDetail.value && temp.datasourceId && !temp.datasourceName) {
      const ds = datasourceOptions.value.find((d) => d.id == temp.datasourceId);
      if (ds) form.value.datasourceName = ds.datasourceName;
    }

    if (temp.tableName && !isDetail.value) {
      await onTableChange(temp.tableName);
    }
  }
};

const saveData = () => {
  trimName();
  formRef.value.validate((valid) => {
    if (valid) {
      emit("confirm", JSON.parse(JSON.stringify(form.value)), mode.value);
    }
  });
};

function trimName() {
  if (typeof form.value.name === "string") {
    form.value.name = form.value.name.trim();
  }
}

const closeDialog = () => {
  dialogVisible.value = false;
  resetForm();
};

defineExpose({ openDialog, closeDialog });
</script>

<style scoped lang="less">
.dialog-footer {
  text-align: right;
}
.form-readonly {
  min-height: 32px;
  line-height: 32px;
  background-color: #f5f7fa;
  padding: 0 15px;
  border-radius: 4px;
  color: #606266;
  border: 1px solid #dcdfe6;
}
</style>
