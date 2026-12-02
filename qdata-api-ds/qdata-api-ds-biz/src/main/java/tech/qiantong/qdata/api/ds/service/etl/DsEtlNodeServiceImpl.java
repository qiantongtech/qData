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

package tech.qiantong.qdata.api.ds.service.etl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.ds.api.etl.DsNodeGenCodeRespDTO;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlNodeService;
import tech.qiantong.qdata.common.httpClient.DsRequestUtils;
import tech.qiantong.qdata.common.httpClient.constants.QianTongDCApiType;

import java.util.HashMap;
import java.util.Map;

/**
 * <P>
 * Description: DS data integration node related interface implementation
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-18 17:01
 **/
@Slf4j
@Service
public class DsEtlNodeServiceImpl implements IDsEtlNodeService {
    @Override
    public DsNodeGenCodeRespDTO genCode(Long projectCode) {
        QianTongDCApiType apiType = QianTongDCApiType.GEN_TASK_DEFINITION_CODES;
        Map<String, Object> params = new HashMap<>();
        params.put("genNum", 1);
        return DsRequestUtils.request(apiType.getUrl(),
                apiType.getMethod(),
                null, params,
                DsNodeGenCodeRespDTO.class);
    }
}
