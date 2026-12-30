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

package tech.qiantong.qdata.api.ds.api.service.resource;

import java.io.OutputStream;
import java.nio.file.Path;

/** 通过 DolphinScheduler 访问默认租户下的资源文件。 */
public interface IDsResourceService {

    String DEFAULT_TENANT_CODE = "default";
    String ROOT = "dolphinscheduler/" + DEFAULT_TENANT_CODE + "/resources/";
    String MANAGED_DIRECTORY = "qdata/";

    /** Resolve the persisted resource path to the full name used by the scheduler. */
    String schedulerPath(String storagePath);

    void upload(String storagePath, Path file);

    /** 返回文件字节数。文件不存在时返回 null。 */
    Long getFileSize(String storagePath);

    void download(String storagePath, OutputStream output);

    void delete(String storagePath);
}
