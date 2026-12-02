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
    <GuideTip tip-id="da/daDatasource.list" />

    <div class="pagecont-top" v-show="showSearch">
      <el-form
        class="btn-style"
        :model="queryParams"
        ref="queryRef"
        :inline="true"

        v-show="showSearch"
        @submit.prevent
      >
        <el-form-item
          :label="td('dpp.datasource.datasourceName')"
          prop="datasourceName"
        >
          <el-input
            class="el-form-input-width"
            v-model="queryParams.datasourceName"
            :placeholder="td('dpp.datasource.inputDatasourceName')"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item
          :label="td('dpp.datasource.datasourceType')"
          prop="datasourceType"
        >
          <el-select
            class="el-form-input-width"
            v-model="queryParams.datasourceType"
            :placeholder="td('dpp.datasource.selectDatasourceType')"
            clearable
          >
            <el-option
              v-for="dict in datasource_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label-position="labelPosition">
          <el-button
            plain
            type="primary"
            @click="handleQuery"
            @mousedown="(e) => e.preventDefault()"
          >
            <i class="iconfont-mini icon-a-zu22377 mr5"></i
            >{{ td("common.button.query") }}
          </el-button>
          <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
            <i class="iconfont-mini icon-a-zu22378 mr5"></i
            >{{ td("common.button.reset") }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="pagecont-bottom">
      <div class="justify-between mb15">
        <el-row :gutter="15" class="btn-style">
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              @click="handleAdd"
              v-hasPermi="['da:dataSource:add']"
              @mousedown="(e) => e.preventDefault()"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i
              >{{ td("common.button.add") }}
            </el-button>
          </el-col>
          <!--         <el-col :span="1.5">-->
          <!--           <el-button type="primary" plain :disabled="single" @click="handleUpdate" v-hasPermi="['da:dataSource:edit']"-->
          <!--                      @mousedown="(e) => e.preventDefault()">-->
          <!--             <i class = "iconfont-mini econ-xiugai & #45; copy mr5">/i>-->
          <!--           </el-button>-->
          <!--         </el-col>-->
          <!--         <el-col :span="1.5">-->
          <!--           <el-button type="danger" plain :disabled="multiple" @click="handleDelete" v-hasPermi="['da:dataSource:remove']"-->
          <!--                      @mousedown="(e) => e.preventDefault()">-->
          <!--             <i calass="iconfont-mini icon-shanchu-huise mr5">/i>-->
          <!--           </el-button>-->
          <!--         </el-col>-->
        </el-row>
        <div class="justify-end top-right-btn">
          <right-toolbar
            v-model:showSearch="showSearch"
            @queryTable="getList"
            :columns="columns"
          ></right-toolbar>
        </div>
      </div>
      <el-table
        stripe
        v-loading="loading"
        :data="daDatasourceList"
        @selection-change="handleSelectionChange"
        :default-sort="defaultSort"
        @sort-change="handleSortChange"
      >
        <el-table-column
          v-if="getColumnVisibility(1)"
          width="80"
          :label="td('dpp.datasource.number')"
          align="center"
          prop="id"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.id || "-" }}
          </template>
        </el-table-column>
        <!--       <el-table-column type="selection" width="55" align="center" />-->
        <el-table-column
          v-if="getColumnVisibility(2)"
          width="250"
          :label="td('dpp.datasource.datasourceName')"
          align="left"
          prop="datasourceName"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.datasourceName || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(3)"
          :label="td('dpp.datasource.description')"
          width="240"
          align="left"
          prop="description"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.description || "-" }}
          </template>
        </el-table-column>

        <el-table-column
          v-if="getColumnVisibility(4)"
          width="160"
          :label="td('dpp.datasource.datasourceType')"
          align="center"
          prop="datasourceType"
        >
          <template #default="scope">
            <dict-tag
              :options="datasource_type"
              :value="scope.row.datasourceType"
            />
          </template>
        </el-table-column>
        <!-- <el-table-column
            v-if="getColumnVisibility(2) && type == 1"
            width="120"
            :label="td('dpp.datasource.projectNameList')"
            align="center"
            prop="projectName"
        >
            <template #default="scope">
                {{ scope.row.projectName || '-' }}
            </template>
        </el-table-column> -->
        <el-table-column
          v-if="getColumnVisibility(5)"
          :label="td('dpp.datasource.createBy')"
          width="120"
          align="center"
          prop="createBy"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.createBy || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(6)"
          :label="td('dpp.datasource.createTime')"
          align="center"
          prop="createTime"
          width="160"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
          <template #default="scope">
            <span>{{
              parseTime(scope.row.createTime, "{y}-{m}-{d} {h}:{i}")
            }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(7)"
          :label="td('dpp.datasource.status')"
          align="center"
          prop="validFlag"
          width="100"
        >
          <template #default="scope">
            <!--              <dict-tag :options="sys_valid" :value="scope.row.validFlag"/>-->

            <el-switch
              v-model="scope.row.validFlag"
              active-color="#13ce66"
              inactive-color="#ff4949"
              :loading="statusLoadingMap[scope.row.id] === true"
              @change="handleStatusChange(scope.row)"
            >
            </el-switch>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(8)"
          :label="td('dpp.datasource.remark')"
          align="left"
          prop="remark"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.remark || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(9)"
          :label="td('dpp.datasource.operation')"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="280"
        >
          <template #default="scope">
            <el-button
              link
              type="primary"
              icon="Connection"
              :loading="testConnectionLoadingMap[scope.row.id] === true"
              @click="handleTestConnection(scope.row)"
              v-hasPermi="['da:dataSource:edit']"
              >{{ td("dpp.datasource.testConnection") }}
            </el-button>

            <el-button
              link
              type="primary"
              icon="view"
              @click="handleDetail(scope.row)"
              v-hasPermi="['da:dataSource:edit']"
              >{{ td("common.button.details") }}
            </el-button>
            <el-popover placement="bottom" :width="100" trigger="click">
              <template #reference>
                <el-button
                  link
                  type="primary"
                  :disabled="scope.row.isAdminAddTo == false"
                  icon="ArrowDown"
                >
                  <el-tooltip
                    class="box-item"
                    effect="dark"
                    :content="td('dpp.datasource.noPermission')"
                    placement="top"
                    :disabled="scope.row.isAdminAddTo != false"
                  >
                    {{ td("dpp.datasource.more") }}
                  </el-tooltip>
                </el-button>
              </template>
              <div class="butgdlist">
                <el-button
                  link
                  type="primary"
                  icon="Edit"
                  @click="handleUpdate(scope.row)"
                  v-hasPermi="['da:dataSource:edit']"
                  >{{ td("common.button.update") }}
                </el-button>
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  @click="handleDelete(scope.row)"
                  v-hasPermi="['da:dataSource:remove']"
                  >{{ td("common.button.delete") }}
                </el-button>
              </div>
            </el-popover>
            <!--           <el-button link type="primary" icon="view" @click="routeTo('/da/datasource/daDatasourceDetail',scope.row)"-->
            <!--                      v-hasPermi=['da:dataSource:edit']-->
          </template>
        </el-table-column>

        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/images/system/no_data/empty-nodata.png" alt="" />
            <p>{{ td("common.noData") }}</p>
          </div>
        </template>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>

    <!-- Add or modify the data source dialogue -->
    <el-dialog
      :title="title"
      v-model="open"
      width="1000px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header="{ close, titleId, titleClass }">
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="daDatasourceRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        @submit.prevent
        :disabled="title == td('dpp.datasource.datasourceDetail')"
       :label-position="labelPosition">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
              :label="td('dpp.datasource.datasourceName')"
              prop="datasourceName"
             :label-position="labelPosition">
              <el-input
                v-model="form.datasourceName"
                :placeholder="td('dpp.datasource.inputDatasourceName')"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item
              :label="td('dpp.datasource.datasourceType')"
              prop="datasourceType"
             :label-position="labelPosition">
              <el-select
                v-model="form.datasourceType"
                :placeholder="td('dpp.datasource.selectDatasourceType')"
                @change="handleDatasourceChange"
                :disabled="form.id"
              >
                <el-option
                  v-for="dict in datasource_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="form.datasourceType !== 'OSS-ALIYUN'">
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.ip')" prop="ip" :label-position="labelPosition">
              <el-input
                v-model="form.ip"
                :placeholder="td('dpp.datasource.inputIp')"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.port')" prop="port" :label-position="labelPosition">
              <el-input
                v-model="form.port"
                :placeholder="td('dpp.datasource.inputPort')"
                @input="form.port = $event.replace(/\D/g, '')"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row
          :gutter="20"
          v-if="
            form.datasourceType !== 'Kafka' &&
            form.datasourceType !== 'HDFS' &&
            form.datasourceType !== 'OSS-ALIYUN'
          "
        >
          <el-col :span="12">
            <el-form-item
              :label="td('dpp.datasource.username')"
              prop="username"
             :label-position="labelPosition">
              <el-input
                v-model="form.username"
                :placeholder="td('dpp.datasource.inputUsername')"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              :label="td('dpp.datasource.password')"
              prop="password"
             :label-position="labelPosition">
              <el-input
                type="password"
                v-model="form.password"
                :placeholder="td('dpp.datasource.inputPassword')"
                v-if="title === td('dpp.datasource.addDatasource')"
              />
              <el-input
                type="password"
                v-model="form.password"
                :placeholder="td('dpp.datasource.inputPassword')"
                v-if="title !== td('dpp.datasource.addDatasource')"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <template v-if="form.datasourceType === 'OSS-ALIYUN'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="td('dpp.datasource.keyId')" prop="keyId" :label-position="labelPosition">
                <el-input
                  v-model="form.keyId"
                  :placeholder="td('dpp.datasource.inputKeyId')"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item
                :label="td('dpp.datasource.keySecret')"
                prop="keySecret"
               :label-position="labelPosition">
                <el-input
                  v-model="form.keySecret"
                  :placeholder="td('dpp.datasource.inputKeySecret')"
                  v-if="title === td('dpp.datasource.addDatasource')"
                />
                <el-input
                  type="password"
                  v-model="form.keySecret"
                  :placeholder="td('dpp.datasource.inputKeySecret')"
                  v-if="title !== td('dpp.datasource.addDatasource')"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="td('dpp.datasource.bucket')" prop="bucket" :label-position="labelPosition">
                <el-input
                  v-model="form.bucket"
                  :placeholder="td('dpp.datasource.inputBucket')"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item
                :label="td('dpp.datasource.endpoint')"
                prop="endpoint"
               :label-position="labelPosition">
                <el-input
                  v-model="form.endpoint"
                  :placeholder="td('dpp.datasource.inputEndpoint')"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item :label="td('dpp.datasource.domain')" prop="domain" :label-position="labelPosition">
                <el-input
                  v-model="form.domain"
                  :placeholder="td('dpp.datasource.inputDomain')"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </template>
        <el-row
          :gutter="20"
          v-if="
            form.datasourceType !== 'Kafka' &&
            form.datasourceType !== 'HDFS' &&
            form.datasourceType !== 'FTP' &&
            form.datasourceType !== 'OSS-ALIYUN'
          "
        >
          <el-col :span="12" v-if="form.datasourceType !== null">
            <el-form-item :label="td('dpp.datasource.dbname')" prop="dbname" :label-position="labelPosition">
              <el-input
                v-model="form.dbname"
                :placeholder="td('dpp.datasource.inputDbname')"
                :disabled="form.id"
              />
            </el-form-item>
          </el-col>
          <el-col
            :span="12"
            v-if="
              form.datasourceType !== null &&
              (form.datasourceType == 'Oracle' ||
                form.datasourceType == 'Oracle11' ||
                form.datasourceType == 'Kingbase8' ||
                form.datasourceType == 'SQL_Server' ||
                form.datasourceType == 'SQL_Server2008' ||
                form.datasourceType == 'PostgreSQL')
            "
          >
            <el-form-item :label="td('dpp.datasource.sid')" prop="sid" :label-position="labelPosition">
              <el-input
                v-model="form.sid"
                :placeholder="td('dpp.datasource.inputSid')"
                :disabled="form.id"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row
          :gutter="20"
          v-if="
            form.datasourceType !== null &&
            (form.datasourceType === 'Kafka' || form.datasourceType === 'HDFS')
          "
        >
          <el-col :span="24">
            <el-form-item :label="td('dpp.datasource.config')" prop="config" :label-position="labelPosition">
              <el-input
                type="textarea"
                :autosize="{ minRows: 2, maxRows: 4 }"
                v-model="form.config"
                :placeholder="
                  form.datasourceType === 'Kafka'
                    ? td('dpp.datasource.kafkaConfigExample')
                    : td('dpp.datasource.hdfsConfigExample')
                "
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              :label="td('dpp.datasource.description')"
              prop="description"
             :label-position="labelPosition">
              <el-input
                type="textarea"
                :min-height="192"
                v-model="form.description"
                :placeholder="td('dpp.datasource.inputDescription')"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="type == 0">
          <el-col :span="24">
            <el-form-item
              :label="td('dpp.datasource.projectNameList')"
              prop="projectNameList"
             :label-position="labelPosition">
              <el-input
                style="width: 83.5%"
                v-model="form.projectNameList"
                :placeholder="td('dpp.datasource.selectProject')"
                disabled
              >
              </el-input>
              <el-button
                style="margin-left: 11px"
                type="primary"
                @click="getListProject"
                >{{ td("dpp.datasource.selectProject") }}</el-button
              >
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.status')" prop="validFlag" :label-position="labelPosition">
              <el-radio-group v-model="form.validFlag">
                <el-radio
                  v-for="dict in sys_disable"
                  :key="dict.value"
                  :label="dict.value === '1'"
                >
                  {{ dict.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('dpp.datasource.remark')" :label-position="labelPosition">
              <el-input
                type="textarea"
                v-model="form.remark"
                :placeholder="td('common.form.remarkPlaceholder')"
                :min-height="192"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="mini" @click="cancel">{{
            td("common.button.close")
          }}</el-button>
          <el-button
            type="primary"
            size="mini"
            :loading="btnLoading"
            @click="submitForm"
            >{{ td("common.button.confirm") }}</el-button
          >
        </div>
      </template>
    </el-dialog>

    <!-- Details -->
    <el-dialog
      :title="title"
      v-model="openDetail"
      width="1000px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header="{ close, titleId, titleClass }">
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="daDatasourceRef"
        :model="form"
        :rules="rules"
        label-width="110px"
       :label-position="labelPosition">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.datasourceName')" :label-position="labelPosition">
              <div class="form-readonly">
                {{ form.datasourceName || "-" }}
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.datasourceType')" :label-position="labelPosition">
              <div>
                <dict-tag
                  :options="datasource_type"
                  :value="form.datasourceType"
                />
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="form.datasourceType !== 'OSS-ALIYUN'">
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.ip')" :label-position="labelPosition">
              <div class="form-readonly">
                {{ form.ip || "-" }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.port')" :label-position="labelPosition">
              <div class="form-readonly">
                {{ form.port || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row
          :gutter="20"
          v-if="
            form.datasourceType !== 'Kafka' &&
            form.datasourceType !== 'HDFS' &&
            form.datasourceType !== 'OSS-ALIYUN'
          "
        >
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.username')" :label-position="labelPosition">
              <div class="form-readonly">
                {{ form.username || "-" }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.password')" :label-position="labelPosition">
              <div class="form-readonly">***********</div>
            </el-form-item>
          </el-col>
        </el-row>

        <template v-if="form.datasourceType === 'OSS-ALIYUN'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="td('dpp.datasource.keyId')" :label-position="labelPosition">
                <div class="form-readonly">
                  {{ form.keyId || "-" }}
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="td('dpp.datasource.keySecret')" :label-position="labelPosition">
                <div class="form-readonly">
                  {{ form.keySecret || "-" }}
                </div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item :label="td('dpp.datasource.bucket')" :label-position="labelPosition">
                <div class="form-readonly">
                  {{ form.bucket || "-" }}
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="td('dpp.datasource.endpoint')" :label-position="labelPosition">
                <div class="form-readonly">
                  {{ form.endpoint || "-" }}
                </div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item :label="td('dpp.datasource.domain')" :label-position="labelPosition">
                <div class="form-readonly">
                  {{ form.domain || "-" }}
                </div>
              </el-form-item>
            </el-col>
          </el-row>
        </template>
        <el-row
          :gutter="20"
          v-if="
            form.datasourceType !== 'Kafka' &&
            form.datasourceType !== 'HDFS' &&
            form.datasourceType !== 'FTP' &&
            form.datasourceType !== 'OSS-ALIYUN'
          "
        >
          <el-col :span="12" v-if="form.datasourceType !== null">
            <el-form-item :label="td('dpp.datasource.dbname')" :label-position="labelPosition">
              <div class="form-readonly">
                {{ form.dbname || "-" }}
              </div>
            </el-form-item>
          </el-col>
          <el-col
            :span="12"
            v-if="
              form.datasourceType !== null &&
              (form.datasourceType == 'Oracle' ||
                form.datasourceType == 'Oracle11' ||
                form.datasourceType == 'Kingbase8' ||
                form.datasourceType == 'SQL_Server' ||
                form.datasourceType == 'SQL_Server2008' ||
                form.datasourceType == 'PostgreSQL')
            "
          >
            <el-form-item :label="td('dpp.datasource.sid')" :label-position="labelPosition">
              <div class="form-readonly">
                {{ form.sid || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row
          :gutter="20"
          v-if="
            form.datasourceType !== null &&
            (form.datasourceType === 'Kafka' || form.datasourceType === 'HDFS')
          "
        >
          <el-col :span="24">
            <el-form-item :label="td('dpp.datasource.config')" :label-position="labelPosition">
              <div class="form-readonly">
                {{ form.config || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('dpp.datasource.description')" :label-position="labelPosition">
              <div class="form-readonly textarea">
                {{ form.description || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="type == 0">
          <el-col :span="24">
            <el-form-item :label="td('dpp.datasource.projectNameList')" :label-position="labelPosition">
              <div class="form-readonly">
                {{ form.projectNameListStr || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('dpp.datasource.status')" :label-position="labelPosition">
              <dict-tag
                :options="sys_disable"
                :value="form.validFlag ? '1' : '0'"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('dpp.datasource.remark')" :label-position="labelPosition">
              <div class="form-readonly textarea">
                {{ form.remark || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="mini" @click="cancel">{{
            td("common.button.close")
          }}</el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog
      :title="td('dpp.datasource.projectSelect')"
      v-model="openProject"
      width="1000px"
      draggable
    >
      <template>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ td("dpp.datasource.projectSelect") }}
        </span>
      </template>
      <!--User Data-->
      <el-form
        class="btn-style"
        :model="queryParamsProject"
        ref="queryRef"
        :inline="true"

       :label-position="labelPosition">
        <el-form-item :label="td('dpp.datasource.projectName')" prop="name" :label-position="labelPosition">
          <el-input
            class="el-form-input-width"
            v-model="queryParamsProject.name"
            :placeholder="td('dpp.datasource.inputProjectName')"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item :label="td('dpp.datasource.manager')" prop="managerId" :label-position="labelPosition">
          <el-select
            v-model="queryParamsProject.managerId"
            class="el-form-input-width"
            filterable
            :placeholder="td('dpp.datasource.selectManager')"
          >
            <el-option
              v-for="item in projectOptions"
              :key="item.userId"
              :label="item.nickName"
              :value="item.userId"
            >
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button
            plain
            type="primary"
            @click="handleQueryProject"
            @mousedown="(e) => e.preventDefault()"
          >
            <i class="iconfont-mini icon-a-zu22377 mr5"></i
            >{{ td("common.button.query") }}
          </el-button>
          <el-button
            @click="resetQueryProject"
            @mousedown="(e) => e.preventDefault()"
          >
            <i class="iconfont-mini icon-a-zu22378 mr5"></i
            >{{ td("common.button.reset") }}
          </el-button>
        </el-form-item>
      </el-form>
      <el-table
        ref="projectTableRef"
        stripe
        v-loading="loadingProject"
        :data="projectList"
        @selection-change="handleSelectionChangeProject"
      >
        <el-table-column
          type="selection"
          width="55"
          :selectable="selectable"
          align="center"
        />
        <el-table-column
          :label="td('dpp.datasource.number')"
          prop="id"
          width="80"
        >
          <template #default="scope">
            {{ scope.row.id || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          :label="td('dpp.datasource.projectName')"
          align="center"
          prop="name"
        >
          <template #default="scope">
            {{ scope.row.name || "-" }}
          </template>
        </el-table-column>

        <el-table-column
          :label="td('dpp.datasource.manager')"
          align="center"
          prop="managerId"
        >
          <template #default="scope">
            {{ scope.row.nickName || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          :label="td('dpp.datasource.managerPhone')"
          align="center"
          prop="managerPhone"
        >
          <template #default="scope">
            {{ scope.row.managerPhone || "-" }}
          </template>
        </el-table-column>
      </el-table>
      <pagination
        v-show="totalProject > 0"
        :total="totalProject"
        v-model:page="queryParamsProject.pageNum"
        v-model:limit="queryParamsProject.pageSize"
        @pagination="getListProject"
      />
      <template #footer>
        <div class="dialog-footer">
          <el-button size="mini" @click="openProject = false">{{
            td("common.button.cancel")
          }}</el-button>
          <el-button type="primary" size="mini" @click="submitFormProject">{{
            td("common.button.confirm")
          }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DppDataSource">
import { ref, computed, watch, onActivated, onBeforeUnmount } from "vue";
import { onBeforeRouteLeave } from "vue-router";
import { ElMessageBox } from "element-plus";
import {
  listDaDatasource,
  getDaDatasource,
  clientsTest,
  delDaDatasource,
  removeDppOrDa,
  addDaDatasource,
  testDatasourceConnection,
  updateDaDatasource,
  listDaDatasourceByProjectCode,
  editDatasourceStatus,
  noDppAdd,
} from "@/api/da/dataSource/dataSource";
import { encrypt, isDecrypted } from "@/utils/aesEncrypt";
import { deptUserTree } from "@/api/system/system/user.js";
import { getToken } from "@/utils/auth.js";
import useUserStore from "@/store/system/user";
import { config } from "ace-builds";
import useDefaultLang from "@/composables/useDefaultLang";

const userStore = useUserStore();
const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { datasource_type, sys_disable } = proxy.useDict(
  "datasource_type",
  "sys_disable"
);
const daDatasourceList = ref([]);

// Column hidden status
const columnVisible = ref({
  1: true,
  2: true,
  3: true,
  4: true,
  5: true,
  6: true,
  7: true,
  8: true,
  9: true,
});

// Column Configuration (use ref to ensure that RightToolbar changes last)
const columns = ref([
  {
    key: 1,
    label: td("dpp.datasource.number"),
    visible: columnVisible.value[1],
  },
  {
    key: 2,
    label: td("dpp.datasource.datasourceName"),
    visible: columnVisible.value[2],
  },
  {
    key: 3,
    label: td("dpp.datasource.description"),
    visible: columnVisible.value[3],
  },
  {
    key: 4,
    label: td("dpp.datasource.datasourceType"),
    visible: columnVisible.value[4],
  },
  {
    key: 5,
    label: td("dpp.datasource.createBy"),
    visible: columnVisible.value[5],
  },
  {
    key: 6,
    label: td("dpp.datasource.createTime"),
    visible: columnVisible.value[6],
  },
  {
    key: 7,
    label: td("dpp.datasource.status"),
    visible: columnVisible.value[7],
  },
  {
    key: 8,
    label: td("dpp.datasource.remark"),
    visible: columnVisible.value[8],
  },
  {
    key: 9,
    label: td("dpp.datasource.operation"),
    visible: columnVisible.value[9],
  },
]);

// Listen to RightToolbar changes to columns, sync to columnVisible
watch(
  columns,
  (newColumns) => {
    newColumns.forEach((col) => {
      if (columnVisible.value[col.key] !== undefined) {
        columnVisible.value[col.key] = col.visible;
      }
    });
  },
  { deep: true }
);

const getColumnVisibility = (key) => {
  return columnVisible.value[key] !== undefined
    ? columnVisible.value[key]
    : true;
};

const open = ref(false);
const openProject = ref(false);
const openDetail = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const defaultSort = ref({ prop: "createTime", order: "desc" });
const router = useRouter();
const projectOptions = ref([]);
const projectList = ref([]);
const totalProject = ref(0);
const projectTableRef = ref(null);
const loadingProject = ref(false);
const projectIdAndCodeList = ref([]);
const route = useRoute();
let type = route.query.type || null;
let isDatasourcePageActive = true;

onActivated(() => {
  isDatasourcePageActive = true;
});

onBeforeRouteLeave(() => {
  isDatasourcePageActive = false;
});

onBeforeUnmount(() => {
  isDatasourcePageActive = false;
});

/*** User Import Parameters */
const upload = reactive({
  // Whether to show the eject layer (user import)
  open: false,
  // Popup Layer Title (User Import)
  title: "",
  // Disable Upload
  isUploading: false,
  // Update existing user data
  updateSupport: 0,
  // Set the head of the request for upload
  headers: { Authorization: "Bearer " + getToken() },
  // Uploading Address
  url: import.meta.env.VITE_APP_BASE_API + "/da/daDatasource/importData",
});

const data = reactive({
  form: {
    projectNameListStr: "-",
    projectNameList: [],
    projectIdList: [],
    projectList: [],
  },
  queryParamsProject: {
    pageNum: 1,
    pageSize: 10,
    name: null,
    managerId: null,
    datasourceId: null,
  },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    datasourceName: null,
    datasourceType: null,
    datasourceConfig: null,
    ip: null,
    port: null,
    listCount: null,
    syncCount: null,
    dataSize: null,
    description: null,
    createTime: null,
  },
  rules: {
    datasourceName: [
      {
        required: true,
        message: td("dpp.datasource.datasourceNameRequired"),
        trigger: "blur",
      },
    ],
    datasourceType: [
      {
        required: true,
        message: td("dpp.datasource.datasourceTypeRequired"),
        trigger: "change",
      },
    ],
    datasourceConfig: [
      {
        required: true,
        message: td("dpp.datasource.datasourceConfigRequired"),
        trigger: "blur",
      },
    ],
    ip: [
      {
        required: true,
        message: td("dpp.datasource.ipRequired"),
        trigger: "blur",
      },
      {
        pattern: /^(?:((25[0-5]|2[0-4]\d|[01]?\d\d?)\.){3}(25[0-5]|2[0-4]\d|[01]?\d\d?)|(?![\d.]+$)(?=.{1,253}$)[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*)$/,
        message: td('da.datasource.ipOrHostnameInvalid'),
        trigger: "blur",
      },
    ],
    port: [
      {
        required: true,
        message: td("dpp.datasource.portRequired"),
        trigger: "blur",
      },
      {
        pattern: /^\d{1,9}$/,
        message: td("dpp.datasource.portPattern"),
        trigger: "blur",
      },
    ],
    username: [
      {
        required: true,
        message: td("dpp.datasource.usernameRequired"),
        trigger: "blur",
      },
    ],
    password: [
      {
        required: true,
        message: td("dpp.datasource.passwordRequired"),
        trigger: "blur",
      },
    ],
    keyId: [
      {
        required: true,
        message: td("dpp.datasource.keyIdRequired"),
        trigger: "blur",
      },
    ],
    keySecret: [
      {
        required: true,
        message: td("dpp.datasource.keySecretRequired"),
        trigger: "blur",
      },
    ],
    bucket: [
      {
        required: true,
        message: td("dpp.datasource.bucketRequired"),
        trigger: "blur",
      },
    ],
    endpoint: [
      {
        required: true,
        message: td("dpp.datasource.endpointRequired"),
        trigger: "blur",
      },
    ],
    dbname: [
      {
        required: true,
        message: td("dpp.datasource.dbnameRequired"),
        trigger: "blur",
      },
    ],
    sid: [
      {
        required: true,
        message: td("dpp.datasource.sidRequired"),
        trigger: "blur",
      },
    ],
    description: [
      {
        required: true,
        message: td("dpp.datasource.descriptionRequired"),
        trigger: "blur",
      },
    ],
    config: [
      {
        trigger: "blur",
        validator: (rule, value, callback) => {
          if (value === null || value === undefined || value === "") {
            callback();
            return;
          }
          var flag = false;
          if (typeof value === "string") {
            try {
              const obj = JSON.parse(value);
              if (typeof obj === "object" && obj) {
                flag = true;
              }
            } catch (e) {}
          }
          if (flag) {
            callback();
          } else {
            callback(td("dpp.datasource.jsonFormatError"));
          }
        },
      },
    ],
  },
});

const { queryParams, form, rules, queryParamsProject } = toRefs(data);
const selectable = (row) => !row.dppAssigned;
// Listen id changes
watch(
  () => userStore.projectCode,
  (newCode) => {
    getList();
  },
  { immediate: true } // `immediate` for true means that when the page is loaded, watch
);

function getProjectOptions() {
  deptUserTree().then((response) => {
    projectOptions.value = response.data;
  });
}

//Data Connection Type Change Event
function handleDatasourceChange(type) {
  if (type == "Hive") {
    rules.value.password[0].required = false;
  }
  if (type != "Hive") {
    rules.value.password[0].required = true;
  }
}

function getListProject() {
  openProject.value = true;
  loadingProject.value = true;
  noDppAdd(queryParamsProject.value).then((response) => {
    projectList.value = response.data.rows;
    totalProject.value = response.data.total;
    loadingProject.value = false;

    // Set the selected item before the table is loaded
    nextTick(() => {
      projectList.value.forEach((project) => {
        form.value.projectList.forEach((item) => {
          if (item.projectId === project.id) {
            proxy.$refs.projectTableRef.toggleRowSelection(project, true);
          }
        });
      });
    });
  });
}

function handleSelectionChangeProject(selection) {
  projectIdAndCodeList.value = [];
  for (let i = 0; i < selection.length; i++) {
    const element = selection[i];
    let project = {
      projectId: element.id,
      projectCode: element.code,
    };
    projectIdAndCodeList.value.push(project);
  }

  form.value.projectNameList = selection.map((item) => item.name);
}

function submitFormProject() {
  openProject.value = false;
  form.value.projectList = projectIdAndCodeList.value;
}

function handleQueryProject() {
  queryParamsProject.value.pageNum = 1;
  getListProject();
}

function resetQueryProject() {
  queryParamsProject.value.pageNum = 1;
  queryParamsProject.value.pageSize = 10;
  queryParamsProject.value.name = null;
  queryParamsProject.value.managerId = null;
  getListProject();
}

/** Query list of data sources */
function getList() {
  loading.value = true;
  if (type == 1) {
    queryParams.value.projectId = userStore.projectId;
    queryParams.value.projectCode = userStore.projectCode;
    listDaDatasourceByProjectCode(queryParams.value).then((response) => {
      daDatasourceList.value = response.data.rows;
      total.value = response.data.total;
      loading.value = false;
    });
  } else {
    listDaDatasource(queryParams.value).then((response) => {
      daDatasourceList.value = response.data.rows;
      total.value = response.data.total;
      loading.value = false;
    });
  }
}

// Cancel button
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// Form Reset
function reset() {
  form.value = {
    id: null,
    projectNameList: [],
    projectIdList: [],
    projectList: [],
    datasourceName: null,
    datasourceType: null,
    datasourceConfig: null,
    ip: null,
    port: null,
    listCount: null,
    syncCount: null,
    dataSize: null,
    description: null,
    validFlag: false,
    skipConnectionValidation: false,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
  proxy.resetForm("daDatasourceRef");
}

/** Search button operation */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** Reset button operations */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

// Multiple box selected data
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Sort Trigger Event */
function handleSortChange(column, prop, order) {
  queryParams.value.orderByColumn = column.prop;
  queryParams.value.isAsc = column.order;
  getList();
}

/** Add button operation */
function handleAdd() {
  reset();
  if (type == 1) {
    form.value.isDaOrDpp = true;
    form.value.projectList = [
      {
        projectId: userStore.projectId,
        projectCode: userStore.projectCode,
        dppAssigned: true,
      },
    ];
  } else {
    form.value.isDaOrDpp = false;
    form.value.projectList = [];
  }
  open.value = true;
  title.value = td("dpp.datasource.addDatasource");
}

/** Modify button operation */
let old_password;

function handleUpdate(row, type) {
  reset();
  const _id = row.id || ids.value;
  loading.value = true;
  getDaDatasource(_id)
    .then((response) => {
      form.value = response.data;
      form.value.projectIdList = form.value.projectList.map(
        (item) => item.projectId
      );
      form.value.projectNameList = form.value.projectList.map(
        (item) => item.projectName
      );

      // Disassembly
      if (form.value.datasourceConfig) {
        const config = JSON.parse(form.value.datasourceConfig);
        form.value.username = config.username;
        form.value.password = config.password;
        form.value.dbname = config.dbname;
        form.value.sid = config.sid;
        if (config.keyId) form.value.keyId = config.keyId;
        if (config.keySecret) form.value.keySecret = config.keySecret;
        if (config.bucket) form.value.bucket = config.bucket;
        if (config.endpoint) form.value.endpoint = config.endpoint;
        if (config.domain) form.value.domain = config.domain;
        if (config.config) form.value.config = config.config;
      }
      form.value.projectListOld = form.value.projectIdList;
      queryParamsProject.value.datasourceId = form.value.id;
      open.value = true;
      if (type == 3) {
        title.value = td("dpp.datasource.datasourceDetail");
      } else {
        old_password = form.value.password;
        title.value = td("dpp.datasource.editDatasource");
      }
    })
    .finally(() => {
      loading.value = false; // No matter how successful, it's over.
    });
}

/** Details button operation */
function handleDetail(row) {
  reset();
  const _id = row.id || ids.value;
  getDaDatasource(_id).then((response) => {
    form.value = response.data;
    form.value.projectNameListStr = form.value.projectList
      .map((item) => item.projectName)
      .join(", ");
    if (form.value.datasourceConfig) {
      const config = JSON.parse(form.value.datasourceConfig);
      form.value.username = config.username;
      form.value.password = config.password;
      form.value.dbname = config.dbname;
      form.value.sid = config.sid;
      if (config.keyId) {
        form.value.keyId = config.keyId;
      }
      if (config.keySecret) {
        form.value.keySecret = config.keySecret;
      }
      if (config.bucket) {
        form.value.bucket = config.bucket;
      }
      if (config.endpoint) {
        form.value.endpoint = config.endpoint;
      }
      if (config.domain) {
        form.value.domain = config.domain;
      }
    }
    openDetail.value = true;
    title.value = td("dpp.datasource.datasourceDetail");
  });
}

/** Details button operation */
function handleTestConnection(row) {
  reset();
  const _id = row.id || ids.value;
  testConnectionLoadingMap.value[_id] = true;
  clientsTest(_id, { hideErrorMessage: true })
    .then((response) => {
      console.log(response);
      proxy.$modal.msgSuccess(response.msg);
    })
    .catch(() => {
      proxy.$modal.msgWarning(
        td('da.datasource.connectionTestFailed', '数据连接测试失败，请检查连接信息')
      );
    })
    .finally(() => {
      testConnectionLoadingMap.value[_id] = false;
    });
}
const btnLoading = ref(false);
const testConnectionLoadingMap = ref({});
const statusLoadingMap = ref({});
/** Submit button */
function submitForm() {
  proxy.$refs["daDatasourceRef"].validate((valid) => {
    if (valid) {
      btnLoading.value = true;
      if (form.value.id != null) {
        if (
          old_password !== form.value.password ||
          !isDecrypted(form.value.password)
        ) {
          form.value.password = encrypt(form.value.password);
        }
        form.value.datasourceConfig = JSON.stringify({
          username: form.value.username,
          password: form.value.password,
          dbname: form.value.dbname,
          sid: form.value.sid,
          keyId: form.value.keyId,
          keySecret: form.value.keySecret,
          bucket: form.value.bucket,
          endpoint: form.value.endpoint,
          domain: form.value.domain,
          config: form.value.config,
        });

        let projectListOld = [];
        form.value.projectListOld.forEach((item) => {
          if (!form.value.projectList.includes(item)) {
            projectListOld.push(item);
          }
        });
        form.value.projectListOld = projectListOld;
        updateDaDatasource(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess(td("dpp.datasource.editSuccess"));
            open.value = false;
            getList();
          })
          .finally(() => {
            btnLoading.value = false;
          });
      } else {
        form.value.datasourceConfig = JSON.stringify({
          username: form.value.username,
          password: encrypt(form.value.password),
          dbname: form.value.dbname,
          sid: form.value.sid,
          keyId: form.value.keyId,
          keySecret: form.value.keySecret,
          bucket: form.value.bucket,
          endpoint: form.value.endpoint,
          domain: form.value.domain,
        });
        testDatasourceConnection(form.value)
          .then((response) => response.data === true)
          .catch(() => false)
          .then((isConnected) => {
            if (isConnected) {
              form.value.skipConnectionValidation = false;
              return true;
            }
            return proxy.$modal
              .confirm(
                td(
                  "dpp.datasource.connectionValidationFailedConfirm",
                  "数据源校验未通过，确认继续新增吗？若点击确认，该数据源启用状态将自动置为禁用"
                )
              )
              .then(() => {
                form.value.skipConnectionValidation = true;
                form.value.validFlag = false;
              });
          })
          .then(() => addDaDatasource(form.value))
          .then((response) => {
            proxy.$modal.msgSuccess(td("dpp.datasource.addSuccess"));
            open.value = false;
            getList();
          })
          .finally(() => {
            btnLoading.value = false;
          });
      }
    }
  });
}

/** Remove button operation */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm(td("dpp.datasource.confirmDelete", { ids: _ids }))
    .then(function () {
      return removeDppOrDa(_ids, type);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(td("dpp.datasource.deleteSuccess"));
    })
    .catch(() => {});
}

/** Export button operation */
function handleExport() {
  proxy.download(
    "da/daDatasource/export",
    {
      ...queryParams.value,
    },
    `daDatasource_${new Date().getTime()}.xlsx`
  );
}

/** - - - Import-related operations - - - - **/
/** Import button operation */
function handleImport() {
  upload.title = td("dpp.datasource.datasourceImport");
  upload.open = true;
}

/** Download Template Operation */
function importTemplate() {
  proxy.download(
    "system/user/importTemplate",
    {},
    `daDatasource_template_${new Date().getTime()}.xlsx`
  );
}

/** Submit Upload File */
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
}

/**Uploading and processing files */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
};

/** File upload successfully processed */
const handleFileSuccess = (response, file, fileList) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert(
    "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
      response.msg +
      "</div>",
    td("dpp.datasource.importResult"),
    { dangerouslyUseHTMLString: true }
  );
  getList();
};

/** ---------------------------------**/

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

/** Change Enabled Value */
function handleStatusChange(row) {
  const isEnabling = row.validFlag === true;
  const text =
    isEnabling
        ? td("common.texts.enable")
        : td("common.texts.disable");
  const status = isEnabling ? 1 : 0;
  proxy.$modal
      .confirm(
          td("da.datasource.confirmStatusChange", '', {
            text,
            name: row.datasourceName,
          })
      )
    .then(function () {
      statusLoadingMap.value[row.id] = true;
      return editDatasourceStatus(row.id, status, {
        hideErrorMessage: isEnabling,
      })
        .then(() => {
          if (isDatasourcePageActive) {
            proxy.$modal.msgSuccess(td("da.datasource.statusSuccess", '', { text: text }));
          }
        })
        .catch((error) => {
          if (!isEnabling) {
            return Promise.reject(error);
          }
          if (!isDatasourcePageActive) {
            return Promise.reject(error);
          }
          return ElMessageBox.alert(
            "数据连接启动失败,请查看数据库连接信息",
            "数据连接",
            {
              type: "warning",
              confirmButtonText: td("common.button.confirm"),
              closeOnClickModal: false,
              closeOnPressEscape: false,
              showClose: false,
            }
          ).then(() => Promise.reject(error));
        });
    })
    .catch(function () {
      row.validFlag = !row.validFlag;
    })
    .finally(function () {
      statusLoadingMap.value[row.id] = false;
      if (isDatasourcePageActive) {
        getList();
      }
    });
}

queryParams.value.orderByColumn = defaultSort.value.prop;
queryParams.value.isAsc = defaultSort.value.order;
getList();
getProjectOptions();
</script>
