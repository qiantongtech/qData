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
    <Test
      v-if="form1.apiServiceType != '3'"
      ref="test"
      :isChange="false"
      :form="form1"
      :resTypeOptions="resTypeOptions"
      :whetherOptions="whetherOptions"
      :statusOptions="statusOptions"
    />
    <testapi
      v-if="form1.apiServiceType == '3'"
      ref="test"
      :isChange="false"
      :data="form1"
      :resTypeOptions="resTypeOptions"
      :whetherOptions="whetherOptions"
      :statusOptions="statusOptions"
    />
    <!-- Add or modify details dialog box -->

</template>

<script setup name="ComponentTwo">
import Test from '@/views/ds/api/edit/components/simulation.vue';
import testapi from '@/views/ds/api/edit/components/testApi.vue';
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
const components = { Test };
const { proxy } = getCurrentInstance();
const detailsList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const title = ref('');
const isExpandAll = ref(true);
const refreshTable = ref(true);
const props = defineProps({
    form1: {
        type: Object,
        default: () => ({})
    }
});

const data = reactive({
    form: {},
    queryParams: {
        parentId: null,
        bidId: null,
        title: null,
        content: null,
        createTime: null
    },
    rules: {
        parentId: [{ required: true, message: td('ds.api.apiDetail.simulation.nodeRequired'), trigger: 'blur' }],
        title: [{ required: true, message: td('ds.api.apiDetail.simulation.titleRequired'), trigger: 'blur' }],
        validFlag: [{ required: true, message: td('ds.api.apiDetail.simulation.validFlagRequired'), trigger: 'blur' }],
        delFlag: [{ required: true, message: td('ds.api.apiDetail.simulation.delFlagRequired'), trigger: 'blur' }],
        createTime: [{ required: true, message: td('ds.api.apiDetail.simulation.createTimeRequired'), trigger: 'blur' }],
        updateTime: [{ required: true, message: td('ds.api.apiDetail.simulation.updateTimeRequired'), trigger: 'blur' }]
    }
});

const { queryParams, form, rules } = toRefs(data);

/** Query details list */
function getList() {
    loading.value = true;
    let responseData = [
        {
            id: 1,
            parentId: 0,
            bidId: 13,
            title: '测试',
            content: '11',
            validFlag: true,
            delFlag: false,
            createBy: 'admin',
            creatorId: 1,
            createTime: '2024-12-16 12:08:41',
            updateBy: null,
            updaterId: null,
            updateTime: '2024-12-16 12:08:41',
            remark: '11'
        },
        {
            id: 2,
            parentId: 1,
            bidId: 13,
            title: '测试2',
            content: '2',
            validFlag: true,
            delFlag: false,
            createBy: 'admin',
            creatorId: 1,
            createTime: '2024-12-16 12:09:50',
            updateBy: null,
            updaterId: null,
            updateTime: '2024-12-16 12:09:50',
            remark: '2'
        }
    ];
    detailsList.value = proxy.handleTree(responseData, 'id', 'parentId');
    loading.value = false;
}

/** Query details drop-down tree structure */
function getTreeselect() { }

// Cancel button
function cancel() {
    open.value = false;
    reset();
}

// form reset
function reset() {
    form.value = {
        id: null,
        parentId: null,
        bidId: null,
        title: null,
        content: null,
        validFlag: null,
        delFlag: null,
        createBy: null,
        creatorId: null,
        createTime: null,
        updateBy: null,
        updaterId: null,
        updateTime: null,
        remark: null
    };
    proxy.resetForm('bidDetailsRef');
}

/** Search button action */
function handleQuery() {
    getList();
}

/** reset button action */
function resetQuery() {
    proxy.resetForm('queryRef');
    handleQuery();
}

/** Add button operation */
function handleAdd(row) {
    reset();
    getTreeselect();
    if (row != null && row.id) {
        form.value.parentId = row.id;
    } else {
        form.value.parentId = 0;
    }
    open.value = true;
    title.value = td('ds.api.apiDetail.simulation.addContent');
}

/** Expand/collapse operations */
function toggleExpandAll() {
    refreshTable.value = false;
    isExpandAll.value = !isExpandAll.value;
    nextTick(() => {
        refreshTable.value = true;
    });
}

getList();
</script>
