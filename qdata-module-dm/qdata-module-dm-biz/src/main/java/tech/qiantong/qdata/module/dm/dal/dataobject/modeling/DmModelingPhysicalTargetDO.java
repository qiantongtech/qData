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

import java.util.Date;

/**
 * 成功发布记录的物理表统计投影。
 *
 * <p>只保存物理表去重和分层统计所需字段，不加载发布 SQL 或执行日志。</p>
 */
@Data
public class DmModelingPhysicalTargetDO {

    /** 发布记录 ID，发布时间相同时用于确定最新记录。 */
    private Long id;

    /** 发布记录创建时间，用于确定同一目标的最新成功记录。 */
    private Date createTime;

    /** 资产表 ID，存在时作为物理表的优先去重依据。 */
    private Long assetId;

    /** 目标数据源 ID，与物理表名共同组成备用去重依据。 */
    private Long datasourceId;

    /** 发布记录中的模型名称，物理表名缺失时作为备用名称。 */
    private String modelName;

    /** 当前逻辑模型的物理表名，对应 TABLE_NAME_NOTATION。 */
    private String targetName;

    /** 所属逻辑模型类型：DIM、DWD、DWS。 */
    private String tableType;
}
