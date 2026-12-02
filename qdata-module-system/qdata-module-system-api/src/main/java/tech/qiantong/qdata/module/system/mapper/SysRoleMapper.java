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
import tech.qiantong.qdata.common.core.domain.entity.SysRole;

import java.util.List;

/**
 * Role table data layer
 *
 * @author qdata
 */
public interface SysRoleMapper
{
    /**
     * Paginate query role data by conditions
     *
     * @param role role information
     * @return role data collection
     */
    public List<SysRole> selectRoleList(SysRole role);

    /**
     * Query roles by user ID
     *
     * @param userId user ID
     * @return role list
     */
    public List<SysRole> selectRolePermissionByUserId(Long userId);

    /**
     * Query all roles
     *
     * @return role list
     */
    public List<SysRole> selectRoleAll();

    /**
     * Query all roles filtered by project ID
     *
     * @return role list
     */
    public List<SysRole> selectRoleAllByProjectId(@Param("projectId") Long projectId);

    /**
     * Get role selection list by user ID
     *
     * @param userId user ID
     * @return selected role ID list
     */
    public List<Long> selectRoleListByUserId(Long userId);

    /**
     * Query role by role ID
     *
     * @param roleId role ID
     * @return role object information
     */
    public SysRole selectRoleById(Long roleId);

    /**
     * Query roles by username
     *
     * @param userName username
     * @return role list
     */
    public List<SysRole> selectRolesByUserName(String userName);

    /**
     * Validate whether role name is unique
     *
     * @param roleName role name
     * @return role information
     */
    public SysRole checkRoleNameUnique(String roleName);

    /**
     * Validate whether role name is unique with project ID
     *
     * @param role role
     * @return role information
     */
    public SysRole checkRoleNameUniqueAndProjectId(SysRole role);

    /**
     * Validate whether role key is unique
     *
     * @param roleKey role key
     * @return role information
     */
    public SysRole checkRoleKeyUnique(String roleKey);

    /**
     * Validate whether role key is unique with project ID
     *
     * @param role role
     * @return role information
     */
    public SysRole checkRoleKeyUniqueAndProjectId(SysRole role);

    /**
     * Update role information
     *
     * @param role role information
     * @return result
     */
    public int updateRole(SysRole role);

    /**
     * Insert role information
     *
     * @param role role information
     * @return result
     */
    public int insertRole(SysRole role);

    /**
     * Batch insert role information
     *
     * @param sysRoleList role information list
     * @return result
     */
    public int insertRoleList(List<SysRole> sysRoleList);

    /**
     * Delete role by role ID
     *
     * @param roleId role ID
     * @return result
     */
    public int deleteRoleById(Long roleId);

    /**
     * Batch delete role information
     *
     * @param roleIds role IDs to delete
     * @return result
     */
    public int deleteRoleByIds(Long[] roleIds);
}
