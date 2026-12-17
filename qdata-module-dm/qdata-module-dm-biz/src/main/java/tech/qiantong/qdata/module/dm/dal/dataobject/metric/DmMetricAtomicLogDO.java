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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.util.Objects;

/** 指标-原子指标-日志 DO 对象 DM_METRIC_ATOMIC_LOG */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

@TableName("DM_METRIC_ATOMIC_LOG")
public class DmMetricAtomicLogDO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 原子指标ID */
    private Long atomicId;

    /** 版本号 */
    private Integer version;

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

    /** 逻辑模型ID（来源逻辑表ID） */
    private Long modelId;

    /** 聚合方式;count():计算 count(distinct):去重计数 sum():求和 max():最大值 min():最小值 avg():平均值；字典：dm_metric_atomic_aggregate_fun */
    private String aggregateFun;

    /** 计算字段ID */
    private Long calculateColumnId;

    /** 计算字段 */
    private String calculateColumn;

    /** 指标表达式 */
    private String exoression;

    /** 统计时间字段ID */
    private Long timeColumnId;

    /** 统计时间字段 */
    private String timeColumn;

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
    private String validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;

    /** 仅比较基本业务信息，排除主键、版本号、启用禁用状态、变更信息和审计字段。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        DmMetricAtomicLogDO other = (DmMetricAtomicLogDO) obj;
        return Objects.equals(name, other.name)
                && Objects.equals(engName, other.engName)
                && Objects.equals(dataSectionId, other.dataSectionId)
                && Objects.equals(themeDomainId, other.themeDomainId)
                && Objects.equals(themeDomainCode, other.themeDomainCode)
                && Objects.equals(entityType, other.entityType)
                && Objects.equals(objType, other.objType)
                && Objects.equals(businessType, other.businessType)
                && Objects.equals(entityId, other.entityId)
                && Objects.equals(ownerUserId, other.ownerUserId)
                && Objects.equals(ownerUserContactNumber, other.ownerUserContactNumber)
                && Objects.equals(dataTimeliness, other.dataTimeliness)
                && Objects.equals(modelId, other.modelId)
                && Objects.equals(aggregateFun, other.aggregateFun)
                && Objects.equals(calculateColumnId, other.calculateColumnId)
                && Objects.equals(calculateColumn, other.calculateColumn)
                && Objects.equals(exoression, other.exoression)
                && Objects.equals(timeColumnId, other.timeColumnId)
                && Objects.equals(timeColumn, other.timeColumn)
                && Objects.equals(dataType, other.dataType)
                && Objects.equals(unitTypeId, other.unitTypeId)
                && Objects.equals(unitTypeCode, other.unitTypeCode)
                && Objects.equals(unitId, other.unitId)
                && Objects.equals(unitCode, other.unitCode)
                && Objects.equals(unitName, other.unitName)
                && Objects.equals(caliber, other.caliber)
                && Objects.equals(delFlag, other.delFlag)
                && Objects.equals(description, other.description)
                && Objects.equals(getRemark(), other.getRemark());
    }

    /**
     * 使用与equals相同的基本业务字段生成哈希值。
     *
     * @return 基本信息哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(
                name, engName, dataSectionId, themeDomainId, themeDomainCode,
                entityType, objType, businessType, entityId, ownerUserId,
                ownerUserContactNumber, dataTimeliness, modelId, aggregateFun, calculateColumnId,
                calculateColumn, exoression, timeColumnId, timeColumn, dataType,
                unitTypeId, unitTypeCode, unitId, unitCode, unitName,
                caliber, delFlag, description, getRemark());
    }

    // BaseEntity 的更新人访问器命名为 updatorId，提供与表字段一致的访问器。
    public Long getUpdaterId() {
        return getUpdatorId();
    }

    public void setUpdaterId(Long updaterId) {
        setUpdatorId(updaterId);
    }
}
