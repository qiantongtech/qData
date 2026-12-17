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

package tech.qiantong.qdata.module.mdm.convert.model;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelMaintainRecordDO;

/**
 * 实体模型-维护记录 Convert
 *
 * @author FXB
 * @date 2026-05-22
 */
@Mapper
public interface MdmModelMaintainRecordConvert {
    MdmModelMaintainRecordConvert INSTANCE = Mappers.getMapper(MdmModelMaintainRecordConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param mdmModelMaintainRecordPageReqVO 请求参数
     * @return MdmModelMaintainRecordDO
     */
    MdmModelMaintainRecordDO convertToDO(MdmModelMaintainRecordPageReqVO mdmModelMaintainRecordPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param mdmModelMaintainRecordSaveReqVO 保存请求参数
     * @return MdmModelMaintainRecordDO
     */
    MdmModelMaintainRecordDO convertToDO(MdmModelMaintainRecordSaveReqVO mdmModelMaintainRecordSaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param mdmModelMaintainRecordDO 实体对象
     * @return MdmModelMaintainRecordRespVO
     */
    MdmModelMaintainRecordRespVO convertToRespVO(MdmModelMaintainRecordDO mdmModelMaintainRecordDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param mdmModelMaintainRecordDOList 实体对象列表
     * @return List<MdmModelMaintainRecordRespVO>
     */
    List<MdmModelMaintainRecordRespVO> convertToRespVOList(List<MdmModelMaintainRecordDO> mdmModelMaintainRecordDOList);
}
