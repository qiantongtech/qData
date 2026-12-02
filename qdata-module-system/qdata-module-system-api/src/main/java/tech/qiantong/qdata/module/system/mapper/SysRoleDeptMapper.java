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

import tech.qiantong.qdata.module.system.domain.SysRoleDept;

import java.util.List;

/**
 * Role-department association table data layer
 *
 * @author qdata
 */
public interface SysRoleDeptMapper
{
    /**
     * Delete role-department association by role ID
     *
     * @param roleId role ID
     * @return result
     */
    public int deleteRoleDeptByRoleId(Long roleId);

    /**
     * Batch delete role-department association information
     *
     * @param ids data IDs to delete
     * @return result
     */
    public int deleteRoleDept(Long[] ids);

    /**
     * Query department usage count
     *
     * @param deptId department ID
     * @return result
     */
    public int selectCountRoleDeptByDeptId(Long deptId);

    /**
     * Batch insert role-department information
     *
     * @param roleDeptList role-department list
     * @return result
     */
    public int batchRoleDept(List<SysRoleDept> roleDeptList);
}
