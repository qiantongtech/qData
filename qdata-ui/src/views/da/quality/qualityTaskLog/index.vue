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
        <qt-wrap
          :table-ref="listTableRef"
          :columns="columns"
          v-model:show-search="showSearch"
        >
          <template #search>
            <qt-search-bar
              :params="queryParams"
              ref="queryRef"
              :config="{ form: { class: 'btn-style' } }"
              @query="handleQuery"
              @reset="resetQuery"
            >
              <template #fields>
                <el-form-item :label="td('da.qualityTaskLog.taskName')" prop="name">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.name"
                      :placeholder="td('da.qualityTaskLog.taskNamePlaceholder')"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item :label="td('da.qualityTaskLog.executionStatus')" prop="successFlag">
                    <el-select
                      v-model="queryParams.successFlag"
                      :placeholder="td('da.qualityTaskLog.executionStatusPlaceholder')"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in quality_log_success_flag"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>
              </template>
            </qt-search-bar>
          </template>
          <template #actions-data>

          </template>
          <qt-table
            :columns="columns"
            ref="listTableRef"
            stripe
            :data="DppQualityLogList"
            :default-sort="defaultSort"
            @sort-change="handleSortChange"
            :refresh="getList"
            :loading="loading"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :total="total"
            @pagination="getList"
          >
            <template #actions="scope">
                <el-button
                  link
                  type="primary"
                  icon="view"
                  @click="
                    routeTo('/dg/quality/qualityTaskLog/detail', {
                        ...scope.row,
                        info: true,
                    })
                    "
                  v-hasPermi="['dp:qualityLog:edit']"
                >{{ td('common.button.details') }}</el-button>
                <!-- <el-button link type="primary" style="padding-left: 14px" @click="sendMessage(scope.row)"
                    v-hasPermi="['dp:qualityLog:edit']" :disabled="scope.row.status == 1">
                    <qt-svg-icon iconClass="damessage" style="margin-right: 6px;" />Notification Handling
                </el-button> -->
            </template>
            <template #empty>
                <div class="empty-bg">
                    <span class="empty-bg-image" aria-hidden="true"></span>
                    <p>{{td('common.noData')}}</p>
                </div>
            </template>

            <template #dictSuccessFlag="{ row }">
              <qt-dict-tag :options="quality_log_success_flag" :value="row.successFlag" />
            </template>
          </qt-table>
        </qt-wrap>
    </div>
</template>

<script setup name="DppQualityLog">
import { listDppQualityLog, doSendMessage } from "@/api/da/quality/qualityTaskLog";

import { useRoute, useRouter } from "vue-router";

import { ref } from "vue";

import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const defaultSort = ref({ columnKey: 'start_time', order: 'desc' });
const { quality_log_success_flag } = proxy.useDict(

    'quality_log_success_flag'
);
const DppQualityLogList = ref([]);
// Column visibility information
const columns = computed(() => reactive([
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.id'),
    align: "center",
    prop: "id",
    width: 80,
    minWidth: 80,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.taskName'),
    align: "center",
    prop: "name",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.qualityScore'),
    align: "center",
    prop: "score",
    sortable: "custom",
    columnKey: "score",
    sortOrders: ['descending', 'ascending'],
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.problemData'),
    align: "center",
    prop: "problemData",
    showOverflowTooltip: { effect: 'light' },
    width: 300,
    formatter: formatTableCell,
    minWidth: 300,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.executionStatus'),
    align: "center",
    columnKey: "successFlag",
    slot: "dictSuccessFlag",
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.startTime'),
    align: "center",
    prop: "startTime",
    width: 160,
    sortable: "custom",
    columnKey: "start_time",
    sortOrders: ['descending', 'ascending'],
    showOverflowTooltip: { effect: 'light' },
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 160,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.endTime'),
    align: "center",
    prop: "endTime",
    width: 160,
    sortable: "custom",
    columnKey: "end_time",
    sortOrders: ['descending', 'ascending'],
    showOverflowTooltip: { effect: 'light' },
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 160,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 240,
    slot: "actions",
    minWidth: 240,
  }
]));
const loading = ref(false);
const showSearch = ref(true);
const total = ref(0);
const router = useRouter();
const data = reactive({
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        successFlag: null,
        startTime: null,
        endTime: null,
        qualityId: null,
        score: null,
        problemData: null,
        createTime: null,
    },

});

const { queryParams, } = toRefs(data);

/** Sort trigger event */
function handleSortChange({ column, prop, order }) {
    queryParams.value.orderByColumn = column?.columnKey || prop;
    queryParams.value.isAsc = column.order;
    getList();
}

/** Query data quality log list */
function getList() {
    loading.value = true;
    listDppQualityLog(queryParams.value).then(response => {
        DppQualityLogList.value = response.data.rows;
        total.value = response.data.total;
        loading.value = false;
    });
}
/** Search button operation */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}
/** Reset button operation */
function resetQuery() {
    proxy.resetForm("queryRef");
    handleQuery();
}
function routeTo(link, row) {
    if (link !== "" && link.indexOf("http") !== -1) {
        window.location.href = link;
        return
    }
    if (link !== "") {
        if (link === router.currentRoute.value.path) {
            window.location.reload();
        } else {
            router.push({
                path: link,
                query: {
                    id: row.id,
                    score: row.score

                }
            });
        }
    }
}

async function sendMessage(row) {
    if (!row?.id) {
        proxy.$modal.msgWarning(td('da.qualityTaskLog.invalidTaskId'));
        return;
    }
    const res = await doSendMessage(row.id);
    if (Number(res?.code) === 200) {
        proxy.$modal.msgSuccess(td('da.qualityTaskLog.sendSuccess'));
    } else {
        proxy.$modal.msgWarning(res?.msg || td('da.qualityTaskLog.sendFailed'));
    }
}

getList();

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}
</script>
