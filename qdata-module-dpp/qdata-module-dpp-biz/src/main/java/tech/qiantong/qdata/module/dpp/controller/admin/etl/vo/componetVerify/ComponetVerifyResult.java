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

package tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.Assert;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.exception.enums.GlobalErrorCodeConstants;

import java.io.Serializable;
import java.util.Objects;

/**
 * <P>
 * 用途:组件检查结果
 * </p>
 *
 * @author: FXB
 * @create: 2026-07-08 15:29
 **/
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ComponetVerifyResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    private Boolean result;

    private String msg;

    private T data;

    public static <T> ComponetVerifyResult<T> error(String message, T data) {
        ComponetVerifyResult<T> componetVerifyResult = new ComponetVerifyResult<T>();
        componetVerifyResult.result = false;
        componetVerifyResult.msg = message;
        componetVerifyResult.data = data;
        return componetVerifyResult;
    }

    public static <T> ComponetVerifyResult<T> error(String message) {
        return error(message, null);
    }

    public static <T> ComponetVerifyResult<T> error() {
        return error("检查失败", null);
    }

    public static <T> ComponetVerifyResult<T> success(String message, T data) {
        ComponetVerifyResult<T> componetVerifyResult = new ComponetVerifyResult<T>();
        componetVerifyResult.result = true;
        componetVerifyResult.msg = message;
        componetVerifyResult.data = data;
        return componetVerifyResult;
    }

    public static <T> ComponetVerifyResult<T> success(String message) {
        return success(message, null);
    }

    public static <T> ComponetVerifyResult<T> success() {
        return success("检查成功！", null);
    }


}
