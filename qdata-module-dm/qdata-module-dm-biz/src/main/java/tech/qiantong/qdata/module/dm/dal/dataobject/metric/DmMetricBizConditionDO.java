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

import java.util.Objects;

/**
 * 指标-业务限定 DO 对象 DM_METRIC_BIZ_CONDITION
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
@TableName(value = "DM_METRIC_BIZ_CONDITION")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_METRIC_BIZ_CONDITION_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmMetricBizConditionDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 版本号 */
    private Long version;

    /** 中文名称 */
    private String name;

    /** 英文名称 */
    private String engName;

    /** 数据板块ID */
    private Long dataSectionId;

    /** 所属主题域ID */
    private Long themeDomainId;

    /** 所属主题域层级编码 */
    private String themeDomainCode;

    /** 实体类型;1：业务对象 2：业务活动；字典：dm_entity_type */
    private String entityType;

    /** 对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type */
    private String objType;

    /** 业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type */
    private String businessType;

    /** 实体ID */
    private Long entityId;

    /** 负责人ID */
    private Long ownerUserId;

    /** 联系电话 */
    private String ownerUserContactNumber;

    /** 数据时效;1:天（T+1）2：小时（T+h） 3：分钟（T+h）；字典：dm_model_data_timeliness */
    private String dataTimeliness;

    /** 逻辑模型ID */
    private Long modelId;

    /** 配置方式;1：基础限定 2：组合限定 */
    private String configurationType;

    /** 计算逻辑方式;1：全时段统一 2: 分时段配置 */
    private String computationalLogicWay;

    /** 计算逻辑;基础业务限定是才有该值 */
    private String computationalLogic;

    /** 时间字段ID */
    private Long dateColumnId;

    /** 时间字段 */
    private String dateColumn;

    /** 时间格式;前端直接传yyyy-MM-dd 等 */
    private String dateFormat;

    /** 是否有效;-1:草稿，0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;


    /** 只比较第二步“限定定义”的字段；基本信息不参与依赖保护，未传入字段保持原值。 */
    public boolean changesDefinition(DmMetricBizConditionDO patch) {
        return patch.getDataTimeliness() != null && !Objects.equals(getDataTimeliness(), patch.getDataTimeliness())
                || patch.getModelId() != null && !Objects.equals(getModelId(), patch.getModelId())
                || patch.getConfigurationType() != null && !Objects.equals(getConfigurationType(), patch.getConfigurationType())
                || patch.getComputationalLogicWay() != null && !Objects.equals(getComputationalLogicWay(), patch.getComputationalLogicWay())
                || patch.getComputationalLogic() != null && !Objects.equals(
                        Objects.toString(getComputationalLogic(), ""), Objects.toString(patch.getComputationalLogic(), ""))
                || patch.getDateColumnId() != null && !Objects.equals(getDateColumnId(), patch.getDateColumnId())
                || patch.getDateColumn() != null && !Objects.equals(
                        Objects.toString(getDateColumn(), ""), Objects.toString(patch.getDateColumn(), ""))
                || patch.getDateFormat() != null && !Objects.equals(
                        Objects.toString(getDateFormat(), ""), Objects.toString(patch.getDateFormat(), ""));
    }
}
