-- 将数据研发下的资源管理入口改为项目资源列表。
UPDATE system_menu
SET component = 'att/resource/index', query = '{"scope":"PROJECT"}',
    route_name = 'DevelopResources', perms = 'att:resource:list'
WHERE parent_id = 2511 AND path = 'developResources' AND menu_type = 'C';

-- 在基础管理下新增公共资源管理菜单。
INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, route_name,
     menu_type, visible, status, perms, icon, create_by, create_time)
VALUES (3001, '资源管理', 2375, 90, 'resource', 'att/resource/index', 1, 0, 'AttResourceList',
       'C', '0', '0', 'att:resource:list', '#', 'admin', CURRENT_TIMESTAMP);

-- 公共资源管理权限。
INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3002, '资源查询', 3001, 1, '#', 1, 0, 'F', '0', '0', 'att:resource:query', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3003, '资源新增', 3001, 2, '#', 1, 0, 'F', '0', '0', 'att:resource:add', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3004, '资源修改', 3001, 3, '#', 1, 0, 'F', '0', '0', 'att:resource:edit', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3005, '资源删除', 3001, 4, '#', 1, 0, 'F', '0', '0', 'att:resource:remove', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3006, '资源下载', 3001, 5, '#', 1, 0, 'F', '0', '0', 'att:resource:download', '#', 'admin', CURRENT_TIMESTAMP);

-- 项目资源管理权限。
INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3007, '资源查询', 2875, 1, '#', 1, 0, 'F', '0', '0', 'att:resource:query', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3008, '资源新增', 2875, 2, '#', 1, 0, 'F', '0', '0', 'att:resource:add', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3009, '资源修改', 2875, 3, '#', 1, 0, 'F', '0', '0', 'att:resource:edit', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3010, '资源删除', 2875, 4, '#', 1, 0, 'F', '0', '0', 'att:resource:remove', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3011, '资源下载', 2875, 5, '#', 1, 0, 'F', '0', '0', 'att:resource:download', '#', 'admin', CURRENT_TIMESTAMP);

-- 公共资源的函数管理权限。
INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3012, '函数列表', 3001, 6, '#', 1, 0, 'F', '0', '0', 'att:resourceFunction:list', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3013, '函数详情', 3001, 7, '#', 1, 0, 'F', '0', '0', 'att:resourceFunction:query', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3014, '函数新增', 3001, 8, '#', 1, 0, 'F', '0', '0', 'att:resourceFunction:add', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3015, '函数修改', 3001, 9, '#', 1, 0, 'F', '0', '0', 'att:resourceFunction:edit', '#', 'admin', CURRENT_TIMESTAMP);

INSERT INTO system_menu
    (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status,
     perms, icon, create_by, create_time)
VALUES (3016, '函数删除', 3001, 10, '#', 1, 0, 'F', '0', '0', 'att:resourceFunction:remove', '#', 'admin', CURRENT_TIMESTAMP);
