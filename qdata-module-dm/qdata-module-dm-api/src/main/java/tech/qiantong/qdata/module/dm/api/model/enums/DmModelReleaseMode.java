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

package tech.qiantong.qdata.module.dm.api.model.enums;


/**
 * <P>
 * 用途:逻辑模型发布模式
 * </p>
 *
 * @author: FXB
 * @create: 2026-04-26 15:39
 **/
public enum DmModelReleaseMode {

    DELETE_REBUILD("1", "删除重建"),
    INCREMENT_RELEASE("2", "增量发布");
    private String code;
    private String desc;

    DmModelReleaseMode(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取枚举的方法
     *
     * @param code
     * @return
     */
    public static DmModelReleaseMode getByCode(String code) {
        for (DmModelReleaseMode value : DmModelReleaseMode.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
