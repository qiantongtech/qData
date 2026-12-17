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

import useLocaleStore from '@/store/system/locale'

const modules = import.meta.glob(
  '@/assets/modules/sys/images/locales/**/*.{png,jpg,jpeg,svg,webp,gif}',
  { eager: true, import: 'default' }
)

const findBySuffix = (suffix) => {
  for (const [key, url] of Object.entries(modules)) {
    if (key.endsWith(suffix)) return url
  }
  return ''
}

export function useLocaleImage() {
  const localeStore = useLocaleStore()

  const getImage = (path) => {
    const lang = localeStore.getCurrentLocale.lang
    return findBySuffix(`/${lang}/${path}`) || findBySuffix(`/zh-CN/${path}`) || ''
  }

  return { getImage }
}
