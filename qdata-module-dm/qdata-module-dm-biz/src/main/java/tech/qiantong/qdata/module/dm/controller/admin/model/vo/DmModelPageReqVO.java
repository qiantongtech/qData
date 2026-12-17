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
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 逻辑模型 Request VO 对象 DM_MODEL
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "逻辑模型 Request VO")
@Data
public class DmModelPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "模型编码", example = "")
    private String modelName;

    @Schema(description = "模型名称", example = "")
    private String modelComment;

    @Schema(description = "发布模型列表状态：1未发布、2创建中、3成功、4失败")
    private String releaseStatus;

    @Schema(description = "数仓分层ID")
    private Long dataLayerId;

    @Schema(description = "模型树中的数仓分层类型，支持逗号分隔")
    private String treeTableType;

    @Schema(description = "数据源id", example = "")
    private Long datasourceId;

    @Schema(description = "数据库类型", example = "")
    private String dbType;

    @Schema(description = "数据库名称", example = "")
    private String dbName;

    @Schema(description = "模式名;可空", example = "")
    private String schemaName;

    @Schema(description = "表类型;DIM:维度逻辑表 DWD: 事实逻辑表 DWS:汇总逻辑表", example = "")
    private String tableType;

    @Schema(description = "来源系统ID", example = "")
    private Long sourceSystemId;

    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Schema(description = "所属主题域id", example = "")
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    private String entityType;

    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    private String objType;

    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    private String businessType;

    @Schema(description = "实体ID", example = "")
    private Long entityId;

    @Schema(description = "数据时效;1:天（T+1）2：小时（T+h） 3：分钟（T+h）；字典：dm_model_data_timeliness", example = "")
    private String dataTimeliness;

    @Schema(description = "表名大小写;1：大写 2：小写；字典：dm_model_table_case", example = "")
    private String tableCase;

    @Schema(description = "联系人", example = "")
    private String contact;

    @Schema(description = "联系电话", example = "")
    private String contactNumber;

    @Schema(description = "表命名规范，自动拼接后的表名", example = "")
    private String tableNameNotation;

    @Schema(description = "状态;0:未发布，1:已发布", example = "")
    private String status;



    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "标准信息登记表id", example = "")
    private Long documentId;

    @Schema(description = "检索关键词", example = "")
    private String keywords;

    /**
     * 数据元ID，用于数据元详情页反查关联的逻辑模型。
     * 匹配 DM_MODEL_COLUMN.DATA_ELEM_ID 字段。
     */
    @Schema(description = "数据元ID，按引用该数据元的模型过滤", example = "")
    private Long dataElemId;

    /**
     * 代码表（数据元代码）ID，用于代码表详情页反查关联的逻辑模型。
     * 匹配 DM_MODEL_COLUMN.DATA_ELEM_CODE_ID 字段。
     */
    @Schema(description = "代码表ID，按引用该代码表的模型过滤", example = "")
    private Long codeTableId;
}
