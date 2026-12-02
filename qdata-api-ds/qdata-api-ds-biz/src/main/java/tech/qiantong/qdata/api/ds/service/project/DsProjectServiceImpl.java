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

package tech.qiantong.qdata.api.ds.service.project;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.ds.api.project.DsProjectCreateReqDTO;
import tech.qiantong.qdata.api.ds.api.project.DsProjectDeleteRespDTO;
import tech.qiantong.qdata.api.ds.api.project.DsProjectRespDTO;
import tech.qiantong.qdata.api.ds.api.project.DsProjectUpdateReqDTO;
import tech.qiantong.qdata.api.ds.api.service.project.IDsProjectService;
import tech.qiantong.qdata.common.httpClient.DsRequestUtils;
import tech.qiantong.qdata.common.httpClient.constants.QianTongDCApiType;

/**
 * <P>
 * Description: DS project service implementation
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-18 14:27
 **/
@Slf4j
@Service
public class DsProjectServiceImpl implements IDsProjectService {

    @Override
    public DsProjectRespDTO saveProject(DsProjectCreateReqDTO dsProjectCreateReqDTO) {
        QianTongDCApiType apiType = QianTongDCApiType.CREATE_PROJECT;
        return DsRequestUtils.request(apiType.getUrl(),
                apiType.getMethod(),
                dsProjectCreateReqDTO, null,
                DsProjectRespDTO.class);
    }

    @Override
    public DsProjectRespDTO updateProject(DsProjectUpdateReqDTO dsProjectUpdateReqDTO) {
        QianTongDCApiType apiType = QianTongDCApiType.UPDATE_PROJECT;
        return DsRequestUtils.request(StringUtils.replace(apiType.getUrl(), "{code}", String.valueOf(dsProjectUpdateReqDTO.getProjectCode())),
                apiType.getMethod(),
                dsProjectUpdateReqDTO, null,
                DsProjectRespDTO.class);
    }

    @Override
    public DsProjectDeleteRespDTO deleteProject(Long projectCode) {
        QianTongDCApiType apiType = QianTongDCApiType.DELETE_PROJECT;
        return DsRequestUtils.request(StringUtils.replace(apiType.getUrl(), "{code}", String.valueOf(projectCode)),
                apiType.getMethod(),
                null, null,
                DsProjectDeleteRespDTO.class);
    }
}
