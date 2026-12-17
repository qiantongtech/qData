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
  <div class="top-right-btn" :style="style">
    <el-row>
      <el-tooltip
        v-if="search"
        effect="dark"
        :content="showSearch ? t('components.rightToolbar.hideSearch') : t('components.rightToolbar.showSearch')"
        placement="top"
        class="item"
      >
        <el-button circle @click="toggleSearch()">
          <i class="iconfont icon-a-chaxunxianxing"></i>
        </el-button>
      </el-tooltip>
      <el-tooltip
        effect="dark"
        :content="t('common.button.refresh')"
        placement="top"
        class="item"
      >
        <el-button circle @click="refresh()">
          <i class="iconfont icon-a-shuaxinxianxing"></i>
        </el-button>
      </el-tooltip>
      <el-tooltip
        v-if="columns"
        effect="dark"
        :content="t('components.rightToolbar.showHideColumns')"
        placement="top"
        class="item"
      >
        <el-button
          v-if="showColumnsType == 'transfer'"
          circle
          icon="Menu"
          @click="showColumn()"
        />
        <el-dropdown
          v-if="showColumnsType == 'checkbox'"
          trigger="click"
          :hide-on-click="false"
          style="padding-left: var(--qt-space-3)"
        >
          <el-button circle icon="Menu" />
          <template #dropdown>
            <el-dropdown-menu>
              <template v-for="item in columns" :key="item.key">
                <el-dropdown-item>
                  <el-checkbox :checked="item.visible" @change="checkboxChange($event, item.label)"
                    :label="item.label"
                  />
                </el-dropdown-item>
              </template>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-tooltip>
    </el-row>
    <el-dialog :title="t('components.rightToolbar.dialogTitle')" v-model="open" append-to-body>
      <el-transfer
        :titles="[t('components.rightToolbar.show'), t('components.rightToolbar.hide')]"
        v-model="value"
        :data="columns"
        @change="dataChange"
      ></el-transfer>
    </el-dialog>
  </div>
</template>

<script setup name="QtTableToolbar">
import { useI18n } from 'vue-i18n'

const { t } = useI18n();
const props = defineProps({
  /* Whether to display search conditions */
  showSearch: {
    type: Boolean,
    default: true,
  },
  /* Show and hide column information */
  /* Whether to display the search icon */
  search: {
    type: Boolean,
    default: true,
  },
  /* Show and hide column types (transfer shuttle box, checkbox checkbox) */
  showColumnsType: {
    type: String,
    default: "checkbox",
  },
  /* right margin */
  gutter: {
    type: Number,
    default: 10,
  },
})

const columns = defineModel("columns", {
    type: Array,
    default: undefined,
  });

const emits = defineEmits(['update:showSearch', 'queryTable']);

// Explicit data
const value = ref([]);
// Whether to display popup layer
const open = ref(false);

const style = computed(() => {
  const ret = {};
  if (props.gutter) {
    ret.marginRight = `${props.gutter / 2}px`;
  }
  return ret;
});

// Search
function toggleSearch() {
  emits("update:showSearch", !props.showSearch);
}

// Refresh
function refresh() {
  emits("queryTable");
}

// Changes in list elements on the right
function dataChange(data) {
  for (let item in columns.value) {
    const key = columns.value[item].key;
    columns.value[item].visible = !data.includes(key);
  }
}

// Open the visible column dialog
function showColumn() {
  open.value = true;
}

if (props.showColumnsType == 'transfer') {
  // Show and hide columns. The columns are initially hidden by default.
  for (let item in columns.value) {
    if (columns.value[item].visible === false) {
      value.value.push(parseInt(item));
    }
  }
}

// Check
function checkboxChange(event, label) {
  columns.value.filter(item => item.label == label)[0].visible = event;
}

</script>

<style lang='scss' scoped>
:deep(.el-transfer__button) {
  border-radius: 50%;
  display: block;
  margin-left: 0px;
}

:deep(.el-transfer__button:first-child) {
  margin-bottom: 10px;
}

:deep(.el-dropdown-menu__item) {
  line-height: 30px;
  padding: 0 17px;
}
</style>
