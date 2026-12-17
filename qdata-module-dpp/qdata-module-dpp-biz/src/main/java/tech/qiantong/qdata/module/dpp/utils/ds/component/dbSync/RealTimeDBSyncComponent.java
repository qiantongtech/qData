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

package tech.qiantong.qdata.module.dpp.utils.ds.component.dbSync;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ConfFeature;
import tech.qiantong.qdata.module.dpp.seatunnel.form.SeaTunnelConfForm;
import tech.qiantong.qdata.module.dpp.seatunnel.form.SeaTunnelFormJson;
import tech.qiantong.qdata.module.dpp.service.etl.IDppSeaTunnelConfService;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

import java.util.Collections;
import java.util.Map;

/**
 * <P>
 * 用途:实时同步组件
 * </p>
 *
 * @author: FXB
 * @create: 2026-11-04 11:40
 **/
public class RealTimeDBSyncComponent implements ComponentItem {
    @Override
    public Map<String, Object> parse(Map<String, Object> params) {
        IDppSeaTunnelConfService dppSeaTunnelConfService = SpringUtil.getBean(IDppSeaTunnelConfService.class);
        // 转换为服务接口要求的表单类型，并生成离线同步脚本。
        JSONObject createFormParams = new JSONObject();
        createFormParams.put("env", params.get("env"));
        createFormParams.put("source", params.get("source"));
        createFormParams.put("transforms", params.get("transforms"));
        createFormParams.put("sink", params.get("sink"));
        SeaTunnelConfForm form = SeaTunnelFormJson.parse(JSONObject.toJSONString(createFormParams));
        params.put("rawScript", dppSeaTunnelConfService.generate(ConfFeature.REALTIME, form));
        params.put("resourceList", Collections.emptyList());
        params.put("startupScript", "seatunnel.sh");
        params.put("useCustom", true);
        params.put("deployMode", "cluster");
        return params;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.REAL_TIME_DB_SYNC.getCode();
    }
}
