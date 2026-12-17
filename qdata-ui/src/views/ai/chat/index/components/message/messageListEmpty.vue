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

<!-- Display the prompt list when the message list is empty -->
<template>
  <div class="chat-empty">
    <!-- title -->
    <div class="center-container">
      <div class="title">
        <img src="@/assets/modules/ai/icons/icon-brand-gpt-new.svg" width="44px" />
        <span>{{ td('ai.chat.welcomeGreeting') }}</span>
      </div>
      <div class="subheading">{{ td('ai.chat.welcomeSubheading') }}</div>
      <el-footer class="footer-container">
        <form class="prompt-from">
          <el-input
            type="textarea"
            :autosize="{ minRows: 3 }"
            class="prompt-input"
            v-model="value"
            @keydown.enter.exact="handleSendByKeydown"
            @keydown.shift.enter.exact="addNewLine"
            :placeholder="td('ai.chat.inputPlaceholder')"
          />
          <div class="prompt-btns">
            <div class="footer-left">
              <el-select
                v-model="selectedModelId"
                :placeholder="td('ai.chat.selectModel')"
                size="default"
                class="model-select"
                popper-class="ai-model-select-popper"
              >
                <template #prefix>
                  <img :src="selectedModelIcon" class="model-icon" />
                </template>
                <el-option
                  v-for="item in modelList"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                >
                  <template #default>
                    <div class="model-option">
                      <img
                        :src="getModelIconByPlatform(item.platform)"
                        class="model-option-icon"
                      />
                      <span>{{ item.name }}</span>
                    </div>
                  </template>
                </el-option>
              </el-select>
              <el-select
                v-model="chatType"
                :placeholder="td('ai.chat.answerType')"
                size="default"
                class="chat-type-select"
                popper-class="ai-chat-type-select-popper"
              >
                <template #prefix>
                  <el-icon class="chat-type-icon">
                    <component
                      :is="
                        chatType
                          ? CHAT_TYPES.find((t) => t.value === chatType)
                              ?.icon || Plus
                          : Plus
                      "
                    />
                  </el-icon>
                </template>
                <el-option
                  v-for="item in CHAT_TYPES"
                  :key="item.value"
                  :value="item.value"
                  :label="td(item.labelKey, item.label)"
                  :disabled="item.disabled"
                >
                  <template #default>
                    <div class="chat-type-option">
                      <el-icon class="chat-type-option-icon">
                        <component :is="item.icon" />
                      </el-icon>
                      <span>{{ td(item.labelKey, item.label) }}</span>
                    </div>
                  </template>
                </el-option>
              </el-select>
            </div>
            <div class="footer-right">
              <img
                src="@/assets/modules/ai/images/action-send.png"
                class="btn-send"
                @click="handlerPromptClick"
              />
            </div>
          </div>
        </form>
      </el-footer>
    </div>
    <div class="ai-disclaimer">
      {{ td('ai.chat.disclaimer') }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, getCurrentInstance } from "vue";

import { CHAT_TYPES } from "../../constants";
import defaultModelIcon from "@/assets/modules/ai/icons/icon-brand-gpt-new.svg";
import deepseekIcon from "@/assets/modules/ai/icons/icon-brand-deepseek.svg";
import tongyiIcon from "@/assets/modules/ai/icons/icon-brand-tongyi.svg";

import { Plus } from "@element-plus/icons-vue";

import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();

const emits = defineEmits([
  "onPrompt",
  "enter",
  "shiftEnter",
  "update:modelValue",
  "update:selectedModelId",
  "update:chatType",
]);
const props = defineProps({
  modelValue: { type: String, default: undefined },
  datasourceId: { type: [String, Number], default: undefined },
  factTableName: { type: String, default: undefined },
  dimensionTableNames: { type: Array, default: undefined },
  modelList: {
    type: Array,
    default: () => [],
  },
  selectedModelId: { type: [String, Number], default: undefined },
  chatType: { type: String, default: undefined },
});

const { proxy } = getCurrentInstance();
const message = proxy.$modal; // Message pop-up window

const value = computed({
  get: () => props.modelValue,
  set: (val) => emits("update:modelValue", val),
});

const selectedModelId = computed({
  get: () => props.selectedModelId,
  set: (val) => emits("update:selectedModelId", val),
});

const chatType = computed({
  get: () => props.chatType,
  set: (val) => emits("update:chatType", val),
});

const getModelIconByPlatform = (platform) => {
  const p = String(platform || "")
    .trim()
    .toLowerCase();
  if (!p) return defaultModelIcon;
  if (p.includes("deepseek")) return deepseekIcon;
  if (
    p.includes("tongyi") ||
    p.includes("qwen") ||
    p.includes("dashscope") ||
    p.includes("aliyun") ||
    p.includes("alibaba")
  ) {
    return tongyiIcon;
  }
  return defaultModelIcon;
};

const selectedModel = computed(() => {
  const id = selectedModelId.value;
  if (id == null) return null;
  return (
    props.modelList.find((m) => m?.id === id) ||
    props.modelList.find((m) => String(m?.id) === String(id)) ||
    null
  );
});

const selectedModelIcon = computed(() =>
  getModelIconByPlatform(selectedModel.value?.platform)
);

onMounted(() => {
  // getModelList(); // No longer obtain the model list internally, but pass it in through props
});

/** Select prompt and click */
const handlerPromptClick = async () => {
  if (!props.datasourceId || !props.factTableName) {
    message.msgWarning(td('ai.chat.configureDataScopeFirst'));
    return;
  }
  emits("onPrompt", value.value, selectedModelId.value, chatType.value);
};

const handleSendByKeydown = async (event) => {
  if (!props.datasourceId || !props.factTableName) {
    message.msgWarning(td('ai.chat.configureDataScopeFirst'));
    return;
  }
  emits("enter", event, selectedModelId.value, chatType.value);
};

const addNewLine = async (event) => {
  emits("shiftEnter", event);
};
</script>

<style scoped lang="scss">
.chat-empty {
  position: relative;
  display: flex;
  flex-direction: row;
  justify-content: center;
  width: 100%;
  height: 100%;

  .center-container {
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;

    .title {
      text-align: center;
      font-weight: 600;
      font-size: 22px;
      color: #000000;
      font-style: normal;
      text-transform: none;
      display: flex;
      align-items: center;
      justify-content: center;
      img {
        margin-right: 13px;
      }
    }
    .subheading {
      font-weight: var(--qt-font-weight-medium);
      font-size: 15px;
      color: #6b6b6b;
      text-align: center;
      font-style: nor mal;
      text-transform: none;
    }
    // bottom
    .footer-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      height: auto;
      margin: 0;
      padding: 0;

      .prompt-from {
        display: flex;
        flex-direction: column;
        margin: 10px var(--qt-space-5) 10px;
        padding: 9px 10px;
        width: 676px;
        min-height: 131px;
        background: #f0f0f6;
        border-radius: var(--qt-radius-medium);
        border: 1px solid #eef1f5;
        &:focus-within {
          border-color: #535bf2;
          box-shadow: 0 4px 16px rgba(64, 158, 255, 0.08);
        }
      }

      .prompt-input {
        margin-bottom: var(--qt-space-2);
        :deep(.el-textarea__inner) {
          box-shadow: none;
          resize: none;
          padding: 0;
          background: transparent;
          color: #303133;
          &::placeholder {
            font-size: 15px;
          }
        }
      }

      .prompt-input:focus {
        outline: none;
      }

      .prompt-btns {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: var(--qt-space-2);

        .footer-left {
          display: flex;
          align-items: center;
          gap: var(--qt-space-3);

          .chat-type-tag-doubao {
            display: flex;
            align-items: center;
            background: var(--qt-surface-background);
            border-radius: var(--qt-radius-small);
            padding: 0 10px;
            height: 32px;
            cursor: pointer;
            transition: all 0.2s;
            border: 1px solid var(--qt-border-color);
            gap: var(--qt-space-2);
            box-sizing: border-box;

            &:hover {
              background: #f4f6f8;
              border-color: #409eff;
            }

            &.placeholder {
              width: auto;
              padding: 0 10px;
              justify-content: center;
              border-radius: var(--qt-radius-small);
              background: var(--qt-surface-background);
              .icon-switch-only {
                color: var(--qt-text-regular);
                font-size: 16px;
              }
            }

            .content-part {
              display: flex;
              align-items: center;
              gap: 6px;

              .icon-light {
                color: #409eff;
                font-size: var(--qt-font-size-base);
                display: flex;
                align-items: center;
              }

              .type-text {
                color: #303133;
                font-size: 13px;
                font-weight: var(--qt-font-weight-medium);
              }

              .icon-close {
                color: var(--qt-text-secondary);
                font-size: 12px;
                padding: 2px;
                border-radius: var(--qt-radius-medium);
                transition: all 0.2s;
                &:hover {
                  background-color: #ff4d4f;
                  color: var(--qt-text-inverse);
                }
              }
            }
          }
        }

        .footer-right {
          display: flex;
          align-items: center;
          gap: var(--qt-space-3);

          .btn-send {
            height: var(--qt-control-height);
            border-radius: 6px;
          }
        }

        .model-select {
          width: 150px;
          :deep(.el-input__wrapper) {
            background-color: var(--qt-surface-background);
            box-shadow: none !important;
            border: 1px solid var(--qt-border-color);
            border-radius: var(--qt-radius-medium);
            padding: 0 10px;
            height: var(--qt-control-height);
            transition: all 0.2s;
            &:hover {
              border-color: #409eff;
            }
          }
          :deep(.el-input__prefix) {
            display: flex;
            align-items: center;
          }
          :deep(.el-input__inner) {
            font-size: 13px;
            color: var(--qt-text-regular);
            font-weight: var(--qt-font-weight-medium);
          }
          .model-icon {
            width: 16px;
            height: 16px;
            margin-right: var(--qt-space-1);
            display: block;
            transform: translateY(2px);
          }
        }

        .chat-type-select {
          width: 130px;
          :deep(.el-input__wrapper) {
            background-color: var(--qt-surface-background);
            box-shadow: none !important;
            border: 1px solid var(--qt-border-color);
            border-radius: var(--qt-radius-medium);
            padding: 0 10px;
            height: var(--qt-control-height);
            transition: all 0.2s;
            &:hover {
              border-color: #409eff;
            }
          }
          :deep(.el-input__prefix) {
            display: flex;
            align-items: center;
          }
          :deep(.el-input__inner) {
            font-size: 13px;
            color: var(--qt-text-regular);
            font-weight: var(--qt-font-weight-medium);
          }
          :deep(.chat-type-icon) {
            color: #409eff;
            font-size: var(--qt-font-size-base);
            display: flex;
            align-items: center;
            margin-right: var(--qt-space-1);
            transform: translateY(1px);
          }
        }
      }
    }
  }

  .ai-disclaimer {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    text-align: center;
    font-size: 12px;
    color: #999;
    margin-bottom: 15px;
  }
}

.skeleton-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  padding: var(--qt-space-5);
  box-sizing: border-box;

  .skeleton-image {
    width: 44px;
    height: 44px;
    margin-bottom: 11px;
    border-radius: 50%;
  }

  .skeleton-title {
    width: 300px;
    height: 22px;
    margin-bottom: 11px;
  }

  .skeleton-subtitle {
    width: 200px;
    height: 15px;
    margin-bottom: 50px;
  }

  .skeleton-footer {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 676px;
    padding: 9px 10px;
    background: #f0f0f6;
    border-radius: var(--qt-radius-medium);
    border: 1px solid #eef1f5;

    .skeleton-textarea {
      width: 100%;
      height: 70px;
      margin-bottom: var(--qt-space-2);
    }

    .skeleton-buttons {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
      padding-top: var(--qt-space-2);

      .skeleton-select {
        width: 150px;
        height: var(--qt-control-height);
        border-radius: var(--qt-radius-medium);
      }

      .skeleton-send-button {
        width: 32px;
        height: var(--qt-control-height);
        border-radius: 6px;
      }
    }
  }
}

:global(.ai-model-select-popper .el-select-dropdown__item) {
  display: flex;
  align-items: center;
}

:global(.ai-model-select-popper .model-option) {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  width: 100%;
}

:global(.ai-model-select-popper .model-option-icon) {
  width: 16px;
  height: 16px;
  flex: 0 0 16px;
  display: block;
  transform: translateY(2px);
}

:global(.ai-model-select-popper .model-option span) {
  line-height: 16px;
}

:global(.ai-chat-type-select-popper .el-select-dropdown__item) {
  display: flex;
  align-items: center;
}

:global(.ai-chat-type-select-popper .chat-type-option) {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  width: 100%;
}

:global(.ai-chat-type-select-popper .chat-type-option-icon) {
  font-size: var(--qt-font-size-base);
  display: flex;
  align-items: center;
}

:global(.ai-chat-type-select-popper .chat-type-option span) {
  line-height: 16px;
}
</style>
