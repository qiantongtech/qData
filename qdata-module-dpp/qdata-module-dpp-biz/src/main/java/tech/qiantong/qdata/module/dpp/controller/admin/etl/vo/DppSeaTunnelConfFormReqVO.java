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

package tech.qiantong.qdata.module.dpp.controller.admin.etl.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.module.dpp.seatunnel.form.SeaTunnelConfForm;

/**
 * 离线集成、实时集成和整库同步共用的标准表单，转换步骤按列表顺序填写。
 * <p>
 * 字段定义与生成模块的 {@link SeaTunnelConfForm} 保持同一份：executionMode 为 BATCH 或 STREAMING，
 * 离线、实时可省略，整库同步必须填写；插件参数使用 SeaTunnel 3.0.0 官方参数键。
 */
@Schema(description = "SeaTunnel配置生成 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DppSeaTunnelConfFormReqVO extends SeaTunnelConfForm {
}
