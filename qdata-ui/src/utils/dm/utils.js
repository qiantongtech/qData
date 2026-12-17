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

/**
 * Find tree nodes
 */
export const findInTree = (tree, id) => {
  if (!tree || id === null || id === undefined || id === "") return null;
  for (const node of tree) {
    // Search child nodes first to solve the problem of the same parent and child node IDs or the need to obtain deeper node information.
    if (node.children && node.children.length > 0) {
      const found = findInTree(node.children, id);
      if (found) return found;
    }
    if (node.id == id) return node;
  }
  return null;
};

/**
 * 生成表模型名称
 * @param {Object} options
 * @param {Array} options.dataLayerList 数仓分层列表
 * @param {number|string} options.dataLayerId 选中的分层ID
 * @param {string} options.type 模型类型 (4为应用表)
 * @param {Array} options.themeDomainList 主题域列表 (type=4时使用)
 * @param {number|string} options.themeDomainId 选中的主题域ID
 * @param {Array} options.businessCategoryList 业务分类列表 (type!=4时使用)
 * @param {number|string} options.businessDomainId 选中的业务分类ID (兼容旧字段)
 * @param {number|string} options.dataSectionId 选中的数据板块ID (新字段)
 * @param {Array} options.dataDomainList 数据分域列表
 * @param {number|string} options.dataDomainId 选中的数据分域ID (兼容旧字段)
 * @param {string} options.modelNameSuffix 表名后缀
 * @param {number} options.tableCase 命名大小写 (1:全大写, 2:全小写)
 */
export const formatModelName = (options) => {
  const {
    dataLayerList = [],
    dataLayerId,
    type,
    themeDomainList = [],
    themeDomainId,
    dataDomainList = [],
    dataDomainId,
    modelNameSuffix,
    tableCase = 2,
    entityEngName,
    includeTheme,
  } = options;

  let parts = [];

  const currentType = String(type || options.tableType);

  // 1. 分层前缀
  const layer = findInTree(dataLayerList, dataLayerId);
  let layerName = "";
  if (layer) {
    layerName = layer.engName || layer.shortName || layer.name;
  } else {
    layerName = options.dataLayerEngName || options.dataLayerShortName;
  }

  if (layerName) {
    parts.push(layerName);
  }

  // 2. 根据模型类型拼装中间部分
  if (currentType === "1" || currentType === "4") {
    // DIM / DWD / DWS: 主题域 + 业务实体/统计粒度
    if (includeTheme) {
      const domainId = dataDomainId !== undefined && dataDomainId !== null ? dataDomainId : themeDomainId;
      const domainList = (dataDomainList && dataDomainList.length > 0) ? dataDomainList : themeDomainList;
      const domain = findInTree(domainList, domainId);
      let domainName = "";
      if (domain) {
        domainName = domain.engName || domain.shortName || domain.name;
      } else {
        domainName = options.dataDomainEngName || options.dataDomainShortName || options.themeDomainEngName || options.themeDomainShortName;
      }
      if (domainName) {
        parts.push(domainName);
      }
    }
    // 业务实体 (DIM/DWD) 或统计粒度 (DWS)，直接作为 entityEngName 传入
    if (entityEngName) {
      parts.push(entityEngName);
    }
  }
  // ODS / ADS: 无中间额外部分，直接拼后缀

  const baseSuffix = (modelNameSuffix || options.modelName || "").toLowerCase();

  // 3. 表名后缀
  const suffix = modelNameSuffix || options.modelName;
  if (suffix) {
    // 智能去重：如果生成的零件组合已经是后缀的开头，则跳过这些零件
    // 例如 parts=["dwd", "trade"], suffix="dwd_trade_order" -> 结果应为 "dwd_trade_order" 而不是 "dwd_trade_dwd_trade_order"
    let prefixToMatch = parts.join("_").toLowerCase() + "_";
    if (baseSuffix.startsWith(prefixToMatch)) {
      parts = []; // 后缀已经包含了这些零件，直接使用后缀
    }
    parts.push(suffix);
  }

  let name = parts.join("_");
  const currentTableCase = tableCase || options.tableCase || 2;
  if (name) {
    if (currentTableCase == 1) {
      name = name.toUpperCase();
    } else if (currentTableCase == 2) {
      name = name.toLowerCase();
    }
  }

  return name || "-";
};

/**
 * Attribution hierarchy display formatting method for list display (name (English name) / ...)
 * @param {Object} row list row data
 * @param {string} type model type (4 is the application table)
 */
export const formatHierarchyDisplayName = (row, type) => {
  const parts = [];

  // 1. Data warehouse stratification
  if (row.dataLayerName) {
    const eng = row.dataLayerEngName || row.dataLayerShortName;
    parts.push(eng ? `${row.dataLayerName} (${eng})` : row.dataLayerName);
  }

  if (type === "4") {
    // 2. Application Sheet (ADS): Subject
    if (row.themeDomainName) {
      const eng = row.themeDomainEngName || row.themeDomainShortName;
      parts.push(eng ? `${row.themeDomainName} (${eng})` : row.themeDomainName);
    }
  } else {
    // 2. Business classification
    if (row.businessCategoryName) {
      const eng = row.businessCategoryEngName || row.businessCategoryShortName;
      parts.push(eng ? `${row.businessCategoryName} (${eng})` : row.businessCategoryName);
    }
    // 3. Data segmentation
    if (row.dataDomainName) {
      const eng = row.dataDomainEngName || row.dataDomainShortName;
      parts.push(eng ? `${row.dataDomainName} (${eng})` : row.dataDomainName);
    }
  }

  return parts.join(" / ") || "-";
};

/**
 * Generate asset table name and Chinese name uniformly
 * @param {Object} row Row data
 * @param {Object} context Naming rules, options and other context
 * @returns {Object} { tableName, chineseName }
 */
export const generateAssetTableNames = (row, context) => {
  const {
    namingRules = [],
    themeList = [],
    entityOptions = [],
    granularityOptions = [],
    timelinessDict = [],
    tableTypeDict = [],
  } = context;

  if (!row.tableType) return { tableName: row.tableName, chineseName: row.chineseName };

  const ruleTypeMap = {
    DIM: 1,
    DWD: row.businessType === "2" ? 2 : 3, // 2: process fact, 3: business fact
    DWS: 4,
  };
  const rule = namingRules.find((r) => Number(r.type) === ruleTypeMap[row.tableType]) || namingRules[0];
  const isUpper = String(row.tableCase) === "1";

  // Get dictionary label
  const getDictLabel = (dict, value, defaultLabel = "") => {
    const item = dict.find((i) => String(i.value) === String(value));
    return item ? item.label : defaultLabel;
  };

  const formatAssetName = (layer, suffix, domain, entity) => {
    const domainName = domain?.engName || domain?.shortName || domain?.name;
    const prefix = [layer, domainName, entity].filter(Boolean).join("_");
    const hasPrefix = suffix.toLowerCase().startsWith(prefix.toLowerCase() + "_");
    const name = (hasPrefix ? suffix : [prefix, suffix].filter(Boolean).join("_")) || "-";
    return isUpper ? name.toUpperCase() : name.toLowerCase();
  };

  // 1. Timeliness suffix
  let engTimeliness = "";
  let chiTimeliness = "";
  if (row.dataTimeliness) {
    const engSuffixMap = {
      1: rule?.dayPrefix,
      2: rule?.hourPrefix,
      3: rule?.minutesPrefix,
    };
    engTimeliness = engSuffixMap[row.dataTimeliness] || "";
    chiTimeliness = getDictLabel(timelinessDict, row.dataTimeliness);
  }

  let tableName = "";
  let chineseName = "";
  const typeLabel = getDictLabel(tableTypeDict, row.tableType);

  if (row.tableType === "ODS" || row.tableType === "ADS") {
    const isODS = row.tableType === "ODS";
    const defaultPrefix = isODS ? "ods" : "ads";
    const prefix = rule?.tableNamePrefix ? rule?.tableNamePrefix.replace(/_$/, "") : defaultPrefix;

    tableName = formatAssetName(prefix, row.sourceTableName || "");

    const sourceChName = row.sourceTableComment || row.tableComment || row.sourceTableName || "";
    chineseName = [typeLabel, sourceChName].filter(Boolean).join("_");
  } else if (row.tableType === "DWS") {
    const prefix = rule?.tableNamePrefix ? rule.tableNamePrefix.replace(/_$/, "") : "dws";

    let engExtra = "";
    let chiExtra = "";
    let statsGranularity = row.statisticsGranularity;
    if (typeof statsGranularity === "string") {
      statsGranularity = statsGranularity.split(",").filter(Boolean);
    }
    if (Array.isArray(statsGranularity) && statsGranularity.length > 0) {
      engExtra = statsGranularity
        .map((id) => granularityOptions.find((item) => String(item.value) === String(id))?.engName || "")
        .filter(Boolean)
        .join("");
      chiExtra = statsGranularity
        .map((id) => {
          const entity = granularityOptions.find((item) => String(item.value) === String(id));
          return entity?.name || entity?.label || "";
        })
        .filter(Boolean)
        .join("_");
    }

    const domain = findInTree(themeList, row.themeDomainId);
    tableName = formatAssetName(prefix, engTimeliness, domain, engExtra);
    const chiDomainName = domain?.name || domain?.label;

    chineseName = [typeLabel, chiDomainName, chiExtra, chiTimeliness].filter(Boolean).join("_");
  } else if (row.tableType === "DIM" || row.tableType === "DWD") {
    const isDIM = row.tableType === "DIM";
    const layerEngName = rule?.tableNamePrefix
      ? rule.tableNamePrefix.replace(/_$/, "")
      : isDIM
        ? "dim"
        : "dwd";

    let engExtra = "";
    let chiExtra = "";
    const bizId = row.businessCategoryId || row.entityId;
    if (bizId) {
      const entity = entityOptions.find((item) => item.value === bizId);
      if (entity) {
        engExtra = (entity.engName || entity.code || entity.name || "").trim().replace(/[^A-Za-z0-9_]/g, "_");
        chiExtra = entity.name || entity.label || "";
      }
    }

    const includeTheme = String(rule?.themeDomainFlag) === "1";
    const domain = includeTheme ? findInTree(themeList, row.themeDomainId) : null;
    tableName = formatAssetName(layerEngName, engTimeliness, domain, engExtra);
    const chiDomainName = domain?.name || domain?.label;

    chineseName = [typeLabel, chiDomainName, chiExtra, chiTimeliness].filter(Boolean).join("_");
  }

  return { tableName, chineseName };
};

/**
 * Get the default icon file name of a table model
 * @param {string} tableType Table type (ODS, DWS, DWD, DIM, ADS)
 * @returns {string} Icon file name
 */
export const getTableTypeIcon = (tableType) => {
  const map = {
    ODS: "source-table.svg",
    DWS: "summary-logic-table.svg",
    DWD: "fact-logic-table.svg",
    DIM: "dimension-logic-table.svg",
    ADS: "ads-application-table.svg",
  };
  return map[tableType];
};

/**
 * Get the asset icon URL
 * @param {string} icon Custom icon path
 * @param {string} defaultName Default icon file name
 * @returns {string} Icon URL
 */
export const getAssetIconPath = (icon, defaultName = "summary-logic-table.svg") => {
  if (icon) {
    return (import.meta.env.VITE_APP_BASE_API || "") + icon;
  }
  if (defaultName === "source-table.svg") {
    return new URL(`../../assets/modules/dm/icons/sourceTable/${defaultName}`, import.meta.url).href;
  }
  return new URL(`../../assets/modules/dm/icons/model/${defaultName}`, import.meta.url).href;
};

/**
 * Get the full icon URL of a table model
 * @param {string} tableType Table type
 * @param {string} customIcon Custom icon path
 * @returns {string} Icon URL
 */
export const getTableTypeIconPath = (tableType, customIcon) => {
  return getAssetIconPath(customIcon, getTableTypeIcon(tableType));
};

/**
 * Add icon information to the table type dictionary
 * @param {Array} dict Dictionary list
 * @returns {Array} Enhanced dictionary list
 */
export const formatTableTypeDictWithIcon = (dict) => {
  if (!dict || !Array.isArray(dict)) return [];
  return dict.map((item) => ({
    ...item,
    icon: getTableTypeIconPath(item.value),
    iconPath: getTableTypeIconPath(item.value),
  }));
};

/**
 * Extract the base table name without the auto-generated prefix and suffix
 */
export const extractBaseTableName = (row, context) => {
  const dummyRow = {
    ...row,
    modelNameSuffix: "",
    sourceTableName: "",
    tableName: "",
    dataTimeliness: null,
  };
  const { tableName: prefix } = generateAssetTableNames(dummyRow, context);
  let currentName = row.tableName || "";

  if (prefix && prefix !== "-") {
    const prefixStr = prefix.toLowerCase().endsWith("_") ? prefix.toLowerCase() : prefix.toLowerCase() + "_";
    if (currentName.toLowerCase().startsWith(prefixStr)) {
      currentName = currentName.substring(prefixStr.length);
    }
  }

  if (row.dataTimeliness) {
    const ruleTypeMap = { DIM: 1, DWD: row.businessType === "2" ? 2 : 3, DWS: 4 };
    const ruleType = ruleTypeMap[row.tableType];
    const rule = context.namingRules?.find((r) => Number(r.type) === ruleType) || context.namingRules?.[0];
    if (rule) {
      const engSuffixMap = { 1: rule.dayPrefix, 2: rule.hourPrefix, 3: rule.minutesPrefix };
      const timeSuffix = engSuffixMap[row.dataTimeliness];
      if (timeSuffix) {
        const timeStr = "_" + timeSuffix.toLowerCase();
        if (currentName.toLowerCase().endsWith(timeStr)) {
          currentName = currentName.substring(0, currentName.length - timeStr.length);
        }
      }
    }
  }
  return currentName;
};

/**
 * Get the default column length and scale by data type
 * @param {string} dataType Data type
 * @returns {Object} { columnLength, columnScale }
 */
export const getDefaultLengthAndScale = (dataType) => {
  if (!dataType) return { columnLength: null, columnScale: null };
  const type = String(dataType).toUpperCase();
  switch (type) {
    case "TINYINT":
      return { columnLength: 4, columnScale: null };
    case "INTEGER":
      return { columnLength: 11, columnScale: null };
    case "BIGINT":
      return { columnLength: 20, columnScale: null };
    case "DECIMAL":
    case "NUMERIC":
    case "FLOAT":
    case "NUMBER":
      return { columnLength: 10, columnScale: 2 };
    case "DOUBLE":
      return { columnLength: 20, columnScale: 4 };
    case "CHAR":
      return { columnLength: 10, columnScale: null };
    case "VARCHAR":
      return { columnLength: 255, columnScale: null };
    default:
      return { columnLength: null, columnScale: null };
  }
};
