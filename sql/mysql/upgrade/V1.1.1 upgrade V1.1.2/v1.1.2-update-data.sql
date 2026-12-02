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

-- 新增字典
INSERT INTO `qdata`.`system_dict_data` VALUES (344, 8, 'Doris', 'Doris', 'datasource_type', NULL, 'info', 'N', '0', '吴同', '2025-06-23 11:22:50', 'wutong', '2025-09-22 09:19:40', NULL);

-- 修改稽查规则状态
UPDATE `qdata`.`att_audit_rule` SET valid_flag='1' WHERE code in('205', '115');
