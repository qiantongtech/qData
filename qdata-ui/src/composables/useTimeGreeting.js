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

import { computed } from 'vue'

import { useI18n } from 'vue-i18n'

const GREETING_CONFIG = [
  { hour: 6, key: 'greetingLateNight', msgKey: 'greetingLateNightMsg' },
  { hour: 9, key: 'greetingMorning', msgKey: 'greetingMorningMsg' },
  { hour: 12, key: 'greetingForenoon', msgKey: 'greetingForenoonMsg' },
  { hour: 14, key: 'greetingNoon', msgKey: 'greetingNoonMsg' },
  { hour: 18, key: 'greetingAfternoon', msgKey: 'greetingAfternoonMsg' },
  { hour: 22, key: 'greetingEvening', msgKey: 'greetingEveningMsg' }
]

export function useTimeGreeting() {
  const { t } = useI18n();
  const now = new Date()
  const currentHour = now.getHours()

  const matched = computed(() => {
    for (const config of GREETING_CONFIG) {
      if (currentHour < config.hour) {
        return config
      }
    }
    return GREETING_CONFIG[GREETING_CONFIG.length - 1] // Default
  })

  return {
    timeGreeting: matched,
    greeting: t(`login.greeting.${matched.value.key}`),
    message: t(`login.greeting.${matched.value.msgKey}`)
  }
}
