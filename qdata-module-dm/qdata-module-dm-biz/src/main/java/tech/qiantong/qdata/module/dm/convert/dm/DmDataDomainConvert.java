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

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataDomainPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataDomainRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataDomainSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataDomainDO;

import java.util.List;

/**
 * 数据域管理 Convert
 *
 * @author FXB
 * @date 2026-03-24
 */
@Mapper
public interface DmDataDomainConvert {
    DmDataDomainConvert INSTANCE = Mappers.getMapper(DmDataDomainConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmDataDomainPageReqVO 请求参数
     * @return DmDataDomainDO
     */
     DmDataDomainDO convertToDO(DmDataDomainPageReqVO dmDataDomainPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmDataDomainSaveReqVO 保存请求参数
     * @return DmDataDomainDO
     */
     DmDataDomainDO convertToDO(DmDataDomainSaveReqVO dmDataDomainSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmDataDomainDO 实体对象
     * @return DmDataDomainRespVO
     */
     DmDataDomainRespVO convertToRespVO(DmDataDomainDO dmDataDomainDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmDataDomainDOList 实体对象列表
     * @return List<DmDataDomainRespVO>
     */
     List<DmDataDomainRespVO> convertToRespVOList(List<DmDataDomainDO> dmDataDomainDOList);
}
