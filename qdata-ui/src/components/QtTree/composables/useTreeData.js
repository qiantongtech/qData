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
/*
 * useTreeData — DeptTree 数据管理层可组合函数
 *
 * 3 种数据模式（按优先级从高到低）：
 *   A. autoLoadFromStore = 'asset' | 'model'：自动从 pinia projectStore 拉取
 *   B. api.list 接口模式：调用 list 接口 → proxy.handleTree() 转树 → 包虚拟根节点
 *   C. deptOptions 静态数据模式：直接使用父组件传入的树数据
 *   注：lazy 懒加载树已拆分到 DeptTree/lazy.vue 独立维护，不再提供通用封装。
 *
 * 附加能力：
 *   - expandedKeys：展开记忆（刷新后恢复展开态）
 *   - currentNodeKey：选中记忆（刷新后 nextTick 恢复选中态）
 *   - dialogTreeOptions：适配弹窗上级树选择器的包装数据
 *   - getNodeKey：基于 props.nodeKey 获取节点唯一 key
 *   - getIdsByLevel：递归获取指定层级内所有节点 key（用于默认展开第一层）
 *   - getDeptTree：触发整树刷新（派发 beforeRefresh）
 */

import { ref, computed, watch, onMounted, nextTick } from "vue";
// pinia store：与 index1.vue 保持一致，直接同步导入（项目若不存在该 store，可在使用 autoLoadFromStore 前保证存在）
import { useProjectStore } from "@/store/project/project";

export function useTreeData({ props, emit, proxy, resolvedTreeProps }) {
  // ---------- pinia store 实例（懒初始化：仅 props.autoLoadFromStore 非空时才调用 useProjectStore）----------
  let projectStore = null;
  let storeInitialized = false;

  /**
   * 安全获取 pinia projectStore：
   * · 未开启 autoLoadFromStore → 返回 null，不做任何初始化；
   * · 已初始化 → 复用缓存；
   * · 首次调用 → 同步初始化（带 try-catch 兜底 pinia 未安装等异常）。
   */
  function getStore() {
    if (storeInitialized) return projectStore;
    if (!props.autoLoadFromStore) return null;
    storeInitialized = true;
    try {
      projectStore = useProjectStore();
    } catch (e) {
      void e;
      projectStore = null;
    }
    return projectStore;
  }

  // ---------- 响应式状态 ----------
  // 处理后的最终树数据（接口模式下含虚拟根节点）
  const processedData = ref([]);
  // 整树加载 loading（对应 api.list 拉取期间）
  const loading = ref(false);
  // 当前选中节点的 key（刷新后恢复选中）
  const currentNodeKey = ref(null);
  // 需要展开的节点 key 数组
  const expandedKeys = ref([]);
  // el-tree 组件 ref（由父组件在挂载后通过 setDeptTreeRef 注入）
  let deptTreeRef = null;

  // ---------- 对外：设置 el-tree ref ----------
  function setDeptTreeRef(refVal) {
    deptTreeRef = refVal;
  }

  // ---------- 基础工具：节点 key 获取 ----------
  function getNodeKey(data) {
    if (!data) return data;
    const key = props.nodeKey || "id";
    return data[key];
  }

  // ---------- 基础工具：按层级递归获取节点 id ----------
  function getIdsByLevel(nodes, level = 2, currentLevel = 1) {
    const ids = [];
    if (!nodes || currentLevel > level) return ids;
    const keyField = props.nodeKey || "id";
    const childrenField = resolvedTreeProps?.value?.children || "children";
    for (const node of nodes) {
      ids.push(node[keyField]);
      const children = node[childrenField];
      if (children && children.length > 0) {
        ids.push(...getIdsByLevel(children, level, currentLevel + 1));
      }
    }
    return ids;
  }

  // ---------- computed：最终给 el-tree 的 :data ----------
  const resolvedTreeData = computed(() => processedData.value);

  // ---------- computed：默认展开 key（外部 props 优先）----------
  const resolvedDefaultExpandedKeys = computed(() => {
    if (Array.isArray(props.defaultExpandedKeys)) {
      return props.defaultExpandedKeys;
    }
    return expandedKeys.value;
  });

  // ---------- computed：编辑弹窗用的树选项（包装虚拟根）----------
  const dialogTreeOptions = computed(() => {
    const nodes = processedData.value;
    const keyField = props.nodeKey || "id";
    const labelField = resolvedTreeProps?.value?.label || "name";
    const childrenField = resolvedTreeProps?.value?.children || "children";
    if (
      Array.isArray(nodes) &&
      nodes.length === 1 &&
      nodes[0] &&
      String(nodes[0][keyField]) === String(props.rootNodeValue)
    ) {
      return nodes;
    }
    const virtualRoot = { code: "", [childrenField]: nodes };
    virtualRoot[keyField] = props.rootNodeValue;
    virtualRoot[labelField] = props.title;
    return [virtualRoot];
  });

  // ---------- pinia store 自动加载模式（autoLoadFromStore）----------
  function getProjectStore() {
    return getStore();
  }

  // computed：当 autoLoadFromStore 开启时，桥接 store 中的树数据
  const storeBridgeData = computed(() => {
    const store = getStore();
    if (!props.autoLoadFromStore || !store) return null;
    if (props.autoLoadFromStore === "model") {
      return store.modelDeptTree ?? null;
    }
    if (props.autoLoadFromStore === "asset") {
      return store.assetDeptTree ?? null;
    }
    return null;
  });

  async function ensureStoreData() {
    const store = getStore();
    if (!props.autoLoadFromStore || !store) return;
    loading.value = true;
    try {
      if (
        props.autoLoadFromStore === "model" &&
        (!Array.isArray(store.modelDeptTree) ||
          store.modelDeptTree.length === 0)
      ) {
        await store.getModelDeptTree?.();
      } else if (
        props.autoLoadFromStore === "asset" &&
        (!Array.isArray(store.assetDeptTree) ||
          store.assetDeptTree.length === 0)
      ) {
        await store.getAssetDeptTree?.();
      }
    } finally {
      loading.value = false;
    }
  }

  // ---------- 整树刷新：getDeptTree ----------
  function getDeptTree() {
    emit("beforeRefresh");

    // ① autoLoadFromStore 模式：走 store（deptOptions 没传才用）
    if (props.autoLoadFromStore && !props.deptOptions?.length) {
      return ensureStoreData();
    }

    // ② api.list 接口模式
    if (props.api?.list) {
      loading.value = true;
      return props.api
        .list(props.extraParams)
        .then((response) => {
          const keyField = props.nodeKey || "id";
          const parentKeyField = "parentId";
          const tree = proxy?.handleTree
            ? proxy.handleTree(response.data, keyField, parentKeyField)
            : response.data;
          // 包装虚拟根节点（适配 treeProps / nodeKey / rootNodeValue）
          const labelField = resolvedTreeProps?.value?.label || "name";
          const childrenField = resolvedTreeProps?.value?.children || "children";
          const virtualRoot = { value: "", code: "", [childrenField]: tree };
          virtualRoot[keyField] = props.rootNodeValue;
          virtualRoot[labelField] = props.title || "类目";
          processedData.value = [virtualRoot];
          // 根节点默认始终展开
          const rootKey = props.rootNodeValue;
          if (expandedKeys.value.length === 0) {
            expandedKeys.value = [rootKey];
          } else if (
            !expandedKeys.value.some((k) => String(k) === String(rootKey))
          ) {
            expandedKeys.value.unshift(rootKey);
          }
          // 刷新后恢复选中态
          if (currentNodeKey.value) {
            nextTick(() => {
              deptTreeRef?.setCurrentKey?.(currentNodeKey.value);
            });
          }
          emit("treeChange", processedData.value);
        })
        .finally(() => {
          loading.value = false;
        });
    }

    // ③ 静态数据模式（直接同步 processedData 即可）
    if (Array.isArray(props.deptOptions) && props.deptOptions.length > 0) {
      processedData.value = props.deptOptions;
      emit("treeChange", processedData.value);
    }
    return Promise.resolve();
  }

  // ---------- 节点交互：点击/展开/折叠（记忆状态）----------
  function handleNodeClick(data) {
    currentNodeKey.value = getNodeKey(data);
    // 注：不在这里 emit('nodeClick')！由外层 index.vue 的 handleElTreeNodeClick 统一 emit 1 次
    // （避免和外层同步维护 currentNodeKey / v-model:deptName / treeChange 后再对外通知）
  }

  function handleNodeExpand(data) {
    const key = getNodeKey(data);
    if (!expandedKeys.value.includes(key)) {
      expandedKeys.value.push(key);
    }
  }

  function handleNodeCollapse(data) {
    const key = getNodeKey(data);
    const idx = expandedKeys.value.indexOf(key);
    if (idx > -1) {
      expandedKeys.value.splice(idx, 1);
    }
  }

  // ---------- 工具：根据传入节点列表初始化 expandedKeys（供 watch 复用）----------
  function initExpandedKeysFromNodes(val) {
    const keyField = props.nodeKey || "id";
    const childrenField = resolvedTreeProps?.value?.children || "children";
    const first = val[0];
    if (
      val.length === 1 &&
      first &&
      String(first[keyField]) === String(props.rootNodeValue) &&
      Array.isArray(first[childrenField])
    ) {
      if (expandedKeys.value.length === 0) {
        expandedKeys.value = [first[keyField]];
      }
    } else if (expandedKeys.value.length === 0) {
      expandedKeys.value = getIdsByLevel(val, 1);
    }
  }

  // ---------- Watch：数据/参数变化联动 ----------
  // 静态树数据 deptOptions 变化：同步 + 初始化第一层展开
  watch(
    () => props.deptOptions,
    (val) => {
      // 当外部有传递 loading，或者内部没有数据时，可以认为是初始加载
      if (val === undefined) {
        loading.value = true;
      } else {
        loading.value = false;
      }

      // 无 api.list 时同步
      if (!props.api?.list && Array.isArray(val)) {
        processedData.value = val;
      }
      // 初始化默认展开第一层
      if (Array.isArray(val) && val.length > 0) {
        initExpandedKeysFromNodes(val);
      }
    },
    { immediate: true }
  );

  // store 桥接数据变化 → 同步到 processedData
  watch(
    storeBridgeData,
    (val) => {
      if (val !== null && Array.isArray(val)) {
        processedData.value = val;
        emit("treeChange", processedData.value);
        initExpandedKeysFromNodes(val);
      }
    },
    { immediate: true }
  );

  // extraParams 深度变化 → 重拉接口（有 api.list 时）
  watch(
    () => props.extraParams,
    (newVal, oldVal) => {
      // 避免父组件每次渲染传入新的字面量对象导致无效请求
      if (newVal !== oldVal && JSON.stringify(newVal) === JSON.stringify(oldVal)) return;
      if (props.api?.list) {
        getDeptTree();
      }
    },
    { deep: true }
  );

  // ---------- 对外暴露的方法：重置 / 设置选中 ----------
  function resetTree() {
    deptTreeRef?.setCurrentKey?.(null);
    currentNodeKey.value = null;
  }

  function setCurrentKey(key) {
    deptTreeRef?.setCurrentKey?.(key);
    currentNodeKey.value = key;
  }

  // ---------- 生命周期：onMounted 触发首次加载 ----------
  onMounted(() => {
    // 接口模式 或 store 模式 → 首次加载
    if (props.api?.list || props.autoLoadFromStore) {
      getDeptTree();
    }
  });

  return {
    // 数据
    processedData,
    loading,
    currentNodeKey,
    expandedKeys,
    dialogTreeOptions,
    resolvedTreeData,
    resolvedDefaultExpandedKeys,
    // 工具
    getNodeKey,
    getIdsByLevel,
    setDeptTreeRef,
    // 刷新 / 交互
    getDeptTree,
    handleNodeClick,
    handleNodeExpand,
    handleNodeCollapse,
    resetTree,
    setCurrentKey,
    // 内部使用的 store 引用（便于 useTreeActions 里复用）
    _getProjectStore: getProjectStore,
  };
}
