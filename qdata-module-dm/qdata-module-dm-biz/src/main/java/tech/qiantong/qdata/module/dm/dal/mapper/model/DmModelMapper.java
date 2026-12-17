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

package tech.qiantong.qdata.module.dm.dal.mapper.model;

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.api.model.enums.DmModelStatus;
import tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType;
import tech.qiantong.qdata.module.dm.api.model.enums.PublishStatus;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelMaterializedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.modeling.DmModelingCountDO;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.*;

/**
 * 逻辑模型Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmModelMapper extends BaseMapperX<DmModelDO> {

    /** 批量查询上游逻辑表展示信息，一次关联获取归属、业务实体及负责人姓名和电话。 */
    default List<DmModelRespVO> selectUpstreamModelsByIds(java.util.Collection<Long> modelIds) {
        if (modelIds == null || modelIds.isEmpty()) return java.util.Collections.emptyList();
        MPJLambdaWrapperX<DmModelDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmModelDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmDataSectionDO::getIcon, "dataSectionIcon")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .selectAs(DmEntityDO::getName, "entityName")
                .select("u.NICK_NAME AS ownerName", "u.PHONENUMBER AS ownerPhone")
                .leftJoin(DmDataSectionDO.class, "m", DmDataSectionDO::getId, DmModelDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, "e", DmThemeDomainDO::getId, DmModelDO::getThemeDomainId)
                .leftJoin(DmEntityDO.class, "n", DmEntityDO::getId, DmModelDO::getEntityId)
                .leftJoin("SYSTEM_USER u ON t.CONTACT = CAST(u.USER_ID AS VARCHAR(64)) AND u.DEL_FLAG = '0'")
                .in(DmModelDO::getId, modelIds)
                .orderByAsc(DmModelDO::getId);
        return selectJoinList(DmModelRespVO.class, wrapper);
    }

    List<DmModelDO> selectDwsByTimelinessAndGrains(@Param("dataTimeliness") String dataTimeliness,
            @Param("entityIds") List<Long> entityIds, @Param("targetCount") int targetCount,
            @Param("excludeModelId") Long excludeModelId);

    default DmModelDO selectFirstActiveByEntityAndTimeliness(Long entityId, String timeliness) {
        return selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DmModelDO>()
                .eq(DmModelDO::getEntityId, entityId)
                .eq(DmModelDO::getDataTimeliness, timeliness)
                .eq(DmModelDO::getValidFlag, true)
                .in(DmModelDO::getTableType,
                        tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType.DIM.getCode(),
                        tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType.DWD.getCode(),
                        tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType.DWS.getCode())
                .orderByAsc(DmModelDO::getId))
                .stream().findFirst().orElse(null);
    }

    default List<DmModelDO> selectActiveBizConditionModels() {
        return selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DmModelDO>()
                .eq(DmModelDO::getValidFlag, true)
                .in(DmModelDO::getTableType,
                        tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType.DIM.getCode(),
                        tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType.DWD.getCode(),
                        tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType.DWS.getCode())
                .orderByAsc(DmModelDO::getTableNameNotation)
                .orderByAsc(DmModelDO::getId));
    }

    /**
     * 关联每个模型最新的未删除发布记录，列表及概览共用同一判断。
     * 比较全部发布状态；时间相同取较大ID，历史查询仅比较截止时点之前的记录。
     *
     * @param query 以逻辑模型为主表的查询对象
     * @param compareTime 历史截止时间，为空时查询当前状态
     */
    default void joinLatestPublication(MPJLambdaWrapperX<DmModelDO> query, Date compareTime) {
        query.logicDelToOn()
                .leftJoin(DmModelMaterializedDO.class, "mm", on -> on
                        .eq("mm", DmModelMaterializedDO::getModelId, "t", DmModelDO::getId)
                        .eq("mm", DmModelMaterializedDO::getDelFlag, false)
                        .lt(compareTime != null, "mm", DmModelMaterializedDO::getCreateTime, compareTime))
                .leftJoin(DmModelMaterializedDO.class, "newer", on -> on
                        .eq("newer", DmModelMaterializedDO::getModelId, "mm", DmModelMaterializedDO::getModelId)
                        .eq("newer", DmModelMaterializedDO::getDelFlag, false)
                        .lt(compareTime != null, "newer", DmModelMaterializedDO::getCreateTime, compareTime)
                        .and(latest -> latest
                                .gt("newer", DmModelMaterializedDO::getCreateTime, "mm", DmModelMaterializedDO::getCreateTime)
                                .or(tie -> tie
                                        .eq("newer", DmModelMaterializedDO::getCreateTime, "mm", DmModelMaterializedDO::getCreateTime)
                                        .gt("newer", DmModelMaterializedDO::getId, "mm", DmModelMaterializedDO::getId))))
                .isNull("newer", DmModelMaterializedDO::getId);
    }

    /**
     * 统计当前仍启用、未删除且最新发布状态为成功的逻辑模型。
     *
     * @param compareTime 历史截止时间，为空时统计当前状态
     * @return 按模型ID去重的模型数量
     */
    default long countLatestPublishedModels(Date compareTime) {
        MPJLambdaWrapperX<DmModelDO> query = new MPJLambdaWrapperX<>();
        joinLatestPublication(query, compareTime);
        query.eq(DmModelDO::getStatus, DmModelStatus.ENABLED.getCode())
                .eq("mm", DmModelMaterializedDO::getStatus, PublishStatus.SUCCESS.getCode())
                .in(DmModelDO::getTableType, Arrays.stream(DmModelTableType.values())
                        .map(DmModelTableType::getCode).collect(java.util.stream.Collectors.toList()))
                .selectFunc("COUNT(DISTINCT %s)", args -> args.accept(DmModelDO::getId), DmModelingCountDO::getCount);
        DmModelingCountDO result = selectJoinOne(DmModelingCountDO.class, query);
        return result == null ? 0 : result.getCount();
    }

    default PageResult<DmModelRespVO> selectPage(DmModelPageReqVO reqVO) {
        return selectPage(reqVO, false);
    }

    default PageResult<DmModelRespVO> selectReleasePage(DmModelPageReqVO reqVO) {
        return selectPage(reqVO, true);
    }

    default PageResult<DmModelRespVO> selectPage(DmModelPageReqVO reqVO, boolean releaseList) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapperX<DmModelDO> lambdaWrapper = new MPJLambdaWrapperX();

        //查询字段数量
        lambdaWrapper
                .select("(SELECT COUNT(c.id)  FROM DM_MODEL_COLUMN c WHERE c.MODEL_ID = t.id AND c.DEL_FLAG ='0') AS columnCount")
                .selectAs(DmDataSectionDO::getName,"dataSectionName")
                .selectAs(DmDataSectionDO::getIcon,"dataSectionIcon")
                .selectAs(DmThemeDomainDO::getName,"themeDomainName")
                .selectAs(DmEntityDO::getName,"entityName")
                .select("u.NICK_NAME AS ownerName", "u.PHONENUMBER AS ownerPhone");

        lambdaWrapper.leftJoin(DmDataSectionDO.class, "m", DmDataSectionDO::getId, DmModelDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, "e", DmThemeDomainDO::getId, DmModelDO::getThemeDomainId)
                .leftJoin(DmEntityDO.class, "n", DmEntityDO::getId, DmModelDO::getEntityId)
                .leftJoin("SYSTEM_USER u ON t.CONTACT = CAST(u.USER_ID AS VARCHAR(64)) AND u.DEL_FLAG = '0'")
                // 关联标准信息登记表，带出名称/编码/类型
                .select("doc.NAME AS documentName", "doc.CODE AS documentCode", "doc.TYPE AS documentType")
                .leftJoin("DP_DOCUMENT doc ON t.DOCUMENT_ID = doc.ID AND doc.DEL_FLAG = '0'");


        // 始终查询统计粒度字符串，确保未传 tableType 时 DWS 类型的数据也能带出 statisticsStr；
        // 非 DWS 行没有关联的统计粒度，子查询返回 null，无副作用。
        String statisticsStrSql;
        if (StringUtils.equals("mysql", MasterDataSourceConfig.getDatabaseType())) {
            statisticsStrSql = "(SELECT GROUP_CONCAT(de.NAME ORDER BY de.NAME SEPARATOR ',') "
                    + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                    + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                    + "WHERE r.MODEL_ID = t.ID AND r.DEL_FLAG = '0') AS statisticsStr";
        } else if (StringUtils.equalsAny(
                MasterDataSourceConfig.getDatabaseType(), "kingbase8", "highgo")) {
            statisticsStrSql = "(SELECT STRING_AGG(de.NAME, ',' ORDER BY de.NAME) "
                    + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                    + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                    + "WHERE r.MODEL_ID = t.ID AND r.DEL_FLAG = '0') AS statisticsStr";
        } else {
            // 达梦使用 LISTAGG 聚合统计粒度名称，作为默认数据库方言。
            statisticsStrSql = "(SELECT LISTAGG(de.NAME, ',') WITHIN GROUP (ORDER BY de.NAME) "
                    + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                    + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                    + "WHERE r.MODEL_ID = t.ID AND r.DEL_FLAG = '0') AS statisticsStr";
        }
        lambdaWrapper.select(statisticsStrSql);

        if (StringUtils.isNotBlank(reqVO.getKeywords())) {
            lambdaWrapper.and(w -> w.like(DmModelDO::getModelName, reqVO.getKeywords())
                    .or(x -> x.like(DmModelDO::getTableNameNotation, reqVO.getKeywords())));
        }

        lambdaWrapper.likeRight(StringUtils.isNotBlank(reqVO.getThemeDomainCode()),DmModelDO::getThemeDomainCode, reqVO.getThemeDomainCode());
        if (releaseList && StringUtils.isNotBlank(reqVO.getReleaseStatus())) {
            joinLatestPublication(lambdaWrapper, null);
            // 没有发布记录或最新状态为空时，按未发布处理。
            if (PublishStatus.UNPUBLISHED.getCode().equals(reqVO.getReleaseStatus())) {
                lambdaWrapper.and(w -> w.eq("mm", DmModelMaterializedDO::getStatus, reqVO.getReleaseStatus())
                        .or().isNull("mm", DmModelMaterializedDO::getStatus));
            } else {
                lambdaWrapper.eq("mm", DmModelMaterializedDO::getStatus, reqVO.getReleaseStatus());
            }
        }
        // 匹配模型英文名、表注释和表名称标注。
        if (StringUtils.isNotBlank(reqVO.getModelName())) {
            lambdaWrapper.and(w -> w.like(DmModelDO::getModelName, reqVO.getModelName())
                    .or(x -> x.like(DmModelDO::getModelComment, reqVO.getModelName()))
                    .or(x -> x.like(DmModelDO::getTableNameNotation, reqVO.getModelName())));
        }
        if (releaseList && StringUtils.isNotBlank(reqVO.getModelComment())) {
            lambdaWrapper.like(DmModelDO::getModelComment, reqVO.getModelComment());
        }
        if (releaseList && StringUtils.isNotBlank(reqVO.getTreeTableType())) {
            lambdaWrapper.in(DmModelDO::getTableType, (Object[]) reqVO.getTreeTableType().split(","));
        }
        // 构造动态查询条件
        lambdaWrapper.selectAll(DmModelDO.class)
                .neIfPresent(DmModelDO::getId, reqVO.getId())
                .eqIfPresent(DmModelDO::getVersion, reqVO.getVersion())
                .eqIfPresent(DmModelDO::getModelComment, releaseList ? null : reqVO.getModelComment())
                .eqIfPresent(DmModelDO::getDatasourceId, reqVO.getDatasourceId())
                .eqIfPresent(DmModelDO::getDbType, reqVO.getDbType())
                .eqIfPresent(DmModelDO::getDbName, reqVO.getDbName())
                .eqIfPresent(DmModelDO::getSchemaName, reqVO.getSchemaName())
                // 表类型为空时查询全部模型，不能直接对 null 调用 split。
                .inIfPresent(DmModelDO::getTableType,
                        StringUtils.isNotBlank(reqVO.getTableType())
                                ? reqVO.getTableType().split(",")
                                : null)
                .eqIfPresent(DmModelDO::getSourceSystemId, reqVO.getSourceSystemId())
                .eqIfPresent(DmModelDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmModelDO::getThemeDomainId, reqVO.getThemeDomainId())
                .eqIfPresent(DmModelDO::getEntityType, reqVO.getEntityType())
                .eqIfPresent(DmModelDO::getObjType, reqVO.getObjType())
                .eqIfPresent(DmModelDO::getBusinessType, reqVO.getBusinessType())
                .eqIfPresent(DmModelDO::getEntityId, reqVO.getEntityId())
                .eqIfPresent(DmModelDO::getDataTimeliness, reqVO.getDataTimeliness())
                .eqIfPresent(DmModelDO::getTableCase, reqVO.getTableCase())
                .eqIfPresent(DmModelDO::getContact, reqVO.getContact())
                .eqIfPresent(DmModelDO::getContactNumber, reqVO.getContactNumber())
                .eqIfPresent(DmModelDO::getTableNameNotation, reqVO.getTableNameNotation())
                // 发布列表始终只展示已启用模型，忽略调用方传入的 status。
                .eqIfPresent(DmModelDO::getStatus, releaseList ? DmModelStatus.ENABLED.getCode() : reqVO.getStatus())
                .eqIfPresent(DmModelDO::getDocumentId, reqVO.getDocumentId())
                .eqIfPresent(DmModelDO::getCreateTime, reqVO.getCreateTime());

        // 按数据元/代码表过滤：查找引用了指定数据元ID或代码表ID的逻辑模型。
        // 关联关系存储在 DM_MODEL_COLUMN 表上：
        //   - DATA_ELEM_ID       记录"该字段引用了哪个数据元"
        //   - DATA_ELEM_CODE_ID  记录"该字段引用了哪个代码表"
        // 用 EXISTS 子查询避免同一个模型因多字段引用被重复返回（天然去重）。
        if (reqVO.getDataElemId() != null) {
            lambdaWrapper.apply(
                "EXISTS (" +
                "SELECT 1 FROM DM_MODEL_COLUMN c " +
                "WHERE c.MODEL_ID = t.ID " +
                "  AND c.DEL_FLAG = '0' " +
                "  AND c.DATA_ELEM_ID = {0}" +
                ")",
                reqVO.getDataElemId());
        }
        if (reqVO.getCodeTableId() != null) {
            lambdaWrapper.apply(
                "EXISTS (" +
                "SELECT 1 FROM DM_MODEL_COLUMN c " +
                "WHERE c.MODEL_ID = t.ID " +
                "  AND c.DEL_FLAG = '0' " +
                "  AND c.DATA_ELEM_CODE_ID = {0}" +
                ")",
                reqVO.getCodeTableId());
        }

        // 构造动态查询条件
        lambdaWrapper.eqIfPresent(DmModelDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmModelDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn()
                                                                                                                                                                                            .split(",")) : null);

        return selectJoinPage(reqVO, DmModelRespVO.class, lambdaWrapper);
    }
}
