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

import { useI18n } from 'vue-i18n';

function useDefaultLang() {
    const i18n = useI18n();

    const interpolate = (str, params) => {
        if (!params || !str) return str;
        return str.replace(/\{(\w+)\}/g, (match, key) => {
            return params[key] !== undefined ? params[key] : match;
        });
    };

    const td = (key, def, params) => {
        // Use try-catch to ensure that no error is reported even if i18n is not initialized correctly
        try {
            // Use te() to check whether key exists, and return the default value if it does not exist
            const result = i18n.te(key) ? i18n.t(key, params) : def;
            return result;
        } catch (e) {
            return interpolate(def, params);
        }
    };

    return {
        ...i18n,
        td
    };
}

export default useDefaultLang;
