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
    :close-on-click-modal="false"
  >
    <el-form
      ref="dpModelRefs"
      :model="form"
      label-width="100px"
      @submit.prevent
      v-loading="loading"
    >
      <qt-steps :steps="stepsList" :active-step="currentStep" :is-dialog="true" />
      <!-- 第一步：基本信息 -->
      <div v-if="currentStep == 0">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              label="节点名称"
              prop="name"
              :validate-state="'success'"
              :rules="[
                {
                  required: true,
                  message: '节点名称不能为空',
                  trigger: 'blur',
                },
                {
                  pattern: /^(?!\s+$)/,
                  message: '节点名称不能为空格',
                  trigger: 'blur',
                },
              ]"
            >
              <el-input
                v-model="form.name"
                placeholder="请输入节点名称"
                maxlength="50个字符"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="True组件" prop="taskParams.trueTaskTaskCode">
              <el-select
                v-model="form.taskParams.trueTaskTaskCode"
                placeholder="请选择True组件"
                :disabled="assetTableOptions.length == 0"
                clearable
                @change="handleSourceTrueChange"
              >
                <el-option
                  v-for="item in assetTableOptions"
                  :key="item.code"
                  :label="item.label"
                  :value="item.code"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="False组件" prop="taskParams.falseTaskTaskCode">
              <el-select
                v-model="form.taskParams.falseTaskTaskCode"
                placeholder="请选择False组件"
                :disabled="assetTableOptions.length == 0"
                clearable
                @change="handleSourceFalseChange"
              >
                <el-option
                  v-for="item in assetTableOptions"
                  :key="item.code"
                  :label="item.label"
                  :value="item.code"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <div class="h2-title mb15">输入字段</div>

        <el-table stripe height="310px" :data="inputFields">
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
          <el-table-column label="是否主键" align="left" prop="pkFlag">
            <template #default="{ row }">
              <qt-dict-tag :options="sys_is_or_not" :value="row.pkFlag" />
            </template>
          </el-table-column>
          <el-table-column
            label="字段长度"
            align="left"
            prop="columnLength"
            sortable
          >
            <template #default="scope">
              {{ scope.row.columnLength || "-" }}
            </template>
          </el-table-column>
          <el-table-column
            label="小数精度"
            align="left"
            prop="columnScale"
            sortable
          >
            <template #default="scope">
              {{ scope.row.columnScale || "-" }}
            </template>
          </el-table-column>
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
        <div class="hasMsg">
          <div>
            <span class="field-config-tip">
              <!--              <el-icon> <InfoFilled /> </el-icon>-->
              根据配置的条件对上游输入数据进行判断，并将数据分发至不同的下游步骤。
            </span>
          </div>
        </div>
      </div>
      <!-- 第二步：分发条件配置 -->
      <div v-if="currentStep == 1">
        <ConditionConfig
          v-model="form.taskParams"
          :source-true="form.taskParams.sourceTrue"
          :source-fields="inputFields"
          ref="conditionConfigRef"
        />
      </div>
      <!-- 第三步：True组件字段配置 -->
      <div v-if="currentStep == 2">
        <FieldConfigPanel
          ref="truePanelRef"
          :loading-list="loadingList"
          :source-name="sourceTrueName"
          :fields="form.taskParams.trueOutputFields"
          :input-fields="inputFields"
          component-type="True"
          @update:fields="updateFieldsTrue"
        />
      </div>
      <!-- 第四步：False组件字段配置 -->
      <div v-if="currentStep == 3">
        <FieldConfigPanel
          ref="falsePanelRef"
          :loading-list="loadingList"
          :source-name="sourceFalseName"
          :fields="form.taskParams.falseOutputFields"
          :input-fields="inputFields"
          component-type="False"
          @update:fields="updateFieldsFalse"
        />
      </div>
    </el-form>
    <template #footer>
      <div style="text-align: right">
        <el-button type="primary" v-if="currentStep > 0" @click="handleMinus"
          >上一步</el-button
        >
        <el-button
          type="primary"
          v-if="currentStep < stepsList.length - 1"
          @click="handlePlus"
          >下一步</el-button
        >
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

<script setup name="ApiForm">
import "@/utils/dpp/aceConfig.js";
import { getNodeUniqueKey } from "@/api/dpp/task/index.js";
import useUserStore from "@/store/system/user.js";
const userStore = useUserStore();
import { getDirectChildNodes } from "@/utils/dpp/opBase.js";
import { computed, ref, watchEffect, watch, getCurrentInstance } from "vue";
import { InfoFilled } from "@element-plus/icons-vue";
import ConditionConfig from "./components/ConditionConfig.vue";
import FieldConfigPanel from "./components/FieldConfigPanel.vue";
const instance = getCurrentInstance();
const proxy = instance?.proxy;
const { sys_is_or_not } = proxy ? proxy.useDict("sys_is_or_not") : {};

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  graph: { type: Object, default: () => ({}) },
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

const loading = ref(false);
const loadingList = ref(false);
const form = ref({});
const inputFields = ref([]);
const conditionConfigRef = ref();
const truePanelRef = ref();
const falsePanelRef = ref();
const dpModelRefs = ref();

const currentStep = ref(0);
const stepsList = ref([
  { title: "基本信息" },
  { title: "分发条件配置" },
  { title: "True组件字段配置" },
  { title: "False组件字段配置" },
]);

/**
 * 上一步按钮点击事件
 */
const handleMinus = () => {
  currentStep.value--;
};

/**
 * 下一步按钮点击事件
 */
const handlePlus = async () => {
  if (!(await validateCurrentStep(currentStep.value))) {
    return;
  }

  const previousStep = currentStep.value;
  currentStep.value++;

  if (previousStep == 1 && currentStep.value == 2) {
    loadSourceFields(
      form.value.taskParams.trueTaskTaskCode,
      "trueOutputFields"
    );
  }
  if (previousStep == 2 && currentStep.value == 3) {
    loadSourceFields(
      form.value.taskParams.falseTaskTaskCode,
      "falseOutputFields"
    );
  }
};

/**
 * 根据组件编码获取组件名称
 * @param {string} sourceCode - 组件编码
 * @returns {string} 组件名称
 */
const getSourceName = (sourceCode) => {
  if (!sourceCode) return "";
  const source = assetTableOptions.value.find(
    (option) => option.code == sourceCode
  );
  return source ? source.label : "";
};

const sourceTrueName = computed(() => {
  return getSourceName(form.value.taskParams?.trueTaskTaskCode);
});

const sourceFalseName = computed(() => {
  return getSourceName(form.value.taskParams?.falseTaskTaskCode);
});

const assetTableOptions = computed(() => {
  const childNodes = getDirectChildNodes(props.currentNode, props.graph) || [];
  return childNodes.map((childNode) => {
    const fields = childNode.data?.taskParams?.outputFields || [];
    return {
      label: childNode.data?.name || "未命名来源",
      value: childNode.data?.code || "",
      code: childNode.data?.code || "",
      fields: fields.map((field) => ({
        ...field,
        source: childNode.data?.name || "",
      })),
    };
  });
});

/**
 * 处理True/False组件变化时的逻辑
 * @param {string} newValue - 新选择的组件编码
 * @param {boolean} isTrue - 是否为True组件
 */
const handleSourceChange = (newValue, isTrue) => {
  const targetField = isTrue ? "falseTaskTaskCode" : "trueTaskTaskCode";

  // 查找剩下的可选组件
  const remainingOption = assetTableOptions.value.find(
    (option) => option.code !== newValue
  );

  console.log("handleSourceChange:", {
    newValue,
    isTrue,
    targetField,
    assetTableOptions: assetTableOptions.value,
    remainingOption,
  });
  // 更新任务参数，保持 conditions 和字段配置不变
  const newTaskParams = {
    ...form.value.taskParams,
    [isTrue ? "trueTaskTaskCode" : "falseTaskTaskCode"]: newValue,
    [targetField]: remainingOption ? remainingOption.code : "",
  };

  form.value.taskParams = newTaskParams;
};

/**
 * True组件变化事件
 * @param {string} newValue - 新选择的True组件编码
 */
const handleSourceTrueChange = (newValue) => {
  handleSourceChange(newValue, true);
};

/**
 * False组件变化事件
 * @param {string} newValue - 新选择的False组件编码
 */
const handleSourceFalseChange = (newValue) => {
  handleSourceChange(newValue, false);
};

/**
 * 规范化字段对象
 * @param {Object} field - 原始字段对象
 * @returns {Object} 规范化后的字段对象
 */
const normalizeField = (field) => ({
  columnName: field.columnName || "",
  columnComment: field.columnComment || "",
  columnType: field.columnType || "",
  pkFlag: field.pkFlag || (field.isPrimaryKey ? "1" : "0"),
  columnLength: field.columnLength || "",
  columnScale: field.columnScale || field.columnPrecision || "",
});

/**
 * 获取输入字段
 * @returns {Array} 字段数组
 */
const getInputFields = () => {
  if (inputFields.value.length > 0) {
    return inputFields.value.map(normalizeField);
  }
  return [];
};

/**
 * 加载源组件的字段
 * @param {string} sourceCode - 源组件编码
 * @param {string} targetField - 目标字段名
 */
const loadSourceFields = (sourceCode, targetField) => {
  const param = form.value.taskParams;
  if (!param?.[targetField] || param?.[targetField]?.length == 0) {
    if (inputFields.value.length > 0) {
      param[targetField] = inputFields.value.map(normalizeField);
    }
  }
};

/**
 * 生成输出字段
 * @returns {Array} 输出字段数组
 */
const generateOutputFields = () => {
  const outputFields = [];

  if (form.value.taskParams.trueOutputFields) {
    form.value.taskParams.trueOutputFields.forEach((field) => {
      outputFields.push({
        ...field,
        source: `${form.value.name}(True组件字段)`,
      });
    });
  }

  if (form.value.taskParams.falseOutputFields) {
    form.value.taskParams.falseOutputFields.forEach((field) => {
      outputFields.push({
        ...field,
        source: `${form.value.name}(False组件字段)`,
      });
    });
  }

  return outputFields;
};

/**
 * 保存数据
 */
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    for (let step = 0; step < stepsList.value.length; step++) {
      if (!(await validateCurrentStep(step))) {
        return;
      }
    }

    if (!validateDifferentComponents()) {
      return;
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

    const taskParams = {
      ...form.value.taskParams,
      outputFields: generateOutputFields(),
    };
    form.value.taskParams = taskParams;
    emit("confirm", form.value);
  } catch (error) {
    loading.value = false;
  } finally {
    loading.value = false;
  }
};

/**
 * 关闭对话框
 */
const closeDialog = () => {
  emit("update", false);
};

/**
 * 深拷贝对象
 * @param {any} data - 要拷贝的数据
 * @returns {Object} 拷贝后的对象
 */
const deepCopy = (data) => {
  if (data == undefined || data == null) {
    return {};
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    console.error(e);
    return {};
  }
};

/**
 * 更新True组件字段
 * @param {Array} newFields - 新的字段数组
 */
const updateFieldsTrue = (newFields) => {
  form.value.taskParams.trueOutputFields = newFields;
};

/**
 * 更新False组件字段
 * @param {Array} newFields - 新的字段数组
 */
const updateFieldsFalse = (newFields) => {
  form.value.taskParams.falseOutputFields = newFields;
};

const updateTaskTaskCode = () => {
  const childNodes = getDirectChildNodes(props.currentNode, props.graph) || [];
  const options = childNodes.map((childNode) => childNode.data?.code || "");
  const trueDefault = form.value.taskParams.trueTaskTaskCode;
  const falseDefault = form.value.taskParams.falseTaskTaskCode;
  const trueInOptions = trueDefault && options.includes(trueDefault);
  const falseInOptions = falseDefault && options.includes(falseDefault);

  let newTrue = trueDefault;
  let newFalse = falseDefault;

  if (options.length === 0) {
    newTrue = "";
    newFalse = "";
  } else if (options.length === 1) {
    if (!trueDefault && !falseDefault) {
      newTrue = options[0];
      newFalse = "";
    } else if (trueInOptions) {
      newTrue = trueDefault;
      newFalse = "";
    } else if (falseInOptions) {
      newTrue = "";
      newFalse = falseDefault;
    } else {
      newTrue = options[0];
      newFalse = "";
    }
  } else {
    if (!trueInOptions) {
      newTrue = "";
    }
    if (!falseInOptions) {
      newFalse = "";
    }
    if (childNodes.length >= 1 && (!newTrue || newTrue === "")) {
      const availableOptions = options.filter((opt) => opt !== newFalse);
      newTrue = availableOptions[0] || "";
    }

    if (childNodes.length > 1 && (!newFalse || newFalse === "")) {
      const availableOptions = options.filter((opt) => opt !== newTrue);
      newFalse = availableOptions[0] || "";
    }
  }

  if (form.value.taskParams.trueTaskTaskCode !== newTrue) {
    form.value.taskParams.trueTaskTaskCode = newTrue;
  }
  if (form.value.taskParams.falseTaskTaskCode !== newFalse) {
    form.value.taskParams.falseTaskTaskCode = newFalse;
  }
};

/**
 * 初始化表单数据
 */
const initializeFormData = () => {
  form.value = deepCopy(props.currentNode.data);
  form.value.outputFields = props.currentNode?.data.taskParams.outputFields;
  inputFields.value = props.currentNode?.data.taskParams?.inputFields || [];

  updateTaskTaskCode();

  loadSourceFields(form.value.taskParams.trueTaskTaskCode, "trueOutputFields");

  loadSourceFields(
    form.value.taskParams.falseTaskTaskCode,
    "falseOutputFields"
  );

  if (
    form.value.taskParams.trueOutputFields &&
    form.value.taskParams.trueOutputFields.length > 0
  ) {
    form.value.taskParams.trueOutputFields =
      form.value.taskParams.trueOutputFields.map(normalizeField);
  }

  if (
    form.value.taskParams.falseOutputFields &&
    form.value.taskParams.falseOutputFields.length > 0
  ) {
    form.value.taskParams.falseOutputFields =
      form.value.taskParams.falseOutputFields.map(normalizeField);
  }

  if (!form.value.taskParams.conditions) {
    form.value.taskParams.conditions = [];
  }

  if (!form.value.taskParams.conditionalRelation) {
    form.value.taskParams.conditionalRelation = "1";
  }

  form.value.taskParams.conditions.forEach((row) => {
    if (!Array.isArray(row.values)) {
      row.values = row.values ? [row.values] : [];
    }
    if (row.logic) {
      row.logic = form.value.taskParams.conditionalRelation;
    }
  });
};

watch(
  () => props.visible,
  (val) => {
    if (val) {
      initializeFormData();
    } else {
      setTimeout(() => {
        form.value = {};
        currentStep.value = 0;
      }, 300);
    }
  },
  { immediate: true }
);

watch(
  () => form.value.taskParams?.conditionalRelation,
  (newRelation) => {
    if (form.value.taskParams?.conditions) {
      form.value.taskParams.conditions.forEach((row, index) => {
        if (index > 0 && row.logic) {
          row.logic = newRelation;
        }
      });
    }
  }
);

/**
 * 验证True和False组件不能是同一个
 * @returns {boolean} 验证是否通过
 */
const validateDifferentComponents = () => {
  if (
    form.value.taskParams.trueTaskTaskCode &&
    form.value.taskParams.falseTaskTaskCode &&
    form.value.taskParams.trueTaskTaskCode ===
      form.value.taskParams.falseTaskTaskCode
  ) {
    proxy?.$modal?.msgError("True组件和False组件不能是同一个组件");
    return false;
  }
  return true;
};

/**
 * 验证当前步骤
 * @param {number} step - 步骤索引
 * @returns {Promise<boolean>} 验证是否通过
 */
const validateCurrentStep = async (step) => {
  switch (step) {
    case 0:
      const valid = await dpModelRefs.value.validate();
      if (!valid) return false;
      if (!validateDifferentComponents()) {
        return false;
      }
      break;

    case 1:
      if (conditionConfigRef.value && !conditionConfigRef.value.validate()) {
        return false;
      }
      break;

    case 2:
      if (truePanelRef.value && !truePanelRef.value.validateFields("True")) {
        return false;
      }
      break;
    case 3:
      if (falsePanelRef.value && !falsePanelRef.value.validateFields("False")) {
        return false;
      }
      break;
  }
  return true;
};
</script>

<style scoped lang="scss">
</style>
