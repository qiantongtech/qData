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

package tech.qiantong.qdata.api.ds.service.resource;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.Test;
import tech.qiantong.qdata.api.ds.api.service.resource.IDsResourceService;
import tech.qiantong.qdata.common.exception.ServiceException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class DsResourceServiceImplTest {

    @Test
    public void streamsFileAndUsesDsResourceProtocol() throws Exception {
        String path = IDsResourceService.ROOT + "qdata/2/v4/test.jar";
        String fullName = "file:/" + path;
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        List<String> requests = new ArrayList<>();
        AtomicReference<String> upload = new AtomicReference<>();
        server.createContext("/resources", exchange -> {
            requests.add(exchange.getRequestMethod() + " " + exchange.getRequestURI().toString()
                    + " " + exchange.getRequestHeaders().getFirst("token"));
            String endpoint = exchange.getRequestURI().getPath();
            if (endpoint.endsWith("/base-dir")) {
                respond(exchange, "{\"code\":0,\"data\":\"file:/dolphinscheduler\"}");
            } else if (endpoint.endsWith("/download")) {
                exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=test.jar");
                respond(exchange, "jar-file");
            } else if (endpoint.endsWith("/query-file-name")) {
                respond(exchange, "{\"code\":0,\"data\":{\"size\":8}}");
            } else if ("POST".equals(exchange.getRequestMethod())) {
                try (InputStream body = exchange.getRequestBody()) {
                    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    byte[] buffer = new byte[4096];
                    for (int n; (n = body.read(buffer)) != -1; ) {
                        bytes.write(buffer, 0, n);
                    }
                    upload.set(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
                }
                respond(exchange, upload.get().contains("fail.jar")
                        ? "{\"code\":1300010}" : "{\"code\":0}");
            } else {
                respond(exchange, "{\"code\":20004}");
            }
        });
        Path file = Files.createTempFile("resource-http-test-", ".jar");
        try {
            byte[] payload = "jar-file".getBytes(StandardCharsets.UTF_8);
            Files.write(file, payload);
            server.start();
            DsResourceServiceImpl ds = new DsResourceServiceImpl();
            set(ds, "baseUrl", "http://127.0.0.1:" + server.getAddress().getPort());
            set(ds, "token", "test-token");
            set(ds, "readTimeout", 5000);
            ds.upload(path, file);
            assertEquals(Long.valueOf(8), ds.getFileSize(path));
            ByteArrayOutputStream downloaded = new ByteArrayOutputStream();
            ds.download(path, downloaded);
            ds.delete(path);

            assertArrayEquals(payload, downloaded.toByteArray());
            assertTrue(upload.get().contains("\r\n\r\nfile:/dolphinscheduler/default/resources/qdata/2/v4/\r\n"));
            assertTrue(upload.get().contains("jar-file"));
            assertEquals(Arrays.asList("GET /resources/base-dir?type=FILE test-token",
                    "POST /resources test-token",
                    "GET /resources/base-dir?type=FILE test-token",
                    "GET /resources/query-file-name?type=FILE&tenantCode=default&fileName=/qdata/2/v4/test.jar test-token",
                    "GET /resources/base-dir?type=FILE test-token",
                    "GET /resources/download?fullName=" + fullName + " test-token",
                    "GET /resources/base-dir?type=FILE test-token",
                    "DELETE /resources?tenantCode=default&fullName=" + fullName + " test-token"), requests);
            ds.upload(IDsResourceService.ROOT + "qdata/2/v5/settings.yaml", file);
            assertTrue(upload.get().contains("settings.yaml"));
            try {
                ds.upload(IDsResourceService.ROOT + "qdata/2/v5/fail.jar", file);
                fail("DS storage error was treated as a successful upload");
            } catch (ServiceException e) {
                assertTrue(e.getMessage().contains("cannot write to resource storage"));
            }
        } finally {
            server.stop(0);
            Files.delete(file);
        }
    }

    private static void set(Object instance, String name, Object value) throws Exception {
        Field field = instance.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(instance, value);
    }

    private static void respond(HttpExchange exchange, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        try {
            exchange.getResponseBody().write(bytes);
        } finally {
            exchange.close();
        }
    }
}
