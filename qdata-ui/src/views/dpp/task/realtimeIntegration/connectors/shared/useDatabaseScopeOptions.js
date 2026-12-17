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
 * @description 「数据库」下拉选项组合式函数。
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
import { computed, ref } from "vue";
import SvgIcon from "@/components/QtSvgIcon/index.vue";
import { getRealtimeMcTaskScopeList } from "@/api/mc/task/task.js";

/**
 * @param {import("vue").Ref<Object>} config 表单配置对象（useModelForm 返回的 config）
 * @param {Function} update 配置更新函数（预置库名不在选项内回落第一项时使用）
 */
export function useDatabaseScopeOptions(config, update) {
  const databaseOptions = ref([]);
  const databaseTree = ref([]);
  const databasePopperClass = computed(() =>
    databaseTree.value.some((node) => node.children?.length)
      ? "realtime-scope-popper"
      : "realtime-scope-popper is-flat"
  );
  const databaseLoading = ref(false);
  let requestId = 0;
  // 最近一次已发起请求的数据源 id：change 直调与 watch 联动去重
  let loadedDatasourceId = null;

  /**
   * 拍平行重建为叶子选项与两级树
   * @param {Array<Object>} rows 接口返回的 [{ dbName, schemaName }]
   * @returns {{leaves: Array<Object>, tree: Array<Object>}} 拍平叶子与树节点
   */
  function buildScopeOptions(rows) {
    // 接口返回多少条就展示多少条: 叶子标识用「库.模式」保证唯一,
    // 不能按模式名去重, 否则不同库下的同名模式(如 dbo)只会保留第一个库
    const leaves = (rows || []).reduce((list, item) => {
      const dbName = item.dbName || "";
      const schemaName = item.schemaName || "";
      if (!dbName && !schemaName) return list;
      const value = schemaName ? `${dbName}.${schemaName}` : dbName;
      list.push({
        label: schemaName || dbName,
        displayLabel: schemaName ? `${dbName}/${schemaName}` : dbName,
        value,
        dbName,
        schemaName,
      });
      return list;
    }, []);

    // 按 dbName 保序分组：库为父节点，模式为子节点；无模式的库本身是叶子
    const tree = [];
    const dbIndex = new Map();
    leaves.forEach((leaf) => {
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
    // 有模式下挂节点的库置灰，只允许选中叶子；无模式的库保持可选
    tree.forEach((node) => {
      if (node.children?.length) node.disabled = true;
    });

    return { leaves, tree };
  }

  async function loadDatabaseOptions(datasourceId) {
    const currentId = ++requestId;
    loadedDatasourceId = datasourceId ?? null;
    databaseOptions.value = [];
    databaseTree.value = [];
    if (!datasourceId) return;
    databaseLoading.value = true;
    try {
      const res = await getRealtimeMcTaskScopeList(datasourceId);
      if (currentId !== requestId) return;
      const { leaves, tree } = buildScopeOptions(res?.data || []);
      databaseOptions.value = leaves;
      databaseTree.value = tree;
      // 兼容旧快照只存模式名的情况: 同名模式唯一时才回填
      const legacy = leaves.filter((o) => o.label === config.value.database);
      const matched =
        leaves.find((o) => o.value === config.value.database) ||
        (legacy.length === 1 ? legacy[0] : null);
      if (matched) {
        // 编辑回填：库名在选项内但缺库/模式上下文时补齐，供表列表按库/模式过滤
        if (!config.value.database_scope || (matched.schemaName && !config.value.database_scope.schemaName)) {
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
      databaseOptions.value = [];
      databaseTree.value = [];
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
    databaseTree,
    databasePopperClass,
    databaseLoading,
    loadDatabaseOptions,
    shouldLoadDatasourceOptions,
  };
}

/**
 * 树节点内容渲染: 下拉里只显示库名/模式名,
 * 输入框回显仍按 props.label(displayLabel) 显示「库/模式」
 * @param {Function} h Vue 渲染函数
 * @param {Object} params 树节点参数
 * @returns {Object} 节点文本
 */
export function renderDatabaseNode(h, { data }) {
  return h("span", { class: "option-content" }, [
    h(SvgIcon, { iconClass: "zbzc", class: "option-icon database-scope-icon" }),
    h("span", { class: "option-text" }, data.label ?? data.displayLabel),
  ]);
}
