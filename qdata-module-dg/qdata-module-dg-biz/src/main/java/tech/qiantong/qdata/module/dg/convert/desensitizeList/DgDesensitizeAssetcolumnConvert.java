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

package tech.qiantong.qdata.module.dg.convert.desensitizeList;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeList.vo.DgDesensitizeAssetcolumnPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeList.vo.DgDesensitizeAssetcolumnRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeList.vo.DgDesensitizeAssetcolumnSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeList.DgDesensitizeAssetcolumnDO;

/**
 * Desensitization List Association Convert
 *
 * @author qdata
 * @date 2026-04-12
 */
@Mapper
public interface DgDesensitizeAssetcolumnConvert {
    DgDesensitizeAssetcolumnConvert INSTANCE = Mappers.getMapper(DgDesensitizeAssetcolumnConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dgDesensitizeAssetcolumnPageReqVO request parameters
     * @return DgDesensitizeAssetcolumnDO
     */
     DgDesensitizeAssetcolumnDO convertToDO(DgDesensitizeAssetcolumnPageReqVO dgDesensitizeAssetcolumnPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dgDesensitizeAssetcolumnSaveReqVO save request parameters
     * @return DgDesensitizeAssetcolumnDO
     */
     DgDesensitizeAssetcolumnDO convertToDO(DgDesensitizeAssetcolumnSaveReqVO dgDesensitizeAssetcolumnSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dgDesensitizeAssetcolumnDO entity object
     * @return DgDesensitizeAssetcolumnRespVO
     */
     DgDesensitizeAssetcolumnRespVO convertToRespVO(DgDesensitizeAssetcolumnDO dgDesensitizeAssetcolumnDO);

    /**
     * Convert DO List to RespVO List
     * @param dgDesensitizeAssetcolumnDOList entity object list
     * @return List<DgDesensitizeAssetcolumnRespVO>
     */
     List<DgDesensitizeAssetcolumnRespVO> convertToRespVOList(List<DgDesensitizeAssetcolumnDO> dgDesensitizeAssetcolumnDOList);
}
