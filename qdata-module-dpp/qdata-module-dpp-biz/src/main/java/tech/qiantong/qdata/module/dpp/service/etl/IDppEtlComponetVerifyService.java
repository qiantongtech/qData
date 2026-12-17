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

package tech.qiantong.qdata.module.dpp.service.etl;

import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify.ComponetVerifyReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify.ComponetVerifyResult;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify.reader.hdfs.HdfsReaderPathReqVO;
import tech.qiantong.qdata.module.dpp.utils.model.ComponentVerifyErrorData;


/**
 * <P>
 * 用途:组件校验service
 * </p>
 *
 * @author: FXB
 * @create: 2026-07-08 15:19
 **/
public interface IDppEtlComponetVerifyService {
    /**
     * hdfs读取组件路径检查
     *
     * @param req
     * @return
     */
    ComponetVerifyResult hdfsReaderPath(HdfsReaderPathReqVO req);



    /**
     * 数据源连接性及状态检查
     *
     * @param datasourceId
     * @return
     */
    ComponetVerifyResult datasourceConnect(Long datasourceId);

    /**
     * 校验数据库输出组件的目标对象是否允许写入。
     */
    ComponetVerifyResult targetTableWritable(Long datasourceId, String tableName);

    /**
     * 组件检查
     * @param req
     * @return
     */
    ComponetVerifyResult<ComponentVerifyErrorData> verify(ComponetVerifyReqVO req);
}
