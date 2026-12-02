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

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;

/**
 * Theme Domain Convert
 *
 * @author FXB
 * @date 2026-03-24
 */
@Mapper
public interface DmThemeDomainConvert {
    DmThemeDomainConvert INSTANCE = Mappers.getMapper(DmThemeDomainConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dmThemeDomainPageReqVO Request params
     * @return DmThemeDomainDO
     */
     DmThemeDomainDO convertToDO(DmThemeDomainPageReqVO dmThemeDomainPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dmThemeDomainSaveReqVO Save request params
     * @return DmThemeDomainDO
     */
     DmThemeDomainDO convertToDO(DmThemeDomainSaveReqVO dmThemeDomainSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dmThemeDomainDO Entity object
     * @return DmThemeDomainRespVO
     */
     DmThemeDomainRespVO convertToRespVO(DmThemeDomainDO dmThemeDomainDO);

    /**
     * Convert DO List to RespVO List
     * @param dmThemeDomainDOList Entity object list
     * @return List<DmThemeDomainRespVO>
     */
     List<DmThemeDomainRespVO> convertToRespVOList(List<DmThemeDomainDO> dmThemeDomainDOList);
}
