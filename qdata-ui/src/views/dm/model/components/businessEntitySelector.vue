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
  <el-popover
    v-model:visible="visible"
    placement="bottom-start"
    :popper-options="{
      modifiers: [
        {
          name: 'flip',
          options: {
            fallbackPlacements: ['bottom-start'],
          },
        },
      ],
    }"
    :width="506"
    trigger="click"
    :disabled="disabled"
    popper-class="business-entity-selector-popper datasource-list-popper"
  >
    <div class="app-container datasource-selector">
      <el-input
        v-model="keyword"
        :prefix-icon="Search"
        clearable
        class="search-input"
        :placeholder="config.searchPlaceholder"
      />
      <div class="columns-container">
        <div class="selector-column category-column">
          <div class="column-content">
            <div
              v-for="item in config.types"
              :key="item.value"
              class="datasource-list-item category-item"
              :class="{ active: selectedType === item.value }"
              @mouseenter="handleCategoryMouseEnter(item.value)"
              @mouseleave="handleCategoryMouseLeave(item.value)"
              @click="handleCategoryClick(item)"
            >
              <el-tooltip :content="item.label" placement="top">
                <img
                  :src="
                    getCategoryIcon(
                      item,
                      selectedType === item.value || hoveredCategory === item.value
                    )
                  "
                  class="category-icon"
                  alt=""
                />
              </el-tooltip>
              <span class="category-label">{{ item.label }}</span>
            </div>
          </div>
        </div>
        <!-- v-loading="loading" -->
        <div class="selector-column type-column">
          <div class="column-content">
            <div
              v-for="item in filteredEntities"
              :key="item.value"
              class="datasource-list-item type-item"
              :class="{
                active: isSameValue(modelValue, item.value),
                disabled: isEntityDisabled(item),
              }"
              @click="!isEntityDisabled(item) && selectEntity(item)"
            >
              <el-radio
                :model-value="modelValue"
                :value="item.value"
                :disabled="isEntityDisabled(item)"
              >
                <el-tooltip
                  v-if="item.icon"
                  :content="item.label"
                  placement="top"
                >
                  <img :src="item.icon" class="type-item-icon" />
                </el-tooltip>
                <span class="type-label" :title="item.label">{{
                  item.label
                }}</span>
                <qt-dict-tag
                  :options="config.statusOptions"
                  :value="item[config.statusField]"
                  size="small"
                  class="status-tag"
                />
              </el-radio>
            </div>
            <div
              v-if="!loading && !filteredEntities.length"
              class="empty-state"
            >
              <img
                class="empty-img"
                src="@/assets/common/images/empty-state/empty-nodata.png"
                alt=""
              />
              <div class="empty-desc">{{ config.emptyText }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <template #reference>
      <el-input
        :model-value="selectedLabel"
        readonly
        :disabled="disabled"
        :clearable="clearable"
        :placeholder="placeholder || config.placeholder"
        :suffix-icon="visible ? ArrowUp : ArrowDown"
        @clear.stop="clearSelection"
      />
    </template>
  </el-popover>
</template>

<script>
/**
 * 获取实体图标
 * @param {string} name 图标文件名
 * @returns {string} 图标 URL
 */
export const getEntityIcon = (name) => {
  return new URL(`../../../../assets/modules/dm/icons/entity/${name}`, import.meta.url)
    .href;
};

/**
 * 根据字段类型获取实体信息
 * @param {string} columnCat 字段类型
 * @returns {Object} { label, icon }
 */
export const getEntityInfoByCat = (columnCat) => {
  if (columnCat === "1") {
    // 粒度字段 -> 业务对象
    return {
      label: "业务对象",
      icon: getEntityIcon("normal-object.svg"),
    };
  } else if (columnCat === "2" || columnCat === "4") {
    // 指标字段 -> 业务活动
    return {
      label: "业务活动",
      icon: getEntityIcon("business-event.svg"),
    };
  } else if (columnCat === "5") {
    // 业务事件
    return {
      label: "业务事件",
      icon: getEntityIcon("business-event.svg"),
    };
  } else if (columnCat === "6") {
    // 业务流程
    return {
      label: "业务流程",
      icon: getEntityIcon("business-process.svg"),
    };
  }
  return { label: "", icon: "" };
};
</script>

<script setup>
/**
 * 业务实体选择器组件
 *
 * 用于选择业务活动（事实表）或业务对象（维度表）。
 * 支持分类过滤、关键词搜索以及状态显示。
 *
 * @example
 * <business-entity-selector
 *   v-model="formData.entityId"
 *   :data="entityList"
 *   :loading="loading"
 *   mode="activity"
 *   @change="handleEntityChange"
 * />
 *
 * @prop {String|Number} modelValue - 绑定的值（实体 ID）
 * @prop {Array} data - 实体数据列表，每项应包含 { label, value, businessType/objType, entityType, icon, ... }
 * @prop {Boolean} [loading=false] - 是否正在加载数据
 * @prop {Boolean} [disabled=false] - 是否禁用选择器
 * @prop {Boolean} [clearable=true] - 是否显示清除按钮
 * @prop {Boolean} [allowCreated=false] - 是否允许选择已创建过逻辑表的实体
 * @prop {String} [placeholder] - 输入框占位符，不传则根据 mode 自动生成
 * @prop {String} [mode='activity'] - 模式：'activity' (业务活动/事实), 'object' (业务对象/维度), 'mixed' (混合模式)
 *
 * @event update:modelValue - 当选中值改变时触发，用于 v-model
 * @event change - 当选中值改变时触发，返回 (value, item)
 */
import { computed, ref, watch, nextTick } from "vue";
import { ArrowDown, ArrowUp, Search } from "@element-plus/icons-vue";
import iconAll from "@/assets/common/icons/data-source-category/all.svg";
import iconAllActive from "@/assets/common/icons/data-source-category/active/all.svg";
import iconBusinessEvent from "@/assets/common/icons/business-entity/business-event.svg";
import iconBusinessProcess from "@/assets/common/icons/business-entity/business-process.svg";
import iconLayerObject from "@/assets/common/icons/business-entity/layer-object.svg";
import iconNormalObject from "@/assets/common/icons/business-entity/normal-object.svg";
import iconBusinessEventActive from "@/assets/common/icons/business-entity/active/business-event.svg";
import iconBusinessProcessActive from "@/assets/common/icons/business-entity/active/business-process.svg";
import iconLayerObjectActive from "@/assets/common/icons/business-entity/active/layer-object.svg";
import iconNormalObjectActive from "@/assets/common/icons/business-entity/active/normal-object.svg";

const BUSINESS_ENTITY_ICONS = {
  "business-event.svg": { normal: iconBusinessEvent, active: iconBusinessEventActive },
  "business-process.svg": { normal: iconBusinessProcess, active: iconBusinessProcessActive },
  "layer-object.svg": { normal: iconLayerObject, active: iconLayerObjectActive },
  "normal-object.svg": { normal: iconNormalObject, active: iconNormalObjectActive },
};

const props = defineProps({
  modelValue: { type: [String, Number], default: null },
  data: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false },
  clearable: { type: Boolean, default: true },
  allowCreated: { type: Boolean, default: false },
  placeholder: { type: String, default: "" },
  mode: { type: String, default: "activity" }, // 'activity' | 'object' | 'mixed'
  type: { type: String, default: "" },
  checkCreated: { type: Boolean, default: false }, // 是否检查创建状态以禁用
});

const emit = defineEmits(["update:modelValue", "change", "search"]);
const visible = ref(false);
const keyword = ref("");
const selectedType = ref("");
const hoveredCategory = ref(null);

/**
 * 判断实体是否禁用
 * @param {Object} item 实体数据
 */
const isEntityDisabled = (item) => {
  if (isSameValue(props.modelValue, item.value)) return false;
  if (props.allowCreated && !props.checkCreated) return false;
  if (props.mode === "object" && !props.checkCreated) return false;

  const isCreated = !!item[config.value.statusField];
  return props.type === "condition" ? !isCreated : isCreated;
};

const COMMON_STATUS_OPTIONS = [
  { label: "已创建逻辑表", value: true, elTagType: "success" },
  { label: "未创建逻辑表", value: false, elTagType: "info" },
];

const ACTIVITY_TYPES = [
  {
    label: "业务事件",
    value: "activity:1",
    icon: getEntityIcon("business-event.svg"),
    iconName: "business-event.svg",
    typeField: "businessType",
    filterValue: "1",
    entityType: "2",
  },
  {
    label: "业务流程",
    value: "activity:2",
    icon: getEntityIcon("business-process.svg"),
    iconName: "business-process.svg",
    typeField: "businessType",
    filterValue: "2",
    entityType: "2",
  },
];

const OBJECT_TYPES = [
  {
    label: "普通对象",
    value: "object:1",
    icon: getEntityIcon("normal-object.svg"),
    iconName: "normal-object.svg",
    typeField: "objType",
    filterValue: "1",
    entityType: "1",
  },
  {
    label: "层级对象",
    value: "object:2",
    icon: getEntityIcon("layer-object.svg"),
    iconName: "layer-object.svg",
    typeField: "objType",
    filterValue: "2",
    entityType: "1",
  },
];

const createConfig = (name, statusField, types) => ({
  placeholder: `请选择业务${name}`,
  searchPlaceholder: `请输入业务${name}名称`,
  emptyText: `暂无业务${name}`,
  statusField,
  types: [{ label: "全部", value: "" }, ...types],
  statusOptions: COMMON_STATUS_OPTIONS,
});

const configs = {
  activity: createConfig("活动", "hasCreatedModel", ACTIVITY_TYPES),
  object: createConfig("对象", "hasCreatedModel", OBJECT_TYPES),
  mixed: {
    placeholder: "请选择业务实体",
    searchPlaceholder: "请输入业务实体名称",
    emptyText: "暂无业务实体",
    types: [{ label: "全部", value: "" }, ...ACTIVITY_TYPES, ...OBJECT_TYPES],
    statusOptions: COMMON_STATUS_OPTIONS,
    statusField: "hasCreatedModel", // Ensure we have a valid statusField here if needed, or handle it dynamically
  },
};

const config = computed(() => configs[props.mode] || configs.activity);

function getCategoryIcon(item, highlighted = false) {
  if (item.value === "") {
    return highlighted ? iconAllActive : iconAll;
  }
  if (!item.iconName) return item.icon || "";
  const entry = BUSINESS_ENTITY_ICONS[item.iconName];
  if (!entry) return "";
  return highlighted ? entry.active : entry.normal;
}

function handleCategoryMouseEnter(categoryKey) {
  hoveredCategory.value = categoryKey;
}

function handleCategoryMouseLeave(categoryKey) {
  if (hoveredCategory.value === categoryKey) hoveredCategory.value = null;
}

/**
 * 点击左侧类型：切换右侧内容，并向上抛出 entitySubtypes 供父级按子类型重新请求
 * @param {Object} item 左侧类型项
 */
function handleCategoryClick(item) {
  selectedType.value = item.value;
  emit("search", { entitySubtypes: item.value });
}

const selectedEntity = computed(() =>
  props.data.find((item) => isSameValue(item.value, props.modelValue))
);
// 缓存最近一次选中的展示 label，使输入框即点即更，不依赖 props.data 异步刷新的时序
const localSelectedLabel = ref(null);
// 记录由本组件写入的 modelValue，用于区分外部改动，避免缓存失效
let lastSelectedValue = null;
const selectedLabel = computed(() =>
  localSelectedLabel.value != null
    ? localSelectedLabel.value
    : selectedEntity.value?.label || ""
);

const filteredEntities = computed(() => {
  const search = keyword.value.trim().toLowerCase();
  const selectedCat = config.value.types.find(
    (t) => t.value === selectedType.value
  );

  return props.data.filter((item) => {
    let typeMatched = true;
    if (selectedType.value && selectedCat) {
      const { typeField, entityType, filterValue, value } = selectedCat;
      const targetValue = filterValue || value;

      typeMatched = String(item[typeField]) === String(targetValue);
      if (entityType) {
        typeMatched =
          typeMatched && String(item.entityType) === String(entityType);
      }
    }

    const keywordMatched =
      !search ||
      `${item.label || ""}${item.name || ""}${item.code || ""}`
        .toLowerCase()
        .includes(search);
    return typeMatched && keywordMatched;
  });
});

function isSameValue(left, right) {
  if (left == null || right == null) return false;
  return String(left) === String(right);
}

function selectEntity(item) {
  lastSelectedValue = item.value;
  localSelectedLabel.value = item.label || item.name || "";
  // 保持左侧分类同步选中
  const matchType = config.value.types.find((t) => {
    if (!t.value) return false;
    let typeMatched = String(item[t.typeField]) === String(t.filterValue || t.value);
    if (t.entityType) {
      typeMatched = typeMatched && String(item.entityType) === String(t.entityType);
    }
    return typeMatched;
  });
  if (matchType) {
    selectedType.value = matchType.value;
  }
  
  emit("update:modelValue", item.value);
  emit("change", item.value, item);
  visible.value = false;
}

function clearSelection() {
  lastSelectedValue = null;
  localSelectedLabel.value = null;
  emit("update:modelValue", null);
  emit("change", null, null);
}

watch(visible, (value) => {
  if (!value) {
    keyword.value = "";
    // 不要在关闭时清空 selectedType，这样下次打开时如果没执行自动匹配，也能保留上次选中的分类
    // selectedType.value = "";
  } else {
    // 每次打开弹窗时，若有已选中的实体，尝试反推出对应的左侧分类并选中
    if (selectedEntity.value) {
      const entity = selectedEntity.value;
      const matchType = config.value.types.find((t) => {
        if (!t.value) return false;
        let typeMatched = String(entity[t.typeField]) === String(t.filterValue || t.value);
        if (t.entityType) {
          typeMatched = typeMatched && String(entity.entityType) === String(t.entityType);
        }
        return typeMatched;
      });
      if (matchType) {
        selectedType.value = matchType.value;
      } else {
        selectedType.value = "";
      }
      
      nextTick(() => {
        const activeItem = document.querySelector('.business-entity-selector-popper .type-item.active');
        if (activeItem) {
          activeItem.scrollIntoView({ block: 'nearest' });
        }
      });
    } else {
      // 没有任何选中项时，默认重置为“全部”
      selectedType.value = "";
    }
  }
});

// modelValue 由父组件外部改写/清空时，回退为从 props.data 派生展示；本组件 select 写入的不清缓存
watch(
  () => props.modelValue,
  (val) => {
    if (!isSameValue(val, lastSelectedValue)) {
      localSelectedLabel.value = null;
    }
  }
);
</script>

<style scoped lang="scss">
$primary-color: var(--qt-primary);
$primary-light: var(--qt-primary-light);
$text-primary: #333;
$text-secondary: rgba(51, 51, 51, 0.65);
$text-placeholder: #a8abb2;
$text-disabled: #c0c4cc;
$text-empty: #909399;
$border-color: rgba(232, 232, 232, 0.45);
$border-color-light: rgba(214, 218, 225, 0.45);
$bg-white: #fff;
$font-family: PingFangSC-Regular, "PingFang SC", "Microsoft YaHei", Arial,
  sans-serif;
$font-family-medium: PingFangSC-Medium, "PingFang SC", "Microsoft YaHei", Arial,
  sans-serif;

$icon-width-sm: 18px;
$icon-height-sm: 18px;
$icon-width-md: 20px;
$icon-height-md: 20px;
$icon-width-prefix: 21px;

$input-height: 32px;
$input-inner-height: 30px;

$item-height: 40px;
$item-margin-bottom: 6px;

$column-category-width: 160px;
$column-type-width: 306px;

$popover-shadow: 0 4px 17px rgba(0, 0, 0, 0.1);

@mixin reset-scrollbar {
  scrollbar-width: none;
  &::-webkit-scrollbar {
    width: 0;
    height: 0;
  }
}

@mixin ellipsis-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.datasource-selector {
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 300px;
  font-family: $font-family;
  padding: 0 !important;
  margin: 0 !important;
  background-color: transparent !important;
  min-height: auto !important;

  .search-input {
    flex: 0 0 $input-height;
    width: 100%;

    :deep(.el-input__wrapper) {
      min-height: $input-height;
      height: $input-height;
      padding: 0 10px;
      border-radius: var(--qt-radius-small);
      background: $bg-white;
      box-shadow: 0 0 0 1px #d6dae1 inset;

      &.is-focus {
        box-shadow: 0 0 0 1px $primary-color inset;
      }
    }

    :deep(.el-input__prefix-inner) {
      color: $text-placeholder;

      .el-icon {
        width: 16px;
        height: 16px;
        font-size: 16px;
      }
    }

    :deep(.el-input__inner) {
      height: $input-inner-height;
      color: $text-primary;
      font-family: inherit;
      font-size: var(--qt-font-size-base);
      line-height: 22px;
      letter-spacing: 0;

      &::placeholder {
        color: $text-placeholder;
      }
    }
  }

  .columns-container {
    box-sizing: border-box;
    flex: 0 0 248px;
    display: flex;
    width: 100%;
    height: 248px;
    overflow: hidden;
    margin-top: var(--qt-space-5);
    border: 1px solid $border-color;
    border-radius: var(--qt-radius-medium);
    background: $bg-white;

    .selector-column {
      box-sizing: border-box;
      display: flex;
      flex-direction: column;
      min-width: 0;
      height: 100%;
      overflow: hidden;
      border-right: 1px solid $border-color-light;

      &:last-child {
        border-right: none;
      }

      &.category-column {
        flex: 0 0 $column-category-width;
        width: $column-category-width;
      }

      &.type-column {
        flex: 1 1 auto;
        width: auto;
      }

      .column-content {
        flex: 1;
        min-height: 0;
        overflow-y: auto;
        overflow-x: hidden;
        padding: 0;
        @include reset-scrollbar;
      }

      .datasource-list-item {
        box-sizing: border-box;
        flex: 0 0 $item-height;
        display: flex;
        align-items: center;
        width: 100%;
        height: $item-height;
        margin-bottom: $item-margin-bottom;
        padding: 0 10px;
        overflow: hidden;
        border-radius: var(--qt-radius-small);
        color: $text-primary;
        cursor: pointer;
        font-family: inherit;
        font-weight: var(--qt-font-weight-regular);
        font-size: var(--qt-font-size-base);
        line-height: 20px;
        letter-spacing: 0;
        white-space: nowrap;
        transition: background-color 0.2s, color 0.2s;

        &:last-child {
          margin-bottom: 0;
        }

        &:hover:not(.disabled) {
          background: $primary-light;
        }

        &.active:not(.disabled) {
          background: $primary-light;
        }

        &.disabled {
          color: $text-disabled;
          cursor: not-allowed;
          opacity: 0.6;
        }
      }

      .category-label,
      .type-label {
        flex: 1;
        min-width: 0;
        @include ellipsis-text;
      }

      .category-item {
        .category-icon {
          width: $icon-width-sm;
          height: $icon-height-sm;
          margin-right: var(--qt-space-3);
          flex-shrink: 0;
          object-fit: contain;
        }

        .category-label {
          margin-right: var(--qt-space-2);
        }

        &:hover .category-label,
        &.active .category-label {
          color: $primary-color;
        }

        &.active {
          .category-label {
            font-family: $font-family-medium;
            font-weight: var(--qt-font-weight-medium);
          }

        }
      }

      .type-item {
        :deep(.el-radio) {
          display: flex;
          align-items: center;
          width: 100%;
          height: 100%;
          margin-right: 0;

          .el-radio__label {
            display: flex;
            align-items: center;
            flex: 1;
            min-width: 0;
            padding-left: 10px;
          }

          .type-item-icon {
            width: $icon-width-md;
            height: $icon-height-md;
            margin-right: var(--qt-space-2);
            flex-shrink: 0;
            object-fit: contain;
          }

          .type-label {
            flex: 1;
            min-width: 0;
            margin-right: var(--qt-space-2);
            @include ellipsis-text;
          }

          .status-tag {
            flex: 0 0 auto;
            margin-left: 10px;
          }
        }

        &.active :deep(.el-radio) {
          .type-label {
            color: $primary-color;
            font-family: $font-family-medium;
            font-weight: var(--qt-font-weight-medium);
          }
        }
      }

      .empty-state {
        flex: 1;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-direction: column;
        min-height: 180px;
        padding: var(--qt-space-5);

        .empty-img {
          width: 100px;
          height: auto;
          margin-bottom: var(--qt-space-3);
          object-fit: contain;
        }

        .empty-desc {
          font-size: 13px;
          color: $text-empty;
        }
      }
    }
  }
}

:global(.datasource-list-popper.el-popover.el-popper) {
  box-sizing: border-box;
  padding: var(--qt-space-5);
  border: 0 !important;
  border-radius: var(--qt-radius-medium);
  background: $bg-white;
  box-shadow: $popover-shadow;
}
</style>
