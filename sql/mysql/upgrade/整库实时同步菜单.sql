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

-- 仅启用社区版预置的整库实时入口，保留自定义菜单和原有授权。
UPDATE `system_menu`
SET `component` = 'dpp/task/realtimeSyncTask/index'
WHERE `menu_id` = 2857 AND `parent_id` = 2853
  AND `path` = 'wholeWarehouseRealTime' AND `component` = 'sys/developing/index';

UPDATE `system_menu`
SET `component` = 'dpp/instance/realtimeSyncTask/index'
WHERE `menu_id` = 2866 AND `parent_id` = 2477
  AND `path` = 'wholeWarehouseRealTimeInstance' AND `component` = 'sys/developing/index';
