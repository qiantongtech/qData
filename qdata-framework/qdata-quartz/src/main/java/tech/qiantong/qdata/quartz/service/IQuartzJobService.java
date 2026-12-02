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

package tech.qiantong.qdata.quartz.service;

import org.quartz.SchedulerException;
import tech.qiantong.qdata.common.exception.job.TaskException;
import tech.qiantong.qdata.quartz.domain.QuartzJob;

import java.util.List;

/**
 * Service layer for Quartz business schedules.
 *
 * @author qdata
 */
public interface IQuartzJobService {

    List<QuartzJob> selectJobList(QuartzJob job);

    QuartzJob selectJobById(Long jobId);

    int pauseJob(QuartzJob job) throws SchedulerException;

    int resumeJob(QuartzJob job) throws SchedulerException;

    int deleteJob(QuartzJob job) throws SchedulerException;

    void deleteJobByIds(Long[] jobIds) throws SchedulerException;

    int changeStatus(QuartzJob job) throws SchedulerException;

    boolean run(QuartzJob job) throws SchedulerException;

    int insertJob(QuartzJob job) throws SchedulerException, TaskException;

    Long insertJobReturnId(QuartzJob job) throws SchedulerException, TaskException;

    int updateJob(QuartzJob job) throws SchedulerException, TaskException;

    Long updateJobReturnId(QuartzJob job) throws SchedulerException, TaskException;

    boolean checkCronExpressionIsValid(String cronExpression);
}
