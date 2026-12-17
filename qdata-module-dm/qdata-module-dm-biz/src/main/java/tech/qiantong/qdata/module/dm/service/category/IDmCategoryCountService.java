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

package tech.qiantong.qdata.module.dm.service.category;

import tech.qiantong.qdata.module.dm.dal.dataobject.category.DmCategoryCountDO;

import java.util.List;

/**
 * 数据建模类目数量统计服务。总数按列表统计，类目数量按各节点筛选范围统计。
 *
 * @author qdata
 */
public interface IDmCategoryCountService {

    /**
     * @return 全部未删除模型的类目分组数量，包含停用记录
     */
    List<DmCategoryCountDO> countModels();

    /**
     * @return 发布列表中启用模型的类目分组数量
     */
    List<DmCategoryCountDO> countReleaseModels();

    /**
     * @return 原子指标的类目分组数量
     */
    List<DmCategoryCountDO> countAtomicMetrics();

    List<DmCategoryCountDO> countDerivedMetrics();

    Long countDerivedTotal();

    /**
     * @return 业务限定的类目分组数量
     */
    List<DmCategoryCountDO> countBizConditions();

    /**
     * @return 各板块主题域列表的根节点数量
     */
    List<DmCategoryCountDO> countThemeDomains();

    /**
     * @param tableType 数仓分层类型
     * @return 对应模型列表总数，包含未归属可见类目的历史数据
     */
    Long countModelTotal(String tableType);

    /**
     * @return 原子指标列表总数
     */
    Long countAtomicTotal();

    /**
     * @return 业务限定列表总数
     */
    Long countBizConditionTotal();

    /**
     * @return 全部主题域列表的根节点总数，包含未归属板块的历史数据
     */
    Long countThemeDomainRootTotal();
}
