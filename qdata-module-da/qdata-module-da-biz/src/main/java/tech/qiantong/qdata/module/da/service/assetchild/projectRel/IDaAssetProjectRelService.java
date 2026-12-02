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

package tech.qiantong.qdata.module.da.service.assetchild.projectRel;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.projectRel.DaAssetProjectRelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Data Asset - Project Relation Service Interface
 *
 * @author qdata
 * @date 2025-04-18
 */
public interface IDaAssetProjectRelService extends IService<DaAssetProjectRelDO> {

    /**
     * Get data asset-project relation page list
     *
     * @param pageReqVO page request
     * @return data asset-project relation page list
     */
    PageResult<DaAssetProjectRelDO> getDaAssetProjectRelPage(DaAssetProjectRelPageReqVO pageReqVO);

    /**
     * Get all data asset-project relation list
     *
     * @return data asset-project relation list
     */
    List<DaAssetProjectRelDO> getDaAssetProjectRelList(DaAssetProjectRelPageReqVO pageReqVO);

    /**
     * Create data asset-project relation
     *
     * @param createReqVO data asset-project relation info
     * @return data asset-project relation ID
     */
    Long createDaAssetProjectRel(DaAssetProjectRelSaveReqVO createReqVO);

    /**
     * Update data asset-project relation
     *
     * @param updateReqVO data asset-project relation info
     */
    int updateDaAssetProjectRel(DaAssetProjectRelSaveReqVO updateReqVO);

    /**
     * Delete data asset-project relation
     *
     * @param idList data asset-project relation ID list
     */
    int removeDaAssetProjectRel(Collection<Long> idList);

    /**
     * Get data asset-project relation details
     *
     * @param id data asset-project relation ID
     * @return data asset-project relation
     */
    DaAssetProjectRelDO getDaAssetProjectRelById(Long id);

    /**
     * Get all data asset-project relation list
     *
     * @return data asset-project relation list
     */
    List<DaAssetProjectRelDO> getDaAssetProjectRelList();

    /**
     * Get all data asset-project relation Map
     *
     * @return data asset-project relation Map
     */
    Map<Long, DaAssetProjectRelDO> getDaAssetProjectRelMap();


    /**
     * Import data asset-project relation data
     *
     * @param importExcelList data asset-project relation data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaAssetProjectRel(List<DaAssetProjectRelRespVO> importExcelList, boolean isUpdateSupport, String operName);

    int removeProjectRelByAssetId(Long assetId);
}
