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
@Schema(description = "资源版本响应")
public class AttResourceVersionRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "资源ID")
    private Long resourceId;

    @Schema(description = "版本号")
    private Integer versionNo;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "存储路径")
    private String storagePath;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "SHA-256 摘要")
    private String sha256;

    @Schema(description = "主类名")
    private String mainClass;

    @Schema(description = "版本状态")
    private String status;

    @Schema(description = "版本说明")
    private String changeNote;

    @Schema(description = "是否启用")
    private Boolean validFlag;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    private String fileType;

    private String fileSource;

    private Long creatorId;
    private String createBy;
    private String operatorName;

    private String operatorPhone;
}
