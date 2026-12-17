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
  <Teleport to="body">
    <div
      v-if="visible"
      ref="menuRef"
      class="dq-node-menu"
      :style="position"
      @click.stop
      @contextmenu.prevent
    >
      <div v-if="title" class="dq-node-menu-title" :title="title">
        <img v-if="titleIcon" :src="titleIcon" alt="" />
        <span>{{ title }}</span>
      </div>
      <template v-for="group in groups" :key="group.key">
        <div class="dq-node-menu-group">
          <div v-if="group.label" class="dq-node-menu-group-label">{{ group.label }}</div>
          <button
            v-for="item in group.items"
            :key="item.command"
            class="dq-node-menu-item"
            type="button"
            :disabled="item.disabled"
            @click="handleClick(item)"
          >
            <el-icon v-if="item.iconComponent" class="dq-node-menu-icon"><component :is="item.iconComponent" /></el-icon>
            <img v-else-if="item.icon" :src="item.icon" alt="" />
            <span class="dq-node-menu-label">{{ item.label }}</span>
            <span v-if="item.hint" class="dq-node-menu-hint">{{ item.hint }}</span>
          </button>
        </div>
      </template>
    </div>
  </Teleport>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";

const props = defineProps({
  visible: { type: Boolean, default: false },
  x: { type: Number, default: 0 },
  y: { type: Number, default: 0 },
  title: { type: String, default: "" },
  titleIcon: { type: String, default: "" },
  /** [{ key, label?, items: [{ command, label, icon?, iconComponent?, hint?, disabled? }] }] */
  groups: { type: Array, default: () => [] },
});
const emit = defineEmits(["command", "close"]);

const menuRef = ref(null);
const position = ref({});

// 贴边时自动翻转，避免菜单超出可视区域
watch(
  () => [props.visible, props.x, props.y],
  async () => {
    if (!props.visible) return;
    position.value = { left: `${props.x}px`, top: `${props.y}px`, visibility: "hidden" };
    await nextTick();
    const rect = menuRef.value?.getBoundingClientRect();
    if (!rect) return;
    const left = props.x + rect.width > window.innerWidth - 8 ? Math.max(8, props.x - rect.width) : props.x;
    const top = props.y + rect.height > window.innerHeight - 8 ? Math.max(8, window.innerHeight - rect.height - 8) : props.y;
    position.value = { left: `${left}px`, top: `${top}px` };
  }
);

function handleClick(item) {
  if (item.disabled) return;
  emit("command", item.command);
  emit("close");
}

function close() {
  if (props.visible) emit("close");
}

function onKeydown(e) {
  if (e.key === "Escape") close();
}

onMounted(() => {
  window.addEventListener("click", close);
  window.addEventListener("resize", close);
  window.addEventListener("keydown", onKeydown);
  window.addEventListener("scroll", close, true);
});
onBeforeUnmount(() => {
  window.removeEventListener("click", close);
  window.removeEventListener("resize", close);
  window.removeEventListener("keydown", onKeydown);
  window.removeEventListener("scroll", close, true);
});
</script>

<style lang="scss">
/* Teleport 到 body，样式不能使用 scoped */
.dq-node-menu {
  position: fixed;
  z-index: 3000;
  min-width: 208px;
  max-width: 280px;
  padding: var(--qt-space-1) 0;
  background: var(--qt-surface-background);
  border: 1px solid var(--qt-border-color);
  border-radius: var(--qt-radius-medium);
  box-shadow: var(--el-box-shadow-light);
  font-family: var(--qt-font-family);
  box-sizing: border-box;
}

.dq-node-menu-title {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  height: 32px;
  padding: 0 var(--qt-space-3);
  margin-bottom: var(--qt-space-1);
  border-bottom: 1px solid var(--qt-divider-color);
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-medium);

  img {
    width: 16px;
    height: 16px;
    flex-shrink: 0;
  }

  span {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.dq-node-menu-group + .dq-node-menu-group {
  margin-top: var(--qt-space-1);
  padding-top: var(--qt-space-1);
  border-top: 1px solid var(--qt-divider-color);
}

.dq-node-menu-group-label {
  height: 24px;
  padding: 0 var(--qt-space-3);
  color: var(--qt-text-secondary);
  font-size: 12px;
  line-height: 24px;
}

.dq-node-menu-item {
  width: 100%;
  height: 34px;
  padding: 0 var(--qt-space-3);
  border: 0;
  background: transparent;
  color: var(--qt-text-primary);
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  font-family: inherit;
  font-size: var(--qt-font-size-base);
  text-align: left;
  cursor: pointer;

  img,
  .dq-node-menu-icon {
    width: 16px;
    height: 16px;
    font-size: 16px;
    flex-shrink: 0;
    object-fit: contain;
  }

  .dq-node-menu-icon {
    color: var(--qt-text-regular);
  }

  .dq-node-menu-label {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .dq-node-menu-hint {
    color: var(--qt-text-secondary);
    font-size: 12px;
  }

  &:hover:not(:disabled) {
    color: var(--el-color-primary);
    background: var(--el-color-primary-light-9);

    .dq-node-menu-icon {
      color: var(--el-color-primary);
    }
  }

  &:disabled {
    color: var(--qt-text-secondary);
    cursor: not-allowed;

    img {
      filter: grayscale(1);
      opacity: 0.4;
    }
  }
}
</style>
