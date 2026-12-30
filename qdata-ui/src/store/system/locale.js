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

import zhCn from 'element-plus/es/locale/lang/zh-cn'
import en from 'element-plus/es/locale/lang/en'
import ja from 'element-plus/es/locale/lang/ja'

const LANG_KEY = 'qdata_lang'

export const DEFAULT_LANG = 'en-US'

const SUPPORTED_LANGS = ['zh-CN', 'en-US', 'ja-JP']

const elLocaleMap = {
  'zh-CN': zhCn,
  'en-US': en,
  'ja-JP': ja
}

export const getStoredLang = () => {
  const raw = localStorage.getItem(LANG_KEY)
  if (SUPPORTED_LANGS.includes(raw)) {
    return raw
  }

  for (const language of navigator.languages?.length ? navigator.languages : [navigator.language]) {
    const base = language?.toLowerCase().split('-')[0]
    const supported = SUPPORTED_LANGS.find(lang => lang.split('-')[0] === base)
    if (supported) {
      return supported
    }
  }
  return DEFAULT_LANG
}

const useLocaleStore = defineStore('locale', {
  state: () => {
    const lang = getStoredLang()
    return {
      currentLocale: {
        lang,
        elLocale: elLocaleMap[lang]
      },
      localeMap: [
        {
          lang: 'zh-CN',
          name: '简体中文'
        },
        {
          lang: 'en-US',
          name: 'English'
        },
        {
          lang: 'ja-JP',
          name: '日本語'
        }
      ]
    }
  },
  getters: {
    getCurrentLocale() {
      return this.currentLocale
    },
    getLocaleMap() {
      return this.localeMap
    }
  },
  actions: {
    setCurrentLocale(localeMap) {
      this.currentLocale.lang = localeMap?.lang
      this.currentLocale.elLocale = elLocaleMap[localeMap?.lang]
      if (localeMap?.lang) {
        localStorage.setItem(LANG_KEY, localeMap.lang)
        window.dispatchEvent(new CustomEvent('LangChange'))
      }
    }
  }
})

export default useLocaleStore

export const useLocaleStoreWithOut = () => {
  return useLocaleStore()
}
