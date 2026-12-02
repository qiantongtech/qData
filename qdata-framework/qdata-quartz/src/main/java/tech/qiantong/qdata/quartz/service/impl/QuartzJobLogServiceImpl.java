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

package tech.qiantong.qdata.quartz.service.impl;

import org.springframework.stereotype.Service;
import tech.qiantong.qdata.quartz.domain.SysJobLog;
import tech.qiantong.qdata.quartz.mapper.QuartzJobLogMapper;
import tech.qiantong.qdata.quartz.service.IQuartzJobLogService;

/**
 * Service implementation for Quartz business task logs.
 */
@Service
public class QuartzJobLogServiceImpl implements IQuartzJobLogService
{
    private final QuartzJobLogMapper jobLogMapper;

    public QuartzJobLogServiceImpl(QuartzJobLogMapper jobLogMapper)
    {
        this.jobLogMapper = jobLogMapper;
    }

    @Override
    public void addJobLog(SysJobLog jobLog)
    {
        jobLogMapper.insertJobLog(jobLog);
    }
}
