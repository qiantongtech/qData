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

package tech.qiantong.qdata.mybatis.core.query;

import org.apache.commons.lang3.StringUtils;

public final class BizDataScopeQueryHelper {

    private static final String SCOPE_SELF = "SELF";
    private static final String SCOPE_DEPT = "DEPT";

    private BizDataScopeQueryHelper() {
    }

    public static boolean useSelfScopeWithUnassigned(String bizScopeMode, Boolean bizScopeIncludeUnassigned, Long userId) {
        return Boolean.TRUE.equals(bizScopeIncludeUnassigned)
                && StringUtils.equalsIgnoreCase(SCOPE_SELF, bizScopeMode)
                && userId != null;
    }

    public static boolean useDeptScopeWithUnassigned(String bizScopeMode, Boolean bizScopeIncludeUnassigned, Long deptId) {
        return Boolean.TRUE.equals(bizScopeIncludeUnassigned)
                && StringUtils.equalsIgnoreCase(SCOPE_DEPT, bizScopeMode)
                && deptId != null;
    }
}
