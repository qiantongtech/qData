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

package tech.qiantong.qdata.quality.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@ConditionalOnProperty(name = "custom.mongo.enabled", havingValue = "true")
public class OptionalMongoConfig {
    private static final Logger log = LoggerFactory.getLogger(OptionalMongoConfig.class);

//    @Bean
//    public MongoTemplate mongoTemplate() {
//        try {
// log.info("✅ Initializing custom MongoTemplate (OptionalMongoConfig)...");
// System.out.println("✅Initialize MongoTemplate in OptionalMongoConfig...");
//            MongoClientSettings settings = MongoClientSettings.builder()
//                .applyConnectionString(new ConnectionString("mongodb://sjzt:Desl9Y4eIQP1BHh7@110.42.38.62:40004/data?authSource=admin"))
//                .build();
//            MongoClient client = MongoClients.create(settings);
//            return new MongoTemplate(client, "qdata");
//        } catch (Exception e) {
// System.err.println("⚠️ MongoDB initialization failed: " + e.getMessage());
//            return null;
//        }
//    }

    @Bean
    public CommandLineRunner checkMongoTemplate(@Autowired(required = false) MongoTemplate mongoTemplate) {
        return args -> {
            System.out.println("✅ MongoTemplate injected: " + (mongoTemplate != null));
        };
    }
}
