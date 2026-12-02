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

package tech.qiantong.qdata.pay.service;

import tech.qiantong.qdata.pay.domain.*;

/**
 * Defines the core business operations of the payment module.
 * This interface includes methods for initiating payment, refunding, querying payment status, and handling payment callbacks.
 * @author qdata
 */
public interface PaymentService {

    /**
     * Initiate a payment request.
     * @param request contains details of the payment request
     * @return returns payment response information
     */
    PaymentResponse pay(PaymentRequest request);

    /**
     * Initiate a refund request.
     * @param request Contains details of the refund request
     * @return returns refund response information
     */
    RefundResponse refund(RefundRequest request);

    /**
     * Check payment status.
     * @param paymentId unique identifier of the payment order
     * @return Returns payment status response information
     */
    PaymentStatusResponse queryStatus(String paymentId);
}
