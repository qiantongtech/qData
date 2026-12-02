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

package tech.qiantong.qdata.module.mc.controller.admin.task.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

import java.util.Date;

/**
 * Collection task Request VO object MC_TASK
 *
 * @author qdata
 * @date 2025-12-16
 */
@Schema(description = "采集任务 Request VO")
@Data
public class McTaskPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "来源系统ID", example = "")
    private Long sourceSystemId;

    @Schema(description = "来源系统名称", example = "")
    private String sourceSystemName;

    @Schema(description = "任务名称", example = "")
    private String name;

    @Schema(description = "数据连接id", example = "")
    private Long datasourceId;

    @Schema(description = "数据库类型", example = "")
    private String dbType;

    @Schema(description = "责任人", example = "")
    private Long leader;

    @Schema(description = "责任部门", example = "")
    private Long responsibleDept;

    @Schema(description = "责任人电话", example = "")
    private String leaderPhone;

    @Schema(description = "采集模式", example = "")
    private String collectionMode;

    @Schema(description = "采集范围", example = "")
    private String collectionScope;

    @Schema(description = "任务状态", example = "")
    private String status;

    /**
     * Collection task type: 1-Collection, 2-DDL
     */
    @Schema(description = "采集任务类型：1-采集，2-DDL", example = "1")
    private String collectType;

    /**
     * Collection blacklist
     */
    @Schema(description = "采集黑名单", example = "")
    private String blacklist;



    @Schema(description = "描述", example = "")
    private String description;

    @Schema(hidden = true)
    private String bizScopeMode;

    @Schema(hidden = true)
    private Boolean bizScopeIncludeUnassigned;


    @Schema(description = "创建时间-开始")
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    @TableField(exist = false)
    private Date createTimeStart;

    @Schema(description = "创建时间-结束")
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    @TableField(exist = false)
    private Date createTimeEnd;

}
