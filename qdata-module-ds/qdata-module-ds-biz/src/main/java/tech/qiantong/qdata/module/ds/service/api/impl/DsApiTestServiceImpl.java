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
package tech.qiantong.qdata.module.ds.service.api.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.ds.controller.admin.api.vo.DsApiTestExecuteReqVO;
import tech.qiantong.qdata.module.ds.controller.admin.api.vo.DsApiTestExecuteRespVO;
import tech.qiantong.qdata.module.ds.dal.dataobject.api.DsApiDO;
import tech.qiantong.qdata.module.ds.dal.mapper.api.DsApiMapper;
import tech.qiantong.qdata.module.ds.service.api.IDsApiTestService;

import javax.annotation.Resource;
import javax.net.ssl.SSLException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.HttpCookie;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DsApiTestServiceImpl implements IDsApiTestService {

    private static final int MAX_RESPONSE_BYTES = 5 * 1024 * 1024;
    private static final int BUFFER_SIZE = 8192;
    private static final String PUBLISHED_STATUS = "1";
    private static final Set<String> RESTRICTED_HEADERS = new HashSet<>(Arrays.asList(
            "host", "content-length", "connection", "transfer-encoding"));

    @Resource
    private DsApiMapper dsApiMapper;

    @Override
    public DsApiTestExecuteRespVO execute(DsApiTestExecuteReqVO reqVO) {
        validateSourceApi(reqVO.getApiId());
        validateUrl(reqVO.getUrl());

        String traceId = UUID.randomUUID().toString().replace("-", "");
        String method = reqVO.getMethod().toUpperCase(Locale.ROOT);
        String requestUrl = appendQueryParams(reqVO.getUrl(), reqVO.getQueryParams());
        Map<String, List<String>> requestHeaders = buildRequestHeaders(reqVO);
        long start = System.currentTimeMillis();

        DsApiTestExecuteRespVO result = baseResult(traceId, method, requestUrl, requestHeaders);
        HttpResponse response = null;
        try {
            HttpRequest request = HttpUtil.createRequest(Method.valueOf(method), requestUrl)
                    .setConnectionTimeout(Math.min(reqVO.getTimeoutSeconds() * 1000, 10000))
                    .setReadTimeout(reqVO.getTimeoutSeconds() * 1000)
                    .setFollowRedirects(Boolean.TRUE.equals(reqVO.getFollowRedirect()));
            requestHeaders.forEach((name, values) -> values.forEach(value -> request.header(name, value, false)));
            if (StringUtils.isNotEmpty(reqVO.getBody()) && !"HEAD".equals(method)) {
                request.body(reqVO.getBody());
            }

            // 异步读取模式保留响应流，便于限制工作台最多读取 5 MB，防止大响应占满内存。
            response = request.executeAsync();
            fillHttpResponse(result, response);
            result.setResultType("RESPONDED");
        } catch (Exception ex) {
            fillRequestError(result, ex, reqVO.getTimeoutSeconds());
        } finally {
            if (response != null) {
                response.close();
            }
            result.setDurationMs(System.currentTimeMillis() - start);
            logResult(result, requestUrl);
        }
        return result;
    }

    private DsApiDO validateSourceApi(Long apiId) {
        if (apiId == null) {
            return null;
        }
        DsApiDO api = dsApiMapper.selectById(apiId);
        if (api == null || Boolean.TRUE.equals(api.getDelFlag())) {
            throw new ServiceException("来源 API 不存在或已删除，请刷新目录后重试");
        }
        if (!PUBLISHED_STATUS.equals(api.getStatus())) {
            throw new ServiceException("来源 API 已取消发布，暂不可执行测试");
        }
        return api;
    }

    private void validateUrl(String url) {
        try {
            URI uri = URI.create(url);
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    || StringUtils.isBlank(uri.getHost())) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException ex) {
            throw new ServiceException("请输入有效的 HTTP/HTTPS 地址");
        }
    }

    private Map<String, List<String>> buildRequestHeaders(DsApiTestExecuteReqVO reqVO) {
        Map<String, List<String>> headers = new LinkedHashMap<>();
        for (DsApiTestExecuteReqVO.KeyValueItem item : enabledItems(reqVO.getHeaders())) {
            String name = StringUtils.trimToEmpty(item.getKey());
            if (RESTRICTED_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
                throw new ServiceException("请求头 " + name + " 由系统管理，不允许手工设置");
            }
            headers.computeIfAbsent(name, key -> new ArrayList<>()).add(StringUtils.defaultString(item.getValue()));
        }
        if (StringUtils.isNotBlank(reqVO.getContentType()) && !containsHeader(headers, "Content-Type")) {
            headers.put("Content-Type", Collections.singletonList(reqVO.getContentType().trim()));
        }
        List<String> cookies = enabledItems(reqVO.getCookies()).stream()
                .map(item -> item.getKey().trim() + "=" + StringUtils.defaultString(item.getValue()))
                .collect(Collectors.toList());
        if (!cookies.isEmpty()) {
            headers.computeIfAbsent("Cookie", key -> new ArrayList<>()).add(String.join("; ", cookies));
        }
        return headers;
    }

    private String appendQueryParams(String url, List<DsApiTestExecuteReqVO.KeyValueItem> queryParams) {
        List<String> params = enabledItems(queryParams).stream()
                .map(item -> encode(item.getKey().trim()) + "=" + encode(StringUtils.defaultString(item.getValue())))
                .collect(Collectors.toList());
        if (params.isEmpty()) {
            return url;
        }
        int fragmentIndex = url.indexOf('#');
        String fragment = fragmentIndex >= 0 ? url.substring(fragmentIndex) : "";
        String baseUrl = fragmentIndex >= 0 ? url.substring(0, fragmentIndex) : url;
        String separator = baseUrl.contains("?") ? (baseUrl.endsWith("?") || baseUrl.endsWith("&") ? "" : "&") : "?";
        return baseUrl + separator + String.join("&", params) + fragment;
    }

    private String encode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (Exception ex) {
            throw new ServiceException("请求参数编码失败");
        }
    }

    private List<DsApiTestExecuteReqVO.KeyValueItem> enabledItems(List<DsApiTestExecuteReqVO.KeyValueItem> items) {
        if (items == null) {
            return Collections.emptyList();
        }
        return items.stream()
                .filter(item -> item != null && !Boolean.FALSE.equals(item.getEnabled()) && StringUtils.isNotBlank(item.getKey()))
                .collect(Collectors.toList());
    }

    private boolean containsHeader(Map<String, List<String>> headers, String name) {
        return headers.keySet().stream().anyMatch(key -> name.equalsIgnoreCase(key));
    }

    private DsApiTestExecuteRespVO baseResult(String traceId, String method, String requestUrl,
                                               Map<String, List<String>> requestHeaders) {
        DsApiTestExecuteRespVO result = new DsApiTestExecuteRespVO();
        result.setTraceId(traceId);
        DsApiTestExecuteRespVO.ActualRequest actualRequest = new DsApiTestExecuteRespVO.ActualRequest();
        actualRequest.setMethod(method);
        actualRequest.setUrl(maskSensitiveQuery(requestUrl));
        actualRequest.setHeaders(maskSensitiveHeaders(requestHeaders));
        result.setActualRequest(actualRequest);
        return result;
    }

    private void fillHttpResponse(DsApiTestExecuteRespVO result, HttpResponse response) throws IOException {
        int status = response.getStatus();
        result.setHttpStatus(status);
        HttpStatus httpStatus = HttpStatus.resolve(status);
        result.setStatusText(httpStatus == null ? "" : httpStatus.getReasonPhrase());
        result.setHeaders(copyHeaders(response.headers()));
        result.setCookies(response.getCookies().stream().map(HttpCookie::toString).collect(Collectors.toList()));
        result.setContentType(findHeader(result.getHeaders(), "Content-Type"));

        LimitedBody body = readLimited(response.bodyStream());
        long declaredSize = parseContentLength(result.getHeaders());
        result.setResponseSize(declaredSize >= 0 ? declaredSize : (long) body.bytes.length);
        result.setTruncated(body.truncated || declaredSize > MAX_RESPONSE_BYTES);
        result.setBinary(!isTextContent(result.getContentType()));
        result.setBody(Boolean.TRUE.equals(result.getBinary()) ? "" : new String(body.bytes, resolveCharset(result.getContentType())));
    }

    private Map<String, List<String>> copyHeaders(Map<String, List<String>> source) {
        Map<String, List<String>> target = new LinkedHashMap<>();
        if (source != null) {
            source.forEach((key, value) -> {
                if (key != null) {
                    target.put(key, value == null ? Collections.emptyList() : new ArrayList<>(value));
                }
            });
        }
        return target;
    }

    private LimitedBody readLimited(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return new LimitedBody(new byte[0], false);
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream(Math.min(MAX_RESPONSE_BYTES, 64 * 1024));
        byte[] buffer = new byte[BUFFER_SIZE];
        int total = 0;
        boolean truncated = false;
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            int writable = Math.min(read, MAX_RESPONSE_BYTES - total);
            if (writable > 0) {
                output.write(buffer, 0, writable);
                total += writable;
            }
            if (writable < read || total >= MAX_RESPONSE_BYTES) {
                truncated = inputStream.read() != -1 || writable < read;
                break;
            }
        }
        return new LimitedBody(output.toByteArray(), truncated);
    }

    private long parseContentLength(Map<String, List<String>> headers) {
        try {
            String value = findHeader(headers, "Content-Length");
            return StringUtils.isBlank(value) ? -1L : Long.parseLong(value);
        } catch (NumberFormatException ex) {
            return -1L;
        }
    }

    private String findHeader(Map<String, List<String>> headers, String name) {
        return headers.entrySet().stream()
                .filter(entry -> name.equalsIgnoreCase(entry.getKey()) && entry.getValue() != null && !entry.getValue().isEmpty())
                .map(entry -> entry.getValue().get(0))
                .findFirst()
                .orElse(null);
    }

    private boolean isTextContent(String contentType) {
        if (StringUtils.isBlank(contentType)) {
            return true;
        }
        String type = contentType.toLowerCase(Locale.ROOT);
        return type.startsWith("text/") || type.contains("json") || type.contains("xml")
                || type.contains("javascript") || type.contains("x-www-form-urlencoded") || type.contains("graphql");
    }

    private Charset resolveCharset(String contentType) {
        if (StringUtils.isNotBlank(contentType)) {
            for (String part : contentType.split(";")) {
                String value = part.trim();
                if (value.toLowerCase(Locale.ROOT).startsWith("charset=")) {
                    try {
                        return Charset.forName(value.substring("charset=".length()).trim().replace("\"", ""));
                    } catch (Exception ignored) {
                        return StandardCharsets.UTF_8;
                    }
                }
            }
        }
        return StandardCharsets.UTF_8;
    }

    private void fillRequestError(DsApiTestExecuteRespVO result, Exception ex, Integer timeoutSeconds) {
        String category = classifyError(ex);
        boolean timeout = "TIMEOUT".equals(category);
        result.setResultType(timeout ? "TIMEOUT" : "REQUEST_ERROR");
        result.setErrorCategory(category);
        result.setErrorSummary(timeout ? "请求超时：在 " + timeoutSeconds + " 秒内未收到响应" : errorSummary(category));
        result.setErrorDetail(limitText(rootMessage(ex), 500));
    }

    static String classifyError(Throwable throwable) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current instanceof SocketTimeoutException) {
                return "TIMEOUT";
            }
            if (current instanceof UnknownHostException) {
                return "DNS";
            }
            if (current instanceof ConnectException) {
                return "CONNECTION";
            }
            if (current instanceof SSLException) {
                return "TLS";
            }
            if (current instanceof IOException) {
                return "IO";
            }
        }
        return "OTHER";
    }

    private String errorSummary(String category) {
        switch (category) {
            case "DNS":
                return "域名解析失败，请检查请求地址";
            case "CONNECTION":
                return "无法连接目标服务，请检查地址、端口和服务状态";
            case "TLS":
                return "TLS/证书校验失败，请检查目标服务证书";
            case "IO":
                return "请求传输失败，请检查网络和目标服务状态";
            default:
                return "请求发送失败，请根据定位标识排查";
        }
    }

    private String rootMessage(Throwable throwable) {
        Throwable root = throwable;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return StringUtils.defaultIfBlank(root.getMessage(), root.getClass().getSimpleName());
    }

    private String limitText(String value, int maxLength) {
        return value != null && value.length() > maxLength ? value.substring(0, maxLength) : value;
    }

    static Map<String, List<String>> maskSensitiveHeaders(Map<String, List<String>> headers) {
        Map<String, List<String>> masked = new LinkedHashMap<>();
        headers.forEach((name, values) -> masked.put(name,
                isSensitiveName(name) ? Collections.singletonList("******") : new ArrayList<>(values)));
        return masked;
    }

    private String maskSensitiveQuery(String url) {
        int questionIndex = url.indexOf('?');
        if (questionIndex < 0) {
            return url;
        }
        int fragmentIndex = url.indexOf('#', questionIndex);
        String query = url.substring(questionIndex + 1, fragmentIndex < 0 ? url.length() : fragmentIndex);
        String maskedQuery = Arrays.stream(query.split("&", -1)).map(pair -> {
            int equalsIndex = pair.indexOf('=');
            String key = equalsIndex < 0 ? pair : pair.substring(0, equalsIndex);
            return isSensitiveName(key) ? key + "=******" : pair;
        }).collect(Collectors.joining("&"));
        return url.substring(0, questionIndex + 1) + maskedQuery
                + (fragmentIndex < 0 ? "" : url.substring(fragmentIndex));
    }

    private static boolean isSensitiveName(String name) {
        String lowerName = StringUtils.defaultString(name).toLowerCase(Locale.ROOT);
        return lowerName.equals("authorization") || lowerName.equals("cookie") || lowerName.equals("set-cookie")
                || lowerName.contains("token") || lowerName.contains("secret") || lowerName.contains("password")
                || lowerName.contains("api-key") || lowerName.contains("apikey") || lowerName.endsWith("key");
    }

    private void logResult(DsApiTestExecuteRespVO result, String requestUrl) {
        String safeUrl = requestUrl.contains("?") ? requestUrl.substring(0, requestUrl.indexOf('?')) : requestUrl;
        log.info("接口测试完成 traceId={}, method={}, url={}, resultType={}, httpStatus={}, errorCategory={}, durationMs={}",
                result.getTraceId(), result.getActualRequest().getMethod(), safeUrl, result.getResultType(),
                result.getHttpStatus(), result.getErrorCategory(), result.getDurationMs());
    }

    private static class LimitedBody {
        private final byte[] bytes;
        private final boolean truncated;

        private LimitedBody(byte[] bytes, boolean truncated) {
            this.bytes = bytes;
            this.truncated = truncated;
        }
    }

}
