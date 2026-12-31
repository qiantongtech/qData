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

package tech.qiantong.qdata.api.seatunnel.httpClient;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import tech.qiantong.qdata.api.seatunnel.constants.SeaTunnelApiType;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel Zeta REST API 请求工具。基于 hutool，支持 Basic Auth 与 multipart 文件上传。
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Slf4j
@Component
public class SeaTunnelRequestUtils {

    private static String baseUrl;
    private static String username;
    private static String password;

    @Value("${seatunnel.base-url:http://127.0.0.1:8080}")
    public void setBaseUrl(String baseUrl) {
        SeaTunnelRequestUtils.baseUrl = baseUrl;
    }

    @Value("${seatunnel.username:}")
    public void setUsername(String username) {
        SeaTunnelRequestUtils.username = username;
    }

    @Value("${seatunnel.password:}")
    public void setPassword(String password) {
        SeaTunnelRequestUtils.password = password;
    }

    /**
     * 通用请求（返回单个对象）
     *
     * @param url         接口路径
     * @param method      请求方法
     * @param body        body 参数
     * @param params      url 拼接参数
     * @param resultClass 结果 class
     * @return 响应对象
     */
    public static <T> T request(String url, String method, Object body, Map<String, Object> params, Class<T> resultClass) {
        String responseBody = doRequest(url, method, body, params);
        if (StringUtils.isBlank(responseBody)) {
            return null;
        }
        return JSON.parseObject(responseBody, resultClass);
    }

    /**
     * 通用请求（返回带泛型的对象，如 StPageRespDTO&lt;T&gt;）
     *
     * @param url          接口路径
     * @param method       请求方法
     * @param body         body 参数
     * @param params       url 拼接参数
     * @param typeReference 结果类型引用
     * @return 响应对象
     */
    public static <T> T request(String url, String method, Object body, Map<String, Object> params, TypeReference<T> typeReference) {
        String responseBody = doRequest(url, method, body, params);
        if (StringUtils.isBlank(responseBody)) {
            return null;
        }
        return JSON.parseObject(responseBody, typeReference);
    }

    /**
     * 通用请求（返回 List）
     *
     * @param url          接口路径
     * @param method       请求方法
     * @param body         body 参数
     * @param params       url 拼接参数
     * @param elementClass 列表元素 class
     * @return 响应列表
     */
    public static <T> List<T> requestList(String url, String method, Object body, Map<String, Object> params, Class<T> elementClass) {
        String responseBody = doRequest(url, method, body, params);
        if (StringUtils.isBlank(responseBody)) {
            return null;
        }
        return JSON.parseArray(responseBody, elementClass);
    }

    /**
     * 通用请求（返回原始字符串，用于日志内容、Prometheus 指标等非 JSON 响应）
     *
     * @param url    接口路径
     * @param method 请求方法
     * @param body   body 参数
     * @param params url 拼接参数
     * @return 原始响应字符串
     */
    public static String requestString(String url, String method, Object body, Map<String, Object> params) {
        return doRequest(url, method, body, params);
    }

    /**
     * multipart 文件上传请求（用于 /submit-job/upload）
     *
     * @param url         接口路径
     * @param file        上传文件
     * @param params      url 拼接参数（restoreMode、restoreSourceJobId 等）
     * @param resultClass 结果 class
     * @return 响应对象
     */
    public static <T> T upload(String url, File file, Map<String, Object> params, Class<T> resultClass) {
        if (params != null && !params.isEmpty()) {
            url = appendParams(url, params);
        }
        HttpRequest request = HttpUtil.createRequest(Method.valueOf("POST"), baseUrl + url);
        applyAuth(request);
        request.form("config_file", file);
        HttpResponse response = request.execute();
        String responseBody = response.body();
        if (StringUtils.isBlank(responseBody)) {
            return null;
        }
        return JSON.parseObject(responseBody, resultClass);
    }

    /**
     * 执行请求，返回响应体字符串
     */
    private static String doRequest(String url, String method, Object body, Map<String, Object> params) {
        boolean jobControl = SeaTunnelApiType.SUBMIT_JOB.getUrl().equals(url) || SeaTunnelApiType.STOP_JOB.getUrl().equals(url);
        if (params != null && !params.isEmpty()) {
            url = appendParams(url, params);
        }
        // 日志列表给出各节点的绝对链接，不能再拼接集群地址。
        String requestUrl = url.startsWith("http://") || url.startsWith("https://") ? url : baseUrl + url;
        HttpRequest request = HttpUtil.createRequest(Method.valueOf(method), requestUrl).timeout(15000);
        applyAuth(request);
        if (body != null) {
            request.contentType("application/json").body(JSON.toJSONString(body));
        }
        try (HttpResponse response = request.execute()) {
            if (!response.isOk()) {
                int status = response.getStatus();
                // 参数或鉴权明确拒绝请求。超时、冲突、服务端错误不能推断控制指令未生效。
                if (jobControl && (status == 400 || status == 401 || status == 403 || status == 422)) {
                    throw new HttpClientErrorException(HttpStatus.valueOf(status));
                }
                throw new IllegalStateException("SeaTunnel 接口请求失败，HTTP 状态码：" + status);
            }
            return response.body();
        }
    }

    /**
     * 拼接 query 参数
     */
    private static String appendParams(String url, Map<String, Object> params) {
        String paramsStr = HttpUtil.toParams(params);
        return url.contains("?") ? url + "&" + paramsStr : url + "?" + paramsStr;
    }

    /**
     * 应用 Basic Auth（仅当配置了用户名时）
     */
    private static void applyAuth(HttpRequest request) {
        if (StringUtils.isNotBlank(username)) {
            request.basicAuth(username, StringUtils.defaultString(password));
        }
    }

    /**
     * 替换路径参数
     *
     * @param url   原始 url
     * @param name  占位符名（不含花括号）
     * @param value 值
     * @return 替换后的 url
     */
    public static String replacePath(String url, String name, String value) {
        return StringUtils.replace(url, "{" + name + "}", value);
    }
}
