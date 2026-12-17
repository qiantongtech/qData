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

package tech.qiantong.qdata.api.seatunnel.service.config;

import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.seatunnel.api.config.StOptionRuleRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.config.StUpdateTagsRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.config.IDsSeatunnelConfigService;
import tech.qiantong.qdata.api.seatunnel.constants.SeaTunnelApiType;
import tech.qiantong.qdata.api.seatunnel.httpClient.SeaTunnelRequestUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel 配置相关接口实现
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Slf4j
@Service
public class SeatunnelConfigServiceImpl implements IDsSeatunnelConfigService {

    @Override
    public StOptionRuleRespDTO optionRules(String type, String plugin) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_OPTION_RULES;
        Map<String, Object> params = new HashMap<>();
        params.put("type", type);
        params.put("plugin", plugin);
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                null, params, StOptionRuleRespDTO.class);
    }

    @Override
    public JSONObject encryptConfig(JSONObject config) {
        SeaTunnelApiType apiType = SeaTunnelApiType.ENCRYPT_CONFIG;
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                config, null, JSONObject.class);
    }

    @Override
    public StUpdateTagsRespDTO updateTags(Map<String, String> tags) {
        SeaTunnelApiType apiType = SeaTunnelApiType.UPDATE_TAGS;
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                tags, null, StUpdateTagsRespDTO.class);
    }
}
