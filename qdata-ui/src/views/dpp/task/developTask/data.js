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

import { i18n } from '@/plugins/vueI18n';

export const treeData = [
  {
    id: 12,
    label: "Doris",
    value: "Doris",
    type: "Doris",
    falg: true,
    children: [],
    icon: new URL('@/assets/images/common/dpp/icon-doris-one.svg', import.meta.url).href,
  },
  {
    id: 2,
    label: i18n.global.t('dpp.developTask.dm8'),
    value: "DM",
    type: "DM",
    falg: true,
    children: [],
    icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
  },
  {
    id: 3,
    label: i18n.global.t('dpp.developTask.oracle'),
    value: "Oracle",
    type: "ORACLE",
    falg: true,
    children: [],
    icon: new URL('@/assets/images/common/dpp/img-oracle-one.png', import.meta.url).href,
  },
  {
    id: 4,
    label: i18n.global.t('dpp.developTask.mysql'),
    value: "MySql",
    type: "MySql",
    falg: true,
    children: [],
    icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
  },
  {
    id: 5,
    label: i18n.global.t('dpp.developTask.kingbase'),
    value: "Kingbase",
    type: "KINGBASE",
    falg: true,
    children: [],
    icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
    elTagType: "info", // purple
  },
];
