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

package tech.qiantong.qdata.module.da.service.discovery;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTaskLogPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTaskLogRespVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTaskLogSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.discovery.DaDiscoveryTaskLogDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Discovery Task Log Service Interface
 *
 * @author qdata
 * @date 2025-02-17
 */
public interface IDaDiscoveryTaskLogService extends IService<DaDiscoveryTaskLogDO> {

    /**
     * Get data discovery task log page list
     *
     * @param pageReqVO page request
     * @return data discovery task log page list
     */
    PageResult<DaDiscoveryTaskLogDO> getDaDiscoveryTaskLogPage(DaDiscoveryTaskLogPageReqVO pageReqVO);

    /**
     * Create data discovery task log
     *
     * @param createReqVO data discovery task log info
     * @return data discovery task log ID
     */
    Long createDaDiscoveryTaskLog(DaDiscoveryTaskLogSaveReqVO createReqVO);

    /**
     * Update data discovery task log
     *
     * @param updateReqVO data discovery task log info
     */
    int updateDaDiscoveryTaskLog(DaDiscoveryTaskLogSaveReqVO updateReqVO);

    /**
     * Delete data discovery task log
     *
     * @param idList data discovery task log ID list
     */
    int removeDaDiscoveryTaskLog(Collection<Long> idList);

    /**
     * Get data discovery task log details
     *
     * @param id data discovery task log ID
     * @return data discovery task log
     */
    DaDiscoveryTaskLogDO getDaDiscoveryTaskLogById(Long id);

    /**
     * Get all data discovery task log list
     *
     * @return data discovery task log list
     */
    List<DaDiscoveryTaskLogDO> getDaDiscoveryTaskLogList();

    /**
     * Get all data discovery task log Map
     *
     * @return data discovery task log Map
     */
    Map<Long, DaDiscoveryTaskLogDO> getDaDiscoveryTaskLogMap();


    /**
     * Import data discovery task log data
     *
     * @param importExcelList data discovery task log data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaDiscoveryTaskLog(List<DaDiscoveryTaskLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

    String getLogInfo(Long id);
}
