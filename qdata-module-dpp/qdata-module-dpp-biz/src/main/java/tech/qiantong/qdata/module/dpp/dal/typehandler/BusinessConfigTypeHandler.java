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

package tech.qiantong.qdata.module.dpp.dal.typehandler;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;
import tech.qiantong.qdata.common.utils.StringUtils;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 * 从节点业务快照提取列表所需的读取方式和表数量，不返回完整配置。
 */
public class BusinessConfigTypeHandler extends BaseTypeHandler<JSONObject> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, JSONObject parameter, JdbcType jdbcType) throws SQLException {
        ps.setObject(i, parameter);
    }

    @Override
    public JSONObject getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parseTables(rs.getString(columnName));
    }

    @Override
    public JSONObject getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parseTables(rs.getString(columnIndex));
    }

    @Override
    public JSONObject getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parseTables(cs.getString(columnIndex));
    }

    private JSONObject parseTables(String json) {
        JSONObject result = new JSONObject();
        if (StringUtils.isBlank(json)) {
            return result;
        }
        try {
            JSONObject params = JSON.parseObject(json);
            JSONObject business = params == null ? null : params.getJSONObject("businessConfig");
            JSONObject source = business == null ? null : business.getJSONObject("source");
            JSONObject config = source == null ? null : source.getJSONObject("config");
            if (config == null) {
                return result;
            }
            // 整库离线也保存 syncScope，单表实时沿用 read_mode，不能仅按其中一个字段判断。
            if (!"BATCH".equals(params.getString("executionMode")) && !"BATCH".equals(params.getString("job.mode"))
                    && !"2".equals(business.getString("processType")) && config.containsKey("syncScope")
                    && config.containsKey("readMode")) {
                return realtimeSummary(config, params.getJSONObject("syncTableSummary"));
            }
            result.put("read_mode", config.getString("read_mode"));
            JSONArray tables = business.getJSONArray("sourceTables");
            if (tables != null) {
                int placeholder = source.getBooleanValue("autoDiscover") ? 1 : 0;
                result.put("tableCount", Math.max(0, tables.size() - placeholder));
            }
            return result;
        } catch (JSONException e) {
            // 历史节点可能没有可解析的业务快照，不能将原始参数回退到响应中。
            return new JSONObject();
        }
    }

    private JSONObject realtimeSummary(JSONObject config, JSONObject preview) {
        JSONObject result = new JSONObject();
        String mode = config.getString("readMode");
        if (StringUtils.equalsAny(mode, "initial", "incremental")) {
            result.put("read_mode", mode);
        }
        String scope = config.getString("syncScope");
        if (!StringUtils.equalsAny(scope, "selected", "all")) {
            return result;
        }
        result.put("syncScope", scope);
        // 指定表统计去重后的勾选数，包含无主键表。整库模式忽略切换前残留的选表。
        if ("selected".equals(scope)) {
            JSONArray tables = config.getJSONArray("selectedTables");
            if (tables == null) {
                return result;
            }
            Set<String> selected = new HashSet<>();
            for (Object table : tables) {
                if (!(table instanceof String) || !DatabaseUtil.isSyncIdentifier((String) table)) {
                    return result;
                }
                selected.add((String) table);
            }
            result.put("selectedTableCount", selected.size());
        }
        // 草稿和旧任务没有可信预检数。不能将勾选数或 0 当作实际执行数。
        if (preview != null && preview.get("tableCount") instanceof Integer
                && preview.get("excludedTableCount") instanceof Integer) {
            int planned = preview.getIntValue("tableCount");
            int excluded = preview.getIntValue("excludedTableCount");
            if (planned >= 0 && excluded >= 0 && ("all".equals(scope)
                    || (long) planned + excluded == result.getIntValue("selectedTableCount"))) {
                result.put("tableCount", planned);
                result.put("excludedTableCount", excluded);
                result.put("tableCountSource", "preview");
            }
        }
        return result;
    }
}
