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

package tech.qiantong.qdata.api.seatunnel.service.log;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.seatunnel.api.log.StLogFileRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.log.StLoggerRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.log.IDsSeatunnelLogService;
import tech.qiantong.qdata.api.seatunnel.constants.SeaTunnelApiType;
import tech.qiantong.qdata.api.seatunnel.httpClient.SeaTunnelRequestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel 日志与日志级别接口实现
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Slf4j
@Service
public class SeatunnelLogServiceImpl implements IDsSeatunnelLogService {

    @Override
    public String logContentByLink(String logLink) {
        return SeaTunnelRequestUtils.requestString(logLink, "GET", null, null);
    }

    @Override
    public List<StLogFileRespDTO> logs(String jobId, String format) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_LOGS;
        String url = apiType.getUrl();
        if (StringUtils.isNotBlank(jobId)) {
            url = url + "/" + jobId;
        }
        Map<String, Object> params = null;
        if (StringUtils.isNotBlank(format)) {
            params = new HashMap<>();
            params.put("format", format);
        }
        return SeaTunnelRequestUtils.requestList(url, apiType.getMethod(),
                null, params, StLogFileRespDTO.class);
    }

    @Override
    public String logContent(String logName) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_LOGS;
        return SeaTunnelRequestUtils.requestString(apiType.getUrl() + "/" + logName,
                apiType.getMethod(), null, null);
    }

    @Override
    public List<StLogFileRespDTO> nodeLogs() {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_LOG;
        return SeaTunnelRequestUtils.requestList(apiType.getUrl(), apiType.getMethod(),
                null, null, StLogFileRespDTO.class);
    }

    @Override
    public String nodeLogContent(String logName) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_LOG;
        return SeaTunnelRequestUtils.requestString(apiType.getUrl() + "/" + logName,
                apiType.getMethod(), null, null);
    }

    @Override
    public StLoggerRespDTO loggers(String scope) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_LOGGERS;
        Map<String, Object> params = null;
        if (StringUtils.isNotBlank(scope)) {
            params = new HashMap<>();
            params.put("scope", scope);
        }
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                null, params, StLoggerRespDTO.class);
    }

    @Override
    public StLoggerRespDTO logger(String name) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_LOGGER;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "name", name);
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, null, StLoggerRespDTO.class);
    }

    @Override
    public StLoggerRespDTO setLoggerLevel(String name, String level, String scope) {
        SeaTunnelApiType apiType = SeaTunnelApiType.SET_LOGGER;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "name", name);
        Map<String, Object> params = new HashMap<>();
        if (StringUtils.isNotBlank(level)) {
            params.put("level", level);
        }
        if (StringUtils.isNotBlank(scope)) {
            params.put("scope", scope);
        }
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, params, StLoggerRespDTO.class);
    }

    @Override
    public StLoggerRespDTO deleteLoggerOverride(String name, String scope) {
        SeaTunnelApiType apiType = SeaTunnelApiType.DELETE_LOGGER;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "name", name);
        Map<String, Object> params = null;
        if (StringUtils.isNotBlank(scope)) {
            params = new HashMap<>();
            params.put("scope", scope);
        }
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, params, StLoggerRespDTO.class);
    }
}
