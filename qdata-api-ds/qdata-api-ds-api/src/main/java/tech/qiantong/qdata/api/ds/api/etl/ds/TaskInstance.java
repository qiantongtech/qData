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

/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package tech.qiantong.qdata.api.ds.api.etl.ds;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.common.enums.Flag;
import tech.qiantong.qdata.common.enums.Priority;
import tech.qiantong.qdata.common.enums.TaskExecutionStatus;

import java.io.Serializable;
import java.util.Date;

/**
 * Task instance
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TaskInstance implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * Task instance name
     */
    private String name;

    /**
     * Task type
     */
    private String taskType;

    /**
     * Process instance id
     */
    private Long processInstanceId;

    /**
     * Process instance name
     */
    private String processInstanceName;

    /**
     * Project code
     */
    private String projectCode;

    /**
     * Task code
     */
    private String taskCode;

    /**
     * Task definition version
     */
    private int taskDefinitionVersion;

    /**
     * State
     */
    private TaskExecutionStatus state;


    /**
     * Submit time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;

    /**
     * Task start time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * Task end time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * Worker host assigned by the scheduler
     */
    private String host;

    /**
     * Execute path
     */
    private String executePath;

    /**
     * Log path
     */
    private String logPath;

    /**
     * Retry times
     */
    private int retryTimes;

    /**
     * Process instance
     */
    private ProcessInstance processInstance;

    /**
     * Process definition
     */
    private ProcessDefinition processDefine;

    /**
     * Task definition
     */
    private TaskDefinition taskDefine;

    /**
     * flag
     */
    private Flag flag;

    /**
     * Priority
     */
    private Priority taskInstancePriority;


    /**
     * Delay time (minutes)
     */
    private int delayTime;

    /**
     * Task parameters
     */
    private String taskParams;

    /**
     * CPU quota
     */
    private Integer cpuQuota;

    /**
     * Maximum memory
     */
    private Integer memoryMax;
}
