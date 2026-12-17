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

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 建模概览单张卡片的数量与周环比。
 */
@Data
@Schema(description = "卡片数量和周环比")
public class DmModelingMetricRespVO {

    /** 当前未删除对象的数量。 */
    @Schema(description = "当前数量")
    private Long count;

    /** 当前保留对象中的七天前基数；已发布模型按该时点的最新发布状态判断，不是历史快照。 */
    @Schema(description = "当前保留数据中的比较基数；已发布模型按比较时点的最新状态是否成功判断，并非历史快照")
    private Long previousCount;

    /** 当前数量与比较基数的差值。 */
    @Schema(description = "当前数量减去比较基数")
    private Long changeCount;

    /** 变化百分比，保留一位小数；零基数且当前数量大于零时为 null。 */
    @Schema(description = "变化百分比，保留1位小数；零基数且当前数量大于0时为null")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private BigDecimal changeRate;

    /** 变化方向：up 表示上升，down 表示下降，flat 表示持平。 */
    @Schema(description = "变化方向：up、down、flat")
    private String trend;
}
