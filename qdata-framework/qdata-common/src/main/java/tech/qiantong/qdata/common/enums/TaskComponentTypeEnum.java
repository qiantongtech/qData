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

package tech.qiantong.qdata.common.enums;

import lombok.Generated;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;

/**
 * <P>
 * Purpose: Task component type enumeration
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-12 16:40
 **/

public enum TaskComponentTypeEnum {
    DB_READER("1", "数据库输入", "READER"),
    EXCEL_READER("2", "Excel输入", "READER"),
    KAFKA_READER("3", "Kafka输入", "READER"),
    CSV_READER("4", "csv输入", "READER"),
    HIVE_READER("5", "Hive输入", "READER"),
    HDFS_READER("6", "HDFS输入", "READER"),
    API_READER("7", "API输入", "READER"),
    MONGODB_READER("8", "MONGODB输入", "READER"),
    REDIS_READER("9", "Redis输入", "READER"),
    RABBITMQ_READER("10", "RabbitMQ输入", "READER"),
    ROCKETMQ_READER("11", "RocketMQ输入", "READER"),
    FTP_READER("FTP_READER", "FTP输入", "READER"),
    TDENGINE_READER("TDENGINE_READER", "TDengine输入", "READER"),
    WEBSERVICE_READER("WEBSERVICE_READER", "WebService输入", "READER"),
    ODPS_READER("ODPS_READER", "ODPS输入", "READER"),
    JSONL_READER("JSONL_READER", "JSONL输入", "READER"),
    STRING_REPLACE("21", "字符串替换", "CLEAN"),
    SELECT_FIELDS("22", "字段选择", "CLEAN"),
    SET_FIELD_VALUE("23", "设置字段值", "CLEAN"),
    SPARK_CLEAN("31", "SPARK清洗", "CLEAN"),
    FIELD_MERGING("32", "字段合并", "CLEAN"),
    FIELD_REPLACEMENT("33", "字段替换", "CLEAN"),
    SORT_RECORD("34", "排序记录", "CLEAN"),
    FIELD_SPLIT("35", "字段拆分", "CLEAN"),
    TRANSITION1("36", "转换1", "CLEAN"),
    TRANSITION2("37", "转换2", "CLEAN"),
    TRANSITION3("38", "转换3", "CLEAN"),
    FIELD_DERIVATION("39", "字段派生器", "CLEAN"),
    DATA_DEDUPLICATION("40", "数据去重", "CLEAN"),
    ADD_SEQUENCE("41", "ID生成器", "CLEAN"),
    PIVOT("42", "行转列", "CLEAN"),
    UNPIVOT("43", "列转行", "CLEAN"),
    FIELD_ENCRYPTION("44", "字段加密", "CLEAN"),
    FIELD_DECRYPTION("45", "字段解密", "CLEAN"),
    FIELD_CALCULATOR("46", "字段计算器", "CLEAN"),
    VALUE_MAP("47", "值映射", "CLEAN"),
    ADD_CONSTANT("48", "增加常量", "CLEAN"),
    VALUE_RANGE("49", "数值范围", "CLEAN"),
    STRING_OPERATION("50", "字符串操作", "CLEAN"),
    JOIN("60", "Join组件", "CLEAN"),
    JAVA_SCRIPT("JAVA_SCRIPT", "java脚本", "SCRIPT"),
    SQL_DEV("51", "SQL开发", "DEV"),
    PROCEDURE_DEV("52", "存储过程开发", "DEV"),
    SPARK_SQL_DEV("53", "SparkSql开发", "DEV"),
    SHELL_DEV("54", "SHELL开发", "DEV"),
    SPARK_JAR_DEV("SPARK_JAR_DEV", "Spark JAR", "DEV"),
    FLINK_JAR_DEV("FLINK_JAR_DEV", "Flink JAR", "DEV"),
    FLINK_DEV("55", "FLINE开发", "DEV"),
    SUB_PROCESS("71", "子任务", (String)null),
    DB_WRITER("91", "数据库输出", "WRITER"),
    HIVE_WRITER("92", "Hive输出", "WRITER"),
    HDFS_WRITER("93", "HDFS输出", "WRITER"),
    MONGODB_WRITER("94", "MONGODB输出", "WRITER"),
    REDIS_WRITER("95", "Redis输出", "WRITER"),
    RABBITMQ_WRITER("96", "RabbitMQ输出", "WRITER"),
    ROCKETMQ_WRITER("ROCKETMQ_WRITER", "RocketMQ输出", "WRITER"),
    KAFKA_WRITER("KAFKA_WRITER", "Kafka输出", "WRITER"),
    FTP_WRITER("FTP_WRITER", "FTP输出", "WRITER"),
    ODPS_WRITER("ODPS_WRITER", "ODPS输出", "WRITER"),
    ALL_DB_SYNC("ALL_DB_SYNC", "整库同步", "ALL_DB_SYNC"),
    OFFLINE_DB_SYNC("OFFLINE_DB_SYNC", "离线同步", "OFFLINE_DB_SYNC"),
    REAL_TIME_DB_SYNC("REAL_TIME_DB_SYNC", "实时同步", "REAL_TIME_DB_SYNC"),
    SUB_TASK("SUB_TASK", "子任务", "SUB_TASK"),
    CONDITION_DISTRIBUTE("CONDITION_DISTRIBUTE", "条件分发", "CONDITION_DISTRIBUTE"),
    CUSTOM_AUTH("CUSTOM_AUTH", "自定义token认证", "CUSTOM_AUTH"),
    HTTP("999", "HTTP", "OTHER");

    private final String code;
    private final String name;
    private final String type;

    private TaskComponentTypeEnum(String code, String name, String type) {
        this.code = code;
        this.name = name;
        this.type = type;
    }

    public static TaskComponentTypeEnum findEnumByType(String type) {
        for(TaskComponentTypeEnum var4 : values()) {
            if (var4.getCode().toUpperCase(Locale.ROOT).equals(type.toUpperCase(Locale.ROOT))) {
                return var4;
            }
        }

        throw new IllegalArgumentException("TaskComponentType Not Supported: " + type);
    }

    public boolean isReader() {
        return this.type == null ? false : StringUtils.equals("READER", this.type);
    }

    public boolean isWriter() {
        return this.type == null ? false : StringUtils.equals("WRITER", this.type);
    }

    public boolean isScript() {
        return this.type == null ? false : StringUtils.equals("SCRIPT", this.type);
    }

    public boolean isSubTask() {
        return this.type == null ? false : StringUtils.equals("SUB_TASK", this.type);
    }

    public boolean isConditionDistribute() {
        return this.type == null ? false : StringUtils.equals("CONDITION_DISTRIBUTE", this.type);
    }

    public boolean isCustomAuth() {
        return this.type == null ? false : StringUtils.equals("CUSTOM_AUTH", this.type);
    }

    @Generated
    public String getCode() {
        return this.code;
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public String getType() {
        return this.type;
    }
}
