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

package tech.qiantong.qdata.module.da.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "数据源诊断 Response VO")
@Data
public class DaDatasourceDiagnosisRespVO {

    private String diagnosisId;
    private String datasourceType;
    private String diagnosisMode;
    private Boolean fullySupported;
    private String overallStatus;
    private String primaryErrorCode;
    private String message;
    private String rawError;
    private Long durationMs;
    private Date checkedAt;
    private Integer normalCount = 0;
    private Integer warningCount = 0;
    private Integer errorCount = 0;
    private Integer totalCount = 0;
    private List<Group> groups = new ArrayList<>();

    @Data
    public static class Item {
        private String checkCode;
        private String checkName;
        private String checkContent;
        private String status;
        /** 是否真实执行了该项检查；false表示因前置检查失败而直接判定未通过。 */
        private Boolean executed;
        private String message;
        private String impact;
        private List<String> suggestions = new ArrayList<>();
        private Long durationMs;
    }

    @Data
    public static class Group {
        private String groupCode;
        private String groupName;
        private String description;
        private String status;
        private Integer normalCount = 0;
        private Integer warningCount = 0;
        private Integer errorCount = 0;
        private Integer totalCount = 0;
        private List<Item> items = new ArrayList<>();
    }

}
