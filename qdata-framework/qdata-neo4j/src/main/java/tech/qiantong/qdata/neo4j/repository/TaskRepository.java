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
import tech.qiantong.qdata.neo4j.node.TaskNode;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2025-08-27 14:11
 **/
@Repository
public interface TaskRepository extends Neo4jRepository<TaskNode, Long> {

    @Query("MATCH (t:Task {taskId: $taskId}) RETURN t")
    TaskNode findByTaskId(@Param("taskId") Long taskId);

    @Query("MATCH (t:Task {taskId: $taskId, type: $type}) RETURN t")
    TaskNode findByTaskIdAndType(@Param("taskId") Long taskId, @Param("type") String type);


    /**
     * 幂等 MERGE 任务节点：存在则按新值补齐（新值为 null 时保留旧值），不存在则创建。
     * 仅更新节点属性，不触碰任何关系，避免 SDN 级联误删其它任务的边。
     */
    @Query("MERGE (t:Task {taskId: $taskId}) " +
            "SET t.name = coalesce($name, t.name), " +
            "t.taskCode = coalesce($taskCode, t.taskCode), " +
            "t.type = coalesce($type, t.type), " +
            "t.taskType = coalesce($taskType, t.taskType)")
    void upsertTask(@Param("taskId") Long taskId,
                    @Param("name") String name,
                    @Param("taskCode") String taskCode,
                    @Param("type") String type,
                    @Param("taskType") String taskType);

    @Query("MATCH ()-[r {taskId:$taskId}]->() DELETE r")
    void deleteRelByTaskId(@Param("taskId") Long taskId);

    /**
     * 删除任务节点及其关系
     * <p>
     * 删除指定任务节点以及与该节点直接关联的关系，不删除关联的表节点和字段节点。
     *
     * @param taskId 任务编号
     */
    @Query("MATCH (t:Task {taskId: $taskId}) DETACH DELETE t")
    void deleteTaskNodeByTaskId(@Param("taskId") Long taskId);

    @Query("MATCH (ta:Task) DETACH DELETE ta")
    void deleteTask();

    @Query("MATCH (t:Table) DETACH DELETE t")
    void deleteTable();
}