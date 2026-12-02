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

package tech.qiantong.qdata.module.da.convert.assetchild.projectRel;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.projectRel.DaAssetProjectRelDO;

import java.util.List;

/**
 * Data Asset and Project Relationship Convert
 *
 * @author qdata
 * @date 2025-04-18
 */
@Mapper
public interface DaAssetProjectRelConvert {
    DaAssetProjectRelConvert INSTANCE = Mappers.getMapper(DaAssetProjectRelConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param daAssetProjectRelPageReqVO request parameters
     * @return DaAssetProjectRelDO
     */
     DaAssetProjectRelDO convertToDO(DaAssetProjectRelPageReqVO daAssetProjectRelPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param daAssetProjectRelSaveReqVO save request parameters
     * @return DaAssetProjectRelDO
     */
     DaAssetProjectRelDO convertToDO(DaAssetProjectRelSaveReqVO daAssetProjectRelSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param daAssetProjectRelDO entity object
     * @return DaAssetProjectRelRespVO
     */
     DaAssetProjectRelRespVO convertToRespVO(DaAssetProjectRelDO daAssetProjectRelDO);

    /**
     * Convert DOList to RespVOList
     * @param daAssetProjectRelDOList entity object list
     * @return List<DaAssetProjectRelRespVO>
     */
     List<DaAssetProjectRelRespVO> convertToRespVOList(List<DaAssetProjectRelDO> daAssetProjectRelDOList);
}
