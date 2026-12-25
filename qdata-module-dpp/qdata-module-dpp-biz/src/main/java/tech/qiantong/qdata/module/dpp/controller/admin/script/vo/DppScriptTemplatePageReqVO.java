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
package tech.qiantong.qdata.module.dpp.controller.admin.script.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.common.core.page.PageParam;

@Data
@Schema(description = "脚本模板分页查询")
public class DppScriptTemplatePageReqVO extends PageParam {

    @Schema(description = "项目编码")
    private String projectCode;

    @Schema(description = "任务类目编码")
    private String catCode;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "模板类型（1RDS、2Doris、3Hive、4Spark、5Flink、6Shell、7Python）")
    private String type;

    @Schema(description = "是否启用")
    private Boolean validFlag;
}
