import { computed } from 'vue'
import { useI18n } from 'vue-i18n'

export const showroomEnabled = import.meta.env.VITE_APP_SHOWROOM === 'true' ||
  (import.meta.env.VITE_APP_SHOWROOM == null && window.location.hostname === 'demo.qdata.tech')

export function useShowroom() {
  const { locale } = useI18n()
  const links = computed(() => {
    const prefix = locale.value === 'en-US' ? '/en' : locale.value === 'ja-JP' ? '/ja' : ''
    const base = `https://docs.qdata.tech${prefix}`
    return {
      overview: `${base}/qData/`,
      manual: `${base}/qData/user/`,
      source: 'https://gitee.com/qiantongtech/qData',
      compare: `${base}/business/policy.html`,
      contact: `${base}/business/policy.html`
    }
  })
  return { links }
}
