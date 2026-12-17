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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/** 发布模型列表行。模型字段继承逻辑模型响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "发布模型列表响应")
public class DmModelReleaseRespVO extends DmModelRespVO {
    @Schema(description = "数仓分层ID")
    private Long dataLayerId;

    @Schema(description = "数仓分层名称")
    private String dataLayerName;

    @Schema(description = "最近一次发布记录ID")
    private Long materializedId;

    @Schema(description = "已成功发布的数据连接列表（兼容现有列表格式）")
    private String releaseDatabaseList;

    @Schema(description = "当前模型版本；发布记录未保存历史版本快照")
    private Long releaseVersion;

    @Schema(description = "最近发布时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date latestReleaseTime;

    @Schema(description = "发布目标数据库类型")
    private String targetDbType;

    @Schema(description = "发布目标数据连接ID")
    private Long targetDatasourceId;

    @Schema(description = "发布目标数据连接名称")
    private String targetDatasourceName;

    @Schema(description = "发布目标库名")
    private String targetDbName;

    @Schema(description = "发布人姓名")
    private String publisherName;

    @Schema(description = "发布人联系方式")
    private String publisherPhone;
}
