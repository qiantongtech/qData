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

package tech.qiantong.qdata.module.system.mapper;

import tech.qiantong.qdata.module.system.domain.SysConfig;

import java.util.List;

/**
 * Parameter Configuration Data Layer
 *
 * @author qdata
 */
public interface SysConfigMapper
{
    /**
     * Query parameter configuration information
     *
     * @param config parameter configuration information
     * @return parameter configuration information
     */
    public SysConfig selectConfig(SysConfig config);

    /**
     * Query configuration by ID
     *
     * @param configId parameter ID
     * @return parameter configuration information
     */
    public SysConfig selectConfigById(Long configId);

    /**
     * Query parameter configuration list
     *
     * @param config parameter configuration information
     * @return parameter configuration collection
     */
    public List<SysConfig> selectConfigList(SysConfig config);

    /**
     * Query parameter configuration by key name
     *
     * @param configKey parameter key name
     * @return parameter configuration information
     */
    public SysConfig checkConfigKeyUnique(String configKey);

    /**
     * Insert parameter configuration
     *
     * @param config parameter configuration information
     * @return result
     */
    public int insertConfig(SysConfig config);

    /**
     * Update parameter configuration
     *
     * @param config parameter configuration information
     * @return result
     */
    public int updateConfig(SysConfig config);

    /**
     * Delete parameter configuration
     *
     * @param configId parameter ID
     * @return result
     */
    public int deleteConfigById(Long configId);

    /**
     * Batch delete parameter information
     *
     * @param configIds parameter IDs to delete
     * @return result
     */
    public int deleteConfigByIds(Long[] configIds);
}
