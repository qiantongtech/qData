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

package tech.qiantong.qdata.module.dm.controller.admin.metric.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 指标-业务限定 Request VO 对象 DM_METRIC_BIZ_CONDITION
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-业务限定 Request VO")
@Data
public class DmMetricBizConditionPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "中文名称", example = "")
    private String name;

    @Schema(description = "英文名称", example = "")
    private String engName;

    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Schema(description = "所属主题域ID", example = "")
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    private String entityType;

    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    private String objType;

    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    private String businessType;

    @Schema(description = "实体ID", example = "")
    private Long entityId;

    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Schema(description = "联系电话", example = "")
    private String ownerUserContactNumber;

    @Schema(description = "数据时效;1:天", example = "")
    private String dataTimeliness;

    @Schema(description = "逻辑模型ID", example = "")
    private Long modelId;

    @Schema(description = "配置方式;1：基础限定 2：组合限定", example = "")
    private String configurationType;

    @Schema(description = "计算逻辑方式;1：全时段统一 2: 分时段配置", example = "")
    private String computationalLogicWay;

    @Schema(description = "计算逻辑;基础业务限定是才有该值", example = "")
    private String computationalLogic;

    @Schema(description = "时间字段ID", example = "")
    private Long dateColumnId;

    @Schema(description = "时间字段", example = "")
    private String dateColumn;

    @Schema(description = "时间格式;前端直接传yyyy-MM-dd 等", example = "")
    private String dateFormat;



    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "是否有效;-1:草稿，0：无效，1：有效", example = "true")
    private Boolean validFlag;


}
