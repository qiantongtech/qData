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

package tech.qiantong.qdata.module.dpp.utils.ds.component;

import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.module.dpp.utils.ds.component.dbSync.AllDBSyncComponent;
import tech.qiantong.qdata.module.dpp.utils.ds.component.dbSync.OfflineDBSyncComponent;
import tech.qiantong.qdata.module.dpp.utils.ds.component.dbSync.RealTimeDBSyncComponent;
import tech.qiantong.qdata.module.dpp.utils.ds.component.other.*;

import java.util.HashMap;
import java.util.Map;

/**
 * <P>
 * Purpose: Register task components
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-12 17:19
 **/
public class ComponentRegistry {

    private final Map<String, ComponentItem> componentItemMap = new HashMap<>();

    public ComponentRegistry() {

        this.componentItemMap.put(TaskComponentTypeEnum.SPARK_SQL_DEV.getCode(), new SparkSQLComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.SPARK_JAR_DEV.getCode(), new SparkJarComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.FLINK_JAR_DEV.getCode(), new FlinkJarComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.FLINK_DEV.getCode(), new FlinkComponent());

        this.componentItemMap.put(TaskComponentTypeEnum.HTTP.getCode(), new HttpComponent());

        this.componentItemMap.put(TaskComponentTypeEnum.SQL_DEV.getCode(), new SQLComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.SUB_PROCESS.getCode(), new SubProcessComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.SHELL_DEV.getCode(), new ShellComponent());

        this.componentItemMap.put(TaskComponentTypeEnum.ALL_DB_SYNC.getCode(), new AllDBSyncComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.OFFLINE_DB_SYNC.getCode(), new OfflineDBSyncComponent());
        this.componentItemMap.put(TaskComponentTypeEnum.REAL_TIME_DB_SYNC.getCode(), new RealTimeDBSyncComponent());

    }

    public ComponentItem getComponentItem(String code) {
        return this.componentItemMap.get(code);
    }
}
