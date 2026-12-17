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

package tech.qiantong.qdata.module.da.controller.admin.term.vo;

import lombok.Data;

import javax.validation.groups.Default;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class DaTermCatSaveReqVO {
    public interface Create extends Default {}
    public interface Update extends Default {}

    @NotNull(groups = Update.class)
    private Long id;

    @NotBlank(groups = Create.class)
    @Size(max = 128)
    private String name;

    @NotNull(groups = Create.class)
    @Min(0)
    private Long parentId;

    @Min(0)
    private Integer sortOrder;

    private Boolean validFlag;

    @Size(max = 512)
    private String description;

    @Size(max = 512)
    private String remark;
}
