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

import useDictStore from '@/store/system/dict'
import { getDicts } from '@/api/system/system/dict/data'
import { i18n } from '@/plugins/vueI18n'

function translateLabel(dictType, value, fallback) {
  const key = `dict.${dictType}.${value}`
  const translated = i18n.global.t(key)
  return translated !== key ? translated : fallback
}

function translateRemark(dictType, value, fallback) {
  const key = `dict.${dictType}.remark.${value}`
  const translated = i18n.global.t(key)
  return translated !== key ? translated : fallback
}

function mapAndTranslate(dictType, items) {
  return items.map(p => ({
    ...p,
    label: translateLabel(dictType, p.value, p.label),
    remark: translateRemark(dictType, p.value, p.label),
  }))
}

/**
 * Get dictionary data
 */
export function useDict(...args) {
  const res = ref({});
  return (() => {
    args.forEach((dictType, index) => {
      res.value[dictType] = [];
      const dicts = useDictStore().getDict(dictType);
      if (dicts) {
        res.value[dictType] = mapAndTranslate(dictType, dicts);
      } else {
        getDicts(dictType).then(resp => {
          const rawData = resp.data.map(p => ({ label: p.dictLabel, value: p.dictValue, elTagType: p.listClass, elTagClass: p.cssClass, remark: p.remark }))
          useDictStore().setDict(dictType, rawData);
          res.value[dictType] = mapAndTranslate(dictType, rawData);
        })
      }
    })
    return toRefs(res.value);
  })()
}
