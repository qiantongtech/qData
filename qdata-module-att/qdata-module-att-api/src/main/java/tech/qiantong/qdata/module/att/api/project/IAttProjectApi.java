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

package tech.qiantong.qdata.module.att.api.project;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectReqDTO;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectRespDTO;

/**
 * <P>
 * Purpose: Project-related interfaces
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-25 14:31
 **/
public interface IAttProjectApi {

    boolean hasCurrentUserProjectAccess(Long projectId);

    /**
     * Get project ID by project code
     *
     * @param projectCode
     * @return
     */
    Long getProjectIdByProjectCode(String projectCode);

    /**
     * 根据项目编码获取项目信息
     *
     * @param projectCode 项目编码
     * @return 项目信息，不存在时返回 null
     */
    AttProjectRespDTO getProjectByProjectCode(String projectCode);

    /**
     * Get paginated project list
     *
     * @param pageReqVO pagination request
     * @return paginated project list
     */
    PageResult<AttProjectRespDTO> getAttProjectPage(AttProjectReqDTO pageReqVO);
}
