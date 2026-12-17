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

package tech.qiantong.qdata.module.da.convert.assetMart;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMart.DaAssetMartDO;

import java.util.List;

/**
 * 数据资产集市 Convert
 *
 * @author qdata
 * @date 2026-05-18
 */
@Mapper
public interface DaAssetMartConvert {
    DaAssetMartConvert INSTANCE = Mappers.getMapper(DaAssetMartConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param daAssetMartPageReqVO 请求参数
     * @return DaAssetMartDO
     */
     DaAssetMartDO convertToDO(DaAssetMartPageReqVO daAssetMartPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param daAssetMartSaveReqVO 保存请求参数
     * @return DaAssetMartDO
     */
     DaAssetMartDO convertToDO(DaAssetMartSaveReqVO daAssetMartSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param daAssetMartDO 实体对象
     * @return DaAssetMartRespVO
     */
     DaAssetMartRespVO convertToRespVO(DaAssetMartDO daAssetMartDO);

    /**
     * DOList 转换为 RespVOList
     * @param daAssetMartDOList 实体对象列表
     * @return List<DaAssetMartRespVO>
     */
     List<DaAssetMartRespVO> convertToRespVOList(List<DaAssetMartDO> daAssetMartDOList);
}
