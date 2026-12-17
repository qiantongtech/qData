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
  <div class="app-container" ref="app-container">
    <qt-guide-tip tip-id="dpp/dppDatasource.list" />

    <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
      <template #search>
        <qt-search-bar
          v-bind="searchStore"
          :params="tableStore.params"
          @query="handleQuery"
          @reset="resetQuery"
        />
      </template>

      <template #actions-data>
        <el-button
          type="primary"
          plain
          @click="handleAdd"
          v-hasPermi="['da:dataSource:add']"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #datasourceType="{ row }">
          <qt-tag-group
            v-if="row.datasourceType"
            :items="buildDatasourceTags(row.datasourceType)"
            align="center"
          />
        </template>
        <template #validFlag="{ row }">
          <el-switch
            v-model="row.validFlag"
            active-color="#13ce66"
            inactive-color="#ff4949"
            @change="handleStatusChange(row)"
            :loading="statusLoading[row.id]"
          />
        </template>
        <template #action="{ row }">
          <el-button
            link
            type="primary"
            icon="Connection"
            :loading="testConnectionLoading[row.id]"
            @click="handleTestConnection(row)"
            v-hasPermi="['da:dataSource:edit']"
            >测试连接</el-button
          >
          <el-button
            link
            type="primary"
            icon="view"
            @click="handleDetail(row)"
            v-hasPermi="['da:dataSource:edit']"
            >详情</el-button
          >
          <el-popover placement="bottom" :width="100" trigger="click">
            <template #reference>
              <el-button link type="primary" icon="ArrowDown"> 更多 </el-button>
            </template>
            <div class="butgdlist">
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(row)"
                v-hasPermi="['da:dataSource:edit']"
                >修改连接</el-button
              >
              <el-button
                link
                type="danger"
                icon="Delete"
                @click="handleDelete(row)"
                v-hasPermi="['da:dataSource:remove']"
                >删除连接</el-button
              >
            </div>
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 新增或修改数据连接对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      width="1200px"
      :append-to="$refs['app-container']"
      draggable
      class="datasource-wizard-dialog"
    >
      <template #header="{ titleId, titleClass }">
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>

      <qt-steps
        :steps="stepsList"
        :active-step="currentStep"
        :is-dialog="true"
        @change="handleStepChange"
      />

      <!-- 新增模式：第一步：选择数据连接类型 -->
      <div v-show="currentStep === 0 && isAddMode">
        <DatasourceTypeSelector v-model="form.datasourceType" />
      </div>

      <!-- 新增模式：第二步 / 修改模式：第一步：填写或修改连接信息 -->
      <DatasourceForm
        v-if="
          (isAddMode && currentStep === 1) || (!isAddMode && currentStep === 0)
        "
        ref="datasourceFormRef"
        v-model="form"
        :datasource-type="form.datasourceType"
        :mode="isAddMode ? 'add' : 'edit'"
        :show-datasource-type="true"
        :dict-options="{ sys_disable: toValue(dicts.sys_disable) }"
        @field-change="handleFieldChange"
      />

      <!-- 新增模式：第三步 / 修改模式：第二步：测试连接并保存 -->
      <div v-show="confirmStepVisible" class="step-three-content">
        <DatasourceConfirmStep
          ref="confirmStepRef"
          :form="form"
          @loading-change="(val) => (testLoading = val)"
          @diagnosis-change="onDiagnosisChange"
        />
      </div>

      <template #footer>
        <div class="dialog-footer">
          <!-- 新增模式第一步：选择数据连接类型 -->
          <div v-if="isAddMode && currentStep === 0" class="footer-right">
            <el-button @click="cancel">取消</el-button>
            <el-button type="primary" @click="handleNextStep">下一步</el-button>
          </div>

          <!-- 新增模式第二步 / 修改模式第一步：填写或修改连接信息 -->
          <div
            v-if="
              (isAddMode && currentStep === 1) ||
              (!isAddMode && currentStep === 0)
            "
            class="footer-right"
          >
            <el-button @click="handlePrevStep">上一步</el-button>
            <el-button @click="cancel">取消</el-button>
            <el-button type="primary" @click="handleNextStep">下一步</el-button>
          </div>

          <!-- 新增模式第三步 / 修改模式第二步：测试连接并保存 -->
          <div v-if="confirmStepVisible" class="footer-right">
            <el-button @click="handlePrevStep">返回修改</el-button>
            <el-button
              type="primary"
              :loading="testLoading"
              @click="submitForm(true)"
            >
              测试连接
            </el-button>
            <el-button type="primary" :loading="btnLoading" @click="submitForm">
              保存
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- 列表测试连接结果弹窗 -->
    <el-dialog
      title="测试连接结果"
      v-model="openTestResultDialog"
      width="1200px"
      class="datasource-wizard-dialog"
      :append-to="$refs['app-container']"
    >
      <DatasourceConfirmStep
        ref="listConfirmStepRef"
        :form="listTestForm"
        @loading-change="(val) => (listTestLoading = val)"
      />
      <template #footer>
        <div class="dialog-footer">
          <div class="footer-right">
            <el-button plain @click="closeTestResultDialog">关闭</el-button>
            <el-button
              type="primary"
              :loading="listTestLoading"
              @click="retryListTestConnection"
            >
              测试连接
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DppDataSource">
import {
  reactive,
  ref,
  getCurrentInstance,
  toValue,
  computed,
  watch,
  nextTick,
} from "vue";
import { ElMessageBox } from "element-plus";
import {
  listDaDatasource,
  getDaDatasource,
  removeDppOrDa,
  addDaDatasource,
  listDaDatasourceByProjectCode,
  updateDaDatasource,
  editDatasourceStatus,
} from "@/api/da/dataSource/dataSource";
import { encrypt, isDecrypted } from "@/utils/aesEncrypt";
import useUserStore from "@/store/system/user";
import {
  getDatasourceActive,
  getDatasourceTypes,
} from "@/components/QtDatasource/utils";
import DatasourceConfirmStep from "@/views/da/datasource/DatasourceConfirmStep.vue";
import DatasourceTypeSelector from "@/views/da/datasource/DatasourceTypeSelector.vue";
import DatasourceForm from "@/views/da/datasource/DatasourceForm.vue";
import { useRoute } from "vue-router";

const DatasourceFlag = "datasource";

const stepsListAdd = [
  { title: "选择数据连接类型" },
  { title: "填写连接信息" },
  { title: "测试连接并保存" },
];

const stepsListEdit = [{ title: "修改连接信息" }, { title: "测试连接并保存" }];

const currentStep = ref(0);
const isAddMode = computed(() => title.value === "新增数据连接");
const confirmStepVisible = computed(
  () =>
    (isAddMode.value && currentStep.value === 2) ||
    (!isAddMode.value && currentStep.value === 1)
);
const stepsList = computed(() =>
  isAddMode.value ? stepsListAdd : stepsListEdit
);

const { proxy } = getCurrentInstance();

const dicts = proxy.useDict("sys_disable");
const userStore = useUserStore();
const route = useRoute();
const type = route.query.type || null;

const open = ref(false);
const openTestResultDialog = ref(false);
const title = ref("");
const btnLoading = ref(false);
const testLoading = ref(false);
const listTestLoading = ref(false);
const testConnectionLoading = ref({});
const statusLoading = reactive({});
// 保存 DatasourceConfirmStep 组件传出的诊断结果
const currentDiagnosis = ref(null);
const listTestForm = reactive({
  id: null,
  datasourceName: null,
  datasourceType: null,
  ip: null,
  port: null,
  username: null,
});
const datasourceFormRef = ref(null);
// DatasourceConfirmStep 组件引用
const confirmStepRef = ref(null);
const listConfirmStepRef = ref(null);

const form = ref({
  projectNameListStr: "-",
  projectNameList: [],
  projectIdList: [],
  projectList: [],
});

// QtTable 逻辑
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "数据连接名称",
      prop: "datasourceName",
      align: "left",
      width: 240,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "描述",
      prop: "description",
      align: "left",
      width: 240,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "数据连接类型",
      prop: "datasourceType",
      slot: "datasourceType",
      width: 150,
    },
    {
      label: "状态",
      prop: "validFlag",
      slot: "validFlag",
    },
    {
      label: "创建人",
      prop: "createBy",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      width: 160,
    },
    {
      label: "操作",
      width: 200,
      fixed: "right",
      slot: "action",
    },
  ],
  func: getListWrapper,
  params: {
    datasourceName: null,
    datasourceType: null,
    ip: null,
  },
});

const searchStore = reactive({
  items: [
    {
      label: "数据连接名称",
      prop: "datasourceName",
      align: "left",
      component: {
        is: "input",
      },
    },
    {
      label: "数据连接类型",
      prop: "datasourceType",
      type: "select",
      component: { is: "select", options: getDatasourceTypes(DatasourceFlag) },
    },
    {
      label: "IP",
      prop: "ip",
      component: {
        is: "input",
      },
    },
  ],
});

function buildDatasourceTags(datasourceType) {
  return [
    {
      datasourceType,
      label: getDatasourceActive(datasourceType)?.label || datasourceType,
    },
  ];
}

function getListWrapper(params) {
  if (type == 1) {
    params.projectId = userStore.projectId;
    params.projectCode = userStore.projectCode;
    return listDaDatasourceByProjectCode(params);
  }
  return listDaDatasource(params);
}

function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

function resetQuery() {
  handleQuery();
}

// 监听项目切换，刷新列表
watch(
  () => userStore.projectCode,
  () => {
    handleQuery();
  },
  { immediate: true }
);

// 处理字段变化
function handleFieldChange({ field, value }) {
  // 处理特殊字段变化，例如 Kerberos 或 SSL 开关
  if (field.prop === "useKerberos") {
    handleKerberosChange(value);
  } else if (field.prop === "useSSL") {
    handleSSLChange();
  }
}

// 数据连接类型 change 事件
function handleDatasourceChange(type) {
  form.value.useSSL = 0;
  form.value.sslConfig = {};
  form.value.useKerberos = 0;
  form.value.kerberosConfig = {};
  if (type == "ClickHouse" && !form.value.protocol) {
    form.value.protocol = "HTTP";
  }
  if (isOceanBaseDatasource(type)) {
    form.value.port = form.value.port || "2881";
  }
}

function handleKerberosChange(val) {
  if (val === 0) {
    form.value.kerberosConfig = {};
  } else {
    form.value.username = "";
    form.value.password = "";
    form.value.kerberosConfig = {};
  }
}

function handleSSLChange() {
  form.value.sslConfig = {};
}

// 取消按钮
function cancel() {
  open.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    projectNameList: [],
    projectIdList: [],
    projectList: [],
    datasourceName: null,
    datasourceType: null,
    datasourceConfig: null,
    ip: null,
    port: null,
    listCount: null,
    syncCount: null,
    dataSize: null,
    description: null,
    validFlag: false,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
    allowOperate: 0,
    useSSL: 0,
    sslConfig: {},
    useKerberos: 0,
    kerberosConfig: {},
  };
  currentDiagnosis.value = null;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  currentStep.value = 0;
  if (type == 1) {
    form.value.isDaOrDpp = true;
    form.value.projectList = [
      {
        projectId: userStore.projectId,
        projectCode: userStore.projectCode,
        dppAssigned: true,
      },
    ];
  } else {
    form.value.isDaOrDpp = false;
    form.value.projectList = [];
  }
  open.value = true;
  title.value = "新增数据连接";
}

function handleNextStep() {
  return new Promise((resolve) => {
    // 第一步（新增模式）：选择数据连接类型
    if (isAddMode.value && currentStep.value === 0) {
      if (!form.value.datasourceType) {
        proxy.$modal.msgWarning("请选择数据连接类型");
        resolve(false);
        return;
      }
      handleDatasourceChange(form.value.datasourceType);
      currentStep.value++;
      // 进入第二步前，让表单组件同步数据
      nextTick(() => {
        if (datasourceFormRef.value) {
          datasourceFormRef.value.syncFromProps();
        }
        resolve(true);
      });
      return;
    }

    // 第二步（新增模式）或第一步（修改模式）：需要验证表单
    if (
      (isAddMode.value && currentStep.value === 1) ||
      (!isAddMode.value && currentStep.value === 0)
    ) {
      if (!datasourceFormRef.value) {
        currentStep.value++;
        nextTick(() => {
          confirmStepRef.value?.diagnose({ connection: buildTestData() });
          resolve(true);
        });
        return;
      }
      datasourceFormRef.value
        .validate()
        .then((valid) => {
          if (!valid) {
            proxy.$modal.msgWarning("请填写完整的表单信息");
            resolve(false);
            return;
          }
          // 验证通过后，同步表单数据到父组件
          datasourceFormRef.value.syncToParent();
          currentStep.value++;
          // 进入确认步骤后调用 DatasourceConfirmStep 的 diagnose 方法
          nextTick(() => {
            confirmStepRef.value?.diagnose({ connection: buildTestData() });
            resolve(true);
          });
        })
        .catch(() => {
          proxy.$modal.msgWarning("请填写完整的表单信息");
          resolve(false);
        });
      return;
    }

    resolve(false);
  });
}

function handlePrevStep() {
  return new Promise((resolve) => {
    if (currentStep.value <= 0) {
      resolve(false);
      return;
    }
    // 新增模式从第二步回到第一步时，保留已填写的基础字段
    if (isAddMode.value && currentStep.value === 1) {
      if (datasourceFormRef.value) {
        datasourceFormRef.value.syncToParent();
      }
      const keepFields = {
        datasourceName: form.value.datasourceName,
        datasourceType: form.value.datasourceType,
        projectList: form.value.projectList,
        projectNameList: form.value.projectNameList,
        projectIdList: form.value.projectIdList,
        isDaOrDpp: form.value.isDaOrDpp,
      };
      reset();
      Object.assign(form.value, keepFields);
    }
    currentStep.value--;
    resolve(true);
  });
}

async function handleStepChange(targetIndex) {
  if (targetIndex === currentStep.value) return;

  if (targetIndex > currentStep.value) {
    // 向后点击步骤时，逐步校验前进
    while (currentStep.value < targetIndex) {
      const success = await handleNextStep();
      if (!success) break;
    }
  } else {
    // 向前点击步骤时，逐步回退
    while (currentStep.value > targetIndex) {
      const success = await handlePrevStep();
      if (!success) break;
    }
  }
}

// 接收 DatasourceConfirmStep 传出的诊断结果
function onDiagnosisChange(result) {
  currentDiagnosis.value = result;
}

function isOdpsDatasource(type) {
  return String(type || "").toUpperCase() === "ODPS";
}

function isOceanBaseDatasource(type) {
  const datasourceType = String(type || "").toUpperCase();
  return (
    datasourceType === "OCEANBASE" || datasourceType === "OCEANBASE_ORACLE"
  );
}

function buildOdpsDatasourceConfig(source) {
  const projectName =
    source.projectName || source.project_name || source.dbname || "";
  const endpoint = source.endpoint || source.endPoint || source.end_point || "";
  const accessId =
    source.accessId ||
    source.access_id ||
    source.accessKeyId ||
    source.username ||
    "";
  const accessKey =
    source.accessKey ||
    source.access_key ||
    source.accessKeySecret ||
    source.password ||
    "";
  return JSON.stringify({
    projectName,
    project_name: projectName,
    dbname: projectName,
    username: accessId,
    password: accessKey,
    endpoint,
    endPoint: endpoint,
    end_point: endpoint,
    accessId,
    access_id: accessId,
    accessKey,
    access_key: accessKey,
    allowOperate: source.allowOperate,
  });
}

// 构建测试连接数据
function buildTestData() {
  const testForm = { ...form.value };

  if (isOdpsDatasource(testForm.datasourceType)) {
    testForm.username = testForm.accessId;
    testForm.password = testForm.accessKey;
    testForm.datasourceConfig = buildOdpsDatasourceConfig(testForm);
    return testForm;
  }

  // 处理密码加密逻辑
  if (testForm.id != null) {
    // 修改时检查密码是否需要重新加密
    if (old_password !== testForm.password || !isDecrypted(testForm.password)) {
      testForm.password = encrypt(testForm.password);
    }
  } else {
    // 新增时直接加密密码
    testForm.password = encrypt(testForm.password);
  }

  // 构造 datasourceConfig
  let configObj = {};
  const c = testForm.config;
  if (typeof c === "string" && c.trim() !== "") {
    try {
      configObj = JSON.parse(c) || {};
    } catch (e) {
      configObj = {};
    }
  } else if (typeof c === "object" && c) {
    configObj = c;
  }
  if (testForm.datasourceType === "ClickHouse") {
    configObj.protocol = (testForm.protocol || "HTTP").toUpperCase();
  }
  const saveConfigTest = JSON.stringify(configObj);

  testForm.datasourceConfig = JSON.stringify({
    username: testForm.username,
    password: testForm.password,
    dbname: testForm.dbname,
    sid: testForm.sid,
    keyId: testForm.keyId,
    keySecret: testForm.keySecret,
    feHttpPort: testForm.feHttpPort,
    bucket: testForm.bucket,
    endpoint: testForm.endpoint,
    domain: testForm.domain,
    config: saveConfigTest,
    allowOperate: testForm.allowOperate,
    useSSL: testForm.useSSL,
    sslConfig: testForm.useSSL === 1 ? testForm.sslConfig : {},
    useKerberos: testForm.useKerberos,
    kerberosConfig: testForm.useKerberos === 1 ? testForm.kerberosConfig : {},
  });

  delete testForm.sslConfig;
  delete testForm.useSSL;
  delete testForm.kerberosConfig;
  delete testForm.useKerberos;

  return testForm;
}

let old_password;

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  getDaDatasource(row.id).then((response) => {
    form.value = response.data;
    form.value.projectIdList = form.value.projectList.map(
      (item) => item.projectId
    );
    form.value.projectNameList = form.value.projectList.map(
      (item) => item.projectName
    );

    // 拆解 datasourceConfig
    if (form.value.datasourceConfig) {
      const config = JSON.parse(form.value.datasourceConfig);

      form.value.username = config.username;
      form.value.password = config.password;
      form.value.catalogName = config.catalogName;
      form.value.dbname =
        config.dbname || config.projectName || config.project_name;
      form.value.accessId =
        config.accessId ||
        config.access_id ||
        config.accessKeyId ||
        config.username ||
        form.value.username;
      form.value.accessKey =
        config.accessKey ||
        config.access_key ||
        config.accessKeySecret ||
        config.password ||
        form.value.password;
      form.value.sid = config.sid;
      if (config.feHttpPort) form.value.feHttpPort = config.feHttpPort;
      if (config.keyId) form.value.keyId = config.keyId;
      if (config.keySecret) form.value.keySecret = config.keySecret;
      if (config.bucket) form.value.bucket = config.bucket;
      if (config.endpoint) form.value.endpoint = config.endpoint;
      if (config.domain) form.value.domain = config.domain;
      if (config.config) {
        form.value.config = config.config;
        if (typeof config.config === "string") {
          try {
            const inner = JSON.parse(config.config);
            if (inner && inner.protocol) {
              form.value.protocol = inner.protocol;
            }
          } catch (e) {}
        } else if (typeof config.config === "object" && config.config) {
          if (config.config.protocol) {
            form.value.protocol = config.config.protocol;
          }
        }
      }
      form.value.allowOperate =
        config.allowOperate !== undefined ? config.allowOperate : 0;

      // 从 datasourceConfig 中读取 useKerberos 和 kerberosConfig
      form.value.useKerberos =
        config.useKerberos !== undefined ? config.useKerberos : 0;
      form.value.kerberosConfig = config.kerberosConfig || {};

      // 从 datasourceConfig 中读取 useSSL 和 sslConfig
      form.value.useSSL = config.useSSL !== undefined ? config.useSSL : 0;
      if (typeof config.sslConfig === "string") {
        try {
          form.value.sslConfig = JSON.parse(config.sslConfig);
        } catch (e) {
          form.value.sslConfig = {};
        }
      } else {
        form.value.sslConfig = config.sslConfig || {};
      }
    }

    form.value.projectListOld = form.value.projectIdList;
    old_password = form.value.password;
    open.value = true;
    title.value = "修改数据连接";
    currentStep.value = 0;
    // 编辑模式下，表单组件同步数据
    nextTick(() => {
      if (datasourceFormRef.value) {
        datasourceFormRef.value.syncFromProps();
      }
    });
  });
}

/** 详情按钮操作 */
function handleDetail(row) {
  proxy.$router.push({
    path: "/dpp/dataSource/detail",
    query: { id: row.id },
  });
}

/** 测试连接操作 */
function handleTestConnection(row) {
  if (testConnectionLoading.value[row.id]) return;
  testConnectionLoading.value[row.id] = true;
  // 先获取数据连接详情，用于弹窗展示概览信息
  getDaDatasource(row.id)
    .then((detailResp) => {
      const detailData = detailResp.data;
      listTestForm.id = detailData.id;
      listTestForm.datasourceName = detailData.datasourceName;
      listTestForm.datasourceType = detailData.datasourceType;
      listTestForm.ip = detailData.ip;
      listTestForm.port = detailData.port;

      // 拆解 datasourceConfig，提取用户名用于展示
      if (detailData.datasourceConfig) {
        try {
          const config = JSON.parse(detailData.datasourceConfig);
          listTestForm.username =
            config.username ||
            config.accessId ||
            config.access_id ||
            config.accessKeyId ||
            detailData.username;
        } catch (e) {
          console.error("解析 datasourceConfig 失败", e);
        }
      }

      // 执行实际测试连接（仅传 ID，让后端使用已保存的配置进行测试）
      runListTestConnection(row.id);
    })
    .catch(() => {
      testConnectionLoading.value[row.id] = false;
    });
}

function runListTestConnection(id) {
  // 先打开对话框，确保子组件已挂载
  openTestResultDialog.value = true;
  // 对话框打开后，调用 DatasourceConfirmStep 的 diagnose 方法
  nextTick(() => {
    listConfirmStepRef.value?.diagnose({ datasourceId: id }).finally(() => {
      testConnectionLoading.value[id] = false;
    });
  });
}

function closeTestResultDialog() {
  openTestResultDialog.value = false;
}

function retryListTestConnection() {
  if (!listTestForm.id) return;
  nextTick(() => {
    listConfirmStepRef.value?.diagnose({ datasourceId: listTestForm.id });
  });
}

/** 提交按钮 */
function submitForm(isTestConnection) {
  // 测试连接：先验证表单
  if (isTestConnection === true) {
    if (!datasourceFormRef.value) {
      nextTick(() => {
        confirmStepRef.value?.diagnose({ connection: buildTestData() });
      });
      return;
    }
    datasourceFormRef.value
      .validate()
      .then((valid) => {
        if (!valid) {
          proxy.$modal.msgWarning("请填写完整的表单信息");
          return;
        }
        datasourceFormRef.value.syncToParent();
        nextTick(() => {
          confirmStepRef.value?.diagnose({ connection: buildTestData() });
        });
      })
      .catch(() => {
        proxy.$modal.msgWarning("请填写完整的表单信息");
      });
    return;
  }

  // 保存：先验证表单
  if (!datasourceFormRef.value) {
    doSubmit();
    return;
  }
  datasourceFormRef.value
    .validate()
    .then((valid) => {
      if (!valid) {
        proxy.$modal.msgWarning("请填写完整的表单信息");
        return;
      }
      datasourceFormRef.value.syncToParent();
      doSubmit();
    })
    .catch(() => {
      proxy.$modal.msgWarning("请填写完整的表单信息");
    });
}

function doSubmit() {
  btnLoading.value = true;
  const submitData = { ...form.value };

  const handleSavePromise = (promise, data, isUpdate) => {
    promise
      .then(() => {
        proxy.$modal.msgSuccess(isUpdate ? "修改成功" : "新增成功");
        open.value = false;
        handleQuery();
        btnLoading.value = false;
      })
      .catch((err) => {
        if (err.code == 10001 && data.validFlag === true) {
          ElMessageBox.confirm(
            "连接测试未通过，暂无法启用。请检查连接配置后重试；如继续保存，连接状态将自动调整为“禁用”。",
            "提示",
            {
              confirmButtonText: "保存",
              cancelButtonText: "取消",
              type: "warning",
            }
          )
            .then(() => {
              data.validFlag = false;
              const api = isUpdate ? updateDaDatasource : addDaDatasource;
              handleSavePromise(api(data), data, isUpdate);
            })
            .catch(() => {
              btnLoading.value = false;
            });
        } else {
          btnLoading.value = false;
        }
      });
  };

  const buildConfigJson = (source) => {
    let obj = {};
    const c = source.config;
    if (typeof c === "string" && c.trim() !== "") {
      try {
        obj = JSON.parse(c) || {};
      } catch (e) {
        obj = {};
      }
    } else if (typeof c === "object" && c) {
      obj = c;
    }
    if (source.datasourceType === "ClickHouse") {
      obj.protocol = (source.protocol || "HTTP").toUpperCase();
    }
    return JSON.stringify(obj);
  };

  const finishConfig = (source) => {
    source.datasourceConfig = JSON.stringify({
      username: source.username,
      password: source.password,
      catalogName: source.catalogName,
      dbname: source.dbname,
      sid: source.sid,
      keyId: source.keyId,
      keySecret: source.keySecret,
      feHttpPort: source.feHttpPort,
      bucket: source.bucket,
      endpoint: source.endpoint,
      domain: source.domain,
      config: buildConfigJson(source),
      allowOperate: source.allowOperate,
      useSSL: source.useSSL,
      sslConfig: source.useSSL === 1 ? source.sslConfig : {},
      useKerberos: source.useKerberos,
      kerberosConfig: source.useKerberos === 1 ? source.kerberosConfig : {},
    });

    // 删除外层冗余字段，避免重复传递
    delete source.sslConfig;
    delete source.useSSL;
    delete source.kerberosConfig;
    delete source.useKerberos;
  };

  const proceedSubmit = () => {
    if (submitData.id != null) {
      if (isOdpsDatasource(submitData.datasourceType)) {
        submitData.username = submitData.accessId;
        submitData.password = submitData.accessKey;
        submitData.datasourceConfig = buildOdpsDatasourceConfig(submitData);
        submitData.projectListOld = (submitData.projectListOld || []).filter(
          (item) => !(submitData.projectList || []).includes(item)
        );
        handleSavePromise(updateDaDatasource(submitData), submitData, true);
        return;
      }

      if (
        old_password !== submitData.password ||
        !isDecrypted(submitData.password)
      ) {
        submitData.password = encrypt(submitData.password);
      }
      finishConfig(submitData);
      submitData.projectListOld = (submitData.projectListOld || []).filter(
        (item) => !(submitData.projectList || []).includes(item)
      );
      handleSavePromise(updateDaDatasource(submitData), submitData, true);
      return;
    }

    if (isOdpsDatasource(submitData.datasourceType)) {
      submitData.username = submitData.accessId;
      submitData.password = submitData.accessKey;
      submitData.datasourceConfig = buildOdpsDatasourceConfig(submitData);
      handleSavePromise(addDaDatasource(submitData), submitData, false);
      return;
    }

    submitData.password = encrypt(submitData.password);
    finishConfig(submitData);
    handleSavePromise(addDaDatasource(submitData), submitData, false);
  };

  const hasError =
    currentDiagnosis.value &&
    (currentDiagnosis.value.overallStatus === "FAIL" ||
      currentDiagnosis.value.errorCount > 0);

  // 预期状态：新建默认为启用，编辑则保持原有状态
  const intendToEnable = submitData.id == null ? true : submitData.validFlag;

  if (hasError && intendToEnable) {
    ElMessageBox.confirm(
      "连接测试未通过，暂无法启用。请检查连接配置后重试；如继续保存，连接状态将自动调整为“禁用”。",
      "提示",
      {
        confirmButtonText: "保存",
        cancelButtonText: "取消",
        type: "warning",
      }
    )
      .then(() => {
        submitData.validFlag = false;
        proceedSubmit();
      })
      .catch(() => {
        btnLoading.value = false;
      });
    return;
  }

  submitData.validFlag = intendToEnable;
  proceedSubmit();
}

/** 删除按钮操作 */
function handleDelete(row) {
  proxy.$modal
    .confirm('是否确认删除数据连接编号为"' + row.id + '"的数据项？')
    .then(() => removeDppOrDa(row.id, type))
    .then(() => {
      handleQuery();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

/** 改变启用状态值 */
function handleStatusChange(row) {
  const text = row.validFlag === true ? "启用" : "禁用";
  const status = row.validFlag === true ? 1 : 0;
  // 先临时记录，弹窗取消时还原
  const tempVal = row.validFlag;
  proxy.$modal
    .confirm("确认要" + text + ' "' + row.datasourceName + '" 数据连接吗？')
    .then(() => {
      statusLoading[row.id] = true;
      editDatasourceStatus(row.id, status)
        .then(() => {
          proxy.$modal.msgSuccess(text + "成功");
        })
        .catch((error) => {
          // 接口失败/取消弹窗，恢复开关
          row.validFlag = tempVal;
          if (error.code === 10001) {
            ElMessageBox.alert(error.msg, "提示", {
              cancelButtonText: "取消",
              type: "warning",
            }).finally(() => {
              row.validFlag = tempVal;
              statusLoading[row.id] = false;
              handleQuery();
            });
          } else {
            ElMessageBox.alert(error.msg, "提示", {
              confirmButtonText: "确定",
              type: "warning",
            });
          }
        })
        .finally(() => {
          statusLoading[row.id] = false;
          handleQuery();
        });
    })
    .catch(() => {
      row.validFlag = !row.validFlag;
    });
}
</script>

<style lang="scss" scoped>
.datasource-wizard-dialog {
  :deep(.el-dialog__body) {
    padding-top: 0;
  }
}

.butgdlist .el-button {
  margin-left: 0;
}
</style>
