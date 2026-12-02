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

package tech.qiantong.qdata.quartz.config;

import org.quartz.Scheduler;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.quartz.domain.QuartzJob;
import tech.qiantong.qdata.quartz.domain.SysJob;
import tech.qiantong.qdata.quartz.mapper.QuartzJobMapper;
import tech.qiantong.qdata.quartz.mapper.SysJobMapper;
import tech.qiantong.qdata.quartz.util.ScheduleUtils;

import java.util.List;

import static tech.qiantong.qdata.common.constant.ScheduleConstants.QUARTZ_JOB_NAMESPACE;

/**
 * Restores Quartz and SysJob schedules in a fixed order for both system and business tasks.
 */
@Component
public class JobInitializer implements ApplicationRunner {

    private final Scheduler scheduler;
    private final SysJobMapper sysJobMapper;
    private final QuartzJobMapper quartzJobMapper;

    public JobInitializer(Scheduler scheduler,
                          SysJobMapper sysJobMapper,
                          QuartzJobMapper quartzJobMapper) {
        this.scheduler = scheduler;
        this.sysJobMapper = sysJobMapper;
        this.quartzJobMapper = quartzJobMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        scheduler.clear();
        loadSystemJobs();
        loadBusinessJobs();
    }

    private void loadSystemJobs() throws Exception {
        List<SysJob> jobList = sysJobMapper.selectJobAll();
        for (SysJob job : jobList) {
            ScheduleUtils.createScheduleJob(scheduler, job);
        }
    }

    private void loadBusinessJobs() throws Exception {
        List<QuartzJob> jobList = quartzJobMapper.selectJobAll();
        for (QuartzJob job : jobList) {
            ScheduleUtils.createScheduleJob(scheduler, job, QUARTZ_JOB_NAMESPACE);
        }
    }
}
