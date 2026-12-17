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
package tech.qiantong.qdata.module.da.service.datasource.impl;

import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceDiagnosisRespVO;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 深度诊断前置项失败时，补齐后续未实际执行的检查项。
 */
class DiagnosisBlockedItemAppender {

    private static final List<CheckDefinition> JDBC_CHECKS = Collections.unmodifiableList(Arrays.asList(
            check("CONFIG_VALIDATION", "连接配置"),
            check("DNS_RESOLVE", "网络地址解析"),
            check("TCP_CONNECT", "端口连通性"),
            check("AUTHENTICATION", "账号认证"),
            check("TARGET_RESOURCE_ACCESS", "目标资源访问"),
            check("METADATA_READ", "元数据读取"),
            check("STRUCTURE_READ", "字段结构读取"),
            check("EXTENDED_METADATA", "扩展属性读取"),
            check("TABLE_READ", "库表读取权限"),
            check("ACCOUNT_PERMISSION", "账号角色与权限"),
            check("INSERT_PERMISSION", "INSERT写入"),
            check("BATCH_WRITE_PERMISSION", "批量写入"),
            check("UPDATE_UPSERT_PERMISSION", "UPDATE/UPSERT/MERGE"),
            check("TRUNCATE_DELETE_PERMISSION", "TRUNCATE/DELETE"),
            check("CREATE_PERMISSION", "CREATE建表"),
            check("ALTER_RENAME_DROP_PERMISSION", "ALTER/RENAME/DROP"),
            check("CDC_PERMISSION", "CDC日志与复制权限")
    ));

    private static final List<CheckDefinition> FILE_CHECKS = Collections.unmodifiableList(Arrays.asList(
            check("CONFIG_VALIDATION", "连接配置"),
            check("DNS_RESOLVE", "网络地址解析"),
            check("TCP_CONNECT", "端口连通性"),
            check("AUTHENTICATION", "身份认证"),
            check("TARGET_RESOURCE_ACCESS", "业务目录访问"),
            check("RESOURCE_DISCOVERY", "文件发现"),
            check("FILE_PROPERTIES", "文件属性读取"),
            check("FILE_READ", "文件内容读取"),
            check("FILE_UPLOAD", "文件上传"),
            check("DIRECTORY_CREATE", "目录创建"),
            check("FILE_RENAME", "文件重命名"),
            check("FILE_DELETE", "文件删除")
    ));

    private static final List<CheckDefinition> ODPS_CHECKS = Collections.unmodifiableList(Arrays.asList(
            check("CONFIG_VALIDATION", "连接配置"),
            check("DNS_RESOLVE", "网络地址解析"),
            check("TCP_CONNECT", "端口连通性"),
            check("AUTHENTICATION", "AccessKey认证"),
            check("TARGET_RESOURCE_ACCESS", "Project访问"),
            check("RESOURCE_DISCOVERY", "表资源发现"),
            check("STRUCTURE_READ", "字段结构读取"),
            check("TABLE_READ", "SQL查询权限"),
            check("INSERT_PERMISSION", "Tunnel上传/作业提交"),
            check("TRUNCATE_DELETE_PERMISSION", "TRUNCATE全量处理")
    ));

    private static final List<CheckDefinition> NEO4J_CHECKS = Collections.unmodifiableList(Arrays.asList(
            check("CONFIG_VALIDATION", "连接配置"),
            check("DNS_RESOLVE", "网络地址解析"),
            check("TCP_CONNECT", "端口连通性"),
            check("AUTHENTICATION", "账号认证")
    ));

    private static final List<CheckDefinition> MILVUS_CHECKS = Collections.unmodifiableList(Arrays.asList(
            check("CONFIG_VALIDATION", "连接配置"),
            check("DNS_RESOLVE", "网络地址解析"),
            check("TCP_CONNECT", "端口连通性"),
            check("AUTHENTICATION", "账号认证")
    ));

    private static final List<CheckDefinition> REDIS_CHECKS = Collections.unmodifiableList(Arrays.asList(
            check("CONFIG_VALIDATION", "连接配置"),
            check("DNS_RESOLVE", "网络地址解析"),
            check("TCP_CONNECT", "端口连通性"),
            check("AUTHENTICATION", "账号认证")
    ));

    private static final List<CheckDefinition> MONGODB_CHECKS = Collections.unmodifiableList(Arrays.asList(
            check("CONFIG_VALIDATION", "连接配置"),
            check("DNS_RESOLVE", "网络地址解析"),
            check("TCP_CONNECT", "端口连通性"),
            check("AUTHENTICATION", "账号认证"),
            check("TARGET_RESOURCE_ACCESS", "数据库访问"),
            check("METADATA_READ", "集合元数据读取"),
            check("STRUCTURE_READ", "字段结构读取")
    ));

    private static final List<CheckDefinition> PROTOCOL_CHECKS = Collections.unmodifiableList(Arrays.asList(
            check("CONFIG_VALIDATION", "连接配置"),
            check("DNS_RESOLVE", "网络地址解析"),
            check("TCP_CONNECT", "端口连通性"),
            check("AUTHENTICATION", "账号认证"),
            check("TARGET_RESOURCE_ACCESS", "目标资源访问")
    ));

    private final DiagnosisResultBuilder resultBuilder;

    DiagnosisBlockedItemAppender(DiagnosisResultBuilder resultBuilder) {
        this.resultBuilder = resultBuilder;
    }

    void appendRemaining(DaDatasourceDiagnosisRespVO result, DbType dbType,
                         String failedCheckCode) {
        List<CheckDefinition> definitions = definitions(dbType);
        int failedIndex = indexOf(definitions, failedCheckCode);
        if (failedIndex < 0) {
            return;
        }
        String failedCheckName = definitions.get(failedIndex).name;
        for (int index = failedIndex + 1; index < definitions.size(); index++) {
            CheckDefinition definition = definitions.get(index);
            if (skipForDbType(dbType, definition.code)) {
                continue;
            }
            resultBuilder.addBlockedFailure(result, definition.code, definition.name,
                    failedCheckName + "未通过，未执行" + definition.name,
                    "前置检查未通过，无法验证该项能力",
                    Collections.singletonList("请先处理" + failedCheckName + "问题后重新诊断"));
        }
    }

    private List<CheckDefinition> definitions(DbType dbType) {
        if (dbType == DbType.HDFS || dbType == DbType.FTP || dbType == DbType.OSS_ALIYUN) {
            return FILE_CHECKS;
        }
        if (dbType == DbType.ODPS) {
            return ODPS_CHECKS;
        }
        if (dbType == DbType.REDIS) {
            return REDIS_CHECKS;
        }
        if (dbType == DbType.MONGODB) {
            return MONGODB_CHECKS;
        }
        if (dbType == DbType.KAFKA || dbType == DbType.RABBITMQ
                || dbType == DbType.TDENGINE || dbType == DbType.INFLUXDB) {
            return PROTOCOL_CHECKS;
        }
        return JDBC_CHECKS;
    }

    private boolean skipForDbType(DbType dbType, String checkCode) {
        return "UPDATE_UPSERT_PERMISSION".equals(checkCode)
                && (dbType == DbType.DORIS || dbType == DbType.CLICK_HOUSE
                || dbType == DbType.STAR_ROCKS);
    }

    private int indexOf(List<CheckDefinition> definitions, String code) {
        for (int index = 0; index < definitions.size(); index++) {
            if (definitions.get(index).code.equals(code)) {
                return index;
            }
        }
        return -1;
    }

    private static CheckDefinition check(String code, String name) {
        return new CheckDefinition(code, name);
    }

    private static final class CheckDefinition {
        private final String code;
        private final String name;

        private CheckDefinition(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }
}
