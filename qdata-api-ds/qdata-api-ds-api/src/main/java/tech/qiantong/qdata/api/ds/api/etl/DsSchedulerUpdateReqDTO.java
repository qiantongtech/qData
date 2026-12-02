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

package tech.qiantong.qdata.api.ds.api.etl;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <P>
 * Description: Scheduler update request DTO
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-21 10:11
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DsSchedulerUpdateReqDTO {

    /**
     * Scheduler id (corresponds to ds_id in our scheduler table)
     */
    private Long id;

    /**
     * {
     * start time defaults to current time, format yyyy-MM-dd HH:mm:ss
     * "endTime":"2125-02-21 00:00:00",//end time defaults to 100 years from now, format yyyy-MM-dd HH:mm:ss
     * "crontab":"0 0 * * * ? *",//cron expression (required)
     * "timezoneId":"Asia/Shanghai"//timezone defaults to Asia/Shanghai
     * }
     */
    private String schedule;

    /**
     * Task code (required)
     */
    private String processDefinitionCode;

    /**
     * Failure strategy, defaults to CONTINUE
     */
    private String failureStrategy;

    /**
     * Default default
     */
    private String workerGroup;

    /**
     * Default default
     */
    private String tenantCode;

}
