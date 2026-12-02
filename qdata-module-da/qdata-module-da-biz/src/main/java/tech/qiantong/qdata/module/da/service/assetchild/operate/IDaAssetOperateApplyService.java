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

package tech.qiantong.qdata.module.da.service.assetchild.operate;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.operate.vo.DaAssetOperateApplyPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.operate.vo.DaAssetOperateApplyRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.operate.vo.DaAssetOperateApplySaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.operate.DaAssetOperateApplyDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Data Asset Operation Application Service Interface
 *
 * @author qdata
 * @date 2025-05-09
 */
public interface IDaAssetOperateApplyService extends IService<DaAssetOperateApplyDO> {

    /**
     * Get data asset operation application page list
     *
     * @param pageReqVO page request
     * @return data asset operation application page list
     */
    PageResult<DaAssetOperateApplyDO> getDaAssetOperateApplyPage(DaAssetOperateApplyPageReqVO pageReqVO);

    /**
     * Create data asset operation application
     *
     * @param createReqVO data asset operation application info
     * @return data asset operation application ID
     */
    Long createDaAssetOperateApply(DaAssetOperateApplySaveReqVO createReqVO);

    /**
     * Update data asset operation application
     *
     * @param updateReqVO data asset operation application info
     */
    int updateDaAssetOperateApply(DaAssetOperateApplySaveReqVO updateReqVO);

    /**
     * Delete data asset operation application
     *
     * @param idList data asset operation application ID list
     */
    int removeDaAssetOperateApply(Collection<Long> idList);

    /**
     * Get data asset operation application details
     *
     * @param id data asset operation application ID
     * @return data asset operation application
     */
    DaAssetOperateApplyDO getDaAssetOperateApplyById(Long id);

    /**
     * Get all data asset operation application list
     *
     * @return data asset operation application list
     */
    List<DaAssetOperateApplyDO> getDaAssetOperateApplyList();

    /**
     * Get all data asset operation application Map
     *
     * @return data asset operation application Map
     */
    Map<Long, DaAssetOperateApplyDO> getDaAssetOperateApplyMap();


    /**
     * Import data asset operation application data
     *
     * @param importExcelList data asset operation application data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaAssetOperateApply(List<DaAssetOperateApplyRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
