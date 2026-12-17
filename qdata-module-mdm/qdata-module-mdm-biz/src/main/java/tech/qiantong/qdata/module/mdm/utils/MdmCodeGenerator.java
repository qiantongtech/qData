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

package tech.qiantong.qdata.module.mdm.utils;

import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;
import tech.qiantong.qdata.module.mdm.enums.MdmCodeFlagEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmCodeGenTypeEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmCodeResetTypeEnum;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * 主数据编码生成工具类
 *
 * @author qData
 * @date 2026-05-26
 */
@Slf4j
public class MdmCodeGenerator {

    /**
     * 自动生成编码字段值（通过 SQL MAX() 在数据库层计算，避免全表数据加载到内存）
     *
     * @param columns   模型字段列表
     * @param dbQuery   数据库查询对象
     * @param tableName 表名
     * @return 需要设置的编码字段Map
     */
    public static Map<String, Object> generateAutoCodes(List<MdmModelColumnDO> columns,
                                                         DbQuery dbQuery,
                                                         String tableName) {
        // 筛选出启用了编码规则的字段
        List<MdmModelColumnDO> codeColumns = columns.stream()
                .filter(col -> MdmCodeFlagEnum.isYes(col.getCodeFlag()))
                .filter(col -> MdmCodeGenTypeEnum.isAuto(col.getCodeGenType()))
                .collect(Collectors.toList());

        if (codeColumns.isEmpty()) {
            return new java.util.HashMap<>();
        }

        // 为每个编码字段生成编码
        Map<String, Object> codeMap = new java.util.HashMap<>();
        for (MdmModelColumnDO column : codeColumns) {
            String codeValue = generateSingleCode(column, dbQuery, tableName);
            codeMap.put(column.getEngName(), codeValue);
        }

        return codeMap;
    }

    /**
     * 生成单个字段的编码
     */
    private static String generateSingleCode(MdmModelColumnDO column, DbQuery dbQuery, String tableName) {
        String engName = column.getEngName();
        String prefix = column.getCodeFixedPrefix() != null ? column.getCodeFixedPrefix() : "";
        String datePart = getDatePart(column);
        int serialLength = getSerialLength(column);
        String resetType = column.getCodeRestType();

        // 2. 通过 SQL MAX() 获取最大流水号
        int maxSerial = getMaxSerialNumberFromDb(dbQuery, tableName, engName, prefix, datePart, resetType);
        int nextSerial = maxSerial + 1;

        // 3. 格式化流水号（补零）
        String serialPart = String.format("%0" + serialLength + "d", nextSerial);

        // 4. 拼接完整编码（各部分用-分隔）
        String fullCode = joinCodeParts(prefix, datePart, serialPart);

        log.info("生成编码 - 字段: {}, 编码: {}", engName, fullCode);
        return fullCode;
    }

    public static int getMinimumCodeLength(MdmModelColumnDO column) {
        String serial = String.format("%0" + getSerialLength(column) + "d", 1);
        return joinCodeParts(column.getCodeFixedPrefix(), getDatePart(column), serial).length();
    }

    private static String getDatePart(MdmModelColumnDO column) {
        String format = column.getCodeDateFormat();
        return format == null || format.isEmpty() ? "" : DateUtil.format(new Date(), format);
    }

    private static int getSerialLength(MdmModelColumnDO column) {
        Long length = column.getCodeSerialLength();
        if (length == null) {
            return 4;
        }
        if (length < 1 || length > 20) {
            throw new ServiceException("流水号位数应为 1 到 20 的整数，请修改流水号位数。");
        }
        return length.intValue();
    }

    private static String joinCodeParts(String prefix, String datePart, String serialPart) {
        StringJoiner parts = new StringJoiner("-");
        if (prefix != null && !prefix.isEmpty()) {
            parts.add(prefix);
        }
        if (!datePart.isEmpty()) {
            parts.add(datePart);
        }
        return parts.add(serialPart).toString();
    }

    /**
     * 通过 SQL MAX() 获取最大流水号，避免将全表数据加载到内存。
     * <p>
     * 编码格式: prefix + datePart + serialPart（固定长度补零）
     * 利用 MAX(string) 的字典序特性，当 prefix + datePart 相同时，
     * MAX 结果即为最大流水号对应的编码。
     *
     * @param dbQuery    数据库查询对象
     * @param tableName  表名
     * @param fieldName  编码字段名
     * @param prefix     固定前缀
     * @param datePart   日期部分
     * @param resetType  重置类型（1:不重置 2:每年 3:每月 4:每日）
     * @return 最大流水号
     */
    private static int getMaxSerialNumberFromDb(DbQuery dbQuery,
                                                 String tableName,
                                                 String fieldName,
                                                 String prefix,
                                                 String datePart,
                                                 String resetType) {
        String likePattern;
        if (MdmCodeResetTypeEnum.isNoReset(resetType)) {
            // 不重置：匹配所有以 prefix- 开头的编码
            likePattern = prefix + "-%";
        } else {
            // 按日期重置：匹配 prefix-datePart- 开头的编码
            likePattern = prefix + "-" + datePart + "-%";
        }

        String quotedField = dbQuery.quoteIdentifier(fieldName);
        String sql = String.format("SELECT MAX(%s) AS max_code FROM %s WHERE %s LIKE ?",
                quotedField, tableName, quotedField);

        List<Map<String, Object>> result = dbQuery.queryList(sql, new Object[]{likePattern});
        if (result == null || result.isEmpty()) {
            return 0;
        }

        Object maxCodeObj = result.get(0).get("max_code");
        if (maxCodeObj == null) {
            return 0;
        }

        String maxCode = maxCodeObj.toString();

        // 从最大编码中提取流水号部分（格式：prefix-datePart-serialPart）
        String serialStr;
        if (MdmCodeResetTypeEnum.isNoReset(resetType)) {
            // 不重置：流水号在最后一个 - 之后
            int lastDash = maxCode.lastIndexOf("-");
            serialStr = lastDash >= 0 ? maxCode.substring(lastDash + 1) : maxCode;
        } else {
            // 按日期重置：流水号在 prefix-datePart- 之后
            String prefixPart = prefix + "-" + datePart + "-";
            serialStr = maxCode.substring(prefixPart.length());
        }

        if (serialStr == null || serialStr.isEmpty()) {
            return 0;
        }

        try {
            return Integer.parseInt(serialStr);
        } catch (NumberFormatException e) {
            log.warn("解析流水号失败, 编码: {}", maxCode);
            return 0;
        }
    }

    /**
     * 从编码中提取流水号（用于不重置的情况）
     */
    private static String extractSerialNumber(String code, String prefix, int dateLength) {
        if (code == null || code.isEmpty()) {
            return null;
        }

        int startIndex = prefix.length() + dateLength;
        if (startIndex >= code.length()) {
            return null;
        }

        return code.substring(startIndex);
    }
}
