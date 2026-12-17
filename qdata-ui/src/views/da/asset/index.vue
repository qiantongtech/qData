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
    <qt-guide-tip tip-id="da/daAsset.list" />
    <el-container>
      <qt-tree
        ref="DeptTreeRef"
        :deptOptions="deptOptions"
        :placeholder="'请输入数据板块/主题域/数据分层'"
        @node-click="handleNodeClick"
      >
        <template #icon="{ node, data }">
          <span class="source-tree-icon">
            <!-- 数仓分层-贴源层（ODS）下“系统 → 数据连接 → 库”使用专用图标 -->
            <template v-if="isOdsStyleNode(node)">
              <img
                v-if="data.otherData?.dbType"
                class="source-tree-icon__image"
                :src="getDatasourceIcon(data.otherData?.dbType)"
                alt=""
              />
              <img
                v-else-if="!node.isLeaf || data.type === '1'"
                class="source-tree-icon__image"
                :src="node.expanded ? folderOpenIcon : folderCloseIcon"
                alt=""
              />
              <qt-svg-icon
                v-else
                icon-class="zbzc"
                class="source-tree-icon__image source-tree-icon--database"
              />
            </template>
            <!-- 其他分支使用系统默认图标 -->
            <img
              v-else
              class="source-tree-icon__image"
              :src="
                !node.isLeaf || node.level === 1
                  ? node.expanded
                    ? folderOpenIcon
                    : folderCloseIcon
                  : fileIcon
              "
              alt=""
            />
          </span>
        </template>
        <template #label="{ node }">
          <span class="treelabel">{{ node.label }}</span>
        </template>
      </qt-tree>

      <el-main>
        <div class="pagecont-top" v-show="showSearch">
          <el-form
            class="btn-style"
            :model="queryParams"
            ref="queryRef"
            :inline="true"
            label-width="75px"
            v-show="showSearch"
            @submit.prevent
          >
            <el-form-item v-if="type == 1" label="资产类型" prop="type">
              <el-select
                style="width: 166px"
                v-model="queryParams.type"
                placeholder="请选择资产类型"
                clearable
              >
                <el-option
                  v-for="dict in da_asset_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="资产名称" prop="name">
              <el-input
                style="width: 166px"
                v-model="queryParams.name"
                placeholder="请输入资产名称"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="发布状态" prop="status">
              <el-select
                style="width: 166px"
                v-model="queryParams.status"
                placeholder="请选择发布状态"
                clearable
              >
                <el-option
                  v-for="dict in da_assets_status"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <div class="form-item-btn">
              <el-button plain type="primary" @click="handleQuery">
                <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
              </el-button>
              <el-button @click="resetQuery">
                <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
              </el-button>
              <el-button
                v-if="type != 1"
                type="primary"
                plain
                icon="Plus"
                v-hasPermi="['da:asset:add']"
                @click="router.push({ name: 'daAssetAdd' })"
                >注册数据库表</el-button
              >
              <el-dropdown
                v-else
                @command="handleAdd"
                v-hasPermi="['da:asset:add']"
                class="create-dropdown"
                placement="bottom-start"
                trigger="click"
                popper-class="create-table-dropdown-popper"
                @visible-change="(val) => (dropdownVisible = val)"
              >
                <el-button type="primary" plain>
                  <el-icon><Plus /></el-icon>
                  <span>注册</span>
                  <div class="divider"></div>
                  <el-icon
                    class="arrow-icon el-icon--right"
                    :class="{ 'is-reverse': dropdownVisible }"
                  >
                    <ArrowDown />
                  </el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu class="create-table-dropdown-menu">
                    <el-dropdown-item
                      v-for="dict in da_asset_type"
                      :key="dict.value"
                      :command="dict.value"
                    >
                      <qt-svg-icon
                        color="#3367FC"
                        :icon-class="
                          dict.value == '1'
                            ? 'da-database'
                            : dict.value == '2'
                            ? 'da-api'
                            : 'da-document'
                        "
                      />
                      <span>{{ dict.label }}</span>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </el-form>
        </div>
        <div class="pagecont-bottom pagecont-bottoms" v-loading="loading">
          <div class="page-list" v-if="total > 0">
            <div
              class="page-item"
              v-for="(item, index) in daAssetList"
              :key="index"
            >
              <div class="item-title">
                <div class="item-title-left">
                  <img
                    class="title-icon"
                    src="@/assets/modules/da/icons/asset2/icon-title.svg"
                    alt=""
                  />
                  <el-link
                    type="primary"
                    :underline="false"
                    class="item-title-name ellipsis"
                    @click="routeTo('/da/asset/detail', item)"
                    >{{ item.name }}</el-link
                  >
                  <template v-for="btn in titleBtns" :key="btn.id">
                    <div
                      class="title-btn"
                      :class="{ act: item.type == btn.id }"
                      v-if="item.type == btn.id"
                    >
                      <qt-svg-icon :icon-class="btn.icon" />
                      <span>{{ btn.name }}</span>
                    </div>
                  </template>
                  <div class="title-tag" v-if="!unregistered(item)">未注册</div>
                  <div
                    class="title-tag"
                    :class="{ success: item.status == 2 }"
                    v-else
                  >
                    {{ item.status == 2 ? "已发布" : "未发布" }}
                  </div>
                </div>
                <div
                  class="item-title-right"
                  v-if="item.type == 1 && unregistered(item)"
                >
                  <el-tooltip
                    effect="light"
                    content="该表当前存储的数据记录总数"
                    placement="top"
                  >
                    <div class="li-tab">
                      <img
                        src="@/assets/modules/da/icons/asset2/fen (2).svg"
                        alt=""
                      />
                      <span>{{ item.dataCount }}行</span>
                    </div>
                  </el-tooltip>
                  <div class="li-bar"></div>
                  <el-tooltip
                    effect="light"
                    content="该表包含的字段数量"
                    placement="top"
                  >
                    <div class="li-tab">
                      <img
                        src="@/assets/modules/da/icons/asset2/fen (3).svg"
                        alt=""
                      />
                      <span>{{ item.fieldCount }}列</span>
                    </div>
                  </el-tooltip>
                  <div class="li-bar"></div>
                  <el-tooltip
                    effect="light"
                    content="数据质量综合得分"
                    placement="top"
                  >
                    <div class="li-tab">
                      <img
                        src="@/assets/modules/da/icons/asset2/fen (4).svg"
                        alt=""
                      />
                      <span>
                        <overflow-tooltip text="93.33分" />
                      </span>
                    </div>
                  </el-tooltip>
                  <div class="li-bar" v-if="item.datasourceType"></div>
                  <el-tooltip
                    effect="light"
                    content="该资产来自哪个系统或数据库"
                    placement="top"
                  >
                    <div class="li-tab" v-if="item.datasourceType">
                      <img
                        src="@/assets/modules/da/icons/asset2/fen (1).svg"
                        alt=""
                      />
                      <span>
                        <overflow-tooltip
                          :text="item.datasourceName"
                          max-width="150px"
                        />
                      </span>
                    </div>
                  </el-tooltip>
                </div>
              </div>
              <div class="item-con">
                <div class="item-con-left">
                  <div class="flex-wrap">
                    <!-- 库表类型 -->
                    <template v-if="item.type == 1">
                      <div class="item-form item-form1">
                        <div class="form-label">表名称:</div>
                        <div class="form-value" :title="item.tableName">
                          {{ item.tableName || "-" }}
                        </div>
                      </div>
                      <div class="item-form item-form-type">
                        <div class="form-label">表类型:</div>
                        <div class="form-value">
                          <qt-dict-tag
                            size="small"
                            :options="tableTypeDict"
                            :value="item.tableType"
                          />
                        </div>
                      </div>
                      <div class="item-form item-form-hierarchy">
                        <div class="form-label">归属信息:</div>
                        <div class="form-value flex-center text-ellipsis">
                          <img
                            :src="
                              getAssetIconPath(
                                item.themeDomainIcon,
                                'data-section-default-icon-small.svg'
                              )
                            "
                            alt=""
                            width="16"
                            class="mr5 ml5"
                          />
                          <span class="mr5">{{
                            item.dataSectionName || "-"
                          }}</span>
                          <span class="mr5"> / </span>
                          <span>{{ item.themeDomainName || "-" }}</span>
                        </div>
                      </div>
                      <div class="item-form item-form1">
                        <div class="form-label">数据时效:</div>
                        <div class="form-value">
                          <qt-dict-tag
                            size="small"
                            :options="dm_model_data_timeliness"
                            :value="item.dataTimeliness"
                          />
                        </div>
                      </div>
                    </template>
                    <!-- 文件类型 -->
                    <template v-else-if="item.type == 7">
                      <div class="item-form item-form1">
                        <div class="form-label">文件名称:</div>
                        <div class="form-value" :title="item.name">
                          {{ item.name || "-" }}
                        </div>
                      </div>
                      <div class="item-form item-form1">
                        <div class="form-label">业务板块:</div>
                        <div class="form-value flex-center text-ellipsis">
                          <img
                            :src="
                              getAssetIconPath(
                                item.dataSectionIcon,
                                'data-section-default-icon-small.svg'
                              )
                            "
                            alt=""
                            width="16"
                            class="mr5"
                          />
                          <span>{{ item.dataSectionName || "-" }}</span>
                        </div>
                      </div>
                      <div class="item-form item-form1">
                        <div class="form-label">主题域:</div>
                        <div class="form-value" :title="item.themeDomainName">
                          {{ item.themeDomainName || "-" }}
                        </div>
                      </div>
                      <div class="item-form item-form1">
                        <div class="form-label">创建时间:</div>
                        <div class="form-value" :title="item.createTime">
                          {{
                            parseTime(item.createTime, "{y}-{m}-{d} {h}:{i}") ||
                            "-"
                          }}
                        </div>
                      </div>
                    </template>
                    <!-- API类型 -->
                    <template v-else-if="item.type == 2">
                      <div class="item-form item-form1">
                        <div class="form-label">应用名称:</div>
                        <div class="form-value" :title="item.appName">
                          {{ item.appName || "-" }}
                        </div>
                      </div>
                      <div class="item-form item-form1">
                        <div class="form-label">业务板块:</div>
                        <div class="form-value flex-center text-ellipsis">
                          <img
                            :src="
                              getIcon(
                                item.dataSectionIcon,
                                'data-section-default-icon-small.svg'
                              )
                            "
                            alt=""
                            width="16"
                            class="mr5"
                          />
                          <span>{{ item.dataSectionName || "-" }}</span>
                        </div>
                      </div>
                      <div class="item-form item-form1">
                        <div class="form-label">主题域:</div>
                        <div class="form-value" :title="item.dataDomainName">
                          {{ item.dataDomainName || "-" }}
                        </div>
                      </div>
                      <div class="item-form item-form1">
                        <div class="form-label">创建时间:</div>
                        <div class="form-value" :title="item.createTime">
                          {{
                            parseTime(item.createTime, "{y}-{m}-{d} {h}:{i}") ||
                            "-"
                          }}
                        </div>
                      </div>
                    </template>
                  </div>
                  <div class="item-form item-form">
                    <div class="form-label">资产描述:</div>
                    <div class="form-value textarea" :title="item.description">
                      {{ item.description || "-" }}
                    </div>
                  </div>
                  <div class="flex-wrap">
                    <div class="item-form">
                      <div class="form-label">数据标签:</div>
                      <div class="form-value">
                        <qt-tag-group
                          type="single"
                          :items="item.tagNames || []"
                        />
                      </div>
                    </div>
                    <div class="form-btns">
                      <div
                        class="form-btn"
                        v-if="!unregistered(item)"
                        @click="handleUpdate(item, 'register')"
                      >
                        <img
                          src="@/assets/modules/da/icons/asset2/btn (2).svg"
                          alt=""
                        />
                        <span>注册</span>
                      </div>
                      <div
                        class="form-btn"
                        v-if="unregistered(item)"
                        @click="handleView(item)"
                      >
                        <img
                          src="@/assets/modules/da/icons/asset2/btn (2).svg"
                          alt=""
                        />
                        <span>详情</span>
                      </div>
                      <!-- danger -->
                      <!--  -->
                      <div
                        class="form-btn"
                        :class="{
                          danger: item.status == 2,
                          warn: item.status != 2,
                        }"
                        v-if="unregistered(item)"
                        @click="handleStatusChange(item)"
                      >
                        <img
                          v-if="item.status == 2"
                          src="@/assets/modules/da/icons/asset2/btn (1).svg"
                          alt=""
                        />
                        <img
                          v-else
                          src="@/assets/modules/da/icons/asset2/btn (4).svg"
                          alt=""
                        />
                        <span
                          >{{ item.status == 2 ? "撤销发布" : "发布至集市" }}
                        </span>
                      </div>

                      <el-dropdown trigger="click">
                        <div class="form-btn">
                          <img
                            src="@/assets/modules/da/icons/asset2/btn (3).svg"
                            alt=""
                          />
                          <span>更多</span>
                        </div>
                        <template #dropdown>
                          <el-dropdown-menu>
                            <el-dropdown-item
                              v-if="unregistered(item)"
                              @click="handleUpdate(item)"
                            >
                              <el-text type="primary">
                                <el-icon> <Edit /> </el-icon>修改
                              </el-text>
                            </el-dropdown-item>
                            <el-dropdown-item
                              v-if="unregistered(item) && item.type != 1"
                              @click="handleRefresh(item)"
                            >
                              <el-text type="primary">
                                <el-icon> <Refresh /> </el-icon>更新数据
                              </el-text>
                            </el-dropdown-item>
                            <el-dropdown-item
                              v-if="unregistered(item)"
                              @click="addAttTagData(item)"
                            >
                              <el-text type="primary">
                                <el-icon> <Pointer /> </el-icon>打标
                              </el-text>
                            </el-dropdown-item>
                            <!-- <el-dropdown-item
                              v-if="unregistered(item) && type != 1"
                              @click="handleApply(item)"
                            >
                              <el-text type="primary">
                                <el-icon> <EditPen /> </el-icon>申请
                              </el-text>
                            </el-dropdown-item> -->
                            <el-dropdown-item
                              v-if="type != 1 || item.sourceType == 1"
                              @click="
                                item.status != 2 ? handleDelete(item) : null
                              "
                              :class="{
                                'is-disabled': item.status == 2,
                              }"
                            >
                              <el-text type="danger">
                                <el-icon> <Delete /> </el-icon>删除
                              </el-text>
                            </el-dropdown-item>
                          </el-dropdown-menu>
                        </template>
                      </el-dropdown>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="empty" v-else>
            <img
              src="@/assets/common/images/empty-state/empty-nodata.png"
              alt=""
            />
            <span>暂无记录</span>
          </div>
          <qt-pagination
            v-show="total > 0"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            @pagination="getList"
          />
        </div>
      </el-main>
    </el-container>
    <CreateEditModal
      :deptOptions="deptOptions"
      :visible="open"
      :title="title"
      @update:visible="open = $event"
      @confirm="getList"
      :data="form"
      :isRegister="isRegister"
      type="0"
    />
    <!-- 用户导入对话框 -->
    <el-dialog
      title="新增标签"
      class="tag-view"
      v-model="tagMultiple"
      width="600px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-col :span="24">
        <el-form-item label="标签">
          <el-select
            v-model="tagIds"
            placeholder="请选择标签"
            filterable
            multiple
            collapse-tags
            collapse-tags-tooltip
            :max-collapse-tags="5"
            style="width: calc(100% - 117px)"
          >
            <el-option
              v-for="dict in AttTagList"
              :key="dict.id + ''"
              :label="dict.name"
              :value="dict.id + ''"
            ></el-option>
          </el-select>
          <el-button
            type="primary"
            style="margin-left: 14px"
            plain
            @click="tagOpened = true"
          >
            <i class="iconfont-mini icon-xinzeng mr5"></i>新增标签
          </el-button>
        </el-form-item>
      </el-col>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="tagMultiple = false">取 消</el-button>
          <el-button
            type="primary"
            @click="submitTag"
            :loading="tagSubmitLoading"
            >确 定</el-button
          >
        </div>
      </template>
    </el-dialog>

    <tagForm v-model="tagOpened" @confirm="getListTag" ref="addTagFormRef" />
    <PublishPopup
      :deptOptions="deptOptions"
      :visible="openPublish"
      :title="titlePublish"
      @update:visible="openPublish = $event"
      @confirm="handlePublishConfirm"
      :data="form"
      :isRegister="isRegister"
      type="0"
    />
  </div>
</template>

<script setup name="Asset">
import {
  listDaAsset,
  getDaAsset,
  delDaAsset,
  addDaAsset,
  updateDaAsset,
  listDppAsset,
  startDaDiscoveryTask,
  getTreeData,
} from "@/api/da/asset/asset";
import { delAssetMart } from "@/api/da/assetMart/assetMart";
import CreateEditModal from "@/views/da/asset/add/index.vue";
import tagForm from "@/views/da/asset/add/tagForm.vue";
import PublishPopup from "@/views/da/asset/add/popup.vue";
import OverflowTooltip from "@/components/QtOverflowTooltip/index.vue";
import { currentUser } from "@/api/att/project/project.js";
import QtTree from "@/components/QtTree";
import { getToken } from "@/utils/auth.js";
import useUserStore from "@/store/system/user";
import { getThemeList } from "@/api/att/theme/theme.js";
import { listDict } from "@/api/att/tag/tag.js";
import { addAttTagAssetRel } from "@/api/att/tag/tagAssetRel.js";
import {
  formatHierarchyDisplayName,
  getTableTypeIconPath,
  getAssetIconPath,
  formatTableTypeDictWithIcon,
} from "@/utils/dm/utils";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { deptUserTree } from "@/api/system/system/user.js";
import { listDsApi } from "@/api/ds/api/api.js";
import { treeDataLayer } from "@/api/dm/dataLayer/dataLayer.js";
import { getModelTree } from "@/api/dm/model/model";
import { getDatasourceIcon } from "@/utils/datasource";
import folderOpenIcon from "@/assets/common/icons/tree/folder-open.svg";
import folderCloseIcon from "@/assets/common/icons/tree/folder-close.svg";
import fileIcon from "@/assets/common/icons/tree/file.svg";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";
const { proxy } = getCurrentInstance();
const {
  da_assets_status,
  da_asset_type,
  dm_table_type,
  da_asset_mart_type,
  dm_model_data_timeliness,
} = proxy.useDict(
  "da_assets_status",
  "da_asset_type",
  "dm_table_type",
  "da_asset_mart_type",
  "dm_model_data_timeliness"
);

const tableTypeDict = computed(() =>
  formatTableTypeDictWithIcon(dm_table_type.value || [])
);

const getIcon = (icon, defaultName = "summary-logic-table.svg") => {
  if (icon) {
    return import.meta.env.VITE_APP_BASE_API + icon;
  }
  return new URL(
    `../../../assets/modules/dm/icons/model/${defaultName}`,
    import.meta.url
  ).href;
};

/** 判断节点是否位于数仓分层的贴源层（ODS）下 */
const isOdsStyleNode = (node) => {
  const path = [];
  let curr = node;
  while (curr && curr.level > 0) {
    path.unshift(curr);
    curr = curr.parent;
  }
  return path[0]?.data?.type === "DATA_LAYER" && path[1]?.data?.type === "ODS";
};

usePageRefresh("da_asset", () => {
  getList();
  getDeptTree();
});

const unregistered = (item) => {
  return item.createType == undefined || item.createType == 2;
};
const tagMultiple = ref(false);
const assetId = ref(null);
const tagIds = ref([]);
const daAssetList = ref([]);
const tagSubmitLoading = ref(false);
const refreshLoading = reactive({});
const statusLoading = reactive({});
const AttTagList = ref([]);
const isRegister = ref(false);
let tagOpened = ref(false);
const titleBtns = [
  {
    id: 2,
    name: "API类型",
    icon: "da-api",
  },
  {
    id: 1,
    name: "数据库表",
    icon: "da-database",
  },
  {
    id: 7,
    name: "非结构化数据",
    icon: "da-document",
  },
];

const apiLoading = ref(false);
// 列显隐信息
const columns = ref([
  { key: 0, label: "编号", visible: true },
  { key: 1, label: "资产名称", visible: true },
  { key: 2, label: "资产描述", visible: true },
  { key: 3, label: "资产类目", visible: true },
  { key: 8, label: "资产类型", visible: true },
  { key: 4, label: "主题名称", visible: true },
  { key: 5, label: "数据量(条)", visible: true },
  { key: 6, label: "状态", visible: true },
  { key: 7, label: "创建时间", visible: true },
  { key: 8, label: "更新时间", visible: true },
]);
let themeList = ref([]);
async function getAssetThemeList() {
  const response = await getThemeList();
  themeList.value = response.data;
}

const deptOptions = ref(undefined);
const open = ref(false);
const openPublish = ref(false);
const openDetail = ref(false);
const dropdownVisible = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const total = ref(0);
const title = ref("");
const titlePublish = ref("");
const projectOptions = ref([]);
const defaultSort = ref({ prop: "create_time", order: "desc" });
const router = useRouter();
const userStore = useUserStore();
const route = useRoute();
let type = route.query.type || null;

const data = reactive({
  form: {},
  queryParams: {
    themeIdList: [],
    type: null,
    pageNum: 1,
    pageSize: 10,
    name: null,
    catCode: null,
    id: null,
    dataLayerId: null,
    themeId: null,
    datasourceId: null,
    tableName: null,
    tableComment: null,
    dataCount: null,
    fieldCount: null,
    status: null,
    description: null,
    createTime: null,
    businessCategoryCode: null,
    dataDomainId: null,
    themeDomainCode: null,
    dataSectionId: null,
    themeDomainId: null,
    tableType: null,
    params: {
      sourceType: [0, 1],
    },
  },
  rules: {
    name: [{ required: true, message: "资产名称不能为空", trigger: "blur" }],
    catCode: [{ required: true, message: "类目编码不能为空", trigger: "blur" }],
    themeId: [{ required: true, message: "主题id不能为空", trigger: "blur" }],
    datasourceId: [
      { required: true, message: "数据连接id不能为空", trigger: "blur" },
    ],
    tableName: [{ required: true, message: "表名称不能为空", trigger: "blur" }],
  },
});

const { queryParams, form, rules } = toRefs(data);

function addAttTagData(row) {
  assetId.value = row.id;
  tagIds.value = row.tagIds;
  tagMultiple.value = true;
}
function handleRefresh(row) {
  const _id = row.id;
  refreshLoading[row.id] = true;
  startDaDiscoveryTask({ id: _id })
    .then((res) => {
      if (res.code == 200) {
        proxy.$modal.msgSuccess("更新成功");
        getList();
      } else {
        proxy.$modal.msgWarning("更新失败，请联系管理员");
      }
    })
    .finally(() => {
      refreshLoading[row.id] = false;
    });
}

function handleView(row) {
  if (!unregistered(row)) {
    return proxy.$modal.msgWarning("该资产暂未注册，请注册后重试");
  }
  routeTo("/da/asset/detail", row);
}

/** 查询数据资产列表 */
function getList() {
  if (!queryParams.value?.orderByColumn) {
    queryParams.value.orderByColumn = defaultSort.value.prop;
    queryParams.value.isAsc = defaultSort.value.order;
  }
  loading.value = true;
  console.log(type);
  if (type == 1) {
    queryParams.value.projectCode = userStore.projectCode;
    queryParams.value.projectId = userStore.projectId;
    listDppAsset(queryParams.value).then((response) => {
      daAssetList.value = response.data.rows;
      total.value = response.data.total;
      loading.value = false;
    });
  } else {
    listDaAsset({ ...queryParams.value, assetMap: true }).then((response) => {
      daAssetList.value = response.data.rows;
      total.value = response.data.total;
      loading.value = false;
    });
  }
  getListTag();
}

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
    catCode: null,
    themeId: null,
    datasourceId: null,
    tableName: null,
    tableComment: null,
    dataCount: null,
    fieldCount: null,
    status: null,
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
  proxy.resetForm("daAssetRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
const DeptTreeRef = ref(null);
const publishPopupRef = ref(null);
const currentPublishRow = ref(null);

/** 查询数仓分层树结构 */
const dataLayerList = ref([]);
function getDataLayerTree() {
  treeDataLayer().then((res) => {
    const tree = res.data || res.rows || [];
    const processTree = (list) => {
      return list.map((item) => {
        const newItem = { ...item };
        newItem.id = Number(item.id);
        const abbreviation = item.engName || item.shortName;
        newItem.displayName = abbreviation
          ? `${item.name} / ${abbreviation}`
          : item.name;
        if (item.children && item.children.length) {
          newItem.children = processTree(item.children);
        }
        return newItem;
      });
    };
    dataLayerList.value = processTree(tree);
  });
}

/** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  queryParams.value.params.sourceType = [0, 1];
  queryParams.value.catCode = null;
  queryParams.value.id = null;
  queryParams.value.dataLayerId = null;
  queryParams.value.businessCategoryCode = null;
  queryParams.value.dataDomainId = null;
  queryParams.value.themeDomainCode = null;
  queryParams.value.dataSectionId = null;
  queryParams.value.themeDomainId = null;
  queryParams.value.tableType = null;
  queryParams.value.pageNum = 1;
  queryParams.value.type = null;
  reset();
  proxy.resetForm("queryRef");
  handleQuery();
}

/** 查询部门下拉树结构 */
function getDeptTree() {
  getDataLayerTree();
  getModelTree({ validFlag: true, includeSourceSystem: false }).then((res) => {
    deptOptions.value = res.data || [];
  });
}
/** 新增按钮操作 */
function handleAdd(command) {
  const dict = da_asset_type.value.find((item) => item.value == command);
  if (dict.value == "1" || dict.value == "7") {
    router.push({ name: "daAssetAdd", query: { type: dict.value } });
    return;
  }
  return proxy.$modal.msgWarning("功能开发中");
}

/** 修改按钮操作 */
function handleUpdate(row, register) {
  if (register == "register") {
    isRegister.value = true;
  } else {
    isRegister.value = false;
  }
  reset();
  const _id = row.id || ids.value;
  getDaAsset(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改数据资产";
  });
}

/** 删除按钮操作 */
// 批量删除: 前端校验"已发布(status=2)的资产不可删", 文案与提示统一走 @/utils/batchDelete
function handleDelete(row) {
  const isSingle = !!row?.id;
  return batchDelete({
    rows: isSingle ? [{ id: row.id }] : ids.value.map((id) => ({ id })),
    blocked: (item) => item.status == 2,
    remove: (list) => delDaAsset(list),
    onSuccess: () => getList(),
    // 单条删除时改用系统统一提示文案
    texts: isSingle ? singleDeleteTexts("数据资产", row.id) : undefined,
  });
}
function handleNodeClick(data) {
  if (data.type === "0") {
    return;
  }
  queryParams.value.businessCategoryCode = null;
  queryParams.value.dataDomainId = null;
  queryParams.value.themeDomainCode = null;
  queryParams.value.dataLayerId = null;
  queryParams.value.catCode = null;
  queryParams.value.id = null;
  queryParams.value.dataSectionId = null;
  queryParams.value.themeDomainId = null;
  queryParams.value.tableType = null;
  if (data.type === "1") {
    queryParams.value.dataSectionId = data.otherData?.dataSectionId;
  } else if (data.type === "2") {
    queryParams.value.themeDomainId = data.otherData?.themeDomainId;
  } else if (data.type === "5") {
    queryParams.value.dataLayerId = data.id;
  } else if (data.otherData?.tableType) {
    queryParams.value.tableType = data.otherData.tableType;
  }
  handleQuery();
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

/**
 * 标签管理
 */
function getListTag() {
  listDict().then((response) => {
    AttTagList.value = response.data.sort((a, b) => {
      // 按创建时间倒序排序
      return new Date(b.createTime) - new Date(a.createTime);
    });
  });
}

function submitTag() {
  tagSubmitLoading.value = true;
  let map = {
    tagIds: tagIds.value,
    assetId: assetId.value,
  };

  addAttTagAssetRel(map)
    .then((res) => {
      tagMultiple.value = false;
      proxy.$modal.msgSuccess("操作成功");
      getList();
    })
    .finally(() => {
      tagSubmitLoading.value = false;
    });
  // proxy.$modal
  //   .confirm("是否确定打标该资产？")
  //   .then(function () {
  //
  //   })
  //   .then(() => {
  //
  //   })
  //   .catch(() => {
  //     tagMultiple.value = false;
  //   });
}

const themeNames = (item) => {
  if (item.daAssetThemeRelList && item.daAssetThemeRelList.length > 0) {
    return item.daAssetThemeRelList.map((t) => t.themeName).join(", ");
  }
  return "-";
};
/** 启用禁用开关 */
function handleStatusChange(row) {
  if (row.status === "2") {
    proxy.$modal
      .confirm('确认要"撤销发布","' + row.name + '"资产吗？')
      .then(function () {
        delAssetMart(row.id)
          .then(() => {
            proxy.$modal.msgSuccess("操作成功");
            getList();
          })
          .catch(() => {});
      })
      .catch(() => {});
  } else {
    currentPublishRow.value = row;
    reset();
    getDaAsset(row.id).then((response) => {
      form.value = response.data;
      openPublish.value = true;
      titlePublish.value = "发布至集市";
    });
  }
}

/** 发布确认回调 */
function handlePublishConfirm() {
  getList();
}
queryParams.value.orderByColumn = defaultSort.value.prop;
queryParams.value.isAsc = defaultSort.value.order;
getList();
getDeptTree();
getAssetThemeList();
</script>
<style scoped lang="scss">
.create-dropdown {
  margin-left: var(--qt-space-3);
  margin-right: var(--qt-space-3);
  vertical-align: middle;

  &:focus-visible {
    outline: none;
  }

  :deep(.el-button) {
    &:focus {
      outline: none;
      box-shadow: none;
    }
  }

  .arrow-icon {
    transition: transform var(--qt-motion-duration);
    &.is-reverse {
      transform: rotate(180deg);
    }
  }

  .divider {
    width: 1px;
    height: 12px;
    background: currentColor;
    opacity: 0.3;
    margin: 0 var(--qt-space-1) 0 var(--qt-space-3);
  }

  .el-button:hover,
  .el-button:focus,
  .el-button:active {
    .divider {
      opacity: 0.6;
    }
  }
}

.form-item-btn {
  display: inline-flex;
  margin-bottom: 14px;
  vertical-align: middle;
}

.butgdlist {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.button-inner {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--qt-space-1);
}

.fix-icon {
  //width: 16px; /* 固定图标占位宽度，使图标文字对齐一致 */
  //text-align: center;
  margin-left: -10px;
}

::v-deep {
  .selectlist .el-tag.el-tag--info {
    background: #f3f8ff !important;
    border: 0px solid #6ba7ff !important;
    color: var(--qt-primary) !important;
  }
}

.app-container {
  margin: 13px 15px;
}

.el-main {
  padding: 0px 0px;
  // box-shadow: 1px 1px 3px rgba(0, 0, 0, .2);
}

//上传附件样式调整
::v-deep {
  // .el-upload-list{
  //    display: flex;
  // }
  .el-upload-list__item {
    width: 100%;
    height: 25px;
  }
}

.pagecont-bottom {
  padding: 0;
  background-color: transparent;
  box-shadow: none;

  .pagination-container {
    height: 60px;
    background: var(--qt-surface-background);
    border-radius: var(--qt-radius-small);
    margin: 15px 0 0;
    padding: 14px var(--qt-space-5) !important;

    :deep(.el-pagination) {
      right: 20px;
    }
  }
}

.page-list {
  height: 69.6vh;
  height: auto;
  /* 或者直接删掉这行 */
  max-height: none;
  /* 保证不被限制高度 */
  overflow: visible;

  /* 不产生内部滚动条 */
  &::-webkit-scrollbar {
    width: 2px;
  }

  .page-item {
    padding: 18px 18px 14px;
    background: var(--qt-surface-background);
    margin-bottom: 14px;
    border-radius: var(--qt-radius-small);

    .item-title {
      width: 100%;
      padding-bottom: 10px;
      margin-bottom: var(--qt-space-2);
      border-bottom: 1px solid #eeeeee;
      display: flex;
      justify-content: space-between;

      .item-title-left {
        flex: 1;
        min-width: 0;
        display: flex;
        align-items: center;

        .title-icon {
          width: 22px;
          height: 20px;
          margin-right: var(--qt-space-2);
          flex-shrink: 0;
        }

        .item-title-name {
          font-family: PingFang SC;
          font-size: 16px;
          margin-right: var(--qt-space-4);
          flex-shrink: 1;
          min-width: 0;
          display: flex;
          align-items: center;

          :deep(.el-link__inner) {
            font-size: inherit;
            font-weight: inherit;
            display: block;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            max-width: 100%;
          }
        }

        .title-btn {
          padding: 0px var(--qt-space-2);
          height: 24px;
          display: flex;
          flex-shrink: 0;
          justify-content: center;
          align-items: center;
          background: #f4f4f5;
          border: 1px solid #d9d9d9;
          color: #9d9fa2;
          margin-right: var(--qt-space-2);
          border-radius: var(--qt-radius-small);

          svg {
            font-size: 13px;
          }

          span {
            margin-left: 3px;
            font-family: PingFang SC;
            font-weight: var(--qt-font-weight-regular);
            font-size: 12px;
          }

          &.act {
            background: #ecf9ff;
            border: 1px solid #91d5ff;
            color: #1d6fe9;
          }
        }

        .title-tag {
          padding: 0 var(--qt-space-2);
          height: 24px;
          background: #ff9800;
          color: var(--qt-text-inverse);
          display: flex;
          flex-shrink: 0;
          justify-content: center;
          align-items: center;
          border-radius: var(--qt-radius-medium);
          font-family: PingFang SC;
          font-weight: var(--qt-font-weight-regular);
          font-size: 12px;

          &.success {
            background: #0baa84;
          }
        }
      }

      .item-title-right {
        display: flex;
        align-items: center;
        justify-content: flex-end;
        flex-shrink: 0;
        margin-left: var(--qt-space-4);

        .li-tab {
          display: flex;
          align-items: center;

          img {
            width: 16px;
            height: 16px;
            margin-top: 2px;
            margin-right: var(--qt-space-1);
          }

          span {
            font-family: PingFang SC;
            font-weight: var(--qt-font-weight-regular);
            font-size: 13px;
            color: #3d446e;
          }
        }

        .li-bar {
          width: 1px;
          height: 12px;
          background: #c9cfd8;
          margin: 0 10px;
        }
      }
    }

    .item-con {
      width: 100%;
      display: flex;

      .item-con-left {
        width: 100%;
        display: flex;
        flex-wrap: wrap;

        .item-form {
          width: 100%;
          display: flex;
          font-family: PingFang SC;
          line-height: 28px;

          .form-label {
            margin-right: 5px;
            font-weight: var(--qt-font-weight-regular);
            font-size: var(--qt-font-size-base);
            color: #717171;
          }

          .form-value {
            width: calc(100% - 70px);
            font-size: var(--qt-font-size-base);
            color: var(--qt-text-primary);
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            font-family: var(--qt-font-family);
            &.textarea {
              color: #999;
              font-size: 12px;
              white-space: normal;
              display: -webkit-box !important;
              overflow: hidden;
              text-overflow: ellipsis;
              word-break: break-all;
              -webkit-line-clamp: 1;
              -webkit-box-orient: vertical !important;
            }
          }

          &.item-form2 {
            width: 66%;
          }

          &.item-form1 {
            width: 24%;
          }

          &.item-form-type {
            width: 15%;
          }

          &.item-form-hierarchy {
            width: 33%;
          }
        }
      }

      .flex-wrap {
        width: 100%;
        display: flex;
        align-items: center;
        justify-content: space-between;
      }

      .form-btns {
        display: flex;
        align-items: flex-end;
        justify-content: flex-end;

        .form-btn {
          margin-right: 10px;
          cursor: pointer;
          min-width: 64px;
          height: 24px;
          background: #e8f1ff;
          border-radius: var(--qt-radius-small);
          display: flex;
          align-items: center;
          justify-content: center;
          color: #3d446e;

          &:last-child {
            margin-right: 0;
          }

          span {
            margin-left: var(--qt-space-1);
            font-family: PingFang SC;
            font-weight: var(--qt-font-weight-regular);
            font-size: 12px;
          }

          &.warn {
            min-width: 102px;
            background: #e1f9fc;
            color: #039792;
          }

          &.danger {
            min-width: 82px;
            background: #fbefdd;
            color: #ff7a00;
          }

          &.last-child {
            margin-right: 0;
          }
        }
      }
    }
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
    font-size: var(--qt-font-size-base);
    color: var(--qt-text-secondary, #909399);
  }
}

.source-tree-icon {
  width: 18px;
  height: 18px;
  flex: 0 0 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 6px;
}

.source-tree-icon__image {
  width: 18px;
  height: 18px;
  font-size: 18px;
  display: block;
  object-fit: contain;
}

.source-tree-icon--database {
  color: var(--qt-primary);
}

:deep(.tag-view) {
  &:not(.is-fullscreen) {
    margin-top: 25vh !important;
  }

  .el-dialog__body {
    height: 195px;
  }
}
</style>

<style lang="scss">
.create-table-dropdown-popper {
  min-width: 150px !important;

  .el-dropdown-menu {
    padding: var(--qt-space-1) 0 !important;
  }

  .el-dropdown-menu__item {
    padding: 6px var(--qt-space-4) !important;
    font-size: var(--qt-font-size-base) !important;
    line-height: 22px !important;
    display: flex !important;
    align-items: center !important;
    justify-content: flex-start !important;

    .svg-icon {
      margin-right: var(--qt-space-2) !important;
      font-size: 16px !important;
    }

    span {
      white-space: nowrap;
    }
  }
}
</style>
<style scoped lang="scss">
@media screen and (max-width: 1366px) {
  .page-list .page-item {
    .item-title {
      display: block;

      .item-title-left {
        width: 100%;
      }

      .item-title-right {
        width: 100%;
        justify-content: flex-start;
        margin-left: 0;
        margin-top: var(--qt-space-2);
      }
    }

    .item-con .item-con-left .item-form {
      &.item-form1,
      &.item-form-type,
      &.item-form-hierarchy {
        width: 50%;
      }
    }

    .item-con .flex-wrap {
      flex-wrap: wrap;
    }
  }
}

:deep(.el-dropdown-menu__item.is-disabled) {
  cursor: not-allowed;
  pointer-events: none;
  opacity: 0.5;
}
</style>
