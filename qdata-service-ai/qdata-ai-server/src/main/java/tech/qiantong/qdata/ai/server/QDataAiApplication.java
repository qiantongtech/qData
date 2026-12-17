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

package tech.qiantong.qdata.ai.server;

import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import tech.qiantong.qdata.common.httpClient.DsRequestUtils;
import tech.qiantong.qdata.config.FilterConfig;
import tech.qiantong.qdata.config.I18nConfig;
import tech.qiantong.qdata.config.RabbitConfig;
import tech.qiantong.qdata.config.RabbitOrderConfig;
import tech.qiantong.qdata.module.system.controller.admin.auth.AuthController;
import tech.qiantong.qdata.module.system.controller.admin.common.CommonController;
import tech.qiantong.qdata.module.system.controller.admin.example.websocket.WebSocketServer;
import tech.qiantong.qdata.security.config.SecurityConfig;
import tech.qiantong.qdata.security.filter.JwtAuthenticationTokenFilter;

@EnableNeo4jRepositories(basePackages = "tech.qiantong.qdata.neo4j.repository")
@EntityScan(basePackages = "tech.qiantong.qdata.neo4j.node")   // Node/relationship
@EnableFileStorage
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@ComponentScan(basePackages = {"tech.qiantong"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {FilterConfig.class,
                        DsRequestUtils.class,
                        AuthController.class,
                        CommonController.class,
                        WebSocketServer.class,
                        RabbitConfig.class,
                        RabbitOrderConfig.class,
                        I18nConfig.class,
                        SecurityConfig.class,
                        JwtAuthenticationTokenFilter.class
                }),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "tech\\.qiantong\\.qdata\\.module\\.system\\.controller\\.admin\\..*")
        })
public class QDataAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(QDataAiApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  Data Platform Chat BI started successfully   ლ(´ڡ`ლ)ﾞ  \n" +
                "    _            _         _        \n" +
                "   / \\    _ __  (_)__   __(_)  __ _ \n" +
                "  / _ \\  | '_ \\ | |\\ \\ / /| | / _` |\n" +
                " / ___ \\ | | | || | \\ V / | || (_| |\n" +
                "/_/   \\_\\|_| |_||_|  \\_/  |_| \\__,_|");
    }

}
