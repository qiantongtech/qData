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
  <!--  逻辑发布的弹窗  -->
  <el-dialog
    v-model="localVisible"
    :title="title"
    draggable
    class="warn-dialog"
    destroy-on-close
  >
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
            <qt-datasource-list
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
          <el-form-item label="发布模式" prop="releaseMode">
            <el-radio-group v-model="form.releaseMode">
              <el-radio label="1">删除重建</el-radio>
              <el-radio label="2">增量发布</el-radio>
            </el-radio-group>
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

<script setup name="PublishDialog">
import { ref, computed, getCurrentInstance } from "vue";
import { createMaterializedTable, batchPublish } from "@/api/dm/modelMaterialized";
import QtDatasourceList from "@/components/QtDatasource/List.vue";

const { proxy } = getCurrentInstance();

// 增量发布支持的数据库类型
const INCREMENT_RELEASE_DATASOURCE_TYPES = new Set([
  "oracle11",
  "oracle",
  "mysql",
  "dm8",
  "kingbase8",
  "postgresql",
]);

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "发布模型" },
  ids: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:dialogFormVisible", "confirm"]);

const form = ref({
  datasourceId: "",
  datasourceType: "",
  ip: "",
  datasourceConfig: "",
  port: "",
  datasourceName: "",
  releaseMode: "1",
});

const rules = ref({
  releaseMode: [
    { required: true, message: "请选择发布模式", trigger: "change" },
  ],
  description: [
    { max: 500, message: "描述不能超过500个字符", trigger: "blur" },
  ],
  remark: [{ max: 500, message: "备注不能超过500个字符", trigger: "blur" }],
});

const loading = ref(false);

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

const closeDialog = () => {
  form.value = {
    datasourceId: "",
    datasourceType: "",
    ip: "",
    datasourceConfig: "",
    port: "",
    datasourceName: "",
    releaseMode: "1",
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

    if (!isValid) return;

    const confirmMessage =
      form.value.releaseMode === "1"
        ? "确认选择删除重建吗？ 将清空原表数据并重新创建物理表结构。此操作不可逆转，请谨慎操作！"
        : "确认选择增量发布吗？保留原表数据，仅追加新增的字段列。适用于非破坏性的安全变更。";

    await proxy.$modal.confirm(confirmMessage, "系统提示", {
      confirmButtonText: "确认",
      cancelButtonText: "取消",
      type: "warning",
    });

    if (form.value.releaseMode === "2") {
      const datasourceType = String(form.value.datasourceType ?? "")
        .trim()
        .toLowerCase();
      if (!INCREMENT_RELEASE_DATASOURCE_TYPES.has(datasourceType)) {
        proxy.$message.warning(
          "增量发布暂只支持Oracle、Oracle11、MySQL、DM8、Kingbase8、PostgreSQL"
        );
        loading.value = false;
        return;
      }
    }

    loading.value = true;
    try {
      const apiFunc =
        props.ids?.length > 1 ? batchPublish : createMaterializedTable;
      const response = await apiFunc({
        modelId: props.ids,
        ...form.value,
        datasourceConfig:
          typeof form.value.datasourceConfig === "string"
            ? form.value.datasourceConfig
            : JSON.stringify(form.value.datasourceConfig ?? {}),
      });

      emit("confirm", form.value);
      closeDialog();
      proxy.$modal.msgSuccess(response.msg);
    } catch (error) {
      console.error(error);
    } finally {
      loading.value = false;
    }
  } catch {
    // 用户取消确认或表单校验未通过时不发起发布请求。
  }
};
</script>

<style scoped lang="scss">
.warn-dialog .el-dialog__body {
  max-height: 500px;
  overflow-y: auto;
}

.dialog-footer {
  text-align: right;

  .el-button {
    margin-left: 10px;
  }
}
</style>
