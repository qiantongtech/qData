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

package tech.qiantong.qdata.pay.domain;

import lombok.Data;

/**
 * Class represents the data for a refund request.
 * This class contains all the information needed to initiate a refund operation.
 *
 * @author qdata
 */
@Data
public class RefundRequest {

    /**
     * The order's unique identifier in the merchant's system.
     * Used to identify orders that require refunds.
     */
    private String orderId;

    /**
     * Refund amount, expressed in the smallest unit of currency (for example, RMB cents).
     * Normally the refund amount should not exceed the original payment amount.
     */
    private long amount;

    /**
     * Payment method, such as Alipay (ALIPAY) or WeChat Pay (WECHAT).
     * Used to specify which payment gateway to process refunds through.
     */
    private PaymentType paymentType;
}
