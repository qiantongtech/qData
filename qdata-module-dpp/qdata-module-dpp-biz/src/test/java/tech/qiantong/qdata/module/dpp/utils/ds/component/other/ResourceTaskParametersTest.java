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

package tech.qiantong.qdata.module.dpp.utils.ds.component.other;

import org.junit.Test;
import tech.qiantong.qdata.module.att.api.resource.AttResolvedResource;

import tech.qiantong.qdata.module.dpp.utils.ds.DppFlinkConnectionProperties;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ResourceTaskParametersTest {

    private static final String ROOT = "dolphinscheduler/default/resources/";

    @Test
    public void sparkJarPinsFilesAndQuotesEachArgument() {
        String main = ROOT + "qdata/8/v3/main.jar";
        String dependency = ROOT + "qdata/9/v2/dependency.jar";
        Map<String, Object> params = new HashMap<>();
        params.put("mainArgs", Arrays.asList("hello world", "O'Reilly", "$literal", ""));
        params.put("master", "spark://spark:7077");
        params.put(ResourceTaskParameters.RESOLVED, Arrays.asList(
                AttResolvedResource.builder().refType("MAIN_JAR").mainClass("demo.Main").storagePath(main).schedulerPath("file:/" + main).build(),
                AttResolvedResource.builder().refType("DEPEND_JAR").storagePath(dependency).schedulerPath("file:/" + dependency).build(),
                AttResolvedResource.builder().refType("DEPEND_JAR").storagePath(dependency).build()));

        Map<String, Object> result = new SparkJarComponent().parse(params);

        assertEquals(Collections.singletonMap("resourceName", "file:/" + main), result.get("mainJar"));
        assertEquals(Collections.singletonList(Collections.singletonMap("resourceName", "file:/" + dependency)), result.get("resourceList"));
        assertEquals("--jars qdata/9/v2/dependency.jar", result.get("others"));
        assertEquals("'hello world' 'O'\"'\"'Reilly' '$literal' ''", result.get("mainArgs"));
        assertEquals(true, result.get("userJar"));
    }

    @Test
    public void sqlRegistersFunctionsAndDownloadsEachJarOnce() {
        String first = ROOT + "qdata/8/v3/f.jar";
        String second = ROOT + "qdata/9/v2/g.jar";
        Map<String, Object> params = new HashMap<>();
        params.put("sql", "SELECT udf_one('a')");
        params.put("executeMode", "BATCH");
        params.put(ResourceTaskParameters.RESOLVED, Arrays.asList(
                function(first, "udf_one"), function(first, "udf_two"), function(second, "udf_three")));

        Map<String, Object> spark = new SparkSQLComponent().parse(params);
        Map<String, Object> flink = new FlinkComponent().parse(params);

        assertEquals(2, ((List<?>) spark.get("resourceList")).size());
        assertEquals(2, ((List<?>) flink.get("resourceList")).size());
        assertEquals("--jars qdata/8/v3/f.jar,qdata/9/v2/g.jar", spark.get("others"));
        assertEquals("--jar qdata/8/v3/f.jar --jar qdata/9/v2/g.jar", flink.get("others"));
        assertTrue(spark.get("rawScript").toString().startsWith("CREATE TEMPORARY FUNCTION udf_one AS 'demo.Fn';"));
        assertTrue(flink.get("initScript").toString().contains("udf_one AS 'demo.Fn' LANGUAGE JAVA;"));
        assertEquals("SELECT udf_one('a')", flink.get("rawScript"));
    }

    @Test
    public void pastedJarLoadsInBothSqlEnginesWithoutRegisteringAFunction() {
        String path = ROOT + "qdata/12/v1/sample.jar";
        Map<String, Object> params = new HashMap<>();
        params.put("sql", "-- @qdata-jar 21\r\n-- @qdata-jar 21\r\nSELECT 1");
        params.put(ResourceTaskParameters.RESOLVED, Collections.singletonList(
                AttResolvedResource.builder().refType("DEPEND_JAR").versionId(21L).storagePath(path).build()));

        Map<String, Object> spark = new SparkSQLComponent().parse(params);
        Map<String, Object> flink = new FlinkComponent().parse(params);

        assertEquals(Collections.singletonList(Collections.singletonMap("resourceName", path)), spark.get("resourceList"));
        assertEquals(spark.get("resourceList"), flink.get("resourceList"));
        assertEquals("--jars qdata/12/v1/sample.jar", spark.get("others"));
        assertEquals("--jar qdata/12/v1/sample.jar", flink.get("others"));
        assertEquals("SELECT 1", spark.get("rawScript").toString().trim());
        assertEquals("SELECT 1", flink.get("rawScript").toString().trim());
        assertEquals("SET 'execution.runtime-mode' = 'streaming';", flink.get("initScript"));
    }

    @Test
    public void usesConfiguredFlinkConnectionsInSqlInitialization() {
        DppFlinkConnectionProperties connection = new DppFlinkConnectionProperties();
        connection.setRestAddress("flink-rest");
        connection.setRestPort(8081);
        connection.setRpcAddress("flink-manager");
        connection.setRpcPort(6123);
        Map<String, Object> params = new HashMap<>();
        params.put(FlinkComponent.CONNECTION_PROPERTIES, connection);

        FlinkComponent component = new FlinkComponent();
        String streaming = component.parse(params).get("initScript").toString();
        assertTrue(streaming.contains("SET 'rest.address' = 'flink-rest';"));
        assertTrue(streaming.contains("SET 'rest.port' = '8081';"));
        assertTrue(streaming.contains("SET 'jobmanager.rpc.address' = 'flink-manager';"));
        assertTrue(streaming.contains("SET 'jobmanager.rpc.port' = '6123';"));

        params.put("executeMode", "BATCH");
        String batch = component.parse(params).get("initScript").toString();
        assertEquals("SET 'rest.address' = 'flink-rest';\nSET 'rest.port' = '8081';\n"
                + "SET 'execution.runtime-mode' = 'batch';", batch);
    }

    @Test(expected = tech.qiantong.qdata.common.exception.ServiceException.class)
    public void refusesToSendPastedJarWithoutResolvedVersion() {
        new SparkSQLComponent().parse(Collections.singletonMap("sql", "-- @qdata-jar 21\nSELECT 1"));
    }

    private static AttResolvedResource function(String path, String name) {
        return AttResolvedResource.builder().refType("FUNCTION").functionName(name).className("demo.Fn")
                .storagePath(path).build();
    }
}
