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

import java.util.List;

/**
 * Encapsulates the parameters of Alipay callback notification
 */
@Data
@AllArgsConstructor
public class AlipayNotification extends Notification{

    /** Transaction creation time */
    private String gmtCreate;

    /** Encoding format */
    private String charset;

    /** Transaction payment time */
    private String gmtPayment;

    /** Notification sending time */
    private String notifyTime;

    /** Product title */
    private String subject;

    /** Signature */
    private String sign;

    /** Buyer’s Alipay user number */
    private String buyerId;

    /** Invoicing amount */
    private String invoiceAmount;

    /** Interface version */
    private String version;

    /** Notification verification ID */
    private String notifyId;

    /** Payment channel information */
    private List<FundBill> fundBillList;

    /** Notification type */
    private String notifyType;

    /** Merchant order number */
    private String outTradeNo;

    /** Order amount */
    private String totalAmount;

    /** Transaction status */
    private String tradeStatus;

    /** Alipay transaction number */
    private String tradeNo;

    /** AppId of the authorizer */
    private String authAppId;

    /** Actual amount received */
    private String receiptAmount;

    /** Amount of Jifenbao */
    private String pointAmount;

    /** Payment amount */
    private String buyerPayAmount;

    /** The application ID assigned to the developer by Alipay */
    private String appId;

    /** Signature type */
    private String signType;

    /** Seller’s Alipay user number */
    private String sellerId;

    public static class FundBill {
        /** Payment amount */
        private String amount;

        /** Payment channel */
        private String fundChannel;

        // Constructors, Getters and Setters

        public FundBill(String amount, String fundChannel) {
            this.amount = amount;
            this.fundChannel = fundChannel;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getFundChannel() {
            return fundChannel;
        }

        public void setFundChannel(String fundChannel) {
            this.fundChannel = fundChannel;
        }
    }
}
