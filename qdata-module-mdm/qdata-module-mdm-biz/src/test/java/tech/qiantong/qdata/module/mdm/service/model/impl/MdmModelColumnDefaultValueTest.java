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

import org.junit.jupiter.api.Test;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.dialect.DorisDialect;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MdmModelColumnDefaultValueTest {
    private final MdmModelColumnServiceImpl columnService = new MdmModelColumnServiceImpl();

    @Test
    void rejectsTextAndOutOfRangeNumericDefaultsWithFieldName() {
        MdmModelColumnDO column = MdmModelColumnDO.builder()
                .engName("ID")
                .columnType("TINYINT")
                .build();
        for (String invalid : Arrays.asList("ddd", "1.5", "128", "-129")) {
            column.setDefaultValue(invalid);
            ServiceException error = assertThrows(ServiceException.class,
                    () -> columnService.validateColumnConfiguration(column));
            assertTrue(error.getMessage().contains("字段[ID]"));
        }
        column.setColumnType("INTEGER");
        column.setDefaultValue("asddsfas");
        assertThrows(ServiceException.class, () -> columnService.validateColumnConfiguration(column));
        column.setColumnType("BIGINT");
        column.setDefaultValue("9223372036854775808");
        assertThrows(ServiceException.class, () -> columnService.validateColumnConfiguration(column));
        column.setDefaultValue("9223372036854775807");
        assertDoesNotThrow(() -> columnService.validateColumnConfiguration(column));
        column.setDefaultValue(null);
        assertDoesNotThrow(() -> columnService.validateColumnConfiguration(column));
    }

    @Test
    void quotesDorisDefaultsOnceAndRejectsInvalidNumericValues() {
        DorisDialect dialect = new DorisDialect();
        DbQueryProperty database = new DbQueryProperty("Doris", null, null, null, null, "ODS", null);
        DbColumn id = DbColumn.builder().colName("ID").dataType("TINYINT").colKey(true)
                .nullable(false).dataDefault("1").build();
        DbColumn code = DbColumn.builder().colName("SSS").dataType("VARCHAR2").dataLength("255")
                .colKey(false).nullable(true).dataDefault("'1'").build();
        DbColumn time = DbColumn.builder().colName("CREATE_TIME").dataType("DATETIME").colKey(false)
                .nullable(false).dataDefault("CURRENT_TIMESTAMP").build();
        String sql = dialect.someInternalSqlGenerator(database, "TEST_MODEL", null, Arrays.asList(id, code, time)).get(0);
        assertTrue(sql.contains("`ID` TINYINT NOT NULL DEFAULT '1'"));
        assertTrue(sql.contains("`SSS` VARCHAR(255) DEFAULT '1'"));
        assertFalse(sql.contains("'''1'''"));
        assertTrue(sql.contains("`CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP"));

        id.setDataDefault("ddd");
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> dialect.someInternalSqlGenerator(database, "TEST_MODEL", null, Collections.singletonList(id)));
        assertTrue(error.getMessage().contains("字段[ID]"));
    }
}
