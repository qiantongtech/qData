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

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.common.annotation.Excel;

import java.util.Date;
import java.io.Serializable;
import java.util.List;

/**
 * Data Integration Task Response VO Object DPP_ETL_TASK
 *
 * @author qdata
 * @date 2025-02-13
 */
@Schema(description = "数据集成任务 Response VO")
@Data
public class DppEtlTaskRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "类目编码", example = "")
    private String catCode;

    @Schema(description = "类目名称", example = "")
    private String catName;

    @Excel(name = "任务类型")
    @Schema(description = "任务类型", example = "")
    private String type;

    @Excel(name = "数据源类型")
    @Schema(description = "数据源类型", example = "")
    private String datasourceType;

    @Excel(name = "任务名称")
    @Schema(description = "任务名称", example = "")
    private String name;

    @Excel(name = "任务编码")
    @Schema(description = "任务编码", example = "")
    private String code;

    private String extCode;

    @Excel(name = "任务版本")
    @Schema(description = "任务版本", example = "")
    private Long version;

    @Excel(name = "项目id")
    @Schema(description = "项目id", example = "")
    private Long projectId;

    @Excel(name = "项目编码")
    @Schema(description = "项目编码", example = "")
    private String projectCode;

    @Excel(name = "责任人")
    @Schema(description = "责任人", example = "")
    private String personCharge;

    @Excel(name = "责任人名称")
    @Schema(description = "责任人名称", example = "")
    private String personChargeName;

    @Excel(name = "联系电话")
    @Schema(description = "联系电话", example = "")
    private String contactNumber;

    @Excel(name = "节点坐标信息")
    @Schema(description = "节点坐标信息", example = "")
    private String locations;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "任务的执行策略", example = "")
    private String executionType;

    @Excel(name = "超时时间")
    @Schema(description = "超时时间", example = "")
    private Long timeout;

    @Excel(name = "抽取量")
    @Schema(description = "抽取量", example = "")
    private Long extractionCount;

    @Excel(name = "写入量")
    @Schema(description = "写入量", example = "")
    private Long writeCount;

    @Excel(name = "任务状态")
    @Schema(description = "任务状态", example = "")
    private String status;

    @Excel(name = "DolphinScheduler的id")
    @Schema(description = "DolphinScheduler的id", example = "")
    private Long dsId;

    @Excel(name = "是否有效")
    @Schema(description = "是否有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志")
    @Schema(description = "删除标志", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Schema(description = "创建人联系电话", example = "")
    private String createUserContactNumber;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;


    @Excel(name = "最后执行时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最后执行时间", example = "")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastExecuteTime;

    @TableField(exist = false)
    private String lastExecuteStatus;

    @Excel(name = "最后结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最后结束时间", example = "")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastExecuteEndTime;

    @Schema(description = "当前状态编码：waiting 等待，running 运行中，success 成功，failed 失败，stopped 停止，idle 空闲")
    @TableField(exist = false)
    private String currentStatus;

    @Schema(description = "当前状态名称")
    @TableField(exist = false)
    private String currentStatusName;

    @Excel(name = "运行时长")
    @Schema(description = "运行时长", example = "")
    @TableField(exist = false)
    private String duration;

    @Schema(description = "草稿任务配置信息", example = "")
    private String draftJson;

    @Schema(description = "执行方式 1:Cron表单式 2:手动执行", example = "")
    private String runMode;


    @Schema(description = "源数据库", example = "")
    private String originDb;

    @Schema(description = "源数据表名", example = "")
    private String originTable;

    @Schema(description = "源数据库类型", example = "DM8")
    private String originType;


    @Schema(description = "目标数据库", example = "")
    private String targetDb;

    @Schema(description = "目标数据表名", example = "")
    private String targetTable;

    @Schema(description = "目标数据库类型", example = "MySql")
    private String targetType;


    @Schema(description = "同步表数量", example = "")
    private Integer tableCount;

    /** Cron Expression */
    @TableField(exist = false)
    private String cronExpression;

    /** Scheduling Upper/Lower Limit */
    private String schedulerState;


    List<DppEtlNodeRespVO> taskDefinitionList;

    List<DppEtlTaskNodeRelRespVO> taskRelationJson;

    /**
     * 最近一次任务实例id，用于查看或下载最近一次执行日志
     */
    @Schema(description = "最近一次任务实例id，用于查看或下载最近一次执行日志")
    Long taskInstanceId;

    @JsonProperty("label")
    public String getLabel() {
        return name; // label field dynamically takes value
    }

    @Schema(description = "写入模式", example = "")
    private String writeMode;


    @Schema(description = "同步速率(字节/s)", example = "")
    private String syncRate;


    @Schema(description = "同步速率(条/s)", example = "")
    private String syncRateRecords;

    @Schema(description = "读取摘要。整库实时 selectedTableCount 为已选数，tableCountSource=preview 时 tableCount 为保存预检排除无主键后的表数")
    private JSONObject businessConfig;
}
