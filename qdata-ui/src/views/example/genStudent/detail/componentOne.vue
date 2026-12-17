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
      :table-ref="sharedTableRef1"
      :columns="columns"
      v-model:show-search="showSearch"
      :config="{ fullContent: false }"
    >
      <template #actions-data>
        <el-button
          type="primary"
          plain
          @click="handleAdd"
          v-hasPermi="['genStudent:student:add']"
          @mousedown="(e) => e.preventDefault()"
        >
            <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
          type="warning"
          plain
          @click="handleExport"
          v-hasPermi="['genStudent:student:export']"
          @mousedown="(e) => e.preventDefault()"
        >
            <i class="iconfont-mini icon-download-line mr5"></i>导出
        </el-button>
      </template>
      <qt-table
        :columns="columns"
        ref="sharedTableRef1"
        stripe
        height="374px"
        :loading="loading"
        :data="studentList"
        @selection-change="handleSelectionChange"
        :default-sort="defaultSort"
        @sort-change="handleSortChange"
        :refresh="getList"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #pictureUrl="scope">
            <qt-image-preview :src="scope.row.pictureUrl" :width="50" :height="50" />
        </template>
        <template #hobby="scope">
            <qt-dict-tag
                :options="message_level"
                :value="scope.row.hobby ? scope.row.hobby.split(',') : []"
            />
        </template>
        <template #actions="scope">
            <el-button
              link
              type="primary"
              icon="view"
              @click="handleDetail(scope.row)"
              v-hasPermi="['genStudent:student:edit']"
            >详情</el-button>
            <el-button
              link
              type="primary"
              icon="Edit"
              @click="handleUpdate(scope.row)"
              v-hasPermi="['genStudent:student:edit']"
            >修改</el-button>
            <el-button
              link
              type="danger"
              icon="Delete"
              @click="handleDelete(scope.row)"
              v-hasPermi="['genStudent:student:remove']"
            >删除</el-button>
        </template>
        <template #empty>
            <div class="empty-bg">
                <span class="empty-bg-image" aria-hidden="true"></span>
                <p>{{td('common.noData')}}</p>
            </div>
        </template>

        <template #dictSex="{ row }">
          <qt-dict-tag :options="sys_user_sex" :value="row.sex" />
        </template>
      </qt-table>
    </qt-wrap>

    <!-- Add or modify student dialog box -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ title }}
            </span>
        </template>
        <el-form
          ref="studentRef"
          :model="form"
          :rules="rules"
          label-width="80px"
          :label-position="labelPosition"
        >
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="姓名" prop="name" :label-position="labelPosition">
                        <el-input v-model="form.name" placeholder="请输入姓名" />
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item label="学生照" prop="pictureUrl" :label-position="labelPosition">
                        <qt-image-upload v-model="form.pictureUrl" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="教育经历" :label-position="labelPosition">
                        <qt-rich-text-editor v-model="form.experience" :min-height="192" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="性别" prop="sex" :label-position="labelPosition">
                        <el-select v-model="form.sex" placeholder="请选择性别">
                            <el-option
                              v-for="dict in sys_user_sex"
                              :key="dict.value"
                              :label="dict.label"
                              :value="parseInt(dict.value)"
                            ></el-option>
                        </el-select>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="年龄" prop="age" :label-position="labelPosition">
                        <el-input v-model="form.age" placeholder="请输入年龄" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="学号" prop="studentNumber" :label-position="labelPosition">
                        <el-input v-model="form.studentNumber" placeholder="请输入学号" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="班级" prop="grade" :label-position="labelPosition">
                        <el-input v-model="form.grade" placeholder="请输入班级" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="爱好" prop="hobby" :label-position="labelPosition">
                        <el-checkbox-group v-model="form.hobby">
                            <el-checkbox
                                v-for="dict in message_level"
                                :key="dict.value"
                                :value="dict.value"
                            >
                                {{ dict.label }}
                            </el-checkbox>
                        </el-checkbox-group>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="备注" prop="remark" :label-position="labelPosition">
                        <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button size="default" @click="cancel">取 消</el-button>
                <el-button type="primary" size="default" @click="submitForm">确 定</el-button>
            </div>
        </template>
    </el-dialog>

    <!-- Student details dialog -->
    <el-dialog
      :title="title"
      v-model="openDetail"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ title }}
            </span>
        </template>
        <el-form
          ref="studentRef"
          :model="form"
          label-width="80px"
          :label-position="labelPosition"
        >
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="姓名" prop="name" :label-position="labelPosition">
                        <div>
                            {{ form.name }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="学生照" prop="pictureUrl" :label-position="labelPosition">
                        <qt-image-preview :src="form.pictureUrl" :width="50" :height="50" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="教育经历" :label-position="labelPosition">
                        <div v-html="form.experience"></div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="性别" prop="sex" :label-position="labelPosition">
                        <qt-dict-tag :options="sys_user_sex" :value="form.sex" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="年龄" prop="age" :label-position="labelPosition">
                        <div>
                            {{ form.age }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="学号" prop="studentNumber" :label-position="labelPosition">
                        <div>
                            {{ form.studentNumber }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="班级" prop="grade" :label-position="labelPosition">
                        <div>
                            {{ form.grade }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="爱好" prop="hobby" :label-position="labelPosition">
                        <qt-dict-tag :options="message_level" :value="form.hobby" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="备注" prop="remark" :label-position="labelPosition">
                        <div>
                            {{ form.remark }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button size="default" @click="cancel">关 闭</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="ComponentOne">
    import {
        listStudent,
        getStudent,
        delStudent,
        addStudent,
        updateStudent
    } from '@/api/example/genStudent/student';
    import useDefaultLang from "@/composables/useDefaultLang";

    const { td } = useDefaultLang();
    const { proxy } = getCurrentInstance();
    const { sys_user_sex, message_level } = proxy.useDict('sys_user_sex', 'message_level');

    const studentList = ref([]);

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
    label: "姓名",
    align: "center",
    prop: "name",
    formatter: formatTableCell,
  },
  {
    label: "学生照",
    align: "center",
    width: 100,
    columnKey: "pictureUrl",
    slot: "pictureUrl",
    minWidth: 100,
  },
  {
    label: "教育经历",
    align: "center",
    prop: "experience",
    formatter: formatTableCell,
  },
  {
    label: "性别",
    align: "center",
    columnKey: "sex",
    slot: "dictSex",
  },
  {
    label: "年龄",
    align: "center",
    prop: "age",
    formatter: formatTableCell,
  },
  {
    label: "学号",
    align: "center",
    prop: "studentNumber",
    formatter: formatTableCell,
  },
  {
    label: "班级",
    align: "center",
    prop: "grade",
    formatter: formatTableCell,
  },
  {
    label: "爱好",
    align: "center",
    columnKey: "hobby",
    slot: "hobby",
  },
  {
    label: "创建人",
    align: "center",
    prop: "createBy",
    formatter: formatTableCell,
  },
  {
    label: "创建时间",
    align: "center",
    prop: "createTime",
    width: 180,
    sortable: "custom",
    sortOrders: ['descending', 'ascending'],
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
    const openDetail = ref(false);
    const loading = ref(true);
    const showSearch = ref(true);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const total = ref(0);
    const title = ref('');
    const defaultSort = ref({ prop: 'createTime', order: 'desc' });

    const data = reactive({
        studentDetail: {},
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            name: null,
            pictureUrl: null,
            experience: null,
            sex: null,
            age: null,
            studentNumber: null,
            grade: null,
            hobby: null,
            createTime: null
        },
        rules: {
            name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
            age: [{ required: true, message: '年龄不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            delFlag: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }],
            createTime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
            updateTime: [{ required: true, message: '更新时间不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, studentDetail, rules } = toRefs(data);

    /** Query student list */
    function getList() {
        loading.value = true;
        listStudent(queryParams.value).then((response) => {
            studentList.value = response.data.rows;
            total.value = response.data.total;
            loading.value = false;
        });
    }

    // Cancel button
    function cancel() {
        open.value = false;
        openDetail.value = false;
        reset();
    }

    // form reset
    function reset() {
        form.value = {
            id: null,
            name: null,
            pictureUrl: null,
            experience: null,
            sex: null,
            age: null,
            studentNumber: null,
            grade: null,
            hobby: [],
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
        proxy.resetForm('studentRef');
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

    /** Sorting trigger events */
    function handleSortChange(column, prop, order) {
        queryParams.value.orderByColumn = column.prop;
        queryParams.value.isAsc = column.order;
        getList();
    }

    /** Add button operation */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '新增学生';
    }

    /** Modify button actions */
    function handleUpdate(row) {
        reset();
        const _id = row.id || ids.value;
        getStudent(_id).then((response) => {
            form.value = response.data;
            form.value.hobby = form.value.hobby.split(',');
            open.value = true;
            title.value = '修改学生';
        });
    }

    /** Detail button operation */
    function handleDetail(row) {
        reset();
        const _id = row.id || ids.value;
        getStudent(_id).then((response) => {
            form.value = response.data;
            form.value.hobby = form.value.hobby.split(',');
            openDetail.value = true;
            title.value = '学生详情';
        });
    }

    /** submit button */
    function submitForm() {
        proxy.$refs['studentRef'].validate((valid) => {
            if (valid) {
                form.value.hobby = form.value.hobby.join(',');
                if (form.value.id != null) {
                    updateStudent(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('修改成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {
                            form.value.hobby = form.value.hobby.split(',').map(String);
                        });
                } else {
                    addStudent(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('新增成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {
                            form.value.hobby = form.value.hobby.split(',').map(String);
                        });
                }
            }
        });
    }

    /** Delete button action */
    function handleDelete(row) {
        const _ids = row.id || ids.value;
        proxy.$modal
            .confirm('是否确认删除学生编号为"' + _ids + '"的数据项？')
            .then(function () {
                return delStudent(_ids);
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
            'example/student/export',
            {
                ...queryParams.value
            },
            `student_${new Date().getTime()}.xlsx`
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
