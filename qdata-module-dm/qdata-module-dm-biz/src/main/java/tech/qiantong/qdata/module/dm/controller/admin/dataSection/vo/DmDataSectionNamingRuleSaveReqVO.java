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

import javax.validation.constraints.*;

/**
 * 数据板块-命名规则 创建/修改 Request VO DM_DATA_SECTION_NAMING_RULE
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "数据板块-命名规则创建/修改 Request VO")
@Data
public class DmDataSectionNamingRuleSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Schema(description = "类型;1：维度逻辑表 2：事实-流程 3：事实-事件 4：汇总逻辑表", example = "")
    @NotNull(message = "命名规则类型不能为空")
    @Min(value = 1, message = "命名规则类型只能为1至4")
    @Max(value = 4, message = "命名规则类型只能为1至4")
    private Long type;

    @Schema(description = "表前缀", example = "")
    @Size(max = 64, message = "表前缀长度不能超过64个字符")
    private String tableNamePrefix;

    @Schema(description = "天", example = "")
    @Size(max = 512, message = "天长度不能超过512个字符")
    private String dayPrefix;

    @Schema(description = "小时", example = "")
    @Size(max = 512, message = "小时长度不能超过512个字符")
    private String hourPrefix;

    @Schema(description = "分钟", example = "")
    @Size(max = 512, message = "分钟长度不能超过512个字符")
    private String minutesPrefix;

    @Schema(description = "主题域缩写;可空；0：否，1：是", example = "")
    @NotBlank(message = "主题域缩写标识不能为空")
    @Pattern(regexp = "^[01]$", message = "主题域缩写标识只能为0或1")
    private String themeDomainFlag;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
