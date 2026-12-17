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

package tech.qiantong.qdata.module.dm.api.recentActivity.enums;

import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType;

/** 最近动态业务类型，统一维护入库编码和动态描述中的类型名称。 */
public enum DmRecentActivityBizType {
    DIM("2", DmModelTableType.DIM),
    DWD("3", DmModelTableType.DWD),
    DWS("4", DmModelTableType.DWS),
    ATOMIC("6", "原子指标", null),
    DERIVED("7", "派生指标", null),
    BIZ_CONDITION("8", "业务限定", null),
    MODEL_RELEASE("9", "逻辑模型发布", null);

    private final String code;
    private final String description;
    private final DmModelTableType modelTableType;

    DmRecentActivityBizType(String code, DmModelTableType modelTableType) {
        this(code, modelTableType.getDescription(), modelTableType);
    }

    DmRecentActivityBizType(String code, String description, DmModelTableType modelTableType) {
        this.code = code;
        this.description = description;
        this.modelTableType = modelTableType;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /** 根据模型表类型确定动态归属，不在业务实现中散落类型编码。 */
    public static DmRecentActivityBizType fromModelTableType(String tableType) {
        for (DmRecentActivityBizType type : values()) {
            if (type.modelTableType != null && type.modelTableType.getCode().equalsIgnoreCase(tableType)) {
                return type;
            }
        }
        throw new ServiceException("无法记录最近动态，未知逻辑模型表类型：" + tableType);
    }
}
