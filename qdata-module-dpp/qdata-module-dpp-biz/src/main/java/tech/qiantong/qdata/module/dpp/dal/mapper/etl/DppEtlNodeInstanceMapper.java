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

package tech.qiantong.qdata.module.dpp.dal.mapper.etl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.Flag;
import tech.qiantong.qdata.common.enums.TaskCatEnum;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeInstancePageReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeInstanceDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Data Integration Node Instance Mapper
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface DppEtlNodeInstanceMapper extends BaseMapperX<DppEtlNodeInstanceDO> {

    default PageResult<DppEtlNodeInstanceDO> selectPage(DppEtlNodeInstancePageReqVO reqVO) {

        MPJLambdaWrapper<DppEtlNodeInstanceDO> lambdaWrapper = new MPJLambdaWrapper();

        Map<String, String> orderColumnMap = new HashMap<>();
        orderColumnMap.put("id", "t.ID");
        orderColumnMap.put("startTime", "t.START_TIME");
        orderColumnMap.put("start_time", "t.START_TIME");
        orderColumnMap.put("endTime", "t.END_TIME");
        orderColumnMap.put("end_time", "t.END_TIME");
        orderColumnMap.put("createTime", "t.CREATE_TIME");
        orderColumnMap.put("create_time", "t.CREATE_TIME");
        orderColumnMap.put("updateTime", "t.UPDATE_TIME");
        orderColumnMap.put("update_time", "t.UPDATE_TIME");

        lambdaWrapper.selectAll(DppEtlNodeInstanceDO.class)
                .select(DppEtlTaskInstanceDO::getCommandType)
                .select("t3.NICK_NAME AS personChargeName")
//                .leftJoin("DPP_ETL_TASK_INSTANCE t2 ON t.TASK_INSTANCE_ID = t2.id AND t2.DEL_FLAG = '0'")
                .innerJoin(DppEtlTaskInstanceDO.class, DppEtlTaskInstanceDO::getId, DppEtlNodeInstanceDO::getTaskInstanceId)
                .leftJoin("SYSTEM_USER t3 ON t1.PERSON_CHARGE = t3.USER_ID AND t3.DEL_FLAG = '0'")
                .eq(DppEtlTaskInstanceDO::getSubTaskFlag, Flag.NO.getCode())
                .eq(DppEtlNodeInstanceDO::getTaskType, reqVO.getTaskType())
                // 整库实时节点的参数含版本表单，统一由有权限校验的整库任务实例接口展示。
                .apply("5".equals(StringUtils.trim(reqVO.getTaskType())),
                        "NOT " + DppEtlTaskInstanceMapper.etlProcessTypeCondition("t1", "5", "1"))
                .likeRight(StringUtils.isNotBlank(reqVO.getCatCode()), DppEtlTaskInstanceDO::getCatCode, reqVO.getCatCode())
                .like(StringUtils.isNotBlank(reqVO.getName()), DppEtlNodeInstanceDO::getName, reqVO.getName())
                .eq(StringUtils.isNotBlank(reqVO.getNodeType()), DppEtlNodeInstanceDO::getNodeType, reqVO.getNodeType())
                .eq(reqVO.getNodeId() != null, DppEtlNodeInstanceDO::getNodeId, reqVO.getNodeId())
                .eq(StringUtils.isNotBlank(reqVO.getNodeCode()), DppEtlNodeInstanceDO::getNodeCode, reqVO.getNodeCode())
                .eq(reqVO.getTaskInstanceId() != null, DppEtlNodeInstanceDO::getTaskInstanceId, reqVO.getTaskInstanceId())
                .like(StringUtils.isNotBlank(reqVO.getTaskInstanceName()), DppEtlNodeInstanceDO::getTaskInstanceName, reqVO.getTaskInstanceName())
                .like(StringUtils.isNotBlank(reqVO.getJobName()), DppEtlNodeInstanceDO::getTaskInstanceName, reqVO.getJobName())
                .eq(reqVO.getProjectId() != null, DppEtlNodeInstanceDO::getProjectId, reqVO.getProjectId())
                .eq(StringUtils.isNotBlank(reqVO.getProjectCode()), DppEtlNodeInstanceDO::getProjectCode, reqVO.getProjectCode())
                .gt(reqVO.getStartTime() != null, DppEtlNodeInstanceDO::getStartTime, reqVO.getStartTime())
                .le(reqVO.getEndTime() != null, DppEtlNodeInstanceDO::getEndTime, reqVO.getEndTime())
                .eq(StringUtils.isNotBlank(reqVO.getPriority()), DppEtlNodeInstanceDO::getPriority, reqVO.getPriority())
                .eq(StringUtils.isNotBlank(reqVO.getStatus()), DppEtlNodeInstanceDO::getStatus, reqVO.getStatus())
                .eq(reqVO.getDsId() != null, DppEtlNodeInstanceDO::getDsId, reqVO.getDsId())
                .eq(reqVO.getDsTaskInstanceId() != null, DppEtlNodeInstanceDO::getDsTaskInstanceId, reqVO.getDsTaskInstanceId())
                .eq(reqVO.getCreateTime() != null, DppEtlNodeInstanceDO::getCreateTime, reqVO.getCreateTime())
                .in(DppEtlNodeInstanceDO::getStatus, "1", "6", "7", "12");

        String orderColumn = orderColumnMap.get(reqVO.getOrderByColumn());
        if (StringUtils.isNotBlank(orderColumn)) {
            lambdaWrapper.orderByStr(true, StringUtils.equals("asc", reqVO.getIsAsc()), Arrays.asList(orderColumn));
        } else {
            lambdaWrapper.orderByDesc(DppEtlNodeInstanceDO::getStartTime);
        }

        // Build dynamic query conditions
        return selectJoinPage(reqVO, DppEtlNodeInstanceDO.class, lambdaWrapper);
    }
}
