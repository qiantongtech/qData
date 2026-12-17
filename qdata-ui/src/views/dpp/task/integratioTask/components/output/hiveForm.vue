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
  <!-- hive输出-->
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
              datasource-type="Hive"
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
            label="选择表"
            prop="taskParams.target_asset_id"
            :rules="[
              { required: true, message: '请选择表', trigger: 'change' },
            ]"
          >
            <el-select
              v-if="!info"
              v-model="form.taskParams.target_asset_id"
              placeholder="选择表"
              @change="handleChange"
              filterable
              remote
              :remote-method="remoteSearchTables"
              :loading="loadingTables"
              @visible-change="handleTableSelectVisible"
            >
              <el-option
                v-for="item in TablesByDataSource"
                :key="item.tableName"
                :label="item.tableName"
                :value="item.tableName"
              />
            </el-select>
            <div v-else class="form-readonly">
              {{ form.taskParams.target_asset_id || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="where条件" prop="where">
            <el-input
              v-if="!info"
              v-model="form.taskParams.where"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入where条件"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.where || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <div class="h2-title mb15">字段映射</div>

      <div style="margin-top: calc(0px - var(--qt-space-5))">
        <YourChildComponent
          ref="childComponent"
          :tableFields="tableFields"
          :toColumnsList="ColumnByAssettab"
          v-loading="loadingList"
          :info="info"
        />
      </div>
      <div class="h2-title mb15 mt15">输出配置</div>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="前置SQL" prop="preSql">
            <el-input
              v-if="!info"
              v-model="form.preSql"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入前置SQL"
            />
            <div v-else class="form-readonly">{{ form.preSql || "-" }}</div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="写入模式"
            prop="taskParams.writeModeType"
            :rules="[
              {
                required: true,
                message: '请选择写入模式',
                trigger: 'change',
              },
            ]"
          >
            <el-radio-group
              v-if="!info"
              v-model="form.taskParams.writeModeType"
            >
              <el-radio :value="2">追加</el-radio>
              <el-radio :value="1">全量</el-radio>
            </el-radio-group>
            <div v-else class="form-readonly">
              {{
                form.taskParams.writeModeType == 1
                  ? "全量"
                  : form.taskParams.writeModeType == 2
                  ? "追加"
                  : "-"
              }}
            </div>
          </el-form-item>
        </el-col>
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
      <el-row :gutter="20" v-if="form.taskParams.writeModeType == 3">
        <el-col :span="24">
          <el-form-item
            label="更新主键字段"
            prop="taskParams.selectedColumns"
            :rules="[
              {
                required: true,
                message: '请选择更新主键字段',
                trigger: 'change',
              },
            ]"
          >
            <el-checkbox-group
              v-if="!info"
              v-model="form.taskParams.selectedColumns"
            >
              <el-checkbox
                v-for="item in ColumnByAssettab"
                :key="item.id"
                :label="item.columnName"
                :value="item.columnName"
              >
                {{ item.columnName }}
              </el-checkbox>
            </el-checkbox-group>
            <div v-else class="form-readonly">
              {{ (form.taskParams.selectedColumns || []).join(", ") || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24" class="hasMsg">
          <el-form-item label="后置SQL" prop="taskParams.postSql">
            <el-input
              v-if="!info"
              v-model="form.taskParams.postSql"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入后置SQL"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.postSql || "-" }}
            </div>
            <span class="msg">
              <!--              <el-icon> <InfoFilled /> </el-icon>-->
              数据同步完成后执行的SQL</span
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

import {
  handleType2TaskParams,
  autoMatchFields,
} from "@/utils/dpp/opBase.js";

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
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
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

function handleRule(data) {
  row.value = {};
  row.value = data;
  opens.value = true;
}
const submitForm = (value) => {
  tableFields.value.forEach((column) => {
    if (row.value.id == column.id) {
      console.log("column", column);
      if (value.length > 0) {
        column.cleanRuleList = value;
        column.elementId = value.map((item) => item.ruleId);
      }
    }
    opens.value = false;
  });
};

const childComponent = ref(null); // 表字段
const tableFields = ref([]); // 来源表格
let loadingTables = ref(false);
const remoteSearchTables = async (query) => {
  const dsId = form.value?.taskParams?.writerDatasource?.datasourceId;
  if (!dsId) {
    TablesByDataSource.value = [];
    return;
  }
  TablesByDataSource.value = await fetchData(
    getTablesByDataSourceId,
    { datasourceId: dsId, tableName: query },
    loadingTables
  );
};

const handleTableSelectVisible = (visible) => {
  if (visible) {
    remoteSearchTables("");
  }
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
  // 调用公共方法进行自动匹配
  const { left, right } = autoMatchFields(
    tableFields.value,
    ColumnByAssettab.value
  );
  tableFields.value = left;
  ColumnByAssettab.value = right;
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
    const { fromColumns = [], toColumns = [] } = getColumns() || {};
    taskParams.tableFields = fromColumns.length
      ? fromColumns
      : taskParams.tableFields;
    taskParams.toColumnsList = toColumns.length
      ? toColumns
      : ColumnByAssettab.value;
    const { target_columns, columns } = handleType2TaskParams(
      taskParams.tableFields,
      taskParams.toColumnsList
    );
    taskParams.target_columns = target_columns;
    taskParams.columns = columns;
    taskParams.outputFields = ColumnByAssettab.value;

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
    remoteSearchTables("");
  }
};
// 监听属性变化
watchEffect(() => {
  if (!props.visible) {
    off();
    return;
  }

  form.value = deepCopy(props.currentNode?.data || {});
  const taskParams = form.value?.taskParams || {};
  tableFields.value = taskParams.tableFields?.length
    ? deepCopy(taskParams.tableFields)
    : deepCopy(taskParams.inputFields);
  ColumnByAssettab.value = taskParams.toColumnsList || [];
});
handleDatasource(form.value?.taskParams.writerDatasource || "");
</script>


<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}
</style>
