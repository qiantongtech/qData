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

package tech.qiantong.qdata.quartz.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.common.annotation.Excel;

/**
 Quartz business scheduling task table: quartz_job. * <p>
 The field definitions are consistent with {@link SysJob} to facilitate the reuse of the existing Quartz scheduling execution chain. *
 * @author qdata
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class QuartzJob extends SysJob {
    private static final long serialVersionUID = 1L;
    /**
     * Execution strategies (PARALLEL, SERIAL_WAIT, SERIAL_DISCARD, SERIAL_PRIORITY)
     */
    @Excel(name = "执行策略")
    private String executionType;
}
