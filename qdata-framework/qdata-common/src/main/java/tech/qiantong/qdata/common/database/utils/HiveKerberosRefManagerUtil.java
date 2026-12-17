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

package tech.qiantong.qdata.common.database.utils;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.security.UserGroupInformation;
import tech.qiantong.qdata.common.utils.StringUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Hive Kerberos 引用计数与缓存管理（配合 DbQuery.close 调用）
 *
 * 设计目标：
 * - 同一集群（realm+kdc 固定）支持多租户（不同 principal/keytab）并发使用
 * - 每创建一个 Hive Kerberos DbQuery -> register(+1)
 * - DbQuery.close -> release(-1)
 * - 当某租户引用为 0 -> 清除该租户 UGI 缓存
 * - 当集群引用为 0 -> 清除集群初始化标记（可选清 System properties）
 *
 * 说明：
 * - 这不是“关闭 Kerberos 票据”，只是管理你们进程内缓存与引用，避免泄漏与轮换问题。
 * - 你们如果允许同一 JVM 多集群（不同 realm/kdc）并发，将带来全局属性冲突风险。
 */
public final class HiveKerberosRefManagerUtil {

    private HiveKerberosRefManagerUtil() {}

    // ===== cluster & tenant key =====

    private static String clusterKey(String realm, String kdc) {
        return realm + "||" + kdc;
    }

    private static String tenantKey(String clusterKey, String clientPrincipal) {
        return clusterKey + "::" + clientPrincipal;
    }

    // ===== 引用计数 =====

    /** cluster 引用：该 realm+kdc 下，总共有多少 DbQuery(=连接实例)在使用 */
    private static final ConcurrentMap<String, AtomicInteger> CLUSTER_REF = new ConcurrentHashMap<>();

    /** tenant 引用：该 realm+kdc + principal 下，有多少 DbQuery 在使用 */
    private static final ConcurrentMap<String, AtomicInteger> TENANT_REF = new ConcurrentHashMap<>();

    // ===== Kerberos 初始化与 UGI 缓存 =====

    private static final Object INIT_LOCK = new Object();
    /** 标记已初始化过的 cluster（同 JVM 多集群会有风险；这里仍允许记录多个，仅用于计数） */
    private static final ConcurrentMap<String, Boolean> CLUSTER_INITED = new ConcurrentHashMap<>();

    /** tenant UGI 缓存：按 cluster + principal */
    private static final ConcurrentMap<String, UserGroupInformation> UGI_CACHE = new ConcurrentHashMap<>();

    /**
     * 注册一个 Hive Kerberos “使用引用”（+1）
     *
     * 创建 Hive Kerberos DbQuery 时调用一次
     */
    public static UserGroupInformation register(String realm,
                                                String kdc,
                                                String clientPrincipal,
                                                String keytabPath){
        requireText(realm, "realm");
        requireText(kdc, "kdc");
        requireText(clientPrincipal, "clientPrincipal");
        requireText(keytabPath, "keytabPath");

        final String cKey = clusterKey(realm, kdc);
        final String tKey = tenantKey(cKey, clientPrincipal);

        // 1) 引用 +1（先加引用，失败再回滚）
        CLUSTER_REF.computeIfAbsent(cKey, k -> new AtomicInteger(0)).incrementAndGet();
        TENANT_REF.computeIfAbsent(tKey, k -> new AtomicInteger(0)).incrementAndGet();

        try {
            // 2) 初始化该 cluster（realm/kdc + UGI conf）
            initClusterIfNeeded(cKey, realm, kdc);

            // 3) 获取/创建该 tenant 的 UGI（缓存）
            return UGI_CACHE.computeIfAbsent(tKey, k -> {
                try {
                    return UserGroupInformation.loginUserFromKeytabAndReturnUGI(clientPrincipal, keytabPath);
                } catch (Exception e) {
                    throw new RuntimeException("Kerberos 登录失败: principal=" + clientPrincipal + ", keytab=" + keytabPath, e);
                }
            });

        } catch (Exception e) {
            // 回滚引用
            release(realm, kdc, clientPrincipal);
            throw e;
        }
    }

    /**
     * 释放一个 Hive Kerberos “使用引用”（-1）
     *
     * 你应该在：DbQuery.close() 里调用一次
     */
    public static void release(String realm, String kdc, String clientPrincipal) {
        if (!StringUtils.hasText(realm) || !StringUtils.hasText(kdc) || !StringUtils.hasText(clientPrincipal)) {
            return;
        }

        final String cKey = clusterKey(realm, kdc);
        final String tKey = tenantKey(cKey, clientPrincipal);

        // 1) tenant 引用 -1，归零则清该 tenant 的 UGI
        AtomicInteger tRef = TENANT_REF.get(tKey);
        if (tRef != null) {
            int left = tRef.decrementAndGet();
            if (left <= 0) {
                TENANT_REF.remove(tKey, tRef);
                UGI_CACHE.remove(tKey);
            }
        }

        // 2) cluster 引用 -1，归零则清 cluster 标记（可选清全局属性）
        AtomicInteger cRef = CLUSTER_REF.get(cKey);
        if (cRef != null) {
            int left = cRef.decrementAndGet();
            if (left <= 0) {
                CLUSTER_REF.remove(cKey, cRef);
                CLUSTER_INITED.remove(cKey);

                // 仅在确认同 JVM 不并发多集群时开启最安全。
                safeClearGlobalKrbProps(realm, kdc);
            }
        }
    }

    /**
     * 可选：keytab 轮换/更新时强制踢掉缓存，让下次 register 重新 login
     */
    public static void invalidateTenant(String realm, String kdc, String clientPrincipal) {
        if (!StringUtils.hasText(realm) || !StringUtils.hasText(kdc) || !StringUtils.hasText(clientPrincipal)) return;
        String cKey = clusterKey(realm, kdc);
        String tKey = tenantKey(cKey, clientPrincipal);
        UGI_CACHE.remove(tKey);
    }

    // ===== 内部方法 =====

    private static void initClusterIfNeeded(String cKey, String realm, String kdc) {
        if (Boolean.TRUE.equals(CLUSTER_INITED.get(cKey))) {
            return;
        }
        synchronized (INIT_LOCK) {
            if (Boolean.TRUE.equals(CLUSTER_INITED.get(cKey))) {
                return;
            }

            // realm/kdc 是 JVM 全局属性
            System.setProperty("java.security.krb5.realm", realm);
            System.setProperty("java.security.krb5.kdc", kdc);

            Configuration conf = new Configuration();
            conf.set("hadoop.security.authentication", "kerberos");
            UserGroupInformation.setConfiguration(conf);

            CLUSTER_INITED.put(cKey, true);
        }
    }

    private static void safeClearGlobalKrbProps(String realm, String kdc) {
        // 只在当前值匹配时清除，避免误伤
        String curRealm = System.getProperty("java.security.krb5.realm");
        String curKdc = System.getProperty("java.security.krb5.kdc");
        if (realm.equals(curRealm) && kdc.equals(curKdc)) {
            System.clearProperty("java.security.krb5.realm");
            System.clearProperty("java.security.krb5.kdc");
        }
    }

    private static void requireText(String v, String name) {
        if (!StringUtils.hasText(v)) {
            throw new IllegalArgumentException(name + " 不能为空");
        }
    }

}
