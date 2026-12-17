package tech.qiantong.qdata.quality.utils.quality;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.BinaryExpression;
import net.sf.jsqlparser.expression.DateValue;
import net.sf.jsqlparser.expression.DoubleValue;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.Function;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.NotExpression;
import net.sf.jsqlparser.expression.Parenthesis;
import net.sf.jsqlparser.expression.SignedExpression;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.TimeValue;
import net.sf.jsqlparser.expression.TimestampValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.expression.operators.relational.Between;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.expression.operators.relational.GreaterThan;
import net.sf.jsqlparser.expression.operators.relational.GreaterThanEquals;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.expression.operators.relational.IsNullExpression;
import net.sf.jsqlparser.expression.operators.relational.LikeExpression;
import net.sf.jsqlparser.expression.operators.relational.MinorThan;
import net.sf.jsqlparser.expression.operators.relational.MinorThanEquals;
import net.sf.jsqlparser.expression.operators.relational.NotEqualsTo;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.parser.CCJSqlParser;
import net.sf.jsqlparser.parser.Token;
import net.sf.jsqlparser.parser.TokenMgrException;
import net.sf.jsqlparser.schema.Column;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.quality.dal.dataobject.quality.QualityRuleEntity;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Resolves application-selected table metadata and binds values in quality SELECTs. */
public final class QualitySelectSql {

    private static final Set<String> COMPARISONS =
            new HashSet<>(Arrays.asList("=", "<>", "!=", "<", ">", "<=", ">="));
    private static final Set<String> CONDITION_OPERATORS =
            new HashSet<>(Arrays.asList("=", "<>", "<", ">", "<=", ">=", "IS_NULL", "NOT_NULL"));
    private static final Set<String> SCALAR_FUNCTIONS =
            new HashSet<>(Arrays.asList("UPPER", "LOWER", "TRIM", "LENGTH", "LEN", "ABS"));
    private static final Pattern SIMPLE_IDENTIFIER = Pattern.compile("[A-Za-z0-9_]+");
    private static final char PARAMETER_MARKER = 0;
    private static final Pattern PARAMETER_PATTERN =
            Pattern.compile(PARAMETER_MARKER + "([0-9]+)" + PARAMETER_MARKER);

    /** Prevents instantiation of this utility class. */
    private QualitySelectSql() {
    }

    /** Validates the tables and columns referenced by the rule and registers JDBC parameters. */
    public static List<DbColumn> resolveRule(Connection connection, DbQuery dbQuery,
                                             DbQueryProperty property, QualityRuleEntity rule, Parameters parameters)
            throws SQLException {
        Metadata metadata = new Metadata(connection, dbQuery, property);
        Table table = metadata.resolveTable(rule.getTableName());
        List<DbColumn> columns = metadata.columns(table);
        String checkedWhere = renderWhere(rule.getWhereClause(), metadata, table, columns, parameters);
        Map<String, Object> config = rule.getConfig() == null
                ? new HashMap<>() : new HashMap<>(rule.getConfig());
        resolveEntries(config, "conditions", condition -> {
            condition.put("leftField", metadata.column(columns, condition.get("leftField")));
            condition.put("rightField", metadata.column(columns, condition.get("rightField")));
            condition.put("operator", operator(condition.get("operator"), COMPARISONS));
        });
        resolveEntries(config, "preconditions", condition -> {
            condition.put("columnName", metadata.column(columns, condition.get("columnName")));
            condition.put("operator", operator(condition.get("operator"), CONDITION_OPERATORS));
            Object value = condition.get("value");
            if (value != null && !(value instanceof String)
                    && !(value instanceof Number) && !(value instanceof Boolean)) {
                throw invalid("quality.error.validation.failed", "Quality check failed. Please check the rule settings and try again.");
            }
        });
        if (config.containsKey("relatedTable") || config.containsKey("relatedColumn")) {
            Table related = metadata.resolveTable(string(config.get("relatedTable")));
            config.put("relatedTable", metadata.tableSql(related));
            config.put("relatedColumn", metadata.column(metadata.columns(related), config.get("relatedColumn")));
        }

        rule.setConfig(config);
        rule.setTableName(metadata.tableSql(table));
        if (rule.getRuleColumns() != null) {
            List<String> ruleColumns = rule.getRuleColumns().stream()
                    .map(column -> metadata.column(columns, column))
                    .collect(Collectors.toList());
            rule.setRuleColumns(ruleColumns);
            rule.setRuleColumn(String.join(", ", ruleColumns));
        }
        rule.setWhereClause(checkedWhere);
        rule.setShowErrorColumns(columns.stream().map(DbColumn::getColName).collect(Collectors.toList()));
        return columns;
    }

    /** Validates and rewrites each condition in a copy of the configuration. */
    private static void resolveEntries(Map<String, Object> config, String key, Consumer<Map<String, Object>> resolve) {
        Object rows = config.get(key);
        if (rows == null) {
            return;
        }
        if (!(rows instanceof Collection<?>)) {
            throw invalid("quality.error.validation.failed", "Quality check failed. Please check the rule settings and try again.");
        }
        List<Map<String, Object>> checked = new ArrayList<>();
        for (Object row : (Collection<?>) rows) {
            if (!(row instanceof Map<?, ?>)) {
                throw invalid("quality.error.validation.failed", "Quality check failed. Please check the rule settings and try again.");
            }
            Map<String, Object> fields = new HashMap<>();
            ((Map<?, ?>) row).forEach((field, value) -> fields.put(string(field), value));
            resolve.accept(fields);
            checked.add(fields);
        }
        config.put(key, checked);
    }

    /** Parses supported WHERE predicates and registers their literal values for binding. */
    private static String renderWhere(String where, Metadata metadata, Table table,
                                      List<DbColumn> columns, Parameters parameters) {
        if (where == null || where.trim().isEmpty()) {
            return "";
        }
        if (where.length() > 500) {
            throw invalid("quality.error.validation.failed", "Quality check failed. Please check the rule settings and try again.");
        }
        try {
            validateWhereStructure(where, metadata.sqlServer);
            Expression expression = CCJSqlParserUtil.parseCondExpression(
                    where, false, parser -> parser.withSquareBracketQuotation(metadata.sqlServer));
            return new Where(metadata, table, columns, parameters).predicate(expression);
        } catch (JSQLParserException | TokenMgrException e) {
            throw invalid("quality.error.validation.where.syntax", "Invalid or unsupported WHERE condition. Check the syntax, functions, and values.");
        }
    }

    /** Rejects query statements and statement separators while preserving quoted literal text. */
    private static void validateWhereStructure(String where, boolean sqlServer) {
        CCJSqlParser parser = CCJSqlParserUtil.newParser(where);
        parser.withSquareBracketQuotation(sqlServer);
        for (Token token = parser.getNextToken(); token.kind != 0; token = parser.getNextToken()) {
            if (";".equals(token.image) || "UNION".equalsIgnoreCase(token.image)
                    || "SELECT".equalsIgnoreCase(token.image) || "INTERSECT".equalsIgnoreCase(token.image)
                    || "EXCEPT".equalsIgnoreCase(token.image)) {
                throw invalid("quality.error.validation.where.structure",
                        "The WHERE condition does not meet security requirements. Only filters on the current table are supported. Cross-table queries, subqueries, and other SQL statements that do not filter rows are unsupported. Revise the condition and try again.");
            }
        }
    }

    /** Accepts only operators supported by the current rule. */
    private static String operator(Object value, Set<String> allowed) {
        String operator = string(value);
        if (!allowed.contains(operator)) {
            throw invalid("quality.error.validation.failed", "Quality check failed. Please check the rule settings and try again.");
        }
        return operator;
    }

    /** Reads a name or text setting and rejects non-string values. */
    private static String string(Object value) {
        if (value instanceof String) {
            return (String) value;
        }
        throw invalid("quality.error.validation.failed", "Quality check failed. Please check the rule settings and try again.");
    }

    /** Creates a validation error for an invalid rule parameter. */
    private static ServiceException invalid(String key, String message) {
        return new ServiceException(key, message, Integer.valueOf(400));
    }

    public static final class Parameters {

        /** Registers an execution parameter or quotes a value for SQL text inspection. */
        public static String literal(Parameters parameters, Object value) {
            return parameters == null ? "'" + String.valueOf(value).replace("'", "''") + "'"
                    : parameters.bind(value);
        }


        private final List<Object> values = new ArrayList<>();

        /** Registers a value and returns an internal marker for SQL generation. */
        public String bind(Object value) {
            String marker = String.valueOf(PARAMETER_MARKER) + values.size() + PARAMETER_MARKER;
            values.add(value);
            return marker;
        }

        /** Binds values in SQL marker order, including repeated markers. */
        public PreparedStatement prepare(Connection connection, String template) throws SQLException {
            Matcher matches = PARAMETER_PATTERN.matcher(template);
            List<Object> arguments = new ArrayList<>();
            while (matches.find()) {
                arguments.add(values.get(Integer.parseInt(matches.group(1))));
            }
            PreparedStatement statement = connection.prepareStatement(matches.replaceAll("?"));
            try {
                for (int index = 0; index < arguments.size(); index++) {
                    statement.setObject(index + 1, arguments.get(index));
                }
                return statement;
            } catch (SQLException | RuntimeException e) {
                try {
                    statement.close();
                } catch (SQLException closeFailure) {
                    e.addSuppressed(closeFailure);
                }
                throw e;
            }
        }
    }

    private static final class Metadata {

        private final DatabaseMetaData metadata;
        private final DbQuery dbQuery;
        private final DbQueryProperty property;
        private final String catalog;
        private final String schema;
        private final DbDialect dialect;
        private final boolean sqlServer;
        private final boolean catalogNamespace;

        /** Determines the metadata lookup scope and the database's identifier quotes. */
        private Metadata(Connection connection, DbQuery dbQuery, DbQueryProperty property) throws SQLException {
            this.dbQuery = dbQuery;
            this.property = property;
            metadata = connection.getMetaData();
            dialect = DialectFactory.getDialect(DbType.getDbType(property.getDbType()));
            catalogNamespace = dialect.usesCatalogForTableNamespace();
            catalog = catalogNamespace ? property.getDbName() : connection.getCatalog();
            schema = dialect.metadataSchema(connection, property);
            sqlServer = dialect.supportsBracketQuotedIdentifiers();
        }

        /** Finds a unique matching table in the current data source. */
        private Table resolveTable(String requested) throws SQLException {
            if (requested == null || requested.trim().isEmpty()) {
                throw invalid("quality.error.validation.failed", "Quality check failed. Please check the rule settings and try again.");
            }
            List<Table> candidates = new ArrayList<>();
            try (ResultSet rows = metadata.getTables(catalog, pattern(schema), pattern(requested), null)) {
                while (rows.next()) {
                    String name = rows.getString("TABLE_NAME");
                    String rowSchema = rows.getString("TABLE_SCHEM");
                    String rowCatalog = rows.getString("TABLE_CAT");
                    if (requested.equalsIgnoreCase(name) && (schema == null || schema.equals(rowSchema))
                            && (catalog == null || Objects.equals(catalog, rowCatalog))) {
                        candidates.add(new Table(rowCatalog, rowSchema, name));
                    }
                }
            }
            if (candidates.size() > 1) {
                candidates.removeIf(candidate -> !requested.equals(candidate.name));
            }
            if (candidates.size() != 1) {
                throw invalid("quality.error.validation.table.resolve", "The target table or its columns are unavailable. Check the selected data source, table, and access permissions.");
            }
            return candidates.get(0);
        }

        /** Reuses the shared column lookup for verified MySQL-family catalogs and tables with simple names. */
        private List<DbColumn> columns(Table table) throws SQLException {
            if (catalogNamespace && catalog != null && SIMPLE_IDENTIFIER.matcher(catalog).matches()
                    && SIMPLE_IDENTIFIER.matcher(table.name).matches()) {
                List<DbColumn> columns = dbQuery.getTableColumns(property, table.name);
                if (columns != null && !columns.isEmpty()) {
                    return columns;
                }
            }
            return jdbcColumns(table);
        }

        /** Reads columns using the fully qualified table name returned by JDBC metadata. */
        private List<DbColumn> jdbcColumns(Table table) throws SQLException {
            List<DbColumn> columns = new ArrayList<>();
            try (ResultSet rows = metadata.getColumns(table.catalog, pattern(table.schema), pattern(table.name), null)) {
                while (rows.next()) {
                    if (!table.name.equals(rows.getString("TABLE_NAME"))
                            || !Objects.equals(table.schema, rows.getString("TABLE_SCHEM"))
                            || !Objects.equals(table.catalog, rows.getString("TABLE_CAT"))) {
                        continue;
                    }
                    columns.add(DbColumn.builder()
                            .tableName(table.name)
                            .colName(rows.getString("COLUMN_NAME"))
                            .colComment(rows.getString("REMARKS"))
                            .colPosition(rows.getInt("ORDINAL_POSITION"))
                            .dataType(rows.getString("TYPE_NAME"))
                            .dataLength(rows.getString("COLUMN_SIZE"))
                            .dataScale(rows.getString("DECIMAL_DIGITS"))
                            .dataDefault(rows.getString("COLUMN_DEF"))
                            .nullable(rows.getInt("NULLABLE") == DatabaseMetaData.columnNullable)
                            .build());
                }
            }
            if (columns.isEmpty()) {
                throw invalid("quality.error.validation.table.resolve", "The target table or its columns are unavailable. Check the selected data source, table, and access permissions.");
            }
            return columns;
        }

        /** Escapes wildcards in JDBC metadata search patterns. */
        private String pattern(String value) throws SQLException {
            if (value == null) {
                return null;
            }
            String escape = metadata.getSearchStringEscape();
            return escape == null || escape.isEmpty()
                    ? value : value.replace(escape, escape + escape).replace("%", escape + "%").replace("_", escape + "_");
        }

        /** Builds a SQL table reference using the qualified name from metadata. */
        private String tableSql(Table table) {
            String owner = catalogNamespace ? table.catalog : table.schema;
            return owner == null || owner.isEmpty()
                    ? quote(table.name) : quote(owner) + "." + quote(table.name);
        }

        /** Resolves a column in the target table and rejects missing or ambiguous names. */
        private String column(List<DbColumn> columns, Object requested) {
            String name = string(requested);
            List<String> matches = columns.stream().map(DbColumn::getColName)
                    .filter(candidate -> candidate.equalsIgnoreCase(name))
                    .collect(Collectors.toList());
            if (matches.contains(name)) {
                return quote(name);
            }
            if (matches.size() == 1) {
                return quote(matches.get(0));
            }
            throw invalid("quality.error.validation.column.resolve", "Quality field is missing or ambiguous in the selected table");
        }

        /** Quotes a verified identifier using the current database's quoting rules. */
        private String quote(String name) {
            if (name.indexOf(PARAMETER_MARKER) < 0) {
                try {
                    String quotedName = dialect.quoteIdentifier(name, metadata);
                    if (quotedName != null) {
                        return quotedName;
                    }
                } catch (SQLException e) {
                    throw invalid("quality.error.validation.table.resolve", "The target table or its columns are unavailable. Check the selected data source, table, and access permissions.");
                }
            }
            throw invalid("quality.error.validation.failed", "Quality check failed. Please check the rule settings and try again.");
        }
    }

    private static final class Table {

        private final String catalog;
        private final String schema;
        private final String name;

        /** Stores the qualified table name returned by metadata. */
        private Table(String catalog, String schema, String name) {
            this.catalog = catalog;
            this.schema = schema;
            this.name = name;
        }
    }

    private static final class Where {

        private final Metadata metadata;
        private final Table table;
        private final List<DbColumn> columns;
        private final Parameters parameters;

        /** Stores the table, columns, and parameters available to the predicate parser. */
        private Where(Metadata metadata, Table table, List<DbColumn> columns, Parameters parameters) {
            this.metadata = metadata;
            this.table = table;
            this.columns = columns;
            this.parameters = parameters;
        }

        /** Renders only supported predicate nodes. */
        private String predicate(Expression expression) {
            if (expression instanceof Parenthesis) {
                return "(" + predicate(((Parenthesis) expression).getExpression()) + ")";
            }
            if (expression instanceof NotExpression) {
                return "NOT (" + predicate(((NotExpression) expression).getExpression()) + ")";
            }
            if (expression instanceof AndExpression || expression instanceof OrExpression) {
                BinaryExpression binary = (BinaryExpression) expression;
                return "(" + predicate(binary.getLeftExpression())
                        + (expression instanceof AndExpression ? " AND " : " OR ")
                        + predicate(binary.getRightExpression()) + ")";
            }
            if (expression instanceof EqualsTo || expression instanceof NotEqualsTo
                    || expression instanceof GreaterThan || expression instanceof GreaterThanEquals
                    || expression instanceof MinorThan || expression instanceof MinorThanEquals) {
                BinaryExpression binary = (BinaryExpression) expression;
                String comparison = operator(binary.getStringExpression(), COMPARISONS);
                return value(binary.getLeftExpression()) + " " + comparison + " " + value(binary.getRightExpression());
            }
            if (expression instanceof IsNullExpression) {
                IsNullExpression check = (IsNullExpression) expression;
                return value(check.getLeftExpression()) + (check.isNot() ? " IS NOT NULL" : " IS NULL");
            }
            if (expression instanceof Between) {
                Between check = (Between) expression;
                return value(check.getLeftExpression()) + (check.isNot() ? " NOT BETWEEN " : " BETWEEN ")
                        + value(check.getBetweenExpressionStart()) + " AND " + value(check.getBetweenExpressionEnd());
            }
            if (expression instanceof LikeExpression) {
                LikeExpression check = (LikeExpression) expression;
                String like = check.isCaseInsensitive() ? " ILIKE " : " LIKE ";
                String escape = check.getEscape() == null ? "" : " ESCAPE " + literal(check.getEscape());
                return value(check.getLeftExpression()) + (check.isNot() ? " NOT" : "") + like
                        + value(check.getRightExpression()) + escape;
            }
            if (expression instanceof InExpression) {
                InExpression check = (InExpression) expression;
                Expression right = check.getRightExpression();
                if (right instanceof ExpressionList<?>) {
                    ExpressionList<?> items = (ExpressionList<?>) right;
                    if (!items.isEmpty()) {
                        return value(check.getLeftExpression()) + (check.isNot() ? " NOT IN (" : " IN (")
                                + items.stream().map(this::literal).collect(Collectors.joining(", ")) + ")";
                    }
                }
            }
            throw invalid("quality.error.validation.where.syntax", "Invalid or unsupported WHERE condition. Check the syntax, functions, and values.");
        }

        /** Resolves a target column, a supported function, or a bindable literal. */
        private String value(Expression expression) {
            if (expression instanceof Column) {
                Column column = (Column) expression;
                net.sf.jsqlparser.schema.Table qualifier = column.getTable();
                if (qualifier != null && qualifier.getName() != null
                        && (!table.name.equalsIgnoreCase(unquote(qualifier.getName()))
                        || (qualifier.getSchemaName() != null
                        && !unquote(qualifier.getSchemaName()).equalsIgnoreCase(
                        metadata.catalogNamespace ? table.catalog : table.schema)))) {
                    throw invalid("quality.error.validation.where.table", "Quality Where condition must use the selected table");
                }
                return metadata.column(columns, unquote(column.getColumnName()));
            }
            if (expression instanceof Parenthesis) {
                return "(" + value(((Parenthesis) expression).getExpression()) + ")";
            }
            if (expression instanceof Function) {
                Function function = (Function) expression;
                String name = function.getName().toUpperCase(Locale.ROOT);
                if (SCALAR_FUNCTIONS.contains(name) && function.getParameters() != null
                        && function.getParameters().getExpressions().size() == 1) {
                    return name + "(" + value(function.getParameters().getExpressions().get(0)) + ")";
                }
                throw invalid("quality.error.validation.where.syntax", "Invalid or unsupported WHERE condition. Check the syntax, functions, and values.");
            }
            return literal(expression);
        }

        /** Converts supported literals to JDBC values and registers them for binding. */
        private String literal(Expression expression) {
            if (expression instanceof StringValue && ((StringValue) expression).getPrefix() == null) {
                return parameters.bind(((StringValue) expression).getNotExcapedValue());
            }
            if (expression instanceof LongValue || expression instanceof DoubleValue) {
                return parameters.bind(new BigDecimal(expression.toString()));
            }
            if (expression instanceof SignedExpression) {
                Expression value = ((SignedExpression) expression).getExpression();
                if (value instanceof LongValue || value instanceof DoubleValue) {
                    return parameters.bind(new BigDecimal(expression.toString()));
                }
            }
            if (expression instanceof DateValue) {
                return parameters.bind(((DateValue) expression).getValue());
            }
            if (expression instanceof TimeValue) {
                return parameters.bind(((TimeValue) expression).getValue());
            }
            if (expression instanceof TimestampValue) {
                return parameters.bind(((TimestampValue) expression).getValue());
            }
            throw invalid("quality.error.validation.where.syntax", "Invalid or unsupported WHERE condition. Check the syntax, functions, and values.");
        }

        /** Strips identifier quotes before matching names against metadata. */
        private String unquote(String name) {
            if (name.length() > 1) {
                char open = name.charAt(0);
                char close = name.charAt(name.length() - 1);
                if ((open == close && (open == '"' || open == '`')) || (open == '[' && close == ']')) {
                    return name.substring(1, name.length() - 1).replace("" + close + close, "" + close);
                }
            }
            return name;
        }
    }
}
