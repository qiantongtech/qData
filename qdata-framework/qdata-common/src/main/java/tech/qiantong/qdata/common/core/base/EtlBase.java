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

package tech.qiantong.qdata.common.core.base;


import com.alibaba.fastjson2.JSONObject;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2025-10-11 13:50
 **/
public interface EtlBase {

    /**
     * 执行Java脚本。
     *
     * @param data 上游数据
     * @param logParams 日志参数
     * @return "1"表示成功，"0"表示失败
     */
    String execute(JSONObject data, Object logParams) throws Exception;

    /**
     * 输出Java脚本运行日志，实际日志由qdata-etl中的LogUtils处理。
     *
     * @param logParams 日志参数
     * @param message 日志内容
     */
    default void writeLog(Object logParams, Object message) throws Exception {
        if (logParams == null) {
            return;
        }
        Class<?> logUtilsClass = Class.forName("tech.qiantong.qdata.utils.LogUtils");
        logUtilsClass.getMethod("writeLog", Object.class, Object.class)
                .invoke(null, logParams, message);
    }
}
