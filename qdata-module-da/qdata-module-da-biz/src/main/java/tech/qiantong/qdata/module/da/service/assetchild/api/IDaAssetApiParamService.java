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

package tech.qiantong.qdata.module.da.service.assetchild.api;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.api.vo.DaAssetApiParamPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.api.vo.DaAssetApiParamRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.api.vo.DaAssetApiParamSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.api.DaAssetApiParamDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Data Asset - External API - Parameter Service Interface
 *
 * @author qdata
 * @date 2025-04-14
 */
public interface IDaAssetApiParamService extends IService<DaAssetApiParamDO> {

    /**
     * Get data asset external API parameter page list
     *
     * @param pageReqVO page request
     * @return data asset external API parameter page list
     */
    PageResult<DaAssetApiParamDO> getDaAssetApiParamPage(DaAssetApiParamPageReqVO pageReqVO);

    /**
     * Create data asset external API parameter
     *
     * @param createReqVO data asset external API parameter info
     * @return data asset external API parameter ID
     */
    Long createDaAssetApiParam(DaAssetApiParamSaveReqVO createReqVO);

    void createDaAssetApiParamDeep(List<DaAssetApiParamSaveReqVO> daAssetApiParamList, Long daAssetApiId);

    /**
     * Update data asset external API parameter
     *
     * @param updateReqVO data asset external API parameter info
     */
    int updateDaAssetApiParam(DaAssetApiParamSaveReqVO updateReqVO);

    /**
     * Delete data asset external API parameter
     *
     * @param idList data asset external API parameter ID list
     */
    int removeDaAssetApiParam(Collection<Long> idList);
    int removeThemeRelByAssetApiId( Long assetApiId);

    /**
     * Get data asset external API parameter details
     *
     * @param id data asset external API parameter ID
     * @return data asset external API parameter
     */
    DaAssetApiParamDO getDaAssetApiParamById(Long id);

    /**
     * Get all data asset external API parameter list
     *
     * @return data asset external API parameter list
     */
    List<DaAssetApiParamDO> getDaAssetApiParamList();
    List<DaAssetApiParamRespVO> getDaAssetApiParamList(Long daAssetApiId);

    /**
     * Get all data asset external API parameter Map
     *
     * @return data asset external API parameter Map
     */
    Map<Long, DaAssetApiParamDO> getDaAssetApiParamMap();


    /**
     * Import data asset external API parameter data
     *
     * @param importExcelList data asset external API parameter data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaAssetApiParam(List<DaAssetApiParamRespVO> importExcelList, boolean isUpdateSupport, String operName);
}
