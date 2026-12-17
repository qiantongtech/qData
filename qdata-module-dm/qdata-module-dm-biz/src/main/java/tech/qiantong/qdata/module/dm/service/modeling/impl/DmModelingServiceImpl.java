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

package tech.qiantong.qdata.module.dm.service.modeling.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType;
import tech.qiantong.qdata.module.dm.api.model.enums.PublishStatus;
import tech.qiantong.qdata.module.dm.api.modeling.enums.DmModelingTrend;
import tech.qiantong.qdata.module.dm.controller.admin.modeling.vo.DmModelingDistributionItemRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.modeling.vo.DmModelingDistributionRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.modeling.vo.DmModelingMetricRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.modeling.vo.DmModelingSummaryRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelMaterializedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.modeling.DmModelingCountDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.modeling.DmModelingPhysicalTargetDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dataSection.DmDataSectionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmThemeDomainMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricAtomicMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricDerivedMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMaterializedMapper;
import tech.qiantong.qdata.module.dm.service.modeling.IDmModelingService;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 建模概览统计服务实现。
 *
 * <p>使用 MyBatis-Plus 和 Plus Join 查询当前记录，逻辑删除条件由框架处理。
 * 发布模型按模型 ID 去重，物理表按资产 ID 或数据源与表名去重。</p>
 */
@Service
public class DmModelingServiceImpl implements IDmModelingService {

    /** 模型分层图的固定展示顺序，同时限定统计的有效表类型。 */
    private static final String[] LAYER_CODES = Arrays.stream(DmModelTableType.values())
            .map(DmModelTableType::getCode).toArray(String[]::new);

    /** 周环比的比较间隔，单位为天。 */
    private static final int COMPARISON_DAYS = 7;

    /** 百分比保留的小数位数。 */
    private static final int PERCENTAGE_SCALE = 1;

    /** 将比例换算为百分比的乘数。 */
    private static final BigDecimal PERCENTAGE_MULTIPLIER = BigDecimal.valueOf(100);

    /** 数据板块统计来源。 */
    @Resource
    private DmDataSectionMapper dataSectionMapper;

    /** 主题域统计来源。 */
    @Resource
    private DmThemeDomainMapper themeDomainMapper;

    /** 概念模型业务实体统计来源。 */
    @Resource
    private DmEntityMapper entityMapper;

    /** 原子指标统计来源。 */
    @Resource
    private DmMetricAtomicMapper atomicMapper;

    /** 派生指标统计来源。 */
    @Resource
    private DmMetricDerivedMapper derivedMapper;

    /** 逻辑模型数量及分层统计来源。 */
    @Resource
    private DmModelMapper modelMapper;

    /** 成功发布模型及物理表统计来源。 */
    @Resource
    private DmModelMaterializedMapper materializedMapper;

    /**
     * 汇总六类卡片。比较基数使用当前未删除记录中七天前已经存在的对象，
     * 不还原历史删除或恢复事件。
     *
     * @return 六类卡片的数量、增量、变化率和变化方向
     */
    @Override
    public DmModelingSummaryRespVO getSummary() {
        Instant now = Instant.now();
        Date compareTime = Date.from(now.minus(COMPARISON_DAYS, ChronoUnit.DAYS));
        DmModelingSummaryRespVO result = new DmModelingSummaryRespVO();
        result.setStatisticsTime(Date.from(now));
        result.setCompareTime(compareTime);
        result.setDataSection(buildMetric(countObjects(dataSectionMapper, DmDataSectionDO::getCreateTime, compareTime)));
        result.setThemeDomain(buildMetric(countObjects(themeDomainMapper, DmThemeDomainDO::getCreateTime, compareTime)));
        result.setConceptModel(buildMetric(countObjects(entityMapper, DmEntityDO::getCreateTime, compareTime)));
        DmModelingCountDO models = createCounts(
                modelMapper.selectCount(new LambdaQueryWrapper<DmModelDO>().in(DmModelDO::getTableType, (Object[]) LAYER_CODES)),
                modelMapper.selectCount(new LambdaQueryWrapper<DmModelDO>().in(DmModelDO::getTableType, (Object[]) LAYER_CODES)
                        .lt(DmModelDO::getCreateTime, compareTime)));
        result.setLogicalModel(buildMetric(models));
        DmModelingCountDO atomic = countObjects(atomicMapper, DmMetricAtomicDO::getCreateTime, compareTime);
        DmModelingCountDO derived = countObjects(derivedMapper, DmMetricDerivedDO::getCreateTime, compareTime);
        result.setMetricModel(buildMetric(createCounts(atomic.getCount() + derived.getCount(),
                atomic.getPreviousCount() + derived.getPreviousCount())));
        result.setPublishedModel(buildMetric(createCounts(countPublishedModels(null), countPublishedModels(compareTime))));
        return result;
    }

    /**
     * 按逻辑模型类型分组统计，输出支持的分层并补齐零数量项。
     *
     * @return 逻辑模型总数及分层占比
     */
    @Override
    public DmModelingDistributionRespVO getLayerDistribution() {
        Date statisticsTime = new Date();
        MPJLambdaWrapperX<DmModelDO> query = new MPJLambdaWrapperX<>();
        query.selectAs(DmModelDO::getTableType, DmModelingCountDO::getCode)
                .selectCount(DmModelDO::getId, DmModelingCountDO::getCount)
                .in(DmModelDO::getTableType, (Object[]) LAYER_CODES)
                .groupBy(DmModelDO::getTableType);
        return buildDistribution(modelMapper.selectJoinList(DmModelingCountDO.class, query),
                LAYER_CODES, false, statisticsTime);
    }

    /**
     * 查询成功发布记录的必要字段，按物理表去重后计算分层占比。
     * 不连接外部数据库检查表是否仍存在。
     *
     * @return 成功发布对应的物理表总数及分层占比
     */
    @Override
    public DmModelingDistributionRespVO getPhysicalTableDistribution() {
        Date statisticsTime = new Date();
        MPJLambdaWrapperX<DmModelMaterializedDO> query = buildSuccessfulPublicationQuery();
        // 只读取去重需要的字段，不读取发布SQL、执行日志或模型完整信息。
        query.select(DmModelMaterializedDO::getId, DmModelMaterializedDO::getCreateTime,
                        DmModelMaterializedDO::getAssetId, DmModelMaterializedDO::getDatasourceId,
                        DmModelMaterializedDO::getModelName)
                .selectAs(DmModelDO::getTableNameNotation, DmModelingPhysicalTargetDO::getTargetName)
                .selectAs(DmModelDO::getTableType, DmModelingPhysicalTargetDO::getTableType);
        List<DmModelingPhysicalTargetDO> targets = materializedMapper.selectJoinList(DmModelingPhysicalTargetDO.class, query);
        return buildDistribution(countPhysicalTables(targets), LAYER_CODES, true, statisticsTime);
    }

    /**
     * 统计当前对象数量与七天前基数，不按有效标志或版本号过滤。
     *
     * @param mapper 当前对象的 Mapper
     * @param createTime 创建时间字段
     * @param compareTime 比较时点，严格早于该时点才计入基数
     * @param <T> 当前对象类型
     * @return 当前数量和比较基数
     */
    private static <T> DmModelingCountDO countObjects(BaseMapperX<T> mapper,
            SFunction<T, ?> createTime, Date compareTime) {
        // MyBatis-Plus 自动添加逻辑删除条件；不限制 VALID_FLAG 或版本号。
        return createCounts(mapper.selectCount(new LambdaQueryWrapper<>()),
                mapper.selectCount(new LambdaQueryWrapper<T>().lt(createTime, compareTime)));
    }

    /**
     * 统计已启用且最新发布状态为成功的模型，与发布列表筛选成功的口径一致。
     *
     * <p>比较基数按七天前的最新发布状态判断，仅保留当前仍启用且未删除的模型。
     * 截止时间之后的重新发布不影响历史状态，同一模型重复发布只计一次。</p>
     *
     * @param compareTime 可选比较时点；为 null 时判断当前最新发布状态
     * @return 去重后的模型数量
     */
    private long countPublishedModels(Date compareTime) {
        return modelMapper.countLatestPublishedModels(compareTime);
    }

    /**
     * 构建成功发布记录的公共查询条件。
     *
     * <p>主表逻辑删除由 Plus 处理，同时显式排除已删除关联模型及未知表类型。</p>
     *
     * @return 已关联当前模型并限定成功发布状态的查询对象
     */
    private static MPJLambdaWrapperX<DmModelMaterializedDO> buildSuccessfulPublicationQuery() {
        MPJLambdaWrapperX<DmModelMaterializedDO> query = new MPJLambdaWrapperX<>();
        query.innerJoin(DmModelDO.class, DmModelDO::getId, DmModelMaterializedDO::getModelId)
                .eq(DmModelMaterializedDO::getStatus, PublishStatus.SUCCESS.getCode())
                .eq(DmModelDO::getDelFlag, false)
                .in(DmModelDO::getTableType, (Object[]) LAYER_CODES);
        return query;
    }

    /**
     * 物理表去重并按所属模型类型计数。
     *
     * <p>先将无资产 ID 的旧记录归并到同一目标已知的资产，再选取每个物理表
     * 最新的成功记录。一个物理表只能进入一个分层，避免跨模型重复统计。</p>
     *
     * @param targets 成功发布记录的统计投影
     * @return 各类型去重后的物理表数量
     */
    static List<DmModelingCountDO> countPhysicalTables(List<DmModelingPhysicalTargetDO> targets) {
        // 同一目标存在多个资产 ID 时，以最大 ID 作为旧记录的归并目标。
        Map<PhysicalTableKey, Long> assetsByDestination = new HashMap<>();
        for (DmModelingPhysicalTargetDO target : targets) {
            if (target.getAssetId() != null) {
                assetsByDestination.merge(buildDestinationKey(target), target.getAssetId(), Math::max);
            }
        }
        // 发布时间优先；时间相同按记录 ID 排序，空时间或空 ID 视为较旧记录。
        Comparator<DmModelingPhysicalTargetDO> order = Comparator.comparing(DmModelingPhysicalTargetDO::getCreateTime,
                Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(DmModelingPhysicalTargetDO::getId, Comparator.nullsFirst(Comparator.naturalOrder()));
        // 每个去重键仅保留最新成功记录，由它决定归属分层。
        Map<PhysicalTableKey, DmModelingPhysicalTargetDO> latestTargets = new HashMap<>();
        for (DmModelingPhysicalTargetDO target : targets) {
            Long assetId = target.getAssetId() == null
                    ? assetsByDestination.get(buildDestinationKey(target)) : target.getAssetId();
            PhysicalTableKey key = assetId == null
                    ? buildDestinationKey(target) : PhysicalTableKey.ofAsset(assetId);
            latestTargets.merge(key, target, (previous, current) -> order.compare(previous, current) >= 0
                    ? previous : current);
        }
        // 最后按分层累计物理表数量，而不是累计发布次数。
        Map<String, DmModelingCountDO> grouped = new HashMap<>();
        for (DmModelingPhysicalTargetDO target : latestTargets.values()) {
            DmModelingCountDO row = grouped.computeIfAbsent(target.getTableType(), code -> {
                DmModelingCountDO value = createCounts(0, 0);
                value.setCode(code);
                return value;
            });
            row.setCount(row.getCount() + 1);
        }
        return new ArrayList<>(grouped.values());
    }

    /**
     * 构建数据源与物理表名组成的目标键，用于识别缺少资产 ID 的旧记录。
     *
     * @param target 发布目标
     * @return 数据源和表名组成的不可变键
     */
    private static PhysicalTableKey buildDestinationKey(DmModelingPhysicalTargetDO target) {
        return PhysicalTableKey.ofDestination(target.getDatasourceId(), resolveTargetName(target));
    }

    /**
     * 优先使用当前模型的物理表名，缺失时回退到发布记录中的模型名称。
     *
     * @param target 发布目标
     * @return 用于备用去重键的表名
     */
    private static String resolveTargetName(DmModelingPhysicalTargetDO target) {
        return StringUtils.isBlank(target.getTargetName()) ? target.getModelName() : target.getTargetName();
    }

    /**
     * 创建统一的数量结果，供卡片统计及分组计数复用。
     *
     * @param count 当前数量
     * @param previous 比较基数
     * @return 数量结果
     */
    private static DmModelingCountDO createCounts(long count, long previous) {
        DmModelingCountDO result = new DmModelingCountDO();
        result.setCount(count);
        result.setPreviousCount(previous);
        return result;
    }

    /**
     * 计算卡片增量、百分比与变化方向。
     *
     * <p>基数和当前数量均为零时变化率为 0.0；零基数下有新增对象时返回 null，
     * 前端使用增量展示“新增”，不使用无数学意义的百分比。</p>
     *
     * @param counts 当前数量与比较基数；为 null 时按零处理
     * @return 单张卡片的统计响应
     */
    static DmModelingMetricRespVO buildMetric(DmModelingCountDO counts) {
        long count = counts == null ? 0 : counts.getCount();
        long previous = counts == null ? 0 : counts.getPreviousCount();
        long change = count - previous;
        DmModelingMetricRespVO result = new DmModelingMetricRespVO();
        result.setCount(count);
        result.setPreviousCount(previous);
        result.setChangeCount(change);
        if (previous == 0) {
            result.setChangeRate(count == 0 ? BigDecimal.ZERO.setScale(PERCENTAGE_SCALE) : null);
        } else {
            result.setChangeRate(calculatePercentage(change, previous));
        }
        if (change > 0) {
            result.setTrend(DmModelingTrend.UP.getCode());
        } else if (change < 0) {
            result.setTrend(DmModelingTrend.DOWN.getCode());
        } else {
            result.setTrend(DmModelingTrend.FLAT.getCode());
        }
        return result;
    }

    /**
     * 构建固定顺序的分布响应，并补齐未查询到的类型。
     *
     * @param rows 分组数量结果
     * @param codes 页面要求的类型顺序
     * @param physical 是否为物理表分布，决定展示名称
     * @param statisticsTime 本次统计开始时间
     * @return 总数、各项数量及占比
     */
    static DmModelingDistributionRespVO buildDistribution(List<DmModelingCountDO> rows,
            String[] codes, boolean physical, Date statisticsTime) {
        Map<String, DmModelingCountDO> counts = aggregateCounts(rows);
        long total = 0;
        for (String code : codes) {
            DmModelingCountDO row = counts.get(code);
            total += row == null ? 0 : row.getCount();
        }
        List<DmModelingDistributionItemRespVO> items = new ArrayList<>();
        for (String code : codes) {
            DmModelingDistributionItemRespVO item = new DmModelingDistributionItemRespVO();
            item.setCode(code);
            String name = code + "表";
            if (!physical) {
                DmModelTableType tableType = DmModelTableType.getByCode(code);
                if (tableType != null) {
                    name = tableType.getLayerName();
                }
            }
            item.setName(name);
            DmModelingCountDO row = counts.get(code);
            long count = row == null ? 0 : row.getCount();
            item.setCount(count);
            item.setPercentage(total == 0 ? BigDecimal.ZERO.setScale(PERCENTAGE_SCALE) : calculatePercentage(count, total));
            items.add(item);
        }
        DmModelingDistributionRespVO result = new DmModelingDistributionRespVO();
        result.setStatisticsTime(statisticsTime);
        result.setTotal(total);
        result.setItems(items);
        return result;
    }

    /**
     * 合并同一编码的数量，统一卡片和分布计算的输入结构。
     *
     * @param rows 各来源的数量结果
     * @return 按编码索引的累计数量
     */
    private static Map<String, DmModelingCountDO> aggregateCounts(List<DmModelingCountDO> rows) {
        Map<String, DmModelingCountDO> result = new HashMap<>();
        for (DmModelingCountDO row : rows) {
            DmModelingCountDO sum = result.computeIfAbsent(row.getCode(), code -> {
                DmModelingCountDO value = new DmModelingCountDO();
                value.setCode(code);
                return value;
            });
            sum.setCount(sum.getCount() + row.getCount());
            sum.setPreviousCount(sum.getPreviousCount() + row.getPreviousCount());
        }
        return result;
    }

    /**
     * 将数量比例转换为百分比，按一位小数四舍五入。
     *
     * @param count 分子数量，可以是变化增量
     * @param total 非零分母，可以是总数量或比较基数
     * @return 百分比数值，不包含百分号
     */
    private static BigDecimal calculatePercentage(long count, long total) {
        return BigDecimal.valueOf(count).multiply(PERCENTAGE_MULTIPLIER)
                .divide(BigDecimal.valueOf(total), PERCENTAGE_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 物理表统计使用的不可变去重键。
     *
     * <p>资产键仅设置资产 ID；目标键仅设置数据源 ID 和表名。
     * 使用独立字段比较，避免字符串拼接或无类型集合造成键冲突。</p>
     */
    @Value
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    private static class PhysicalTableKey {

        /** 资产表 ID；使用目标键时为 null。 */
        private Long assetId;

        /** 目标数据源 ID；使用资产键时为 null。 */
        private Long datasourceId;

        /** 物理表名；使用资产键时为 null。 */
        private String tableName;

        /**
         * 创建按资产 ID 去重的键。
         *
         * @param assetId 资产表 ID
         * @return 不包含数据源和表名的资产键
         */
        public static PhysicalTableKey ofAsset(Long assetId) {
            return new PhysicalTableKey(assetId, null, null);
        }

        /**
         * 创建按数据源和表名去重的键。
         *
         * @param datasourceId 目标数据源 ID
         * @param tableName 物理表名
         * @return 不包含资产 ID 的目标键
         */
        public static PhysicalTableKey ofDestination(Long datasourceId, String tableName) {
            return new PhysicalTableKey(null, datasourceId, tableName);
        }
    }
}
