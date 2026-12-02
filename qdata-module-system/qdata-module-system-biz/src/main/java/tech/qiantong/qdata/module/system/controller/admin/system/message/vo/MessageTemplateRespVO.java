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

package tech.qiantong.qdata.module.system.controller.admin.system.message.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;

/**
 * Message Template Response VO
 *
 * @author qdata
 * @date 2024-10-31
 */
@Schema(description = "Message Template Response VO")
@Data
public class MessageTemplateRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Excel(name = "Message Title")
    @Schema(description = "Message Title", example = "")
    private String title;

    @Excel(name = "Message Template Content")
    @Schema(description = "Message Template Content", example = "")
    private String content;

    @Excel(name = "Message Category")
    @Schema(description = "Message Category", example = "")
    private Integer category;

    @Excel(name = "Message Level")
    @Schema(description = "Message Level", example = "")
    private Integer msgLevel;

    @Excel(name = "Active Status")
    @Schema(description = "Active Status", example = "")
    private Boolean validFlag;

    @Schema(description = "Delete Flag")
    private Boolean delFlag;

    @Excel(name = "Created By")
    @Schema(description = "Created By", example = "")
    private String createBy;

    @Excel(name = "Created By ID")
    @Schema(description = "Created By ID", example = "")
    private Long creatorId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "Created Time", width = 30, dateFormat = "yyyy-MM-dd")
    @Schema(description = "Created Time", example = "")
    private Date createTime;

    @Excel(name = "Updated By")
    @Schema(description = "Updated By", example = "")
    private String updateBy;

    @Excel(name = "Updated By ID")
    @Schema(description = "Updated By ID", example = "")
    private Long updaterId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "Updated Time", width = 30, dateFormat = "yyyy-MM-dd")
    @Schema(description = "Updated Time", example = "")
    private Date updateTime;

    @Excel(name = "Remark")
    @Schema(description = "Remark", example = "")
    private String remark;

}
