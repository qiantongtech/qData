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
import com.alibaba.fastjson2.JSONObject;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import tech.qiantong.qdata.common.utils.StringUtils;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 从实时集成业务快照中提取读取方式和增量起点。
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
        if (json == null || json.trim().isEmpty()) {
            return new JSONObject();
        }

        JSONObject params = JSON.parseObject(json);
        if (!params.containsKey("businessConfig")) {
            return new JSONObject();
        }
        JSONObject businessConfig = params.getJSONObject("businessConfig");
        if (businessConfig == null) {
            return new JSONObject();
        }
        JSONObject source = businessConfig.getJSONObject("source");
        JSONObject sourceConfig = source == null ? null : source.getJSONObject("config");
        if (sourceConfig == null) {
            return new JSONObject();
        }
        // 与前端业务快照保持相同字段名和枚举值，不从执行参数反推读取配置。businessConfig.source.read_mode
        JSONObject result = new JSONObject();
        result.put("read_mode", sourceConfig.getString("read_mode"));

        JSONArray sourceTables = businessConfig.getJSONArray("sourceTables");
        Boolean autoDiscover = source.containsKey("autoDiscover") ? source.getBoolean("autoDiscover") : false;
        if (sourceTables != null) {
            result.put("tableCount", autoDiscover ? sourceTables.size() - 1 : sourceTables.size());
        }

        return result;
    }
}
