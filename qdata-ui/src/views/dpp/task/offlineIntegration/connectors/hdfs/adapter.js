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

import {createEndpointParams,convertValue,hasValue} from '../../payload/adapterUtils.js'

// HDFS字段归属沿用已确认的输入/输出表单文档。
export const definitions = {
  "sink": [
    {
      "key": "path",
      "label": "文件路径",
      "group": "目标对象配置",
      "description": "输入表示读取位置，输出表示写入目录；相对路径与文件系统前缀遵循插件规则。"
    },
    {
      "key": "file_format_type",
      "label": "文件格式",
      "group": "目标对象配置",
      "description": "决定正文按何种格式解析或写出；必须与实际内容匹配，不仅仅是文件后缀。"
    },
    {
      "key": "sink_columns",
      "label": "输出字段列表",
      "group": "目标对象配置",
      "description": "选择实际写入文件的输出字段；引用字段映射之后的名称并遵守顺序要求。"
    },
    {
      "key": "schema_save_mode",
      "label": "目标结构处理模式",
      "group": "目标对象配置",
      "description": "决定目标结构不存在或已存在时如何处理；数据库表、集合和文件目录的含义不同。"
    },
    {
      "key": "custom_filename",
      "label": "启用自定义文件名",
      "group": "目标对象配置",
      "description": "是否使用指定文件名表达式；关闭时由插件生成文件名。"
    },
    {
      "key": "file_name_expression",
      "label": "文件名表达式",
      "group": "目标对象配置",
      "description": "定义输出文件名模板，例如包含受支持的时间或随机变量；不是完整输出目录。"
    },
    {
      "key": "filename_time_format",
      "label": "文件名时间格式",
      "group": "目标对象配置",
      "description": "文件名表达式使用时间变量时的格式；不改变正文时间字段的格式。"
    },
    {
      "key": "filename_extension",
      "label": "文件扩展名",
      "group": "目标对象配置",
      "description": "覆盖输出文件名的扩展名；不会自动把内容转换成另一种格式。"
    },
    {
      "key": "sheet_name",
      "label": "Excel工作表名称",
      "group": "目标对象配置",
      "description": "指定读取或写入的 Excel Sheet；仅相应格式下生效。"
    },
    {
      "key": "xml_root_tag",
      "label": "XML根标签",
      "group": "目标对象配置",
      "description": "输出 XML 文档的根节点名称；不同于每条记录的节点标签。"
    },
    {
      "key": "xml_row_tag",
      "label": "XML记录标签",
      "group": "目标对象配置",
      "description": "标识一条记录对应的 XML 节点名称；用于分辨每行数据的范围。"
    },
    {
      "key": "xml_use_attr_format",
      "label": "XML属性模式",
      "group": "目标对象配置",
      "description": "决定 XML 值是否按节点属性形式解析或写出；应匹配真实 XML 结构。"
    },
    {
      "key": "data_save_mode",
      "label": "已有数据处理模式",
      "group": "目标写入配置",
      "description": "写入开始前如何处理目标目录中已有数据；不是数据库 Upsert，选项受当前文件插件约束。"
    },
    {
      "key": "field_delimiter",
      "label": "字段分隔符",
      "group": "目标写入配置",
      "description": "同一记录中相邻字段之间的分隔字符，例如逗号或制表符；只用于支持该选项的格式。"
    },
    {
      "key": "row_delimiter",
      "label": "记录分隔符",
      "group": "目标写入配置",
      "description": "文件中相邻记录之间的分隔字符，例如换行；它与一行内部的字段分隔符不同。"
    },
    {
      "key": "encoding",
      "label": "文件内容编码",
      "group": "目标写入配置",
      "description": "读取或写出文件正文时使用的字符编码，例如 UTF-8；与 FTP 命令和文件名编码分开。"
    },
    {
      "key": "enable_header_write",
      "label": "输出表头",
      "group": "目标写入配置",
      "description": "是否在受支持的文本/CSV 输出中写字段名表头。"
    },
    {
      "key": "have_partition",
      "label": "开启分区目录写入",
      "group": "目标写入配置",
      "description": "是否按输出字段生成分区目录；不是数据库物理分区开关。"
    },
    {
      "key": "partition_by",
      "label": "分区目录字段",
      "group": "目标写入配置",
      "description": "决定用哪些映射后的字段划分输出目录；字段顺序影响目录布局。"
    },
    {
      "key": "partition_dir_expression",
      "label": "分区目录表达式",
      "group": "目标写入配置",
      "description": "用分区字段名和值生成目录层级的模板；只在分区写入时使用。"
    },
    {
      "key": "is_partition_field_write_in_file",
      "label": "正文保留分区字段",
      "group": "目标写入配置",
      "description": "决定已经用于分区目录的字段是否也写入文件正文。"
    },
    {
      "key": "compress_codec",
      "label": "文件压缩编码",
      "group": "目标写入配置",
      "description": "配置数据文件本身的压缩或解压方式；选择当前格式与插件实际支持的编码。"
    },
    {
      "key": "batch_size",
      "label": "批量大小",
      "group": "目标写入配置",
      "description": "每批处理的数量；具体是读取条数、写入条数还是扫描提示数量，由当前插件和方向决定。"
    },
    {
      "key": "single_file_mode",
      "label": "单Writer单文件模式",
      "group": "目标写入配置",
      "description": "每个并发 Writer 只输出一个文件；不等于整个作业只产生一个文件。"
    },
    {
      "key": "is_enable_transaction",
      "label": "文件事务提交",
      "group": "目标写入配置",
      "description": "是否使用文件插件的事务提交路径；不是 JDBC XA，也不是消息事务。"
    },
    {
      "key": "create_empty_file_when_no_data",
      "label": "无数据生成空文件",
      "group": "目标写入配置",
      "description": "上游没有记录时是否仍创建输出文件。"
    },
    {
      "key": "tmp_path",
      "label": "写入临时目录",
      "group": "扩展参数",
      "description": "数据提交前临时落盘的位置；需要在目标文件系统中满足权限和提交要求。"
    },
    {
      "key": "csv_string_quote_mode",
      "label": "CSV字符串引用策略",
      "group": "扩展参数",
      "description": "控制哪些 CSV 字符串字段需要加引号；不等于引用字符本身。"
    },
    {
      "key": "max_rows_in_memory",
      "label": "Excel内存行数",
      "group": "扩展参数",
      "description": "写 Excel 时允许驻留内存的行数限制；与每个工作表总行数不同。"
    },
    {
      "key": "sheet_max_rows",
      "label": "Excel单Sheet行数",
      "group": "扩展参数",
      "description": "一个工作表最多容纳的行数；达到限制后的处理遵循插件行为。"
    },
    {
      "key": "parquet_avro_write_timestamp_as_int96",
      "label": "Parquet时间戳INT96",
      "group": "扩展参数",
      "description": "写出时间戳时使用 INT96 兼容表示，只对支持的 Parquet 路径生效。"
    },
    {
      "key": "parquet_avro_write_fixed_as_int96",
      "label": "Parquet定长字段INT96",
      "group": "扩展参数",
      "description": "指定按相应 INT96 兼容规则处理的定长字段列表；不是普通时间戳开关。"
    }
  ],
  "source": [
    {
      "key": "path",
      "label": "文件路径",
      "group": "数据对象配置",
      "description": "输入表示读取位置，输出表示写入目录；相对路径与文件系统前缀遵循插件规则。"
    },
    {
      "key": "file_format_type",
      "label": "文件格式",
      "group": "数据对象配置",
      "description": "决定正文按何种格式解析或写出；必须与实际内容匹配，不仅仅是文件后缀。"
    },
    {
      "key": "schema",
      "label": "字段结构",
      "group": "数据对象配置",
      "description": "声明字段名、类型、顺序及插件支持的约束；用于消息、文件或查询结果与行结构之间的转换。"
    },
    {
      "key": "read_columns",
      "label": "读取列",
      "group": "数据对象配置",
      "description": "明确从来源读取或投影哪些列，顺序及类型必须与字段结构一致。"
    },
    {
      "key": "tables_configs",
      "label": "多对象配置列表",
      "group": "数据对象配置",
      "description": "以数组分别声明多个查询、主题、队列或文件对象及其结构；每项内部字段依插件不同。"
    },
    {
      "key": "sheet_name",
      "label": "Excel工作表名称",
      "group": "数据对象配置",
      "description": "指定读取或写入的 Excel Sheet；仅相应格式下生效。"
    },
    {
      "key": "xml_row_tag",
      "label": "XML记录标签",
      "group": "数据对象配置",
      "description": "标识一条记录对应的 XML 节点名称；用于分辨每行数据的范围。"
    },
    {
      "key": "xml_use_attr_format",
      "label": "XML属性模式",
      "group": "数据对象配置",
      "description": "决定 XML 值是否按节点属性形式解析或写出；应匹配真实 XML 结构。"
    },
    {
      "key": "enable_file_split",
      "label": "开启文件切分",
      "group": "数据读取配置",
      "description": "是否把大文件划成多个读取任务；只对插件支持的文件格式及压缩组合生效。"
    },
    {
      "key": "file_split_size",
      "label": "文件切分大小",
      "group": "数据读取配置",
      "description": "每个逻辑文件分片的目标大小，单位字节；不是记录条数，实际边界依格式对齐。"
    },
    {
      "key": "field_delimiter",
      "label": "字段分隔符及别名",
      "group": "数据读取配置",
      "description": "这两个名称表示同一类字段分隔设置，不是两个同时填写的独立参数；按对应插件支持的规范键提交。"
    },
    {
      "key": "row_delimiter",
      "label": "记录分隔符",
      "group": "数据读取配置",
      "description": "文件中相邻记录之间的分隔字符，例如换行；它与一行内部的字段分隔符不同。"
    },
    {
      "key": "encoding",
      "label": "文件内容编码",
      "group": "数据读取配置",
      "description": "读取或写出文件正文时使用的字符编码，例如 UTF-8；与 FTP 命令和文件名编码分开。"
    },
    {
      "key": "null_format",
      "label": "空值文本表示",
      "group": "数据读取配置",
      "description": "把指定文本表示解释为 null，或按插件支持方向写出空值表示；与空字符串不同。"
    },
    {
      "key": "skip_header_row_number",
      "label": "跳过表头行数",
      "group": "数据读取配置",
      "description": "读取每个文件时跳过开头若干行；不等于按表头名称映射字段。"
    },
    {
      "key": "csv_use_header_line",
      "label": "使用CSV表头",
      "group": "数据读取配置",
      "description": "是否使用 CSV 表头识别字段；需确认首行确实是字段名。"
    },
    {
      "key": "date_format",
      "label": "日期格式",
      "group": "数据读取配置",
      "description": "日期字符串与日期类型转换使用的格式，例如 yyyy-MM-dd；不含时间部分。"
    },
    {
      "key": "datetime_format",
      "label": "日期时间格式",
      "group": "数据读取配置",
      "description": "日期时间字段转换使用的格式；不能与仅日期或仅时间的格式混淆。"
    },
    {
      "key": "time_format",
      "label": "时间格式",
      "group": "数据读取配置",
      "description": "时分秒及可选小数秒转换使用的格式，不包含日期部分。"
    },
    {
      "key": "file_filter_pattern",
      "label": "文件筛选正则",
      "group": "数据读取配置",
      "description": "按文件名或路径匹配需要读取的文件；作用于文件对象，不过滤文件中的业务记录。"
    },
    {
      "key": "filename_extension",
      "label": "文件扩展名",
      "group": "数据读取配置",
      "description": "只扫描指定文件扩展名的来源文件；不改变实际文件内容格式。"
    },
    {
      "key": "file_filter_modified_start",
      "label": "文件修改时间起点",
      "group": "数据读取配置",
      "description": "按文件最后修改时间限定扫描范围的起点；它不是文件中业务时间列的过滤条件。"
    },
    {
      "key": "file_filter_modified_end",
      "label": "文件修改时间终点",
      "group": "数据读取配置",
      "description": "按文件最后修改时间限定扫描范围的终点；按插件约定处理边界。"
    },
    {
      "key": "recursive_file_scan",
      "label": "递归扫描",
      "group": "数据读取配置",
      "description": "是否继续扫描子目录；关闭后不读取更深层目录中的文件。"
    },
    {
      "key": "parse_partition_from_path",
      "label": "从路径解析分区",
      "group": "数据读取配置",
      "description": "把路径中形如 region=cn 的目录片段解析为分区字段；应避免在 Schema 中重复定义相同字段。"
    },
    {
      "key": "discovery_mode",
      "label": "文件发现方式",
      "group": "数据读取配置",
      "description": "决定只扫描一次还是持续发现新文件；普通离线同步使用一次发现路径。"
    },
    {
      "key": "sync_mode",
      "label": "文件同步模式",
      "group": "数据读取配置",
      "description": "决定文件同步采用全量还是更新比较等受支持模式；它不是数据库的追加或 Upsert。"
    },
    {
      "key": "target_path",
      "label": "文件同步对比目标路径",
      "group": "数据读取配置",
      "description": "更新同步等功能用于比较或处理目标文件的路径；不是来源文件路径。"
    },
    {
      "key": "post_sync_action",
      "label": "同步后源文件动作",
      "group": "数据读取配置",
      "description": "同步成功后对来源文件执行插件支持的保留、删除或备份等动作；会影响来源文件。"
    },
    {
      "key": "backup_path",
      "label": "源文件备份路径",
      "group": "数据读取配置",
      "description": "同步后选择备份动作时存放原文件的位置；必须具备访问和写入权限。"
    },
    {
      "key": "quote_char",
      "label": "CSV引用字符",
      "group": "扩展参数",
      "description": "包围 CSV 字段的字符，使字段内的分隔符或换行不被当成记录边界。"
    },
    {
      "key": "escape_char",
      "label": "CSV转义字符",
      "group": "扩展参数",
      "description": "让字段内容中的引号等特殊字符按文本解析，而不是终止字段。"
    },
    {
      "key": "compress_codec",
      "label": "文件压缩编码",
      "group": "扩展参数",
      "description": "配置数据文件本身的压缩或解压方式；选择当前格式与插件实际支持的编码。"
    },
    {
      "key": "archive_compress_codec",
      "label": "归档压缩编码",
      "group": "扩展参数",
      "description": "配置外层归档文件的解包方式；与数据文件自身的压缩编码不同。"
    },
    {
      "key": "excel_engine",
      "label": "Excel读取引擎",
      "group": "扩展参数",
      "description": "选择插件支持的 Excel 解析实现，例如 POI；不同实现的内存和格式支持可能不同。"
    },
    {
      "key": "poi_excel_max_file_size",
      "label": "POI最大文件大小",
      "group": "扩展参数",
      "description": "POI 读取 Excel 时允许的文件大小上限，单位字节；仅对相应读取引擎有效。"
    },
    {
      "key": "binary_chunk_size",
      "label": "二进制分块大小",
      "group": "扩展参数",
      "description": "二进制读取中单个数据块的大小；单位及范围以当前插件为准，不是业务记录条数。"
    },
    {
      "key": "binary_complete_file_mode",
      "label": "完整二进制文件模式",
      "group": "扩展参数",
      "description": "是否以完整文件作为二进制读取单位；与按块读取的行为不同。"
    },
    {
      "key": "sort_files_by_modification_time",
      "label": "按修改时间排序",
      "group": "扩展参数",
      "description": "按文件修改时间安排扫描顺序；不保证并发输出的全局记录顺序。"
    },
    {
      "key": "scan_interval",
      "label": "发现扫描间隔",
      "group": "扩展参数",
      "description": "持续发现模式下两次扫描之间的间隔；一次发现模式通常不需要设置。"
    },
    {
      "key": "start_mode",
      "label": "起始读取方式",
      "group": "扩展参数",
      "description": "指定从哪个起点开始；Kafka 使用消费位点模式，文件服务用于其支持的发现模式，枚举不可混用。"
    },
    {
      "key": "target_hadoop_conf",
      "label": "目标文件系统配置",
      "group": "扩展参数",
      "description": "访问更新同步目标路径所需的 Hadoop 配置对象；不是来源文件系统的配置。"
    },
    {
      "key": "update_strategy",
      "label": "文件更新策略",
      "group": "扩展参数",
      "description": "更新同步中判断和替换目标文件的算法策略；只用于插件支持的更新场景。"
    },
    {
      "key": "compare_mode",
      "label": "文件比较依据",
      "group": "扩展参数",
      "description": "指定如何比较源和目标文件，例如长度及修改时间；不比较数据库业务主键。"
    },
    {
      "key": "update_compare_parallelism",
      "label": "文件比较并发数",
      "group": "扩展参数",
      "description": "更新同步时并行比较源、目标文件的任务数量；不是作业全局并行度。"
    },
    {
      "key": "update_compare_bulk_threshold",
      "label": "批量比较阈值",
      "group": "扩展参数",
      "description": "达到阈值时选择相应批量比较路径；具体单位和触发行为按部署插件核对。"
    },
    {
      "key": "retention_max_age",
      "label": "文件保留期限",
      "group": "扩展参数",
      "description": "文件保留策略允许的最大存续时间；只在插件支持的文件生命周期处理路径中生效。"
    },
    {
      "key": "retention_check_interval",
      "label": "保留策略检查间隔",
      "group": "扩展参数",
      "description": "执行文件保留期限检查的时间间隔；不是文件扫描间隔。"
    }
  ]
}
export const formats = ['text', 'csv', 'json', 'excel', 'parquet', 'orc', 'xml']
const booleans = new Set('enable_file_split csv_use_header_line recursive_file_scan parse_partition_from_path xml_use_attr_format binary_complete_file_mode sort_files_by_modification_time custom_filename enable_header_write have_partition is_partition_field_write_in_file single_file_mode is_enable_transaction create_empty_file_when_no_data parquet_avro_write_timestamp_as_int96'.split(' '))
const numbers = new Set('file_split_size skip_header_row_number poi_excel_max_file_size binary_chunk_size update_compare_parallelism update_compare_bulk_threshold batch_size max_rows_in_memory sheet_max_rows'.split(' '))
const arrays = new Set(['read_columns','sink_columns','partition_by','parquet_avro_write_fixed_as_int96','tables_configs'])
export function typeOf(key) { return booleans.has(key) ? 'boolean' : numbers.has(key) ? 'number' : arrays.has(key) ? 'array' : ['schema','target_hadoop_conf'].includes(key) ? 'object' : 'string' }
export function optionsFor(key, format, side) {
 const modes = { CREATE_SCHEMA_WHEN_NOT_EXIST:'目录不存在时创建', ERROR_WHEN_SCHEMA_NOT_EXIST:'目录不存在时报错', RECREATE_SCHEMA:'删除并重建目录', IGNORE:'跳过目录处理', APPEND_DATA:'保留并追加', DROP_DATA:'清理后写入', ERROR_WHEN_DATA_EXISTS:'已有数据时报错' }
 let values
 if (key === 'schema_save_mode') values = Object.keys(modes).slice(0,4)
 else if (key === 'data_save_mode') values = Object.keys(modes).slice(4)
 else if (key === 'compress_codec') values = side === 'source' || ['text','csv','json'].includes(format) ? ['none','lzo'] : format === 'orc' ? ['none','lzo','snappy','lz4','zlib'] : ['none','lzo','snappy','lz4','gzip','brotli','zstd']
 else values = {excel_engine:['POI','EasyExcel'], archive_compress_codec:['NONE','ZIP','TAR','TAR_GZ','GZ'], csv_string_quote_mode:['ALL','MINIMAL','NONE'], discovery_mode:['once'], sync_mode:['full'], post_sync_action:['none'], encoding:['UTF-8','GBK','GB18030','UTF-16'], date_format:['yyyy-MM-dd','yyyy.MM.dd','yyyy/MM/dd'],datetime_format:['yyyy-MM-dd HH:mm:ss','yyyyMMddHHmmss'],time_format:['HH:mm:ss','HH:mm:ss.SSS']}[key]
 return values?.map(value => ({value,label:modes[value] || value}))
}
export function visible(item, config, side) {
 const k=item.key, f=String(config.file_format_type || 'text').toLowerCase()
 if (['target_path','backup_path','target_hadoop_conf','update_strategy','compare_mode','update_compare_parallelism','update_compare_bulk_threshold','retention_max_age','retention_check_interval','scan_interval','start_mode'].includes(k)) return false
 if (['binary_chunk_size','binary_complete_file_mode'].includes(k)) return false
 if (k === 'file_split_size') return config.enable_file_split === true || config.enable_file_split === 'true'
 if (k === 'enable_file_split') return ['text','csv','json','parquet'].includes(f)
 if (k.startsWith('xml_')) return f === 'xml'
 if (['sheet_name','excel_engine','poi_excel_max_file_size','max_rows_in_memory','sheet_max_rows'].includes(k)) return f === 'excel' && (k !== 'poi_excel_max_file_size' || !config.excel_engine || config.excel_engine === 'POI')
 if (['csv_use_header_line','quote_char','escape_char','csv_string_quote_mode'].includes(k)) return f === 'csv'
 if (['field_delimiter','skip_header_row_number','enable_header_write'].includes(k)) return ['text','csv'].includes(f)
 if (k === 'row_delimiter') return ['text','csv','json'].includes(f)
 if (k === 'null_format') return f === 'text'
 if (k === 'encoding') return ['text','csv','json','xml'].includes(f)
 if (k === 'compress_codec') return side === 'source' ? ['text','csv','json'].includes(f) : ['text','csv','json','orc','parquet'].includes(f)
 if (k === 'archive_compress_codec') return ['text','json','excel','xml'].includes(f)
 if (k.startsWith('parquet_')) return f === 'parquet'
 if (['file_name_expression','filename_time_format'].includes(k)) return config.custom_filename === true || config.custom_filename === 'true'
 if (['partition_by','partition_dir_expression','is_partition_field_write_in_file'].includes(k)) return config.have_partition === true || config.have_partition === 'true'
 if (k === 'batch_size') return config.single_file_mode !== true && config.single_file_mode !== 'true'
 return true
}
// 兼容旧的简易Schema文本，同时不以逗号切断decimal等复合类型。
export function schemaColumns(value) {
 if (!value) return []
 if (typeof value === 'string') {
  try { return schemaColumns(JSON.parse(value)) } catch { return value.split(/[,;\n](?![^()]*\))/).filter(s=>s.trim()).map((s,i)=>{ const [name,...type]=s.trim().split(/[\s:]+/);return {id:name,name,type:type.join(' ')||'string',nullable:true} }) }
 }
 if (Array.isArray(value.columns)) return value.columns.map(c=>({...c,id:c.id||c.name}))
 if (value.fields) return Object.entries(value.fields).map(([name,type])=>({id:name,name,type,nullable:true}))
 return []
}


function validateColumns(columns){
 const names=new Set()
 for(const c of columns){if(!c.name?.trim()||!c.type||names.has(c.name))throw Error('字段名称、类型必填，字段名称不能重复');names.add(c.name)}
}
function buildEndpoint(form,context,side){
 const format=String(form.file_format_type||'text').toLowerCase()
 if(!formats.includes(format))throw Error('当前行映射仅支持text/csv/json/excel/parquet/orc/xml；Binary及文档格式需专用路径')
 if(!form.datasourceId)throw Error('请选择HDFS数据源')
 const source=side==='source', config={}, defs=definitions[side], known=new Map(defs.map(i=>[i.key,i]))
 for(const item of defs){if(item.group==='扩展参数'||!hasValue(form[item.key])||!visible(item,{...form,file_format_type:format},side))continue
 if(['schema','tables_configs'].includes(item.key))continue
 if(typeOf(item.key)==='array' && Array.isArray(form[item.key]) && !form[item.key].length)continue
 config[item.key]=convertValue(form[item.key],typeOf(item.key),item.key)
 }
 config.file_format_type=format
 const seen=new Set()
 for(const row of form.advancedConfig||[]){
 if(!hasValue(row.value))continue
 const key=String(row.name||'').trim()
 if(!key||seen.has(key)||Object.hasOwn(config,key))throw Error('HDFS参数重复或名称为空：'+key)
 seen.add(key)
 if(['fs.defaultFS','hdfs_site_path','remote_user','kerberos_principal','kerberos_keytab_path','krb5_path','datasourceId','connectorType','properties','schema','tables_configs'].includes(key))throw Error(key+'请在数据源管理配置，不可作为任务扩展参数')
 if(['snapshot.fetch_size','snapshot.split.size','partition.lower-bound','partition.upper-bound','pre_sql','primary_keys','enable_upsert','fetch_size'].includes(key))throw Error('请删除旧版HDFS无效高级参数：'+key)
 if(known.has(key)&&!visible(known.get(key),{...form,...config},side))continue
 config[key]=convertValue(row.value,typeOf(key),key)
 }
 if(['target_path','backup_path','target_hadoop_conf','update_strategy','compare_mode','scan_interval','start_mode'].some(k=>Object.hasOwn(config,k)))throw Error('文件持续发现及更新传输参数不适用于当前离线行同步')
 if(config.discovery_mode && config.discovery_mode!=='once')throw Error('离线HDFS仅支持一次发现')
 if(config.sync_mode && config.sync_mode!=='full')throw Error('当前页面为行数据同步，更新文件比较需Binary专用路径')
 if(config.post_sync_action && config.post_sync_action!=='none')throw Error('离线一次发现不支持删除或备份来源文件')
 for(const [key,value] of Object.entries(config)){
 if(typeOf(key)==='number'&&(!Number.isSafeInteger(value)||value<(['file_split_size','batch_size','sheet_max_rows','max_rows_in_memory','poi_excel_max_file_size'].includes(key)?1:0)))throw Error(key+'必须是有效整数')
 const choices=optionsFor(key,format,side)
 if(choices&&!['encoding','date_format','datetime_format','time_format'].includes(key)&&!choices.some(o=>o.value===value))throw Error(key+'的选值不适用当前格式')
 }
 if(config.enable_file_split && ((config.compress_codec&&config.compress_codec!=='none')||(config.archive_compress_codec&&config.archive_compress_codec.toUpperCase()!=='NONE')))throw Error('压缩文件不支持逻辑文件切分，请关闭文件切分')
 if(source){
 const multi=hasValue(form.tables_configs)?convertValue(form.tables_configs,'array','tables_configs'):[]
 if(multi.length){
 if(form.path?.trim()||schemaColumns(form.schema).length)throw Error('多对象配置不能与顶层文件路径、Schema混填')
 let signature='';const identities=new Set()
 for(const entry of multi){if(entry.file_format_type && entry.file_format_type!==format)throw Error('当前多对象读取要求文件格式一致');if(entry.discovery_mode && entry.discovery_mode!=='once' || entry.sync_mode && entry.sync_mode!=='full' || entry.post_sync_action && entry.post_sync_action!=='none')throw Error('多对象也仅支持离线一次发现及全量读取');const cols=schemaColumns(entry.schema);validateColumns(cols);if(!entry.path||!entry.schema?.table||!cols.length)throw Error('多对象每项必须包含path、schema.table和完整字段结构');if(identities.has(entry.schema.table))throw Error('多对象表身份不能重复');identities.add(entry.schema.table);const next=JSON.stringify(cols.map(c=>[c.name,c.type,c.nullable!==false]));if(signature&&signature!==next)throw Error('当前单套映射要求所有对象字段及顺序一致');signature=next;entry.schema={...entry.schema,columns:cols.map(({name,type,nullable})=>({name,type,nullable:nullable!==false}))}}
 config.tables_configs=multi
 }else{
 if(!form.path?.trim())throw Error('请输入文件路径')
 const cols=schemaColumns(form.schema);validateColumns(cols)
 if(!cols.length)throw Error('请先提供实际文件字段结构，当前没有自动获取文件元数据接口')
 config.schema={columns:cols.map(({name,type,nullable})=>({name,type,nullable:nullable!==false}))}
 }
 const fields=config.tables_configs?schemaColumns(config.tables_configs[0].schema):schemaColumns(config.schema)
 if(config.read_columns?.some(k=>!fields.some(f=>f.name===k)))throw Error('读取列必须属于来源Schema')
 if(config.csv_use_header_line && config.skip_header_row_number>0)throw Error('使用CSV表头与跳过表头行数不能同时设置')
 }else{
 if(!form.path?.trim())throw Error('请输入输出目录')
 if(form.write_mode==='upsert')throw Error('HDFS不支持Upsert，请选择文件数据处理模式')
 if(!config.data_save_mode)config.data_save_mode=form.write_mode==='overwrite'?'DROP_DATA':'APPEND_DATA'
 if(config.is_enable_transaction===false)throw Error('当前HDFS事务提交仅支持开启或沿用默认')
 if(config.custom_filename&&!config.file_name_expression?.trim())throw Error('开启自定义文件名后请填写文件名表达式')
 const names=(context.fields||[]).map(f=>f.name)
 for(const key of ['sink_columns','partition_by','parquet_avro_write_fixed_as_int96'])if(config[key]?.some(k=>!names.includes(k)))throw Error(key+'必须选择字段映射后的输出字段')
 if(config.have_partition&&!config.partition_by?.length)throw Error('开启分区目录后请选择分区字段')
 config.schema={columns:(context.fields||[]).map(({name,type,nullable})=>({name,type,nullable:nullable!==false}))}
 }
 return createEndpointParams('HdfsFile',form,config)
}
export default {source:(form,context)=>buildEndpoint(form,context,'source'),sink:(form,context)=>buildEndpoint(form,context,'sink')}