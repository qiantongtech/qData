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

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.ArrayList;
import java.util.List;

@Data
public class DmModelGenerateColumnsRespVO {
    /** 不含主键的默认字段列表，字段可直接并入逻辑表保存请求。 */
    private List<Column> columns = new ArrayList<>();
    /** 不影响预览返回的提醒，例如没有唯一匹配维度时提示用户手动选择。 */
    private List<String> warnings = new ArrayList<>();

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Column extends DmModelColumnSaveReqVO {
        /** 字段生成原因及来源，用于前端识别预览字段。 */
        private String generationType;
        private Long sourceEntityId;
        private Long sourceRelationId;
        /** 维度候选判定结果及候选数，MULTIPLE_MATCHES 时需用户选择。 */
        private String dimensionMatchStatus;
        private int dimensionCandidateCount;
    }
}
