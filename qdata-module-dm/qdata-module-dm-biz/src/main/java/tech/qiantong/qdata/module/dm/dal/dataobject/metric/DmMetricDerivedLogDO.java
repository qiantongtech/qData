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

package tech.qiantong.qdata.module.dm.dal.dataobject.metric;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 指标-派生指标-日志 DO 对象 DM_METRIC_DERIVED_LOG
 *
 * @author liuhaoyu
 * @date 2026-10-19
 */
@Data
@TableName(value = "DM_METRIC_DERIVED_LOG")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_METRIC_DERIVED_LOG_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmMetricDerivedLogDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 派生指标ID */
    private Long derivedId;

    /** 版本号 */
    private Long version;

    /** 中文名称 */
    private String name;

    /** 英文名称 */
    private String engName;

    /** 数据板块ID */
    private Long dataSectionId;

    /** 所属主题域id */
    private Long themeDomainId;

    /** 所属主题域层级编码 */
    private String themeDomainCode;

    /** 逻辑模型ID（汇总逻辑表ID）;使用该数据查询 DM_MODEL_COLLECT_STATISTICS_REL 表可以得到统计粒度（实体ids） */
    private Long modelId;

    /** 数据时效（统计时效）;1:天（T+1）2：小时（T+h） 3：分钟（T+h）；字典：dm_model_data_timeliness */
    private String dataTimeliness;

    /** 负责人ID */
    private Long ownerUserId;

    /** 联系电话 */
    private String ownerUserContactNumber;

    /** 原子指标ID */
    private Long atomicId;

    /** 统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：dm_metric_derived_statistic_period */
    private String statisticPeriod;

    /** 数据类型 */
    private String dataType;

    /** 度量单位类型ID */
    private Long unitTypeId;

    /** 度量单位类型编码 */
    private String unitTypeCode;

    /** 度量单位ID */
    private Long unitId;

    /** 度量单位编码 */
    private String unitCode;

    /** 度量单位名称 */
    private String unitName;

    /** 指标口径 */
    private String caliber;

    /** 变更类型;1:初次新增 2:手动修改；字典：dm_update_type */
    private String updateType;

    /** 变更说明 */
    private String updateMsg;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;


}
