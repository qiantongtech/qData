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
  <div class="app-container" ref="app-container">
    <div v-loading="loading" class="page-body">
      <div class="main-white-card architecture-card">
        <div class="page-header">
          <div class="h2-titles">数据架构总览</div>
          <div
            class="header-desc hidden-sm-and-down"
            title="展示数据从业务系统接入 → 数仓加工 → 汇总应用 → 数据服务的整体流转过程，帮助你快速理解三个分层在数据建设中的位置和关系。"
          >
            展示数据从业务系统接入 &rarr; 数仓加工 &rarr; 汇总应用 &rarr;
            数据服务的整体流转过程，帮助你快速理解三个分层在数据建设中的位置和关系。
          </div>
          <el-button
            type="primary"
            plain
            size="small"
            class="collapse-btn"
            @click="toggleCollapse"
          >
            <el-icon
              class="collapse-icon"
              :class="{ 'is-collapsed': isCollapsed }"
            >
              <img :src="collapseIcon" alt="" />
            </el-icon>
            {{ isCollapsed ? "展开" : "收起" }}
          </el-button>
        </div>

        <div v-show="!isCollapsed" class="architecture-divider"></div>
        <div v-show="!isCollapsed" class="architecture-body">
          <img
            :src="architectureIcon"
            alt="数据架构总览"
            class="architecture-img"
          />
        </div>
      </div>

      <div class="page-header config-header">
        <div class="h2-titles">分层配置</div>
        <div
          class="header-desc"
          title="开源版预置公共层，不支持新增或删除。可维护分层名称、说明、负责人等信息。模型数量统计当前分区中已启用的逻辑模型。"
        >
          开源版预置公共层，不支持新增或删除。可维护分层名称、说明、负责人等信息。模型数量统计当前分区中已启用的逻辑模型。
        </div>
      </div>

      <div class="layer-grid-container">
        <div v-if="list.length > 0" class="levels-container">
          <div class="layer-grid">
            <div v-for="item in list" :key="item.id" class="layer-card">
              <div class="layer-card__content">
                <div class="layer-card__header">
                  <span v-if="item.engName" class="layer-card__eng-name">{{
                    item.engName
                  }}</span>
                  <span
                    v-if="item.engName && item.name"
                    class="layer-card__separator"
                    >|</span
                  >
                  <span class="layer-card__name">{{ item.name || "-" }}</span>
                </div>
                <div
                  class="layer-card__desc"
                  :title="item.description || item.remark"
                >
                  {{
                    item.description ||
                    item.remark ||
                    "接收并保存来自业务系统的原始数据，尽量保持源数据结构及内容，为后续数据加工提供基础数据。"
                  }}
                </div>
                <div class="layer-card__body">
                  <div class="layer-card__info-item">
                    <div
                      class="layer-card__info-icon layer-card__info-icon--blue"
                    >
                      <img :src="logicalModelCountIcon" alt="" />
                    </div>
                    <div class="layer-card__info-text">
                      <div class="layer-card__info-value">
                        {{ item.modelCount ?? 0 }}个
                      </div>
                      <div class="layer-card__info-label">逻辑模型数</div>
                    </div>
                  </div>
                  <div class="layer-card__info-item">
                    <div
                      class="layer-card__info-icon layer-card__info-icon--cyan"
                    >
                      <img :src="todoFillIcon" alt="" />
                    </div>
                    <div class="layer-card__info-text">
                      <div
                        class="layer-card__info-value is-ellipsis"
                        :title="item.prefixName ?? 'ods_'"
                      >
                        {{ item.prefixName ?? "ods_" }}
                      </div>
                      <div class="layer-card__info-label">表前缀</div>
                    </div>
                  </div>
                  <div class="layer-card__info-item">
                    <div
                      class="layer-card__info-icon layer-card__info-icon--purple"
                    >
                      <img :src="ownerIcon" alt="" />
                    </div>
                    <div class="layer-card__info-text">
                      <div
                        class="layer-card__info-value is-ellipsis"
                        :title="item.ownerUserName ?? item.leader ?? '-'"
                      >
                        {{ item.ownerUserName ?? item.leader ?? "-" }}
                      </div>
                      <div class="layer-card__info-label">负责人</div>
                    </div>
                  </div>
                </div>
                <div class="layer-card__footer">
                  <el-button link type="primary" @click="handleViewModel(item)">
                    <el-icon class="mr5"><Document /></el-icon>查看模型
                  </el-button>
                  <el-button link type="primary" @click="handleDetail(item)">
                    <el-icon class="mr5"><View /></el-icon>详情
                  </el-button>
                  <el-button
                    link
                    type="primary"
                    @click="handleUpdate(item, item.categoryName)"
                  >
                    <el-icon class="mr5"><Edit /></el-icon>修改
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="empty">
          <img
            src="@/assets/common/images/empty-state/empty-nodata.png"
            alt=""
          />
          <span>暂无记录</span>
        </div>
      </div>
    </div>

    <!-- 修改对话框 -->
    <el-dialog
      v-model="open"
      :title="title"
      :append-to="$refs['app-container']"
      draggable
      width="900px"
    >
      <qt-guide-tip-panel
        title="固定分层。只能维护配置，不能修改编码、增加同类分层或删除当前分层；表前缀仅用于新建分层的模型命名建议。"
        type="hint"
        class="mb15"
      />
      <el-form
        ref="dataLayerRef"
        :model="form"
        :rules="rules"
        label-width="90px"
        class="column-form"
        @submit.prevent
      >
        <el-form-item label="分层分类" prop="categoryName" class="row-full">
          <el-input v-model="form.categoryName" disabled />
        </el-form-item>
        <el-form-item label="分层名称" prop="name" class="row-full">
          <el-input
            v-model="form.name"
            placeholder="请输入分层名称"
            maxlength="50个字符"
          />
        </el-form-item>
        <el-form-item label="分层编码" prop="engName" class="row-full">
          <el-input
            v-model="form.engName"
            placeholder="请输入分层编码"
            maxlength="50个字符"
            disabled
          />
        </el-form-item>
        <el-form-item label="表前缀" prop="prefixName" class="row-full">
          <el-input
            v-model="form.prefixName"
            placeholder="表前缀自动回显"
            maxlength="50个字符"
            disabled
          />
        </el-form-item>
        <el-form-item label="负责人" prop="ownerUserId" class="row-full">
          <el-select
            v-model="form.ownerUserId"
            filterable
            clearable
            placeholder="请选择负责人"
            class="owner-select"
            @change="handleOwnerChange"
          >
            <el-option
              v-for="user in managerOptions"
              :key="user.userId"
              :label="user.nickName"
              :value="user.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式" prop="ownerPhone" class="row-full">
          <el-input
            v-model="form.ownerPhone"
            placeholder="根据负责人自动回显"
            maxlength="20个字符"
            disabled
          />
        </el-form-item>
        <el-form-item label="描述" prop="description" class="row-full">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="承接来源系统数据的逻辑映射，保留源端业务语义，为后续规范建模提供统一入口"
            :rows="4"
            show-word-limit
            maxlength="256个字符"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm"
            >确 定</el-button
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DataLayer">
import { ref, reactive, toRefs, onMounted, getCurrentInstance } from "vue";
import { useRouter } from "vue-router";
import { Document, View, Edit } from "@element-plus/icons-vue";
import {
  treeDataLayer,
  getDataLayer,
  updateDataLayer,
} from "@/api/dm/dataLayer/dataLayer.js";
import { deptUserTree } from "@/api/system/system/user.js";
import collapseIcon from "@/assets/modules/dm/icons/dataLayer/collapse.svg";
import architectureIcon from "@/assets/modules/dm/images/dataLayer/architecture.png";
import logicalModelCountIcon from "@/assets/modules/dm/icons/dataLayer/logical-model-count.svg";
import todoFillIcon from "@/assets/modules/dm/icons/dataLayer/todo-fill.svg";
import ownerIcon from "@/assets/modules/dm/icons/dataLayer/owner.svg";

const { proxy } = getCurrentInstance();
const router = useRouter();

const isCollapsed = ref(false);
const loading = ref(false);
const submitLoading = ref(false);
const list = ref([]);
const managerOptions = ref([]);
const open = ref(false);
const title = ref("");

const data = reactive({
  form: {},
  rules: {
    categoryName: [
      { required: true, message: "分类不能为空", trigger: "blur" },
    ],
    name: [{ required: true, message: "分层名称不能为空", trigger: "blur" }],
    engName: [{ required: true, message: "分层编码不能为空", trigger: "blur" }],
    prefixName: [
      { required: true, message: "表前缀不能为空", trigger: "blur" },
    ],
  },
});

const { form, rules } = toRefs(data);

/**
 * 分层详情 Tab 名称映射
 */
const LAYER_TAB_MAP = {
  2: "维度逻辑表",
  3: "事实逻辑表",
  4: "汇总逻辑表",
};

/**
 * 切换架构图展开收起
 */
function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value;
}

/**
 * 获取负责人下拉选项
 */
function getManagerOptions() {
  deptUserTree().then((response) => {
    managerOptions.value = response.data || [];
  });
}

/**
 * 负责人变更回调
 * @param {string|number} val 用户ID
 */
function handleOwnerChange(val) {
  const selected = managerOptions.value.find((item) => item.userId === val);
  if (selected) {
    form.value.ownerUserName = selected.nickName;
    form.value.ownerPhone = selected.phonenumber || selected.phone || "";
  } else {
    form.value.ownerUserName = null;
    form.value.ownerPhone = null;
  }
}

/**
 * 查询分层列表
 */
function getList() {
  loading.value = true;
  treeDataLayer()
    .then((response) => {
      const data = response.data || [];
      list.value = data.flatMap((parent) =>
        (parent.children || []).map((child) => ({
          ...child,
          categoryName: parent.name,
        }))
      );
    })
    .finally(() => {
      loading.value = false;
    });
}

/**
 * 重置表单
 */
function reset() {
  form.value = {
    id: null,
    name: null,
    engName: null,
    prefixName: null,
    ownerUserId: null,
    ownerUserName: null,
    ownerPhone: null,
    description: null,
    categoryName: null,
  };
  proxy.resetForm("dataLayerRef");
}

/**
 * 取消表单提交
 */
function cancel() {
  open.value = false;
  reset();
}

/**
 * 跳转至模型列表
 * @param {Object} row 行数据
 */
function handleViewModel(row) {
  const routeMap = {
    2: "/dm/model/dimensionModel",
    3: "/dm/model/fact",
    4: "/dm/model/summaryLogicTable",
  };
  const path = routeMap[row.id] || "/dm/model";
  router.push({ path, query: { layerId: row.id } });
}

/**
 * 修改分层配置
 * @param {Object} row 行数据
 * @param {string} categoryName 分类名称
 */
function handleUpdate(row, categoryName) {
  reset();
  getDataLayer(row.id).then((response) => {
    form.value = response.data || {};
    form.value.categoryName = categoryName;
    open.value = true;
    title.value = "修改分层";
  });
}

/**
 * 跳转至分层详情
 * @param {Object} row 行数据
 */
function handleDetail(row) {
  const tabName = LAYER_TAB_MAP[row.id] || "模型列表";
  router.push({ path: "/dm/dataLayer/detail", query: { id: row.id, tabName } });
}

/**
 * 提交表单
 */
function submitForm() {
  proxy.$refs["dataLayerRef"].validate((valid) => {
    if (!valid) return;

    submitLoading.value = true;
    if (form.value.id != null) {
      updateDataLayer(form.value)
        .then(() => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        })
        .finally(() => {
          submitLoading.value = false;
        });
    }
  });
}

onMounted(() => {
  getList();
  getManagerOptions();
});
</script>

<style scoped lang="scss">
/* --- 变量定义 (对齐建模模块) --- */
$color-white: #ffffff;
$color-primary: var(--qt-primary);
$color-primary-light: var(--qt-primary-light);
$color-bg-base: #f0f2f5;
$color-border-base: #e9e9e9;
$border-color-divider: #e8e8e8;

$text-color-main: #333333;
$text-color-title: #000000;
$text-color-secondary: rgba(0, 0, 0, 0.65);
$text-color-muted: rgba(0, 0, 0, 0.45);

$font-family-base: PingFangSC, PingFang SC, sans-serif;
$font-family-medium: PingFangSC, PingFang SC sans-serif;
$font-family-special: PangMenZhengDao, sans-serif;

/* --- Mixins --- */
@mixin ds-text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@mixin ds-flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

@mixin ds-line-clamp($lines: 2) {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: $lines;
}

@mixin ds-font-style($size, $color, $weight: 400, $lh: normal) {
  font-family: if($weight == 500, $font-family-medium, $font-family-base);
  font-size: $size;
  font-weight: $weight;
  color: $color;
  line-height: $lh;
}

.page-body {
  padding: 0;
  background-color: $color-bg-base;
  box-shadow: none;
}

.main-white-card {
  padding: var(--qt-space-5);
  overflow-x: hidden;
  background-color: $color-white;
  border-radius: var(--qt-radius-small);

  &.architecture-card {
    padding: 0;
  }
}

.page-header {
  display: flex;
  align-items: flex-end;
  height: 50px;
  padding: 0 var(--qt-space-5) var(--qt-space-3);
  background-color: $color-white;

  &.config-header {
    margin: 15px 0;
  }

  .h2-titles {
    display: flex;
    align-items: center;
    margin: 0 var(--qt-space-2) 0 0;
    @include ds-font-style(16px, $text-color-main, 500, 24px);

    &::before {
      content: "";
      width: var(--qt-title-marker-width);
      height: var(--qt-title-marker-height);
      margin-right: var(--qt-title-marker-gap);
      background-color: var(--qt-title-marker-color);
      border-radius: var(--qt-title-marker-radius);
    }
  }

  .header-desc {
    flex: 1;
    min-width: 0;
    @include ds-font-style(14px, $text-color-secondary, 400, 1.5);
    @include ds-text-ellipsis;
  }

  .collapse-btn {
    margin-left: auto;

    &:hover,
    &:active {
      .collapse-icon img {
        filter: brightness(0) invert(1) !important;
      }
    }

    .collapse-icon {
      margin-right: var(--qt-space-1);
      transition: transform var(--qt-motion-duration);

      &.is-collapsed {
        transform: rotate(180deg);
      }

      img {
        width: 14px;
        height: 14px;
        filter: none;
        transition: filter var(--qt-motion-duration);
      }
    }
  }
}

.architecture-divider {
  width: auto;
  height: 1px;
  margin: 0 var(--qt-space-5);
  background-color: $border-color-divider;
}

.architecture-body {
  display: flex;
  justify-content: center;
  height: 253px;

  .architecture-img {
    box-sizing: border-box;
    max-width: 100%;
    width: auto;
    height: 253px;
    padding: 15px;
    object-fit: contain;
  }
}

.layer-grid-container {
  background-color: transparent;
}

.layer-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  width: 100%;
  gap: var(--qt-space-4);
}

.layer-card {
  height: 230px;
  overflow: hidden;
  background-color: $color-white;
  border: 1px solid $color-border-base;
  border-radius: var(--qt-radius-small) !important;

  &__content {
    display: flex;
    flex-direction: column;
    height: 100%;
  }

  &__header {
    display: flex;
    align-items: center;
    height: 40px;
    padding: 0 var(--qt-space-5);
    background-image: linear-gradient(
      90deg,
      $color-primary-light 0,
      rgba(var(--qt-primary-rgb), 0) 100%
    );
    border-radius: var(--qt-radius-small) var(--qt-radius-small) 0 0;
  }

  &__eng-name {
    color: $color-primary;
    font-family: $font-family-special;
    font-size: 20px;
    line-height: 1;
    white-space: nowrap;
    transform: translateY(2px);
  }

  &__separator {
    margin: 0 var(--qt-space-2);
    color: $text-color-main;
    font-size: 16px;
    line-height: 1;
  }

  &__name {
    flex-grow: 1;
    overflow: hidden;
    @include ds-font-style(16px, $text-color-main, 500, 1);
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__desc {
    @include ds-line-clamp(2);
    box-sizing: content-box;
    height: 40px;
    padding: 15px var(--qt-space-5) 0;
    @include ds-font-style(14px, $text-color-secondary, 400, 20px);
  }

  &__body {
    display: flex;
    flex: 1;
    padding: 0px var(--qt-space-5) 0;
    gap: 10px;
  }

  &__info-item {
    display: flex;
    flex: 1;
    align-items: center;
    min-width: 0;
  }

  &__info-icon {
    @include ds-flex-center;
    width: 32px;
    height: 32px;
    margin-right: var(--qt-space-2);
    font-size: 18px;
    border-radius: var(--qt-radius-medium);

    img {
      width: 16px;
      height: 16px;
    }

    &--blue {
      color: $color-primary;
      background-color: $color-primary-light;
    }
    &--cyan {
      color: #00baad;
      background-color: $color-primary-light;
    }
    &--purple {
      color: #722ed1;
      background-color: $color-primary-light;
    }
  }

  &__info-text {
    display: flex;
    flex-direction: column;
    min-width: 0;
  }

  &__info-value {
    @include ds-font-style(14px, $text-color-main, 500, 22px);

    &.is-ellipsis {
      @include ds-text-ellipsis;
      width: 100%;
    }
  }

  &__info-label {
    @include ds-font-style(14px, $text-color-muted, 400, 22px);
    white-space: nowrap;
  }

  &__footer {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    height: 48px;
    padding: 0 var(--qt-space-5);
    margin-top: auto;
    border-top: 1px solid $color-border-base;

    .el-button {
      color: $color-primary;
      font-size: var(--qt-font-size-base);

      &:hover {
        opacity: 0.8;
      }
    }
  }
}

.empty {
  @include ds-flex-center;
  flex-direction: column;
  padding: 100px 0;
  color: var(--qt-text-secondary, #909399);
  font-size: var(--qt-font-size-base);

  img {
    width: 200px;
    margin-bottom: var(--qt-space-4);
  }
}

.owner-select {
  width: 100%;
}

/* --- 响应式适配 (对齐建模模块) --- */
@media screen and (max-width: 1200px) {
  .layer-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 768px) {
  .page-header {
    height: auto;
    padding: var(--qt-space-4) var(--qt-space-5);
    flex-direction: column;
    align-items: flex-start;
    gap: var(--qt-space-2);

    .h2-titles {
      margin-right: 0;
    }

    .collapse-btn {
      margin-left: 0;
      margin-top: var(--qt-space-2);
    }
  }

  .layer-grid {
    grid-template-columns: 1fr;
  }

  .architecture-body {
    height: auto;
    .architecture-img {
      height: auto;
    }
  }
}
</style>
