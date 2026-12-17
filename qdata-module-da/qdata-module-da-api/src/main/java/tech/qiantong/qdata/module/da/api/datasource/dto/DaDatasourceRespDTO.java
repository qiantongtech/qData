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

package tech.qiantong.qdata.module.da.api.datasource.dto;

import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.utils.StringUtils;

/**
 * 数据源 DTO 对象 DA_DATASOURCE
 *
 * @author lhs
 * @date 2025-01-21
 */
@Data
public class DaDatasourceRespDTO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * 数据源名称
     */
    private String datasourceName;

    /**
     * 数据源类型
     */
    private String datasourceType;

    /**
     * 数据源配置(json字符串)
     */
    private String datasourceConfig;

    /**
     * IP
     */
    private String ip;

    /**
     * 端口号
     */
    private Long port;

    /**
     * 数据库表数（预留）
     */
    private Long listCount;

    /**
     * 同步记录数（预留）
     */
    private Long syncCount;

    /**
     * 同步数据量大小（预留）
     */
    private Long dataSize;

    /**
     * 描述
     */
    private String description;

    /**
     * 是否有效
     */
    private Boolean validFlag;

    /**
     * 获取数据源的方言
     *
     * @return
     */
    public DbDialect getDialect() {
        if (StringUtils.isNotBlank(this.datasourceType)) {
            return DialectFactory.getDialect(DbType.getDbType(this.datasourceType));
        }
        return null;
    }

    /**
     * 获取 DbQueryProperty
     *
     * @return
     */
    public DbQueryProperty getDbQueryProperty() {
        return new DbQueryProperty(
                this.datasourceType,
                this.ip,
                this.port,
                this.datasourceConfig);
    }
}
