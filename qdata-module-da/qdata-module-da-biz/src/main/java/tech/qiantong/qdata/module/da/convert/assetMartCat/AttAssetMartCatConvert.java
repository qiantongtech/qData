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

package tech.qiantong.qdata.module.da.convert.assetMartCat;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartCat.AttAssetMartCatDO;

import java.util.List;

/**
 * 数据集市类目 Convert
 *
 * @author qdata
 * @date 2026-05-15
 */
@Mapper
public interface AttAssetMartCatConvert {
    AttAssetMartCatConvert INSTANCE = Mappers.getMapper(AttAssetMartCatConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param attAssetMartCatPageReqVO 请求参数
     * @return AttAssetMartCatDO
     */
     AttAssetMartCatDO convertToDO(AttAssetMartCatPageReqVO attAssetMartCatPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param attAssetMartCatSaveReqVO 保存请求参数
     * @return AttAssetMartCatDO
     */
     AttAssetMartCatDO convertToDO(AttAssetMartCatSaveReqVO attAssetMartCatSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param attAssetMartCatDO 实体对象
     * @return AttAssetMartCatRespVO
     */
     AttAssetMartCatRespVO convertToRespVO(AttAssetMartCatDO attAssetMartCatDO);

    /**
     * DOList 转换为 RespVOList
     * @param attAssetMartCatDOList 实体对象列表
     * @return List<AttAssetMartCatRespVO>
     */
     List<AttAssetMartCatRespVO> convertToRespVOList(List<AttAssetMartCatDO> attAssetMartCatDOList);
}
