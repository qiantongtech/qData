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

package tech.qiantong.qdata.module.att.service.resource;

import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceAvailableRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceClassRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceDetailRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceSaveReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionRespVO;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.List;

public interface IAttResourceFileService {

    Long create(AttResourceSaveReqVO request, MultipartFile file, String changeNote);

    AttResourceVersionRespVO uploadVersion(Long resourceId, MultipartFile file, String changeNote);

    int save(AttResourceSaveReqVO request, MultipartFile file);

    AttResourceDetailRespVO detail(Long resourceId);

    AttResourceAvailableRespVO available(Long projectId, String engineType, String usageType);

    void download(Long versionId, HttpServletResponse response);

    List<AttResourceClassRespVO> listClasses(Long versionId);

    void validateFunctionClass(Long versionId, String engine, String className, String functionType);

    int deleteVersion(Long versionId);

    List<Long> checkDelete(Collection<Long> ids);

    int deleteResources(Collection<Long> ids);
}
