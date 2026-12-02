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

package tech.qiantong.qdata.module.system.mapper;

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.common.core.domain.entity.SysMenu;

import java.util.List;

/**
 * Menu table data layer
 *
 * @author qdata
 */
public interface SysMenuMapper
{
    /**
     * Query system menu list
     *
     * @param menu menu information
     * @return menu list
     */
    public List<SysMenu> selectMenuList(SysMenu menu);

    /**
     * Query all menu permissions
     *
     * @return permission list
     */
    public List<String> selectMenuPerms();

    /**
     * Query system menu list by user
     *
     * @param menu menu information
     * @return menu list
     */
    public List<SysMenu> selectMenuListByUserId(SysMenu menu);

    /**
     * Query permissions by role ID
     *
     * @param roleId role ID
     * @return permission list
     */
    public List<String> selectMenuPermsByRoleId(Long roleId);

    /**
     * Query permissions by user ID
     *
     * @param userId user ID
     * @return permission list
     */
    public List<String> selectMenuPermsByUserId(Long userId);

    /**
     * Query menu tree by user ID
     *
     * @return menu list
     */
    public List<SysMenu> selectMenuTreeAll();

    /**
     * Query menu tree by user ID
     *
     * @param userId user ID
     * @return menu list
     */
    public List<SysMenu> selectMenuTreeByUserId(Long userId);

    /**
     * Query menu tree by user ID and project ID
     *
     * @param userId user ID
     * @param projectId project ID
     * @return menu list
     */
    public List<SysMenu> selectMenuTreeByUserIdAndProjectId(@Param("userId") Long userId,@Param("projectId") Long projectId);

    /**
     * Query menu tree information by role ID
     *
     * @param roleId role ID
     * @param menuCheckStrictly whether menu tree selection items are associatively displayed
     * @return selected menu list
     */
    public List<Long> selectMenuListByRoleId(@Param("roleId") Long roleId, @Param("menuCheckStrictly") boolean menuCheckStrictly);

    /**
     * Query menu information by menu ID
     *
     * @param menuId menu ID
     * @return menu information
     */
    public SysMenu selectMenuById(Long menuId);

    /**
     * Check if menu has child nodes
     *
     * @param menuId menu ID
     * @return result
     */
    public int hasChildByMenuId(Long menuId);

    /**
     * Insert menu information
     *
     * @param menu menu information
     * @return result
     */
    public int insertMenu(SysMenu menu);

    /**
     * Update menu information
     *
     * @param menu menu information
     * @return result
     */
    public int updateMenu(SysMenu menu);

    /**
     * Delete menu management information
     *
     * @param menuId menu ID
     * @return result
     */
    public int deleteMenuById(Long menuId);

    /**
     * Validate whether menu name is unique
     *
     * @param menuName menu name
     * @param parentId parent menu ID
     * @return result
     */
    public SysMenu checkMenuNameUnique(@Param("menuName") String menuName, @Param("parentId") Long parentId);
}
