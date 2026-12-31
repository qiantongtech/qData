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

package tech.qiantong.qdata.module.dpp.controller.admin.etl.vo;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Data
public class DppShellConfig {
    @NotBlank(message = "{dpp.shell.scriptRequired}")
    @Size(max = 131072)
    private String rawScript;

    @Size(max = 100)
    private List<String> arguments = new ArrayList<>();

    @Size(max = 50)
    private List<Parameter> globalParams = new ArrayList<>();

    @Size(max = 50)
    private List<Parameter> localParams = new ArrayList<>();

    @Min(1)
    @Max(1440)
    private int timeout = 10;

    @Min(0)
    @Max(10)
    private int failRetryTimes;

    @Min(1)
    @Max(60)
    private int failRetryInterval = 1;

    @Size(max = 80)
    private String crontab;

    @Size(max = 64)
    private String environment = "default";

    @Size(max = 64)
    private String timezoneId = "Asia/Shanghai";

    @Size(max = 19)
    private String scheduleStart;

    @Size(max = 19)
    private String scheduleEnd;

    private String failureStrategy = "CONTINUE";

    private String executionType = "SERIAL_WAIT";

    @Valid
    private TaskInfo task;

    @Data
    public static class TaskInfo {
        @NotBlank
        @Size(max = 50)
        private String name;
        @NotBlank
        private String catCode;
        @NotBlank
        private String personCharge;
        private String contactNumber;
        @Size(max = 256)
        private String description;
    }

    @Data
    public static class Parameter {
        private String prop;
        private String direct;
        private String value;
    }
}
