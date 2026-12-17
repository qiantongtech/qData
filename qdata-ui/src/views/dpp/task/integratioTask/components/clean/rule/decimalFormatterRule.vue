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
  <!-- Uniform decimal places -->
  <el-form ref="formRef" :model="form" label-width="130px" class="column-form" :disabled="false">
    <qt-form-item
      label="小数位数"
      prop="stringValue"
      class="row-full"
      tip="如“2”表示保留两位小数；金额字段修改小数位会产生四舍五入精度丢失风险"
      :rules="!falg? [
    { required: true, message: '请输入小数位数', trigger: 'change' },
                  { pattern: /^(?!\s*$).+/, message: '小数位数不能为空格', trigger: 'change' },
    { validator: validateDecimal, trigger: ['blur','change'] }
  ]: []"
    >
      <el-input
        v-if="!falg"
        v-model="form.stringValue"
        placeholder="请输入小数位数"
        type="number"
        min="0"
      />
      <div v-else class="form-readonly">{{ form.stringValue ?? "-" }}</div>
    </qt-form-item>
  </el-form>
</template>

<script setup>
import { reactive, ref, watch } from "vue";
import { getColumnByAssetId } from "@/api/dpp/task/index.js";
const { proxy } = getCurrentInstance();
const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
});

const emit = defineEmits(["update:form"]);

const formRef = ref(null);

const form = reactive({ ...props.form });

const exposedFields = ["stringValue"];

function validate() {
  return new Promise(async (resolve) => {
    const valid = await formRef.value.validate();
    if (!valid) {
      resolve({ valid: false });
      return;
    }
    // 判断是否修改
    const isChange = String(form.stringValue) !== String(originDecimal.value);
    if (!isChange) {
      const result = Object.fromEntries(exposedFields.map(k => [k, form[k]]));
      resolve({ valid: true, data: result });
      return;
    }
    // 有修改弹出确认框
    ElMessageBox.confirm("调整小数位可能造成精度变化，请确认是否继续？", "提示", {
      confirmButtonText: "确认",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      const result = Object.fromEntries(exposedFields.map(k => [k, form[k]]));
      resolve({ valid: true, data: result });
    }).catch(() => {
      resolve({ valid: false });
    });
  });
}

// 缓存原始小数位数，用于对比是否修改
const originDecimal = ref(props.form?.stringValue ?? "");

// 新增弹窗锁，防止重复弹窗
let isDecimalModalOpen = false;
// 自定义校验函数
const validateDecimal = async (rule, value, callback) => {
  const num = Number(value);
  if (value === "" || value == null) return callback();
  if (num < 0) {
    return callback(new Error("小数位数不能为负数"));
  }
  // 超过10位且弹窗未打开才执行弹窗逻辑
  if (num > 10 && !isDecimalModalOpen) {
    isDecimalModalOpen = true;
    try {
      await proxy.$modal.confirm(
          "小数位数超过10位，过长小数会占用大量存储，并且查询、计算时会严重影响性能，是否确定使用该位数？",
          "风险提示",
          {
            confirmButtonText: "确定使用",
            cancelButtonText: "重新修改",
            type: "warning"
          }
      );
      // 用户确认，校验放行
      callback();
    } catch (err) {
      // // 用户取消，抛出校验失败
      // callback(new Error("请重新设置10以内小数位数"));
    } finally {
      // 无论确认/取消，都释放锁
      isDecimalModalOpen = false;
    }
    return;
  }
  callback();
};

defineExpose({ validate });
</script>
