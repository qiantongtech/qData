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
    <div class="app-container">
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
                <el-form-item :label="td('sys.system.message.msgType')" prop="category">
                    <el-select
                      v-model="queryParams.category"
                      :placeholder="td('sys.system.message.msgTypePlaceholder')"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in message_category"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>

                <el-form-item :label="td('common.texts.createdTime')">
                    <el-date-picker
                      class="el-form-input-width"
                      v-model="queryParams.dateRange"
                      value-format="YYYY-MM-DD"
                      type="daterange"
                      range-separator="-"
                      :start-placeholder="td('common.form.startDatePlaceholder')"
                      :end-placeholder="td('common.form.endDatePlaceholder')"
                    ></el-date-picker>
                </el-form-item>
              </template>
            </qt-search-bar>
          </template>
          <template #actions-data>
            <el-button @click="readAllMsg" plain>
                <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('sys.system.message.setAllRead') }}
            </el-button>
          </template>
          <qt-table
            :columns="tableColumns"
            ref="listTableRef"
            stripe
            :data="msgList"
            :refresh="getList"
            :loading="loading"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :total="total"
            @pagination="getList"
          >
            <template #content="{ row }">
              <div class="message-content">{{ row.content }}</div>
            </template>
            <template #column2="scope">
                <qt-dict-tag
                    :options="message_category"
                    :value="scope.row.category"
                />
            </template>
            <template #column3="scope">
                <el-tag :type="scope.row.hasRead ? 'success' : 'danger'">
                    {{ scope.row.hasRead ? td('sys.system.message.read') : td('sys.system.message.unread') }}
                </el-tag>
            </template>
            <template #actions="scope">
                <el-button
                  link
                  type="primary"
                  icon="View"
                  @click="handleView(scope.row)"
                >
                    {{ td('common.button.details') }}
                </el-button>
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  @click="deleteMsg(scope.row.id)"
                >
                    {{ td('common.button.delete') }}
                </el-button>
            </template>
          </qt-table>
        </qt-wrap>

        <el-dialog
          :title="td('sys.system.message.msgDetail')"
          v-model="openView"
          width="800px"
          draggable
          destroy-on-close
          class="msg-dialog"
        >
            <el-form label-width="100px" :label-position="labelPosition">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('sys.system.message.msgTitleLabel')" :label-position="labelPosition">
                            <div class="form-value-ifon">
                                {{ viewData.title }}
                            </div>
                        </el-form-item>
                    </el-col>

                    <el-col :span="12">
                        <el-form-item :label="td('sys.system.message.typeLabel')" :label-position="labelPosition">
                            <div class="form-value-ifon">
                                <qt-dict-tag
                                    :options="message_category"
                                    :value="viewData.category"
                                />
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('sys.system.message.isReadLabel')" :label-position="labelPosition">
                            <div class="form-value-ifon">
                                <el-tag
                                    :type="
                                        viewData.hasRead ? 'success' : 'danger'
                                    "
                                >
                                    {{ viewData.hasRead ? td('sys.system.message.read') : td('sys.system.message.unread') }}
                                </el-tag>
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('sys.system.message.msgContentLabel')" :label-position="labelPosition">
                            <div class="form-value-ifon">
                                {{ viewData.content }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item :label="td('sys.system.message.createTimeLabel')" :label-position="labelPosition">
                            <div class="form-value-ifon">
                                {{ viewData.createTime }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="openView = false">{{ td('common.button.close') }}</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Message">
import { getCurrentInstance, ref } from "vue"

import useDefaultLang from "@/composables/useDefaultLang";
import useUserStore from "@/store/system/user";

const listTableRef = ref(null);

const { td } = useDefaultLang();
import {
    listMessage,
    delMessage,
    read,
    readAll,
    updateMessage
} from "@/api/system/system/message/message";

const openView = ref(false);
const viewData = ref({});
const userStore = useUserStore();
const queryParams = ref({
    dateRange: [],
    pageNum: 1,
    pageSize: 10,
    receiverId: userStore.id,
});
const total = ref(0);

const loading = ref(false);
const showSearch = ref(true);
const msgList = ref([]);
const { proxy } = getCurrentInstance();
const { message_category } = proxy.useDict("message_category");

const handleQuery = () => {
    console.log(queryParams.value);
    getList()
};

const resetQuery = () => {
    queryParams.value = {};
};

const handleView = (e) => {
    e.hasRead = '1'
    e.delFlag = 1
    updateMessage(e);
    msgList.value = msgList.value.map(item => {
        if (e.id == item.id) {
            return { ...item, hasRead: '1' }; // Create a new object and modify hasRead
        }
        return item; // Keep everything else unchanged
    });
    openView.value = true;
    viewData.value = e;
};

const startTime = ref(null)
const endTime = ref(null)
const getList = () => {
    const reqData = {
        category: queryParams.value.category,
        receiverId: userStore.id,
        pageNum: queryParams.value.pageNum,
        pageSize: queryParams.value.pageSize,
    }
    if(queryParams.value.dateRange && queryParams.value.dateRange.length > 0){
        reqData.startTime= queryParams.value.dateRange[0],
        reqData.endTime= queryParams.value.dateRange[1]
    }
    return listMessage(reqData).then((response) => {
        msgList.value = response.data.rows;
        total.value = response.data.total;
    });
};
getList();

/** All read */
function readAllMsg() {
    ElMessageBox.confirm(td('sys.system.message.confirmSetAllRead'))
        .then(() => {
            return readAll();
        })
        .then(() => getList())
        .then(() => {
            ElMessage.success(td('common.message.msgOpSuccess'));
        })
        .catch(() => {});
}
/** Delete */
function deleteMsg(id) {
    ElMessageBox.confirm(td('sys.system.message.confirmDelete'))
        .then(() => {
            return delMessage(id);
        })
        .then(() => {
            getList();
            ElMessage.success(td('common.message.msgOpSuccess'));
        })
        .catch(() => {});
}

// /**
//  * Change status to read
//  * @param id
//  */
// function updateMsg(row) {
//     row.hasRead = '1'
//     updateMessage(row);
// }

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    label: unref(td)('sys.system.message.msgTitle'),
    align: "center",
    prop: "title",
  },
  {
    label: unref(td)('sys.system.message.msgContent'),
    align: "center",
    columnKey: "content",
    slot: "content",
  },
  {
    label: unref(td)('sys.system.message.msgType'),
    align: "center",
    slot: "column2",
  },
  {
    label: unref(td)('sys.system.message.isRead'),
    align: "center",
    slot: "column3",
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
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

<style scoped lang="scss">
.message-content {
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: normal;
    overflow-wrap: anywhere;
    line-height: 22px;
    max-height: 44px;
}
.msg-dialog {
    .el-dialog__body {
        height: 300px !important;
    }
}
</style>
