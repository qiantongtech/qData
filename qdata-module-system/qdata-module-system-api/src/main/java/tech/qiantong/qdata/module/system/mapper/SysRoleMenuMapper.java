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
import tech.qiantong.qdata.module.system.domain.SysRoleMenu;

import java.util.List;

/**
 * Role-menu association table data layer
 *
 * @author qdata
 */
public interface SysRoleMenuMapper
{
    /**
     * Query menu usage count
     *
     * @param menuId menu ID
     * @return result
     */
    public int checkMenuExistRole(Long menuId);

    /**
     * Batch query menus by role ID list
     *
     * @param roleIdList role ID list
     * @return result
     */
    public List<SysRoleMenu> getByRoleIdList(@Param("roleIdList") List<Long> roleIdList);

    /**
     * Delete role-menu association by role ID
     *
     * @param roleId role ID
     * @return result
     */
    public int deleteRoleMenuByRoleId(Long roleId);

    /**
     * Batch delete role-menu association information
     *
     * @param ids data IDs to delete
     * @return result
     */
    public int deleteRoleMenu(Long[] ids);

    /**
     * Batch insert role-menu information
     *
     * @param roleMenuList role-menu list
     * @return result
     */
    public int batchRoleMenu(List<SysRoleMenu> roleMenuList);

    /**
     * Batch insert role-menu information with project ID
     *
     * @param roleMenuList role-menu list
     * @return result
     */
    public int batchRoleMenuProjectId(List<SysRoleMenu> roleMenuList);
}
