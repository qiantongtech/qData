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
  <div :class="['dict-tag-container', `dict-tag-size-${size}`]">
    <template v-if="$slots.default">
      <span
        v-if="type === 'dot'"
        class="dict-tag-dot"
        :class="[className, `dict-tag-dot-type-${type}`]"
        :style="{ '--dot-color': dotColor }"
      ></span>
      <span
        v-else-if="
          (type == 'default' || type == '') &&
          (className == '' || className == null)
        "
        class="dict-tag-span"
        :class="className"
      >
        <span
          v-if="directIconUrl"
          class="dict-tag-icon dict-tag-icon--masked"
          :style="maskedIconStyle(directIconUrl)"
        ></span>
        <img
          v-else-if="currentIconUrl"
          :src="currentIconUrl"
          class="dict-tag-icon"
        />
        <span>{{ labelPrefix }}<slot></slot>{{ labelSuffix }}</span>
      </span>
      <el-tag
        v-else
        :disable-transitions="true"
        :size="size"
        :type="type === 'primary' ? '' : type"
        :class="['dict-tag-el', className]"
      >
        <span
          v-if="directIconUrl"
          class="dict-tag-icon dict-tag-icon--masked"
          :style="maskedIconStyle(directIconUrl)"
        ></span>
        <img
          v-else-if="currentIconUrl"
          :src="currentIconUrl"
          class="dict-tag-icon"
        />
        <span>{{ labelPrefix }}<slot></slot>{{ labelSuffix }}</span>
      </el-tag>
    </template>
    <template v-else-if="renderedItems.length > 0">
      <template v-for="(item, index) in renderedItems" :key="item.key || index">
        <span
          v-if="type === 'dot'"
          class="dict-tag-dot"
          :class="[item.elTagClass, `dict-tag-dot-type-${item.elTagType}`]"
          :style="{ '--dot-color': getItemDotColor(item) }"
        ></span>
        <span
          v-else-if="item.isSpan"
          class="dict-tag-span"
          :class="item.elTagClass"
        >
          <span
            v-if="item.directIcon"
            class="dict-tag-icon dict-tag-icon--masked"
            :style="maskedIconStyle(item.iconUrl)"
          ></span>
          <img
            v-else-if="item.iconUrl"
            :src="item.iconUrl"
            class="dict-tag-icon"
          />
          <span>{{ labelPrefix }}{{ item.label }}{{ labelSuffix }}</span>
        </span>
        <el-tag
          v-else
          :disable-transitions="true"
          :size="size"
          :type="item.elTagType === 'primary' ? '' : item.elTagType"
          :class="['dict-tag-el', item.elTagClass]"
        >
          <span
            v-if="item.directIcon"
            class="dict-tag-icon dict-tag-icon--masked"
            :style="maskedIconStyle(item.iconUrl)"
          ></span>
          <img
            v-else-if="item.iconUrl"
            :src="item.iconUrl"
            class="dict-tag-icon"
          />
          <span>{{ labelPrefix }}{{ item.label }}{{ labelSuffix }}</span>
        </el-tag>
      </template>
    </template>
    <template v-else>
      <span v-if="showPlaceholder" class="empty-placeholder">-</span>
    </template>
  </div>
</template>

<script setup name="QtDictTag">
import { getDatasourceIcon } from "@/utils/datasource";
import { useDict } from "@/utils/dict";
import { ElTag } from "element-plus";

const props = defineProps({
  // 数据
  options: {
    type: Array,
    default: null,
  },
  // 字典名称
  dict: String,
  // 当前的值
  value: [Number, String, Array],
  // 当未找到匹配的数据时，显示value
  showValue: {
    type: Boolean,
    default: true,
  },
  separator: {
    type: String,
    default: ",",
  },
  // 标签尺寸
  size: {
    type: String,
    default: "default",
  },
  // 标签类型 (用于直接使用 slot 或无 options 时)
  type: {
    type: String,
    default: "",
  },
  // 图标地址 (用于直接使用 slot 或无 options 时)
  icon: String,
  // 数据源类型 (用于直接使用 slot 或无 options 时获取图标)
  datasourceType: String,
  // 自定义类名 (用于直接使用 slot 或无 options 时)
  className: String,
  // 自定义颜色 (用于 dot 类型)
  color: String,
  // 自定义标签文本，如果传入此值，则覆盖默认的 label
  label: {
    type: String,
    default: "",
  },
  // 标签前缀
  labelPrefix: {
    type: String,
    default: "",
  },
  // 标签后缀
  labelSuffix: {
    type: String,
    default: "",
  },
  // 是否在无值时显示占位符 "-"，默认显示，传 false 则不显示
  showPlaceholder: {
    type: Boolean,
    default: true,
  },
  // 是否显示图标
  showIcon: {
    type: Boolean,
    default: true,
  },
});

// 获取字典数据
let dictData = ref([]);
if (props.dict) {
  const dictResult = useDict(props.dict);
  dictData = dictResult[props.dict];
}

const values = computed(() => {
  if (
    props.value === null ||
    typeof props.value === "undefined" ||
    props.value === ""
  )
    return [];
  return Array.isArray(props.value)
    ? props.value.map((item) => "" + item)
    : String(props.value).split(props.separator);
});

/** 需要渲染的项目列表 */
const renderedItems = computed(() => {
  const items = [];
  const currentOptions =
    props.options && props.options.length > 0
      ? props.options
      : dictData && dictData.value
      ? dictData.value
      : [];

  if (currentOptions.length > 0) {
    // 1. 处理有 options 或字典的情况
    values.value.forEach((val) => {
      const option = currentOptions.find(
        (opt) => String(opt.value) === String(val)
      );
      if (option) {
        items.push({
          ...option,
          key: option.value,
          label: props.label || option.label,
          elTagType: option.elTagType || "",
          elTagClass: option.elTagClass || "",
          color: option.color,
          iconUrl: getIconUrl(option),
          isSpan:
            (option.elTagType == "default" || option.elTagType == "") &&
            (option.elTagClass == "" || option.elTagClass == null),
        });
      } else if (props.showValue) {
        // 未匹配且开启显示原值
        items.push({
          key: val,
          label: props.label || val,
          elTagType: props.type,
          elTagClass: props.className,
          color: props.color,
          iconUrl:
            props.icon ||
            (props.datasourceType
              ? getDatasourceIcon(props.datasourceType)
              : ""),
          directIcon: Boolean(props.icon),
          isSpan:
            (props.type == "default" || props.type == "") &&
            (props.className == "" || props.className == null),
        });
      }
    });
  } else {
    // 2. 处理无 options 的情况 (直接展示 value)
    values.value.forEach((val) => {
      items.push({
        key: val,
        label: props.label || val,
        elTagType: props.type,
        elTagClass: props.className,
        color: props.color,
        iconUrl:
          props.icon ||
          (props.datasourceType ? getDatasourceIcon(props.datasourceType) : ""),
        directIcon: Boolean(props.icon),
        isSpan:
          (props.type == "default" || props.type == "") &&
          (props.className == "" || props.className == null),
      });
    });
  }
  return items;
});

/** 获取圆点颜色 */
function getDotColor(tagType) {
  const colorMap = {
    primary: "var(--qt-element-fixed-primary)",
    success: "var(--el-color-success)",
    warning: "var(--el-color-warning)",
    danger: "var(--el-color-danger)",
    info: "var(--el-color-info)",
    "": "var(--qt-element-fixed-primary)",
    default: "var(--qt-element-fixed-primary)",
  };
  return colorMap[tagType] || "var(--qt-element-fixed-primary)";
}

/** 单色图标遮罩样式: 图标颜色跟随标签文字颜色 */
function maskedIconStyle(url) {
  // 构建后小图标会被内联成 data:image/svg+xml 且内部含单引号与括号,
  // 裸露的 url() 会被 CSS 判为非法 token 导致遮罩失效, 只显示底色方块; 因此必须加引号并转义
  const safeUrl = String(url).replace(/["\\\n\r]/g, (char) => `\\${char}`);
  return {
    "--dict-tag-icon-url": `url("${safeUrl}")`,
    "--dict-tag-icon-color": "currentColor",
  };
}

/** 获取 item 的圆点颜色 */
function getItemDotColor(item) {
  if (item.color) return item.color;
  return getDotColor(item.elTagType);
}

/** 显式传入的图标按标签文字着色, 数据源品牌图标仍保留原色 */
const directIconUrl = computed(() =>
  props.showIcon ? props.icon || "" : ""
);

/** 直接使用 slot 时的图标地址 */
const currentIconUrl = computed(() => {
  if (!props.showIcon) return "";
  if (props.icon) return props.icon;
  if (props.datasourceType) return getDatasourceIcon(props.datasourceType);
  return "";
});

/** 获取圆点颜色 */
const dotColor = computed(() => {
  if (props.color) return props.color;
  return getDotColor(props.type);
});

/** 获取图标地址 */
function getIconUrl(item) {
  if (!props.showIcon) return "";
  if (item.icon) return item.icon;
  if (item.datasourceType) return getDatasourceIcon(item.datasourceType);
  if (item.DATASOURCE_TYPE) return getDatasourceIcon(item.DATASOURCE_TYPE);
  return "";
}
</script>

<style lang="scss" scoped>
.dict-tag-container {
  display: inline-block;
}
.el-tag + .el-tag {
  //margin-left: 10px;
}

.dict-tag-el {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  vertical-align: middle;

  :deep(.el-tag__content) {
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }
}

.dict-tag-span {
  display: inline-flex;
  align-items: center;
  vertical-align: middle;

  & + .dict-tag-span {
    margin-left: 10px;
  }
}

.dict-tag-icon {
  width: 1.1em;
  height: 1.1em;
  margin-right: var(--qt-space-1);
  object-fit: contain;
  flex-shrink: 0;
}

/* 单色图标用遮罩着色, 颜色跟随标签文字 */
.dict-tag-icon--masked {
  display: inline-block;
  background-color: var(--dict-tag-icon-color, currentColor);
  -webkit-mask: var(--dict-tag-icon-url) no-repeat center / contain;
  mask: var(--dict-tag-icon-url) no-repeat center / contain;
}

.empty-placeholder {
  color: #999;
}

/* 修改 el-tag 的边框颜色 */
:deep(.el-tag) {
  border-color: rgba(50, 100, 255, 0.2);
}

/* 针对 small 尺寸进行深度压缩 */
:deep(.el-tag--small) {
  height: 20px;
  padding: 3px 6px;
  font-size: 10px !important;
  line-height: 18px;
  .dict-tag-icon {
    width: 12px;
    height: 12px;
    margin-right: 3px;
  }
}

.dict-tag-size-small {
  :deep(.el-tag + .el-tag) {
    margin-left: 6px;
  }

  .dict-tag-span + .dict-tag-span {
    margin-left: 6px;
  }

  .dict-tag-dot + .dict-tag-dot {
    margin-left: 6px;
  }

  .dict-tag-span {
    font-size: 12px;
    .dict-tag-icon {
      width: 12px;
      height: 12px;
      margin-right: 3px;
    }
  }

  .empty-placeholder {
    font-size: 12px;
  }
}
</style>
