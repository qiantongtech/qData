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

package tech.qiantong.qdata.module.att.service.resource.impl;

import org.springframework.stereotype.Component;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.module.att.dal.dataobject.project.AttProjectDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.service.project.IAttProjectService;
import javax.annotation.Resource;

@Component
class AttResourceAccess {

    @Resource
    private IAttProjectService projectService;

    AttProjectDO requireProject(Long projectId) {
        if (projectId == null) {
            throw new ServiceException("att.resource.pickProject", "Select a project.");
        }
        return projectService.getCurrentUserList(SecurityUtils.getUserId()).stream()
                .filter(project -> projectId.equals(project.getId()) && Boolean.TRUE.equals(project.getValidFlag()))
                .findFirst()
                .orElseThrow(() -> new ServiceException("att.resource.projectDenied", "You do not have access to this project."));
    }

    void requireRead(AttResourceDO resource) {
        if (resource == null) {
            throw new ServiceException("att.resource.missingResource", "Resource not found.");
        }
        if ("PROJECT".equals(resource.getScope())) {
            requireProject(resource.getProjectId());
        }
    }

    void requireWrite(AttResourceDO resource) {
        requireRead(resource);
        if ("PUBLIC".equals(resource.getScope())) {
            requirePlatformAdmin();
        }
    }

    boolean canWrite(AttResourceDO resource) {
        try {
            requireWrite(resource);
            return true;
        } catch (ServiceException e) {
            return false;
        }
    }

    void requirePlatformAdmin() {
        if (!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
            throw new ServiceException("att.resource.publicAdmin", "Only platform administrators can manage public resources.");
        }
    }
}
