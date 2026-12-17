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
  <div class="app-container">
    <!-- 1. 整体结构与导航 -->
    <div class="custom-card mb15">
      <qt-steps :steps="stepsList" :active-step="activeResult" />
    </div>

    <!-- 2. 内容区域 -->
    <div class="pagecont-top">
      <div class="main">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="140px"
          class="column-form"
        >
          <!-- 第一步：基础信息 -->
          <template v-if="activeResult === 0">
            <div class="h2-titles row-full">基础信息</div>

            <el-form-item label="业务限定中文名" prop="name" class="row-full">
              <el-input
                v-model="form.name"
                placeholder="请输入业务限定中文名"
                maxlength="50个字符"
              />
            </el-form-item>

            <el-form-item
              label="业务限定英文名"
              prop="engName"
              class="row-full"
            >
              <el-input
                v-model="form.engName"
                placeholder="请输入业务限定英文名"
                maxlength="50个字符"
              />
            </el-form-item>

            <el-form-item
              label="数据板块"
              prop="dataSectionId"
              class="row-full"
            >
              <data-section-select
                v-model="form.dataSectionId"
                :options="businessCategoryList"
                :loading="businessLoading"
                :disabled="!!form.id"
                @change="handleDataSectionChange"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="主题域" prop="themeDomainId" class="row-full">
              <el-tree-select
                v-model="form.themeDomainId"
                :data="dataDomainList"
                :loading="domainLoading"
                :props="{
                  value: 'id',
                  label: 'displayName',
                  children: 'children',
                }"
                :disabled="!!form.id || !form.dataSectionId"
                node-key="id"
                value-key="id"
                placeholder="请先选择数据板块"
                check-strictly
                filterable
                clearable
                @change="handleThemeDomainChange"
              />
            </el-form-item>

            <qt-form-item
              label="业务实体"
              prop="entityId"
              tip="先确定目前已经描述的业务对象或业务行为，再筛选可用来源。

"
              class="row-full"
            >
              <business-entity-selector
                v-model="form.entityId"
                mode="mixed"
                type="condition"
                :data="granularityOptions"
                :disabled="!!form.id || !form.themeDomainId"
                placeholder="请先选择主题域"
                @change="handleEntityChange"
              />
            </qt-form-item>

            <el-form-item label="负责人" prop="ownerUserId" class="row-full">
              <el-tree-select
                v-model="form.ownerUserId"
                :data="userList"
                :props="{
                  value: 'userId',
                  label: 'nickName',
                  children: 'children',
                }"
                value-key="ID"
                placeholder="请选择负责人"
                check-strictly
                filterable
                @change="handleContactChange"
              />
            </el-form-item>

            <el-form-item
              label="联系方式"
              prop="ownerUserContactNumber"
              class="row-full"
            >
              <el-input
                v-model="form.ownerUserContactNumber"
                placeholder="请输入联系方式"
                disabled
              />
            </el-form-item>

            <el-form-item label="状态" prop="validFlag" class="row-full">
              <el-radio-group v-model="form.validFlag">
                <el-radio :value="false">禁用</el-radio>
                <el-radio :value="true">启用</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="描述" prop="description" class="row-full">
              <el-input
                v-model="form.description"
                type="textarea"
                maxlength="256个字符"
                show-word-limit
                placeholder="请输入描述"
                :rows="4"
              />
            </el-form-item>
          </template>

          <!-- 第二步：限定定义 -->
          <template v-if="activeResult === 1">
            <div class="h2-titles row-full">限定定义</div>

            <el-form-item label="数据时效" prop="dataTimeliness">
              <el-select
                v-model="form.dataTimeliness"
                placeholder="请选择数据时效"
                clearable
                @change="handleTimelinessChange"
              >
                <el-option
                  v-for="dict in dm_model_data_timeliness"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>

            <qt-form-item
              label="来源逻辑表"
              prop="modelId"
              tip="请先在基本信息中选择业务对象/活动。"
            >
              <el-select
                v-model="form.modelId"
                placeholder="请选择来源逻辑表"
                clearable
                style="width: 100%"
                :clearable="!isModelLocked"
                :disabled="isModelLocked"
                @change="handleTableChange"
              >
                <el-option
                  v-for="item in modelOptions"
                  :key="item.id"
                  :label="`${item.tableNameNotation || '-'} / ${
                    item.modelComment || '-'
                  }`"
                  :value="item.id"
                />
              </el-select>
            </qt-form-item>
            <el-form-item label="配置方式" prop="configurationType">
              <el-radio-group v-model="form.configurationType">
                <el-radio
                  v-for="dict in sortedConfigurationType"
                  :key="dict.value"
                  :value="dict.value"
                  :disabled="dict.value === '2'"
                >
                  {{ dict.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="计算逻辑方式" prop="computationalLogicWay">
              <el-radio-group v-model="form.computationalLogicWay">
                <el-radio
                  v-for="dict in sortedComputationalLogicWay"
                  :key="dict.value"
                  :value="dict.value"
                  :disabled="dict.value === '2'"
                >
                  {{ dict.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item
              v-if="
                form.configurationType === '1' &&
                form.computationalLogicWay === '1'
              "
              label="计算逻辑"
              prop="computationalLogic"
              class="logic-editor-item row-full m0"
            >
              <div class="editor-section">
                <div class="editor-left">
                  <div class="editor-toolbar">
                    <el-button type="primary" link @click="handleFormatSql">
                      <img
                        src="@/assets/common/icons/sql/format.svg"
                        alt=""
                        class="btn-icon"
                      />
                      格式化
                    </el-button>
                    <el-button
                      type="primary"
                      link
                      :loading="logicValidating"
                      @click="handleValidateLogic"
                    >
                      <img
                        src="@/assets/common/icons/sql/validation.svg"
                        alt=""
                        class="btn-icon"
                      />
                      规范性校验
                    </el-button>
                  </div>
                  <div class="editor-content">
                    <qt-sql-editor
                      ref="sqlEditorRef"
                      :value="form.computationalLogic"
                      placeholder="仅可基于来源逻辑表模型中字段，设定所需指标的范围限定条件，如：is_wireless='Y' — is_wireless 为来源逻辑表模型中的字段"
                      class="sql-editor-container"
                      @changeTextarea="(val) => (form.computationalLogic = val)"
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

                <div class="editor-right">
                  <div class="field-search">
                    <el-input
                      v-model="fieldSearchKey"
                      placeholder="请输入字段中文/英文名称"
                      :prefix-icon="Search"
                    />
                  </div>
                  <div class="field-table">
                    <el-table
                      v-loading="fieldLoading"
                      :data="filteredFieldList"
                      height="100%"
                    >
                      <el-table-column
                        prop="fieldName"
                        label="字段名称"
                        show-overflow-tooltip
                      />
                      <el-table-column
                        prop="cnName"
                        label="中文名称"
                        show-overflow-tooltip
                      />
                      <el-table-column prop="type" label="类型" />
                      <el-table-column label="操作" width="80" fixed="right">
                        <template #default="scope">
                          <el-button
                            type="primary"
                            link
                            @click="insertField(scope.row)"
                          >
                            <img
                              src="@/assets/common/icons/sql/insert.svg"
                              alt=""
                              class="btn-icon"
                            />
                            插入
                          </el-button>
                        </template>
                      </el-table-column>
                      <template #empty>
                        <div class="emptyBg">
                          <img
                            src="@/assets/common/images/empty-state/empty-nodata.png"
                            alt=""
                          />
                          <p>暂无数据</p>
                        </div>
                      </template>
                    </el-table>
                  </div>
                </div>
              </div>
            </el-form-item>
            <el-form-item
              v-if="form.id"
              label="变更说明"
              prop="updateMsg"
              class="row-full"
            >
              <el-input
                v-model="form.updateMsg"
                type="textarea"
                maxlength="512个字符"
                show-word-limit
                placeholder="请输入本次变更说明（选填）"
              />
            </el-form-item>
          </template>
        </el-form>
      </div>

      <!-- 底部操作栏 -->
      <div class="button-style">
        <el-button @click="handleCancel">返回列表</el-button>
        <el-button v-if="activeResult === 1" @click="handlePrev"
          >上一步</el-button
        >
        <el-button v-if="activeResult === 0" type="primary" @click="handleNext">
          下一步
        </el-button>
        <el-button
          v-if="activeResult === 1"
          type="primary"
          @click="handleSubmit"
          :loading="saving"
          :disabled="saving"
        >
          保存并退出
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { writeClipboardText } from "@/directive/common/copyText.js";
import { ref, reactive, computed, onMounted, getCurrentInstance } from "vue";
import { useRouter, useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import { Search } from "@element-plus/icons-vue";

import QtSqlEditor from "@/components/QtSqlEditor/index.vue";
import BusinessEntitySelector from "@/views/dm/model/components/businessEntitySelector.vue";
import DataSectionSelect from "@/views/dm/model/components/dataSectionSelect.vue";

import { deptUserTree } from "@/api/system/system/user";
import {
  addBizCondition,
  updateBizCondition,
  getBizCondition,
  validateBizConditionLogic,
} from "@/api/dm/metric/bizCondition";
import { listDataSection } from "@/api/dm/dataSection/dataSection";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import { listDmEntityWithModelStatus } from "@/api/dm/entity/entity";
import { getDmModel, listDmModel } from "@/api/dm/model/model";
import { listDmModelColumn } from "@/api/dm/modelColumn/modelColumn";

const router = useRouter();
const route = useRoute();
const { proxy } = getCurrentInstance();
const isModelLocked = computed(
  () =>
    !route.query.id && route.query.lockModel === "1" && !!route.query.modelId
);

const {
  dm_metric_configuration_type,
  dm_metric_computational_logic_way,
  dm_entity_type,
  dm_entity_obj_type,
  dm_entity_business_type,
  dm_model_data_timeliness,
} = proxy.useDict(
  "dm_metric_configuration_type",
  "dm_metric_computational_logic_way",
  "dm_entity_type",
  "dm_entity_obj_type",
  "dm_entity_business_type",
  "dm_model_data_timeliness"
);

const sortedConfigurationType = computed(() => {
  const list = dm_metric_configuration_type.value || [];
  return [...list].sort((a, b) => {
    if (a.value === "2" && b.value !== "2") return 1;
    if (b.value === "2" && a.value !== "2") return -1;
    return 0;
  });
});

const sortedComputationalLogicWay = computed(() => {
  const list = dm_metric_computational_logic_way.value || [];
  return [...list].sort((a, b) => {
    if (a.value === "2" && b.value !== "2") return 1;
    if (b.value === "2" && a.value !== "2") return -1;
    return 0;
  });
});

const businessLoading = ref(false);
const domainLoading = ref(false);
const businessCategoryList = ref([]);
const dataDomainList = ref([]);
const granularityOptions = ref([]);

const formatTreeData = (list) => {
  return list.map((item) => {
    const newItem = { ...item, id: Number(item.id) };
    const abbreviation = item.engName || item.shortName;
    newItem.displayName = abbreviation
      ? `${item.name} / ${abbreviation}`
      : item.name;
    if (item.children?.length) {
      newItem.children = formatTreeData(item.children);
    }
    return newItem;
  });
};

const fetchAllOptions = async () => {
  businessLoading.value = true;
  try {
    const res = await listDataSection({
      pageNum: 1,
      pageSize: 1000,
      orderByColumn: "create_time",
      isAsc: "descending",
      validFlag: true,
    });
    const rows = res.data?.rows || res.data || res.rows || [];
    businessCategoryList.value = formatTreeData(rows);
  } finally {
    businessLoading.value = false;
  }
};

const fetchDataDomain = async (dataSectionId) => {
  if (!dataSectionId) {
    dataDomainList.value = [];
    return;
  }
  domainLoading.value = true;
  try {
    const res = await listThemeDomain({
      pageNum: 1,
      pageSize: 1000,
      orderByColumn: "create_time",
      isAsc: "descending",
      dataSectionId: dataSectionId,
      validFlag: true,
    });
    const tree = proxy.handleTree(
      res.data?.rows || res.data || res.rows || [],
      "id",
      "parentId"
    );
    dataDomainList.value = formatTreeData(tree);
  } finally {
    domainLoading.value = false;
  }
};

const fetchGranularityOptions = async (themeDomainId) => {
  if (!themeDomainId) {
    granularityOptions.value = [];
    return;
  }
  try {
    const entityRes = await listDmEntityWithModelStatus({
      pageNum: 1,
      pageSize: 1000,
      themeDomainId: themeDomainId,
      validFlag: true,
    });

    const entities =
      entityRes.data?.rows || entityRes.data || entityRes.rows || [];

    granularityOptions.value = entities.map((item) => ({
      ...item,
      label: item.engName ? `${item.name}（${item.engName}）` : item.name,
      value: item.id,
      created: !!item.hasCreatedModel,
      isCreated: !!item.hasCreatedModel,
      factCreated: !!item.hasCreatedModel,
      dimensionCreated: !!item.hasCreatedModel,
    }));
  } catch (error) {
    console.error("获取业务实体失败:", error);
    granularityOptions.value = [];
  }
};

const modelOptions = ref([]);

const fetchModelOptions = async () => {
  try {
    if (isModelLocked.value) {
      const res = await getDmModel(route.query.modelId);
      modelOptions.value = res.data ? [res.data] : [];
      return;
    }
    const params = {
      pageNum: 1,
      pageSize: 1000,
      tableType: "DIM,DWD,DWS",
      validFlag: true,
    };
    if (form.entityId) {
      params.entityId = form.entityId;
    }
    if (form.dataTimeliness) {
      params.dataTimeliness = form.dataTimeliness;
    }
    const res = await listDmModel(params);
    modelOptions.value = res.data?.rows || res.data || res.rows || [];
  } catch (error) {
    console.error("获取逻辑表失败", error);
  }
};

const handleTimelinessChange = () => {
  form.modelId = "";
  modelOptions.value = [];
  fetchModelOptions();
};

const handleDataSectionChange = (newVal) => {
  if (newVal) {
    fetchDataDomain(newVal);
  } else {
    dataDomainList.value = [];
  }
  form.themeDomainId = null;
  form.themeDomainCode = "";
  form.entityId = null;
  form.entityType = null;
  form.objType = null;
  form.businessType = null;
  form.modelId = "";
  granularityOptions.value = [];
  modelOptions.value = [];
};

const handleThemeDomainChange = (newVal) => {
  form.entityId = null;
  form.entityType = null;
  form.objType = null;
  form.businessType = null;
  form.modelId = "";
  const selectedDomain =
    dataDomainList.value.find((item) => item.id === newVal) ||
    flattenTree(dataDomainList.value).find((item) => item.id === newVal);
  if (selectedDomain) {
    form.themeDomainCode = selectedDomain.code || "";
  } else {
    form.themeDomainCode = "";
  }
  fetchGranularityOptions(newVal);
  modelOptions.value = [];
};

const handleEntityChange = (val) => {
  if (!val) {
    form.entityType = null;
    form.objType = null;
    form.businessType = null;
    form.modelId = "";
    modelOptions.value = [];
    return;
  }
  const selectedEntity = granularityOptions.value.find(
    (item) => item.value === val
  );
  if (selectedEntity) {
    form.entityType = selectedEntity.entityType;
    form.objType = selectedEntity.objType;
    form.businessType = selectedEntity.businessType;
  }
  fetchModelOptions();
};

const stepsList = ref([{ title: "基础信息" }, { title: "限定定义" }]);

const activeResult = ref(0);

const formRef = ref(null);
const saving = ref(false);
const sqlEditorRef = ref(null);

const form = reactive({
  id: undefined,
  version: null,
  updateMsg: "",
  name: "",
  engName: "",
  dataSectionId: null,
  themeDomainId: null,
  themeDomainCode: "",
  entityId: null,
  entityType: null,
  objType: null,
  businessType: null,
  ownerUserId: "",
  ownerUserContactNumber: "",
  validFlag: false, // 默认选中禁用
  description: "",
  // 第二步字段
  dataTimeliness: "",
  modelId: "",
  configurationType: "1",
  computationalLogicWay: "1",
  computationalLogic: "",
});

const rules = reactive({
  name: [{ required: true, message: "请输入业务限定中文名", trigger: "blur" }],
  engName: [
    { required: true, message: "请输入业务限定英文名", trigger: "blur" },
    {
      pattern: /^[a-zA-Z0-9_]+$/,
      message: "只能输入英文、数字和下划线",
      trigger: "blur",
    },
  ],
  dataSectionId: [
    { required: true, message: "请选择数据板块", trigger: "change" },
  ],
  themeDomainId: [
    { required: true, message: "请选择主题域", trigger: "change" },
  ],
  entityId: [{ required: true, message: "请选择业务实体", trigger: "change" }],
  ownerUserId: [{ required: true, message: "请选择负责人", trigger: "change" }],
  // 第二步校验
  dataTimeliness: [
    { required: true, message: "请选择数据时效", trigger: "change" },
  ],
  modelId: [{ required: true, message: "请选择来源逻辑表", trigger: "change" }],
  configurationType: [
    { required: true, message: "请选择配置方式", trigger: "change" },
  ],
  computationalLogicWay: [
    { required: true, message: "请选择计算逻辑方式", trigger: "change" },
  ],
  computationalLogic: [
    {
      required: true,
      validator: async (_rule, value) => {
        if (
          form.configurationType !== "1" ||
          form.computationalLogicWay !== "1"
        )
          return;
        if (!value?.trim()) throw new Error("请输入计算逻辑");
        if (!form.modelId) throw new Error("请先选择来源逻辑表");
        logicValidating.value = true;
        try {
          await validateBizConditionLogic({
            modelId: form.modelId,
            computationalLogic: value,
          });
        } catch (error) {
          throw new Error(
            error?.message ||
              error?.msg ||
              "计算逻辑校验未通过，请根据提示修改后重试"
          );
        } finally {
          logicValidating.value = false;
        }
      },
      trigger: "blur",
    },
  ],
});

const fieldSearchKey = ref("");
const fieldList = ref([]);
const fieldLoading = ref(false);
const logicValidating = ref(false);
let fieldRequestId = 0;

const handleValidateLogic = async () => {
  if (!formRef.value) return;
  try {
    await formRef.value.validateField("computationalLogic");
    ElMessage.success("计算逻辑规范性校验通过");
  } catch {
    // 校验错误由表单及请求拦截器展示。
    return;
  }
};

const filteredFieldList = computed(() => {
  if (!fieldSearchKey.value) return fieldList.value;
  const lowerKey = fieldSearchKey.value.toLowerCase();
  return fieldList.value.filter(
    (item) =>
      (item.fieldName && item.fieldName.toLowerCase().includes(lowerKey)) ||
      (item.cnName && item.cnName.includes(lowerKey))
  );
});

const userList = ref([]);
const flatUserList = ref([]);

const flattenTree = (tree, result = []) => {
  if (!tree) return result;
  for (const node of tree) {
    result.push(node);
    if (node.children && node.children.length > 0) {
      flattenTree(node.children, result);
    }
  }
  return result;
};

const flattenUserTree = (tree, result = []) => {
  for (const node of tree) {
    if (node.userId) {
      result.push(node);
    }
    if (node.children && node.children.length > 0) {
      flattenUserTree(node.children, result);
    }
  }
  return result;
};

const getUserList = async () => {
  try {
    const res = await deptUserTree();
    userList.value = res.data || [];
    flatUserList.value = flattenUserTree(userList.value);
  } catch (error) {
    console.error("获取用户列表失败", error);
  }
};

const getDetail = async (id) => {
  try {
    const res = await getBizCondition(id);
    if (res.data) {
      if (res.data.dataSectionId)
        res.data.dataSectionId = Number(res.data.dataSectionId);
      if (res.data.themeDomainId)
        res.data.themeDomainId = Number(res.data.themeDomainId);
      if (res.data.entityId) res.data.entityId = Number(res.data.entityId);

      Object.assign(form, res.data);
      if (form.dataSectionId) {
        await fetchDataDomain(form.dataSectionId);
      }
      if (form.themeDomainId) {
        await fetchGranularityOptions(form.themeDomainId);
      }
      if (form.entityId) {
        await fetchModelOptions();
      }
      if (form.modelId) {
        await handleTableChange(form.modelId);
      }
    }
  } catch (error) {
    console.error("获取详情失败", error);
  }
};

const handleContactChange = (selectedValue) => {
  const selectedUser = flatUserList.value.find(
    (user) => user.userId == selectedValue
  );
  form.ownerUserContactNumber = selectedUser?.phonenumber || "";
};

onMounted(async () => {
  // 修改复用新增路由进入时，同步页签标题为「修改业务限定」
  if (route.query.id) {
    proxy.$tab.updatePage({
      ...route,
      meta: { ...route.meta, title: "修改业务限定" },
    });
  }
  await fetchAllOptions();
  await getUserList();
  await fetchModelOptions();
  if (route.query.id) {
    getDetail(route.query.id);
  } else if (route.query.modelId) {
    form.modelId = Number(route.query.modelId);
    if (route.query.dataSectionId) {
      form.dataSectionId = Number(route.query.dataSectionId);
      await fetchDataDomain(form.dataSectionId);
    }
    if (route.query.themeDomainId) {
      form.themeDomainId = Number(route.query.themeDomainId);
      await fetchGranularityOptions(form.themeDomainId);
      const selectedDomain =
        dataDomainList.value.find((item) => item.id === form.themeDomainId) ||
        flattenTree(dataDomainList.value).find(
          (item) => item.id === form.themeDomainId
        );
      if (selectedDomain) form.themeDomainCode = selectedDomain.code || "";
    }
    if (route.query.entityId) {
      form.entityId = Number(route.query.entityId);
      const selectedEntity = granularityOptions.value.find(
        (item) => item.value === form.entityId
      );
      if (selectedEntity) {
        form.entityType = selectedEntity.entityType;
        form.objType = selectedEntity.objType;
        form.businessType = selectedEntity.businessType;
      }
      await fetchModelOptions();
    }
    if (route.query.dataTimeliness) {
      form.dataTimeliness = route.query.dataTimeliness;
    }
    await handleTableChange(form.modelId);
  }
});

const handleCancel = () => {
  if (route.query.fromModelId) {
    if (window.opener) {
      window.close();
    } else {
      proxy.$tab.closePage(route).then(() => {
        router.back();
      });
    }
  } else {
    router.back();
  }
};

const returnAfterSave = () => {
  if (route.query.fromModelId && route.query.fromModelKind) {
    if (window.opener) {
      window.close();
    } else {
      const detailPath =
        route.query.fromModelKind === "fact"
          ? "/dm/model/fact/detail"
          : "/dm/model/dimensionModel/detail";
      proxy.$tab.closePage(route).then(() => {
        router.push({
          path: detailPath,
          query: {
            id: route.query.fromModelId,
            tab: route.query.fromModelTab || "limits",
          },
        });
      });
    }
    return;
  }
  router.push("/dm/metric/bizCondition");
};

const handleNext = () => {
  if (!formRef.value) return;
  // 仅校验第一步的字段
  const step1Fields = [
    "name",
    "engName",
    "dataSectionId",
    "themeDomainId",
    "entityId",
    "ownerUserId",
  ];
  formRef.value.validateField(step1Fields, (valid) => {
    if (valid) {
      activeResult.value = 1;
    }
  });
};

const handlePrev = () => {
  activeResult.value = 0;
};

const handleTableChange = async (val) => {
  const requestId = ++fieldRequestId;
  fieldList.value = [];
  if (!val) {
    fieldLoading.value = false;
    return;
  }
  fieldLoading.value = true;
  try {
    const selectedModel = modelOptions.value.find((item) => item.id === val);
    const tableType = selectedModel ? selectedModel.tableType : undefined;

    const res = await listDmModelColumn({
      modelId: val,
      tableType: tableType,
      pageNum: 1,
      pageSize: 1000,
    });
    if (requestId !== fieldRequestId) return;
    const rows = res.data?.rows || res.data || res.rows || [];
    fieldList.value = rows.map((item) => ({
      ...item,
      fieldName: item.engName || item.fieldName,
      cnName: item.cnName,
      type: item.columnType || item.type,
    }));
  } catch (error) {
    if (requestId !== fieldRequestId) return;
    console.error("获取字段列表失败", error);
    fieldList.value = [];
  } finally {
    if (requestId === fieldRequestId) fieldLoading.value = false;
  }
};

const handleSubmit = () => {
  if (!formRef.value || saving.value) return;
  formRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true;
      try {
        const submitData = { ...form };
        if (form.id) {
          await updateBizCondition(submitData);
          ElMessage.success("修改成功");
        } else {
          await addBizCondition(submitData);
          ElMessage.success("保存成功");
        }
        returnAfterSave();
      } catch (error) {
        console.error("保存失败", error);
      } finally {
        saving.value = false;
      }
    }
  });
};

const insertField = (row) => {
  const insertText = row.fieldName;
  if (sqlEditorRef.value && sqlEditorRef.value.editor) {
    const editor = sqlEditorRef.value.editor;
    const doc = editor.getDoc();
    const cursor = doc.getCursor();
    doc.replaceRange(insertText, cursor);
    // 插入后保持焦点并同步值
    editor.focus();
    form.computationalLogic = editor.getValue();
  } else {
    form.computationalLogic = form.computationalLogic
      ? form.computationalLogic + " " + insertText
      : insertText;
  }
};

const handleFormatSql = () => {
  if (sqlEditorRef.value) {
    sqlEditorRef.value.format();
  }
};

const handleCopyLogic = async (event) => {
  if (!form.computationalLogic) {
    ElMessage.warning("内容为空");
    return;
  }
  try {
    await writeClipboardText(form.computationalLogic, event.currentTarget.parentElement);
    ElMessage.success("复制成功");
  } catch (err) {
    ElMessage.error("复制失败");
  }
};
</script>

<style scoped lang="scss">
.app-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 84px);
  overflow: hidden;
}

.custom-card {
  width: 100%;
  height: 100px;
  padding: 34px 177px 26px 189px;
  background-color: var(--el-bg-color);
  box-sizing: border-box;
}

.pagecont-top {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: var(--el-bg-color);
  border-radius: var(--qt-radius-small);
  overflow: hidden;
}

.main {
  flex: 1;
  padding: 0 25px;
  overflow-y: auto;
}

.button-style {
  padding: 15px 35px 15px 0;
  background-color: var(--el-bg-color);
  border-top: 1px solid var(--el-border-color-lighter);
  text-align: right;
}

.column-form {
  :deep(.el-input),
  :deep(.el-select),
  :deep(.el-tree-select) {
    width: 100%;
  }
}

.logic-editor-item {
  display: flex;
  margin-bottom: 0 !important;

  :deep(.el-form-item__label) {
    width: 140px !important;
  }

  :deep(.el-form-item__content) {
    flex: 1;
    height: 100%;
  }

  // 左侧编辑器和右侧表格区域不受表单校验错误状态的红色边框影响
  :deep(.el-form-item__content) {
    .editor-section,
    .editor-left,
    .editor-right,
    .sql-editor-wrapper,
    .CodeMirror {
      border-color: var(--el-border-color) !important;
      box-shadow: none !important;
    }

    // editor-right 内的 el-input 搜索框
    .editor-right {
      .el-input__wrapper {
        box-shadow: 0 0 0 1px var(--el-border-color) inset !important;
      }
    }
  }
}

// 本页为「左编辑器 + 右字段表」双栏布局, 需覆盖全局 .editor-section 的单栏纵向布局
.editor-section {
  flex-direction: row;
  height: 400px;
  gap: 10px;
  background: transparent;
  border: none;
}

.editor-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background-color: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: var(--qt-radius-small);
  overflow: hidden;
}

// 其余样式走全局 qdata.scss 的 .editor-toolbar, 这里只保留本页特有的按钮间距
.editor-toolbar {
  gap: var(--qt-space-4);
}

.editor-right {
  display: flex;
  flex-direction: column;
  width: 550px;
  background-color: var(--el-bg-color);
  overflow: hidden;
}

.field-search {
  padding: 0 0 var(--qt-space-3) 0;
}

.field-table {
  flex: 1;
  overflow: hidden;

  .btn-icon {
    width: 14px;
    height: 14px;
    margin-right: var(--qt-space-1);
  }
}
</style>
