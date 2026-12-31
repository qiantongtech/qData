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

export default {
  'ai_model_platform': {
    'DeepSeek': 'DeepSeek',
    'TongYi': 'TongYi Qianwen',
  },
  'att_perm_tier_type': {
    '1': 'Administrative Division',
    '2': 'River Basin Organization',
  },
  'att_rule_audit_q_dimension': {
    '1': 'Completeness',
    '2': 'Accuracy',
    '3': 'Consistency',
    '4': 'Standardization',
    '5': 'Timeliness',
  },
  'att_rule_audit_type': {
    '1': 'Character Validation',
    '2': 'Numeric Validation',
    '3': 'Null Value Validation',
    '4': 'Length Validation',
    '5': 'Duplicate Check',
    '6': 'Format Check',
  },
  'att_rule_clean_type': {
    '1': 'String Conversion',
    '2': 'Numeric Processing',
    '3': 'Time Processing',
    '4': 'Duplicate Value Processing',
    '5': 'Null Value Processing',
  },
  'att_rule_level': {
    '1': 'Field Level',
    '2': 'Table Level',
  },
  'auth_app_type': {
    '0': 'Web',
    '1': 'App',
    '2': 'Mini Program',
  },
  'auth_public': {
    '0': 'Private',
    '1': 'Public',
  },
  'column_type': {
    ' DATETIME': ' DATETIME',
    'BIGINT': 'BIGINT',
    'CHAR': 'CHAR',
    'DATE': 'DATE',
    'DECIMAL': 'DECIMAL',
    'DOUBLE': 'DOUBLE',
    'FLOAT': 'FLOAT',
    'INTEGER': 'INTEGER',
    'NUMBER': 'NUMBER',
    'NUMERIC': 'NUMERIC',
    'TEXT': 'TEXT',
    'TIMESTAMP': 'TIMESTAMP',
    'TINYINT': 'TINYINT',
    'VARCHAR': 'VARCHAR',
    'VARCHAR2': 'VARCHAR2',
  },
  'container_server_status': {
    '0': 'Disabled',
    '1': 'Enabled',
  },
  'da_api_param_operator': {
    '1': 'Equals',
    '2': 'Not Equals',
    '3': 'Full Fuzzy Query',
    '4': 'Left Fuzzy Query',
    '5': 'Right Fuzzy Query',
    '6': 'Greater Than',
    '7': 'Greater Than or Equal',
    '8': 'Less Than',
    '9': 'Less Than or Equal',
    '10': 'Is Null',
    '11': 'Is Not Null',
    '12': 'IN',
  },
  'da_asset_api_column_type': {
    'Array': 'Array',
    'Boolean': 'Boolean',
    'Date': 'Date',
    'Double': 'Double',
    'Integer': 'Integer',
    'Long': 'Long',
    'Object': 'Object',
    'String': 'String',
  },
  'da_asset_api_method': {
    'GET': 'GET',
    'POST': 'POST',
  },
  'da_asset_apply_status': {
    '1': 'Pending Review',
    '2': 'Rejected',
    '3': 'Approved',
  },
  'da_asset_geo_file_type': {
    'geojson': 'geojson',
  },
  'da_asset_gis_type': {
    '1': 'WMTS',
  },
  'da_asset_operate_status': {
    '1': 'Executing',
    '2': 'Failed',
    '3': 'Succeeded',
    '4': 'Rollback Failed',
    '5': 'Rollback Succeeded',
  },
  'da_asset_operate_type': {
    '1': 'Add',
    '2': 'Modify',
  },
  'da_asset_source': {
    '1': 'Data Discovery',
    '2': 'Data Model',
  },
  'da_asset_type': {
    '1': 'Database Table',
    '2': 'External API',
    '3': 'Geospatial Service',
    '4': 'Vector Data',
    '5': 'Video Data',
    '6': 'File Data',
    '7': 'Unstructured Data',
  },
  'da_asset_video_platform': {
    '1': 'Hikvision',
    '2': 'Dahua',
  },
  'da_assets_audit_status1': {
    '1': 'Pending Review',
    '2': 'Approved',
    '3': 'Rejected',
  },
  'da_assets_status': {
    '1': 'Unpublished',
    '2': 'Published',
  },
  'da_discovery_table_change_flag': {
    '1': 'Added',
    '2': 'Modified',
    '3': 'Deleted',
    '4': 'No Change',
  },
  'da_discovery_table_change_ignore_flag': {
    '0': 'No',
    '1': 'Ignored',
  },
  'da_discovery_table_change_status': {
    '1': 'Pending Submission',
    '2': 'Submitted',
  },
  'da_discovery_table_log_status': {
    '1': 'Submitted',
    '2': 'Revoked',
  },
  'da_discovery_task_log_status': {
    '1': 'Running',
    '2': 'Succeeded',
    '3': 'Failed',
  },
  'da_discovery_task_status': {
    '0': 'Online',
    '1': 'Offline',
  },
  'da_sensitive_level_rule': {
    '1': 'All',
    '2': 'Starting Position',
    '3': 'Custom',
  },
  'da_sensitive_status': {
    '0': 'Offline',
    '1': 'Online',
  },
  'datasource_type': {
    'DM8': 'DM8',
    'Doris': 'Doris',
    'FTP': 'FTP',
    'HDFS': 'HDFS',
    'Hive': 'Hive',
    'Kafka': 'Kafka',
    'Kingbase8': 'Kingbase8',
    'MySql': 'MySQL',
    'Oracle': 'Oracle',
    'Oracle11': 'Oracle11',
    'OSS-ALIYUN': 'OSS (Alibaba Cloud)',
    'Phoenix': 'Phoenix',
    'PostgreSQL': 'PostgreSQL',
    'SQL_Server': 'SQL Server',
    'SQL_Server2008': 'SQL Server2008',
  },
  'day_report': {
    '0': 'Working',
    '1': 'Leave',
  },
  'ddp_etl_node_type': {
    'DATAX': 'DATAX',
    'PROCEDURE': 'PROCEDURE',
    'SPARK': 'SPARK',
    'SQL': 'SQL',
    'SUB_PROCESS': 'SUB_PROCESS',
  },
  'defect_status': {
    '1': 'Pending',
    '2': 'Resolved',
  },
  'dm_data_layer_category': {
    '1': 'Source Layer',
    '2': 'Common Layer',
    '3': 'Application Layer',
  },
  'dm_data_layer_specification_status': {
    '0': 'Closed',
    '1': 'Open',
  },
  'dp_build_log_build_status': {
    '1': 'Not Created',
    '2': 'Creating',
    '3': 'Completed',
  },
  'dp_data_elem_code_type': {
    '1': 'Data Element',
    '2': 'Code Table',
  },
  'dp_data_elem_rules_type': {
    '1': 'Audit Rules',
    '2': 'Clean Rules',
  },
  'dp_document_standard_type': {
    '1': 'Standard',
    '2': 'Logical Model',
    '3': 'Data Element',
    '4': 'Code Table',
  },
  'dp_document_status': {
    '1': 'Draft',
    '2': 'Upcoming',
    '3': 'Current',
    '4': 'Revising',
    '5': 'Transition Period',
    '6': 'Abolished',
  },
  'dp_document_type': {
    '1': 'National Standard',
    '2': 'Industry Standard',
    '3': 'Local Standard',
    '4': 'Group Standard',
  },
  'dp_model_column_nullable_flag': {
    '0': 'No',
    '1': 'Yes',
  },
  'dp_model_column_pk_flag': {
    '0': 'No',
    '1': 'Yes',
  },
  'dp_model_create_type': {
    '1': 'Manual Entry',
    '2': 'Generated from Materialized Table',
  },
  'dp_model_status': {
    '0': 'Disabled',
    '1': 'Enabled',
  },
  'dp_template_build_log_build_status': {
    '1': 'Not Created',
    '2': 'Creating',
    '3': 'Succeeded',
    '4': 'Failed',
    '5': 'Already Exists',
  },
  'dp_template_data_source_type': {
    '1': 'Manual Entry',
    '2': 'Generated from Materialized Table',
  },
  'dp_template_online_status': {
    '0': 'Not Online',
    '1': 'Online',
  },
  'dpp_connection': {
    '0': 'Data Connection',
    '1': 'Asset Table',
    '2': 'SQL',
  },
  'dpp_etl_node_component_type': {
    '1': 'Database Input',
    '2': 'EXCEL Input',
    '3': 'Kafka Input',
    '31': 'Spark Clean',
    '51': 'SQL Development',
    '52': 'Stored Procedure Development',
    '53': 'SparkSql Development',
    '71': 'Sub-task',
    '91': 'Database Output',
  },
  'dpp_etl_node_instance': {
    '0': 'Submitted Successfully',
    '1': 'Running',
    '3': 'Paused',
    '5': 'Stopped',
    '6': 'Failed',
    '7': 'Succeeded',
    '8': 'Fault Tolerance Required',
    '9': 'Kill',
    '12': 'Delayed Execution',
    '13': 'Force Success',
    '17': 'Dispatched',
  },
  'dpp_etl_node_priority': {
    'HIGH': 'High',
    'HIGHEST': 'Highest',
    'LOW': 'Low',
    'LOWEST': 'Lowest',
    'MEDIUM': 'Medium',
  },
  'dpp_etl_node_type': {
    'DATAX': 'Integration',
    'SPARK': 'Transformation',
  },
  'dpp_etl_sql_temp_type': {
    '2': 'DM',
    '3': 'ORACLE',
    '4': 'MySQL',
    '5': 'KINGBASE',
    '6': 'Sqlerver',
    '7': 'PostgreSql',
    '8': 'Hive',
    '9': 'SparkSql',
    '10': 'FLINK Stream',
    '11': 'FLINK Batch',
  },
  'dpp_etl_task_engine': {
    '0': 'Flink',
    '1': 'Spark',
  },
  'dpp_etl_task_execution_type': {
    'PARALLEL': 'Parallel',
    'SERIAL_DISCARD': 'Serial Discard',
    'SERIAL_PRIORITY': 'Serial Priority',
    'SERIAL_WAIT': 'Serial Wait',
  },
  'dpp_task_current_status': {
    'idle': 'Idle',
    'starting': 'Starting',
    'running': 'Running',
    'success': 'Succeeded',
    'failed': 'Failed',
    'stopped': 'Stopped',
    'pause': 'Paused',
  },
  'dpp_etl_task_instance': {
    '0': 'Submitted Successfully',
    '1': 'Executing',
    '2': 'Preparing to Pause',
    '3': 'Paused',
    '4': 'Preparing to Stop',
    '5': 'Stopped',
    '6': 'Failed',
    '7': 'Succeeded',
    '12': 'Delayed Execution',
    '14': 'Serial Wait',
    '15': 'Preparing to Lock',
    '16': 'Locked',
  },
  'dpp_etl_task_instance_command_type': {
    '0': 'Start Task Flow',
    '1': 'Execute from Current Node',
    '2': 'Recover Fault-Tolerant Workflow',
    '3': 'Resume Paused Process',
    '4': 'Execute from Failed Node',
    '5': 'Backfill',
    '6': 'Schedule',
    '7': 'Rerun',
    '8': 'Pause',
    '9': 'Stop',
    '10': 'Resume Waiting Thread',
  },
  'dpp_etl_task_priority': {
    'HIGH': 'HIGH',
    'HIGHEST': 'HIGHEST',
    'LOW': 'LOW',
    'LOWEST': 'LOWEST',
    'MEDIUM': 'MEDIUM',
  },
  'dpp_etl_task_process_type': {
    '0': 'Batch Processing',
    '1': 'Stream Processing',
  },
  'dpp_etl_task_status': {
    '0': 'Not Online',
    '1': 'Online',
  },
  'dpp_etl_task_type': {
    'DM8': 'DM8',
    'Fink': 'Fink',
    'Hive': 'Hive',
    'Kingbase8': 'Kingbase8',
    'Mysql': 'MySQL',
    'Oracle': 'Oracle',
    'Spark': 'Spark',
  },
  'dpp_etl_type': {
    '3': 'Data Development Task',
    '4': 'Job Task',
  },
  'ds_api_bas_info_api_method_type': {
    '1': 'GET',
    '2': 'POST',
  },
  'ds_api_bas_info_api_service_type': {
    '1': 'Single Table Wizard',
    '2': 'SQL Script',
    '3': 'Third-party Forward',
  },
  'ds_api_bas_info_res_data_type': {
    '1': 'Detail',
    '2': 'List',
    '3': 'Paginated',
  },
  'ds_api_limit_status': {
    '0': 'No',
    '1': 'Yes',
  },
  'ds_api_log_res_status': {
    '0': 'Failed',
    '1': 'Succeeded',
  },
  'ds_api_log_status': {
    '0': 'Disabled',
    '1': 'Enabled',
  },
  'ds_api_param_type': {
    '1': 'String',
    '2': 'Integer',
    '3': 'Float',
    '4': 'Time',
    '5': 'Collection',
  },
  'ds_api_status': {
    '0': 'Offline',
    '1': 'Online',
  },
  'ds_api_transmit_type': {
    '1': 'API Asset Service',
    '2': 'Geospatial Data',
  },
  'mc_collect_mode': {
    '1': 'Incremental',
    '2': 'Full',
    '3': 'CDC Capture',
  },
  'mc_collect_scope': {
    '1': 'Custom Database',
    '2': 'Entire Data Source',
  },
  'mc_task_status': {
    '0': 'Offline',
    '1': 'Online',
  },
  'mc_task_instance_status': {
    '1': 'Executing',
    '2': 'Failed',
    '9': 'Succeeded',
  },
  'message_category': {
    '0': 'Notification',
    '1': 'Announcement',
    '2': 'Approval',
    '3': 'Other',
  },
  'message_level': {
    '0': 'Important',
    '1': 'Normal',
    '2': 'Warning',
  },
  'meta_audit_status': {
    '1': 'Under Review',
    '2': 'Approved',
    '3': 'Rejected',
    '4': 'Withdrawn',
    '5': 'Exception',
  },
  'meta_task_status': {
    '0': 'Unpublished',
    '1': 'Published',
  },
  'project_priority': {
    '1': 'Low Priority (0-60)',
    '2': 'Low (60-80)',
    '3': 'Medium (80-90)',
    '4': 'High (90-100)',
  },
  'project_severity': {
    '1': 'Suggestion',
    '2': 'Hint',
    '3': 'Normal',
    '4': 'Serious',
    '5': 'Critical',
  },
  'project_status': {
    '0': 'Not Started',
    '1': 'Active',
    '2': 'Completed',
  },
  'quality_log_data_repair': {
    '0': 'Unmodified',
    '1': 'Modified',
    '2': 'Ignored',
  },
  'quality_log_success_flag': {
    '0': 'Succeeded',
    '1': 'Failed',
    '2': 'In Progress',
  },
  'quality_warning_status': {
    '0': 'Normal',
    '1': 'Warning',
    '2': 'Critical',
  },
  'report_status': {
    '0': 'Pending Review',
    '1': 'Approved',
    '2': 'Rejected',
  },
  'rp_area_type': {
    '0': 'Administrative Division',
    '1': 'River Basin Organization',
  },
  'rp_dept_type': {
    '0': 'Functional Department',
    '1': 'Production & Operations Department',
    '2': 'Technical R&D Department',
    '3': 'Regional Geographic Department',
    '5': 'Professional Service Department',
  },
  'rp_doc_type': {
    '1': 'Infrastructure Materials',
    '2': 'Supervision Materials',
    '3': 'Construction Materials',
    '4': 'Completion & Acceptance Materials',
    '5': 'Basic Geographic Information Data',
    '6': 'Hydrometeorological Data',
    '7': 'Hydraulic Engineering Data',
    '8': 'Water Quality Monitoring Data',
    '9': 'Water Resource Management Data',
    '10': 'Social Economic Data',
    '11': 'Agreement Materials',
    '12': 'Correspondence Materials',
    '13': 'Quality & Safety Materials',
    '14': 'Technical & Management Materials',
  },
  'rp_status': {
    '0': 'Normal',
    '1': 'Disabled',
  },
  'story_status': {
    '0': 'Not Started',
    '1': 'In Progress',
    '2': 'Pending Demo',
    '3': 'Completed',
  },
  'sys_boolean': {
    'false': 'No',
    'true': 'Yes',
  },
  'sys_common_status': {
    '0': 'Succeeded',
    '1': 'Failed',
  },
  'sys_disable': {
    '0': 'Disabled',
    '1': 'Enabled',
  },
  'sys_is_or_not': {
    '0': 'No',
    '1': 'Yes',
  },
  'sys_job_group': {
    'DEFAULT': 'Default',
    'SYSTEM': 'System',
  },
  'sys_job_status': {
    '0': 'Normal',
    '1': 'Paused',
  },
  'sys_normal_disable': {
    '0': 'Normal',
    '1': 'Disabled',
  },
  'sys_notice_status': {
    '0': 'Normal',
    '1': 'Closed',
  },
  'sys_notice_type': {
    '1': 'Notification',
    '2': 'Announcement',
  },
  'sys_oper_type': {
    '0': 'Other',
    '1': 'Add',
    '2': 'Modify',
    '3': 'Delete',
    '4': 'Authorize',
    '5': 'Export',
    '6': 'Import',
    '7': 'Force Logout',
    '8': 'Generate Code',
    '9': 'Clear Data',
  },
  'sys_show_hide': {
    '0': 'Show',
    '1': 'Hide',
  },
  'sys_source_system_type': {
    '1': 'Business System',
    '2': 'Data Collection Layer',
    '3': 'Data Processing Layer',
    '4': 'Data Application Layer',
    '5': 'Data Service (API)',
    '6': 'Report Application',
  },
  'sys_user_sex': {
    '0': 'Male',
    '1': 'Female',
    '2': 'Unknown',
  },
  'sys_valid': {
    '0': 'Invalid',
    '1': 'Valid',
  },
  'sys_yes_no': {
    'N': 'No',
    'Y': 'Yes',
  },
  'table_name_case': {
    '1': 'Uppercase',
    '2': 'Lowercase',
  },
  'table_type': {
    '1': 'Detail Table',
    '2': 'Summary Table',
    '3': 'Dimension Table',
    '4': 'Application Table',
    'remark': {
      '1': 'Stores fixed basic archive information, such as "Station Basic Attribute Table", "Reservoir Directory", etc.',
      '2': 'Records unprocessed raw transaction records, such as "Single Water Level Report", "Device Alarm Log".',
      '3': 'Periodic statistical results aggregated by conditions, such as "Station Daily Precipitation Table", "Monthly Average Water Level Table".',
      '4': 'Final data used directly for large screen or report display, such as "Flood Control Large Screen Comprehensive Indicator Table".',
    }
  },
  'table_yes_no': {
    '0': 'No',
    '1': 'Yes',
  },
  'task_status': {
    '0': 'Pending',
    '1': 'In Progress',
    '2': 'Completed',
  },
};
