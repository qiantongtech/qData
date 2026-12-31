-- 将数据研发下的资源管理入口改为项目资源列表。
UPDATE system_menu
SET component = 'att/resource/index',
    route_name = 'DevelopResources', perms = 'att:resource:list'
WHERE parent_id = 2511 AND path = 'developResources' AND menu_type = 'C';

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
