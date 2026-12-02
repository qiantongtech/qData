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

package tech.qiantong.qdata.module.dpp.utils.ds.component;

import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;

import java.util.HashMap;
import java.util.Map;

/**
 * <P>
 * Purpose: Register task components
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-12 17:19
 **/
public class ComponentRegistry {

    private final Map<String, ComponentItem> componentItemMap = new HashMap<>();

    public ComponentRegistry() {
        this.componentItemMap.put(TaskComponentTypeEnum.DB_READER.getCode(), new DBReaderComponent());

        this.componentItemMap.put(TaskComponentTypeEnum.EXCEL_READER.getCode(), new ExcelReaderComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.CSV_READER.getCode(), new CsvReaderComponent());


        this.componentItemMap.put(TaskComponentTypeEnum.SPARK_CLEAN.getCode(), new SparkCleanComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.SORT_RECORD.getCode(), new SortTransitionComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.FIELD_DERIVATION.getCode(), new FieldDerivationTransitionComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.DATA_DEDUPLICATION.getCode(), new DataDeduplicationTransitionComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.VALUE_MAP.getCode(), new ValueMapTransitionComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.ADD_CONSTANT.getCode(), new AddConstantTransitionComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.SELECT_FIELDS.getCode(), new SelectFieldsTransitionComponent());


        this.componentItemMap.put(TaskComponentTypeEnum.DB_WRITER.getCode(), new DBWriterComponent());



        this.componentItemMap.put(TaskComponentTypeEnum.SQL_DEV.getCode(), new SQLComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.PROCEDURE_DEV.getCode(), new ProcedureComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.SUB_PROCESS.getCode(), new SubProcessComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.SPARK_SQL_DEV.getCode(), new SparkSQLComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.SHELL_DEV.getCode(), new ShellComponent());
    }

    public ComponentItem getComponentItem(String code) {
        return this.componentItemMap.get(code);
    }
}
