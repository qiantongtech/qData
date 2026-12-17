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

package tech.qiantong.qdata.module.dpp.utils.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * <P>
 * 用途:节点检查失败数据
 * </p>
 *
 * @author: FXB
 * @create: 2026-07-08 11:32
 **/
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ComponentVerifyErrorData implements Serializable {
    private static final long serialVersionUID = 1027919481982705101L;

    /**
     * 组件枚举
     */
    private TaskComponentTypeEnum typeEnum;

    /**
     * 组件类型
     */
    private String componentType;

    /**
     * 组件名称
     */
    private String name;

    /**
     * 失败原因msg列表
     */
    private List<String> errorMsgList;

    public ComponentVerifyErrorData(TaskComponentTypeEnum typeEnum, String name) {
        this.typeEnum = typeEnum;
        this.componentType = typeEnum.getCode();
        this.name = name;
        this.errorMsgList = new ArrayList<>();
    }

    public void putErrorMsg(String msg) {
        if (this.errorMsgList == null) {
            this.errorMsgList = new ArrayList<>();
        }
        this.errorMsgList.add(msg);
    }

    public static boolean isError(ComponentVerifyErrorData componentVerifyErrorData) {
        return componentVerifyErrorData != null && componentVerifyErrorData.errorMsgList != null && componentVerifyErrorData.errorMsgList.size() > 0;
    }


}
