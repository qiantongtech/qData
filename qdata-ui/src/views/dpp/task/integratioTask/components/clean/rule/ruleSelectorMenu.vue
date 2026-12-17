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
  <div class="ds-selector" v-loading="loading">
    <div class="ds-selector__sidebar">
      <!-- wrap-height 必须显式传：QtTree 不传时会去测量页面里第一个 .qt-wrap/.el-main，
           本组件挂在弹窗里，命中的往往是隐藏 tab 里的 .qt-wrap（高度 0），树会被压成 0 高 -->
      <QtTree
        preset="simple"
        :deptOptions="processedData"
        :leftWidth="leftWidth"
        wrap-height="100%"
        :placeholder="'请输入规则类型'"
        @node-click="handleNodeClick"
        ref="DeptTreeRef"
      >
        <!-- 分类树使用系统图标：一级/有子节点用文件夹，叶子节点用文件图标 -->
        <template #icon="{ node, data }">
          <span class="rule-tree-icon">
            <img
              class="rule-tree-icon__image"
              :src="getNodeIconSrc(node, data)"
              alt=""
            />
          </span>
        </template>
      </QtTree>
    </div>
    <div class="ds-selector__main" ref="contentWrapper">
      <!-- <div class="ds-search">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入你要搜索的内容"
          clearable
          class="ds-search__input"
          :prefix-icon="Search"
        />
      </div> -->

      <div v-if="displayRules.length > 0" class="cards-wrapper">
        <div
          v-for="data in displayRules"
          :key="data.id"
          class="card-item"
          :class="{ selected: selectedCard?.id === data.id }"
          @click="cardClick(data)"
        >
          <el-card
            class="box-card rule-selector-card"
            shadow="never"
            :body-style="{ padding: '15px' }"
          >
            <div
              class="card-icon"
              :class="{ 'is-disabled': data.validFlag == false }"
            >
              <el-icon>
                <Document />
              </el-icon>
            </div>
            <div class="card-title" :title="data.name">
              {{ data.name }}
            </div>
            <div class="card-desc" :title="data.description">
              {{ data.description }}
            </div>
          </el-card>
        </div>
      </div>

      <div v-else class="empty-wrapper">
        <div class="emptyBg">
          <img
            src="@/assets/common/images/empty-state/empty-nodata.png"
            alt=""
          />
          <p>暂无记录</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Document, Search } from "@element-plus/icons-vue";
import { listAll } from "@/api/att/rule/cleanRule.js";
import { listAttCleanCat } from "@/api/att/cat/cleanCat/cleanCat.js";
import { ref, computed, onMounted, getCurrentInstance } from "vue";
import folderOpenIcon from "@/assets/common/icons/tree/folder-open.svg";
import folderCloseIcon from "@/assets/common/icons/tree/folder-close.svg";
import fileIcon from "@/assets/common/icons/tree/file.svg";

const { proxy } = getCurrentInstance();
const emit = defineEmits(["card-click"]);
const props = defineProps({
  type: {
    type: String,
    default: "",
  },
  engine: {
    type: String,
    default: "SPARK",
  },
});

// 状态定义 (State)
const loading = ref(false);
const contentWrapper = ref(null);
const selectedCard = ref(null);
const leftWidth = ref(308);
const processedData = ref([]);
const activeCategory = ref("");
const allRules = ref([]);
const searchKeyword = ref("");

/**
 * 左侧分类树节点图标：一级/有子节点用系统文件夹图标，叶子节点用系统文件图标
 */
const getNodeIconSrc = (node, data) => {
  const hasChildren =
    (node?.childNodes?.length || 0) > 0 || (data?.children?.length || 0) > 0;
  if (hasChildren || node?.level === 1) {
    return node?.expanded ? folderOpenIcon : folderCloseIcon;
  }
  return fileIcon;
};

// 树形节点数据处理逻辑 (Tree Node Processing)

/**
 * 在树结构中递归查找指定ID的节点
 */
function findNode(nodes, id) {
  for (const node of nodes) {
    if ((node.code || node.id) === id) return node;
    if (node.children) {
      const found = findNode(node.children, id);
      if (found) return found;
    }
  }
  return null;
}

/**
 * 递归收集当前节点及其所有子节点的code
 */
function collectCodes(node) {
  let codes = [node.code || node.id];
  if (node.children) {
    for (const child of node.children) {
      codes = codes.concat(collectCodes(child));
    }
  }
  return codes;
}

/**
 * 获取指定维度节点及其所有子节点的code集合
 */
function getCategoryCodes(dimId) {
  if (!dimId) return [];
  const node = findNode(processedData.value, dimId);
  if (!node) return [dimId];
  return collectCodes(node);
}

// 规则计算与过滤逻辑 (Rules Computed & Filtering)

/**
 * 根据搜索关键字过滤后的规则列表
 */
const filteredRules = computed(() => {
  const keyword = searchKeyword.value?.toLowerCase() || "";
  if (!keyword) return allRules.value;
  return allRules.value.filter(
    (rule) =>
      rule.name?.toLowerCase().includes(keyword) ||
      rule.description?.toLowerCase().includes(keyword)
  );
});

/**
 * 当前展示的规则列表：按左侧选中分类过滤（未选中时展示全部）
 */
const displayRules = computed(() => {
  if (!activeCategory.value) return filteredRules.value;
  const codes = getCategoryCodes(activeCategory.value);
  return filteredRules.value.filter(
    (rule) => codes.includes(rule.catCode) || codes.includes(rule.type)
  );
});

// 事件处理 (Event Handlers)

/**
 * 左侧树节点点击事件
 */
function handleNodeClick(data) {
  const raw = data && data.payload ? data.payload : data;
  const targetId = raw?.code ?? raw?.id ?? "";
  activeCategory.value = targetId;

  if (contentWrapper.value) {
    contentWrapper.value.scrollTop = 0;
  }
}

/**
 * 右侧规则卡片点击事件
 */
function cardClick(data) {
  if (data.validFlag == false) {
    return ElMessage.info("开发中");
  }
  selectedCard.value = data;
  emit("card-click", data);
}

// 数据初始化 (Data Initialization)

/**
 * 获取左侧树形分类数据
 */
function getDataTree() {
  listAttCleanCat().then((response) => {
    processedData.value = [];
    const data = { id: "", name: "清洗规则", children: [] };
    data.children = proxy.handleTree(response.data, "id", "parentId");
    processedData.value.push(data);
  });
}

/**
 * 获取并处理所有规则数据
 */
async function fetchRulesByDimension() {
  loading.value = true;
  const res = await listAll({ type: "" });
  const list = res.data || [];

  if (props.type == "3") {
    const disabledCodes = ["029", "039"];
    const processedList = list.map((item) => {
      if (disabledCodes.includes(item.code)) {
        return { ...item, validFlag: false };
      }
      return item;
    });
    allRules.value = processedList.sort((a, b) => {
      return (b.validFlag === true) - (a.validFlag === true);
    });
  } else {
    allRules.value = list.sort((a, b) => {
      return (b.validFlag === true) - (a.validFlag === true);
    });
  }

  loading.value = false;
}

onMounted(() => {
  fetchRulesByDimension();
  getDataTree();
});
</script>

<style lang="scss" scoped>
@import "@/styles/common/ds-selector.scss";

// 弹窗内固定整体高度，左右两栏各自内部滚动；
// 这样 QtTree 的 wrap-height="100%" 才有确定的百分比基准（原实现为 .left-tree 写死 72vh）
.ds-selector {
  height: 72vh;
}

.ds-selector__sidebar {
  height: 100%;
}

// 左侧分类树节点图标（系统文件夹图标，与全局树保持一致）
.rule-tree-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  margin-right: 6px;
  flex: none;

  &__image {
    display: block;
    width: 18px;
    height: 18px;
    object-fit: contain;
  }
}

// ==========================================
// 右侧规则卡片（与 da/quality/qualityTask 规则选择器保持一致）
// ==========================================
.cards-wrapper {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--qt-space-5);
  align-items: start;
}

.card-item {
  width: 100%;
  box-sizing: border-box;
  display: flex;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.2s;

  &.selected {
    transform: translateY(-2px);
    border: 2px solid #409eff;
    box-shadow: 0 0 10px rgba(64, 158, 255, 0.3);
  }

  &:hover {
    transform: translateY(-2px);
  }
}

.rule-selector-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  height: 150px;
  min-height: 150px;
  padding: 10px;
  transition: all 0.2s;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);

  &:hover {
    box-shadow: 0 0 12px rgba(0, 0, 0, 0.2);
  }

  .card-title {
    width: 100%;
    margin-bottom: 5px;
    font-size: var(--qt-font-size-base);
    text-align: center;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    cursor: pointer;
  }

  .card-desc {
    padding: 0 5px;
    font-size: 12px;
    color: #666;
    text-align: center;
    word-break: break-word;
  }
}

.card-icon {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 6px;
  font-size: 45px;
  color: #409eff;
  cursor: pointer;

  &.is-disabled {
    color: #ccc;
    cursor: not-allowed;
  }
}

:deep(.el-card__body) {
  padding: 0 !important;
}
</style>
