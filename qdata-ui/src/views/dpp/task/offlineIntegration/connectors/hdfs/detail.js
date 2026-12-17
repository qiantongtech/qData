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

import {definitions,visible} from './adapter.js'
import {advancedGroup,SOURCE_ADVANCED_TIP,endpointTypeAndSourceItems} from '../shared/detailGroups.js'
function groups(side){return [...new Set(definitions[side].filter(i=>i.group!=='扩展参数').map(i=>i.group))].map(title=>({title,items:[...(title.includes('数据源')||title==='目标库配置'?endpointTypeAndSourceItems(side):[]),...definitions[side].filter(i=>i.group===title).map(i=>({label:i.label,get:ctx=>{const value=ctx.config[i.key];return typeof value==='object'?JSON.stringify(value):typeof value==='boolean'?(value?'开启':'关闭'):value},show:ctx=>visible(i,ctx.config,side)}))]})).concat(advancedGroup(side==='source'?SOURCE_ADVANCED_TIP:undefined))}
export default {source:groups('source'),sink:groups('sink')}