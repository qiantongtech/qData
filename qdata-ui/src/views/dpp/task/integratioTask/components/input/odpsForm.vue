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
      class="medium-dialog"
      :title="dialogTitle"
      showCancelButton
      :show-close="false"
      destroy-on-close
      :close-on-click-modal="false"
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
      <!-- 基础信息行：节点名称 + 类型 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
              label="节点名称"
              prop="name"
              :rules="[
              { required: true, message: '请输入节点名称', trigger: 'change' },
              { pattern: /^(?!\s+$)/, message: '节点名称不能为空格', trigger: 'change' }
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

      <!-- 描述单行 -->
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
            <div v-else class="form-readonly textarea">
              {{ form.description || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="连接方式" prop="clmt">
            <el-radio-group
                v-if="!info"
                @change="handleReleaseStateChange"
                v-model="form.taskParams.clmt"
            >
              <template v-for="dict in odpsConnection" :key="dict.value">
                <el-radio :value="dict.value">
                  {{ dict.label }}
                </el-radio>
              </template>
            </el-radio-group>
            <div class="form-readonly" v-else>
              {{
                odpsConnection.find(
                    (item) => item.value == form.taskParams.clmt
                )?.label || "-"
              }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- ODPS数据源 + 数据连接类型 -->
      <template v-if="form.taskParams.clmt == '0' || form.taskParams.clmt == '2'">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
              label="源数据库连接"
              prop="taskParams.readerDatasource.datasourceId"
              :rules="[
              {
                required: true,
                message: '请选择ODPS数据源',
                trigger: 'change',
              },
            ]"
          >
            <DatasourceList
                v-model="form.taskParams.readerDatasource.datasourceId"
                placeholder="请选择ODPS数据源"
                @change="handleDatasourceChange"
                datasource-type="ODPS"
                flag="dppIntegratioTaskOdpsInSPARK"
                :project="true"
                :disabled="info"
              />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item
              label="数据连接类型"
              prop="taskParams.readerDatasource.datasourceType"
          >
            <el-input
                v-if="!info"
                v-model="form.taskParams.readerDatasource.datasourceType"
                placeholder="请输入数据连接类型"
                disabled
            />
            <div class="form-readonly" v-else>
              {{ form.taskParams.readerDatasource.datasourceType || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
              label="数据连接实例"
              prop="taskParams.readerDatasource.dbname"
          >
            <el-input
                v-if="!info"
                v-model="form.taskParams.readerDatasource.dbname"
                placeholder="自动回显项目名"
                disabled
            />
            <div class="form-readonly" v-else>
              {{ form.taskParams.readerDatasource.dbname || "-" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="form.taskParams.clmt == '0'">
          <el-form-item
              label="选择表"
              prop="taskParams.asset_id"
              :rules="[
              { required: true, message: '请选择表', trigger: 'change' },
            ]"
          >
            <el-select
                v-if="!info"
                v-model="form.taskParams.asset_id"
                filterable
                remote
                :remote-method="remoteSearchTables"
                :loading="loadingTables"
                @change="handleTableChange"
                @visible-change="handleTableSelectVisible"
                placeholder="请选择表"
            >
              <el-option
                  v-for="item in TablesByDataSource"
                  :key="item.tableName"
                  :label="item.tableName"
                  :value="item.tableName"
              />
            </el-select>
            <div class="form-readonly" v-else>
              {{ form.taskParams.asset_id }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="form.taskParams.clmt == '2'">
          <el-form-item>
            <div style="text-align: right; width: 100%">
              <el-button
                  size="small"
                  type="primary"
                  @click="sqlParseFunction"
                  class="sql-parse-btn"
              >SQL解析</el-button>
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20" v-if="form.taskParams.clmt == '2'">
        <el-col :span="24">
          <el-form-item
              label="SQL语句"
              prop="taskParams.querySql"
              :rules="[
              { required: true, message: '请输入SQL语句', trigger: 'blur' },
            ]"
          >
            <sql-editor
                ref="editorRef"
                :value="form.taskParams.querySql"
                class="sql-editor"
                :height="'140px'"
                @changeTextarea="changeTextarea($event)"
            />
          </el-form-item>
        </el-col>
      </el-row>
      </template>

      <el-row :gutter="20" v-if="form.taskParams.clmt != '2'">
        <el-col :span="12">
          <qt-form-item
              label="读取模式"
              prop="taskParams.readModeType"
              :rules="[
              {
                required: true,
                message: '请选择读取模式',
                trigger: 'change',
              },
            ]"
              :tip="{
              content: `全量：读取表中所有数据，适用于首次同步或全量更新<br/>id增量：基于主键 ID 的增量读取，如 id > last_id<br/>时间范围增：基于时间字段的增量读取，如 create_time > '2025-01-01'<br/>示例：若需每日增量同步，应选“时间范围增”`,
              custom: true,
            }"
          >
            <el-radio-group
                v-if="!info"
                v-model="form.taskParams.readModeType"
                @change="handlereadModeTypeChange"
            >
              <el-radio value="1">全量</el-radio>
              <el-radio value="2">id增量</el-radio>
              <el-radio value="3">时间范围增</el-radio>
            </el-radio-group>
            <div class="form-readonly" v-else>
              {{
                form.taskParams.readModeType == 1
                  ? "全量"
                  : form.taskParams.readModeType == 2
                  ? "id增量"
                  : "时间范围增"
              }}
            </div>
          </qt-form-item>
        </el-col>
      </el-row>

      <template v-if="form.taskParams.clmt != '2' && form.taskParams.readModeType == 2">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
                label="id字段"
                prop="taskParams.idIncrementConfig.incrementColumn"
                :rules="[
                {
                  required: true,
                  message: '请选择id字段',
                  trigger: 'blur',
                },
              ]"
            >
              <el-select
                  v-if="!info"
                  v-model="form.taskParams.idIncrementConfig.incrementColumn"
                  collapse-tags
                  collapse-tags-tooltip
                  filterable
                  placeholder="请选择id字段"
              >
                <el-option
                    v-for="item in ColumnByAssettab"
                    :key="item.columnName"
                    :label="item.columnName"
                    :value="item.columnName"
                />
              </el-select>
              <div class="form-readonly" v-else>
                {{ form.taskParams.idIncrementConfig.incrementColumn || "-" }}
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item
                label="开始值"
                prop="taskParams.idIncrementConfig.incrementStart"
                :rules="[
                { required: true, message: '请输入开始值', trigger: 'change' },
                { validator: checkInteger, trigger: 'change' },
              ]"
            >
              <el-input
                  v-if="!info"
                  v-model="form.taskParams.idIncrementConfig.incrementStart"
                  placeholder="请输入开始值"
                  type="number"
              />
              <div class="form-readonly" v-else>
                {{ form.taskParams.idIncrementConfig.incrementStart || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </template>

      <template v-if="form.taskParams.clmt != '2' && form.taskParams.readModeType == 3">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
                label="时间格式"
                prop="taskParams.dateIncrementConfig.dateFormat"
            >
              <el-select
                  v-if="!info"
                  v-model="form.taskParams.dateIncrementConfig.dateFormat"
                  placeholder="请选择时间格式"
              >
                <el-option
                    v-for="item in dateFormatOptions"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                />
              </el-select>
              <div class="form-readonly" v-else>
                {{
                  dateFormatOptions.find(
                      (item) =>
                          item.value ==
                          form.taskParams.dateIncrementConfig.dateFormat
                  )?.label || "-"
                }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <div class="justify-between mb15">
          <el-row :gutter="15" class="btn-style">
            <el-col :span="1.5">
              <el-button type="primary" plain @click="openDialog()">
                <i class="iconfont-mini icon-xinzeng mr5"></i>新增
              </el-button>
            </el-col>
          </el-row>
        </div>
        <el-table
            stripe
            height="310px"
            v-loading="loadingList"
            :data="form.taskParams.dateIncrementConfig.column"
            style="margin-bottom: 10px"
        >
          <el-table-column
              label="字段名称"
              align="left"
              prop="incrementColumn"
              :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">
              {{ scope.row.incrementColumn || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="运算符" align="left" prop="operator">
            <template #default="scope">
              {{ scope.row.operator || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="基准类型" align="left" prop="type">
            <template #default="scope">
              <span v-if="scope.row.type === 1">固定值</span>
              <span v-else-if="scope.row.type === 3">SQL表达式</span>
              <span v-else>时间范围</span>
            </template>
          </el-table-column>
          <el-table-column label="基准值" align="left" prop="data">
            <template #default="scope">
              {{ scope.row.data || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="游标时间" align="left" prop="data" sortable>
            <template #default="scope">
              {{ scope.row.cursorTime || "-" }}
            </template>
          </el-table-column>
          <el-table-column
              label="操作"
              align="center"
              class-name="small-padding fixed-width"
              fixed="right"
              width="240"
          >
            <template #default="scope">
              <el-button
                  type="danger"
                  link
                  icon="Delete"
                  @click="handleDelete(scope.row)"
              >删除</el-button
              >
            </template>
          </el-table-column>
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
      </template>

      <inputEditModel
          :visible="open"
          title="属性字段编辑"
          @update:visible="open = $event"
          @confirm="handletaskConfig"
          :data="row"
          :ColumnByAssettab="ColumnByAssettab"
          :dateIncrementConfig_dateFormat="currentDateFormat"
      />

      <!-- where条件 -->
      <el-row :gutter="20" v-if="form.taskParams.clmt != '2'">
        <el-col :span="24">
          <el-form-item label="where条件" prop="taskParams.where">
            <el-input
                v-if="!info"
                v-model="form.taskParams.where"
                type="textarea"
                maxlength="256个字符"
                show-word-limit
                placeholder="例如 id > 10，请不要以分号;结尾"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.where || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 属性字段表格区域，和原版标题样式统一 -->
      <template v-if="form.taskParams.readModeType == 1 || form.taskParams.clmt == '2'">
      <div class="h2-title mb15">属性字段</div>
      <el-table
          stripe
          height="310px"
          v-loading="loadingList"
          :data="ColumnByAssettab"
      >
        <el-table-column label="序号" type="index" width="80" align="left">
          <template #default="scope">
            <span>{{ scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column
            label="英文名称"
            align="left"
            prop="columnName"
            :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.columnName || "-" }}
          </template>
        </el-table-column>
        <el-table-column
            label="中文名称"
            align="left"
            prop="columnComment"
            :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.columnComment || "-" }}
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
      </template>
    </el-form>

    <!-- 底部按钮区域，和原版对齐 -->
    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button type="primary" @click="saveData" v-if="!info" :loading="loading"
        >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import DatasourceList from "@/components/QtDatasource/List.vue";
import inputEditModel from "./inputColumnEdit.vue";
import SqlEditor from "@/components/QtSqlEditor/index1.vue";
import { sqlParse } from "@/api/da/dataSource/dataSource.js";
import { getTablesByDataSourceId, getColumnByAssetId, getNodeUniqueKey } from "@/api/dpp/task/index.js";
import useUserStore from "@/store/system/user.js";

const { proxy } = getCurrentInstance();
const userStore = useUserStore();
const { dpp_connection } = proxy.useDict("dpp_connection");

const props = defineProps({
  visible: { type: Boolean, default: true },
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

// 变量定义 和原版命名规范对齐
let loading = ref(false);
let loadingList = ref(false);
let loadingTables = ref(false);
let dpModelRefs = ref();
const createDefaultTaskParams = () => ({
  typeName: "",
  clmt: "0",
  querySql: "",
  where: "",
  readModeType: "1",
  asset_id: "",
  table_name: "",
  inputFields: [],
  columns: [],
  readerDatasource: {},
  idIncrementConfig: {
    incrementColumn: "",
    incrementStart: "",
  },
  dateIncrementConfig: {
    logic: "and",
    dateFormat: "yyyy-MM-dd",
    column: [],
  },
});

let form = ref({
  name: "",
  description: "",
  taskParams: createDefaultTaskParams(),
});
const tableFields = ref([]);
let TablesByDataSource = ref([]);
let ColumnByAssettab = ref([]);
const open = ref(false);
let row = ref({});
const odpsConnection = computed(() => dpp_connection.value.filter((item) => item.value == "0" || item.value == "2"));
const dialogTitle = computed(() => form.value?.taskParams?.typeName || "");
const currentDateFormat = computed(
  () => form.value?.taskParams?.dateIncrementConfig?.dateFormat || "yyyy-MM-dd"
);

const dateFormatOptions = [
  { label: "yyyy-MM-dd", value: "yyyy-MM-dd" },
  { label: "yyyy-MM-dd HH:mm:ss", value: "yyyy-MM-dd HH:mm:ss" },
];

const defaultIdIncrementConfig = () => ({
  incrementColumn: "",
  incrementStart: "",
});

const defaultDateIncrementConfig = () => ({
  logic: "and",
  dateFormat: "yyyy-MM-dd",
  column: [],
});

const normalizeTaskParams = () => {
  form.value = form.value || {};
  form.value.taskParams = {
    ...createDefaultTaskParams(),
    ...(form.value.taskParams || {}),
  };
  form.value.taskParams.clmt = form.value.taskParams.clmt || "0";
  const readerDatasource = {
    ...(form.value.taskParams.readerDatasource || {}),
  };
  const datasourceId =
    readerDatasource.datasourceId ??
    readerDatasource.datasource_id ??
    form.value.taskParams.datasourceId ??
    form.value.taskParams.datasource_id ??
    "";
  readerDatasource.datasourceId = datasourceId;
  readerDatasource.datasource_id = readerDatasource.datasource_id ?? datasourceId;
  if (!readerDatasource.dbname && readerDatasource.datasourceConfig) {
    readerDatasource.dbname = getProjectName(readerDatasource.datasourceConfig);
  }
  form.value.taskParams.readerDatasource = readerDatasource;
  form.value.taskParams.readModeType = String(form.value.taskParams.readModeType || "1");
  form.value.taskParams.querySql = form.value.taskParams.querySql || "";
  form.value.taskParams.idIncrementConfig = {
    ...defaultIdIncrementConfig(),
    ...(form.value.taskParams.idIncrementConfig || {}),
  };
  form.value.taskParams.dateIncrementConfig = {
    ...defaultDateIncrementConfig(),
    ...(form.value.taskParams.dateIncrementConfig || {}),
  };
  form.value.taskParams.dateIncrementConfig.column = form.value.taskParams.dateIncrementConfig.column || [];
};

const openDialog = (obj) => {
  row.value = obj;
  open.value = true;
};

const handlereadModeTypeChange = () => {
  form.value.taskParams.idIncrementConfig = defaultIdIncrementConfig();
  form.value.taskParams.dateIncrementConfig = defaultDateIncrementConfig();
};

const checkInteger = (rule, value, callback) => {
  if (value === "" || value === null || value === undefined) {
    callback(new Error("请输入开始值"));
    return;
  }
  const numValue = Number(value);
  if (isNaN(numValue)) {
    callback(new Error("请输入有效的数字"));
    return;
  }
  if (!Number.isInteger(numValue)) {
    callback(new Error("开始值必须为整数"));
    return;
  }
  callback();
};

// 深拷贝 和原版统一
const deepCopy = (data) => {
  if (data === undefined || data === null) {
    return {};
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {};
  }
};

// 通用loading请求封装 和原版统一
const fetchData = async (requestFn, params, loadingState) => {
  try {
    loadingState.value = true;
    const response = await requestFn(params);
    return response.data;
  } finally {
    loadingState.value = false;
  }
};

// 获取ODPS数据源列表

// 解析datasourceConfig拿projectName
const getProjectName = (datasourceConfig) => {
  const config = JSON.parse(datasourceConfig || "{}");
  return config.projectName || config.project_name || config.dbname || "";
};

// 数据源切换事件
const handleDatasourceChange = async (value, selectedDatasource) => {
  if (!selectedDatasource) return;
  const { datasourceType, datasourceConfig, id } = selectedDatasource;
  const projectName = getProjectName(datasourceConfig);
  TablesByDataSource.value = [];
  ColumnByAssettab.value = [];
  form.value.taskParams.readerDatasource = {
    datasourceType: datasourceType || "ODPS",
    datasourceConfig,
    dbname: projectName,
    datasource_id: id,
    datasourceId: id,
  };
  form.value.taskParams.asset_id = "";
  form.value.taskParams.table_name = "";
  form.value.taskParams.inputFields = [];
  form.value.taskParams.idIncrementConfig = defaultIdIncrementConfig();
  form.value.taskParams.dateIncrementConfig = defaultDateIncrementConfig();
  await remoteSearchTables("");
};

// 远程模糊搜索表
const remoteSearchTables = async (query) => {
  const dsId = form.value?.taskParams?.readerDatasource?.datasourceId;
  if (!dsId) {
    TablesByDataSource.value = [];
    return;
  }
  TablesByDataSource.value = await fetchData(getTablesByDataSourceId, { datasourceId: dsId, tableName: query }, loadingTables);
};

// 下拉框展开加载全部表
const handleTableSelectVisible = (visible) => {
  if (visible) {
    remoteSearchTables("");
  }
};

// 选中表加载字段
const handleTableChange = async (value) => {
  form.value.taskParams.table_name = value;
  ColumnByAssettab.value = await fetchData(
      getColumnByAssetId,
      {
        id: form.value.taskParams.readerDatasource.datasourceId,
        tableName: value,
        withRule: 2,
      },
      loadingList
  );
  form.value.taskParams.inputFields = ColumnByAssettab.value;
  form.value.taskParams.idIncrementConfig = defaultIdIncrementConfig();
  form.value.taskParams.dateIncrementConfig = defaultDateIncrementConfig();
};

const handletaskConfig = (obj) => {
  if (row.value?.index) {
    form.value.taskParams.dateIncrementConfig.column[row.value.index - 1] = {
      ...form.value.taskParams.dateIncrementConfig.column[row.value.index - 1],
      ...obj,
    };
  } else {
    form.value.taskParams.dateIncrementConfig.column.push({ ...obj });
  }
};

const handleDelete = (row) => {
  ElMessageBox.confirm("确定要删除这条数据吗?", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
      .then(() => {
        const index =
            form.value.taskParams.dateIncrementConfig.column.indexOf(row);
        if (index !== -1) {
          form.value.taskParams.dateIncrementConfig.column.splice(index, 1);
        }
        ElMessage.success("删除成功");
      })
      .catch(() => {
        ElMessage.info("取消删除");
      });
};

const handleReleaseStateChange = () => {
  form.value.taskParams.asset_id = "";
  form.value.taskParams.table_name = "";
  form.value.taskParams.querySql = "";
  form.value.taskParams.readerDatasource = {};
  form.value.taskParams.readModeType = "1";
  form.value.taskParams.inputFields = [];
  form.value.taskParams.columns = [];
  form.value.taskParams.idIncrementConfig = defaultIdIncrementConfig();
  form.value.taskParams.dateIncrementConfig = defaultDateIncrementConfig();
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
};

const sqlParseFunction = () => {
  ColumnByAssettab.value = [];
  loadingList.value = true;
  sqlParse({
    sourceId: form.value.taskParams.readerDatasource.datasourceId,
    sql: form.value.taskParams.querySql,
  })
      .then((res) => {
        ColumnByAssettab.value = res.data || [];
        form.value.taskParams.inputFields = res.data || [];
      })
      .finally(() => {
        loadingList.value = false;
      });
};

const changeTextarea = (val) => {
  form.value.taskParams.querySql = val;
};

// 保存逻辑 和原版DB读取组件完全对齐
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    if (!ColumnByAssettab.value || ColumnByAssettab.value.length == 0) {
      return proxy.$message.warning("校验未通过，请选择属性字段");
    }
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      loading.value = false;
      form.value.code = response.data;
    }
    const taskParams = form.value?.taskParams;
    taskParams.tableFields = ColumnByAssettab.value.map((item) => {
      return {
        ...item,
        code: form.value.code,
      };
    });
    taskParams.columnsList = ColumnByAssettab.value.map(
        ({ columnName, columnType }) => ({
          colName: columnName,
          dataType: columnType,
        })
    );
    taskParams.columns = taskParams.tableFields.map(({ columnName }) => columnName);
    taskParams.inputFields = form.value.taskParams.inputFields;
    taskParams.readerDatasource = {
      ...(taskParams.readerDatasource || {}),
      datasourceType: "ODPS",
      datasourceId: taskParams.readerDatasource?.datasourceId || "",
      datasource_id:
        taskParams.readerDatasource?.datasource_id ||
        taskParams.readerDatasource?.datasourceId ||
        "",
    };
    emit("confirm", form.value);
  } catch (error) {
    console.error("保存数据失败:", error);
    loading.value = false;
  } finally {
    loading.value = false;
  }
};

// 清空表单缓存
const off = () => {
  proxy.resetForm("dpModelRefs");
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
};

// 关闭弹窗
const closeDialog = () => {
  off();
  emit("update", false);
};

const initDialog = async () => {
  form.value = deepCopy(props.currentNode.data);
  normalizeTaskParams();
  ColumnByAssettab.value =
      deepCopy(props.currentNode.data?.taskParams?.tableFields) || [];
  if (form.value?.taskParams?.readerDatasource?.datasourceId) {
    remoteSearchTables("");
  }
};

// 弹窗打开监听加载数据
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
