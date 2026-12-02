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

package tech.qiantong.qdata.quartz.mapper;

import tech.qiantong.qdata.quartz.domain.SysJob;

import java.util.List;

/**
 * Scheduling task information data layer
 *
 * @author qdata
 */
public interface SysJobMapper
{
    /**
     * Query the scheduling task log collection
     *
     * @param job scheduling information
     * @return operation log collection
     */
    public List<SysJob> selectJobList(SysJob job);

    /**
     * Query all scheduled tasks
     *
     * @return Scheduled task list
     */
    public List<SysJob> selectJobAll();

    /**
     * Query scheduling task information by scheduling ID
     *
     * @param jobId scheduling ID
     * @return role object information
     */
    public SysJob selectJobById(Long jobId);

    /**
     * Delete scheduled task information by scheduling ID
     *
     * @param jobId scheduling ID
     * @return result
     */
    public int deleteJobById(Long jobId);

    /**
     * Delete scheduled task information in batches
     *
     * @param ids data ID to be deleted
     * @return result
     */
    public int deleteJobByIds(Long[] ids);

    /**
     * Modify scheduled task information
     *
     * @param job scheduling task information
     * @return result
     */
    public int updateJob(SysJob job);

    /**
     * Add scheduling task information
     *
     * @param job scheduling task information
     * @return result
     */
    public int insertJob(SysJob job);
}
