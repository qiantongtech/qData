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
  <starrocks-endpoint-form
    ref="formRef"
    :model-value="modelValue"
    :readonly="readonly"
    side="source"
    @update:model-value="emit('update:modelValue', $event)"
    @schema-change="emit('schemaChange', $event)"
  >
    <template #default="{ config, bind, update, fields }">
      <div class="h2-titles row-full">数据读取配置</div>
      <qt-form-item
        label="读取批次大小"
        prop="scan_batch_rows"
        required
        tip="单次从 StarRocks 读取的最大行数。当前预设为 2000 行，连接器原生默认值为 1024 行。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('scan_batch_rows')"
            :min="1"
            :max="INT_MAX"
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
        prop="request_tablet_size"
        tip="值越小则可能生成更多分片，实际并行度由任务配置决定。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('request_tablet_size')"
            :min="1"
            :max="INT_MAX"
            :step="1"
            controls-position="right"
            placeholder="请输入分片大小"
            class="unit-input__control"
          />
          <span class="unit-input__unit">行</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="扫描内存上限"
        prop="scan_mem_limit"
        required
        tip="单个 StarRocks BE 扫描查询允许使用的最大内存，原生默认 1024 MB；不是整个同步任务的总内存。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('scan_mem_limit')"
            :min="1"
            :max="1048576"
            :step="1"
            controls-position="right"
            placeholder="请输入扫描内存上限"
            class="unit-input__control"
          />
          <span class="unit-input__unit">MB</span>
        </div>
      </qt-form-item>
      <qt-form-item label="数据过滤" prop="scan_filter" class="row-full">
        <el-input
          :model-value="config.scan_filter"
          type="textarea"
          :rows="3"
          maxlength="1000个字符"
          show-word-limit
          placeholder="例如：dt >= '$[yyyy-MM-dd-1]' AND order_status = 1"
          @update:model-value="update({ scan_filter: $event })"
        />
        <template #tip>
          <span class="form-item-description">
            只填写筛选条件，不需要输入
            WHERE，也不要在末尾加分号。可引用内置参数，如 ${system.biz.date}、$[yyyy-MM-dd-1]，运行时由平台解析。
          </span>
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
        </template>
      </qt-form-item>
      <!-- 条件编辑器: 与整库同步同一编辑器, 确定后按原输入框口径写回 scan_filter -->
      <filter-condition-dialog
        v-model:visible="filterDialogVisible"
        :model-value="config.scan_filter || ''"
        :table-name="config.tables?.[0] || ''"
        :fields="fields || []"
        connector-id="starrocks"
        @confirm="(value) => update({ scan_filter: value })"
      />
    </template>
  </starrocks-endpoint-form>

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

<script setup>
/**
 * @file sourceForm.vue
 * @description StarRocks 离线输入配置。
 * @author Codex
 * @created 2026-11-13
 * @prop {Object} modelValue 当前端点配置。
 * @prop {boolean} readonly 是否只读。
 * @emits update:modelValue 更新业务配置。
 * @emits schemaChange 更新字段映射元数据。
 */
import { ref } from "vue";

import ParamPresets from "../shared/paramPresets.vue";
import FilterConditionDialog from "../../../components/sqlCondition/FilterConditionDialog.vue";
import { INT_MAX } from "./adapter.js";
import StarrocksEndpointForm from "./endpointForm.vue";

defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
});
const emit = defineEmits(["update:modelValue", "schemaChange"]);
const formRef = ref(null);
const paramPresetsVisible = ref(false);
const filterDialogVisible = ref(false);

defineExpose({
  validate: () => formRef.value?.validate() ?? false,
  getData: () => formRef.value.getData(),
});
</script>
