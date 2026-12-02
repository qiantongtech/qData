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

package tech.qiantong.qdata.module.ai.controller.admin.chat.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * ai chat conversation create/modify Request VO AI_CHAT_CONVERSATION
 *
 * @author FXB
 * @date 2026-04-01
 */
@Schema(description = "ai聊天对话 Response VO")
@Data
public class AiChatConversationSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "用户id", example = "")
    private Long userId;

    @Schema(description = "对话标题", example = "")
    @Size(max = 256, message = "对话标题长度不能超过256个字符")
    private String title;

    @Schema(description = "是否置顶;0：不置顶，1：置顶", example = "")
    @Size(max = 256, message = "是否置顶;0：不置顶，1：置顶长度不能超过256个字符")
    private Boolean pinned;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "置顶时间", example = "")
    private Date pinnedTime;

    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Schema(description = "数据源id", example = "")
    private Long datasourceId;

    /**
     * Data source type
     */
    @Schema(description = "数据源类型", example = "")
    private String datasourceType;

    @Schema(description = "事实表名称", example = "")
    @Size(max = 256, message = "事实表名称长度不能超过256个字符")
    private String factTableName;

    @Schema(description = "事实表注释/事实表描述", example = "")
    @Size(max = 256, message = "事实表注释/事实表描述长度不能超过256个字符")
    private String factTableComment;

    @Schema(description = "维度表;格式 [{\"tableName\":\"表名\",\"tableComment\":\"表注释\"}]", example = "")
    @Size(max = 500, message = "关联维度表;")
    private String dimensionTable;

    /**
     * Related information, the format is as follows
     * [{
     * "dimensionTable": "Dimension table name",
     * "factColumnName": "Fact table foreign key field name",
     * "dimensionColumnName": "Dimension table primary key field name",
     * "matchReason": "matching basis"
     * }]
     */
    @Schema(description = "[{\"dimensionTable\": \"维度表名\",\"factColumnName\": \"事实表外键字段名\",\"dimensionColumnName\": \"维度表主键字段名\",\"matchReason\": \"匹配依据\"}]")
    private String associations;

    /**
     * Association condition matching status; 0: not matched, 1: matched
     */
    @Schema(description = "关联条件匹配状态;0：未匹配，1：已匹配", example = "")
    private Boolean joinConditionMatchFlag;

    /**
     * Association condition matching type; 1: automatic matching 2: manual matching
     */
    @Schema(description = "关联条件匹配类型;1：自动匹配 2:手动匹配,字典：ai_chat_coversation_jcm_type", example = "")
    private String joinConditionMatchType;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "备注", example = "")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;


}
