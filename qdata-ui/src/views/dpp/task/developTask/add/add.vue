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
    draggable
    class="dialog"
    :title="isShellScript && !info && !taskDetails ? t('dpp.shell.createTitle') : title"
    width="60%"
    :append-to="$refs['app-container']"
  >
    <el-form
      ref="daDiscoveryTaskRef"
      :model="form"
      label-width="146px"
      class="column-form"
      @submit.prevent
      :disabled="taskDetails"
    >
      <div class="h2-title row-full">{{ isShellScript ? t('dpp.shell.basicInfo') : '基本信息' }}</div>
      <el-form-item
        :label="isShellScript ? t('dpp.shell.category') : '任务类目'"
        prop="catCode"
        :rules="[
          {
            required: !taskDetails,
            message: '请选择任务类目',
            trigger: 'change',
          },
        ]"
      >
        <el-tree-select
          :default-expanded-keys="defaultExpandedCats"
          filterable
          v-model="form.catCode"
          :data="deptOptions"
          :props="{ value: 'code', label: 'name', children: 'children' }"
          value-key="id"
          placeholder="请选择任务类目"
          check-strictly
          @node-click="handleNodeClick"
        />
      </el-form-item>
      <el-form-item
        :label="isShellScript ? t('dpp.shell.name') : '任务名称'"
        prop="name"
        :rules="[
          {
            required: true,
            message: '请输入任务名称',
            trigger: 'blur',
          },
          {
            validator: (rule, value, callback) => {
              if (value && value.trim() === '') {
                callback(new Error('请输入任务名称'));
              } else {
                callback();
              }
            },
            trigger: 'blur',
          },
        ]"
      >
        <el-input
          v-if="!taskDetails"
          v-model="form.name"
          :placeholder="
            processType === 'STREAM'
              ? '建议格式：业务域_源到目标_指标名_实时或流式'
              : '建议格式：业务域_源到目标_指标名_全量或增量_周期'
          "
          maxlength="50个字符"
        />
        <div class="form-readonly" v-else>{{ form.name }}</div>
      </el-form-item>

      <el-form-item
        :label="isShellScript ? t('dpp.shell.owner') : '责任人'"
        prop="personCharge"
        :rules="[
          {
            required: !taskDetails,
            message: '请选择责任人',
            trigger: 'change',
          },
        ]"
      >
        <el-tree-select
          filterable
          v-model="form.personCharge"
          :data="userList"
          :props="{
            value: 'userId',
            label: 'nickName',
            children: 'children',
          }"
          value-key="ID"
          placeholder="任务维护责任人，用于异常跟进和追溯"
          check-strictly
          @change="handleContactChange"
        />
      </el-form-item>
      <el-form-item
        :label="isShellScript ? t('dpp.shell.contactNumber') : '联系电话'"
        prop="contactNumber"
        :rules="[
          {
            pattern: /^(?:(?:\+|00)86)?1[3-9]\d{9}$/,
            message: '请输入有效的手机号码',
            trigger: 'blur',
          },
        ]"
      >
        <el-input
          v-if="!taskDetails"
          v-model="form.contactNumber"
          placeholder="责任人联系电话，随责任人自动带出"
          disabled
        />
        <div class="form-readonly" v-else>{{ form.contactNumber }}</div>
      </el-form-item>
      <qt-form-item
        :label="isShellScript ? t('dpp.shell.scriptType') : '脚本类型'"
        prop="typaCode"
        :rules="[
          {
            required: !taskDetails,
            message: isShellScript ? t('dpp.shell.chooseTaskType') : '请选择脚本类型',
            trigger: 'change',
          },
        ]"
        tip=""
      >
        <el-select
          filterable
          :disabled="info"
          v-model="form.typaCode"
          :placeholder="taskDetails ? '-' : (isShellScript ? t('dpp.shell.chooseTaskType') : '请选择脚本类型')"
          style="width: 100%"
          @change="handleScriptTypeChange"
        >
          <template #prefix>
            <img
              v-if="form.typaCode"
              :src="getScriptTypeIcon(form.typaCode)"
              class="prefix-icon"
              alt=""
            />
          </template>
          <el-option
            v-for="item in scriptTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
            :disabled="item.disabled"
          >
            <div class="option-content">
              <img
                :src="getScriptTypeIcon(item.value)"
                class="option-icon"
                alt=""
              />
              <span class="option-text">{{ item.label }}</span>
            </div>
          </el-option>
        </el-select>
      </qt-form-item>
      <qt-form-item
        label="执行策略"
        prop="executionType"
        tip="定义任务节点的执行组织方式"
        :rules="[
          {
            required: !taskDetails,
            message: '请选择执行策略',
            trigger: 'change',
          },
        ]"
      >
        <el-select
          v-if="!taskDetails"
          class="el-form-input-width"
          v-model="form.executionType"
          placeholder="请选择执行策略"
          style="width: 100%"
        >
          <el-option
            v-for="dict in dpp_etl_task_execution_type"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          ></el-option>
        </el-select>
        <div class="form-readonly" v-else>
          {{
            dpp_etl_task_execution_type.find(
              (item) => item.value == form.executionType
            )?.label || "-"
          }}
        </div>
      </qt-form-item>
      <qt-form-item
        v-if="showCrontab"
        label="调度周期"
        prop="crontab"
        tip="定义任务自动触发的时间和频率"
        :rules="[
          {
            required: !taskDetails,
            message: '请配置调度周期',
            trigger: ['blur', 'change'],
          },
        ]"
      >
        <el-input
          v-if="!taskDetails"
          v-model="form.crontab"
          placeholder="请配置调度周期"
          readonly
        >
          <template #append>
            <el-button
              type="primary"
              @click="handleShowCron"
              class="qt-btn-theme"
            >
              配置
              <i
                class="el-icon-time el-icon--right"
                style="color: inherit !important"
              ></i>
            </el-button>
          </template>
        </el-input>
        <div class="form-readonly" v-else>{{ form.crontab }}</div>
      </qt-form-item>

      <el-form-item label="任务状态" prop="releaseState">
        <el-radio-group
          style="width: 100%"
          v-model="form.releaseState"
          :disabled="!!saveConfig"
          class="el-form-input-width"
          v-if="!taskDetails"
        >
          <el-radio
            v-for="dict in statusOptions"
            :key="dict.value"
            :value="dict.value"
            :disabled="dict.value == 1"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
        <div class="form-readonly" v-else>
          {{
            dpp_etl_task_status.find((item) => item.value == form.releaseState)
              ?.label || "-"
          }}
        </div>
      </el-form-item>
      <el-form-item :label="isShellScript ? t('dpp.shell.description') : '描述'" prop="description" class="row-full">
        <el-input
          v-if="!taskDetails"
          v-model="form.description"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
        />
        <div class="form-readonly" v-else>
          {{ form.description || "-" }}
        </div>
      </el-form-item>
      <div v-if="String(form.typaCode) !== '6'" class="h2 row-full" @click="templateShow = !templateShow">
        > 使用模板
      </div>
      <template v-if="String(form.typaCode) !== '6' && (templateAct.sqlData.id || templateShow)">
        <div
          class="h2-template row-full"
          :class="{
            'is-flink-template': isFlinkScript,
          }"
          v-loading="tempLoading"
        >
          <div
            class="h2-item"
            v-for="item in templateList"
            :key="item.id"
            v-if="templateList.length > 0"
            :class="{ act: templateAct.sqlData.id == item.id }"
            @click="handleTemplate(item)"
          >
            <div class="h2-item-title">{{ item.name }}</div>
            <div class="h2-item-editor">
              <CodeShow
                v-model="item.content"
                :config="{
                  renderSideBySide: false,
                  fontSize: 9,
                  scrollbar: {
                    vertical: 'hidden',
                    horizontal: 'hidden',
                  },
                }"
              />
            </div>
          </div>
          <div class="emptyBg" v-else>
            <img
              src="@/assets/common/images/empty-state/empty-nodata.png"
              alt=""
            />
            <p>暂无记录</p>
          </div>
        </div>
        <pagination
          class="row-full"
          layout="prev, pager, next"
          v-show="total > 0"
          :total="total"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          @pagination="getList"
        />
      </template>
    </el-form>

    <template #footer>
      <div style="text-align: right">
        <template v-if="info">
          <el-button @click="closeDialog">关闭</el-button>
          <el-button type="primary" @click="saveClose" v-if="!taskDetails && !route.query.info" :loading="saveLoading"
            >保存</el-button
          >
        </template>
        <template v-else>
          <el-button @click="closeDialog">取消</el-button>
          <el-button :loading="saveLoading" @click="saveClose">
            {{ String(form.typaCode) === "6" ? t('dpp.shell.createOnly') : "仅保存" }}
          </el-button>
          <el-button type="primary" :loading="saveLoading" @click="saveData">
            {{ String(form.typaCode) === "6" ? t('dpp.shell.createAndEdit') : "保存并配置流程" }}
          </el-button>
        </template>
      </div>
    </template>
  </el-dialog>
  <el-dialog
    title="调度周期"
    width="800px"
    v-model="openCron"
    class="dialog"
    :append-to="$refs['app-container']"
    destroy-on-close
  >
    <crontab
      ref="crontabRef"
      @hide="openCron = false"
      @fill="crontabFill"
      :expression="expression"
    >
    </crontab>
    <!--    <crontab-->
    <!--      ref="crontabRef"-->
    <!--      @hide="openCron = false"-->
    <!--      @fill="crontabFill"-->
    <!--      :expression="expression"-->
    <!--      :Crontab="false"-->
    <!--    >-->
    <!--    </crontab>-->
  </el-dialog>
</template>

<script setup>
import { useI18n } from "vue-i18n";
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  getCurrentInstance,
} from "vue";
import CodeShow from "@/components/QtSqlEditor/editorShow/index.vue";
import Crontab from "@/components/QtCrontab/index.vue";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { useRoute, useRouter } from "vue-router";
const route = useRoute();
const { proxy } = getCurrentInstance();
const { setRefreshNeeded } = usePageRefresh("developTask");
import { dppEtlSqlTemp, getNodeUniqueKey } from "@/api/dpp/task/index.js";
const { dpp_etl_task_status, dpp_etl_task_execution_type, dpp_script_type } =
  proxy.useDict(
    "dpp_etl_task_status",
    "dpp_etl_task_execution_type",
    "dpp_script_type"
  );

// 任务状态选项：新增/修改表单不展示草稿(-1)
const statusOptions = computed(() =>
  (dpp_etl_task_status.value || []).filter(
    (item) => String(item.value) !== "-1"
  )
);
import useUserStore from "@/store/system/user";
const userStore = useUserStore();
import { getScriptTypeIcon } from "../taskIcon.js";

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  data: { type: Object, default: () => ({}) },
  deptOptions: { type: Object, default: () => ({}) },
  userList: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  // 允许的脚本类型范围，由父组件传入（按字典项的 value/label 模糊匹配）；为空表示不限制
  allowedScriptTypes: { type: Array, default: () => [] },
  // 处理类型：由父组件决定（离线批任务 BATCH / 实时流任务 STREAM）
  processType: { type: String, default: "BATCH" },
  saveConfig: Function,
  readOnly: { type: Boolean, default: undefined },
});

const { t } = useI18n();
const taskDetails = computed(() => props.readOnly ?? (props.title === "任务详情"));

const emit = defineEmits(["update:visible", "confirm", "save"]);

// 字典值大小写、空格、下划线等写法不统一，统一归一化后再匹配
const normalizeScriptType = (val) =>
  String(val || "")
    .toLowerCase()
    .replace(/[\s_\-./]/g, "");

// 离线任务不支持的脚本类型：按字典 dpp_script_type 的值精确匹配
// 7 为暂未开放的 Python 脚本
const OFFLINE_DISABLED_SCRIPT_VALUES = new Set(["7"]);

// 脚本类型下拉：选项完全来自字典 dpp_script_type
const scriptTypeOptions = computed(() => {
  const isOffline = (props.processType || "BATCH") !== "STREAM";
  const list = (dpp_script_type.value || []).map((item) => ({
    label: item.label,
    value: item.value,
    disabled:
      (isOffline && OFFLINE_DISABLED_SCRIPT_VALUES.has(String(item.value))) ||
      (!isOffline && String(item.value) === "6"),
  }));
  const allowed = (props.allowedScriptTypes || [])
    .map(normalizeScriptType)
    .filter(Boolean);
  if (!allowed.length) return list;
  // 只保留父组件允许的脚本类型（如实时任务只允许 Flink SQL），按标签匹配
  return list.filter((item) =>
    allowed.some((target) => normalizeScriptType(item.label).includes(target))
  );
});

// 处理类型：BATCH=离线，STREAM=实时
const processType = computed(() => props.processType || "BATCH");

// 取第一个可选项（跳过不可用的脚本类型）
const getFirstEnabledValue = (options) =>
  (options.find((item) => !item.disabled) || options[0] || {}).value || "";

// 当前脚本类型是否 Flink：按字典 dpp_script_type 选中项的标签匹配，不在字典中视为非 Flink
const isFlinkScript = computed(() => {
  const code = form.value.typaCode;
  if (!code) return false;
  const label = (dpp_script_type.value || []).find(
    (item) => String(item.value) === String(code)
  )?.label;
  return label ? normalizeScriptType(label).includes("flink") : false;
});

// 实时任务不显示调度周期
const showCrontab = computed(() => processType.value !== "STREAM");

// 调度系统固定为 DolphinScheduler（不再提供选择）
const SCHEDULER_TYPE = "DOLPHINSCHEDULER";

const form = ref({
  // 表单数据
  name: "",
  catCode: "",
  catId: "",
  personCharge: "",
  contactNumber: "",
  scheduler: SCHEDULER_TYPE,
  crontab: "0 0 0 * * ?",
  releaseState: "0",
  description: "",
  // json值
  typaCode: "", // 脚本类型（字典 dpp_script_type），打开弹窗时回填
  // 固定值
  executionType: "SERIAL_DISCARD", // 初始化为空或默认值
  status: "0",
  datasources: { datasourceId: "" },
});
const total = ref(0);
const queryParams = ref({
  pageNum: 1,
  pageSize: 6,
});
const tempLoading = ref(false);
// 模板列表：按脚本类型（字典 dpp_script_type 的值）查询
// 同一组查询参数只发一次，避免选类型 + 分页联动等场景重复请求
let lastTemplateQueryKey = "";
const isShellScript = computed(() => String(form.typaCode) === "6");

const getList = async () => {
  if (!form.value.typaCode || String(form.value.typaCode) === "6") {
    templateList.value = [];
    total.value = 0;
    lastTemplateQueryKey = "";
    return;
  }
  const params = {
    ...queryParams.value,
    type: form.value.typaCode,
  };
  const queryKey = JSON.stringify(params);
  if (queryKey === lastTemplateQueryKey) return;
  lastTemplateQueryKey = queryKey;
  tempLoading.value = true;
  try {
    const response = await dppEtlSqlTemp(params);
    templateList.value = response.data.rows;
    total.value = response.data.total;
  } catch {
    // 失败时清掉缓存键，允许用户重试
    lastTemplateQueryKey = "";
  } finally {
    tempLoading.value = false;
  }
};

const templateShow = ref(true);
// 弹窗封装的草稿参数，序列化后作为 draftJson 提交：
// { datasourceType: 脚本类型, processType: 处理类型, sqlData: 模板/SQL 数据 }
const createEmptyDraftParams = () => ({
  datasourceType: "",
  processType: props.processType || "BATCH",
  sqlData: { content: "" },
});
const templateAct = ref(createEmptyDraftParams());
const templateList = ref([]);
const handleTemplate = (item) => {
  templateAct.value = {
    ...templateAct.value,
    datasourceType: form.value.typaCode,
    processType: processType.value,
    sqlData: item,
  };
};

// 切换脚本类型：同步草稿参数、重置分页与已选数据源，只刷新模板列表
function handleScriptTypeChange() {
  templateAct.value.datasourceType = form.value.typaCode;
  // 数据源连接不在弹窗内选择，切换脚本类型后清空已选值
  form.value.datasources.datasourceId = "";
  queryParams.value.pageNum = 1;
  getList();
}
watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      form.value = { ...form.value, ...props.data };
      // 调度系统固定为 DolphinScheduler，忽略历史数据中的其他调度系统
      form.value.scheduler = SCHEDULER_TYPE;
      // 回填草稿参数 { datasourceType, processType, sqlData }
      let draft = {};
      if (form.value.draftJson) {
        try {
          draft = JSON.parse(form.value.draftJson) || {};
        } catch {
          draft = {};
        }
      }
      templateAct.value = {
        datasourceType: draft.datasourceType || "",
        processType: draft.processType || processType.value,
        sqlData: draft.sqlData || { content: "" },
      };
      // 脚本类型：不做旧数据反解，取不到或不在字典中时回退到第一个可选项
      const options = scriptTypeOptions.value;
      const scriptType = templateAct.value.datasourceType;
      const matchingOption = options.find((item) => String(item.value) === String(scriptType));
      form.value.typaCode = matchingOption || (props.info && scriptType)
        ? matchingOption?.value ?? String(scriptType)
        : getFirstEnabledValue(options);
      templateAct.value.datasourceType = form.value.typaCode;
      queryParams.value.pageNum = 1;
      // 每次打开弹窗都重新拉取模板列表
      lastTemplateQueryKey = "";
      getList();
      form.value.personCharge = Number(form.value.personCharge) || "";
      // 任务状态
      if (form.value.status != null && form.value.status != undefined) {
        form.value.releaseState =
          form.value.status == "-1" ? "0" : form.value.status;
      }
    } else {
      proxy.resetForm("daDiscoveryTaskRef");
    }
  }
);

// 字典是异步加载的：选项就绪后如果当前脚本类型不在范围内，自动选中第一个可选项
watch(scriptTypeOptions, (options) => {
  if (!options.length || !props.visible || props.info) return;
  const values = options.map((item) => item.value);
  if (values.includes(form.value.typaCode)) return;
  const firstEnabled = getFirstEnabledValue(options);
  form.value.typaCode = firstEnabled;
  templateAct.value.datasourceType = firstEnabled;
  queryParams.value.pageNum = 1;
  getList();
});

// 计算属性处理 v-model
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

let daDiscoveryTaskRef = ref();
const saveLoading = ref(false);
// 提交前统一封装草稿参数：{ datasourceType, processType, sqlData }
const buildDraftJson = () => {
  const draft = templateAct.value || {};
  return JSON.stringify({
    datasourceType: form.value.typaCode || draft.datasourceType || "",
    processType: draft.processType || processType.value,
    sqlData: draft.sqlData || { content: "" },
  });
};
// 关闭对话框的方法
const closeDialog = () => {
  emit("update:visible", false);
};
const saveClose = async () => {
  try {
    const valid = await daDiscoveryTaskRef.value.validate();
    if (valid) {
      saveLoading.value = true;
      if (!form.value.code) {
        const response = await getNodeUniqueKey({
          projectCode: userStore.projectCode,
          projectId: userStore.projectId,
        });
        if (response && response.data) {
          form.value.code = response.data; // Set unique code
        }
      }
      const formData = JSON.parse(JSON.stringify(form.value));
      formData.draftJson = buildDraftJson();
      console.log("🚀 ~ saveData ~ formData:", formData);
      if (!form.value.id) {
        setRefreshNeeded();
      }
      if (props.saveConfig) {
        await props.saveConfig(formData);
      } else {
        emit("save", formData);
      }
      emit("update:visible", false);
      saveLoading.value = false;
    } else {
      console.log("表单校验未通过");
    }
  } catch (error) {
    saveLoading.value = false;
    console.error("保存数据时出错:", error);
  }
};
// 保存数据的方法
const saveData = async () => {
  try {
    const valid = await daDiscoveryTaskRef.value.validate();
    if (valid) {
      saveLoading.value = true;
      if (!form.value.code) {
        const response = await getNodeUniqueKey({
          projectCode: userStore.projectCode,
          projectId: userStore.projectId,
        });
        if (response && response.data) {
          form.value.code = response.data; // Set unique code
        }
      }
      const formData = JSON.parse(JSON.stringify(form.value));
      formData.draftJson = buildDraftJson();
      console.log("🚀 ~ saveData ~ formData:", formData);
      if (!form.value.id) {
        setRefreshNeeded();
      }
      emit("confirm", formData);
      emit("update:visible", false);
      saveLoading.value = false;
    } else {
      console.log("表单校验未通过");
    }
  } catch (error) {
    saveLoading.value = false;
    console.error("保存数据时出错:", error);
  }
};

let openCron = ref(false);
const expression = ref("");
/** 调度周期按钮操作 */
function handleShowCron() {
  expression.value = form.value.crontab;
  openCron.value = true;
}
/** 确定后回传值 */
function crontabFill(value) {
  form.value.crontab = value;
}

const handleNodeClick = (val) => {
  console.log("任务类目改变了，当前值：", val);
  form.value.catId = val.id;
};

const defaultExpandedCats = computed(() => {
  return props.deptOptions.map((item) => item.id);
});

const handleContactChange = (selectedValue) => {
  const selectedUser = props.userList.find(
    (user) => user.userId == selectedValue
  );
  console.log("🚀 ~ handleContactChange ~ selectedUser:", selectedUser);
  form.value.contactNumber = selectedUser?.phonenumber || "";
};
// 定义表单验证规则额
</script>
<style scoped lang="less">
.h2 {
  user-select: none;
  cursor: pointer;
  font-size: var(--qt-font-size-base);
  color: var(--qt-primary);

  &:hover {
    color: var(--qt-primary-hover);
  }
}

.h2-template {
  display: flex;
  flex-flow: row wrap;
  margin-top: 10px;
  //background: #f8f9fa;
  padding: 10px;
  gap: 10px;
  border-radius: 6px;
  .emptyBg {
    width: 100%;
    min-height: 280px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    img {
      width: 120px;
    }
    p {
      color: var(--qt-text-secondary);
      margin-top: var(--qt-space-2);
    }
  }
  .h2-item {
    position: relative;
    width: 32.6%;
    border: 1px solid rgba(5, 5, 5, 0.06);
    border-radius: 6px;
    transition: box-shadow var(--qt-motion-duration),
      border-color var(--qt-motion-duration);

    &:hover {
      border-color: transparent;
      box-shadow: 0 1px 2px -2px #00000029, 0 3px 6px #0000001f,
        0 5px 12px 4px #00000017;
    }

    &.act {
      .h2-item-title,
      .h2-item-editor {
        background: #e6f7ff;
      }

      &::after {
        visibility: visible;
        position: absolute;
        inset-block-start: 2px;
        inset-inline-end: 2px;
        opacity: 1;
        width: 0;
        height: 0;
        border: 6px solid #1890ff;
        border-block-end: 6px solid transparent;
        border-inline-start: 6px solid transparent;
        border-start-end-radius: var(--qt-radius-small);
        content: "";
      }
    }

    .h2-item-title {
      background: var(--qt-surface-background);
      padding: var(--qt-space-2) var(--qt-space-3) 0;
      font-size: var(--qt-font-size-base);
      color: #000000e0;
    }

    .h2-item-editor {
      background: var(--qt-surface-background);
      padding: var(--qt-space-2);
      height: 150px;
    }
  }

  &.is-flink-template {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));

    .h2-item,
    .h2-item-editor {
      width: auto;
      min-width: 0;
    }
  }
}
</style>
