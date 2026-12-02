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
import tech.qiantong.qdata.module.att.controller.admin.client.vo.AttClientPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.client.vo.AttClientRespVO;
import tech.qiantong.qdata.module.att.controller.admin.client.vo.AttClientSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.client.AttClientDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * App Management Service Interface
 *
 * @author qdata
 * @date 2025-02-18
 */
public interface IAttClientService extends IService<AttClientDO> {

    /**
     * Get App Management paginated list
     *
     *  pageReqVO Page request
     *  App Management paginated list
     */
    PageResult<AttClientDO> getAttClientPage(AttClientPageReqVO pageReqVO);

    /**
     * Create App Management
     *
     *  createReqVO App Management info
     *  App Management ID
     */
    Long createAttClient(AttClientSaveReqVO createReqVO);

    /**
     * Update App Management
     *
     *  updateReqVO App Management info
     */
    int updateAttClient(AttClientSaveReqVO updateReqVO);

    /**
     * Delete App Management
     *
     *  idList App Management ID list
     */
    int removeAttClient(Collection<Long> idList);

    /**
     * Get App Management details
     *
     *  id App Management ID
     *  App Management
     */
    AttClientDO getAttClientById(Long id);

    /**
     * Get all App Management list
     *
     *  App Management list
     */
    List<AttClientDO> getAttClientList();

    /**
     * Get all App Management Map
     *
     * @return App Management Map
     */
    Map<Long, AttClientDO> getAttClientMap();


    /**
     * Import App Management data
     *
     * @param importExcelList App Management data list
     * @param isUpdateSupport Whether to support update; if already exists, update the data
     * @param operName Operator
     * @return Result
     */
    String importAttClient(List<AttClientRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
