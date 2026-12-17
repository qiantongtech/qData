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
  <!-- table output -->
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
              :datasource-type="tableDatasourceTypes"
              :selectable-datasource-type="dataxSelectableDatasourceTypes"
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

      <el-row :gutter="20" v-if="taskType == 'SPARK' || taskType == 'DATAX'">
        <el-col :span="24" class="hasMsg">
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
              {{ form.taskParams.preSql || "-" }}
            </div>
            <span class="msg">
              <!--              <el-icon> <InfoFilled /> </el-icon>-->
              数据写入之前执行的SQL</span
            >
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12" class="hasMsg msgLong">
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
              <el-radio
                :value="2"
                v-if="
                  taskType == 'SPARK' ||
                  taskType == 'DATAX' ||
                  taskExecuteType == 'BATCH'
                "
                >追加</el-radio
              >
              <el-radio
                :value="1"
                v-if="taskType == 'SPARK' || taskType == 'DATAX'"
                >全量</el-radio
              >
              <el-radio
                :value="3"
                v-if="
                  taskType !== 'DATAX' ||
                  (form.taskParams.writerDatasource.datasourceType !==
                    'Doris' &&
                    form.taskParams.writerDatasource.datasourceType !== 'GBase')
                "
                >增量更新</el-radio
              >
            </el-radio-group>
            <div v-else class="form-readonly">
              {{
                form.taskParams.writeModeType == 1
                  ? "全量"
                  : form.taskParams.writeModeType == 2
                  ? "追加"
                  : "增量更新"
              }}
            </div>
            <span
              v-if="
                form.taskParams.writerDatasource.datasourceType == 'Doris' &&
                form.taskParams.writeModeType != 1
              "
              class="msg"
            >
              <!--              <el-icon> <InfoFilled /> </el-icon>-->
              Doris的Unique模型支持UPSERT模式，导入时若主键已存在则更新，不存在则插入。</span
            >
            <span
              v-if="
                form.taskParams.writerDatasource.datasourceType ==
                  'StarRocks' && form.taskParams.writeModeType != 1
              "
              class="msg"
            >
              StarRocks 的主键模型（Primary Key）和更新模型（Unique Key）支持
              UPSERT 模式，导入时若主键已存在则更新，不存在则插入。</span
            >
          </el-form-item>
        </el-col>
        <el-col :span="12" class="hasMsg">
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
                form.taskParams.batchSize
                  ? form.taskParams.batchSize + "条"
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
      <el-row
        :gutter="20"
        v-if="
          form.taskParams.writeModeType == 3 &&
          (taskType == 'SPARK' || taskType == 'DATAX') &&
          form.taskParams.writerDatasource.datasourceType !== 'Doris' &&
          form.taskParams.writerDatasource.datasourceType !== 'StarRocks'
        "
      >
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
              {{ form.taskParams.selectedColumns || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20" v-if="taskType == 'SPARK' || taskType == 'DATAX'">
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

      <!-- 只有增量更新模式支持写入失败重试配置。 -->
      <div
        v-if="
          taskType == 'SPARK' &&
          form.taskParams.writeModeType == 3 &&
          form.taskParams.writerDatasource.datasourceType !== 'Doris'
        "
        class="write-retry-section"
      >
        <div class="write-retry-header">
          <div class="h2-title mb15">写入失败重试</div>
          <el-form-item
            class="write-retry-switch"
            prop="taskParams.failRetryFlag"
            label="启用写入重试"
            :rules="[
              {
                required: true,
                message: '请选择是否启用写入重试',
                trigger: 'change',
              },
            ]"
          >
            <el-switch
              @change="failRetryFlagHandleChange"
              v-model="form.taskParams.failRetryFlag"
              :active-value="'1'"
              :inactive-value="'0'"
            />
          </el-form-item>
        </div>

        <el-row
          v-if="form.taskParams.failRetryFlag == '1'"
          :gutter="20"
          class="write-retry-content"
        >
          <el-col :span="12">
            <el-form-item
              label="最大重试次数"
              prop="taskParams.failRetryConfig.failRetryTimes"
              :rules="[
                {
                  required: true,
                  message: '请输入最大重试次数',
                  trigger: 'change',
                },
                { validator: checkNonNegativeInteger, trigger: 'change' },
              ]"
            >
              <el-input
                v-if="!info"
                v-model="form.taskParams.failRetryConfig.failRetryTimes"
                placeholder="请输入最大重试次数"
                type="number"
              />
              <div class="form-readonly" v-else>
                {{ form.taskParams.failRetryConfig.failRetryTimes || "-" }}
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item
              label="写入重试间隔"
              prop="taskParams.failRetryConfig.failRetryInterval"
              :rules="[
                {
                  required: true,
                  message: '请输入写入重试间隔',
                  trigger: 'change',
                },
                { validator: checkNonNegativeInteger, trigger: 'change' },
              ]"
            >
              <el-input
                v-if="!info"
                v-model="form.taskParams.failRetryConfig.failRetryInterval"
                placeholder="请输入写入重试间隔"
                type="number"
              >
                <template #append>秒</template>
              </el-input>
              <div class="form-readonly" v-else>
                {{ form.taskParams.failRetryConfig.failRetryInterval ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </div>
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
import {
  DATAX_DATASOURCE_TYPES,
  DATAX_SELECTABLE_DATASOURCE_TYPES,
  DEFAULT_TABLE_DATASOURCE_TYPES,
} from "@/components/QtDatasource/dataxConfig.js";
const userStore = useUserStore();
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  taskType: { type: String, default: "SPARK" },
  taskExecuteType: { type: String, default: "BATCH" },
});
const tableDatasourceTypes = computed(() =>
  props.taskType === "DATAX"
    ? DATAX_DATASOURCE_TYPES
    : DEFAULT_TABLE_DATASOURCE_TYPES
);
const dataxSelectableDatasourceTypes = computed(() =>
  props.taskType === "DATAX" ? DATAX_SELECTABLE_DATASOURCE_TYPES : ""
);
const emit = defineEmits(["update", "confirm"]);
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});

// variable definition
let loading = ref(false);
let loadingList = ref(false);
let opens = ref(false);
let row = ref();
let TablesByDataSource = ref([]);
let ColumnByAssettab = ref([]);
let dpModelRefs = ref();
let form = ref({});
let loadingTables = ref(false);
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

const childComponent = ref(null); // table fields
const tableFields = ref([]); // Source form
const taskType = ref("");
const taskExecuteType = ref("");
// 获取数据源列表

const remoteSearchTables = async (query) => {
  const dsId = form.value?.taskParams?.writerDatasource?.datasourceId;
  if (!dsId) {
    TablesByDataSource.value = [];
    return;
  }
  TablesByDataSource.value = await fetchData(
    getTablesByDataSourceId,
    { datasourceId: dsId, tableName: query, includeView: false },
    loadingTables
  );
};

const handleTableSelectVisible = (visible) => {
  if (visible) {
    remoteSearchTables("");
  }
};

// Get column data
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

// Get column data
const getColumns = () => {
  return childComponent.value?.getColumns();
};

// General functions for obtaining data
const fetchData = async (requestFn, params, loadingState) => {
  try {
    loadingState.value = true;
    const response = await requestFn(params);
    return response.data;
  } finally {
    loadingState.value = false;
  }
};

// Handle data source changes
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

// Handle data source changes
const handleDatasourceChange = (value, selectedDatasource) => {
  if (selectedDatasource) {
    resetAndFetchTables(selectedDatasource);
    // GBase固定RDBMS插件支持全量和追加，尚未实现安全的dppUpdate方言。
    if (
      props.taskType === "DATAX" &&
      selectedDatasource.datasourceType === "GBase" &&
      form.value.taskParams.writeModeType == 3
    ) {
      form.value.taskParams.writeModeType = 2;
      form.value.taskParams.selectedColumns = [];
    }
  }
};

// Handle table changes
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
  // Clear table field data
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
};
// save data
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    const valid = await dpModelRefs.value?.validate();
    if (!valid) return;
    // Generate unique code when there is no code
    if (!form.value.code) {
      loading.value = true;
      try {
        const { data } = await getNodeUniqueKey({
          projectCode: userStore.projectCode,
          projectId: userStore.projectId,
        });
        form.value.code = data;
      } finally {
        loading.value = false;
      }
    }

    const taskParams = form.value.taskParams || {};
    // 保存前统一重试配置结构，兼容旧节点数据并确保新增字段可回显。
    taskParams.failRetryFlag = String(taskParams.failRetryFlag ?? "0");
    taskParams.failRetryConfig = {
      failRetryTimes: taskParams.failRetryConfig?.failRetryTimes ?? 0,
      failRetryInterval: taskParams.failRetryConfig?.failRetryInterval ?? 0,
    };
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
    console.log(
      "🚀 ~ saveData ~ taskParams.tableFields :",
      taskParams.tableFields
    );

    taskParams.outputFields = ColumnByAssettab.value;
    console.log("🚀 ~ saveData ~ form.value:", form.value);
    form.value.taskParams = { ...form.value.taskParams, ...taskParams };

    // 字段映射同步完成后再校验，确保二次保存使用当前选择的数据。
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;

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
  // Close dialog
  emit("update", false);
};

// Listen for property changes
function deepCopy(data) {
  if (data === undefined || data === null) {
    return {}; // Or return a default value
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {}; // Or return a default value
  }
}

// Common functions that handle data source and column operations
const handleDatasource = (datasource, assetId) => {
  if (datasource?.datasourceId) {
    remoteSearchTables("");
  }
};

const checkNonNegativeInteger = (rule, value, callback) => {
  if (value === "" || value === null || value === undefined) {
    callback();
    return;
  }
  if (!/^\d+$/.test(String(value))) {
    callback(new Error("请输入大于等于0的整数"));
    return;
  }
  callback();
};

// 切换失败重试时，关闭重试后清理明细，避免保存脏数据。
const failRetryFlagHandleChange = (value) => {
  if (value != 1) {
    form.value.taskParams.failRetryConfig = {
      failRetryTimes: 3,
      failRetryInterval: 60,
    };
  }
};

// Listen for property changes
watchEffect(() => {
  if (!props.visible) {
    off();
    return;
  } else {
    taskType.value = props.taskType;
    taskExecuteType.value = props.taskExecuteType;
  }

  const data = deepCopy(props.currentNode?.data || {});
  form.value = data;

  const taskParams = data?.taskParams || {};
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

.msgLong .el-form-item {
  margin-bottom: 45px !important;
}

.write-retry-section {
  margin: 0;
}

.write-retry-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.write-retry-switch {
  margin-bottom: 0;
  transform: translateY(8px);
}
</style>
