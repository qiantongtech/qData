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

package tech.qiantong.qdata.module.da.service.datasource;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.core.FileInfo;
import tech.qiantong.qdata.common.database.core.FileStatistics;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectReqDTO;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectRespDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DatasourceCreaTeTableReqDTO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourcePageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourcePrimaryKeysListReqVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceRespVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetColumn.DaAssetColumnDO;
import tech.qiantong.qdata.module.da.dal.dataobject.datasource.DaDatasourceDO;
import tech.qiantong.qdata.module.dp.api.model.dto.DpModelColumnReqDTO;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Datasource Service Interface
 *
 * @author lhs
 * @date 2025-01-21
 */
public interface IDaDatasourceService extends IService<DaDatasourceDO> {

    /**
     * Get datasource page list
     *
     * @param pageReqVO page request
     * @return datasource page list
     */
    PageResult<DaDatasourceDO> getDaDatasourcePage(DaDatasourcePageReqVO pageReqVO);

    /**
     * Query datasource list in data development
     *
     * @param daDatasource page request
     * @return datasource page list
     */
    PageResult<DaDatasourceDO> getDaDatasourceDppPage(DaDatasourcePageReqVO daDatasource);

    List<DaDatasourceDO> getDaDatasourceList(DaDatasourcePageReqVO pageReqVO);


    /**
     * Query datasource connection info for data asset
     *
     * @param daAsset
     * @return
     */
    List<DaDatasourceDO> getDataSourceByAsset(DaDatasourceRespVO daAsset);


    /**
     * Create datasource
     *
     * @param createReqVO datasource info
     * @return datasource ID
     */
    Long createDaDatasource(DaDatasourceSaveReqVO createReqVO);

    /**
     * Update datasource
     *
     * @param updateReqVO datasource info
     */
    int updateDaDatasource(DaDatasourceSaveReqVO updateReqVO);

    /**
     * Delete datasource
     *
     * @param idList datasource ID list
     */
    int removeDaDatasource(Collection<Long> idList);


    /**
     * Delete datasource with type check for data asset or data development
     *
     * @param idList delete ID list
     * @param type 0: Data Asset, 1: Data Development
     * @return
     */
    int removeDaDatasourceDppOrDa(List<Long> idList, Long type);

    /**
     * Get datasource details
     *
     * @param id datasource ID
     * @return datasource
     */
    DaDatasourceDO getDaDatasourceById(Long id);

    DaDatasourceRespVO getDaDatasourceByIdSimple(Long id);

    /**
     * Get all datasource list
     *
     * @return datasource list
     */
    List<DaDatasourceDO> getDaDatasourceList();

    /**
     * Get all datasource Map
     *
     * @return datasource Map
     */
    Map<Long, DaDatasourceDO> getDaDatasourceMap();


    /**
     * Import datasource data
     *
     * @param importExcelList datasource data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName        operator user
     * @return result
     */
    String importDaDatasource(List<DaDatasourceRespVO> importExcelList, boolean isUpdateSupport, String operName);


    AjaxResult clientsTest(Long id);

    /**
     * Test a datasource connection using unsaved connection properties.
     * @param dbQueryProperty
     * @return
     */
    Boolean clientTest(DbQueryProperty dbQueryProperty);

    /**
     * Test a saved datasource connection.
     * @param id
     * @return
     */
    Boolean clientTest(Long id);

    AjaxResult clientsTest(DaDatasourceSaveReqVO daDatasource);

    /**
     * Get database table info
     *
     * @param id datasource ID
     * @param tableName 表名
     * @param tableName 表名
     * @return
     */
    List<DbTable> getDbTables(Long id, String tableName, Long limit);

    /** 获取 TDengine 3.x 中已创建的 TMQ Topic。 */
    List<Map<String, Object>> getTdengineTopics(Long id, String topicName, Long limit);

    /** 根据 TDengine Topic 的查询定义获取其输出字段。 */
    List<DaAssetColumnDO> getTdengineTopicColumns(Long id, String topicName);

    /**
     * 获取数据库表或可读取对象
     * @param id 数据源id
     * @param dbName 库名
     * @param schemaName 模型名
     * @param tableName 表名称（模糊查询）
     * @param limit 分页数量 -1不分页
     * @param includeView 是否同时返回普通视图，默认场景传 false
     * @param includeColumnCount 是否同时返回字段数量，默认场景传 false
     * @return
     */
    List<DbTable> getDbTables(Long id, String dbName, String schemaName, String tableName, Long limit, Boolean includeView,Boolean includeColumnCount);

    /**
     * Get database table column info
     * 表的字段信息
     *
     * @param id        datasource ID
     * @param tableName table name
     * @return
     */
    List<DbColumn> getDbTableColumns(Long id, String tableName);

    /**
     * 获取数据库
     * 表的字段信息
     *
     * @param id        数据源id
     * @param datasourceConfig        指定配置信息
     * @param tableName 表名称
     * @return
     */
    List<DbColumn> getDbTableColumns(Long id,String datasourceConfig, String tableName);

    /**
     * Scheduled task method
     *
     * @param id
     */
    void detectTableSchemaUpdates(Long id);

    /**
     * Get data columns in the data table
     *
     * @param jsonObject datasource ID and data table
     * @return
     */
    List<DpModelColumnReqDTO> getColumnsList(JSONObject jsonObject);

    Map<String, Object> getWarehouseTableMetadata(JSONObject jsonObject);

    List<DaAssetColumnDO> columnsAsAssetColumnList(Long id, String tableName);

    /**
     * Table creation utility method
     *
     * @param datasourceCreaTeTableReqDTO single table
     * @return
     */
    boolean creaDatasourceTeTable(DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO);

    boolean creaDatasourceTeTable(DbQuery dbQuery, DbQueryProperty dbQueryProperty, DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO);


    DatasourceCreaTeTableReqDTO createTaskTempTable(Map<String, Object> map);

    @Deprecated
    DatasourceCreaTeTableReqDTO createTaskTempTableByExcel(Map<String, Object> map);

    /**
     * Query project list, make data added by development module unselectable
     *
     * @param pageReqVO
     * @return
     */
    PageResult<AttProjectRespDTO> getNoDppAddList(AttProjectReqDTO pageReqVO);

    /**
     * 创建任务临时表(非关系型的)
     *
     * @param type       1:kafka
     * @param taskParams 字段
     * @return
     */
    DatasourceCreaTeTableReqDTO createTaskTempTableByType(Integer type, Map<String, Object> taskParams);

    /**
     * Exclude Kafka and list datasources for the current project in data integration
     *
     * @param daDatasource
     * @return
     */
    List<DaDatasourceDO> getDaDatasourceDppNoKafka(DaDatasourcePageReqVO daDatasource);

    tech.qiantong.qdata.common.database.core.PageResult<JSONObject> executeSqlQuery(DaDatasourcePageReqVO daDatasource);

    void exportSqlQueryResult(HttpServletResponse response, DaDatasourcePageReqVO daDatasource);

    List<DbColumn> sqlParse(String sourceId, String sqlText);

    List<FileInfo> getAssetFiles(Long datasourceId, String path, Boolean isDirectory);

    FileStatistics getFileStatistics(Long datasourceId, String rootPath);

    void uploadFile(Long datasourceId, String path, MultipartFile file);

    void downloadFile(Long datasourceId, String path, OutputStream outputStream);

    void deleteFile(Long datasourceId, String path, Boolean directory);

    void renameFile(Long datasourceId, String oldPath, String newPath);

    void createDirectory(Long datasourceId, String path);

    Long getRemainingStorage(Long datasourceId);

    /**
     * Modify datasource status
     *
     * @param datasourceId
     * @param status
     * @return
     */
    Boolean editDatasourceStatus(Long datasourceId, Long status);

    tech.qiantong.qdata.common.database.core.PageResult<JSONObject> executeSqlQuery(DaDatasourcePageReqVO daDatasource, Long userId);

    /**
     * 根据数据源id、库名、模式名及表名查询数据
     * @param datasourcePageReqVO
     * @return
     */
    tech.qiantong.qdata.common.database.core.PageResult<JSONObject> executeQuery(DaDatasourcePageReqVO datasourcePageReqVO);

    /**
     * 根据数据源id、库名、模式名及表名查询主键列表
     * @param daDatasourcePkListReqVO
     * @return 根据tableNames的顺序返回主键列表
     */
    List<List<String>> listQueryPrimaryKeys(DaDatasourcePrimaryKeysListReqVO daDatasourcePkListReqVO);
}
