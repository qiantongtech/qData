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
    v-model="state.visible"
    draggable
    class="large-dialog"
    destroy-on-close
    @close="closeDialog"
    @closed="emit('closed')"
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ state.title }}
      </span>
    </template>
    <qt-guide-tip-panel
      title="汇总逻辑表用于组织相同统计粒度和统计时效下的派生指标。选择统计粒度和统计时效后，系统将自动生成时间字段、粒度字段，并匹配符合条件的派生指标字段。"
      type="hint"
      class="mb15"
    />
    <el-form
      ref="dpModelRef"
      :model="form"
      :rules="rules"
      label-width="110px"
      :disabled="state.info"
      @submit.prevent
      class="column-form"
    >
      <div class="h2-title row-full">基本信息</div>
      <el-form-item label="数据板块" prop="dataSectionId">
        <data-section-select
          v-model="form.dataSectionId"
          :options="businessCategoryList"
          :loading="businessLoading"
          :readonly="state.info"
          :disabled="!!form.id"
          @change="handleDataSectionChange"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="所属主题域" prop="themeDomainId">
        <el-tree-select
          v-if="!state.info"
          v-model="form.themeDomainId"
          :data="dataDomainList"
          :loading="domainLoading"
          :props="{ value: 'id', label: 'displayName', children: 'children' }"
          node-key="id"
          value-key="id"
          placeholder="请先选择数据板块"
          check-strictly
          filterable
          clearable
          style="width: 100%"
          :disabled="!!form.id"
          @change="handleThemeDomainChange"
        />
        <div class="form-readonly" v-else>
          {{ getTreeLabel(dataDomainList, form.themeDomainId) }}
        </div>
      </el-form-item>

      <qt-form-item
        label="统计时效"
        prop="dataTimeliness"
        :tip="
          !state.info
            ? '定义汇总数据的产出或更新时效，用于明确汇总结果什么时候可用。'
            : undefined
        "
      >
        <el-select
          v-if="!state.info"
          v-model="form.dataTimeliness"
          placeholder="请选择统计时效"
          style="width: 100%"
          :disabled="!!form.id"
          @change="handleTimelinessChange"
        >
          <el-option
            v-for="dict in dm_model_data_timeliness"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
        <div class="form-readonly" v-else>
          <qt-dict-tag
            :options="dm_model_data_timeliness"
            :value="form.dataTimeliness"
          />
        </div>
      </qt-form-item>

      <qt-form-item
        label="统计粒度"
        prop="statisticsEntityIds"
        :tip="
          !state.info
            ? '定义一条汇总数据代表的业务范围，粒度字段共同决定每条汇总结果的唯一性。'
            : undefined
        "
      >
        <el-select
          v-if="!state.info"
          v-model="form.statisticsEntityIds"
          multiple
          placeholder="请选择统计粒度"
          style="width: 100%"
          :disabled="!!form.id"
          @change="handleGranularityChange"
        >
          <el-option
            v-for="item in granularityOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <div class="form-readonly" v-else>
          {{ getGranularityLabels(form.statisticsEntityIds) }}
        </div>
      </qt-form-item>

      <el-form-item label="表英文名" prop="modelName">
        <el-input
          v-if="!state.info"
          v-model="form.modelName"
          placeholder="请输入表英文名称，如：pay_amount_30d"
          maxlength="50个字符"
          @change="generateModelName()"
        >
          <template #prepend>{{ tablePrefix }}</template>
          <template #append>
            <el-tooltip
              :content="`切换为${nextTableCaseLabel}`"
              placement="top"
            >
              <el-button class="case-toggle" @click="toggleTableCase">
                {{ currentTableCaseLabel }}
              </el-button>
            </el-tooltip>
          </template>
        </el-input>
        <div class="form-readonly" v-else>
          {{ form.modelName ? tablePrefix + form.modelName : "-" }}
        </div>
      </el-form-item>
      <el-form-item label="表中文名" prop="modelComment">
        <el-input
          v-if="!state.info"
          v-model="form.modelComment"
          placeholder="请输入表中文名称，如：近30天支付金额"
          maxlength="50个字符"
        />
        <div class="form-readonly" v-else>{{ form.modelComment || "-" }}</div>
      </el-form-item>

      <el-form-item label="标准类型" prop="documentType">
        <el-select
          v-if="!state.info"
          v-model="form.documentType"
          placeholder="请选择标准类型"
          clearable
          @change="fetchSecondLevelDocs"
          style="width: 100%"
        >
          <el-option
            v-for="dict in dp_document_type"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
        <div class="form-readonly" v-else>
          <qt-dict-tag :options="dp_document_type" :value="form.documentType" />
        </div>
      </el-form-item>

      <el-form-item label="标准登记" prop="documentId">
        <el-select
          v-if="!state.info"
          v-model="form.documentId"
          placeholder="请选择标准登记"
          style="width: 100%"
          clearable
        >
          <el-option
            v-for="doc in secondLevelDocs"
            :key="doc.value"
            :label="doc.label"
            :value="Number(doc.value)"
          />
        </el-select>
        <div class="form-readonly" v-else>
          {{
            secondLevelDocs.find(
              (d) => Number(d.value) === Number(form.documentId)
            )?.label || "-"
          }}
        </div>
      </el-form-item>

      <el-form-item label="负责人" prop="contact">
        <el-tree-select
          v-if="!state.info"
          filterable
          v-model="form.contact"
          :data="userList"
          :props="{
            value: 'userId',
            label: 'nickName',
            children: 'children',
          }"
          value-key="ID"
          placeholder="请选择负责人"
          check-strictly
          @change="handleContactChange"
        />
        <div class="form-readonly" v-else>
          {{ getTreeLabel(userList, form.contact, "userId", "nickName") }}
        </div>
      </el-form-item>
      <el-form-item label="联系方式" prop="contactNumber">
        <el-input
          v-if="!state.info"
          v-model="form.contactNumber"
          placeholder="请输入联系方式"
          disabled
        />
        <div class="form-readonly" v-else>{{ form.contactNumber || "-" }}</div>
      </el-form-item>

      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status" v-if="!state.info">
          <el-radio
            v-for="dict in dp_model_status"
            :key="dict.value"
            :value="dict.value"
            >{{ dict.label }}</el-radio
          >
        </el-radio-group>
        <div class="form-readonly" v-else>
          <qt-dict-tag :options="dp_model_status" :value="form.status" />
        </div>
      </el-form-item>

      <!-- 占位，让描述在下一行独占一行 -->
      <div style="width: 100%; display: none"></div>

      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-if="!state.info"
          v-model="form.description"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入汇总逻辑表的描述"
        />
        <div class="form-readonly" v-else>{{ form.description || "-" }}</div>
      </el-form-item>
    </el-form>

    <div class="h2-title row-full">字段预览</div>

    <div class="sub-section row-full mt15">
      <div class="sub-header flex-center">
        <div class="sub-title">时间字段 ({{ timeTotal }})</div>
        <div class="sub-desc">
          系统根据统计时效自动生成，用于标识每条汇总数据所属的统计时间。
        </div>
      </div>
      <qt-table
        :columns="timeTableColumns"
        :func="timeTableFunc"
        :config="{ notPagination: true }"
        ref="timeTableRef"
        style="width: 100%"
      >
      </qt-table>
    </div>

    <div class="sub-section row-full">
      <div class="sub-header flex-center">
        <div class="sub-title">粒度字段 ({{ granularityTotal }})</div>
        <div class="sub-desc">
          根据所选统计粒度自动生成，用于标识汇总对象，并共同决定一条汇总结果的唯一性。
        </div>
      </div>
      <qt-table
        :columns="granularityTableColumns"
        :func="granularityTableFunc"
        :config="{ notPagination: true }"
        ref="granularityTableRef"
        style="width: 100%"
      >
        <template #isPk="{ row }">
          <qt-dict-tag :options="sys_is_or_not" :value="row.pkFlag" />
        </template>
        <template #objName="{ row }">
          <div class="obj-name-wrapper" v-if="row.objName">
            <el-tooltip :content="getObjInfo(row).label" placement="top">
              <img
                v-if="getObjInfo(row).icon"
                :src="getObjInfo(row).icon"
                class="obj-icon"
              />
            </el-tooltip>
            <span>{{ row.objName }}</span>
          </div>
          <span v-else>-</span>
        </template>
      </qt-table>
    </div>

    <div class="sub-section row-full" v-if="form.id">
      <div class="sub-header flex-center">
        <div class="sub-title">派生指标字段 ({{ derivedTotal }})</div>
        <div class="sub-desc">
          系统根据当前统计粒度和统计时效，自动匹配并回填符合条件的派生指标，无需手动选择。
        </div>
      </div>
      <qt-table
        :columns="derivedTableColumns"
        :func="derivedTableFunc"
        :config="{ notPagination: true }"
        ref="derivedTableRef"
        style="width: 100%"
      >
      </qt-table>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">{{
          state.info ? "关闭" : "取消"
        }}</el-button>
        <el-button
          v-if="!state.info"
          type="primary"
          :loading="loading"
          @click="confirmDialog"
          >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, getCurrentInstance, computed, nextTick } from "vue";
import {
  listDataSection,
  listNamingRule,
} from "@/api/dm/dataSection/dataSection";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import { listDmEntity } from "@/api/dm/entity/entity";
import { listDmModelColumn } from "@/api/dm/modelColumn/modelColumn";
import { updateDmModel, saveDws } from "@/api/dm/model/model.js";
import { listDpDocument } from "@/api/dp/document/document";
import DataSectionSelect from "../../components/dataSectionSelect.vue";
import { getEntityInfoByCat } from "@/views/dm/model/components/businessEntitySelector.vue";
import {
  findInTree,
  formatModelName,
  generateAssetTableNames,
} from "@/utils/dm/utils";
import {
  validateTrimmedRequired,
  validateAlphaNumUnderscore,
  validateLengthRange,
} from "@/utils/validate";

const { proxy } = getCurrentInstance();

// 获取所需字典
const {
  sys_is_or_not,
  dp_model_status,
  dm_model_data_timeliness,
  dm_model_table_case,
  dp_document_type,
  dm_table_type,
} = proxy.useDict(
  "sys_is_or_not",
  "dp_model_status",
  "dm_model_data_timeliness",
  "dm_model_table_case",
  "dp_document_type",
  "dm_table_type"
);

const tablePrefix = computed(() => {
  const rule = namingRuleList.value[0];
  const prefix = rule?.tableNamePrefix || "dws_";
  return String(form.value.tableCase) === "1"
    ? prefix.toUpperCase()
    : prefix.toLowerCase();
});

const tableCaseLabel = (value) =>
  dm_model_table_case.value.find((item) => String(item.value) === String(value))
    ?.label || (String(value) === "1" ? "大写" : "小写");

const currentTableCaseLabel = computed(() =>
  tableCaseLabel(form.value.tableCase)
);

const nextTableCaseLabel = computed(() =>
  tableCaseLabel(form.value.tableCase === "1" ? "2" : "1")
);

function toggleTableCase() {
  form.value.tableCase = form.value.tableCase === "1" ? "2" : "1";
  form.value.modelName =
    form.value.tableCase === "1"
      ? String(form.value.modelName || "").toUpperCase()
      : String(form.value.modelName || "").toLowerCase();

  handleGranularityChange(form.value.statisticsEntityIds);
  handleTimelinessChange(form.value.dataTimeliness);
  generateModelName();
}

const props = defineProps({
  deptOptions: { type: Array, default: () => [] },
  column_type: { type: Array, default: () => [] },
  userList: { type: Array, default: () => [] },
  deptList: { type: Array, default: () => [] },
});

const emit = defineEmits(["success", "closed"]);

const state = reactive({
  visible: false,
  title: "",
  info: false,
  data: {},
});

const dpModelRef = ref(null);
const loading = ref(false);
const businessLoading = ref(false);
const domainLoading = ref(false);

/**
 * 获取对象/指标信息
 * @param {Object} row 行数据
 * @returns {Object} { label, icon }
 */
const getObjInfo = (row) => {
  return getEntityInfoByCat(row.columnCat);
};

const businessCategoryList = ref([]);
const dataDomainList = ref([]);
const tableData = ref([]);
const isResetting = ref(false);
const isInitializing = ref(false);

const granularityOptions = ref([]);
const namingRuleList = ref([]);
const secondLevelDocs = ref([]);

/**
 * 获取标准登记选项（二级文档）
 * @param {string} type 标准类型
 * @param {boolean} preserveSelection 是否保留当前选择
 */
const fetchSecondLevelDocs = async (type, preserveSelection = false) => {
  if (!type) {
    secondLevelDocs.value = [];
    if (!preserveSelection) {
      form.value.documentId = "";
    }
    return;
  }

  try {
    const tempDocId = preserveSelection ? form.value.documentId : "";
    secondLevelDocs.value = [];
    const res = await listDpDocument({ type });
    secondLevelDocs.value = (res.data?.rows || res.rows || []).map((d) => ({
      label: d.name,
      value: d.id,
    }));

    if (tempDocId) {
      form.value.documentId = tempDocId;
    } else if (!preserveSelection) {
      form.value.documentId = "";
    }
  } catch (error) {
    console.error("获取标准登记失败:", error);
    secondLevelDocs.value = [];
    if (!preserveSelection) {
      form.value.documentId = "";
    }
  }
};

/**
 * 获取选中粒度的文本标签
 * @param {Array} values 选中的粒度值数组
 * @returns {string} 拼接后的标签文本
 */
const getGranularityLabels = (values) => {
  if (!values || !values.length) return "-";
  return values
    .map((val) => {
      const opt = granularityOptions.value.find((o) => o.value == val);
      return opt ? opt.label : val;
    })
    .join("、");
};

const timeTotal = ref(0);
const granularityTotal = ref(0);
const derivedTotal = ref(0);

const timeTableData = ref([]);
const granularityTableData = ref([]);
const derivedTableData = ref([]);

const timeTableRef = ref(null);
const granularityTableRef = ref(null);
const derivedTableRef = ref(null);

const timeTableColumns = [
  {
    prop: "engName",
    label: "字段英文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "cnName",
    label: "字段中文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "description",
    label: "描述",
    minWidth: "150",
    showOverflowTooltip: true,
    align: "left",
  },
  { prop: "columnType", label: "数据类型", width: "100", align: "left" },
  {
    prop: "columnCat",
    label: "字段角色",
    width: "100",
    dict: "dws_column_cat",
  },
  {
    prop: "timeGranularity",
    label: "时间粒度",
    width: "100",
    align: "left",
    dict: "dm_model_data_timeliness",
  },
];

const granularityTableColumns = [
  {
    prop: "engName",
    label: "字段英文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "cnName",
    label: "字段中文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "description",
    label: "描述",
    minWidth: "150",
    showOverflowTooltip: true,
    align: "left",
  },
  { prop: "columnType", label: "数据类型", width: "100", align: "left" },
  {
    prop: "columnCat",
    label: "字段角色",
    width: "100",
    dict: "dws_column_cat",
  },
  {
    prop: "objName",
    label: "对应业务对象",
    width: "120",
    showOverflowTooltip: true,
    align: "left",
    slot: "objName",
  },
  {
    prop: "pkFlag",
    label: "是否主键",
    width: "80",
    align: "center",
    slot: "isPk",
  },
];

const derivedTableColumns = [
  {
    prop: "engName",
    label: "指标英文名",
    minWidth: "150",
    showOverflowTooltip: true,
  },
  {
    prop: "cnName",
    label: "指标中文名",
    minWidth: "120",
    showOverflowTooltip: true,
  },
  {
    prop: "caliber",
    label: "指标口径",
    minWidth: "180",
    showOverflowTooltip: true,
  },
  {
    prop: "atomicName",
    label: "原子指标",
    minWidth: "100",
    showOverflowTooltip: true,
  },
  {
    prop: "bizConditionName",
    label: "业务限定",
    minWidth: "100",
    showOverflowTooltip: true,
  },
  { prop: "statisticPeriod", label: "统计周期", width: "100" },
  { prop: "columnType", label: "数据类型", width: "120" },
  { prop: "unitName", label: "度量单位", width: "80", align: "center" },
  {
    prop: "modelName",
    label: "来源逻辑表",
    minWidth: "150",
    showOverflowTooltip: true,
  },
  {
    prop: "description",
    label: "描述",
    minWidth: "150",
    showOverflowTooltip: true,
  },
];

/**
 * 时间字段表格数据加载方法
 * @returns {Promise<Object>} 包含数据的 Promise
 */
const timeTableFunc = () => {
  timeTotal.value = timeTableData.value.length;
  return Promise.resolve({ data: timeTableData.value });
};

/**
 * 粒度字段表格数据加载方法
 * @returns {Promise<Object>} 包含数据的 Promise
 */
const granularityTableFunc = () => {
  granularityTotal.value = granularityTableData.value.length;
  return Promise.resolve({ data: granularityTableData.value });
};

/**
 * 派生指标字段表格数据加载方法
 * @returns {Promise<Object>} 包含数据的 Promise
 */
const derivedTableFunc = () => {
  derivedTotal.value = derivedTableData.value.length;
  return Promise.resolve({ data: derivedTableData.value });
};

const defaultFormState = {
  id: undefined,
  modelName: "",
  tableCase: "2",
  tableNameNotation: "",
  modelComment: "",
  contact: "",
  contactNumber: "",
  description: "",
  status: "0",
  dataSectionId: null,
  themeDomainId: null,
  dataTimeliness: null,
  statisticsEntityIds: [],
  entityType: "1",
  objType: "1",
  businessType: "1",
  documentType: "",
  documentId: "",
};

const form = ref({ ...defaultFormState });

// 统计时效映射字典，用于快速生成时间字段
const timelinessMap = {
  1: {
    engName: "ds",
    cnName: "统计日期",
    columnType: "DATE",
    timeSemantics: "业务时间",
    timeGranularity: "1",
    standard: "日期标准",
    description: "汇总数据所属业务日期",
    columnCat: "3",
  },
  2: {
    engName: "ds",
    cnName: "统计小时",
    columnType: "DATE",
    timeSemantics: "业务时间",
    timeGranularity: "2",
    standard: "时间标准",
    description: "汇总数据所属业务日期",
    columnCat: "3",
  },
  3: {
    engName: "ds",
    cnName: "统计分钟",
    columnType: "DATE",
    timeSemantics: "业务时间",
    timeGranularity: "3",
    standard: "时间标准",
    description: "汇总数据所属业务日期",
    columnCat: "3",
  },
};

/**
 * 处理统计时效变更，自动生成对应的时间字段
 * @param {string} newVal 统计时效值
 */
const handleTimelinessChange = (newVal) => {
  timeTableData.value = timelinessMap[newVal] ? [timelinessMap[newVal]] : [];
  timeTableRef.value?.getList();

  updateModelNames();
};

const updateModelNames = () => {
  if (isInitializing.value) return;

  // 依据 utils 的统一 DWS 命名规则生成表名 (分层前缀 + 主题域 + 统计粒度 + 时效)
  const context = {
    namingRules: namingRuleList.value || [],
    themeList: dataDomainList.value || [],
    granularityOptions: granularityOptions.value || [],
    timelinessDict: dm_model_data_timeliness.value || [],
    tableTypeDict: dm_table_type.value || [],
  };

  const namingRow = {
    tableType: "DWS",
    tableCase: form.value.tableCase,
    themeDomainId: form.value.themeDomainId,
    statisticsGranularity: form.value.statisticsEntityIds || [],
    dataTimeliness: form.value.dataTimeliness,
  };

  const { tableName, chineseName } = generateAssetTableNames(
    namingRow,
    context
  );

  // 中文名同样按统一规则生成
  form.value.modelComment = chineseName || form.value.modelComment;

  // 去掉固定的分层前缀，剩余部分作为可编辑的表英文名 (表前缀在输入框中展示)
  const pref = tablePrefix.value;
  let suffix = tableName || "";
  if (pref && suffix.toLowerCase().startsWith(pref.toLowerCase())) {
    suffix = suffix.substring(pref.length);
  }
  form.value.modelName = suffix;

  generateModelName();
};

/**
 * 处理统计粒度变更，自动生成对应的粒度字段
 * @param {Array} newVal 选中的统计粒度数组
 */
const handleGranularityChange = (newVal) => {
  if (!newVal || newVal.length === 0) {
    granularityTableData.value = [];
    granularityTableRef.value?.getList();
    updateModelNames();
    return;
  }

  const isUpper = form.value.tableCase === "1";

  // 1. 更新预览表格数据，并根据表大小写转换字段英文名
  granularityTableData.value = newVal
    .map((id) => {
      const entity = granularityOptions.value.find((item) => item.value === id);
      if (entity) {
        let engName = entity.engName ? `${entity.engName}_id` : "_id";
        engName = isUpper ? engName.toUpperCase() : engName.toLowerCase();

        return {
          engName: engName,
          cnName: entity.name ? `${entity.name}_编号` : "_编号",
          columnType: "STRING",
          columnCat: "1",
          objName: entity.name,
          pkFlag: "1",
          dataElemName: "",
          description: entity.description,
        };
      }
      return null;
    })
    .filter(Boolean);

  granularityTableRef.value?.getList();
  updateModelNames();
};

/**
 * 处理数据板块变更
 * @param {number|string} newVal 数据板块ID
 */
const handleDataSectionChange = (newVal) => {
  if (newVal) {
    fetchDataDomain(newVal);
    fetchNamingRules(newVal);
  } else {
    dataDomainList.value = [];
    namingRuleList.value = [];
  }
  if (!isInitializing.value) {
    form.value.themeDomainId = null;
  }
  generateModelName();
};

/**
 * 获取命名规则列表
 * @param {number|string} dataSectionId 数据板块ID
 */
const fetchNamingRules = async (dataSectionId) => {
  if (!dataSectionId) return;
  try {
    const res = await listNamingRule({
      dataSectionId: dataSectionId,
      type: "4",
    });
    namingRuleList.value = res.data?.rows || res.rows || [];

    // 获取命名规则后，如果已经选了时效，则重新触发以更新表名后缀
    if (form.value.dataTimeliness) {
      handleTimelinessChange(form.value.dataTimeliness);
    }
    generateModelName();
  } catch (error) {
    console.error("获取命名规则失败:", error);
  }
};

/**
 * 获取统计粒度选项：与派生指标一致，包含维度表的业务对象和事实表的业务活动。
 * @param {number|string} themeDomainId 主题域ID
 */
const fetchGranularityOptions = async (themeDomainId) => {
  if (!themeDomainId) {
    granularityOptions.value = [];
    return;
  }
  try {
    const res = await listDmEntity({
      pageNum: 1,
      pageSize: 1000,
      themeDomainId: themeDomainId,
      validFlag: true,
      orderByColumn: "create_time",
      isAsc: "descending",
    });
    const rows = res.data?.rows || res.data || res.rows || [];
    granularityOptions.value = rows.map((item) => ({
      ...item,
      label: item.name,
      value: item.id,
    }));
  } catch (error) {
    console.error("获取统计粒度失败:", error);
    granularityOptions.value = [];
  }
};

/**
 * 处理主题域变更
 * @param {number|string} newVal 主题域ID
 */
const handleThemeDomainChange = (newVal) => {
  generateModelName();
  if (!isInitializing.value) {
    form.value.statisticsEntityIds = [];
    granularityTableData.value = [];
  }
  fetchGranularityOptions(newVal);
};

/**
 * 在树形结构中查找对应的节点文本
 * @param {Array} tree 树形数据
 * @param {number|string} id 节点值
 * @param {string} valueKey 节点值字段名，默认为 'id'
 * @param {string} labelKey 节点文本字段名，默认为 'displayName'
 * @returns {string} 找到的节点文本或 '-'
 */
const getTreeLabel = (tree, id, valueKey = "id", labelKey = "displayName") => {
  let label = "-";
  const findNode = (list) => {
    for (const node of list) {
      if (String(node[valueKey]) === String(id)) {
        label = node[labelKey];
        return true;
      }
      if (node.children?.length && findNode(node.children)) {
        return true;
      }
    }
  };
  findNode(tree);
  return label;
};

/**
 * 格式化树形数据，生成展示名称
 * @param {Array} list 树形列表数据
 * @returns {Array} 格式化后的树形数据
 */
const formatTreeData = (list) => {
  return list.map((item) => {
    const newItem = { ...item, id: Number(item.id) };
    const abbreviation = item.engName || item.shortName;
    newItem.displayName = abbreviation
      ? `${item.name} / ${abbreviation}`
      : item.name;
    if (item.children?.length) {
      newItem.children = formatTreeData(item.children);
    }
    return newItem;
  });
};

/**
 * 获取所有的下拉选项（数据板块）
 */
const fetchAllOptions = async () => {
  businessLoading.value = true;
  try {
    const res = await listDataSection({
      pageNum: 1,
      pageSize: 1000,
      orderByColumn: "create_time",
      isAsc: "descending",
      validFlag: true,
    });
    const rows = res.data?.rows || res.data || res.rows || [];
    businessCategoryList.value = formatTreeData(rows);
  } finally {
    businessLoading.value = false;
  }
};

/**
 * 根据数据板块ID获取主题域数据
 * @param {number|string} dataSectionId 数据板块ID
 */
const fetchDataDomain = async (dataSectionId) => {
  if (!dataSectionId) {
    dataDomainList.value = [];
    return;
  }
  domainLoading.value = true;
  try {
    const res = await listThemeDomain({
      pageNum: 1,
      pageSize: 1000,
      orderByColumn: "create_time",
      isAsc: "descending",
      dataSectionId: dataSectionId,
      validFlag: true,
    });
    const tree = proxy.handleTree(
      res.data?.rows || res.data || res.rows || [],
      "id",
      "parentId"
    );
    dataDomainList.value = formatTreeData(tree);
  } finally {
    domainLoading.value = false;
  }
};

/**
 * 自动生成表名（依据配置规则拼接）
 * @param {Object} [initialRow=null] 初始行数据(编辑回显时使用)
 */
const generateModelName = (initialRow = null) => {
  if (isResetting.value) return;

  const rule = namingRuleList.value[0];
  const dynamicLayerEngName = rule?.tableNamePrefix
    ? rule.tableNamePrefix.replace(/_$/, "")
    : "dws";

  if (initialRow) {
    form.value.tableNameNotation = formatModelName({
      ...form.value,
      dataLayerEngName: dynamicLayerEngName,
      modelNameSuffix: form.value.modelName,
    });
    return;
  }

  if (isInitializing.value) return;

  form.value.tableNameNotation = formatModelName({
    dataLayerEngName: dynamicLayerEngName,
    modelNameSuffix: form.value.modelName,
    tableCase: form.value.tableCase,
  });

  const biz = findInTree(businessCategoryList.value, form.value.dataSectionId);
  form.value.businessCategoryCode = biz?.code || "";
};

// 表单校验规则
const rules = ref({
  modelComment: [
    {
      required: true,
      validator: validateTrimmedRequired("表中文名称不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  modelName: [
    {
      required: true,
      validator: validateTrimmedRequired("表英文名称不能为空", 50),
      trigger: ["blur", "change"],
    },
    {
      validator: validateAlphaNumUnderscore("表名只能包含字母、数字和下划线"),
      trigger: ["blur", "change"],
    },
  ],
  dataSectionId: [
    {
      required: true,
      validator: validateTrimmedRequired("业务分类不能为空"),
      trigger: "change",
    },
  ],
  themeDomainId: [
    {
      required: true,
      validator: validateTrimmedRequired("数据分域不能为空"),
      trigger: "change",
    },
  ],
  dataTimeliness: [
    { required: true, message: "统计时效不能为空", trigger: "change" },
  ],
  statisticsEntityIds: [
    {
      required: true,
      type: "array",
      message: "统计粒度不能为空",
      trigger: "change",
    },
  ],
  status: [
    {
      required: true,
      validator: validateTrimmedRequired("状态不能为空"),
      trigger: "change",
    },
  ],
  description: [
    {
      validator: validateLengthRange(0, 500, "描述不能超过500个字符"),
      trigger: ["blur", "change"],
    },
  ],
});

/**
 * 处理联系人选择变更，自动填充联系方式
 * @param {number|string} selectedValue 选中的联系人ID
 */
const handleContactChange = (selectedValue) => {
  const selectedUser = props.userList.find(
    (user) => Number(user.userId) === Number(selectedValue)
  );
  form.value.contactNumber = selectedUser?.phonenumber || "";
};

/**
 * 重置表单和表格数据
 */
const reset = () => {
  isResetting.value = true;
  loading.value = false;
  form.value = { ...defaultFormState };
  tableData.value = [];
  secondLevelDocs.value = [];
  dpModelRef.value?.resetFields();
  setTimeout(() => {
    isResetting.value = false;
  }, 100);
};

/**
 * 关闭弹窗
 */
const closeDialog = () => {
  state.visible = false;
  reset();
};

/**
 * 初始化列数据
 * @param {Object} data 逻辑表详情数据
 */
const initColumnData = async (data) => {
  if (!data) return;

  const allColumns =
    data.columnList && data.columnList.length > 0
      ? data.columnList
      : data.statisticsColumnList || [];

  const granCols = allColumns.filter((col) => col.columnCat === "1");
  if (granCols.length > 0) {
    granularityTableData.value = granCols.map((col) => {
      // 如果没有 objName，尝试根据 engName 或 cnName 从 granularityOptions 中匹配回显
      if (!col.objName && granularityOptions.value.length > 0) {
        const entity = granularityOptions.value.find(
          (item) =>
            (item.engName &&
              (col.engName === item.engName ||
                col.engName === `${item.engName}_id`)) ||
            (item.name &&
              (col.cnName === item.name || col.cnName === `${item.name}_编号`))
        );
        if (entity) {
          col.objName = entity.name;
        }
      }
      return col;
    });
  } else if (
    form.value.statisticsEntityIds &&
    form.value.statisticsEntityIds.length > 0
  ) {
    // 如果没有列数据，但有统计粒度，则根据粒度生成预览数据
    const isUpper = form.value.tableCase === "1";
    granularityTableData.value = form.value.statisticsEntityIds
      .map((id) => {
        const entity = granularityOptions.value.find(
          (item) => item.value === id
        );
        if (entity) {
          let engName = entity.engName ? `${entity.engName}_id` : "_id";
          engName = isUpper ? engName.toUpperCase() : engName.toLowerCase();
          return {
            engName: engName,
            cnName: entity.name ? `${entity.name}_编号` : "_编号",
            columnType: "STRING",
            columnCat: "1",
            objName: entity.name,
            pkFlag: "1",
            description: entity.description,
          };
        }
        return null;
      })
      .filter(Boolean);
  } else {
    granularityTableData.value = [];
  }
  derivedTableData.value = allColumns.filter((col) =>
    ["2", "4"].includes(col.columnCat)
  );

  const timeCols = allColumns
    .filter((col) => col.columnCat === "3")
    .map((col) => ({
      ...col,
      timeGranularity: data.dataTimeliness,
    }));
  timeTableData.value =
    timeCols.length > 0
      ? timeCols
      : timelinessMap[data.dataTimeliness]
      ? [
          {
            ...timelinessMap[data.dataTimeliness],
            timeGranularity: data.dataTimeliness,
          },
        ]
      : [];

  await nextTick();
  timeTableRef.value?.getList();
  granularityTableRef.value?.getList();
  derivedTableRef.value?.getList();
};

/**
 * 打开弹窗，初始化数据
 * @param {Object} config 弹窗配置及回显数据
 */
const open = async (config) => {
  Object.assign(state, config);
  state.visible = true;
  isInitializing.value = true;

  const optionsPromise = fetchAllOptions();

  if (config.data?.id) {
    const echoData = { ...config.data };

    // 1. 兼容 statisticsStr JSON 字符串或 statisticsEntityIds 数组的情况
    if (echoData.statisticsStr) {
      try {
        const statsArr =
          typeof echoData.statisticsStr === "string"
            ? JSON.parse(echoData.statisticsStr)
            : echoData.statisticsStr;
        if (Array.isArray(statsArr)) {
          echoData.statisticsEntityIds = statsArr.map((item) =>
            Number(item.id)
          );
          // 预先填充粒度选项，避免在接口拉取回来前或详情状态下显示 ID
          granularityOptions.value = statsArr.map((item) => ({
            label: item.name,
            value: Number(item.id),
            id: Number(item.id),
            name: item.name,
            engName: item.engName,
          }));
        }
      } catch (e) {
        console.error("解析 statisticsStr 失败:", e);
        echoData.statisticsEntityIds = [];
      }
    } else if (typeof echoData.statisticsEntityIds === "string") {
      echoData.statisticsEntityIds = echoData.statisticsEntityIds
        .split(",")
        .filter(Boolean)
        .map(Number);
    } else if (!Array.isArray(echoData.statisticsEntityIds)) {
      echoData.statisticsEntityIds = [];
    }

    // 2. 调接口拉取列数据以确保回显完整 (DWS 模型详情接口通常不带列，需额外拉取)
    try {
      const colRes = await listDmModelColumn({
        tableType: "DWS",
        modelId: echoData.id,
        pageSize: 500,
      });
      echoData.columnList = colRes.data?.rows || colRes.rows || [];
    } catch (e) {
      console.error("拉取列数据失败:", e);
    }

    // 3. 基本信息回显处理
    const resolvedTableCase = String(
      echoData.tableCase ??
        (echoData.tableNameNotation &&
        echoData.tableNameNotation === echoData.tableNameNotation.toUpperCase()
          ? "1"
          : "2")
    );
    echoData.tableCase = resolvedTableCase;

    if (echoData.businessCategoryId)
      echoData.dataSectionId = echoData.businessCategoryId;
    if (echoData.dataSectionId)
      echoData.dataSectionId = Number(echoData.dataSectionId);
    if (echoData.themeDomainId)
      echoData.themeDomainId = Number(echoData.themeDomainId);
    if (echoData.contact) echoData.contact = Number(echoData.contact);
    if (echoData.documentId) echoData.documentId = Number(echoData.documentId);
    if (echoData.documentType) {
      echoData.documentType = String(echoData.documentType);
      fetchSecondLevelDocs(echoData.documentType, true);
    }

    // 4. 并行加载关联数据
    if (echoData.dataSectionId) {
      fetchDataDomain(echoData.dataSectionId);
      fetchNamingRules(echoData.dataSectionId);
    }

    Object.assign(form.value, echoData);

    // 5. 初始化选项及预览表格
    if (echoData.themeDomainId) {
      await fetchGranularityOptions(echoData.themeDomainId);
    }

    form.value.statisticsEntityIds = echoData.statisticsEntityIds || [];
    await initColumnData(echoData);
  } else {
    reset();
    timeTableData.value = [];
    granularityTableData.value = [];
    derivedTableData.value = [];
    await nextTick();
    timeTableRef.value?.getList();
    granularityTableRef.value?.getList();
    derivedTableRef.value?.getList();

    // 从派生指标新标签页进入：先加载联动选项，再回填，避免变更处理清空下级字段。
    if (config.prefill) {
      const prefill = config.prefill;
      await Promise.all([
        optionsPromise,
        fetchDataDomain(prefill.dataSectionId),
        fetchNamingRules(prefill.dataSectionId),
        fetchGranularityOptions(prefill.themeDomainId),
      ]);
      Object.assign(form.value, {
        dataSectionId: prefill.dataSectionId,
        themeDomainId: prefill.themeDomainId,
        dataTimeliness: prefill.dataTimeliness,
        statisticsEntityIds: [...prefill.statisticsEntityIds],
      });
      await nextTick();
      dpModelRef.value?.clearValidate();
    }
  }

  setTimeout(() => {
    isInitializing.value = false;
    if (!config.data?.id) {
      handleTimelinessChange(form.value.dataTimeliness);
      handleGranularityChange(form.value.statisticsEntityIds);
    }
    generateModelName(config.data?.id ? config.data : null);
  }, 200);
};

/**
 * 确认提交弹窗数据
 */
const confirmDialog = async () => {
  if (!dpModelRef.value) return;
  try {
    await dpModelRef.value.validate();
  } catch (error) {
    return; // 表单校验未通过
  }

  loading.value = true;

  const reqData = {
    ...form.value,
    tableType: "DWS",
  };

  const domain = findInTree(dataDomainList.value, form.value.themeDomainId);
  if (domain) {
    reqData.themeDomainCode = domain.code;
  }

  try {
    let res;
    if (reqData.id != null) {
      res = await updateDmModel(reqData);
    } else {
      res = await saveDws(reqData);
    }

    if (!res || res.code === undefined || res.code === 200) {
      proxy.$modal.msgSuccess(reqData.id != null ? "修改成功" : "新增成功");
      emit("success");
      closeDialog();
    }
  } catch (error) {
    console.error("保存失败:", error);
  } finally {
    loading.value = false;
  }
};

/**
 * 停止保存加载状态
 */
const stopLoading = () => {
  loading.value = false;
};

defineExpose({ open, closeDialog, stopLoading });
</script>

<style scoped>
.case-toggle {
  background-color: var(--qt-primary) !important;
  color: var(--qt-text-inverse) !important;
  border-color: var(--qt-primary) !important;
}
.case-toggle:hover {
  opacity: 0.8;
  background-color: var(--qt-primary-hover) !important;
  color: var(--qt-text-inverse) !important;
}

.obj-name-wrapper {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);

  .obj-icon {
    width: 16px;
    height: 16px;
    flex-shrink: 0;
    object-fit: contain;
  }
}
</style>

