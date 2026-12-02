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

package tech.qiantong.qdata.module.mc.controller.admin.task.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import tech.qiantong.qdata.module.mc.controller.admin.metadata.vo.McColumnSaveReqVO;

import java.util.List;

@Data
@AllArgsConstructor
public class TableProcessResult {
    private Long addCount;
    private Long delCount;
    private Long updateCount;

    private Long totalCount;
    private Long successCount;
    private List<Long> updateTableIds;
    private List<McColumnSaveReqVO> mcColumnReqList;

    public TableProcessResult(Long addCount, Long updateCount, Long successCount) {
        this.addCount = addCount;
        this.updateCount = updateCount;
        this.successCount = successCount;
    }

    public TableProcessResult(Long addCount, Long updateCount, Long successCount, List<McColumnSaveReqVO> columnReqDTOS) {

        this.addCount = addCount;
        this.updateCount = updateCount;
        this.successCount = successCount;
        this.mcColumnReqList = columnReqDTOS;
    }

    public TableProcessResult(Long addCount, Long delCount, Long updateCount, Long totalCount, Long successCount, List<Long> updateTableIds) {

        this.addCount = addCount;
        this.updateCount = updateCount;
        this.delCount = delCount;
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.updateTableIds = updateTableIds;
    }
}
