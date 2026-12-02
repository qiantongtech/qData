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

package tech.qiantong.qdata.server;

import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Start the program
 *
 * @author qdata
 */
@EnableFileStorage
@EnableScheduling // Add function to enable scheduled tasks
@ComponentScan(basePackages = {"tech.qiantong"})
@ServletComponentScan(basePackages = {"tech.qiantong"})
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
@EnableNeo4jRepositories(basePackages = "tech.qiantong.qdata.neo4j.repository")
@EntityScan(basePackages = "tech.qiantong.qdata.neo4j.node")   // Node/relationship
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class QDataApplication
{
    public static final String BRAND_BLUE = "\u001B[38;2;29;80;163m";
    public static final String RESET = "\u001B[0m";

    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(QDataApplication.class, args);

        System.out.println(
                BRAND_BLUE +
                        "     (♥◠‿◠)ﾉﾞ  qData Data Platform started successfully!  ლ(´ڡ`ლ)ﾞ\n" +
                        "═════════════════════════════════════════════════════\n" +
                        "           ____            _            \n" +
                        "    __ _  |  _ \\    __ _  | |_    __ _  \n" +
                        "   / _` | | | | |  / _` | | __|  / _` | \n" +
                        "  | (_| | | |_| | | (_| | | |_  | (_| | \n" +
                        "   \\__, | |____/   \\__,_|  \\__|  \\__,_| \n" +
                        "      |_|                                \n" +
                        "═════════════════════════════════════════════════════\n" +
                        "     LOCALIZED STACK  ·  STABLE  ·  EFFICIENT  ·  SECURE" +
                        RESET
        );
    }
}
