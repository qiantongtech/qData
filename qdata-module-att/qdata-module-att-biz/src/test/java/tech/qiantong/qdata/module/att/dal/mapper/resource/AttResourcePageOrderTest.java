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

package tech.qiantong.qdata.module.att.dal.mapper.resource;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.plugins.pagination.DialectFactory;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import org.apache.ibatis.session.SqlSession;
import org.junit.Before;
import org.junit.Test;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourcePageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRefPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionPageReqVO;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AttResourcePageOrderTest {

    private final MybatisConfiguration configuration = new MybatisConfiguration();
    private SqlSession session;
    private String sql;

    @Before
    public void captureMapperSql() {
        configuration.addMapper(AttResourceMapper.class);
        configuration.addMapper(AttResourceFunctionMapper.class);
        configuration.addMapper(AttResourceRefMapper.class);
        configuration.addMapper(AttResourceVersionMapper.class);
        session = (SqlSession) Proxy.newProxyInstance(SqlSession.class.getClassLoader(), new Class<?>[]{SqlSession.class},
                (proxy, method, args) -> {
                    if ("getConfiguration".equals(method.getName())) {
                        return configuration;
                    }
                    if ("selectList".equals(method.getName())) {
                        sql = configuration.getMappedStatement((String) args[0]).getBoundSql(args[1]).getSql();
                        return Collections.emptyList();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    @Test
    public void projectResourcesHaveOneOrderByInsideDamengPagination() throws Exception {
        AttResourcePageReqVO request = new AttResourcePageReqVO();
        request.setScope("PROJECT");
        request.setProjectId(10L);
        request.setOrderByColumn("createTime");
        request.setIsAsc("desc");

        configuration.getMapper(AttResourceMapper.class, session).selectPage(request);

        assertOrder("CREATE_TIME DESC, ID DESC");
        String pagedSql = DialectFactory.getDialect(DbType.DM).buildPaginationSql(sql, 0, 10).getDialectSql();
        CCJSqlParserUtil.parse(pagedSql);
    }

    @Test
    public void defaultAndRequestedSortsKeepTheirPriority() {
        AttResourceMapper mapper = configuration.getMapper(AttResourceMapper.class, session);
        AttResourcePageReqVO request = new AttResourcePageReqVO();

        mapper.selectPage(request);
        assertOrder("CREATE_TIME DESC, ID DESC");

        request.setOrderByColumn("id");
        request.setIsAsc("asc");
        mapper.selectPage(request);
        assertOrder("ID ASC, CREATE_TIME DESC");

        request.setOrderByColumn("update_time, createTime");
        request.setIsAsc("asc, desc");
        mapper.selectPage(request);
        assertOrder("UPDATE_TIME ASC, CREATE_TIME DESC, ID DESC");
    }

    @Test
    public void relatedListsUseOneOrderByWithTheirExistingIdFallback() {
        AttResourceFunctionPageReqVO functions = sortByCreation(new AttResourceFunctionPageReqVO());
        configuration.getMapper(AttResourceFunctionMapper.class, session).selectPage(functions, "PROJECT", 10L);
        assertOrder("CREATE_TIME ASC, ID DESC");

        AttResourceVersionPageReqVO versions = sortByCreation(new AttResourceVersionPageReqVO());
        configuration.getMapper(AttResourceVersionMapper.class, session).selectPage(versions);
        assertOrder("CREATE_TIME ASC, ID DESC");

        AttResourceRefPageReqVO references = sortByCreation(new AttResourceRefPageReqVO());
        configuration.getMapper(AttResourceRefMapper.class, session).selectPage(references);
        assertOrder("CREATE_TIME ASC, ID DESC");
    }

    private <T extends PageParam> T sortByCreation(T request) {
        request.setOrderByColumn("createTime");
        request.setIsAsc("asc");
        return request;
    }

    private void assertOrder(String expected) {
        String normalized = sql.toUpperCase(Locale.ROOT).replace("\"", "").replace("`", "")
                .replaceAll("\\s+", " ").replaceAll(",\\s*", ", ").trim();
        String orderBy = " ORDER BY ";
        int index = normalized.indexOf(orderBy);
        assertTrue(normalized, index >= 0);
        assertEquals(normalized, index, normalized.lastIndexOf(orderBy));
        assertEquals(expected, normalized.substring(index + orderBy.length()));
    }
}
