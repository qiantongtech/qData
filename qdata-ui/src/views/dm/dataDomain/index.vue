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
    <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
      <template #search>
        <qt-search-bar
          v-bind="searchStore"
          :params="tableStore.params"
          :tableRef="tableRef"
        />
      </template>
      <template #actions-data>
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['dm:dataDomain:add']"
        >
          新增
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #action="{ row }">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(row)"
            v-hasPermi="['dm:dataDomain:edit']"
          >
            修改
          </el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(row)"
            v-hasPermi="['dm:dataDomain:remove']"
          >
            删除
          </el-button>
          <el-button
            link
            type="primary"
            icon="View"
            @click="handleDetail(row)"
            v-hasPermi="['dm:dataDomain:edit']"
          >
            详情
          </el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 添加或修改数据域管理对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      :append-to="$refs['app-container']"
      draggable
      width="800px"
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="dataDomainRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        @submit.prevent
      >
        <el-form-item label="数据域名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入数据域名称" maxlength="50个字符"/>
        </el-form-item>
        <el-form-item label="英文缩写" prop="engName">
          <el-input v-model="form.engName" placeholder="请输入英文缩写" maxlength="50个字符"/>
        </el-form-item>
        <el-form-item label="负责人" prop="ownerUserId">
          <el-select
            v-model="form.ownerUserId"
            filterable
            placeholder="请选择负责人"
            @change="handleContactChange"
          >
            <el-option
              v-for="item in managerOptions"
              :key="item.userId"
              :label="item.nickName"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人电话" prop="ownerUserPhoneNumber">
          <el-input
            v-model="form.ownerUserPhoneNumber"
            placeholder="请输入负责人电话"
            disabled
          />
        </el-form-item>
        <el-form-item label="描述" prop="description" class="row-full">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入描述"
            :min-height="192"
            show-word-limit
            maxlength="256个字符"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" :loading="loading" @click="submitForm"
            >确 定</el-button
          >
        </div>
      </template>
    </el-dialog>

    <!-- 数据域管理详情对话框 -->
    <el-dialog
      :title="title"
      v-model="openDetail"
      :append-to="$refs['app-container']"
      draggable
      width="800px"
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>

      <el-form
        ref="dataDomainDetailRef"
        :model="form"
        label-width="110px"
        class="column-form"
      >
        <el-form-item label="编号:" prop="id">
          <div class="form-readonly">
            {{ form.id }}
          </div>
        </el-form-item>
        <el-form-item label="数据域" prop="name">
          <div class="form-readonly">{{ form.name ?? "-" }}</div>
        </el-form-item>
        <el-form-item label="英文缩写" prop="engName">
          <div class="form-readonly">{{ form.engName ?? "-" }}</div>
        </el-form-item>
        <el-form-item label="负责人" prop="ownerUserId">
          <div class="form-readonly">{{ form.ownerUserName || "-" }}</div>
        </el-form-item>
        <el-form-item label="负责人电话" prop="ownerUserPhoneNumber">
          <div class="form-readonly">
            {{ form.ownerUserPhoneNumber || "-" }}
          </div>
        </el-form-item>
        <el-form-item label="描述" prop="description" class="row-full">
          <div class="form-readonly textarea">
            {{ form.description ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item label="创建人" prop="createBy">
          <div class="form-readonly">
            {{ form.createBy }}
          </div>
        </el-form-item>

        <el-form-item label="创建时间" prop="createTime">
          <div class="form-readonly">
            {{ parseTime(form.createTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
          </div>
        </el-form-item>

        <el-form-item label="更新人" prop="createBy">
          <div class="form-readonly">
            {{ form.updateBy }}
          </div>
        </el-form-item>

        <el-form-item label="更新时间" prop="updateTime">
          <div class="form-readonly">
            {{ parseTime(form.updateTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">关 闭</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 用户导入对话框 -->
    <el-dialog
      :title="upload.title"
      v-model="upload.open"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <div class="el-upload__tip">
              <el-checkbox
                v-model="upload.updateSupport"
              />是否更新已经存在的数据域数据
            </div>
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
            >
              下载模板
            </el-link>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="upload.open = false">取 消</el-button>
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DataDomain">
import {
  getDataDomain,
  addDataDomain,
  updateDataDomain,
  listDataDomain,
  delDataDomain,
} from "@/api/dm/dataDomain/dataDomain.js";
import { deptUserTree, getUser } from "@/api/system/system/user.js";
import { getToken } from "@/utils/auth.js";
import {
  computed,
  getCurrentInstance,
  onMounted,
  reactive,
  ref,
  toRefs,
} from "vue";

const { proxy } = getCurrentInstance();

const tableRef = ref(null);

const ids = ref([]);
const single = ref(true);
const multiple = ref(true);

const open = ref(false);
const openDetail = ref(false);
const title = ref("");
const managerOptions = ref([]);
const loading = ref(false);

const tableStore = reactive({
  config: {
    sort: true,
    stripe: true,
    table: {
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: function (selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length !== 1;
        multiple.value = !selection.length;
      },
    },
  },
  columns: [
    // { type: "selection", width: 55, align: "left" },
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "数据域名称",
      prop: "name",
      align: "left",
      showOverflowTooltip: {
        effect: "light",
      },
    },
    {
      label: "描述",
      prop: "description",
      align: "left",
      width: 240,
      showOverflowTooltip: {
        effect: "light",
      },
    },
    { label: "英文缩写", prop: "engName", align: "left" },
    { label: "负责人", prop: "ownerUserName", align: "left" },
    {
      label: "负责人电话",
      prop: "ownerUserPhoneNumber",
      align: "left",
      width: 140,
    },
    {
      label: "创建人",
      prop: "createBy",
      showOverflowTooltip: true,
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      width: 150,
      align: "left",
    },
    {
      label: "操作",
      width: 220,
      slot: "action",
      fixed: "right",
    },
  ],
  func: listDataDomain,
  params: {
    orderByColumn: "create_time",
    isAsc: "descending",
  },
});

const searchStore = reactive({
  items: [
    {
      label: "数据域名称",
      prop: "name",
      component: { is: "input", placeholder: "请输入数据域名称" },
    },
    {
      label: "英文缩写",
      prop: "engName",
      component: { is: "input", placeholder: "请输入英文缩写" },
    },
    {
      label: "负责人",
      prop: "ownerUserId",
      component: {
        is: "tree-select",
        data: managerOptions,
        props: { value: "userId", label: "nickName", children: "children" },
        valueKey: "userId",
        placeholder: "请选择负责人",
        checkStrictly: true,
      },
    },
  ],
});

/*** 用户导入参数 */
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/dm/dataDomain/importData",
});

const data = reactive({
  form: {},
  rules: {
    name: [{ required: true, message: "请输入数据域名称", trigger: "blur" }],
    engName: [
      { required: true, message: "请输入英文缩写", trigger: "blur" },
      { pattern: /^[a-zA-Z]+$/, message: "只能输入英文字符", trigger: "blur" },
    ],
    ownerUserId: [
      { required: true, message: "负责人不能为空", trigger: "blur" },
    ],
    description: [
      { max: 500, message: "描述不能超过500个字符", trigger: "blur" },
    ],
    remark: [{ max: 500, message: "备注不能超过500个字符", trigger: "blur" }],
  },
});

const { form, rules } = toRefs(data);

function getManagerOptions() {
  deptUserTree().then((response) => {
    managerOptions.value = response.data;
  });
}

onMounted(() => {
  getManagerOptions();
});

// 取消按钮
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    name: null,
    engName: null,
    ownerUserId: null,
    ownerUserPhoneNumber: null,
    description: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
  proxy.resetForm("dataDomainRef");
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  getManagerOptions();
  // 显式初始化负责人电话字段
  form.value.ownerUserPhoneNumber = null;
  open.value = true;
  title.value = "添加数据域";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  getManagerOptions();
  const _id = row?.id || ids.value[0];
  getDataDomain(_id).then((response) => {
    form.value = response.data;

    open.value = true;
    title.value = "修改数据域";
  });
}

/** 详情按钮操作 */
function handleDetail(row) {
  reset();
  getManagerOptions();
  const _id = row?.id || ids.value[0];
  getDataDomain(_id).then((response) => {
    form.value = response.data;

    openDetail.value = true;
    title.value = "数据域详情";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["dataDomainRef"].validate((valid) => {
    if (valid) {
      loading.value = true;
      if (form.value.id != null) {
        updateDataDomain(form.value)
          .then(() => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            tableRef.value.getList();
          })
          .catch(() => {})
          .finally(() => {
            loading.value = false;
          });
      } else {
        addDataDomain(form.value)
          .then(() => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            tableRef.value.getList();
          })
          .catch(() => {})
          .finally(() => {
            loading.value = false;
          });
      }
    }
  });
}

// 当负责人改变时，更新电话号码
const handleContactChange = (selectedValue) => {
  const selectedUser = managerOptions.value.find(
    (user) => user.userId == selectedValue
  );
  form.value.ownerUserPhoneNumber = selectedUser?.phonenumber || "";
};
/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row?.id || ids.value;
  proxy.$modal
    .confirm('是否确认删除数据域编号为"' + _ids + '"的数据项？')
    .then(function () {
      return delDataDomain(_ids);
    })
    .then(() => {
      tableRef.value.getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

/** ---------------- 导入相关操作 -----------------**/
/** 下载模板操作 */
function importTemplate() {
  proxy.download(
    "system/user/importTemplate",
    {},
    `dataDomain_template_${new Date().getTime()}.xlsx`
  );
}

/** 提交上传文件 */
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
}

/**文件上传中处理 */
const handleFileUploadProgress = () => {
  upload.isUploading = true;
};

/** 文件上传成功处理 */
const handleFileSuccess = (response, file) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert(
    "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
      response.msg +
      "</div>",
    "导入结果",
    { dangerouslyUseHTMLString: true }
  );
  tableRef.value.getList();
};
/** ---------------------------------**/
</script>