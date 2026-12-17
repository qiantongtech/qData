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
    title="申请资产使用权限"
    width="600px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="applyFormRef"
      :model="applyForm"
      :rules="applyRules"
      label-width="120px"
    >
      <el-form-item label="集市资产名称" prop="assetName">
        <el-input v-model="applyForm.assetName" disabled />
      </el-form-item>
      <el-form-item label="申请周期" prop="applyType">
        <el-select
          v-model="applyForm.applyType"
          placeholder="请选择申请周期"
          @change="handleApplyTypeChange"
        >
          <el-option
            v-for="item in da_assetmart_apply_type"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item
        v-if="applyForm.applyType === '2'"
        label="申请周期"
        prop="dateRange"
      >
        <el-date-picker
          v-model="applyForm.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="申请理由" prop="applyReason">
        <!-- 修正maxlength、增加失焦去空格 -->
        <el-input
          v-model="applyForm.applyReason"
          type="textarea"
          :rows="4"
          placeholder="请输入申请理由"
          maxlength="256个字符"
          show-word-limit
          @blur="trimApplyReason"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visibleDialog = false">取消</el-button>
        <el-button
          type="primary"
          @click="handleSubmitApply"
          :loading="applyLoading"
        >
          确定
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from "vue";
import { getCurrentInstance } from "vue";
import { addAssetMartApply } from "@/api/da/assetMartApply/assetMartApply";

const { proxy } = getCurrentInstance();
const { da_assetmart_apply_type } = proxy.useDict("da_assetmart_apply_type");

const props = defineProps({
  visible: { type: Boolean, default: false },
  assetId: { type: [String, Number], default: null },
  assetName: { type: String, default: "" },
});

const emit = defineEmits(["update:visible", "success"]);

const applyFormRef = ref(null);
const applyLoading = ref(false);

const visibleDialog = ref(false);

const applyForm = reactive({
  id: null,
  assetName: "",
  applyType: "",
  dateRange: [],
  applyReason: "",
  assetId: 0,
});

// 完全匹配清单3条校验规则
const applyRules = {
  assetName: [
    { required: true, message: "请输入集市资产名称", trigger: "change" },
  ],
  applyType: [{ required: true, message: "请选择申请周期", trigger: "change" }],
  dateRange: [
    {
      required: true,
      message: "请选择申请周期时间范围",
      trigger: "change",
    },
  ],
  applyReason: [
    // 1. 必填校验
    { required: true, message: "请输入申请事由", trigger: ["blur", "submit"] },
    // 2. 纯空格拦截
    {
      validator: (rule, val, callback) => {
        const trimVal = val ? val.trim() : "";
        if (trimVal === "") {
          callback(new Error("请输入申请事由"));
        } else {
          callback();
        }
      },
      trigger: ["blur", "submit"],
    },
    // 3. 最大500字符，输入/提交双触发
    {
      max: 500,
      message: "申请事由不能超过500个字符",
      trigger: ["input", "submit"],
    },
  ],
};

// 失焦自动去除前后空格（清单要求自动去空格）
const trimApplyReason = () => {
  if (applyForm.applyReason) {
    applyForm.applyReason = applyForm.applyReason.trim();
  }
};

watch(
  () => props.visible,
  (newVal) => {
    visibleDialog.value = newVal;
    if (newVal) {
      resetForm();
      applyForm.id = props.assetId;
      applyForm.assetName = props.assetName || "";
    }
  }
);

watch(visibleDialog, (newVal) => {
  emit("update:visible", newVal);
});

function handleApplyTypeChange() {
  applyForm.dateRange = [];
}

function resetForm() {
  applyForm.id = null;
  applyForm.assetName = "";
  applyForm.applyType = "";
  applyForm.dateRange = [];
  applyForm.applyReason = "";
  if (applyFormRef.value) {
    applyFormRef.value.resetFields();
  }
}

function handleClose() {
  resetForm();
}

function handleSubmitApply() {
  applyFormRef.value.validate((valid) => {
    if (valid) {
      let params = {
        assetMartId: applyForm.id,
        applyType: applyForm.applyType,
        applyReason: applyForm.applyReason,
        status: 2,
        assetId: applyForm.assetId,
      };
      if (
        applyForm.applyType === "2" &&
        applyForm.dateRange &&
        applyForm.dateRange.length === 2
      ) {
        params.starttime = applyForm.dateRange[0];
        params.endtime = applyForm.dateRange[1];
      }
      applyLoading.value = true;
      addAssetMartApply(params)
        .then((res) => {
          visibleDialog.value = false;
          emit("success");
        })
        .catch(() => {
          applyLoading.value = false;
        })
        .finally(() => {
          applyLoading.value = false;
        });
    }
  });
}
</script>
