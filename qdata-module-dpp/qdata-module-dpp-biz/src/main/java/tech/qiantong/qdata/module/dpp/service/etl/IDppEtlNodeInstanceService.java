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

package tech.qiantong.qdata.module.dpp.service.etl;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.api.ds.api.etl.DsNodeInstanceLogPageRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskInstance;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeInstancePageReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeInstanceDO;

import java.util.List;
import java.util.Map;

/**
 * Data Integration Node Instance Service Interface
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface IDppEtlNodeInstanceService extends IService<DppEtlNodeInstanceDO> {

    /**
     * Get data integration node instance pagination list
     *
     * @param pageReqVO Pagination request
     * @return Data integration node instance pagination list
     */
    PageResult<DppEtlNodeInstanceDO> getDppEtlNodeInstancePage(DppEtlNodeInstancePageReqVO pageReqVO);




    /**
     * Get data integration node instance detail
     *
     * @param id Data integration node instance ID
     * @return Data integration node instance
     */
    DppEtlNodeInstanceDO getDppEtlNodeInstanceById(Long id);

    /**
     * Get all data integration node instance list
     *
     * @return Data integration node instance list
     */
    List<DppEtlNodeInstanceDO> getDppEtlNodeInstanceList();

    /**
     * Get all data integration node instance Map
     *
     * @return Data integration node instance Map
     */
    Map<Long, DppEtlNodeInstanceDO> getDppEtlNodeInstanceMap();



    /**
     * Create task node instance
     *
     * @param taskInstance
     * @return
     */
    Boolean createNodeInstance(TaskInstance taskInstance);

    /**
     * Update task node instance
     *
     * @param taskInstance
     * @return
     */
    Boolean updateNodeInstance(TaskInstance taskInstance);

    /**
     * Get data by dsId
     *
     * @param dsId
     * @return
     */
    DppEtlNodeInstanceDO getByDsId(Long dsId);

    /**
     * Process node instance log
     *
     * @param processInstanceId
     * @param logStr
     */
    void taskInstanceLogInsert(String processInstanceId, String logStr);

    /**
     * 从指定行偏移读取一页日志。nodeInstanceId 为 DolphinScheduler 节点实例 ID。
     */
    DsNodeInstanceLogPageRespDTO getLogByNodeInstanceId(Long nodeInstanceId, int skipLineNum, int limit);

    /**
     * 分页读取 DolphinScheduler 节点实例的完整日志。
     */
    String getFullNodeInstanceLog(DppEtlNodeInstanceDO nodeInstance);
}
