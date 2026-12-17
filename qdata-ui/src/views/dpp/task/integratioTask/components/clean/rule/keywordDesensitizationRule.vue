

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

<!-- 关键词脱敏 -->
<template>
  <el-form ref="formRef" :model="form" label-width="130px" :disabled="false">
    <el-row>
      <el-col :span="12">
        <!-- 敏感词库输入框及按钮 -->
        <el-form-item
          label="敏感词库"
          prop="keywords"
          :rules="
            !isReadonly
              ? [
                  {
                    required: true,
                    message: '请至少输入一个敏感词',
                    trigger: 'change',
                  },
                      { pattern: /^(?!\s*$).+/, message: '请至少输入一个敏感词不能为空格', trigger: 'change' },
                ]
              : []
          "
        >
          <template v-if="!isReadonly">
            <div
              v-for="(item, index) in form.keywords"
              :key="index"
              class="keyword-item"
            >
              <el-input
                v-model="form.keywords[index]"
                placeholder="请输入敏感词库，例如：涉黄"
                class="keyword-input"
              />
              <div class="operation-buttons">
                <el-button
                  size="small"
                  type="danger"
                  icon="Delete"
                  @click="removeKeyword(index)"
                  v-if="form.keywords.length > 1"
                  class="delete-button"
                />
                <el-button
                  size="small"
                  type="primary"
                  @click="addNewKeyword"
                  v-if="index === form.keywords.length - 1"
                  class="add-button"
                >
                  +
                </el-button>
              </div>
            </div>
          </template>
          <div v-else class="form-readonly">
            {{ (form.keywords || []).join(", ") || "-" }}
          </div>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="12">
        <el-form-item
          label="替换内容"
          prop="maskString"
          :rules="
            !isReadonly
              ? [
                  {
                    required: true,
                    message: '请输入替换内容',
                    trigger: 'blur',
                  },
                      { pattern: /^(?!\s*$).+/, message: '替换内容不能为空格', trigger: 'blur' },
                ]
              : []
          "
        >
          <el-input
            v-if="!isReadonly"
            v-model="form.maskString"
            placeholder="请输入替换内容"
          />
          <div v-else class="form-readonly">{{ form.maskString || "-" }}</div>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref, computed, getCurrentInstance } from "vue";
const { proxy } = getCurrentInstance();
const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
  flag: Boolean,
});

const formRef = ref(null);
const isReadonly = computed(() => props.falg === true || props.flag === true);

const form = reactive({
  ...props.form,
  keywords: props.form.keywords || [""], // 默认值为数组，至少包含一个空字符串
  maskString: props.form.maskString || "",
});

function addNewKeyword() {
  form.keywords.push("");
}

function removeKeyword(index) {
  if (form.keywords.length <= 1) {
    // 保持至少一个输入框，但清空其值
    form.keywords[0] = "";
  } else {
    form.keywords.splice(index, 1);
  }
}

function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      // 额外验证敏感词是否为空
      const isKeywordsValid =
        form.keywords &&
        form.keywords.length > 0 &&
        form.keywords.every((item) => item && item.trim() !== "");

      // 验证是否有重复项
      const trimmedValues = form.keywords.map((item) => item.trim());
      const isKeywordsUnique =
        new Set(trimmedValues).size === trimmedValues.length;

      if (valid && isKeywordsValid && isKeywordsUnique) {
        const result = {
          keywords: form.keywords,
          maskString: form.maskString,
        };
        resolve({
          valid: true,
          data: result,
        });
      } else {
        if (!isKeywordsValid) {
          proxy.$message.warning("敏感词库每一项都不能为空，请完善必填项");
        } else if (!isKeywordsUnique) {
          proxy.$message.warning("敏感词库不能重复，请检查后提交");
        }
        resolve({ valid: false });
      }
    });
  });
}

// 确保始终至少有一个空的敏感词输入框
if (!form.keywords || form.keywords.length === 0) {
  form.keywords = [""];
}

defineExpose({ validate });
</script>

<style scoped lang="scss">
:deep(.el-form-item.el-form-item--default .el-form-item__content) {
  display: block !important;
}

.keyword-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;

  &:last-child {
    margin-bottom: 0;
  }
}

.keyword-input {
  flex: 1;
}

.operation-buttons {
  display: flex;
  align-items: center;
  width: 100px;

  .delete-button,
  .add-button {
    margin-left: 10px;
  }
}

.form-readonly {
  min-height: var(--qt-control-height);
  line-height: var(--qt-control-height);
}
</style>
