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
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 数据板块 创建/修改 Request VO DM_DATA_SECTION
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "数据板块创建/修改 Request VO")
@Data
public class DmDataSectionSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "板块名称", example = "")
    @NotBlank(message = "板块名称不能为空")
    @Size(max = 32, message = "板块名称长度不能超过32个字符")
    private String name;

    @Schema(description = "板块英文名称", example = "")
    @NotBlank(message = "板块英文名称不能为空")
    @Size(max = 64, message = "板块英文名称长度不能超过64个字符")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "板块英文名称只能包含字母、数字和下划线")
    private String engName;

    @Schema(description = "图标", example = "")
    @Size(max = 512, message = "图标长度不能超过512个字符")
    private String icon;

    @Schema(description = "板块架构师", example = "")
    @NotNull(message = "板块架构师不能为空")
    private Long architectUserId;

    @Schema(description = "板块架构师-联系方式", example = "")
    @Size(max = 32, message = "板块架构师-联系方式长度不能超过32个字符")
    private String architectUserContactNumber;

    @Schema(description = "业务负责人，多个以逗号拼接(最多3人)", example = "")
    @Pattern(regexp = "^(?:[0-9]+(?:,[0-9]+){0,2})?$", message = "业务负责人最多选择3人，且必须为逗号分隔的ID")
    private String businessOwnerUserIds;

    @Schema(description = "数据负责人，多个以逗号拼接(最多3人)", example = "")
    @Pattern(regexp = "^(?:[0-9]+(?:,[0-9]+){0,2})?$", message = "数据负责人最多选择3人，且必须为逗号分隔的ID")
    private String dataOwnerUserIds;

    @Schema(description = "是否有效", example = "true")
    private Boolean validFlag;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    @Valid
    @NotNull(message = "命名规则不能为空")
    @Size(min = 4, max = 4, message = "命名规则必须恰好包含4类")
    @Schema(description = "命名规则")
    private List<DmDataSectionNamingRuleSaveReqVO> namingRules;

}
