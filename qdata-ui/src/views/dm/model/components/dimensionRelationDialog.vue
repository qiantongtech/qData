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
    width="700px"
    draggable
    destroy-on-close
    @close="closeDialog"
    
  >
    <qt-guide-tip-panel
      title="当前字段将作为关联键，与逻辑表建立关联关系。关联字段默认指向目标维度主键。"
      type="hint"
      class="mb15"
    />
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="130px"
      class="column-form"
    >
      <el-form-item label="当前字段" prop="currentField" class="row-full">
        <el-input v-model="form.currentField" readonly disabled placeholder="请选择当前字段" />
      </el-form-item>
      <el-form-item label="关联业务实体" prop="dimEntityId" class="row-full">
        <business-entity-selector
          v-model="form.dimEntityId"
          mode="mixed"
          type="condition"
          :data="businessObjects"
          :loading="loadingEntities"
          placeholder="请选择关联业务实体"
          allow-created
          @change="handleEntityChange"
        />
      </el-form-item>
      
      <qt-form-item label="关联逻辑表" prop="dimModelId" tip="建议与当前字段含义一致的维度表。如所属部门关联部门维度、所属区域关联区域维度。" class="row-full">
        <div class="model-select-with-btn">
          <el-select
            v-model="form.dimModelId"
            placeholder="请选择要建立关联关系的逻辑表"
            clearable
            filterable
            :loading="loadingModels"
            @change="handleModelChange"
          >
            <el-option
              v-for="item in dimModels"
              :key="item.id"
              :label="item.modelName + (item.modelComment ? `(${item.modelComment})` : '')"
              :value="item.id"
            />
          </el-select>
          <el-button
            v-if="showCreateModelBtn"
            type="primary"
            plain
            class="create-model-btn"
            @click="openCreateModelTab"
          >
            <i class="iconfont-mini icon-xinzeng mr5"></i>创建逻辑表
          </el-button>
        </div>
      </qt-form-item>
      
      <qt-form-item label="角色名称" prop="dimensionRole" tip="用于区分该维度在当前模型中的含义。如下单客户、收货客户、商品、门店等。" class="row-full">
        <el-input v-model="form.dimensionRole" placeholder="请输入角色名称" />
      </qt-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" :loading="state.submitLoading" @click="submit">
          保存
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, computed, getCurrentInstance, onMounted, onBeforeUnmount, onActivated, onDeactivated } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { listDmEntityWithModelStatus } from '@/api/dm/entity/entity';
import { listDmModel } from '@/api/dm/model/model';
import BusinessEntitySelector from './businessEntitySelector.vue';

const { proxy } = getCurrentInstance();
const router = useRouter();

const props = defineProps({
  targetType: {
    type: String,
    default: 'DIM' // 'DIM' | 'DWD'
  }
});

const formRef = ref(null);
const businessObjects = ref([]);
const dimModels = ref([]);
const loadingEntities = ref(false);
const loadingModels = ref(false);

const state = reactive({
  visible: false,
  title: '关联维度',
  submitLoading: false,
  currentRow: null,
  currentModelId: null,
  /** 编辑模式下关联维度在原数组中的序号，新增时为 null */
  currentIndex: null,
  /** 加载逻辑表时是否仅保留当前模型，编辑模式需放开限制 */
  restrictToCurrent: true,
  allFields: [],
  /** 当前选中的关联业务实体完整信息（含 hasCreatedModel、entityType） */
  selectedEntityInfo: null,
  /** 父模型的数据时效，跳转创建逻辑表时预填 */
  sourceDataTimeliness: null,
});

/** 是否显示"创建逻辑表"按钮：选中了实体且该实体尚未创建逻辑表 */
const showCreateModelBtn = computed(() => {
  if (!state.selectedEntityInfo) return false;
  return !state.selectedEntityInfo.hasCreatedModel;
});

const form = reactive({
  currentField: '',
  dimEntityId: null,
  dimModelId: null,
  dimensionName: '',
  entityName: '',
  dimensionRole: '',
});

const rules = reactive({
  currentField: [{ required: true, message: '当前字段不能为空', trigger: 'change' }],
  dimEntityId: [{ required: true, message: '请选择关联业务实体', trigger: 'change' }],
  dimModelId: [{ required: true, message: '请选择要建立关联关系的逻辑表', trigger: 'change' }],
  dimensionRole: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback();
          return;
        }
        let isDuplicate = false;
        if (state.allFields && state.allFields.length > 0) {
          for (const field of state.allFields) {
            const relations = field.dimensionRelations || [];
            for (let i = 0; i < relations.length; i++) {
              if (field.id === state.currentRow?.id && state.currentIndex === i) continue;
              if (relations[i].dimensionRole === value) {
                isDuplicate = true;
                break;
              }
            }
            if (isDuplicate) break;
          }
        } else {
          const relations = state.currentRow?.dimensionRelations || [];
          for (let i = 0; i < relations.length; i++) {
            if (state.currentIndex === i) continue;
            if (relations[i].dimensionRole === value) {
              isDuplicate = true;
              break;
            }
          }
        }
        if (isDuplicate) {
          callback(new Error('角色名称不能重复'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],
});

const emit = defineEmits(['success']);

function responseRows(response) {
  return response?.data?.rows || response?.data || response?.rows || [];
}

async function loadEntities() {
  loadingEntities.value = true;
  try {
    const entityResponse = await listDmEntityWithModelStatus({
      pageNum: 1,
      pageSize: 1000,
      validFlag: true,
    });
    const rows = responseRows(entityResponse);
    businessObjects.value = rows.map((item) => {
      const obj = {
        value: Number(item.id),
        name: item.name,
        code: item.engName || "",
        label: item.engName ? `${item.name}（${item.engName}）` : item.name,
        entityType: String(item.entityType || "1"),
        objType: String(item.objType || "1"),
        businessType: String(item.businessType || "1"),
        hasCreatedModel: !!item.hasCreatedModel,
        dimensionCreated: !!item.hasCreatedModel,
        created: !!item.hasCreatedModel,
      };
      return obj;
    });
  } finally {
    loadingEntities.value = false;
  }
}

/**
 * 加载逻辑表
 * @param {Number|String} [entityId] 关联业务实体 id
 */
async function loadModels(entityId) {
  loadingModels.value = true;
  try {
    const params = {
      pageNum: 1,
      pageSize: 1000,
      orderByColumn: 'create_time',
      isAsc: 'descending',
      tableType: "DIM,DWD",
      entityId: entityId || undefined,
    };
    // 编辑已有关联维度时不做当前模型过滤，避免关联的逻辑表被过滤掉
    if (state.currentModelId && state.restrictToCurrent) {
      params.id = state.currentModelId;
    }
    const response = await listDmModel(params);
    dimModels.value = responseRows(response);
  } finally {
    loadingModels.value = false;
  }
}

async function handleEntityChange(val, item) {
  // 保存选中实体的完整信息，包括 hasCreatedModel、entityType 等
  state.selectedEntityInfo = item ? { ...item } : null;
  form.entityName = item?.name || '';
  form.dimensionRole = form.entityName;
  form.dimModelId = null;
  form.dimensionName = '';
  if (val) {
    await loadModels(val);
  } else {
    dimModels.value = [];
  }
}

function handleModelChange(val) {
  const model = dimModels.value.find(m => m.id === val);
  form.dimensionName = model?.modelName || '';
}

/**
 * 打开弹窗
 * @param {Object} config 打开配置
 * @param {Object} config.row 字段行数据
 * @param {Number|String} [config.id] 当前模型 id
 * @param {Number} [config.index] 编辑模式下关联维度序号
 * @param {Object} [config.relation] 编辑模式下待回填的关联维度数据
 */
const open = async (config) => {
  let row;
  let relation = null;
  
  // 每次打开弹窗时重置下拉数据列表，避免串数据
  businessObjects.value = [];
  dimModels.value = [];
  
  if (config && config.row) {
    row = config.row;
    state.currentModelId = config.id || null;
    relation = config.relation || null;
    state.currentIndex = config.index ?? null;
    state.allFields = config.allFields || [];
  } else {
    row = config;
    state.currentModelId = null;
    state.currentIndex = null;
    state.allFields = [];
  }
  state.currentRow = row;
  state.restrictToCurrent = state.currentIndex == null;
  state.title = state.currentIndex == null ? '关联维度' : '编辑关联维度';
  state.sourceDataTimeliness = config?.dataTimeliness ?? null;
  form.currentField = row.fieldName || row.fieldComment || row.engName || '';
  form.dimEntityId = relation?.dimEntityId || null;
  form.dimModelId = relation?.dimModelId || null;
  form.dimensionName = relation?.dimensionName || '';
  form.entityName = relation?.entityName || '';
  form.dimensionRole = relation?.dimensionRole || '';
  
  state.visible = true;
  
  await loadEntities();
  // 根据已选实体 id 回填 selectedEntityInfo，用于显示"创建逻辑表"按钮
  if (form.dimEntityId) {
    const matched = businessObjects.value.find(
      (b) => String(b.value) === String(form.dimEntityId)
    );
    state.selectedEntityInfo = matched || null;
  } else {
    state.selectedEntityInfo = null;
  }
  await loadModels(form.dimEntityId);
};

const closeDialog = () => {
  state.visible = false;
  formRef.value?.resetFields();
};

const submit = async () => {
  await formRef.value.validate();
  emit('success', {
    rowId: state.currentRow.id,
    // 编辑模式回传序号，父组件据此覆盖原有关联维度
    index: state.currentIndex,
    newRelation: {
      dimEntityId: form.dimEntityId,
      dimModelId: form.dimModelId,
      dimensionName: form.dimensionName,
      entityName: form.entityName,
      dimensionRole: form.dimensionRole,
    }
  });
  closeDialog();
};

/**
 * 新开 tab 跳转到创建逻辑表页面
 * 根据所选业务实体的 entityType 判断跳转维度还是事实新增页
 */
function openCreateModelTab() {
  if (!state.selectedEntityInfo) return;
  const entityId = state.selectedEntityInfo.value;
  const entityType = String(state.selectedEntityInfo.entityType);
  // entityType="1" 业务对象 → 维度表；"2" 业务活动 → 事实表
  // 使用 addFromRelation 专用路由，避免目标路径与当前新增页相同导致复用原页签、不重新挂载
  const targetPath =
    entityType === '2'
      ? '/dm/model/fact/addFromRelation'
      : '/dm/model/dimensionModel/addFromRelation';
  const query = {
    entityId: String(entityId),
    from: 'dimensionRelation',
  };
  if (state.sourceDataTimeliness != null && state.sourceDataTimeliness !== '') {
    query.dataTimeliness = String(state.sourceDataTimeliness);
  }
  
  // 关闭弹窗
  closeDialog();
  // 在当前菜单新开一个tab页，进入前清除旧缓存避免复用上一次的表单数据
  proxy.$tab.clearRouteCache(targetPath);
  router.push({
    path: targetPath,
    query,
  });
}

/**
 * 刷新下拉数据
 */
async function refreshData() {
  await loadEntities();
  if (form.dimEntityId) {
    const matched = businessObjects.value.find(
      (b) => String(b.value) === String(form.dimEntityId)
    );
    state.selectedEntityInfo = matched || null;
    await loadModels(form.dimEntityId);
  }
}

/** 页面从后台切回前台时，尝试刷新下拉列表数据 */
function handleVisibilityChange() {
  if (document.visibilityState === 'visible' && state.visible) {
    refreshData();
  }
}

onMounted(() => {
  document.addEventListener('visibilitychange', handleVisibilityChange);
});

onActivated(() => {
  if (state.visible) {
    refreshData();
  }
});

onBeforeUnmount(() => {
  document.removeEventListener('visibilitychange', handleVisibilityChange);
});

defineExpose({ open });
</script>

<style scoped>
.model-select-with-btn {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  width: 100%;

  :deep(.el-select) {
    flex: 1 1 auto;
    min-width: 0;
  }
}

.create-model-btn {
  flex: 0 0 auto;
  white-space: nowrap;
}
</style>
