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

package tech.qiantong.qdata.module.da.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;

@Schema(description = "数据源诊断 Request VO")
@Data
public class DaDatasourceDiagnosisReqVO {

    @Schema(description = "已保存数据源ID，与 connection 二选一")
    private Long datasourceId;

    @Schema(description = "未保存的连接配置，与 datasourceId 二选一")
    @Valid
    private DaDatasourceSaveReqVO connection;

    @Schema(description = "指定模式/架构名称")
    private String schemaName;

    @Schema(description = "指定读取权限检查表")
    private String tableName;

    @Schema(description = "HDFS/FTP目录，默认根目录", defaultValue = "/")
    private String resourcePath = "/";
}
