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

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeDO;

import java.util.Arrays;

import tech.qiantong.qdata.common.core.page.PageResult;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodePageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * Data Integration Node Mapper
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface DppEtlNodeMapper extends BaseMapperX<DppEtlNodeDO> {

    default PageResult<DppEtlNodeDO> selectPage(DppEtlNodePageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DppEtlNodeDO>().eqIfPresent(DppEtlNodeDO::getType, reqVO.getType())
                .likeIfPresent(DppEtlNodeDO::getName, reqVO.getName())
                .eqIfPresent(DppEtlNodeDO::getCode, reqVO.getCode())
                .eqIfPresent(DppEtlNodeDO::getVersion, reqVO.getVersion())
                .eqIfPresent(DppEtlNodeDO::getProjectId, reqVO.getProjectId())
                .eqIfPresent(DppEtlNodeDO::getProjectCode, reqVO.getProjectCode())
                .eqIfPresent(DppEtlNodeDO::getParameters, reqVO.getParameters())
                .eqIfPresent(DppEtlNodeDO::getPriority, reqVO.getPriority())
                .eqIfPresent(DppEtlNodeDO::getFailRetryTimes, reqVO.getFailRetryTimes())
                .eqIfPresent(DppEtlNodeDO::getFailRetryInterval, reqVO.getFailRetryInterval())
                .eqIfPresent(DppEtlNodeDO::getTimeout, reqVO.getTimeout())
                .eqIfPresent(DppEtlNodeDO::getDelayTime, reqVO.getDelayTime())
                .eqIfPresent(DppEtlNodeDO::getCpuQuota, reqVO.getCpuQuota())
                .eqIfPresent(DppEtlNodeDO::getMemoryMax, reqVO.getMemoryMax())
                .eqIfPresent(DppEtlNodeDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DppEtlNodeDO::getDsId, reqVO.getDsId())
                .eqIfPresent(DppEtlNodeDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add exact name match condition (name = '<name>')
                // .likeIfPresent(DppEtlNodeDO::getName, reqVO.getName())
                // Order by createTime descending
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }

    void removeOldDppEtlNode(List<String> code);

    /**
     * 根据节点类型及子任务编码进行数量统计
     *
     * @param type
     * @return
     */
    Long countByTypeAndTaskCode(@Param("type") String type, @Param("taskCode") String taskCode);

    /**
     * 根据节点类型及子任务编码获取任务编码列表
     *
     * @param type
     * @return
     */
    List<String> listTaskCodeByTypeAndTaskCode(@Param("type") String type, @Param("taskCode") String taskCode);

    /** 查询其他有效实时任务中的 TDengine 输入节点参数。 */
    List<String> selectActiveTdengineReaderParameters(@Param("excludeTaskId") Long excludeTaskId);
}
