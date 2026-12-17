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
    <qt-guide-tip tip-id="dp/dpDocument" />

    <div class="pagecont-top" v-show="showSearch">
      <el-form
        v-show="showSearch"
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        @submit.prevent
        class="btn-style"
      >
        <el-form-item :label="td('dp.document.standardName')" prop="search">
          <el-input
            class="el-form-input-width"
            v-model="queryParams.search"
            :placeholder="td('dp.document.standardNamePlaceholder')"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            plain
            type="primary"
            @click="handleQuery"
            @mousedown="(e) => e.preventDefault()"
          >
            <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
          </el-button>
          <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
            <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('common.button.reset') }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="list-title">
        {{ td('dp.document.total') }}
        <span style="color: #ff9800"> {{ total }} </span>
        {{ td('dp.document.standardCount') }}
        <span style="color: #0091ea">0</span>
        {{ td('dp.model.modelCount') }}
        <span style="color: #0baa84">0</span>
        {{ td('dp.dataElem.dataElemCount') }}
        <span style="color: #8876de">0</span>
        {{ td('dp.document.codeTableCount') }}
      </div>
    </div>

    <div class="pagecont-bottom" v-loading="loading">
      <div class="page-list" v-if="total > 0">
        <el-row :gutter="15">
          <el-col :span="12" v-for="(item, index) in searchList" :key="index">
            <div class="page-item">
              <div class="item-title">
                <div class="item-title-left">
                  <img :src="getFileIcon(item.fileUrl)" alt="" />
                  <div class="item-name">
                    <span class="item-name-title" :title="item.name">{{
                      item.name
                    }}</span>
                    <span
                      class="item-name-code ellipsis"
                      :title="item.fileName"
                    >{{ item.fileName }}</span>
                  </div>
                </div>
                <div class="item-title-right">
                  <div
                    class="form-btn"
                    @click="handleFilePreview(item.fileUrl, item.fileName)"
                  >
                    <!-- <img src="@/assets/modules/dp/icons/standardSearch/icon-two.svg" alt="" /> -->
                    <span>{{ td('common.button.view') }}</span>
                  </div>
                  <div class="form-btn" @click="handleView(item)">
                    <!-- <img src="@/assets/modules/dp/icons/standardSearch/icon-one.svg" alt="" /> -->
                    <span>{{ td('common.button.details') }}</span>
                  </div>
                </div>
              </div>
              <div class="item-con">
                <div class="item-form">
                  <div class="form-label">{{ td('dp.document.standardClassification') }}:</div>
                  <div class="form-value">
                    <!-- <qt-dict-tag :options="dp_document_type" :value="item.type" /> -->
                    <div :class="['value-tag', 'type' + item.type]">
                      {{ typeFormat1(item) }}
                    </div>
                  </div>
                </div>
                <div class="item-form">
                  <div class="form-label">{{ td('dp.document.standardStatusColumn') }}:</div>
                  <div class="form-value">
                    <qt-dict-tag
                      :options="dp_document_status"
                      :value="item.status"
                    />
                  </div>
                </div>
                <div class="item-form">
                  <div class="form-label">{{ td('dp.document.releaseDate') }}:</div>
                  <div class="form-value">
                    <div class="ellipsis">{{ item.releaseDate || "-" }}</div>
                  </div>
                </div>
                <div class="item-form">
                  <div class="form-label">{{ td('dp.document.implementationDate') }}:</div>
                  <div class="form-value">
                    <div class="ellipsis">
                      {{ item.implementationDate || "-" }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      <div class="empty" v-else>
        <img src="@/assets/modules/da/images/asset/empty.png" alt="" />
        <span>{{ td('common.noSearchResult') }}</span>
      </div>
      <qt-pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>
  </div>
</template>

<script setup name="Search">
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
import { dpDocumentList } from "@/api/dp/document/search";
import handleFilePreview from "@/utils/filePreview.js";
// search
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { dp_document_standard_type, dp_document_type, dp_document_status } =
  proxy.useDict(
    "dp_document_standard_type",
    "dp_document_type",
    "dp_document_status"
  );
const searchList = ref([]);
const column1 = ref([
  {
    label: td('dp.document.standardClassification'),
    prop: "type",
  },
  {
    label: td('dp.document.standardStatusColumn'),
    prop: "status",
  },
  {
    label: td('dp.document.releaseDate'),
    prop: "releaseDate",
  },
  {
    label: td('dp.document.implementationDate'),
    prop: "implementationDate",
  },
  {
    label: td('dp.document.standardFile'),
    prop: "fileName",
    width: "100%",
  },
]);
const column2 = ref([
  {
    label: td('dp.document.belongStandard'),
    prop: "name",
  },
  {
    label: td('dp.document.releaseDate'),
    prop: "releaseDate",
  },
  {
    label: td('dp.document.implementationDate'),
    prop: "implementationDate",
  },
  {
    label: td('dp.document.modelName'),
    prop: "createTime",
  },
  {
    label: td('dp.document.modelCode'),
    prop: "createTime",
  },
]);
const column3 = ref([
  {
    label: td('dp.document.belongStandard'),
    prop: "createTime",
  },
  {
    label: td('dp.document.releaseDate'),
    prop: "releaseDate",
  },
  {
    label: td('dp.document.implementationDate'),
    prop: "implementationDate",
  },
]);
const column4 = ref([
  {
    label: td('dp.document.belongStandard'),
    prop: "createTime",
  },
  {
    label: td('dp.document.codeTableName'),
    prop: "createTime",
  },
  {
    label: td('dp.document.codeTableCode'),
    prop: "createTime",
  },
  {
    label: td('dp.document.releaseDate'),
    prop: "releaseDate",
  },
  {
    label: td('dp.document.implementationDate'),
    prop: "implementationDate",
  },
]);
const loading = ref(false);
const showSearch = ref(true);
const total = ref(0);
const router = useRouter();

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    search: null,
  },
});

const { queryParams } = toRefs(data);
const typeFormat1 = (row) => {
  return proxy.selectDictLabel(dp_document_type.value, row.type);
};
const typeFormat2 = (row) => {
  return proxy.selectDictLabel(dp_document_status.value, row.status);
};
const getFileIcon = (fileUrl) => {
  let type = fileUrl.split(".")[fileUrl.split(".").length - 1];
  switch (type) {
    case "pdf":
      return new URL("@/assets/modules/dp/icons/standardSearch/icon-file-file-one.svg", import.meta.url)
        .href;
    case "doc":
    case "docx":
      return new URL("@/assets/modules/dp/icons/standardSearch/icon-file-file.svg", import.meta.url)
        .href;
    case "ppt":
      return new URL("@/assets/modules/dp/icons/standardSearch/icon-file-file-two.svg", import.meta.url)
        .href;
    default:
      return new URL("@/assets/modules/dp/icons/standardSearch/icon-file-file-three.svg", import.meta.url)
        .href;
  }
};
/** Query application API service association list */
function getList() {
  loading.value = true;
  dpDocumentList(queryParams.value)
    .then((response) => {
      searchList.value = response.data.rows;
      total.value = response.data.total;
    })
    .finally(() => {
      loading.value = false;
    });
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

function handleView(row) {
  routeTo("/dm/document/search/detail", row);
}

function routeTo(link, row) {
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row.id,
        },
      });
    }
  }
}

getList();
</script>

<style lang="scss" scoped>
.pagecont-top {
  padding: 0 25px 0 15px;
  height: 60px;
  display: flex;
  justify-content: space-between;
  align-items: center;

  .el-form-item {
    margin-bottom: 0;
  }

  .list-title {
    font-size: var(--qt-font-size-base);
    font-family: PingFang SC;
    font-weight: var(--qt-font-weight-medium);
    color: #262626;

    span {
      font-family: DINPro-Bold;
      font-size: 18px;
    }
  }
}

.searchlist {
  padding: 15px;
  // height: 64vh;
  overflow-y: auto;

  &::-webkit-scrollbar {
    width: 2px;
  }

  .search-item {
    height: 146px;
    background: var(--qt-surface-background);
    border-radius: var(--qt-radius-small);
    margin-bottom: var(--qt-space-4);
    padding: 15px;
    border: 1px solid var(--qt-element-fixed-table-border);

    .item-title {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 10px;

      .item-title-left {
        display: flex;
        align-items: center;

        span {
          margin-left: 15px;
          font-size: var(--qt-font-size-base);
          font-family: PingFang SC;
          font-weight: var(--qt-font-weight-medium);
          color: var(--qt-primary);
        }
      }

      .item-title-right {
        display: flex;
        align-items: center;

        .form-btn {
          cursor: pointer;
          min-width: 50px;
          height: 24px;
          padding: 0 10px;
          border-radius: var(--qt-radius-small);
          margin-left: 10px;
          display: flex;
          justify-content: center;
          align-items: center;
          border: 1px solid var(--qt-primary);

          &.warn {
            border: 1px solid #ffab47;

            span {
              color: #ffab47;
            }
          }

          &.error {
            border: 1px solid #ff5353;

            span {
              color: #ff5353;
            }
          }

          img {
            width: 14px;
            height: 14px;
            margin-right: 6px;
          }

          span {
            font-family: PingFangSC, PingFang SC;
            font-weight: var(--qt-font-weight-medium);
            font-size: 12px;
            color: var(--qt-primary);
          }

          .el-icon {
            font-size: var(--qt-font-size-base);
            color: var(--qt-primary);
            margin-right: 6px;
          }
        }
      }
    }

    .item-con {
      padding: 10px;
      background-color: #f5f7f9;
      height: calc(100% - 34px);

      .form-item {
        width: calc(25% - 15px);
        display: inline-flex;
        align-items: center;
        line-height: 30px;
        font-family: PingFang SC;
        font-weight: var(--qt-font-weight-regular);
        font-size: var(--qt-font-size-base);
        margin-right: var(--qt-space-5);

        &:nth-child(4n) {
          margin-right: 0;
        }

        .form-label {
          color: rgba(0, 0, 0, 0.45);
        }

        .form-value {
          color: rgba(0, 0, 0, 0.85);
          flex: 1;
        }
      }
    }
  }
}

.pagecont-bottom {
  padding: 0;
  background-color: transparent;
  box-shadow: none;
}

.page-list {
  height: 69.8vh;
  height: auto;
  /* Or just delete this line */
  max-height: none;
  /* Guaranteed not to be restricted in height */
  overflow: visible;

  /* Do not generate internal scroll bars */
  &::-webkit-scrollbar {
    width: 2px;
  }

  .page-item {
    padding: 18px 30px;
    background: var(--qt-surface-background);
    margin-bottom: 15px;
    border-radius: var(--qt-radius-small);

    .item-title {
      display: flex;
      padding-bottom: 15px;
      margin-bottom: 5px;
      border-bottom: 1px solid #eeeeee;

      .item-title-left {
        display: flex;
        align-items: center;
        width: 66%;

        img {
          width: 40px;
          height: 40px;
          margin-right: var(--qt-space-5);
        }

        .item-name {
          width: calc(100% - 72px);
          display: flex;
          flex-direction: column;

          .item-name-title {
            display: block;
            font-family: PingFang SC;
            font-weight: 600;
            font-size: 16px;
            color: #3d446e;
            line-height: 24px;
          }

          .item-name-code {
            display: block;
            font-family: PingFang SC;
            // font-weight: bold;
            font-size: var(--qt-font-size-base);
            color: rgba(88, 88, 88, 0.85);
            line-height: 22px;
          }
        }
      }

      .item-title-right {
        margin: 5px 0 0 auto;
        display: flex;

        .form-btn {
          cursor: pointer;
          min-width: 50px;
          height: 24px;
          padding: 0 var(--qt-space-3);
          border-radius: var(--qt-radius-small);
          margin-left: var(--qt-space-3);
          display: flex;
          justify-content: center;
          align-items: center;
          background: #e6f4ff;

          img {
            margin-right: 5px;
          }

          span {
            font-family: PingFang SC;
            font-weight: var(--qt-font-weight-medium);
            font-size: 12px;
            color: var(--qt-primary);
          }
        }
      }
    }

    .item-con {
      display: flex;
      flex-wrap: wrap;

      .item-form {
        width: 50%;
        display: flex;
        align-items: center;
        margin-top: 10px;
        gap: 10px;

        .form-label {
          font-family: PingFang SC;
          font-weight: var(--qt-font-weight-regular);
          font-size: var(--qt-font-size-base);
          color: #717171;
          white-space: nowrap;
        }

        .form-value {
          flex: 1;
          font-family: PingFang SC;
          font-weight: var(--qt-font-weight-regular);
          font-size: var(--qt-font-size-base);
          color: #262626;
        }

        .value-tag {
          height: 22px;
          display: inline-flex;
          justify-content: center;
          align-items: center;
          font-family: PingFang SC;
          font-weight: var(--qt-font-weight-regular);
          font-size: 13px;
          color: var(--qt-text-inverse);
          border-radius: 10px 10px 10px 0;
          padding: 0 var(--qt-space-2);

          &.type1 {
            background: #e23d3d;
          }

          &.type2 {
            background: #ff9800;
          }

          &.type3 {
            background: #3062f2;
          }

          &.type4 {
            background: #05a5a0;
          }
        }

        .value-tag2 {
          min-width: 56px;
          max-width: max-content;
          height: 24px;
          padding: 0 6px;
          display: flex;
          justify-content: center;
          align-items: center;
          font-family: PingFang SC;
          font-weight: var(--qt-font-weight-regular);
          font-size: 13px;
          border-radius: var(--qt-radius-small);

          &.status1 {
            background: #f8f2d9;
            color: #ff6f00;
            border: 1px solid #fca75e;
          }

          &.status2 {
            background: #e7f7f9;
            color: #05a5a0;
            border: 1px solid #85e5e2;
          }

          &.status3 {
            background: #e6f7ff;
            color: #1890ff;
            border: 1px solid #7ac3ff;
          }

          &.status4 {
            background: #fff1f0;
            color: #cf1322;
            border: 1px solid #ffa39e;
          }

          &.status5 {
            background: #e1f8e3;
            color: #219f09;
            border: 1px solid #82cb77;
          }

          &.status6 {
            background: #f4f4f5;
            color: #565656;
            border: 1px solid #cfcece;
          }
        }
      }
    }
  }
}

.pagination-container {
  height: 60px;
  background: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
  margin: 0px 0 0;
  padding: 14px var(--qt-space-5) !important;

  :deep(.el-pagination) {
    right: 20px;
  }
}

.empty {
  min-height: calc(100vh - 250px);
  background: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
  display: flex;
  flex-direction: column;
  align-items: center;

  img {
    width: 200px;
    height: 180px;
    margin: 240px 0 40px;
  }

  span {
    font-family: PingFang SC;
    font-weight: var(--qt-font-weight-regular);
    font-size: 18px;
    color: rgba(0, 0, 0, 0.65);
  }
}
</style>
