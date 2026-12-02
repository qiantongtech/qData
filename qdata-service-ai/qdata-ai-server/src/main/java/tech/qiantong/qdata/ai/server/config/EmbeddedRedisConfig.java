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

package tech.qiantong.qdata.ai.server.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.embedded.RedisServer;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;

/**
 * Embedded Redis instance configuration to solve the problem of local lag
 * For local development and testing only, please note!!!!
 * @author Ming
 */
@Configuration
@Slf4j
public class EmbeddedRedisConfig {

    private RedisServer redisServer;

    @Value("${spring.profiles.active}")
    private String active;

    @PostConstruct
    public void startRedis() throws IOException, InterruptedException {
        if ("dev".equals(active)) {
            int redisPort = 12138;
            if (isPortAvailable(redisPort)) {
                redisServer = new RedisServer(redisPort);

                // Print start information
                log.info("-------------------------------------------------");
                log.info("| WARNING: For testing only. Do not use in production! |");
                log.info("| WARNING: The local embedded Redis Server is starting... |");
                log.info("-------------------------------------------------");

                // Waiting animation before starting the Redis server
                String[] frames = new String[]{"-", "\\", "|", "/"};
                for (int i = 0; i < 12; i++) {
                    for (String frame : frames) {
                        System.out.print("\r" + frame + " Starting... For development and testing only. Do not use in production!");
                        System.out.flush();
                        TimeUnit.MILLISECONDS.sleep(50);
                    }
                }

                // Actually start the Redis server
                redisServer.start();

                // Clear the current line and print a final success message
                System.out.print("\r✓ Local embedded Redis Server started successfully on port: " + redisServer.ports());
                System.out.println();
                log.info("-------------------------------------------------");
                log.info("| SUCCESS: Local embedded Redis Server has started. |");
                log.info("| Port: {} ", redisServer.ports());
                log.info("-------------------------------------------------");
            } else {
                log.warn("Redis server port {} is already in use. Skipping Redis startup.", redisPort);
            }
        }
    }

    /**
     * Check whether the specified port is available
     *
     * @param port The port number to check
     * @return Returns true if the port is not occupied, otherwise returns false
     */
    private boolean isPortAvailable(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @PreDestroy
    public void stopRedis() throws IOException {
        if (redisServer != null) {
            redisServer.stop();
        }
    }

    @Bean
    public RedisServer redisServer() {
        return redisServer;
    }
}
