-- This file is part of qData.
--
-- Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
--
-- Use, reproduction, modification, and distribution of this file are
-- subject to the terms of the LICENSE file in the project root directory.
--
-- For both commercial and non-commercial use, you must comply with the
-- requirements in LICENSE to retain the qData logo, copyright notices,
-- license notices, and attribution information. Any removal, concealment,
-- obscuring, replacement, or modification of such marks or notices requires
-- a separate commercial license obtained in advance from
-- Jiangsu Qiantong Technology Co., Ltd.
--
-- When reproducing, modifying, or distributing this file or derivative
-- source code, you must retain this file header notice in its entirety.
--
-- This notice is a summary of the license terms. The LICENSE file governs
-- the specific rights and obligations.
--
-- Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html

-- qData 演示数据清理（MySQL），对应 docker/database/mysql/init/init.sql。
-- 适用于刚导入全量初始化数据、尚未录入正式业务数据的 qData 库。
-- 每条 DELETE 会清空对应表。执行前备份并停止业务写入。
-- 若调度已在应用中启用，先从应用下线 ETL、采集、质量等调度，再停服务。
-- 保留用户与权限、菜单字典及系统配置，保留标准文档类目、数仓分层和敏感等级。
-- 保留稽查、清洗和脱敏规则及其类目、SQL 模板、报表和大屏组件库、主数据预置字段。
-- 使用新会话执行，事务保持打开，核对结果后手工提交。

START TRANSACTION;

-- AI 会话和模型配置
DELETE FROM `qdata`.`ai_chat_message`;
DELETE FROM `qdata`.`ai_chat_conversation`;
DELETE FROM `qdata`.`ai_model`;

-- 数据服务及调用记录
DELETE FROM `qdata`.`ds_api_log`;
DELETE FROM `qdata`.`ds_api_apply`;
DELETE FROM `qdata`.`att_client_api_rel`;
DELETE FROM `qdata`.`ds_api`;
DELETE FROM `qdata`.`att_client`;
DELETE FROM `qdata`.`att_api_cat`;

-- 数据集市、数据资产和字段关联
DELETE FROM `qdata`.`da_assetmart_apply`;
DELETE FROM `qdata`.`da_asset_mart`;
DELETE FROM `qdata`.`att_asset_mart_cat`;
DELETE FROM `qdata`.`da_asset_audit_alert`;
DELETE FROM `qdata`.`da_asset_audit_schedule`;
DELETE FROM `qdata`.`da_asset_audit_rule`;
DELETE FROM `qdata`.`da_asset_api_param`;
DELETE FROM `qdata`.`da_asset_api`;
DELETE FROM `qdata`.`da_asset_apply`;
DELETE FROM `qdata`.`da_asset_operate_apply`;
DELETE FROM `qdata`.`da_asset_operate_log`;
DELETE FROM `qdata`.`da_asset_project_rel`;
DELETE FROM `qdata`.`da_asset_theme_rel`;
DELETE FROM `qdata`.`da_asset_collect_statistics_rel`;
DELETE FROM `qdata`.`att_tag_asset_rel`;
DELETE FROM `qdata`.`dp_data_elem_asset_rel`;
DELETE FROM `qdata`.`dg_desensitize_assetcolumn`;
DELETE FROM `qdata`.`da_term_column_rel`;
DELETE FROM `qdata`.`da_asset_column`;
DELETE FROM `qdata`.`da_asset_file`;
DELETE FROM `qdata`.`da_asset_files`;
DELETE FROM `qdata`.`da_asset_geo`;
DELETE FROM `qdata`.`da_asset_gis`;
DELETE FROM `qdata`.`da_asset_video`;
DELETE FROM `qdata`.`da_asset`;
DELETE FROM `qdata`.`da_dashboard_config`;
DELETE FROM `qdata`.`da_term`;
DELETE FROM `qdata`.`da_term_cat`;
DELETE FROM `qdata`.`att_asset_cat`;
DELETE FROM `qdata`.`att_tag`;
DELETE FROM `qdata`.`att_tag_cat`;
DELETE FROM `qdata`.`att_theme`;

-- 数据发现、数据源和文档
DELETE FROM `qdata`.`da_discovery_column`;
DELETE FROM `qdata`.`da_discovery_table_log`;
DELETE FROM `qdata`.`da_discovery_table`;
DELETE FROM `qdata`.`da_discovery_task_log`;
DELETE FROM `qdata`.`da_discovery_task`;
DELETE FROM `qdata`.`att_discover_task_cat`;
DELETE FROM `qdata`.`da_datasource_project_rel`;
DELETE FROM `qdata`.`da_doc`;
DELETE FROM `qdata`.`att_doc_cat`;

-- 数据集成任务、实例和日志
DELETE FROM `qdata`.`dpp_etl_task_node_rel_log`;
DELETE FROM `qdata`.`dpp_etl_task_node_rel`;
DELETE FROM `qdata`.`dpp_etl_node_instance_log`;
DELETE FROM `qdata`.`dpp_etl_task_instance_log`;
DELETE FROM `qdata`.`dpp_etl_node_instance`;
DELETE FROM `qdata`.`dpp_etl_task_instance`;
DELETE FROM `qdata`.`dpp_etl_node_log`;
DELETE FROM `qdata`.`dpp_etl_task_log`;
DELETE FROM `qdata`.`dpp_etl_scheduler`;
DELETE FROM `qdata`.`dpp_etl_task_ext`;
DELETE FROM `qdata`.`dpp_task_instance_stat`;
DELETE FROM `qdata`.`dpp_etl_task`;
DELETE FROM `qdata`.`dpp_etl_node`;
DELETE FROM `qdata`.`att_data_dev_cat`;
DELETE FROM `qdata`.`att_job_cat`;
DELETE FROM `qdata`.`att_task_cat`;

-- 数据质量任务、评估及运行记录
DELETE FROM `qdata`.`dpp_quality_task_evaluate`;
DELETE FROM `qdata`.`dpp_quality_task_obj`;
DELETE FROM `qdata`.`dpp_evaluate_log`;
DELETE FROM `qdata`.`dpp_quality_log`;
DELETE FROM `qdata`.`dpp_quality_task`;
DELETE FROM `qdata`.`att_quality_cat`;

-- 元数据采集
DELETE FROM `qdata`.`mc_table_column_rel_log`;
DELETE FROM `qdata`.`mc_column_log`;
DELETE FROM `qdata`.`mc_table_log`;
DELETE FROM `qdata`.`mc_task_instance_log`;
DELETE FROM `qdata`.`mc_task_instance`;
DELETE FROM `qdata`.`mc_task_scope`;
DELETE FROM `qdata`.`mc_task_scheduler`;
DELETE FROM `qdata`.`mc_column`;
DELETE FROM `qdata`.`mc_table`;
DELETE FROM `qdata`.`mc_db`;
DELETE FROM `qdata`.`mc_task`;
DELETE FROM `qdata`.`mc_domain`;
DELETE FROM `qdata`.`att_source_system`;

-- 主数据模型、维护记录及推送
DELETE FROM `qdata`.`mdm_push_instance_log`;
DELETE FROM `qdata`.`mdm_push_instance`;
DELETE FROM `qdata`.`mdm_push_column_mapping`;
DELETE FROM `qdata`.`mdm_push`;
DELETE FROM `qdata`.`mdm_model_maintain_record`;
DELETE FROM `qdata`.`mdm_model_column`;
DELETE FROM `qdata`.`mdm_model`;
DELETE FROM `qdata`.`mdm_model_cat`;

-- 数据建模：逻辑模型、物化记录及动态
DELETE FROM `qdata`.`dm_recent_activity`;
DELETE FROM `qdata`.`dm_model_column_logic_model_rel_log`;
DELETE FROM `qdata`.`dm_model_column_logic_model_rel`;
DELETE FROM `qdata`.`dm_model_column_rel_log`;
DELETE FROM `qdata`.`dm_model_collect_statistics_rel_log`;
DELETE FROM `qdata`.`dm_model_collect_statistics_rel`;
DELETE FROM `qdata`.`dm_model_materialized`;
DELETE FROM `qdata`.`dm_model_column_log`;
DELETE FROM `qdata`.`dm_model_column`;
DELETE FROM `qdata`.`dm_model_log`;
DELETE FROM `qdata`.`dm_model`;

-- 数据建模：指标、业务限定及计算逻辑
DELETE FROM `qdata`.`dm_metric_derived_biz_condition_rel_log`;
DELETE FROM `qdata`.`dm_metric_derived_biz_condition_rel`;
DELETE FROM `qdata`.`dm_metric_derived_log`;
DELETE FROM `qdata`.`dm_metric_derived`;
DELETE FROM `qdata`.`dm_metric_biz_condition_logic_tree`;
DELETE FROM `qdata`.`dm_metric_biz_condition_segment_logic`;
DELETE FROM `qdata`.`dm_metric_biz_condition_log`;
DELETE FROM `qdata`.`dm_metric_biz_condition`;
DELETE FROM `qdata`.`dm_metric_atomic_log`;
DELETE FROM `qdata`.`dm_metric_atomic`;

-- 数据建模：实体、业务域及数仓分层规范
DELETE FROM `qdata`.`dm_entity_flow_event_rel_log`;
DELETE FROM `qdata`.`dm_entity_flow_event_rel`;
DELETE FROM `qdata`.`dm_entity_process_rel_log`;
DELETE FROM `qdata`.`dm_entity_process_rel`;
DELETE FROM `qdata`.`dm_entity_rel_log`;
DELETE FROM `qdata`.`dm_entity_rel`;
DELETE FROM `qdata`.`dm_entity_log`;
DELETE FROM `qdata`.`dm_entity`;
DELETE FROM `qdata`.`dm_data_section_naming_rule`;
DELETE FROM `qdata`.`dm_data_section`;
DELETE FROM `qdata`.`dm_business_domain_rel`;
DELETE FROM `qdata`.`dm_business_category`;
DELETE FROM `qdata`.`dm_data_domain`;
DELETE FROM `qdata`.`dm_theme_domain`;
DELETE FROM `qdata`.`dm_data_layer_specification`;

-- 数据标准、数据元和数据模型
DELETE FROM `qdata`.`dp_model_materialized`;
DELETE FROM `qdata`.`dp_model_column`;
DELETE FROM `qdata`.`dp_model`;
DELETE FROM `qdata`.`att_model_cat`;
DELETE FROM `qdata`.`dp_data_elem_rule_rel`;
DELETE FROM `qdata`.`dp_data_elem_code`;
DELETE FROM `qdata`.`dp_code_map`;
DELETE FROM `qdata`.`dp_data_elem`;
DELETE FROM `qdata`.`att_data_elem_cat`;
DELETE FROM `qdata`.`dp_document`;
DELETE FROM `qdata`.`dg_data_elem`;
DELETE FROM `qdata`.`dg_data_elem_cat`;

-- 拖拽页面、数据集及报表
DELETE FROM `qdata`.`onl_drag_share`;
DELETE FROM `qdata`.`onl_drag_page_comp`;
DELETE FROM `qdata`.`onl_drag_table_relation`;
DELETE FROM `qdata`.`onl_drag_page`;
DELETE FROM `qdata`.`onl_drag_dataset_param`;
DELETE FROM `qdata`.`onl_drag_dataset_item`;
DELETE FROM `qdata`.`onl_drag_dataset_head`;
DELETE FROM `qdata`.`jimu_report_export_log`;
DELETE FROM `qdata`.`jimu_report_export_job`;
DELETE FROM `qdata`.`jimu_report_share`;
DELETE FROM `qdata`.`jimu_report_link`;
DELETE FROM `qdata`.`jimu_report_db_field`;
DELETE FROM `qdata`.`jimu_report_db_param`;
DELETE FROM `qdata`.`jimu_report_db`;
DELETE FROM `qdata`.`jimu_report_data_source`;
DELETE FROM `qdata`.`jimu_report`;

-- 积木报表类目和字典
DELETE FROM `qdata`.`jimu_report_category`;
DELETE FROM `qdata`.`jimu_dict_item`;
DELETE FROM `qdata`.`jimu_dict`;

-- 报表样例、领域基础信息和代码生成记录
DELETE FROM `qdata`.`gw_b_stinfo`;
DELETE FROM `qdata`.`huiyuan_age`;
DELETE FROM `qdata`.`huiyuan_fengongsi`;
DELETE FROM `qdata`.`huiyuan_huoyuedu`;
DELETE FROM `qdata`.`huiyuan_sex`;
DELETE FROM `qdata`.`huiyuan_work`;
DELETE FROM `qdata`.`huiyuan_wxtl`;
DELETE FROM `qdata`.`huiyuan_wxtlshuliang`;
DELETE FROM `qdata`.`huiyuan_xueli`;
DELETE FROM `qdata`.`rep_demo_dxtj`;
DELETE FROM `qdata`.`rep_demo_employee`;
DELETE FROM `qdata`.`rep_demo_gongsi`;
DELETE FROM `qdata`.`rep_demo_jianpiao`;
DELETE FROM `qdata`.`rep_demo_xiaoshou`;
DELETE FROM `qdata`.`att_bas_base`;
DELETE FROM `qdata`.`gen_table_column`;
DELETE FROM `qdata`.`gen_table`;

-- 业务消息（消息模板整表保留）
DELETE FROM `qdata`.`message`;

-- 调度任务、触发器及运行记录
DELETE FROM `qdata`.`qrtz_fired_triggers`;
DELETE FROM `qdata`.`qrtz_blob_triggers`;
DELETE FROM `qdata`.`qrtz_cron_triggers`;
DELETE FROM `qdata`.`qrtz_simple_triggers`;
DELETE FROM `qdata`.`qrtz_simprop_triggers`;
DELETE FROM `qdata`.`qrtz_triggers`;
DELETE FROM `qdata`.`qrtz_job_details`;
DELETE FROM `qdata`.`qrtz_calendars`;
DELETE FROM `qdata`.`qrtz_paused_trigger_grps`;
DELETE FROM `qdata`.`qrtz_scheduler_state`;
DELETE FROM `qdata`.`quartz_job_log`;
DELETE FROM `qdata`.`quartz_job`;
DELETE FROM `qdata`.`system_job_log`;
DELETE FROM `qdata`.`system_job`;

-- 系统访问、操作及流程记录
DELETE FROM `qdata`.`system_logininfor`;
DELETE FROM `qdata`.`system_oper_log`;
DELETE FROM `qdata`.`system_flow_my_business`;

-- 应用认证和证书数据
DELETE FROM `qdata`.`auth_client_user`;
DELETE FROM `qdata`.`rel_user_auth_product`;
DELETE FROM `qdata`.`auth_client`;
DELETE FROM `qdata`.`ca_cert`;
DELETE FROM `qdata`.`ca_subject`;

-- 数据源（在相关业务表之后清理）
DELETE FROM `qdata`.`da_datasource`;

-- 项目及项目成员关系（角色和授权表整表保留）
DELETE FROM `qdata`.`att_project_user_rel`;
DELETE FROM `qdata`.`att_project`;

-- 在同一会话核对结果后提交。遇到错误或结果不符时回滚。
-- COMMIT;
-- ROLLBACK;
