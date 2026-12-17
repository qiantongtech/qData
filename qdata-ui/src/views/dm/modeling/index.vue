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
  <div class="app-container modeling-page">
    <!-- 顶部简介 -->
    <div class="modeling-preview__intro">
        <span class="modeling-preview__intro-title">构建统一规范的数据模型体系</span>
        <span class="modeling-preview__intro-desc"
          >贯通模型规划、分层建设、指标标准与发布应用，持续沉淀可复用的数据资产</span
        >
      </div>

      <!-- 统计卡片 -->
      <el-row :gutter="15">
        <el-col
          v-for="card in summaryCards"
          :key="card.title"
          :xs="12"
          :sm="8"
          :md="4"
          :lg="4"
          :xl="4"
        >
          <summaryCard
            :title="card.title"
            :value="card.value"
            :unit="card.unit"
            :icon="getModelingIcon(card.icon)"
            :change="card.change"
            :trend="card.trend"
          />
        </el-col>
      </el-row>

      <!-- 中间流程 -->
      <el-row :gutter="15">
        <el-col :xs="24" :sm="24" :md="24" :lg="15" :xl="15" class="modeling-page__col-process">
          <processFlow
            :steps="processSteps.map(step => ({ ...step, icon: getProcessIcon(step.icon) }))"
            :principles="processPrinciples.map(p => ({ ...p, icon: getProcessIcon(p.icon) }))"
          />
        </el-col>
        <el-col :xs="24" :sm="24" :md="24" :lg="9" :xl="9" class="modeling-page__col-support">
          <modelingSupport />
        </el-col>
      </el-row>

      <!-- 底部分布与动态 -->
      <el-row :gutter="15">
        <el-col
          v-for="group in distributionGroups"
          :key="group.title"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="9"
          :xl="9"
        >
          <distributionCard
            :title="group.title"
            :total="group.total"
            :items="group.items"
          />
        </el-col>
        <el-col :xs="24" :sm="24" :md="8" :lg="6" :xl="6">
          <div class="recent-activity">
            <div class="recent-activity__header">
              <span class="recent-activity__title">最近动态</span>
              <!-- <el-link
                class="recent-activity__more"
                type="primary"
                :underline="false"
              >
                查看更多
              </el-link> -->
            </div>
            <div class="recent-activity__body">
              <template v-if="recentActivities && recentActivities.length > 0">
                <div
                  v-for="(item, index) in recentActivities"
                  :key="index"
                  class="recent-activity__item"
                  :style="{ cursor: item.operationType === '3' ? 'default' : 'pointer' }"
                  @click="handleActivityClick(item)"
                >
                  <template v-if="bizConfigMap[item.bizType]?.type === 'svg'">
                    <qt-svg-icon :icon-class="bizConfigMap[item.bizType].name" class="recent-activity__icon" />
                  </template>
                  <img v-else
                    class="recent-activity__icon"
                    :src="getActivityIcon(item)"
                    alt=""
                  />
                  <div class="recent-activity__name" :title="item.title">
                    {{ item.title }}
                  </div>
                  <div class="recent-activity__time">{{ item.time }}</div>
                </div>
              </template>
              <div class="emptyBg recent-activity__empty" v-else>
                <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="暂无动态" />
                <span>暂无动态</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </template>

<script setup>
/**
 * 数据建模概览页面
 * 展示建模体系简介、统计指标、建模流程规范、模型分布情况及最近动态
 */
import { reactive, ref, onMounted, computed, getCurrentInstance } from "vue";
import { useRouter } from "vue-router";
import { getModelingSummary, getPhysicalTableDistribution, getLayerDistribution, getRecentActivity } from "@/api/dm/modeling";
import { timeAgo } from "@/utils/time";
import derivedMetricIcon from '@/assets/modules/dm/icons/metric/derived-metric.svg';
import { getTableTypeIconPath } from "@/utils/dm/utils";
import distributionCard from "./components/distributionCard.vue";
import processFlow from "./components/processFlow.vue";
import summaryCard from "./components/summaryCard.vue";
import modelingSupport from "./components/modelingSupport.vue";

const { proxy } = getCurrentInstance();
const router = useRouter();
const { dm_recent_activity_biz_type } = proxy.useDict("dm_recent_activity_biz_type");

/**
 * 获取建模图标
 * @param {string} name 图标文件名
 * @returns {string} 图标 URL
 */
const getModelingIcon = (name) => {
  return new URL(`../../../assets/modules/dm/icons/modeling/${name}`, import.meta.url).href;
};

/**
 * 获取流程图标
 * @param {string} name 图标文件名
 * @returns {string} 图标 URL
 */
const getProcessIcon = (name) => {
  return /\.svg$/i.test(name)
    ? new URL(`../../../assets/modules/dm/icons/modeling/processFlow/${name}`, import.meta.url).href
    : new URL(`../../../assets/modules/dm/images/modeling/processFlow/${name}`, import.meta.url).href;
};

/**
 * 获取首页图标
 * @param {string} name 图标文件名
 * @returns {string} 图标 URL
 */
const getHomeIcon = (name) => {
  return /\.svg$/i.test(name)
    ? new URL(`../../../assets/modules/sys/icons/index/home/${name}`, import.meta.url).href
    : new URL(`../../../assets/modules/sys/images/index/home/${name}`, import.meta.url).href;
};

/**
 * 获取业务限定/原子指标等通用图标
 */
const getMetricIcon = (icon, defaultName = "biz-condition.svg", folder = "metric") => {
  if (icon) {
    return import.meta.env.VITE_APP_BASE_API + icon;
  }
  return new URL(`../../../assets/modules/dm/icons/${folder}/${defaultName}`, import.meta.url).href;
};

// 业务类型统一配置 (图标与详情路由)
const bizConfigMap = {
  '2': { type: 'model', name: 'DIM', route: '/dm/model/dimensionModel/detail' },
  '3': { type: 'model', name: 'DWD', route: '/dm/model/fact/detail' },
  '4': { type: 'model', name: 'DWS', route: '/dm/model/summaryLogicTable/detail' },
  '6': { type: 'svg', name: 'atomic-metric', route: '/dm/metricAtomic/detail' },
  '7': { type: 'metric', name: 'derived-metric.svg', route: '/dm/metric/derived/detail' },
  '8': { type: 'metric', name: 'biz-condition.svg', route: '/dm/metric/bizCondition/detail' },
  '9': { type: 'model', name: 'DIM', route: '/dm/model/logicTable/detail' } // 逻辑模型发布暂借用DIM，可根据需要调整
};

// 概览统计卡片数据
const summaryCards = reactive([
  {
    key: "dataSection",
    title: "数据板块",
    value: "0",
    change: "0%",
    trend: "up",
    unit: "个",
    icon: "support/data_sector.svg",
  },
  {
    key: "themeDomain",
    title: "主题域",
    value: "0",
    change: "0%",
    trend: "up",
    unit: "个",
    icon: "support/subject_domain.svg",
  },
  {
    key: "conceptModel",
    title: "概念模型",
    value: "0",
    change: "0%",
    unit: "个",
    trend: "down",
    icon: "support/conceptual_model.svg",
  },
  {
    key: "logicalModel",
    title: "逻辑模型",
    value: "0",
    change: "0%",
    trend: "up",
    unit: "个",
    icon: "support/logical_model.svg",
  },
  {
    key: "metricModel",
    title: "指标模型",
    value: "0",
    change: "0%",
    trend: "down",
    unit: "个",
    icon: "support/indicator_model.svg",
  },
  {
    key: "publishedModel",
    title: "已发布模型",
    value: "0",
    change: "0%",
    trend: "up",
    unit: "个",
    icon: "support/published_model.svg",
  },
]);

/**
 * 获取统计数据并更新状态
 * 并行调用概览、物理表分布和分层分布接口
 */
const getSummary = async () => {
  try {
    const [{ data: summaryData }, { data: physicalData }, { data: layerData }] = await Promise.all([
      getModelingSummary(),
      getPhysicalTableDistribution(),
      getLayerDistribution()
    ]);

    // 更新顶部 6 个概览统计卡片数据
    if (summaryData) {
      summaryCards.forEach((card) => {
        const metric = summaryData[card.key];
        if (metric) {
          card.value = metric.count?.toString() || "0";
          card.change = metric.changeRate !== null ? `${metric.changeRate}%` : "0%";
          card.trend = metric.trend || "flat";
        }
      });
    }

    // 更新模型发布到物理表分布数据
    if (physicalData) {
      const physicalGroup = distributionGroups.find(g => g.title === "模型发布到物理表分布");
      if (physicalGroup) {
        physicalGroup.total = physicalData.total || 0;
        physicalGroup.items = (physicalData.items || []).map(item => ({
          label: item.name,
          value: `${item.count}（${item.percentage}%）`,
          percentage: item.percentage
        }));
      }
    }

    // 更新模型分层分布数据
    if (layerData) {
      const layerGroup = distributionGroups.find(g => g.title === "模型分层分布");
      if (layerGroup) {
        layerGroup.total = layerData.total || 0;
        layerGroup.items = (layerData.items || []).map(item => ({
          label: `${item.name} / ${item.code}`,
          value: `${item.count}（${item.percentage}%）`,
          percentage: item.percentage
        }));
      }
    }
  } catch (error) {
    console.error("获取建模统计数据失败:", error);
  }
};

/**
 * 获取最近动态数据
 */
const getActivities = async () => {
  try {
    const { data } = await getRecentActivity({ limit: 8 });
    if (data) {
      recentActivities.value = data.map(item => {
        const dictMatch = dm_recent_activity_biz_type.value?.find(d => d.value == item.bizType);
        return {
          ...item,
          title: item.description,
          time: timeAgo(item.createTime),
          bizTypeName: dictMatch ? dictMatch.label : ''
        };
      });
    }
  } catch (error) {
    console.error("获取最近动态数据失败:", error);
  }
};

/**
 * 动态图片获取
 */
const getActivityIcon = (item) => {
  if (!item.bizType) return getHomeIcon('new2.png');
  
  const config = bizConfigMap[item.bizType];
  if (!config) return getHomeIcon('new2.png');

  if (config.type === 'model') {
    // 调用 utils.js 的 getTableTypeIconPath 返回统一的模型图标
    return getTableTypeIconPath(config.name); 
  } else if (config.type === 'metric') {
    // 派生指标使用静态图标
    if (config.name === 'derived-metric.svg') {
      return derivedMetricIcon;
    }
    // 业务限定使用与 bizCondition 列表页相同的 getIcon 逻辑
    return getMetricIcon(item.modelIcon, config.name);
  }

  return getHomeIcon('new2.png');
};

/**
 * 最近动态点击跳转
 */
const handleActivityClick = (item) => {
  if (item.operationType === '3') return;
  if (!item.bizId || !item.bizType) return;
  const config = bizConfigMap[item.bizType];
  
  if (config && config.route) {
    router.push({ path: config.route, query: { id: item.bizId } });
  } else {
    console.warn('未匹配到对应的详情路由', item);
  }
};

onMounted(() => {
  getSummary();
  getActivities();
});

// 建模规范主流程数据：定义各个步骤的名称、包含的子项及图标
const processSteps = reactive([
  {
    title: "业务规划",
    items: ["数据板块 / 主题域", "业务对象 / 维度项"],
    icon: "step1.png",
  },
  {
    title: "数仓分层",
    items: ["ODS / DIM / DWD", "DWS / ADS", "命名规范"],
    icon: "step2.png",
  },
  {
    title: "逻辑建模",
    items: ["逻辑表 / 事实表", "汇总 / ADS", "逻辑规范"],
    icon: "step3.png",
  },
  {
    title: "指标与标准",
    items: ["原子指标 / 派生指标", "定义 / 关联", "数据标准/数据元/代码表"],
    icon: "step4.png",
  },
  {
    title: "发布与落地",
    items: ["模型发布 / 权限管理", "数据同步 / 物理化", "下游引用"],
    icon: "step5.png",
  },
]);

// 建模核心原则：展示统一化管理的五个维度
const processPrinciples = reactive([
  { label: "统一业务语言", icon: "principle1.svg" },
  { label: "统一模型结构", icon: "principle2.svg" },
  { label: "统一指标口径", icon: "principle3.svg" },
  { label: "统一标准规范", icon: "principle4.svg" },
  { label: "统一发布落地", icon: "principle5.svg" },
]);

// 模型分布统计数据：包括分层分布和物理表分布
const distributionGroups = reactive([
  {
    title: "模型分层分布",
    total: 0,
    items: [
      { label: "操作数据层 / ODS", value: "0（0%）", percentage: 0 },
      { label: "公共维度层 / DIM", value: "0（0%）", percentage: 0 },
      { label: "明细数据层 / DWD", value: "0（0%）", percentage: 0 },
      { label: "汇总数据层 / DWS", value: "0（0%）", percentage: 0 },
      { label: "数据应用层 / ADS", value: "0（0%）", percentage: 0 },
    ],
  },
   {
    title: "模型发布到物理表分布",
    total: 0,
    items: [
      { label: "DWD表", value: "0（0%）", percentage: 0 },
      { label: "DWS表", value: "0（0%）", percentage: 0 },
      { label: "DIM表", value: "0（0%）", percentage: 0 },
      { label: "ADS表", value: "0（0%）", percentage: 0 },
      { label: "ODS表", value: "0（0%）", percentage: 0 },
    ],
  },
]);

// 最近动态列表：展示建模相关的最新操作记录
const recentActivities = ref([]);

defineOptions({
  name: "ModelingIndex",
});
</script>

<style lang="scss">
// 引入页面样式文件，包含布局与组件样式
@import "./components/index.scss";
</style>
