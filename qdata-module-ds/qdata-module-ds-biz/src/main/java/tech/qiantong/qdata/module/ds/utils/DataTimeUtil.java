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

package tech.qiantong.qdata.module.ds.utils;


import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Time utility.
 * 2024-01-05
 */
@Slf4j
public class DataTimeUtil {


    /**
     * Converts a LocalDateTime value to a timestamp.
     * @param now
     * @return
     */
    public static long timeByTimeStamp(LocalDateTime now) {
        try {
            // Convert to an Instant.
            Instant instant = now.atZone(ZoneId.systemDefault()).toInstant();
            // Get the timestamp in milliseconds from the Instant.
            return instant.toEpochMilli();
        }catch (Exception e){
            log.debug("Failed to convert LocalDateTime to timestamp now{}",now);
            log.debug("Failed to convert LocalDateTime to timestamp e{}",e.toString());
            return System.currentTimeMillis();
        }
    }
}
