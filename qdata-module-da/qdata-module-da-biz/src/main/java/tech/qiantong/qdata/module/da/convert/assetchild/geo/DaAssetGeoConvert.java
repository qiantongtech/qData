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

package tech.qiantong.qdata.module.da.convert.assetchild.geo;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.geo.vo.DaAssetGeoPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.geo.vo.DaAssetGeoRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.geo.vo.DaAssetGeoSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.geo.DaAssetGeoDO;

import java.util.List;

/**
 * Data Asset - Vector Convert
 *
 * @author qdata
 * @date 2025-04-14
 */
@Mapper
public interface DaAssetGeoConvert {
    DaAssetGeoConvert INSTANCE = Mappers.getMapper(DaAssetGeoConvert.class);

    /**
     * PageReqVO Convert to DO
     * @param daAssetGeoPageReqVO request parameters
     * @return DaAssetGeoDO
     */
     DaAssetGeoDO convertToDO(DaAssetGeoPageReqVO daAssetGeoPageReqVO);

    /**
     * SaveReqVO Convert to DO
     * @param daAssetGeoSaveReqVO save request parameters
     * @return DaAssetGeoDO
     */
     DaAssetGeoDO convertToDO(DaAssetGeoSaveReqVO daAssetGeoSaveReqVO);

    /**
     * DO Convert to RespVO
     * @param daAssetGeoDO entity object
     * @return DaAssetGeoRespVO
     */
     DaAssetGeoRespVO convertToRespVO(DaAssetGeoDO daAssetGeoDO);

    /**
     * DOList Convert to RespVOList
     * @param daAssetGeoDOList entity object list
     * @return List<DaAssetGeoRespVO>
     */
     List<DaAssetGeoRespVO> convertToRespVOList(List<DaAssetGeoDO> daAssetGeoDOList);
}
