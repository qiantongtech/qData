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
  <el-dialog
    v-model="visibleDialog"
    :draggable="true"
    :title="dialogTitle"
    showCancelButton
    :show-close="false"
    class="medium-dialog"
    destroy-on-close
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ dialogTitle }}
      </span>
    </template>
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
            <el-input
              v-if="!info"
              v-model="form.taskParams.typeName"
              placeholder="请输入类型"
              disabled
            />
            <div v-else class="form-readonly">
              {{ form.taskParams?.typeName }}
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
              datasource-type="ODPS"
              placeholder="请选择ODPS数据源"
              @change="handleDatasourceChange"
              :params="{ allowOperate: 0 }"
              flag="dppIntegratioTaskOdpsOutSPARK"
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
              {{ form.taskParams.writerDatasource?.datasourceType || "-" }}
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
              placeholder="自动回显项目名"
              disabled
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.writerDatasource?.dbname || "-" }}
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
              placeholder="请选择表"
              @change="handleTableChange"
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
              {{ form.taskParams?.target_asset_id || "-" }}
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
        <el-col :span="14" class="hasMsg">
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
              {{ form.taskParams?.writeModeType == 1 ? "全量" : "追加" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="10" class="hasMsg">
          <el-form-item label="单次写入数据" prop="taskParams.batchSize">
            <el-input
              v-if="!info"
              v-model="form.taskParams.batchSize"
              placeholder="请输入单次写入数据条数"
              type="number"
            >
              <template #append>条</template>
            </el-input>
            <div v-else class="form-readonly">
              {{
                form.taskParams?.batchSize
                  ? form.taskParams.batchSize + "条"
                  : "-"
              }}
            </div>
            <span class="msg">
              <!--              <el-icon> <InfoFilled /> </el-icon>-->
              不输入默认值1024条</span
            >
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="前置SQL" prop="taskParams.preSql">
            <el-input
              v-if="!info"
              v-model="form.taskParams.preSql"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入前置SQL"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams?.preSql || "-" }}
            </div>
            <span class="msg">
              <!--              <el-icon> <InfoFilled /> </el-icon>数据写入之前执行的SQL-->
            </span>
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
              {{ form.taskParams?.postSql || "-" }}
            </div>
            <span class="msg">
              <!--              <el-icon> <InfoFilled /> </el-icon>-->
              数据写入之后执行的SQL
            </span>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button
          v-if="!info"
          type="primary"
          @click="saveData"
          :loading="loading"
          >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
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
import useUserStore from "@/store/system/user.js";
import YourChildComponent from "../fieldMap.vue";

const { proxy } = getCurrentInstance();
const userStore = useUserStore();
const props = defineProps({
  visible: { type: Boolean, default: true },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
});
const emit = defineEmits(["update", "confirm"]);
const visibleDialog = computed({
  get: () => props.visible,
  set: (value) => emit("update", value),
});

const loading = ref(false);
const loadingList = ref(false);
const loadingTables = ref(false);
const dpModelRefs = ref();
const childComponent = ref(null);
const form = ref({
  taskParams: {
    writerDatasource: {},
  },
});
const TablesByDataSource = ref([]);
const ColumnByAssettab = ref([]);
const tableFields = ref([]);
const dialogTitle = computed(() => form.value?.taskParams?.typeName || "");

const deepCopy = (data) => {
  try {
    return JSON.parse(JSON.stringify(data || {}));
  } catch (e) {
    return {};
  }
};

const normalizeTaskParams = () => {
  form.value = form.value || {};
  form.value.taskParams = form.value.taskParams || {};
  const writerDatasource = {
    ...(form.value.taskParams.writerDatasource || {}),
  };
  const datasourceId =
    writerDatasource.datasourceId ??
    writerDatasource.datasource_id ??
    form.value.taskParams.target_datasource_id ??
    form.value.taskParams.datasource_id ??
    "";
  writerDatasource.datasourceId = datasourceId;
  writerDatasource.datasource_id =
    writerDatasource.datasource_id ?? datasourceId;
  writerDatasource.datasourceType = writerDatasource.datasourceType || "ODPS";
  if (!writerDatasource.dbname && writerDatasource.datasourceConfig) {
    writerDatasource.dbname = getProjectName(writerDatasource.datasourceConfig);
  }
  form.value.taskParams.writerDatasource = writerDatasource;
  form.value.taskParams.typeName =
    form.value.taskParams.typeName ||
    form.value.label ||
    form.value.name ||
    "ODPS输出组件";
  if (
    form.value.taskParams.writeModeType === undefined ||
    form.value.taskParams.writeModeType === null ||
    form.value.taskParams.writeModeType === ""
  ) {
    form.value.taskParams.writeModeType = 2;
  }
  if (!form.value.taskParams.preSql) {
    form.value.taskParams.preSql = "";
  }
  if (!form.value.taskParams.postSql) {
    form.value.taskParams.postSql = "";
  }
};

const fetchData = async (requestFn, params, loadingState) => {
  try {
    loadingState.value = true;
    const response = await requestFn(params);
    return response.data || [];
  } finally {
    loadingState.value = false;
  }
};

const getProjectName = (datasourceConfig) => {
  const config = JSON.parse(datasourceConfig || "{}");
  return config.projectName || config.project_name || config.dbname || "";
};

const handleDatasourceChange = async (value, selectedDatasource) => {
  if (!selectedDatasource) return;
  const { datasourceType, datasourceConfig, id } = selectedDatasource;
  const projectName = getProjectName(datasourceConfig);
  TablesByDataSource.value = [];
  ColumnByAssettab.value = [];
  form.value.taskParams.writerDatasource = {
    datasourceType: datasourceType || "ODPS",
    datasourceConfig,
    dbname: projectName,
    datasource_id: id,
    datasourceId: id,
  };
  form.value.taskParams.target_datasource_id = id;
  form.value.taskParams.target_asset_id = "";
  form.value.taskParams.target_table_name = "";
  form.value.taskParams.toColumnsList = [];
  form.value.taskParams.outputFields = [];
  await remoteSearchTables("");
};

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
  if (visible) remoteSearchTables("");
};

const handleTableChange = async (value) => {
  form.value.taskParams.target_table_name = value;
  ColumnByAssettab.value = await fetchData(
    getColumnByAssetId,
    {
      id: form.value.taskParams.writerDatasource.datasourceId,
      tableName: value,
    },
    loadingList
  );
  const { left, right } = autoMatchFields(
    tableFields.value,
    ColumnByAssettab.value
  );
  tableFields.value = left;
  ColumnByAssettab.value = right;
};

const getColumns = () => childComponent.value?.getColumns();

const saveData = async () => {
  loading.value = true;
  try {
    const valid = await dpModelRefs.value?.validate();
    if (!valid) return;

    if (!form.value.code) {
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      form.value.code = response.data;
    }

    const taskParams = form.value.taskParams || {};
    if (!taskParams.batchSize) {
      taskParams.batchSize = 1024;
    }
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
    taskParams.target_datasource_id =
      taskParams.writerDatasource?.datasourceId ||
      taskParams.target_datasource_id ||
      "";
    taskParams.writerDatasource = {
      ...(taskParams.writerDatasource || {}),
      datasourceType: "ODPS",
      datasourceId:
        taskParams.writerDatasource?.datasourceId ||
        taskParams.target_datasource_id ||
        "",
      datasource_id:
        taskParams.writerDatasource?.datasource_id ||
        taskParams.writerDatasource?.datasourceId ||
        taskParams.target_datasource_id ||
        "",
    };
    form.value.taskParams = { ...form.value.taskParams, ...taskParams };
    emit("confirm", form.value);
  } catch (err) {
    console.error("保存异常：", err);
  } finally {
    loading.value = false;
  }
};

const off = () => {
  proxy.resetForm("dpModelRefs");
  TablesByDataSource.value = [];
  ColumnByAssettab.value = [];
  tableFields.value = [];
};

const closeDialog = () => {
  off();
  emit("update", false);
};

const initDialog = async () => {
  form.value = deepCopy(props.currentNode?.data || {});
  normalizeTaskParams();
  const taskParams = form.value?.taskParams || {};
  // 来源字段来自上游节点，优先沿用已保存的映射字段；新建时使用父节点传入的 inputFields。
  tableFields.value = taskParams.tableFields?.length
    ? deepCopy(taskParams.tableFields)
    : deepCopy(taskParams.inputFields || []);
  ColumnByAssettab.value =
    taskParams.toColumnsList || taskParams.outputFields || [];
  if (form.value?.taskParams?.writerDatasource?.datasourceId) {
    await remoteSearchTables("");
  }
};

watch(
  () => props.visible,
  (visible) => {
    if (visible) {
      initDialog();
    } else {
      off();
    }
  },
  { immediate: true }
);
</script>

<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}
</style>
