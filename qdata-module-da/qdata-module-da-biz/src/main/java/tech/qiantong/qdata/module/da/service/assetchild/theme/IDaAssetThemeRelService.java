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

package tech.qiantong.qdata.module.da.service.assetchild.theme;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.theme.vo.DaAssetThemeRelPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.theme.vo.DaAssetThemeRelRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.theme.vo.DaAssetThemeRelSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.theme.DaAssetThemeRelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Data Asset - Theme Relation Service Interface
 *
 * @author qdata
 * @date 2025-04-14
 */
public interface IDaAssetThemeRelService extends IService<DaAssetThemeRelDO> {

    /**
     * Get data asset theme relation page list
     *
     * @param pageReqVO page request
     * @return data asset theme relation page list
     */
    PageResult<DaAssetThemeRelDO> getDaAssetThemeRelPage(DaAssetThemeRelPageReqVO pageReqVO);

    /**
     * Get all data asset theme relation list
     *
     * @return data asset theme relation list
     */
    List<DaAssetThemeRelRespVO> getDaAssetThemeRelList(DaAssetThemeRelPageReqVO pageReqVO);
    List<Long> getDaAssetIdList(List<Long> themeIdList);

    /**
     * Create data asset theme relation
     *
     * @param createReqVO data asset theme relation info
     * @return data asset theme relation ID
     */
    Long createDaAssetThemeRel(DaAssetThemeRelSaveReqVO createReqVO);

    void createDaAssetThemeRelList(List<String> themeIdList, Long id);

    /**
     * Update data asset theme relation
     *
     * @param updateReqVO data asset theme relation info
     */
    int updateDaAssetThemeRel(DaAssetThemeRelSaveReqVO updateReqVO);

    /**
     * Delete data asset theme relation
     *
     * @param idList data asset theme relation ID list
     */
    int removeDaAssetThemeRel(Collection<Long> idList);
    int removeThemeRelByAssetId( Long assetId);

    /**
     * Get data asset theme relation details
     *
     * @param id data asset theme relation ID
     * @return data asset theme relation
     */
    DaAssetThemeRelDO getDaAssetThemeRelById(Long id);

    /**
     * Get all data asset theme relation list
     *
     * @return data asset theme relation list
     */
    List<DaAssetThemeRelDO> getDaAssetThemeRelList();

    /**
     * Get all data asset theme relation Map
     *
     * @return data asset theme relation Map
     */
    Map<Long, DaAssetThemeRelDO> getDaAssetThemeRelMap();


    /**
     * Import data asset theme relation data
     *
     * @param importExcelList data asset theme relation data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaAssetThemeRel(List<DaAssetThemeRelRespVO> importExcelList, boolean isUpdateSupport, String operName);
}
