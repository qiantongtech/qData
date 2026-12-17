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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 术语管理 Request VO 对象 ATT_TAG
 *
 * @author qdata
 * @date 2025-07-11
 */
@Schema(description = "术语管理 Request VO")
@Data
public class DaTermPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
        private Long [] ids;

    @Schema(description = "名称", example = "")
    private String name;


    @Schema(description = "编号", example = "")
    private String code;

    @Schema(description = "租户id", example = "")
    private Long tenantId;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "类目编码", example = "")
    private String catCode;

   @Schema(description = "类目名称", example = "")
    private String catName;

    @Schema(description = "资产数量", example = "")
    private Long aeestCount;
    private Long aeestId;

    @Schema(description = "状态", example = "")
    private String status;

    @Schema(description = "扩展信息别名", example = "")
    private String alias;

    @Schema(description = "近义词", example = "")
    private String nearSynonyms;

    @Schema(description = "同义词", example = "")
    private String synonyms;




}
