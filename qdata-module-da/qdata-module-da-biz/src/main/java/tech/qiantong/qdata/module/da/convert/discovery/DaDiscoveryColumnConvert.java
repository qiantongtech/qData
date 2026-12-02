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

package tech.qiantong.qdata.module.da.convert.discovery;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryColumnPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryColumnRespVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryColumnSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.discovery.DaDiscoveryColumnDO;

import java.util.List;

/**
 * Data Discovery Column Convert
 *
 * @author qdata
 * @date 2025-02-11
 */
@Mapper
public interface DaDiscoveryColumnConvert {
    DaDiscoveryColumnConvert INSTANCE = Mappers.getMapper(DaDiscoveryColumnConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param daDiscoveryColumnPageReqVO request parameters
     * @return DaDiscoveryColumnDO
     */
     DaDiscoveryColumnDO convertToDO(DaDiscoveryColumnPageReqVO daDiscoveryColumnPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param daDiscoveryColumnSaveReqVO save request parameters
     * @return DaDiscoveryColumnDO
     */
     DaDiscoveryColumnDO convertToDO(DaDiscoveryColumnSaveReqVO daDiscoveryColumnSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param daDiscoveryColumnDO entity object
     * @return DaDiscoveryColumnRespVO
     */
     DaDiscoveryColumnRespVO convertToRespVO(DaDiscoveryColumnDO daDiscoveryColumnDO);

    /**
     * Convert DOList to RespVOList
     * @param daDiscoveryColumnDOList entity object list
     * @return List<DaDiscoveryColumnRespVO>
     */
     List<DaDiscoveryColumnRespVO> convertToRespVOList(List<DaDiscoveryColumnDO> daDiscoveryColumnDOList);
}
