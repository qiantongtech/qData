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
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTablePageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTableRespVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTableSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.discovery.DaDiscoveryTableDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Discovery Database Info Service Interface
 *
 * @author qdata
 * @date 2025-02-11
 */
public interface IDaDiscoveryTableService extends IService<DaDiscoveryTableDO> {

    /**
     * Get data discovery database info page list
     *
     * @param pageReqVO page request
     * @return data discovery database info page list
     */
    PageResult<DaDiscoveryTableDO> getDaDiscoveryTablePage(DaDiscoveryTablePageReqVO pageReqVO);

    /**
     * Get all data discovery database info list
     *
     * @return data discovery database info list
     */
    List<DaDiscoveryTableDO> getDaDiscoveryTableList(DaDiscoveryTablePageReqVO discoveryTablePageReqVO);

    /**
     * Create data discovery database info
     *
     * @param createReqVO data discovery database info
     * @return data discovery database info ID
     */
    Long createDaDiscoveryTable(DaDiscoveryTableSaveReqVO createReqVO);
    Long createDaDiscoveryTable(DaDiscoveryTableDO createReqVO);

    /**
     * Update data discovery database info
     *
     * @param updateReqVO data discovery database info
     */
    int updateDaDiscoveryTable(DaDiscoveryTableSaveReqVO updateReqVO);
    int updateDaDiscoveryTable(DaDiscoveryTableDO updateReqVO);

    /**
     * Delete data discovery database info
     *
     * @param idList data discovery database info ID list
     */
    int removeDaDiscoveryTable(Collection<Long> idList);

    /**
     * Get data discovery database info details
     *
     * @param id data discovery database info ID
     * @return data discovery database info
     */
    DaDiscoveryTableDO getDaDiscoveryTableById(Long id);

    /**
     * Get all data discovery database info list
     *
     * @return data discovery database info list
     */
    List<DaDiscoveryTableDO> getDaDiscoveryTableList();

    /**
     * Get all data discovery database info Map
     *
     * @return data discovery database info Map
     */
    Map<Long, DaDiscoveryTableDO> getDaDiscoveryTableMap();


    /**
     * Import data discovery database info data
     *
     * @param importExcelList data discovery database info data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaDiscoveryTable(List<DaDiscoveryTableRespVO> importExcelList, boolean isUpdateSupport, String operName);

    Integer commitOrRevokeDiscoveryInfo(DaDiscoveryTableSaveReqVO daDiscoveryTable);


    Integer updateByTaskIdListAndTableNameStatus(DaDiscoveryTableSaveReqVO daDiscoveryTable);
}
