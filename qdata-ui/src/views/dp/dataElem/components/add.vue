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
    :title="title"
    v-model="dialogVisible"
   width="1000px"
    :append-to="appendTo"
    draggable
    @close="handleClose"
  >
    <template #header="{ close, titleId, titleClass }">
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ title }}
      </span>
    </template>
    <el-form
      ref="dpDataElemRef"
      :model="form"
      :rules="rules"
      label-width="130px"
      @submit.prevent
      class="column-form"
    >
      <el-form-item label="标准数据元类目" prop="catCode">
        <el-tree-select
          filterable
          v-model="form.catCode"
          :data="deptOptions"
          :props="{ value: 'code', label: 'name', children: 'children' }"
          value-key="id"
          placeholder="请选择标准数据元类目"
          check-strictly
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="字段类型" prop="columnType">
        <el-select
          v-model="form.columnType"
          placeholder="请选择字段类型"
          style="width: 100%"
        >
          <el-option
            v-for="dict in toValue(dicts.column_type)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="中文名称" prop="name">
        <el-input v-model="form.name" maxlength="50个字符" placeholder="请输入中文名称" />
      </el-form-item>
      <el-form-item label="英文名称" prop="engName">
        <el-input v-model="form.engName" maxlength="50个字符" placeholder="请输入英文名称" />
      </el-form-item>
      <el-form-item label="数据长度" prop="dataLength">
        <el-input-number v-model="form.dataLength" :min="1" :max="4000" placeholder="请输入数据长度" style="width: 100%" />
      </el-form-item>
      <el-form-item label="小数位数" prop="dataPrecision">
        <el-input-number v-model="form.dataPrecision" :min="0" :max="18" placeholder="请输入小数位数" style="width: 100%" />
      </el-form-item>
      <el-form-item label="标准类型" prop="documentType">
        <el-select
          class="el-form-input-width"
          v-model="form.documentType"
          placeholder="请选择类型"
          clearable
          @change="fetchSecondLevelDocs"
          style="width: 100%"
        >
          <el-option
            v-for="dict in toValue(dicts.dp_document_type)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="标准登记" prop="documentId">
        <el-select
          class="el-form-input-width"
          v-model="form.documentId"
          placeholder="请选择标准登记"
          style="width: 100%"
        >
          <el-option
            v-for="doc in secondLevelDocs"
            :key="doc.value"
            :label="doc.label"
            :value="doc.value"
          >
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="负责人" prop="personCharge">
        <el-select
          v-model="form.personCharge"
          @change="handleChange"
          filterable
          placeholder="请选择负责人"
          style="width: 100%"
        >
          <el-option
            v-for="item in managerOptions"
            :key="String(item.userId)"
            :label="item.nickName"
            :value="item.userId"
          >
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="联系电话" prop="contactNumber">
        <el-input
          disabled
          v-model="form.contactNumber"
          placeholder="请输入联系电话"
        />
      </el-form-item>
      <!-- <qt-form-item
        label="类型"
        prop="type"
        :tip="{
          content: `数据元：表示一个具体的数值字段，如“水位”、“年龄”<br/>代码表：表示一组枚举值，如“性别”（男/女）、“预警等级”（初级/中级/高级）`,
          custom: true,
        }"
      >
        <el-radio-group v-model="form.type" :disabled="form.id">
          <el-radio
            v-for="dict in toValue(dicts.dp_data_elem_code_type)"
            :key="dict.value"
            :label="dict.value"
            >{{ dict.label }}
          </el-radio>
        </el-radio-group>
      </qt-form-item> -->
      <qt-form-item
        label="状态"
        prop="status"
        :tip="{ content: '启用后可被其他模块引用' }"
      >
        <el-radio-group v-model="form.status">
          <el-radio
            v-for="dict in toValue(dicts.sys_disable)"
            :key="dict.value"
            :label="dict.value"
            >{{ dict.label }}
          </el-radio>
        </el-radio-group>
      </qt-form-item>
      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-model="form.description"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
        />
      </el-form-item>
      </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button
          type="primary"
          :loading="loading"
          @click="submitForm"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, getCurrentInstance, toValue } from "vue";
import { addDpDataElem, updateDpDataElem } from "@/api/dp/dataElem/dataElem";
import { deptUserTree } from "@/api/system/system/user.js";
import { listAttDataElemCat } from "@/api/att/cat/dataElemCat/dataElemCat";
import { listDpDocument } from "@/api/dp/document/document.js";

const { proxy } = getCurrentInstance();
const emit = defineEmits(["submitSuccess", "cancel"]);

const props = defineProps({
  defaultType: { type: String, default: "1" }, // Default type for new entries
  appendTo: { type: [String, Object], default: "body" },
});

const dialogVisible = ref(false);
const title = ref("");

const dicts = proxy.useDict(
  "column_type",
  "sys_disable",
  "dp_data_elem_code_type",
  "dp_document_type"
);

const deptOptions = ref(undefined);
const dpDataElemRuleRelList = ref([]);
let secondLevelDocs = ref([]);
const btnloading = ref(false); // 🔹 loading 状态
const loading = ref(false);

const data = reactive({
  form: { status: "1" },
  rules: {
    name: [
      { required: true, message: "中文名称不能为空", trigger: "blur" },
      { whitespace: true, message: "中文名称不能为空", trigger: "blur" },
      { max: 50, message: "中文名称不能超过50个字符", trigger: ["blur", "change"] },
      { pattern: /^[\u4e00-\u9fa5a-zA-Z0-9_]+$/, message: "中文名称不能包含特殊字符", trigger: ["blur", "change"] }
    ],
    engName: [
      { required: true, message: "英文名称不能为空", trigger: "blur" },
      { whitespace: true, message: "英文名称不能为空", trigger: "blur" },
      { max: 50, message: "英文名称不能超过50个字符", trigger: ["blur", "change"] },
      { pattern: /^[a-zA-Z_]+$/, message: "只能包含英文字母和下划线", trigger: ["blur", "change"] }
    ],
    dataLength: [
      { type: "number", min: 1, max: 4000, message: "数据长度范围应为1～4000", trigger: "blur" }
    ],
    dataPrecision: [
      { type: "number", min: 0, max: 18, message: "小数位数范围应为0～18", trigger: "blur" }
    ],
    catCode: [
      { required: true, message: "标准数据元类目不能为空", trigger: "blur" },
    ],
    columnType: [
      { required: true, message: "字段类型不能为空", trigger: "change" },
    ],
    documentType: [
      { required: true, message: "标准类型不能为空", trigger: "change" },
    ],
    documentId: [
      { required: true, message: "标准登记不能为空", trigger: "change" },
    ],
    personCharge: [
      { required: true, message: "负责人不能为空", trigger: "change" },
    ],
  },
});

const { form, rules } = toRefs(data);
const managerOptions = ref([]);

function open(dialogTitle, initialData) {
  dialogVisible.value = true;
  title.value = dialogTitle;
  reset();
  if (initialData && initialData.id) {
    form.value = { ...initialData };
    if (form.value.personCharge != null || form.value.personCharge == "0") {
      form.value.personCharge = Number(form.value.personCharge);
    }
    if (form.value.documentId == -1 || form.value.documentId === "") {
      form.value.documentId = null;
    }
    if (form.value.documentType != null && form.value.documentType !== "") {
      form.value.documentType = String(form.value.documentType);
    }
    if (form.value.documentId != null && form.value.documentId !== "") {
      form.value.documentId = Number(form.value.documentId);
    }
    fetchSecondLevelDocs(form.value.documentType, true);
  } else {
    form.value.type = props.defaultType; 
  }
  getDeptTree(); 
}

defineExpose({ open });

/** Fetch second level documents based on document type */
const fetchSecondLevelDocs = async (type, preserveSelection = false) => {
  if (!type) {
    secondLevelDocs.value = [];
    if (!preserveSelection) {
      form.value.documentId = "";
    }
    return;
  }
  try {
    btnloading.value = true;
    const res = await listDpDocument({ type });
    secondLevelDocs.value = (res.data.rows || []).map((d) => ({
      label: d.name,
      value: d.id,
    }));
    if (!preserveSelection) {
      form.value.documentId = "";
    }
  } catch (error) {
    secondLevelDocs.value = [];
    if (!preserveSelection) {
      form.value.documentId = "";
    }
  } finally {
    btnloading.value = false;
  }
};

/** Handle manager selection change to populate contact number */
function handleChange() {
  const selectedManager = managerOptions.value.find(
    (item) => item.userId === form.value.personCharge
  );
  form.value.contactNumber = selectedManager
    ? selectedManager.phonenumber
    : null; // Use null if no manager selected
}

/** Reset form fields */
function reset() {
  form.value = {
    id: null,
    code: null,
    name: null,
    engName: null,
    dataLength: null,
    dataPrecision: null,
    catCode: null,
    type: props.defaultType, // Use prop for default type
    personCharge: null,
    contactNumber: null,
    columnType: null,
    status: "1",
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
    documentType: null,
    documentId: null,
  };
  dpDataElemRuleRelList.value = []; // This might need to be passed as a prop if used outside
  if (proxy.$refs["dpDataElemRef"]) {
    proxy.$refs["dpDataElemRef"].resetFields();
  }
}

/** Fetch department tree and manager options */
function getDeptTree() {
  listAttDataElemCat({ validFlag: true }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "标准数据元类目",
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
  deptUserTree().then((response) => {
    managerOptions.value = response.data;
  });
}

/** Submit form */
function submitForm() {
  proxy.$refs["dpDataElemRef"].validate((valid) => {
    if (valid) {
      loading.value = true;
      form.value.dpDataElemRuleRelList = dpDataElemRuleRelList.value; // Assuming this is still needed
      if (form.value.id != null) {
        updateDpDataElem({
          ...form.value,
          documentId: form.value.documentId || null,
        })
          .then(() => {
            proxy.$modal.msgSuccess("修改成功");
            dialogVisible.value = false;
            emit("submitSuccess");
          })
          .catch(() => {})
          .finally(() => {
            loading.value = false;
          });
      } else {
        addDpDataElem({
          ...form.value,
          documentId: form.value.documentId || null,
        })
          .then(() => {
            proxy.$modal.msgSuccess("新增成功");
            dialogVisible.value = false;
            emit("submitSuccess");
          })
          .catch(() => {})
          .finally(() => {
            loading.value = false;
          });
      }
    }
  });
}

/** Handle dialog close */
function handleClose() {
  dialogVisible.value = false;
  emit("cancel");
}

/** Cancel button */
function cancel() {
  dialogVisible.value = false;
  emit("cancel");
}
</script>
