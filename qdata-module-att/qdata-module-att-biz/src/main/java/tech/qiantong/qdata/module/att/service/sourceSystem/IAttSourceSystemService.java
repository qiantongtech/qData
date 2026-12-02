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

package tech.qiantong.qdata.module.att.service.sourceSystem;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemRespVO;
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.sourceSystem.AttSourceSystemDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Source System Service Interface
 *
 * @author qdata
 * @date 2026-04-03
 */
public interface IAttSourceSystemService extends IService<AttSourceSystemDO> {

    /**
     * Get Source System paginated list
     *
     * @param pageReqVO Page request
     * @return Source System paginated list
     */
    PageResult<AttSourceSystemDO> getAttSourceSystemPage(AttSourceSystemPageReqVO pageReqVO);

    /**
     * Create Source System
     *
     * @param createReqVO Source System info
     * @return Source System ID
     */
    Long createAttSourceSystem(AttSourceSystemSaveReqVO createReqVO);

    /**
     * Update Source System
     *
     * @param updateReqVO Source System info
     */
    int updateAttSourceSystem(AttSourceSystemSaveReqVO updateReqVO);

    /**
     * Delete Source System
     *
     * @param idList Source System ID list
     */
    int removeAttSourceSystem(Collection<Long> idList);

    /**
     * Get Source System details
     *
     * @param id Source System ID
     * @return Source System
     */
    AttSourceSystemDO getAttSourceSystemById(Long id);

    /**
     * Get all Source System list
     *
     * @return Source System list
     */
    List<AttSourceSystemDO> getAttSourceSystemList();

    /**
     * Get all Source System list (with status)
     *
     * @return Source System list
     */
    public List<AttSourceSystemDO> getAttSourceSystemListByValidFlag(Boolean validFlag);

    /**
     * Get all Source System Map
     *
     * @return Source System Map
     */
    Map<Long, AttSourceSystemDO> getAttSourceSystemMap();


    /**
     * Import Source System data
     *
     * @param importExcelList Source System data list
     * @param isUpdateSupport Whether to support update; if already exists, update the data
     * @param operName Operator
     * @return Result
     */
    String importAttSourceSystem(List<AttSourceSystemRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
