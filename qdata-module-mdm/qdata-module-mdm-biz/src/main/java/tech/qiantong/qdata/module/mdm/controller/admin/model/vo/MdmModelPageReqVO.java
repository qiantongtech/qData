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

package tech.qiantong.qdata.module.mdm.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 实体模型 Request VO 对象 MDM_MODEL
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "实体模型 Request VO")
@Data
public class MdmModelPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;
    @Schema(description = "类目id", example = "")
    private Long catId;

    @Schema(description = "类目编码", example = "")
    private String catCode;

    @Schema(description = "名称", example = "")
    private String name;

    @Schema(description = "编码", example = "")
    private String code;

    @Schema(description = "状态;1:草稿 2:已停用 9:已发布;字典：mdm_model_status", example = "")
    private String status;

    @Schema(description = "数据源id", example = "")
    private Long datasourceId;

    @Schema(description = "数据库名", example = "")
    private String dbName;

    @Schema(description = "模式名;可空", example = "")
    private String schemaName;

    @Schema(description = "表名称", example = "")
    private String tableName;

    @Schema(description = "表注释/表描述", example = "")
    private String tableComment;

    @Schema(description = "数据量", example = "")
    private Long dataCount;

    @Schema(description = "字段量", example = "")
    private Long fieldCount;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;


    @Schema(description = "描述", example = "")
    private String description;


}
