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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 模型分层或物理表分布中的单项统计。
 */
@Data
@Schema(description = "建模分布统计项")
public class DmModelingDistributionItemRespVO {

    /** 逻辑模型类型编码：DIM、DWD、DWS。 */
    @Schema(description = "类型：DIM、DWD、DWS")
    private String code;

    /** 页面展示的分层名称或物理表类型名称。 */
    @Schema(description = "分层或物理表名称")
    private String name;

    /** 当前类型的数量，未查询到数据时为零。 */
    @Schema(description = "数量")
    private Long count;

    /** 当前类型占总数量的百分比，保留一位小数；总数量为零时为 0.0。 */
    @Schema(description = "占总数量的百分比，保留1位小数；总数为0时返回0.0")
    private BigDecimal percentage;
}
