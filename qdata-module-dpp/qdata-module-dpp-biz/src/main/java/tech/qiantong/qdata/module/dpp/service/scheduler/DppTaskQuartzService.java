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

package tech.qiantong.qdata.module.dpp.service.scheduler;

import lombok.extern.slf4j.Slf4j;

import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.quartz.domain.ScheduleCommand;
import tech.qiantong.qdata.quartz.domain.ScheduleRespDTO;
import tech.qiantong.qdata.quartz.scheduler.ISchedulerAdapter;

import javax.annotation.Resource;

/**
 * DolphinScheduler service.
 * Manages scheduling and execution for data collection tasks.
 *
 * @author qdata
 * @date 2025-12-16
 */
@Slf4j
@Service
public class DppTaskQuartzService {

    @Resource
    private ISchedulerAdapter schedulerAdapter;

    /**
     * Creates a scheduler.
     */
    public Long create(DppEtlTaskDO dppEtlTaskDO, String invokeTarget) {
        ScheduleCommand build = ScheduleCommand.builder().jobName(dppEtlTaskDO.getName())
                .jobGroup(dppEtlTaskDO.getName()).remark(dppEtlTaskDO.getRemark()).invokeTarget(String.format(invokeTarget, dppEtlTaskDO.getId()))
                .cronExpression(dppEtlTaskDO.getCronExpression()).executionType(dppEtlTaskDO.getExecutionType()).build();
        Long schedule = 0L;
        try {
            schedule = schedulerAdapter.createSchedule(build);
        } catch (Exception e) {
            ScheduleRespDTO scheduleRespDTO = schedulerAdapter.selectScheduleById(build);
            if (scheduleRespDTO == null) {
                throw new ServiceException("dpp.error.scheduler.create", "Failed to create scheduler!");
            }
        }
        return schedule;
    }

    /**
     * Updates a scheduler.
     */
    public void update(Long id,String cronExpression){
        try {
            ScheduleRespDTO scheduleRespDTO = schedulerAdapter.selectScheduleById(ScheduleCommand.builder().id(id).build());
            schedulerAdapter.updateSchedule(ScheduleCommand.builder().id(scheduleRespDTO.getJobId()).remark(scheduleRespDTO.getRemark()).jobId(scheduleRespDTO.getJobId())
                            .jobName(scheduleRespDTO.getJobName()).jobGroup(scheduleRespDTO.getJobGroup()).invokeTarget(scheduleRespDTO.getInvokeTarget()).misfirePolicy(scheduleRespDTO.getMisfirePolicy())
                    .concurrent(scheduleRespDTO.getConcurrent()).executionType(scheduleRespDTO.getExecutionType()).status(scheduleRespDTO.getStatus()).cronExpression(cronExpression).build());
        } catch (Exception e) {
            log.error("Failed to update the scheduler!",e);
            throw new ServiceException("dpp.error.scheduler.update", "Failed to update scheduler!");
        }
    }

    /**
     * Deactivates the scheduler.
     *
     * @param quartzId
     */
    public void offline(Long quartzId) {
        try {
            schedulerAdapter.offline(ScheduleCommand.builder().id(quartzId).build());
        } catch (SchedulerException e) {
            throw new ServiceException("dpp.error.scheduler.offline", "Failed to offline scheduler!");
        }
    }

    /**
     * Activates the scheduler.
     *
     * @param quartzId
     */
    public void online(Long quartzId) {
        try {
            schedulerAdapter.online(ScheduleCommand.builder().id(quartzId).build());
        } catch (SchedulerException e) {
            throw new ServiceException("dpp.error.scheduler.online", "Failed to online scheduler!");
        }
    }

    /**
     * Generates a task number.
     *
     * @param projectCode
     * @return
     */
    public Long genCode(Long projectCode) {
        return schedulerAdapter.generateTaskCode(projectCode);
    }
}
