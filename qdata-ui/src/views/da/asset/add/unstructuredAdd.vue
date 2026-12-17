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
  <!-- 非结构化数据 -->
  <el-form-item label="文件名" prop="fileName">
    <el-input v-model="localForm.fileName" placeholder="文件名" disabled />
  </el-form-item>
  <el-form-item label="文件类型" prop="fileType">
    <el-input v-model="localForm.fileType" placeholder="文件类型" disabled />
  </el-form-item>
  <el-form-item
    label="资产名称"
    prop="name"
    :rules="
      getValidationRules([
        { required: true, message: '请输入资产名称', trigger: 'blur' },
      ])
    "
  >
    <el-input v-model="localForm.name" placeholder="请输入资产名称" />
  </el-form-item>
  <el-form-item
    label="业务板块"
    prop="dataSectionId"
    :rules="
      getValidationRules([
        {
          required: true,
          message: '请选择业务板块',
          trigger: 'change',
        },
      ])
    "
  >
    <DataSectionSelect
      v-model="localForm.dataSectionId"
      :options="dataSectionList"
      :loading="sectionLoading"
      placeholder="请选择业务板块"
      style="width: 100%"
    />
  </el-form-item>
  <el-form-item
    label="主题域"
    prop="themeDomainId"
    :rules="
      getValidationRules([
        {
          required: true,
          message: '请选择主题域',
          trigger: 'change',
        },
      ])
    "
  >
    <el-tree-select
      v-model="localForm.themeDomainId"
      :data="themeDomainList"
      :loading="themeLoading"
      :props="{
        value: 'id',
        label: 'displayName',
        children: 'children',
      }"
      node-key="id"
      value-key="id"
      placeholder="请选择主题域"
      check-strictly
      filterable
      clearable
      style="width: 100%"
    />
  </el-form-item>
  <qt-form-item
    label="数据连接名称"
    prop="datasourceId"
    :rules="
      getValidationRules([
        { required: true, message: '请选择数据连接名称', trigger: 'change' },
      ])
    "
    :tip="{ content: '选择该资产所依赖的数据连接，即数据源实例。' }"
  >
    <DatasourceList
      v-model="localForm.datasourceId"
      placeholder="请选择数据连接名称"
      @change="handleDatasourceChange"
      filterable
      :disabled="
        !props.isRegister && localForm.id && localForm.createType == '2'
      "
      flag="daAssetUnstructured"
      datasource-type="FTP,OSS-ALIYUN,HDFS"
      :project="props.type == '1' ? true : false"
    />
  </qt-form-item>

  <el-form-item label="数据连接类型" prop="datasourceType">
    <el-input
      v-model="localForm.datasourceType"
      disabled
      placeholder="请选择数据连接类型"
    />
  </el-form-item>

  <div
    v-if="localForm.filePath && false"
    class="file-desc-row row-full"
    style="margin-bottom: var(--qt-space-5)"
  >
    <el-descriptions title="" :column="2" border>
      <el-descriptions-item
        v-for="(item, index) in fileDesc"
        :key="index"
        label-class-name="base-label"
        class-name="base-content"
      >
        <template #label>
          <div class="cell-item">{{ item.label }}</div>
        </template>
        <span v-if="item.key == 'size'">{{
          (item.value / 1024).toFixed(2) + "KB"
        }}</span>
        <span v-else>{{ item.value }}</span>
      </el-descriptions-item>
    </el-descriptions>
  </div>

  <el-dialog
    class="file-dialog"
    title="选择文件"
    width="900px"
    v-model="visibleDialog"
    draggable
    destroy-on-close
    :append-to="$refs['app-container']"
  >
    <div class="file-main" v-loading="upload.isUploading">
      <div class="head">
        <el-upload
          ref="uploadRef"
          :limit="1"
          :headers="upload.headers"
          :action="upload.url"
          :disabled="upload.isUploading"
          :data="uploadData"
          :before-upload="handleBeforeUpload"
          :on-progress="handleFileUploadProgress"
          :on-success="handleFileSuccess"
          :on-error="handleUploadError"
          :show-file-list="false"
        >
          <el-button type="primary" size="small">上传文件</el-button>
        </el-upload>
        <div class="back">
          <el-text class="back-btn" type="primary" @click="handleBack">
            <el-icon>
              <Back />
            </el-icon>
            <span style="margin-left: 5px">返回</span>
          </el-text>
          <div class="catalogue">
            <!-- 默认展示根目录 -->
            <el-text type="primary" @click="handleCatalogue('/')">
              <span class="catalogue-text">{{ localForm.datasourceName }}</span>
            </el-text>
            <span class="catalogue-split" v-if="catalogues.length != 0">
              /
            </span>
            <el-text
              type="primary"
              @click="handleCatalogue(item)"
              v-for="(item, index) in catalogues"
              :key="item"
            >
              <span class="catalogue-text">{{ item }}</span>
              <span
                class="catalogue-split"
                v-if="index != catalogues.length - 1"
              >
                /
              </span>
            </el-text>
          </div>
        </div>
      </div>
      <!-- :tree-props="{ children: 'children', hasChildren: 'hasChildren' }" -->
      <el-table
        height="380px"
        v-loading="fileListLoading"
        :data="currentPageData"
        row-key="id"
        @selection-change="handleSelectionChange"
        @row-click="handleRowClick"
      >
        <el-table-column type="selection" width="55" :selectable="selectable" />
        <el-table-column
          label="文件名"
          prop="name"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            <div class="fileName">
              <img
                v-if="scope.row.directory"
                src="../../../../assets/modules/da/icons/asset/icon-file-folder.svg"
                alt=""
              />
              <img
                v-else
                src="../../../../assets/modules/da/icons/asset/icon-file.svg"
                alt=""
                style="width: 12px; height: 12px; margin-right: 5px"
              />
              <span>{{ scope.row.name || "-" }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          label="文件大小"
          prop="size"
          :show-overflow-tooltip="{ effect: 'light' }"
          align="left"
        >
          <template #default="scope">
            <span>{{
              scope.row.directory
                ? "-"
                : (scope.row.size / 1024).toFixed(2) + "KB" || "-"
            }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="更新时间"
          prop="lastModified"
          :show-overflow-tooltip="{ effect: 'light' }"
          align="left"
        >
          <template #default="scope">
            {{ scope.row.lastModified || "-" }}
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table>
      <qt-pagination
        v-show="fileList.length > 0"
        :total="fileList.length"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
      />
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {
  ref,
  watch,
  getCurrentInstance,
  onMounted,
  reactive,
  computed,
} from "vue";
import { isEqual } from "lodash-es";
import { getFileList } from "@/api/da/asset/asset.js";
import { getToken } from "@/utils/auth.js";
import useUserStore from "@/store/system/user.js";
import DatasourceList from "@/components/QtDatasource/List.vue";
import { listDataSection } from "@/api/dm/dataSection/dataSection";
import DataSectionSelect from "@/views/dm/model/components/dataSectionSelect.vue";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import { findInTree } from "@/utils/dm/utils";
import { handleTree } from "@/utils/anivia.js";

const props = defineProps({
  form: { type: Object, default: () => ({}) },
  isRegister: Boolean,
  type: String,
  disabledValidation: { type: Boolean, default: false },
});
const emit = defineEmits(["update:form"]);

const { proxy } = getCurrentInstance();

const getValidationRules = (rules) => {
  if (props.disabledValidation) return [];
  return rules;
};

const userStore = useUserStore();

const queryParams = reactive({ pageNum: 1, pageSize: 10 });
const currentPageData = computed(() => {
  const startIndex = (queryParams.pageNum - 1) * queryParams.pageSize;
  const endIndex = startIndex + queryParams.pageSize;
  return fileList.value.slice(startIndex, endIndex);
});

/*** 上传文件参数 */
const upload = reactive({
  isUploading: false,
  headers: { Authorization: "Bearer " + getToken() },
  url: import.meta.env.VITE_APP_BASE_API + "/da/dataSource/file",
  fileSize: 50,
});
const uploadData = computed(() => {
  return {
    datasourceId: localForm.value.datasourceId,
    path: currPath.value,
  };
});
const handleBeforeUpload = () => {
  return true;
};
/**文件上传中处理 */
const handleFileUploadProgress = () => {
  upload.isUploading = true;
};
// 上传失败
function handleUploadError(err) {
  console.log(err, "err");
  upload.isUploading = false;
  proxy.$modal.msgWarning("上传文件失败，请联系管理员");
}
/** 文件上传成功处理 */
const handleFileSuccess = (response, file) => {
  console.log(response, "response");
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  if (response.code == 200) {
    proxy.$modal.msgSuccess("上传结果：" + response.msg);
  } else {
    proxy.$modal.msgWarning("上传结果：" + response.msg);
  }
  getList();
};

let loading = ref(false);
let sectionLoading = ref(false);
let themeLoading = ref(false);
let dataSectionList = ref([]);
let themeDomainList = ref([]);
const isInitializing = ref(false);


const localForm = ref({ ...props.form });

const formatTreeData = (list) => {
  return list.map((item) => {
    const newItem = { ...item };
    newItem.id = Number(item.id);
    const abbreviation = item.engName || item.shortName;
    newItem.displayName = abbreviation
      ? `${item.name} / ${abbreviation}`
      : item.name;
    if (item.children && item.children.length) {
      newItem.children = formatTreeData(item.children);
    }
    return newItem;
  });
};

const fetchAllOptions = () => {
  sectionLoading.value = true;
  const p1 = listDataSection({
    pageNum: 1,
    pageSize: 1000,
    validFlag: true,
  })
    .then((res) => {
      const list = res.data?.rows || res.data || res.rows || [];
      dataSectionList.value = formatTreeData(list);
    })
    .finally(() => {
      sectionLoading.value = false;
    });

  return Promise.all([p1]);
};

const fetchThemeDomain = (dataSectionId) => {
  if (!dataSectionId) {
    themeDomainList.value = [];
    return Promise.resolve();
  }
  themeLoading.value = true;
  return listThemeDomain({
    dataSectionId: dataSectionId,
    validFlag: true,
  })
    .then((res) => {
      const tree = handleTree(
        res.data?.rows || res.data || res.rows || [],
        "id",
        "parentId"
      );
      themeDomainList.value = formatTreeData(tree);
    })
    .finally(() => {
      themeLoading.value = false;
    });
};

// 数据源变化时
const handleDatasourceChange = async (id, selected) => {
  if (!selected) return;
  const { datasourceType, datasourceConfig, datasourceName } = selected;
  const config = JSON.parse(datasourceConfig);

  Object.assign(localForm.value, {
    datasourceType,
    datasourceName,
    dbname: config.dbname,
    datasourceId: id,
    filePath: "",
  });
};

const fileDesc = ref([
  {
    key: "name",
    label: "文件名",
    value: "-",
  },
  {
    key: "type",
    label: "文件类型",
    value: "-",
  },
  {
    key: "size",
    label: "文件大小",
    value: "-",
  },
  {
    key: "path",
    label: "文件路径",
    value: "-",
  },
  {
    key: "createTime",
    label: "创建时间",
    value: "-",
  },
  {
    key: "lastModified",
    label: "修改时间",
    value: "-",
  },
  {
    key: "time",
    label: "访问时间",
    value: "-",
  },
]);
const getFileDesc = () => {
  fileDesc.value.forEach((item) => {
    if (
      single.value[item.key] !== undefined &&
      single.value[item.key] != null
    ) {
      item.value = single.value[item.key];
    }
  });
};

const visibleDialog = ref(false);
const handleSearch = () => {
  if (localForm.value.datasourceId) {
    visibleDialog.value = true;
    getList();
  } else {
    return proxy.$modal.msgWarning("未选择源数据连接名称，请选择完成后重试");
  }
};
// 返回上级目录
const handleBack = () => {
  if (catalogues.value.length > 1) {
    currPath.value =
      "/" + catalogues.value.slice(0, catalogues.value.length - 1).join("/");
    getList();
  } else if (catalogues.value.length == 1) {
    currPath.value = "";
    getList();
  }
};
// 切换目录
const handleCatalogue = (path) => {
  if (path == "/") {
    currPath.value = "";
  } else {
    currPath.value =
      "/" +
      catalogues.value.slice(0, catalogues.value.indexOf(path) + 1).join("/");
  }
  getList();
};
const currPath = ref("");
const catalogues = computed(() => {
  // eslint-disable-next-line no-useless-escape
  let path = currPath.value.match(/[^\/]+/g) || [];
  return path;
});

const fileList = ref([]);
const fileListLoading = ref(false);
const getList = () => {
  fileListLoading.value = true;
  let param = {
    datasourceId: localForm.value.datasourceId,
    path: currPath.value,
  };
  getFileList(param)
    .then((res) => {
      if (res.code == 200) {
        fileList.value = res.data;
      }
    })
    .finally(() => {
      fileListLoading.value = false;
    });
};
const selectable = (row) => {
  if (single.value.path) {
    return single.value.name == row.name;
  } else {
    return !row.directory;
  }
};
const single = ref({});
const handleSelectionChange = (selection) => {
  if (selection.length == 0) {
    single.value = {};
  } else if (selection.length == 1) {
    single.value = selection[0];
  } else {
    return proxy.$modal.msgWarning("数量限制，只能选择一个文件");
  }
};
const handleRowClick = (row) => {
  if (!row.directory) return;
  currPath.value = row.path;
  getList();
};
const cancel = () => {
  visibleDialog.value = false;
  single.value = {};
  fileList.value = [];
};
const submitForm = () => {
  if (!single.value.path) {
    return proxy.$modal.msgWarning(`未选择文件，请选择文件后重试`);
  }
  Object.assign(localForm.value, {
    filePath: single.value.path,
    fileName: single.value.name,
    fileType: single.value.type,
    fileSize: single.value.size,
    fileUpdateTime: single.value.lastModified,
    fileInfo: {
      name: single.value.name,
      path: single.value.path,
      size: single.value.size,
      lastModified: single.value.lastModified,
      type: single.value.type,
    },
  });
  getFileDesc();
  cancel();
};

watch(
  () => localForm.value.dataSectionId,
  (newVal) => {
    if (newVal) {
      fetchThemeDomain(newVal);
    } else {
      themeDomainList.value = [];
    }
    if (!isInitializing.value) {
      localForm.value.themeDomainId = null;
    }
  }
);

watch(
  [
    () => localForm.value.dataSectionId,
    () => localForm.value.themeDomainId,
  ],
  () => {
    if (localForm.value.dataSectionId) {
      const biz = findInTree(
        dataSectionList.value,
        localForm.value.dataSectionId
      );
      if (biz) localForm.value.businessCategoryCode = biz.code;
    }
    if (localForm.value.themeDomainId) {
      const theme = findInTree(
        themeDomainList.value,
        localForm.value.themeDomainId
      );
      if (theme) localForm.value.themeDomainCode = theme.code;
    }
  }
);

watch(
  () => localForm.value,
  (newVal) => {
    emit("update:form", newVal);
  },
  { deep: true }
);

watch(
  () => props.form,
  (newVal) => {
    if (!newVal) return;
    const mappedVal = { ...newVal };
    if (newVal.fileInfo && Object.keys(newVal.fileInfo).length > 0) {
      mappedVal.filePath = newVal.fileInfo.path;
      mappedVal.fileName = newVal.fileInfo.name;
      mappedVal.fileType = newVal.fileInfo.type;
      if (!isEqual(single.value, newVal.fileInfo)) {
        single.value = newVal.fileInfo;
        fileDesc.value.forEach((item) => {
          if (
            newVal.fileInfo[item.key] !== undefined &&
            newVal.fileInfo[item.key] != null
          ) {
            item.value = newVal.fileInfo[item.key];
          }
        });
      }
    }

    if (!isEqual(localForm.value, mappedVal)) {
      localForm.value = mappedVal;
    }
  },
  { deep: true, immediate: true }
);

onMounted(async () => {
  isInitializing.value = true;
  await fetchAllOptions();
  if (localForm.value.dataSectionId) {
    await fetchThemeDomain(localForm.value.dataSectionId);
  }
  isInitializing.value = false;
});
defineExpose({ fileDesc });
</script>

<style lang="scss" scoped>
.file-desc-row {
  margin-bottom: 15px;
}
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;

  .back {
    display: flex;
    align-items: center;

    .back-btn {
      cursor: pointer;
      display: flex;
      align-items: center;
      margin-right: 10px;
    }

    .catalogue {
      color: var(--el-color-primary);
      max-width: 500px;
      overflow: auto hidden;
      white-space: nowrap;

      &::-webkit-scrollbar {
        height: 2px;
      }
    }

    .catalogue-text {
      cursor: pointer;

      &:hover {
        text-decoration: underline;
      }
    }

    .catalogue-split {
      margin: 0 var(--qt-space-1) 0 2px;
    }
  }
}

:deep(.base-label) {
  width: 200px;

  .cell-item {
    font-weight: var(--qt-font-weight-medium);
  }
}

.fileName {
  display: flex;
  align-items: center;

  img {
    width: 18px;
    margin-right: 5px;
  }

  .el-icon {
    font-size: 12px;
    color: var(--el-color-primary);
    margin-right: 5px;
  }
}

// 隐藏表头全选选择框
:deep(.el-table__header .el-checkbox) {
  display: none;
}
</style>
<style lang="scss">
.app-container .el-dialog.file-dialog {
  .el-dialog__body {
    height: 500px;

    .file-main {
      width: 100%;
      height: 100%;
    }
  }
}
</style>
