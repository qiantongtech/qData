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

import { inject } from 'vue'
import useUserStore from '@/store/system/user.js'
import { useDatasourceOptions as useSyncDatasourceOptions } from '../../../synchronizeTask/connectors/shared/useDatasourceOptions.js'

// 输入和输出共用向导的任务项目，独立使用连接器时跟随当前项目。
export function useDatasourceOptions(declaredTypes) {
  const project = inject('realtimeSyncProject', useUserStore())
  return useSyncDatasourceOptions(declaredTypes, project)
}
