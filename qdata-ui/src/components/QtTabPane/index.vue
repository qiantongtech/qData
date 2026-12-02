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
    <el-tab-pane v-bind="$attrs">
        <template #default="scope">
            <slot name="default" v-bind="scope" />
        </template>

        <template #label>
            <div class="label-wrap">
                <slot name="label" >
                    {{ $attrs.label }}
                </slot>
                <el-tooltip
                    v-bind="props.tip"
                    :effect="props.tip.effect || 'light'"
                    :placement="props.tip.placement || 'top'"
                    v-if="props.tip && Object.keys(props.tip).length"
                >
                    <el-icon class="tip-icon"> <InfoFilled /> </el-icon>
                    <template #content v-if="props.tip.custom">
                        <div class="tip-content" v-html="props.tip.content"></div>
                    </template>
                </el-tooltip>
            </div>
        </template>
    </el-tab-pane>
</template>

<script setup name="QtTabPane">
    const props = defineProps({
        tip: {
            type: Object
        }
    });
</script>

<style lang="scss" scoped>
    .label-wrap{
        display: flex;
        align-items: center;
        gap: 2px;
        .el-icon{
             color: #888;
        }
    }
</style>
