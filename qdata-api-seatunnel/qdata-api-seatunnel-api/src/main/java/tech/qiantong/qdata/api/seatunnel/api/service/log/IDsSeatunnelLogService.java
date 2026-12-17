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

package tech.qiantong.qdata.api.seatunnel.api.service.log;

import tech.qiantong.qdata.api.seatunnel.api.log.StLogFileRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.log.StLoggerRespDTO;

import java.util.List;

/**
 * <P>
 * 用途:SeaTunnel 日志与日志级别接口
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
public interface IDsSeatunnelLogService {

    /** 根据日志列表返回的节点链接读取完整日志。 */
    String logContentByLink(String logLink);

    /**
     * 获取所有节点的日志文件列表（可选按 jobId 过滤）
     *
     * @param jobId  作业 id（可选）
     * @param format 返回格式 json / html（可选）
     * @return 日志文件列表
     */
    List<StLogFileRespDTO> logs(String jobId, String format);

    /**
     * 获取日志文件内容
     *
     * @param logName 日志文件名（如 job-xxx.log）
     * @return 日志内容
     */
    String logContent(String logName);

    /**
     * 获取当前节点的日志文件列表
     *
     * @return 日志文件列表
     */
    List<StLogFileRespDTO> nodeLogs();

    /**
     * 获取当前节点日志文件内容
     *
     * @param logName 日志文件名
     * @return 日志内容
     */
    String nodeLogContent(String logName);

    /**
     * 获取 logger 列表
     *
     * @param scope 作用域：node（默认）/ cluster（可选）
     * @return logger 列表
     */
    StLoggerRespDTO loggers(String scope);

    /**
     * 获取单个 logger 的生效级别
     *
     * @param name logger 名称
     * @return logger 信息
     */
    StLoggerRespDTO logger(String name);

    /**
     * 修改单个 logger 级别
     *
     * @param name  logger 名称
     * @param level 级别：OFF/FATAL/ERROR/WARN/INFO/DEBUG/TRACE/ALL
     * @param scope 作用域（可选）
     * @return 修改结果
     */
    StLoggerRespDTO setLoggerLevel(String name, String level, String scope);

    /**
     * 撤销单个 logger 的运行时覆盖
     *
     * @param name  logger 名称
     * @param scope 作用域（可选）
     * @return 撤销结果
     */
    StLoggerRespDTO deleteLoggerOverride(String name, String scope);
}
