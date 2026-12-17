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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskInstanceTreeListRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskInstanceTreeListReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeInstanceDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;

import java.util.Arrays;

import tech.qiantong.qdata.common.core.page.PageResult;

import java.util.HashSet;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskInstancePageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;

/**
 * Data Integration Task Instance Mapper
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface DppEtlTaskInstanceMapper extends BaseMapperX<DppEtlTaskInstanceDO> {

    default PageResult<DppEtlTaskInstanceDO> selectPage(DppEtlTaskInstancePageReqVO reqVO) {

        MPJLambdaWrapper<DppEtlTaskInstanceDO> lambdaWrapper = new MPJLambdaWrapper<>();
        String etlProcessTypeCondition = etlProcessTypeCondition("t", reqVO.getTaskType(), reqVO.getProcessType());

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
        orderColumnMap.put("fileCount", "(SELECT COUNT(*) FROM DPP_ETL_NODE_INSTANCE fileNode WHERE fileNode.TASK_INSTANCE_ID = t.ID AND fileNode.NODE_CODE LIKE 'file-writer-%' AND fileNode.DEL_FLAG = '0')");
        orderColumnMap.put("successFileCount", "(SELECT COUNT(*) FROM DPP_ETL_NODE_INSTANCE fileNode WHERE fileNode.TASK_INSTANCE_ID = t.ID AND fileNode.NODE_CODE LIKE 'file-writer-%' AND fileNode.STATUS = '7' AND fileNode.DEL_FLAG = '0')");
        orderColumnMap.put("failedFileCount", "(SELECT COUNT(*) FROM DPP_ETL_NODE_INSTANCE fileNode WHERE fileNode.TASK_INSTANCE_ID = t.ID AND fileNode.NODE_CODE LIKE 'file-writer-%' AND fileNode.STATUS = '6' AND fileNode.DEL_FLAG = '0')");

        lambdaWrapper.selectAll(DppEtlTaskInstanceDO.class)
                .select("cat.NAME AS catName", "t3.NICK_NAME AS personChargeName",
                        "creator.PHONENUMBER AS createPhone")
                // 类目编码没有唯一约束，每个实例最多关联一条类目记录，避免影响分页总数。
                .leftJoin("ATT_TASK_CAT cat ON cat.ID = (SELECT MAX(c.ID) FROM ATT_TASK_CAT c"
                        + " WHERE c.PROJECT_ID = t.PROJECT_ID AND c.CODE = t.CAT_CODE AND c.DEL_FLAG = '0')")
                .leftJoin("SYSTEM_USER t3 ON t.PERSON_CHARGE = t3.USER_ID AND t3.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER creator ON t.CREATOR_ID = creator.USER_ID AND creator.DEL_FLAG = '0'")
                .like(StringUtils.isNotBlank(reqVO.getName()),DppEtlTaskInstanceDO::getName, reqVO.getName())
                .likeRight(StringUtils.isNotBlank(reqVO.getCatCode()), DppEtlTaskInstanceDO::getCatCode, reqVO.getCatCode())
                .eq(StringUtils.isNotBlank(reqVO.getTaskType()),DppEtlTaskInstanceDO::getTaskType, reqVO.getTaskType())
                .apply(etlProcessTypeCondition != null, etlProcessTypeCondition)
                // 按实例对应的任务版本查询，节点实例尚未创建时也可判断同步模式。
                .apply(StringUtils.equals(reqVO.getTaskType(), "5"),
                        "(EXISTS (SELECT 1 FROM DPP_ETL_TASK_NODE_REL_LOG rel"
                                + " JOIN DPP_ETL_NODE_LOG nl ON nl.CODE = rel.POST_NODE_CODE"
                                + " AND nl.VERSION = rel.POST_NODE_VERSION AND nl.DEL_FLAG = '0'"
                                + " WHERE rel.TASK_CODE = t.TASK_CODE AND rel.TASK_VERSION = t.TASK_VERSION"
                                + " AND rel.DEL_FLAG = '0' AND (nl.PARAMETERS LIKE {0} OR nl.PARAMETERS LIKE {1}))"
                                // 旧版本可能缺少关系快照；仅使用这次执行的节点版本判定离线模式。
                                + " OR (NOT EXISTS (SELECT 1 FROM DPP_ETL_TASK_NODE_REL_LOG rel"
                                + " WHERE rel.TASK_CODE = t.TASK_CODE AND rel.TASK_VERSION = t.TASK_VERSION"
                                + " AND rel.DEL_FLAG = '0')"
                                + " AND EXISTS (SELECT 1 FROM DPP_ETL_NODE_INSTANCE ni"
                                + " JOIN DPP_ETL_NODE_LOG nl ON nl.CODE = ni.NODE_CODE AND nl.VERSION = ni.NODE_VERSION"
                                + " WHERE ni.TASK_INSTANCE_ID = t.ID AND nl.PROJECT_ID = t.PROJECT_ID"
                                + " AND ni.DEL_FLAG = '0' AND nl.DEL_FLAG = '0' AND nl.COMPONENT_TYPE = 'ALL_DB_SYNC'"
                                + " AND (nl.PARAMETERS LIKE {0} OR nl.PARAMETERS LIKE {1}))))",
                        "%\"executionMode\":\"BATCH\"%", "%\"job.mode\":\"BATCH\"%")
                .eq(reqVO.getTaskId() !=null,DppEtlTaskInstanceDO::getTaskId, reqVO.getTaskId())
                .eq(StringUtils.isNotBlank(reqVO.getTaskCode()),DppEtlTaskInstanceDO::getTaskCode, reqVO.getTaskCode())
                .eq(reqVO.getTaskVersion() !=null,DppEtlTaskInstanceDO::getTaskVersion, reqVO.getTaskVersion())
                .eq(StringUtils.isNotBlank(reqVO.getPersonCharge()),DppEtlTaskInstanceDO::getPersonCharge, reqVO.getPersonCharge())
                .eq(reqVO.getProjectId() !=null,DppEtlTaskInstanceDO::getProjectId, reqVO.getProjectId())
                .eq(StringUtils.isNotBlank(reqVO.getProjectCode()),DppEtlTaskInstanceDO::getProjectCode, reqVO.getProjectCode())
                .ge(reqVO.getStartTime() != null,
                        DppEtlTaskInstanceDO::getStartTime, reqVO.getStartTime())
                .le(reqVO.getEndTime() != null,
                        DppEtlTaskInstanceDO::getStartTime, reqVO.getEndTime())
                .eq(StringUtils.isNotBlank(reqVO.getCommandType()),DppEtlTaskInstanceDO::getCommandType, reqVO.getCommandType())
                .eq(reqVO.getMaxTryTimes() !=null,DppEtlTaskInstanceDO::getMaxTryTimes, reqVO.getMaxTryTimes())
                .eq(StringUtils.isNotBlank(reqVO.getFailureStrategy()),DppEtlTaskInstanceDO::getFailureStrategy, reqVO.getFailureStrategy())
                .eq(StringUtils.isNotBlank(reqVO.getSubTaskFlag()),DppEtlTaskInstanceDO::getSubTaskFlag, reqVO.getSubTaskFlag())
                .in(StringUtils.equals(reqVO.getTaskType(), "3") && StringUtils.equals(reqVO.getStatus(), "waiting"),
                        DppEtlTaskInstanceDO::getStatus, "0", "12")
                .eq(StringUtils.equals(reqVO.getTaskType(), "3") && StringUtils.equals(reqVO.getStatus(), "running"),
                        DppEtlTaskInstanceDO::getStatus, "1")
                .in(!StringUtils.equals(reqVO.getTaskType(), "3") && StringUtils.equals(reqVO.getStatus(), "running"),
                        DppEtlTaskInstanceDO::getStatus, "0", "1", "3", "12")
                .eq(StringUtils.equals(reqVO.getStatus(), "success"), DppEtlTaskInstanceDO::getStatus, "7")
                .eq(StringUtils.equals(reqVO.getStatus(), "failed"), DppEtlTaskInstanceDO::getStatus, "6")
                .in(StringUtils.equals(reqVO.getTaskType(), "3") && StringUtils.equals(reqVO.getStatus(), "stopped"),
                        DppEtlTaskInstanceDO::getStatus, "5", "9")
                .eq(StringUtils.isNotBlank(reqVO.getStatus())
                                && !(StringUtils.equals(reqVO.getTaskType(), "3") && StringUtils.equals(reqVO.getStatus(), "waiting"))
                                && !StringUtils.equals(reqVO.getStatus(), "running")
                                && !StringUtils.equals(reqVO.getStatus(), "success")
                                && !StringUtils.equals(reqVO.getStatus(), "failed")
                                && !(StringUtils.equals(reqVO.getTaskType(), "3") && StringUtils.equals(reqVO.getStatus(), "stopped")),
                        DppEtlTaskInstanceDO::getStatus, reqVO.getStatus())
                .eq(reqVO.getDsId() !=null,DppEtlTaskInstanceDO::getDsId, reqVO.getDsId())
                .eq(reqVO.getCreateTime() !=null,DppEtlTaskInstanceDO::getCreateTime, reqVO.getCreateTime())

                .in(StringUtils.equals(reqVO.getTaskType(), "3"),
                        DppEtlTaskInstanceDO::getStatus, "0", "1", "3", "5", "6", "7", "9", "12")
                .in(!StringUtils.equals(reqVO.getTaskType(), "3"),
                        DppEtlTaskInstanceDO::getStatus, "0", "1", "3", "5",  "6", "7", "12");

        String orderColumn = orderColumnMap.get(reqVO.getOrderByColumn());
        if (StringUtils.isNotBlank(orderColumn)) {
            lambdaWrapper.orderByStr(true, StringUtils.equals("asc", reqVO.getIsAsc()), Arrays.asList(orderColumn));
        } else {
            lambdaWrapper.orderByDesc(DppEtlTaskInstanceDO::getStartTime);
        }


        // 构造动态查询条件
        return selectJoinPage(reqVO, DppEtlTaskInstanceDO.class, lambdaWrapper);
    }

    static String etlProcessTypeCondition(String instanceTable, String taskType, String processType) {
        // 脚本实例列表和统计共用草稿分类，避免切换处理类型时统计包含其他实例。
        if (StringUtils.equals(taskType, "3") && StringUtils.equalsAny(processType, "BATCH", "STREAM")) {
            return "EXISTS (SELECT 1 FROM DPP_ETL_TASK dt WHERE dt.ID = " + instanceTable + ".TASK_ID"
                    + " AND dt.DEL_FLAG = '0' AND dt.DRAFT_JSON LIKE '%\"processType\":\"" + processType + "\"%')";
        }

        if (!StringUtils.equals(taskType, "1") || !StringUtils.equalsAny(processType, "1", "2")) {
            return null;
        }

        // 与数据开发的 ETL 任务菜单统一按任务配置分类，历史节点类型可能与所属任务的引擎不同。
        String draftEngine;
        String draftMode;
        String databaseType = MasterDataSourceConfig.getDatabaseType();
        if (StringUtils.equals(databaseType, "mysql")) {
            draftEngine = "(dt.DRAFT_JSON ->> '$.taskType')";
            draftMode = "(dt.DRAFT_JSON ->> '$.taskExecuteType')";
        } else if (StringUtils.equalsAny(databaseType, "kingbase8", "highgo", "postgresql")) {
            draftEngine = "(CAST(dt.DRAFT_JSON AS json) ->> 'taskType')";
            draftMode = "(CAST(dt.DRAFT_JSON AS json) ->> 'taskExecuteType')";
        } else if (StringUtils.equalsAny(databaseType, "dm8", "oracle")) {
            draftEngine = "JSON_VALUE(dt.DRAFT_JSON, '$.taskType')";
            draftMode = "JSON_VALUE(dt.DRAFT_JSON, '$.taskExecuteType')";
        } else {
            draftEngine = "CASE WHEN dt.DRAFT_JSON LIKE '%\"taskType\":\"FLINK\"%' THEN 'FLINK'"
                    + " WHEN dt.DRAFT_JSON LIKE '%\"taskType\":\"SPARK\"%' THEN 'SPARK'"
                    + " WHEN dt.DRAFT_JSON LIKE '%\"taskType\":\"DATAX\"%' THEN 'DATAX' END";
            draftMode = "CASE WHEN dt.DRAFT_JSON LIKE '%\"taskExecuteType\":\"STREAM\"%' THEN 'STREAM'"
                    + " WHEN dt.DRAFT_JSON LIKE '%\"taskExecuteType\":\"BATCH\"%' THEN 'BATCH' END";
        }
        boolean realtime = StringUtils.equals(processType, "1");
        String draftCondition = realtime ? draftEngine + " = 'FLINK' AND " + draftMode + " = 'STREAM'"
                : "(" + draftEngine + " IN ('SPARK', 'DATAX') OR " + draftMode + " = 'BATCH')";
        // 任务软删除后仍可通过保留的配置对实例归类。
        return "EXISTS (SELECT 1 FROM DPP_ETL_TASK dt WHERE dt.ID = " + instanceTable + ".TASK_ID"
                + " AND " + draftCondition + ")";
    }

    DppEtlTaskInstanceDO selectOneNew(@Param("reqVO") DppEtlTaskInstanceDO reqVO);

    /**
     * Query node instance list by task instance ID
     *
     * @param taskInstanceId
     * @return
     */
    List<DppEtlTaskInstanceTreeListRespVO> nodeListByTaskInstanceId(@Param("taskInstanceId") Long taskInstanceId);

    IPage<DppEtlTaskInstanceTreeListRespVO> treeList(Page page, @Param("params") DppEtlTaskInstanceTreeListReqVO params);

    /**
     * Get all node instances under sub-task
     *
     * @param taskInstanceId
     * @param nodeInstanceId
     * @return
     */
    List<DppEtlTaskInstanceTreeListRespVO> listSubNodeInstance(@Param("taskInstanceId") Long taskInstanceId, @Param("nodeInstanceId") Long nodeInstanceId);

    /**
     * Get the latest task instance
     *
     * @param taskIdList
     * @return
     */
    List<DppEtlTaskInstanceDO> getLastTaskInstance(@Param("taskIdList") List<Long> taskIdList);
}
