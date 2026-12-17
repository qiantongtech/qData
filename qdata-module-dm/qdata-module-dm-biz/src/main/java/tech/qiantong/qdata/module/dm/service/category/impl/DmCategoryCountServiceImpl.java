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

package tech.qiantong.qdata.module.dm.service.category.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.module.dm.api.model.enums.DmModelStatus;
import tech.qiantong.qdata.module.dm.dal.dataobject.category.DmCategoryCountDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmThemeDomainMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricAtomicMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricBizConditionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricDerivedMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;

import javax.annotation.Resource;
import java.util.List;

/**
 * 使用 MyBatis-Plus 分组统计类目数量，逻辑删除条件由框架统一处理。
 *
 * @author qdata
 */
@Service
public class DmCategoryCountServiceImpl implements IDmCategoryCountService {

    @Resource
    private DmModelMapper modelMapper;

    @Resource
    private DmMetricAtomicMapper atomicMapper;

    @Resource
    private DmMetricDerivedMapper derivedMapper;

    @Resource
    private DmMetricBizConditionMapper bizConditionMapper;

    @Resource
    private DmThemeDomainMapper themeDomainMapper;

    @Override
    public List<DmCategoryCountDO> countModels() {
        return countModels(false);
    }

    @Override
    public List<DmCategoryCountDO> countReleaseModels() {
        return countModels(true);
    }

    private List<DmCategoryCountDO> countModels(boolean releaseOnly) {
        MPJLambdaWrapper<DmModelDO> wrapper = new MPJLambdaWrapper<DmModelDO>()
                .select(DmModelDO::getDataSectionId, DmModelDO::getThemeDomainCode,
                        DmModelDO::getTableType, DmModelDO::getSourceSystemId,
                        DmModelDO::getDatasourceId, DmModelDO::getDbName, DmModelDO::getSchemaName)
                .selectCount(DmModelDO::getId, DmCategoryCountDO::getCount)
                .eq(releaseOnly, DmModelDO::getStatus, DmModelStatus.ENABLED.getCode())
                .groupBy(DmModelDO::getDataSectionId, DmModelDO::getThemeDomainCode,
                        DmModelDO::getTableType, DmModelDO::getSourceSystemId,
                        DmModelDO::getDatasourceId, DmModelDO::getDbName, DmModelDO::getSchemaName);
        return modelMapper.selectJoinList(DmCategoryCountDO.class, wrapper);
    }

    @Override
    public List<DmCategoryCountDO> countAtomicMetrics() {
        MPJLambdaWrapper<DmMetricAtomicDO> wrapper = new MPJLambdaWrapper<DmMetricAtomicDO>()
                .select(DmMetricAtomicDO::getDataSectionId, DmMetricAtomicDO::getThemeDomainCode,
                        DmMetricAtomicDO::getModelId)
                .selectCount(DmMetricAtomicDO::getId, DmCategoryCountDO::getCount)
                .groupBy(DmMetricAtomicDO::getDataSectionId, DmMetricAtomicDO::getThemeDomainCode,
                        DmMetricAtomicDO::getModelId);
        return atomicMapper.selectJoinList(DmCategoryCountDO.class, wrapper);
    }

    @Override
    public List<DmCategoryCountDO> countDerivedMetrics() {
        MPJLambdaWrapper<DmMetricDerivedDO> wrapper = new MPJLambdaWrapper<DmMetricDerivedDO>()
                .select(DmMetricDerivedDO::getDataSectionId, DmMetricDerivedDO::getThemeDomainId,
                        DmMetricDerivedDO::getModelId)
                .selectCount(DmMetricDerivedDO::getId, DmCategoryCountDO::getCount)
                .groupBy(DmMetricDerivedDO::getDataSectionId, DmMetricDerivedDO::getThemeDomainId,
                        DmMetricDerivedDO::getModelId);
        return derivedMapper.selectJoinList(DmCategoryCountDO.class, wrapper);
    }

    @Override
    public Long countDerivedTotal() {
        return derivedMapper.selectCount(new LambdaQueryWrapper<DmMetricDerivedDO>());
    }

    @Override
    public List<DmCategoryCountDO> countBizConditions() {
        MPJLambdaWrapper<DmMetricBizConditionDO> wrapper = new MPJLambdaWrapper<DmMetricBizConditionDO>()
                .select(DmMetricBizConditionDO::getDataSectionId, DmMetricBizConditionDO::getThemeDomainCode,
                        DmMetricBizConditionDO::getModelId)
                .selectCount(DmMetricBizConditionDO::getId, DmCategoryCountDO::getCount)
                .groupBy(DmMetricBizConditionDO::getDataSectionId, DmMetricBizConditionDO::getThemeDomainCode,
                        DmMetricBizConditionDO::getModelId);
        return bizConditionMapper.selectJoinList(DmCategoryCountDO.class, wrapper);
    }

    @Override
    public List<DmCategoryCountDO> countThemeDomains() {
        return themeDomainMapper.selectCategoryRootCounts();
    }

    @Override
    public Long countModelTotal(String tableType) {
        return modelMapper.selectCount(new LambdaQueryWrapper<DmModelDO>()
                .eq(DmModelDO::getTableType, tableType));
    }

    @Override
    public Long countAtomicTotal() {
        return atomicMapper.selectCount(new LambdaQueryWrapper<DmMetricAtomicDO>());
    }

    @Override
    public Long countBizConditionTotal() {
        return bizConditionMapper.selectCount(new LambdaQueryWrapper<DmMetricBizConditionDO>());
    }

    @Override
    public Long countThemeDomainRootTotal() {
        return themeDomainMapper.selectCategoryRootTotal();
    }
}
