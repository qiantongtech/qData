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

package tech.qiantong.qdata.module.dpp.convert.instance;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatPageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatSaveReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.instance.DppTaskInstanceStatDO;

/**
 * 任务实例统计 Convert
 *
 * @author qdata
 * @date 2026-08-24
 */
@Mapper
public interface DppTaskInstanceStatConvert {
    DppTaskInstanceStatConvert INSTANCE = Mappers.getMapper(DppTaskInstanceStatConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dppTaskInstanceStatPageReqVO 请求参数
     * @return DppTaskInstanceStatDO
     */
     DppTaskInstanceStatDO convertToDO(DppTaskInstanceStatPageReqVO dppTaskInstanceStatPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dppTaskInstanceStatSaveReqVO 保存请求参数
     * @return DppTaskInstanceStatDO
     */
     DppTaskInstanceStatDO convertToDO(DppTaskInstanceStatSaveReqVO dppTaskInstanceStatSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dppTaskInstanceStatDO 实体对象
     * @return DppTaskInstanceStatRespVO
     */
     DppTaskInstanceStatRespVO convertToRespVO(DppTaskInstanceStatDO dppTaskInstanceStatDO);

    /**
     * DOList 转换为 RespVOList
     * @param dppTaskInstanceStatDOList 实体对象列表
     * @return List<DppTaskInstanceStatRespVO>
     */
     List<DppTaskInstanceStatRespVO> convertToRespVOList(List<DppTaskInstanceStatDO> dppTaskInstanceStatDOList);
}
