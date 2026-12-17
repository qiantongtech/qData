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

import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityProcessRelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 实体-前序业务流程关联关系 Mapper 接口
 *
 * @author qdata
 * @date 2026-09-16
 */
public interface DmEntityProcessRelMapper extends BaseMapperX<DmEntityProcessRelDO> {

    /**
     * 查询指定流程是否已作为其他流程的前序；编辑时排除当前流程自己的关系。
     */
    default List<DmEntityProcessRelDO> selectByBeforeEntityIds(Collection<Long> beforeEntityIds,
                                                               Long excludeEntityId) {
        if (beforeEntityIds == null || beforeEntityIds.isEmpty()) return Collections.emptyList();
        return selectList(new LambdaQueryWrapperX<DmEntityProcessRelDO>()
                .in(DmEntityProcessRelDO::getBeforeEntityId, beforeEntityIds)
                .ne(excludeEntityId != null, DmEntityProcessRelDO::getEntityId, excludeEntityId));
    }

    /** 查询所有已作为其他流程前序的流程，供前端禁用选项。 */
    default List<DmEntityProcessRelDO> selectUsedByOtherEntities(Long excludeEntityId) {
        return selectList(new LambdaQueryWrapperX<DmEntityProcessRelDO>()
                .ne(excludeEntityId != null, DmEntityProcessRelDO::getEntityId, excludeEntityId));
    }

    /**
     * 按实体ID查询所有前序流程关联（按 sortOrder 升序）
     */
    default List<DmEntityProcessRelDO> selectByEntityId(Long entityId) {
        return selectList(new LambdaQueryWrapperX<DmEntityProcessRelDO>()
                .eq(DmEntityProcessRelDO::getEntityId, entityId)
                .orderByAsc(DmEntityProcessRelDO::getSortOrder));
    }

    /**
     * 删除指定实体的所有前序流程关联（保存前先清空）
     */
    default int deleteByEntityId(Long entityId) {
        return delete(new LambdaQueryWrapperX<DmEntityProcessRelDO>()
                .eq(DmEntityProcessRelDO::getEntityId, entityId));
    }
}
