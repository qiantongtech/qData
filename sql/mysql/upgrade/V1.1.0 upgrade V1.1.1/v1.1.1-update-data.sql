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

INSERT INTO qdata.system_dict_data VALUES(413,5,'SQL Server 2008','SQL_Server2008','datasource_type',null,'info','N','0','admin','2025-11-21 19:40:47','admin','2025-11-21 19:41:13',null);


-- 清洗规则
UPDATE `qdata`.`att_clean_rule` SET valid_flag='1' WHERE code='022';
UPDATE  `qdata`.`att_clean_rule` SET valid_flag='1' WHERE code='009';
UPDATE  `qdata`.`att_clean_rule` SET valid_flag='1' WHERE code='007';

UPDATE `qdata`.`att_clean_rule`  SET strategy_key='VALUE_REPLACE' WHERE id=2;
UPDATE `qdata`.`att_clean_rule`  SET strategy_key='PHONE_FORMAT_STD' WHERE id=6;
UPDATE `qdata`.`att_clean_rule`  SET strategy_key='DATE_FORMAT_STD' WHERE id=7;
UPDATE `qdata`.`att_clean_rule`  SET strategy_key='DATE_FILL_NULL' WHERE id=17;
UPDATE `qdata`.`att_clean_rule`  SET strategy_key='PK_DEDUP_FIRST' WHERE id=25;
