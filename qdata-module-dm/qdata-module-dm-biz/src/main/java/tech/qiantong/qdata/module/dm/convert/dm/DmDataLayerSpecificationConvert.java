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

package tech.qiantong.qdata.module.dm.convert.dm;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerSpecificationDO;

/**
 * Data Warehouse Layer Specification Convert
 *
 * @author FXB
 * @date 2026-03-24
 */
@Mapper
public interface DmDataLayerSpecificationConvert {
    DmDataLayerSpecificationConvert INSTANCE = Mappers.getMapper(DmDataLayerSpecificationConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dmDataLayerSpecificationPageReqVO Request params
     * @return DmDataLayerSpecificationDO
     */
     DmDataLayerSpecificationDO convertToDO(DmDataLayerSpecificationPageReqVO dmDataLayerSpecificationPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dmDataLayerSpecificationSaveReqVO Save request params
     * @return DmDataLayerSpecificationDO
     */
     DmDataLayerSpecificationDO convertToDO(DmDataLayerSpecificationSaveReqVO dmDataLayerSpecificationSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dmDataLayerSpecificationDO Entity object
     * @return DmDataLayerSpecificationRespVO
     */
     DmDataLayerSpecificationRespVO convertToRespVO(DmDataLayerSpecificationDO dmDataLayerSpecificationDO);

    /**
     * Convert DO List to RespVO List
     * @param dmDataLayerSpecificationDOList Entity object list
     * @return List<DmDataLayerSpecificationRespVO>
     */
     List<DmDataLayerSpecificationRespVO> convertToRespVOList(List<DmDataLayerSpecificationDO> dmDataLayerSpecificationDOList);
}
