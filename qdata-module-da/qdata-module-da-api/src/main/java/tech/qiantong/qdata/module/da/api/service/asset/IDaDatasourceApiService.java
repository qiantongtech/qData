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

package tech.qiantong.qdata.module.da.api.service.asset;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceReqDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaSyncTableRespDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DatasourceCreaTeTableListReqDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DatasourceCreaTeTableReqDTO;

import java.util.List;
import java.util.Map;

/**
 * Datasource Service Interface
 *
 * @author lhs
 * @date 2025-01-21
 */
public interface IDaDatasourceApiService {


    public DaDatasourceRespDTO getDatasourceById(Long id);

    /** 仅返回已关联到指定项目的可用数据源。 */
    DaDatasourceRespDTO getDppDatasource(Long projectId, Long datasourceId);

    /** 查询普通表、有序主键和字段。null 表示全部表，无主键表只返回表名和空主键。 */
    Map<String, DaSyncTableRespDTO> getSyncTableMetadata(Long projectId, Long datasourceId, String database,
                                                       String schema, List<String> tableNames);

    public boolean creaDatasourceTeTableApi(DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO);
    public boolean creaDatasourceTeTableApi(DbQuery dbQuery, DbQueryProperty dbQueryProperty, DatasourceCreaTeTableReqDTO creaTeTableReqDTO);
    public boolean creaDatasourceTeTableListApi(DatasourceCreaTeTableListReqDTO datasourceCreaTeTableListReqDTO);

    /**
     * 获得数据源分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据源分页列表
     */
    PageResult<DaDatasourceRespDTO> getDaDatasourcePage(DaDatasourceReqDTO pageReqVO);

    Long getDatasourceApiListCount();

    /**
     * Get column list
     *
     * @param datasourceId Datasource ID
     * @param tableName    Table Name
     * @return Datasource List
     */
    List<DbColumn> getDbTableColumns(Long datasourceId, String tableName);


    /**
     * Get table info
     *
     * @param datasourceId Datasource ID
     * @param tableName    Table Name
     * @return Datasource List
     */
    DbTable getDbTable(Long datasourceId, String tableName);

    /**
     * TODO: Get database list
     *
     * @param id Datasource ID
     * @return Datasource List
     */
    public List<DbName> getDatabaseListByDatasourceId(Long id);

    /**
     * Get datasource list by IDs
     * @param ids
     * @return
     */
    List<DaDatasourceRespDTO> getDatabaseListByIds(List<Long> ids);
}
