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

package tech.qiantong.qdata.module.dm.dal.mapper.entity;

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityModelCountDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 实体Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmEntityMapper extends BaseMapperX<DmEntityDO> {

    /**
     * 查询目录树所需的未删除实体字段。
     * <p>业务实体上线/下线状态不参与过滤。</p>
     */
    default List<DmEntityDO> selectCatTreeEntities() {
        LambdaQueryWrapperX<DmEntityDO> wrapper = new LambdaQueryWrapperX<>();
        wrapper.select(DmEntityDO::getId,
                DmEntityDO::getDataSectionId,
                DmEntityDO::getThemeDomainId,
                DmEntityDO::getName,
                DmEntityDO::getEngName,
                DmEntityDO::getEntityType,
                DmEntityDO::getObjType,
                DmEntityDO::getBusinessType,
                DmEntityDO::getValidFlag);
        // DmEntityDO 的 @TableLogic 会自动限定 DEL_FLAG = 0。
        // 按创建时间倒序，保证实体节点在主题域 children 中的顺序稳定（最新创建的排在前面）
        wrapper.orderByDesc(DmEntityDO::getCreateTime);
        return selectList(wrapper);
    }

    List<DmEntityModelCountDO> selectRelatedModelCounts(@Param("entityIds") Collection<Long> entityIds);

    long countReferencedEntitiesInDomains(@Param("domainIds") Collection<Long> domainIds);

    /**
     * 锁定待建立排他关系的实体，避免两个流程并发占用同一事件或前序流程。
     */
    default void lockRelationTargets(Collection<Long> entityIds) {
        if (entityIds == null || entityIds.isEmpty()) return;
        List<Long> orderedIds = entityIds.stream()
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        if (orderedIds.isEmpty()) return;
        selectList(new LambdaQueryWrapperX<DmEntityDO>()
                .select(DmEntityDO::getId)
                .in(DmEntityDO::getId, orderedIds)
                .orderByAsc(DmEntityDO::getId)
                .last("FOR UPDATE"));
    }

    default PageResult<DmEntityDO> selectPage(DmEntityPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        Map<String, Set<String>> selectedEntitySubtypes = Arrays.stream(
                        (reqVO.getEntitySubtypes() == null ? "" : reqVO.getEntitySubtypes()).split(","))
                .map(String::trim)
                .map(value -> value.split(":", 2))
                .filter(parts -> parts.length == 2 && ("object".equals(parts[0]) || "activity".equals(parts[0]))
                        && parts[1].matches("[A-Za-z0-9_-]+"))
                .collect(Collectors.groupingBy(parts -> parts[0], LinkedHashMap::new,
                        Collectors.mapping(parts -> parts[1], Collectors.toSet())));
        StringBuilder subtypeSql = new StringBuilder();
        List<Object> subtypeArgs = new java.util.ArrayList<>();
        appendSubtypeCondition(subtypeSql, subtypeArgs, selectedEntitySubtypes.get("object"), "1", "OBJ_TYPE");
        appendSubtypeCondition(subtypeSql, subtypeArgs, selectedEntitySubtypes.get("activity"), "2", "BUSINESS_TYPE");

        // 直接关联归属表返回中文名称，名称字段均为非持久化查询字段。
        MPJLambdaWrapperX<DmEntityDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmEntityDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .select("u.NICK_NAME AS ownerUserName")
                .leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmEntityDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmEntityDO::getThemeDomainId)
                .leftJoin("SYSTEM_USER u ON t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'");
        wrapper
                .eqIfPresent(DmEntityDO::getVersion, reqVO.getVersion())
                .eqIfPresent(DmEntityDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmEntityDO::getThemeDomainId, reqVO.getThemeDomainId())
                .eqIfPresent(DmEntityDO::getThemeDomainCode, reqVO.getThemeDomainCode())
                .likeIfPresent(DmEntityDO::getName, reqVO.getName())
                .likeIfPresent(DmEntityDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmEntityDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(DmEntityDO::getEntityType, reqVO.getEntityType())
                .eqIfPresent(DmEntityDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(DmEntityDO::getObjType, reqVO.getObjType())
                .eqIfPresent(DmEntityDO::getBusinessType, reqVO.getBusinessType())
                .eqIfPresent(DmEntityDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmEntityDO::getOwnerUserContactNumber, reqVO.getOwnerUserContactNumber())
                .eqIfPresent(DmEntityDO::getParentEntityId, reqVO.getParentEntityId())
                .eqIfPresent(DmEntityDO::getRelEntityId, reqVO.getRelEntityId())
                .eqIfPresent(DmEntityDO::getBeforeEntityId, reqVO.getBeforeEntityId())
                .eqIfPresent(DmEntityDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmEntityDO::getDescription, reqVO.getDescription())
                // 状态筛选：上线/下线
                .eqIfPresent(DmEntityDO::getValidFlag, reqVO.getValidFlag())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmEntityDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns)
                .apply(subtypeSql.length() > 0, "(" + subtypeSql + ")", subtypeArgs.toArray())
                .and(StringUtils.isNotBlank(reqVO.getKeyword()), nested -> nested
                        .like(DmEntityDO::getName, reqVO.getKeyword())
                        .or()
                        .like(DmEntityDO::getEngName, reqVO.getKeyword()));
        return selectJoinPage(reqVO, DmEntityDO.class, wrapper);
    }

    default DmEntityDO selectByIdWithNames(Long id) {
        MPJLambdaWrapperX<DmEntityDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmEntityDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .select("u.NICK_NAME AS ownerUserName")
                .leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmEntityDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmEntityDO::getThemeDomainId)
                .leftJoin("SYSTEM_USER u ON t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .eq(DmEntityDO::getId, id);
        return selectJoinOne(DmEntityDO.class, wrapper);
    }

    default List<DmEntityDO> selectInheritanceChildren(Collection<Long> parentIds) {
        if (parentIds == null || parentIds.isEmpty()) return Collections.emptyList();
        List<Long> ids = selectList(new LambdaQueryWrapperX<DmEntityDO>()
                .in(DmEntityDO::getParentEntityId, parentIds)).stream()
                .map(DmEntityDO::getId).collect(Collectors.toList());
        return selectByIdsWithNames(ids);
    }

    default List<DmEntityDO> selectByIdsWithNames(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        MPJLambdaWrapperX<DmEntityDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmEntityDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .select("u.NICK_NAME AS ownerUserName")
                .leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmEntityDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmEntityDO::getThemeDomainId)
                .leftJoin("SYSTEM_USER u ON t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .in(DmEntityDO::getId, ids);
        return selectJoinList(DmEntityDO.class, wrapper);
    }

    static void appendSubtypeCondition(StringBuilder sql, List<Object> args, Set<String> values,
                                       String entityType, String subtypeColumn) {
        if (values == null || values.isEmpty()) return;
        if (sql.length() > 0) sql.append(" OR ");
        sql.append("(ENTITY_TYPE = {").append(args.size()).append("} AND ")
                .append(subtypeColumn).append(" IN (");
        args.add(entityType);
        int index = 0;
        for (String value : values) {
            if (index++ > 0) sql.append(", ");
            sql.append("{").append(args.size()).append("}");
            args.add(value);
        }
        sql.append("))");
    }
}
