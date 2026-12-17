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

package tech.qiantong.qdata.module.dm.dal.dataobject.modeling;

import lombok.Data;

/**
 * 建模统计数量与比较基数，承接分组查询结果及中间计算结果。
 */
@Data
public class DmModelingCountDO {
    /** 分组编码；不分组的卡片统计可以不设置。 */
    private String code;

    /** 当前数量，初始为零，方便合并多个统计来源。 */
    private Long count = 0L;

    /** 当前保留记录中的七天前基数，分布统计不使用该字段。 */
    private Long previousCount = 0L;
}
