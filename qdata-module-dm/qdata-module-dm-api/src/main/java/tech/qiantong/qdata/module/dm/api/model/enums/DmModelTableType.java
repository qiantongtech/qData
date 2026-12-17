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
 * 逻辑模型表类型。
 */
public enum DmModelTableType {

    DIM("DIM", "维度逻辑表", "公共维度层"),
    DWD("DWD", "事实逻辑表", "明细数据层"),
    DWS("DWS", "汇总逻辑表", "汇总数据层");

    private final String code;
    private final String description;

    /** 建模概览中的分层名称，与逻辑表名称分别维护。 */
    private final String layerName;

    DmModelTableType(String code, String description, String layerName) {
        this.code = code;
        this.description = description;
        this.layerName = layerName;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
    public String getLayerName() {
        return layerName;
    }

    public static DmModelTableType getByCode(String code) {
        for (DmModelTableType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
