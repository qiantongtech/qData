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

-- 开启清洗规则
UPDATE qdata.att_clean_rule	SET valid_flag='1' WHERE code='008';
UPDATE qdata.att_clean_rule	SET valid_flag='1' WHERE code='011';
UPDATE qdata.att_clean_rule	SET valid_flag='1', strategy_key='STRING_SUBSTR' WHERE code='012';
UPDATE qdata.att_clean_rule	SET valid_flag='1' WHERE code='021';
UPDATE qdata.att_clean_rule	SET valid_flag='1' WHERE code='039';

-- 开启稽查规则
UPDATE qdata.att_audit_rule SET valid_flag='1' WHERE code in('306', '108', '111');
