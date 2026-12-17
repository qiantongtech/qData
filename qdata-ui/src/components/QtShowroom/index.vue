<template>
  <el-tooltip :content="t('sys.showroom.menu')" placement="bottom">
    <el-dropdown class="showroom-menu" trigger="click" placement="bottom-end" @command="select">
      <button class="menu-trigger" :aria-label="t('sys.showroom.menu')">
        <el-icon :size="22"><Compass /></el-icon>
      </button>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item command="overview" :icon="Compass">{{ t('sys.showroom.overview') }}</el-dropdown-item>
          <el-dropdown-item command="manual" :icon="Reading">{{ t('sys.showroom.manual') }}</el-dropdown-item>
          <el-dropdown-item command="source" :icon="Files">{{ t('sys.showroom.source') }}</el-dropdown-item>
          <el-dropdown-item command="compare" :icon="Document" divided>{{ t('sys.showroom.compare') }}</el-dropdown-item>
          <el-dropdown-item command="contact" :icon="Headset">{{ t('sys.showroom.contact') }}</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </el-tooltip>
</template>

<script setup>
import { useI18n } from 'vue-i18n'
import { Compass, Document, Files, Headset, Reading } from '@element-plus/icons-vue'
import { useShowroom } from './showroom'

const { t } = useI18n()
const { links } = useShowroom()

function select(command) {
  window.open(links.value[command], '_blank', 'noopener,noreferrer')
}
</script>

<style scoped lang="scss">
.showroom-menu { align-self: stretch; margin: 0; }
.menu-trigger {
  display: inline-flex;
  width: 44px;
  height: 100%;
  align-items: center;
  justify-content: center;
  padding: 0;
  color: #5a5e66;
  background: transparent;
  border: 0;
  cursor: pointer;
  &:hover, &[aria-expanded="true"] { background: rgba(0, 0, 0, 0.025); }
}
</style>
