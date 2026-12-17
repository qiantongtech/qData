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

package tech.qiantong.qdata.neo4j.repository;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tech.qiantong.qdata.neo4j.node.ColumnNode;

import java.util.List;

/** 表字段及字段级血缘的 Neo4j 操作。 */
@Repository
public interface ColumnRepository extends Neo4jRepository<ColumnNode, Long> {

    /**
     * 创建或补充字段节点
     * <p>
     * 根据表名、数据源地址和字段名合并字段节点，并建立表到字段的 {@code HAS_COLUMN} 关系。
     * 传入的字段元数据为空时保留节点中已有的属性值。
     *
     * @param tableName          字段所属表名
     * @param datasourceHostPort 字段所属数据源地址，格式为 host:port
     * @param columnName         字段名称
     * @param dataType           字段数据类型
     * @param columnComment      字段注释
     * @param dataLength         数据长度
     * @param dataPrecision      数据精度
     * @param dataScale          数据小数位数
     * @param colKey             是否为主键
     * @param colPosition        字段序号
     * @param nullable           是否允许为空
     * @param dataDefault        字段默认值
     */
    @Query("MERGE (tb:Table {tableName: $tableName, datasourceHostPort: $datasourceHostPort}) " +
            "MERGE (f:Column {columnName: $columnName, tableName: $tableName, datasourceHostPort: $datasourceHostPort}) " +
            "SET f.dataType = coalesce($dataType, f.dataType), " +
            "f.columnComment = coalesce($columnComment, f.columnComment), " +
            "f.dataLength = coalesce($dataLength, f.dataLength), " +
            "f.dataPrecision = coalesce($dataPrecision, f.dataPrecision), " +
            "f.dataScale = coalesce($dataScale, f.dataScale), " +
            "f.colKey = coalesce($colKey, f.colKey), " +
            "f.colPosition = coalesce($colPosition, f.colPosition), " +
            "f.nullable = coalesce($nullable, f.nullable), " +
            "f.dataDefault = coalesce($dataDefault, f.dataDefault) " +
            "MERGE (tb)-[:HAS_COLUMN]->(f)")
    void mergeColumn(@Param("tableName") String tableName,
                    @Param("datasourceHostPort") String datasourceHostPort,
                    @Param("columnName") String columnName,
                    @Param("dataType") String dataType,
                    @Param("columnComment") String columnComment,
                    @Param("dataLength") String dataLength,
                    @Param("dataPrecision") String dataPrecision,
                    @Param("dataScale") String dataScale,
                    @Param("colKey") Boolean colKey,
                    @Param("colPosition") Integer colPosition,
                    @Param("nullable") Boolean nullable,
                    @Param("dataDefault") String dataDefault);

    /**
     * 创建任务隔离的字段映射关系
     * <p>
     * 确保源表、目标表及两侧字段节点存在后，以任务编号隔离并合并字段映射关系。
     *
     * @param taskId          任务编号
     * @param type            任务类型
     * @param sourceTableName 源表名称
     * @param sourceHost      源表数据源地址
     * @param sourceColumnName 源字段名称
     * @param targetTableName 目标表名称
     * @param targetHost      目标表数据源地址
     * @param targetColumnName 目标字段名称
     * @param ordinal         字段映射顺序
     */
    @Query("MERGE (st:Table {tableName: $sourceTableName, datasourceHostPort: $sourceHost}) " +
            "MERGE (tt:Table {tableName: $targetTableName, datasourceHostPort: $targetHost}) " +
            "MERGE (sf:Column {columnName: $sourceColumnName, tableName: $sourceTableName, datasourceHostPort: $sourceHost}) " +
            "MERGE (tf:Column {columnName: $targetColumnName, tableName: $targetTableName, datasourceHostPort: $targetHost}) " +
            "MERGE (st)-[:HAS_COLUMN]->(sf) " +
            "MERGE (tt)-[:HAS_COLUMN]->(tf) " +
            "MERGE (sf)-[r:COLUMN_MAPS {taskId: $taskId}]->(tf) " +
            "SET r.sourceColumnName = $sourceColumnName, r.targetColumnName = $targetColumnName, " +
            "r.type = $type, " +
            "r.ordinal = $ordinal, " +
            "r.mappingKey = $sourceColumnName + '->' + $targetColumnName")
    void mergeColumnMapping(@Param("taskId") Long taskId,
                           @Param("type") String type,
                           @Param("sourceTableName") String sourceTableName,
                           @Param("sourceHost") String sourceHost,
                           @Param("sourceColumnName") String sourceColumnName,
                           @Param("targetTableName") String targetTableName,
                           @Param("targetHost") String targetHost,
                           @Param("targetColumnName") String targetColumnName,
                           @Param("ordinal") Integer ordinal);

    /**
     * 删除任务中已经移除的字段映射
     *
     * @param taskId     任务编号
     * @param mappingKeys 本次仍然有效的字段映射组合键
     */
    @Query("MATCH ()-[r:COLUMN_MAPS {taskId: $taskId}]->() " +
            "WHERE NOT r.mappingKey IN $mappingKeys " +
            "DELETE r")
    void deleteRemovedMappings(@Param("taskId") Long taskId,
                               @Param("mappingKeys") List<String> mappingKeys);

    /**
     * 删除任务的全部字段映射
     * <p>
     * 仅删除指定任务产生的字段映射关系，保留对应的表节点和字段节点。
     *
     * @param taskId 任务编号
     */
    @Query("MATCH ()-[r:COLUMN_MAPS {taskId: $taskId}]->() DELETE r")
    void deleteMappingsByTaskId(@Param("taskId") Long taskId);
}
