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
 * useTreePanel — DeptTree 面板容器层可组合函数
 *
 * 负责：
 *   1) 左侧面板宽度拖拽（带 16ms 节流 mousemove）
 *   2) 折叠/展开图标切换（0 ↔ 280px）
 *   3) 容器高度：优先使用 props.wrapHeight 父组件传入；否则按 .qt-wrap/.el-main 真实 DOM 计算
 *   4) 所有全局事件监听在组件卸载时自动清理，避免内存泄漏
 *
 * 使用：
 *   const {
 *     localLeftWidth, qtWrapheight, isResizing,
 *     startResize, toggleCollapse,
 *   } = useTreePanel({ props, emit })
 *
 * 高度优先级（从高到低）：
 *   props.wrapHeight（父组件显式传入）
 *   → DOM 测量：.qt-wrap 或 .el-main 的 offsetHeight + headerOffset
 *   → 默认兜底："86vh"
 */

import { ref, watch, onMounted, onUnmounted } from "vue";

/**
 * 节流函数（throttle）：指定时间内只触发一次
 * 用于拖拽（16ms ≈ 一帧）、高度计算（100ms）等高频场景
 */
function throttle(fn, wait = 16) {
  let lastTime = 0;
  let timer = null;
  return function (...args) {
    const now = Date.now();
    const remaining = wait - (now - lastTime);
    if (remaining <= 0) {
      if (timer) {
        clearTimeout(timer);
        timer = null;
      }
      lastTime = now;
      fn.apply(this, args);
    } else if (!timer) {
      timer = setTimeout(() => {
        lastTime = Date.now();
        timer = null;
        fn.apply(this, args);
      }, remaining);
    }
  };
}

export function useTreePanel({ props, emit }) {
  // ---------- 响应式状态 ----------
  // 本地维护的左侧宽度（避免直接改 prop，支持双向绑定同步）
  const localLeftWidth = ref(props.leftWidth ?? 280);
  // 是否正在拖拽
  const isResizing = ref(false);
  // 容器动态高度（绑定到 CSS 变量 --qt-wrap-height）
  const qtWrapheight = ref("86vh");
  
  const asideRef = ref(null);

  // ---------- 内部私有变量 ----------
  let startX = 0;
  let throttledResizeHandler = null; // 拖拽过程的节流回调（复用同一引用便于 removeEventListener）
  let resizeObserver = null;         // ResizeObserver 实例
  let mutObserver = null;
  let throttledHeightHandler = null; // 高度变化的节流回调

  // ---------- 宽度同步 ----------
  // 外部 props.leftWidth 变化时同步到本地
  watch(
    () => props.leftWidth,
    (val) => {
      if (val !== undefined && val !== null) {
        localLeftWidth.value = val;
      }
    }
  );

  // ---------- 拖拽逻辑 ----------
  function startResize(event) {
    isResizing.value = true;
    startX = event.clientX;
    // 懒创建节流回调（同一组件实例复用，避免每拖一次新注册）
    if (!throttledResizeHandler) {
      throttledResizeHandler = throttle(updateResize, 16);
    }
    document.addEventListener("mousemove", throttledResizeHandler);
    document.addEventListener("mouseup", stopResize);
  }

  function stopResize() {
    isResizing.value = false;
    if (throttledResizeHandler) {
      document.removeEventListener("mousemove", throttledResizeHandler);
    }
    document.removeEventListener("mouseup", stopResize);
  }

  function updateResize(event) {
    if (isResizing.value) {
      const delta = event.clientX - startX;
      const newWidth = localLeftWidth.value + delta;
      localLeftWidth.value = newWidth < 0 ? 0 : newWidth;
      startX = event.clientX;
      emit("update:leftWidth", localLeftWidth.value);
    }
  }

  // ---------- 折叠/展开 ----------
  function toggleCollapse() {
    localLeftWidth.value = localLeftWidth.value === 0 ? 280 : 0;
    emit("update:leftWidth", localLeftWidth.value);
  }

  // ---------- 高度计算（父组件传入优先）----------
  function normalizeHeight(val) {
    if (val === undefined || val === null || val === "") return null;
    // 纯数字：单位为 px
    if (typeof val === "number") return val + "px";
    return String(val);
  }

  function applyHeightFromProps() {
    const explicit = normalizeHeight(props.wrapHeight);
    if (explicit) {
      qtWrapheight.value = explicit;
      return true;
    }
    return false;
  }

  // 高度测量目标：优先父组件指定的 class，其次 .qt-wrap / .el-main
  function findHeightTarget() {
    if (props.wrapHeightClass) {
      const el = document.querySelector(props.wrapHeightClass);
      if (el) return el;
    }
    return document.querySelector(".qt-wrap") || document.querySelector(".el-main");
  }

  /*
   * 观察高度来源元素。
   * 目标元素在 el-container 里默认被 align-items: stretch 拉伸，
   * 表格行数变少（翻页、筛选、切页签）时内容虽然变矮，但目标元素自身的盒子高度
   * 仍被左侧树撑住、尺寸没变，只观察它收不到回调，树就会停在旧的高度上、
   * 与表格底部对不齐。所以这里连目标元素的子元素一起观察，让内容收缩也能触发重算。
   */
  function observeHeightTarget(element) {
    if (!element || typeof ResizeObserver === "undefined") return false;
    try {
      resizeObserver = new ResizeObserver(() => {
        if (throttledHeightHandler) throttledHeightHandler();
      });
      resizeObserver.observe(element);
      Array.from(element.children).forEach((child) => {
        resizeObserver.observe(child);
      });
      return true;
    } catch (e) {
      void e;
      return false;
    }
  }

  function getQtWrapHeight() {
    // 父组件显式传了 wrapHeight → 直接用
    if (applyHeightFromProps()) return;

    const element = findHeightTarget();

    if (element) {
      // 临时移除高度约束以获取自然高度，修复缩小不跟随的问题
      let originalHeight = "";
      const asideEl = asideRef.value?.$el || asideRef.value;
      if (asideEl && asideEl.style) {
        originalHeight = asideEl.style.getPropertyValue('--qt-wrap-height');
        asideEl.style.setProperty('--qt-wrap-height', '0px');
      }

      const offset = typeof props.headerOffset === "number" ? props.headerOffset : 0;
      const newHeight = element.offsetHeight + offset + "px";

      if (asideEl && asideEl.style) {
        asideEl.style.setProperty('--qt-wrap-height', originalHeight);
      }

      qtWrapheight.value = newHeight;
    } else {
      qtWrapheight.value = "86vh";
    }
  }

  // 监听 wrapHeight 变化：父组件动态切换传入时立即应用
  watch(
    () => props.wrapHeight,
    () => {
      getQtWrapHeight();
    }
  );

  // 监听 headerOffset 变化：重新计算高度（仅在没传 wrapHeight 时真正生效）
  if (props.headerOffset !== undefined) {
    watch(
      () => props.headerOffset,
      () => {
        getQtWrapHeight();
      }
    );
  }

  // ---------- 生命周期：挂载监听 + 卸载清理 ----------
  onMounted(() => {
    // 立即计算一次高度（不走节流）
    getQtWrapHeight();

    // 已显式传入 wrapHeight → 不再注册 ResizeObserver / window resize，
    // 高度完全由父组件控制
    if (normalizeHeight(props.wrapHeight)) return;

    // 创建高度变化的节流版本（100ms）
    throttledHeightHandler = throttle(getQtWrapHeight, 100);

    // ResizeObserver 监听目标元素及其子元素的尺寸变化（内容收缩也要跟着重算）
    const targetElement = findHeightTarget();
    observeHeightTarget(targetElement);

  // 监听浏览器窗口大小变化
    window.addEventListener("resize", throttledHeightHandler);

    // MutationObserver 监听目标元素的出现
    if (!targetElement && props.wrapHeightClass) {
      mutObserver = new MutationObserver((mutations, obs) => {
        const el = document.querySelector(props.wrapHeightClass);
        if (el) {
          observeHeightTarget(el);
          throttledHeightHandler();
          obs.disconnect(); // 找到后断开 MutationObserver
          mutObserver = null;
        }
      });
      mutObserver.observe(document.body, {
        childList: true,
        subtree: true
      });
    }
  });

  onUnmounted(() => {
    // 清理 ResizeObserver（observe 过的元素由 disconnect 一并解除）
    if (resizeObserver) {
      resizeObserver.disconnect();
      resizeObserver = null;
    }
    // 清理 MutationObserver
    if (mutObserver) {
      mutObserver.disconnect();
      mutObserver = null;
    }
    // 清理窗口 resize
    if (throttledHeightHandler) {
      window.removeEventListener("resize", throttledHeightHandler);
      throttledHeightHandler = null;
    }
    // 兜底：如果组件卸载时还在拖拽中，清理全局监听
    stopResize();
  });

  return {
    asideRef,
    localLeftWidth,
    qtWrapheight,
    isResizing,
    startResize,
    stopResize,
    toggleCollapse,
    getQtWrapHeight,
    // 内部工具函数：供其他 composables 复用节流器
    throttle,
  };
}
