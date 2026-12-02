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

package tech.qiantong.qdata.module.system.service;

import tech.qiantong.qdata.module.system.domain.SysConfig;

import java.util.List;

/**
 * Configuration service layer
 *
 * @author qdata
 */
public interface ISysConfigService
{
    /**
     * Query configuration information by ID
     *
     * @param configId configuration ID
     * @return configuration information
     */
    public SysConfig selectConfigById(Long configId);

    /**
     * Query configuration information by key name
     *
     * @param configKey configuration key name
     * @return configuration key value
     */
    public String selectConfigByKey(String configKey);

    /**
     * Get captcha switch status
     *
     * @return true if enabled, false if disabled
     */
    public boolean selectCaptchaEnabled();

    /**
     * Query configuration list
     *
     * @param config configuration information
     * @return configuration collection
     */
    public List<SysConfig> selectConfigList(SysConfig config);

    /**
     * Insert configuration
     *
     * @param config configuration information
     * @return result
     */
    public int insertConfig(SysConfig config);

    /**
     * Update configuration
     *
     * @param config configuration information
     * @return result
     */
    public int updateConfig(SysConfig config);

    /**
     * Batch delete configuration information
     *
     * @param configIds configuration IDs to delete
     */
    public void deleteConfigByIds(Long[] configIds);

    /**
     * Load configuration cache data
     */
    public void loadingConfigCache();

    /**
     * Clear configuration cache data
     */
    public void clearConfigCache();

    /**
     * Reset configuration cache data
     */
    public void resetConfigCache();

    /**
     * Check if configuration key name is unique
     *
     * @param config configuration information
     * @return result
     */
    public boolean checkConfigKeyUnique(SysConfig config);
}
