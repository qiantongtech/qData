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
  <!-- 表输出 -->
  <el-dialog
    v-model="visibleDialog"
    :draggable="true"
    :title="form.taskParams.typeName"
    showCancelButton
    :show-close="false"
    class="medium-dialog"
    destroy-on-close
  >
    <el-form
      ref="dpModelRefs"
      :model="form"
      label-width="110px"
      @submit.prevent
      v-loading="loading"
      :disabled="info"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="节点名称"
            prop="name"
            :rules="[
              { required: true, message: '请输入节点名称', trigger: 'change' },
              {
                pattern: /^(?!\s+$)/,
                message: '节点名称不能为空格',
                trigger: 'change',
              },
            ]"
          >
            <el-input
              v-if="!info"
              v-model="form.name"
              placeholder="请输入节点名称"
              maxlength="50个字符"
            />
            <div v-else class="form-readonly">{{ form.name }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类型" prop="typeName">
            <el-select
              v-if="!info"
              v-model="form.taskParams.typeName"
              placeholder="请输入类型"
              filterable
              disabled
            >
              <el-option
                v-for="dict in typeList"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              ></el-option>
            </el-select>
            <div v-else class="form-readonly">
              {{ form.taskParams.typeName }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述" prop="description">
            <el-input
              v-if="!info"
              v-model="form.description"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入描述"
            />
            <div v-else class="form-readonly">
              {{ form.description || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="目标数据连接"
            prop="taskParams.writerDatasource.datasourceId"
            :rules="[
              {
                required: true,
                message: '请选择目标数据连接',
                trigger: 'change',
              },
            ]"
          >
            <DatasourceList
              v-if="!info"
              v-model="form.taskParams.writerDatasource.datasourceId"
              list-api="dpp"
              project
              datasource-type="RabbitMQ"
              placeholder="请选择目标数据连接"
              @change="handleDatasourceChange"
              :params="{ allowOperate: 0 }"
              :flag="'dppIntegratioTaskOut' + $attrs.sourceFlag"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item
            label="数据连接类型"
            prop="taskParams.writerDatasource.datasourceType"
          >
            <el-input
              v-if="!info"
              v-model="form.taskParams.writerDatasource.datasourceType"
              placeholder="请输入数据连接类型"
              disabled
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.writerDatasource.datasourceType || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="数据连接实例"
            prop="taskParams.writerDatasource.dbname"
          >
            <el-input
              v-if="!info"
              v-model="form.taskParams.writerDatasource.dbname"
              placeholder="请输入数据连接实例"
              disabled
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.writerDatasource.dbname || "-" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item
            label="主题名称"
            prop="taskParams.topic"
            :rules="[
              {
                required: true,
                message: '请输入主题名称',
                trigger: 'change',
              },
              {
                pattern: /^(?!\s+$)/,
                message: '主题名称不能为空格',
                trigger: 'change',
              },
            ]"
          >
            <el-input
              v-if="!info"
              v-model="form.taskParams.topic"
              placeholder="请输入主题名称"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.topic || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item
            label="配置参数"
            prop="taskParams.config"
            :rules="configRules"
          >
            <el-input
              v-if="!info"
              v-model="form.taskParams.config"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder='例如: {"group.id"&colon;"demo_test"}'
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.config || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <div class="h2-title mb15">属性字段</div>
      <el-table
        stripe
        height="240px"
        v-loading="loadingList"
        :data="tableFields"
        ref="multipleTableRef"
        @selection-change="handleSelectionChange"
      >
        <el-table-column v-if="!info" type="selection" width="55" />
        <el-table-column label="序号" type="index" width="80" align="left">
          <template #default="scope">
            <span>{{ scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="字段名称"
          align="left"
          prop="columnName"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.columnName || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="字段类型" align="left" prop="columnType">
          <template #default="scope">
            {{ scope.row.columnType || "-" }}
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table>
      <div class="h2-title mb15 mt15">输出配置</div>
      <el-row :gutter="20">
        <el-col :span="12" class="hasMsg">
          <el-form-item label="单次写入数据" prop="taskParams.description">
            <el-input
              v-if="!info"
              v-model="form.taskParams.description"
              placeholder="请输入单次写入数据条数"
              type="number"
            >
              <template #append>条</template>
            </el-input>
            <div v-else class="form-readonly">
              {{
                form.taskParams.description
                  ? form.taskParams.description + "条"
                  : "-"
              }}
            </div>
            <span class="msg">
              <!--              <el-icon> <InfoFilled /> </el-icon>-->
              不输入默认值1000条</span
            >
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button
          type="primary"
          @click="saveData"
          v-if="!info"
          :loading="loading"
          >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>
<script setup name="OutputForm">
import DatasourceList from "@/components/QtDatasource/List.vue";

import { handleType2TaskParams } from "@/utils/dpp/opBase.js";
import { typeList } from "@/utils/graph.js";
import {
  getTablesByDataSourceId,
  getColumnByAssetId,
  getNodeUniqueKey,
} from "@/api/dpp/task/index.js";
const { proxy } = getCurrentInstance();
import useUserStore from "@/store/system/user.js";
import YourChildComponent from "../fieldMap.vue";
import { verifyEtlComponent } from "../../../../../../api/dpp/componentVerify/componentVerify.js";
const userStore = useUserStore();

const validateJson = (rule, value, callback) => {
  if (!value || value.trim() === "") {
    callback();
    return;
  }
  try {
    JSON.parse(value);
    callback();
  } catch (e) {
    callback(new Error("请输入合法的 JSON 格式"));
  }
};

const configRules = [
  {
    validator: validateJson,
    trigger: ["blur", "change"],
  },
];
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  taskType: { type: String, default: "SPARK" },
  taskExecuteType: { type: String, default: "BATCH" },
});
const emit = defineEmits(["update", "confirm"]);
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});

// 变量定义
let loading = ref(false);
let loadingList = ref(false);
let opens = ref(false);
let row = ref();
let TablesByDataSource = ref([]);
let ColumnByAssettab = ref([]);
let dpModelRefs = ref();
let form = ref({});
let loadingTables = ref(false);
const multipleTableRef = ref();
const columns = ref([]);

const childComponent = ref(null); // 表字段
const tableFields = ref([]); // 来源表格
const taskType = ref("");
const taskExecuteType = ref("");
// 获取数据源列表

// 获取表列表
const getTablesByDatasourceId = async (id) => {
  TablesByDataSource.value = await fetchData(
    getTablesByDataSourceId,
    { datasourceId: id },
    loadingTables
  );
};

// 获取列数据
const getColumnByAssetIdList = async (id) => {
  ColumnByAssettab.value = await fetchData(
    getColumnByAssetId,
    {
      id: form.value.taskParams.writerDatasource.datasourceId,
      tableName: form.value.taskParams.target_asset_id,
    },
    loadingList
  );
};

// 获取列数据
const getColumns = () => {
  return childComponent.value?.getColumns();
};

// 通用的获取数据的函数
const fetchData = async (requestFn, params, loadingState) => {
  try {
    loadingState.value = true;
    const response = await requestFn(params);
    return response.data;
  } finally {
    loadingState.value = false;
  }
};

// 处理数据源变化
const resetAndFetchTables = async (selectedDatasource) => {
  TablesByDataSource.value = [];
  ColumnByAssettab.value = [];
  let { datasourceType, datasourceConfig, ip, port, id } = selectedDatasource;
  let code = JSON.parse(datasourceConfig);
  form.value.taskParams.target_datasource_id = "";
  form.value.taskParams.writerDatasource = {
    datasourceType,
    datasourceConfig,
    ip,
    port,
    dbname: code.dbname,
    target_asset_id: id,
    datasourceId: id,
  };
  // RabbitMQ 输出不需要在选择数据源后再请求表列表
};

// 处理数据源变化
const handleDatasourceChange = (value, selectedDatasource) => {
  if (selectedDatasource) {
    resetAndFetchTables(selectedDatasource);
  }
};

// 处理表变化
const setTableName = (selectedDatasource) => {
  form.value.taskParams.target_table_name = selectedDatasource.tableName;
};

const handleChange = (value) => {
  const selectedDatasource = TablesByDataSource.value.find(
    (item) => item.tableName == value
  );
  if (selectedDatasource) {
    setTableName(selectedDatasource);
    ColumnByAssettab.value = [];
    getColumnByAssetIdList(selectedDatasource.id);
  }
};

const off = () => {
  proxy.resetForm("dpModelRefs");
  // 清空表格字段数据
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
};
// 保存数据
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    const valid = await dpModelRefs.value?.validate();
    if (!valid) return;
    if (!columns.value || columns.value.length === 0) {
      proxy.$modal?.msgWarning?.("请至少选择一个属性字段");
      return;
    }
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    // 没有 code 时生成唯一 code
    if (!form.value.code) {
      loading.value = true;
      try {
        const { data } = await getNodeUniqueKey({
          projectCode: userStore.projectCode || "133545087166112",
          projectId: userStore.projectId,
        });
        form.value.code = data;
      } finally {
        loading.value = false;
      }
    }

    const taskParams = form.value.taskParams || {};
    taskParams.type = "2";
    taskParams.tableFields = tableFields.value;
    taskParams.target_columns = columns.value;
    taskParams.columns = columns.value;
    taskParams.outputFields = tableFields.value;
    console.log("🚀 ~ saveData ~ form.value:", form.value);
    form.value.taskParams = { ...form.value.taskParams, ...taskParams };
    emit("confirm", form.value);
  } catch (error) {
    console.error("保存数据失败:", error);
    loading.value = false;
  } finally {
    loading.value = false;
  }
};

const closeDialog = () => {
  off();
  // 关闭对话框
  emit("update", false);
};

// 监听属性变化
function deepCopy(data) {
  if (data === undefined || data === null) {
    return {}; // 或者返回一个默认值
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {}; // 或者返回一个默认值
  }
}

// 处理数据源和列操作的共用函数
const handleDatasource = (datasource, assetId) => {
  if (datasource?.datasourceId) {
    // RabbitMQ 输出不需要根据数据源请求表列表
    // 如果需要处理 assetId，可以在此调用
    // getColumnByAssetIdList(assetId);
  } else {
    console.warn("无效的数据源信息", datasource);
  }
};
async function preselectRows() {
  const saved =
    form.value?.taskParams?.columns ||
    form.value?.taskParams?.target_columns ||
    form.value?.taskParams?.outputFields ||
    [];
  if (!Array.isArray(saved) || saved.length === 0) return;
  const names = new Set(saved.filter((n) => typeof n === "string"));
  if (!names.size) return;
  await nextTick();
  multipleTableRef.value?.clearSelection?.();
  tableFields.value.forEach((row) => {
    const rowName = row?.columnName || row?.name;
    if (rowName && names.has(rowName)) {
      multipleTableRef.value?.toggleRowSelection?.(row, true);
    }
  });
  columns.value = Array.from(names);
}
// 监听属性变化
watchEffect(() => {
  if (!props.visible) {
    off();
    return;
  } else {
    taskType.value = props.taskType;
    taskExecuteType.value = props.taskExecuteType;
  }

  form.value = deepCopy(props.currentNode?.data || {});

  const taskParams = form.value?.taskParams || {};
  tableFields.value = deepCopy(taskParams.inputFields);
  ColumnByAssettab.value = taskParams.toColumnsList || [];
  preselectRows();
});
handleDatasource(form.value?.taskParams.writerDatasource || "");

const handleSelectionChange = (val) => {
  columns.value = (val || [])
    .map((r) => r?.columnName || r?.name)
    .filter((n) => typeof n === "string");
};
</script>


<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}
</style>
