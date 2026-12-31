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

package tech.qiantong.qdata.module.att.convert.resource;

import org.junit.Test;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionSaveReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRefSaveReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceSaveReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class AttResourceConvertTest {

    @Test
    public void retainsFieldsUsedToCreateAndListAResource() {
        AttResourceSaveReqVO request = new AttResourceSaveReqVO();
        request.setName("测试资源");
        request.setResourceType("JAR");
        request.setEngineType("SPARK");
        request.setScope("PROJECT");
        request.setProjectId(10L);
        request.setOwnerId(20L);
        request.setValidFlag(false);

        AttResourceDO resource = AttResourceConvert.INSTANCE.convertToDO(request);
        assertEquals("测试资源", resource.getName());
        assertEquals("JAR", resource.getResourceType());
        assertEquals("SPARK", resource.getEngineType());
        assertEquals("PROJECT", resource.getScope());
        assertEquals(Long.valueOf(10L), resource.getProjectId());
        assertEquals(Long.valueOf(20L), resource.getOwnerId());
        assertEquals(Boolean.FALSE, resource.getValidFlag());

        resource.setId(30L);
        resource.setCreatorId(40L);
        assertEquals(Long.valueOf(30L), AttResourceConvert.INSTANCE
                .convertToRespVOList(Collections.singletonList(resource)).get(0).getId());
        assertEquals(Long.valueOf(40L), AttResourceConvert.INSTANCE.convertToRespVO(resource).getCreatorId());
    }

    @Test
    public void retainsVersionFieldsUsedWhenUploadingAFile() {
        AttResourceVersionSaveReqVO request = new AttResourceVersionSaveReqVO();
        request.setResourceId(30L);
        request.setFileName("sample.jar");
        request.setFileSource("LOCAL");
        request.setStatus("UPLOADING");

        AttResourceVersionDO version = AttResourceVersionConvert.INSTANCE.convertToDO(request);
        assertEquals(Long.valueOf(30L), version.getResourceId());
        assertEquals("sample.jar", version.getFileName());
        assertEquals("LOCAL", version.getFileSource());
        assertEquals("UPLOADING", version.getStatus());

        version.setId(50L);
        assertEquals(Long.valueOf(50L), AttResourceVersionConvert.INSTANCE.convertToRespVO(version).getId());
        assertEquals(Long.valueOf(30L), AttResourceVersionConvert.INSTANCE.convertToRespVO(version).getResourceId());
    }

    @Test
    public void retainsResourceFunctionAndReferenceFields() {
        AttResourceFunctionSaveReqVO functionRequest = new AttResourceFunctionSaveReqVO();
        functionRequest.setName("sample_function");
        functionRequest.setClassName("example.SampleFunction");
        functionRequest.setResourceId(30L);
        AttResourceFunctionDO function = AttResourceFunctionConvert.INSTANCE.convertToDO(functionRequest);
        assertEquals(Long.valueOf(30L), function.getResourceId());
        assertEquals("sample_function", AttResourceFunctionConvert.INSTANCE.convertToRespVO(function).getName());
        assertEquals("example.SampleFunction", AttResourceFunctionConvert.INSTANCE.convertToRespVO(function).getClassName());

        AttResourceRefSaveReqVO refRequest = new AttResourceRefSaveReqVO();
        refRequest.setTaskId(60L);
        refRequest.setResourceId(30L);
        AttResourceRefDO ref = AttResourceRefConvert.INSTANCE.convertToDO(refRequest);
        assertEquals(Long.valueOf(60L), ref.getTaskId());
        assertEquals(Long.valueOf(30L), AttResourceRefConvert.INSTANCE.convertToRespVO(ref).getResourceId());
    }
}
