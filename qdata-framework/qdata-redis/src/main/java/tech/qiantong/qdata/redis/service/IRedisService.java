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

    /** 原子写入不存在的键并设置过期秒数，用于跨节点防重复提交。 */
    boolean setIfAbsent(String key, String value, long timeout);

    /** 仅删除值仍匹配的键，避免过期请求误删后续请求的保护标记。 */
    boolean deleteIfValue(String key, String value);

    /** 仅在键仍由当前持有者占用时延长过期时间。 */
    boolean expireIfValue(String key, String value, long timeout);

    String get(String key);

    boolean delete(String key);

    boolean hasKey(String key);

    /**
     * 为已经存在的Redis键设置秒级过期时间。
     *
     * @param key Redis键
     * @param timeout 过期秒数
     * @return 键存在且成功设置过期时间时返回true
     */
    boolean expire(String key, long timeout);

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
