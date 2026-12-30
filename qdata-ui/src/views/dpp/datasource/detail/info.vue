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
  <div class="basicInfo">
    <QtDescriptionsInfo
      :column="2"
      :data="daDatasourceDetail"
      :items="items"
      :border="true"
    >
      <template #datasourceType="{ data }">
        <DatasourceTag :value="data.datasourceType" />
      </template>
      <template #validFlag="{ data }">
        <qt-dict-tag
          :options="toValue(dicts.sys_disable)"
          :value="data.validFlag ? '1' : '0'"
        />
      </template>
      <template #allowOperate="{ data }">
        {{ data.allowOperate === 1 ? "限制" : "不限制" }}
      </template>
      <template #useKerberos="{ data }">
        {{ data.useKerberos === 1 ? "是" : "否" }}
      </template>
      <template #kerberosConfig-realm="{ data }">
        {{ data.kerberosConfig?.realm }}
      </template>
      <template #kerberosConfig-kdc="{ data }">
        {{ data.kerberosConfig?.kdc }}
      </template>
      <template #kerberosConfig-clientPrincipal="{ data }">
        {{ data.kerberosConfig?.clientPrincipal }}
      </template>
      <template #kerberosConfig-keytabPath="{ data }">
        {{ data.kerberosConfig?.keytabPath }}
      </template>
      <template #kerberosConfig-principal="{ data }">
        {{ data.kerberosConfig?.principal }}
      </template>
      <template #useSSL="{ data }">
        {{ data.useSSL === 1 ? "是" : "否" }}
      </template>
      <template #sslConfig-trustCertificateKeyStoreUrl="{ data }">
        {{ data.sslConfig?.trustCertificateKeyStoreUrl }}
      </template>
      <template #sslConfig-trustCertificateKeyStorePassword="{ data }">
        {{ data.sslConfig?.trustCertificateKeyStorePassword ? "******" : "" }}
      </template>
      <template #sslConfig-trustStore="{ data }">
        {{ data.sslConfig?.trustStore }}
      </template>
      <template #sslConfig-trustStorePassword="{ data }">
        {{ data.sslConfig?.trustStorePassword ? "******" : "" }}
      </template>
      <template #sslConfig-sslFilesPath="{ data }">
        {{ data.sslConfig?.sslFilesPath }}
      </template>
      <template #sslConfig-sslKeystorePass="{ data }">
        {{ data.sslConfig?.sslKeystorePass ? "******" : "" }}
      </template>
    </QtDescriptionsInfo>
  </div>
</template>

<script setup name="DaDatasourceBasicInfo">
import { getCurrentInstance, toValue, computed } from "vue";
import DatasourceTag from "@/components/QtDatasource/Tag.vue";

const props = defineProps({
  daDatasourceDetail: {
    type: Object,
    default: () => ({}),
  },
});

const { proxy } = getCurrentInstance();
const dicts = proxy.useDict("sys_disable");

const items = computed(() => {
  const result = [
    // { label: "数据连接名称", key: "datasourceName" },
    // { label: "数据连接类型", slot: "datasourceType" },
  ];

  const data = props.daDatasourceDetail;

  // 非 OSS-ALIYUN 类型的数据源显示 IP 和端口
  if (data.datasourceType !== "OSS-ALIYUN") {
    // result.push({ label: "IP", key: "ip" }, { label: "端口号", key: "port" });
  }

  // Hive 类型的特殊字段
  if (data.datasourceType === "Hive") {
    result.push({ label: "Kerberos 认证", slot: "useKerberos", span: 2 });
    if (data.useKerberos === 1) {
      result.push(
        { label: "Kerberos 域", slot: "kerberosConfig-realm" },
        { label: "KDC 地址", slot: "kerberosConfig-kdc" },
        { label: "客户端 Principal", slot: "kerberosConfig-clientPrincipal" },
        { label: "Keytab 文件路径", slot: "kerberosConfig-keytabPath" },
        { label: "服务 Principal", slot: "kerberosConfig-principal", span: 2 }
      );
    }
  }

  // 非 Kafka、HDFS、OSS-ALIYUN，且不是 Hive+Kerberos 的情况显示账号
  const showUsername =
    data.datasourceType !== "Kafka" &&
    data.datasourceType !== "HDFS" &&
    data.datasourceType !== "OSS-ALIYUN" &&
    !(data.datasourceType === "Hive" && data.useKerberos === 1);

  if (showUsername) {
    result.push({ label: "账号", key: "username" });
  }

  // OSS-ALIYUN 类型的特殊字段
  if (data.datasourceType === "OSS-ALIYUN") {
    result.push(
      { label: "keyID", key: "keyId" },
      { label: "bucket", key: "bucket" },
      { label: "endpoint", key: "endpoint" },
      { label: "域名", key: "domain", span: 2 }
    );
  }

  // 数据库名称、模式名称、FE HTTP端口等条件性显示
  const showDbRelated =
    data.datasourceType !== "Kafka" &&
    data.datasourceType !== "HDFS" &&
    data.datasourceType !== "FTP" &&
    data.datasourceType !== "OSS-ALIYUN";

  if (showDbRelated) {
    if (data.datasourceType !== null) {
      result.push({ label: "数据库名称", key: "dbname" });
    }
    const oracleTypes = [
      "Oracle",
      "Oracle11",
      "Kingbase8",
      "MongoDB",
      "SQL_Server",
      "SQL_Server2008",
      "PostgreSQL",
      "DB2",
      "OSCAR",
      "HighGo",
    ];
    if (oracleTypes.includes(data.datasourceType)) {
      result.push({ label: ["Oracle", "Oracle11"].includes(data.datasourceType) ? "服务名" : "模式名称", key: "sid" });
    }
    if (["Doris", "StarRocks"].includes(data.datasourceType)) {
      result.push({ label: "FE HTTP端口", key: "feHttpPort" });
    }
  }

  // Kafka 或 HDFS 的配置参数
  if (data.datasourceType === "Kafka" || data.datasourceType === "HDFS") {
    result.push({ label: "配置参数", key: "config", span: 2 });
  }

  // SSL 认证配置
  const sslTypes = ["MySql", "DM8", "SQL_Server"];
  if (sslTypes.includes(data.datasourceType)) {
    result.push({ label: "SSL认证", slot: "useSSL", span: 2 });
    if (data.useSSL === 1) {
      if (data.datasourceType === "MySql") {
        result.push(
          {
            label: "信任证书路径",
            slot: "sslConfig-trustCertificateKeyStoreUrl",
          },
          {
            label: "信任证书密码",
            slot: "sslConfig-trustCertificateKeyStorePassword",
          }
        );
      }
      if (data.datasourceType === "SQL_Server") {
        result.push(
          { label: "信任证书路径", slot: "sslConfig-trustStore" },
          { label: "信任证书密码", slot: "sslConfig-trustStorePassword" }
        );
      }
      if (data.datasourceType === "DM8") {
        result.push(
          { label: "SSL目录", slot: "sslConfig-sslFilesPath" },
          { label: "SSL验证密码", slot: "sslConfig-sslKeystorePass" }
        );
      }
    }
  }

  // 限制操作、状态
  result.push(
    { label: "限制操作", slot: "allowOperate" }
    // { label: "状态", slot: "validFlag" }
  );

  // 描述
  // result.push({ label: "描述", key: "description", span: 2 });

  // 创建人、创建时间、更新人、更新时间
  result.push(
    // { label: "创建人", key: "createBy" },
    // { label: "创建时间", key: "createTime", type: "time" },
    { label: "更新人", key: "updateBy" }
    // { label: "更新时间", key: "updateTime", type: "time" }
  );

  return result;
});
</script>
