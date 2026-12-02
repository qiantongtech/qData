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

package tech.qiantong.qdata.redis.service;

import java.util.List;
import java.util.Map;

public interface IRedisService {

    /**
     * Settings
     *
     * @param key
     * @param value
     */
    void set(String key, String value);

    /**
     * Settings, with timeout
     *
     * @param key
     * @param value
     * @param timeout
     */
    void set(String key, String value, long timeout);

    /** Atomically sets a non-negative integer value only when it is greater. */
    boolean setIfGreater(String key, String value);

    /** Atomically compares and stores a group of formatted time cursors. */
    boolean setDatesIfLater(Map<String, String> values, Map<String, Long> epochMillis,
                            Map<String, Long> legacyEpochMillis);

    String get(String key);

    boolean delete(String key);

    boolean hasKey(String key);

    void leftPush(String key, String value);

    void rightPush(String key, String value);

    void leftPushAll(String key, List<String> value);

    String rightPop(String key);

    String leftPop(String key);

    String rightRead(String key);

    List<String> range(String key, Integer start, Integer end);

    Long getListSize(String key);

    void hashPut(String key, String hashKey, String value);

    String hashGet(String key, String hashKey);

    Long hashIncrement(String key, String hashKey, long delta);

    Long hashDelete(String key, Object... hashKeys);

    Map<String, Object> hashGetAll(String key);

    List<Object> hashMultiGet(String key, List<String> hashKeys);

    /**
     * Determine whether the specified field exists in the Hash
     *
     * @param key Redis key
     * @param hashKey Hash field
     * @return does it exist
     */
    Boolean hashHasKey(String key, String hashKey);
}
