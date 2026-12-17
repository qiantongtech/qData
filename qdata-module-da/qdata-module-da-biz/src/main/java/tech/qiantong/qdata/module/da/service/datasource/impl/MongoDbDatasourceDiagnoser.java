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
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceDiagnosisReqVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceDiagnosisRespVO;
import java.util.Collections;
import java.util.List;
/**
 * MongoDB连接、目标数据库和集合元数据诊断。
 *
 * @author chentangwen
 */
class MongoDbDatasourceDiagnoser {
    private final DataSourceFactory dataSourceFactory;
    private final DiagnosisResultBuilder resultBuilder;
    private final DiagnosisBlockedItemAppender blockedItemAppender;
    MongoDbDatasourceDiagnoser(DataSourceFactory dataSourceFactory, DiagnosisResultBuilder resultBuilder,
                               DiagnosisBlockedItemAppender blockedItemAppender) {
        this.dataSourceFactory = dataSourceFactory;
        this.resultBuilder = resultBuilder;
        this.blockedItemAppender = blockedItemAppender;
    }
    void diagnose(DaDatasourceDiagnosisRespVO result, DbQueryProperty property,
                  DaDatasourceDiagnosisReqVO reqVO) {
        DbQuery dbQuery = null;
        try {
            long authStartedAt = System.currentTimeMillis();
            dbQuery = dataSourceFactory.createDbQuery(property);
            if (dbQuery == null || !dbQuery.valid()) {
                throw new IllegalStateException("MongoDB账号认证或PING检查未通过");
            }
            resultBuilder.addPass(result, "AUTHENTICATION", "账号认证",
                    "MongoDB账号认证及PING检查通过", authStartedAt);
            long resourceStartedAt = System.currentTimeMillis();
            List<DbTable> collections = dbQuery.getTables(property.getDbName());
            int collectionCount = collections == null ? 0 : collections.size();
            resultBuilder.addPass(result, "TARGET_RESOURCE_ACCESS", "数据库访问",
                    "MongoDB数据库 " + property.getDbName() + " 可以访问，已发现 "
                            + collectionCount + " 个集合", resourceStartedAt);
            long metadataStartedAt = System.currentTimeMillis();
            String requestedCollection = trimToNull(reqVO == null ? null : reqVO.getTableName());
            DbTable collection = findCollection(collections, requestedCollection);
            if (requestedCollection != null && collection == null) {
                resultBuilder.addFailure(result, "METADATA_READ", "集合元数据读取",
                        new IllegalArgumentException("指定集合不存在或当前账号不可见: " + requestedCollection),
                        "METADATA_READ_FAILED", "无法读取指定集合的元数据");
                return;
            }
            resultBuilder.addPass(result, "METADATA_READ", "集合元数据读取",
                    requestedCollection == null
                            ? "可以发现MongoDB集合列表"
                            : "可以发现指定集合 " + collection.getTableName(), metadataStartedAt);
            if (collection != null && requestedCollection != null) {
                checkCollectionStructure(result, dbQuery, property, collection.getTableName());
            }
        } catch (RuntimeException exception) {
            if (!hasCheck(result, "AUTHENTICATION")) {
                resultBuilder.addFailure(result, "AUTHENTICATION", "账号认证", exception,
                        "AUTHENTICATION_FAILED", "认证失败时无法访问MongoDB数据库");
                blockedItemAppender.appendRemaining(result, DbType.MONGODB, "AUTHENTICATION");
            } else if (!hasCheck(result, "TARGET_RESOURCE_ACCESS")) {
                resultBuilder.addFailure(result, "TARGET_RESOURCE_ACCESS", "数据库访问", exception,
                        "TARGET_RESOURCE_ACCESS_DENIED", "无法访问配置的MongoDB数据库");
                blockedItemAppender.appendRemaining(result, DbType.MONGODB, "TARGET_RESOURCE_ACCESS");
            } else {
                resultBuilder.addFailure(result, "METADATA_READ", "集合元数据读取", exception,
                        "METADATA_READ_FAILED", "无法读取MongoDB集合元数据");
            }
        } finally {
            closeQuietly(dbQuery);
        }
    }
    private void checkCollectionStructure(DaDatasourceDiagnosisRespVO result, DbQuery dbQuery,
                                          DbQueryProperty property, String collectionName) {
        long startedAt = System.currentTimeMillis();
        List<DbColumn> columns;
        try {
            columns = dbQuery.getTableColumns(property.getDbName(), collectionName);
        } catch (RuntimeException exception) {
            resultBuilder.addFailure(result, "STRUCTURE_READ", "字段结构读取", exception,
                    "METADATA_STRUCTURE_READ_DENIED", "无法读取集合字段结构");
            return;
        }
        if (columns == null || columns.isEmpty()) {
            resultBuilder.addWarn(result, "STRUCTURE_READ", "字段结构读取",
                    "集合 " + collectionName + " 暂无可推断字段",
                    "集合为空时无法确认字段类型和主键结构",
                    Collections.singletonList("向集合写入一条测试文档后重新诊断"),
                    System.currentTimeMillis() - startedAt);
            return;
        }
        resultBuilder.addPass(result, "STRUCTURE_READ", "字段结构读取",
                "成功读取集合 " + collectionName + " 的 " + columns.size() + " 个字段", startedAt);
    }
    private DbTable findCollection(List<DbTable> collections, String requestedCollection) {
        if (collections == null || collections.isEmpty() || requestedCollection == null) {
            return null;
        }
        for (DbTable collection : collections) {
            if (collection != null && requestedCollection.equalsIgnoreCase(collection.getTableName())) {
                return collection;
            }
        }
        return null;
    }
    private boolean hasCheck(DaDatasourceDiagnosisRespVO result, String checkCode) {
        return result.getGroups().stream()
                .flatMap(group -> group.getItems().stream())
                .anyMatch(item -> checkCode.equals(item.getCheckCode()));
    }
    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
    private void closeQuietly(DbQuery dbQuery) {
        if (dbQuery == null) {
            return;
        }
        try {
            dbQuery.close();
        } catch (RuntimeException ignored) {
            // 关闭连接失败不覆盖诊断结果。
        }
    }
}
