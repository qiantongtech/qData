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

package tech.qiantong.qdata.module.att.dal.mapper.client;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.client.vo.AttClientApiRelPageReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.client.AttClientApiRelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * App API Service Association Mapper Interface
 *
 * @author FXB
 * @date 2025-08-21
 */
public interface AttClientApiRelMapper extends BaseMapperX<AttClientApiRelDO> {

    default PageResult<AttClientApiRelDO> selectPage(AttClientApiRelPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapper<AttClientApiRelDO> lambdaWrapper = new MPJLambdaWrapper();

        // CONCAT("/services/",CONCAT(t2.API_VERSION,t2.API_URL))
        lambdaWrapper.selectAll(AttClientApiRelDO.class)
                .select("t2.NAME AS apiName",
                        "CONCAT('/services/',CONCAT(t2.API_VERSION,t2.API_URL)) AS apiUrl",
                        "t2.REQ_METHOD AS reqMethod")
                .leftJoin("DS_API t2 ON t.API_ID = t2.ID AND t2.DEL_FLAG = '0'")
                .eq(reqVO.getClientId() != null, AttClientApiRelDO::getClientId, reqVO.getClientId())
                .eq(reqVO.getApiId() != null, AttClientApiRelDO::getApiId, reqVO.getApiId())
                .eq(StringUtils.isNotBlank(reqVO.getPvFlag()), AttClientApiRelDO::getPvFlag, reqVO.getPvFlag())
//                .eq(AttClientApiRelDO::getStartTime, reqVO.getStartTime())
//                .eq(AttClientApiRelDO::getEndTime, reqVO.getEndTime())
                .eq(StringUtils.isNotBlank(reqVO.getStatus()), AttClientApiRelDO::getStatus, reqVO.getStatus())
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);

        // Build dynamic query conditions
        return selectJoinPage(reqVO, AttClientApiRelDO.class, lambdaWrapper);
    }
}
