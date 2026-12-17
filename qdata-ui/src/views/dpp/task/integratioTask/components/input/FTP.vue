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
      :rules="rules"
    >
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
            <div v-else class="form-readonly textarea">
              {{ form.description || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="数据源连接"
            prop="taskParams.readerDatasource.datasourceId"
            :rules="[
              {
                required: true,
                message: '请选择源数据库连接',
                trigger: 'change',
              },
            ]"
          >
            <DatasourceList
              v-if="!info"
              v-model="form.taskParams.readerDatasource.datasourceId"
              list-api="dpp"
              project
              datasource-type="FTP"
              placeholder="请选择源数据库连接"
              @change="handleDatasourceChange"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.readerDatasource?.datasourceId || "-" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item
            label="编码"
            prop="taskParams.encoding"
            :rules="[
              { required: true, message: '请输入编码', trigger: 'change' },
              { pattern: /^(?!\s+$)/, message: '编码不能为空格', trigger: 'change' }
            ]"
          >
            <el-input
              v-if="!info"
              v-model="form.taskParams.encoding"
              placeholder="请输入编码"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.encoding || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20" class="hasMsg">
        <el-col :span="12">
          <el-form-item
            label="同步方式"
            prop="taskParams.syncType"
          >
            <!-- 同步方式使用数值，与任务参数保持一致。 -->
            <el-radio-group v-if="!info" v-model="form.taskParams.syncType">
              <el-radio :value="1">单文件</el-radio>
              <el-radio :value="2">指定目录</el-radio>
            </el-radio-group>
            <div v-else class="form-readonly">
              {{ form.taskParams.syncType === 2 ? "指定目录" : "单文件" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item
              label="同步删除"
              prop="taskParams.deleteAfterSync"
          >
            <!-- 同步删除使用数值提交：0 表示否，1 表示是。 -->
            <el-radio-group
                v-if="!info"
                v-model="form.taskParams.deleteAfterSync"
            >
              <el-radio :value="0">否</el-radio>
              <el-radio :value="1">是</el-radio>
            </el-radio-group>
            <div v-else class="form-readonly">
              {{ form.taskParams.deleteAfterSync === 1 ? "是" : "否" }}
            </div>
            <span class="msg">同步删除来源数据。</span>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            :label="pathLabel"
            prop="taskParams.path"
            :rules="[
              { required: true, message: '请输入' + pathLabel, trigger: 'change' },
              { pattern: /^(?!\s+$)/, message: pathLabel + '不能为空格', trigger: 'change' }
            ]"
          >
            <el-input
              v-if="!info"
              v-model="form.taskParams.path"
              :placeholder="'请输入' + pathLabel"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.path || "-" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item
            label="文件类型"
            prop="taskParams.fileType"
            :rules="[
              { required: true, message: '请输入文件类型', trigger: 'change' },
            ]"
          >
            <el-select
              v-if="!info"
              v-model="form.taskParams.fileType"
              placeholder="请选择文件类型"
            >
              <el-option
                v-for="item in fileTypes"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <div v-else class="form-readonly">
              {{ form.taskParams.fileType || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="分隔符"
            prop="taskParams.fieldDelimiter"
            :rules="[
              { required: true, message: '请输入分隔符', trigger: 'change' },
              { pattern: /^(?!\s+$)/, message: '分隔符不能为空格', trigger: 'change' }
            ]"
          >
            <el-input
              v-if="!info"
              v-model="form.taskParams.fieldDelimiter"
              placeholder="请输入分隔符"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.fieldDelimiter || "-" }}
            </div>
          </el-form-item>
        </el-col>
        <!--        <el-col :span="12" v-if="form.taskParams.fileType == 'csv'">-->
        <!--          <el-form-item label="压缩方式" prop="taskParams.compression" :rules="[-->
        <!--            { required: true, message: '请输入压缩方式', trigger: 'change' },-->
        <!--          ]">-->
        <!--            <el-select v-model="form.taskParams.compression" placeholder="请选择压缩方式">-->
        <!--              <el-option v-for="item in compressionOptions" :key="item.value" :label="item.label" :value="item.value" />-->
        <!--            </el-select>-->
        <!--          </el-form-item>-->
        <!--        </el-col>-->
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="配置参数" prop="taskParams.ftpConfig">
            <el-input
              v-if="!info"
              v-model="form.taskParams.ftpConfig"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder='例如: {"passiveMode":true,"connectTimeout":10000}'
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.ftpConfig || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <div class="h2-title mb15">属性字段</div>
      <div class="justify-between mb15">
        <el-row :gutter="15" class="btn-style">
          <el-col :span="1.5" v-if="!info">
            <el-button type="primary" plain @click="openDialog()">
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
          </el-col>
        </el-row>
      </div>
      <el-table
        stripe
        height="240px"
        v-loading="loadingList"
        :data="ColumnByAssettab"
      >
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
        <el-table-column label="索引" align="left" prop="index" sortable>
          <template #default="scope">
            {{ scope.row.index || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="!info"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
        >
          <template #default="scope">
            <el-button
              link
              type="primary"
              icon="Edit"
              @click="openDialog({ ...scope.row, index: scope.$index + 1 })"
              >修改</el-button
            >
            <el-button
              type="danger"
              link
              icon="Delete"
              :disabled="multiple"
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
    </el-form>
    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button type="primary" @click="saveData" v-if="!info" :loading="loading"
          >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
  <hdfsFUploadDialog
    :visible="open"
    title="属性字段编辑"
    @update:visible="open = $event"
    @confirm="handletaskConfig"
    :data="row"
  />
</template>
<script setup>
import { getDaDatasourceList } from "@/api/dp/model/model.js";

import {
  getTablesByDataSourceId,
  getColumnByAssetId,
  getNodeUniqueKey,
} from "@/api/dpp/task/index.js";
import hdfsFUploadDialog from "../hdfsFUpload.vue";
import DatasourceList from "@/components/QtDatasource/List.vue";
const { proxy } = getCurrentInstance();
import useUserStore from "@/store/system/user.js";
import {verifyEtlComponent} from "../../../../../../api/dpp/componentVerify/componentVerify.js";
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
let rules = {
  "taskParams.ftpConfig": [
    {
      trigger: "blur",
      validator: (rule, value, callback) => {
        if (value === null || value === undefined || value === "") {
          callback();
          return;
        }
        var flag = false;
        if (typeof value === "string") {
          try {
            const obj = JSON.parse(value);
            if (typeof obj === "object" && obj) {
              flag = true;
            }
          } catch (e) {}
        }
        if (flag) {
          callback();
        } else {
          callback("不是一个正确的JSON格式");
        }
      },
    },
  ],
};
const fileTypes = [
  { label: "csv", value: "csv" },
  { label: "text", value: "text" },
];
const compressionOptions = [
  { label: "gzip", value: "gzip" },
  { label: "bzip2", value: "bzip2" },
  { label: "lzo", value: "lzo" },
  { label: "snappy", value: "snappy" },
];
// 变量定义
let loading = ref(false);
let loadingList = ref(false);
let TablesByDataSource = ref([]);
let ColumnByAssettab = ref([]);
// 修改
const open = ref(false);
let row = ref({});
const openDialog = (obj) => {
  row.value = obj;
  open.value = true;
};
const handletaskConfig = (obj) => {
  if (row.value?.index) {
    ColumnByAssettab.value[row.value.index - 1] = {
      ...ColumnByAssettab.value[row.value.index - 1],
      ...obj,
    };
  } else {
    ColumnByAssettab.value.push({ ...obj });
  }
};
// 删除
const handleDelete = (row) => {
  if (!row?.columnName) {
    console.warn("删除失败：row 没有 columnName");
    return;
  }
  ColumnByAssettab.value = ColumnByAssettab.value.filter(
    (item) => item.columnName !== row.columnName
  );
};
let dpModelRefs = ref();
let form = ref({});
// 路径标签、输入提示和校验文案随同步方式保持一致。
const pathLabel = computed(() => {
  return form.value.taskParams?.syncType === 2 ? "目录路径" : "文件路径";
});
const childComponent = ref(null); // 表字段
const tableFields = ref([]); // 来源表格
// 获取表列表
const getTablesByDatasourceId = async (id) => {
  TablesByDataSource.value = await fetchData(
    getTablesByDataSourceId,
    { datasourceId: id },
    loadingList
  );
};
// 获取列数据
const getColumnByAssetIdList = async (id) => {
  // ColumnByAssettab.value = await fetchData(
  //   getColumnByAssetId,
  //   { assetId: id },
  //   loadingList
  // );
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
  let { datasourceType, datasourceConfig, ip, port, id, config } =
    selectedDatasource;
  let code = JSON.parse(datasourceConfig);
  form.value.taskParams.ftpConfig = config;
  form.value.taskParams.asset_id = "";
  form.value.taskParams.readerDatasource = {
    datasourceType,
    datasourceConfig,
    ip,
    port,
    dbname: code.dbname,
    datasource_id: id,
    datasourceId: id,
  };

  // await getTablesByDatasourceId(id);
};

// 处理数据源变化
const handleDatasourceChange = (value, selectedDatasource) => {
  if (selectedDatasource) {
    resetAndFetchTables(selectedDatasource);
  }
};

// 处理表变化
const setTableName = (selectedDatasource) => {
  form.value.taskParams.table_name = selectedDatasource.tableName;
};

const handleChange = (value) => {
  const selectedDatasource = TablesByDataSource.value.find(
    (item) => item.id == value
  );
  if (selectedDatasource) {
    setTableName(selectedDatasource);
    // ColumnByAssettab.value = [];
    getColumnByAssetIdList(selectedDatasource.id);
  }
};
const off = () => {
  proxy.resetForm("dpModelRefs");
  // 清空表格字段数据
  // ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
};
// 保存数据
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    // 异步验证表单
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    if (
      form.value?.taskParams.type == "1" &&
      (!ColumnByAssettab.value || ColumnByAssettab.value.length == 0)
    ) {
      return proxy.$message.warning("校验未通过，请选择属性字段");
    }
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    // 如果没有 code，就调用接口获取唯一的 code
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      loading.value = false; // 结束加载状态
      form.value.code = response.data; // 设置唯一的 code
    }
    const taskParams = form.value?.taskParams;
    (taskParams.tableFields = ColumnByAssettab.value.map((item) => {
      return {
        ...item,
        code: form.value.code,
      };
    })),
      (taskParams.columnsList = ColumnByAssettab.value.map(
        ({ columnName, columnType }) => ({
          colName: columnName,
          dataType: columnType,
        })
      ));
    taskParams.columns = taskParams.tableFields.map((item) => {
      return {
        name: item.columnName,
        type: item.columnType,
        index: item.index,
      };
    });
    emit("confirm", form.value);
  } catch (error) {
    console.error("保存数据失败:", error);
    loading.value = false; // 确保错误发生时也结束加载状态
  } finally {
    loading.value = false; // 确保错误发生时也结束加载状态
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
    // getTablesByDatasourceId(datasource.datasourceId);
  } else {
    console.warn("无效的数据源信息", datasource);
  }
};
// 监听属性变化
watchEffect(() => {
  if (props.visible) {
    // 数据源
    const nodeData = deepCopy(props.currentNode.data);
    // 缺少参数时默认单文件且不删除，同步删除按 0 否、1 是回显。
    nodeData.taskParams.syncType = Number(nodeData.taskParams.syncType ?? 1);
    nodeData.taskParams.deleteAfterSync = Number(
        nodeData.taskParams.deleteAfterSync ?? 0
    );
    // 在普通对象上补齐默认值，避免监听表单字段后将用户操作重置。
    form.value = nodeData;
    ColumnByAssettab.value =
      deepCopy(props.currentNode.data.taskParams.tableFields) || [];
    if (props.currentNode.data.code) {
      handleDatasource(
        props.currentNode.data.taskParams?.readerDatasource || ""
      );
    }
  } else {
    off();
  }
});
</script>
<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}
</style>
