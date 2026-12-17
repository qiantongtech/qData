/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

package tech.qiantong.qdata.api.seatunnel.constants;

/**
 * SeaTunnel Zeta REST API v2 接口类型
 *
 * @author qData
 * @date 2026-11-06
 */
public enum SeaTunnelApiType {

    // ========================= 配置与元数据 =========================

    /**
     * 获取 Connector 的 OptionRule
     */
    GET_OPTION_RULES("1", "获取 Connector 的 OptionRule", "/option-rules", "GET"),

    /**
     * 加密配置
     */
    ENCRYPT_CONFIG("2", "加密配置", "/encrypt-config", "POST"),

    /**
     * 更新当前节点 tags
     */
    UPDATE_TAGS("3", "更新运行节点的 tags", "/update-tags", "POST"),

    // ========================= 集群监控 =========================

    /**
     * 返回 Zeta 集群概览
     */
    GET_OVERVIEW("10", "返回 Zeta 集群概览", "/overview", "GET"),

    /**
     * 查询 Worker 资源
     */
    GET_WORKERS("11", "查询 Worker 资源快照", "/resource/workers", "GET"),

    /**
     * 返回系统监控信息
     */
    GET_SYSTEM_MONITORING("12", "返回系统监控信息", "/system-monitoring-information", "GET"),

    // ========================= 作业查询 =========================

    /**
     * 查询运行中作业
     */
    GET_RUNNING_JOBS("20", "查询运行中作业", "/running-jobs", "GET"),

    /**
     * 查询运行中作业概要
     */
    GET_RUNNING_JOBS_SUMMARY("21", "查询运行中作业概要", "/running-jobs/summary", "GET"),

    /**
     * 查看 Pending 队列详细信息
     */
    GET_PENDING_JOBS("22", "查看 Pending 队列详细信息", "/pending-jobs", "GET"),

    /**
     * 返回作业详细信息
     */
    GET_JOB_INFO("23", "返回作业详细信息", "/job-info/{jobId}", "GET"),

    /**
     * 返回作业详细信息（已弃用）
     */
    GET_RUNNING_JOB("24", "返回作业详细信息（已弃用）", "/running-job/{jobId}", "GET"),

    /**
     * 查询已完成作业
     */
    GET_FINISHED_JOBS("25", "查询已完成作业", "/finished-jobs/{state}", "GET"),

    // ========================= 作业生命周期 =========================

    /**
     * 提交作业
     */
    SUBMIT_JOB("30", "提交作业", "/submit-job", "POST"),

    /**
     * 上传配置文件提交作业
     */
    SUBMIT_JOB_UPLOAD("31", "上传配置文件提交作业", "/submit-job/upload", "POST"),

    /**
     * 批量提交作业
     */
    SUBMIT_JOBS("32", "批量提交作业", "/submit-jobs", "POST"),

    /**
     * 停止作业
     */
    STOP_JOB("33", "停止作业", "/stop-job", "POST"),

    /**
     * 批量停止作业
     */
    STOP_JOBS("34", "批量停止作业", "/stop-jobs", "POST"),

    // ========================= 日志 =========================

    /**
     * 获取所有节点日志
     */
    GET_LOGS("40", "获取所有节点日志", "/logs", "GET"),

    /**
     * 获取单节点日志
     */
    GET_LOG("41", "获取单节点日志", "/log", "GET"),

    /**
     * 获取 logger 列表
     */
    GET_LOGGERS("42", "获取 logger 列表", "/loggers", "GET"),

    /**
     * 获取单个 logger 级别
     */
    GET_LOGGER("43", "获取单个 logger 级别", "/loggers/{name}", "GET"),

    /**
     * 修改单个 logger 级别
     */
    SET_LOGGER("44", "修改单个 logger 级别", "/loggers/{name}", "POST"),

    /**
     * 撤销单个 logger 运行时覆盖
     */
    DELETE_LOGGER("45", "撤销单个 logger 运行时覆盖", "/loggers/{name}", "DELETE"),

    // ========================= 指标 =========================

    /**
     * 获取节点指标
     */
    GET_METRICS("50", "获取节点指标", "/metrics", "GET"),

    /**
     * 获取节点指标（OpenMetrics）
     */
    GET_OPENMETRICS("51", "获取节点指标（OpenMetrics）", "/openmetrics", "GET"),

    // ========================= Checkpoint =========================

    /**
     * 获取作业 Checkpoint 概览
     */
    GET_CHECKPOINT_OVERVIEW("60", "获取作业 Checkpoint 概览", "/jobs/checkpoints/{jobId}", "GET"),

    /**
     * 获取作业 Checkpoint 历史
     */
    GET_CHECKPOINT_HISTORY("61", "获取作业 Checkpoint 历史", "/jobs/checkpoints/history/{jobId}", "GET"),

    // ========================= 实时可观测性 =========================

    /**
     * 列出运行作业 realtime 指标开关与窗口信息
     */
    GET_REALTIME_JOBS("70", "列出运行作业 realtime 指标开关与窗口信息", "/metrics/realtime/jobs", "GET"),

    /**
     * 获取作业 vertex 维度实时时序
     */
    GET_REALTIME_VERTICES("71", "获取作业 vertex 维度实时时序", "/metrics/realtime/jobs/{jobId}/vertices", "GET"),

    /**
     * 获取作业 edge 维度实时时序
     */
    GET_REALTIME_EDGES("72", "获取作业 edge 维度实时时序", "/metrics/realtime/jobs/{jobId}/edges", "GET"),

    ;

    /**
     * API 类型编号
     */
    private final String apiId;

    /**
     * 描述
     */
    private final String description;

    /**
     * URL 路径
     */
    private final String url;

    /**
     * HTTP 请求方法
     */
    private final String method;

    SeaTunnelApiType(String apiId, String description, String url, String method) {
        this.apiId = apiId;
        this.description = description;
        this.url = url;
        this.method = method;
    }

    public String getApiId() {
        return this.apiId;
    }

    public String getDescription() {
        return this.description;
    }

    public String getUrl() {
        return this.url;
    }

    public String getMethod() {
        return this.method;
    }
}
