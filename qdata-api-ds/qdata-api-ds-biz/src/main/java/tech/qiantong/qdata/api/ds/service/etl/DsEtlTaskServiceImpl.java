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

import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsStartTaskReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveRespDTO;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.common.httpClient.DsRequestUtils;
import tech.qiantong.qdata.common.httpClient.constants.QianTongDCApiType;

import java.util.HashMap;
import java.util.Map;

/**
 * <P>
 * Description: DS data integration task related interface implementation
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-20 09:51
 **/
@Slf4j
@Service
public class DsEtlTaskServiceImpl implements IDsEtlTaskService {
    @Override
    public DsTaskSaveRespDTO createTask(DsTaskSaveReqDTO dsTaskSaveReqDTO, Long projectCode) {
        QianTongDCApiType apiType = QianTongDCApiType.CREATE_PROCESS_DEFINITION;
        return DsRequestUtils.requestForm(DsRequestUtils.replaceProjectCode(apiType.getUrl(), String.valueOf(projectCode)),
                apiType.getMethod(),
                JSONObject.parseObject(JSONObject.toJSONString(dsTaskSaveReqDTO)),
                DsTaskSaveRespDTO.class);
    }

    @Override
    public DsTaskSaveRespDTO updateTask(DsTaskSaveReqDTO dsTaskSaveReqDTO, String projectCode, String taskCode) {
        QianTongDCApiType apiType = QianTongDCApiType.UPDATE_PROCESS_DEFINITION;
        return DsRequestUtils.requestForm(DsRequestUtils.replaceProjectCodeAndCode(apiType.getUrl(), String.valueOf(projectCode), taskCode),
                apiType.getMethod(),
                JSONObject.parseObject(JSONObject.toJSONString(dsTaskSaveReqDTO)),
                DsTaskSaveRespDTO.class);
    }

    @Override
    public DsStatusRespDTO releaseTask(String releaseState, String projectCode, String code) {
        QianTongDCApiType apiType = QianTongDCApiType.RELEASE_PROCESS_DEFINITION;
        Map<String, Object> params = new HashMap<>();
        params.put("releaseState", releaseState);
        return DsRequestUtils.request(DsRequestUtils.replaceProjectCodeAndCode(apiType.getUrl(), projectCode, code),
                apiType.getMethod(),
                null, params,
                DsStatusRespDTO.class);
    }

    @Override
    public DsStatusRespDTO deleteTask(String projectCode, String code) {
        QianTongDCApiType apiType = QianTongDCApiType.DELETE_PROCESS_DEFINITION;
        return DsRequestUtils.request(DsRequestUtils.replaceProjectCodeAndCode(apiType.getUrl(), projectCode, code),
                apiType.getMethod(),
                null, null,
                DsStatusRespDTO.class);
    }

    @Override
    public DsStatusRespDTO startTask(DsStartTaskReqDTO dsStartTaskReqDTO, String projectCode) {
        QianTongDCApiType apiType = QianTongDCApiType.POST_START_PROCESS;
        return DsRequestUtils.requestForm(DsRequestUtils.replaceProjectCode(apiType.getUrl(), projectCode),
                apiType.getMethod(), JSONObject.parseObject(JSONObject.toJSONString(dsStartTaskReqDTO)),
                DsStatusRespDTO.class);
    }

    @Override
    public DsTaskSaveRespDTO batchCopy(String code, String projectCode) {
        QianTongDCApiType apiType = QianTongDCApiType.BATCH_COPY_PROCESS_DEFINITION;

        // URL concatenation
        String url = DsRequestUtils.replaceProjectCode(apiType.getUrl(), projectCode);

        // Form parameters
        Map<String, Object> params = new HashMap<>();
        params.put("codes", code);
        params.put("targetProjectCode", projectCode);

        // Invoke
        return DsRequestUtils.requestForm(url, apiType.getMethod(), params, DsTaskSaveRespDTO.class);
    }
}
