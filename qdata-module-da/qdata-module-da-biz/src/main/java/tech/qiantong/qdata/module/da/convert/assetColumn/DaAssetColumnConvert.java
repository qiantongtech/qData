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

package tech.qiantong.qdata.module.da.convert.assetColumn;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetColumn.vo.DaAssetColumnPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetColumn.vo.DaAssetColumnRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetColumn.vo.DaAssetColumnSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetColumn.DaAssetColumnDO;

import java.util.List;

/**
 * Data Asset Column Convert
 *
 * @author lhs
 * @date 2025-01-21
 */
@Mapper
public interface DaAssetColumnConvert {
    DaAssetColumnConvert INSTANCE = Mappers.getMapper(DaAssetColumnConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param daAssetColumnPageReqVO request parameters
     * @return DaAssetColumnDO
     */
     DaAssetColumnDO convertToDO(DaAssetColumnPageReqVO daAssetColumnPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param daAssetColumnSaveReqVO save request parameters
     * @return DaAssetColumnDO
     */
     DaAssetColumnDO convertToDO(DaAssetColumnSaveReqVO daAssetColumnSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param daAssetColumnDO entity object
     * @return DaAssetColumnRespVO
     */
     DaAssetColumnRespVO convertToRespVO(DaAssetColumnDO daAssetColumnDO);

    /**
     * Convert DOList to RespVOList
     * @param daAssetColumnDOList entity object list
     * @return List<DaAssetColumnRespVO>
     */
     List<DaAssetColumnRespVO> convertToRespVOList(List<DaAssetColumnDO> daAssetColumnDOList);
}
