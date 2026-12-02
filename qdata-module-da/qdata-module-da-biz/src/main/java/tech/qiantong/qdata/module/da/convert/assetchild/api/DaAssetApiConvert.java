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

package tech.qiantong.qdata.module.da.convert.assetchild.api;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.api.vo.DaAssetApiPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.api.vo.DaAssetApiRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.api.vo.DaAssetApiSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.api.DaAssetApiDO;

import java.util.List;

/**
 * Data Asset - External API Convert
 *
 * @author qdata
 * @date 2025-04-14
 */
@Mapper
public interface DaAssetApiConvert {
    DaAssetApiConvert INSTANCE = Mappers.getMapper(DaAssetApiConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param daAssetApiPageReqVO request parameters
     * @return DaAssetApiDO
     */
     DaAssetApiDO convertToDO(DaAssetApiPageReqVO daAssetApiPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param daAssetApiSaveReqVO save request parameters
     * @return DaAssetApiDO
     */
     DaAssetApiDO convertToDO(DaAssetApiSaveReqVO daAssetApiSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param daAssetApiDO entity object
     * @return DaAssetApiRespVO
     */
     DaAssetApiRespVO convertToRespVO(DaAssetApiDO daAssetApiDO);

    /**
     * Convert DOList to RespVOList
     * @param daAssetApiDOList entity object list
     * @return List<DaAssetApiRespVO>
     */
     List<DaAssetApiRespVO> convertToRespVOList(List<DaAssetApiDO> daAssetApiDOList);
}
