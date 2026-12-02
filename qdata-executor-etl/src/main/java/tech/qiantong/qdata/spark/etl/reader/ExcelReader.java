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

package tech.qiantong.qdata.spark.etl.reader;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.spark.sql.*;
import org.apache.spark.sql.types.DataType;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructField;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.spark.etl.utils.LogUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.alibaba.fastjson2.JSONWriter.Feature.PrettyFormat;

/**
 * <P>
 * Usage:Excel input
 * </p>
 *
 * @author: FXB
 * @create: 2025-04-21 13:34
 **/
@Slf4j
public class ExcelReader implements Reader {
    @Override
    public Dataset<Row> read(SparkSession spark, JSONObject reader, List<String> readerColumns, LogUtils.Params logParams) {
        LogUtils.writeLog(logParams, "*********************************  Initialize task context  ***********************************");
        LogUtils.writeLog(logParams, MessageUtils.messageEn("etl.reader.excel.start"));
        LogUtils.writeLog(logParams, MessageUtils.messageEn("etl.task.start.time", DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS")));
        LogUtils.writeLog(logParams, MessageUtils.messageEn("etl.task.parameters", reader.toJSONString(PrettyFormat)));
        //Parameter information
        JSONObject parameter = reader.getJSONObject("parameter");
        //Field
        List<Object> column = parameter.getJSONArray("column");
        //csv file path
        String path = parameter.getString("path");

        spark.conf().set("dfs.client.use.datanode.hostname", "true");
        Dataset<Row> dataset = spark.read()
                .format("csv")
                .option("header", "true") // If the CSV file has a header
                .option("inferSchema", "true") // Automatically infer data types
                .option("multiLine", "true")
                .option("escape", "\"")
                .load(path);
        dataset = dataset.select(column.stream().map(c -> new Column(((JSONObject) c).getString("columnName"))).toArray(Column[]::new));
        readerColumns.addAll(column.stream().map(c -> ((JSONObject) c).getString("columnName")).collect(Collectors.toList()));
        LogUtils.writeLog(logParams, MessageUtils.messageEn("etl.input.data.count", dataset.count()));
        log.info(MessageUtils.message("log.etl.sample.data"));
        dataset.na().fill("Unknown").show(10);
        LogUtils.writeLog(logParams, MessageUtils.messageEn("etl.sample.data", dataset.na().fill("Unknown").showString(10, 0, false)));
        return dataset;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.EXCEL_READER.getCode();
    }

    private List<Row> readData(Sheet sheet, Integer startData, JSONArray column) {
        List<Row> rows = new ArrayList<>();
        //Read data
        for (int i = startData - 1; i <= sheet.getLastRowNum(); i++) {
            org.apache.poi.ss.usermodel.Row row = sheet.getRow(i);
            List<Object> rowData = new ArrayList<>();

            for (int c = 0; c < column.size(); c++) {
                Cell cell = row.getCell(c);
                JSONObject jsonObject = (JSONObject) column.get(c);
                //Field type
                String type = jsonObject.getString("type");
                //Format
                String format = jsonObject.getString("format");
                if (cell == null) {
                    rowData.add(null);
                    continue;
                }
                switch (type) {
                    case "long":
                        rowData.add(Long.parseLong(cell.toString()));
                        break;
                    case "string":
                        rowData.add(cell.toString());
                        break;
                    case "double":
                        rowData.add(Double.parseDouble(cell.toString()));
                        break;
                    case "date":
                        rowData.add(DateUtil.parse(cell.toString(), format));
                        break;
                    case "bool":
                        rowData.add(cell.getBooleanCellValue());
                        break;
                    case "bytes":
                        rowData.add(cell.getStringCellValue().getBytes());
                        break;
                }

            }
            rows.add(RowFactory.create(rowData.toArray())); // Convert to Spark’s Row type
        }
        return rows;
    }

    /**
     * Generate fields required by sparksql
     *
     * @param column
     * @return
     */
    private List<StructField> createStructType(JSONArray column) {
        log.info("column:{}", column);
        List<StructField> fields = new ArrayList<>(); // Define the field structure, for example: fields.add(DataTypes.createStructField("column1", DataTypes.StringType, false));
        for (Object obj : column) {
            JSONObject jsonObject = (JSONObject) obj;
            //Field type
            String type = jsonObject.getString("type");
            //Field name
            String value = jsonObject.getString("value");
            if (StringUtils.isBlank(value)) {
                value = jsonObject.getString("columnName");
            }

            DataType dataType = null;
            switch (type) {
                case "long":
                    dataType = DataTypes.LongType;
                    break;
                case "string":
                    dataType = DataTypes.StringType;
                    break;
                case "date":
                    dataType = DataTypes.DateType;
                    break;
                case "bool":
                    dataType = DataTypes.BooleanType;
                    break;
                case "bytes":
                    dataType = DataTypes.ByteType;
                    break;
                case "double":
                    dataType = DataTypes.DoubleType;
                    break;
            }
            // Define the field structure, for example:
            fields.add(DataTypes.createStructField(value, dataType, true));
        }
        return fields;
    }
}
