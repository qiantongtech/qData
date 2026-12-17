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
    <el-select v-bind="$attrs" @change="handleDatasourceChange">
        <el-option
          v-for="source in store.datasources"
          :key="source.id"
          :label="source.datasourceName"
          :value="source.id"
          :disabled="source.disabled"
        />
    </el-select>
</template>

<script setup name="QtDataSourceSelect">
    import { reactive } from 'vue';

    import { getDatasourceData, getAvailableDatasource } from './utils';
    import useUserStore from '@/store/system/user';

    const props = defineProps({
        flag: {
            type: String,
            default: undefined
        },
        data: {
            type: Array,
            default: undefined
        },
        project: {
            type: Boolean
        }
    });

    const emits = defineEmits(['change']);

    const userStore = useUserStore();

    const store = reactive({
        types: [],
        datasources: []
    });

    function initDatasourceData() {
        if (props.data) {
            store.datasources = data;
            return;
        }
        const params = {};
        params.pageNum = 1;
        params.pageSize = 9999;
        if (props.project) {
            params.projectId = userStore.projectId;
            params.projectCode = userStore.projectCode;
        }
        getDatasourceData(params).then((data) => {
            store.datasources = getAvailableDatasource(data, props.flag);
        });
    }

    function handleDatasourceChange(id) {
        const source = store.datasources.find((item) => item.id === id);
        emits('change', id, source);
    }

    initDatasourceData();
</script>
