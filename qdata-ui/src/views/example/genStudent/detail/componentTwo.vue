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
    <qt-wrap
      :columns="tableColumns"
      :table-ref="sharedTableRef1"
      v-model:show-search="showSearch"
      :config="{ fullContent: false, actions: { table: { columns: false } } }"
    >
      <template #actions-data>
        <el-button type="primary" plain icon="Plus">{{ t('common.button.add') }}</el-button>
        <el-button
          type="info"
          plain
          icon="Sort"
          @click="toggleExpandAll"
        >{{ t('common.button.un_fold') }}</el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="sharedTableRef1"
        height="60vh"
        v-if="refreshTable"
        :loading="loading"
        :data="detailsList"
        row-key="id"
        :default-expand-all="isExpandAll"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :refresh="getList"
      >
        <template #actions="scope">
            <el-button link type="primary" icon="Edit">{{ t('common.button.update') }}</el-button>
            <el-button link type="primary" icon="Plus">{{ t('common.button.add') }}</el-button>
            <el-button link type="danger" icon="Delete">{{ t('common.button.delete') }}</el-button>
        </template>
      </qt-table>
    </qt-wrap>
    <!-- Add or modify details dialog box -->
</template>

<script setup name="ComponentTwo">
import { useI18n } from 'vue-i18n'

const { t } = useI18n();

const { proxy } = getCurrentInstance();

    const detailsList = ref([]);
    const open = ref(false);
    const loading = ref(true);
    const showSearch = ref(true);
    const title = ref('');
    const isExpandAll = ref(true);
    const refreshTable = ref(true);

    const props = defineProps(['bidId']);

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
            parentId: [{ required: true, message: '节点不能为空', trigger: 'blur' }],
            title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            delFlag: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }],
            createTime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
            updateTime: [{ required: true, message: '更新时间不能为空', trigger: 'blur' }]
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
    function getTreeselect() {}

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
        title.value = '新增内容';
    }

    /** Expand/collapse operations */
    function toggleExpandAll() {
        refreshTable.value = false;
        isExpandAll.value = !isExpandAll.value;
        nextTick(() => {
            refreshTable.value = true;
        });
    }

    /** Modify button actions */
    async function handleUpdate(row) {
        reset();
        await getTreeselect();
        if (row != null) {
            form.value.parentId = row.parentId;
        }
        // (row.id).then(response => {
        //   form.value = response.data;
        //   open.value = true;
        //   title.value = "Modify details";
        // });
    }

    getList();

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: "ID",
    align: "center",
    prop: "id",
    formatter: formatTableCell,
  },
  {
    label: "标题",
    prop: "title",
  },
  {
    label: "内容",
    align: "center",
    prop: "content",
    formatter: formatTableCell,
  },
  {
    label: unref(t)('common.texts.createdBy'),
    align: "center",
    prop: "createBy",
    formatter: formatTableCell,
  },
  {
    label: unref(t)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    date: "{y}-{m}-{d}",
    minWidth: 180,
  },
  {
    label: unref(t)('common.texts.remark'),
    align: "center",
    prop: "remark",
    formatter: formatTableCell,
  },
  {
    label: unref(t)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    slot: "actions",
  }
]));
</script>
