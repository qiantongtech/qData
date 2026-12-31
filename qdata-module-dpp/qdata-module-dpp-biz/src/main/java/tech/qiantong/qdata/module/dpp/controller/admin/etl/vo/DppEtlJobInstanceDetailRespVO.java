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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.util.Date;
import java.util.List;

@Value
@Schema(description = "作业实例详情")
public class DppEtlJobInstanceDetailRespVO {
    BasicInfo basicInfo;
    Dag dag;
    List<Node> taskNodeList;

    @Getter
    @Setter
    public static class Execution {
        private String status;
        private String currentStatus;
        private String currentStatusName;
        private Date startTime;
        private Date endTime;
        private String duration;
        private Long durationSeconds;
    }

    @Getter
    @Setter
    public static class BasicInfo extends Execution {
        private Long id;
        private String name;
        private Long taskId;
        private String taskCode;
        private Integer taskVersion;
        private String commandType;
        private String catName;
        private String catPath;
        private String businessDate;
        private String createBy;
    }

    @Value
    public static class Dag {
        List<Location> locations;
        List<TaskDefinition> taskDefinitionList;
        List<Relation> taskRelationJson;
        boolean snapshotAvailable;
    }

    @Value
    public static class Location {
        String taskCode;
        double x;
        double y;
    }

    @Value
    public static class Relation {
        String preNodeCode;
        String postNodeCode;
    }

    @Value
    public static class TaskParams {
        String type;
        Long subTaskId;
    }

    @Getter
    @Setter
    public static class NodeExecution extends Execution {
        private Long nodeInstanceId;
        private Long subTaskInstanceId;
        private String taskTypeName;
        private String componentType;
        private Boolean enabled;
        private String releaseState;
        private String description;
        private String scriptType;
        private String sourceLabel;
        private String sourceType;
        private String sinkLabel;
        private String sinkType;
        private int retryTimes;
        private int executeCount;

        public boolean isLogAvailable() {
            return nodeInstanceId != null || subTaskInstanceId != null;
        }
    }

    @Getter
    @Setter
    public static class TaskDefinition extends NodeExecution {
        private String code;
        private String name;
        private String taskType;
        private Long version;
        private TaskParams taskParams;
    }

    @Getter
    @Setter
    public static class Node extends NodeExecution {
        private int sequence;
        private String connectionLabel;
        private String nodeCode;
        private String nodeName;
        private String taskType;
        private Long subTaskId;
        private String catName;
        private String personChargeName;
        private String contactNumber;
        private String createBy;
        private String createUserContactNumber;
        private Date createTime;
        private Double x;
        private Double y;
    }
}
