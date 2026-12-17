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
 * @file useDatabaseScopeOptions.js
 * @description 「数据库/模式」下拉选项组合式函数。
 *              调 GET /mc/task/getRealtimeMcTaskScopeList/{datasourceId} 探查
 *              数据源下的库/模式列表，返回拍平的 [{ dbName, schemaName }]。
 *              取值口径与采集任务一致：有模式取模式名，无模式取库名，按名称去重；
 *              同时重建为「库 → 模式」两级树供树形下拉展示（口径同 dm 模块
 *              sourceTablePicker 的 buildDbSchemaTree）：
 *              - 无模式的库（如 MySQL）：库本身作为叶子节点；
 *              - 有模式的库（如 PostgreSQL/Kingbase）：库为置灰父节点，模式为叶子。
 *              选中的叶子同时回写 database_scope（dbName/schemaName），
 *              供表列表请求按库/模式过滤。
 */
import { computed, ref, toValue } from "vue";
import { getRealtimeMcTaskScopeList } from "@/api/mc/task/task.js";

/**
 * @param {import("vue").Ref<Object>} config 表单配置对象（useModelForm 返回的 config）
 * @param {Function} update 配置更新函数（预置库名不在选项内回落第一项时使用）
 * @param {{databasesOnly?: boolean, targetMode?: import("vue").MaybeRefOrGetter<boolean>, filterTargetScopes?: Function}} options
 *        databasesOnly: 目标库下拉只使用库名，并保留已有选择；
 *        targetMode: 目标端「库→模式」级联模式，databaseOptions 仍按库名取值
 *        （兼容 resolveTargetDatabase 等存量逻辑），databaseTree 额外保留模式层级。
 */
export function useDatabaseScopeOptions(config, update, {
  databasesOnly = false,
  targetMode: useTargetMode = false,
  filterTargetScopes = (rows) => rows,
} = {}) {
  const scopeRows = ref([]);
  const databaseLoading = ref(false);
  const targetMode = computed(() => toValue(useTargetMode));
  const availableScopes = computed(() => targetMode.value ? filterTargetScopes(scopeRows.value) : scopeRows.value);
  const options = computed(() => buildScopeOptions(availableScopes.value, targetMode.value));
  const databaseOptions = computed(() => options.value.leaves);
  const databaseTree = computed(() => options.value.tree);
  const databaseScopes = computed(() => databasesOnly || targetMode.value ? availableScopes.value : []);
  let requestId = 0;
  // 最近一次已发起请求的数据源 id：change 直调与 watch 联动去重
  let loadedDatasourceId = null;

  /**
   * 拍平行重建为叶子选项与两级树
   * @param {Array<Object>} rows 接口返回的 [{ dbName, schemaName }]
   * @returns {{leaves: Array<Object>, tree: Array<Object>}} 拍平叶子与树节点
   */
  function buildScopeOptions(rows, targetMode) {
    // 同名模式按库区分，目标端用库与模式的组合标识匹配选中值。
    const seen = new Set();
    const fullLeaves = (rows || []).reduce((list, item) => {
      const dbName = item.dbName || "";
      const schemaName = item.schemaName || "";
      if (!dbName && !schemaName) return list;
      const value = schemaName
        ? (targetMode ? JSON.stringify([dbName, schemaName]) : `${dbName}.${schemaName}`)
        : dbName;
      if (targetMode && seen.has(value)) return list;
      if (targetMode) seen.add(value);
      list.push({
        label: schemaName || dbName,
        displayLabel: schemaName ? `${dbName}/${schemaName}` : dbName,
        value,
        dbName,
        schemaName,
      });
      return list;
    }, []);

    // databasesOnly/targetMode 下 databaseOptions 只按库名取值(目标库下拉的兼容取值口径):
    // 库名级去重并清空模式; 模式信息仅用于树形展示, 不影响取值
    const leaves = databasesOnly || targetMode
      ? fullLeaves.reduce((list, leaf) => {
          if (!leaf.dbName) {
            list.push(leaf);
            return list;
          }
          if (list.some((item) => item.dbName === leaf.dbName)) return list;
          list.push({ value: leaf.dbName, label: leaf.dbName, displayLabel: leaf.dbName, dbName: leaf.dbName, schemaName: "" });
          return list;
        }, [])
      : fullLeaves;

    // 按 dbName 保序分组：库为父节点，模式为子节点；无模式的库本身是叶子
    // targetMode 用全量叶子建树, 保留「库→模式」层级; 其余模式沿用库名级叶子
    const tree = [];
    const dbIndex = new Map();
    (targetMode ? fullLeaves : leaves).forEach((leaf) => {
      if (!leaf.dbName) {
        tree.push({ ...leaf });
        return;
      }
      let node = dbIndex.get(leaf.dbName);
      if (!node) {
        node = {
          value: leaf.dbName,
          label: leaf.dbName,
          displayLabel: leaf.dbName,
          dbName: leaf.dbName,
          schemaName: "",
          children: [],
        };
        dbIndex.set(leaf.dbName, node);
        tree.push(node);
      }
      if (leaf.schemaName) node.children.push({ ...leaf });
    });
    // 库/模式选择仅允许选择具体模式。
    tree.forEach((node) => {
      if (node.children?.length || (targetMode && !node.schemaName)) node.disabled = true;
    });

    return { leaves, tree };
  }

  async function loadDatabaseOptions(datasourceId) {
    const currentId = ++requestId;
    loadedDatasourceId = datasourceId ?? null;
    scopeRows.value = [];
    if (!datasourceId) {
      databaseLoading.value = false;
      return;
    }
    databaseLoading.value = true;
    try {
      const res = await getRealtimeMcTaskScopeList(datasourceId);
      if (currentId !== requestId) return;
      scopeRows.value = res?.data || [];
      if (targetMode.value) return;
      const leaves = databaseOptions.value;
      if (databasesOnly) {
        if (!config.value.targetDatabase && leaves.length) {
          update({ targetDatabase: leaves[0].value });
        }
        return;
      }
      // 兼容旧快照只存模式名的情况: 同名模式唯一时才回填
      const legacy = leaves.filter((o) => o.label === config.value.database);
      const matched =
        leaves.find((o) => o.value === config.value.database) ||
        (legacy.length === 1 ? legacy[0] : null);
      if (matched) {
        // 编辑回填：库名在选项内但缺库/模式上下文时补齐，供表列表按库/模式过滤
        if (!config.value.database_scope) {
          update({
            database_scope: {
              dbName: matched.dbName,
              schemaName: matched.schemaName,
            },
          });
        }
      } else if (leaves.length) {
        // 数据连接预置库名不在可选范围内时，回落到第一个可选项并带上上下文
        update({
          database: leaves[0].value,
          database_scope: {
            dbName: leaves[0].dbName,
            schemaName: leaves[0].schemaName,
          },
        });
      }
    } catch {
      // 请求失败时保留下拉为空，由用户重选数据源重试；不打断表单其余逻辑
      if (currentId !== requestId) return;
      scopeRows.value = [];
    } finally {
      if (currentId === requestId) databaseLoading.value = false;
    }
  }

  // 该数据源的选项是否尚未请求过（watch 兜底加载用，避免与 change 直调重复请求）
  function shouldLoadDatasourceOptions(datasourceId) {
    return datasourceId !== loadedDatasourceId;
  }

  return {
    databaseOptions,
    databaseScopes,
    databaseTree,
    databaseLoading,
    loadDatabaseOptions,
    shouldLoadDatasourceOptions,
  };
}

export { renderDatabaseNode } from "../../../offlineIntegration/connectors/shared/useDatabaseScopeOptions.js";

export function databaseTreePopperClass(tree) {
  return tree.some((node) => node.children?.length)
    ? "db-sync-database-tree"
    : "db-sync-database-tree is-flat";
}
