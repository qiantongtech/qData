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

package tech.qiantong.qdata.module.da.convert.assetchild.files;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.files.vo.DaAssetFilesPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.files.vo.DaAssetFilesRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.files.vo.DaAssetFilesSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.files.DaAssetFilesDO;

import java.util.List;

/**
 * Data Asset - File Service Convert
 *
 * @author qdata
 * @date 2025-06-26
 */
@Mapper
public interface DaAssetFilesConvert {
    DaAssetFilesConvert INSTANCE = Mappers.getMapper(DaAssetFilesConvert.class);

    /**
     * PageReqVO Convert to DO
     * @param daAssetFilesPageReqVO request parameters
     * @return DaAssetFilesDO
     */
     DaAssetFilesDO convertToDO(DaAssetFilesPageReqVO daAssetFilesPageReqVO);

    /**
     * SaveReqVO Convert to DO
     * @param daAssetFilesSaveReqVO save request parameters
     * @return DaAssetFilesDO
     */
     DaAssetFilesDO convertToDO(DaAssetFilesSaveReqVO daAssetFilesSaveReqVO);

    /**
     * DO Convert to RespVO
     * @param daAssetFilesDO entity object
     * @return DaAssetFilesRespVO
     */
     DaAssetFilesRespVO convertToRespVO(DaAssetFilesDO daAssetFilesDO);

    /**
     * DOList Convert to RespVOList
     * @param daAssetFilesDOList entity object list
     * @return List<DaAssetFilesRespVO>
     */
     List<DaAssetFilesRespVO> convertToRespVOList(List<DaAssetFilesDO> daAssetFilesDOList);
}
