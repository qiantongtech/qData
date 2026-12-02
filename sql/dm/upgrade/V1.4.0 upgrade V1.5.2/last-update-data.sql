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

SET IDENTITY_INSERT "SYSTEM_MENU" ON;
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2750,'业务分类',2694,2,'businessCategory','dm/businessCategory/index',null,1,0,null,'C','0','0','dm:businesscategory:list','ywfc','admin',to_timestamp('2026-03-30 16:46:41','SYYYY-MM-DD HH24:MI:SS.FF6'),'admin',to_timestamp('2026-04-15 15:06:14','SYYYY-MM-DD HH24:MI:SS.FF6'),null);
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2751,'业务分类查询',2750,1,'#',null,null,1,0,null,'F','0','0','dm:businesscategory:query','#','admin',to_timestamp('2026-04-08 11:51:41','SYYYY-MM-DD HH24:MI:SS.FF6'),null,null,null);
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2752,'业务分类新增',2750,2,'#',null,null,1,0,null,'F','0','0','dm:businesscategory:add','#','admin',to_timestamp('2026-04-08 11:51:49','SYYYY-MM-DD HH24:MI:SS.FF6'),null,null,null);
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2753,'业务分类修改',2750,3,'#',null,null,1,0,null,'F','0','0','dm:businesscategory:edit','#','admin',to_timestamp('2026-04-08 11:51:56','SYYYY-MM-DD HH24:MI:SS.FF6'),null,null,null);
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2754,'业务分类删除',2750,4,'#',null,null,1,0,null,'F','0','0','dm:businesscategory:remove','#','admin',to_timestamp('2026-04-08 11:52:16','SYYYY-MM-DD HH24:MI:SS.FF6'),null,null,null);
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2755,'业务分类导出',2750,5,'#',null,null,1,0,null,'F','0','0','dm:businesscategory:export','#','admin',to_timestamp('2026-04-08 11:52:24','SYYYY-MM-DD HH24:MI:SS.FF6'),null,null,null);
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2756,'业务分类导入',2750,6,'#',null,null,1,0,null,'F','0','0','dm:businesscategory:import','#','admin',to_timestamp('2026-04-08 11:52:32','SYYYY-MM-DD HH24:MI:SS.FF6'),null,null,null);
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2757,'标签类目管理导出',2763,5,'#',null,null,1,0,null,'F','0','0','att:tagCat:export','#','吴同','2025-07-14 10:16:37','wutong','2025-09-24 17:38:35','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2758,'标签类目管理删除',2763,4,'#',null,null,1,0,null,'F','0','0','att:tagCat:remove','#','吴同','2025-07-14 10:16:35','wutong','2025-09-24 17:38:29','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2759,'标签类目管理修改',2763,3,'#',null,null,1,0,null,'F','0','0','att:tagCat:edit','#','吴同','2025-07-14 10:16:29','wutong','2025-09-24 17:38:22','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2760,'标签类目管理新增',2763,2,'#',null,null,1,0,null,'F','0','0','att:tagCat:add','#','吴同','2025-07-14 10:16:27','wutong','2025-09-24 17:38:15','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2761,'标签类目管理查询',2763,1,'#',null,null,1,0,null,'F','0','0','att:tagCat:query','#','吴同','2025-07-14 10:16:18','wutong','2025-09-24 17:38:07','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2762,'标签类目管理导入',2763,6,'#',null,null,1,0,null,'F','0','0','att:tagCat:import','#','吴同','2025-07-14 10:15:47','wutong','2025-09-24 17:38:44','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2763,'标签类目管理',2352,9,'tagCat','att/cat/tagCat/index',null,1,0,null,'C','0','0','att:tagCat:list','#','吴同','2025-07-14 10:14:52','admin','2026-03-30 17:37:12','标签类目管理菜单');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2764,'标签管理导入',2770,6,'#',null,null,1,0,null,'F','0','0','att:tag:import','#','吴同','2025-07-14 10:18:37','wutong','2025-09-24 16:33:35','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2765,'标签管理导出',2770,5,'#',null,null,1,0,null,'F','0','0','att:tag:export','#','吴同','2025-07-14 10:18:37','wutong','2025-09-24 16:33:29','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2766,'标签管理删除',2770,4,'#',null,null,1,0,null,'F','0','0','att:tag:remove','#','吴同','2025-07-14 10:18:37','wutong','2025-09-24 16:33:13','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2767,'标签管理修改',2770,3,'#',null,null,1,0,null,'F','0','0','att:tag:edit','#','吴同','2025-07-14 10:18:37','wutong','2025-09-24 16:33:06','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2768,'标签管理新增',2770,2,'#',null,null,1,0,null,'F','0','0','att:tag:add','#','吴同','2025-07-14 10:18:37','wutong','2025-09-24 16:32:47','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2769,'标签管理查询',2770,1,'#',null,null,1,0,null,'F','0','0','att:tag:query','#','吴同','2025-07-14 10:18:37','wutong','2025-09-24 16:32:58','');
INSERT INTO "SYSTEM_MENU" ("MENU_ID","MENU_NAME","PARENT_ID","ORDER_NUM","PATH","COMPONENT","QUERY","IS_FRAME","IS_CACHE","ROUTE_NAME","MENU_TYPE","VISIBLE","STATUS","PERMS","ICON","CREATE_BY","CREATE_TIME","UPDATE_BY","UPDATE_TIME","REMARK" ) VALUES (2770,'资产标签',2314,3,'tag','att/tag/index',null,1,0,null,'C','0','0','att:tag:list','bzsjy','吴同','2025-07-14 10:18:14','admin','2026-03-30 17:21:17','标签管理菜单');
UPDATE "SYSTEM_MENU" SET "ORDER_NUM" = 8 WHERE "MENU_ID" = 2674;
UPDATE "SYSTEM_MENU" SET "PATH" = 'materializedModel',"COMPONENT" = 'dp/materializedModel/index',"PERMS" = 'dp:releaseModel:list' WHERE "MENU_ID" = 2731;
DELETE FROM "SYSTEM_MENU" WHERE "MENU_ID" = 2709;
SET IDENTITY_INSERT "SYSTEM_MENU" OFF;

UPDATE "SYSTEM_DICT_DATA" SET "DICT_SORT" = 4,"REMARK" = '直接用于大屏或报表展示的最终数据，如“防汛大屏综合指标表”。' WHERE "DICT_CODE" = 425;
UPDATE "SYSTEM_DICT_DATA" SET "DICT_SORT" = 3,"REMARK" = '按条件统计出来的阶段性结果，如“测站日降水量表”、“月均水位表”。' WHERE "DICT_CODE" = 454;
UPDATE "SYSTEM_DICT_DATA" SET "DICT_SORT" = 2,"REMARK" = '记录未经加工的原始流水记录，如“单次水位上报”、“设备报警日志”。' WHERE "DICT_CODE" = 453;
UPDATE "SYSTEM_DICT_DATA" SET "DICT_SORT" = 1,"REMARK" = '存放固定的基础档案信息，如“测站基本属性表”、“水库名录”等。' WHERE "DICT_CODE" = 452;
