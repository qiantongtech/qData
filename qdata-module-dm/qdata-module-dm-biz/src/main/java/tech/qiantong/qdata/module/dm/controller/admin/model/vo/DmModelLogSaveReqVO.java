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
 * 逻辑模型-日志 创建/修改 Request VO DM_MODEL_LOG
 *
 * @author FXB
 * @date 2026-10-12
 */
@Schema(description = "逻辑模型-日志 Response VO")
@Data
public class DmModelLogSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "模型ID", example = "")
    private Long modelId;

    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "模型编码", example = "")
    @Size(max = 512, message = "模型编码长度不能超过512个字符")
    private String modelName;

    @Schema(description = "模型名称", example = "")
    @Size(max = 512, message = "模型名称长度不能超过512个字符")
    private String modelComment;

    @Schema(description = "数据源id", example = "")
    private Long datasourceId;

    @Schema(description = "数据库类型", example = "")
    @Size(max = 512, message = "数据库类型长度不能超过512个字符")
    private String dbType;

    @Schema(description = "数据库名称", example = "")
    @Size(max = 512, message = "数据库名称长度不能超过512个字符")
    private String dbName;

    @Schema(description = "模式名;可空", example = "")
    @Size(max = 512, message = "模式名;可空长度不能超过512个字符")
    private String schemaName;

    @Schema(description = "表类型;DIM:维度逻辑表 DWD: 事实逻辑表 DWS:汇总逻辑表", example = "")
    @Size(max = 512, message = "表类型;DIM:维度逻辑表 DWD: 事实逻辑表 DWS:汇总逻辑表长度不能超过512个字符")
    private String tableType;

    @Schema(description = "来源系统ID", example = "")
    private Long sourceSystemId;

    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Schema(description = "所属主题域id", example = "")
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    @Size(max = 512, message = "所属主题域层级编码长度不能超过512个字符")
    private String themeDomainCode;

    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    @Size(max = 512, message = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type长度不能超过512个字符")
    private String entityType;

    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    @Size(max = 512, message = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type长度不能超过512个字符")
    private String objType;

    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    @Size(max = 512, message = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type长度不能超过512个字符")
    private String businessType;

    @Schema(description = "实体ID", example = "")
    private Long entityId;

    @Schema(description = "数据时效;1:天", example = "")
    @Size(max = 512, message = "数据时效;1:天长度不能超过512个字符")
    private String dataTimeliness;

    @Schema(description = "表名大小写;1：大写 2：小写；字典：dm_model_table_case", example = "")
    @Size(max = 512, message = "表名大小写;1：大写 2：小写；字典：dm_model_table_case长度不能超过512个字符")
    private String tableCase;

    @Schema(description = "联系人", example = "")
    @Size(max = 512, message = "联系人长度不能超过512个字符")
    private String contact;

    @Schema(description = "联系电话", example = "")
    @Size(max = 512, message = "联系电话长度不能超过512个字符")
    private String contactNumber;

    @Schema(description = "表命名规范，自动拼接后的表名", example = "")
    @Size(max = 512, message = "表命名规范，自动拼接后的表名长度不能超过512个字符")
    private String tableNameNotation;

    @Schema(description = "状态;0:未发布，1:已发布", example = "")
    @Size(max = 512, message = "状态;0:未发布，1:已发布长度不能超过512个字符")
    private String status;

    @Schema(description = "标准信息登记表id", example = "")
    private Long documentId;

    @Schema(description = "字段数量", example = "")
    private Long columnCount;

    @Schema(description = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type", example = "")
    @Size(max = 512, message = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type长度不能超过512个字符")
    private String updateType;

    @Schema(description = "变更说明", example = "")
    @Size(max = 512, message = "变更说明长度不能超过512个字符")
    private String updateMsg;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
