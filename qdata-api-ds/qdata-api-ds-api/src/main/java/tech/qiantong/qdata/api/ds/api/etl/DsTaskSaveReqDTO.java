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

package tech.qiantong.qdata.api.ds.api.etl;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <P>
 * Description: Task save request DTO
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-19 09:19
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DsTaskSaveReqDTO {

    /**
     * Task code (nullable)
     */
    Long processDefinitionCode;

    /**
     * Task name (required)
     */
    private String name;

    /**
     * Task description
     */
    private String description;

    /**
     * Execution type (required) PARALLEL, SERIAL_WAIT, SERIAL_DISCARD, SERIAL_PRIORITY
     */
    private String executionType;

    /** 流程全局参数，按 DS 表单协议传递 JSON 数组字符串。 */
    private String globalParams;

    /**
     * Node definition JSON string (required)
     * Format as follows
     * [{
     * "id":12,
     * "name":"test",
     * "code":133455210749664,
     * "version":10,//version
     * "description":"",
     * "workerGroup": "default",//default "default"
     * "environmentCode":133155949418208,//default 133155949418208
     * "flag":"YES",//default "YES"
     * "isCache":"NO",//default "NO"
     * "taskParams":{"desc"},//JSON object, structure in the comment below, note: not a string
     * "taskPriority":"MEDIUM",//priority, default "MEDIUM"
     * "taskType":"SQL"//node type: SQL, PROCEDURE (stored procedure), SUB_PROCESS (sub-task), etc.
     * }]
     * taskParams SQL (relational database)
     * {
     *     “localParams”: [],//default []
     *     “resourceList”: [],//default []
     *     “type”:”MYSQL”,//database type, currently supports MYSQL, ORACLE, DAMENG, KINGBASE
     *     “sql”:””,//SQL statement
     *     “sqlType”:””, // 0 query 1 non-query
     *     “preStatements”:[],//default []
     *     “postStatements”:[],//default []
     *     “displayRows”:10,//default 10
     *     “datasources”:{
     *         “type”:”MYSQL”,//database type, currently supports MYSQL, ORACLE, DAMENG, KINGBASE
     *         “host”:””,//ip
     *         “port”:1521,//port
     *         “userName”:””,//username
     *         “password”:””,//password
     *         “database”:””,//database name
     *         “connectType”:”ORACLE_SERVICE_NAME”//default “ORACLE_SERVICE_NAME”, only Oracle needs: ORACLE_SERVICE_NAME: service name, ORACLE_SID: SID
     *         “other”:{}//other database parameters, optional
     *     }
     * }
     *
     *
     * taskParams PROCEDURE (stored procedure)
     * {
     *     “localParams”: [],//default []
     *     “resourceList”: [],//default []
     *     “type”:”MYSQL”,//database type, currently supports MYSQL, ORACLE, DAMENG, KINGBASE
     *     “method”:”call test(${in1},${out1});”,//stored procedure invocation
     *     “preStatements”:[],//default []
     *     “postStatements”:[],//default []
     *     “displayRows”:10,//default 10
     *     “datasources”:{
     *         “type”:”MYSQL”,//database type
     *         “host”:””,//ip
     *         “port”:1521,//port
     *         “userName”:””,//username
     *         “password”:””,//password
     *         “database”:””,//database name
     *         “connectType”:”ORACLE_SERVICE_NAME”//default “ORACLE_SERVICE_NAME”, only Oracle needs: ORACLE_SERVICE_NAME: service name, ORACLE_SID: SID
     *         “other”:{
     *             “schema”:”xxx”//schema name, only effective for Oracle 12g and above
     *         }//other parameters, optional
     *     }
     * }
     *
     * taskParams SUB_PROCESS (sub-task, development tasks also use this)
     * {
     *     "localParams": [],//default []
     *     "resourceList": [],//default []
     *     "processDefinitionCode": 135576103357024//sub-task code
     * }
     */
    private String taskDefinitionJson;

    /**
     * Node relation JSON string (required)
     * Format as follows
     * [{
     * "id":1,//only present when updating
     * "preTaskCode":0,
     * "preTaskVersion":0,
     * "postTaskCode":133455210749664,
     * "postTaskVersion":10,
     * "conditionType":"NONE"//default "NONE"
     * }]
     */
    private String taskRelationJson;

    /**
     * Node coordinate info string (required)
     * Format as follows
     * [{"taskCode":node code,"x":225,"y":302}]
     */
    private String locations;

}
