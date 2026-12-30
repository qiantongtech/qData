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
  <div class="qt-wrap" >
    <div
      :class="[config.search ? '' : 'qt-wrap--search', config.searchShadow ? '' : 'no-shadow', config.searchPadding ? '' : 'no-padding']"
      v-if="$slots.search"
      v-show="store.search"
    >
      <slot name="search"></slot>
    </div>
    <div :class="['qt-wrap--content', config.fullContent ? 'full' : '']">
      <div class="qt-wrap--tabs" v-if="$slots.tabs">
        <slot name="tabs"></slot>
      </div>
      <div class="qt-wrap--actions" v-if="config.actions.show">
        <div class="data-actions qt-actions-sm">
          <slot name="actions-data"></slot>
        </div>
        <div class="table-actions" v-if="config.actions.table.show">
          <el-tooltip effect="dark" :content="t(store.search ? 'components.qtWrap.hideSearch' : 'components.qtWrap.showSearch')" placement="top">
            <el-button
              circle
              @click="store.search = !store.search"
              v-show="config.actions.table.search"
            >
              <i class="iconfont icon-a-chaxunxianxing"></i>
            </el-button>
          </el-tooltip>

          <el-tooltip effect="dark" :content="t('common.button.refresh')" placement="top">
            <el-button
              circle
              v-show="config.actions.table.refresh"
              @click="handleRefreshClick"
            >
              <i class="iconfont icon-a-shuaxinxianxing"></i>
            </el-button>
          </el-tooltip>

          <el-tooltip effect="dark" :content="t('components.qtWrap.showHideColumns')" placement="top">
            <el-dropdown
              trigger="click"
              :hide-on-click="false"
              v-show="config.actions.table.columns"
              popper-class="columns-popper"
            >
              <el-button circle icon="Menu" />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-for="item in props.columns"
                    :key="item.prop"
                  >
                    <el-checkbox
                      v-show="item?.type != 'selection'"
                      :checked="!item.hide"
                      :label="item.label"
                      @change="handleCheckboxChange($event, item)"
                    />
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </el-tooltip>
        </div>
      </div>
      <div class="qt-wrap--main" v-if="$slots.default">
        <slot name="default" />
      </div>
    </div>
  </div>
</template>

<script setup name="QtWrap">
import { useI18n } from "vue-i18n";
import { computed, reactive } from "vue";
import { merge } from "lodash-es";

const { t } = useI18n();

const DEFAULT_CONFIG = {
  fullContent: true, // 是否撑满全屏高度
  searchShadow: true, // 搜索区域是否有阴影及底部边距
  searchPadding: true, // 搜索区域是否有内边距，传false可去除padding
  actions: {
    show: true,
    table: {
      show: true,
      search: true,
      refresh: true,
      columns: true,
    },
  },
};

const props = defineProps({
  config: {
    type: Object,
    default: () => {
      return {};
    },
  },
  columns: {
    type: Array,
    default: () => {
      return [];
    },
  },
  tableRef: {
    type: Object,
    default: () => {
      return {};
    },
  },
});

const config = computed(() => {
  return merge({}, DEFAULT_CONFIG, props.config);
});

const store = reactive({
  search: true,
});

// Refresh
function handleRefreshClick() {
  props.tableRef.getList();
}

// Configured columns and controlled lists use different visibility fields.
function handleCheckboxChange(checked, item) {
  item.hide = !checked;
}
</script>

<style lang="scss" scoped>
.qt-wrap {
  width: 100%;
  // height: 100%;
}
.qt-wrap--search {
  padding: 15px 15px 1px;
  background-color: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
  box-shadow: 0 5px 8px #8091a51a;
  margin-bottom: 15px;

  &.no-shadow {
    box-shadow: none;
    margin-bottom: 0px;
  }

  &.no-padding {
    padding: 0;
    height: 35px;
   }
}

.qt-wrap--content {
  background-color: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
}

.qt-wrap--tabs {
  padding-top: 0;
  margin-bottom: var(--qt-space-1);
}

// 内容区撑满时顶部有 13px 内边距, 抵消掉使页签与搜索卡片的间距保持 15px (搜索卡片自带 margin-bottom 15px)
.qt-wrap--content.full .qt-wrap--tabs {
  margin-top: -13px;
}

.qt-wrap--content.full {
  flex: 1;
  padding: 13px 15px;
  min-height: calc(100vh - 250px);
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
}

.qt-wrap--actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

// 小按钮尺寸走全局公共类 qt-actions-sm, 这里只保留布局
.data-actions,
.table-actions {
  display: flex;
  align-items: center;
  gap: var(--qt-space-3);
  ::v-deep(.el-button + .el-button) {
    margin-left: 0;
  }
}

// 左侧操作区撑满工具栏行, 靠右的筛选/搜索控件才能贴到右侧图标组旁
.data-actions {
  flex: 1;
}
</style>

<style lang="scss">
.columns-popper {
  .el-dropdown-menu__item {
    line-height: 30px;
    padding: 0px 17px;
  }
}
</style>
