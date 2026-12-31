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

import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppSeaTunnelConfFormReqVO;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ConfFeature;
import tech.qiantong.qdata.module.dpp.seatunnel.form.SeaTunnelConfForm;

import java.util.Map;

/**
 * SeaTunnel 配置生成 Service 接口。
 */
public interface IDppSeaTunnelConfService {

    /**
     * 三个功能共用的生成入口：表单适配与运行模式归一化后进入同一个生成器。
     */
    String generate(ConfFeature feature, SeaTunnelConfForm form);

    /** 生成整库实时配置时，校验实际用于生成脚本的连接与正式保存的目标一致。 */
    String generate(ConfFeature feature, SeaTunnelConfForm form, JSONObject identities);

    /**
     * 根据离线集成表单生成批处理配置。
     *
     * @param form 离线集成表单
     * @return 完整配置文本
     */
    String generateOfflineConf(DppSeaTunnelConfFormReqVO form);

    /**
     * 根据实时集成表单生成流处理配置。
     *
     * @param form 实时集成表单
     * @return 完整配置文本
     */
    String generateRealtimeConf(DppSeaTunnelConfFormReqVO form);

    /**
     * 根据整库同步表单生成数据复制配置，executionMode 必须为 BATCH 或 STREAMING。
     *
     * @param form 整库同步表单
     * @return 完整配置文本
     */
    String generateDatabaseSyncConf(DppSeaTunnelConfFormReqVO form);

    /**
     * 查询配置生成支持的 SeaTunnel 3.0.0 官方插件及其运行模式、多表能力。
     *
     * @return 版本、插件清单及 JDBC 方言信息
     */
    Map<String, Object> supportedTypes();
}
