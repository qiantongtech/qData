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

package tech.qiantong.qdata.quartz.scheduler;

import org.quartz.SchedulerException;
import tech.qiantong.qdata.common.exception.job.TaskException;
import tech.qiantong.qdata.quartz.domain.ScheduleCommand;
import tech.qiantong.qdata.quartz.domain.ScheduleRespDTO;

/**
 * Unified scheduler interface.
 * Business modules use these methods regardless of whether the backend is Quartz, DolphinScheduler, or another scheduler.
 */
public interface ISchedulerAdapter {
    /**
     * Queries schedule information by scheduled task ID.
     *
     * @param command scheduled task
     * @return scheduled task information
     */
    ScheduleRespDTO selectScheduleById(ScheduleCommand command);

    /**
     * Creates a scheduled task and returns its ID in the external scheduler.
     *
     */
    Long createSchedule(ScheduleCommand command) throws SchedulerException, TaskException;

    /**
     * Updates an existing scheduled task and returns its external scheduler ID.
     *
     */
    Long updateSchedule(ScheduleCommand command) throws SchedulerException, TaskException;

    /**
     * Restores a scheduled task to a triggerable state.
     *
     */
    void online(ScheduleCommand command) throws SchedulerException;

    /**
     * Pauses a scheduled task without deleting its configuration.
     *
     */
    void offline(ScheduleCommand command) throws SchedulerException;

    /**
     * Manually triggers a scheduled task immediately.
     *
     */
    void trigger(ScheduleCommand command) throws SchedulerException;

    /**
     * Deletes a task from the external scheduler.
     *
     */
    void delete(ScheduleCommand command);

    /**
     * Generates a unique task code.
     * The code uniquely identifies a scheduled task for management and tracking.
     *
     * @return the generated task code
     */
    long generateTaskCode(Long projectCode);
}
