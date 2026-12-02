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

package tech.qiantong.qdata.module.att.convert.Rel;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.att.controller.admin.tagAssetRel.vo.AttTagAssetRelPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.tagAssetRel.vo.AttTagAssetRelRespVO;
import tech.qiantong.qdata.module.att.controller.admin.tagAssetRel.vo.AttTagAssetRelSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.Rel.AttTagAssetRelDO;

import java.util.List;

/**
 * Tag-Asset Relationship Convert
 *
 * @author qdata
 * @date 2025-07-11
 */
@Mapper
public interface AttTagAssetRelConvert {
    AttTagAssetRelConvert INSTANCE = Mappers.getMapper(AttTagAssetRelConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param attTagAssetRelPageReqVO Request parameters
     * @return AttTagAssetRelDO
     */
     AttTagAssetRelDO convertToDO(AttTagAssetRelPageReqVO attTagAssetRelPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param attTagAssetRelSaveReqVO Save request parameters
     * @return AttTagAssetRelDO
     */
     AttTagAssetRelDO convertToDO(AttTagAssetRelSaveReqVO attTagAssetRelSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param attTagAssetRelDO Entity object
     * @return AttTagAssetRelRespVO
     */
     AttTagAssetRelRespVO convertToRespVO(AttTagAssetRelDO attTagAssetRelDO);

    /**
     * Convert DOList to RespVOList
     * @param attTagAssetRelDOList Entity object list
     * @return List<AttTagAssetRelRespVO>
     */
     List<AttTagAssetRelRespVO> convertToRespVOList(List<AttTagAssetRelDO> attTagAssetRelDOList);
}
