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

import { createApp } from 'vue'

import Cookies from 'js-cookie'

import ElementPlus from 'element-plus'
import AniviaComponents from 'anivia-components'

import 'anivia-components/style.css'
import 'element-plus/dist/index.css'

// Initialize multiple languages
import { setupI18n, i18n } from '@/plugins/vueI18n'
import { useLocaleStoreWithOut } from '@/store/system/locale'

import '@/styles/index.scss' // global css
import '@/styles/common/anivia.scss' // Custom style css
import '@/assets/common/icons/iconfont/iconfont.css' // iconfont css

import App from './App'
import store from './store'
import router from './router'
import directive from './directive' // directive

// Registration instructions
import plugins from './plugins' // plugins
import { download, download2 } from '@/utils/request'
// Introducing a custom event bus
import bus from '@/utils/bus';

// svg icon
import 'virtual:svg-icons-register'

import QtSvgIcon from '@/components/QtSvgIcon'
import elementIcons from '@/components/QtSvgIcon/svgicon'

import './permission' // permission control

import { useDict } from '@/utils/dict'
import { parseTime, resetForm, addDateRange, handleTree, selectDictLabel, selectDictLabels, getFormatValue, formatNewlines, formatVersion, downloadContent } from '@/utils/anivia.js'
import { formatPersonContact } from '@/utils/index.js'

// Pagination component
import QtPagination from '@/components/QtPagination'
// Custom form tool component
import QtTableToolbar from '@/components/QtTableToolbar'
// Custom table tool component style 2
import QtSearchToggle from '@/components/QtSearchToggle/index.vue'
// Rich text component
import QtRichTextEditor from "@/components/QtRichTextEditor"
// File upload component
import QtFileDragUpload from "@/components/QtFileDragUpload"
// File upload button component
import QtFileUploadButton from "@/components/QtFileUploadButton"
// Prompt component
import QtGuideTip from "@/components/QtGuideTip"
// Pure-text prompt panel component
import QtGuideTipPanel from "@/components/QtGuideTip/GuideTipPanel.vue"
// Image upload component
import QtImageUpload from "@/components/QtImageUpload"
// Image preview component
import QtImagePreview from "@/components/QtImagePreview"
// 通用详情页头部组件
import QtDetailInfo from "@/components/QtDetailInfo"
// 通用描述信息组件（el-descriptions 封装）
import QtDescriptionsInfo from "@/components/QtDescriptionsInfo"
// Custom tree selection component
import QtTree from '@/components/QtTree'
// Custom tree selection component
import QtTreeSelect from '@/components/QtTreeSelect'
// dictionary tag component
import QtDictTag from '@/components/QtDictTag'
// 单元格标签自适应折叠组件（关联维度等标签列）
import QtCollapseTagList from '@/components/QtCollapseTagList'
import '@/assets/common/icons/iconfont/font_new/iconfont.css' // iconfont css
// Universal detail page header component
import QtDetailHeader from "@/components/QtDetailHeader"
// Universal description information component (el-descriptions package)
import QtDescriptions from "@/components/QtDescriptions"

import QtSearchBar from '@/components/QtSearchBar/index.vue';
import QtWrap from '@/components/QtWrap/index.vue';
import QtTable from '@/components/QtTable/index.vue';
import QtTabPane from '@/components/QtTabPane/index.vue';
import QtFormItem from '@/components/QtFormItem/index.vue';
import QtTagGroup from '@/components/QtTagGroup/index.vue';
import QtSelect from '@/components/QtSelect/index.vue';
import QtSteps from '@/components/QtSteps/index.vue';
import { installFilePreview } from '@/utils/filePreview.js';

const app = createApp(App)

// Initialize multilingual (must be done before using store / element-plus)
const setupAll = async () => {
  app.use(store)
  await setupI18n(app)

  app.use(AniviaComponents)

  // Global method mounting
  app.config.globalProperties.labelPosition = i18n.global.locale.value === 'zh-CN' ? 'right' : 'top';
  app.config.globalProperties.useDict = useDict
  app.config.globalProperties.download = download
  app.config.globalProperties.download2 = download2
  app.config.globalProperties.parseTime = parseTime
  app.config.globalProperties.resetForm = resetForm
  app.config.globalProperties.handleTree = handleTree
  app.config.globalProperties.addDateRange = addDateRange
  app.config.globalProperties.selectDictLabel = selectDictLabel
  app.config.globalProperties.selectDictLabels = selectDictLabels
  app.config.globalProperties.getFormatValue = getFormatValue
  app.config.globalProperties.downloadContent = downloadContent
  app.config.globalProperties.formatVersion = formatVersion
  app.config.globalProperties.formatPersonContact = formatPersonContact
  // Mount event bus to global properties
  app.config.globalProperties.$bus = bus

  // Global component mounting
  app.component('QtSelect', QtSelect)
  app.component('QtTagGroup', QtTagGroup)
  app.component('QtDictTag', QtDictTag)
  app.component('QtCollapseTagList', QtCollapseTagList)
  app.component('QtPagination', QtPagination)
  app.component('QtTree', QtTree)
  app.component('QtTreeSelect', QtTreeSelect)
  app.component('QtFileDragUpload', QtFileDragUpload)
  app.component('QtFileUploadButton', QtFileUploadButton)
  app.component('QtGuideTip', QtGuideTip)
  app.component('QtGuideTipPanel', QtGuideTipPanel)
  app.component('QtImageUpload', QtImageUpload)
  app.component('QtImagePreview', QtImagePreview)
  app.component('QtTableToolbar', QtTableToolbar)
  app.component('QtSearchToggle', QtSearchToggle)
  app.component('QtRichTextEditor', QtRichTextEditor)
  app.component('QtSearchBar', QtSearchBar)
  app.component('QtWrap', QtWrap)
  app.component('QtTable', QtTable)
  app.component('QtTabPane', QtTabPane)
  app.component('QtFormItem', QtFormItem)
  app.component('QtDetailHeader', QtDetailHeader)
  app.component('QtDescriptions', QtDescriptions)
  app.component('QtDetailInfo', QtDetailInfo)
  app.component('QtDescriptionsInfo', QtDescriptionsInfo)
  app.component('QtSteps', QtSteps)

  app.use(router)
  app.use(plugins)
  app.use(elementIcons)
  app.component('QtSvgIcon', QtSvgIcon)

  directive(app)

  // Use element-plus and set the global size to follow the current language
  const localeStore = useLocaleStoreWithOut()
  app.use(ElementPlus, {
    locale: localeStore.getCurrentLocale.elLocale,
    // Support large, default, small
    size: Cookies.get('size') || 'default'
  })

  installFilePreview(app)

  app.mount('#app')
}

setupAll()
