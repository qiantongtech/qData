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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Schema(description = "接口测试执行结果")
@Data
public class DsApiTestExecuteRespVO {

    @Schema(description = "结果类型：RESPONDED、TIMEOUT、REQUEST_ERROR")
    private String resultType;

    private Integer httpStatus;
    private String statusText;
    private Long durationMs;
    private Long responseSize;
    private String body;
    private Map<String, List<String>> headers = new LinkedHashMap<>();
    private List<String> cookies = new ArrayList<>();
    private ActualRequest actualRequest;
    private String errorCategory;
    private String errorSummary;
    private String errorDetail;
    private String traceId;
    private Boolean truncated = false;
    private Boolean binary = false;
    private String contentType;

    @Data
    public static class ActualRequest {
        private String method;
        private String url;
        private Map<String, List<String>> headers = new LinkedHashMap<>();
    }
}
