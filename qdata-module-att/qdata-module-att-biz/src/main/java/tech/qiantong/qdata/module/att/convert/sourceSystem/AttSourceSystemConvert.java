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

package tech.qiantong.qdata.module.att.convert.sourceSystem;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemRespVO;
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.sourceSystem.AttSourceSystemDO;

import java.util.List;

/**
 * Source System Convert
 *
 * @author qdata
 * @date 2026-04-03
 */
@Mapper
public interface AttSourceSystemConvert {
    AttSourceSystemConvert INSTANCE = Mappers.getMapper(AttSourceSystemConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param attSourceSystemPageReqVO Request parameters
     * @return AttSourceSystemDO
     */
     AttSourceSystemDO convertToDO(AttSourceSystemPageReqVO attSourceSystemPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param attSourceSystemSaveReqVO Save request parameters
     * @return AttSourceSystemDO
     */
     AttSourceSystemDO convertToDO(AttSourceSystemSaveReqVO attSourceSystemSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param attSourceSystemDO Entity object
     * @return AttSourceSystemRespVO
     */
     AttSourceSystemRespVO convertToRespVO(AttSourceSystemDO attSourceSystemDO);

    /**
     * Convert DOList to RespVOList
     * @param attSourceSystemDOList Entity object list
     * @return List<AttSourceSystemRespVO>
     */
     List<AttSourceSystemRespVO> convertToRespVOList(List<AttSourceSystemDO> attSourceSystemDOList);
}
