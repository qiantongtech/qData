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
      :columns="tableColumns"
      :table-ref="listTableRef"
      v-model:show-search="showSearch"
      :config="{ actions: { table: { columns: false } } }"
    >
      <template #search>
        <qt-search-bar
          :params="queryParams"
          ref="queryRef"
          :config="{ form: { class: 'btn-style' } }"
          @query="handleQuery"
          @reset="resetQuery"
        >
          <template #fields>
            <el-form-item :label="td('sys.system.messageTemplate.msgTitle')" prop="title" :label-position="labelPosition">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.title"
                :placeholder="td('sys.system.messageTemplate.msgTitlePlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.system.messageTemplate.msgCategory')" prop="category" :label-position="labelPosition">
              <el-select v-model="queryParams.category" :placeholder="td('sys.system.messageTemplate.selectPlaceholder')" class="el-form-input-width">
                <el-option
                  v-for="dict in message_category"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item :label="td('sys.system.messageTemplate.msgLevel')" prop="msgLevel">
              <el-select v-model="queryParams.msgLevel" :placeholder="td('sys.system.messageTemplate.selectPlaceholder')" class="el-form-input-width">
                <el-option
                  v-for="dict in message_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <template #actions-data>
        <el-button
          type="primary"
          plain
          @click="handleAdd"
          v-hasPermi="['system:messageTemplate:add']"
          @mousedown="e => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>{{ td('common.button.add') }}
        </el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="listTableRef"
        stripe
        height="60vh"
        :data="messageTemplateList"
        :refresh="getList"
        :loading="loading"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #actions="scope">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:messageTemplate:edit']"
          >{{ td('common.button.update') }}</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:messageTemplate:remove']"
          >{{ td('common.button.delete') }}</el-button>
        </template>
        <template #empty>
          <div class="empty-bg">
            <span class="empty-bg-image" aria-hidden="true"></span>
            <p>{{ td('sys.system.messageTemplate.noRecord') }}</p>
          </div>
        </template>

        <template #dictCategory="{ row }">
          <qt-dict-tag :options="message_category" :value="row.category" />
        </template>
        <template #dictMsgLevel="{ row }">
          <qt-dict-tag :options="message_level" :value="row.msgLevel" />
        </template>
      </qt-table>
    </qt-wrap>

    <!-- Add or modify message template dialog box -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <!-- <template #header="{ close, titleId, titleClass }">
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
          <el-popover placement="top-start" width="641px" trigger="hover">
            <div class="tips-content">
              <div>
                <el-icon size="20" style="color: #909399; font-size: 16px">
                  <InfoFilled />
                </el-icon>
                <span class="wxtstitle ml0">Warm reminder!</span>
              </div>
              <div>
                <p>
                  xxxx
                </p>
              </div>
            </div>
            <template #reference>
              <el-icon size="20" style="color: #909399; font-size: 16px">
                <InfoFilled />
              </el-icon>
            </template>
          </el-popover>
        </span>
        <button aria-label="el.dialog.close" class="el-dialog__headerbtn" type="button">
          <i class="el-icon el-dialog__close"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
              <path fill="currentColor"
                d="M764.288 214.592 512 466.88 259.712 214.592a31.936 31.936 0 0 0-45.12 45.12L466.752 512 214.528 764.224a31.936 31.936 0 1 0 45.12 45.184L512 557.184l252.288 252.288a31.936 31.936 0 0 0 45.12-45.12L557.12 512.064l252.288-252.352a31.936 31.936 0 1 0-45.12-45.184z">
              </path>
            </svg></i>
        </button>
      </template> -->
      <el-form
        ref="messageTemplateRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        :label-position="labelPosition"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('sys.system.messageTemplate.msgTitle')" prop="title">
              <el-input v-model="form.title" :placeholder="td('sys.system.messageTemplate.msgTitlePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.system.messageTemplate.msgCategory')" prop="category" :label-position="labelPosition">
              <el-select v-model="form.category" :placeholder="td('sys.system.messageTemplate.selectPlaceholder')">
                <el-option
                  v-for="dict in message_category"
                  :key="dict.value"
                  :label="dict.label"
                  :value="parseInt(dict.value)"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <!-- <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('sys.system.messageTemplate.msgCategory')" prop="category">
              <el-select v-model="form.category" :placeholder="td('sys.system.messageTemplate.selectPlaceholder')">
                <el-option
                    v-for="dict in message_category"
                    :key="dict.value"
                    :label="dict.label"
                    :value="parseInt(dict.value)"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row> -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('sys.system.messageTemplate.msgLevel')" prop="level" :label-position="labelPosition">
              <el-select v-model="form.msgLevel" :placeholder="td('sys.system.messageTemplate.selectPlaceholder')">
                <el-option
                  v-for="dict in message_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="parseInt(dict.value)"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('sys.system.messageTemplate.msgTemplate')" prop="content" :label-position="labelPosition">
              <el-input v-model="form.content" type="textarea" :placeholder="td('sys.system.messageTemplate.inputContent')" />
              <!--          <editor v-model="form.content" :min-height="192"/>-->
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
              <el-input v-model="form.remark" type="textarea" :placeholder="td('sys.system.messageTemplate.inputContent')" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="default" @click="cancel">{{ td('common.button.cancel') }}</el-button>
          <el-button
            type="primary"
            size="default"
            :loading="submitLoading"
            @click="submitForm"
          >{{ td('common.button.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MessageTemplate">
import useDefaultLang from "@/composables/useDefaultLang";
import { listMessageTemplate, getMessageTemplate, delMessageTemplate, addMessageTemplate, updateMessageTemplate } from "@/api/system/system/message/messageTemplate";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { message_category, message_level } = proxy.useDict("message_category", "message_level");

const messageTemplateList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    title: null,
    category: null,
    msgLevel: null,
  },
  rules: {
    title: [
      { required: true, message: td('sys.system.messageTemplate.msgTitleRequired'), trigger: "blur" }
    ],
    content: [
      { required: true, message: td('sys.system.messageTemplate.msgTemplateRequired'), trigger: "blur" }
    ],
    category: [
      { required: true, message: td('sys.system.messageTemplate.msgCategoryRequired'), trigger: "blur" }
    ],
    msgLevel: [
      { required: true, message: td('sys.system.messageTemplate.msgLevelRequired'), trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** Query message template list */
function getList() {
  loading.value = true;
  listMessageTemplate(queryParams.value).then(response => {
    messageTemplateList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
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
    title: null,
    content: null,
    category: null,
    msgLevel: null,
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
  proxy.resetForm("messageTemplateRef");
}

/** Search button action */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

/** Add button operation */
function handleAdd() {
  reset();
  open.value = true;
  title.value = td('sys.system.messageTemplate.addTitle');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getMessageTemplate(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = td('sys.system.messageTemplate.editTitle');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["messageTemplateRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateMessageTemplate(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
          submitLoading.value = false;
        });
      } else {
        addMessageTemplate(form.value).then(response => {
          proxy.$modal.msgSuccess(td('common.message.addSuccess'));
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
  proxy.$modal.confirm(td('sys.system.messageTemplate.confirmDelete', '', { id: _ids })).then(function() {
    return delMessageTemplate(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
  }).catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download('system/messageTemplate/export', {
    ...queryParams.value
  }, `messageTemplate_${new Date().getTime()}.xlsx`)
}

getList();

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: unref(td)('sys.system.messageTemplate.templateId'),
    align: "center",
    prop: "id",
  },
  {
    label: unref(td)('sys.system.messageTemplate.msgTitle'),
    align: "center",
    prop: "title",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('sys.system.messageTemplate.msgTemplateContent'),
    align: "center",
    prop: "content",
    width: 180,
    showOverflowTooltip: true,
    formatter: formatTableCell,
    minWidth: 180,
  },
  {
    label: unref(td)('sys.system.messageTemplate.msgCategory'),
    align: "center",
    columnKey: "category",
    slot: "dictCategory",
  },
  {
    label: unref(td)('sys.system.messageTemplate.msgLevel'),
    align: "center",
    columnKey: "msgLevel",
    slot: "dictMsgLevel",
  },
  {
    label: unref(td)('common.texts.createdBy'),
    align: "center",
    prop: "createBy",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    date: "{y}-{m}-{d}",
    minWidth: 180,
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "center",
    prop: "remark",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 240,
    slot: "actions",
    minWidth: 240,
  }
]));
</script>
