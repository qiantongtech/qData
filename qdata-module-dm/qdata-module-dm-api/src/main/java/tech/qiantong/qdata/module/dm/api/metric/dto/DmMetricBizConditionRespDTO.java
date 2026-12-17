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

package tech.qiantong.qdata.module.dm.api.metric.dto;

import lombok.Data;

/**
 * 指标-业务限定 DTO 对象 DM_METRIC_BIZ_CONDITION
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
public class DmMetricBizConditionRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 版本号 */
    private Long version;

    /** 中文名称 */
    private String name;

    /** 英文名称 */
    private String engName;

    /** 数据板块ID */
    private Long dataSectionId;

    /** 业务板块名称 */
    private String dataSectionName;

    /** 所属主题域ID */
    private Long themeDomainId;

    /** 主题域名称 */
    private String themeDomainName;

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

    /** 来源逻辑表物理表名 */
    private String tableNameNotation;

    /** 模型名称 */
    private String modelComment;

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
    private Boolean delFlag;

    /** 描述 */
    private String description;


}
