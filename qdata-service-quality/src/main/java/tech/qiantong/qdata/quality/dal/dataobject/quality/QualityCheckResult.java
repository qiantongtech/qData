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

package tech.qiantong.qdata.quality.dal.dataobject.quality;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityCheckResult {

    private String ruleId;         // Quality rule ID
    private String batch;          // Execution batch number (such as 20250715123001)
    private Integer errorCount;    // Number of abnormal records
    private Integer totalCount;    // Total number of records
    private String errorMessage;   // Error message (if there is an exception)

    public QualityCheckResult(String ruleId, String batch, String errorMessage) {
        this.ruleId = ruleId;
        this.batch = batch;
        this.errorMessage = errorMessage;
    }
    public QualityCheckResult(String ruleId, String batch, Integer errorCount,Integer totalCount) {
        this.ruleId = ruleId;
        this.batch = batch;
        this.errorCount = errorCount;
        this.totalCount = totalCount;
    }
}
