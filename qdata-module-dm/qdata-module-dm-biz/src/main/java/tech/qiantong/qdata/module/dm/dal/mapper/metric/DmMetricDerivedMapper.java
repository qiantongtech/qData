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

package tech.qiantong.qdata.module.dm.dal.mapper.metric;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.system.api.category.dto.SystemCategoryRespDTO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 指标-派生指标Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmMetricDerivedMapper extends BaseMapperX<DmMetricDerivedDO> {

    default Set<Long> selectReferencedBizConditionIds(java.util.Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        // 删除业务限定时只检查当前关系，历史日志不阻止当前对象的删除。
        return new HashSet<>(selectRelatedBizConditionIds(ids));
    }

    @Select({"<script>SELECT DISTINCT r.BIZ_CONDITION_ID FROM DM_METRIC_DERIVED_BIZ_CONDITION_REL r",
            "INNER JOIN DM_METRIC_DERIVED d ON r.DERIVED_ID = d.ID",
            "WHERE r.DEL_FLAG = '0' AND r.VALID_FLAG = '1' AND d.DEL_FLAG = '0'",
            "AND r.BIZ_CONDITION_ID IN",
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>",
            "</script>"})
    List<Long> selectRelatedBizConditionIds(@Param("ids") java.util.Collection<Long> ids);

    /** 英文名忽略大小写校验，MyBatis Plus自动排除已删除记录。 */
    default boolean isEngNameAvailable(String engName) {
        return selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DmMetricDerivedDO>()
                .apply("LOWER(ENG_NAME) = LOWER({0})", engName)) == 0;
    }

    /** 与度量单位树保持一致：A01编码前缀、已发布、未删除。 */
    @Select("SELECT ID, PARENT_ID, NAME, CODE FROM SYSTEM_CATEGORY "
            + "WHERE ID = #{id} AND DEL_FLAG = '0' AND STATUS = '1' "
            + "AND CODE LIKE 'A01%' AND CODE != 'A01'")
    SystemCategoryRespDTO selectUnitCategory(@Param("id") Long id);

    default PageResult<DmMetricDerivedRespVO> selectPage(DmMetricDerivedPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapperX<DmMetricDerivedDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmMetricDerivedDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .selectAs(DmModelDO::getTableNameNotation, "summaryTableName")
                .selectAs(DmModelDO::getModelComment, "summaryTableComment")
                .selectAs(DmMetricAtomicDO::getName, "atomicName")
                .selectAs(DmMetricAtomicDO::getEngName, "atomicEngName")
                // 按创建人ID关联，不用昵称联表，避免同名用户造成重复行。
                .select("cu.PHONENUMBER AS createUserContactNumber")
                .leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmMetricDerivedDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmMetricDerivedDO::getThemeDomainId)
                .leftJoin(DmModelDO.class, DmModelDO::getId, DmMetricDerivedDO::getModelId)
                .leftJoin(DmMetricAtomicDO.class, DmMetricAtomicDO::getId, DmMetricDerivedDO::getAtomicId)
                .leftJoin("SYSTEM_USER cu ON t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'");
        if (StringUtils.isNotBlank(reqVO.getKeywords())) {
            String keyword = reqVO.getKeywords().trim();
            wrapper.and(w -> w.like(DmMetricDerivedDO::getName, keyword)
                    .or().like(DmMetricDerivedDO::getEngName, keyword));
        }
        wrapper.inIfPresent(DmMetricDerivedDO::getThemeDomainId, reqVO.getThemeDomainIds())
                .eqIfPresent(DmMetricDerivedDO::getValidFlag, reqVO.getValidFlag());
        if (reqVO.getBizConditionId() != null) {
            // EXISTS按关系筛选，不展开一对多记录，保证分页总数准确。
            wrapper.apply("EXISTS (SELECT 1 FROM DM_METRIC_DERIVED_BIZ_CONDITION_REL r "
                    + "WHERE r.DERIVED_ID = t.ID AND r.DEL_FLAG = '0' "
                    + "AND r.VALID_FLAG = '1' AND r.BIZ_CONDITION_ID = {0})", reqVO.getBizConditionId());
        }
        // EXISTS只筛选包含该实体的DWS，不联表展开粒度，保证分页记录与总数一致。
        if (reqVO.getEntityId() != null) {
            wrapper.apply("EXISTS (SELECT 1 FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                    + "WHERE r.MODEL_ID = t.MODEL_ID AND r.DEL_FLAG = '0' AND r.ENTITY_ID = {0})", reqVO.getEntityId());
        }
        wrapper
                .eqIfPresent(DmMetricDerivedDO::getId, reqVO.getId())
                .eqIfPresent(DmMetricDerivedDO::getVersion, reqVO.getVersion())
                .likeIfPresent(DmMetricDerivedDO::getName, reqVO.getName())
                .likeIfPresent(DmMetricDerivedDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmMetricDerivedDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmMetricDerivedDO::getThemeDomainId, reqVO.getThemeDomainId())
                .eqIfPresent(DmMetricDerivedDO::getThemeDomainCode, reqVO.getThemeDomainCode())
                .eqIfPresent(DmMetricDerivedDO::getModelId, reqVO.getModelId())
                .eqIfPresent(DmMetricDerivedDO::getDataTimeliness, reqVO.getDataTimeliness())
                .eqIfPresent(DmMetricDerivedDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmMetricDerivedDO::getOwnerUserContactNumber, reqVO.getOwnerUserContactNumber())
                .eqIfPresent(DmMetricDerivedDO::getAtomicId, reqVO.getAtomicId())
                .eqIfPresent(DmMetricDerivedDO::getStatisticPeriod, reqVO.getStatisticPeriod())
                .eqIfPresent(DmMetricDerivedDO::getDataType, reqVO.getDataType())
                .eqIfPresent(DmMetricDerivedDO::getUnitTypeId, reqVO.getUnitTypeId())
                .eqIfPresent(DmMetricDerivedDO::getUnitTypeCode, reqVO.getUnitTypeCode())
                .eqIfPresent(DmMetricDerivedDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(DmMetricDerivedDO::getUnitCode, reqVO.getUnitCode())
                .likeIfPresent(DmMetricDerivedDO::getUnitName, reqVO.getUnitName())
                .eqIfPresent(DmMetricDerivedDO::getCaliber, reqVO.getCaliber())
                .eqIfPresent(DmMetricDerivedDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmMetricDerivedDO::getDescription, reqVO.getDescription());
        if (StringUtils.isBlank(reqVO.getOrderByColumn())) {
            wrapper.orderByDesc(DmMetricDerivedDO::getCreateTime).orderByDesc(DmMetricDerivedDO::getId);
        } else {
            List<String> columns = Arrays.stream(reqVO.getOrderByColumn().split(","))
                    .map(String::trim).map(LambdaQueryWrapperX::camelToUnderline).collect(Collectors.toList());
            if (!allowedColumns.containsAll(columns)) throw new IllegalArgumentException("非法的排序字段");
            // 所有关联表均有ID与审计字段，排序必须明确使用主表别名。
            wrapper.orderByStr(true, "asc".equals(reqVO.getIsAsc()),
                    columns.stream().map(column -> "t." + column).collect(Collectors.toList()));
        }
        return selectJoinPage(reqVO, DmMetricDerivedRespVO.class, wrapper);
    }
}
