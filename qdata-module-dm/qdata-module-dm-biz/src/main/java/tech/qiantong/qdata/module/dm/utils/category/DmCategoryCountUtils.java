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

package tech.qiantong.qdata.module.dm.utils.category;

import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.module.dm.dal.dataobject.category.DmCategoryCountDO;

import java.util.*;

/**
 * 数量单独放在 otherData 中，保留名称和节点标识用于编辑、搜索和筛选。
 *
 * @author qdata
 */
public final class DmCategoryCountUtils {

    private DmCategoryCountUtils() {
    }

    /** 按派生指标列表的主题域 ID 范围统计数量，包含目录中可见的子主题域。 */
    public static void fillByThemeDomainIds(Collection<TreeData> nodes, List<DmCategoryCountDO> groups) {
        if (nodes == null) return;
        for (TreeData node : nodes) {
            if (node.getOtherData() == null) node.setOtherData(new JSONObject());
            JSONObject data = node.getOtherData();
            Set<String> domainIds = new HashSet<>();
            collectThemeDomainIds(node, domainIds);
            long count = groups.stream().filter(group -> {
                if (data.get("modelId") != null) return equal(data.get("modelId"), group.getModelId());
                if (data.get("themeDomainId") != null) {
                    return group.getThemeDomainId() != null
                            && domainIds.contains(String.valueOf(group.getThemeDomainId()));
                }
                return data.get("dataSectionId") == null
                        || equal(data.get("dataSectionId"), group.getDataSectionId());
            }).mapToLong(group -> group.getCount() == null ? 0L : group.getCount()).sum();
            data.put("count", count);
            fillByThemeDomainIds(node.getChildren(), groups);
        }
    }

    private static void collectThemeDomainIds(TreeData node, Set<String> ids) {
        if (node.getOtherData() != null && node.getOtherData().get("themeDomainId") != null) {
            ids.add(String.valueOf(node.getOtherData().get("themeDomainId")));
        }
        if (node.getChildren() != null) {
            for (TreeData child : node.getChildren()) collectThemeDomainIds(child, ids);
        }
    }

    /**
     * 根据节点筛选条件填充数量，父节点包含其筛选范围内的全部子域数据。
     *
     * @param nodes 待填充的类目节点及其子节点
     * @param groups 一次查询得到的业务分组统计
     * @param tableType 当前分层范围，逗号分隔；null 表示不限制分层
     */
    public static void fill(Collection<TreeData> nodes, List<DmCategoryCountDO> groups, String tableType) {
        if (nodes == null) {
            return;
        }
        for (TreeData node : nodes) {
            if (node.getOtherData() == null) {
                node.setOtherData(new JSONObject());
            }
            JSONObject data = node.getOtherData();
            String scope = data.get("tableType") != null
                    ? String.valueOf(data.get("tableType")) : tableType;
            long count = groups.stream().filter(group -> matches(data, group, scope))
                    .mapToLong(group -> group.getCount() == null ? 0L : group.getCount()).sum();
            data.put("count", count);
            fill(node.getChildren(), groups, scope);
        }
    }

    private static boolean matches(JSONObject data, DmCategoryCountDO group, String tableType) {
        if (tableType != null && !Arrays.asList(tableType.split(",")).contains(group.getTableType())) {
            return false;
        }
        // 节点点击仅按 modelId 筛选时，数量也按逻辑表统计。
        if (data.get("modelId") != null) {
            return equal(data.get("modelId"), group.getModelId());
        }
        if (data.get("dataSectionId") != null && !equal(data.get("dataSectionId"), group.getDataSectionId())) {
            return false;
        }
        if (data.get("themeDomainCode") != null) {
            String prefix = String.valueOf(data.get("themeDomainCode"));
            if (prefix.isEmpty() || group.getThemeDomainCode() == null
                    || !group.getThemeDomainCode().startsWith(prefix)) {
                return false;
            }
        }
        return matchesKey(data, "sourceSystemId", group.getSourceSystemId())
                && matchesKey(data, "datasourceId", group.getDatasourceId())
                && matchesKey(data, "dbName", group.getDbName())
                && matchesKey(data, "schemaName", group.getSchemaName());
    }

    private static boolean matchesKey(JSONObject data, String key, Object value) {
        return data.get(key) == null || equal(data.get(key), value);
    }

    private static boolean equal(Object actual, Object expected) {
        return expected != null && Objects.equals(String.valueOf(actual), String.valueOf(expected));
    }
}
