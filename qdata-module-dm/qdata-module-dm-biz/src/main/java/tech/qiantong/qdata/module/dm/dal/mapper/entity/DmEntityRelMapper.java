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

import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityRelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 实体-实体关联关系 Mapper 接口
 *
 * @author qdata
 * @date 2026-09-16
 */
public interface DmEntityRelMapper extends BaseMapperX<DmEntityRelDO> {

    /**
     * 按源实体ID查询所有关联记录
     */
    default java.util.List<DmEntityRelDO> selectBySourceEntityId(Long sourceEntityId) {
        return selectList(new LambdaQueryWrapperX<DmEntityRelDO>()
                .eq(DmEntityRelDO::getSourceEntityId, sourceEntityId));
    }

    /** 查询指向当前实体的关联，仅供详情展示，不参与编辑回填。 */
    default java.util.List<DmEntityRelDO> selectByTargetEntityId(Long targetEntityId) {
        return selectList(new LambdaQueryWrapperX<DmEntityRelDO>()
                .eq(DmEntityRelDO::getTargetEntityId, targetEntityId));
    }

    /**
     * 删除指定源实体的所有关联记录（保存前先清空）
     */
    default int deleteBySourceEntityId(Long sourceEntityId) {
        return delete(new LambdaQueryWrapperX<DmEntityRelDO>()
                .eq(DmEntityRelDO::getSourceEntityId, sourceEntityId));
    }
}
