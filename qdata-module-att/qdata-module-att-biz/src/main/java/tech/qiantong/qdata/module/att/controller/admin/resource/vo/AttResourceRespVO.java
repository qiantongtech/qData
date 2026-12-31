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

package tech.qiantong.qdata.module.att.controller.admin.resource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "资源响应")
public class AttResourceRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "资源名称")
    private String name;

    @Schema(description = "用途")
    private String usageType;

    @Schema(description = "引擎")
    private String engineType;

    @Schema(description = "范围")
    private String scope;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "项目编码")
    private String projectCode;

    @Schema(description = "当前版本ID")
    private Long currentVersionId;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "是否启用")
    private Boolean validFlag;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    private String resourceType;

    private Long ownerId;

    @Schema(description = "当前版本在调度资源中心的存储路径")
    private String referencePath;
    private String ownerName;
    private String ownerPhone;
    private String creatorName;
    private String creatorPhone;
    private Long creatorId;
    private String createBy;
    private Integer versionNo;
    private String fileName;
    private Long fileSize;
    private String fileType;

    private String fileSource;
    private Integer offlineCount;
    private Integer realtimeCount;
    private Integer referenceCount;
    private boolean writable;
}
