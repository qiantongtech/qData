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

package tech.qiantong.qdata.module.system.utils;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.alter.Alter;
import net.sf.jsqlparser.statement.alter.AlterExpression;
import net.sf.jsqlparser.statement.comment.Comment;
import net.sf.jsqlparser.statement.create.table.ColumnDefinition;
import net.sf.jsqlparser.statement.create.table.CreateTable;
import net.sf.jsqlparser.statement.create.table.Index;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.module.dp.api.model.dto.DpModelColumnReqDTO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 将首个建表语句及其字段注释转换为模型字段，整个过程不执行 SQL。
 */
public final class SqlParseUtils {

    private static final Pattern CREATE_TABLE = Pattern.compile("^CREATE\\s+TABLE\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern COLUMN_COMMENT = Pattern.compile("^COMMENT\\s+ON\\s+COLUMN\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern ALTER_TABLE = Pattern.compile("^ALTER\\s+TABLE\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PRIMARY_KEY = Pattern.compile("\\bPRIMARY\\s+KEY\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern TYPE_SIZE = Pattern.compile("^\\s*(\\d+)(?:\\s+(?:CHAR|BYTE))?\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Set<String> DEFAULT_END = new HashSet<>(Arrays.asList(
            "NOT", "NULL", "PRIMARY", "UNIQUE", "COMMENT", "CONSTRAINT", "CHECK", "REFERENCES",
            "COLLATE", "AUTO_INCREMENT", "IDENTITY", "GENERATED", "ON"));

    private SqlParseUtils() {
    }

    /**
     * 注释和主键按所属表匹配，避免多表脚本中的同名字段互相覆盖。
     */
    public static List<DpModelColumnReqDTO> parse(String sqlText) {
        return parse(sqlText, null);
    }

    /** 按数据库类型解析 DDL，并使用对应方言统一字段类型。 */
    public static List<DpModelColumnReqDTO> parse(String sqlText, String dbType) {
        DbDialect dbDialect = getDialect(dbType);
        if (sqlText == null || sqlText.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL不能为空");
        }
        List<String> statements = splitStatements(sqlText);
        try {
            CreateTable createTable = null;
            for (String sql : statements) {
                if (CREATE_TABLE.matcher(sql).find()) {
                    Statement statement = CCJSqlParserUtil.parse(sql);
                    if (statement instanceof CreateTable) {
                        createTable = (CreateTable) statement;
                    }
                    break;
                }
            }
            if (createTable == null || createTable.getColumnDefinitions() == null
                    || createTable.getColumnDefinitions().isEmpty()) {
                throw new IllegalArgumentException("SQL中未找到包含字段定义的CREATE TABLE语句");
            }

            Map<String, String> comments = new HashMap<>();
            Set<String> primaryKeys = new HashSet<>();
            if (createTable.getIndexes() != null) {
                for (Index index : createTable.getIndexes()) {
                    if ("PRIMARY KEY".equalsIgnoreCase(index.getType())) {
                        addPrimaryKeys(primaryKeys, index.getColumnsNames());
                    }
                }
            }
            // 仅解析需要的附加语句，序列等非标准方言不影响建表字段提取。
            for (String sql : statements) {
                if (COLUMN_COMMENT.matcher(sql).find()) {
                    Comment comment = (Comment) CCJSqlParserUtil.parse(sql);
                    if (comment.getColumn() != null
                            && sameTable(createTable.getTable(), comment.getColumn().getTable())) {
                        comments.put(normalizeName(comment.getColumn().getColumnName()),
                                comment.getComment().getValue().replace("''", "'"));
                    }
                } else if (ALTER_TABLE.matcher(sql).find() && PRIMARY_KEY.matcher(sql).find()) {
                    Alter alter = (Alter) CCJSqlParserUtil.parse(sql);
                    if (sameTable(createTable.getTable(), alter.getTable())) {
                        for (AlterExpression expression : alter.getAlterExpressions()) {
                            addPrimaryKeys(primaryKeys, expression.getPkColumns());
                            // 具名约束由解析器存放在索引节点，而非 pkColumns 中。
                            Index index = expression.getIndex();
                            if (index != null && "PRIMARY KEY".equalsIgnoreCase(index.getType())) {
                                addPrimaryKeys(primaryKeys, index.getColumnsNames());
                            }
                        }
                    }
                }
            }

            List<DpModelColumnReqDTO> result = new ArrayList<>();
            for (ColumnDefinition definition : createTable.getColumnDefinitions()) {
                DbColumn column = toDbColumn(definition, comments, primaryKeys, result.size() + 1);
                if (dbDialect != null) {
                    // 不同数据库的字段类型先转换为统一模型类型，再构造模型字段 DTO。
                    DbColumn standardColumn = dbDialect.toStandardColumn(column);
                    column = standardColumn == null ? column : standardColumn;
                }
                // 复用 DTO 构造方法，主键与必填标志和数据库元数据导入保持一致。
                result.add(new DpModelColumnReqDTO(column));
            }
            return result;
        } catch (JSQLParserException exception) {
            throw new IllegalArgumentException("SQL解析失败，请检查建表语句及字段注释语法", exception);
        }
    }

    /** 根据请求中的数据库类型获取方言，类型不支持时返回明确的业务异常。 */
    private static DbDialect getDialect(String dbType) {
        if (dbType == null || dbType.trim().isEmpty()) {
            return null;
        }
        try {
            return DialectFactory.getDialect(DbType.getDbType(dbType));
        } catch (Exception exception) {
            throw new IllegalArgumentException("不支持的数据库类型：" + dbType, exception);
        }
    }

    /** 将解析器字段转换为 DTO 构造方法所需的数据库字段信息。 */
    private static DbColumn toDbColumn(ColumnDefinition definition, Map<String, String> comments,
                                       Set<String> primaryKeys, int position) throws JSQLParserException {
        DbColumn column = new DbColumn();
        String columnName = unquoteName(definition.getColumnName());
        column.setColName(columnName);
        column.setDataType(definition.getColDataType().getDataType().toUpperCase(Locale.ROOT));
        List<String> arguments = definition.getColDataType().getArgumentsStringList();
        if (arguments != null && !arguments.isEmpty()) {
            column.setDataLength(numericSize(arguments.get(0)));
            if (arguments.size() > 1) {
                column.setDataScale(numericSize(arguments.get(1)));
            }
        }
        column.setColPosition(position);
        column.setColComment(comments.getOrDefault(normalizeName(columnName), ""));
        List<String> specs = definition.getColumnSpecs() == null
                ? Collections.emptyList() : definition.getColumnSpecs();
        boolean primaryKey = primaryKeys.contains(normalizeName(columnName));
        boolean required = false;
        for (int specIndex = 0; specIndex < specs.size(); specIndex++) {
            String spec = specs.get(specIndex);
            String next = specIndex + 1 < specs.size() ? specs.get(specIndex + 1) : "";
            if ("PRIMARY".equalsIgnoreCase(spec) && "KEY".equalsIgnoreCase(next)) {
                primaryKey = true;
            } else if ("NOT".equalsIgnoreCase(spec) && "NULL".equalsIgnoreCase(next)) {
                required = true;
            } else if ("COMMENT".equalsIgnoreCase(spec) && !next.isEmpty()) {
                column.setColComment(unquoteString(next));
                specIndex++;
            } else if ("DEFAULT".equalsIgnoreCase(spec)) {
                int defaultEnd = specIndex + 1;
                while (defaultEnd < specs.size()
                        && (defaultEnd == specIndex + 1
                        || !DEFAULT_END.contains(specs.get(defaultEnd).toUpperCase(Locale.ROOT)))) {
                    defaultEnd++;
                }
                String expression = String.join(" ", specs.subList(specIndex + 1, defaultEnd));
                column.setDataDefault(CCJSqlParserUtil.parseExpression(expression).toString());
                specIndex = defaultEnd - 1;
            }
        }
        column.setColKey(primaryKey);
        // 主键列隐含非空；nullable=true 在 DTO 中转换为必填标志 "0"。
        column.setNullable(!required && !primaryKey);
        return column;
    }

    /** 支持 VARCHAR(512 CHAR)，枚举等非数字类型参数不作为字段长度。 */
    private static String numericSize(String argument) {
        Matcher matcher = TYPE_SIZE.matcher(argument);
        return matcher.matches() ? matcher.group(1) : null;
    }

    private static void addPrimaryKeys(Set<String> primaryKeys, List<String> columns) {
        if (columns != null) {
            for (String column : columns) {
                primaryKeys.add(normalizeName(column));
            }
        }
    }

    /** 有模式限定时必须匹配模式，无模式限定时按表名匹配。 */
    private static boolean sameTable(Table expected, Table actual) {
        if (actual == null || !normalizeName(expected.getName()).equals(normalizeName(actual.getName()))) {
            return false;
        }
        String expectedSchema = expected.getSchemaName();
        String actualSchema = actual.getSchemaName();
        return expectedSchema == null || actualSchema == null
                || normalizeName(expectedSchema).equals(normalizeName(actualSchema));
    }

    private static String normalizeName(String name) {
        return unquoteName(name).toUpperCase(Locale.ROOT);
    }

    /** 去除标识符外围引号，返回模型可直接使用的字段名。 */
    private static String unquoteName(String name) {
        if (name.length() >= 2) {
            char first = name.charAt(0);
            char last = name.charAt(name.length() - 1);
            if ((first == '"' && last == '"') || (first == '`' && last == '`')) {
                String quote = String.valueOf(first);
                return name.substring(1, name.length() - 1).replace(quote + quote, quote);
            }
        }
        return name;
    }

    private static String unquoteString(String value) {
        if (value.startsWith("'") && value.endsWith("'")) {
            return value.substring(1, value.length() - 1).replace("''", "'");
        }
        return value;
    }

    /**
     * 按引号外的分号拆分语句，忽略 SQL 注释中的伪语句和分号。
     */
    private static List<String> splitStatements(String sqlText) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        char quote = 0;
        boolean lineComment = false;
        boolean blockComment = false;
        for (int position = 0; position < sqlText.length(); position++) {
            char character = sqlText.charAt(position);
            char next = position + 1 < sqlText.length() ? sqlText.charAt(position + 1) : 0;
            if (lineComment) {
                if (character == '\n' || character == '\r') {
                    lineComment = false;
                    current.append(' ');
                }
            } else if (blockComment) {
                if (character == '*' && next == '/') {
                    blockComment = false;
                    current.append(' ');
                    position++;
                }
            } else if (quote != 0) {
                current.append(character);
                if (character == quote) {
                    if (next == quote) {
                        current.append(next);
                        position++;
                    } else {
                        quote = 0;
                    }
                }
            } else if (character == '-' && next == '-') {
                lineComment = true;
                position++;
            } else if (character == '/' && next == '*') {
                blockComment = true;
                position++;
            } else if (character == ';') {
                if (!current.toString().trim().isEmpty()) {
                    statements.add(current.toString().trim());
                }
                current.setLength(0);
            } else {
                current.append(character);
                if (character == '\'' || character == '"' || character == '`') {
                    quote = character;
                }
            }
        }
        if (quote != 0 || blockComment) {
            throw new IllegalArgumentException("SQL解析失败，存在未闭合的引号或注释");
        }
        if (!current.toString().trim().isEmpty()) {
            statements.add(current.toString().trim());
        }
        return statements;
    }
}
