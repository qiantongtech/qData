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

package tech.qiantong.qdata.module.dm.dal.dataobject.category;

import lombok.Data;

/**
 * 数据建模类目统计分组，不加载完整业务记录。
 *
 * @author qdata
 */
@Data
public class DmCategoryCountDO {
    /** 数据板块 ID */
    private Long dataSectionId;

    /** 主题域 ID，用于按当前域及子域 ID 集合统计目录数量。 */
    private Long themeDomainId;

    /** 主题域编码，支持前缀筛选子域 */
    private String themeDomainCode;

    /** 指标或业务限定所属逻辑模型 ID */
    private Long modelId;

    /** 数仓分层类型 */
    private String tableType;

    /** 来源系统 ID */
    private Long sourceSystemId;

    /** 数据源 ID */
    private Long datasourceId;

    /** 数据库名称 */
    private String dbName;

    /** 数据库模式名称 */
    private String schemaName;

    /** 当前分组的未删除记录数量 */
    private Long count;
}
