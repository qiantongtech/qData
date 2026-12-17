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

package tech.qiantong.qdata.module.dm.dal.mapper.dm;

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataDomainPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataDomainDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 数据域管理Mapper接口
 *
 * @author FXB
 * @date 2026-03-24
 */
public interface DmDataDomainMapper extends BaseMapperX<DmDataDomainDO> {

    default PageResult<DmDataDomainDO> selectPage(DmDataDomainPageReqVO reqVO) {
        MPJLambdaWrapperX<DmDataDomainDO> lambdaWrapper = new MPJLambdaWrapperX<>();
        lambdaWrapper.selectAll(DmDataDomainDO.class)
                .select("u.NICK_NAME AS ownerUserName", "u.PHONENUMBER AS ownerUserPhoneNumber")
                .leftJoin("SYSTEM_USER u on t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .exists(reqVO.getBusinessCategoryId() != null,
                        "SELECT 1 FROM DM_BUSINESS_DOMAIN_REL c " +
                                "WHERE c.DATA_DOMAIN_ID = t.ID " +
                                "AND c.BUSINESS_CATEGORY_ID = {0} " +
                                "AND c.DEL_FLAG = '0'",
                        reqVO.getBusinessCategoryId());

        lambdaWrapper
                .likeIfPresent(DmDataDomainDO::getName, reqVO.getName())
                .likeIfPresent(DmDataDomainDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmDataDomainDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmDataDomainDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DmDataDomainDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmDataDomainDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()),
                        StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn()
                                                                                                                                      .split(","))
                                                                                                                        .stream()
                                                                                                                        .map(e -> "t." + LambdaQueryWrapperX.camelToUnderline(e))
                                                                                                                        .collect(Collectors.toList()) : null);
        return selectJoinPage(reqVO, DmDataDomainDO.class, lambdaWrapper);
    }
    //根据业务域id 查询数据域集合 中间表 DmBusinessDomainRelDO select

    default PageResult<DmDataDomainDO> selectlistBybusinessDomainId(DmDataDomainPageReqVO reqVO) {
        MPJLambdaWrapperX<DmDataDomainDO> lambdaWrapper = new MPJLambdaWrapperX<>();
        lambdaWrapper.selectAll(DmDataDomainDO.class)
                .select("u.NICK_NAME AS ownerUserName", "u.PHONENUMBER AS ownerUserPhoneNumber")
                .leftJoin("DM_BUSINESS_DOMAIN_REL t3 ON t3.DATA_DOMAIN_ID=t.ID  AND t3.DEL_FLAG = '0'")
                .leftJoin("DM_BUSINESS_CATEGORY t4 ON t4.ID=t3.BUSINESS_CATEGORY_ID AND t4.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER u on t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .eq(reqVO.getBusinessDomainId() != null, "t4.ID", reqVO.getBusinessDomainId());
        return selectJoinPage(reqVO, DmDataDomainDO.class, lambdaWrapper);
    }

}
