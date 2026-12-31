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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** 整库实时表单。连接信息、选表结果、主键和执行脚本由后端解析。 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DppRealtimeSyncSaveReqVO {

    @Schema(description = "任务 ID，修改或暂存已有任务时必填")
    private Long id;
    @NotNull
    @Schema(description = "项目 ID")
    private Long projectId;
    @NotNull
    @Schema(description = "项目编码")
    private Long projectCode;
    @Size(max = 128)
    @Schema(description = "任务名称")
    private String name;
    @Size(max = 32)
    @Schema(description = "任务分类编码")
    private String catCode;
    @Size(max = 32)
    @Schema(description = "负责人")
    private String personCharge;
    @Size(max = 32)
    @Schema(description = "联系电话")
    private String contactNumber;
    @Size(max = 255)
    @Schema(description = "任务描述")
    private String description;
    @Schema(description = "整库实时同步固定为 1")
    private String processType = "1";
    @NotNull
    @Schema(description = "来源配置")
    private Endpoint<Source> source;
    @NotNull
    @Schema(description = "目标配置")
    private Endpoint<Sink> sink;
    @NotNull
    @Schema(description = "运行参数")
    private RunConfig runConfig = new RunConfig();

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Endpoint<T> {
        @Schema(description = "向导连接器标识，保存时按数据源类型确定")
        private String connectorId;
        @Schema(description = "数据源及业务参数")
        private T config;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Datasource {
        @Schema(description = "当前项目内的数据源 ID")
        private Long datasourceId;
        @Schema(description = "数据源名称，由服务端回填")
        private String datasourceName;
        @Schema(description = "数据源类型，选择连接后以服务端为准")
        private String datasourceType;
        @Schema(description = "允许的连接器高级参数")
        private List<Option> advancedConfig = Collections.emptyList();
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Option {
        @Schema(description = "高级参数名")
        private String name;
        @Schema(description = "参数值")
        private String value;
        @Schema(description = "参数描述，仅用于表单回显")
        private String description;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Source extends Datasource {
        @Schema(description = "库名或库名.模式名")
        private String database;
        @Schema(description = "同步范围，all 全部表，selected 指定表")
        private String syncScope = "selected";
        @Schema(description = "指定表模式下的来源表名")
        private List<String> selectedTables = Collections.emptyList();
        @Schema(description = "按来源表名指定快照分片主键列")
        private Map<String, String> tableOverrides = Collections.emptyMap();
        @Schema(description = "按来源表名设置的行过滤条件，不含 WHERE")
        private Map<String, String> tableFilters;
        @Schema(description = "读取方式，initial 首次全量加增量，incremental 仅增量")
        private String readMode = "initial";
        @Schema(description = "仅增量起点，latest、earliest 或 timestamp，以来源能力为准")
        private String startPoint = "latest";
        @Schema(description = "指定增量时间，未带时区时按北京时间解析")
        private String startTime;
        @Schema(description = "MySQL CDC 采集标识或连续区间，数量不小于来源并行度")
        private String serverId;
        @Schema(description = "快照并行读取，仅首次全量加增量时生效", defaultValue = "true")
        private Boolean enableConcurrentRead = true;
        @Schema(description = "快照分片行数，默认 8096")
        private Integer splitSize = 8096;
        @Schema(description = "快照每批读取行数，默认 1024")
        private Integer fetchSize = 1024;
        // 先保留 JSON 数值类型，避免请求反序列化时把 1.5 截断为 1。
        @Schema(description = "增量读取并行度，独立于运行配置的来源并行度", type = "integer", format = "int32", minimum = "1", defaultValue = "1")
        private Number incrementalParallelism = 1;
        @Schema(description = "每秒读取行数，留空或 0 不限速")
        private Integer readRate;
        @Schema(description = "监听的行变更事件，INSERT、UPDATE、DELETE")
        private List<String> captureEvents = Arrays.asList("INSERT", "UPDATE", "DELETE");
        @Schema(description = "是否同步已选表的字段变更")
        private boolean syncDDL;
        @Schema(description = "需要同步的字段变更类型")
        private List<String> ddlEvents = Collections.singletonList("add.column");
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Sink extends Datasource {
        @Schema(description = "目标库名或库名.模式名")
        private String targetDatabase;
        @Schema(description = "目标模式，与库名分开选择时填写")
        private String targetSchema;
        @Schema(description = "表名规则，same、prefix、suffix 或 both")
        private String namingRule = "same";
        @Schema(description = "目标表名前缀")
        private String prefix;
        @Schema(description = "目标表名后缀")
        private String suffix;
        @Schema(description = "来源表名大小写转换，KEEP、LOWER 或 UPPER")
        private String caseMode = "KEEP";
        @Schema(description = "建表方式，existing 使用已有表，auto 自动建表")
        private String tableStructure;
        @Schema(description = "写入方式，默认按主键更新 upsert，追加 append 仅允许监听新增")
        private String writeMode = "upsert";
        @Schema(description = "每批写入行数")
        private int batchSize = 1000;
        @Schema(description = "批次间隔，单位毫秒，0 表示不等待")
        private Integer batchInterval;
        @Schema(description = "写入失败重试次数")
        private int retryTimes = 3;

        // 旧草稿可能同时带有两套字段，始终以整库离线表单使用的字段为准。
        public void setTableMode(String tableMode) {
            if (tableStructure == null) {
                tableStructure = tableMode;
            }
        }

        public void setFlushInterval(Integer flushInterval) {
            if (batchInterval == null) {
                batchInterval = flushInterval;
            }
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RunConfig {
        @Schema(description = "作业并行度")
        private int parallelism = 1;
        @Schema(description = "来源并行度")
        private int sourceParallelism = 1;
        @Schema(description = "目标并行度")
        private int sinkParallelism = 1;
        @Schema(description = "是否启用检查点")
        private boolean checkpointEnabled = true;
        @Schema(description = "检查点间隔，单位秒")
        private int checkpointInterval = 30;
        @Schema(description = "检查点超时，单位秒")
        private int checkpointTimeout = 180;
        @Schema(description = "是否启用作业失败重试")
        private boolean autoRestore = true;
        @Schema(description = "作业最大重试次数")
        private int maxRestoreTimes = 3;
        @Schema(description = "作业重试间隔，单位秒")
        private int restoreDelay = 30;
    }
}
