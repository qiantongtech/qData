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
      label-width="85px"
      @submit.prevent
      v-loading="loading"
    >
      <qt-steps :steps="stepsList" :active-step="currentStep" />
      <!--  @update:activeStep="handleStepChange"
        @change="handleChange" -->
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
                { pattern: /^(?!\s+$)/, message: '节点名称不能为空格', trigger: 'blur' }
              ]"
            >
               <el-input v-model="form.name" placeholder="请输入节点名称" maxlength="50个字符" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item
              label="类型"
              :rules="[
                {
                  required: true,
                  message: '节点类型不能为空',
                  trigger: 'blur',
                },
              ]"
              prop="taskParams.typeName"
            >
              <el-input
                v-if="!info"
                v-model="form.taskParams.typeName"
                placeholder="请输入类型"
                disabled
              />
              <div v-else class="form-readonly">
                {{ form.taskParams.typeName }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item
              label="Join模式"
              prop="taskParams.parameter.joinType"
              :rules="[
                {
                  required: true,
                  message: 'Join模式不能为空',
                  trigger: 'change',
                },
              ]"
            >
              <el-select
                v-model="form.taskParams.parameter.joinType"
                placeholder="请选择Join模式"
              >
                <el-option label="LEFT JOIN" value="LEFT" />
                <el-option label="RIGHT JOIN" value="RIGHT" />
                <el-option label="INNER JOIN" value="INNER" />
              </el-select>
              <!-- <span class="msg"
                ><el-icon> <InfoFilled /> </el-icon>指定是LEFT JOIN还是RIGHT
                JOIN （RIGHT JOIN方式请调整A、B组件的位置即可）</span
              > -->
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item
              label="A组件"
              prop="taskParams.parameter.sourceA"
              :rules="[
                { required: true, message: 'A组件不能为空', trigger: 'change' },
              ]"
            >
              <el-select
                v-model="form.taskParams.parameter.sourceA"
                placeholder="请选择A组件"
                :disabled="assetTableOptions.length == 0"
                @change="handleSourceAChange"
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
            <el-form-item
              label="B组件"
              prop="taskParams.parameter.sourceB"
              :rules="[
                { required: true, message: 'B组件不能为空', trigger: 'change' },
              ]"
            >
              <el-select
                v-model="form.taskParams.parameter.sourceB"
                placeholder="请选择B组件"
                disabled
                @change="handleSourceBChange"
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
        <div class="justify-between  hasMsg" style="margin-bottom: 30px">
          <el-row class="btn-style">
            <el-col>
              <el-button type="primary" icon="Plus" @click="handleInParamsAdd"
                >添加条件</el-button
              >
              <span style="width: 800px" class="msg"
                >
<!--                <el-icon> <InfoFilled /> </el-icon>-->
                任点击 “+ 添加条件”
                可新增A组件与B组件字段的关联条件，用于更精准地定义两表数据的连接规则</span
              >
            </el-col>
          </el-row>
        </div>
        <div class="inParams">
          <el-table
            :data="form.taskParams.parameter.joinCondition"
            row-key="id"
          >
            <el-table-column label="A组件字段">
              <template #default="scope">
                <el-select
                  v-model="scope.row.fieldA"
                  placeholder="请选择A组件字段"
                  filterable
                  :disabled="!form.taskParams.parameter.sourceA"
                  style="width: 100%"
                >
                  <el-option
                    v-for="item in assetTableOptions.find(
                      (option) =>
                        option.code == form.taskParams.parameter.sourceA
                    )?.fields || []"
                    :key="item.columnName"
                    :label="item.columnName"
                    :value="item.columnName"
                    :disabled="isFieldASelected(item.columnName, scope.$index)"
                  >
                  </el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="运算符" width="120">
              <template #default="scope">
                <div>{{ scope.row.operator }}</div>
              </template>
            </el-table-column>
            <el-table-column label="B组件字段">
              <template #default="scope">
                <el-select
                  v-model="scope.row.fieldB"
                  placeholder="请选择B组件字段"
                  filterable
                  :disabled="!form.taskParams.parameter.sourceB"
                  style="width: 100%"
                >
                  <el-option
                    v-for="item in assetTableOptions.find(
                      (option) =>
                        option.code == form.taskParams.parameter.sourceB
                    )?.fields || []"
                    :key="item.columnName"
                    :label="item.columnName"
                    :value="item.columnName"
                    :disabled="isFieldBSelected(item.columnName, scope.$index)"
                  >
                  </el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  circle
                  @click="removeJoinCondition(scope.$index + 1)"
                >
                  删除</el-button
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
        </div>
      </div>
      <div v-if="currentStep == 1">
        <div class="justify-between mb15">
          <el-row :gutter="15" class="btn-style">
            <el-col :span="1.5">
              <el-button
                type="primary"
                plain
                @click="handleAddField('fieldsA')"
                :disabled="
                  !canAddField(
                    form.taskParams.parameter.sourceA,
                    form.taskParams.parameter.fieldsA
                  )
                "
              >
                <i class="iconfont-mini icon-xinzeng mr5"></i>新增
              </el-button>
              <span v-if="sourceAName" class="ml10">{{ sourceAName }}</span>
            </el-col>
          </el-row>
        </div>
        <el-table
          stripe
          :data="form.taskParams.parameter.fieldsA"
          v-loading="loadingList"
          ref="dragTable"
          row-key="id"
        >
          <el-table-column label="序号" width="80" align="left">
            <template #header>
              <div>
                <span>序号</span>
              </div>
            </template>
            <template #default="{ $index }">
              <div class="allowDrag">
                <span style="margin-left: var(--qt-space-1)">{{ $index + 1 }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="字段名称" align="left" prop="columnName">
            <template #default="scope">
              <div>
                <el-select
                  v-model="scope.row.columnName"
                  placeholder="请选择字段名称"
                  filterable
                  @change="onFieldNameChange(scope.row, 'A')"
                >
                  <el-option
                    v-for="field in assetTableOptions.find(
                      (option) =>
                        option.code == form.taskParams.parameter.sourceA
                    )?.fields || []"
                    :key="field.columnName"
                    :label="field.columnName"
                    :value="field.columnName"
                    :disabled="isFieldInFieldsA(field.columnName, scope.$index)"
                  >
                  </el-option>
                </el-select>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="字段别名" align="left" prop="outputField">
            <template #default="scope">
              <div>
                <el-input
                  v-model="scope.row.outputField"
                  placeholder="请输入字段别名"
                  :class="{
                    'is-error': duplicatedAlias.includes(
                      scope.row.outputField?.toLowerCase()
                    ),
                  }"
                />
              </div>
            </template>
          </el-table-column>
          <el-table-column label="数据类型" align="left" prop="order">
            <template #default="scope">
              <div>
                {{ scope.row.columnType || "-" }}
              </div>
            </template>
          </el-table-column>
          <el-table-column label="字段说明" align="left" prop="order">
            <template #default="scope">
              <div>
                {{ scope.row.description || "-" }}
              </div>
            </template>
          </el-table-column>
          <el-table-column
            label="操作"
            align="center"
            class-name="small-padding fixed-width"
            fixed="right"
            width="150"
          >
            <template #default="scope">
              <el-button
                link
                type="danger"
                icon="Delete"
                :disabled="scope.row.status == 1"
                @click="removeField(scope.$index + 1, 'A')"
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
        </el-table>
        <div class="hasMsg">
          <div>
            <span class="field-config-tip">
<!--              <el-icon> <InfoFilled /> </el-icon>-->
              Join连接后，A组件数据仅保留已选字段，未配置的字段不会出现在合并结果中。</span
            >
          </div>
        </div>
      </div>

      <div v-if="currentStep == 2">
        <div class="justify-between mb15">
          <el-row :gutter="15" class="btn-style">
            <el-col :span="1.5">
              <el-button
                type="primary"
                plain
                @click="handleAddField('fieldsB')"
                :disabled="
                  !canAddField(
                    form.taskParams.parameter.sourceB,
                    form.taskParams.parameter.fieldsB
                  )
                "
              >
                <i class="iconfont-mini icon-xinzeng mr5"></i>新增
              </el-button>
              <span v-if="sourceBName" class="ml10">{{ sourceBName }}</span>
            </el-col>
          </el-row>
        </div>
        <el-table
          stripe
          :data="form.taskParams.parameter.fieldsB"
          v-loading="loadingList"
          ref="dragTable"
          row-key="id"
        >
          <el-table-column label="序号" width="80" align="left">
            <template #header>
              <div>
                <span>序号</span>
              </div>
            </template>
            <template #default="{ $index }">
              <div class="allowDrag">
                <span style="margin-left: var(--qt-space-1)">{{ $index + 1 }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="字段名称" align="left" prop="columnName">
            <template #default="scope">
              <div>
                <el-select
                  v-model="scope.row.columnName"
                  placeholder="请选择字段名称"
                  filterable
                  @change="onFieldNameChange(scope.row, 'B')"
                >
                  <el-option
                    v-for="field in assetTableOptions.find(
                      (option) =>
                        option.code == form.taskParams.parameter.sourceB
                    )?.fields || []"
                    :key="field.columnName"
                    :label="field.columnName"
                    :value="field.columnName"
                    :disabled="isFieldInFieldsB(field.columnName, scope.$index)"
                  >
                  </el-option>
                </el-select>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="字段别名" align="left" prop="outputField">
            <template #default="scope">
              <div>
                <el-input
                  v-model="scope.row.outputField"
                  placeholder="请输入字段别名"
                  :class="{
                    'is-error': duplicatedAlias.includes(
                      scope.row.outputField?.toLowerCase()
                    ),
                  }"
                />
              </div>
            </template>
          </el-table-column>
          <el-table-column label="数据类型" align="left" prop="order">
            <template #default="scope">
              <div>
                {{ scope.row.columnType || "-" }}
              </div>
            </template>
          </el-table-column>
          <el-table-column label="字段说明" align="left" prop="order">
            <template #default="scope">
              <div>
                {{ scope.row.description || "-" }}
              </div>
            </template>
          </el-table-column>

          <el-table-column
            label="操作"
            align="center"
            class-name="small-padding fixed-width"
            fixed="right"
            width="150"
          >
            <template #default="scope">
              <el-button
                link
                type="danger"
                icon="Delete"
                @click="removeField(scope.$index + 1, 'B')"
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
        </el-table>
        <div class="hasMsg">
          <div>
            <span
              style="
                display: flex;
                align-items: center;
                color: #888;
                font-size: 12px;
                line-height: 1.5;
                padding-top: var(--qt-space-1);
                margin-top: 5px;
              "
            >
<!--              <el-icon> <InfoFilled /> </el-icon>-->
              Join连接后，B组件数据仅保留已选字段，未配置的字段不会出现在合并结果中。</span
            >
          </div>
        </div>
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
        <el-button type="primary" @click="saveData" v-if="!info" :loading="loading"
          >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>
<script setup name="ApiForm">
import "@/utils/dpp/aceConfig.js";
import { getNodeUniqueKey } from "@/api/dpp/task/index.js";
const { proxy } = getCurrentInstance();
import useUserStore from "@/store/system/user.js";
const userStore = useUserStore();
import { getParentNodes } from "@/utils/dpp/opBase.js";
import { computed } from "vue";
import {verifyEtlComponent} from "../../../../../../api/dpp/componentVerify/componentVerify.js";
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
// 变量定义
let loading = ref(false);
let loadingList = ref(false);
let form = ref({});
//#region 步进器及下一步
const currentStep = ref(0);
const stepsList = ref([
  { title: "基本属性" },
  { title: "A组件字段配置" },
  { title: "B组件字段配置" },
]);
const handleMinus = () => {
  currentStep.value--;
};
const handlePlus = async () => {
  // 验证当前步骤
  if (!(await validateCurrentStep(currentStep.value))) {
    return;
  }

  const previousStep = currentStep.value;
  currentStep.value++;

  // 当从步骤0切换到步骤1时，如果fieldsA为空，则加载sourceA对应的字段
  if (previousStep == 0 && currentStep.value == 1) {
    loadSourceFields(form.value.taskParams.parameter.sourceA, "fieldsA");
  }

  // 当从步骤1切换到步骤2时，如果fieldsB为空，则加载sourceB对应的字段
  if (previousStep == 1 && currentStep.value == 2) {
    loadSourceFields(form.value.taskParams.parameter.sourceB, "fieldsB");
  }
};
let dpModelRefs = ref();

// 获取sourceA的名称
const sourceAName = computed(() => {
  if (!form.value.taskParams?.parameter?.sourceA) return "";
  const source = assetTableOptions.value.find(
    (option) => option.code == form.value.taskParams.parameter.sourceA
  );
  return source ? source.label : "";
});

// 获取sourceB的名称
const sourceBName = computed(() => {
  if (!form.value.taskParams?.parameter?.sourceB) return "";
  const source = assetTableOptions.value.find(
    (option) => option.code == form.value.taskParams.parameter.sourceB
  );
  return source ? source.label : "";
});

// 表选项 - 基于父节点信息
const assetTableOptions = computed(() => {
  const parentNodes = getParentNodes(props.currentNode, props.graph) || [];
  // 构造选项列表
  const tables = parentNodes.map((parentNode) => {
    // 获取父节点的输出字段
    const fields = parentNode.data?.taskParams?.outputFields || [];

    return {
      label: parentNode.data?.name || "未命名来源",
      value: parentNode.data?.code || "", // 使用code作为value
      code: parentNode.data?.code || "",
      fields: fields.map((field) => ({
        ...field,
        source: parentNode.data?.name || "",
      })),
    };
  });

  return tables;
});

// 处理sourceA变化的函数
const handleSourceAChange = (newVal) => {
  if (newVal && assetTableOptions.value.length >= 2) {
    // 如果A组件已选择，且有至少两个选项，则设置B组件为另一个选项
    const otherOption = assetTableOptions.value.find(
      (option) => option.value !== newVal
    );
    if (otherOption) {
      form.value.taskParams.parameter.sourceB = String(otherOption.value);
    }
  }
  // 清空fieldsA和fieldsB
  form.value.taskParams.parameter.joinCondition = [];
  form.value.taskParams.parameter.fieldsA = [];
  form.value.taskParams.parameter.fieldsB = [];
};

// 处理sourceB变化的函数
const handleSourceBChange = (newVal) => {
  // 清空fieldsB
  form.value.taskParams.parameter.fieldsB = [];
};

// 通用函数：加载source对应的字段
const loadSourceFields = (sourceCode, targetField) => {
  const param = form.value.taskParams?.parameter;
  if (
    (!param?.[targetField] || param?.[targetField]?.length == 0) &&
    sourceCode
  ) {
    const source = assetTableOptions.value.find(
      (option) => option.code == sourceCode
    );

    if (source && source.fields) {
      param[targetField] = source.fields.map((field) => ({
        columnName: field.columnName,
        columnType: field.columnType || "",
        description: field.description || "",
        source: source.label,
        outputField: field.columnName, // 默认别名与字段名称相同
      }));
    }
  }
};

// 字段名称变更处理函数
const onFieldNameChange = (row, componentType) => {
  let source, selectedField;
  if (componentType == "A") {
    source = assetTableOptions.value.find(
      (option) => option.code == form.value.taskParams?.parameter?.sourceA
    );
  } else {
    source = assetTableOptions.value.find(
      (option) => option.code == form.value.taskParams?.parameter?.sourceB
    );
  }

  if (source && source.fields) {
    selectedField = source.fields.find(
      (field) => field.columnName == row.columnName
    );
  }

  if (selectedField) {
    row.columnType = selectedField.columnType || "";
    row.description = selectedField.description || "";
    row.outputField = row.columnName;
    row.source = selectedField.source;
  }
};

// 判断是否还能添加字段
const canAddField = (sourceCode, targetFields) => {
  const source = assetTableOptions.value.find(
    (option) => option.code == sourceCode
  );
  if (!source || !source.fields) {
    return false;
  }

  // 检查是否还有未选择的字段
  const existingFieldNames = targetFields.map((field) => field.columnName);
  return source.fields.some(
    (field) => !existingFieldNames.includes(field.columnName)
  );
};

// 生成输出字段
const generateOutputFields = () => {
  const fieldsA = form.value.taskParams.parameter.fieldsA || [];
  const fieldsB = form.value.taskParams.parameter.fieldsB || [];

  return [...fieldsA, ...fieldsB].map((field) => {
    // 确保 outputField 被正确设置，如果没有则默认使用 columnName
    const outputField = field.outputField || field.columnName;

    // 创建输出字段，使用outputField作为columnName
    const outputFieldItem = {
      ...field,
      columnName: outputField, // 使用outputField作为columnName
      outputField: outputField, // 保留outputField属性
    };

    if (!field.source) {
      return {
        ...outputFieldItem,
        source: form.value.name,
      };
    }

    return outputFieldItem;
  });
};
// 保存数据
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    // 验证所有步骤
    for (let step = 0; step < stepsList.value.length; step++) {
      if (!(await validateCurrentStep(step))) {
        return;
      }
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
// 添加Join条件
const addJoinCondition = () => {
  form.value.taskParams?.parameter?.joinCondition.push({
    fieldA: "",
    fieldB: "",
    operator: "=",
  });
};
// 删除Join条件
const removeJoinCondition = (index) => {
  const realIndex = Number(index) - 1;
  form.value.taskParams?.parameter?.joinCondition.splice(realIndex, 1);
};
// 修改 handleInParamsAdd 方法
const handleInParamsAdd = () => {
  // 检查是否选择了A组件和B组件
  if (
    !form.value.taskParams.parameter.sourceA ||
    !form.value.taskParams.parameter.sourceB
  ) {
    proxy.$message.warning("请先选择A组件和B组件");
    return;
  }
  addJoinCondition();
};
const closeDialog = () => {
  // off();
  // 关闭对话框
  emit("update", false);
};
// 监听属性变化
function deepCopy(data) {
  if (data == undefined || data == null) {
    return {}; // 或者返回一个默认值
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    console.error(e);
    return {}; // 或者返回一个默认值
  }
}
// 检查A组件字段是否已在表格中选择（用于Join条件表格）
const isFieldASelected = (fieldName, currentIndex) => {
  const joinConditions = form.value.taskParams?.parameter?.joinCondition || [];
  return joinConditions.some(
    (condition, index) =>
      index !== currentIndex && condition.fieldA == fieldName
  );
};

// 检查B组件字段是否已在表格中选择（用于Join条件表格）
const isFieldBSelected = (fieldName, currentIndex) => {
  const joinConditions = form.value.taskParams?.parameter?.joinCondition || [];
  return joinConditions.some(
    (condition, index) =>
      index !== currentIndex && condition.fieldB == fieldName
  );
};

// 检查字段是否已在fieldsA中选择（用于A组件字段配置表格）
const isFieldInFieldsA = (fieldName, currentIndex) => {
  const fieldsAData = form.value.taskParams?.parameter?.fieldsA || [];
  return fieldsAData.some(
    (field, index) => index !== currentIndex && field.columnName == fieldName
  );
};

// 检查字段是否已在fieldsB中选择（用于B组件字段配置表格）
const isFieldInFieldsB = (fieldName, currentIndex) => {
  const fieldsBData = form.value.taskParams?.parameter?.fieldsB || [];
  return fieldsBData.some(
    (field, index) => index !== currentIndex && field.columnName == fieldName
  );
};

// 添加字段 - 支持从可用字段选择
const handleAddField = (targetArrayName) => {
  const newField = {
    columnName: "",
    columnType: "",
    description: "",
    outputField: "",
  };

  if (targetArrayName == "fieldsA") {
    form.value.taskParams.parameter.fieldsA.push(newField);
  } else if (targetArrayName == "fieldsB") {
    form.value.taskParams.parameter.fieldsB.push(newField);
  }
};

const duplicatedAlias = computed(() => {
  const a = form.value.taskParams?.parameter?.fieldsA?.map((it) =>
    it.outputField?.toLowerCase()
  );
  const b = form.value.taskParams?.parameter?.fieldsB?.map((it) =>
    it.outputField?.toLowerCase()
  );
  const count = {};
  const duplicates = [];

  for (let item of a) {
    count[item] = (count[item] || 0) + 1;
    // 当计数为2时，表示第一次发现重复
    if (count[item] == 2) {
      duplicates.push(item);
    }
  }
  for (let item of b) {
    count[item] = (count[item] || 0) + 1;
    // 当计数为2时，表示第一次发现重复
    if (count[item] == 2) {
      duplicates.push(item);
    }
  }
  return duplicates;
});

// 删除字段 - 保持对computed属性的操作
const removeField = (index, component) => {
  // 判断对应组件的字段数量，如果只有1个则不允许删除
  if (
    component == "A" &&
    form.value.taskParams?.parameter?.fieldsA?.length <= 1
  ) {
    proxy.$message.warning(
      "字段需至少保留 1 个，当前最后 1 个字段无法删除，请调整操作"
    );
    return;
  }

  if (
    component == "B" &&
    form.value.taskParams?.parameter?.fieldsB?.length <= 1
  ) {
    proxy.$message.warning(
      "字段需至少保留 1 个，当前最后 1 个字段无法删除，请调整操作"
    );
    return;
  }

  const realIndex = Number(index) - 1;
  if (component == "A") {
    // 直接操作form.value中的数据
    if (form.value.taskParams?.parameter?.fieldsA) {
      form.value.taskParams.parameter.fieldsA.splice(realIndex, 1);
    }
  } else {
    // 直接操作form.value中的数据
    if (form.value.taskParams?.parameter?.fieldsB) {
      form.value.taskParams.parameter.fieldsB.splice(realIndex, 1);
    }
  }
};

// 监听属性变化
watchEffect(() => {
  if (props.visible) {
    // 只有当form.value为空时才进行初始化
    if (!form.value || Object.keys(form.value).length == 0) {
      console.log(props.currentNode.data, "props.currentNode.data");
      // 数据源
      console.log(props.currentNode.data);
      form.value = deepCopy(props.currentNode.data);
      form.value.outputFields = props.currentNode?.data.taskParams.outputFields;
      // 默认选中前两个不同的source作为A组件和B组件
      const parentNodes = getParentNodes(props.currentNode, props.graph) || [];
      // 只有当sourceA和sourceB还没有设置时才设置默认值
      if (
        parentNodes.length >= 1 &&
        (!form.value.taskParams.parameter.sourceA ||
          form.value.taskParams.parameter.sourceA == "")
      ) {
        form.value.taskParams.parameter.sourceA =
          parentNodes[0].data?.code || "";
      }
      if (
        parentNodes.length >= 2 &&
        (!form.value.taskParams.parameter.sourceB ||
          form.value.taskParams.parameter.sourceB == "")
      ) {
        form.value.taskParams.parameter.sourceB =
          String(parentNodes[1].data?.code) || "";
      }
      // 如果fieldsA为空，则从sourceA对应的表中加载字段
      loadSourceFields(form.value.taskParams.parameter.sourceA, "fieldsA");

      // 如果fieldsB为空，则从sourceB对应的表中加载字段
      loadSourceFields(form.value.taskParams.parameter.sourceB, "fieldsB");

      // 处理已存在的字段，确保它们有outputField属性
      if (
        form.value.taskParams.parameter.fieldsA &&
        form.value.taskParams.parameter.fieldsA.length > 0
      ) {
        form.value.taskParams.parameter.fieldsA =
          form.value.taskParams.parameter.fieldsA.map((field) => ({
            ...field,
            outputField: field.outputField || field.columnName || "",
          }));
      }

      if (
        form.value.taskParams.parameter.fieldsB &&
        form.value.taskParams.parameter.fieldsB.length > 0
      ) {
        form.value.taskParams.parameter.fieldsB =
          form.value.taskParams.parameter.fieldsB.map((field) => ({
            ...field,
            outputField: field.outputField || field.columnName || "",
          }));
      }
    } else {
      // 如果form已存在，则只更新outputFields以保持同步
      form.value.outputFields = props.currentNode?.data.taskParams.outputFields;
    }
  } else {
    // 移除未定义的off函数调用
  }
});

// 添加字段校验方法
const validateFields = (fields, component) => {
  // 检查是否有空字段名称或类型
  for (let i = 0; i < fields.length; i++) {
    const field = fields[i];
    if (!field.columnName) {
      proxy.$message.warning(
        `校验失败，${component}组件第${i + 1}行字段名称不能为空`
      );
      return false;
    }
    if (!field.columnType) {
      proxy.$message.warning(
        `校验失败，${component}组件第${i + 1}行字段类型不能为空`
      );
      return false;
    }
  }

  // 检查是否有重复的字段名称（去除空格后比较）
  const fieldNames = fields.map((field) => field.columnName.trim());
  const uniqueFieldNames = [...new Set(fieldNames)];
  if (fieldNames.length !== uniqueFieldNames.length) {
    proxy.$message.warning(`校验失败，${component}组件存在重复的字段名称`);
    return false;
  }
  return true;
};

// 添加joinCondition校验方法
const validateJoinConditions = () => {
  const joinConditions = form.value.taskParams.parameter.joinCondition || [];
  // joinCondition数组可以为空，但如果其中有数据，则每条数据的fieldA和fieldB都不能为空
  for (let i = 0; i < joinConditions.length; i++) {
    const condition = joinConditions[i];
    if (!condition.fieldA || !condition.fieldB) {
      proxy.$message.warning(
        `校验失败，第${i + 1}行连接条件的A组件字段和B组件字段都不能为空`
      );
      return false;
    }
  }
  return true;
};

// 统一验证函数
const validateCurrentStep = async (step) => {
  switch (step) {
    case 0:
      const valid = await dpModelRefs.value.validate();
      if (!valid) return false;

      if (!validateJoinConditions()) {
        return false;
      }
      if (
        !form.value.taskParams.parameter.joinCondition ||
        form.value.taskParams.parameter.joinCondition.length == 0
      ) {
        proxy.$message.warning("请至少添加一条连接条件");
        return false;
      }
      break;

    case 1: // A组件字段配置
      if (!validateFields(form.value.taskParams.parameter.fieldsA, "A")) {
        return false;
      }

      if (form.value.taskParams.parameter.fieldsA.length == 0) {
        proxy.$message.warning("校验失败，A组件字段配置至少需要一条数据");
        return false;
      }
      break;

    case 2: // B组件字段配置
      if (!validateFields(form.value.taskParams.parameter.fieldsB, "B")) {
        return false;
      }

      if (form.value.taskParams.parameter.fieldsB.length == 0) {
        proxy.$message.warning("校验失败，B组件字段配置至少需要一条数据");
        return false;
      }
      break;
  }
  return true;
};
</script>
<style scoped lang="scss">
.blue-text {
  color: var(--qt-primary);
}

.mb-30 {
  margin-bottom: 30px;
}

.msg-width {
  width: 800px;
}

.ml-4 {
  margin-left: var(--qt-space-1);
}

.dialog-footer {
  text-align: right;
}


:deep(.is-error .el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--qt-status-danger) inset !important;
}
</style>
