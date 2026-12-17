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

import com.alibaba.fastjson2.JSON;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.Size;

import lombok.NoArgsConstructor;
import tech.qiantong.qdata.common.core.domain.BaseEntity;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;

/**
 * Data Integration Task Create/Update Request VO DPP_ETL_TASK
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据集成任务 Response VO")
public class DppEtlTaskSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    /**
     * Category ID
     */
    @Schema(description = "类目Id", example = "")
    private Long catId;

    /**
     * Category Code
     */
    @Schema(description = "类目编码", example = "")
    private String catCode;

    @Schema(description = "任务类型", example = "")
    @Size(max = 256, message = "任务类型长度不能超过256个字符")
    private String type;

    @Schema(description = "任务名称", example = "")
    @Size(max = 256, message = "任务名称长度不能超过256个字符")
    private String name;

    @Schema(description = "任务编码", example = "")
    @Size(max = 256, message = "任务编码长度不能超过256个字符")
    private String code;

    @Schema(description = "任务版本", example = "")
    private Integer version;

    @Schema(description = "项目id", example = "")
    private Long projectId;

    @Schema(description = "项目编码", example = "")
    @Size(max = 256, message = "项目编码长度不能超过256个字符")
    private String projectCode;

    @Schema(description = "责任人", example = "")
    @Size(max = 256, message = "责任人长度不能超过256个字符")
    private String personCharge;

    /**
     * Contact Number
     */
    @Schema(description = "联系电话", example = "")
    @Size(max = 256, message = "联系电话长度不能超过256个字符")
    private String contactNumber;

    @Schema(description = "节点坐标信息", example = "")
    private String locations;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "超时时间", example = "")
    private Long timeout;

    @Schema(description = "抽取量", example = "")
    private Long extractionCount;

    @Schema(description = "写入量", example = "")
    private Long writeCount;

    /**
     * @see DppEtlTaskDO#status
     */
    @Schema(description = "任务状态", example = "")
    @Size(max = 256, message = "任务状态长度不能超过256个字符")
    private String status;

    @Schema(description = "执行策略", example = "")
    private String executionType;

    @Schema(description = "DolphinScheduler的id", example = "")
    private Long dsId;

    @Schema(description = "备注", example = "")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;

    @Schema(description = "草稿任务配置信息", example = "")
    private String draftJson;

    @Schema(description = "执行方式 1:Cron表单式 2:手动执行", example = "")
    private String runMode;

    public void merge(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        this.setRunMode(dppEtlNewNodeSaveReqVO.getRunMode());
        this.setName(dppEtlNewNodeSaveReqVO.getName());
        this.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
        this.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        this.setCatCode(dppEtlNewNodeSaveReqVO.getCatCode());
        this.setCatId(dppEtlNewNodeSaveReqVO.getCatId());
        this.setRemark(dppEtlNewNodeSaveReqVO.getRemark());
        this.setDraftJson(dppEtlNewNodeSaveReqVO.getDraftJson());
        this.setExecutionType(dppEtlNewNodeSaveReqVO.getExecutionType());
    }

}
