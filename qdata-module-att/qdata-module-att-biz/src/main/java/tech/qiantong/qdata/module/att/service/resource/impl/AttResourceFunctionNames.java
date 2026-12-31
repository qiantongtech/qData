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

package tech.qiantong.qdata.module.att.service.resource.impl;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.redis.service.IRedisService;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
class AttResourceFunctionNames {

    private final Set<String> spark = read("spark-3.5.6-functions.txt");
    private final Set<String> flink = read("flink-1.19.2-functions.txt");

    @Resource
    private IRedisService redis;

    void rejectBuiltIn(String engine, String name) {
        if (("SPARK".equals(engine) ? spark : flink).contains(name.toLowerCase(Locale.ROOT))) {
            throw new ServiceException("att.resource.builtInFunction", "The function name matches a built-in engine function: {0}", name);
        }
    }

    void lockUntilCommit(String engine, String name) {
        String key = "att:resource:function-name:" + engine + ":" + name.toLowerCase(Locale.ROOT);
        String token = UUID.randomUUID().toString();
        if (!redis.setIfAbsent(key, token, 120)) {
            throw new ServiceException("att.resource.functionSaving", "A function with this name is being saved. Try again shortly.");
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                redis.deleteIfValue(key, token);
            }
        });
    }

    private static Set<String> read(String file) {
        ClassPathResource resource = new ClassPathResource("att/resource/" + file);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines().filter(line -> !line.startsWith("#") && !line.isEmpty()).collect(Collectors.toSet());
        } catch (IOException e) {
            throw new IllegalStateException("无法读取引擎内置函数名录：" + file, e);
        }
    }
}
