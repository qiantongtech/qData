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
  <el-dialog
    title="学生-单选"
    v-model="visible"
    width="1200px"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
    @close="cancel"
  >
    <qt-wrap
      :columns="tableColumns"
      :table-ref="tableRef"
      v-model:show-search="showSearch"
      :config="{ fullContent: false, search: true, actions: { table: { columns: false } } }"
    >
      <template #search>
        <qt-search-bar
          :params="queryParams"
          v-show="showSearch"
          ref="queryRef"
          :config="{ form: { labelPosition: labelPosition, class: 'btn-style' } }"
        >
          <template #fields>
            <el-form-item label="姓名" prop="name" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.name"
                placeholder="请输入姓名"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="性别" prop="sex" :label-position="labelPosition">
              <el-select
                style="width:240px"
                v-model="queryParams.sex"
                placeholder="请选择性别"
                clearable
              >
                <el-option
                  v-for="dict in sys_user_sex"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="年龄" prop="age" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.age"
                placeholder="请输入年龄"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="学号" prop="studentNumber" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.studentNumber"
                placeholder="请输入学号"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="班级" prop="grade" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.grade"
                placeholder="请输入班级"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="t('common.texts.createdTime')" prop="createTime" :label-position="labelPosition">
              <el-date-picker
                style="width:240px"
                clearable
                v-model="queryParams.createTime"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择创建时间"
              >
              </el-date-picker>
            </el-form-item>
          </template>
          <template #actions>
            <el-form-item :label-position="labelPosition">
              <el-button
                plain
                type="primary"
                @click="handleQuery"
                @mousedown="(e) => e.preventDefault()"
              >
                <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ t('common.button.query') }}
              </el-button>
              <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ t('common.button.reset') }}
              </el-button>
            </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="tableRef"
        stripe
        height="300px"
        :loading="loading"
        :data="dataList"
        highlight-current-row
        row-key="id"
        @current-change="handleCurrentChange"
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
              <qt-dict-tag :options="message_level" :value="scope.row.hobby ? scope.row.hobby.split(',') : []" />
        </template>

        <template #dictSex="{ row }">
          <qt-dict-tag :options="sys_user_sex" :value="row.sex" />
        </template>
      </qt-table>
    </qt-wrap>

    <template #footer>
      <div class="dialog-footer">
        <el-button size="default" @click="cancel">{{ t('common.button.cancel') }}</el-button>
        <el-button type="primary" size="default" @click="confirm">
          {{ t('common.button.confirm') }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="StudentSingle">
import { useI18n } from 'vue-i18n'

import { listStudent } from "@/api/example/genStudent/student";

  import { ref } from "vue";

const { t } = useI18n();
  const { proxy } = getCurrentInstance();

  const { sys_user_sex, message_level } = proxy.useDict('sys_user_sex', 'message_level');

  const dataList = ref([]);
  const loading = ref(true);
  const showSearch = ref(true);
  const total = ref(0);
  const data = reactive({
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
      createTime: null,
    }
  });
  const { queryParams, form} = toRefs(data);

  // -------------------------------------------
  const visible = ref(false);
  // Define radio data
  const single = ref();
  // Current interface table
  const tableRef = ref();

  const emit = defineEmits(["open", "confirm", "cancel"]);

  /** radio selected event */
  function handleCurrentChange(selection) {
    if (selection) {
      single.value = selection;
    }
  }

  /**
   * Set current row
   * @param {Object} row row object
   * @returns changes the selected object
   */
  function setCurrentRow(row) {
    if (row) {
      let data = dataList.value.filter((item) => item.id == row.id);
      tableRef.value?.elTableRef?.setCurrentRow(data[0]);
    }
  }

  /**
   * Open selection box
   * @param {Array} val array of selected objects
   */
  function open(val) {
    visible.value = true;
    single.value = val;
    resetQuery();
    getList();
  }

  /**
   * Cancel button
   * @description When canceling the button, reset all states
   */
  function cancel() {
    queryParams.value.pageNum = 1;
    proxy.resetForm("queryRef");
    visible.value = false;
  }

  /**
   * OK button
   * @description When confirming the button, emit the confirm event so that the parent component receives the selected data
   */
  function confirm() {
    if (!single.value) {
      proxy.$modal.msgWarning("请选择数据！");
      return;
    }
    emit("confirm", single.value);
    visible.value = false;
  }

  /** Query dictionary type list */
  function getList() {
    loading.value = true;
    listStudent(proxy.addDateRange(queryParams.value, daterangeCreateTime.value)).then(
        async (response) => {
          dataList.value = response.data.rows;
          total.value = response.data.total;
          loading.value = false;
          // Initialization and paging switching selection logic
          await nextTick();
          setCurrentRow(single.value);
        }
    );
  }

  /** Search button action */
  function handleQuery() {
    getList();
  }

  /** reset button action */
  function resetQuery() {
    proxy.resetForm("queryRef");
    queryParams.value.pageNum = 1;
    handleQuery();
  }

  defineExpose({ open });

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
  }
]));
</script>
