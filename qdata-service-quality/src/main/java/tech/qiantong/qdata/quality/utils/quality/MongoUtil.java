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

package tech.qiantong.qdata.quality.utils.quality;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MongoUtil {
    private static final Logger log = LoggerFactory.getLogger(MongoUtil.class);

    public static void safeSave(MongoTemplate mongoTemplate, Object doc, String collectionName) {
        if (mongoTemplate != null) {
            try {
                if (!mongoTemplate.collectionExists(collectionName)) {
                    log.info("⚠️ Mongo collection '{}' does not exist and will be created automatically by save", collectionName);
                } else {
                    log.debug("✅ Mongo collection '{}' already exists", collectionName);
                }


                mongoTemplate.save(doc, collectionName);
            } catch (Exception e) {
                log.warn("Failed to persist data to MongoDB: {}", e.getMessage());
            }
        } else {
            log.info("MongoTemplate is disabled; skipping write");
        }
    }
}
