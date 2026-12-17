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
  <div class="app-container" ref="appContainer">
    <qt-detail-header
      :show="showSearch"
      :data="detailData"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'validFlag',
        statusOptions,
      }"
      :items="detailItems"
      mode="free"
    >
      <template #icon>
        <img
          v-if="isDefaultIcon(detailData.icon)"
          :src="dataSectionDefaultIcon"
          alt=""
          width="28"
          height="28"
        />
        <qt-image-preview
          v-else
          :src="normalizeIconSrc(detailData.icon)"
          :width="28"
          :height="28"
        />
      </template>
    </qt-detail-header>

    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs">
        <el-tab-pane label="主题域" name="themeDomain" lazy>
          <data-section-theme-domain-tab
            v-if="detailData.id"
            :data-section-id="detailData.id"
            :data-section-name="detailData.name || ''"
            @detail="handleThemeDomainDetail"
          />
        </el-tab-pane>
        <el-tab-pane label="业务实体" name="entity" lazy>
          <business-entity-tab
            v-if="detailData.id"
            :data-section-id="detailData.id"
            :data-section-name="detailData.name || ''"
            :default-entity-subtypes="defaultEntitySubtypes"
          />
        </el-tab-pane>
        <el-tab-pane label="命名规则" name="namingRule" lazy>
          <naming-rule-table
            ref="namingRuleTableRef"
            :model-value="detailData.namingRules || []"
            :eng-name="detailData.engName || ''"
            :theme-domain-code="previewThemeDomainCode"
            readonly
            wrap
            @refresh="handleRefresh"
          >
            <template #actions-data>
              <el-button
                type="primary"
                plain
                icon="Edit"
                v-hasPermi="['dm:dataSection:edit']"
                @click="openRuleEditor"
              >
                修改
              </el-button>
            </template>
          </naming-rule-table>
          <div class="rule-tip">
            用于生成逻辑表的推荐名称。系统将根据表类型、时间粒度及主题域缩写等规则自动拼接表名，生成后可修改；开启主题域缩写后，事实类逻辑表将在表前缀后增加所属主题域缩写。
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <naming-rule-form-dialog
      v-model="namingRuleDialogVisible"
      :initial-data="detailData"
      :eng-name="detailData.engName || ''"
      :theme-domain-code="previewThemeDomainCode"
      :submitting="submitting"
      @submit="handleNamingRuleSubmit"
    />
  </div>
</template>

<script setup name="DataSectionDetail">
import { computed, getCurrentInstance, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { deptUserTree } from "@/api/system/system/user.js";
import {
  getDataSection,
  getLayerNamingRules,
  updateDataSection,
} from "@/api/dm/dataSection/dataSection.js";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain.js";
import QtDetailHeader from "@/components/QtDetailHeader/index.vue";
import DataSectionThemeDomainTab from "../components/dataSectionThemeDomainTab.vue";
import BusinessEntityTab from "@/views/dm/themeDomain/components/businessEntityTab.vue";
import NamingRuleFormDialog from "../components/namingRuleFormDialog.vue";
import NamingRuleTable from "../components/namingRuleTable.vue";
import dataSectionDefaultIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";

const route = useRoute();
const router = useRouter();
const { proxy } = getCurrentInstance();
const appContainer = ref(null);
const showSearch = ref(true);
const activeName = ref(route.query.tab || "themeDomain");
// 列表页"板块规划"跳转携带 entityType：1=业务对象 → 普通对象/层级对象；2=业务活动 → 业务事件/业务流程
const defaultEntitySubtypes = computed(() => {
  if (route.query.entityType === "1") return ["object:1", "object:2"];
  if (route.query.entityType === "2") return ["activity:1", "activity:2"];
  return [];
});
const detailData = ref({});
const userNameMap = ref({});
const previewThemeDomainCode = ref("");
const namingRuleTableRef = ref(null);
const namingRuleDialogVisible = ref(false);
const submitting = ref(false);
const namingRuleTypeOrder = [5, 1, 2, 3, 4, 6];

const statusOptions = ref([
  { value: true, label: "启用", elTagType: "success" },
  { value: false, label: "禁用", elTagType: "danger" },
]);

const detailItems = computed(() => [
  { label: "板块英文名称", key: "engName" },
  { label: "板块图标", slot: "icon" },
  {
    label: "板块架构师",
    formatter: (_, data) =>
      proxy.formatPersonContact(
        getUserName(data.architectUserId),
        data.architectUserContactNumber
      ),
  },
  {
    label: "描述",
    key: "description",
    span: 24,
    ellipsisClass: "ellipsis-2",
    className: "mt2 mb2",
  },
  {
    label: "创建人",
    formatter: (_, data) =>
      proxy.formatPersonContact(data.createBy, getUserPhone(data.creatorId)),
  },
  { label: "创建时间", key: "createTime", type: "date" },
  { label: "更新时间", key: "updateTime", type: "date" },
]);

watch(
  () => route.query.id,
  async (id) => {
    if (!id) return;
    await Promise.all([
      loadUsers(),
      getDetailById(id),
      loadPreviewThemeDomainCode(id),
    ]);
  },
  { immediate: true }
);

watch(
  () => route.query.tab,
  (tab) => {
    if (tab) {
      activeName.value = tab;
    }
  }
);

async function getDetailById(id) {
  const response = await getDataSection(id);
  const namingRules = await completeNamingRules(response.data?.namingRules);
  detailData.value = {
    ...(response.data || {}),
    namingRules,
    validFlag: isEnabled(response.data?.validFlag),
  };
}

async function completeNamingRules(value) {
  const savedRules = Array.isArray(value) ? value : [];
  const savedTypes = new Set(savedRules.map((rule) => Number(rule.type)));
  let rules = savedRules;
  if (namingRuleTypeOrder.some((type) => !savedTypes.has(type))) {
    const response = await getLayerNamingRules();
    rules = [
      ...savedRules,
      ...(response.data || []).filter((rule) => !savedTypes.has(Number(rule.type))),
    ];
  }
  return [...rules].sort(
    (left, right) =>
      namingRuleTypeOrder.indexOf(Number(left.type)) -
      namingRuleTypeOrder.indexOf(Number(right.type))
  );
}

async function loadUsers() {
  if (Object.keys(userNameMap.value).length) return;
  const response = await deptUserTree();
  userNameMap.value = buildUserNameMap(response.data || []);
}

async function loadPreviewThemeDomainCode(dataSectionId) {
  previewThemeDomainCode.value = "";
  try {
    const response = await listThemeDomain({
      dataSectionId,
      parentId: "0",
    });
    const firstDomain = response?.data?.[0];
    // 推荐表名只做板块级预览，默认取当前板块下第一条主题域缩写。
    previewThemeDomainCode.value = String(
      firstDomain?.engName || firstDomain?.code || ""
    ).trim();
  } catch {
    previewThemeDomainCode.value = "";
  }
}

function buildUserNameMap(nodes, result = {}) {
  nodes.forEach((node) => {
    if (node.userId !== null && node.userId !== undefined) {
      result[String(node.userId)] = node;
    }
    if (Array.isArray(node.children)) {
      buildUserNameMap(node.children, result);
    }
  });
  return result;
}

function getUserName(id) {
  if (id === null || id === undefined || id === "") return "-";
  const user = userNameMap.value[String(id)];
  return user?.nickName || String(id);
}

function getUserPhone(id) {
  const user = userNameMap.value[String(id)];
  return user?.phonenumber || user?.phoneNumber || "";
}

function isEnabled(value) {
  return value === true || value === 1 || value === "1";
}

function openRuleEditor() {
  namingRuleDialogVisible.value = true;
}

async function handleRefresh() {
  const id = route.query.id;
  if (!id) return;
  await Promise.all([
    getDetailById(id),
    loadPreviewThemeDomainCode(id),
  ]);
}

async function handleNamingRuleSubmit(payload) {
  if (submitting.value) return;
  submitting.value = true;
  try {
    await updateDataSection({
      ...detailData.value,
      namingRules: payload.namingRules,
    });
    proxy.$modal.msgSuccess("修改成功");
    namingRuleDialogVisible.value = false;
    await getDetailById(detailData.value.id);
  } finally {
    submitting.value = false;
  }
}

function handleThemeDomainDetail(row) {
  if (!row?.id) return;
  router.push({
    path: "/dm/themeDomain/detail",
    query: { id: row.id },
  });
}

// 后端未上传图标时会返回 "default"，按无图标处理
function isDefaultIcon(icon) {
  return !icon || icon === "default";
}

// QtImagePreview 内部会拼接 VITE_APP_BASE_API，这里只保证相对路径以 "/" 开头
function normalizeIconSrc(icon) {
  if (/^(https?:)?\/\//.test(icon)) return icon;
  return icon.startsWith("/") ? icon : `/${icon}`;
}
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0px 15px;

  .pagecont-bottom {
    min-height: calc(100vh - 345px) !important;
  }
}

.rule-tip {
  margin-top: 10px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

</style>
