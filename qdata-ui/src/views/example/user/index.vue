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
    <div class="app-container" ref="app-container">
        <qt-wrap
          :table-ref="sharedTableRef1"
          :columns="columns"
          v-model:show-search="showSearch"
        >
          <template #search>
            <qt-search-bar
              :params="queryParams"
              ref="queryRef"
              :config="{ form: { class: 'btn-style' } }"
            >
              <template #fields>
                <el-form-item label="ID" prop="id">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.id"
                      placeholder="请输入ID"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="类型名称" prop="name" :label-position="labelPosition">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.name"
                      placeholder="请输入类型名称"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="是否有效" prop="validFlag" :label-position="labelPosition">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.validFlag"
                      placeholder="请输入是否有效"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="删除标志" prop="delFlag" :label-position="labelPosition">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.delFlag"
                      placeholder="请输入删除标志"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="创建人" prop="createBy">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.createBy"
                      placeholder="请输入创建人"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="创建人id" prop="creatorId">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.creatorId"
                      placeholder="请输入创建人id"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="创建时间" prop="createTime">
                    <el-date-picker
                      class="el-form-input-width"
                      clearable
                      v-model="queryParams.createTime"
                      type="date"
                      value-format="YYYY-MM-DD"
                      placeholder="请选择创建时间"
                    >
                    </el-date-picker>
                </el-form-item>
                <el-form-item label="更新人" prop="updateBy">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.updateBy"
                      placeholder="请输入更新人"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="更新人id" prop="updaterId">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.updaterId"
                      placeholder="请输入更新人id"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="更新时间" prop="updateTime">
                    <el-date-picker
                      class="el-form-input-width"
                      clearable
                      v-model="queryParams.updateTime"
                      type="date"
                      value-format="YYYY-MM-DD"
                      placeholder="请选择更新时间"
                    >
                    </el-date-picker>
                </el-form-item>
              </template>
              <template #actions>
                <el-form-item>
                    <el-button
                      plain
                      type="primary"
                      @click="handleQuery"
                      @mousedown="(e) => e.preventDefault()"
                    >
                        <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
                    </el-button>
                    <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                        <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
                    </el-button>
                </el-form-item>
              </template>
            </qt-search-bar>
          </template>
          <template #actions-data>
            <el-button
              type="primary"
              plain
              @click="handleAdd"
              v-hasPermi="['user:userType:add']"
              @mousedown="(e) => e.preventDefault()"
            >
                <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button
              type="primary"
              plain
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['user:userType:edit']"
              @mousedown="(e) => e.preventDefault()"
            >
                <i class="iconfont-mini icon-xiugai--copy mr5"></i>修改
            </el-button>
            <el-button
              type="danger"
              plain
              :disabled="multiple"
              @click="handleDelete"
              v-hasPermi="['user:userType:remove']"
              @mousedown="(e) => e.preventDefault()"
            >
                <i class="iconfont-mini icon-shanchu-huise mr5"></i>删除
            </el-button>
            <el-button
              type="warning"
              plain
              @click="handleExport"
              v-hasPermi="['user:userType:export']"
              @mousedown="(e) => e.preventDefault()"
            >
                <i class="iconfont-mini icon-download-line mr5"></i>导出
            </el-button>
          </template>
          <qt-table
            :columns="columns"
            ref="sharedTableRef1"
            stripe
            height="498px"
            :loading="loading"
            :data="userTypeList"
            @selection-change="handleSelectionChange"
            :default-sort="{ prop: 'createTime', order: 'descending' }"
            :refresh="getList"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :total="total"
            @pagination="getList"
          >
            <template #actions="scope">
                <!--            <el-button link type="primary" icon="View" @click="handleView(scope.row)"-->
                <!--                       v-hasPermi="['monitor:operlog:query']">Details</el-button>-->
                <el-button
                  link
                  type="primary"
                  icon="Edit"
                  @click="handleUpdate(scope.row)"
                  v-hasPermi="['user:userType:edit']"
                >修改</el-button>
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  @click="handleDelete(scope.row)"
                  v-hasPermi="['user:userType:remove']"
                >删除</el-button>
            </template>
            <template #empty>
                <div class="empty-bg">
                    <span class="empty-bg-image" aria-hidden="true"></span>
                    <p>{{td('common.noData')}}</p>
                </div>
            </template>
          </qt-table>
        </qt-wrap>

        <!-- Add or modify user type dialog box -->
        <el-dialog
          :title="title"
          v-model="open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <template #header="{ close, titleId, titleClass }">
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ title }}
                </span>
            </template>
            <el-form
              ref="userTypeRef"
              :model="form"
              :rules="rules"
              label-width="80px"
              :label-position="labelPosition"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="类型名称" prop="name">
                            <el-input v-model="form.name" placeholder="请输入类型名称" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="是否有效" prop="validFlag">
                            <el-input v-model="form.validFlag" placeholder="请输入是否有效" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="删除标志" prop="delFlag">
                            <el-input v-model="form.delFlag" placeholder="请输入删除标志" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="备注" prop="remark" :label-position="labelPosition">
                            <el-input
                                v-model="form.remark"
                                type="textarea"
                                placeholder="请输入内容"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="default" @click="cancel">取 消</el-button>
                    <el-button
                      type="primary"
                      size="default"
                      :loading="submitLoading"
                      @click="submitForm"
                    >确 定</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="UserType">
    import {
        listUserType,
        getUserType,
        delUserType,
        addUserType,
        updateUserType
    } from '@/api/example/user/userType';
    import useDefaultLang from "@/composables/useDefaultLang";

    const { td } = useDefaultLang();
    const { proxy } = getCurrentInstance();
    const submitLoading = ref(false);

    const userTypeList = ref([]);

    // Show hidden information
    const columns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    align: "center",
    minWidth: 55,
  },
  {
    label: "ID",
    align: "center",
    prop: "id",
  },
  {
    label: "类型名称",
    align: "center",
    prop: "name",
    formatter: formatTableCell,
  },
  {
    label: "是否有效",
    align: "center",
    prop: "validFlag",
    formatter: formatTableCell,
  },
  {
    label: "删除标志",
    align: "center",
    prop: "delFlag",
    formatter: formatTableCell,
  },
  {
    label: "创建人",
    align: "center",
    prop: "createBy",
    formatter: formatTableCell,
  },
  {
    label: "创建人id",
    align: "center",
    prop: "creatorId",
    formatter: formatTableCell,
  },
  {
    label: "创建时间",
    align: "center",
    prop: "createTime",
    width: 180,
    sortable: true,
    date: "{y}-{m}-{d}",
    minWidth: 180,
  },
  {
    label: "更新人",
    align: "center",
    prop: "updateBy",
    formatter: formatTableCell,
  },
  {
    label: "更新人id",
    align: "center",
    prop: "updaterId",
    formatter: formatTableCell,
  },
  {
    label: "更新时间",
    align: "center",
    prop: "updateTime",
    width: 180,
    sortable: true,
    date: "{y}-{m}-{d}",
    minWidth: 180,
  },
  {
    label: "备注",
    align: "center",
    prop: "remark",
    formatter: formatTableCell,
  },
  {
    label: "操作",
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 240,
    slot: "actions",
    minWidth: 240,
  }
]));

    const open = ref(false);
    const loading = ref(true);
    const showSearch = ref(true);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const total = ref(0);
    const title = ref('');

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            id: null,
            name: null,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null
        },
        rules: {}
    });

    const { queryParams, form, rules } = toRefs(data);

    /** Query user type list */
    function getList() {
        loading.value = true;
        // listUserType(queryParams.value).then(response => {
        let response = {
            data: {}
        };
        (response.data = {
            rows: [
                {
                    id: 1,
                    name: '测试模版',
                    content: '${test}测试模版',
                    category: 0,
                    msgLevel: 0,
                    validFlag: true,
                    delFlag: false,
                    createBy: '',
                    creatorId: 1,
                    createTime: '2024-11-01',
                    updateBy: null,
                    updaterId: 1,
                    updateTime: '2024-11-08',
                    remark: null
                },
                {
                    id: 2,
                    name: '测试',
                    content: '2',
                    category: 0,
                    msgLevel: 0,
                    validFlag: true,
                    delFlag: false,
                    createBy: 'admin',
                    creatorId: 1,
                    createTime: '2024-11-20',
                    updateBy: null,
                    updaterId: null,
                    updateTime: '2024-11-20',
                    remark: null
                }
            ],
            total: 2
        }),
            (userTypeList.value = response.data.rows);
        total.value = response.data.total;
        loading.value = false;
        // });
    }

    // Cancel button
    function cancel() {
        open.value = false;
        reset();
    }

    // form reset
    function reset() {
        form.value = {
            id: null,
            name: null,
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
        proxy.resetForm('userTypeRef');
    }

    /** Search button action */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        getList();
    }

    /** reset button action */
    function resetQuery() {
        proxy.resetForm('queryRef');
        handleQuery();
    }

    // Multiple selection box selected data
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** Add button operation */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '新增用户类型';
    }

    /** Modify button actions */
    function handleView(row) {
        proxy.$router.push('/example/complexdetails'); // internal page path
    }

    /** Modify button actions */
    function handleUpdate(row) {
        reset();
        const _id = row.id || ids.value;
        getUserType(_id).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改用户类型';
        });
    }

    /** submit button */
    function submitForm() {
        if (submitLoading.value) return;
        submitLoading.value = true;
        proxy.$refs['userTypeRef'].validate((valid) => {
            if (valid) {
                if (form.value.id != null) {
                    updateUserType(form.value).then((response) => {
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        getList();
                        submitLoading.value = false;
                    }).catch(() => {
                        submitLoading.value = false;
                    });
                } else {
                    addUserType(form.value).then((response) => {
                        proxy.$modal.msgSuccess('新增成功');
                        open.value = false;
                        getList();
                        submitLoading.value = false;
                    }).catch(() => {
                        submitLoading.value = false;
                    });
                }
            } else {
                submitLoading.value = false;
            }
        });
    }

    /** Delete button action */
    function handleDelete(row) {
        const _ids = row.id || ids.value;
        proxy.$modal
            .confirm('是否确认删除用户类型编号为"' + _ids + '"的数据项？')
            .then(function () {
                return delUserType(_ids);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    /** Export button action */
    function handleExport() {
        proxy.download(
            'example/userType/export',
            {
                ...queryParams.value
            },
            `userType_${new Date().getTime()}.xlsx`
        );
    }

    getList();

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}
</script>

<style scoped lang="scss">
    .app-container {
        background-color: var(--qt-page-background);
        padding: 0px;
    }
    .pagecont-top {
        padding: 15px 15px 1px 15px;
        background-color: var(--qt-surface-background);
        border-radius: var(--qt-radius-small);
        box-shadow: 2px 2px 2px 1px rgba(0, 0, 0, 0.1);
    }
    .pagecont-bottom {
        margin-top: 15px;
        padding: 13px 15px;
        background-color: var(--qt-surface-background);
        border-radius: var(--qt-radius-small);
        box-shadow: 2px 2px 2px 1px rgba(0, 0, 0, 0.1);
    }
</style>
