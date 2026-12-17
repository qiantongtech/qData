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

import javax.validation.constraints.Size;

/**
 * 逻辑模型-属性信息维度逻辑模型关联关系 创建/修改 Request VO DM_MODEL_COLUMN_LOGIC_MODEL_REL
 *
 * @author FXB
 * @date 2026-10-12
 */
@Schema(description = "逻辑模型-属性信息维度逻辑模型关联关系 Response VO")
@Data
public class DmModelColumnLogicModelRelSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "字段ID", example = "")
    private Long columnId;

    @Schema(description = "逻辑模型表ID", example = "")
    private Long modelId;

    @Schema(description = "维度逻辑模型ID", example = "")
    @Size(max = 512, message = "维度逻辑模型ID长度不能超过512个字符")
    private String logicModelId;

    @Schema(description = "维度角色名称", example = "")
    @Size(max = 512, message = "维度角色名称长度不能超过512个字符")
    private String logicModelName;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


    /** 维度逻辑表所属的业务对象，用于后端校验维度表与实体的归属关系。 */
    @Schema(description = "字段设计中选择的关联业务对象ID")
    private Long dimEntityId;
    /** 用户选择的维度逻辑表 ID。 */
    @Schema(description = "字段设计中选择的维度逻辑表ID")
    private Long dimModelId;
    private String dimensionName;
    private String entityName;
    /** 维度角色用于区分同一维度表在字段上的不同业务含义。 */
    @Size(max = 512)
    private String dimensionRole;
}
