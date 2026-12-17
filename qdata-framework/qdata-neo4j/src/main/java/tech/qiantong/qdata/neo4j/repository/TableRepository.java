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
import tech.qiantong.qdata.neo4j.dto.LineageDTO;
import tech.qiantong.qdata.neo4j.node.TableNode;

import java.util.Optional;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2025-08-27 13:44
 **/
public interface TableRepository extends Neo4jRepository<TableNode, Long> {
//    Optional<TableNode> findByTableNameAndDatasourceId(String tableName,Long datasourceId);

    /**
     * 合并表节点属性
     * <p>
     * 根据表名和数据源地址定位表节点，仅补充表属性，不修改表与任务之间已有的血缘关系。
     *
     * @param tableName         规范表名
     * @param tableComment      表注释
     * @param datasourceHostPort 数据源地址，格式为 host:port
     * @param name              表原始名称
     * @param datasourceName    数据源名称
     * @param datasourceType    数据源类型
     * @param dbName            数据库名称
     * @param sid               数据库 SID
     */
    @Query("MERGE (tb:Table {tableName: $tableName, datasourceHostPort: $datasourceHostPort}) " +
            "SET tb.name = coalesce($name, tb.name), " +
            "tb.tableComment = coalesce($tableComment, tb.tableComment), " +
            "tb.datasourceName = coalesce($datasourceName, tb.datasourceName), " +
            "tb.datasourceType = coalesce($datasourceType, tb.datasourceType), " +
            "tb.dbName = coalesce($dbName, tb.dbName), " +
            "tb.sid = coalesce($sid, tb.sid)")
    void mergeTable(@Param("tableName") String tableName,
                    @Param("tableComment") String tableComment,
                    @Param("datasourceHostPort") String datasourceHostPort,
                    @Param("name") String name,
                    @Param("datasourceName") String datasourceName,
                    @Param("datasourceType") String datasourceType,
                    @Param("dbName") String dbName,
                    @Param("sid") String sid);

    /**
     * 幂等 MERGE 输出表（writer）并建立 (task)-[:TASK_TO_TABLE]->(table) 关系。
     * <p>
     * 表节点按 (tableName, datasourceHostPort) 唯一定位：存在则用新值补齐（新值为 null 保留旧值），
     * 不存在则创建。关系通过 MERGE 幂等建立，只影响当前任务这一条边，
     * 不会像 SDN 对象图级联那样误删其它任务已有的关系。
     */
    @Query("MERGE (tb:Table {tableName: $tableName, datasourceHostPort: $datasourceHostPort}) " +
            "SET tb.name = coalesce($name, tb.name), " +
            "tb.datasourceName = coalesce($datasourceName, tb.datasourceName), " +
            "tb.datasourceType = coalesce($datasourceType, tb.datasourceType), " +
            "tb.dbName = coalesce($dbName, tb.dbName), " +
            "tb.sid = coalesce($sid, tb.sid) " +
            "WITH tb " +
            "MATCH (tk:Task {taskId: $taskId}) " +
            "MERGE (tk)-[r:TASK_TO_TABLE]->(tb) " +
            "SET r.taskId = $taskId, r.taskCode = $taskCode, " +
            "r.tableName = $tableName, r.datasourceHostPort = $datasourceHostPort, r.type = $type")
    void mergeTaskToTable(@Param("tableName") String tableName,
                          @Param("datasourceHostPort") String datasourceHostPort,
                          @Param("name") String name,
                          @Param("datasourceName") String datasourceName,
                          @Param("datasourceType") String datasourceType,
                          @Param("dbName") String dbName,
                          @Param("sid") String sid,
                          @Param("taskId") Long taskId,
                          @Param("taskCode") String taskCode,
                          @Param("type") String type);

    /**
     * 幂等 MERGE 输入表（reader）并建立 (table)-[:TABLE_TO_TASK]->(task) 关系。
     * 语义同 {@link #mergeTaskToTable}，方向相反。
     */
    @Query("MERGE (tb:Table {tableName: $tableName, datasourceHostPort: $datasourceHostPort}) " +
            "SET tb.name = coalesce($name, tb.name), " +
            "tb.datasourceName = coalesce($datasourceName, tb.datasourceName), " +
            "tb.datasourceType = coalesce($datasourceType, tb.datasourceType), " +
            "tb.dbName = coalesce($dbName, tb.dbName), " +
            "tb.sid = coalesce($sid, tb.sid) " +
            "WITH tb " +
            "MATCH (tk:Task {taskId: $taskId}) " +
            "MERGE (tb)-[r:TABLE_TO_TASK]->(tk) " +
            "SET r.taskId = $taskId, r.taskCode = $taskCode, " +
            "r.tableName = $tableName, r.datasourceHostPort = $datasourceHostPort, r.type = $type")
    void mergeTableToTask(@Param("tableName") String tableName,
                          @Param("datasourceHostPort") String datasourceHostPort,
                          @Param("name") String name,
                          @Param("datasourceName") String datasourceName,
                          @Param("datasourceType") String datasourceType,
                          @Param("dbName") String dbName,
                          @Param("sid") String sid,
                          @Param("taskId") Long taskId,
                          @Param("taskCode") String taskCode,
                          @Param("type") String type);

    @Query("MATCH (t:Table {tableName: $tableName, datasourceHostPort: $datasourceHostPort}) " +
            "OPTIONAL MATCH (t)-[r1:TABLE_TO_TASK]->(task1) " +
            "OPTIONAL MATCH (t)<-[r2:TASK_TO_TABLE]-(task2) " +
            "RETURN t, collect(r1), collect(task1), collect(r2), collect(task2)")
    Optional<TableNode> findByTableNameAndDatasourceHostPort(
            @Param("tableName") String tableName,
            @Param("datasourceHostPort") String datasourceHostPort
    );

    @Query(value = "MATCH (currentTable:Table {datasourceHostPort: $datasourceHostPort,tableName: $tableName})  " +
            "  " +
            "OPTIONAL MATCH (currentTable)<-[r1:TASK_TO_TABLE]-(sourceTask:Task)  " +
            "OPTIONAL MATCH (sourceTask)<-[r2:TABLE_TO_TASK]-(sourceTable:Table)  " +
            "  " +
            "OPTIONAL MATCH (currentTable)-[r3:TABLE_TO_TASK]->(targetTask:Task)  " +
            "OPTIONAL MATCH (targetTask)-[r4:TASK_TO_TABLE]->(targetTable:Table)  " +
            "RETURN  " +
            "  currentTable,  " +
            "  collect(DISTINCT sourceTask) + collect(DISTINCT targetTask) AS tasks,  " +
            "  [currentTable] + collect(DISTINCT sourceTable) + collect(DISTINCT targetTable) AS tables")
    Optional<LineageDTO> findLineage(@Param("datasourceHostPort") String datasourceHostPort, @Param("tableName") String tableName);

    /**
     * <code>
     *     MATCH (currentTask:Task {taskId: $taskId, type: $type})
     *             OPTIONAL MATCH (currentTask)<-[:TABLE_TO_TASK]-(sourceTable:Table)
     *             OPTIONAL MATCH (sourceTable)<-[:TASK_TO_TABLE]-(sourceTask:Task)
     *             OPTIONAL MATCH (currentTask)-[:TASK_TO_TABLE]->(targetTable:Table)
     *             OPTIONAL MATCH (targetTable)-[:TABLE_TO_TASK]->(targetTask:Task)
     *             RETURN collect(DISTINCT currentTask) AS tasks,
     *             collect(DISTINCT sourceTable) + collect(DISTINCT targetTable) AS tables
     * </code>
     * @param taskId
     * @param type
     * @return
     */
    @Query(value = "MATCH (currentTask:Task {taskId: $taskId, type: $type}) " +
            "OPTIONAL MATCH (currentTask)<-[:TABLE_TO_TASK]-(sourceTable:Table) " +
            "OPTIONAL MATCH (sourceTable)<-[:TASK_TO_TABLE]-(sourceTask:Task) " +
            "OPTIONAL MATCH (currentTask)-[:TASK_TO_TABLE]->(targetTable:Table) " +
            "OPTIONAL MATCH (targetTable)-[:TABLE_TO_TASK]->(targetTask:Task) " +
            "RETURN collect(DISTINCT currentTask) AS tasks," +
            "collect(DISTINCT sourceTable) + collect(DISTINCT targetTable) AS tables")
    Optional<LineageDTO> findLineage(@Param("taskId") Long taskId, @Param("type") String type);

    /**
     * 查询任务关联的表和字段节点
     * <p>
     * 任务节点仅用于限定查询范围，不作为结果节点返回。查询同时覆盖任务的输入表和输出表，
     * 并汇总各表通过 {@code HAS_COLUMN} 关系关联的字段节点。
     * <pre>{@code
     *     MATCH (currentTask:Task {taskId: $taskId, type: $type})
     *             OPTIONAL MATCH (currentTask)<-[:TABLE_TO_TASK]-(sourceTable:Table)
     *             OPTIONAL MATCH (currentTask)-[:TASK_TO_TABLE]->(targetTable:Table)
     *             WITH collect(DISTINCT sourceTable) + collect(DISTINCT targetTable) AS allTables
     *             UNWIND allTables AS table
     *             WITH collect(DISTINCT table) AS tables
     *             UNWIND tables AS table
     *             OPTIONAL MATCH (table)-[:HAS_COLUMN]->(column:Column)
     *             RETURN tables, collect(DISTINCT column) AS columns
     * }</pre>
     *
     * @param taskId 任务编号
     * @param type   任务类型
     * @return 任务关联的表级和字段级血缘信息
     */
    @Query(value = "MATCH (currentTask:Task {taskId: $taskId, type: $type}) " +
            "OPTIONAL MATCH (currentTask)<-[:TABLE_TO_TASK]-(sourceTable:Table) " +
            "OPTIONAL MATCH (currentTask)-[:TASK_TO_TABLE]->(targetTable:Table) " +
            "WITH collect(DISTINCT sourceTable) + collect(DISTINCT targetTable) AS allTables " +
            "UNWIND allTables AS table " +
            "WITH collect(DISTINCT table) AS tables " +
            "UNWIND tables AS table " +
            "OPTIONAL MATCH (table)-[:HAS_COLUMN]->(column:Column) " +
            "RETURN tables, collect(DISTINCT column) AS columns")
    Optional<LineageDTO> findColumnLineage(@Param("taskId") Long taskId, @Param("type") String type);
}
