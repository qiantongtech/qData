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

package tech.qiantong.qdata.api.seatunnel.service.checkpoint;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.seatunnel.api.checkpoint.StCheckpointHistoryRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.checkpoint.StCheckpointOverviewRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.checkpoint.IDsSeatunnelCheckpointService;
import tech.qiantong.qdata.api.seatunnel.constants.SeaTunnelApiType;
import tech.qiantong.qdata.api.seatunnel.httpClient.SeaTunnelRequestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel 作业 Checkpoint 接口实现
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Slf4j
@Service
public class SeatunnelCheckpointServiceImpl implements IDsSeatunnelCheckpointService {

    @Override
    public StCheckpointOverviewRespDTO checkpointOverview(String jobId) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_CHECKPOINT_OVERVIEW;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "jobId", jobId);
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, null, StCheckpointOverviewRespDTO.class);
    }

    @Override
    public List<StCheckpointHistoryRespDTO> checkpointHistory(String jobId, Integer pipelineId, Integer limit, String status) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_CHECKPOINT_HISTORY;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "jobId", jobId);
        Map<String, Object> params = new HashMap<>();
        if (pipelineId != null) {
            params.put("pipelineId", pipelineId);
        }
        if (limit != null) {
            params.put("limit", limit);
        }
        if (StringUtils.isNotBlank(status)) {
            params.put("status", status);
        }
        return SeaTunnelRequestUtils.requestList(url, apiType.getMethod(),
                null, params, StCheckpointHistoryRespDTO.class);
    }
}
