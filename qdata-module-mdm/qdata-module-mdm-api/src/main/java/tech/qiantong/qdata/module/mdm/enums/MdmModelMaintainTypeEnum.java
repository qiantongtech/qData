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

package tech.qiantong.qdata.module.mdm.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 模型维护类型枚举
 * 对应字典: mdm_model_maintain_type
 *
 * @author qData
 */
@Getter
@AllArgsConstructor
public enum MdmModelMaintainTypeEnum {

    MANUAL("1", "手工维护"),
    EXCEL_IMPORT("2", "Excel导入"),
    API_COLLECT("3", "接口采集");

    /**
     * 类型值
     */
    private final String type;
    
    /**
     * 类型名称
     */
    private final String name;

    /**
     * 根据类型值获取枚举
     *
     * @param type 类型值
     * @return 枚举对象
     */
    public static MdmModelMaintainTypeEnum getByType(String type) {
        return Arrays.stream(values())
                .filter(e -> e.getType().equals(type))
                .findFirst()
                .orElse(null);
    }
}
