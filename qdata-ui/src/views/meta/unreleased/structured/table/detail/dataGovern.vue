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
  <div class="container">
    <qt-wrap
      :columns="tableStroe.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="tableStroe" ref="tableRef">
        <template #handle="{ row }">
          <el-button
            link
            type="primary"
            icon="view"
            :disabled="!row.dataElemId"
            @click="handleDataElemClick(row)"
          >
            {{ td("meta.unreleased.structured.table.detail.viewDataElem") }}
          </el-button>

          <el-button
            link
            type="primary"
            icon="view"
            @click="handleSensitiveLevelClick(row)"
            :disabled="!row.safetyLevelId"
          >
            {{
              td("meta.unreleased.structured.table.detail.viewSensitiveLevel")
            }}
          </el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog
      :title="
        td('meta.unreleased.structured.table.detail.sensitiveLevelDetail')
      "
      v-model="dialog.open"
      width="800px"
      draggable
    >
      <el-form label-width="100px" class="column-form" :label-position="labelPosition">
        <el-form-item :label="td('common.texts.number')" prop="id" :label-position="labelPosition">
          <div class="form-readonly">
            {{ getFormatValue(dialog.form.id) }}
          </div>
        </el-form-item>
        <el-form-item
          :label="td('meta.unreleased.structured.table.detail.levelName')"
          prop="sensitiveLevel"
         :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ getFormatValue(dialog.form.sensitiveLevel) }}
          </div>
        </el-form-item>
        <el-form-item
          :label="td('meta.unreleased.structured.table.detail.replaceRule')"
          prop="sensitiveRule"
         :label-position="labelPosition"
        >
          <qt-dict-tag
            :options="toValue(dicts.da_sensitive_level_rule)"
            :value="dialog.form.sensitiveRule"
          />
        </el-form-item>
        <el-form-item :label="td('common.texts.status')" prop="onlineFlag" :label-position="labelPosition">
          <qt-dict-tag
            :options="toValue(dicts.da_sensitive_status)"
            :value="dialog.form.onlineFlag"
          />
        </el-form-item>
        <el-form-item
          :label="td('meta.unreleased.structured.table.detail.startCharLoc')"
          prop="startCharLoc"
         :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ getFormatValue(dialog.form.startCharLoc) }}
          </div>
        </el-form-item>
        <el-form-item
          :label="td('meta.unreleased.structured.table.detail.endCharLoc')"
          prop="endCharLoc"
         :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ getFormatValue(dialog.form.endCharLoc) }}
          </div>
        </el-form-item>
        <el-form-item
          :label="td('meta.unreleased.structured.table.detail.replaceContent')"
          prop="maskCharacter"
         :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ getFormatValue(dialog.form.maskCharacter) }}
          </div>
        </el-form-item>
        <el-form-item
          :label="td('common.texts.description')"
          prop="description"
          :label-position="labelPosition"
          class="row-full"
        >
          <div class="form-readonly textarea">
            {{ getFormatValue(dialog.form.description) }}
          </div>
        </el-form-item>
        <el-form-item
          :label="td('common.texts.remark')"
          prop="remark"
          :label-position="labelPosition"
          class="row-full"
        >
          <div class="form-readonly textarea">
            {{ getFormatValue(dialog.form.remark) }}
          </div>
        </el-form-item>
        <el-form-item :label="td('common.texts.createdBy')" prop="createBy" :label-position="labelPosition">
          <div class="form-readonly">
            {{ getFormatValue(dialog.form.createBy) }}
          </div>
        </el-form-item>
        <el-form-item :label="td('common.texts.createdTime')" prop="createTime" :label-position="labelPosition">
          <div class="form-readonly">
            {{
              getFormatValue(
                parseTime(dialog.form.createTime, "{y}-{m}-{d} {h}:{i}")
              )
            }}
          </div>
        </el-form-item>
        <el-form-item :label="td('common.texts.updatedBy')" prop="updateBy" :label-position="labelPosition">
          <div class="form-readonly">
            {{ getFormatValue(dialog.form.updateBy) }}
          </div>
        </el-form-item>
        <el-form-item :label="td('common.texts.updatedTime')" prop="updateTime" :label-position="labelPosition">
          <div class="form-readonly">
            {{
              getFormatValue(
                parseTime(dialog.form.updateTime, "{y}-{m}-{d} {h}:{i}")
              )
            }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="default" @click="dialog.open = false">{{
            td("common.button.close")
          }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DataGovern">
import useDefaultLang from "@/composables/useDefaultLang";

import { reactive, ref, toValue, getCurrentInstance } from "vue";

import { listColumn } from "@/api/mc/unreleased/column.js";

import { useRouter } from "vue-router";

import { listDgSensitiveLevel } from "@/api/dg/compliance/sensitiveLevel";
// import { getDgDataElemList } from "@/api/dg/standard/dataElem.js";
import { getDgSensitiveLevel } from "@/api/dg/compliance/sensitiveLevel";

const { td } = useDefaultLang();
const BASE_URL = "/meta/unreleased/structured/column";

const props = defineProps({
  detail: {
    type: Object,
    required: true,
  },
});

const router = useRouter();

const { proxy } = getCurrentInstance();
const dicts = proxy.useDict("da_sensitive_level_rule", "da_sensitive_status");

const store = reactive({});

const dialog = reactive({
  open: false,
  form: {},
});

const tableRef = ref();
const tableStroe = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onRowDblclick: handleDetailClick,
    },
  },
  columns: [
    {
      label: td("common.texts.number"),
      prop: "id",
      sortable: true,
      width: 70,
    },
    {
      label: td("meta.unreleased.structured.table.detail.columnName"),
      prop: "columnName",
      showOverflowTooltip: {
        effect: "light",
      },
      minWidth: 140,
      link: {
        external: handleDetailClick,
      },
    },
    {
      label: td("meta.unreleased.structured.table.detail.columnComment"),
      prop: "columnComment",
      showOverflowTooltip: {
        effect: "light",
      },
      minWidth: 140,
    },

    {
      label: td("meta.unreleased.structured.table.detail.dataElem"),
      prop: "dataElemName",
      width: 110,
    },
    {
      label: td("meta.unreleased.structured.table.detail.columnType"),
      prop: "columnType",
      width: 110,
      dict: "column_type",
    },
    {
      label: td("meta.unreleased.structured.table.detail.columnLength"),
      prop: "columnLength",
      width: 100,
      sortable: true,
    },
    {
      label: td("meta.unreleased.structured.table.detail.nullableFlag"),
      prop: "nullableFlag",
      width: 90,
      dict: "table_yes_no",
    },
    {
      label: td("common.texts.updatedBy"),
      prop: "updateBy",
      width: 120,
    },
    {
      label: td("common.texts.updatedTime"),
      prop: "updateTime",
      sortable: true,
      width: 160,
      date: true,
    },
    {
      label: td("common.texts.createdBy"),
      prop: "createBy",
      width: 120,
    },
    {
      label: td("common.texts.createdTime"),
      prop: "createTime",
      sortable: true,
      width: 160,
      date: true,
    },
    {
      label: td("common.texts.operation"),
      width: 280,
      fixed: "right",
      slot: "handle",
    },
  ],
  func: listColumn,
  params: {
    tableId: props.detail.id,
    dataType: 1,
  },
});

// Get security level
function getSensitiveLevel() {
  listDgSensitiveLevel({ pageSize: 1000 }).then((res) => {
    store.sensitiveLevels = res.data.rows;
  });
}

// // Get standard data elements
// function getDataElem() {
//   getDgDataElemList().then((res) => {
//     store.dataElemList = res.data;
//   });
// }

// Details
function handleDetailClick(row) {
  router.push({
    path: BASE_URL + "/detail",
    query: {
      id: row.id,
    },
  });
}

// View standard data elements
function handleDataElemClick(row) {
  router.push({
    path: "/dm/dataElem/column",
    query: {
      id: row.dataElemId,
    },
  });
}

// View security level
function handleSensitiveLevelClick(row) {
  dialog.open = true;
  getDgSensitiveLevel(row.safetyLevelId).then((res) => {
    dialog.form = res.data;
  });
}

getSensitiveLevel();
</script>
