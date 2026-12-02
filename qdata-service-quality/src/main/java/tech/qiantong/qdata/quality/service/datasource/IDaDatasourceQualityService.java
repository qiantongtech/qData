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

package tech.qiantong.qdata.quality.service.datasource;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.quality.controller.da.datasource.vo.DaDatasourcePageReqVO;
import tech.qiantong.qdata.quality.controller.da.datasource.vo.DaDatasourceRespVO;
import tech.qiantong.qdata.quality.controller.da.datasource.vo.DaDatasourceSaveReqVO;
import tech.qiantong.qdata.quality.dal.dataobject.datasource.DaDatasourceDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data source Service interface
 *
 * @author lhs
 * @date 2025-01-21
 */
public interface IDaDatasourceQualityService extends IService<DaDatasourceDO> {

    /**
     * Get a paginated list of data sources
     *
     * @param pageReqVO paging request
     * @return data source paginated list
     */
    PageResult<DaDatasourceDO> getDaDatasourcePage(DaDatasourcePageReqVO pageReqVO);

    List<DaDatasourceDO> getDaDatasourceList(DaDatasourcePageReqVO pageReqVO);

    DaDatasourceRespDTO getDatasourceById(Long id);

    /**
     * Query the data source connection information of data assets
     *
     * @param daAsset
     * @return
     */
    List<DaDatasourceDO> getDataSourceByAsset(DaDatasourceRespVO daAsset);


    /**
     * Create data source
     *
     * @param createReqVO data source information
     * @return data source number
     */
    Long createDaDatasource(DaDatasourceSaveReqVO createReqVO);

    /**
     * Delete data source
     *
     * @param idList data source number
     */
    int removeDaDatasource(Collection<Long> idList);



    /**
     * Get data source details
     *
     * @param id data source number
     * @return data source
     */
    DaDatasourceDO getDaDatasourceById(Long id);
    DaDatasourceRespVO getDaDatasourceByIdSimple(Long id);

    /**
     * Get a list of all data sources
     *
     * @return data source list
     */
    List<DaDatasourceDO> getDaDatasourceList();

    /**
     * Get all data sources Map
     *
     * @return data source Map
     */
    Map<Long, DaDatasourceDO> getDaDatasourceMap();


    /**
     * Import data source data
     *
     * @param importExcelList data source data list
     * @param isUpdateSupport Whether to update support, if it already exists, update the data
     * @param operName operating user
     * @return result
     */
    String importDaDatasource(List<DaDatasourceRespVO> importExcelList, boolean isUpdateSupport, String operName);


    AjaxResult clientsTest(Long id);

    /**
     * Get database table information
     *
     * @param id data source id
     * @return
     */
    List<DbTable> getDbTables(Long id);

    /**
     * Get database
     * Table field information
     *
     * @param id data source id
     * @param tableName table name
     * @return
     */
    List<DbColumn> getDbTableColumns(Long id, String tableName);
}
