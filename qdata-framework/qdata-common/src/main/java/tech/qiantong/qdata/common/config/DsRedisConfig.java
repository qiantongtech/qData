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

package tech.qiantong.qdata.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * <p>
 * Purpose: Read Redis related configuration
 * </p>
 *
 * <p>Corresponding to the configuration of ds.redis.* in application.yml</p>
 *
 * @author MING
 * @since 2025-04-28
 */
@Data
@Component
@ConfigurationProperties(prefix = "ds.redis")
public class DsRedisConfig {

    /**
     * Redis service address
     */
    private String host;

    /**
     * Redis service port
     */
    private Integer port;

    /**
     * Database index used by Redis
     */
    private Integer database;

    /**
     * Redis password
     */
    private String password;
}
