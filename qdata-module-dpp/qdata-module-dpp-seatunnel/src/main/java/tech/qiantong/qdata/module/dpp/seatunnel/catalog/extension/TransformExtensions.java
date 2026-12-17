/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package tech.qiantong.qdata.module.dpp.seatunnel.catalog.extension;

import org.apache.seatunnel.shade.com.fasterxml.jackson.core.type.TypeReference;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * 官方转换插件（seatunnel-transforms-v2）扩展条件的移植实现。
 */
final class TransformExtensions {

    private static final String TRANSFORM_PACKAGE = "org.apache.seatunnel.transform.";

    private TransformExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                TRANSFORM_PACKAGE + "adaptsink.DefineSinkTypeTransformFactory$ColumnsStructureValidator",
                ColumnsStructureValidator::new);
        registrar.add(
                TRANSFORM_PACKAGE + "chunk.TextChunkTransformFactory$OutputFieldNamesValidator",
                OutputFieldNamesValidator::new);
        registrar.add(
                TRANSFORM_PACKAGE + "chunk.TextChunkTransformFactory$TableTransformRulesValidator",
                TableTransformRulesValidator::new);
        registrar.add(
                TRANSFORM_PACKAGE + "copy.CopyFieldTransformFactory$RequireDestFieldValidator",
                RequireDestFieldValidator::new);
        registrar.add(
                TRANSFORM_PACKAGE + "jsonpath.JsonPathTransformFactory$ColumnsValidator",
                JsonPathColumnsValidator::new);
        registrar.add(
                TRANSFORM_PACKAGE + "python.PythonTransformFactory$ColumnsValidator",
                PythonColumnsValidator::new);
        registrar.add(
                TRANSFORM_PACKAGE + "regexextract.RegexExtractTransformFactory$DefaultValuesLengthValidator",
                DefaultValuesLengthValidator::new);
        registrar.add(
                TRANSFORM_PACKAGE + "table.TableFilterTransformFactory$RegexValidator",
                RegexValidator::new);
        registrar.add(
                TRANSFORM_PACKAGE + "validator.DataValidatorTransformFactory$FieldRulesValidator",
                FieldRulesValidator::new);
    }

    // ---------------------------------------------------------------- DefineSinkType

    /**
     * 官方 {@code DefineSinkTypeTransformConfig.COLUMNS}（{@code List<DefineColumnType>}）。
     */
    private static final MirroredOption<List<DefineColumnType>> DEFINE_SINK_TYPE_COLUMNS =
            new MirroredOption<>(
                    Options.key("columns")
                            .type(new TypeReference<List<DefineColumnType>>() {
                            })
                            .noDefaultValue()
                            .withDescription(
                                    "The columns to be defined, the name and type of the column must be set"),
                    DefineColumnType.class,
                    TRANSFORM_PACKAGE + "adaptsink.DefineSinkTypeTransformConfig$DefineColumnType");

    /**
     * 官方 {@code DefineSinkTypeTransformConfig$DefineColumnType} 的镜像：同名属性 column、type，
     * 无参构造加读写方法，Jackson 转换行为（含未知属性报错）一致。
     */
    public static final class DefineColumnType {
        private String column;
        private String type;

        public DefineColumnType() {
        }

        public String getColumn() {
            return column;
        }

        public void setColumn(String column) {
            this.column = column;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }

    /**
     * 对应官方 {@code DefineSinkTypeTransformFactory$ColumnsStructureValidator}，挂在 {@code columns} 上：
     * 每个条目的 column、type 非空白，column 不重复。
     *
     * <p>运行时 columns 为 Map 列表，这里按官方对象类型从配置重新读取（转换失败抛出与官方相同的异常）。
     */
    static final class ColumnsStructureValidator extends PortedExtension {

        ColumnsStructureValidator() {
            super("each column entry must contain non-null 'column' and 'type'",
                    "每个字段项都必须包含不为 null 的 column 和 type");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object ignored) {
            List<DefineColumnType> value = DEFINE_SINK_TYPE_COLUMNS.get(config);
            if (value == null) {
                return false;
            }
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < value.size(); i++) {
                DefineColumnType entry = value.get(i);
                if (entry.getColumn() == null || entry.getColumn().trim().isEmpty()) {
                    throw new OptionValidationException(
                            String.format("columns[%d]：column 名称不能为 null 或空", i));
                }
                if (entry.getType() == null || entry.getType().trim().isEmpty()) {
                    throw new OptionValidationException(
                            String.format("columns[%d]：type 不能为 null 或空", i));
                }
                if (!seen.add(entry.getColumn())) {
                    throw new OptionValidationException(
                            String.format("columns[%d]：字段名 '%s' 重复", i, entry.getColumn()));
                }
            }
            return true;
        }
    }

    // ---------------------------------------------------------------- TextChunk

    /**
     * 官方 {@code TextChunkTransformConfig} 中的参数定义。
     */
    private static final Option<String> TEXT_FIELD =
            Options.key("text_field").stringType().noDefaultValue()
                    .withDescription("The source text field to split into chunks");
    private static final Option<String> OUTPUT_FIELD =
            Options.key("output_field").stringType().defaultValue("chunk").withDescription("output_field");
    private static final Option<String> CHUNK_INDEX_FIELD =
            Options.key("chunk_index_field").stringType().defaultValue("chunk_index")
                    .withDescription("chunk_index_field");
    private static final Option<Integer> CHUNK_SIZE =
            Options.key("chunk_size").intType().defaultValue(1000).withDescription("chunk_size");
    private static final Option<Integer> OVERLAP_SIZE =
            Options.key("overlap_size").intType().defaultValue(0).withDescription("overlap_size");
    private static final Option<List<String>> SEPARATORS =
            Options.key("separators").listType()
                    .defaultValue(Arrays.asList("\n\n", "\n", "。", "！", "？", ". ", " "))
                    .withDescription("separators");
    private static final Option<Boolean> SKIP_EMPTY_TEXT =
            Options.key("skip_empty_text").booleanType().defaultValue(true).withDescription("skip_empty_text");

    /**
     * 对应官方 {@code TextChunkTransformConfig.of(ReadonlyConfig)} 读取的参数与
     * {@code TextChunkTransformFactory.validate(TextChunkTransformConfig)} 的检查。
     */
    private static void validateTextChunk(ReadonlyConfig config) {
        String textField = config.get(TEXT_FIELD);
        String outputField = config.get(OUTPUT_FIELD);
        String chunkIndexField = config.get(CHUNK_INDEX_FIELD);
        int chunkSize = config.get(CHUNK_SIZE);
        int overlapSize = config.get(OVERLAP_SIZE);
        config.get(SEPARATORS);
        boolean skipEmptyText = config.get(SKIP_EMPTY_TEXT);

        if (textField == null || textField.trim().isEmpty()) {
            throw new OptionValidationException("text_field 为必填参数，但未配置");
        }
        if (chunkSize <= 0) {
            throw new OptionValidationException("chunk_size 必须 > 0，实际为 " + chunkSize);
        }
        if (overlapSize < 0 || overlapSize >= chunkSize) {
            throw new OptionValidationException(
                    "overlap_size 必须满足 0 <= overlap_size < chunk_size，实际为 "
                            + overlapSize
                            + "（chunk_size="
                            + chunkSize
                            + "）");
        }
        if (outputField.equals(chunkIndexField)) {
            throw new OptionValidationException(
                    "output_field 与 chunk_index_field 必须不同，但当前都是 '"
                            + outputField
                            + "'");
        }
    }

    /**
     * 对应官方 {@code TextChunkTransformFactory$OutputFieldNamesValidator}，挂在 {@code text_field} 上：
     * output_field 与 chunk_index_field（含默认值）不能相同。
     */
    static final class OutputFieldNamesValidator extends PortedExtension {

        OutputFieldNamesValidator() {
            super("output_field and chunk_index_field must be different", "output_field 与 chunk_index_field 必须不同");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object textField) {
            return !config.get(OUTPUT_FIELD).equals(config.get(CHUNK_INDEX_FIELD));
        }
    }

    /**
     * 对应官方 {@code TextChunkTransformFactory$TableTransformRulesValidator}，挂在 {@code table_transform}
     * 上：每个表级配置按单表规则校验分块参数。
     */
    static final class TableTransformRulesValidator extends PortedExtension {

        TableTransformRulesValidator() {
            super("each table_transform entry must satisfy chunk_size > 0, "
                            + "0 <= overlap_size < chunk_size, and output_field != chunk_index_field",
                    "table_transform 的每一项都必须满足 chunk_size > 0、"
                            + "0 <= overlap_size < chunk_size，且 output_field != chunk_index_field");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<Map<String, Object>> tables = (List<Map<String, Object>>) value;
            if (tables == null) {
                return true;
            }
            for (Map<String, Object> table : tables) {
                validateTextChunk(ReadonlyConfig.fromMap(table));
            }
            return true;
        }
    }

    // ---------------------------------------------------------------- Copy

    /**
     * 官方 {@code CopyTransformConfig.DEST_FIELD}。
     */
    private static final Option<String> COPY_DEST_FIELD =
            Options.key("dest_field").stringType().noDefaultValue().withDescription("Copy Src field to Dest field");

    /**
     * 对应官方 {@code CopyFieldTransformFactory$RequireDestFieldValidator}，挂在 {@code src_field} 上：
     * 配置 src_field 时 dest_field 必须非空白。
     */
    static final class RequireDestFieldValidator extends PortedExtension {

        RequireDestFieldValidator() {
            super("'dest_field' is required when 'src_field' is provided", "配置 src_field 时必须配置 dest_field");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            String destField = config.get(COPY_DEST_FIELD);
            return destField != null && !destField.trim().isEmpty();
        }
    }

    // ---------------------------------------------------------------- JsonPath

    /**
     * 对应官方 {@code JsonPathTransformFactory$ColumnsValidator}，挂在 {@code columns} 上：
     * 每个条目的 path、src_field、dest_field 非空。
     */
    static final class JsonPathColumnsValidator extends PortedExtension {

        JsonPathColumnsValidator() {
            super("each column entry must contain non-empty 'path' and 'dest_field'",
                    "每个字段项都必须包含非空的 path 和 dest_field");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object columns) {
            List<Map<String, Object>> value = (List<Map<String, Object>>) columns;
            if (value == null) {
                return false;
            }
            for (int i = 0; i < value.size(); i++) {
                Map<String, Object> entry = value.get(i);
                Object path = entry.get("path");
                if (path == null
                        || (path instanceof String && ((String) path).trim().isEmpty())
                        || (path instanceof List && ((List<?>) path).isEmpty())) {
                    throw new OptionValidationException(
                            String.format("columns[%d]：path 不能为 null 或空", i));
                }
                Object srcField = entry.get("src_field");
                if (srcField == null
                        || (srcField instanceof String && ((String) srcField).trim().isEmpty())) {
                    throw new OptionValidationException(
                            String.format("columns[%d]：src_field 不能为 null 或空", i));
                }
                Object destField = entry.get("dest_field");
                if (destField == null
                        || (destField instanceof String && ((String) destField).trim().isEmpty())
                        || (destField instanceof List && ((List<?>) destField).isEmpty())) {
                    throw new OptionValidationException(
                            String.format("columns[%d]：dest_field 不能为 null 或空", i));
                }
            }
            return true;
        }
    }

    // ---------------------------------------------------------------- Python

    /**
     * 官方 {@code PythonTransformConfig.DEST_FIELD} 的键。
     */
    private static final String PYTHON_DEST_FIELD_KEY = "dest_field";

    /**
     * 对应官方 {@code PythonTransformFactory$ColumnsValidator}，挂在 {@code columns} 上：
     * 列表非空，每个条目的 dest_field 非空白。
     */
    static final class PythonColumnsValidator extends PortedExtension {

        PythonColumnsValidator() {
            super("each column entry must contain a non-empty 'dest_field'", "每个字段项都必须包含非空的 dest_field");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object columns) {
            List<Map<String, String>> value = (List<Map<String, String>>) columns;
            if (value == null || value.isEmpty()) {
                return false;
            }
            for (int i = 0; i < value.size(); i++) {
                Map<String, String> entry = value.get(i);
                String destField = entry.get(PYTHON_DEST_FIELD_KEY);
                if (destField == null || destField.trim().isEmpty()) {
                    throw new OptionValidationException(
                            String.format("columns[%d]：dest_field 不能为 null 或空", i));
                }
            }
            return true;
        }
    }

    // ---------------------------------------------------------------- RegexExtract

    /**
     * 官方 {@code RegexExtractTransformConfig.KEY_OUTPUT_FIELDS}（{@code listType(String.class)}）。
     */
    private static final Option<List<String>> OUTPUT_FIELDS =
            Options.key("output_fields").listType(String.class).noDefaultValue()
                    .withDescription("Output field names for extracted groups");

    /**
     * 对应官方 {@code RegexExtractTransformFactory$DefaultValuesLengthValidator}，挂在
     * {@code default_values} 上：长度须与 output_fields 相同。
     */
    static final class DefaultValuesLengthValidator extends PortedExtension {

        DefaultValuesLengthValidator() {
            super("'default_values' length must equal 'output_fields' length", "default_values 的长度必须与 output_fields 相同");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object defaultValues) {
            List<String> value = (List<String>) defaultValues;
            if (value == null) {
                return true;
            }
            List<String> outputFields = config.get(OUTPUT_FIELDS);
            return outputFields == null || value.size() == outputFields.size();
        }
    }

    // ---------------------------------------------------------------- TableFilter

    /**
     * 对应官方 {@code TableFilterTransformFactory$RegexValidator}，挂在 database_pattern、
     * schema_pattern、table_pattern 上：非空时须为合法正则表达式。
     */
    static final class RegexValidator extends PortedExtension {

        RegexValidator() {
            super("must be a valid regular expression", "必须是合法的正则表达式");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object pattern) {
            String value = (String) pattern;
            if (value == null || value.isEmpty()) {
                return true;
            }
            try {
                Pattern.compile(value);
                return true;
            } catch (PatternSyntaxException e) {
                return false;
            }
        }
    }

    // ---------------------------------------------------------------- DataValidator

    /**
     * 对应官方 {@code DataValidatorTransformFactory$FieldRulesValidator}，挂在 {@code field_rules} 上：
     * 每个条目须有 field_name，且有 rule_type 或非空 rules。
     */
    static final class FieldRulesValidator extends PortedExtension {

        FieldRulesValidator() {
            super("each field_rules entry must contain 'field_name' and either 'rule_type' or 'rules'",
                    "field_rules 的每一项都必须包含 field_name，以及 rule_type 或 rules 之一");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object fieldRules) {
            List<Map<String, Object>> value = (List<Map<String, Object>>) fieldRules;
            if (value == null) {
                return false;
            }
            for (int i = 0; i < value.size(); i++) {
                Map<String, Object> entry = value.get(i);
                Object fieldName = entry.get("field_name");
                if (fieldName == null
                        || (fieldName instanceof String && ((String) fieldName).trim().isEmpty())) {
                    throw new OptionValidationException(
                            String.format("field_rules[%d]：field_name 不能为 null 或空", i));
                }
                boolean hasRuleType = entry.containsKey("rule_type");
                Object rulesObj = entry.get("rules");
                boolean hasRules = rulesObj instanceof List && !((List<?>) rulesObj).isEmpty();
                if (!hasRuleType && !hasRules) {
                    throw new OptionValidationException(
                            String.format(
                                    "field_rules[%d]：必须包含 rule_type 或非空的 rules", i));
                }
            }
            return true;
        }
    }
}
