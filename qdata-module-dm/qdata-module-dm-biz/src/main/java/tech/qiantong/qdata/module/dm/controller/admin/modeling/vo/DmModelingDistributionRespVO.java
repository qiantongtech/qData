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

package tech.qiantong.qdata.module.dm.controller.admin.modeling.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 模型分层或模型发布到物理表分布的响应对象。
 */
@Data
@Schema(description = "建模概览分布统计")
public class DmModelingDistributionRespVO {

    /** 本次统计开始时间，按上海时区输出。 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    @Schema(description = "统计时间")
    private Date statisticsTime;

    /** 各类型的数量之和，作为占比计算的分母。 */
    @Schema(description = "总数量，等于各项数量之和")
    private Long total;

    /** 按页面顺序返回各支持类型，数量为零的类型也保留。 */
    @Schema(description = "按支持的表类型返回，包括数量为0的类型")
    private List<DmModelingDistributionItemRespVO> items;
}
