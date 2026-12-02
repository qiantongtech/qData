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
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * System Config Request VO object system_content
 *
 * @author qdata
 * @date 2024-12-31
 */
@Schema(description = "System Config Request VO")
@Data
public class SystemContentPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Integer id;
    @Schema(description = "System Name", example = "")
    private String sysName;

    @Schema(description = "Logo", example = "")
    private String logo;

    @Schema(description = "Carousel Image", example = "")
    private String carouselImage;

    @Schema(description = "Contact Number", example = "")
    private String contactNumber;

    @Schema(description = "Email", example = "")
    private String email;

    @Schema(description = "Copyright", example = "")
    private String copyright;

    @Schema(description = "Record Number", example = "")
    private String recordNumber;


    @Schema(description = "Status", example = "")
    private Integer status;

    @Schema(description = "Remark", example = "")
    private String remark;


}
