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
  <!-- 打标新增标签弹窗 -->
  <el-dialog
    title="新增标签"
    v-model="visible"
    width="800px"
    :append-to="$parent?.$refs['app-container']"
    draggable
  >
    <template #header="{ close, titleId, titleClass }">
      <span role="heading" aria-level="2" class="el-dialog__title">
        新增标签
      </span>
    </template>
    <el-form
      ref="AttTagRef"
      :model="formData"
      :rules="rules"
      label-width="110px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="标签名称" prop="name">
            <el-input v-model="formData.name" placeholder="请输入标签名称" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="标签类目" prop="catCode">
            <el-tree-select
              filterable
              v-model="formData.catCode"
              :data="deptOptions"
              :props="{ value: 'code', label: 'name', children: 'children' }"
              value-key="ID"
              placeholder="请选择标签类目"
              check-strictly
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述" prop="description">
            <el-input
              v-model="formData.description"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入描述"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="近义词" prop="nearSynonyms">
            <el-input
              v-model="formData.nearSynonyms"
              placeholder="请输入标签名称的近义词，多个请用逗号分隔"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="同义词" prop="synonyms">
            <el-input
              v-model="formData.synonyms"
              placeholder="请输入标签名称的同义词，多个请用逗号分隔"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio
                v-for="dict in dp_model_status"
                :key="dict.value"
                :value="dict.value"
                >{{ dict.label }}</el-radio
              >
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {
  ref,
  reactive,
  defineProps,
  defineEmits,
  getCurrentInstance,
  computed,
  onMounted,
} from "vue";
import { addAttTag } from "@/api/att/tag/tag.js";

const { proxy } = getCurrentInstance();
const { dp_model_status } = proxy.useDict("dp_model_status");
import { listAttTagCat } from "@/api/att/cat/tagCat/tagCat.js";
// 定义组件属性
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: "",
  },
});

let deptOptions = ref([]);

const emit = defineEmits(["update:modelValue", "confirm"]);

const formData = reactive({
  name: null,
  catCode: null,
  description: null,
  nearSynonyms: null,
  synonyms: null,
  status: "1",
  remark: null,
});
function getDeptTree() {
  listAttTagCat({ validFlag: true }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "标签类目",
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
}
getDeptTree();
const rules = {
  name: [{ required: true, message: "标签名称不能为空", trigger: "blur" }],
  catCode: [
    { required: true, message: "标签类目不能为空", trigger: "change" },
  ],
};

const visible = computed({
  get: () => props.modelValue,
  set: (val) => {
    emit("update:modelValue", val);
  },
});

const AttTagRef = ref();

function cancel() {
  visible.value = false;
  resetForm();
}

function resetForm() {
  Object.assign(formData, {
    name: null,
    catCode: null,
    description: null,
    nearSynonyms: null,
    synonyms: null,
    status: "1",
    remark: null,
  });

  if (AttTagRef.value) {
    AttTagRef.value.resetFields();
  }
}

function submitForm() {
  AttTagRef.value.validate((valid) => {
    if (valid) {
      addAttTag(formData).then((response) => {
        proxy.$modal.msgSuccess("新增成功");
        visible.value = false;
        resetForm();
        emit("confirm");
      });
    }
  });
}

defineExpose({
  resetForm,
});
</script>

<style scoped></style>
