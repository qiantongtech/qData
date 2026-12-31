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

import { createI18n } from 'vue-i18n'

import { DEFAULT_LANG, useLocaleStoreWithOut } from '@/store/system/locale'
import { setHtmlPageLang } from './helper'

export let i18n

const createI18nOptions = async () => {
  const localeStore = useLocaleStoreWithOut()
  const locale = localeStore.getCurrentLocale
  const localeMap = localeStore.getLocaleMap
  const languages = [...new Set([locale.lang, DEFAULT_LANG])]
  const messages = Object.fromEntries(await Promise.all(languages.map(async lang => {
    const bundle = await import(`../../locales/${lang}/index.js`)
    return [lang, bundle.default ?? {}]
  })))

  setHtmlPageLang(locale.lang)

  return {
    legacy: false,
    locale: locale.lang,
    fallbackLocale: DEFAULT_LANG,
    messages,
    availableLocales: localeMap.map((v) => v.lang),
    sync: true,
    silentTranslationWarn: true,
    missingWarn: false,
    silentFallbackWarn: true
  }
}

export const setupI18n = async (app) => {
  const options = await createI18nOptions()
  i18n = createI18n(options)
  app.use(i18n)
}
