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

import java.util.Date;

/**
 * 指标-业务限定-时段逻辑 Request VO 对象 DM_METRIC_BIZ_CONDITION_SEGMENT_LOGIC
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-业务限定-时段逻辑 Request VO")
@Data
public class DmMetricBizConditionSegmentLogicPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "业务限定ID", example = "")
    private Long bizConditionId;

    @Schema(description = "计算逻辑;基础业务限定是才有该值", example = "")
    private String computationalLogic;

    @Schema(description = "开始时间", example = "")
    private Date beginDate;

    @Schema(description = "结束时间", example = "")
    private Date endDate;

    @Schema(description = "是否默认;0：否，1：是", example = "")
    private String defaultFlag;



    @Schema(description = "描述", example = "")
    private String description;


}
