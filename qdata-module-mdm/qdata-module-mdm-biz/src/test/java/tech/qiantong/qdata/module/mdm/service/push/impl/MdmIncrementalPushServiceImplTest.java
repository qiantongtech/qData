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

import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationUtils;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushModeEnum;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushScopeEnum;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushTriggerTypeEnum;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushColumnMappingDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;
import tech.qiantong.qdata.module.mdm.service.push.IMdmIncrementalPushService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MdmIncrementalPushServiceImplTest {
    private final RecordingPushService pushService = new RecordingPushService();
    private final IMdmIncrementalPushService incrementalPushService = new MdmIncrementalPushServiceImpl(pushService);

    @Test
    public void pushesSnapshotAfterCommitWithCompatibleFieldValues() {
        pushService.subscriptions.add(subscription(1L, true, MdmPushScopeEnum.ENABLED));
        Map<String, Object> data = new HashMap<>();
        data.put("status", 1);
        data.put("valid_flag", 0);
        data.put("create_time", new Date(1700000000123L));
        data.put("attachment", new byte[]{1, 2});

        TransactionSynchronizationManager.setActualTransactionActive(true);
        TransactionSynchronizationManager.initSynchronization();
        try {
            incrementalPushService.pushAfterCommit(10L, data);
            data.put("status", 0);
            assertEquals(0, pushService.queryCount);

            TransactionSynchronizationUtils.triggerAfterCommit();

            assertEquals(Collections.singletonList(1L), pushService.pushedIds);
            assertEquals(1, pushService.lastRow.get("STATUS"));
            assertEquals(1700000000123L, pushService.lastRow.get("CREATE_TIME"));
            assertEquals("AQI=", pushService.lastRow.get("ATTACHMENT"));
        } finally {
            TransactionSynchronizationManager.clear();
        }
    }

    @Test
    public void doesNotPushWhenMaintenanceRollsBack() {
        TransactionSynchronizationManager.setActualTransactionActive(true);
        TransactionSynchronizationManager.initSynchronization();
        try {
            incrementalPushService.pushAfterCommit(10L, Collections.singletonMap("STATUS", "1"));
            TransactionSynchronizationUtils.triggerAfterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            assertEquals(0, pushService.queryCount);
            assertTrue(pushService.pushedIds.isEmpty());
        } finally {
            TransactionSynchronizationManager.clear();
        }
    }

    @Test
    public void appliesEachSubscriptionScopeAndContinuesAfterFailure() {
        pushService.subscriptions.add(subscription(1L, true, MdmPushScopeEnum.ENABLED));
        pushService.subscriptions.add(subscription(2L, false, MdmPushScopeEnum.ALL));
        pushService.subscriptions.add(subscription(3L, true, MdmPushScopeEnum.ALL));
        pushService.subscriptions.add(subscription(4L, true, MdmPushScopeEnum.ALL));
        pushService.failingId = 3L;

        incrementalPushService.pushAfterCommit(10L, Collections.singletonMap("STATUS", "0"));

        assertEquals(Arrays.asList(3L, 4L), pushService.pushedIds);
    }

    @Test
    public void acceptsLegacyEnabledFlag() {
        pushService.subscriptions.add(subscription(1L, true, MdmPushScopeEnum.ENABLED));

        incrementalPushService.pushAfterCommit(10L, Collections.singletonMap("valid_flag", "1"));

        assertEquals(Collections.singletonList(1L), pushService.pushedIds);
    }

    private static MdmPushDO subscription(Long id, boolean valid, MdmPushScopeEnum scope) {
        MdmPushDO subscription = new MdmPushDO();
        subscription.setId(id);
        subscription.setValidFlag(valid);
        subscription.setPushScope(scope.getValue());
        return subscription;
    }

    private static class RecordingPushService extends MdmPushServiceImpl {
        private final List<MdmPushDO> subscriptions = new ArrayList<>();
        private final List<Long> pushedIds = new ArrayList<>();
        private int queryCount;
        private Long failingId;
        private Map<String, Object> lastRow;

        @Override
        public List<MdmPushDO> listByModelIdAndPushMode(Long modelId, String pushMode) {
            assertEquals(Long.valueOf(10L), modelId);
            assertEquals(MdmPushModeEnum.INCREMENT.getValue(), pushMode);
            queryCount++;
            return subscriptions;
        }

        @Override
        public void push(MdmPushDO subscription, MdmPushTriggerTypeEnum triggerType,
                         List<Map<String, Object>> dataList, List<MdmPushColumnMappingDO> columnMappingList) {
            assertEquals(MdmPushTriggerTypeEnum.AUTO, triggerType);
            pushedIds.add(subscription.getId());
            if (subscription.getId().equals(failingId)) {
                throw new IllegalStateException("测试订阅推送失败");
            }
            lastRow = dataList.get(0);
        }
    }
}
