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
  <div class="base-info">
    <el-descriptions :column="2" border>
      <el-descriptions-item
        v-for="item in fields"
        :key="item.key"
        :label="item.label"
        :span="item.span || 1"
        label-class-name="label-column"
      >
        <div class="data-column">
          <template v-if="item.key === 'collectionScope'">
            <el-tooltip :content="collectionScopeText" placement="top">
              <span class="ellipsis">{{ collectionScopeText }}</span>
            </el-tooltip>
          </template>
          <template v-else>
            <qt-dict-tag
              v-if="item.dict"
              :options="toValue(item.dict)"
              :value="infos[item.key]"
            />
            <span v-else>{{ getFormatValue(infos[item.key]) }}</span>
          </template>
        </div>
      </el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup name="SynchronizeTaskBaseInfo">
import { computed, getCurrentInstance, toValue } from "vue";

import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const dicts = proxy.useDict(
  "datasource_type",
  "mc_collect_scope",
  "mc_collect_mode"
);

const fields = [
  { key: "datasourceName", label: td("mc.task.structured.datasourceName") },
  {
    key: "dbType",
    label: td("mc.task.structured.dbType"),
    dict: dicts.datasource_type,
  },
  { key: "ip", label: td("mc.task.structured.ip") },
  { key: "port", label: td("mc.task.structured.port") },
  { key: "username", label: td("mc.task.structured.username") },
  { key: "cronExpression", label: td("mc.task.structured.cronExpression") },
  {
    key: "collectionScope",
    label: td("mc.task.structured.collectionScope"),
    span: 2,
  },
  { key: "updateBy", label: td("common.texts.updatedBy") },
  { key: "updateTime", label: td("common.texts.updatedTime") },
  { key: "createBy", label: td("common.texts.createdBy") },
  { key: "createTime", label: td("common.texts.createdTime") },
];

const props = defineProps({
  detail: {
    type: Object,
    required: true,
  },
});

const infos = computed(() => {
  const { datasourceDO } = props.detail;
  const datasourceConfig = datasourceDO?.datasourceConfig
    ? JSON.parse(datasourceDO?.datasourceConfig)
    : {};
  return {
    ...props.detail,
    datasourceName: datasourceDO?.datasourceName,
    ip: datasourceDO?.ip,
    port: datasourceDO?.port,
    username: datasourceConfig.username,
  };
});

const collectionScopeText = computed(() => {
  const list = props.detail?.scopeSaveReqVOS || [];
  return list
    .map((i) => (i.schemaName ? `${i.dbName}.${i.schemaName}` : i.dbName))
    .join(", ");
});
</script>

<style lang="scss" scoped>
:deep(.label-column) {
  width: 200px;
  font-weight: var(--qt-font-weight-medium) !important;
}
.ellipsis {
  display: inline-block;
  max-width: 100%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
