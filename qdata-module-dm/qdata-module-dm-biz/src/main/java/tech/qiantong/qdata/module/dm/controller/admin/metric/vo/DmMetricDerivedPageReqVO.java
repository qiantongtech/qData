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

import java.util.List;

/**
 * 指标-派生指标 Request VO 对象 DM_METRIC_DERIVED
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-派生指标 Request VO")
@Data
public class DmMetricDerivedPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "派生指标中文名或英文名关键字")
    private String keywords;

    @Schema(description = "主题域及其子主题域ID集合")
    private List<Long> themeDomainIds;

    @Schema(description = "统计粒度包含的业务实体ID")
    private Long entityId;

    @Schema(description = "是否启用")
    private Boolean validFlag;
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

    @Schema(description = "所属主题域id", example = "")
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Schema(description = "逻辑模型ID", example = "")
    private Long modelId;

    @Schema(description = "数据时效", example = "")
    private String dataTimeliness;

    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Schema(description = "联系电话", example = "")
    private String ownerUserContactNumber;

    @Schema(description = "原子指标ID", example = "")
    private Long atomicId;

    @Schema(description = "业务限定ID", example = "")
    private Long bizConditionId;

    @Schema(description = "统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：暂时不设计", example = "")
    private String statisticPeriod;

    @Schema(description = "数据类型", example = "")
    private String dataType;

    @Schema(description = "度量单位类型ID", example = "")
    private Long unitTypeId;

    @Schema(description = "度量单位类型编码", example = "")
    private String unitTypeCode;

    @Schema(description = "度量单位ID", example = "")
    private Long unitId;

    @Schema(description = "度量单位编码", example = "")
    private String unitCode;

    @Schema(description = "度量单位名称", example = "")
    private String unitName;

    @Schema(description = "指标口径", example = "")
    private String caliber;



    @Schema(description = "描述", example = "")
    private String description;


}
