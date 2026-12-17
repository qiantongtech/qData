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

package tech.qiantong.qdata.module.system.convert.category;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategoryPageReqVO;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategoryRespVO;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategorySaveReqVO;
import tech.qiantong.qdata.module.system.dal.dataobject.category.SystemCategoryDO;

import java.util.List;

/**
 * 系统分类 Convert
 *
 * @author qdata
 * @date 2026-09-11
 */
@Mapper
public interface SystemCategoryConvert {
    SystemCategoryConvert INSTANCE = Mappers.getMapper(SystemCategoryConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param systemCategoryPageReqVO 请求参数
     * @return SystemCategoryDO
     */
     SystemCategoryDO convertToDO(SystemCategoryPageReqVO systemCategoryPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param systemCategorySaveReqVO 保存请求参数
     * @return SystemCategoryDO
     */
     SystemCategoryDO convertToDO(SystemCategorySaveReqVO systemCategorySaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param systemCategoryDO 实体对象
     * @return SystemCategoryRespVO
     */
     SystemCategoryRespVO convertToRespVO(SystemCategoryDO systemCategoryDO);

    /**
     * DOList 转换为 RespVOList
     * @param systemCategoryDOList 实体对象列表
     * @return List<SystemCategoryRespVO>
     */
     List<SystemCategoryRespVO> convertToRespVOList(List<SystemCategoryDO> systemCategoryDOList);
}
