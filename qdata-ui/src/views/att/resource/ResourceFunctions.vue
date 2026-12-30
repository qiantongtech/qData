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
  <div>
    <qt-wrap :columns="columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
          :items="searchItems"
          :params="filters"
          :table-ref="tableRef"
        />
      </template>
      <template #actions-data>
        <el-button
          v-hasPermi="[permission + ':add']"
          type="primary"
          plain
          icon="Plus"
          @click="openForm()"
        >{{ t('att.resource.add') }}</el-button>
      </template>
      <qt-table
        :key="projectId ?? 'public'"
        ref="tableRef"
        :columns="columns"
        :params="queryParams"
        :func="listAttResourceFunction"
      >
        <template #validFlag="{ row }">
          <el-tag :type="row.validFlag ? 'success' : 'info'">
            {{ row.validFlag ? t('att.resource.enabled') : t('att.resource.inactive') }}
          </el-tag>
        </template>
        <template #handle="{ row }">
          <el-button
            v-hasPermi="[permission + ':edit']"
            link
            type="primary"
            @click="openForm(row)"
          >{{ t('att.resource.edit') }}</el-button>
          <el-button
            v-hasPermi="[permission + ':remove']"
            link
            type="danger"
            @click="deleteDialog.open(row.id, t('att.resource.function'), row.name)"
          >{{ t('att.resource.delete') }}</el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog
      v-if="form"
      v-model="dialogOpen"
      :title="form.id ? t('att.resource.editFunction') : t('att.resource.addFunction')"
      width="560px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" label-width="108px" @submit.prevent="save">
        <el-form-item :label="t('att.resource.functionName')" prop="name" :rules="requiredText">
          <el-input v-model.trim="form.name" maxlength="64" />
        </el-form-item>
        <el-form-item :label="t('att.resource.engine')" prop="engineType" :rules="required">
          <el-select v-model="form.engineType" :disabled="Boolean(form.id)">
            <el-option v-for="option in engines" :key="option.value" v-bind="option" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('att.resource.functionType')" prop="functionType" :rules="required">
          <el-select v-model="form.functionType">
            <el-option v-for="option in functionTypes" :key="option.value" v-bind="option" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('att.resource.resourceId')" prop="resourceId" :rules="positiveId">
          <el-input v-model.trim="form.resourceId" :disabled="Boolean(form.id)" />
        </el-form-item>
        <el-form-item :label="t('att.resource.versionId')" prop="versionId" :rules="positiveId">
          <el-input v-model.trim="form.versionId" />
        </el-form-item>
        <el-form-item :label="t('att.resource.className')" prop="className" :rules="requiredText">
          <el-input v-model.trim="form.className" maxlength="255" />
        </el-form-item>
        <el-form-item :label="t('att.resource.example')">
          <el-input v-model="form.usageExample" type="textarea" maxlength="1024" />
        </el-form-item>
        <el-form-item :label="t('att.resource.status')">
          <el-switch v-model="form.validFlag" :active-text="t('att.resource.enabled')" :inactive-text="t('att.resource.inactive')" />
        </el-form-item>
        <el-form-item :label="t('att.resource.remark')">
          <el-input v-model="form.remark" type="textarea" maxlength="512" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogOpen = false">{{ t('att.resource.cancel') }}</el-button>
        <el-button type="primary" :loading="saving" @click="save">{{ t('att.resource.save') }}</el-button>
      </template>
    </el-dialog>

    <DeleteConfirmDialog ref="deleteDialog" @confirm-delete="remove" />
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n';
import { computed, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import DeleteConfirmDialog from '@/components/QtDeleteConfirmDialog/index.vue';
import { addAttResourceFunction, delAttResourceFunction, listAttResourceFunction, updateAttResourceFunction } from '@/api/att/resource/resource';

const { t } = useI18n();

const props = defineProps({ projectId: { type: [Number, String], default: undefined } });
const permission = 'att:resourceFunction';

const engines = [{ value: 'SPARK', label: 'Spark' }, { value: 'FLINK', label: 'Flink' }];
const functionTypes = computed(() => [
  { value: 'SCALAR', label: t('att.resource.scalar') },
  { value: 'TABLE', label: t('att.resource.table') },
  { value: 'AGGREGATE', label: t('att.resource.aggregate') },
]);
const enabled = computed(() => [{ value: true, label: t('att.resource.enabled') }, { value: false, label: t('att.resource.inactive') }]);
const filters = reactive({});
const queryParams = computed(() => ({ ...filters, projectId: props.projectId }));
const searchItems = computed(() => [
  { label: t('att.resource.functionName'), prop: 'name', component: { is: 'input' } },
  { label: t('att.resource.engine'), prop: 'engineType', component: { is: 'select', options: engines } },
  { label: t('att.resource.functionType'), prop: 'functionType', component: { is: 'select', options: functionTypes.value } },
  { label: t('att.resource.status'), prop: 'validFlag', component: { is: 'select', options: enabled.value } },
]);
const columns = computed(() => [
  { label: t('att.resource.id'), prop: 'id', width: 90 },
  { label: t('att.resource.functionName'), prop: 'name', showOverflowTooltip: true },
  { label: t('att.resource.engine'), prop: 'engineType', width: 110 },
  { label: t('att.resource.functionType'), prop: 'functionType', width: 120 },
  { label: t('att.resource.resourceId'), prop: 'resourceId', width: 110 },
  { label: t('att.resource.versionId'), prop: 'versionId', width: 110 },
  { label: t('att.resource.class'), prop: 'className', showOverflowTooltip: true },
  { label: t('att.resource.status'), prop: 'validFlag', slot: 'validFlag', width: 90 },
  { label: t('att.resource.action'), slot: 'handle', fixed: 'right', width: 140 },
]);

const tableRef = ref();
const deleteDialog = ref();
const dialogOpen = ref(false);
const formRef = ref();
const form = ref();
const saving = ref(false);
const required = [{ required: true, message: t('att.resource.selectRequired'), trigger: 'change' }];
const requiredText = [{ required: true, whitespace: true, message: t('att.resource.enterRequired'), trigger: 'blur' }];
const positiveId = [{ required: true, pattern: /^[1-9]\d*$/, message: t('att.resource.validId'), trigger: 'blur' }];

function openForm(row) {
  form.value = row ? { ...row } : { validFlag: true };
  dialogOpen.value = true;
}

async function save() {
  if (saving.value || !await formRef.value.validate().catch(() => false)) return;
  saving.value = true;
  try {
    await (form.value.id ? updateAttResourceFunction(form.value) : addAttResourceFunction(form.value));
    ElMessage.success(t('att.resource.saveSuccess'));
    dialogOpen.value = false;
    tableRef.value?.getList();
  } finally {
    saving.value = false;
  }
}

async function remove(id) {
  await delAttResourceFunction(id);
  ElMessage.success(t('att.resource.deleteSuccess'));
  tableRef.value?.getList();
}
</script>
