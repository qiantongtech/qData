/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

import { ElMessageBox } from "element-plus";
import { etlComponetVerify } from "@/api/dpp/task/etlTask.js";

// 后端组件枚举名 -> 后端接口需要的 componentType。
// 如果组件或节点数据里已经有 HDFS_READER、API_READER 这类稳定枚举名，就走这张表。
export const ETL_COMPONENT_TYPE_MAP = Object.freeze({
  DB_READER: "1",
  EXCEL_READER: "2",
  KAFKA_READER: "3",
  CSV_READER: "4",
  HIVE_READER: "5",
  HDFS_READER: "6",
  API_READER: "7",
  MONGODB_READER: "8",
  REDIS_READER: "9",
  RABBITMQ_READER: "10",
  ROCKETMQ_READER: "11",
  FTP_READER: "FTP_READER",
  TDENGINE_READER: "TDENGINE_READER",
  WEBSERVICE_READER: "WEBSERVICE_READER",
  ODPS_READER: "ODPS_READER",
  STRING_REPLACE: "21",
  SELECT_FIELDS: "22",
  SET_FIELD_VALUE: "23",
  SPARK_CLEAN: "31",
  FIELD_MERGING: "32",
  FIELD_REPLACEMENT: "33",
  SORT_RECORD: "34",
  FIELD_SPLIT: "35",
  TRANSITION1: "36",
  TRANSITION2: "37",
  TRANSITION3: "38",
  FIELD_DERIVATION: "39",
  DATA_DEDUPLICATION: "40",
  ADD_SEQUENCE: "41",
  PIVOT: "42",
  UNPIVOT: "43",
  FIELD_ENCRYPTION: "44",
  FIELD_DECRYPTION: "45",
  FIELD_CALCULATOR: "46",
  VALUE_MAP: "47",
  ADD_CONSTANT: "48",
  VALUE_RANGE: "49",
  STRING_OPERATION: "50",
  JOIN: "60",
  JAVA_SCRIPT: "JAVA_SCRIPT",
  SQL_DEV: "51",
  PROCEDURE_DEV: "52",
  SPARK_SQL_DEV: "53",
  SHELL_DEV: "54",
  FLINK_DEV: "55",
  SUB_PROCESS: "71",
  DB_WRITER: "91",
  HIVE_WRITER: "92",
  HDFS_WRITER: "93",
  MONGODB_WRITER: "94",
  REDIS_WRITER: "95",
  RABBITMQ_WRITER: "96",
  ROCKETMQ_WRITER: "ROCKETMQ_WRITER",
  KAFKA_WRITER: "KAFKA_WRITER",
  FTP_WRITER: "FTP_WRITER",
  ODPS_WRITER: "ODPS_WRITER",
  ALL_DB_SYNC: "ALL_DB_SYNC",
  SUB_TASK: "SUB_TASK",
  CONDITION_DISTRIBUTE: "CONDITION_DISTRIBUTE",
  HTTP: "999",
});

// 组件表单里很多地方目前只有中文 typeName/name，没有枚举名。
// 这张表用于兜底：verifyEtlComponent(form.value) 会用中文名称反推出 componentType，
// 这样每个组件保存时不用手动传 componentKey/componentType。
const ETL_COMPONENT_NAME_TYPE_MAP = Object.freeze({
  数据库输入: "1",
  表输入组件: "1",
  Excel输入: "2",
  Excel输入组件: "2",
  Excel文件输入组件: "2",
  Kafka输入: "3",
  Kafka输入组件: "3",
  csv输入: "4",
  CSV输入组件: "4",
  Hive输入: "5",
  Hive输入组件: "5",
  HDFS输入: "6",
  HDFS输入组件: "6",
  API输入: "7",
  API输入组件: "7",
  MONGODB输入: "8",
  MONGODB输入组件: "8",
  Redis输入: "9",
  Redis输入组件: "9",
  RabbitMQ输入: "10",
  RabbitMQ输入组件: "10",
  RocketMQ输入: "11",
  RocketMQ输入组件: "11",
  FTP输入: "FTP_READER",
  FTP输入组件: "FTP_READER",
  TDengine输入: "TDENGINE_READER",
  TDengine输入组件: "TDENGINE_READER",
  WebService输入: "WEBSERVICE_READER",
  WebService输入组件: "WEBSERVICE_READER",
  ODPS输入: "ODPS_READER",
  字符串替换: "21",
  字段选择: "22",
  设置字段值: "23",
  SPARK清洗: "31",
  字段合并: "32",
  字段替换: "33",
  排序记录: "34",
  字段拆分: "35",
  转换1: "36",
  转换2: "37",
  转换3: "38",
  字段派生器: "39",
  数据去重: "40",
  ID生成器: "41",
  行转列: "42",
  列转行: "43",
  字段加密: "44",
  字段解密: "45",
  字段计算器: "46",
  值映射: "47",
  增加常量: "48",
  数值范围: "49",
  字符串操作: "50",
  Join组件: "60",
  java脚本: "JAVA_SCRIPT",
  SQL开发: "51",
  存储过程开发: "52",
  SparkSql开发: "53",
  SHELL开发: "54",
  FLINE开发: "55",
  子任务: "71",
  数据库输出: "91",
  表输出组件: "91",
  Hive输出: "92",
  Hive输出组件: "92",
  HDFS输出: "93",
  HDFS输出组件: "93",
  MONGODB输出: "94",
  MONGODB输出组件: "94",
  Redis输出: "95",
  Redis输出组件: "95",
  RabbitMQ输出: "96",
  RabbitMQ输出组件: "96",
  RocketMQ输出: "ROCKETMQ_WRITER",
  RocketMQ输出组件: "ROCKETMQ_WRITER",
  Kafka输出: "KAFKA_WRITER",
  Kafka输出组件: "KAFKA_WRITER",
  FTP输出: "FTP_WRITER",
  FTP输出组件: "FTP_WRITER",
  ODPS输出: "ODPS_WRITER",
  整库同步: "ALL_DB_SYNC",
  条件分发: "CONDITION_DISTRIBUTE",
  HTTP: "999",
});

// MessageBox 使用 HTML 逐行展示错误信息，这里先转义后端返回文本，
// 避免特殊字符破坏弹框结构。
const escapeHtml = (text) => {
  return String(text ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
};

const ensureVerifyErrorMessageBoxStyle = () => {
  const styleId = "etl-verify-error-message-box-style";
  if (document.getElementById(styleId)) {
    return;
  }
  const style = document.createElement("style");
  style.id = styleId;
  style.textContent = `
    .etl-verify-error-message-box .el-message-box__message {
      text-align: left;
    }
    .etl-verify-error-message-box__content {
      display: flex;
      align-items: flex-start;
      gap: 8px;
    }
    .etl-verify-error-message-box__icon {
      flex-shrink: 0;
      width: 16px;
      height: 16px;
      margin-top: 3px;
      border-radius: 50%;
      background: #e6a23c;
      color: var(--qt-text-inverse);
      font-size: 12px;
      font-weight: 700;
      line-height: 16px;
      text-align: center;
      font-family: Arial, sans-serif;
    }
    .etl-verify-error-message-box__list {
      flex: 1;
      min-width: 0;
    }
    .etl-verify-error-message-box__item {
      line-height: 22px;
      text-align: left;
      word-break: break-all;
    }
  `;
  document.head.appendChild(style);
};
// 清除字符串末尾连续的中文句号、英文句号、中英文分号
const trimTrailingPunct = (str) => {
  if (!str) return str;
  // 匹配末尾连续的 。 . ; ；
  return str.replace(/[。.;；]+$/, "");
};

// 统一展示后端校验返回的 errorMsgList，纵向左对齐。
export const showVerifyError = (errorMsgList = []) => {
  ensureVerifyErrorMessageBoxStyle();
  const lines = errorMsgList.length
      ? errorMsgList
          .map((item, index) => {
            // 先清洗掉尾部所有句号分号，再拼接统一分号
            const cleanText = trimTrailingPunct(escapeHtml(item));
            return `<div class="etl-verify-error-message-box__item">${index + 1}、${cleanText}；</div>`;
          })
          .join("")
      : '<div class="etl-verify-error-message-box__item">1、校验未通过；</div>';
  const message = `
    <div class="etl-verify-error-message-box__content">
      <span class="etl-verify-error-message-box__icon">!</span>
      <div class="etl-verify-error-message-box__list">${lines}</div>
    </div>
  `;

  return ElMessageBox.alert(message, "校验未通过", {
    dangerouslyUseHTMLString: true,
    confirmButtonText: "确定",
    customClass: "etl-verify-error-message-box",
  });
};

// 任务保存接口会按组件返回校验错误，转换为弹窗可直接展示的错误列表。
export const showTaskVerifyError = (errorDataList = []) => {
  const errorMsgList = (Array.isArray(errorDataList) ? errorDataList : []).flatMap(
    ({ name, errorMsgList: componentErrorMsgList }) =>
      (Array.isArray(componentErrorMsgList) ? componentErrorMsgList : []).map(
        (message) => `${name || "组件"}：${message}`
      )
  );

  return showVerifyError(errorMsgList);
};

// 从组件表单数据中推断后端校验接口需要的 componentType。
// 优先级：
// 1. 显式字段：componentKey/typeEnum/componentType
// 2. taskParams 内的显式字段
// 3. 中文名称：taskParams.typeName/taskParams.name/name
const resolveComponentType = ({
  componentType,
  componentKey,
  typeEnum,
  name,
  taskParams,
}) => {
  const componentTypeKey =
    componentKey ||
    typeEnum ||
    componentType ||
    taskParams?.componentKey ||
    taskParams?.typeEnum ||
    taskParams?.componentType ||
    taskParams?.type;

  if (componentTypeKey) {
    return ETL_COMPONENT_TYPE_MAP[componentTypeKey] || componentTypeKey;
  }

  const componentName = taskParams?.typeName || taskParams?.name || name;
  return ETL_COMPONENT_NAME_TYPE_MAP[componentName] || componentName;
};

// 组件保存前调用：const ok = await verifyEtlComponent(form.value);
// 返回 true 表示校验通过；返回 false 表示已弹出错误弹框，调用方应直接 return 阻断保存。
export const verifyEtlComponent = async (componentForm = {}) => {
  const { name, taskParams } = componentForm;
  const resolvedComponentType = resolveComponentType(componentForm);

  const verifyRes = await etlComponetVerify({
    componentType: resolvedComponentType,
    name,
    taskParams,
  });

  if (verifyRes?.data?.result === false) {
    await showVerifyError(verifyRes.data.data?.errorMsgList || []);
    return false;
  }

  return true;
};
