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

package tech.qiantong.qdata.module.dm.convert.entity;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntitySaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;

import java.util.List;

/**
 * 实体 Convert
 *
 * @author qdata
 * @date 2026-09-11
 */
@Mapper
public interface DmEntityConvert {
    DmEntityConvert INSTANCE = Mappers.getMapper(DmEntityConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmEntityPageReqVO 请求参数
     * @return DmEntityDO
     */
     DmEntityDO convertToDO(DmEntityPageReqVO dmEntityPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmEntitySaveReqVO 保存请求参数
     * @return DmEntityDO
     */
     DmEntityDO convertToDO(DmEntitySaveReqVO dmEntitySaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmEntityDO 实体对象
     * @return DmEntityRespVO
     */
     DmEntityRespVO convertToRespVO(DmEntityDO dmEntityDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmEntityDOList 实体对象列表
     * @return List<DmEntityRespVO>
     */
     List<DmEntityRespVO> convertToRespVOList(List<DmEntityDO> dmEntityDOList);
}
