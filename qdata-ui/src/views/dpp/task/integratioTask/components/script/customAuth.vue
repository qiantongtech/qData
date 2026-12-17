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
    :title="form.taskParams.typeName"
    :show-close="false"
    destroy-on-close
  >
    <template #header>
      <div class="justify">
        <span class="el-dialog__title">{{ currentNode?.data?.name }}</span>
      </div>
    </template>
    <el-form
      ref="dpModelRefs"
      :model="form"
      class="column-form"
      label-width="150px"
      @submit.prevent
      v-loading="loading"
      :disabled="!editable"
      :hide-required-asterisk="!editable"
    >
      <qt-form-item
        label="节点名称"
        prop="name"
        :rules="[
          { required: true, message: '请输入节点名称', trigger: 'change' },
        ]"
      >
        <el-input
          v-if="editable"
          v-model="form.name"
          placeholder="请输入节点名称"
        />
        <div v-else class="form-readonly">{{ form.name }}</div>
      </qt-form-item>
      <qt-form-item label="类型" prop="typeName">
        <el-select
          v-if="editable"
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
          />
        </el-select>
        <div v-else class="form-readonly">
          {{ form.taskParams.typeName }}
        </div>
      </qt-form-item>

      <qt-form-item
        label="返回token变量id"
        prop="taskParams.tokenKey"
        tip="脚本认证成功返回的token将放入本变量中,API节点Header头中通过${变量id}引用"
        class="row-full"
        :rules="[
          {
            required: true,
            message: '请输入返回token变量id',
            trigger: 'change',
          },
        ]"
      >
        <el-input
          v-if="editable"
          v-model="form.taskParams.tokenKey"
          placeholder="请输入返回token变量id"
        />
        <div v-else class="form-readonly">
          {{ form.taskParams.tokenKey || "-" }}
        </div>
      </qt-form-item>

      <qt-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-if="editable"
          v-model="form.description"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
        />
        <div v-else class="form-readonly textarea">
          {{ form.description || "-" }}
        </div>
      </qt-form-item>
      <div class="btn-style mb10">
        <el-button v-if="editable" type="primary" @click="handleCompile(true)">
          编译
        </el-button>
      </div>
      <Editor
        ref="javaEditorRef"
        language="java"
        :model-value="form.taskParams.code"
        @update:model-value="handleChange"
        @query="handleQuery"
        placeholder="请输入Java代码"
        class="sql-editor row-full"
        :read-only="!editable"
      />
      <!-- <div class="h2-title mb15">输出字段</div>
      <div class="justify-between mb15" v-if="editable">
        <div class="btn-style">
          <el-button type="primary" plain @click="handleAddField()">
            <i class="iconfont-mini icon-xinzeng mr5"></i>新增
          </el-button>
        </div>
      </div>
      <el-table stripe height="240px" :data="tableFields">
        <el-table-column label="序号" type="index" width="80" align="left">
          <template #default="scope">
            <span>{{ scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="字段名称" align="left" prop="columnName">
          <template #default="scope">
            <el-input
              v-if="editable"
              v-model="scope.row.columnName"
              placeholder="请输入字段名称"
            />
            <span v-else>{{ scope.row.columnName || "-" }}</span>
          </template>
        </el-table-column>
        <el-table-column label="字段类型" align="left" prop="columnType">
          <template #default="scope">
            <el-select
              v-if="editable"
              v-model="scope.row.columnType"
              placeholder="请选择或输入"
              filterable
              allow-create
              default-first-option
            >
              <el-option label="varchar" value="varchar" />
              <el-option label="int" value="int" />
              <el-option label="bigint" value="bigint" />
              <el-option label="decimal" value="decimal" />
              <el-option label="double" value="double" />
              <el-option label="boolean" value="boolean" />
              <el-option label="datetime" value="datetime" />
              <el-option label="timestamp" value="timestamp" />
            </el-select>
            <span v-else>{{ scope.row.columnType || "-" }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="editable"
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
              @click="handleDeleteField(scope.$index)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table> -->
    </el-form>

    <template #footer>
      <el-button @click="closeDialog">关闭</el-button>
      <el-button type="primary" @click="saveData" v-if="editable"
        >保存</el-button
      >
    </template>
  </el-dialog>
  <el-dialog
    v-model="compileErrorVisible"
    :draggable="true"
    title="编译失败"
    width="800px"
    align-center
    destroy-on-close
    @closed="handleCompileDialogClosed"
  >
    <div class="hint-div mb15">
      <div class="hint-content">
        <el-icon color="#fe4f4f" size="16px">
          <InfoFilled />
        </el-icon>
        <span>
          发现
          <span class="count-number failed">{{ compileErrorLogs.length }}</span>
          个编译问题，请修改后重新编译
        </span>
      </div>
    </div>
    <el-table stripe height="360px" :data="compileErrorLogs">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template #default="scope">
          <span>{{ scope.row.lineNo || scope.$index + 1 }}</span>
        </template>
      </el-table-column>
      <el-table-column label="级别" width="80" align="center">
        <template #default="scope">
          <qt-dict-tag
            :options="compileLogLevelOptions"
            :value="scope.row.level || 'ERROR'"
          />
        </template>
      </el-table-column>
      <el-table-column
        label="问题描述"
        align="left"
        min-width="200"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="scope">
          <span>{{ scope.row.displayContent }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="90" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.lineNumber"
            type="primary"
            link
            icon="Position"
            @click="handleLocateCompileError(scope.row)"
          >
            定位
          </el-button>
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg">
          <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
          <p>暂无记录</p>
        </div>
      </template>
    </el-table>
    <template #footer>
      <el-button @click="closeCompileErrorDialog">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { v4 as uuidv4 } from "uuid";
import { Position, InfoFilled } from "@element-plus/icons-vue";
import Editor from "@/components/QtSqlEditor/editor/index1.vue";
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  nextTick,
  getCurrentInstance,
} from "vue";
import { getNodeUniqueKey, compileCheck } from "@/api/dpp/task/index.js";
import useUserStore from "@/store/system/user.js";
import { createNodeSelect } from "@/utils/dpp/opBase.js";
const { proxy } = getCurrentInstance();
const userStore = useUserStore();

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  graph: { type: Object, default: () => ({}) },
});

const emit = defineEmits(["update", "confirm"]);
const editable = computed(() => true);

const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});

let tableFields = ref([]);
let originalTableFieldsBackup = ref([]);
let inputFields = ref([]);
let loading = ref(false);
let dpModelRefs = ref();
let form = ref({});
const compileErrorVisible = ref(false);
const compileErrorLogs = ref([]);
const javaEditorRef = ref(null);
const pendingCompileLocation = ref(null);

const compileLogLevelOptions = [
  { label: "INFO", value: "INFO", elTagType: "info" },
  { label: "WARN", value: "WARN", elTagType: "warning" },
  { label: "ERROR", value: "ERROR", elTagType: "danger" },
  { label: "DEBUG", value: "DEBUG", elTagType: "info" },
];

function normalizeFields(fields = []) {
  return Array.isArray(fields)
    ? fields
        .filter((field) => field && field.columnName)
        .map((field) => ({ ...field }))
    : [];
}

function getCurrentLogTime() {
  const now = new Date();
  const pad = (value, length = 2) => String(value).padStart(length, "0");
  return `${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(
    now.getSeconds()
  )}.${pad(now.getMilliseconds(), 3)}`;
}
function getCompileResult(payload) {
  return payload?.response?.data?.data || payload?.data || payload || {};
}
function normalizeCompileLogContent(content) {
  return String(content || "").replace(/<br\s*\/?\s*>/gi, "\n");
}
function getReadableCompileMessage(message) {
  const lines = String(message || "")
    .split("\n")
    .map((line) => line.trim())
    .filter(Boolean);
  const summary = lines[0] || "Java脚本编译检查失败";
  const symbolLine = lines.find((line) => line.startsWith("符号:"));
  if (summary === "找不到符号" && symbolLine) {
    return `${summary}：${symbolLine.replace(/^符号:\s*/, "")}`;
  }
  return summary;
}
function formatCompileLog(log) {
  const content = normalizeCompileLogContent(log.content);
  const detailContent = normalizeCompileLogContent(
    log.detailContent || log.content
  );
  const messageMatch = detailContent.match(/消息:\[([\s\S]*?)\]\s*错误行:\[/);
  const lineMatch = detailContent.match(/错误行:\[([^\]]+)]/);
  const columnMatch = detailContent.match(/错误列:\[([^\]]+)]/);
  const line = lineMatch?.[1];
  const column = columnMatch?.[1];
  const lineNumber = Number(line) > 0 ? Number(line) : null;
  const columnNumber = Number(column) > 0 ? Number(column) : null;
  const positionText =
    lineNumber && columnNumber
      ? `第 ${lineNumber} 行，第 ${columnNumber} 列`
      : lineNumber
      ? `第 ${lineNumber} 行`
      : "";
  const message = messageMatch?.[1]?.trim() || content || detailContent;

  return {
    ...log,
    content,
    detailContent,
    displayContent: getReadableCompileMessage(message),
    lineNumber,
    columnNumber,
    positionText,
  };
}
function getCompileErrorLogs(payload) {
  const result = getCompileResult(payload);
  if (Array.isArray(result?.logList) && result.logList.length) {
    return result.logList.map(formatCompileLog);
  }
  const message =
    payload?.response?.data?.msg ||
    payload?.msg ||
    payload?.message ||
    result?.msg ||
    "Java脚本编译检查失败";
  const normalizedMessage = normalizeCompileLogContent(message);
  return [
    formatCompileLog({
      lineNo: 1,
      logTime: getCurrentLogTime(),
      level: "ERROR",
      stage: "Java脚本编译校验",
      content: normalizedMessage,
      detailContent: normalizedMessage,
    }),
  ];
}
function showCompileError(payload) {
  compileErrorLogs.value = getCompileErrorLogs(payload);
  compileErrorVisible.value = true;
}
function handleLocateCompileError(log) {
  if (!log.lineNumber) return;
  pendingCompileLocation.value = {
    lineNumber: log.lineNumber,
    columnNumber: log.columnNumber,
  };
  compileErrorVisible.value = false;
}
function handleCompileDialogClosed() {
  if (!pendingCompileLocation.value) return;
  const { lineNumber, columnNumber } = pendingCompileLocation.value;
  pendingCompileLocation.value = null;
  javaEditorRef.value?.goToLine(lineNumber, columnNumber);
}
function closeCompileErrorDialog() {
  pendingCompileLocation.value = null;
  compileErrorVisible.value = false;
}
async function handleCompile(flag) {
  if (flag) loading.value = true;
  if (!form.value.taskParams.code) {
    proxy.$message.error("请输入Java代码");
    if (flag) loading.value = false;
    return false;
  }

  form.value.taskParams.classPath = getClassPath(form.value.taskParams.code);
  if (!form.value.taskParams.classPath) {
    proxy.$message.warning("无法识别Java类，请检查package与class");
    if (flag) loading.value = false;
    return false;
  }
  try {
    const compileResult = await compileCheck({
      classPath: form.value.taskParams.classPath,
      code: form.value.taskParams.code,
    });
    const result = compileResult?.data || compileResult;
    const compileSuccess =
      result?.success === true ||
      (result?.success === undefined && compileResult?.code == 200);
    if (compileSuccess) {
      if (flag) {
        proxy.$message.success("编译成功");
      }
      return true;
    } else {
      showCompileError(compileResult);
      return false;
    }
  } catch (error) {
    showCompileError(error);
    return false;
  } finally {
    if (flag) loading.value = false;
  }
}
function handleChange(val) {
  form.value.taskParams.code = val;
}
function handleQuery(val) {
  console.log("handleQuery", val);
}

const guid = () => uuidv4().replace(/-/g, "").substring(0, 9).toUpperCase();

function getDefaultData() {
  const nodeKey = String(
    form.value?.code ||
      props.currentNode?.data?.code ||
      props.currentNode?.id ||
      "NODE"
  ).replace(/[^a-zA-Z0-9_]/g, "_");
  const className = "ETL_" + nodeKey + "_" + guid();
  const pkg = "tech.qiantong.qdata.spark.etl.ext";
  return `package ${pkg};

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.base.EtlBase;

import java.util.HashMap;
import java.util.Map;


public class ${className} implements EtlBase {

    /**
     * 执行方法
     * 可以使用java基础语法、jdbc、hutool、tech.qiantong.qdata.common.utils下的工具类进行数据操作
     * 注：请勿更改data的字段结构
     *
     * @param data      数据结构如下，[]下为示例数据
     *                  {"data":[{"id":1,"name":"张三"},{"id":1,"name":"张三"}]}
     * @param logParams 日志参数
     * @return 执行成功必须返回字符token, 返回0表示终止任务
     */
    @Override
    public String execute(JSONObject data, Object logParams) throws Exception {
        writeLog(logParams, "自定义token认证脚本开始执行");
        String url = "http://localhost:8080/auth/login";
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("username", "username");
        paramsMap.put("password", "password");
        HttpRequest httpRequest = HttpUtil.createRequest(Method.POST, url);
        httpRequest.timeout(60 * 1000);//超时时间，单位为毫秒
        httpRequest.body(JSONObject.toJSONString(paramsMap));
        try {
            HttpResponse httpResponse = httpRequest.execute();

            // 响应状态异常时直接终止，不再继续解析响应内容
            if (!httpResponse.isOk()) {
                writeLog(logParams, "请求token失败,失败原因:响应状态有误,状态码:" + httpResponse.getStatus());
                return "0";
            }

            String body = httpResponse.body();
            writeLog(logParams, "响应数据为:" + body);

            // 这里只做数据的提取与校验，任何一处不满足就直接返回终止标识
            JSONObject jsonObject = JSONObject.parse(body);
            String token = jsonObject == null ? null : jsonObject.getString("token");
            if (StringUtils.isBlank(token)) {
                writeLog(logParams, "请求token失败,失败原因:响应的token为空。");
                return "0";
            }

            writeLog(logParams, "获取到token为" + token);
            return token;
        } catch (Exception e) {
            writeLog(logParams, "请求token失败,失败原因:" + e.getMessage());
            return "0";
        }
    }
}
`;
}

function setDefaultJavaCode() {
  if (!editable.value) return;
  form.value.taskParams = form.value.taskParams || {};
  const code = String(form.value.taskParams.code || "").trim();
  if (!code && form.value.taskParams.hasSetDefaultCode === false) {
    form.value.taskParams.code = getDefaultData();
    form.value.taskParams.hasSetDefaultCode = true;
  }
}

function handleAddField() {
  tableFields.value.push({
    columnName: "",
    columnType: "varchar",
    source: form.value.name,
  });
}

function handleDeleteField(index) {
  tableFields.value.splice(index, 1);
}

function getClassPath(e) {
  if (!e || typeof e !== "string") return "";
  const t = e.match(/package\s+(\S*);/);
  let n = "";
  if (t && t[1]) n = t[1];
  const r = e.match(/public(?:\s+abstract)?\s+class\s+(\w+)/);
  let i = "";
  if (r && r[1]) i = r[1];
  return n && i ? n + "." + i : i || n;
}

const off = () => {
  proxy.resetForm("dpModelRefs");
  tableFields.value = [];
  inputFields.value = [];
  originalTableFieldsBackup.value = [];
};

const saveData = async () => {
  try {
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      loading.value = false;
      form.value.code = response.data;
    }
    const taskParams = form.value?.taskParams || {};
    const outputFields = normalizeFields(taskParams.inputFields);
    tableFields.value = outputFields;
    taskParams.tableFields = outputFields.map((field) => ({ ...field }));
    taskParams.outputFields = outputFields.map((field) => ({ ...field }));
    taskParams.hasSetOutputFields = true;
    taskParams.hasSetDefaultCode = true;
    console.log("🚀 ~ saveData ~ form.value:", form.value)

    loading.value = true;
    let compileResult = await handleCompile(false);
    if (!compileResult) {
      loading.value = false;
      return;
    }
    loading.value = false;
    console.log("🚀 ~ saveData ~ form.value:", form.value)

    emit("confirm", form.value);
  } catch (error) {
    console.error("保存数据失败:", error);
    loading.value = false;
  }
};

const closeDialog = () => {
  off();
  emit("update", false);
};

function deepCopy(data) {
  if (data === undefined || data === null) {
    return {};
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch {
    return {};
  }
}
let nodeOptions = ref([]);

watch(
  [() => props.visible, () => props.currentNode],
  ([visible]) => {
    if (!visible) {
      off();
      return;
    }
    form.value = deepCopy(props.currentNode?.data || {});
    nodeOptions.value = createNodeSelect(props.graph, props.currentNode.id);
    originalTableFieldsBackup.value = deepCopy(
      props.currentNode?.data?.taskParams?.inputFields || []
    );
    const taskParams = props.currentNode?.data?.taskParams || {};
    inputFields.value = taskParams.inputFields;
    const upstreamFields = normalizeFields(taskParams.inputFields);
    tableFields.value = deepCopy(upstreamFields);
    setDefaultJavaCode();
  },
  { immediate: true }
);
</script>

<style scoped lang="less">
.sql-editor {
  margin-top: 10px;
  width: 100%;
  height: 400px;
}
.blue-text {
  color: var(--qt-primary);
}
.count-number {
  font-weight: var(--qt-font-weight-bold);
}
.failed {
  color: var(--el-color-danger);
}
.hint-div {
  background-color: #fceaea;
  border: 1px solid #ffacae;
  .hint-content {
    display: flex;
    align-items: center;
  }
}
</style>

<style lang="less">
</style>
