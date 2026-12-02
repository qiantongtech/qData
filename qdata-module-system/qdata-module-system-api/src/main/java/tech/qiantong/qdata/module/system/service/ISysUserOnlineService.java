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

import tech.qiantong.qdata.common.core.domain.model.LoginUser;
import tech.qiantong.qdata.module.system.domain.SysUserOnline;

/**
 * Online user service layer
 *
 * @author qdata
 */
public interface ISysUserOnlineService
{
    /**
     * Query information by login address
     *
     * @param ipaddr login address
     * @param user user information
     * @return online user information
     */
    public SysUserOnline selectOnlineByIpaddr(String ipaddr, LoginUser user);

    /**
     * Query information by username
     *
     * @param userName username
     * @param user user information
     * @return online user information
     */
    public SysUserOnline selectOnlineByUserName(String userName, LoginUser user);

    /**
     * Query information by login address/username
     *
     * @param ipaddr login address
     * @param userName username
     * @param user user information
     * @return online user information
     */
    public SysUserOnline selectOnlineByInfo(String ipaddr, String userName, LoginUser user);

    /**
     * Set online user information
     *
     * @param user user information
     * @return online user
     */
    public SysUserOnline loginUserToUserOnline(LoginUser user);
}
