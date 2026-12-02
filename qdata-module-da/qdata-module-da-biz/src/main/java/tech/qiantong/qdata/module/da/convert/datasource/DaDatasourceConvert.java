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

package tech.qiantong.qdata.module.da.convert.datasource;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourcePageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceRespVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.datasource.DaDatasourceDO;

import java.util.List;

/**
 * Datasource Convert
 *
 * @author lhs
 * @date 2025-01-21
 */
@Mapper
public interface DaDatasourceConvert {
    DaDatasourceConvert INSTANCE = Mappers.getMapper(DaDatasourceConvert.class);

    /**
     * PageReqVO to DO
     * @param daDatasourcePageReqVO request parameters
     * @return DaDatasourceDO
     */
     DaDatasourceDO convertToDO(DaDatasourcePageReqVO daDatasourcePageReqVO);

    /**
     * SaveReqVO to DO
     * @param daDatasourceSaveReqVO save request parameters
     * @return DaDatasourceDO
     */
     DaDatasourceDO convertToDO(DaDatasourceSaveReqVO daDatasourceSaveReqVO);

    /**
     * DO to RespVO
     * @param daDatasourceDO entity object
     * @return DaDatasourceRespVO
     */
     DaDatasourceRespVO convertToRespVO(DaDatasourceDO daDatasourceDO);

    /**
     * DOList to RespVOList
     * @param daDatasourceDOList entity object list
     * @return List<DaDatasourceRespVO>
     */
     List<DaDatasourceRespVO> convertToRespVOList(List<DaDatasourceDO> daDatasourceDOList);
}
