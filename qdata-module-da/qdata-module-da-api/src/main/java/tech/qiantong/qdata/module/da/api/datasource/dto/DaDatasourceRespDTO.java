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

/**
 * Datasource DTO DA_DATASOURCE
 *
 * @author lhs
 * @date 2025-01-21
 */
@Data
public class DaDatasourceRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Datasource Name */
    private String datasourceName;

    /** Datasource Type */
    private String datasourceType;

    /** Datasource Config (JSON String) */
    private String datasourceConfig;

    /** IP */
    private String ip;

    /** Port */
    private Long port;

    /** Table Count (Reserved) */
    private Long listCount;

    /** Sync Record Count (Reserved) */
    private Long syncCount;

    /** Sync Data Size (Reserved) */
    private Long dataSize;

    /** Description */
    private String description;

    /** Valid Flag */
    private Boolean validFlag;


}
