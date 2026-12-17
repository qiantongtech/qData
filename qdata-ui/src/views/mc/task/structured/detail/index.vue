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
  <div class="app-container" v-loading="store.loading">
    <div class="pagecont-top-wrap">
      <div class="infotop">
        <div class="infotop-title mb15 clearfixs">
          <div class="task-item">
            <div class="task-id">
              {{ getFormatValue(form.id) }}
            </div>
            <div class="task-name">
              {{ getFormatValue(form.name) }}
            </div>
            <div>
              <qt-dict-tag
                :options="toValue(dicts.mc_task_status)"
                :value="form.status"
              />
            </div>
          </div>
          <div class="btn-style">
            <el-button
              type="primary"
              plain
              @mousedown="(e) => e.preventDefault()"
              @click="router.back"
              class="back-button"
            >
              <qt-svg-icon iconClass="fhs" />{{ td("common.button.return") }}
            </el-button>
          </div>
        </div>

        <el-row :gutter="2">
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("mc.task.structured.sourceSystem") }}
              </div>
              <div class="infotop-row-value">
                {{ form?.sourceSystemName || "--" }}
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("mc.task.structured.personCharge") }}
              </div>
              <div class="infotop-row-value">{{ form.personChargeName }}</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("mc.task.structured.leaderPhone") }}
              </div>
              <div class="infotop-row-value">{{ form.leaderPhone }}</div>
            </div>
          </el-col>
          <el-col :span="24" style="margin: 2px 0">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("common.texts.description") }}
              </div>
              <div class="infotop-row-value">
                {{ form.description }}
              </div>
            </div>
          </el-col>

          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("mc.task.structured.lastExecuteTime") }}
              </div>
              <div class="infotop-row-value">{{ form.lastExecuteTime }}</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("mc.task.structured.nextExecuteTime") }}
              </div>
              <div class="infotop-row-value">{{ form.createTime }}</div>
            </div>
          </el-col>
          <el-col :span="24" style="margin: 2px 0 0">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("common.texts.remark") }}
              </div>
              <div class="infotop-row-value">{{ form.remark }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <div class="pagecont-bottom">
      <el-tabs v-model="store.tab">
        <el-tab-pane
          v-for="tab in tabData"
          :label="tab.label"
          :name="tab.key"
          :key="tab.key"
        />
      </el-tabs>

      <component
        v-if="!store.loading"
        :is="tabComponent[store.tab]"
        :detail="store.form"
      />
    </div>
  </div>
</template>

<script setup name="Detail">
import { useI18n } from "vue-i18n";

import { computed, getCurrentInstance, reactive, toValue } from "vue";

import { useRouter, useRoute } from "vue-router";

import { getTask, sourceSystemTree } from "@/api/mc/task/task";
import { getParentLabelPath } from "@/utils/anivia.js";
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
const tabData = [
  {
    key: "CollectInstance",
    label: td("mc.task.structured.collectInstanceTab"),
  },
  {
    key: "BaseInfo",
    label: td("mc.task.structured.baseInfoTab"),
  },
];
const tabComponent = {
  BaseInfo: defineAsyncComponent(() => import("./baseInfo.vue")),
  CollectInstance: defineAsyncComponent(() => import("./collectInstance.vue")),
};

const { proxy } = getCurrentInstance();
const dicts = proxy.useDict(
  "datasource_type",
  "mc_collect_scope",
  "mc_collect_mode",
  "mc_task_status"
);

const router = useRouter();
const route = useRoute();
if (!route.query.id) router.go(-1);

const store = reactive({
  loading: false,
  form: {},
  treeDomains: [],
  domains: [],
  tab: route.query.tab || "CollectInstance",
});

const form = computed(() => store.form);

// Get details
function getDetail() {
  store.loading = true;
  getTask(route.query.id).then((res) => {
    store.form = res.data;
    store.loading = false;
  });
}

// Get the source system path
const getDomainPath = computed(() => {
  return function (id) {
    let domainName = getParentLabelPath(store.treeDomains, id, {
      idKey: "id",
      labelKey: "name",
      childrenKey: "children",
    });
    const idx = domainName.indexOf("/");
    return idx == -1 ? domainName : domainName.slice(idx + 1);
  };
});

// Get source system list
function getSourceSystemTreeData() {
  sourceSystemTree().then((res) => {
    store.treeDomains = res.data;
  });
}

getSourceSystemTreeData();
getDetail();
</script>
