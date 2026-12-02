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

package tech.qiantong.qdata.module.dg.service.desensitizeList;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeList.vo.DgDesensitizeAssetcolumnRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeList.vo.DgDesensitizeAssetcolumnSaveReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeList.vo.DgDesensitizeAssetcolumnPageReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeList.DgDesensitizeAssetcolumnDO;
/**
 * Desensitize List Relationship Service Interface
 *
 * @author qdata
 * @date 2026-04-12
 */
public interface IDgDesensitizeAssetcolumnService extends IService<DgDesensitizeAssetcolumnDO> {

    /**
     * Get Desensitize List Relationship Page
     *
     * @param pageReqVO Page request
     * @return Desensitize List Relationship Page
     */
    PageResult<DgDesensitizeAssetcolumnDO> getDgDesensitizeAssetcolumnPage(DgDesensitizeAssetcolumnPageReqVO pageReqVO);

    /**
     * Create Desensitize List Relationship
     *
     * @param createReqVO Desensitize List Relationship info
     * @return Desensitize List Relationship ID
     */
    Long createDgDesensitizeAssetcolumn(DgDesensitizeAssetcolumnSaveReqVO createReqVO);

    /**
     * Update Desensitize List Relationship
     *
     * @param updateReqVO Desensitize List Relationship info
     */
    int updateDgDesensitizeAssetcolumn(DgDesensitizeAssetcolumnSaveReqVO updateReqVO);

    /**
     * Delete Desensitize List Relationship
     *
     * @param idList Desensitize List Relationship IDs
     */
    int removeDgDesensitizeAssetcolumn(Collection<Long> idList);

    /**
     * Get Desensitize List Relationship Detail
     *
     * @param id Desensitize List Relationship ID
     * @return Desensitize List Relationship
     */
    DgDesensitizeAssetcolumnDO getDgDesensitizeAssetcolumnById(Long id);

    DgDesensitizeAssetcolumnDO getDgDesensitizeAssetcolumnByAid(Long assetcolumnId);

    /**
     * Get All Desensitize List Relationship List
     *
     * @return Desensitize List Relationship list
     */
    List<DgDesensitizeAssetcolumnDO> getDgDesensitizeAssetcolumnList();

    /**
     * Get All Desensitize List Relationship Map
     *
     * @return Desensitize List Relationship Map
     */
    Map<Long, DgDesensitizeAssetcolumnDO> getDgDesensitizeAssetcolumnMap();


    /**
     * Import Desensitize List Relationship Data
     *
     * @param importExcelList Desensitize List Relationship data list
     * @param isUpdateSupport Whether to support update, if already exists, update the data
     * @param operName Operator name
     * @return Result
     */
    String importDgDesensitizeAssetcolumn(List<DgDesensitizeAssetcolumnRespVO> importExcelList, boolean isUpdateSupport, String operName);

    PageResult<DgDesensitizeAssetcolumnDO> getDgDesensitizePagebyRuleId(DgDesensitizeAssetcolumnPageReqVO dgDesensitizeAssetcolumn);

    DgDesensitizeAssetcolumnDO getByassetcolumnId(Long assetcolumnId);

    int deleteByassetcolumnId(Long assetcolumnId);
}
