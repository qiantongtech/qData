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

package tech.qiantong.qdata.config;

import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Locale;

public class HeaderLocaleResolver implements LocaleResolver
{
    private static final String LOCALE_SESSION_ATTRIBUTE = "QDATA_LOCALE";

    @Override
    public Locale resolveLocale(HttpServletRequest request)
    {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(LOCALE_SESSION_ATTRIBUTE) instanceof Locale)
        {
            Locale locale = supportedLocale((Locale) session.getAttribute(LOCALE_SESSION_ATTRIBUTE));
            if (locale != null)
            {
                return locale;
            }
        }

        String acceptLanguage = request.getHeader("Accept-Language");
        if (acceptLanguage != null && !acceptLanguage.trim().isEmpty())
        {
            try
            {
                for (Locale.LanguageRange range : Locale.LanguageRange.parse(acceptLanguage.replace('_', '-')))
                {
                    Locale locale = supportedLocale(Locale.forLanguageTag(range.getRange()));
                    if (range.getWeight() > 0 && locale != null)
                    {
                        return locale;
                    }
                }
            }
            catch (IllegalArgumentException ignored)
            {
                // Malformed language headers use the default.
            }
        }
        return Locale.US;
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale)
    {
        request.getSession().setAttribute(LOCALE_SESSION_ATTRIBUTE, supportedLocale(locale));
    }

    private static Locale supportedLocale(Locale locale)
    {
        if (locale == null)
        {
            return null;
        }
        switch (locale.getLanguage())
        {
            case "zh": return Locale.SIMPLIFIED_CHINESE;
            case "en": return Locale.US;
            case "ja": return Locale.JAPAN;
            default: return null;
        }
    }
}
