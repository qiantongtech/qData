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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import tech.qiantong.qdata.api.ds.api.service.resource.IDsResourceService;
import tech.qiantong.qdata.common.exception.ServiceException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Service
public class DsResourceServiceImpl implements IDsResourceService {

    private static final int NOT_FOUND = 20004;
    private static final int MAX_RESPONSE_BYTES = 64 * 1024;
    private static final Pattern PATH_PATTERN = Pattern.compile(
            Pattern.quote(ROOT + MANAGED_DIRECTORY) + "[1-9][0-9]*/v[1-9][0-9]*/[A-Za-z0-9_-][A-Za-z0-9_.-]{0,63}");

    @Value("${ds.base_url}")
    private String baseUrl;

    @Value("${ds.token}")
    private String token;

    @Value("${ds.resource.read-timeout-ms:120000}")
    private int readTimeout;

    @Override
    public void upload(String storagePath, Path file) {
        String fullName = schedulerPath(storagePath);
        int separator = fullName.lastIndexOf('/') + 1;
        String name = fullName.substring(separator);
        String boundary = "qdata-" + UUID.randomUUID();
        byte[] header = (field(boundary, "type", "FILE")
                + field(boundary, "name", name)
                + field(boundary, "currentDir", fullName.substring(0, separator))
                + "--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\""
                + name + "\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8);
        byte[] footer = ("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8);
        exchange("上传资源", "POST", resources(), connection -> {
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            connection.setFixedLengthStreamingMode(Files.size(file) + header.length + footer.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(header);
                Files.copy(file, output);
                output.write(footer);
            }
            result(connection, false);
            return null;
        });
    }

    @Override
    public Long getFileSize(String storagePath) {
        String fullName = schedulerPath(storagePath);
        String relativePath = storagePath.substring(ROOT.length());
        // The local storage API expects a leading slash in the tenant-relative file name.
        String fileName = fullName.startsWith("file:") ? "/" + relativePath : relativePath;
        UriComponentsBuilder uri = resources().path("/query-file-name")
                .queryParam("type", "FILE").queryParam("tenantCode", DEFAULT_TENANT_CODE)
                .queryParam("fileName", fileName);
        return exchange("核对资源", "GET", uri, connection -> {
            JSONObject response = result(connection, true);
            JSONObject data = response == null ? null : response.getJSONObject("data");
            return data == null ? null : data.getLong("size");
        });
    }

    @Override
    public void download(String storagePath, OutputStream output) {
        String fullName = schedulerPath(storagePath);
        exchange("下载资源", "GET", resources().path("/download").queryParam("fullName", fullName), connection -> {
            requireSuccess(connection);
            String disposition = connection.getHeaderField("Content-Disposition");
            if (disposition == null || !disposition.startsWith("attachment")) {
                throw new ServiceException("att.resource.schedulerNoFile", "The scheduler did not return the resource file.");
            }
            try (InputStream input = connection.getInputStream()) {
                copy(input, output);
            }
            return null;
        });
    }

    @Override
    public void delete(String storagePath) {
        String fullName = schedulerPath(storagePath);
        exchange("删除资源", "DELETE", resources().queryParam("tenantCode", DEFAULT_TENANT_CODE)
                .queryParam("fullName", fullName), connection -> result(connection, true));
    }

    @Override
    public String schedulerPath(String storagePath) {
        validatePath(storagePath);
        String baseDir = exchange("查询资源目录", "GET", resources().path("/base-dir").queryParam("type", "FILE"),
                connection -> result(connection, false).getString("data"));
        if (baseDir == null || baseDir.trim().isEmpty()) {
            throw new ServiceException("att.resource.schedulerBaseDir", "The scheduler did not return a resource directory.");
        }
        String root = baseDir.replaceAll("/+$", "") + "/";
        String tenantDir = DEFAULT_TENANT_CODE + "/resources/";
        // Administrators receive the storage root. Other users receive their tenant's file directory.
        if (!root.endsWith("/" + tenantDir) && !root.equals(tenantDir)) {
            root += tenantDir;
        }
        return root + storagePath.substring(ROOT.length());
    }

    private UriComponentsBuilder resources() {
        return UriComponentsBuilder.fromUriString(baseUrl.replaceAll("/+$", "")).path("/resources");
    }

    private <T> T exchange(String action, String method, UriComponentsBuilder uri, ResponseHandler<T> handler) {
        HttpURLConnection connection = null;
        try {
            URI target = uri.build().encode().toUri();
            connection = (HttpURLConnection) target.toURL().openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(readTimeout);
            connection.setRequestProperty("token", token);
            connection.setRequestMethod(method);
            return handler.handle(connection);
        } catch (IOException | IllegalArgumentException e) {
            log.warn("调度服务{}失败，异常类型：{}", action, e.getClass().getSimpleName());
            throw new ServiceException("att.resource.schedulerExchangeFailed", "The scheduler resource request failed. Check the scheduler and its storage.");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private JSONObject result(HttpURLConnection connection, boolean acceptMissing) throws IOException {
        requireSuccess(connection);
        try (InputStream input = connection.getInputStream();
             ByteArrayOutputStream body = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            for (int count; (count = input.read(buffer)) != -1; ) {
                if (body.size() + count > MAX_RESPONSE_BYTES) {
                    throw new IOException("资源接口响应过长");
                }
                body.write(buffer, 0, count);
            }
            JSONObject response;
            try {
                response = JSON.parseObject(new String(body.toByteArray(), StandardCharsets.UTF_8));
            } catch (RuntimeException e) {
                throw new IOException("资源接口响应格式错误", e);
            }
            Integer code = response == null ? null : response.getInteger("code");
            if (acceptMissing && Integer.valueOf(NOT_FOUND).equals(code)) {
                return null;
            }
            if (!Integer.valueOf(0).equals(code)) {
                log.warn("调度服务资源接口返回错误码：{}", code);
                if (Integer.valueOf(1300010).equals(code)) {
                    throw new ServiceException("att.resource.schedulerStorage", "The scheduler cannot write to resource storage. Check the S3 connection and account permissions.");
                }
                if (Integer.valueOf(20005).equals(code)) {
                    throw new ServiceException("att.resource.schedulerDuplicate", "A resource file already exists at this path in the scheduler.");
                }
                throw new ServiceException("att.resource.schedulerError", "The scheduler failed to process the resource (error code {0}).", String.valueOf(code));
            }
            return response;
        }
    }

    private void requireSuccess(HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) {
            throw new ServiceException("att.resource.schedulerHttpError", "The scheduler resource API request failed (HTTP {0}).", String.valueOf(status));
        }
    }

    private static void validatePath(String value) {
        if (value == null || value.length() > 128 || !PATH_PATTERN.matcher(value).matches()) {
            throw new ServiceException("att.resource.schedulerInvalidPath", "The resource storage path is invalid.");
        }
    }

    private static String field(String boundary, String name, String value) {
        return "--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + name + "\"\r\n\r\n"
                + value + "\r\n";
    }

    private static void copy(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[64 * 1024];
        for (int count; (count = input.read(buffer)) != -1; ) {
            output.write(buffer, 0, count);
        }
    }

    @FunctionalInterface
    private interface ResponseHandler<T> {
        T handle(HttpURLConnection connection) throws IOException;
    }
}
