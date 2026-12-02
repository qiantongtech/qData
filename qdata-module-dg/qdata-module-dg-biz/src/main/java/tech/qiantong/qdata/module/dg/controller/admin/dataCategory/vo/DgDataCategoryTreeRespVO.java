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

package tech.qiantong.qdata.module.dg.controller.admin.dataCategory.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * Data Category Response VO - DG_DATA_CATEGORY
 *
 * @author qdata
 * @date 2026-04-07
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据分类 Response selectTree VO")
@Data
public class DgDataCategoryTreeRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "父id，只有类目有")
    private Long parentId;

    @Schema(description = "类目编码，只有类目有")
    private String catCode;

    @Schema(description = "类型 1:类目 2:分类")
    private String type;

    @Schema(description = "名称")
    private String name;

    /**
     * Desensitization Config (0:No 1:Yes)
     */
    @Schema(description = "脱敏配置（0:否 1:是）", example = "")
    private String desensitizationRulesFlag;

    @Schema(description = "子")
    private List<DgDataCategoryTreeRespVO> children;
}
