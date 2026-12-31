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
  <el-dialog class="resource-form-dialog autoHeight" align-center :model-value="true" :title="resource.id ? t('att.resource.editResource') : t('att.resource.newResource')" width="min(700px, 94vw)"
             :close-on-click-modal="false" :show-close="!saving" :close-on-press-escape="!saving" @close="$emit('close')"
  >
    <el-alert class="form-notice" type="info" show-icon :closable="false"
              :title="t('att.resource.formHelp')"
    />
    <el-form ref="formRef" :model="form" label-width="101px" @submit.prevent="save">
      <el-form-item :label="t('att.resource.resourceName')" prop="name" :rules="nameRules">
        <el-input v-model.trim="form.name" maxlength="128" :placeholder="t('att.resource.enterName')" />
      </el-form-item>
      <el-form-item :label="t('att.resource.resourceType')" prop="resourceType" :rules="required">
        <el-select v-model="form.resourceType" :disabled="Boolean(resource.id)" :placeholder="t('att.resource.pickResourceType')" @change="resetFile">
          <el-option label="File" :value="resource.resourceType && resource.resourceType !== 'JAR' ? resource.resourceType : 'FILE'" />
          <el-option label="JAR" value="JAR" />
        </el-select>
        <div class="help">{{ resourceTypeHelp }}</div>
      </el-form-item>
      <el-form-item v-if="form.resourceType === 'JAR' && !resource.id && !projectId" :label="t('att.resource.jarUsage')">
        <el-select v-model="form.usageType">
          <el-option :label="t('att.resource.taskJar')" value="TASK_JAR" />
          <el-option :label="t('att.resource.functionJar')" value="UDF_JAR" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="form.resourceType && form.resourceType !== 'JAR'" :label="t('att.resource.fileType')" prop="fileType" :rules="fileTypeRules">
        <ResourceFileTypeSelect v-model="form.fileType" @update:model-value="fileTypeManual = Boolean($event) && $event !== suggestedType" />
        <div class="help">
          {{ suggestedType ? t('att.resource.detectedType', { type: suggestedType }) : t('att.resource.autoDetect') }}
          <el-button v-if="suggestedType && fileTypeManual" link type="primary" @click="useDetectedType">{{ t('att.resource.useDetected') }}</el-button>
        </div>
      </el-form-item>
      <el-form-item :label="t('att.resource.engineType')" prop="engineType" :rules="required">
        <el-select v-model="form.engineType">
          <el-option v-for="(name, code) in engines" :key="code" :value="code"
                     :label="code === 'SPARK' && hasProjectSpark ? t('att.resource.projectEngine') : name"
          />
        </el-select>
        <div class="help">{{ form.engineType === 'NONE'
          ? t('att.resource.anyEngineHelp')
          : t('att.resource.engineHelp') }}</div>
      </el-form-item>
      <el-form-item :label="t('att.resource.upload')" required>
          <input ref="input" type="file" hidden :accept="form.resourceType === 'JAR' ? '.jar' : undefined"
                 @change="localPicked($event.target.files[0]); $event.target.value = ''"
          />
          <button v-if="!displayedFile" type="button" class="upload-area" @click="input.click()" @dragover.prevent
                  @drop.prevent="localPicked($event.dataTransfer.files[0])"
          >
            <el-icon><UploadFilled /></el-icon>
            <span>{{ t('att.resource.dropFile') }}</span>
            <small>{{ uploadFormats }}</small>
          </button>
        <div v-if="displayedFile" class="file-preview">
          <ResourceFileIcon :type="form.resourceType === 'JAR' ? 'JAR' : form.fileType" />
          <div class="file-info">
            <div class="file-name" :title="displayedFile.name">{{ displayedFile.name }}</div>
            <div class="help">{{ formatSize(displayedFile.size) }} · {{ keepOriginal ? t('att.resource.currentVersionTag', { version: resource.versionNo }) : t('att.resource.fileSelected') }}</div>
          </div>
          <el-button link type="primary" @click="input.click()">{{ t('att.resource.replaceFile') }}</el-button>
          <el-button v-if="picked" link icon="Close" :aria-label="t('att.resource.removeFile')" @click="resetFile" />
        </div>
        <div class="help">{{ fileSourceHelp }}</div>
        <div v-if="fileError" class="el-form-item__error">{{ fileError }}</div>
      </el-form-item>
      <el-form-item v-if="resource.id && picked" :label="t('att.resource.changeNote')">
        <el-input v-model="form.changeNote" type="textarea" maxlength="256" show-word-limit
                  :placeholder="t('att.resource.changeNotePlaceholder')"
        />
      </el-form-item>
      <el-form-item :label="t('att.resource.owner')" prop="ownerId" :rules="required">
        <el-select v-model="form.ownerId" filterable remote :remote-method="loadOwners" :loading="ownersLoading"
                   :placeholder="t('att.resource.pickOwner')" @visible-change="$event && loadOwners('')"
        >
          <el-option v-for="owner in ownerOptions" :key="owner.id" :value="owner.id" :label="owner.name" />
        </el-select>
      </el-form-item>
      <el-form-item :label="t('att.resource.contact')">
        <el-input :model-value="ownerOptions.find(owner => owner.id === form.ownerId)?.phone" disabled :placeholder="t('att.resource.autoContact')" />
      </el-form-item>
      <el-form-item :label="t('att.resource.status')" required>
        <el-radio-group v-model="form.validFlag">
          <el-radio :value="false">{{ t('att.resource.disabled') }}</el-radio>
          <el-radio :value="true">{{ t('att.resource.enabled') }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item :label="t('att.resource.description')">
        <el-input v-model="form.description" maxlength="256" type="textarea" :rows="3" show-word-limit
                  :placeholder="t('att.resource.descriptionPlaceholder')"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="saving" @click="$emit('close')">{{ t('att.resource.cancel') }}</el-button>
      <el-button type="primary" :loading="saving" @click="save">{{ t('att.resource.confirm') }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { useI18n } from 'vue-i18n';
import { computed, onMounted, reactive, ref, shallowRef } from 'vue';
import { UploadFilled } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import useUserStore from '@/store/system/user';
import { listAvailableComputeEngines } from '@/api/att/resource/resource';
import { addAttResource, listAttResourceOwners, updateAttResource } from '@/api/att/resource/resource';
import ResourceFileIcon from './ResourceFileIcon.vue';
import ResourceFileTypeSelect from './ResourceFileTypeSelect.vue';
import { detectFileType, getEngines, formatSize, matchesResourceType, normalizeFileType, validFileType } from './resourceDisplay';

const { t } = useI18n();
const engines = computed(() => getEngines(t));

const props = defineProps({ resource: { type: Object, required: true }, projectId: { type: [Number, String], default: undefined } });
const emit = defineEmits(['close', 'saved']);
const user = useUserStore();
const resource = props.resource;
const form = reactive({
  id: resource.id,
  name: resource.name || '',
  resourceType: resource.resourceType || '',
  fileType: resource.fileType || '',
  engineType: resource.engineType || 'SPARK',
  scope: resource.scope || (props.projectId ? 'PROJECT' : 'PUBLIC'),
  projectId: resource.projectId ?? props.projectId,
  usageType: resource.id ? resource.usageType : "TASK_JAR",
  ownerId: resource.ownerId,
  description: resource.description || '',
  remark: resource.remark,
  validFlag: Boolean(resource.validFlag),
  baseVersionId: resource.currentVersionId,
  changeNote: '',
});
const picked = shallowRef(null);
const keepOriginal = ref(Boolean(resource.fileName));
const original = { name: resource.fileName, size: resource.fileSize };
const displayedFile = computed(() => picked.value || (keepOriginal.value ? original : null));
const resourceTypeHelp = computed(() => {
  if (form.resourceType === 'JAR') return t('att.resource.jarHelp');
  if (form.resourceType) return t('att.resource.fileHelp');
  return t('att.resource.resourceTypeHelp');
});
const uploadFormats = computed(() => {
  if (form.resourceType === 'JAR') return t('att.resource.jarFiles');
  if (form.resourceType) return t('att.resource.anyFileFormat');
  return t('att.resource.resourceTypeFirst');
});
const fileSourceHelp = computed(() => {
  return resource.id ? t('att.resource.versionHelp') : t('att.resource.uploadLimit');
});
const suggestedType = computed(() => detectFileType(displayedFile.value?.name));
const fileTypeManual = ref(Boolean(form.fileType && form.fileType !== suggestedType.value));
const fileError = ref('');
const formRef = ref();
const input = ref();
const saving = ref(false);
const ownersLoading = ref(false);
const hasProjectSpark = ref(false);
const initialOwner = resource.ownerId ? { id: resource.ownerId, name: resource.ownerName || String(resource.ownerId), phone: resource.ownerPhone } : null;
const ownerOptions = ref(initialOwner ? [initialOwner] : []);
const required = [{ required: true, message: t('att.resource.selectRequired'), trigger: 'change' }];
const nameRules = [{ required: true, whitespace: true, message: t('att.resource.enterName'), trigger: 'blur' }];
const fileTypeRules = [{
  validator: (_rule, value, callback) => validFileType(normalizeFileType(value))
    ? callback() : callback(new Error(t('att.resource.fileTypeLength'))),
  trigger: 'change',
}];
let ownerRequest = 0;

onMounted(() => {
  loadOwners('');
  if (props.projectId) loadProjectSpark();
});

async function loadProjectSpark() {
  try {
    const result = await listAvailableComputeEngines(props.projectId, 'SPARK');
    hasProjectSpark.value = Array.isArray(result?.data) && result.data.length > 0;
  } catch {
    // The engine endpoint may be unavailable before the engine module is merged.
  }
}

async function loadOwners(search) {
  const id = ++ownerRequest;
  ownersLoading.value = true;
  try {
    const { data } = await listAttResourceOwners({ projectId: props.projectId, search });
    if (id !== ownerRequest) return;
    const owner = ownerOptions.value.find(item => item.id === form.ownerId);
    ownerOptions.value = owner && !data.some(item => item.id === owner.id) ? [owner, ...data] : data;
    if (!resource.id && !form.ownerId) {
      form.ownerId = data.find(item => String(item.id) === String(user.id))?.id;
    }
  } catch {
    // The request interceptor handles server errors.
  } finally {
    if (id === ownerRequest) ownersLoading.value = false;
  }
}

function resetFile() {
  picked.value = null;
  keepOriginal.value = false;
  form.fileType = '';
  fileTypeManual.value = false;
  fileError.value = '';
}

function useDetectedType() {
  form.fileType = suggestedType.value;
  fileTypeManual.value = false;
}

function selectFile(file) {
  if (!file) return;
  if (!form.resourceType) {
    fileError.value = t('att.resource.resourceTypeFirst');
    return;
  }
  if (!matchesResourceType(file.name, form.resourceType)) {
    fileError.value = t('att.resource.jarOnly');
    return;
  }
  if (file.size > 500 * 1024 * 1024) {
    fileError.value = t('att.resource.fileTooLarge');
    return;
  }
  const useDetected = !fileTypeManual.value || Boolean(displayedFile.value);
  picked.value = file;
  keepOriginal.value = false;
  if (!form.name) form.name = file.name.slice(0, 128);
  if (useDetected && form.resourceType !== 'JAR') useDetectedType();
  fileError.value = '';
}

function localPicked(file) { selectFile(file); }

async function save() {
  if (saving.value) return;
  form.fileType = normalizeFileType(form.fileType);
  fileError.value = displayedFile.value ? '' : t('att.resource.fileRequired');
  if (!await formRef.value.validate().catch(() => false) || fileError.value) return;
  saving.value = true;
  try {
    const payload = { ...form };
    if (!resource.id && form.resourceType !== 'JAR') delete payload.usageType;
    const file = picked.value;
    await (resource.id ? updateAttResource(payload, file) : addAttResource(payload, file));
    ElMessage.success(resource.id ? t('att.resource.saved') : t('att.resource.created'));
    emit('saved', !resource.id);
  } catch {
    // Keep the form open so the user can correct the server error.
  } finally {
    saving.value = false;
  }
}
</script>

<style scoped>
.form-notice {
  margin-bottom: 15px;
}

.el-select,
.help,
.file-preview,
.upload-area {
  width: 100%;
}

.help {
  color: var(--qt-text-secondary, var(--el-text-color-secondary));
  font-size: 12px;
  line-height: var(--qt-space-5);
}

.help .el-button {
  margin-left: 6px;
}

.file-preview,
.upload-area {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
}

.file-preview {
  margin-top: 6px;
  padding: var(--qt-space-2) 10px;
  border: 1px solid var(--el-border-color);
  border-radius: var(--el-border-radius-base);
  background: var(--el-fill-color-light);
}

.file-info {
  flex: 1;
  min-width: 0;
}

.file-name {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
}

.upload-area {
  flex-direction: column;
  justify-content: center;
  gap: var(--qt-space-1);
  padding: 15px;
  color: var(--el-text-color-regular);
  background: var(--el-fill-color-blank);
  border: 1px dashed var(--el-border-color);
  border-radius: var(--el-border-radius-base);
  cursor: pointer;
  line-height: 1.5;
}

.upload-area .el-icon {
  color: var(--el-text-color-secondary);
  font-size: 24px;
}

.upload-area small {
  color: var(--el-text-color-secondary);
}

.upload-area:hover,
.upload-area:focus-visible {
  border-color: var(--el-color-primary);
}

:global(.resource-form-dialog > .el-dialog__body) {
  max-height: calc(100dvh - 145px);
  overflow: auto;
}
</style>
