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

package tech.qiantong.qdata.spark.etl.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import tech.qiantong.qdata.common.utils.MessageUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.Arrays;
import java.util.Date;

/**
 * <P>
 * Purpose:
 * </p>
 *
 * @author: FXB
 * @create: 2025-04-30 09:34
 **/
@Slf4j
public class LogUtils {

    /**
     * Generate log path
     *
     * @param nodeJson
     * @return
     */
    @Deprecated
    public static String createLogPath(String resourceUrl, JSONObject nodeJson) {
        String logPath = resourceUrl
                + DateUtil.format(new Date(), "yyyyMMdd") + File.separator
                + nodeJson.getString("nodeCode") + File.separator
                + nodeJson.getString("nodeVersion") + File.separator
                + IDGeneratorUtils.getStringId() + ".log";
        log.info(MessageUtils.message("log.etl.log.path", logPath));
        FileUtil.touch(logPath);
        return logPath;
    }

    @Deprecated
    public static void writeLog(String logPath, String meesage) {
        synchronized (logPath) {
            String time = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS");
            meesage = time + " - " + meesage;
            FileUtil.appendUtf8Lines(Arrays.asList(meesage), logPath);
        }
    }

    public static void writeLog(Params params, String meesage) {
        synchronized (params) {
            String time = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS");
            meesage = time + " - " + meesage+ "\n";
            params.setLog(meesage);
            RabbitmqUtils.convertAndSend(params.getRabbitmq(), "ds.exchange.taskInstance.log", "ds.queue.taskInstance.log", params);
        }
    }

    @Data
    public static class Params {

        /**
         * rabbitmq connection information
         */
        @JsonIgnore
        private JSONObject rabbitmq;

        /**
         * Process instance ID
         */
        private String workflowInstanceId;
        /**
         * Task instance ID
         */
        private String taskInstanceId;

        /**
         * Log
         */
        private String log;

        public Params(JSONObject rabbitmq, Long workflowInstanceId, Long taskInstanceId) {
            this.rabbitmq = rabbitmq;
            this.workflowInstanceId = String.valueOf(workflowInstanceId);
            this.taskInstanceId = String.valueOf(taskInstanceId);
        }
    }

}
