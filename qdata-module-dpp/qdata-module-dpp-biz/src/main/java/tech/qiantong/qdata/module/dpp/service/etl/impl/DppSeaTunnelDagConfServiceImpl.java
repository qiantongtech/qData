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

import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;
import tech.qiantong.qdata.module.dpp.seatunnel.dag.DagCompileResult;
import tech.qiantong.qdata.module.dpp.seatunnel.dag.SeaTunnelDagCompiler;
import tech.qiantong.qdata.module.dpp.seatunnel.dag.SeaTunnelDagRequest;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;
import tech.qiantong.qdata.module.dpp.service.etl.IDppSeaTunnelDagConfService;
import tech.qiantong.qdata.module.dpp.utils.SeaTunnelDatasourceConfigUtils;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * SeaTunnel DAG 配置生成服务。
 *
 * <p>将平台数据源解析为连接器参数，再委托编译器完成图结构和插件参数检查。
 */
@Service
public class DppSeaTunnelDagConfServiceImpl implements IDppSeaTunnelDagConfService {
    @Resource
    private IDaDatasourceApiService daDatasourceApiService;

    /** 编译器可复用；节点索引、输入参数和校验问题均在单次调用中维护。 */
    private final SeaTunnelDagCompiler compiler = new SeaTunnelDagCompiler();

    public DppSeaTunnelDagConfServiceImpl() {
    }

    public DppSeaTunnelDagConfServiceImpl(IDaDatasourceApiService datasourceApi) {
        this.daDatasourceApiService = datasourceApi;
    }

    @Override
    public DagCompileResult compile(SeaTunnelDagRequest request, ExecutionMode mode) {
        return compiler.compile(request, mode, this::resolveConnection);
    }

    @Override
    public DagCompileResult validate(SeaTunnelDagRequest request, ExecutionMode mode) {
        return compiler.validate(request, mode, this::resolveConnection);
    }

    @Override
    public Map<String, Object> supportedTypes(ExecutionMode mode) {
        return compiler.supportedTypes(mode);
    }

    private Map<String, Object> resolveConnection(SeaTunnelDagRequest.Node node, PluginDefinition plugin) {
        Long datasourceId = node.getDatasourceId();
        Map<String, Object> explicit = node.getDatasourceConfig();
        if (datasourceId == null) {
            return explicit == null ? new LinkedHashMap<>() : new LinkedHashMap<>(explicit);
        }
        if (datasourceId <= 0 || daDatasourceApiService == null) {
            throw new IllegalArgumentException("无法解析数据源，请检查 datasourceId 和数据源服务");
        }
        DaDatasourceRespDTO datasource = daDatasourceApiService.getDatasourceById(datasourceId);
        if (datasource == null) {
            throw new IllegalArgumentException("找不到数据源：" + datasourceId);
        }
        String name = plugin.getName();
        if (!name.toUpperCase(Locale.ROOT).endsWith("-CDC")) {
            return SeaTunnelDatasourceConfigUtils.resolveDatasourceConfig(
                    name, plugin.getType(), datasource, explicit, node.getConfig());
        }
        // TiDB-CDC 使用任务的 pd-addresses，数据库的 SQL 端口不能用于连接 PD。
        if ("TiDB-CDC".equals(name)) {
            return explicit == null ? new LinkedHashMap<>() : new LinkedHashMap<>(explicit);
        }
        DbQueryProperty property = datasource.getDbQueryProperty();
        if (property == null) {
            throw new IllegalArgumentException("数据源缺少数据库连接信息：" + datasourceId);
        }
        Map<String, Object> connection = new LinkedHashMap<>();
        switch (name) {
            case "MongoDB-CDC":
                if (property.getHost() != null) {
                    connection.put("hosts", property.getPort() == null ? property.getHost()
                            : property.getHost() + ":" + property.getPort());
                }
                break;
            case "Vitess-CDC":
                connection.put("hostname", property.getHost());
                connection.put("port", property.getPort());
                break;
            default:
                connection.put("url", property.trainToJdbcUrl());
        }
        connection.put("username", property.getUsername());
        connection.put("password", property.getPassword());
        connection.values().removeIf(Objects::isNull);
        if (explicit != null) {
            connection.putAll(explicit);
        }
        return connection;
    }
}
