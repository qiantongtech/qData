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
  <doris-endpoint-form
    ref="innerRef"
    :model-value="modelValue"
    :readonly="readonly"
    side="source"
    @update:model-value="emit('update:modelValue', $event)"
    @schemaChange="emit('schemaChange', $event)"
  >
    <template #default="{ config, bind, update }">
      <el-alert
        v-if="config.read_mode === 'sql' || config.query_sql"
        type="warning"
        :closable="false"
        show-icon
        title="此任务原先使用自定义 SQL，请重新选择 Doris 来源表并配置数据过滤。"
        class="row-full"
      />
      <el-alert
        v-else-if="config.where_condition"
        type="warning"
        :closable="false"
        show-icon
        title="请复核原有过滤条件。保存数据过滤时仅填写条件表达式。"
        class="row-full"
      >
        <div>{{ config.where_condition }}</div>
        <el-button link type="primary" @click="update({ where_condition: '' })"
          >清除旧条件</el-button
        >
      </el-alert>

      <div class="h2-titles row-full">数据读取配置</div>
      <qt-form-item
        label="读取批次大小"
        prop="batch_size"
        required
        tip="单次从 Doris 读取的最大行数。当前预设为 1024 行，与连接器原生默认值一致。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('batch_size')"
            :min="1"
            :max="DORIS_INT_MAX"
            :step="1"
            controls-position="right"
            placeholder="请输入读取批次大小"
            class="unit-input__control"
          />
          <span class="unit-input__unit">行</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="分片大小"
        prop="tablet_size"
        tip="每个读取任务分片最多包含的 Doris 底层数据分片数。留空采用连接器默认上限（2147483647），不是自动计算最优值；数值越小，通常生成更多读取任务分片。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('tablet_size')"
            :min="1"
            :max="DORIS_INT_MAX"
            :step="1"
            placeholder="请输入分片大小"
            controls-position="right"
            class="unit-input__control"
          />
          <span class="unit-input__unit">行</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="扫描内存上限"
        prop="scan_mem_limit"
        required
        tip="每个 Doris BE 扫描请求允许使用的最大内存，原生默认 2048 MB；不是整个同步任务的总内存。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('scan_mem_limit')"
            :min="1"
            :max="DORIS_INT_MAX"
            :step="1"
            placeholder="请输入扫描内存上限"
            controls-position="right"
            class="unit-input__control"
          />
          <span class="unit-input__unit">MB</span>
        </div>
      </qt-form-item>
      <qt-form-item label="数据过滤" class="row-full">
        <el-input
          :model-value="config.filter_query"
          type="textarea"
          :rows="3"
          maxlength="1000个字符"
          show-word-limit
          :placeholder="filterPlaceholder"
          @update:model-value="
            update({ filter_query: $event, where_condition: '' })
          "
        />
        <template #tip>
          <div class="filter-tip-row">
            <span class="form-item-description">
              仅输入筛选条件，无需填写 WHERE 或末尾分号；可引用内置参数，如
              ${system.biz.date}、$[yyyy-MM-dd-1]。
            </span>
            <div class="filter-tip-actions">
              <el-button
                v-if="!readonly"
                type="primary"
                link
                icon="EditPen"
                :disabled="!config.tables?.[0]"
                :title="config.tables?.[0] ? '' : '请先选择来源表'"
                @click="filterDialogVisible = true"
              >
                条件编辑器
              </el-button>
              <el-button
                type="primary"
                link
                icon="Operation"
                @click="paramPresetsVisible = true"
              >
                参数设置
              </el-button>
            </div>
          </div>
        </template>
      </qt-form-item>
      <!-- 条件编辑器: 与整库同步同一编辑器, 确定后按原输入框口径写回 filter_query -->
      <filter-condition-dialog
        v-model:visible="filterDialogVisible"
        :model-value="config.filter_query || ''"
        :table-name="config.tables?.[0] || ''"
        :fields="innerRef?.tableFields || []"
        connector-id="doris"
        @confirm="(value) => update({ filter_query: value, where_condition: '' })"
      />
    </template>
  </doris-endpoint-form>
  <el-dialog
    v-model="paramPresetsVisible"
    title="参数设置"
    width="900px"
    destroy-on-close
  >
    <param-presets />
    <template #footer>
      <el-button @click="paramPresetsVisible = false">取消</el-button>
    </template>
  </el-dialog>
</template>

<script setup name="DorisSourceForm">
// Doris 离线输入表单，配置读取和过滤。

import { ref } from "vue";

import DorisEndpointForm from "./endpointForm.vue";
import ParamPresets from "../shared/paramPresets.vue";
import FilterConditionDialog from "../../../components/sqlCondition/FilterConditionDialog.vue";
import adapter, { DORIS_INT_MAX } from "./adapter.js";

/**
 * @prop {Object} modelValue 当前端点的业务配置。
 * @prop {boolean} readonly 是否禁用编辑。
 */
defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
});

/**
 * @emits update:modelValue 业务配置更新。
 * @emits schemaChange 字段映射使用的字段结构更新。
 */
const emit = defineEmits(["update:modelValue", "schemaChange"]);

const innerRef = ref(null);
const paramPresetsVisible = ref(false);
const filterDialogVisible = ref(false);

// 与 shared/jdbcSourceForm 的数据过滤同一占位提示口径
const filterPlaceholder = "示例：dt >= '$[yyyy-MM-dd-1]' AND order_status = 1";

/**
 * 校验输入表单并检查旧过滤条件是否已复核。
 * @returns {Promise<boolean>} 当前步骤是否通过校验。
 */
async function validate() {
  return (
    innerRef.value?.validate((config) => {
      if (config.where_condition)
        throw new Error("请复核原有过滤条件后重新填写数据过滤");
      adapter.source(config);
    }) ?? false
  );
}

/**
 * 读取输入端的有效配置。
 * @returns {Object} 当前端点配置。
 * @throws {Error} 共用表单尚未挂载。
 */
function getData() {
  if (!innerRef.value) throw new Error("Doris 输入表单尚未就绪");
  return innerRef.value.getData();
}

defineExpose({ validate, getData });
</script>

<style scoped lang="scss">
/* 数据过滤提示行: 说明文字居左、「参数设置」入口居右 */
.filter-tip-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--qt-space-2);
  width: 100%;
}

.filter-tip-actions {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: var(--qt-space-4);

  .el-button + .el-button {
    margin-left: 0;
  }
}
</style>
