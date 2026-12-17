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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import tech.qiantong.qdata.common.core.page.PageParam;

import javax.validation.constraints.Size;
import java.util.Date;

/**
 * Data Integration Task Request VO Object DPP_ETL_TASK
 *
 * @author qdata
 * @date 2025-02-13
 */
@Schema(description = "数据集成任务 Request VO")
@Data
public class DppEtlTaskPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;

    @Schema(description = "任务类型", example = "1：离线任务 2：实时任务 3：数据开发任务 4：作业任务 5：整库同步")
    private String type;

    @Schema(description = "处理类型", example = "1 流处理  2 批处理")
    private String processType;

    @Schema(description = "数据源类型", example = "")
    private String datasourceType;

    @Schema(description = "任务名称", example = "")
    private String name;

    @Schema(description = "任务的执行策略", example = "")
    private String executionType;

    @Schema(description = "任务编码", example = "")
    private String code;

    @Schema(description = "任务版本", example = "")
    private Long version;

    @Schema(description = "项目id", example = "")
    private Long projectId;

    @Schema(description = "项目编码", example = "")
    private String projectCode;

    @Schema(description = "责任人", example = "")
    private String personCharge;

    @Schema(description = "节点坐标信息", example = "")
    private String locations;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "超时时间", example = "")
    private Long timeout;

    @Schema(description = "抽取量", example = "")
    private Long extractionCount;

    @Schema(description = "写入量", example = "")
    private Long writeCount;

    @Schema(description = "任务状态", example = "")
    private String status;

    @Schema(description = "当前执行状态筛选：waiting 等待，running 运行中，success 成功，failed 失败，stopped 停止", example = "running")
    private String currentStatus;

    @Schema(description = "最后执行开始时间", example = "2026-07-04 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Schema(description = "最后执行结束时间", example = "2026-07-10 23:59:59")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @Schema(description = "DolphinScheduler的id", example = "")
    private Long dsId;

    /** Category Code */
    private String catCode;

    @Schema(description = "草稿任务配置信息", example = "")
    private String draftJson;

    @Schema(description = "执行方式 1:Cron表单式 2:手动执行", example = "")
    private String runMode;


    @Schema(description = "输入源", example = "")
    private String originDb;

    @Schema(description = "输出源", example = "")
    private String targetDb;

    @Schema(description = "任务类型 多个以逗号拼接", example = "1：离线任务 2：实时任务 3：数据开发任务 4：作业任务 5：整库同步")
    private String types;
}
