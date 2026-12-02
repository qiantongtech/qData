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

package tech.qiantong.qdata.module.mc.service.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.ds.api.etl.*;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.mc.dal.dataobject.task.McTaskDO;
import tech.qiantong.qdata.module.mc.dal.dataobject.task.McTaskSchedulerDO;
import tech.qiantong.qdata.quartz.domain.ScheduleCommand;
import tech.qiantong.qdata.quartz.scheduler.ISchedulerAdapter;

import javax.annotation.Resource;

/**
 * Quartz scheduler service.
 * Manages scheduling and execution for data collection tasks.
 *
 * @author qdata
 * @date 2026-07-07
 */
@Slf4j
@Service
public class McTaskQuartzService {

    @Resource
    private ISchedulerAdapter schedulerAdapter;

    /**
     * Quartz
     * Creates a scheduler.
     *
     * @param taskCode task code
     * @return scheduler ID
     */
    public Long createSchedulerQuartz(McTaskDO taskCode) {
        Long schedule = null;
        try {
            schedule = schedulerAdapter.createSchedule(ScheduleCommand.builder().jobName(taskCode.getName()).jobGroup(taskCode.getName())
                    .cronExpression(taskCode.getCronExpression()).invokeTarget("mcTaskExecutorJob.runExecuteTask(" + taskCode.getId() + "L)").remark(taskCode.getRemark()).build());
        } catch (Exception e) {
            throw new ServiceException("mc.error.scheduler.create", "Failed to create scheduler!");
        }
        return schedule;
    }

    /**
     * update Quartz
     * @param taskCode
     * @param scheduler
     */
    public void updateScheduleQuartz(McTaskDO taskCode, McTaskSchedulerDO scheduler, String cronExpression) {
        try {
            schedulerAdapter.updateSchedule(ScheduleCommand.builder().id(Long.valueOf(scheduler.getJobId())).remark(taskCode.getRemark()).jobId(Long.valueOf(scheduler.getJobId()))
                    .jobName(taskCode.getName()).jobGroup(taskCode.getName()).status(scheduler.getStatus()).invokeTarget("mcTaskExecutorJob.runExecuteTask(" + taskCode.getId() + "L)").cronExpression(cronExpression).build());
        } catch (Exception e) {
            throw new ServiceException("mc.error.scheduler.update", "Failed to update scheduler!");
        }
    }

    /**
     * Quartz
     * Activates the scheduler without changing the task.
     *
     * @param schedulerId
     */
    public void onlineSchedulerOnlyQuartz(Long schedulerId) {
        try {
            schedulerAdapter.online(ScheduleCommand.builder().id(schedulerId).build());
        } catch (Exception e) {
            throw new ServiceException("mc.error.scheduler.online", "Failed to online scheduler!");
        }
    }

    /**
     * Quartz
     * Deactivates the scheduler without changing the task.
     *
     * @param schedulerId
     */
    public void offlineSchedulerOnlyQuartz(Long schedulerId) {
        try {
            schedulerAdapter.offline(ScheduleCommand.builder().id(schedulerId).build());
        } catch (Exception e) {
            throw new ServiceException("mc.error.scheduler.offline", "Failed to offline scheduler!");
        }
    }

    /**
     * Quartz
     * Starts the task for one immediate execution.
     *
     * @param taskId task code
     */
    public void startTaskQuartz(Long taskId) {
        try {
            schedulerAdapter.trigger(ScheduleCommand.builder().id(taskId).build());
        } catch (Exception e) {
            throw new ServiceException("mc.error.task.start", "Failed to start task");
        }
    }

    /**
     * delete quartz
     * @param taskId
     */
    public void deleteSchedulerQuartz(Long taskId) {
        try {
            schedulerAdapter.delete(ScheduleCommand.builder().id(taskId).build());
        } catch (Exception e) {
            throw new ServiceException("mc.error.task.delete", "Failed to delete task!");
        }
    }
}
