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
    <el-select v-bind="$attrs">
        <el-option
          v-for="type in typeList"
          :key="type.key"
          :label="type.label"
          :value="type.value"
        />
    </el-select>
</template>

<script setup name="QtDataSourceTypeSelect">
    import { getDatasourceTypes } from '../QtDataSourceSelect/utils';

    const props = defineProps({
        flag: {
            type: Object,
            default: undefined
        }
    });

    const typeList = computed(() => {
        return getDatasourceTypes(props.flag);
    });
</script>
