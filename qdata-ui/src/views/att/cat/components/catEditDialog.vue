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
    v-model="visible"
    class="dialog"
    :title="title"
    width="800px"
    draggable
    :append-to="props.appendTo || $refs['app-container']"
    destroy-on-close
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="currentRules"
      label-width="150px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="上级类目" prop="parentId">
            <el-tree-select
              filterable
              v-model="form.parentId"
              :data="treeOptions"
              :props="{ value: 'id', label: 'name', children: 'children' }"
              value-key="id"
              placeholder="请选择上级"
              check-strictly
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item :label="effectiveNameLabel" prop="name">
            <el-input
              v-model="form.name"
              :placeholder="effectiveNamePlaceholder"
              maxlength="50个字符"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-col :span="24" v-if="!hideStatusAndSort">
        <el-form-item label="状态" prop="validFlag">
          <el-radio v-model="form.validFlag" :label="true">启用</el-radio>
          <el-radio v-model="form.validFlag" :label="false">禁用</el-radio>
        </el-form-item>
      </el-col>
      <el-row :gutter="20" v-if="!hideStatusAndSort">
        <el-col :span="24">
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number
              style="width: 100%"
              v-model="form.sortOrder"
              controls-position="right"
              :min="0"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述" prop="description">
            <el-input
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入描述"
              v-model="form.description"
              :min-height="192"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="onCancel">取 消</el-button>
        <el-button type="primary" @click="onSubmit" :loading="loading"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
/**
 * CatEditDialog 组件使用说明
 *
 * 该组件用于类目（Category）的编辑和新增操作。
 * 不再使用 props 传递数据，而是通过 expose 出的 open 方法进行调用。
 *
 * 使用方法：
 * 1. 在父组件中引入并放置组件：
 *    <CatEditDialog ref="catEditDialogRef" @submit="handleDialogSubmit" />
 *
 * 2. 在 script 中定义 ref：
 *    const catEditDialogRef = ref();
 *
 * 3. 调用 open 方法打开弹窗：
 *    catEditDialogRef.value.open({
 *      title: "新增类目",          // 弹窗标题
 *      nameLabel: "类目名称",      // 名称字段的 label
 *      treeOptions: [...],        // 上级类目树形数据
 *      form: { ... },             // 表单初始数据（如果是修改，传入当前行数据；如果是新增，传入默认值或部分预设值）
 *      rules: { ... }             // (可选) 表单校验规则，如果不传则使用默认规则
 *    });
 *
 * 4. 监听 @submit 事件获取结果：
 *    const handleDialogSubmit = (formData) => {
 *      // 调用接口保存 formData
 *      // 保存成功后无需手动关闭弹窗，弹窗会在点击确定且校验通过后自动关闭（或者根据业务需求调整）
 *      // 注意：目前的实现是校验通过后自动关闭弹窗并 emit submit。
 *    };
 */

import { ref, computed, nextTick, toRefs } from "vue";
const { proxy } = getCurrentInstance();
const emit = defineEmits(["submit", "cancel"]);
const props = defineProps({
  appendTo: {
    type: [String, Object],
    default: "",
  },
  hideRemark: {
    type: Boolean,
    default: false,
  },
});

const visible = ref(false);
const loading = ref(false);
const formRef = ref();

// 组件内部状态
const title = ref("");
const nameLabel = ref("类目名称");
const treeOptions = ref([]);
const customRules = ref(null);
const dialogType = ref("");
// 被使用的任务数量
const taskCount = ref();
// 旧上级
const oldParentId = ref();
const oldName = ref("");
// 默认表单数据
const defaultForm = {
  parentId: undefined,
  name: "",
  validFlag: true,
  sortOrder: 0,
  description: "",
  remark: "",
};

const form = ref({ ...defaultForm });

const effectiveNameLabel = computed(() => nameLabel.value);
const effectiveNamePlaceholder = computed(() => `请输入${nameLabel.value}`);
const hideStatusAndSort = computed(() => dialogType.value === "dataCategory");

const validateNameContent = (_rule, value, callback) => {
  if (!value) {
    callback();
    return;
  }
  if (!/[A-Za-z0-9\u4e00-\u9fa5]/.test(value)) {
    callback(new Error(`${nameLabel.value}不能为纯符号`));
    return;
  }
  callback();
};

const getNameRules = (baseRules = []) => [
  ...baseRules,
  { validator: validateNameContent, trigger: "blur" },
  {
    max: 50,
    message: `${nameLabel.value}长度不能超过50个字符`,
    trigger: "blur",
  },
];

// 默认校验规则
const defaultRules = {
  name: [{ required: true, message: "名称不能为空", trigger: "blur" }],
  parentId: [{ required: true, message: "上级类目不能为空", trigger: "blur" }],
};

// 计算最终使用的规则，优先使用传入的 customRules
const currentRules = computed(() => {
  const rules = customRules.value
    ? { ...customRules.value }
    : Object.fromEntries(
        Object.entries(defaultRules).map(([key, value]) => [key, [...value]])
      );
  if (customRules.value) {
    rules.name = getNameRules(rules.name || []);
    return rules;
  }
  // 动态更新默认规则中的 message
  if (rules.name && rules.name[0]) {
    rules.name[0].message = `${nameLabel.value}不能为空`;
  }
  rules.name = getNameRules(rules.name || []);
  return rules;
});

/**
 * 打开弹窗的方法
 * @param {Object} options 配置项
 */
const open = (options = {}) => {
  title.value = options.title || "编辑";
  nameLabel.value = options.nameLabel || "类目名称";
  treeOptions.value = options.treeOptions || [];
  customRules.value = options.rules || null;
  dialogType.value = options.type || "";
  taskCount.value = options.taskCount || "";

  // 初始化表单数据
  // 如果传入了 form，则合并到 defaultForm 中（深拷贝避免引用问题）
  // 注意：这里假设 options.form 包含了需要回显的数据
  if (options.form) {
    form.value = JSON.parse(
      JSON.stringify({ ...defaultForm, ...options.form })
    );
    //保存打开弹窗时原始父ID
    oldParentId.value = form.value.parentId;
    // 缓存原始类目名称
    oldName.value = form.value.name;
  } else {
    form.value = JSON.parse(JSON.stringify(defaultForm));
  }

  visible.value = true;

  // 重置校验状态
  nextTick(() => {
    formRef.value?.clearValidate();
  });
};

const onCancel = () => {
  visible.value = false;
  emit("cancel");
};

const onSubmit = () => {
  // 判断：表单存在主键id = 编辑；无id = 新增
  const isEdit = !!form.value.id;

  // 新增：直接校验提交，不弹提示
  if (!isEdit) {
    formRef.value?.validate((valid) => {
      if (valid) {
        loading.value = true;
        emit("submit", JSON.parse(JSON.stringify(form.value)));
      }
    });
    return;
  }

  // 编辑场景：有任务才弹确认框
  const count = Number(taskCount.value || 0);
  // 判断名称是否修改
  const nameChanged = form.value.name !== oldName.value;
  if (count > 0 && nameChanged) {
    proxy.$modal
      .confirm(
        `该类目已被${taskCount.value}个任务使用，修改名称后任务归属显示将同步变化。`
      )
      .then(() => {
        formRef.value?.validate((valid) => {
          if (valid) {
            loading.value = true;
            emit("submit", JSON.parse(JSON.stringify(form.value)));
          }
        });
      })
      .catch(() => {});
  } else {
    // oldParentId 是编辑时原始数据的 parentId
    if (form.value.parentId !== oldParentId.value) {
      proxy.$modal
        .confirm("修改上级类目会影响该类目下任务的归属路径，请确认。")
        .then(() => {
          formRef.value.validate((valid) => {
            if (valid) {
              loading.value = true;
              emit("submit", JSON.parse(JSON.stringify(form.value)));
            }
          });
        })
        .catch(() => {});
    } else {
      // 父级未修改，不弹窗直接校验提交
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true;
          emit("submit", JSON.parse(JSON.stringify(form.value)));
        }
      });
    }
  }
};

const close = () => {
  visible.value = false;
  loading.value = false;
};

const stopLoading = () => {
  loading.value = false;
};

// 暴露 open 方法给父组件
defineExpose({
  open,
  close,
  stopLoading,
});
</script>
