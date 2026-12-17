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

/**
 * 建模概览六类统计卡片的响应对象。
 *
 * <p>周环比的比较基数按当前保留记录计算，不是历史存量快照。</p>
 */
@Data
@Schema(description = "建模概览卡片统计")
public class DmModelingSummaryRespVO {

    /** 本次统计开始时间，按上海时区输出。 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    @Schema(description = "统计时间")
    private Date statisticsTime;

    /** 七天前的比较时点，严格早于该时点的记录纳入基数。 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    @Schema(description = "比较时间，统计时间往前7天")
    private Date compareTime;

    /** 数据板块的数量与周环比。 */
    @Schema(description = "数据板块")
    private DmModelingMetricRespVO dataSection;

    /** 所有层级主题域的数量与周环比。 */
    @Schema(description = "主题域，包含各级")
    private DmModelingMetricRespVO themeDomain;

    /** 业务对象和业务活动的合计数量与周环比。 */
    @Schema(description = "概念模型，包含业务对象和业务活动")
    private DmModelingMetricRespVO conceptModel;

    /** 维度、事实和汇总逻辑模型的合计数量与周环比。 */
    @Schema(description = "维度、事实和汇总逻辑模型")
    private DmModelingMetricRespVO logicalModel;

    /** 原子指标与派生指标的合计数量与周环比。 */
    @Schema(description = "原子指标和派生指标")
    private DmModelingMetricRespVO metricModel;

    /** 已启用且最新发布状态为成功的逻辑模型数量与周环比，按模型 ID 去重。 */
    @Schema(description = "已启用且最新发布状态为成功的逻辑模型，按模型ID去重，与发布列表成功筛选一致")
    private DmModelingMetricRespVO publishedModel;
}
