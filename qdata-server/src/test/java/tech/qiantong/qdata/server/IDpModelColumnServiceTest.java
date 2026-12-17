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

package tech.qiantong.qdata.server;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelColumnSaveReqVO;
import tech.qiantong.qdata.module.dp.dal.dataobject.model.DpModelColumnDO;
import tech.qiantong.qdata.module.dp.dal.mapper.model.DpModelColumnMapper;
import tech.qiantong.qdata.module.dp.service.model.impl.DpModelColumnServiceImpl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class IDpModelColumnServiceTest {
    @Mock
    private DpModelColumnMapper modelColumnMapper;

    @InjectMocks
    private DpModelColumnServiceImpl modelColumnService;

    @Test
    public void createsModelColumnsWithNumericDepartmentIds() {
        List<DpModelColumnSaveReqVO> columns = Arrays.asList(
                modelColumn("name", "VARCHAR", "101"),
                modelColumn("quantity", "INTEGER", "102"),
                modelColumn("amount", "DECIMAL", "103"));

        assertTrue(modelColumnService.createDpModelColumnList(columns));

        ArgumentCaptor<DpModelColumnDO> insertedColumns = ArgumentCaptor.forClass(DpModelColumnDO.class);
        verify(modelColumnMapper, times(columns.size())).insert(insertedColumns.capture());
        List<Long> departmentIds = insertedColumns.getAllValues().stream()
                .map(DpModelColumnDO::getAuthorityDept)
                .collect(Collectors.toList());
        assertEquals(Arrays.asList(101L, 102L, 103L), departmentIds);
    }

    private static DpModelColumnSaveReqVO modelColumn(String name, String type, String departmentId) {
        DpModelColumnSaveReqVO column = new DpModelColumnSaveReqVO();
        column.setModelId(1001L);
        column.setEngName(name);
        column.setColumnType(type);
        column.setAuthorityDept(departmentId);
        return column;
    }
}
