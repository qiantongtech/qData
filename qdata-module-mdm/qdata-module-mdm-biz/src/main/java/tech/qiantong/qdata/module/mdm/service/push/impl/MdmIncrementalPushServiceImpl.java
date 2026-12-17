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

package tech.qiantong.qdata.module.mdm.service.push.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmDataFlagEnum;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushModeEnum;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushScopeEnum;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushTriggerTypeEnum;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;
import tech.qiantong.qdata.module.mdm.enums.MdmModelPresetFieldEnum;
import tech.qiantong.qdata.module.mdm.service.push.IMdmIncrementalPushService;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushService;

import java.sql.Time;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class MdmIncrementalPushServiceImpl implements IMdmIncrementalPushService {
    private final IMdmPushService mdmPushService;

    @Override
    public void pushAfterCommit(Long modelId, Map<String, Object> data) {
        Map<String, Object> row = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        row.putAll(data);
        // 保留增量推送接口的日期毫秒值和二进制 Base64 格式。
        row.replaceAll((column, value) -> {
            if (value instanceof Date && !(value instanceof Time)) {
                return ((Date) value).getTime();
            }
            if (value instanceof byte[]) {
                return Base64.getEncoder().encodeToString((byte[]) value);
            }
            return value;
        });

        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    // 此时维护事务的资源尚未释放，订阅查询和每次推送均使用新事务。
                    push(modelId, row);
                }
            });
        } else {
            push(modelId, row);
        }
    }

    private void push(Long modelId, Map<String, Object> row) {
        List<MdmPushDO> subscriptions;
        try {
            subscriptions = mdmPushService.listByModelIdAndPushMode(modelId, MdmPushModeEnum.INCREMENT.getValue());
        } catch (RuntimeException e) {
            log.error("查询主数据增量推送订阅失败，模型ID={}", modelId, e);
            return;
        }

        Object status = row.getOrDefault(MdmModelPresetFieldEnum.STATUS.getFieldName(),
                row.get(MdmDataFlagEnum.VALID_FLAG.getColumn()));
        boolean enabled = "1".equals(String.valueOf(status));
        List<Map<String, Object>> rows = Collections.singletonList(row);
        for (MdmPushDO subscription : subscriptions) {
            if (!Boolean.TRUE.equals(subscription.getValidFlag())) {
                continue;
            }
            if (MdmPushScopeEnum.ENABLED.getValue().equals(subscription.getPushScope()) && !enabled) {
                continue;
            }
            try {
                mdmPushService.push(subscription, MdmPushTriggerTypeEnum.AUTO, rows, null);
            } catch (RuntimeException e) {
                log.error("主数据增量推送失败，模型ID={}，订阅ID={}", modelId, subscription.getId(), e);
            }
        }
    }
}
