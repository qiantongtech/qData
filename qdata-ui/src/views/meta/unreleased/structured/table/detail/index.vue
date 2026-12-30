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
              {{ getFormatValue(form.tableName) }}
            </div>
            <div>
              <qt-dict-tag
                :options="toValue(dicts.meta_task_status)"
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
                {{ td("meta.unreleased.structured.table.detail.sourceSystem") }}
              </div>
              <div class="infotop-row-value">
                {{ form.sourceSystemName || "-" }}
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("meta.unreleased.structured.table.detail.dbType") }}
              </div>
              <div class="infotop-row-value">
                <qt-dict-tag
                  :options="toValue(dicts.datasource_type)"
                  :value="form.dbRespVO?.dbType"
                />
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("meta.unreleased.structured.table.detail.version") }}
              </div>
              <div class="infotop-row-value">
                {{ formatTableVersion(released ? form.finalVersion : form.version) }}
              </div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="2">
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("meta.unreleased.structured.table.detail.dbName") }}
              </div>
              <div class="infotop-row-value">
                {{ getFormatValue(form.dbName) }}
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">
                {{ td("meta.unreleased.structured.table.detail.tableComment") }}
              </div>
              <div class="infotop-row-value">
                {{ getFormatValue(form.tableComment) }}
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <div class="pagecont-bottom">
      <el-tabs v-model="store.tab" @tab-change="handleTabChange">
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
        @refresh-detail="refreshDetail"
        type="tab"
      />
    </div>
  </div>
</template>

<script setup name="DatabaseDetail">
import useDefaultLang from "@/composables/useDefaultLang";

import {
  computed,
  getCurrentInstance,
  nextTick,
  reactive,
  toValue,
  defineAsyncComponent,
} from "vue";

import { useRouter, useRoute } from "vue-router";

import { formatTableVersion } from "@/views/meta/tableColumns";
import { getMcTableLogFinalVersion } from "@/api/mc/tableLog/tableLog.js";
import { getTable } from "@/api/mc/unreleased/table";
import { listDomain } from "@/api/att/domain/domain.js";
import { getParentLabelPath } from "@/utils/anivia.js";

const { td } = useDefaultLang();
const tabData = [
  {
    key: "ColumnList",
    label: td("meta.unreleased.structured.table.detail.columnList"),
  },
  {
    key: "VersionManagement",
    label: td("meta.unreleased.structured.table.detail.versionManagement"),
  },
  {
    key: "BaseInfo",
    label: td("meta.unreleased.structured.table.detail.baseInfo"),
  },
];
const route = useRoute();
const released = route.path === "/dg/meta/comparison/detail";
const tabComponent = {
  BaseInfo: defineAsyncComponent(() => import("./baseInfo.vue")),
  ColumnList: released
    ? defineAsyncComponent(() => import("./ColumnListFinalVersion.vue"))
    : defineAsyncComponent(() => import("./columnList.vue")),
  VersionManagement: defineAsyncComponent(() =>
    import("./versionManagement.vue")
  ),
};

const { proxy } = getCurrentInstance();
const dicts = proxy.useDict(
  "datasource_type",
  "mc_collect_scope",
  "mc_collect_mode",
  "meta_task_status"
);

const router = useRouter();
if (!route.query.id) router.go(-1);

const store = reactive({
  loading: false,
  form: {},
  treeDomains: [],
  domains: [],
  tab: route.query.tab || "ColumnList",
  datasources: [],
});

const form = computed(() => store.form);

// Get business domain path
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

// Get business domain list
function getDomains() {
  return listDomain().then((res) => {
    store.domains = [...res.data];
    store.treeDomains.splice(0, store.treeDomains.length);
    const domains = {
      id: 0,
      code: 0,
      name: td('common.texts.topNode'),
      children: proxy.handleTree(res.data, "id", "parentId"),
    };
    store.treeDomains.push(domains);
    return res;
  });
}

// Get details
async function getDetail() {
  store.loading = true;
  // await getDomains();
  try {
    const res = await getTable(route.query.id);
    if (released) {
      const { data } = await getMcTableLogFinalVersion({ tableId: route.query.id });
      for (const key of ["techLeader", "businessLeader"]) {
        if (data[key] == null || String(data[key]) === String(res.data[key])) {
          data[key + "Phone"] ||= res.data[key + "Phone"];
        }
      }
      res.data = { ...res.data, ...data, id: data.tableId, columnCount: data.columnLogList.length };
    }
    const datasource = res.data?.dbRespVO?.datasource;
    if (datasource?.datasourceConfig) {
      datasource.datasourceConfig = JSON.parse(datasource.datasourceConfig);
    }
    res.data.username = datasource?.datasourceConfig?.username;
    store.form = res.data;
  } catch (error) {
    router.back();
    return;
  }
  store.loading = false;
}

function refreshDetail() {
  if (released) router.replace("/dg/meta/comparison");
  else getDetail();
}

// switch tab
function handleTabChange(tab) {
  router.push({
    query: {
      ...route.query,
      tab,
    },
  });
}

getDetail();
</script>

<style lang="scss" scoped>
.app-container {
  min-height: auto;
  --el-text-color-regular: inherit;
}
</style>
