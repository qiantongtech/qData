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

package tech.qiantong.qdata.module.mdm.convert.push;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushColumnMappingDO;

/**
 * 主数据推送字段映射明细 Convert
 *
 * @author FXB
 * @date 2026-05-22
 */
@Mapper
public interface MdmPushColumnMappingConvert {
    MdmPushColumnMappingConvert INSTANCE = Mappers.getMapper(MdmPushColumnMappingConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param mdmPushColumnMappingPageReqVO 请求参数
     * @return MdmPushColumnMappingDO
     */
    MdmPushColumnMappingDO convertToDO(MdmPushColumnMappingPageReqVO mdmPushColumnMappingPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param mdmPushColumnMappingSaveReqVO 保存请求参数
     * @return MdmPushColumnMappingDO
     */
    MdmPushColumnMappingDO convertToDO(MdmPushColumnMappingSaveReqVO mdmPushColumnMappingSaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param mdmPushColumnMappingDO 实体对象
     * @return MdmPushColumnMappingRespVO
     */
    MdmPushColumnMappingRespVO convertToRespVO(MdmPushColumnMappingDO mdmPushColumnMappingDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param mdmPushColumnMappingDOList 实体对象列表
     * @return List<MdmPushColumnMappingRespVO>
     */
    List<MdmPushColumnMappingRespVO> convertToRespVOList(List<MdmPushColumnMappingDO> mdmPushColumnMappingDOList);
}
