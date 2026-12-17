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

package tech.qiantong.qdata.module.dm.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 物化模型记录 创建/修改 Request VO DM_MODEL_MATERIALIZED
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "物化模型记录 Response VO")
@Data
public class DmModelMaterializedSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "模型编码;表名", example = "")
    @NotBlank(message = "模型编码不能为空")
    @Size(max = 256, message = "模型编码长度不能超过256个字符")
    private String modelName;

    @Schema(description = "模型名称;表描述、名称", example = "")
    @NotBlank(message = "模型名称不能为空")
    @Size(max = 2000, message = "模型名称长度不能超过2000个字符")
    private String modelAlias;

    @Schema(description = "模型表id", example = "")
    @NotNull(message = "模型ID不能为空")
    private Long modelId;

    @Schema(description = "状态;1未创建，2创建中，3成功，4失败，5已存在。", example = "")
    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "[1-5]", message = "状态只能为1至5")
    private String status;

    @Schema(description = "执行日志信息", example = "")
    private String message;

    @Schema(description = "执行sql备份", example = "")
    private String sqlCommand;

    @Schema(description = "数据源id", example = "")
    @NotNull(message = "数据源ID不能为空")
    private Long datasourceId;

    @Schema(description = "数据源类型", example = "")
    @NotBlank(message = "数据源类型不能为空")
    @Size(max = 32, message = "数据源类型长度不能超过32个字符")
    private String datasourceType;

    @Schema(description = "数据源名称", example = "")
    @NotBlank(message = "数据源名称不能为空")
    @Size(max = 128, message = "数据源名称长度不能超过128个字符")
    private String datasourceName;

    @Schema(description = "资产表id", example = "")
    private Long assetId;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    @Schema(description = "发布模式 1：删除重建  2：增量发布", example = "")
    @Pattern(regexp = "[12]", message = "发布模式只能为1或2")
    private String releaseMode;


}
