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
    <el-dialog v-model="visible" :title="td('dpp.taskLog.taskExecutionLog', 'Task Execution Log')" :draggable="true" class="medium-dialog" @close="handleClose">
        <div class="graph-log-container" ref="containerRef" v-loading="loading">
            <!-- X6 picture above -->
            <div class="graph-container" ref="graphRef" :style="{ height: graphHeight + 'px' }"></div>
            <TeleportContainer />
            <!-- separator strip -->
            <div class="divider" @mousedown="startDrag"></div>
            <!-- Log below -->
            <div class="log-container" :style="{ height: logHeight + 'px' }">
                <div v-if="hasLogSummary" class="log-summary">
                    <div class="summary-item">
                        <span>{{ td('dpp.taskLog.inputRecords', 'Input') }}</span>
                        <strong>{{ displayMetric(logSummary.inputRecords) }}</strong>
                    </div>
                    <div class="summary-item">
                        <span>{{ td('dpp.taskLog.outputRecords', 'Output') }}</span>
                        <strong>{{ displayMetric(logSummary.outputRecords) }}</strong>
                    </div>
                    <div class="summary-item summary-node">
                        <span>{{ td('dpp.taskLog.nodeNames', 'Node') }}</span>
                        <strong>{{ displayNodes(logSummary.nodeNames) }}</strong>
                    </div>
                    <div class="summary-item">
                        <span>{{ td('dpp.taskLog.successCount', 'Succeeded') }}</span>
                        <strong>{{ displayMetric(logSummary.successCount) }}</strong>
                    </div>
                    <div class="summary-item">
                        <span>{{ td('dpp.taskLog.failedCount', 'Failed') }}</span>
                        <strong>{{ displayMetric(logSummary.failedCount) }}</strong>
                    </div>
                    <div class="summary-item">
                        <span>{{ td('dpp.taskLog.stoppedCount', 'Stopped') }}</span>
                        <strong>{{ displayMetric(logSummary.stoppedCount) }}</strong>
                    </div>
                </div>
                <el-scrollbar :style="{ height: logBodyHeight + 'px' }">
                    <pre class="log-text">{{ logContent }}</pre>
                </el-scrollbar>
            </div>
        </div>
        <template #footer>
            <div style="text-align: right">
                <el-button @click="handleClose">{{ td('common.button.close', 'Close') }}</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"
import { ref, computed, onBeforeUnmount, nextTick, defineComponent } from "vue";
import { Graph } from "@antv/x6";
import { ElMessage } from "element-plus";
import NodeView from "@/views/dpp/components/nodeView";
import { getLogByTaskInstanceId, getTaskInfo } from "@/api/dpp/task/etlTask";
import { register, getTeleport } from "@antv/x6-vue-shape";
import { baseConfig, cuPort } from "@/utils/graph";
import { DagreLayout } from '@antv/layout';

const { td } = useDefaultLang();
const TeleportContainer = defineComponent(getTeleport());

// state variables
const visible = ref(false);
const containerRef = ref(null);
const graphRef = ref(null);
const logContent = ref("");
const logSummary = ref({});
const polling = ref(false);
const graphHeight = ref(450);
const logHeight = ref(300);
let graph = null;

// Drag to adjust height
let startY = 0;
let startGraphHeight = 0;

const hasLogSummary = computed(() => {
    const summary = logSummary.value || {};
    return [
        summary.inputRecords,
        summary.outputRecords,
        summary.successCount,
        summary.failedCount,
        summary.stoppedCount,
    ].some((item) => item !== undefined && item !== null) || (Array.isArray(summary.nodeNames) && summary.nodeNames.length > 0);
});

const logBodyHeight = computed(() => Math.max(logHeight.value - (hasLogSummary.value ? 48 : 0), 120));

const displayMetric = (value) => {
    return value === undefined || value === null || value === "" ? "-" : value;
};

const displayNodes = (nodeNames) => {
    return Array.isArray(nodeNames) && nodeNames.length > 0 ? nodeNames.join(" / ") : "-";
};

const updateLogSummary = (data = {}) => {
    logSummary.value = {
        inputRecords: data.inputRecords,
        outputRecords: data.outputRecords,
        nodeNames: data.nodeNames,
        successCount: data.successCount,
        failedCount: data.failedCount,
        stoppedCount: data.stoppedCount,
    };
};

const startDrag = (e) => {
    e.preventDefault();
    startY = e.clientY;
    startGraphHeight = graphHeight.value;
    document.addEventListener("mousemove", onDrag);
    document.addEventListener("mouseup", stopDrag);
};

const onDrag = (e) => {
    const dy = e.clientY - startY;
    if (!containerRef.value) return;
    const containerHeight = containerRef.value.clientHeight;
    const newGraphHeight = startGraphHeight + dy;
    if (newGraphHeight < 100 || newGraphHeight > containerHeight - 100) return;
    graphHeight.value = newGraphHeight;
    logHeight.value = containerHeight - newGraphHeight - 8;
    resizeGraphHeight();
};

const stopDrag = () => {
    document.removeEventListener("mousemove", onDrag);
    document.removeEventListener("mouseup", stopDrag);
};

// Adjust graph height
const resizeGraphHeight = () => {
    nextTick(() => {
        if (graph && graphRef.value) {
            graph.resize(1120, graphHeight.value);
        }
    });
};

// Initialize X6 graph
const initGraph = () => {
    if (!graph) {
        register({
            shape: "vue-node",
            component: NodeView,
            getComponentProps(node) {
                return { getNode: () => node };
            },
        });

        graph = new Graph({
            container: graphRef.value,
            background: { color: "#f5f5f5" },
            autoResize: false,
            panning: true,
            ...baseConfig,
            mousewheel: { enabled: true, zoomAtMousePosition: true, minScale: 0.5, maxScale: 3 },
        });
    }
};

const renderGraph = (graph, savedData) => {
    if (!graph) return;
    graph.clearCells();
    if (!savedData) return;

    const taskList = Array.isArray(savedData.taskDefinitionList)
        ? savedData.taskDefinitionList
        : [];
    const relations = Array.isArray(savedData.taskRelationJson)
        ? savedData.taskRelationJson
        : [];

    // node
    const layoutNodes = taskList.map((task) => ({
        id: String(task.code), // Force conversion to string
        width: 36,
        height: 40,
        data: task,
    }));

    // Edge, the filter condition is changed to strictly judge null/undefined
    const layoutEdges = relations
        .filter(
            (rel) =>
                rel &&
                rel.preNodeCode != null &&
                rel.postNodeCode != null &&
                String(rel.preNodeCode) !== '0'
        )
        .map((rel) => ({
            source: String(rel.preNodeCode),
            target: String(rel.postNodeCode),
        }));

    // Dagre layout
    const dagreLayout = new DagreLayout({
        type: 'dagre',
        rankdir: 'LR',
        nodesep: 50,
        ranksep: 80,
    });

    dagreLayout.layout({
        nodes: layoutNodes,
        edges: layoutEdges,
    });

    // Add node
    layoutNodes.forEach((n) => {
        graph.addNode({
            id: n.id,
            shape: 'vue-node',
            component: NodeView,
            x: n.x || 0,
            y: n.y || 0,
            width: n.width,
            height: n.height,
            data: n.data,
            attrs: {
                body: { stroke: '#D3D8EA', strokeWidth: 1 },
            },
            ports: {
                ...cuPort,
                items: [
                    { group: 'left', id: 'port-left' },
                    { group: 'right', id: 'port-right' },
                ],
            },
        });
    });

    // Add edge
    layoutEdges.forEach((e) => {
        // Make sure the node exists before adding it
        const sourceNode = graph.getCellById(e.source);
        const targetNode = graph.getCellById(e.target);
        if (!sourceNode || !targetNode) return;

        graph.addEdge({
            source: { cell: e.source, port: 'port-right' },
            target: { cell: e.target, port: 'port-left' },
            attrs: {
                line: {
                    stroke: '#D3D8EA',
                    strokeWidth: 1,
                    targetMarker: { name: 'block', width: 12, height: 8 },
                },
            },
        });
    });
};

// Update node status
const updateGraphNodes = (graph, nodeInstanceList) => {
    if (!graph || !Array.isArray(nodeInstanceList)) return;
    const codeNodeMap = {};
    graph.getNodes().forEach((node) => {
        const code = node.getData()?.code;
        if (code) codeNodeMap[String(code)] = node;
    });
    nodeInstanceList.forEach((inst) => {
        const node = codeNodeMap[String(inst.nodeCode)];
        if (node) {
            const oldData = node.getData() || {};
            node.setData({ ...oldData, status: inst.status });
        }
    });
};

// Get task data
const getTask = async (taskId) => {
    const res = await getTaskInfo(taskId);
    renderGraph(graph, res.data);
    return res.data;
};

// Polling log
const fetchLog = async (taskId) => {
    if (!polling.value) return;
    const res = await getLogByTaskInstanceId({ taskInstanceId: taskId });
    const { status, log, nodeInstanceList } = res.data;
    logContent.value = log;
    updateLogSummary(res.data);
    updateGraphNodes(graph, nodeInstanceList);
    const s = Number(status);
    if ([5, 6, 7].includes(s)) {
        polling.value = false;
        return;
    }
    if (polling.value) setTimeout(() => fetchLog(taskId), 3000);
};
let loading = ref(false)
// Open pop-up window
const open = async (taskId) => {
    loading.value = true;
    visible.value = true;
    await nextTick();
    initGraph();
    const taskData = await getTask(taskId);
    updateGraphNodes(graph, taskData.nodeInstanceList);
    polling.value = true;
    await fetchLog(taskId);
    loading.value = false;

};

// Close pop-up window
const handleClose = () => {
    visible.value = false;
    polling.value = false;
    logContent.value = "";
    logSummary.value = {};
    if (graph) {
        graph.getEdges().forEach((e) => e.remove());
        graph.getNodes().forEach((n) => n.remove());
    }
};

// window resize
const handleResize = () => {
    if (!graph || !graphRef.value || !containerRef.value) return;
    const containerHeight = containerRef.value.clientHeight;
    logHeight.value = containerHeight - graphHeight.value - 8;
    resizeGraphHeight();
};

window.addEventListener("resize", handleResize);
onBeforeUnmount(() => {
    polling.value = false;
    window.removeEventListener("resize", handleResize);
});

defineExpose({ open });
</script>

<style scoped>
.graph-log-container {
    display: flex;
    flex-direction: column;
    gap: 8px;
    height: 660px;
}

.graph-container {
    border: 1px solid #ebeef5;
    border-radius: 3px;
}

.divider {
    height: 2px;
    cursor: row-resize;
    background-color: #ebeef5;

}

.log-container {
    border: 1px solid #ebeef5;
    border-radius: 3px;
    background: #000;
    color: #0f0;
    font-family: monospace;
    overflow: hidden;
}

.log-summary {
    display: grid;
    grid-template-columns: 88px 88px minmax(160px, 1fr) 76px 76px 76px;
    align-items: center;
    gap: 8px;
    min-height: 40px;
    padding: 6px 10px;
    border-bottom: 1px solid #1f2937;
    background: #111827;
    color: #d1d5db;
    font-family: Arial, sans-serif;
}

.summary-item {
    min-width: 0;
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    line-height: 18px;
}

.summary-item span {
    color: #9ca3af;
    white-space: nowrap;
}

.summary-item strong {
    min-width: 0;
    color: #f9fafb;
    font-size: 13px;
    font-weight: 600;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.summary-node {
    min-width: 0;
}

.log-text {
    margin: 0;
    padding: 10px;
    white-space: pre-wrap;
    word-wrap: break-word;
}

@media (max-width: 900px) {
    .log-summary {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .summary-node {
        grid-column: 1 / -1;
    }
}
</style>
