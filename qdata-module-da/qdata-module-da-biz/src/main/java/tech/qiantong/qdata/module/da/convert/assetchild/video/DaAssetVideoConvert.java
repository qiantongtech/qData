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

package tech.qiantong.qdata.module.da.convert.assetchild.video;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.video.vo.DaAssetVideoPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.video.vo.DaAssetVideoRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.video.vo.DaAssetVideoSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.video.DaAssetVideoDO;

import java.util.List;

/**
 * Data Asset-Video Convert
 *
 * @author qdata
 * @date 2025-04-14
 */
@Mapper
public interface DaAssetVideoConvert {
    DaAssetVideoConvert INSTANCE = Mappers.getMapper(DaAssetVideoConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param daAssetVideoPageReqVO request parameters
     * @return DaAssetVideoDO
     */
     DaAssetVideoDO convertToDO(DaAssetVideoPageReqVO daAssetVideoPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param daAssetVideoSaveReqVO save request parameters
     * @return DaAssetVideoDO
     */
     DaAssetVideoDO convertToDO(DaAssetVideoSaveReqVO daAssetVideoSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param daAssetVideoDO entity object
     * @return DaAssetVideoRespVO
     */
     DaAssetVideoRespVO convertToRespVO(DaAssetVideoDO daAssetVideoDO);

    /**
     * Convert DOList to RespVOList
     * @param daAssetVideoDOList entity object list
     * @return List<DaAssetVideoRespVO>
     */
     List<DaAssetVideoRespVO> convertToRespVOList(List<DaAssetVideoDO> daAssetVideoDOList);
}
