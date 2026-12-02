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

package tech.qiantong.qdata.module.att.service.client;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.client.vo.AttClientApiRelPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.client.vo.AttClientApiRelRespVO;
import tech.qiantong.qdata.module.att.controller.admin.client.vo.AttClientApiRelSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.client.AttClientApiRelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * App API Service Association Service Interface
 *
 * @author FXB
 * @date 2025-08-21
 */
public interface IAttClientApiRelService extends IService<AttClientApiRelDO> {

    /**
     * Get App API Service Association paginated list
     *
     * @param pageReqVO Page request
     * @return App API Service Association paginated list
     */
    PageResult<AttClientApiRelDO> getAttClientApiRelPage(AttClientApiRelPageReqVO pageReqVO);

    /**
     * Create App API Service Association
     *
     * @param createReqVO App API Service Association info
     * @return App API Service Association ID
     */
    Long createAttClientApiRel(AttClientApiRelSaveReqVO createReqVO);

    /**
     * Update App API Service Association
     *
     * @param updateReqVO App API Service Association info
     */
    int updateAttClientApiRel(AttClientApiRelSaveReqVO updateReqVO);

    /**
     * Delete App API Service Association
     *
     * @param idList App API Service Association ID list
     */
    int removeAttClientApiRel(Collection<Long> idList);

    /**
     * Get App API Service Association details
     *
     * @param id App API Service Association ID
     * @return App API Service Association
     */
    AttClientApiRelDO getAttClientApiRelById(Long id);

    /**
     * Get all App API Service Association list
     *
     * @return App API Service Association list
     */
    List<AttClientApiRelDO> getAttClientApiRelList();

    /**
     * Get all App API Service Association Map
     *
     * @return App API Service Association Map
     */
    Map<Long, AttClientApiRelDO> getAttClientApiRelMap();


    /**
     * Import App API Service Association data
     *
     * @param importExcelList App API Service Association data list
     * @param isUpdateSupport Whether to support update; if already exists, update the data
     * @param operName Operator name
     * @return Result
     */
    String importAttClientApiRel(List<AttClientApiRelRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
