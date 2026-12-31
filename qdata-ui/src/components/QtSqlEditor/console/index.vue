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
    <div class="container console" :style="{ height: `${currHeight}px` }">
        <div class="move" @mousedown="resizeCurrDialog"></div>
        <div class="container-header">
            <span class="title">{{ currItem.name }}</span>
            <span class="close" @click="closeCurrDialog">
                <el-icon>
                    <Minus />
                </el-icon>
            </span>
        </div>
        <div class="container-content">
            <template v-if="currItem.type == 'console'">
                <div class="console-view" v-loading="consoleLoading">
                    <div v-if="hasConsoleLog" class="codeEdit" style="width: 100%">
                        <CodeShow
                            v-model="currCode.log"
                            enableMiniMap
                            enableAutoScroll
                            language="javalog"
                            :config="codeConfig"
                        />
                    </div>
                    <div v-else class="emptyBg console-empty-state">
                        <span class="empty-bg-image" aria-hidden="true"></span>
                        <p style="color: var(--qt-text-secondary); font-size: var(--qt-font-size-base)">暂无日志</p>
                    </div>
                </div>
            </template>
            <template v-if="currItem.type == 'result'">
                <div class="result-view">
                    <el-row :gutter="10" class="btn-style pb15">
                        <el-button
                            :disabled="!(currItem.data?.data?.length > 0)"
                            type="warning"
                            plain
                            icon="Download"
                            @click="handleExport"
                            :loading="downloadLoading"
                            >导出</el-button
                        >
                    </el-row>

                    <div v-if="localData.data && localData.data.length" class="result-table">
                        <el-table
                            :data="localData.data"
                            stripe
                            style="width: 100%"
                            v-loading="loading"
                        >
                            <!-- 动态生成列 -->
                            <template v-for="column in localData.columnList" :key="column">
                                <el-table-column
                                    :prop="column"
                                    :label="column"
                                    align="center"
                                    :min-width="180"
                                    :show-overflow-tooltip="{ effect: 'light' }"
                                />
                            </template>
                            <template #empty>
                                <div class="emptyBg console-empty-state table-empty-state">
                                    <span class="empty-bg-image" aria-hidden="true"></span>
                                    <p>暂无记录</p>
                                </div>
                            </template>
                        </el-table>
                        <div v-if="localData.total">
                            <pagination
                                v-show="localData.total > 0"
                                :total="localData.total"
                                v-model:page="localData.pageNum"
                                v-model:limit="localData.pageSize"
                                @pagination="handlePagination"
                            />
                        </div>
                    </div>
                    <div v-else class="emptyBg console-empty-state result-empty">
                        <span class="empty-bg-image" aria-hidden="true"></span>
                        <p style="color: var(--qt-text-secondary); font-size: var(--qt-font-size-base)">暂无数据</p>
                    </div>
                </div>
            </template>
            <template v-if="currItem.type == 'history'">
                <el-row :gutter="10" class="btn-style pb15">
                    <el-button type="primary" plain icon="Refresh" @click="fetchHistory"
                        >刷新</el-button
                    >
                </el-row>
                <div class="history-view">
                    <qt-table ref="historyTableRef" v-bind="historyTableStore">
                        <template #empty>
                            <div class="emptyBg console-empty-state table-empty-state">
                                <span class="empty-bg-image" aria-hidden="true"></span>
                                <p>暂无记录</p>
                            </div>
                        </template>
                        <template #action="scope">
                            <el-button
                                link
                                type="primary"
                                :disabled="isDelayStatus(scope.row)"
                                @click="viewLogDetail(scope.row)"
                            >
                                <el-icon><View /></el-icon> 查看日志
                            </el-button>
                            <el-button
                                link
                                type="warning"
                                :disabled="isDelayStatus(scope.row)"
                                @click="downloadLog(scope.row)"
                                @mousedown="(e) => e.preventDefault()"
                            >
                                <el-icon><Download /></el-icon> 下载日志
                            </el-button>
                        </template>
                    </qt-table>
                </div>
            </template>
            <slot v-else />
        </div>
    </div>

    <!-- Log Detail Dialog -->
    <el-dialog
        v-model="logDialogVisible"
        :title="logTitle"
        width="1200px"
        draggable
        destroy-on-close
    >
        <div class="log-detail-content">
            <div v-if="logLoading" class="log-loading-container">
                <el-skeleton :rows="10" animated class="log-skeleton" />
            </div>
            <div v-else v-html="formattedText"></div>
        </div>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="closeLogDialog">关闭</el-button>
            </div>
        </template>
    </el-dialog>
</template>
<script setup name="EditorConsole">
    import { ref, computed, watch, reactive, onMounted, onBeforeUnmount, getCurrentInstance } from 'vue';
    import { ElMessage, ElMessageBox, ElNotification } from 'element-plus';
    import CodeShow from '@/components/QtSqlEditor/editorShow/index.vue';
    import Pagination from '@/components/QtPagination/index.vue';
    import { getRunTaskInstance } from '@/api/dpp/task/index.js';
    // 后端 POST /dpp/etlTaskInstance/getLog/{id}，按任务实例 ID 取日志
    import { getSeaTunnelLiveLog as getTaskInstanceLog } from '@/api/dpp/instance/seatunnelLiveLog.js';
    import {
        listDppEtlNodeInstance,
        logDetailCat,
        getLastLog
    } from '@/api/dpp/instance/integratio.js';
    import { executeSqlQuery } from '@/api/da/dataSource/dataSource';
    import QtTable from '@/components/QtTable/index.vue';
    // #region curr弹框拖拽
    const currHeight = ref(345); // 初始左侧宽度
    const isCurrResizing = ref(false); // 判断是否正在拖拽
    let startY = 0; // 鼠标按下时的初始位置
    const resizeCurrDialog = (event) => {
        isCurrResizing.value = true;
        startY = event.clientY;
        // 使用 requestAnimationFrame 减少重绘频率
        document.addEventListener('mousemove', updateCurrResize);
        document.addEventListener('mouseup', stopCurrResize);
    };
    const updateCurrResize = (event) => {
        if (isCurrResizing.value) {
            const delta = startY - event.clientY; // 计算鼠标移动距离
            currHeight.value += delta; // 修改左侧宽度
            startY = event.clientY; // 更新起始位置
            if (currHeight.value > 720) {
                currHeight.value = 720;
                return;
            } else if (currHeight.value < 150) {
                currHeight.value = 150;
                return;
            }
            // 使用 requestAnimationFrame 来减少页面重绘频率
            requestAnimationFrame(() => {});
        }
    };
    const stopCurrResize = () => {
        isCurrResizing.value = false;
        document.removeEventListener('mousemove', resizeCurrDialog);
        document.removeEventListener('mouseup', stopCurrResize);
    };
    // #endregion
    const props = defineProps({
        currValue: {
            type: Object,
            default: () => {
                return {
                    name: '',
                    data: {
                        id: '',
                        sqlText: '',
                        pageNum: 1,
                        pageSize: 20,
                        data: [],
                        total: 0
                    }
                };
            }
        }
    });
    const emits = defineEmits(['close', 'runInstance']);
    const closeCurrDialog = () => {
        // 关闭控制台时停止日志跟随，避免后台空跑轮询
        logSeq++;
        stopLogFollow();
        emits('close');
    };

    // 本地数据存储
    const localData = ref({
        id: props.currValue.data?.id || '',
        dbName: props.currValue.data?.dbName,
        sqlText: props.currValue.data?.sqlText || '',
        pageNum: 1,
        pageSize: 20,
        data: [],
        total: 0,
        columnList: []
    });

    // 数据加载状态
    const loading = ref(false);

    // 获取数据的函数
    const fetchData = async () => {
        if (!localData.value.id) return;

        loading.value = true;
        try {
            const res = await executeSqlQuery({
                id: localData.value.id,
                dbName: localData.value.dbName,
                sqlText: localData.value.sqlText,
                pageNum: localData.value.pageNum,
                pageSize: localData.value.pageSize
            });

            if (res.code === 200) {
                const dataList = Array.isArray(res.data.data) ? [...res.data.data] : [];
                const columnList = dataList.length > 0 ? Object.keys(dataList[0]) : [];

                localData.value = {
                    ...localData.value,
                    ...res.data,
                    data: dataList,
                    columnList: columnList,
                    total: res.data.total || 0
                };
            } else {
                ElMessage.warning(res.msg || '查询失败');
            }
        } catch (error) {
            console.error('查询失败:', error);
            ElMessage.warning('查询失败，请联系管理员！');
        } finally {
            loading.value = false;
        }
    };

    // 监听外部数据变化
    watch(
        () => props.currValue,
        (newValue, oldValue) => {
            if (newValue && newValue.type === 'result' && newValue.data) {
                const dataList = Array.isArray(newValue.data.data) ? [...newValue.data.data] : [];
                const columnList = dataList.length > 0 ? Object.keys(dataList[0]) : [];

                localData.value = {
                    ...localData.value,
                    id: newValue.data.id || '',
                    dbName: newValue.data.dbName,
                    sqlText: newValue.data.sqlText || '',
                    pageNum: newValue.data.pageNum || 1,
                    pageSize: newValue.data.pageSize || 20,
                    data: dataList,
                    total: newValue.data.total || 0,
                    columnList
                };
            }
        },
        { deep: true, immediate: true }
    );

    // 监听历史记录面板的 id 变化，确保参数就绪后刷新
    watch(
        () => props.currValue,
        (newValue, oldValue) => {
            if (newValue?.type === 'history' && newValue?.id && newValue?.id !== oldValue?.id) {
                historyTableStore.params = {
                    taskType: 3,
                    nodeCode: newValue.id
                };
            }
        },
        { deep: true }
    );

    // 切换任务时作废上一轮的任务实例轮询与日志请求
    watch(
        () => props.currValue?.data?.id,
        () => {
            logSeq++;
            stopLogFollow();
        }
    );

    // 切走控制台时暂停跟随，切回来继续跟随当前实例，日志衔接不中断
    watch(
        () => props.currValue?.type,
        (type) => {
            if (type !== 'console') {
                stopLogFollow();
                return;
            }
            if (isFollowingLog || !followedInstanceId) return;
            // 只在同一个任务节点下恢复，切到别的任务不续接
            const nodeCode = currItem.value?.data?.code || '';
            if (followNodeCode && nodeCode && nodeCode !== followNodeCode) return;
            const seq = ++logSeq;
            followTaskInstanceLog(followedInstanceId, seq);
        }
    );

    onBeforeUnmount(() => {
        // 让还在等待实例的轮询尽早退出
        logSeq++;
        stopLogFollow();
    });
    // 处理分页变化
    const handlePagination = (pageNum, pageSize) => {
        localData.value.pageNum = pageNum;
        localData.value.pageSize = pageSize;
        fetchData();
    };

    // 保留 currItem 计算属性用于其他用途
    const currItem = computed(() => {
        return props.currValue;
    });
    const currCode = ref({
        log: ''
    });
    const codeConfig = {
        readOnly: true,
        domReadOnly: true,
        renderLineHighlight: 'none',
        occurrencesHighlight: false,
        selectionHighlight: false,
        matchBrackets: 'never',
        cursorStyle: 'line-thin',
        cursorBlinking: 'solid',
        hideCursorInOverviewRuler: true,
        overviewRulerLanes: 0
    };
    const hasConsoleLog = computed(() => {
        return !!(currCode.value.log && currCode.value.log.trim());
    });
    const consoleLoading = ref(false);
    // 日志请求序号：重新执行任务或切换任务后，丢弃上一轮的响应
    let logSeq = 0;
    // 任务实例轮询配置：2 秒一次，最多等 2 分钟
    const RUN_LOG_POLL_INTERVAL = 2000;
    const RUN_LOG_POLL_TIMEOUT = 2 * 60 * 1000;
    // 拿到实例后的日志跟随配置：3 秒一次，静默刷新（参考 taskLog.vue）
    const RUN_LOG_FOLLOW_INTERVAL = 3000;
    const RUN_LOG_FOLLOW_TIMEOUT = 60 * 60 * 1000;
    const RUNNING_STATUSES = ['0', '1', '2', '4', '12', '14', '15', '17'];
    const FINISHED_STATUSES = ['5', '6', '7', '9'];
    // 日志跟随定时器
    let logFollowTimer = null;
    // 正在跟随的任务实例 ID，用于切走再切回控制台时恢复轮询
    let followedInstanceId = '';
    let followNodeCode = '';
    let isFollowingLog = false;

    // Get proxy for modal and download
    const { proxy } = getCurrentInstance();

    // Execution history data structures
    const historyTableRef = ref(null);

    // Get dictionary data for status and command type - matching developTask/index.vue
    const dicts = proxy.useDict('dpp_etl_node_instance', 'dpp_etl_task_instance_command_type');

    // History table configuration - exact match to developTask/index.vue pattern
    const historyTableStore = reactive({
        config: {
            sort: true,
            table: {
                stripe: true,
                rowKey: 'id',
                defaultSort: { prop: 'create_time', order: 'descending' }
            }
        },
        columns: [
            {
                label: '编号',
                prop: 'id',
                sortable: true,
                width: 100
            },
            {
                label: '节点实例名称',
                prop: 'name',
                align: 'left',
                width: 300,
                showOverflowTooltip: { effect: 'light' }
            },
            {
                label: '任务名称',
                prop: 'taskInstanceName',
                width: 400,
                showOverflowTooltip: { effect: 'light' }
            },
            {
                label: '执行类型',
                prop: 'commandType',
                width: 120,
                dict: 'dpp_etl_task_instance_command_type'
            },
            {
                label: '执行状态',
                prop: 'status',
                width: 100,
                dict: 'dpp_etl_node_instance'
            },
            {
                label: '开始时间',
                prop: 'startTime',
                width: 160,
                date: true,
                sortable: true,
                slot: 'start-time'
            },
            {
                label: '结束时间',
                prop: 'endTime',
                width: 160,
                date: true,
                sortable: true,
                slot: 'end-time',
                sortable: 'custom'
            },
            {
                label: '责任人',
                prop: 'personChargeName',
                width: 100
            },
            {
                label: '创建人',
                prop: 'createBy',
                width: 100,
                showOverflowTooltip: true
            },
            {
                label: '创建时间',
                prop: 'createTime',
                sortable: true,
                sortableKey: 'create_time',
                date: true,
                width: 160
            },
            {
                label: '操作',
                width: 200,
                align: 'center',
                fixed: 'right',
                slot: 'action'
            }
        ],
        func: listDppEtlNodeInstance,
        events: {
            formatParams(params) {
                if (!params.time || !params.time.length) return params;
                const { time, ...other } = { ...params };
                other.startTime = `${time[0]} 00:00:00`;
                other.endTime = `${time[1]} 23:59:59`;
                return other;
            }
        },
        params: {
            taskType: 3,
            nodeCode: currItem.value.id
        }
    });

    // Handle search button click (refresh data)
    const resultTableRef = ref(null);

    const handleSearch = () => {
        // Refresh data by resetting to first page and calling pagination handler
        localData.value.pageNum = 1;
        fetchData();
    };

    // Loading state for export
    const downloadLoading = ref(false);

    // Calculate total files for export (5000 records per file)
    const totalFiles = computed(() => {
        const totalRecords = localData.value.total || localData.value.data?.length || 0;
        return Math.ceil(totalRecords / 5000);
    });

    // Export query results using server-side API
    const downloadMethod = () => {
        const pageSize = 5000;
        const total = localData.value.total || localData.value.data?.length || 0;
        let pageNum = 1;

        downloadLoading.value = true;

        if (total === 0) {
            ElNotification({
                title: '提示',
                message: '该表没有数据',
                type: 'info',
                duration: 2000
            });
            downloadLoading.value = false;
            return;
        }

        // Prepare export parameters
        const exportParams = {
            id: localData.value.id || '',
            dbName: localData.value.dbName,
            sqlText: localData.value.sqlText || '',
            pageSize,
            exportType: 0
        };

        // Export data in chunks of 5000 records per file
        while ((pageNum - 1) * pageSize < total) {
            exportParams.pageNum = pageNum;
            proxy.download2(
                '/da/dataSource/exportSqlQueryResult/export',
                exportParams,
                `${new Date().getTime()}_${pageNum}.xlsx`
            );
            pageNum++;
        }

        downloadLoading.value = false;
    };

    // Show export confirmation dialog
    const handleExport = () => {
        const totalRecords = localData.value.total || localData.value.data?.length || 0;
        const totalFilesCount = totalFiles.value;

        // Confirm export with user
        ElMessageBox.confirm(
            `是否导出总数为：<span style="color: rgb(0, 160, 233);">${totalRecords}</span>，以每5000数据一份文件进行导出，总共导出 ${totalFilesCount} 份？`,
            '提示',
            {
                dangerouslyUseHTMLString: true,
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }
        )
            .then(() => {
                downloadMethod();
            })
            .catch(() => {
                // User cancelled export
            });
    };

    // Log detail dialog
    const logDialogVisible = ref(false);
    const logTitle = ref('');
    const logLoading = ref(false);
    let msg = ref();

    // Format log text - matching developTask/index.vue pattern
    const formattedText = computed(() => {
        return typeof msg.value === 'string' ? msg.value.replace(/\n/g, '<br>') : '';
    });
    const fetchConsoleLog = async () => {
        if (!currItem.value || currItem.value.type !== 'console') {
            return;
        }
        const nodeCode = currItem.value?.data?.code || currItem.value?.id;
        const seq = ++logSeq;
        stopLogFollow();
        if (!nodeCode) {
            currCode.value.log = '';
            return;
        }
        consoleLoading.value = true;
        try {
            const response = await getLastLog(nodeCode);
            if (seq !== logSeq) return;
            if (response && typeof response.msg === 'string' && response.msg.trim()) {
                currCode.value.log = response.msg;
            } else {
                currCode.value.log = '';
            }
        } catch (error) {
            if (seq !== logSeq) return;
            console.error('获取日志失败', error);
            currCode.value.log = '获取日志失败';
        } finally {
            if (seq === logSeq) {
                consoleLoading.value = false;
            }
        }
    };

    /**
     * 轮询任务实例：任务启动后实例是异步创建的，这里最多等 2 分钟拿到实例 ID。
     * @param {String|Number} taskId 任务 ID
     * @param {Number} seq 请求序号，任务切换/控制台关闭后丢弃结果
     * @param {String} startTime 本次运行开始时间（yyyy-MM-dd HH:mm:ss），用于匹配本次运行实例
     * @returns {Promise<String>} 任务实例 ID，超时返回空串
     */
    async function pollRunTaskInstanceId(taskId, seq, startTime, triggerCode) {
        const deadline = Date.now() + RUN_LOG_POLL_TIMEOUT;
        while (Date.now() < deadline) {
            if (seq !== logSeq) return '';
            const response = await getRunTaskInstance({ taskId, startTime, triggerCode }).catch(() => null);
            const instanceId = response?.data?.id ?? '';
            if (instanceId) return instanceId;
            if (Date.now() + RUN_LOG_POLL_INTERVAL >= deadline) break;
            await new Promise((resolve) => setTimeout(resolve, RUN_LOG_POLL_INTERVAL));
        }
        return '';
    }

    /** 停止日志跟随 */
    function stopLogFollow() {
        isFollowingLog = false;
        if (logFollowTimer) {
            clearTimeout(logFollowTimer);
            logFollowTimer = null;
        }
    }

    /** 实例是否还在运行 */
    function isRunningStatus(status) {
        return RUNNING_STATUSES.includes(String(status ?? ''));
    }

    /** 实例是否已结束 */
    function isFinishedStatus(status) {
        return FINISHED_STATUSES.includes(String(status ?? ''));
    }

    /**
     * 判断日志是否有新内容：正常追加时长度变长；
     * 超长运行日志只返回最近部分时首行会后移，此时也需要刷新。
     */
    function isLogAdvanced(next, prev) {
        if (!next || next === prev) return false;
        if (next.length >= prev.length) return true;
        return next.split('\n')[0] !== (prev || '').split('\n')[0];
    }

    /**
     * 静默跟随任务实例日志：每 3 秒拉一次，内容有变化才写入，不显示 loading，
     * 编辑器内容变化后会自动滚到底部，整个过程对用户无感。
     * @param {String|Number} instanceId 任务实例 ID
     * @param {Number} seq 请求序号
     */
    function followTaskInstanceLog(instanceId, seq) {
        const deadline = Date.now() + RUN_LOG_FOLLOW_TIMEOUT;
        isFollowingLog = true;
        const tick = async () => {
            // 任务已切换、控制台已关闭或重新运行时，结束本轮跟随
            if (seq !== logSeq) {
                isFollowingLog = false;
                return;
            }
            let response = null;
            try {
                response = await getTaskInstanceLog(instanceId);
            } catch (error) {
                // 单次请求失败保留已有日志，下一轮继续
                if (seq !== logSeq) {
                    isFollowingLog = false;
                    return;
                }
                console.error('获取任务实例日志失败', error);
            }
            if (seq !== logSeq) {
                isFollowingLog = false;
                return;
            }
            const data = response?.data;
            const log = typeof data?.log === 'string' ? data.log : '';
            if (isLogAdvanced(log, currCode.value.log)) {
                currCode.value.log = log;
            }
            const status = data?.status;
            if (status != null) {
                emits('runInstance', isRunningStatus(status) ? instanceId : '');
            }
            // 实例结束（失败、成功、停止）后不再跟随
            if (isFinishedStatus(status) || (status && !isRunningStatus(status))) {
                followedInstanceId = '';
                stopLogFollow();
                return;
            }
            // 达到最长跟随时间后停止
            if (Date.now() >= deadline) {
                followedInstanceId = '';
                stopLogFollow();
                return;
            }
            logFollowTimer = setTimeout(tick, RUN_LOG_FOLLOW_INTERVAL);
        };
        tick();
    }

    /**
     * 执行任务后加载日志：轮询拿到任务实例 ID，再按实例 ID 渲染日志。
     * 2 分钟内拿不到实例（任务执行过快或启动失败）时回退到节点最近一次日志；
     * 拿到实例后先渲染首帧，再静默跟随直到实例结束。
     * @param {String|Number} taskId 任务 ID
     * @param {String} startTime 本次运行开始时间（yyyy-MM-dd HH:mm:ss）
     */
    async function loadRunLog(taskId, startTime, triggerCode) {
        const normalizedTaskId = String(taskId || '');
        const seq = ++logSeq;
        followedInstanceId = '';
        followNodeCode = currItem.value?.data?.code || '';
        stopLogFollow();
        if (!normalizedTaskId) return;
        consoleLoading.value = true;
        try {
            if (triggerCode != null) currCode.value.log = '';
            const instanceId = await pollRunTaskInstanceId(normalizedTaskId, seq, startTime, triggerCode);
            if (seq !== logSeq) return;
            if (!instanceId) {
                consoleLoading.value = false;
                // 指定触发编码时不能回退到其他执行的日志。
                if (triggerCode != null) {
                    proxy.$modal.msgWarning(proxy.$t('dpp.python.unconfirmed'));
                    return;
                }
                await fetchConsoleLog();
                return;
            }
            const response = await getTaskInstanceLog(instanceId);
            if (seq !== logSeq) return;
            // 首帧无条件覆盖，避免上一轮运行的日志残留
            const log = response?.data?.log;
            currCode.value.log = typeof log === 'string' ? log : '';
            // 首帧已渲染，关掉 loading，后续内容靠静默轮询追加
            consoleLoading.value = false;
            followedInstanceId = String(instanceId);
            followTaskInstanceLog(instanceId, seq);
        } catch (error) {
            if (seq !== logSeq) return;
            console.error('获取任务实例日志失败', error);
            if (!currCode.value.log) {
                currCode.value.log = '获取日志失败';
            }
        } finally {
            if (seq === logSeq) {
                consoleLoading.value = false;
            }
        }
    }

    // Fetch execution history
    const fetchHistory = () => {
        if (!currItem.value || !currItem.value.id) {
            proxy.$modal.msgWarning('无效的任务ID');
            return;
        }

        if (historyTableRef.value) {
            historyTableRef.value.getList();
        }
    };

    // 延时执行状态：任务尚未真正开始，无日志可查
    const DELAY_EXECUTION_STATUS = '12';
    const isDelayStatus = (row) => String(row?.status ?? '') === DELAY_EXECUTION_STATUS;

    // 按任务编码刷新执行历史记录
    const refreshHistory = (taskCode) => {
        const nodeCode = taskCode || currItem.value?.id || '';
        if (!nodeCode) return;
        historyTableStore.params = {
            taskType: 3,
            nodeCode
        };
        historyTableRef.value?.getList();
    };

    onMounted(() => {
        if (currItem.value.type == 'console') {
            fetchConsoleLog();
        }
    });
    // View log detail - matching developTask/index.vue pattern
    const viewLogDetail = (row) => {
        logTitle.value = `${row.name} - 日志详情`;
        msg.value = {};
        logDialogVisible.value = true;
        logLoading.value = true;

        logDetailCat(row.id)
            .then((response) => {
                if (response && response) {
                    msg.value = response.msg;
                } else {
                    msg.value = '暂无日志内容';
                }
            })
            .catch((error) => {
                console.error('获取日志详情失败', error);
                msg.value = '获取日志详情失败';
            })
            .finally(() => {
                logLoading.value = false;
            });
    };

    // Download log
    const downloadLog = (row) => {
        proxy.download(
            '/dpp/etlNodeInstance/downloadLog',
            {
                nodeInstanceId: row.id
            },
            `${row.name}.log`
        );
    };

    // Close log dialog
    const closeLogDialog = () => {
        logDialogVisible.value = false;
        msg.value = {};
        logTitle.value = '';
    };

    defineExpose({ currHeight, loadRunLog, refreshHistory });
</script>
<style lang="scss" scoped>
    .console {
        position: absolute;
        bottom: 0;
        left: 0;
        right: 0;
        user-select: auto;
        z-index: 999;
        height: 345px;
        display: block;
        //   border-radius: 5px;
        width: 100%;
        max-width: 100%;
        max-height: 720px;
        min-height: 40px;
        box-sizing: border-box;
        border: 1px solid rgba(0, 0, 0, 0.06);
        border-left: none;
        border-bottom: none;
        background-color: var(--qt-surface-background);

        .move {
            position: absolute;
            user-select: none;
            width: 100%;
            height: 10px;
            top: -5px;
            left: 0px;
            cursor: row-resize;
        }

        .container-header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            height: 40px;
            padding: 0 var(--qt-space-5);
            border-bottom: 1px solid rgb(147 147 147 / 6%);
            background-color: #f9f9f9;

            .title {
                overflow: visible;
                font-weight: var(--qt-font-weight-medium);
                font-size: 16px;
                font-family: xPingFang SC;
                white-space: nowrap;
                text-overflow: ellipsis;
                color: var(--qt-text-primary);
                display: flex;
                align-items: center;

                &::before {
                    display: inline-block;
                    content: '';
                    width: var(--qt-title-marker-width);
                    height: var(--qt-title-marker-height);
                    border-radius: var(--qt-title-marker-radius);
                    background: var(--qt-title-marker-color);
                    margin-right: var(--qt-title-marker-gap);
                }
            }

            .close {
                cursor: pointer;
                display: inline-flex;
                justify-content: center;
                align-items: center;
                width: var(--qt-control-height);
                height: var(--qt-control-height);
                border-radius: 50%;
                font-size: 16px;
                color: var(--el-color-primary);

                &:hover {
                    background-color: rgb(0, 0, 0, 0.06);
                }
            }
        }

        .container-content {
            height: calc(100% - 40px);
            overflow: hidden;
            background-color: var(--qt-surface-background);
            padding: 15px var(--qt-space-5);
            box-sizing: border-box;

            .console-empty-state {
                width: 100%;
                height: 100%;
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;

                .empty-bg-image {
                    width: min(214px, 35%);
                    max-height: calc(100% - 28px);
                    object-fit: contain;
                }

                p {
                    color: var(--qt-text-secondary);
                    margin: 0;
                    font-size: var(--qt-font-size-base);
                }
            }

            .table-empty-state {
                min-height: 210px;
            }

            .console-view {
                width: 100%;
                height: 100%;
                display: flex;
                background-color: var(--qt-surface-background);
                .emptyBg {
                    width: 100%;
                    height: 100%;
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    justify-content: center;

                    p {
                        color: var(--qt-text-secondary);
                        margin-top: 0px;
                    }
                }

                :deep(.leftTree) {
                    overflow-x: auto;

                    .console-tree {
                        background-color: var(--qt-surface-background);
                    }

                    //组织树 背景颜色 及右边线颜色
                    .console-tree.el-tree--highlight-current
                        .el-tree-node.is-current
                        > .el-tree-node__content {
                        background: var(--qt-primary-light) !important;
                        border: none;

                        .custom-tree-node {
                            .label,
                            .value {
                                color: var(--el-color-primary);
                            }
                        }
                    }

                    .el-tree-node__content {
                        position: relative;

                        .el-tree-node__expand-icon {
                            position: absolute;
                            right: 10px;
                            color: transparent;
                            font-size: 12px;

                            & > svg {
                                background: url('@/assets/modules/da/images/asset/arrow.png') no-repeat;
                                background-size: 100% 100%;
                            }
                        }
                    }

                    .el-tree-node__content {
                        height: 30px !important;
                    }

                    .custom-tree-node {
                        display: flex;
                        align-items: center;
                        padding: 0 var(--qt-space-5);

                        .icon {
                            color: #63e25c;
                        }

                        .label {
                            margin: 10px;
                        }
                    }
                }

                .codeEdit {
                    height: 100%;
                    position: relative;

                    .codeEdit-move {
                        position: absolute;
                        user-select: none;
                        width: 10px;
                        height: 100%;
                        top: 0px;
                        left: -5px;
                        cursor: col-resize;
                        transition: all var(--qt-motion-duration) ease;
                        border-right: 5px solid rgba(255, 255, 255, 0);
                        border-left: 5px solid rgba(255, 255, 255, 0);
                        z-index: 1;

                        &:hover {
                            border-right: 5px solid rgba(0, 0, 0, 0.1);
                            border-left: 5px solid rgba(0, 0, 0, 0.1);
                        }
                    }

                    .read-json-editor {
                        border-left: 1px solid rgba(0, 0, 0, 0.06);
                    }
                }
            }

            .result-view {
                width: 100%;
                height: 100%;
                padding: 0;
                display: flex;
                flex-direction: column;
                box-sizing: border-box;

                .result-header {
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    margin: 0;
                    padding: 0 0 10px 0;
                }

                .result-table {
                    flex: 1;
                    overflow: auto;
                    padding-right: 10px;
                }

                .el-table {
                    margin: 0;
                }

                .result-footer {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    padding: 10px 0;
                    margin-top: 10px;
                    border-top: 1px solid #ebeef5;
                }

                .result-empty {
                    margin-top: -110px;
                }
            }

            /* 统一按钮样式 - 遵循系统规范 */
            .result-header .el-button,
            .history-header .el-button {
                margin-right: var(--qt-space-2);
            }

            .history-view {
                width: 100%;
                height: 100%;
                position: relative;
                display: flex;
                flex-direction: column;
                padding: 0;

                :deep(.el-table__empty-block) {
                    min-height: 230px;
                }

                .history-header {
                    padding-bottom: 10px;
                    border-bottom: 1px solid #ebeef5;
                    background-color: transparent;
                }

                .el-table {
                    flex: 1;
                    overflow: auto;
                    padding-right: 10px;
                }

                .history-pagination {
                    padding: 10px 15px;
                    border-top: 1px solid #ebeef5;
                    background-color: #fafafa;
                    display: flex;
                    justify-content: flex-end;
                    align-items: center;
                }
            }

            .log-detail-content {
                max-height: 500px;
                overflow: auto;
                background-color: #f5f5f5;
                padding: 15px;
                border-radius: var(--qt-radius-medium);

                pre {
                    margin: 0;
                    font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
                    font-size: var(--qt-font-size-base);
                }
            }

            .log-loading-container {
                position: relative;
            }

            .log-skeleton {
                font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
                font-size: var(--qt-font-size-base);
            }

            :deep(.el-skeleton__row .el-skeleton__column) {
                height: 18px;
                margin-bottom: var(--qt-space-1);
            }

            :deep(.el-skeleton__row:last-child .el-skeleton__column) {
                margin-bottom: 0;
            }
        }

        .overflow-guard {
            background-color: red;
        }
    }
</style>
