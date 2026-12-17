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
package tech.qiantong.qdata.module.ds.controller.admin.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "接口测试执行请求")
@Data
public class DsApiTestExecuteReqVO {

    @Schema(description = "来源 API 编号；自定义请求时为空")
    private Long apiId;

    @Schema(description = "HTTP 请求方法", example = "GET")
    @NotBlank(message = "请求方法不能为空")
    @Pattern(regexp = "(?i)GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS", message = "不支持当前请求方法")
    private String method;

    @Schema(description = "完整 HTTP/HTTPS 请求地址")
    @NotBlank(message = "请求地址不能为空")
    @Size(max = 8192, message = "请求地址长度不能超过 8192 个字符")
    @Pattern(regexp = "(?i)^https?://.+", message = "请求地址仅支持 HTTP/HTTPS 协议")
    private String url;

    @Valid
    @Size(max = 500, message = "查询参数不能超过 500 项")
    private List<KeyValueItem> queryParams = new ArrayList<>();

    @Valid
    @Size(max = 500, message = "请求头不能超过 500 项")
    private List<KeyValueItem> headers = new ArrayList<>();

    @Valid
    @Size(max = 500, message = "Cookie 不能超过 500 项")
    private List<KeyValueItem> cookies = new ArrayList<>();

    @Schema(description = "原始请求体")
    @Size(max = 10485760, message = "请求体不能超过 10 MB")
    private String body;

    @Schema(description = "请求体内容类型")
    @Size(max = 255, message = "内容类型长度不能超过 255 个字符")
    private String contentType;

    @Schema(description = "超时时间，单位秒", defaultValue = "30")
    @NotNull(message = "超时时间不能为空")
    @Min(value = 1, message = "超时时间不能小于 1 秒")
    @Max(value = 120, message = "超时时间不能超过 120 秒")
    private Integer timeoutSeconds = 30;

    @Schema(description = "是否跟随重定向", defaultValue = "false")
    @NotNull(message = "重定向设置不能为空")
    private Boolean followRedirect = false;

    @Data
    public static class KeyValueItem {

        @Schema(description = "是否启用", defaultValue = "true")
        private Boolean enabled = true;

        @Size(max = 512, message = "参数名称长度不能超过 512 个字符")
        private String key;

        @Size(max = 1048576, message = "参数值长度不能超过 1 MB")
        private String value;
    }
}
