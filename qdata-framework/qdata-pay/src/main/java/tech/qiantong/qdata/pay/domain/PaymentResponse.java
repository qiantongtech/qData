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

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Class represents the response data for a payment request.
 * This class contains the result information returned by the payment gateway.
 *
 * @author qdata
 */
@Data
@AllArgsConstructor
public class PaymentResponse {

    /**
     * Payment status, indicating whether the payment was successful or failed.
     * For example, "SUCCESS" indicates success and "FAILED" indicates failure.
     */
    private String status;

    /**
     * Payment jump link, users can complete payment through this link.
     * This link is particularly important for payment methods that require users to jump (such as PC web payment).
     */
    private String paymentUrl;

    /**
     * The order's unique identifier in the merchant's system.
     * Used to identify the order for which this payment response is directed.
     */
    private String orderId;

}
