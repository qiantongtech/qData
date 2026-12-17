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

package tech.qiantong.qdata.module.system.service;

import tech.qiantong.qdata.common.core.domain.entity.SysUser;

import java.util.List;

/**
 * User service layer
 *
 * @author qdata
 */
public interface ISysUserService
{
    /**
     * Query user list by conditions with pagination
     *
     * @param user user information
     * @return user information collection
     */
    public List<SysUser> selectUserList(SysUser user);

    /**
     * Query allocated user role list by conditions with pagination
     *
     * @param user user information
     * @return user information collection
     */
    public List<SysUser> selectAllocatedList(SysUser user);

    /**
     * Query unallocated user role list by conditions with pagination
     *
     * @param user user information
     * @return user information collection
     */
    public List<SysUser> selectUnallocatedList(SysUser user);

    /**
     * Query user by username
     *
     * @param userName username
     * @return user object information
     */
    public SysUser selectUserByUserName(String userName);

    /**
     * Query user by user ID
     *
     * @param userId user ID
     * @return user object information
     */
    public SysUser selectUserById(Long userId);

    /**
     * Query user by user ID and project ID
     *
     * @param userId user ID
     * @param projectId project ID
     * @return user object information
     */
    public SysUser getByUserIdAndProjectId(Long userId,Long projectId);

    /**
     * Query user role group by username
     *
     * @param userName username
     * @return result
     */
    public String selectUserRoleGroup(String userName);

    /**
     * Query user post group by username
     *
     * @param userName username
     * @return result
     */
    public String selectUserPostGroup(String userName);

    /**
     * Check if username is unique
     *
     * @param user user information
     * @return result
     */
    public boolean checkUserNameUnique(SysUser user);

    /**
     * Check if phone number is unique
     *
     * @param user user information
     * @return result
     */
    public boolean checkPhoneUnique(SysUser user);

    /**
     * Check if email is unique
     *
     * @param user user information
     * @return result
     */
    public boolean checkEmailUnique(SysUser user);

    /**
     * Check if user is allowed to operate
     *
     * @param user user information
     */
    public void checkUserAllowed(SysUser user);

    /**
     * Check if user has data scope permission
     *
     * @param userId user ID
     */
    public void checkUserDataScope(Long userId);

    /**
     * Insert user information
     *
     * @param user user information
     * @return result
     */
    public int insertUser(SysUser user);

    /**
     * Register user information
     *
     * @param user user information
     * @return result
     */
    public boolean registerUser(SysUser user);

    /**
     * Update user information
     *
     * @param user user information
     * @return result
     */
    public int updateUser(SysUser user);

    /**
     * Authorize roles to user
     *
     * @param userId user ID
     * @param roleIds role IDs
     */
    public void insertUserAuth(Long userId, Long[] roleIds);

    /**
     * Update user status
     *
     * @param user user information
     * @return result
     */
    public int updateUserStatus(SysUser user);

    /**
     * Update user basic profile
     *
     * @param user user information
     * @return result
     */
    public int updateUserProfile(SysUser user);

    /**
     * Update user avatar
     *
     * @param userName username
     * @param avatar avatar URL
     * @return result
     */
    public boolean updateUserAvatar(String userName, String avatar);

    /**
     * Reset user password
     *
     * @param user user information
     * @return result
     */
    public int resetPwd(SysUser user);

    /**
     * Reset user password
     *
     * @param userName username
     * @param password password
     * @return result
     */
    public int resetUserPwd(String userName, String password);

    /**
     * 更新用户apiToken
     * @param userName
     * @param token
     * @return
     */
    int resetUserApiToken(String userName, String token);

    /**
     * Delete user by user ID
     *
     * @param userId user ID
     * @return result
     */
    public int deleteUserById(Long userId);

    /**
     * Batch delete user information
     *
     * @param userIds user IDs to delete
     * @return result
     */
    public int deleteUserByIds(Long[] userIds);

    /**
     * Import user data
     *
     * @param userList user data list
     * @param isUpdateSupport whether to update existing data if already present
     * @param operName operator name
     * @return result
     */
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, String operName);

    /**
     * Query user by login name or phone number
     * @param str login name or phone number
     * @return
     */
    SysUser findUserByNameOrPhone(String str);

    List<SysUser> selectDeptUserTreeList();
}
