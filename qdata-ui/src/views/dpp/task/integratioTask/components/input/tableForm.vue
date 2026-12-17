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
      :draggable="true"
      class="medium-dialog"
      :title="form.taskParams.typeName"
      showCancelButton
      :show-close="false"
      destroy-on-close
      :close-on-click-modal="false"
  >
    <el-form
        ref="dpModelRefs"
        :model="form"
        label-width="110px"
        @submit.prevent
        v-loading="loading"
        :disabled="info"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
              label="节点名称"
              prop="name"
              :rules="[
              { required: true, message: '请输入节点名称', trigger: 'change' },
              { pattern: /^(?!\s+$).+$/, message: '节点名称不能全为空格', trigger: 'change' }
            ]"
          >
            <el-input
                v-if="!info"
                v-model="form.name"
                placeholder="请输入节点名称"
                maxlength="50个字符"
            />
            <div v-else class="form-readonly">{{ form.name }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类型" prop="typeName">
            <el-input
                v-if="!info"
                v-model="form.taskParams.typeName"
                placeholder="请输入类型"
                disabled
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.typeName }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述" prop="description">
            <el-input
                v-if="!info"
                v-model="form.description"
                type="textarea"
                maxlength="256个字符"
                show-word-limit
                placeholder="请输入描述"
            />
            <div v-else class="form-readonly textarea">
              {{ form.description || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="连接方式" prop="clmt">
            <el-radio-group
                v-if="!info"
                @change="handleReleaseStateChange"
                v-model="form.taskParams.clmt"
            >
              <template v-for="dict in dpp_connection" :key="dict.value">
                <el-radio :value="dict.value">
                  {{ dict.label }}
                </el-radio>
              </template>
            </el-radio-group>
            <div class="form-readonly" v-else>
              {{
                dpp_connection.find(
                    (item) => item.value == form.taskParams.clmt
                )?.label || "-"
              }}
            </div>
          </el-form-item>
        </el-col>
        <template v-if="form.taskParams.clmt == '1'">
          <el-col :span="12">
            <el-form-item
                label="资产表"
                prop="taskParams.asset_id_cpoy"
                :rules="[
                { required: true, message: '请选择资产表', trigger: 'blur' },
              ]"
            >
              <el-select
                  v-if="!info"
                  v-model="form.taskParams.asset_id_cpoy"
                  filterable
                  @change="handleAssetTableChange"
                  :loading="dppLoading"
              >
                <el-option
                    v-for="item in dppNoPageListList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                />
              </el-select>
              <div class="form-readonly" v-else>
                {{
                  dppNoPageListList.find(
                      (item) => item.id == form.taskParams.asset_id_cpoy
                  )?.name || "-"
                }}
              </div>
            </el-form-item>
          </el-col>
        </template>
      </el-row>
      <!-- -->
      <template
          v-if="form.taskParams.clmt == '0' || form.taskParams.clmt == '2'"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
                label="源数据库连接"
                prop="taskParams.readerDatasource.datasourceId"
                :rules="[
                {
                  required: true,
                  message: '请选择源数据库连接',
                  trigger: 'change',
                },
              ]"
            >
              <DatasourceList
                  v-model="form.taskParams.readerDatasource.datasourceId"
                  placeholder="请选择源数据库连接"
                  @change="handleDatasourceChange"
                  :datasource-type="tableDatasourceTypes"
                  :selectable-datasource-type="dataxSelectableDatasourceTypes"
                  :flag="'dppIntegratioTaskIn' + $attrs.sourceFlag"
                  :project="true"
                  :disabled="info"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
                label="数据连接类型"
                prop="taskParams.readerDatasource.datasourceType"
            >
              <el-input
                  v-if="!info"
                  v-model="form.taskParams.readerDatasource.datasourceType"
                  placeholder="请输入数据连接类型"
                  disabled
              />
              <div class="form-readonly" v-else>
                {{ form.taskParams.readerDatasource.datasourceType || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
                label="数据连接实例"
                prop="taskParams.readerDatasource.dbname"
            >
              <el-input
                  v-if="!info"
                  v-model="form.taskParams.readerDatasource.dbname"
                  placeholder="请输入数据连接实例"
                  disabled
              />
              <div class="form-readonly" v-else>
                {{ form.taskParams.readerDatasource.dbname || "-" }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.taskParams.clmt == '0'">
            <el-form-item
                label="选择表/视图"
                prop="taskParams.asset_id"
                :rules="[
                { required: true, message: '请选择表或视图', trigger: 'change' },
              ]"
            >
              <el-select
                  v-if="!info"
                  v-model="form.taskParams.asset_id"
                  filterable
                  remote
                  :remote-method="remoteSearchTables"
                  :loading="loadingTables"
                  @change="handleChange"
                  @visible-change="handleTableSelectVisible"
                  placeholder="请选择表或视图"
              >
                <el-option
                    v-for="item in TablesByDataSource"
                    :key="`${item.tableType || 'TABLE'}-${item.tableName}`"
                    :label="item.tableName"
                    :value="item.tableName"
                >
                  <div class="object-option">
                    <span class="object-name">{{ item.tableName }}</span>
                    <el-tag
                        :type="item.tableType === 'VIEW' ? 'warning' : 'primary'"
                        size="small"
                    >
                      {{ item.tableType === "VIEW" ? "视图" : "表" }}
                    </el-tag>
                  </div>
                </el-option>
              </el-select>
              <div class="form-readonly" v-else>
                {{ form.taskParams.asset_id }}
                <el-tag
                    v-if="form.taskParams.asset_id"
                    :type="form.taskParams.sourceObjectType === 'VIEW' ? 'warning' : 'primary'"
                    size="small"
                >
                  {{ form.taskParams.sourceObjectType === "VIEW" ? "视图" : "表" }}
                </el-tag>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.taskParams.clmt == '2'">
            <el-form-item>
              <div style="text-align: right; width: 100%">
                <el-button
                    size="small"
                    type="primary"
                    @click="sqlParseFunction"
                    class="sql-parse-btn"
                >SQL解析</el-button
                >
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="form.taskParams.clmt == '2'">
          <el-col :span="24">
            <el-form-item
                label="SQL语句"
                prop="taskParams.querySql"
                :rules="[
                { required: true, message: '请输入SQL语句', trigger: 'blur' },
                { pattern: /^(?!\s+$).+$/, message: 'SQL语句不能全为空格', trigger: 'blur' }
              ]"
            >
              <sql-editor
                  ref="editorRef"
                  :value="form.taskParams.querySql"
                  class="sql-editor"
                  :height="'140px'"
                  @changeTextarea="changeTextarea($event)"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </template>
      <el-row :gutter="20" v-if="form.taskParams.clmt != '2'">
        <el-col :span="12">
          <qt-form-item
              label="读取模式"
              prop="taskParams.readModeType"
              :rules="[
              {
                required: true,
                message: '请选择读取模式',
                trigger: 'change',
              },
            ]"
              :tip="{
              content: `全量：读取表中所有数据，适用于首次同步或全量更新<br/>id增量：基于主键 ID 的增量读取，如 id > last_id<br/>时间范围增：基于时间字段的增量读取，如 create_time > '2025-01-01'<br/>示例：若需每日增量同步，应选“时间范围增”`,
              custom: true,
            }"
          >
            <el-radio-group
                v-if="!info"
                v-model="form.taskParams.readModeType"
                @change="handlereadModeTypeChange"
            >
              <el-radio value="1">全量</el-radio>
              <el-radio value="2">id增量</el-radio>
              <el-radio value="3">时间范围增</el-radio>
            </el-radio-group>
            <div class="form-readonly" v-else>
              {{
                form.taskParams.readModeType == 1
                    ? "全量"
                    : form.taskParams.readModeType == 2
                        ? "id增量"
                        : "时间范围增"
              }}
            </div>
          </qt-form-item>
        </el-col>
      </el-row>
      <template v-if="form.taskParams.readModeType == 2">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
                label="id字段"
                prop="taskParams.idIncrementConfig.incrementColumn"
                :rules="[
                {
                  required: true,
                  message: '请选择id字段',
                  trigger: 'blur',
                },
              ]"
            >
              <el-select
                  v-if="!info"
                  v-model="form.taskParams.idIncrementConfig.incrementColumn"
                  collapse-tags
                  collapse-tags-tooltip
                  filterable
                  placeholder="请选择id字段"
              >
                <el-option
                    v-for="item in idIncrementColumnOptions"
                    :key="item.columnName"
                    :label="item.columnName"
                    :value="item.columnName"
                />
              </el-select>
              <div class="form-readonly" v-else>
                {{ form.taskParams.idIncrementConfig.incrementColumn || "-" }}
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item
                label="开始值"
                prop="taskParams.idIncrementConfig.incrementStart"
                :rules="[
                { required: true, message: '请输入开始值', trigger: 'change' },
                { validator: checkInteger, trigger: 'change' },
              ]"
            >
              <el-input
                  v-if="!info"
                  v-model="form.taskParams.idIncrementConfig.incrementStart"
                  placeholder="请输入开始值"
                  type="number"
              >
              </el-input>
              <div class="form-readonly" v-else>
                {{ form.taskParams.idIncrementConfig.incrementStart || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </template>
      <template v-if="form.taskParams.readModeType == 3">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
                label="时间格式"
                prop="taskParams.dateIncrementConfig.dateFormat"
            >
              <el-select
                  v-if="!info"
                  v-model="form.taskParams.dateIncrementConfig.dateFormat"
                  placeholder="请选择时间格式"
              >
                <el-option
                    v-for="item in dateFormatOptions"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                />
              </el-select>
              <div class="form-readonly" v-else>
                {{
                  dateFormatOptions.find(
                      (item) =>
                          item.value ==
                          form.taskParams.dateIncrementConfig.dateFormat
                  )?.label || "-"
                }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <div class="justify-between mb15">
          <el-row :gutter="15" class="btn-style">
            <el-col :span="1.5">
              <el-button type="primary" plain @click="openDialog()">
                <i class="iconfont-mini icon-xinzeng mr5"></i>新增
              </el-button>
            </el-col>
          </el-row>
        </div>
        <el-table
            stripe
            height="310px"
            v-loading="loadingList"
            :data="form.taskParams.dateIncrementConfig.column"
            style="margin-bottom: 10px"
        >
          <el-table-column
              label="字段名称"
              align="left"
              prop="incrementColumn"
              :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">
              {{ scope.row.incrementColumn || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="运算符" align="left" prop="operator">
            <template #default="scope">
              {{ scope.row.operator || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="基准类型" align="left" prop="type">
            <template #default="scope">
              <span v-if="scope.row.type === 1">固定值</span>
              <span v-else-if="scope.row.type === 3">SQL表达式</span>
              <span v-else>时间范围</span>
            </template>
          </el-table-column>
          <el-table-column label="基准值" align="left" prop="data">
            <template #default="scope">
              {{ scope.row.data || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="游标时间" align="left" prop="data" sortable>
            <template #default="scope">
              {{ scope.row.cursorTime || "-" }}
            </template>
          </el-table-column>
          <el-table-column
              label="操作"
              align="center"
              class-name="small-padding fixed-width"
              fixed="right"
              width="240"
          >
            <template #default="scope">
              <!-- <el-button link type="primary" icon="Edit"
                @click="openDialog({ ...scope.row, index: scope.$index + 1 })">修改</el-button> -->
              <el-button
                  type="danger"
                  link
                  icon="Delete"
                  @click="handleDelete(scope.row)"
              >删除</el-button
              >
            </template>
          </el-table-column>
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
      </template>

      <inputEditModel
          :visible="open"
          title="属性字段编辑"
          @update:visible="open = $event"
          @confirm="handletaskConfig"
          :data="row"
          :ColumnByAssettab="dateIncrementColumnOptions"
          :dateIncrementConfig_dateFormat="
          form.taskParams.dateIncrementConfig.dateFormat
        "
      />
      <el-row :gutter="20" v-if="form.taskParams.clmt != '2'">
        <el-col :span="24">
          <el-form-item
              label="where条件"
              prop="taskParams.where"
              :rules="whereRules"
          >
            <el-input
                v-if="!info"
                v-model="form.taskParams.where"
                type="textarea"
                maxlength="256个字符"
                show-word-limit
                placeholder="例如 id > 10 and id < 1000，请不要以分号;结尾，仅支持单条查询条件表达式，禁止insert/update/delete/drop/alter等语句"
            />
            <div v-else class="form-readonly">{{ form.taskParams.where || "-" }}</div>
          </el-form-item>
        </el-col>
      </el-row>

      <!--读取模式为全量才能做分批读取-->
      <!--分批读取 开始-->
      <div
          v-if="taskType == 'SPARK' && form.taskParams.readModeType == 1"
          class="batch-read-section"
      >
        <div class="batch-read-header">
          <div class="h2-title mb15">分批读取</div>
          <el-form-item
              class="batch-read-switch"
              prop="taskParams.batchFlag"
              label="启用分批读取"
              :rules="[
              {
                required: true,
                message: '请选择分批读取',
                trigger: 'change',
              },
            ]"
          >
            <el-switch
                @change="batchFlagHandleChange"
                v-model="form.taskParams.batchFlag"
                :active-value="'1'"
                :inactive-value="'0'"
            />
          </el-form-item>
        </div>

        <div
            v-if="form.taskParams.batchFlag == '1'"
            class="batch-read-content"
        >
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item
                  label="分批字段"
                  prop="taskParams.batchConfig.column"
                  :rules="[
                  {
                    required: true,
                    message: '请选择分批字段',
                    trigger: 'blur',
                  },
                ]"
              >
                <el-select
                    v-if="!info"
                    v-model="form.taskParams.batchConfig.column"
                    collapse-tags
                    collapse-tags-tooltip
                    filterable
                    placeholder="请选择分批字段"
                >
                  <el-option
                      v-for="item in form.taskParams.batchConfig.batchType == 1
                      ? idIncrementColumnOptions
                      : dateIncrementColumnOptions"
                      :key="item.columnName"
                      :label="item.columnName"
                      :value="item.columnName"
                  />
                </el-select>
                <div class="form-readonly" v-else>
                  {{ form.taskParams.idIncrementConfig.column || "-" }}
                </div>
              </el-form-item>
            </el-col>

            <el-col :span="12">
              <qt-form-item
                  label="分批方式"
                  prop="taskParams.batchConfig.batchType"
                  :rules="[
                  {
                    required: true,
                    message: '请选择分批方式',
                    trigger: 'change',
                  },
                ]"
              >
                <el-radio-group
                    v-if="!info"
                    v-model="form.taskParams.batchConfig.batchType"
                    @change="handleBatchTypeChange"
                >
                  <el-radio value="1">按ID分批</el-radio>
                  <el-radio value="2">按时间分批</el-radio>
                </el-radio-group>
                <div class="form-readonly" v-else>
                  {{
                    form.taskParams.readModeType == 1
                        ? "全量"
                        : form.taskParams.readModeType == 2
                            ? "id增量"
                            : "时间范围增"
                  }}
                </div>
              </qt-form-item>
            </el-col>
          </el-row>

          <!--id类型开始-->
          <template v-if="form.taskParams.batchConfig.batchType == 1">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item
                    label="起始ID值"
                    prop="taskParams.batchConfig.startValue"
                    :rules="[
                    { required: true, message: '请输入起始ID值', trigger: 'change' },
                    { validator: checkInteger, trigger: 'change' },
                    { validator: validateBatchRange, trigger: 'change' },
                  ]"
                >
                  <el-input
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.startValue"
                      placeholder="请输入开始值"
                      type="number"
                      @change="validateBatchRangeFields"
                  />
                  <div class="form-readonly" v-else>
                    {{ form.taskParams.batchConfig.startValue || "-" }}
                  </div>
                </el-form-item>
              </el-col>

              <el-col :span="12">
                <el-form-item
                    label="结束ID值"
                    prop="taskParams.batchConfig.endValue"
                    :rules="[
                    { validator: checkInteger, trigger: 'change' },
                    { validator: validateBatchRange, trigger: 'change' },
                  ]"
                >
                  <el-input
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.endValue"
                      placeholder="请输入结束值"
                      type="number"
                      @change="validateBatchRangeFields"
                  />
                  <div class="form-readonly" v-else>
                    {{ form.taskParams.batchConfig.endValue || "-" }}
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item
                    label="每批ID跨度"
                    prop="taskParams.batchConfig.stepSize"
                    :rules="[
                    { required: true, message: '请输入每批ID跨度', trigger: 'change' },
                    { validator: checkPositiveInteger, trigger: 'change' },
                  ]"
                >
                  <el-input
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.stepSize"
                      placeholder="请输入ID步长"
                      type="number"
                  />
                  <div class="form-readonly" v-else>
                    {{ form.taskParams.batchConfig.stepSize || "-" }}
                  </div>
                </el-form-item>
              </el-col>

              <el-col :span="12">
                <el-form-item
                    label="最大重试次数"
                    prop="taskParams.batchConfig.failRetryTimes"
                    :rules="[
                    { required: true, message: '请输入最大重试次数', trigger: 'change' },
                    { validator: checkNonNegativeInteger, trigger: 'change' },
                  ]"
                >
                  <el-input
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.failRetryTimes"
                      placeholder="请输入最大重试次数"
                      type="number"
                  />
                  <div class="form-readonly" v-else>
                    {{ form.taskParams.batchConfig.failRetryTimes || "-" }}
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item
                    label="读取重试间隔"
                    prop="taskParams.batchConfig.failRetryInterval"
                    :rules="[
                    { required: true, message: '请输入读取重试间隔', trigger: 'change' },
                    { validator: checkNonNegativeInteger, trigger: 'change' },
                  ]"
                >
                  <el-input
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.failRetryInterval"
                      placeholder="请输入读取重试间隔"
                      type="number"
                  >
                    <template #append>秒</template>
                  </el-input>
                  <div class="form-readonly" v-else>
                    {{ form.taskParams.batchConfig.failRetryInterval || "-" }}
                  </div>
                </el-form-item>
              </el-col>
            </el-row>
          </template>
          <!--id类型结束-->

          <!--时间类型开始-->
          <template v-if="form.taskParams.batchConfig.batchType == 2">
            <el-row :gutter="20">
              <el-col :span="12">
                <qt-form-item
                    label="时间单位"
                    prop="taskParams.batchConfig.stepType"
                    :rules="[
                    {
                      required: true,
                      message: '请选择时间单位',
                      trigger: 'change',
                    },
                  ]"
                >
                  <el-radio-group
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.stepType"
                  >
                    <el-radio value="1">时</el-radio>
                    <el-radio value="2">分</el-radio>
                    <el-radio value="3">秒</el-radio>
                  </el-radio-group>
                  <div class="form-readonly" v-else>
                    {{
                      form.taskParams.batchConfig.stepType == 1
                          ? "时"
                          : form.taskParams.batchConfig.stepType == 2
                              ? "分"
                              : "秒"
                    }}
                  </div>
                </qt-form-item>
              </el-col>

              <el-col :span="12">
                <el-form-item
                    label="每批时间跨度"
                    prop="taskParams.batchConfig.stepSize"
                    :rules="[
                    { required: true, message: '请输入每批时间跨度', trigger: 'change' },
                    { validator: checkPositiveInteger, trigger: 'change' },
                  ]"
                >
                  <el-input
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.stepSize"
                      placeholder="请输入步长"
                      type="number"
                  >
                    <template #append>
                      {{
                        form.taskParams.batchConfig.stepType == 1
                            ? "时"
                            : form.taskParams.batchConfig.stepType == 2
                                ? "分"
                                : "秒"
                      }}
                    </template>
                  </el-input>
                  <div class="form-readonly" v-else>
                    {{ form.taskParams.batchConfig.stepSize || "-" }}
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item
                    label="起始时间"
                    prop="taskParams.batchConfig.startValue"
                    :rules="[
                    { required: true, message: '请选择起始时间', trigger: 'change' },
                    { validator: validateBatchRange, trigger: 'change' },
                  ]"
                >
                  <el-date-picker
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.startValue"
                      type="datetime"
                      value-format="YYYY-MM-DD HH:mm:ss"
                      format="YYYY-MM-DD HH:mm:ss"
                      placeholder="请选择开始时间"
                      clearable
                      @change="validateBatchRangeFields"
                  />
                  <div class="form-readonly" v-else>
                    {{ form.taskParams.batchConfig.startValue || "-" }}
                  </div>
                </el-form-item>
              </el-col>

              <el-col :span="12">
                <el-form-item
                    label="结束时间"
                    prop="taskParams.batchConfig.endValue"
                    :rules="[
                    { validator: validateBatchRange, trigger: 'change' },
                  ]"
                >
                  <el-date-picker
                      v-if="!info"
                      v-model="form.taskParams.batchConfig.endValue"
                      type="datetime"
                      value-format="YYYY-MM-DD HH:mm:ss"
                      format="YYYY-MM-DD HH:mm:ss"
                      placeholder="请选择结束时间"
                      clearable
                      @change="validateBatchRangeFields"
                  />
                  <div class="form-readonly" v-else>
                    {{ form.taskParams.batchConfig.endValue || "-" }}
                  </div>
                </el-form-item>
              </el-col>
            </el-row>
          </template>
          <!--时间类型结束-->

          <el-row
              v-if="form.taskParams.batchConfig.batchType == 2"
              :gutter="20"
          >
            <el-col :span="12">
              <el-form-item
                  label="最大重试次数"
                  prop="taskParams.batchConfig.failRetryTimes"
                  :rules="[
                  { required: true, message: '请输入最大重试次数', trigger: 'change' },
                  { validator: checkNonNegativeInteger, trigger: 'change' },
                ]"
              >
                <el-input
                    v-if="!info"
                    v-model="form.taskParams.batchConfig.failRetryTimes"
                    placeholder="请输入最大重试次数"
                    type="number"
                />
                <div class="form-readonly" v-else>
                  {{ form.taskParams.batchConfig.failRetryTimes || "-" }}
                </div>
              </el-form-item>
            </el-col>

            <el-col :span="12">
              <el-form-item
                  label="读取重试间隔"
                  prop="taskParams.batchConfig.failRetryInterval"
                  :rules="[
                  { required: true, message: '请输入读取重试间隔', trigger: 'change' },
                  { validator: checkNonNegativeInteger, trigger: 'change' },
                ]"
              >
                <el-input
                    v-if="!info"
                    v-model="form.taskParams.batchConfig.failRetryInterval"
                    placeholder="请输入读取重试间隔"
                    type="number"
                >
                  <template #append>秒</template>
                </el-input>
                <div class="form-readonly" v-else>
                  {{ form.taskParams.batchConfig.failRetryInterval || "-" }}
                </div>
              </el-form-item>
            </el-col>
          </el-row>
        </div>
      </div>
      <!--分批读取 结束-->

      <div class="h2-title mb15">属性字段</div>
      <el-table
          stripe
          height="310px"
          v-loading="loadingList"
          :data="ColumnByAssettab"
      >
        <el-table-column label="序号"   type="id" width="80" align="left" >
          <template #default="scope">
            <span>{{ scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column
            label="英文名称"
            align="left"
            prop="columnName"
            :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.columnName || "-" }}
          </template>
        </el-table-column>
        <el-table-column
            label="中文名称"
            align="left"
            prop="columnComment"
            :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.columnComment || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="字段类型" align="left" prop="columnType">
          <template #default="scope">
            {{ scope.row.columnType || "-" }}
          </template>
        </el-table-column>
        <el-table-column
            label="是否主键"
            align="left"
            prop="pkFlag"
            v-if="form?.taskParams.type == '1'"
        >
          <template #default="scope">
            <el-switch
                v-model="scope.row.pkFlag"
                :active-value="'1'"
                :inactive-value="'0'"
                disabled
            />
          </template>
        </el-table-column>
        <el-table-column
            label="字段长度"
            align="left"
            prop="columnLength"
            v-if="form?.taskParams.type == '1'"
            sortable
        >
          <template #default="scope">
            {{ scope.row.columnLength || "-" }}
          </template>
        </el-table-column>
        <el-table-column
            label="小数精度"
            align="left"
            prop="columnScale"
            v-if="form?.taskParams.type == '1'"
            sortable
        >
          <template #default="scope">
            {{ scope.row.columnScale || "-" }}
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table>
    </el-form>
    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button type="primary" @click="saveData" v-if="!info" :loading="loading"
        >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>
<script setup>
import DatasourceList from "@/components/QtDatasource/List.vue";
import inputEditModel from "./inputColumnEdit.vue";
import SqlEditor from "@/components/QtSqlEditor/index1.vue";
import {
  getTablesByDataSourceId,
  getColumnByAssetId,
  getNodeUniqueKey,
} from "@/api/dpp/task/index.js";
import {
  getDaDatasource,
  sqlParse,
} from "@/api/da/dataSource/dataSource.js";
import { listDppAsset } from "@/api/da/asset/asset.js";
const { proxy } = getCurrentInstance();
import useUserStore from "@/store/system/user.js";
import {verifyEtlComponent} from "../../../../../../api/dpp/componentVerify/componentVerify.js";
import {
  DATAX_DATASOURCE_TYPES,
  DATAX_SELECTABLE_DATASOURCE_TYPES,
  DEFAULT_TABLE_DATASOURCE_TYPES,
} from "@/components/QtDatasource/dataxConfig.js";
const userStore = useUserStore();
const { dpp_connection } = proxy.useDict("dpp_connection");
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  taskType: { type: String, default: "SPARK" },
});

const tableDatasourceTypes = computed(() =>
    props.taskType === "DATAX"
        ? DATAX_DATASOURCE_TYPES
        : DEFAULT_TABLE_DATASOURCE_TYPES
);
const dataxSelectableDatasourceTypes = computed(() =>
    props.taskType === "DATAX" ? DATAX_SELECTABLE_DATASOURCE_TYPES : ""
);

const emit = defineEmits(["update", "confirm"]);
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});

// variable definition
let loading = ref(false);
let loadingList = ref(false);
let TablesByDataSource = ref([]);
let ColumnByAssettab = ref([]);
let dpModelRefs = ref();
let form = ref({});
const tableFields = ref([]); // Source form
const getColumnType = (column) => String(column?.columnType || column?.dataType || "").toLowerCase();
const idIncrementColumnOptions = computed(() => {
  return ColumnByAssettab.value.filter((column) => {
    const type = getColumnType(column);
    return /(^|[^a-z])(tinyint|smallint|mediumint|int|integer|bigint|long|number|numeric|decimal)([^a-z]|$)/i.test(type);
  });
});
const dateIncrementColumnOptions = computed(() => {
  return ColumnByAssettab.value.filter((column) => {
    const type = getColumnType(column);
    return /(date|datetime|timestamp|time)/i.test(type);
  });
});
const clearInvalidIncrementColumn = () => {
  const incrementColumn = form.value?.taskParams?.idIncrementConfig?.incrementColumn;
  if (
      incrementColumn &&
      !idIncrementColumnOptions.value.some((item) => item.columnName === incrementColumn)
  ) {
    form.value.taskParams.idIncrementConfig.incrementColumn = null;
  }
};
// Modify the time range to increase
const open = ref(false);
let row = ref({});
const openDialog = (obj) => {
  row.value = obj;
  open.value = true;
};
const dateFormatOptions = [
  { label: "yyyy-MM-dd", value: "yyyy-MM-dd" },
  { label: "yyyy-MM-dd HH:mm:ss", value: "yyyy-MM-dd HH:mm:ss" },
];

const handlereadModeTypeChange = (val) => {
  form.value.taskParams.idIncrementConfig = {
    incrementColumn: "", // Increment field
    incrementStart: "", // start value
  };
  form.value.taskParams.dateIncrementConfig = {
    logic: "and",
    dateFormat: "yyyy-MM-dd",
    column: [],
  };
  if (val == 2) {
    clearInvalidIncrementColumn();
  }
};

const checkInteger = (rule, value, callback) => {
  if (value === "" || value === null || value === undefined) {
    callback();
    return;
  }
  const numValue = Number(value);
  if (isNaN(numValue)) {
    callback(new Error("请输入有效的数字"));
    return;
  }
  if (!Number.isInteger(numValue)) {
    callback(new Error("开始值必须为整数"));
    return;
  }

  callback();
};

const checkPositiveInteger = (rule, value, callback) => {
  checkInteger(rule, value, (error) => {
    if (error) {
      callback(error);
      return;
    }
    if (Number(value) <= 0) {
      callback(new Error("请输入大于0的整数"));
      return;
    }
    callback();
  });
};

const checkNonNegativeInteger = (rule, value, callback) => {
  checkInteger(rule, value, (error) => {
    if (error) {
      callback(error);
      return;
    }
    if (Number(value) < 0) {
      callback(new Error("请输入大于等于0的整数"));
      return;
    }
    callback();
  });
};

const validateBatchRange = (rule, value, callback) => {
  const batchConfig = form.value?.taskParams?.batchConfig;
  const startValue = batchConfig?.startValue;
  const endValue = batchConfig?.endValue;
  const isEmpty = (item) => item === "" || item === null || item === undefined;

  if (isEmpty(startValue) || isEmpty(endValue)) {
    callback();
    return;
  }

  if (batchConfig.batchType == "1") {
    if (Number(startValue) >= Number(endValue)) {
      callback(new Error("起始ID值必须小于结束ID值"));
      return;
    }
  } else {
    const startTime = new Date(String(startValue).replace(" ", "T")).getTime();
    const endTime = new Date(String(endValue).replace(" ", "T")).getTime();
    if (startTime >= endTime) {
      callback(new Error("起始时间必须早于结束时间"));
      return;
    }
  }

  callback();
};

const validateBatchRangeFields = () => {
  dpModelRefs.value
      ?.validateField([
        "taskParams.batchConfig.startValue",
        "taskParams.batchConfig.endValue",
      ])
      .catch(() => undefined);
};

// where条件自定义校验
const validateWhereSql = (rule, value, callback) => {
  if (!value || value.trim() === "") {
    // 允许为空，不拦截
    return callback();
  }
  const sqlStr = value.trim().toLowerCase();

  // where 仅接受条件表达式，避免把完整查询拼成 WHERE (SELECT ...) 后交给数据库。
  if (/^(select|with|where)\b/i.test(sqlStr)) {
    return callback(
        new Error("where条件只能填写过滤表达式，例如 id > 10，请勿填写SELECT或WHERE关键字")
    );
  }

  // 1. 禁止分号（多条SQL阻断）
  if (sqlStr.includes(";")) {
    return callback(new Error("where条件禁止使用分号，不支持多条SQL语句"));
  }

  // 2. 禁止DML/DDL关键字（增删改、建表删表、修改结构）
  const forbidKeywords = [
    "insert", "update", "delete", "drop", "alter", "truncate",
    "create", "rename", "grant", "revoke", "merge", "replace"
  ];
  const regForbid = new RegExp(`(^|\\W)(${forbidKeywords.join("|")})(\\W|$)`);
  if (regForbid.test(sqlStr)) {
    return callback(new Error("where条件仅支持过滤表达式，禁止DDL/DML操作语句"));
  }

  callback();
};

// where表单校验规则
const whereRules = ref([
  { validator: validateWhereSql, trigger: ["blur", "change"] }
]);
// 获取数据源列表
let loadingTables = ref(false);
// Get table list
const getTablesByDatasourceId = async (id) => {
  TablesByDataSource.value = await fetchData(
      getTablesByDataSourceId,
      { datasourceId: id, includeView: true },
      loadingTables
  );
};
// Get column data
const getColumnByAssetIdList = async (id, data) => {
  ColumnByAssettab.value = await fetchData(
      getColumnByAssetId,
      {
        withRule: 2,
        id: form.value.taskParams.readerDatasource.datasourceId,
        tableName: form.value.taskParams.asset_id,
      },
      loadingList
  );
  form.value.taskParams.dateIncrementConfig.column = [];
  form.value.taskParams.idIncrementConfig.incrementColumn = null;
  form.value.taskParams.inputFields = ColumnByAssettab.value;
  clearInvalidIncrementColumn();
};
// General functions for obtaining data
const fetchData = async (requestFn, params, loadingState) => {
  try {
    loadingState.value = true;
    const response = await requestFn(params);
    return response.data;
  } finally {
    loadingState.value = false;
  }
};

// Handle data source changes
const resetAndFetchTables = async (selectedDatasource) => {
  TablesByDataSource.value = [];
  ColumnByAssettab.value = [];
  let { datasourceType, datasourceConfig, ip, port, id } = selectedDatasource;
  let code = JSON.parse(datasourceConfig);
  form.value.taskParams.readerDatasource = {
    datasourceType,
    datasourceConfig,
    ip,
    port,
    dbname: code.dbname,
    datasource_id: id,
    datasourceId: id,
  };
  form.value.taskParams.asset_id = "";
  form.value.taskParams.table_name = "";
  form.value.taskParams.sourceObjectType = "TABLE";
  form.value.taskParams.dateIncrementConfig.column = [];
  form.value.taskParams.idIncrementConfig.incrementColumn = null;

  await getTablesByDatasourceId(id);
};

// Handle data source changes
const handleDatasourceChange = (value, selectedDatasource) => {
  if (selectedDatasource) {
    resetAndFetchTables(selectedDatasource);
  }
};

// Handle table changes
const setTableName = (selectedDatasource) => {
  form.value.taskParams.table_name = selectedDatasource.tableName;
  form.value.taskParams.sourceObjectType = selectedDatasource.tableType || "TABLE";
};
const handletaskConfig = (obj) => {
  if (row.value?.index) {
    form.value.taskParams.dateIncrementConfig.column[row.value.index - 1] = {
      ...form.value.taskParams.dateIncrementConfig.column[row.value.index - 1],
      ...obj,
    };
  } else {
    form.value.taskParams.dateIncrementConfig.column.push({ ...obj });
  }
};
const handleChange = (value) => {
  const selectedDatasource = TablesByDataSource.value.find(
      (item) => item.tableName == value
  );
  if (selectedDatasource) {
    setTableName(selectedDatasource);
    ColumnByAssettab.value = [];
    getColumnByAssetIdList(selectedDatasource.id, selectedDatasource);
  }
};
const remoteSearchTables = async (query) => {
  const dsId = form.value?.taskParams?.readerDatasource?.datasourceId;
  if (!dsId) {
    TablesByDataSource.value = [];
    return;
  }
  TablesByDataSource.value = await fetchData(
      getTablesByDataSourceId,
      { datasourceId: dsId, tableName: query, includeView: true },
      loadingTables
  );
};
const handleTableSelectVisible = (visible) => {
  if (visible) {
    remoteSearchTables("");
  }
};
let dppNoPageListList = ref([]);
const dppLoading = ref(false);
const getdppNoPageListList = async (id) => {
  dppLoading.value = true;
  listDppAsset({
    pageNum: 1,
    pageSize: 9999,
    projectCode: userStore.projectCode,
    projectId: userStore.projectId,
    params: {
      sourceType: [0, 1],
    },
    orderByColumn: "create_time",
    isAsc: "desc",
  })
      .then((response) => {
        dppNoPageListList.value = response.data.rows;
        loading.value = false;
      })
      .finally(() => {
        dppLoading.value = false;
      });
};

// Connection mode switch
const handleReleaseStateChange = (value) => {
  if (value == 1) {
    getdppNoPageListList();
    form.value.taskParams.asset_id_cpoy = "";
  } else {
  }
  form.value.taskParams.asset_id = "";
  form.value.taskParams.table_name = "";
  form.value.taskParams.sourceObjectType = "TABLE";
  form.value.taskParams.querySql = "";
  // 切换连接方式后旧 where 已不再对应新的数据源，必须同步清空，避免在
  // 自定义 SQL 模式中形成 querySql 与 where 重复的历史脏配置。
  form.value.taskParams.where = "";
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  form.value.taskParams.readerDatasource = {};
  form.value.taskParams.dateIncrementConfig.column = [];
  form.value.taskParams.idIncrementConfig.incrementColumn = null;
  form.value.taskParams.readModeType = 1;
};
const handleDelete = (row) => {
  ElMessageBox.confirm("确定要删除这条数据吗?", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
      .then(() => {
        // Delete operation
        const index =
            form.value.taskParams.dateIncrementConfig.column.indexOf(row);
        if (index !== -1) {
          form.value.taskParams.dateIncrementConfig.column.splice(index, 1);
        }
        ElMessage.success("删除成功");
      })
      .catch(() => {
        ElMessage.info("取消删除");
      });
};
const handleAssetTableChange = (value) => {
  // Find the corresponding selected item
  const selectedItem = dppNoPageListList.value.find((item) => item.id == value);

  form.value.taskParams.asset_id = selectedItem.tableName;
  form.value.taskParams.table_name = selectedItem.tableName;
  form.value.taskParams.sourceObjectType = "TABLE";

  // Call API to obtain data source information
  getDaDatasource(selectedItem.datasourceId).then((response) => {
    let { datasourceType, datasourceConfig, ip, port, id } = response.data;
    let code = JSON.parse(datasourceConfig);
    // Update readerDatasource
    form.value.taskParams.readerDatasource = {
      datasourceType,
      datasourceConfig,
      ip,
      port,
      dbname: code.dbname,
      datasource_id: id,
      datasourceId: id,
    };
    // setTableName(response.data);
    // Get column data
    ColumnByAssettab.value = [];
    getColumnByAssetIdList(id, value);
  });
};

const off = () => {
  proxy.resetForm("dpModelRefs");
  // Clear table field data
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
};
// save data
const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    // Asynchronous validation form
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    if (
        form.value?.taskParams.type == "1" &&
        (!ColumnByAssettab.value || ColumnByAssettab.value.length == 0)
    ) {
      return proxy.$message.warning("校验未通过，请选择属性字段");
    }

    if (
        form.value?.taskParams.readModeType == "3" &&
        (form.value.taskParams.dateIncrementConfig.column.length == 0)
    ) {
      return proxy.$message.warning("校验未通过，请选择时间字段");
    }
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    // If there is no code, call the interface to get the unique code
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      loading.value = false;
      form.value.code = response.data;
    }
    const taskParams = form.value?.taskParams;
    (taskParams.tableFields = ColumnByAssettab.value.map((item) => {
      return {
        ...item,
        code: form.value.code,
      };
    })),
        (taskParams.columnsList = ColumnByAssettab.value.map(
            ({ columnName, columnType }) => ({
              colName: columnName,
              dataType: columnType,
            })
        ));
    taskParams.columns = taskParams.tableFields.map(
        ({ columnName }) => columnName
    );
    taskParams.inputFields = form.value.taskParams.inputFields;
    console.log("🚀 ~ saveData ~ askParams.inputFields:", form.value);

    emit("confirm", form.value);
  } catch (error) {
    console.error("保存数据失败:", error);
    loading.value = false;
  } finally {
    loading.value = false;
  }
};
const closeDialog = () => {
  off();
  // Close dialog
  emit("update", false);
};

// Listen for property changes
function deepCopy(data) {
  if (data === undefined || data === null) {
    return {}; // Or return a default value
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {}; // Or return a default value
  }
}
function sqlParseFunction() {
  ColumnByAssettab.value = [];
  loadingList.value = true;
  sqlParse({
    sourceId: form.value.taskParams.readerDatasource.datasourceId,
    sql: form.value.taskParams.querySql,
  }).then((res) => {
    ColumnByAssettab.value = res.data;
    form.value.taskParams.inputFields = res.data;
    loadingList.value = false;
  });
}
function changeTextarea(val) {
  form.value.taskParams.querySql = val;
}

// 分批读取配置的默认值，参考 dateIncrementConfig 的 defaultDateIncrementConfig 处理方式
const defaultBatchConfig = () => ({
  batchType: "1",
  column: null,
  stepSize: null,
  startValue: null,
  endValue: null,
  stepType: "1",
  failRetryTimes: 3,
  failRetryInterval: 60,
});

// 分批读取参数兜底初始化：修改回显时保证 batchFlag/batchConfig 结构完整，避免旧数据字段缺失导致报错
const normalizeBatchParams = (taskParams) => {
  if (!taskParams) return;
  taskParams.batchFlag = taskParams.batchFlag ?? "0";
  taskParams.batchConfig = {
    ...defaultBatchConfig(),
    ...(taskParams.batchConfig || {}),
  };
};

// 启用分批读取开关切换：重置分批配置为默认值
function batchFlagHandleChange() {
  form.value.taskParams.batchConfig = defaultBatchConfig();
  handleBatchTypeChange(form.value.taskParams.batchConfig.batchType);
}

// 分批类型切换：重置分批字段、步长及起止值
function handleBatchTypeChange(val) {
  form.value.taskParams.batchConfig.column = null;
  if (val == "1") {
    form.value.taskParams.batchConfig.stepSize = 10000;
    form.value.taskParams.batchConfig.startValue = 1;
  } else {
    form.value.taskParams.batchConfig.stepSize = 1;
    form.value.taskParams.batchConfig.stepType = "1";
    form.value.taskParams.batchConfig.startValue = null;
  }
  form.value.taskParams.batchConfig.endValue = null;
}

// Listen for property changes
watchEffect(() => {
  if (props.visible) {
    // data source
    if (props.currentNode.data.taskParams.clmt == 1) {
      getdppNoPageListList();
    } else {
    }
    // 先深拷贝为普通对象，在其上完成分批参数兜底，再赋值给响应式 form
    // 避免 watchEffect 追踪到 batchFlag/batchConfig 等深层响应式属性，导致开关切换时回显逻辑重跑、开关被重置
    const data = deepCopy(props.currentNode.data);
    normalizeBatchParams(data?.taskParams);
    form.value = data;
    ColumnByAssettab.value =
        deepCopy(props.currentNode.data.taskParams.tableFields) || [];
  } else {
    off();
  }
});
if (props.currentNode?.data?.taskParams?.readerDatasource?.datasourceId) {
  getTablesByDatasourceId(
      props.currentNode.data.taskParams.readerDatasource.datasourceId
  );
}
</script>
<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}

.object-option {
  display: grid;
  grid-template-columns: minmax(140px, 1fr) auto;
  align-items: center;
  gap: var(--qt-space-3);
}

.object-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.batch-read-section {
  margin: 0;
}

.batch-read-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.batch-read-switch {
  margin-bottom: 0;
  transform: translateY(8px);
}

.batch-read-content {
  :deep(.el-date-editor.el-input) {
    width: 100%;
  }
}
</style>
