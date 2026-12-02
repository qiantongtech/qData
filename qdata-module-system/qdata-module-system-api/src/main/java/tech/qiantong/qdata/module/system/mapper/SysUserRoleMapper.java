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
import tech.qiantong.qdata.module.system.domain.SysUserRole;

import java.util.List;

/**
 * User-role association table data layer
 *
 * @author qdata
 */
public interface SysUserRoleMapper
{
    /**
     * Delete user-role association by user ID
     *
     * @param userId user ID
     * @return result
     */
    public int deleteUserRoleByUserId(Long userId);

    /**
     * Batch delete user-role associations
     *
     * @param sysUserRoleList user ID and role ID list
     * @return result
     */
    public int deleteUserRoleList(@Param("sysUserRoleList") List<SysUserRole> sysUserRoleList);

    /**
     * Query user-role information by user ID list
     *
     * @param userIdList user ID list
     * @return result
     */
    public List<SysUserRole> getByUserIdList(@Param("userIdList") List<Long> userIdList);

    /**
     * Batch delete user-role associations by IDs
     *
     * @param ids data IDs to delete
     * @return result
     */
    public int deleteUserRole(Long[] ids);

    /**
     * Count role usage by role ID
     *
     * @param roleId role ID
     * @return result
     */
    public int countUserRoleByRoleId(Long roleId);

    /**
     * Query user-role by role ID
     *
     * @param roleId role ID
     * @return result
     */
    public List<SysUserRole> getUserRoleByRoleId(Long roleId);

    /**
     * Batch insert user-role information
     *
     * @param userRoleList user-role list
     * @return result
     */
    public int batchUserRole(List<SysUserRole> userRoleList);

    /**
     * Delete user-role association information
     *
     * @param userRole user-role association information
     * @return result
     */
    public int deleteUserRoleInfo(SysUserRole userRole);

    /**
     * Batch revoke user-role authorization
     *
     * @param roleId  role ID
     * @param userIds user data IDs to delete
     * @return result
     */
    public int deleteUserRoleInfos(@Param("roleId") Long roleId, @Param("userIds") Long[] userIds);
}
