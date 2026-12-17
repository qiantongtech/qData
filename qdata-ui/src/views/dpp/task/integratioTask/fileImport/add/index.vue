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
    <div class="custom-card">
      <qt-steps :steps="editorSteps" :active-step="step" />
    </div>
    <div class="pagecont-top" >
      <div class="infotop">
        <div class="main">
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="170px"
          >
            <template v-if="step === 0">
              <div class="base-info">
                <div class="h2-titles mb15">基础信息</div>
                <el-row :gutter="20">
                  <el-col :span="11"
                    ><el-form-item label="任务名称" prop="name" tip=""
                      ><el-input
                        v-model="form.name"
                        maxlength="80个字符"
                        placeholder="建议格式：业务域_文件入库_目标表名" /></el-form-item
                  ></el-col>
                  <el-col :span="2"></el-col>
                  <el-col :span="11"
                    ><el-form-item label="责任人" prop="personCharge"
                      ><el-tree-select
                        filterable
                        v-model="form.personCharge"
                        :data="userList"
                        :props="{
                          value: 'userId',
                          label: 'nickName',
                          children: 'children',
                        }"
                        value-key="userId"
                        placeholder="请选择责任人"
                        check-strictly
                        @change="handleContactChange" /></el-form-item
                  ></el-col>
                </el-row>
                <el-row :gutter="20">
                  <el-col :span="11"
                    ><el-form-item label="责任人电话" prop="contactNumber"
                      ><el-input
                        v-model="form.contactNumber"
                        placeholder="请输入责任人电话"
                        disabled /></el-form-item
                  ></el-col>
                  <el-col :span="2"></el-col>
                  <el-col :span="11"
                    ><el-form-item label="任务状态" prop="releaseState"
                      ><el-radio-group
                        v-model="form.releaseState"
                        class="el-form-input-width"
                        ><el-radio
                          v-for="item in statusOptions"
                          :key="item.value"
                          :label="item.value"
                          :disabled="!form.id && item.value == 1"
                          >{{ item.label }}</el-radio
                        ></el-radio-group
                      ></el-form-item
                    ></el-col
                  >
                </el-row>
                <el-row :gutter="20"
                  ><el-col :span="24"
                    ><el-form-item label="描述" prop="description"
                      ><el-input
                        v-model="form.description"
                        type="textarea"
                        maxlength="256字符"
                        show-word-limit
                        placeholder="请输入描述"
                        resize="none" /></el-form-item></el-col
                ></el-row>
                <el-row :gutter="20"
                  ><el-col :span="24"
                    ><el-form-item label="备注" prop="remark"
                      ><el-input
                        v-model="form.remark"
                        type="textarea"
                       maxlength="256字符"
                        show-word-limit
                        placeholder="请输入备注"
                        resize="none" /></el-form-item></el-col
                ></el-row>
              </div>
            </template>

            <template v-else-if="step === 1">
              <div class="base-info">
                <div class="flex-items-center mb15">
                  <div class="h2-titles ">上传文件</div>
                  <div class="asset-hint">
                    请选择系统文件或从本地上传文件，完成文件解析后进入结构确认。
                  </div>
                </div>
                <div class="mb15 btn-style">
                  <el-row :gutter="10">
                    <el-col :span="1.5">
                      <el-button type="primary" plain @click="openHdfsPicker"
                        >选择系统文件</el-button
                      >
                    </el-col>
                    <el-col :span="1.5">
                      <el-button type="primary" plain @click="openLocalUploadDialog"
                        >本地上传</el-button
                      >
                    </el-col>
                    <el-col :span="1.5">
                      <el-button
                        type="danger"
                        plain
                        :disabled="uploadSelection.length === 0"
                        @click="removeSelectedFiles"
                        >批量删除</el-button
                      >
                    </el-col>
                  </el-row>
                </div>
                  <!-- <QtGuideTipPanel
                    type="hint"
                    title="支持 CSV、XLS、XLSX，单个文件最大 500MB。上传后将存储在 HDFS，执行时不再依赖本地文件。"
                  /> -->
                <el-table
                  :data="form.files"
                  stripe
                  class="mt10"
                  @selection-change="uploadSelection = $event"
                >
                  <el-table-column type="selection" width="55" />
                  <el-table-column type="index" label="编号" width="70"  />
                  <el-table-column
                    prop="name"
                    label="文件名称"
                    min-width="200"
                    show-overflow-tooltip
                  />
                  <el-table-column label="文件类型" width="120"
                    ><template #default="{ row }"
                      ><el-tag type="info">{{
                        row.type
                      }}</el-tag></template
                    ></el-table-column
                  >
                  <el-table-column label="文件来源" width="120"
                    ><template #default="{ row }">{{
                      row.source || "本地上传"
                    }}</template></el-table-column
                  >
                  <el-table-column
                    prop="sourcePath"
                    label="所在路径"
                    min-width="200"
                    show-overflow-tooltip
                    ><template #default="{ row }">{{
                      row.sourcePath || "-"
                    }}</template></el-table-column
                  >
                  <el-table-column label="文件大小" width="120"
                    ><template #default="{ row }">{{
                      displayFileSize(row.size)
                    }}</template></el-table-column
                  >
                  <el-table-column label="解析状态" width="120"
                    ><template #default="{ row }"
                      ><qt-dict-tag
                        :options="parseStatusOptions"
                        :value="row.status || '待解析'"
                      /></template
                    ></el-table-column
                  >
                  <el-table-column label="操作" width="90"
                    ><template #default="{ $index }"
                      ><el-button link type="danger" @click="removeFile($index)"
                        >删除</el-button
                      ></template
                    ></el-table-column
                  >
                  <template #empty>
                    <div class="emptyBg">
                      <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                      <p>暂无记录</p>
                    </div>
                  </template>
                </el-table>
                <el-empty v-if="!form.files.length" description="暂无数据" />
              </div>
              <el-dialog
                v-model="hdfsPickerVisible"
                title="选择系统文件"
                 width="80%"
                destroy-on-close
                :append-to="$refs['app-container']"
              >
                <!-- <QtGuideTipPanel
                  type="hint"
                  title="先选择数据连接，再从左侧目录中定位文件。右侧会展示可选文件列表；已添加到当前任务中的文件会标记为“已添加”，不可重复选择。"
                  class="mb15"
                /> -->
                <div class="hdfs-picker-header">
                  <el-form label-width="110px">
                    <el-form-item label="数据资源连接" required class="datasource-form-item">
                      <DatasourceList
                        class="datasource-list-select"
                        v-model="hdfsDatasourceId"
                        :data="hdfsDatasources"
                        datasource-type="HDFS"
                        placeholder="请选择数据资源连接"
                        :params="{ allowOperate: 0 }"
                        @change="handleHdfsDatasourceChange"
                      />
                    </el-form-item>
                  </el-form>
                  <div class="search-bar hdfs-search-bar">
                    <el-input
                      v-model="hdfsPickerFileKeyword"
                      clearable
                      placeholder="请输入文件名称"
                      class="content-search-input"
                      @keyup.enter="searchHdfsPickerFiles"
                      @clear="searchHdfsPickerFiles"
                      ><template #prefix
                        ><el-icon><Search /></el-icon></template
                    ></el-input>
                  </div>
                </div>
                <div
                  v-loading="hdfsPickerLoading"
                  class="module-body technical-info hdfs-picker-container"
                >
                  <div class="column-box hdfs-picker-left-box">
                    <div class="box-title">文件目录</div>
                    <div class="box-content">
                      <FileResourceTree
                        v-if="hdfsDatasourceId"
                        :datasource-id="hdfsDatasourceId"
                        :current-path="hdfsPickerPath"
                        v-model:leftWidth="hdfsPickerLeftWidth"
                        @path-change="handleHdfsPathChange"
                      />
                      <el-empty
                        v-else
                        description="请先选择数据资源连接"
                        class="hdfs-picker-empty"
                      />
                    </div>
                  </div>
                  <div class="column-box">
                    <div class="box-title">文件列表</div>
                    <div class="box-content">
                      <el-table
                        :data="filteredHdfsPickerRows"
                        stripe
                        @selection-change="hdfsPickerSelection = $event"
                      >
                        <el-table-column
                          type="selection"
                          width="50"
                          :selectable="
                            (row) => !isDirectoryRow(row) && !isHdfsFileAdded(row)
                          "
                        />
                        <el-table-column type="index" label="编号" width="65" />
                        <el-table-column
                          prop="name"
                          label="文件名"
                          min-width="200"
                          show-overflow-tooltip
                        />
                        <el-table-column label="文件类型" width="100"
                          ><template #default="{ row }"
                            ><el-tag
                              size="small"
                              :type="isDirectoryRow(row) ? 'warning' : 'info'"
                              >{{
                                isDirectoryRow(row) ? "目录" : fileTypeOf(row)
                              }}</el-tag
                            ></template
                          ></el-table-column
                        >
                        <el-table-column
                          prop="path"
                          label="所在路径"
                          min-width="280"
                          show-overflow-tooltip
                        />
                        <el-table-column label="文件大小" width="110"
                          ><template #default="{ row }">{{
                            displayFileSize(row.size)
                          }}</template></el-table-column
                        >
                        <el-table-column label="状态" width="100"
                          ><template #default="{ row }"
                            ><el-tag
                              size="small"
                              :type="
                                isDirectoryRow(row)
                                  ? 'warning'
                                  : isHdfsFileAdded(row)
                                  ? 'success'
                                  : 'info'
                              "
                              >{{
                                isDirectoryRow(row)
                                  ? "目录"
                                  : isHdfsFileAdded(row)
                                  ? "已添加"
                                  : "未添加"
                              }}</el-tag
                            ></template
                          ></el-table-column
                        >
                        <template #empty>
                          <div class="emptyBg">
                            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                            <p>暂无记录</p>
                          </div>
                        </template>
                      </el-table>
                      <div class="pagination-container">
                        <el-pagination
                          v-model:current-page="hdfsPickerPageNum"
                          :page-size="hdfsPickerPageSize"
                          :total="hdfsPickerTotal"
                          layout="total, prev, pager, next"
                          @current-change="loadHdfsPickerFiles"
                        />
                      </div>
                    </div>
                  </div>
                </div>
                <template #footer>
                  <el-button @click="hdfsPickerVisible = false">取消</el-button>
                  <el-button type="primary" @click="confirmHdfsFiles"
                    >确定</el-button
                  >
                </template>
              </el-dialog>
              <el-dialog
                v-model="localUploadVisible"
                title="本地上传"
                width="760px"
                :append-to="$refs['app-container']"
              >
                <el-upload
                  ref="localUploadRef"
                  v-model:file-list="localUploadFiles"
                  :action="uploadFileUrl"
                  :headers="uploadHeaders"
                  :data="{ updateSupport: localUploadUpdateSupport }"
                  multiple
                  :limit="20"
                  :on-exceed="handleUploadExceed"
                  :before-upload="beforeUpload"
                  :on-success="handleLocalUploadSuccess"
                  :on-error="handleLocalUploadError"
                  :auto-upload="false"
                  drag
                  accept=".csv,.xls,.xlsx"
                >
                  <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                  <div class="el-upload__text">
                    将文件拖到此处，或<em>点击上传</em>
                  </div>
                  <template #tip>
                    <div class="el-upload__tip text-center">
                      <div>
                        <el-checkbox v-model="localUploadUpdateSupport" />
                        是否更新已经存在的文件数据
                      </div>
                      <div>单次最多20个文件，文件总大小不超过500MB</div>
                    </div>
                  </template>
                </el-upload>
                <template #footer>
                  <el-button @click="localUploadVisible = false"
                    >取消</el-button
                  >
                  <el-button
                    type="primary"
                    :loading="localUploadSubmitting"
                    @click="submitLocalUpload"
                    >确定</el-button
                  >
                </template>
              </el-dialog>
            </template>

            <template v-else-if="step === 2">
              <div class="base-info structure-confirm">
                <div class="h2-titles">结构确认</div>
                <div
                  v-if="form.files.length"
                  class="module-body technical-info mt15 structure-confirm-body"
                >
                  <div class="column-box">
                    <div class="box-title">文件列表</div>
                    <div class="box-content box-content-scrollable">
                      <button
                        v-for="(file, index) in form.files"
                        :key="index"
                        type="button"
                        class="structure-file-item"
                        :class="{ active: fieldFileIndex === index }"
                        @click="fieldFileIndex = index"
                      >
                        <span class="structure-file-name" :title="file.name">{{
                          file.name
                        }}</span>
                        <span class="structure-file-meta"
                          >{{ file.fields?.length || 0 }} 个字段 ·
                          {{ file.type  }}</span
                        >
                        <div class="structure-file-check" v-if="fieldFileIndex === index">
                          <el-icon><CircleCheckFilled /></el-icon>
                        </div>
                      </button>
                    </div>
                  </div>
                  <div class="column-box " >
                    <div class="box-title">
                      {{ currentFile?.name || "字段结构" }}
                    </div>
                    <div class="box-content box-content-scrollable-padded" >
                      <!-- <QtGuideTipPanel
                        type="hint"
                        title="系统已完成字段解析。字段类型默认全部为 string，可人工调整，执行时将按确认的类型转换；不需要入库的字段可以删除。"
                      /> -->
                      <el-table
                        :key="fieldFileIndex"
                        :data="currentFile?.fields || []"
                        stripe
                        class="mt10"
                      >
                        <el-table-column type="index" label="序号" width="70" />
                        <el-table-column label="字段名称" min-width="260"
                          ><template #default="{ row }"
                            ><el-input
                              v-model="row.columnName"
                              placeholder="请输入字段名" /></template
                        ></el-table-column>
                        <el-table-column label="字段类型" width="180"
                          ><template #default="{ row }"
                            ><el-select v-model="row.type"
                              ><el-option
                                v-for="item in typeOptions"
                                :key="item.value"
                                :label="item.label"
                                :value="item.value" /></el-select></template
                        ></el-table-column>
                        <el-table-column label="校验" width="120"
                    ><template #default="{ row }"
                      ><qt-dict-tag
                        :options="fieldValidOptions"
                        :value="isFieldValid(row) ? 'PASS' : 'FAIL'"
                      /></template
                    ></el-table-column
                  >
                        <el-table-column label="操作" width="90"
                          ><template #default="{ $index }"
                            ><el-button
                              link
                              type="danger"
                              @click="currentFile.fields.splice($index, 1)"
                              >删除</el-button
                            ></template
                          ></el-table-column
                        >
                        <template #empty>
                          <div class="emptyBg">
                            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                            <p>暂无记录</p>
                          </div>
                        </template>
                      </el-table>
                    </div>
                  </div>
                </div>
                <el-empty v-else description="请先上传文件" />
              </div>
            </template>

            <template v-else-if="step === 3">
              <div class="base-info target-config">
                <div class="h2-titles">目标表配置</div>
                <div class="target-config-header">
                  <div class="target-datasource-form ">
                    <qt-form-item
                      label="目标数据源"
                      label-width="100px"
                      style="margin-bottom: var(--qt-space-3);"
                      prop="targetDatasourceId"
                      tip="当前仅支持 MySQL 类型数据源，当前任务所有目标表将写入该数据源。"
                      :rules="[{ required: true, message: '请选择目标数据源', trigger: 'change' }]"
                    >
                      <el-select
                        v-model="form.targetDatasourceId"
                        filterable
                        placeholder="请选择目标数据源"
                        @change="selectDatasource"
                      >
                        <template #prefix>
                          <img
                            v-if="form.targetDatasourceId && form.targetDatasource"
                            :src="getDatasourceIcon(form.targetDatasource.datasourceType || 'MySql')"
                            class="prefix-icon"
                            alt=""
                          />
                        </template>
                        <el-option
                          v-for="item in datasources"
                          :key="item.id"
                          :label="item.datasourceName"
                          :value="item.id"
                        >
                          <div class="option-content">
                            <img
                              :src="getDatasourceIcon(item.datasourceType || 'MySql')"
                              class="option-icon"
                            />
                            <span class="option-text">{{ item.datasourceName }}</span>
                          </div>
                        </el-option>
                      </el-select>
                    </qt-form-item>
                  </div>
                  <div class="target-table-toolbar " >
                    <!-- <QtGuideTipPanel
                      type="hint"
                      title="同一目标表的文件按写入顺序依次处理"
                    /> -->

                    <div class="toolbar-btns">
                      <el-button
                        type="primary"
                        plain
                        :disabled="targetFileSelection.length < 2"
                        @click="mergeSelectedFiles"
                        >合并到统一目标表</el-button
                      >
                      <el-button
                        type="primary"
                        plain
                        :disabled="!hasMergedSelection"
                        @click="splitMergedTargetTables"
                        >拆分为独立目标表</el-button
                      >
                    </div>
                  </div>
                </div>
                <el-table
                  :data="form.files"
                  class="mt10"
                  stripe
                  :span-method="targetTableSpanMethod"
                >
                  <el-table-column
                    prop="targetSelection"
                    width="55"
                    label="选择"
                    ><template #header
                      ><el-checkbox
                        :model-value="allTargetGroupsSelected"
                        :indeterminate="targetSelectionIndeterminate"
                        @change="toggleAllTargetGroups" /></template
                    ><template #default="{ row }"
                      ><el-checkbox
                        :model-value="isTargetGroupSelected(row)"
                        @change="
                          (selected) => toggleTargetGroup(row, selected)
                        " /></template
                  ></el-table-column>
                  <el-table-column prop="targetTable" label="目标表" width="190"
                    ><template #default="{ row }"
                      ><div
                        class="target-table-cell"
                        @mouseenter="targetHoverFile = row"
                        @mouseleave="targetHoverFile = null"
                      >
                        <template v-if="targetHoverFile === row"
                          ><el-input
                            v-model="row.targetTable"
                            size="small"
                            @blur="finishTargetEdit(row)"
                            @keyup.enter="finishTargetEdit(row)" /></template
                        ><template v-else
                          ><span>{{ row.targetTable }}</span>
                          <div class="single-table-label">
                            {{
                              targetGroupForFile(row)?.files.length > 1
                                ? `合并 ${
                                    targetGroupForFile(row).files.length
                                  } 个文件`
                                : "单文件"
                            }}
                          </div></template
                        >
                      </div></template
                    ></el-table-column
                  >
                  <el-table-column
                    prop="name"
                    label="文件名"
                    min-width="300"
                    show-overflow-tooltip
                  />
                  <el-table-column label="写入顺序" width="110"
                    ><template #default="{ $index }"
                      ><el-tag size="small" type="info">{{
                        $index + 1
                      }}</el-tag></template
                    ></el-table-column
                  >
                  <el-table-column label="最终字段数" width="120"
                    ><template #default="{ row }">{{
                      row.fields?.length || 0
                    }}</template></el-table-column
                  >
                  <el-table-column label="结构状态" width="120"
                    ><template #default
                      >
                      <qt-dict-tag
                        :options="fieldValidOptions"
                        value="PASS"
                        label="已确认"
                      /></template
                    ></el-table-column
                  >
                  <el-table-column label="文件类型" width="100"
                     ><template #default="{ row }">
                    <el-tag
                        type="info"
                              >{{
                                row.type
                              }}</el-tag
                            >
                    </template></el-table-column
                  >
                  <el-table-column label="操作" min-width="100"
                    ><template #default="{ row }"
                      ><template
                        v-if="targetGroupForFile(row)?.files.length > 1"
                        ><el-button
                          link
                          type="primary"
                          :disabled="!canMoveTargetFile(row, -1)"
                          @click="moveTargetFile(row, -1)"
                          >上移</el-button
                        ><el-button
                          link
                          type="primary"
                          :disabled="!canMoveTargetFile(row, 1)"
                          @click="moveTargetFile(row, 1)"
                          >下移</el-button
                        ><el-button
                          link
                          type="primary"
                          @click="splitTargetFile(row)"
                          >拆出</el-button
                        ></template
                      ><span v-else>-</span></template
                    ></el-table-column
                  >
                  <template #empty>
                    <div class="emptyBg">
                      <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                      <p>暂无记录</p>
                    </div>
                  </template>
                </el-table>

                <el-dialog
                  v-model="mergeCheckVisible"
                  title="结构一致性校验未通过"
                  width="520px"
                  :append-to="$refs['app-container']"
                >
                  <div v-html="mergeCheckHtml"></div>
                  <template #footer>
                    <el-button type="primary" @click="mergeCheckVisible = false">知道了</el-button>
                  </template>
                </el-dialog>

                <el-dialog
                  v-model="mergeTargetVisible"
                  title="合并到统一目标表"
                  width="760px"
                  :append-to="$refs['app-container']"
                >
                  <div class="merge-target-dialog">
                    <QtGuideTipPanel
                      type="hint"
                      title="结构一致性校验已通过。合并后这些文件会在列表中归属于同一个目标表，并按当前顺序写入。"
                    />
                    <div class="merge-target-dialog-order-title">写入顺序</div>
                    <div class="merge-target-dialog-order" v-html="mergeTargetOrderHtml"></div>

                    <div class="merge-target-input-wrap">
                      <el-input
                        v-model="mergeTargetName"
                        placeholder="请输入目标表名称"
                        @keyup.enter="confirmMergeTarget"
                      />
                    </div>
                  </div>
                  <template #footer>
                    <el-button @click="mergeTargetVisible = false">取消</el-button>
                    <el-button type="primary" @click="confirmMergeTarget">确定</el-button>
                  </template>
                </el-dialog>
              </div>
            </template>
          </el-form>
        </div>
        <div class="button-style">
          <el-button @click="router.go(-1)" class="action-btn" type="primary">返回列表</el-button>
          <el-button
            v-if="step > 0"
            plain
            type="primary"
            class="action-btn"
            @click="step--"
          >上一步</el-button>
          <el-button
            v-if="step < 3"
            plain
            type="primary"
            class="action-btn"
            @click="next"
          >下一步</el-button>
          <el-button
            v-else
            type="primary"
            class="action-btn"
            :disabled="!canSubmit"
            :loading="saving"
            @click="save"
          >确定并退出</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="FileImportAdd">
import { computed, getCurrentInstance, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import useUserStore from "@/store/system/user";
import { deptUserTree } from "@/api/system/system/user.js";
import {
  createFileImportTask,
  etlTask,
  getCsvColumn,
  getExcelColumn,
  updateFileImportTask,
} from "@/api/dpp/task/index.js";
import { listDaDatasource } from "@/api/da/dataSource/dataSource.js";
import FileResourceTree from "@/views/da/fileResource/components/FileResourceTree.vue";
import DatasourceList from "@/components/QtDatasource/List.vue";
import { listFileResource } from "@/api/da/fileResource/fileResource.js";
import { getToken } from "@/utils/auth.js";
import { formatFileSize } from "@/utils";
import { Search, UploadFilled } from "@element-plus/icons-vue";
import { getDatasourceIcon } from "@/components/QtDatasource/config";

import successIcon from "@/assets/modules/da/icons/datasource/success.svg";
import warningIcon from "@/assets/modules/da/icons/datasource/warning.svg";
import errorIcon from "@/assets/modules/da/icons/datasource/error.svg";

// 获取图标的方法
const svgCache = {
  success: successIcon,
  warning: warningIcon,
  error: errorIcon
};

const getSvgIcon = (name) => {
  return svgCache[name];
};

const FILE_STATUS_META = {
  "待解析": { className: "skipped", type: "info", iconName: "warning" },
  "上传中": { className: "warn", type: "warning", iconName: "warning" },
  "解析中": { className: "warn", type: "warning", iconName: "warning" },
  "已解析": { className: "pass", type: "success", iconName: "success" },
  "上传失败": { className: "fail", type: "danger", iconName: "error" },
  "解析失败": { className: "fail", type: "danger", iconName: "error" },
};

const parseStatusOptions = computed(() => {
  return Object.entries(FILE_STATUS_META).map(([value, meta]) => ({
    label: value,
    value: value,
    elTagType: meta.type,
    elTagClass: meta.className,
    isSpan: true,
    icon: getSvgIcon(meta.iconName)
  }));
});

const FIELD_VALID_META = {
  "PASS": { label: "通过", className: "pass", type: "success", iconName: "success" },
  "FAIL": { label: "错误", className: "fail", type: "danger", iconName: "error" },
};

const fieldValidOptions = computed(() => {
  return Object.entries(FIELD_VALID_META).map(([value, meta]) => ({
    label: meta.label,
    value: value,
    elTagType: meta.type,
    elTagClass: meta.className,
    isSpan: true,
    icon: getSvgIcon(meta.iconName)
  }));
});

const userStore = useUserStore();
const route = useRoute();
const router = useRouter();

const formRef = ref();
const saving = ref(false);
const datasources = ref([]);
const userList = ref([]);
const hdfsDatasources = ref([]);
const step = ref(0);
const fieldFileIndex = ref(0);
const targetFileSelection = ref([]);
const { proxy } = getCurrentInstance();
const { dpp_etl_task_status } = proxy.useDict("dpp_etl_task_status");

// 任务状态选项：新增/修改表单不展示草稿(-1)
const statusOptions = computed(() =>
  (dpp_etl_task_status.value || []).filter(
    (item) => String(item.value) !== "-1"
  )
);

const hdfsDatasourceId = ref("");
const hdfsPickerVisible = ref(false);
const hdfsPickerLoading = ref(false);
const hdfsPickerPath = ref("/");
const hdfsPickerRows = ref([]);
const hdfsPickerSelection = ref([]);
const hdfsPickerFileKeyword = ref("");
const hdfsPickerPageNum = ref(1);
const hdfsPickerPageSize = 10;
const hdfsPickerTotal = ref(0);
const uploadSelection = ref([]);
const localUploadVisible = ref(false);
const localUploadRef = ref();
const localUploadFiles = ref([]);
const localUploadUpdateSupport = ref(false);
const localUploadSubmitting = ref(false);
const targetHoverFile = ref(null);

const mergeCheckVisible = ref(false);
const mergeCheckHtml = ref("");
const mergeTargetVisible = ref(false);
const mergeTargetName = ref("");
const mergeTargetOrderHtml = ref("");

const uploadFileUrl = `${
  import.meta.env.VITE_APP_BASE_API
}/common/uploadFileImport`;
const uploadHeaders = { Authorization: `Bearer ${getToken()}` };

const editorSteps = [
  { title: "配置基础信息" },
  { title: "上传文件" },
  { title: "结构确认" },
  { title: "目标表配置" },
];

const rules = {
  name: [{ required: true, message: "请输入任务名称", trigger: "blur" }],
  personCharge: [
    { required: true, message: "请选择责任人", trigger: "change" },
  ],
  contactNumber: [
    { required: true, message: "请输入责任人电话", trigger: "blur" },
  ],
  targetDatasourceId: [
    { required: true, message: "请选择目标 MySQL 数据源", trigger: "change" },
  ],
};

const typeOptions = [
  { label: "string", value: "string" },
  { label: "bigint", value: "bigint" },
  { label: "int", value: "int" },
  { label: "decimal", value: "decimal" },
  { label: "double", value: "double" },
  { label: "date", value: "date" },
  { label: "datetime", value: "datetime" },
  { label: "boolean", value: "boolean" },
];

const form = reactive(defaultForm());

function createImportKey() {
  const randomKey =
    typeof globalThis.crypto?.randomUUID === "function"
      ? globalThis.crypto.randomUUID().replace(/-/g, "")
      : `${Date.now().toString(36)}${Math.random().toString(36).slice(2)}`;
  return `file_import_${randomKey}`;
}

function defaultForm() {
  return {
    id: undefined,
    importKey: createImportKey(),
    name: "",
    personCharge: "",
    contactNumber: "",
    releaseState: "0",
    description: "",
    remark: "",
    runMode: "1",
    crontab: "0 0 2 * * ?",
    targetDatasourceId: "",
    targetDatasource: null,
    files: [],
  };
}

const currentFile = computed(() => form.files[fieldFileIndex.value]);

const filteredHdfsPickerRows = computed(() => {
  const keyword = hdfsPickerFileKeyword.value.trim().toLowerCase();
  return keyword
    ? hdfsPickerRows.value.filter((row) =>
        String(row.name || "")
          .toLowerCase()
          .includes(keyword)
      )
    : hdfsPickerRows.value;
});

const targetGroups = computed(() =>
  Object.values(
    form.files.reduce((groups, file) => {
      const key = file.targetTable || "未命名表";
      (groups[key] ||= { targetTable: key, files: [] }).files.push(file);
      return groups;
    }, {})
  )
);

function targetGroupForFile(file) {
  return targetGroups.value.find((group) => group.files.includes(file));
}

function finishTargetEdit(file) {
  const value = String(file.targetTable || "").trim();
  if (!/^[A-Za-z_][A-Za-z0-9_]*$/.test(value)) {
    ElMessage.warning("目标表名只能使用字母、数字和下划线，且不能以数字开头");
    return;
  }
  file.targetTable = value;
  targetHoverFile.value = null;
}

function targetTableSpanMethod({ row, column, rowIndex }) {
  if (!["targetSelection", "targetTable"].includes(column.property))
    return { rowspan: 1, colspan: 1 };
  const previous = form.files[rowIndex - 1];
  if (previous && previous.targetTable === row.targetTable)
    return { rowspan: 0, colspan: 0 };
  let rowspan = 1;
  while (form.files[rowIndex + rowspan]?.targetTable === row.targetTable)
    rowspan += 1;
  return { rowspan, colspan: 1 };
}

function canMoveTargetFile(file, direction) {
  const group = targetGroupForFile(file);
  if (!group || group.files.length < 2) return false;
  const index = group.files.indexOf(file);
  return direction < 0 ? index > 0 : index < group.files.length - 1;
}

function isTargetGroupSelected(file) {
  const group = targetGroupForFile(file);
  return (
    Boolean(group?.files.length) &&
    group.files.every((item) => targetFileSelection.value.includes(item))
  );
}

function toggleTargetGroup(file, selected) {
  const group = targetGroupForFile(file);
  if (!group) return;
  const selectedFiles = new Set(targetFileSelection.value);
  group.files.forEach((item) =>
    selected ? selectedFiles.add(item) : selectedFiles.delete(item)
  );
  targetFileSelection.value = [...selectedFiles];
}

const allTargetGroupsSelected = computed(
  () =>
    form.files.length > 0 &&
    form.files.every((file) => targetFileSelection.value.includes(file))
);
const targetSelectionIndeterminate = computed(
  () => targetFileSelection.value.length > 0 && !allTargetGroupsSelected.value
);

function toggleAllTargetGroups(selected) {
  targetFileSelection.value = selected ? [...form.files] : [];
}

function moveTargetFile(file, direction) {
  if (!canMoveTargetFile(file, direction)) return;
  const groupIndex = form.files.indexOf(file);
  const targetIndex = direction < 0 ? groupIndex - 1 : groupIndex + 1;
  const swap = form.files[targetIndex];
  form.files[groupIndex] = swap;
  form.files[targetIndex] = file;
  ElMessage.success("写入顺序已调整");
}

function splitTargetFile(file) {
  const targetGroup = targetGroupForFile(file);
  if (!targetGroup || targetGroup.files.length < 2) return;
  const usedTargets = form.files
    .map((item) => item.targetTable)
    .filter(Boolean);
  file.targetTable = independentTarget(
    file.name,
    usedTargets.filter((target) => target !== targetGroup.targetTable)
  );
  targetFileSelection.value = targetFileSelection.value.filter(
    (item) => item !== file
  );
  ElMessage.success(`已将 ${file.name} 拆出为独立目标表`);
}

const hasMergedSelection = computed(() =>
  targetFileSelection.value.some((file) =>
    targetGroups.value.some(
      ({ targetTable, files }) =>
        targetTable === file.targetTable && files.length > 1
    )
  )
);

const fieldChecks = computed(() => {
  const files = form.files;
  const hasFields =
    files.length > 0 &&
    files.every(
      (file) =>
        file.fields?.length &&
        file.fields.every((field) => field.columnName?.trim())
    );
  const hasDuplicateFields = files.some((file) => {
    const names = (file.fields || [])
      .map((field) => field.columnName?.trim())
      .filter(Boolean);
    return new Set(names).size !== names.length;
  });
  const structureConsistent = targetGroups.value.every((group) => {
    if (group.files.length < 2) return true;
    const base = group.files[0].fields || [];
    return group.files
      .slice(1)
      .every(
        (file) => JSON.stringify(file.fields || []) === JSON.stringify(base)
      );
  });
  return { hasFields, hasDuplicateFields, structureConsistent };
});

const checks = computed(() => {
  const validTargetNames =
    form.files.length > 0 &&
    form.files.every((file) =>
      /^[A-Za-z_][A-Za-z0-9_]*$/.test(file.targetTable || "")
    );
  const parsedFiles = form.files.filter(
    (file) => file.status === "已解析" && file.hdfsFile && file.fields?.length
  );
  const groupedFiles =
    form.files.length > 0 && form.files.every((file) => file.targetTable);
  return [
    {
      label: "文件解析",
      ok: form.files.length > 0 && parsedFiles.length === form.files.length,
      message: form.files.length
        ? `所有 ${form.files.length} 个文件均已完成解析`
        : "请至少上传并解析一个文件",
    },
    {
      label: "字段配置",
      ok: fieldChecks.value.hasFields && !fieldChecks.value.hasDuplicateFields,
      message: !fieldChecks.value.hasFields
        ? "请补充每个文件的字段名称和类型"
        : fieldChecks.value.hasDuplicateFields
        ? "同一文件内字段名称不能重复"
        : "字段名称与最终类型配置有效",
    },
    {
      label: "目标表分组",
      ok: groupedFiles,
      message: groupedFiles
        ? `已完成 ${targetGroups.value.length} 个目标表分组`
        : "请为每个文件配置目标表",
    },
    {
      label: "合并与写入顺序",
      ok: fieldChecks.value.structureConsistent,
      message: fieldChecks.value.structureConsistent
        ? "同一目标表下文件结构一致，将按列表顺序写入"
        : "存在结构不一致文件，不能合并写入同一目标表",
    },
    {
      label: "目标数据源",
      ok: Boolean(form.targetDatasource),
      message: form.targetDatasource
        ? `已选择 ${form.targetDatasource.datasourceName}`
        : "请选择目标数据源后再保存",
    },
    {
      label: "目标表命名",
      ok: validTargetNames,
      message: validTargetNames
        ? "目标表名称满足当前配置规则"
        : "目标表名只能使用字母、数字和下划线，且不能以数字开头",
    },
    {
      label: "任务配置",
      ok: form.name?.trim() && form.personCharge && form.contactNumber,
      message:
        form.name?.trim() && form.personCharge && form.contactNumber
          ? "保存后仅形成任务配置，不创建目标表、不写入数据"
          : "请补充任务名称、责任人和责任人电话",
    },
  ];
});

const canSubmit = computed(() => checks.value.every((item) => item.ok));

async function loadDatasources() {
  const [mysqlRes, hdfsRes] = await Promise.all([
    listDaDatasource({
      pageNo: 1,
      pageSize: 9999,
      datasourceType: "MySql",
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
    }),
    listDaDatasource({
      pageNo: 1,
      pageSize: 9999,
      datasourceType: "HDFS",
      validFlag: true,
    }),
  ]);
  datasources.value = mysqlRes.data?.rows || [];
  hdfsDatasources.value = hdfsRes.data?.rows || [];
}

function resetForm() {
  Object.assign(form, defaultForm());
  step.value = 0;
  fieldFileIndex.value = 0;
}

function selectDatasource(id) {
  form.targetDatasource =
    datasources.value.find((item) => String(item.id) === String(id)) ||
    form.targetDatasource;
}

function findUserById(users, userId) {
  for (const user of users || []) {
    if (String(user.userId) === String(userId)) return user;
    const matched = findUserById(user.children, userId);
    if (matched) return matched;
  }
  return null;
}

function handleContactChange(userId) {
  const active = findUserById(userList.value, userId);
  form.contactNumber =
    active?.phonenumber || active?.phoneNumber || active?.mobile || "";
}

function beforeUpload(file) {
  if (file.size > 500 * 1024 * 1024) {
    ElMessage.error("单个文件不能超过500MB");
    return false;
  }
  return true;
}

function handleUploadExceed() {
  ElMessage.warning("单次最多上传20个文件");
}

function openLocalUploadDialog() {
  localUploadRef.value?.clearFiles();
  localUploadFiles.value = [];
  localUploadUpdateSupport.value = false;
  localUploadSubmitting.value = false;
  localUploadVisible.value = true;
}

function submitLocalUpload() {
  if (!localUploadFiles.value.length)
    return ElMessage.warning("请选择要上传的文件");
  const totalSize = localUploadFiles.value.reduce(
    (total, file) => total + (file.size || 0),
    0
  );
  if (totalSize > 500 * 1024 * 1024)
    return ElMessage.warning("文件总大小不能超过500MB");

  localUploadFiles.value
    .filter((file) => file.status === "ready")
    .forEach((file) => {
      file.fileImportRow ||= addFile({
        name: file.name,
        type: String(file.name || "")
          .split(".")
          .pop(),
        size: file.size,
        source: "本地上传",
        sourcePath: "-",
        status: "上传中",
      });
    });

  localUploadVisible.value = false;
  localUploadSubmitting.value = true;
  localUploadRef.value?.submit();
}

function removeSelectedFiles() {
  uploadSelection.value.slice().forEach((file) => {
    const index = form.files.indexOf(file);
    if (index !== -1) removeFile(index);
  });
  uploadSelection.value = [];
}

function nextImportTarget(targets) {
  const importIndexes = targets
    .map((target) => /^import_(\d+)$/i.exec(target))
    .filter(Boolean)
    .map((match) => Number(match[1]));
  return `import_${String(Math.max(0, ...importIndexes) + 1).padStart(3, "0")}`;
}

function targetFromFileName(name, targets) {
  const fileName = String(name || "").replace(/\.[^.]+$/, "");
  if (/^[A-Za-z_][A-Za-z0-9_]*$/.test(fileName)) return fileName.toLowerCase();
  return nextImportTarget(targets);
}

function defaultTarget(name) {
  const targets = form.files.map((file) => file.targetTable).filter(Boolean);
  let targetTable = targetFromFileName(name, targets);
  if (!targets.includes(targetTable)) return targetTable;

  let index = 2;
  const baseTarget = targetTable;
  targetTable = `${baseTarget}_${index}`;
  while (targets.includes(targetTable)) {
    index += 1;
    targetTable = `${baseTarget}_${index}`;
  }
  return targetTable;
}

function displayFileSize(size) {
  if (size === undefined || size === null || size === "") return "-";
  if (typeof size === "string" && Number.isNaN(Number(size))) return size;
  return formatFileSize(size) || "-";
}



function isFieldValid(field) {
  return Boolean(field?.columnName?.trim());
}

function independentTarget(name, usedTargets) {
  const baseTarget = targetFromFileName(name, usedTargets);
  if (!usedTargets.includes(baseTarget)) return baseTarget;

  let index = 2;
  let targetTable = `${baseTarget}_${index}`;
  while (usedTargets.includes(targetTable)) {
    index += 1;
    targetTable = `${baseTarget}_${index}`;
  }
  return targetTable;
}

function fieldSignature(field) {
  return [
    String(field?.columnName || "").trim(),
    String(field?.type || "string"),
  ].join("|");
}

function structureRows(files) {
  const maxFields = Math.max(...files.map((file) => file.fields?.length || 0));
  return Array.from({ length: maxFields }, (_, index) => {
    const values = files.map((file) => fieldSignature(file.fields?.[index]));
    return {
      index,
      values,
      same: values.every((value) => value === values[0]),
    };
  });
}

function isSameStructure(files) {
  return structureRows(files).every((row) => row.same);
}

function escapeHtml(value) {
  return String(value ?? "-").replace(
    /[&<>"']/g,
    (char) =>
      ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[
        char
      ])
  );
}

function formatField(field) {
  if (!field) return "-";
  const name = String(field.columnName || "").trim() || "-";
  const type = String(field.type || "string");
  return `${escapeHtml(name)} / ${escapeHtml(type)}`;
}

function structureValidationMessage(files) {
  const rows = structureRows(files);
  const header = files
    .map((file) => `<th>${escapeHtml(file.name)}</th>`)
    .join("");
  const body = rows
    .map(
      (row) =>
        `<tr><td>${row.index + 1}</td>${files
          .map((file) => `<td>${formatField(file.fields?.[row.index])}</td>`)
          .join("")}<td><span class="merge-check-result ${
          row.same ? "merge-check-result--success" : "merge-check-result--error"
        }">${row.same ? "✓ 一致" : "× 不一致"}</span></td></tr>`
    )
    .join("");
  return `<div class="merge-check-dialog"><div class="merge-check-error">以下文件不能合并写入同一目标表：${files
    .map((file) => escapeHtml(file.name))
    .join(
      " 与 "
    )}</div><table class="merge-check-table"><thead><tr><th>#</th>${header}<th>结果</th></tr></thead><tbody>${body}</tbody></table></div>`;
}

async function mergeSelectedFiles() {
  const files = targetFileSelection.value;
  if (files.length < 2) return ElMessage.warning("请至少选择两个文件");

  if (!isSameStructure(files)) {
    mergeCheckHtml.value = structureValidationMessage(files);
    mergeCheckVisible.value = true;
    return;
  }

  mergeTargetOrderHtml.value = files
    .map((file, index) => `${index + 1}. ${escapeHtml(file.name)}`)
    .join("<br>");
  mergeTargetName.value = files[0].targetTable;
  mergeTargetVisible.value = true;
}

function confirmMergeTarget() {
  if (!/^[A-Za-z_][A-Za-z0-9_]*$/.test(mergeTargetName.value)) {
    ElMessage.error("目标表名只能使用字母、数字和下划线，且不能以数字开头");
    return;
  }

  const files = targetFileSelection.value;
  const selected = new Set(files);
  const selectedFiles = form.files.filter((file) => selected.has(file));
  const firstIndex = Math.min(
    ...selectedFiles.map((file) => form.files.indexOf(file))
  );
  const remainingFiles = form.files.filter((file) => !selected.has(file));

  remainingFiles.splice(firstIndex, 0, ...selectedFiles);
  form.files.splice(0, form.files.length, ...remainingFiles);

  selectedFiles.forEach((file) => {
    file.targetTable = mergeTargetName.value;
  });
  targetFileSelection.value = [];
  mergeTargetVisible.value = false;
  ElMessage.success(`已合并 ${files.length} 个文件到目标表 ${mergeTargetName.value}`);
}

function splitMergedTargetTables() {
  const targetTables = new Set(
    targetFileSelection.value
      .map((file) => file.targetTable)
      .filter((targetTable) =>
        targetGroups.value.some(
          (group) => group.targetTable === targetTable && group.files.length > 1
        )
      )
  );

  if (!targetTables.size)
    return ElMessage.warning("请选择已合并目标表中的文件");

  const usedTargets = form.files
    .filter((file) => !targetTables.has(file.targetTable))
    .map((file) => file.targetTable)
    .filter(Boolean);

  form.files.forEach((file) => {
    if (!targetTables.has(file.targetTable)) return;
    const targetTable = independentTarget(file.name, usedTargets);
    file.targetTable = targetTable;
    usedTargets.push(targetTable);
  });

  targetFileSelection.value = [];
  ElMessage.success("已拆分为独立目标表");
}

function currentHdfsDatasource() {
  return hdfsDatasources.value.find(
    (item) => String(item.id) === String(hdfsDatasourceId.value)
  );
}

function resolveHdfsFilePath(path) {
  const datasource = currentHdfsDatasource();
  const normalizedPath = `/${String(path || "").replace(/^\/+/, "")}`;
  if (!datasource?.ip) return normalizedPath;
  return `hdfs://${datasource.ip}${
    datasource.port ? `:${datasource.port}` : ""
  }${normalizedPath}`;
}

function addFile({
  name,
  type,
  readerType,
  size,
  hdfsFile,
  status,
  fields,
  source,
  sourcePath,
  sourceKey,
}) {
  if (
    !name ||
    (hdfsFile && form.files.some((file) => file.hdfsFile === hdfsFile))
  )
    return;

  const fileType = String(type || name.split(".").pop() || "").toLowerCase();
  const file = {
    name,
    type: fileType,
    readerType: readerType || (fileType === "csv" ? "csv" : "excel"),
    size,
    status,
    source,
    sourcePath,
    sourceKey,
    hdfsFile,
    targetTable: defaultTarget(name),
    sheetName: "",
    fields: fields || [{ columnName: "", type: "string" }],
  };

  form.files.push(file);
  return file;
}

function toFields(columnList) {
  return (columnList || []).map((columnName) => ({
    columnName,
    type: "string",
  }));
}

function fileImportHdfsPath() {
  return `/tmp/file-import/${form.importKey}`;
}

async function handleLocalUploadSuccess(response, uploadFile) {
  const sourceFile =
    response?.fileName || response?.data?.fileName || response?.url;
  const file =
    uploadFile.fileImportRow ||
    addFile({
      name: uploadFile.name,
      type: String(uploadFile.name || "")
        .split(".")
        .pop(),
      size: uploadFile.size,
      source: "本地上传",
      sourcePath: "-",
      status: "解析中",
    });

  if (!sourceFile) {
    file.status = "上传失败";
    return ElMessage.error(`${uploadFile.name} 上传失败`);
  }

  file.status = "解析中";

  try {
    const extension = file.type;
    const result =
      extension === "csv"
        ? await getCsvColumn({
            file: sourceFile,
            hdfsPath: fileImportHdfsPath(),
          })
        : await getExcelColumn({
            excelFile: sourceFile,
            startColumn: 1,
            startData: 2,
            hdfsPath: fileImportHdfsPath(),
          });

    const data = result?.data;
    if (
      !data?.csvFile ||
      !Array.isArray(data.columnList) ||
      !data.columnList.length
    ) {
      file.status = "解析失败";
      return ElMessage.error(`${uploadFile.name} 解析失败，未识别到字段`);
    }

    Object.assign(file, {
      readerType: "csv",
      hdfsFile: data.csvFile,
      status: "已解析",
      fields: toFields(data.columnList),
    });
    ElMessage.success(`${uploadFile.name} 上传并解析成功`);
  } catch (error) {
    console.error("本地文件解析失败:", error);
    file.status = "解析失败";
  } finally {
    localUploadSubmitting.value = false;
  }
}

function handleLocalUploadError(_error, uploadFile) {
  // 设置文件上传结果
  const file = uploadFile?.fileImportRow;
  if (file) file.status = "上传失败";
  localUploadSubmitting.value = false;
  ElMessage.error("上传失败，请重试");
}

function isDirectoryRow(row) {
  return (
    row?.directory === true ||
    row?.isDirectory === true ||
    String(row?.type || "").toLowerCase() === "目录"
  );
}

function fileTypeOf(row) {
  return String(row.fileType || row.name || "")
    .split(".")
    .pop()
    .toUpperCase();
}

function hdfsFileKey(row) {
  const path = row.path || row.filePath || row.name || "";
  return `${hdfsDatasourceId.value}:${path}`;
}

function isHdfsFileAdded(row) {
  const key = hdfsFileKey(row);
  return form.files.some(
    (file) =>
      file.source === "系统文件" &&
      (file.sourceKey === key || file.sourcePath === row.path)
  );
}

function handleHdfsDatasourceChange(value) {
  hdfsDatasourceId.value = value || "";
  hdfsPickerSelection.value = [];
  hdfsPickerPageNum.value = 1;
  if (!value) {
    hdfsPickerRows.value = [];
    hdfsPickerTotal.value = 0;
    return;
  }
  if (hdfsPickerVisible.value) loadHdfsPickerFiles();
}

async function loadHdfsPickerFiles() {
  if (!hdfsDatasourceId.value) return;
  hdfsPickerLoading.value = true;
  try {
    const res = await listFileResource({
      pageNum: hdfsPickerPageNum.value,
      pageSize: hdfsPickerPageSize,
      datasourceId: hdfsDatasourceId.value,
      path: hdfsPickerPath.value,
      fileName: hdfsPickerFileKeyword.value.trim(),
    });
    const data = res?.data || {};
    const rows = Array.isArray(data.rows)
      ? data.rows
      : Array.isArray(data)
      ? data
      : [];
    hdfsPickerRows.value = rows;
    hdfsPickerTotal.value = Number(data.total || 0);
  } finally {
    hdfsPickerLoading.value = false;
  }
}

function searchHdfsPickerFiles() {
  hdfsPickerPageNum.value = 1;
  loadHdfsPickerFiles();
}

function openHdfsPicker() {
  hdfsPickerPath.value = "/";
  hdfsPickerSelection.value = [];
  hdfsPickerPageNum.value = 1;
  hdfsPickerFileKeyword.value = "";
  hdfsPickerVisible.value = true;
  if (hdfsDatasourceId.value) loadHdfsPickerFiles();
}

function handleHdfsPathChange(path) {
  hdfsPickerPath.value = path || "/";
  hdfsPickerPageNum.value = 1;
  loadHdfsPickerFiles();
}

async function confirmHdfsFiles() {
  const selectedFiles = hdfsPickerSelection.value.filter(
    (row) => !isDirectoryRow(row) && !isHdfsFileAdded(row)
  );
  hdfsPickerVisible.value = false;

  await Promise.all(
    selectedFiles.map(async (row) => {
      const path = row.path || row.filePath || row.name;
      const name =
        row.name ||
        String(path || "")
          .split("/")
          .pop();
      if (!path || !name) return;

      const file = addFile({
        name,
        type: row.fileType,
        size: row.size,
        source: "系统文件",
        sourcePath: path,
        sourceKey: hdfsFileKey(row),
        hdfsFile: resolveHdfsFilePath(path),
        status: "解析中",
      });

      if (!file) return;

      try {
        const result = await getCsvColumn({
          file: file.hdfsFile,
          hdfsPath: fileImportHdfsPath(),
        });
        const data = result?.data;
        if (
          !data?.csvFile ||
          !Array.isArray(data.columnList) ||
          !data.columnList.length
        ) {
          throw new Error("未识别到字段");
        }

        Object.assign(file, {
          readerType: "csv",
          hdfsFile: data.csvFile,
          status: "已解析",
          fields: toFields(data.columnList),
        });
      } catch (error) {
        console.error("解析文件失败:", error);
        file.status = "解析失败";
      }
    })
  );
}

function removeFile(index) {
  form.files.splice(index, 1);
  if (fieldFileIndex.value >= form.files.length) {
    fieldFileIndex.value = Math.max(0, form.files.length - 1);
  }
}

function checkPassed(label) {
  return checks.value.find((item) => item.label === label)?.ok;
}

async function next() {
  if (step.value === 0) {
    await formRef.value.validateField([
      "name",
      "personCharge",
      "contactNumber",
    ]);
  }
  if (step.value === 1 && !checkPassed("文件解析"))
    return ElMessage.warning("请至少上传并解析一个文件");
  if (
    step.value === 2 &&
    (!checkPassed("字段配置") || !checkPassed("合并与写入顺序"))
  )
    return ElMessage.warning("请先完成结构确认");
  if (
    step.value === 3 &&
    (!checkPassed("目标表分组") ||
      !checkPassed("目标表命名") ||
      !checkPassed("目标数据源"))
  )
    return ElMessage.warning("请先完成目标数据源和目标表配置");
  step.value += 1;
}

function normalizeTargetDatasource(datasource) {
  if (!datasource) return datasource;
  return {
    ...datasource,
    datasourceId: datasource.datasourceId ?? datasource.id,
  };
}

function buildGraph() {
  const nodes = [];
  const relations = [];
  const writerDatasource = normalizeTargetDatasource(form.targetDatasource);
  let order = 0;

  form.files.forEach((file) => {
    const readerCode = `file-reader-${order}`;
    const writerCode = `file-writer-${order}`;
    const columns = file.fields.map((field) => ({
      columnName: field.columnName,
      value: field.columnName,
      type: field.type,
    }));
    const isExcelReader = file.readerType === "excel";

    nodes.push({
      code: readerCode,
      version: 1,
      name: `${file.name}-读取`,
      taskType: "SPARK",
      componentType: isExcelReader ? "2" : "4",
      taskParams: isExcelReader
        ? {
            excelFile: file.hdfsFile,
            sheetName: file.sheetName,
            startColumn: 1,
            startData: 2,
            columns,
          }
        : { csvFile: file.hdfsFile, startColumn: 1, startData: 2, columns },
    });

    nodes.push({
      code: writerCode,
      version: 1,
      name: `${file.targetTable}-写入`,
      taskType: "SPARK",
      componentType: "91",
      taskParams: {
        writerDatasource,
        columns: file.fields.map((field) => field.columnName),
        target_columns: file.fields.map((field) => field.columnName),
        columnTypes: file.fields.map((field) => field.type),
        target_table_name: file.targetTable,
        writeModeType: 2,
        batchSize: 5000,
        preSql: "",
        postSql: "",
      },
    });

    relations.push({
      preTaskCode: readerCode,
      preTaskVersion: 1,
      postTaskCode: writerCode,
      postTaskVersion: 1,
    });
    order += 1;
  });

  return { nodes, relations };
}

async function save() {
  if (!canSubmit.value) return;
  saving.value = true;

  try {
    const graph = buildGraph();
    const fileImport = {
      importKey: form.importKey,
      files: form.files,
      targetDatasourceId: form.targetDatasourceId,
      targetDatasource: normalizeTargetDatasource(form.targetDatasource),
      failurePolicy: "FILE_CONTINUE",
      maxFileSizeMb: 500,
    };

    const payload = {
      id: form.id,
      name: form.name,
      personCharge: form.personCharge,
      contactNumber: form.contactNumber,
      releaseState: form.releaseState,
      description: form.description,
      remark: form.remark,
      runMode: form.runMode,
      crontab: form.runMode === "2" ? form.crontab : "",
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
      locations: [{ x: 0, y: 0 }],
      taskDefinitionList: JSON.stringify(graph.nodes),
      taskRelationJson: JSON.stringify(graph.relations),
      draftJson: JSON.stringify({ taskType: "SPARK", fileImport }),
    };

    if (form.id) await updateFileImportTask(payload, {});
    else await createFileImportTask(payload);

    ElMessage.success("保存成功");
    router.go(-1);
  } finally {
    saving.value = false;
  }
}

onMounted(async () => {
  const [, users] = await Promise.all([loadDatasources(), deptUserTree()]);
  userList.value = users.data || [];

  resetForm();
  if (route.query.id) {
    const res = await etlTask(route.query.id);
    const task = res.data || {};
    let draft = {};
    try {
      draft = task.draftJson ? JSON.parse(task.draftJson) : {};
    } catch {
      ElMessage.error("任务配置解析失败，无法打开配置页");
      return;
    }

    Object.assign(form, {
      id: task.id,
      name: task.name,
      personCharge: task.personCharge != null && task.personCharge !== "" ? Number(task.personCharge) : "",
      contactNumber: task.contactNumber || "",
      releaseState: task.releaseState || task.status || "0",
      description: task.description,
      remark: task.remark || "",
      runMode: task.runMode || "1",
      crontab: task.crontab || "0 0 2 * * ?",
      ...(draft.fileImport || {}),
    });

    form.importKey ||= createImportKey();
    form.files = (form.files || []).map((file) => ({
      ...file,
      fields: file.fields || [],
    }));
    selectDatasource(form.targetDatasourceId);
  }
});
</script>

<style lang="scss" scoped>
.custom-card {
  width: 100%;
  height: 100px;
  padding: 34px 177px 26px 189px;
  background: var(--qt-surface-background);
  box-sizing: border-box;
  margin-bottom: 15px;
}

.pagecont-top {
  position: relative;
  background-color: var(--qt-surface-background);
  padding-bottom: 70px;
  min-height: 72vh;
}

.button-style {
  position: absolute;
  right: 30px;
  bottom: 20px;
}

.infotop {
}

.main {
  background-color: var(--qt-surface-background);
  padding: 0 25px;
  overflow: auto;

}

.flex-items-center {
  display: flex;
  align-items: center;
}

.h2-titles {
  white-space: nowrap;
}

.asset-hint {
  display: flex;
  align-items: center;
  font-size: var(--qt-font-size-base);
  line-height: 22px;
  font-family: Microsoft YaHei-Regular;
  color: #888;
  height: 32px;
  margin-left: 10px;

  .desc-icon {
    margin-right: 3px;
    height: 16px;
    width: 16px;
    color: #888;
  }
}

.module-body {
  display: flex;
  overflow: hidden;
}

.technical-info {
  display: flex;
  overflow: hidden;
}

.column-box {
  overflow: hidden;
  border: 1px solid #e6e6e6;
  display: flex;
  flex-direction: column;

  &:first-child {
    width: 240px;
    border-right: 0;
  }

  &:nth-child(2) {
    flex: 1;
  }
}

.box-title {
  background-color: #f6f8fa;
  padding-left: var(--qt-space-5);
  font-size: var(--qt-font-size-base);
  line-height: 32px;
  font-weight: 600;
  color: #747678;
}

.box-content {
  flex: 1;
  padding: 10px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.structure-file-item {
  display: flex;
  position: relative;
  flex-direction: column;
  width: 100%;
  margin-bottom: var(--qt-space-2);
  padding: 10px 32px 10px 10px;
  border: 1px solid var(--qt-border-color);
  border-radius: var(--qt-radius-small);
  background: var(--qt-surface-background);
  color: #303133;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: rgba(var(--qt-primary-rgb), 1);
    box-shadow: 0 2px 8px rgba(var(--qt-primary-rgb), 0.15);
  }

  &.active {
    border: 1px solid rgba(232, 232, 232, 0.45);
    background-image: linear-gradient(
      180deg,
      rgba(255, 255, 255, 0) 0,
      var(--qt-primary-light) 100%
    );
  }

  .structure-file-check {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    right: 11px;
    width: 14px;
    height: 14px;
    border: 4px solid rgba(var(--qt-primary-rgb), 1);
    border-radius: 50%;
    background-color: var(--qt-surface-background);
    color: transparent;
    font-size: 0;
    line-height: 0;

    :deep(.el-icon) {
      display: none;
    }
  }
}

.structure-file-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: var(--qt-font-size-base);
  color: #000000;
  line-height: 20px;
}

.structure-file-meta {
  margin-top: var(--qt-space-1);
  color: rgba(0, 0, 0, 0.65);
  font-size: 12px;
  line-height: 18px;
}

.database-info-panel {
  border: 1px solid var(--qt-border-color);
}

.database-info-panel .h2-titles {
  margin: 0;
  padding: 10px var(--qt-space-3);
  border-bottom: 1px solid var(--qt-border-color);
}

.database-info-panel .el-row {
  padding: 18px var(--qt-space-3) var(--qt-space-1);
}

.target-datasource-form {
  width: 620px;
}

.target-datasource-form :deep(.el-form-item) {
  width: 100%;
  margin-bottom: 0;
}

.target-table-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 22px;
}

.target-table-toolbar .toolbar-btns {
  display: flex;
}

.target-table-toolbar .text-muted {
  flex: 1;
}

.target-table-cell {
  min-height: var(--qt-table-row-height);
}

.target-config :deep(.el-table__body .el-link:focus),
.target-config :deep(.el-table__body .el-button:focus) {
  outline: none;
}

.single-table-label {
  margin-top: 3px;
  color: var(--el-color-primary);
  font-size: 12px;
}

:global(.file-import-merge-dialog) {
  width: 460px;
}

:global(.file-import-structure-check-dialog) {
  width: 520px;
}

:global(.merge-target-dialog-tip),
:global(.merge-check-error) {
  padding: 10px var(--qt-space-3);
  border: 1px solid var(--el-color-primary-light-7);
  background: var(--el-color-primary-light-9);
  color: var(--el-text-color-regular);
  line-height: 1.7;
}

:global(.merge-check-error) {
  border-color: var(--el-color-danger-light-7);
  background: var(--el-color-danger-light-9);
  color: var(--el-color-danger);
}

:global(.merge-target-dialog-order-title) {
  margin: 14px 0 6px;
  font-weight: var(--qt-font-weight-medium);
  color: var(--el-text-color-primary);
  font-size: var(--qt-font-size-base);
}

:global(.merge-target-dialog-order) {
  color: var(--el-text-color-regular);
  line-height: 1.8;
  font-size: var(--qt-font-size-base);
}

:global(.merge-check-table) {
  width: 100%;
  margin-top: var(--qt-space-3);
  border-collapse: collapse;
  color: var(--el-text-color-regular);
  font-size: 12px;
}

:global(.merge-check-table th),
:global(.merge-check-table td) {
  padding: var(--qt-space-2) 10px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  text-align: left;
}

:global(.merge-check-table th) {
  background: var(--el-fill-color-light);
  font-weight: var(--qt-font-weight-medium);
  color: var(--el-text-color-primary);
}

:global(.merge-check-result) {
  display: inline-block;
  padding: 2px 6px;
  border-radius: var(--qt-radius-small);
}

:global(.merge-check-result--error) {
  background: var(--el-color-danger-light-9);
  color: var(--el-color-danger);
}

:global(.merge-check-result--success) {
  background: var(--el-color-success-light-9);
  color: var(--el-color-success);
}

.qt-dict-tag-span {
  display: inline-flex !important;
  gap: 5px;
  align-items: center;
  padding: 2px 6px;
  font-size: 12px;
  border-radius: 3px;
  border: none;

  &.pass {
    color: var(--el-color-success);
    background: var(--el-color-success-light-9);
  }

  &.fail {
    color: var(--el-color-danger);
    background: var(--el-color-danger-light-9);
  }

  &.warn {
    color: var(--el-color-warning);
    background: var(--el-color-warning-light-9);
  }

  &.skipped {
    color: var(--el-color-info);
    background: var(--el-color-info-light-9);
  }

  .el-tag-icon-text {
    display: inline-flex;
    gap: var(--qt-space-1);
    align-items: center;
    font-size: 13px;
  }

  .el-tag-icon {
    width: 14px;
    height: 14px;
    margin-right: var(--qt-space-1);
    vertical-align: -2px;
  }
}

.search-bar {
  display: flex;
  justify-content: flex-end;
  padding-bottom: 10px;
  background-color: var(--qt-surface-background);

  .content-search-input {
    width: 320px;
    :deep(.el-input__wrapper) {
      box-shadow: 0 0 0 1px var(--qt-border-color) inset !important;
      &.is-focus {
        box-shadow: 0 0 0 1px var(--el-color-primary) inset !important;
      }
    }
  }
}

.hdfs-picker-left-box {
  width: 350px !important;
  border-right: 0 !important;

  .box-content {
    padding: 0 !important;
  }

  :deep(.left-pane) {
    width: 100% !important;
    height: 100% !important;
    margin-left: 0 !important;
    background-color: var(--qt-surface-background) !important;

    .left-tree {
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      box-shadow: none !important;

      .head-container:first-child {
        padding: 0 10px 0px;
        margin-bottom: 0px;
      }

      .tree-wrapper {
        flex: 1;
        overflow: auto;
        padding: 0 5px;
      }

      .el-tree {
        background-color: transparent;
      }

      .el-input__wrapper {
        box-shadow: 0 0 0 1px var(--qt-border-color) inset !important;
        &.is-focus {
          box-shadow: 0 0 0 1px var(--el-color-primary) inset !important;
        }
      }
    }
  }
  :deep(.resize-bar) {
    display: none;
  }
}

.hdfs-picker-container {
  min-height: 460px;
  height: 55vh;
}

.hdfs-picker-empty {
  width: 100%;
}

.pagination-container {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
}

.action-btn {
  pointer-events: hover;

  .svg-icon {
    font-size: var(--qt-font-size-base);
    margin-right: var(--qt-space-1);
  }
}

.hdfs-picker-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.datasource-form-item {
  margin-bottom: 0;
}

.datasource-list-select {
  width: 260px;
}

.hdfs-search-bar {
  padding-bottom: 0;
}

.structure-confirm-body {
  min-height: 430px;
}

.box-content-scrollable {
  overflow-y: auto;
}

.box-content-scrollable-padded {
  overflow-y: auto;
  padding: 0 10px;
}

.target-config-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.merge-target-input-wrap {
  margin-top: 15px;
}
</style>
