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

package tech.qiantong.qdata.spark.etl.transition;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.apache.spark.sql.*;
import org.apache.spark.sql.types.DataTypes;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.spark.etl.utils.LogUtils;

import java.util.*;
import java.util.stream.Collectors;

import static com.alibaba.fastjson2.JSONWriter.Feature.PrettyFormat;

/**
 * Field
 */
public class SelectFieldsTransition implements Transition {

    @Override
    public String code() {
        return TaskComponentTypeEnum.SELECT_FIELDS.getCode();
    }

    /**
     * @param spark
     * @param dataset
     * @param transition
     * @param logParams
     * @return
     */
    @Override
    public Dataset<Row> transition(SparkSession spark, Dataset<Row> dataset, JSONObject transition, LogUtils.Params logParams) {
        LogUtils.writeLog(logParams, "*********************************  Initialize task context  ***********************************");
        LogUtils.writeLog(logParams, MessageUtils.messageEn("etl.transition.select.start"));
        LogUtils.writeLog(logParams, MessageUtils.messageEn("etl.task.start.time", DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS")));
        LogUtils.writeLog(logParams, MessageUtils.messageEn("etl.task.parameters", transition.toJSONString(PrettyFormat)));

        JSONObject parameter = transition.getJSONObject("parameter");

        JSONArray tableFields = parameter.getJSONArray("tableFields");
        if (tableFields == null || tableFields.isEmpty()) {
            throw new IllegalArgumentException(MessageUtils.messageEn("etl.error.select.fields.empty"));
        }

        JSONArray removeFields = parameter.getJSONArray("removeFields");

        // Original column set to facilitate existence verification and keepOthers
        Set<String> originalCols = new HashSet<>(Arrays.asList(dataset.columns()));
        Set<String> outputNames = new HashSet<>();

        Dataset<Row> result = dataset;

        // 1. Field selection + renaming + type conversion
        List<Column> selectedColumns = new ArrayList<>();
        Set<String> renameTargets = new HashSet<>();

        for (int i = 0; i < tableFields.size(); i++) {
            JSONObject field = tableFields.getJSONObject(i);
            String inputField = field.getString("inputField");
            String outputField = field.getString("outputField");
            String type = field.getString("type");
            Integer length = field.getInteger("length");      // Length, accuracy
            Integer scale = field.getInteger("precision");   // Length, accuracy

            if (outputField == null || outputField.trim().isEmpty()) {
                throw new IllegalArgumentException(MessageUtils.messageEn("etl.error.output.field.empty"));
            }
            if (outputNames.contains(outputField)) {
                throw new IllegalArgumentException(MessageUtils.messageEn("etl.error.output.field.duplicate", outputField));
            }


            Column col = functions.col(inputField);

            // Type conversion
            if (type != null) {
                switch (type.toLowerCase()) {
                    case "string":
                        col = col.cast(DataTypes.StringType);
                        break;
                    case "int":
                    case "integer":
                        col = col.cast(DataTypes.IntegerType);
                        break;
                    case "long":
                        col = col.cast(DataTypes.LongType);
                        break;
                    case "double":
                        col = col.cast(DataTypes.DoubleType);
                        break;
                    case "boolean":
                        col = col.cast(DataTypes.BooleanType);
                        break;
                    case "date":
                        col = col.cast(DataTypes.DateType);
                        break;
                    case "timestamp":
                        col = col.cast(DataTypes.TimestampType);
                        break;
                    default:
                        // Don't handle unknown types
                }
            }

            // Accuracy, length processing
            if (length != null || scale != null) {
                switch (type.toLowerCase()) {
                    case "string":
                        if (length != null && length > 0) {
                            col = functions.substring(col, 1, length);
                        }
                        // string does not handle scale
                        break;
                    case "double":
                        if (scale != null && scale >= 0) {
                            col = functions.bround(col, scale);
                        }
                        // double does not handle length
                        break;
                    case "int":
                    case "integer":
                        col = col.cast(DataTypes.IntegerType);
                        if (length != null && length > 0) {
                            // Simple range check (for example, length=3 means -999 ~ 999 is allowed)
                            int maxVal = (int) Math.pow(10, length) - 1;
                            int minVal = -maxVal;
                            col = functions.when(col.gt(maxVal), maxVal)
                                    .when(col.lt(minVal), minVal)
                                    .otherwise(col);
                        }
                        break;
                    case "long":
                        col = col.cast(DataTypes.LongType);
                        if (length != null && length > 0) {
                            long maxVal = (long) Math.pow(10, length) - 1;
                            long minVal = -maxVal;
                            col = functions.when(col.gt(maxVal), maxVal)
                                    .when(col.lt(minVal), minVal)
                                    .otherwise(col);
                        }
                        break;

                    // Other numeric/date/boolean types usually do not have length/scale constraints
                    default:
                        // no-op
                }
            }


            if (!inputField.equals(outputField)) {
                col = col.alias(outputField);
            }

            selectedColumns.add(col);
            renameTargets.add(outputField);
        }

        // 2. Execute select to retain other undeclared original columns + append selected columns (may have the same name, the latter will overwrite)
        List<String> otherCols = originalCols.stream()
                .filter(c -> !outputNames.contains(c))
                .collect(Collectors.toList());
        result = dataset.selectExpr(otherCols.toArray(new String[0]));
        for (int i = 0; i < selectedColumns.size(); i++) {
            Column c = selectedColumns.get(i);
            String outName = tableFields.getJSONObject(i).getString("outputField");
            result = result.withColumn(outName, c);
        }

        // 3. Delete fields
        if (removeFields != null && !removeFields.isEmpty()) {
            for (int i = 0; i < removeFields.size(); i++) {
                JSONObject removedField = removeFields.getJSONObject(i);
                String fieldName = removedField.getString("inputField");
                if (fieldName == null || fieldName.trim().isEmpty()) {
                    fieldName = removedField.getString("columnName");
                }
                if (fieldName == null || fieldName.trim().isEmpty()) {
                    throw new IllegalArgumentException("A removed field must specify columnName or inputField");
                }
                if (fieldName != null && result.columns() != null && Arrays.asList(result.columns()).contains(fieldName)) {
                    result = result.drop(fieldName);
                }
            }
        }

        result.printSchema();
        result.show(10, false);

        return result;
    }
}
