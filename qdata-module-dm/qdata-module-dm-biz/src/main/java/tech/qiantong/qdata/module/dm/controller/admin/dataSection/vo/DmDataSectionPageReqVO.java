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

package tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 数据板块 Request VO 对象 DM_DATA_SECTION
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "数据板块 Request VO")
@Data
public class DmDataSectionPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "名称或英文名称关键字", example = "")
    private String keyword;

    @Schema(description = "ID", example = "")
    private Long id;

    @Schema(description = "板块名称", example = "")
    private String name;

    @Schema(description = "板块英文名称", example = "")
    private String engName;

    @Schema(description = "图标", example = "")
    private String icon;

    @Schema(description = "板块架构师", example = "")
    private Long architectUserId;

    @Schema(description = "板块架构师-联系方式", example = "")
    private String architectUserContactNumber;

    @Schema(description = "业务负责人，多个以逗号拼接(最多3人)", example = "")
    private String businessOwnerUserIds;

    @Schema(description = "数据负责人，多个以逗号拼接(最多3人)", example = "")
    private String dataOwnerUserIds;

    @Schema(description = "状态：true 为启用，false 为禁用")
    private Boolean validFlag;

    @Schema(description = "描述", example = "")
    private String description;
}
