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

package tech.qiantong.qdata.module.da.convert.assetMartApply;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplySaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartApply.DaAssetmartApplyDO;

import java.util.List;

/**
 * 数据集市资产-申请 Convert
 *
 * @author qdata
 * @date 2026-05-19
 */
@Mapper
public interface DaAssetmartApplyConvert {
    DaAssetmartApplyConvert INSTANCE = Mappers.getMapper(DaAssetmartApplyConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param daAssetmartApplyPageReqVO 请求参数
     * @return DaAssetmartApplyDO
     */
     DaAssetmartApplyDO convertToDO(DaAssetmartApplyPageReqVO daAssetmartApplyPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param daAssetmartApplySaveReqVO 保存请求参数
     * @return DaAssetmartApplyDO
     */
     DaAssetmartApplyDO convertToDO(DaAssetmartApplySaveReqVO daAssetmartApplySaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param daAssetmartApplyDO 实体对象
     * @return DaAssetmartApplyRespVO
     */
     DaAssetmartApplyRespVO convertToRespVO(DaAssetmartApplyDO daAssetmartApplyDO);

    /**
     * DOList 转换为 RespVOList
     * @param daAssetmartApplyDOList 实体对象列表
     * @return List<DaAssetmartApplyRespVO>
     */
     List<DaAssetmartApplyRespVO> convertToRespVOList(List<DaAssetmartApplyDO> daAssetmartApplyDOList);
}
