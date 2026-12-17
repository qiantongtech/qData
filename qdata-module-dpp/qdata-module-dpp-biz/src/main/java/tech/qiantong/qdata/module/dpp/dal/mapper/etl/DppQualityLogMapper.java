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

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppQualityLogDO;

import java.util.Arrays;

import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppQualityLogPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * Data Quality Log Mapper
 *
 * @author qdata
 * @date 2025-07-19
 */
public interface DppQualityLogMapper extends BaseMapperX<DppQualityLogDO> {

//    default PageResult<DppQualityLogDO> selectPage(DppQualityLogPageReqVO reqVO) {
//        // Define sortable fields (prevent SQL injection, must match database column names)
//        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
//
//        // Build dynamic query conditions
//        return selectPage(reqVO, new LambdaQueryWrapperX<DppQualityLogDO>()
//                .likeIfPresent(DppQualityLogDO::getName, reqVO.getName())
//                .eqIfPresent(DppQualityLogDO::getSuccessFlag, reqVO.getSuccessFlag())
//                .eqIfPresent(DppQualityLogDO::getStartTime, reqVO.getStartTime())
//                .eqIfPresent(DppQualityLogDO::getEndTime, reqVO.getEndTime())
//                .eqIfPresent(DppQualityLogDO::getQualityId, reqVO.getQualityId())
//                .eqIfPresent(DppQualityLogDO::getScore, reqVO.getScore())
//                .eqIfPresent(DppQualityLogDO::getProblemData, reqVO.getProblemData())
//                .eqIfPresent(DppQualityLogDO::getCreateTime, reqVO.getCreateTime())
//                // If reqVO.getName() is not empty, add exact name match condition (name = '<name>')
//                // .likeIfPresent(DppQualityLogDO::getName, reqVO.getName())
//                // Order by createTime descending
//                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
//    }

    default PageResult<DppQualityLogDO> selectPage(DppQualityLogPageReqVO reqVO) {
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time", "start_time", "end_time"));

        MPJLambdaWrapperX<DppQualityLogDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DppQualityLogDO.class).innerJoin("DPP_QUALITY_TASK t2 ON t.QUALITY_ID = t2.ID AND t2.DEL_FLAG = '0' AND t2.ASSET_FLAG = '0'").likeIfExists(DppQualityLogDO::getName, reqVO.getName()).eqIfExists(DppQualityLogDO::getSuccessFlag, reqVO.getSuccessFlag()).eqIfExists(DppQualityLogDO::getStartTime, reqVO.getStartTime()).eqIfExists(DppQualityLogDO::getEndTime, reqVO.getEndTime()).eqIfExists(DppQualityLogDO::getQualityId, reqVO.getQualityId()).eqIfExists(DppQualityLogDO::getScore, reqVO.getScore()).eqIfExists(DppQualityLogDO::getProblemData, reqVO.getProblemData()).eqIfExists(DppQualityLogDO::getCreateTime, reqVO.getCreateTime());
        // Dynamic sort handling
        String orderByColumn = reqVO.getOrderByColumn();
        if (StringUtils.isBlank(orderByColumn)) {
            orderByColumn = "start_time";
            reqVO.setIsAsc("desc");
        }
        boolean isAsc = StringUtils.equals("asc", reqVO.getIsAsc());
        if (allowedColumns.contains(orderByColumn)) {
            wrapper.orderBy(true, isAsc, orderByColumn);
        }
        return selectPage(reqVO, wrapper);
    }

    default DppQualityLogDO selectPrevLogByIdWithWrapper(String id) {
        // 1) Get key fields of the current record first
        DppQualityLogDO cur = this.selectById(id);
        if (cur == null || cur.getQualityId() == null || cur.getStartTime() == null) {
            return null;
        }

        // 2) Build wrapper: same QUALITY_ID, get the next earlier one
        MPJLambdaWrapperX<DppQualityLogDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DppQualityLogDO.class).eq(DppQualityLogDO::getQualityId, cur.getQualityId()).eq(DppQualityLogDO::getDelFlag, "0").eq(DppQualityLogDO::getValidFlag, "1")
                // (start_time < current) OR (start_time = current AND id <> current)
                .and(w -> w.lt(DppQualityLogDO::getStartTime, cur.getStartTime()).or(x -> x.eq(DppQualityLogDO::getStartTime, cur.getStartTime()).ne(DppQualityLogDO::getId, id)))
                // Order by time descending to get the latest one before current
                .orderByDesc(DppQualityLogDO::getStartTime, DppQualityLogDO::getEndTime, DppQualityLogDO::getUpdateTime);

        // 3) Use pagination to get only one record (compatible with existing selectPage(reqVO, wrapper))
        DppQualityLogPageReqVO req = new DppQualityLogPageReqVO();
        req.setPageNum(1);
        req.setPageSize(1);

        PageResult<DppQualityLogDO> page = selectPage(req, wrapper);
        return (page == null || page.getRows() == null || page.getRows().isEmpty()) ? null : (DppQualityLogDO) page.getRows().get(0);
    }


    /**
     * 按天聚合：给定 QUALITY_ID 与时间范围，统计 TOTAL/PROBLEM_TOTAL，缺失日期补 0
     */
    List<Map<String, Object>> selectDailyAggByQualityIdWithRange(@Param("qualityId") String qualityId,
                                                                 @Param("startTime") String startTime,
                                                                 @Param("endTime") String endTime);
}
