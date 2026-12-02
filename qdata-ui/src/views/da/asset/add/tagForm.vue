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
  <!-- Mark the new label pop-up window -->
  <el-dialog
    :title="td('dpp.asset.add.tag.addTag')"
    v-model="visible"
    width="800px"
    :append-to="$parent?.$refs['app-container']"
    draggable
  >
    <template #header="{ close, titleId, titleClass }">
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ td('dpp.asset.add.tag.addTag') }}
      </span>
    </template>
    <el-form
      ref="AttTagRef"
      :model="formData"
      :rules="rules"
      label-width="110px"
      @submit.prevent
     :label-position="labelPosition">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item :label="td('dpp.asset.add.tag.tagName')" prop="name" :label-position="labelPosition">
            <el-input v-model="formData.name" :placeholder="td('dpp.asset.add.tag.tagNamePlaceholder')" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item :label="td('dpp.asset.add.tag.tagCategory')" prop="catCode" :label-position="labelPosition">
            <el-tree-select
              filterable
              v-model="formData.catCode"
              :data="deptOptions"
              :props="{ value: 'code', label: 'name', children: 'children' }"
              value-key="ID"
              :placeholder="td('dpp.asset.add.tag.tagCategoryPlaceholder')"
              check-strictly
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item :label="td('common.texts.description')" prop="description" :label-position="labelPosition">
            <el-input
              v-model="formData.description"
              type="textarea"
              :maxlength="500"
              show-word-limit
              :placeholder="td('common.form.descriptionPlaceholder')"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item :label="td('dpp.asset.add.tag.nearSynonyms')" prop="nearSynonyms" :label-position="labelPosition">
            <el-input
              v-model="formData.nearSynonyms"
              :placeholder="td('dpp.asset.add.tag.nearSynonymsPlaceholder')"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item :label="td('dpp.asset.add.tag.synonyms')" prop="synonyms" :label-position="labelPosition">
            <el-input
              v-model="formData.synonyms"
              :placeholder="td('dpp.asset.add.tag.synonymsPlaceholder')"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item :label="td('common.texts.status')" prop="status" :label-position="labelPosition">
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
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
            <el-input
              v-model="formData.remark"
              type="textarea"
              :maxlength="500"
              show-word-limit
              :placeholder="td('common.form.remarkPlaceholder')"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button size="mini" @click="cancel">{{ td('common.button.cancel') }}</el-button>
        <el-button type="primary" size="mini" @click="submitForm"
          >{{ td('common.button.confirm') }}</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"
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

const { td } = useDefaultLang();
// Define component properties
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
        name: td('dpp.asset.add.tag.tagCategoryRoot'),
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
}
getDeptTree();
const rules = {
  name: [{ required: true, message: td('dpp.asset.add.tag.tagNameRequired'), trigger: "blur" }],
  catCode: [
    { required: true, message: td('dpp.asset.add.tag.tagCategoryRequired'), trigger: "change" },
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
        proxy.$modal.msgSuccess(td('common.message.addSuccess'));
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
