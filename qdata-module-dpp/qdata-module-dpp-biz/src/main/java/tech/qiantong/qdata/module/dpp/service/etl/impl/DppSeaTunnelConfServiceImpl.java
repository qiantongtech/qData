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

package tech.qiantong.qdata.module.dpp.service.etl.impl;

import com.alibaba.fastjson2.JSONObject;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppSeaTunnelConfFormReqVO;
import tech.qiantong.qdata.module.dpp.seatunnel.SeaTunnelConfGenerator;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginCatalog;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ConfFeature;
import tech.qiantong.qdata.module.dpp.seatunnel.form.SeaTunnelConfForm;
import tech.qiantong.qdata.module.dpp.seatunnel.form.SeaTunnelFormAdapter;
import tech.qiantong.qdata.module.dpp.service.etl.IDppSeaTunnelConfService;
import tech.qiantong.qdata.module.dpp.service.etl.sync.RealtimeSyncPlanner;
import tech.qiantong.qdata.module.dpp.utils.SeaTunnelDatasourceConfigUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * SeaTunnel 配置生成 Service 业务层处理。
 *
 * 三类集成表单共用生成模块的表单适配器和配置生成器，本类只负责把平台数据源解析为官方连接参数。
 */
@Service
public class DppSeaTunnelConfServiceImpl implements IDppSeaTunnelConfService {

    /**
     * 查询平台中已保存的数据源连接信息。
     */
    @Resource
    private IDaDatasourceApiService daDatasourceApiService;

    /**
     * 三类表单共用的表单适配器。
     */
    private final SeaTunnelFormAdapter adapter = new SeaTunnelFormAdapter();

    /**
     * 三类表单共用的配置生成器。
     */
    private final SeaTunnelConfGenerator generator = new SeaTunnelConfGenerator();

    /**
     * 供容器创建服务实例。
     */
    public DppSeaTunnelConfServiceImpl() {
    }

    /**
     * 显式传入依赖创建服务，保留独立验证时的调用方式。
     *
     * @param daDatasourceApiService 平台数据源查询服务
     */
    public DppSeaTunnelConfServiceImpl(IDaDatasourceApiService daDatasourceApiService) {
        this.daDatasourceApiService = daDatasourceApiService;
    }

    @Override
    public String generateOfflineConf(DppSeaTunnelConfFormReqVO form) {
        return generate(ConfFeature.OFFLINE, form);
    }

    @Override
    public String generateRealtimeConf(DppSeaTunnelConfFormReqVO form) {
        return generate(ConfFeature.REALTIME, form);
    }

    @Override
    public String generateDatabaseSyncConf(DppSeaTunnelConfFormReqVO form) {
        return generate(ConfFeature.DATABASE_SYNC, form);
    }

    @Override
    public Map<String, Object> supportedTypes() {
        PluginCatalog catalog = generator.getCatalog();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("seatunnelVersion", PluginCatalog.SEATUNNEL_VERSION);
        List<Map<String, Object>> plugins = new ArrayList<>();
        for (PluginDefinition plugin : catalog.all()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("type", plugin.getType());
            item.put("name", plugin.getName());
            item.put("artifact", plugin.getArtifact());
            item.put("modes", plugin.getCapability().get("modes"));
            item.put("multiTableRead", plugin.getCapability().get("multiTableRead"));
            item.put("multiTableWrite", plugin.getCapability().get("multiTableWrite"));
            item.put("docs", plugin.getDocs());
            plugins.add(item);
        }
        result.put("plugins", plugins);
        result.put("jdbcDialects", catalog.getJdbcDialects());
        return result;
    }

    /**
     * 三个功能共用的生成入口：表单适配与运行模式归一化后进入同一个生成器。
     */
    @Override
    public String generate(ConfFeature feature, SeaTunnelConfForm form) {
        return generate(feature, form, null);
    }

    @Override
    public String generate(ConfFeature feature, SeaTunnelConfForm form, JSONObject identities) {
        return generator.generateJobConfig(adapter.adapt(feature, form,
                (endpoint, plugin) -> resolveConnection(endpoint, plugin, feature == ConfFeature.DATABASE_SYNC, identities)));
    }

    /**
     * 解析端点连接参数：已保存的平台数据源先转换为官方参数键，再由表单显式填写的参数补充或覆盖。
     * TODO 后面还需要再进行完善及调整
     */
    private Map<String, Object> resolveConnection(SeaTunnelConfForm.Endpoint endpoint, PluginDefinition definition,
                                                  boolean databaseSync, JSONObject identities) {
        Map<String, Object> connection = new LinkedHashMap<>();
        if (endpoint.getDatasourceId() != null) {
            DaDatasourceRespDTO datasource = identities == null ? daDatasourceApiService.getDatasourceById(endpoint.getDatasourceId())
                    : RealtimeSyncPlanner.checkedDatasource(daDatasourceApiService, identities, endpoint.getDatasourceId());
            if (datasource == null) {
                throw new IllegalArgumentException("Datasource not found: " + endpoint.getDatasourceId());
            }
            String plugin = definition.getName();
            // CDC 保留数据库连接解析，使用官方 url、username、password 参数。
            DbQueryProperty property = Objects.requireNonNull(datasource.getDbQueryProperty(),
                    "Datasource has no database connection: " + endpoint.getDatasourceId());
            if (plugin.toUpperCase(Locale.ROOT).endsWith("-CDC")) {
                List<String> databases = databaseSync && endpoint.getDataSourceOption() != null
                        ? endpoint.getDataSourceOption().getDatabases() : null;
                String database = databases != null && databases.size() == 1 ? databases.get(0) : null;
                connection.putAll(SeaTunnelDatasourceConfigUtils.resolveCdcConnection(plugin, property, database));
            } else {
                // 复用平台字段映射、密码解密及必要参数校验，插件方向用于区分输入和输出参数。
                connection.putAll(SeaTunnelDatasourceConfigUtils.resolveDatasourceConfig(
                        plugin, definition.getType(), datasource, endpoint.getDatasourceConfig(), endpoint.getConfig()));
            }
        }
        // 表单显式填写的连接参数优先，用于补充或覆盖已保存的数据源配置。
        if (endpoint.getDatasourceConfig() != null) {
            connection.putAll(endpoint.getDatasourceConfig());
        }
        return connection;
    }
}
