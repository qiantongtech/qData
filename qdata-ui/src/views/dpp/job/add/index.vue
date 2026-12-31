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
    v-model="visibleDialog"
    draggable
    class="dialog"
    :title="title"
    destroy-on-close
  >
    <el-form
      ref="daDiscoveryTaskRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      @submit.prevent
      :disabled="title == '任务详情'"
      class="column-form"
    >
      <el-form-item label="任务类目" prop="catCode" class="row-full">
        <el-tree-select
          filterable
          v-model="form.catCode"
          :data="deptOptions"
          :props="{ value: 'code', label: 'name', children: 'children' }"
          value-key="ID"
          placeholder="请选择任务类目"
          check-strictly
        />
      </el-form-item>
      <qt-form-item label="作业名称" prop="name" class="row-full">
        <el-input
          v-if="title != '任务详情'"
          v-model="form.name"
          placeholder="建议格式：业务域_源到目标_指标名_全量或增量_周期"
          maxlength="50个字符"
        />
        <div class="form-readonly" v-else>{{ form.name || "-" }}</div>
      </qt-form-item>
      <el-form-item label="责任人" prop="personCharge" class="row-full">
        <el-tree-select
          filterable
          v-model="form.personCharge"
          :data="userList"
          :props="{
            value: 'userId',
            label: 'nickName',
            children: 'children',
          }"
          value-key="ID"
          placeholder="请选择责任人"
          check-strictly
          @change="handleContactChange"
        />
      </el-form-item>
      <el-form-item label="联系电话" prop="contactNumber" class="row-full">
        <el-input
          v-if="title != '任务详情'"
          v-model="form.contactNumber"
          placeholder="请输入联系电话"
          disabled
        >
        </el-input>
        <div class="form-readonly" v-else>
          {{ form.contactNumber || "-" }}
        </div>
      </el-form-item>
      <qt-form-item
        label="执行策略"
        prop="executionType"
        class="row-full"
        tip="定义任务节点的执行组织方式"
      >
        <el-select
          v-if="title != '任务详情'"
          v-model="form.executionType"
          placeholder="请选择执行策略"
        >
          <el-option
            v-for="dict in dpp_etl_task_execution_type"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
        <div class="form-readonly" v-else>
          {{
            dpp_etl_task_execution_type.find(
              (item) => item.value == form.executionType
            )?.label || "-"
          }}
        </div>
      </qt-form-item>
      <ScheduleConfig v-if="visibleDialog" v-model="form.crontab" prop="crontab" :readonly="title === '任务详情'" full>
        <qt-form-item
          label="调度周期"
          prop="crontab"
          class="row-full"
          tip="定义任务自动触发的时间和频率"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.crontab"
            placeholder="请配置调度周期"
            readonly
          >
            <template #append>
              <el-button
                type="primary"
                @click="handleShowCron"
                class="qt-btn-theme"
              >
                配置
                <i class="el-icon-time el-icon--right"></i>
              </el-button>
            </template>
          </el-input>
          <div class="form-readonly" v-else>{{ form.crontab }}</div>
        </qt-form-item>
      </ScheduleConfig>
      <el-form-item label="任务状态" prop="releaseState" class="row-full">
        <el-radio-group
          v-if="title != '任务详情'"
          v-model="form.releaseState"
          class="el-form-input-width"
        >
          <el-radio
            v-for="dict in statusOptions"
            :key="dict.value"
            :value="String(dict.value)"
            :disabled="dict.value == 1"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
        <div class="form-readonly" v-else>
          {{ statusLabel }}
        </div>
      </el-form-item>
      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-if="title != '任务详情'"
          v-model="form.description"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
        />
        <div class="form-readonly textarea" v-else>
          {{ form.description || "-" }}
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div style="text-align: right">
        <template v-if="info">
          <el-button @click="closeDialog">关闭</el-button>
          <el-button type="primary" v-if="!route.query.info" @click="saveClose"
            >保存</el-button
          >
        </template>
        <template v-else>
          <el-button @click="closeDialog">取消</el-button>
          <el-button :loading="saveLoading" @click="saveClose"
            >仅保存</el-button
          >
          <el-button type="primary" :loading="saveLoading" @click="saveData"
            >保存并配置流程</el-button
          >
        </template>
      </div>
    </template>
  </el-dialog>

  <el-dialog
    title="Cron表达式生成器"
    v-model="openCron"
    :append-to="$refs['app-container']"
    destroy-on-close
  >
    <crontab
      ref="crontabRef"
      @hide="openCron = false"
      @fill="crontabFill"
      :expression="expression"
    >
    </crontab>
    <!--    <crontab-->
    <!--      ref="crontabRef"-->
    <!--      @hide="openCron = false"-->
    <!--      @fill="crontabFill"-->
    <!--      :expression="expression"-->
    <!--      :Crontab="false"-->
    <!--    >-->
    <!--    </crontab>-->
  </el-dialog>
</template>

<script setup>
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  getCurrentInstance,
} from "vue";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
import Crontab from "@/components/QtCrontab/index.vue";
import { useRoute } from "vue-router";
import useUserStore from "@/store/system/user";
import { usePageRefresh } from "@/composables/usePageRefresh";

const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { setRefreshNeeded } = usePageRefresh("job");
const { dpp_etl_task_status, dpp_etl_task_execution_type } = proxy.useDict(
  "dpp_etl_task_status",
  "dpp_etl_task_execution_type"
);

// 任务状态选项：新增/修改表单不展示草稿(-1)
const statusOptions = computed(() =>
  (dpp_etl_task_status.value || []).filter(
    (item) => String(item.value) !== "-1"
  )
);
const route = useRoute();
const statusLabel = computed(() => {
  const val = String(form.value.releaseState ?? "");
  if (val === "-1" || val === "0") return "未上线";
  const item = dpp_etl_task_status.value.find((i) => String(i.value) == val);
  return item?.label || "-";
});

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  data: { type: Object, default: () => ({}) },
  userList: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
});

const deptOptions = ref([]);
/** 下拉树结构 */
function getDeptTree() {
  listAttTaskCat({
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    validFlag: true,
  }).then((response) => {
    deptOptions.value = [];
    var children = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "任务类目",
        value: "",
        children: children,
      },
    ];
  });
}
const emit = defineEmits(["update:visible", "confirm", "save"]);

const form = ref({
  name: "",
  catCode: "", // 可以初始化为空，也可以设为默认值
  executionType: "SERIAL_DISCARD", // 初始化为空或默认值
  crontab: "0 0 0 * * ?",
  releaseState: "0",
  description: "",
  contactNumber: "",
  personCharge: "",
});

watch(
  [() => props.visible, () => userStore.projectCode],
  ([newVisible, newCode], [oldVisible, oldCode]) => {
    if (newVisible) {
      form.value = {
        name: "",
        catCode: "",
        executionType: "SERIAL_DISCARD",
        crontab: "0 0 0 * * ?",
        releaseState: "0",
        description: "",
        contactNumber: "",
        personCharge: "",
        ...JSON.parse(JSON.stringify(props.data.taskConfig || {})),
      };
      if (
        form.value.executionType === undefined ||
        form.value.executionType === ""
      ) {
        form.value.executionType = "SERIAL_DISCARD";
      }
      if (form.value.crontab === undefined || form.value.crontab === "") {
        form.value.crontab = "0 0 0 * * ?";
      }
      form.value.personCharge = Number(form.value.personCharge) || "";
      if (String(form.value.releaseState ?? "") === "-1") {
        form.value.releaseState = "0";
      }
      form.value.releaseState =
        form.value.releaseState !== undefined &&
        form.value.releaseState !== null &&
        form.value.releaseState !== ""
          ? String(form.value.releaseState)
          : "0";
    } else {
      proxy.resetForm("daDiscoveryTaskRef");
    }

    if (newCode) {
      getDeptTree();
    }
  }
);

// 计算属性处理 v-model
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

// 关闭对话框的方法
const closeDialog = () => {
  emit("update:visible", false);
};

let openCron = ref(false);
const expression = ref("");
/** 调度周期按钮操作 */
function handleShowCron() {
  expression.value = form.value.crontab;
  openCron.value = true;
}
/** 确定后回传值 */
function crontabFill(value) {
  form.value.crontab = value;
}
let daDiscoveryTaskRef = ref();
const saveLoading = ref(false);

const saveClose = () => {
  daDiscoveryTaskRef.value.validate((valid) => {
    if (valid) {
      saveLoading.value = true;
      if (!props.data.id) {
        setRefreshNeeded();
      }
      emit("save", form.value);
      emit("update:visible", false);
      saveLoading.value = false;
    } else {
      console.log("表单校验未通过");
    }
  });
};

// 保存数据的方法
const saveData = () => {
  daDiscoveryTaskRef.value.validate((valid) => {
    if (valid) {
      saveLoading.value = true;
      if (!props.data.id) {
        setRefreshNeeded();
      }
      emit("confirm", form.value);
      emit("update:visible", false);
      saveLoading.value = false;
    } else {
      console.log("表单校验未通过");
    }
  });
};
const handleContactChange = (selectedValue) => {
  const selectedUser = props.userList.find(
    (user) => user.userId == selectedValue
  );
  console.log("🚀 ~ handleContactChange ~ selectedUser:", selectedUser);
  form.value.contactNumber = selectedUser?.phonenumber || "";
};
// 定义表单验证规则
const rules = {
  catCode: [{ required: true, message: "请选择任务类目", trigger: "change" }],
  name: [
    { required: true, message: "请输入作业名称", trigger: "blur" },
    {
      validator: (rule, value, callback) => {
        if (value && value.trim() === "") {
          callback(new Error("请输入作业名称"));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
  personCharge: [
    { required: true, message: "请选择责任人", trigger: "change" },
  ],
  executionType: [
    { required: true, message: "请选择执行策略", trigger: "change" },
  ],
  crontab: [{ required: true, message: "请配置调度周期", trigger: "change" }],
};
</script>
<style lang="scss" scoped>
</style>
·
