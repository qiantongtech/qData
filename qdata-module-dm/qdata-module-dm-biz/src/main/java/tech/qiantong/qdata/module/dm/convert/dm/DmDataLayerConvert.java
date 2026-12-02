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
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerDO;

/**
 * Data Warehouse Layer Convert
 *
 * @author FXB
 * @date 2026-03-24
 */
@Mapper
public interface DmDataLayerConvert {
    DmDataLayerConvert INSTANCE = Mappers.getMapper(DmDataLayerConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dmDataLayerPageReqVO Request params
     * @return DmDataLayerDO
     */
     DmDataLayerDO convertToDO(DmDataLayerPageReqVO dmDataLayerPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dmDataLayerSaveReqVO Save request params
     * @return DmDataLayerDO
     */
     DmDataLayerDO convertToDO(DmDataLayerSaveReqVO dmDataLayerSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dmDataLayerDO Entity object
     * @return DmDataLayerRespVO
     */
     DmDataLayerRespVO convertToRespVO(DmDataLayerDO dmDataLayerDO);

    /**
     * Convert DO List to RespVO List
     * @param dmDataLayerDOList Entity object list
     * @return List<DmDataLayerRespVO>
     */
     List<DmDataLayerRespVO> convertToRespVOList(List<DmDataLayerDO> dmDataLayerDOList);
}
