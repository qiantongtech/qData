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
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTaskPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTaskRespVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTaskSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.discovery.DaDiscoveryTaskDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Discovery Task Service Interface
 *
 * @author qdata
 * @date 2025-02-11
 */
public interface IDaDiscoveryTaskService extends IService<DaDiscoveryTaskDO> {

    /**
     * Get data discovery task page list
     *
     * @param pageReqVO page request
     * @return data discovery task page list
     */
    PageResult<DaDiscoveryTaskDO> getDaDiscoveryTaskPage(DaDiscoveryTaskPageReqVO pageReqVO);
    PageResult<DaDiscoveryTaskRespVO> getDaDiscoveryTaskListPage(DaDiscoveryTaskPageReqVO pageReqVO);

    /**
     * Create data discovery task
     *
     * @param createReqVO data discovery task info
     * @return data discovery task ID
     */
    Long createDaDiscoveryTask(DaDiscoveryTaskSaveReqVO createReqVO);

    /**
     * Update data discovery task
     *
     * @param updateReqVO data discovery task info
     */
    int updateDaDiscoveryTask(DaDiscoveryTaskSaveReqVO updateReqVO);
    int updateDaDiscoveryTask(DaDiscoveryTaskRespVO updateReqVO);

    /**
     * Delete data discovery task
     *
     * @param idList data discovery task ID list
     */
    int removeDaDiscoveryTask(Collection<Long> idList);

    /**
     * Get data discovery task details
     *
     * @param id data discovery task ID
     * @return data discovery task
     */
    DaDiscoveryTaskRespVO getDaDiscoveryTaskById(Long id);

    /**
     * Get all data discovery task list
     *
     * @return data discovery task list
     */
    List<DaDiscoveryTaskDO> getDaDiscoveryTaskList();

    /**
     * Get all data discovery task Map
     *
     * @return data discovery task Map
     */
    Map<Long, DaDiscoveryTaskDO> getDaDiscoveryTaskMap();


    /**
     * Import data discovery task data
     *
     * @param importExcelList data discovery task data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaDiscoveryTask(List<DaDiscoveryTaskRespVO> importExcelList, boolean isUpdateSupport, String operName);

    boolean runDaDiscoveryTask(Long taskId);

    boolean updateDaDiscoveryTaskStatus(DaDiscoveryTaskSaveReqVO daDiscoveryTask);

    boolean updateDaDiscoveryTaskCronExpression(DaDiscoveryTaskSaveReqVO daDiscoveryTask);

    AjaxResult startDaDiscoveryTask(Long id);
}
