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

-- 清理已移除菜单的角色授权
DELETE FROM "SYSTEM_ROLE_MENU" WHERE "MENU_ID" IN (2510, 2530, 2537);

-- 调整数据集成、数据开发菜单层级和展示信息
UPDATE "SYSTEM_MENU"
SET "PARENT_ID" = 2397,
    "ORDER_NUM" = 2,
    "PATH" = 'task/integratioTask',
    "ICON" = 'wh'
WHERE "MENU_ID" = 2426;

UPDATE "SYSTEM_MENU"
SET "PARENT_ID" = 2397,
    "ORDER_NUM" = 3,
    "PATH" = 'task/developTask',
    "ICON" = 'code-box-line'
WHERE "MENU_ID" = 2511;

-- 移除任务管理、资产审核及项目资产菜单
DELETE FROM "SYSTEM_MENU"
WHERE "MENU_ID" = 2510
   OR "MENU_ID" BETWEEN 2530 AND 2543;

-- 新增标准代码表菜单及操作权限
SET IDENTITY_INSERT "SYSTEM_MENU" ON;
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK") VALUES (2771,'标准代码表',2694,9,'dataCodeTable','dp/dataCodeTable/index',NULL,1,0,NULL,'C','0','0','dp:dataElem:list','build','qData',TO_DATE('2025-01-21 14:53:06.000000','YYYY-MM-DD HH24:MI:SS.FF'),'admin',TO_DATE('2026-03-27 16:52:05.000000','YYYY-MM-DD HH24:MI:SS.FF'),'数据元菜单');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK") VALUES (2772,'数据元查询',2771,1,'#','',NULL,1,0,NULL,'F','0','0','dp:dataElem:query','#','qData',TO_DATE('2025-01-21 14:54:20.000000','YYYY-MM-DD HH24:MI:SS.FF'),'admin',TO_DATE('2025-09-30 10:11:16.000000','YYYY-MM-DD HH24:MI:SS.FF'),'');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK") VALUES (2773,'数据元新增',2771,2,'#','',NULL,1,0,NULL,'F','0','0','dp:dataElem:add','#','qData',TO_DATE('2025-01-21 14:54:20.000000','YYYY-MM-DD HH24:MI:SS.FF'),'admin',TO_DATE('2025-09-30 10:11:34.000000','YYYY-MM-DD HH24:MI:SS.FF'),'');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK") VALUES (2774,'数据元修改',2771,3,'#','',NULL,1,0,NULL,'F','0','0','dp:dataElem:edit','#','qData',TO_DATE('2025-01-21 14:54:21.000000','YYYY-MM-DD HH24:MI:SS.FF'),'admin',TO_DATE('2025-09-30 10:11:39.000000','YYYY-MM-DD HH24:MI:SS.FF'),'');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK") VALUES (2775,'数据元删除',2771,4,'#','',NULL,1,0,NULL,'F','0','0','dp:dataElem:remove','#','qData',TO_DATE('2025-01-21 14:54:21.000000','YYYY-MM-DD HH24:MI:SS.FF'),'admin',TO_DATE('2025-09-30 10:11:43.000000','YYYY-MM-DD HH24:MI:SS.FF'),'');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK") VALUES (2776,'数据元导出',2771,5,'#','',NULL,1,0,NULL,'F','0','0','dp:dataElem:export','#','qData',TO_DATE('2025-01-21 14:54:21.000000','YYYY-MM-DD HH24:MI:SS.FF'),'admin',TO_DATE('2025-09-30 10:11:52.000000','YYYY-MM-DD HH24:MI:SS.FF'),'');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK") VALUES (2777,'数据元导入',2771,6,'#','',NULL,1,0,NULL,'F','0','0','dp:dataElem:import','#','qData',TO_DATE('2025-01-21 14:54:21.000000','YYYY-MM-DD HH24:MI:SS.FF'),'admin',TO_DATE('2025-09-30 10:11:57.000000','YYYY-MM-DD HH24:MI:SS.FF'),'');
SET IDENTITY_INSERT "SYSTEM_MENU" OFF;

-- 调整清洗规则备注、描述
UPDATE "ATT_CLEAN_RULE"
SET "DESCRIPTION" = '通过正则表达式匹配符合特定规则的文本，并将其批量替换为指定内容',
    "EXAMPLE" = '使用 (\d{4})/(\d{2})/(\d{2}) 匹配 2026/08/18，替换为 $1-$2-$3 后得到 2026-08-18',
    "USE_CASE" = '批量统一文本中的日期格式，提高数据处理效率'
WHERE "ID" = 11;

--插入字典
INSERT INTO QDATA.SYSTEM_DICT_TYPE
(DICT_NAME, DICT_TYPE, STATUS, CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME, REMARK)
VALUES('数据集成执行状态', 'dpp_task_current_status', '0', 'admin', '2026-07-13 11:39:19.000', 'admin', '2026-07-13 11:33:29.000', NULL);
--插入字典值
INSERT INTO QDATA.SYSTEM_DICT_DATA
(DICT_SORT, DICT_LABEL, DICT_VALUE, DICT_TYPE, CSS_CLASS, LIST_CLASS, IS_DEFAULT, STATUS, CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME, REMARK)
VALUES(1, '运行中', 'running', 'dpp_task_current_status', NULL, 'default', 'N', '0', 'admin', '2026-07-13 11:49:43.000', 'admin', '2026-07-13 11:52:50.000', NULL);
INSERT INTO QDATA.SYSTEM_DICT_DATA
(DICT_SORT, DICT_LABEL, DICT_VALUE, DICT_TYPE, CSS_CLASS, LIST_CLASS, IS_DEFAULT, STATUS, CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME, REMARK)
VALUES(2, '成功', 'success', 'dpp_task_current_status', NULL, 'default', 'N', '0', 'admin', '2026-07-13 11:49:43.000', 'admin', '2026-07-13 11:52:50.000', NULL);
INSERT INTO QDATA.SYSTEM_DICT_DATA
(DICT_SORT, DICT_LABEL, DICT_VALUE, DICT_TYPE, CSS_CLASS, LIST_CLASS, IS_DEFAULT, STATUS, CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME, REMARK)
VALUES(3, '失败', 'failed', 'dpp_task_current_status', NULL, 'default', 'N', '0', 'admin', '2026-07-13 11:49:43.000', 'admin', '2026-07-13 11:52:50.000', NULL);
INSERT INTO QDATA.SYSTEM_DICT_DATA
(DICT_SORT, DICT_LABEL, DICT_VALUE, DICT_TYPE, CSS_CLASS, LIST_CLASS, IS_DEFAULT, STATUS, CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME, REMARK)
VALUES(4, '空闲', 'idle', 'dpp_task_current_status', NULL, 'default', 'N', '0', 'admin', '2026-07-13 11:49:43.000', 'admin', '2026-07-13 11:52:50.000', NULL);
