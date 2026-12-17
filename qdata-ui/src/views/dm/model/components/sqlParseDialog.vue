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
    v-model="state.visible"
    :title="state.title"
    width="1100px"
    draggable
    destroy-on-close
    @close="closeDialog"
    @opened="handleOpened"
  >
    <div class="sql-parse-container" v-loading="state.loading">
      <qt-guide-tip-panel
        title="可输入 CREATE TABLE DDL，系统解析字段名称、字段类型及字段注释，并生成可引入的字段列表。解析后可选择需要引入的字段，字段引入后仍可在当前模型中继续完善中文名称、数据元及其他字段属性。"
        type="hint"
        allow-wrap
        class="mb15"
      />

      <el-form :model="form" label-width="100px" class="datasource-form">
        <el-form-item label="数据连接类型" prop="datasourceType">
          <qt-datasource-list
            v-model="form.datasourceType"
            flag="dmSqlParse"
            selection-mode="type"
            placeholder="请选择数据连接类型"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <div class="editor-section mb15">
        <div class="editor-toolbar">
          <el-button type="primary" link @click="handleFormatSql">
            <img
              src="@/assets/common/icons/sql/format.svg"
              alt=""
              class="btn-icon"
            />
            格式化
          </el-button>
        </div>
        <div class="editor-content">
          <qt-sql-editor
            ref="sqlEditorRef"
            :value="form.sql"
            placeholder="请输入SQL"
            class="sql-editor-container"
            @changeTextarea="(val) => (form.sql = val)"
          />
          <el-button class="copy-btn" link @click="handleCopyLogic">
            <img
              src="@/assets/common/icons/sql/copy.svg"
              alt=""
              class="copy-icon"
            />
          </el-button>
        </div>
      </div>

      <toolbar-with-tip
        tip="解析结果仅用于生成字段结构，请勾选需要引入当前模型的字段。"
        class="mt15"
      >
        <el-button type="primary" @click="handleParse" :loading="state.loading">
          解析SQL
        </el-button>
      </toolbar-with-tip>

      <div class="h2-titles mb15">字段列表</div>

      <el-table
        ref="parseTableRef"
        :data="state.parsedFields"
        height="320"
        @row-click="handleRowClick"
        @selection-change="handleSelectionChange"
      >
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无数据</p>
          </div>
        </template>
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column
          prop="index"
          label="序号"
          width="90"
          align="center"
          sortable
        />
        <el-table-column
          prop="fieldName"
          label="字段名称"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column
          prop="fieldComment"
          label="中文名称"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column
          prop="dataType"
          label="类型"
          min-width="150"
          show-overflow-tooltip
        />
      </el-table>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="handleConfirm"> 确认 </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { writeClipboardText } from "@/directive/common/copyText.js";
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { FullScreen, DocumentCopy } from "@element-plus/icons-vue";
import QtSqlEditor from "@/components/QtSqlEditor/index.vue";
import QtDatasourceList from "@/components/QtDatasource/List.vue";
import ToolbarWithTip from "@/views/dm/components/ToolbarWithTip/index.vue";
import { parseSql } from "@/api/dm/model/model";

const emit = defineEmits(["success"]);

const sqlEditorRef = ref(null);
const parseTableRef = ref(null);

const state = reactive({
  visible: false,
  title: "从SQL解析",
  loading: false,
  parsedFields: [],
  selectedFields: [],
});

const defaultFormState = {
  sql: `-- ============================================
-- MySQL 示例：用户表
-- ============================================
CREATE TABLE \`users\` (
  \`id\` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID主键',
  \`username\` VARCHAR(50) NOT NULL COMMENT '用户名',
  \`email\` VARCHAR(100) NOT NULL COMMENT '邮箱',
  \`status\` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-激活, 0-禁用/未激活',
  \`created_at\` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建/激活时间',
  PRIMARY KEY (\`id\`),
  KEY \`idx_status_created\` (\`status\`, \`created_at\`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';`,
  datasourceType: "MySql",
};

const form = ref({ ...defaultFormState });

const open = (config = {}) => {
  Object.assign(state, {
    title: "从SQL解析",
    loading: false,
    parsedFields: [],
    selectedFields: [],
    ...config,
  });
  form.value = { ...defaultFormState };
  state.visible = true;
};

const closeDialog = () => {
  state.visible = false;
  reset();
};

const handleOpened = () => {
  if (sqlEditorRef.value) {
    sqlEditorRef.value.refresh();
  }
};

const reset = () => {
  form.value = { ...defaultFormState };
  state.parsedFields = [];
  state.selectedFields = [];
};

const handleFormatSql = () => {
  if (sqlEditorRef.value) {
    sqlEditorRef.value.format();
  }
};

const handleValidate = () => {
  ElMessage.info("功能开发中");
};

const handleCopyLogic = async (event) => {
  if (!form.value.sql) {
    ElMessage.warning("内容为空");
    return;
  }
  try {
    await writeClipboardText(form.value.sql, event.currentTarget.parentElement);
    ElMessage.success("复制成功");
  } catch (err) {
    ElMessage.error("复制失败");
  }
};

const handleFullscreen = () => {
  ElMessage.info("全屏功能开发中");
};

const handleParse = async () => {
  if (!form.value.datasourceType) {
    ElMessage.warning("请选择数据连接类型");
    return;
  }

  if (!form.value.sql.trim()) {
    ElMessage.warning("请输入 SQL 语句");
    return;
  }

  state.loading = true;

  try {
    const res = await parseSql({
      sqlText: form.value.sql,
      dbType: form.value.datasourceType,
    });
    state.parsedFields = (res.data || []).map((item, index) => ({
      index: index + 1,
      fieldName: item.engName,
      fieldComment: item.cnName,
      dataType: item.columnType,
      columnLength: item.columnLength,
      columnScale: item.columnScale,
      defaultValue: item.defaultValue,
      pkFlag: item.pkFlag,
      nullableFlag: item.nullableFlag,
      sortOrder: item.sortOrder,
    }));
    ElMessage.success("解析成功");
  } catch (error) {
    console.error("解析SQL失败:", error);
  } finally {
    state.loading = false;
  }
};

const handleSelectionChange = (selection) => {
  state.selectedFields = selection;
};

const handleRowClick = (row, _column, event) => {
  // 排除点击复选框本身，避免 toggle 两次导致状态错乱
  if (event?.target?.closest?.(".el-table__checkbox, .el-checkbox")) {
    return;
  }
  parseTableRef.value?.toggleRowSelection(row);
};

const handleConfirm = () => {
  if (!state.selectedFields.length) {
    ElMessage.warning("请先勾选需要引入的字段");
    return;
  }

  // 将选中的字段通过 success 事件传递出去
  emit("success", state.selectedFields);
  closeDialog();
};

defineExpose({ open });
</script>

<style scoped lang="scss">
.guide-tip-panel {
  margin-bottom: var(--qt-space-4);
}

.datasource-form {
  margin-bottom: var(--qt-space-4);
}
</style>
