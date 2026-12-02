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

package tech.qiantong.qdata.module.dg.convert.dataLevel;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataLevel.DgDataLevelDO;

/**
 * Data Level Convert
 *
 * @author qdata
 * @date 2026-04-03
 */
@Mapper
public interface DgDataLevelConvert {
    DgDataLevelConvert INSTANCE = Mappers.getMapper(DgDataLevelConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dgDataLevelPageReqVO request params
     * @return DgDataLevelDO
     */
     DgDataLevelDO convertToDO(DgDataLevelPageReqVO dgDataLevelPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dgDataLevelSaveReqVO save request params
     * @return DgDataLevelDO
     */
     DgDataLevelDO convertToDO(DgDataLevelSaveReqVO dgDataLevelSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dgDataLevelDO entity object
     * @return DgDataLevelRespVO
     */
     DgDataLevelRespVO convertToRespVO(DgDataLevelDO dgDataLevelDO);

    /**
     * Convert DO List to RespVO List
     * @param dgDataLevelDOList entity object list
     * @return List<DgDataLevelRespVO>
     */
     List<DgDataLevelRespVO> convertToRespVOList(List<DgDataLevelDO> dgDataLevelDOList);
}
