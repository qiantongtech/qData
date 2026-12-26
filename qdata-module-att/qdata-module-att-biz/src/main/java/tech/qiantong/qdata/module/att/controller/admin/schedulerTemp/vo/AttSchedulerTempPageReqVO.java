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

package tech.qiantong.qdata.module.att.controller.admin.schedulerTemp.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.common.core.page.PageParam;

import java.util.Date;

@Schema(description = "调度周期模板分页请求 VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class AttSchedulerTempPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;

    public AttSchedulerTempPageReqVO() {
        setPageSize(10);
    }

    @Schema(description = "调度模板ID")
    private Long id;

    @Schema(description = "调度名称")
    private String name;

    @Schema(description = "是否有效")
    private Boolean validFlag;

    @Schema(description = "创建开始时间")
    private Date beginTime;

    @Schema(description = "创建结束时间")
    private Date endTime;
}
