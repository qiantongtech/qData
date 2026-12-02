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

package tech.qiantong.qdata.module.dg.convert.dataCategory;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategory.vo.DgDataCategoryPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategory.vo.DgDataCategoryRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategory.vo.DgDataCategorySaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataCategory.DgDataCategoryDO;

/**
 * Data Category Convert
 *
 * @author qdata
 * @date 2026-04-07
 */
@Mapper
public interface DgDataCategoryConvert {
    DgDataCategoryConvert INSTANCE = Mappers.getMapper(DgDataCategoryConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dgDataCategoryPageReqVO request params
     * @return DgDataCategoryDO
     */
     DgDataCategoryDO convertToDO(DgDataCategoryPageReqVO dgDataCategoryPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dgDataCategorySaveReqVO save request params
     * @return DgDataCategoryDO
     */
     DgDataCategoryDO convertToDO(DgDataCategorySaveReqVO dgDataCategorySaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dgDataCategoryDO entity object
     * @return DgDataCategoryRespVO
     */
     DgDataCategoryRespVO convertToRespVO(DgDataCategoryDO dgDataCategoryDO);

    /**
     * Convert DO List to RespVO List
     * @param dgDataCategoryDOList entity object list
     * @return List<DgDataCategoryRespVO>
     */
     List<DgDataCategoryRespVO> convertToRespVOList(List<DgDataCategoryDO> dgDataCategoryDOList);
}
