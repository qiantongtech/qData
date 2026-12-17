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
  <el-dialog
    v-model="state.visible"
    :title="state.title"
    width="1000px"
    draggable
    destroy-on-close
    @close="closeDialog"
  >
    <qt-wrap
      :columns="tableStroe.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="tableStroe" ref="tableRef">
        <template #version="{ row }">{{ formatVersion(row.version) }}</template>
        <template #typeSlot="{ row }">
          <div class="flex-column flex-column-gap fz14" style="align-items: flex-start;">
            <div class="flex-center">
              <qt-dict-tag :options="dm_entity_type" :value="row.entityType" />
            </div>
            <div class="flex-center text-muted">
              <qt-dict-tag v-if="row.entityType == '1'" :options="dm_entity_obj_type" :value="row.objType" />
              <qt-dict-tag v-else-if="row.entityType == '2'" :options="dm_entity_business_type" :value="row.businessType" />
            </div>
          </div>
        </template>
      </qt-table>
    </qt-wrap>
    <template #footer>
      <div style="text-align: right;">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="closeDialog">确认</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="BusinessEntityVersionDialog">
import { reactive, ref, getCurrentInstance } from "vue";
import { getDmEntityLog } from "@/api/dm/entity/entityLog";
import { formatVersion } from "@/utils/anivia";

const { proxy } = getCurrentInstance();
const { dm_entity_type, dm_entity_obj_type, dm_entity_business_type } = proxy.useDict(
  "dm_entity_type",
  "dm_entity_obj_type",
  "dm_entity_business_type"
);

const tableRef = ref(null);

const state = reactive({
  visible: false,
  title: "业务实体版本",
  data: {}
});

const tableStroe = reactive({
  columns: [
    { label: "编号", prop: "id", width: 60, align: "center", sortable: true },
    { label: "版本号", prop: "version", width: 80, slot: "version" },
    { 
      label: "实体信息", 
      minWidth: 220, 
      align: "left",
      list: [
        { prop: "name" },
        { prop: "description", class: "text-muted" }
      ] 
    },
    { 
      label: "归属信息", 
      minWidth: 160, 
      align: "left",
      list: [
        { prop: "dataSectionName" },
        { prop: "themeDomainName" }
      ] 
    },
    { 
      label: "类型", 
      width: 120, 
      align: "left",
      slot: "typeSlot"
    },
    { 
      label: "操作人", 
      width: 140, 
      align: "left",
      list: [
        { prop: "createBy" },
        { prop: "ownerUserContactNumber" }
      ] 
    },
    { label: "版本生成时间", prop: "createTime", width: 160, sortable: true, date: true }
  ],
  func: function () {
    if (!state.data.id) return Promise.resolve({ data: { rows: [], total: 0 } });
    return getDmEntityLog(state.data.id).then((res) => {
      return {
        data: {
          rows: res.data || [],
          total: (res.data || []).length
        }
      };
    });
  },
});

const open = (config) => {
  Object.assign(state, config);
  state.title = "业务实体版本";
  state.visible = true;
};

const closeDialog = () => {
  state.visible = false;
};

defineExpose({
  open
});
</script>
