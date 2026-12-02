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
 * Purpose:
 * </p>
 *
 * @author: FXB
 * @create: 2025-08-27 13:44
 **/
@Repository
public interface TableRepository extends Neo4jRepository<TableNode, Long> {
//    Optional<TableNode> findByTableNameAndDatasourceId(String tableName,Long datasourceId);

    Optional<TableNode> findByTableNameAndDatasourceHostPort(String tableName,String datasourceHostPort);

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
}
