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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.common.enums.TaskCatEnum;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskStatisticsRespVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;

import java.util.*;

import tech.qiantong.qdata.common.core.page.PageResult;

import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;

/**
 * Data Integration Task Mapper
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface DppEtlTaskMapper extends BaseMapperX<DppEtlTaskDO> {

    default DppEtlTaskDO selectByIdForUpdate(Long id) {
        return selectOne(com.baomidou.mybatisplus.core.toolkit.Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getId, id)
                .last("FOR UPDATE"));
    }


    IPage<DppEtlTaskRespVO> getDppEtlTaskPage(Page page, @Param("params") DppEtlTaskPageReqVO reqVO);

    /** 从候选整库任务中筛出使用流式同步的任务。 */
    List<Long> selectStreamingSyncTaskIds(@Param("ids") Collection<Long> ids);

    List<Long> getDppEtlTaskIdList(@Param("params") DppEtlTaskPageReqVO reqVO);

    DppEtlTaskStatisticsRespVO getDppEtlTaskStatistics(@Param("projectId") Long projectId,
                                                       @Param("projectCode") String projectCode,
                                                       @Param("taskType") String taskType,
                                                       @Param("beginOfDay") Date beginOfDay,
                                                       @Param("endOfDay") Date endOfDay,
                                                       @Param("processType") String processType);

    default PageResult<DppEtlTaskDO> selectPage(DppEtlTaskPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapper<DppEtlTaskDO> lambdaWrapper = new MPJLambdaWrapper();

        String leftJoin = TaskCatEnum.findEnumByType(reqVO.getType()) + " t2 on t.CAT_CODE = t2.CODE AND t2.DEL_FLAG = '0'";

        lambdaWrapper.selectAll(DppEtlTaskDO.class)
                .select("t2.NAME AS catName",
                        "t3.CRON_EXPRESSION AS cronExpression"
                        ,"t3.STATUS AS schedulerState"
                        , "(SELECT MAX(ti.CREATE_TIME) FROM DPP_ETL_TASK_INSTANCE ti WHERE ti.TASK_CODE = t.CODE AND ti.DEL_FLAG = '0') AS lastExecuteTime")
                .leftJoin(leftJoin)
                .leftJoin("DPP_ETL_SCHEDULER t3 ON t.id = t3.task_id " +
                        "AND t3.DEL_FLAG = '0' " +
                        "AND t3.ID = (SELECT MAX(scheduler.ID) FROM DPP_ETL_SCHEDULER scheduler " +
                        "WHERE scheduler.TASK_ID = t.ID AND scheduler.DEL_FLAG = '0')")
                .eq(StringUtils.isNotBlank(reqVO.getType()), DppEtlTaskDO::getType, reqVO.getType())
                .likeRight(StringUtils.isNotBlank(reqVO.getCatCode()), DppEtlTaskDO::getCatCode, reqVO.getCatCode())
                .like(StringUtils.isNotBlank(reqVO.getName()), DppEtlTaskDO::getName, reqVO.getName())
                .eq(StringUtils.isNotBlank(reqVO.getCode()), DppEtlTaskDO::getCode, reqVO.getCode())
                .ne(DppEtlTaskDO::getStatus,"-2")
                .ne(DppEtlTaskDO::getStatus,"-3")
                .eq(reqVO.getProjectId() != null, DppEtlTaskDO::getProjectId, reqVO.getProjectId())
                .eq(StringUtils.isNotBlank(reqVO.getProjectCode()), DppEtlTaskDO::getProjectCode, reqVO.getProjectCode())
                .eq(StringUtils.isNotBlank(reqVO.getPersonCharge()), DppEtlTaskDO::getPersonCharge, reqVO.getPersonCharge())
                .eq(StringUtils.isNotBlank(reqVO.getLocations()), DppEtlTaskDO::getLocations, reqVO.getLocations())
                .eq(StringUtils.isNotBlank(reqVO.getDescription()), DppEtlTaskDO::getDescription, reqVO.getDescription())
                .eq(StringUtils.isNotBlank(reqVO.getStatus()), DppEtlTaskDO::getStatus, reqVO.getStatus())
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);

//
//        lambdaWrapper.selectAll(DppEtlTaskDO.class)
//                .select("t2.NAME AS catName",
//                        "t3.CRON_EXPRESSION AS cronExpression",
//                        "t3.STATUS AS schedulerState",
//                        "ti.CREATE_TIME AS lastExecuteTime",
//                        "ti.STATUS AS lastExecuteStatus")
//                .leftJoin(leftJoin)
//                .leftJoin("DPP_ETL_SCHEDULER t3 ON t.id = t3.task_id AND t3.DEL_FLAG = '0'")
//                .leftJoin("(SELECT ti1.TASK_CODE, ti1.CREATE_TIME, ti1.STATUS " +
//                        " FROM DPP_ETL_TASK_INSTANCE ti1 " +
//                        " WHERE ti1.DEL_FLAG = '0' " +
//                        "   AND ti1.CREATE_TIME = ( " +
//                        "       SELECT MAX(ti2.CREATE_TIME) " +
//                        "       FROM DPP_ETL_TASK_INSTANCE ti2 " +
//                        "       WHERE ti2.TASK_CODE = ti1.TASK_CODE " +
//                        "         AND ti2.DEL_FLAG = '0')) ti " +
//                        " ON ti.TASK_CODE = t.CODE")
//                .eq(StringUtils.isNotBlank(reqVO.getType()), DppEtlTaskDO::getType, reqVO.getType())
//                .likeRight(StringUtils.isNotBlank(reqVO.getCatCode()), DppEtlTaskDO::getCatCode, reqVO.getCatCode())
//                .like(StringUtils.isNotBlank(reqVO.getName()), DppEtlTaskDO::getName, reqVO.getName())
//                .eq(StringUtils.isNotBlank(reqVO.getCode()), DppEtlTaskDO::getCode, reqVO.getCode())
//                .ne(DppEtlTaskDO::getStatus,"-2")
//                .ne(DppEtlTaskDO::getStatus,"-3")
//                .eq(reqVO.getProjectId() != null, DppEtlTaskDO::getProjectId, reqVO.getProjectId())
//                .eq(StringUtils.isNotBlank(reqVO.getProjectCode()), DppEtlTaskDO::getProjectCode, reqVO.getProjectCode())
//                .eq(StringUtils.isNotBlank(reqVO.getPersonCharge()), DppEtlTaskDO::getPersonCharge, reqVO.getPersonCharge())
//                .eq(StringUtils.isNotBlank(reqVO.getLocations()), DppEtlTaskDO::getLocations, reqVO.getLocations())
//                .eq(StringUtils.isNotBlank(reqVO.getDescription()), DppEtlTaskDO::getDescription, reqVO.getDescription())
//                .eq(StringUtils.isNotBlank(reqVO.getStatus()), DppEtlTaskDO::getStatus, reqVO.getStatus())
//                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);

        // Build dynamic query conditions
        return selectJoinPage(reqVO, DppEtlTaskDO.class, lambdaWrapper);
    }


    int checkTaskIdInSubTasks(Long id);

    int checkTaskIdInDatasource(@Param("datasourceIdList") List<Long> datasourceIdList,@Param("projectIdList") List<Long> projectIdList);

    int checkTaskIdInAsset(@Param("assetIdList") List<Long> assetIdList);
    List<Map<String, Object>> getTaskCategoryStatistics();

    List<Map<String, Object>> statisticsByType();

    /**
     * 将老的 CAT_CODE 批量更新成新的 CAT_CODE
     *
     * @param oldCatCode 旧分类编码
     * @param newCatCode 新分类编码
     * @return 受影响行数
     */
    default int updateCatCode(String oldCatCode, String newCatCode,List<String> listType) {
        return this.update(
                null,
                Wrappers.<DppEtlTaskDO>lambdaUpdate()
                        .set(DppEtlTaskDO::getCatCode, newCatCode)
                        .eq(DppEtlTaskDO::getDelFlag, "0")
                        .in(DppEtlTaskDO::getType,listType)
                        .eq(DppEtlTaskDO::getCatCode, oldCatCode)
        );
    }

    IPage<DppEtlTaskRespVO> selectDBSyncTaskPage(Page page, @Param("params") DppEtlTaskPageReqVO dppEtlTask);

    DppEtlTaskDO getDbSyncTaskById(Long id);
}
