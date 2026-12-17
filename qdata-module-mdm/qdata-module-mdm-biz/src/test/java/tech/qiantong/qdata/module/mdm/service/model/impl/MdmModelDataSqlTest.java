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

package tech.qiantong.qdata.module.mdm.service.model.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.dialect.DorisDialect;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelMapper;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelColumnService;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelMaintainRecordService;
import tech.qiantong.qdata.module.mdm.service.push.IMdmIncrementalPushService;
import tech.qiantong.qdata.module.mdm.utils.MdmCodeGenerator;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalMatchers.aryEq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MdmModelDataSqlTest {
    private final MdmModelServiceImpl service = new MdmModelServiceImpl();
    private final DbQuery query = mock(DbQuery.class);

    @BeforeEach
    void setUp() {
        MdmModelMapper modelMapper = mock(MdmModelMapper.class);
        IDaDatasourceApiService datasourceService = mock(IDaDatasourceApiService.class);
        IMdmModelColumnService columnService = mock(IMdmModelColumnService.class);
        DataSourceFactory datasourceFactory = mock(DataSourceFactory.class);
        ReflectionTestUtils.setField(service, "mdmModelMapper", modelMapper);
        ReflectionTestUtils.setField(service, "ddaDatasourceApiService", datasourceService);
        ReflectionTestUtils.setField(service, "mdmModelColumnService", columnService);
        ReflectionTestUtils.setField(service, "dataSourceFactory", datasourceFactory);
        ReflectionTestUtils.setField(service, "maintainRecordService", mock(IMdmModelMaintainRecordService.class));
        ReflectionTestUtils.setField(service, "mdmIncrementalPushService", mock(IMdmIncrementalPushService.class));

        when(modelMapper.selectById(11L)).thenReturn(
                MdmModelDO.builder().id(11L).code("aaaaaaaa").tableName("aaaaaaaa").datasourceId(1L).build());
        DaDatasourceRespDTO datasource = new DaDatasourceRespDTO();
        datasource.setDatasourceType("Doris");
        datasource.setDatasourceConfig("{\"dbname\":\"ODS\",\"username\":\"test\",\"password\":\"test\"}");
        when(datasourceService.getDatasourceById(1L)).thenReturn(datasource);
        when(datasourceFactory.createDbQuery(any())).thenReturn(query);
        when(query.valid()).thenReturn(true);
        when(query.generateCheckTableExistsSQL(any(), eq("aaaaaaaa"))).thenReturn(1);
        when(query.update(anyString())).thenReturn(1);
        DorisDialect dialect = new DorisDialect();
        when(query.quoteIdentifier(anyString())).thenAnswer(call -> dialect.quoteIdentifier(call.getArgument(0)));
        when(columnService.listByModelId(11L)).thenReturn(Arrays.asList(
                MdmModelColumnDO.builder().engName("AS").columnType("INTEGER").pkFlag("1").build(),
                MdmModelColumnDO.builder().engName("ID").columnType("VARCHAR").columnLength(255L).build(),
                MdmModelColumnDO.builder().engName("MDM_ID").columnType("BIGINT").pkFlag("1").build(),
                MdmModelColumnDO.builder().engName("CREATE_TIME").columnType("DATETIME").build(),
                MdmModelColumnDO.builder().engName("UPDATE_TIME").columnType("DATETIME").build()));
    }

    @Test
    void insertsReservedColumnAndKeepsTextId() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("AS", 222);
        data.put("ID", "1111aaaa");

        assertEquals(1, service.addModelData(11L, data, 1L, "测试用户"));
        verify(query).queryList(contains("WHERE `AS` = 222"));
        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(query).update(sql.capture());
        assertTrue(sql.getValue().startsWith("INSERT INTO aaaaaaaa (`AS`,`ID`,"));
        assertTrue(sql.getValue().contains("VALUES (222,'1111aaaa',"));
    }

    @Test
    void updatesReservedColumnAndQuotesPrimaryKeyCheck() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("MDM_ID", "2131225036548812800");
        data.put("AS", 222);

        assertEquals(1, service.updateModelData(11L, data, 1L, "测试用户"));
        verify(query).queryList(contains("WHERE `AS` = 222 AND `MDM_ID` != 2131225036548812800"));
        verify(query).update(contains("UPDATE aaaaaaaa SET `AS` = 222"));
    }

    @Test
    void quotesReservedColumnInSerialNumberLookup() {
        MdmModelColumnDO column = MdmModelColumnDO.builder().engName("AS")
                .codeFlag("1").codeGenType("1").codeFixedPrefix("CODE").codeRestType("1").build();
        assertEquals("CODE-0001",
                MdmCodeGenerator.generateAutoCodes(Collections.singletonList(column), query, "aaaaaaaa").get("AS"));
        verify(query).queryList(eq("SELECT MAX(`AS`) AS max_code FROM aaaaaaaa WHERE `AS` LIKE ?"),
                aryEq(new Object[]{"CODE-%"}));
    }
}
