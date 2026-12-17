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
  <!--  模型发布的弹窗  -->
  <el-dialog
    v-model="localVisible"
    :title="title"
    draggable
    class="warn-dialog"
    destroy-on-close
  >
    <!-- <div class="centered-text">
      您将对选择的{{
        ids?.length
      }}个逻辑模型进行逻辑发布，请选择数据资产的数据连接
    </div> -->
    <el-form
      ref="dpModelRefs"
      :model="form"
      :rules="rules"
      label-width="100px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item
            label="数据库连接"
            prop="datasourceId"
            :rules="[
              {
                required: true,
                message: '请选择数据库连接',
                trigger: 'change',
              },
            ]"
          >
            <DatasourceList
              v-model="form.datasourceId"
              placeholder="请选择数据连接"
              @change="handleDatasourceChange"
              filterable
              flag="dpModel"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="数据库类型" prop="datasourceType">
            <el-input
              v-model="form.datasourceType"
              placeholder="请选择数据库类型"
              disabled
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="数据库地址" prop="ip">
            <el-input
              v-model="form.ip"
              placeholder="请输入数据库地址"
              disabled
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述">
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
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" :loading="loading" @click="confirmDialog">
          {{ loading ? "发布中" : "确认" }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { createMdmMaterializedTable } from "@/api/mdm/model/model";
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  getCurrentInstance,
} from "vue";
import DatasourceList from "@/components/QtDatasource/List.vue";
import {
  getDatasourceData,
  getAvailableDatasource,
} from "@/components/QtDatasource/utils.js";
const { proxy } = getCurrentInstance();
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "发布模型" },
  ids: { type: Array, default: () => [] },
});
let createTypeList = ref();
// 监听 `visible` 的变化
watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      getDaDatasourceListList();
    }
  }
);

const getDaDatasourceListList = async () => {
  try {
    const response = await getDatasourceData();
    createTypeList.value = getAvailableDatasource(response, "dpModel");
  } catch (error) {
    console.error("请求失败:", error);
  }
};

const emit = defineEmits(["update:dialogFormVisible", "confirm"]);

// 处理弹窗显示状态
const localVisible = computed({
  get() {
    return props.visible;
  },
  set(value) {
    emit("update:dialogFormVisible", value);
  },
});

const handleDatasourceChange = (value, selectedDatasource) => {
  if (selectedDatasource) {
    form.value.ip = selectedDatasource.ip;
    form.value.datasourceConfig = selectedDatasource.datasourceConfig;
    form.value.datasourceType = selectedDatasource.datasourceType;
    form.value.datasourceName = selectedDatasource.datasourceName;
    form.value.port = selectedDatasource.port;
  }
};

const form = ref({
  datasourceId: "",
  datasourceType: "",
  ip: "",
  datasourceConfig: "",
  port: "",
  datasourceName: "",
});

const rules = ref({
  datasourceId: [
    { required: true, message: "请选择数据连接", trigger: "blur" },
  ],
});

const loading = ref(false);

const closeDialog = () => {
  form.value = {
    datasourceId: "",
    datasourceType: "",
    ip: "",
    datasourceConfig: "",
    port: "",
    datasourceName: "",
  };
  localVisible.value = false;
  proxy.resetForm("dpModelRefs");
};
const confirmDialog = async () => {
  try {
    const isValid = await new Promise((resolve, reject) => {
      proxy.$refs["dpModelRefs"].validate((valid) => {
        if (valid) {
          resolve(true);
        } else {
          reject("表单验证失败");
        }
      });
    });

    if (isValid) {
      loading.value = true;
      try {
        // 创建发布表格
        const response = await createMdmMaterializedTable({
          modelId: props.ids,
          ...form.value,
        });
        console.log(response);

        // 提交数据
        emit("confirm", form.value);

        // 关闭对话框
        closeDialog();
        // 提示成功
        proxy.$modal.msgSuccess(response.msg);
      } catch (error) {
        console.error(error);
      } finally {
        loading.value = false;
      }
    }
  } catch (error) {}
};
</script>

<style scoped lang="less">
.warn-dialog .el-dialog__body {
  max-height: 500px;
  overflow-y: auto;
}

.dialog-footer {
  text-align: right;
}

.dialog-footer .el-button {
  margin-left: 10px;
}

.centered-text {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 10%;
  text-align: center;
  font-size: var(--qt-font-size-base);
  color: var(--qt-text-primary);
}
</style>
