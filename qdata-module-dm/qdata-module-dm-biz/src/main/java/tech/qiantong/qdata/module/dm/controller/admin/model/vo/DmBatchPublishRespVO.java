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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "批量发布模型结果")
public class DmBatchPublishRespVO {
    @Schema(description = "请求模型数")
    private int total;

    @Schema(description = "发布成功数")
    private int successCount;

    @Schema(description = "发布失败数")
    private int failCount;

    @Schema(description = "各模型的发布结果")
    private List<Item> items = new ArrayList<>();

    @Data
    @Schema(description = "单个模型的发布结果")
    public static class Item {
        private Long modelId;
        private Long materializedId;
        @Schema(description = "3成功，4失败")
        private String status;
        private String message;
    }
}
