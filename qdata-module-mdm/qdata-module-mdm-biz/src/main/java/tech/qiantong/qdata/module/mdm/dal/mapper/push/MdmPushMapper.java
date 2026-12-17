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

package tech.qiantong.qdata.module.mdm.dal.mapper.push;

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushRespVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;

import java.util.Arrays;

import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

/**
 * 主数据推送Mapper接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface MdmPushMapper extends BaseMapperX<MdmPushDO> {

    default PageResult<MdmPushRespVO> selectPage(MdmPushPageReqVO reqVO) {
        MPJLambdaWrapperX<MdmPushDO> lambdaWrapper = new MPJLambdaWrapperX<>();

        String joinPushStr = "(SELECT\n" +
                "                ti1.PUSH_ID, ti1.CREATE_TIME, ti1.PUSH_SCOPE, ti1.PUSH_MODE," +
                "                ti1.PUSH_TIME , ti1.PUSH_RESULT, ti1.TOTAL_COUNT, ti1.SUCCESS_COUNT , ti1.FAIL_COUNT , ti1.FAIL_CAUSE \n" +
                "            FROM\n" +
                "                MDM_PUSH_INSTANCE ti1\n" +
                "                JOIN (\n" +
                "                    SELECT\n" +
                "                        ti2.PUSH_ID,MAX(ti2.CREATE_TIME) AS CREATE_TIME\n" +
                "                    FROM\n" +
                "                        MDM_PUSH_INSTANCE ti2\n" +
                "                    WHERE\n" +
                "                        ti2.DEL_FLAG = '0'\n" +
                "                    GROUP BY ti2.PUSH_ID\n" +
                "                ) maxData ON maxData.PUSH_ID = ti1.PUSH_ID AND maxData.CREATE_TIME = ti1.CREATE_TIME\n" +
                "            WHERE\n" +
                "                ti1.DEL_FLAG = '0') ti ON ti.PUSH_ID = t.ID";

        lambdaWrapper.select(
                        "u.PHONENUMBER AS createPhoneNumber",
                        "ti.PUSH_TIME AS lastPushTime",
                        "ti.TOTAL_COUNT AS lastPushTotalCount",
                        "ti.SUCCESS_COUNT AS lastPushSuccessCount",
                        "ti.FAIL_COUNT AS lastPushFailCount",
                        "ti.FAIL_CAUSE AS lastPushFailCause",
                        "ti.PUSH_RESULT AS lastPushResult")
                .selectAs(MdmModelDO::getName, "modelName")
                .selectAs(MdmModelDO::getTableName, "tableName")
                .selectAs(MdmModelDO::getTableComment, "tableComment")
                .leftJoin("SYSTEM_USER u on t.CREATOR_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .leftJoin(joinPushStr)
                .leftJoin(MdmModelDO.class, "m", MdmModelDO::getId, MdmPushDO::getModelId)
                .eq(StringUtils.isNotBlank(reqVO.getLastPushResult()), "ti.PUSH_RESULT", reqVO.getLastPushResult());

        // 构造动态查询条件
        lambdaWrapper
                .selectAll(MdmPushDO.class)
                .eqIfPresent(MdmPushDO::getModelId, reqVO.getModelId())
                .likeIfPresent(MdmPushDO::getModelCode, reqVO.getModelCode())
                .likeIfPresent(MdmPushDO::getName, reqVO.getName())
                .eqIfPresent(MdmPushDO::getPushScope, reqVO.getPushScope())
                .eqIfPresent(MdmPushDO::getPushMode, reqVO.getPushMode())
                .eqIfPresent(MdmPushDO::getReceiverUrl, reqVO.getReceiverUrl())
                .eqIfPresent(MdmPushDO::getHttpMethod, reqVO.getHttpMethod())
                .eqIfPresent(MdmPushDO::getTimeOut, reqVO.getTimeOut())
                .eqIfPresent(MdmPushDO::getAuthType, reqVO.getAuthType())
                .eqIfPresent(MdmPushDO::getAuthToken, reqVO.getAuthToken())
                .eqIfPresent(MdmPushDO::getFailRetryFlag, reqVO.getFailRetryFlag())
                .eqIfPresent(MdmPushDO::getFailRetryTimes, reqVO.getFailRetryTimes())
                .eqIfPresent(MdmPushDO::getFailRetryInterval, reqVO.getFailRetryInterval())
                .eqIfPresent(MdmPushDO::getFailRetryOutType, reqVO.getFailRetryOutType())
                .eqIfPresent(MdmPushDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(MdmPushDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(MdmPushDO::getDescription, reqVO.getDescription())
                .ge(reqVO.getStartTime() != null, MdmPushDO::getCreateTime, reqVO.getStartTime())
                .le(reqVO.getEndTime() != null, MdmPushDO::getCreateTime, reqVO.getEndTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(MdmPushDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()),
                        StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn()
                                                                                                                                      .split(","))
                                                                                                                        .stream()
                                                                                                                        .map(e -> "t." + LambdaQueryWrapperX.camelToUnderline(e))
                                                                                                                        .collect(Collectors.toList()) : null);
        return selectJoinPage(reqVO, MdmPushRespVO.class, lambdaWrapper);
    }
}
