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

package tech.qiantong.qdata.module.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * System Config Create/Update Request VO system_content
 *
 * @author qdata
 * @date 2024-12-31
 */
@Schema(description = "System Config Response VO")
@Data
public class SystemContentSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "System Name", example = "")
    @Size(max = 256, message = "System Name must not exceed 256 characters")
    private String sysName;

    @Schema(description = "loginLogo", example = "")
    @Size(max = 256, message = "loginLogo must not exceed 256 characters")
    private String loginLogo;

    @Schema(description = "logo", example = "")
    @Size(max = 256, message = "logo must not exceed 256 characters")
    private String logo;

    @Schema(description = "Carousel Image", example = "")
    @Size(max = 256, message = "Carousel Image must not exceed 256 characters")
    private String carouselImage;

    @Schema(description = "Contact Number", example = "")
    @Size(max = 256, message = "Contact Number must not exceed 256 characters")
    private String contactNumber;

    @Schema(description = "Email", example = "")
    @Size(max = 256, message = "Email must not exceed 256 characters")
    private String email;

    @Schema(description = "Copyright", example = "")
    @Size(max = 256, message = "Copyright must not exceed 256 characters")
    private String copyright;

    @Schema(description = "Record Number", example = "")
    @Size(max = 256, message = "Record Number must not exceed 256 characters")
    private String recordNumber;

    @Schema(description = "Status", example = "")
    private Integer status;

    @Schema(description = "Remark", example = "")
    @Size(max = 256, message = "Remark must not exceed 256 characters")
    private String remarks;


}
