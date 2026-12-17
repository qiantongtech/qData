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

import lombok.extern.slf4j.Slf4j;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.dialect.OdpsDialect;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceDiagnosisReqVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceDiagnosisRespVO;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** ODPS Project与SQL只读能力诊断。 */
@Slf4j
class OdpsDatasourceDiagnoser {

    private final DataSourceFactory dataSourceFactory;
    private final DiagnosisResultBuilder resultBuilder;
    private final DiagnosisNetworkChecker networkChecker;
    private final DiagnosisBlockedItemAppender blockedItemAppender;

    OdpsDatasourceDiagnoser(DataSourceFactory dataSourceFactory, DiagnosisResultBuilder resultBuilder,
                            DiagnosisNetworkChecker networkChecker,
                            DiagnosisBlockedItemAppender blockedItemAppender) {
        this.dataSourceFactory = dataSourceFactory;
        this.resultBuilder = resultBuilder;
        this.networkChecker = networkChecker;
        this.blockedItemAppender = blockedItemAppender;
    }

    void diagnose(DaDatasourceDiagnosisRespVO result, DbQueryProperty property,
                  DaDatasourceDiagnosisReqVO request) {
        DiagnosisNetworkChecker.EndpointAddress endpoint =
                networkChecker.endpointAddress(property.getDatasourceConfig());
        if (endpoint != null) {
            if (!networkChecker.checkDns(result, endpoint.host)) {
                blockedItemAppender.appendRemaining(result, DbType.ODPS, "DNS_RESOLVE");
                return;
            }
            if (!networkChecker.checkTcp(result, endpoint.host, endpoint.port)) {
                blockedItemAppender.appendRemaining(result, DbType.ODPS, "TCP_CONNECT");
                return;
            }
        } else {
            resultBuilder.addWarn(result, "DNS_RESOLVE", "网络地址解析", "无法从配置中解析ODPS Endpoint",
                    "未单独验证Endpoint网络，但仍将通过SDK发起认证",
                    Collections.singletonList("检查endpoint配置是否包含有效域名"), 0L);
        }

        DbQuery dbQuery = null;
        String stage = "AUTHENTICATION";
        try {
            long authStartedAt = System.currentTimeMillis();
            dbQuery = dataSourceFactory.createDbQuery(property);
            if (!dbQuery.valid()) {
                throw new IllegalStateException("ODPS认证或Project访问校验未通过");
            }
            resultBuilder.addPass(result, "AUTHENTICATION", "AccessKey认证",
                    "ODPS AccessKey认证通过", authStartedAt);
            resultBuilder.addPass(result, "TARGET_RESOURCE_ACCESS", "Project访问",
                    "配置的Project存在且当前账号可以访问", authStartedAt);

            stage = "METADATA_READ";
            long metadataStartedAt = System.currentTimeMillis();
            List<DbTable> tables = dbQuery.getTables(property);
            resultBuilder.addPass(result, "RESOURCE_DISCOVERY", "表资源发现",
                    "成功获取Project表列表，共 " + tables.size() + " 张表", metadataStartedAt);
            String tableName = resolveTableName(request.getTableName(), tables);
            if (tableName == null) {
                appendNoTableWarnings(result);
            } else {
                List<DbColumn> columns = dbQuery.getTableColumns(property, tableName);
                resultBuilder.addPass(result, "STRUCTURE_READ", "字段结构读取",
                        "成功读取表 " + tableName + " 的 " + columns.size() + " 个字段", metadataStartedAt);
                stage = "TABLE_READ";
                checkRead(result, dbQuery, tableName);
            }
            appendWriteCapabilities(result, property, tableName);
        } catch (Exception exception) {
            handleFailure(result, exception, stage);
        } finally {
            closeQuietly(dbQuery);
        }
    }

    private void checkRead(DaDatasourceDiagnosisRespVO result, DbQuery dbQuery, String tableName) {
        long startedAt = System.currentTimeMillis();
        dbQuery.queryList("SELECT 1 FROM " + safeIdentifier(tableName) + " WHERE 1 = 0");
        resultBuilder.addPass(result, "TABLE_READ", "SQL查询权限",
                "ODPS零结果SQL执行成功，未下载或返回业务数据", startedAt);
    }

    private void handleFailure(DaDatasourceDiagnosisRespVO result, Exception exception, String stage) {
        if ("AUTHENTICATION".equals(stage)) {
            resultBuilder.addFailure(result, "AUTHENTICATION", "AccessKey认证/Project访问", exception,
                    "AUTHENTICATION_FAILED", "无法使用ODPS Project及相关数据能力");
            blockedItemAppender.appendRemaining(result, DbType.ODPS, "AUTHENTICATION");
        } else if ("TABLE_READ".equals(stage)) {
            resultBuilder.addFailure(result, "TABLE_READ", "SQL查询权限", exception,
                    "TABLE_READ_DENIED", "无法使用ODPS SQL读取目标表");
            appendUnverifiedDatabaseCapabilities(result, "ODPS读取诊断未通过");
        } else {
            resultBuilder.addFailure(result, "METADATA_READ", "Project元数据读取", exception,
                    "METADATA_READ_FAILED", "无法发现ODPS表及字段结构");
        }
    }

    private String resolveTableName(String requestedTable, List<DbTable> tables) {
        String tableName = trimToNull(requestedTable);
        return tableName == null && !tables.isEmpty() ? tables.get(0).getTableName() : tableName;
    }

    private void appendNoTableWarnings(DaDatasourceDiagnosisRespVO result) {
        resultBuilder.addWarn(result, "STRUCTURE_READ", "字段结构读取",
                "Project中未发现可用于验证结构的表", "元数据列表可用，但字段结构能力未确认",
                Collections.singletonList("指定Project中已有且具有读取权限的tableName后重试"), 0L);
        resultBuilder.addWarn(result, "TABLE_READ", "SQL查询权限",
                "未发现可用于读取验证的表", "数据读取能力尚未确认",
                Collections.singletonList("指定具有读取权限的tableName后重试"), 0L);
    }

    private void appendWriteCapabilities(DaDatasourceDiagnosisRespVO result,
                                         DbQueryProperty property, String tableName) {
        if (trimToNull(tableName) == null) {
            appendUnverifiedWriteCapabilities(result, "未指定目标表，无法执行权限检查");
            return;
        }
        try {
            Map<String, Boolean> permissions = OdpsDialect.checkPermissions(property, tableName);
            addPermissionCapability(result, "INSERT_PERMISSION", "INSERT写入",
                    permissions.get("INSERT_PERMISSION"), "无法执行追加写入和数据输出",
                    "由数据库管理员确认目标表INSERT权限");
            addPermissionCapability(result, "TRUNCATE_DELETE_PERMISSION", "TRUNCATE/DELETE",
                    permissions.get("TRUNCATE_DELETE_PERMISSION"), "无法执行全量清理和覆盖同步",
                    "由数据库管理员确认目标表TRUNCATE/DELETE权限");
        } catch (Exception exception) {
            appendUnverifiedWriteCapabilities(result, "ODPS授权接口调用失败，无法完成权限检查");
        }
    }

    private void appendUnverifiedWriteCapabilities(DaDatasourceDiagnosisRespVO result, String reason) {
        resultBuilder.addWarn(result, "INSERT_PERMISSION", "INSERT写入", reason,
                "无法确认追加写入和数据输出能力",
                Collections.singletonList("由数据库管理员确认目标表INSERT权限"), 0L);
        resultBuilder.addWarn(result, "TRUNCATE_DELETE_PERMISSION", "TRUNCATE/DELETE", reason,
                "无法确认全量清理和覆盖同步能力",
                Collections.singletonList("由数据库管理员确认目标表TRUNCATE/DELETE权限"), 0L);
    }

    private void addPermissionCapability(DaDatasourceDiagnosisRespVO result, String code, String name,
                                         Boolean allowed, String impact, String suggestion) {
        if (Boolean.TRUE.equals(allowed)) {
            resultBuilder.addPass(result, code, name, name + "权限检查通过", System.currentTimeMillis());
            return;
        }
        String message = Boolean.FALSE.equals(allowed)
                ? "当前账号缺少" + name + "权限"
                : "当前授权信息不足，无法确认" + name + "权限";
        resultBuilder.addWarn(result, code, name, message, impact,
                Collections.singletonList(suggestion), 0L);
    }

    private void appendUnverifiedDatabaseCapabilities(DaDatasourceDiagnosisRespVO result, String reason) {
        addUnverified(result, "INSERT_PERMISSION", "INSERT写入", reason, "无法确认追加写入和数据输出能力");
        addUnverified(result, "BATCH_WRITE_PERMISSION", "批量写入", reason, "无法确认批量数据输出能力");
        addUnverified(result, "UPDATE_UPSERT_PERMISSION", "UPDATE/UPSERT/MERGE", reason, "无法确认增量更新和数据合并能力");
        addUnverified(result, "TRUNCATE_DELETE_PERMISSION", "TRUNCATE/DELETE", reason, "无法确认全量清理和覆盖同步能力");
        addUnverified(result, "CREATE_PERMISSION", "CREATE建表", reason, "无法确认自动建表和模型物化能力");
        addUnverified(result, "ALTER_RENAME_DROP_PERMISSION", "ALTER/RENAME/DROP", reason, "无法确认表结构变更和全量替换能力");
        addUnverified(result, "CDC_PERMISSION", "CDC日志与复制权限", reason, "无法确认实时采集和增量同步能力");
    }

    private void addUnverified(DaDatasourceDiagnosisRespVO result, String code,
                               String name, String reason, String impact) {
        resultBuilder.addWarn(result, code, name, reason, impact,
                Collections.singletonList("指定目标表并由数据库管理员确认对应权限后重新诊断"), 0L);
    }

    private String safeIdentifier(String identifier) {
        if (identifier == null || !identifier.matches("[A-Za-z0-9_.$]+")) {
            throw new IllegalArgumentException("ODPS表名包含不安全字符");
        }
        return identifier;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void closeQuietly(DbQuery dbQuery) {
        if (dbQuery != null) {
            try {
                dbQuery.close();
            } catch (Exception exception) {
                log.debug("关闭ODPS诊断数据源失败", exception);
            }
        }
    }
}
