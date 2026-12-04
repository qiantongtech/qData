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

package tech.qiantong.qdata.module.ds.service.api.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.*;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.*;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.parser.SimpleNode;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.StatementVisitorAdapter;
import net.sf.jsqlparser.statement.select.*;
import net.sf.jsqlparser.util.SelectUtils;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.enums.ConfigType;
import tech.qiantong.qdata.common.enums.DataConstant;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.common.utils.PageUtil;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.sensitiveLevel.dto.DaSensitiveLevelRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.da.api.service.assetchild.api.IDaApiOutService;
import tech.qiantong.qdata.module.da.api.service.assetchild.gis.IDaAssetGisOutService;
import tech.qiantong.qdata.module.ds.api.service.api.DsApiService;
import tech.qiantong.qdata.module.ds.async.AsyncTask;
import tech.qiantong.qdata.module.ds.controller.admin.api.vo.*;
import tech.qiantong.qdata.module.ds.dal.dataobject.api.DsApiDO;
import tech.qiantong.qdata.module.ds.dal.dataobject.api.ExecuteConfig;
import tech.qiantong.qdata.module.ds.dal.dataobject.api.SqlParseDto;
import tech.qiantong.qdata.module.ds.dal.dataobject.apiLog.DsApiLogDO;
import tech.qiantong.qdata.module.ds.dal.dataobject.dto.ReqParam;
import tech.qiantong.qdata.module.ds.dal.dataobject.dto.ResParam;
import tech.qiantong.qdata.module.ds.dal.mapper.api.DsApiMapper;
import tech.qiantong.qdata.module.ds.service.api.IDsApiService;
import tech.qiantong.qdata.module.ds.utils.JsonUtil;
import tech.qiantong.qdata.module.ds.utils.SqlBuilderUtil;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * API service service implementation
 *
 * @author lhs
 * @date 2025-02-12
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DsApiServiceImpl extends ServiceImpl<DsApiMapper, DsApiDO> implements IDsApiService, DsApiService {
    @Resource
    private DsApiMapper dsApiMapper;

    @Resource
    private IDaDatasourceApiService iDaDatasourceApiService;

    @Autowired
    private DataSourceFactory dataSourceFactory;

    @Resource
    private AsyncTask asyncTask;

    @Resource
    private IDaApiOutService iDaApiOutService;
    @Resource
    private IDaAssetGisOutService iDaAssetGisOutService;

    @Override
    public void releaseDataApi(String id, Long updateId, String updateBy) {
        // Get detailed information.
        DsApiDO dataApiEntity = dsApiMapper.selectById(id);
        DsApiLogDO apiLogEntity = null;
        try {
            invokeReleaseOrCancelApi(id, "1");

            LambdaUpdateWrapper<DsApiDO> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(DsApiDO::getStatus, DataConstant.EnableState.ENABLE.getKey());
            updateWrapper.set(DsApiDO::getUpdateBy, updateBy);
            updateWrapper.set(DsApiDO::getUpdateTime, LocalDateTime.now());
            updateWrapper.eq(DsApiDO::getId, id);
            dsApiMapper.update(null, updateWrapper);

            // Build the information.
            apiLogEntity = packApiLogEntity(
                    dataApiEntity, updateId, updateBy, id, 1, "", "1", 5);
        } catch (Exception e) {
            // Build the information.
            apiLogEntity = packApiLogEntity(
                    dataApiEntity, updateId, updateBy, id, 0, e.getMessage().toString(), "0", 5);
        } finally {
            // Build the information and persist the log asynchronously.
            // asyncTask.doTask(apiLogEntity);
        }

    }

    private void invokeReleaseOrCancelApi(String id, String type) {
        Map<String, Object> map = new HashMap<>(2);
        map.put("id", id);
        map.put("type", type);
        asyncTask.releaseOrCancelDataApi(map);
    }

    @Override
    public void cancelDataApi(String id, Long updateId, String updateBy) {
        // Get detailed information.
        DsApiDO dataApiEntity = dsApiMapper.selectById(id);
        DsApiLogDO apiLogEntity = null;
        try {
            invokeReleaseOrCancelApi(id, "2");

            LambdaUpdateWrapper<DsApiDO> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(DsApiDO::getStatus, DataConstant.EnableState.DISABLE.getKey());
            updateWrapper.set(DsApiDO::getUpdateBy, updateBy);
            updateWrapper.set(DsApiDO::getUpdateTime, LocalDateTime.now());
            updateWrapper.eq(DsApiDO::getId, id);
            dsApiMapper.update(null, updateWrapper);

            // Build the information.
            apiLogEntity = packApiLogEntity(
                    dataApiEntity, updateId, updateBy, id, 1, "", "1", 6);
        } catch (Exception e) {
            // Build the information.
            apiLogEntity = packApiLogEntity(
                    dataApiEntity, updateId, updateBy, id, 0, e.getMessage().toString(), "0", 6);
        } finally {
            // Build the information and persist the log asynchronously.
            // asyncTask.doTask(apiLogEntity);
        }

    }

    @Override
    public DsApiDO repeatFlag(JSONObject jsonObject) {
        LambdaQueryWrapperX<DsApiDO> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX.eqIfPresent(DsApiDO::getName, jsonObject.getString("name"))
                .eqIfPresent(DsApiDO::getApiVersion, jsonObject.getString("apiVersion"))
                .eqIfPresent(DsApiDO::getApiUrl, jsonObject.getString("apiUrl"))
                .neIfPresent(DsApiDO::getId, jsonObject.getString("id"));
        DsApiDO dsApiDO = dsApiMapper.selectOne(queryWrapperX);
        return dsApiDO;
    }

    @Override
    public void queryServiceForwarding(HttpServletResponse response, DsApiReqVO dsApiReqVO) {
        Map<String, Object> result = JsonUtil.buildRequestObject(BeanUtils.toBean(dsApiReqVO, DsApiDO.class),
                dsApiReqVO.getQueryParams());
        String transmitType = dsApiReqVO.getTransmitType();
        if (org.apache.commons.lang3.StringUtils.equals("1", transmitType)) {
            iDaApiOutService.executeServiceForwarding(response, JSONUtils.convertToLong(dsApiReqVO.getApiId()), result);
        } else if (org.apache.commons.lang3.StringUtils.equals("2", transmitType)) {
            iDaAssetGisOutService.executeServiceForwarding(response, JSONUtils.convertToLong(dsApiReqVO.getApiId()),
                    result);
        } else {
            return;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult updateDataApi(DsApiDO dataApi) {
        String apiServiceType = dataApi.getApiServiceType();
        if (StringUtils.equals("3", apiServiceType)) {
            dataApiDaoUpdateById(dataApi);
            return AjaxResult.success();
        }
        DsApiDO apiDO = shareCode(dataApi);
        dataApiDaoUpdateById(apiDO);
        return AjaxResult.success();
    }

    /**
     * Saves the API.
     *
     * @param dataApi
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult saveDataApi(DsApiDO dataApi) {
        String apiServiceType = dataApi.getApiServiceType();
        if (StringUtils.equals("3", apiServiceType)) {
            dataApiDaoInsert(dataApi);
            return AjaxResult.success();
        }
        DsApiDO apiDO = shareCode(dataApi);
        dataApiDaoInsert(apiDO);
        return AjaxResult.success();
    }

    /**
     * Tests call parameters.
     *
     * @param dataApi
     * @return
     */
    @Override
    public Object serviceTesting(DsApiDO dataApi) {
        DsApiDO dataApiEntity = shareCode(dataApi);
        List<ResParam> resParamsList = dataApiEntity.getResParamsList();
        Map<String, Object> params = dataApi.getParams();

        // Result type (1: paginated, 2: list, 3: detail) - deprecated
        // Result type (1: detail, 2: list, 3: paginated)
        String resDataType = dataApiEntity.getResDataType();
        DaDatasourceRespDTO dataSource = iDaDatasourceApiService
                .getDatasourceById(Long.valueOf(dataApiEntity.getExecuteConfig().getSourceId()));

        DbQueryProperty dbQueryProperty = new DbQueryProperty(
                dataSource.getDatasourceType(),
                dataSource.getIp(),
                dataSource.getPort(),
                dataSource.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        // Parameter

        Integer pageNum = Integer.parseInt(MapUtils.getString(params, "pageNum", "1"));
        Integer pageSize = Integer.parseInt(MapUtils.getString(params, "pageSize", "20"));
        PageUtil pageUtil = new PageUtil(pageNum, pageSize);
        Integer offset = pageUtil.getOffset();
        SqlBuilderUtil.SqlFilterResult sqlFilterResult;
        try {
            sqlFilterResult = SqlBuilderUtil.getInstance().applyFilters(dataApiEntity.getExecuteConfig().getSqlText(),
                    params);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new ServiceException("ds.error.api.sql.build", "API call: failed to build dynamic SQL");
        }
        Map<String, Object> acceptedFilters = sqlFilterResult.getAcceptedFilters();

        Object result = null;
        try {
            // Integer cacheSwitch = Integer.parseInt(dataApiEntity.getCacheSwitch());
            Integer cacheSwitch = 1;
            switch (resDataType) {
                case "3":
                    tech.qiantong.qdata.common.database.core.PageResult<Map<String, Object>> pageResult = dbQuery
                            .queryByPage(sqlFilterResult.getSql(), acceptedFilters, offset, pageSize, cacheSwitch);
                    List<Map<String, Object>> data = pageResult.getData();
                    List<Map<String, Object>> list = this.encryptQueryResultList(data,
                            String.valueOf(dataApiEntity.getId()));
                    this.dateToStr(resParamsList, list);

                    pageResult.setPageNum(pageNum).setPageSize(pageSize).setData(list);
                    result = pageResult;
                    break;
                case "2":
                    List<Map<String, Object>> listResult = dbQuery.queryList(sqlFilterResult.getSql(), acceptedFilters,
                            cacheSwitch);
                    this.dateToStr(resParamsList, listResult);
                    result = this.encryptQueryResultList(listResult, String.valueOf(dataApiEntity.getId()));
                    break;
                case "1":
                    Map<String, Object> mapResult = dbQuery.queryOne(sqlFilterResult.getSql(), acceptedFilters,
                            cacheSwitch);
                    this.dateToStr(resParamsList, mapResult);
                    result = encryptQueryResultMap(mapResult, String.valueOf(dataApiEntity.getId()));
                    break;
            }
        } catch (Exception e) {
            throw new ServiceException("ds.error.api.query.rs", "API call: failed to query result set");
        } finally {
            dbQuery.close();
        }

        return JSON.parse(JSON.toJSONString(result, new ValueFilter() {
            @Override
            public Object process(Object o, String s, Object o1) {
                if (o1 instanceof Long) {
                    return String.valueOf(o1);
                }
                return o1;
            }
        }), Feature.OrderedField);
    }

    /**
     * Converts a time value to a string.
     *
     * @param resParamsList
     * @param data
     */
    void dateToStr(List<ResParam> resParamsList, Object data) {
        try {
            if (data instanceof List) {
                List<Map<String, Object>> list = (List<Map<String, Object>>) data;
                list.forEach(map -> {
                    this.dateToStr(resParamsList, map);
                });
            } else {
                Map<String, Object> map = (Map<String, Object>) data;
                this.dateToStr(resParamsList, map);
            }
        } catch (Exception e) {
            log.error("Failed to convert time to string", e);
        }
    }

    /**
     * Converts a time value to a string.
     *
     * @param resParamsList
     * @param data
     */
    void dateToStr(List<ResParam> resParamsList, Map<String, Object> data) {
        try {
            resParamsList.forEach(resParam -> {
                if (tech.qiantong.qdata.common.utils.StringUtils.isNotEmpty(resParam.getDataType()) && resParam.getDataType().equals("4") && data.get(resParam.getFieldName()) instanceof Date) {
                    data.put(resParam.getFieldName(), DateUtil.format((Date) data.get(resParam.getFieldName()), tech.qiantong.qdata.common.utils.StringUtils.isNotEmpty(resParam.getDateFormat()) ? resParam.getDateFormat() : "yyyy-MM-dd HH:mm:ss"));
                }
            });
        } catch (Exception e) {
            log.error("Failed to convert time to string", e);
        }
    }

    /**
     * Parses SQL.
     *
     * @param sqlParseDto
     * @return
     */
    @Override
    public SqlParseVo sqlParse(SqlParseDto sqlParseDto) {

        String sourceId = sqlParseDto.getSourceId();
        String sql = sqlParseDto.getSqlText();
        sql = sql.replace(SqlBuilderUtil.getInstance().MARK_KEY_START, "");
        sql = sql.replace(SqlBuilderUtil.getInstance().MARK_KEY_END, "");
        DaDatasourceRespDTO datasourceById = iDaDatasourceApiService.getDatasourceById(Long.valueOf(sourceId));
        String dbType = datasourceById.getDatasourceType();
        boolean sqlServer = DbType.SQL_SERVER.getDb().equals(dbType) || DbType.SQL_SERVER2008.getDb().equals(dbType);
        Statement stmt;
        try {
            stmt = sqlServer ? CCJSqlParserUtil.parse(sql, parser -> parser.withSquareBracketQuotation(true))
                    : CCJSqlParserUtil.parse(sql);
        } catch (JSQLParserException e) {
            throw new ServiceException("ds.error.sql.parse", "SQL syntax error, parsing failed");
        }
        DbQueryProperty dbQueryProperty = new DbQueryProperty(
                dbType,
                datasourceById.getIp(),
                datasourceById.getPort(),
                datasourceById.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        // Maintain metadata cache data.
        TablesNamesFinder tablesNamesFinder = new TablesNamesFinder();
        List<String> tables = tablesNamesFinder.getTableList(stmt);
        // Query fields.
        final List<Map<String, String>> cols = new ArrayList<>();
        // Query parameters.
        final List<String> vars = new ArrayList<>();
        // Disable single-table parsing because multi-table parsing also supports single-table queries.
        multipleSqlParse(stmt, cols, vars, dbQuery);
        SqlParseVo sqlParseVo = new SqlParseVo();
        List<ReqParam> reqParams = vars.stream().map(s -> {
            ReqParam reqParam = new ReqParam();
            reqParam.setParamName(s);
            reqParam.setNullable(DataConstant.TrueOrFalse.FALSE.getKey());
            return reqParam;
        }).collect(Collectors.toList());

        sqlParseVo.setReqParams(reqParams);
        List<ResParam> resParams = new ArrayList<>();

        if (datasourceById != null) {
            Map<String, List<Map<String, String>>> map = cols.stream()
                    .collect(Collectors.groupingBy(e -> e.get("tableName").toString()));
            for (Map.Entry<String, List<Map<String, String>>> entry : map.entrySet()) {
                String entryKey = entry.getKey();
                List<Map<String, String>> entryValue = entry.getValue();
                String arr[] = entryKey.split("\\.");
                String tableName;
                String dbName;
                if (arr.length > 1) {
                    tableName = arr[1];
                    dbName = arr[0];
                } else {
                    tableName = arr[0];
                    dbName = null;
                }
                List<DbColumn> columns;
                if (org.apache.commons.lang3.StringUtils.isBlank(dbName)) {
                    columns = dbQuery.getTableColumns(dbQueryProperty, tableName);
                } else {
                    columns = dbQuery.getTableColumns(dbName, tableName);
                }
                Map<String, DbColumn> columnMap = columns.stream()
                        .collect(Collectors.toMap(k -> org.apache.commons.lang3.StringUtils
                                .replace(k.getColName(), "_", "").toUpperCase(Locale.ROOT), e -> e));
                entryValue.stream().forEach(m -> {
                    String columnName = m.get("columnName");
                    String columnAliasName = m.get("columnAliasName");
                    DbColumn dbColumn = columnMap.get(
                            org.apache.commons.lang3.StringUtils.replace(columnName, "_", "").toUpperCase(Locale.ROOT));
                    if (dbColumn != null) {
                        ResParam resParam = new ResParam();
                        resParam.setFieldName(
                                StrUtil.isNotBlank(columnAliasName) ? columnAliasName : dbColumn.getColName());
                        resParam.setFieldComment(
                                StrUtil.isNotBlank(dbColumn.getColComment()) ? dbColumn.getColComment() : "");
                        resParam.setDataType(StrUtil.isNotBlank(dbColumn.getDataType()) ? dbColumn.getDataType() : "");
                        resParam.setFieldAliasName(StrUtil.isNotBlank(columnAliasName) ? columnAliasName : "");
                        resParams.add(resParam);
                    }
                });
            }
        }
        sqlParseVo.setResParams(resParams);
        dbQuery.close();
        return sqlParseVo;
    }

    /**
     * Consolidates update handling.
     *
     * @param dataApi
     */
    private void dataApiDaoUpdateById(DsApiDO dataApi) {
        DsApiLogDO apiLogEntity = null;
        try {
            baseMapper.updateById(dataApi);
            // Build the information.
            apiLogEntity = packApiLogEntity(
                    dataApi, dataApi.getUpdatorId(), dataApi.getUpdateBy(), dataApi.toString(), 1, "", "1", 3);
            if (StringUtils.equals("1",dataApi.getStatus())) {
                invokeReleaseOrCancelApi(String.valueOf(dataApi.getId()), "1");
            } else {
                invokeReleaseOrCancelApi(String.valueOf(dataApi.getId()), "2");
            }
        } catch (Exception e) {
            // Build the information.
            apiLogEntity = packApiLogEntity(
                    dataApi, dataApi.getUpdatorId(), dataApi.getUpdateBy(), dataApi.toString(), 0,
                    e.getMessage().toString(), "0", 3);
            throw new ServiceException("ds.error.update.fail", "Update failed!");
        } finally {
            // Build the information and persist the log asynchronously.
            // asyncTask.doTask(apiLogEntity);
        }
    }

    /**
     * Consolidates creation handling.
     */
    private void dataApiDaoInsert(DsApiDO dataApi) {
        DsApiLogDO apiLogEntity = null;
        try {
            baseMapper.insert(dataApi);
            // Build the information.
            apiLogEntity = packApiLogEntity(
                    dataApi, dataApi.getCreatorId(), dataApi.getCreateBy(), dataApi.toString(), 1, "", "1", 2);
            if (StringUtils.equals("1",dataApi.getStatus())) {
                invokeReleaseOrCancelApi(String.valueOf(dataApi.getId()), "1");
            }
        } catch (Exception e) {
            dataApi.setId(0L);
            // Build the information.
            apiLogEntity = packApiLogEntity(
                    dataApi, dataApi.getCreatorId(), dataApi.getCreateBy(), dataApi.toString(), 0,
                    e.getMessage().toString(), "0", 2);
            throw new ServiceException("ds.error.create.fail", "Create failed!");
        } finally {
            // Build the information and persist the log asynchronously.
            // asyncTask.doTask(apiLogEntity);
        }
    }

    /**
     * Builds an ApiLogEntity.
     *
     * @return
     */
    private static DsApiLogDO packApiLogEntity(DsApiDO dataApiEntity, Long callerId, String callerBy,
                                               String callerParams,
                                               Integer callerSize, String msg, String status, Integer serviceType) {
        DsApiLogDO apiLogEntity = new DsApiLogDO();
        // id
        apiLogEntity.setApiId(dataApiEntity.getId());
        // Name.
        apiLogEntity.setApiName(dataApiEntity.getName());
        // Username.
        apiLogEntity.setCallerId(String.valueOf(callerId));
        // User ID.
        apiLogEntity.setCallerBy(callerBy);
        // Called URL.
        apiLogEntity.setCallerUrl(dataApiEntity.getApiUrl());
        // Call parameters
        apiLogEntity.setCallerParams(callerParams);
        // Called record count
        apiLogEntity.setCallerSize(callerSize);
        // Information.
        apiLogEntity.setMsg(msg);
        // Status (0: failed, 1: successful)
        apiLogEntity.setStatus(Integer.valueOf(status));
        // Trigger time.
        apiLogEntity.setCallerStartDate(LocalDateTime.now());
        apiLogEntity.setCallerIp("");
        // Service type (1: request, 2: create, 3: update, 4: delete, 5: publish, 6: unpublish, 7: view)
        return apiLogEntity;
    }

    /**
     * Desensitizes data.
     *
     * @param data
     * @param apiId
     * @return
     */
    private List<Map<String, Object>> encryptQueryResultList(List<Map<String, Object>> data, String apiId) {
        if (CollectionUtils.isEmpty(data)) {
            return data;
        }
        List<DaSensitiveLevelRespDTO> metadataDsnRuleLinkList = new ArrayList<>();
        try {
            // metadataDsnRuleLinkList =
            // metadataSourceServiceFeign.getMetadataDsnRuleLinkList(apiId);
        } catch (Exception e) {
            throw new ServiceException("ds.error.api.desensitize", "API call: failed to query desensitization rules");
        }

        if (CollectionUtils.isEmpty(metadataDsnRuleLinkList)) {
            return data;
        }
        // Desensitize the data.
        // for (Map<String, Object> datum : data) {
        // metadataDsnRuleLinkList.stream()
        // .filter(columnEntity -> datum.containsKey(columnEntity.getColumnName()))
        // .forEach(columnEntity -> {
        //
        // String columnName = columnEntity.getColumnName();
        // Object value = datum.get(columnName);
        //
        // if (value != null) {
        // MaskRuleUtil.MaskRule maskRule = MaskRuleUtil.mapToMaskRule(columnEntity);
        // Object object = MaskRuleUtil.processRule(value, maskRule);
        // datum.put(columnName, object);
        // }
        // });
        // }
        return data;
    }

    private Map<String, Object> encryptQueryResultMap(Map<String, Object> mapResult, String apiId) {
        if (MapUtils.isEmpty(mapResult)) {
            return mapResult;
        }

        List<DaSensitiveLevelRespDTO> metadataDsnRuleLinkList = new ArrayList<>();
        try {
            // metadataDsnRuleLinkList =
            // metadataSourceServiceFeign.getMetadataDsnRuleLinkList(apiId);
        } catch (Exception e) {
            throw new ServiceException("ds.error.api.desensitize", "API call: failed to query desensitization rules");
        }

        if (CollectionUtils.isEmpty(metadataDsnRuleLinkList)) {
            return mapResult;
        }

        // metadataDsnRuleLinkList.stream()
        // .filter(columnEntity -> mapResult.containsKey(columnEntity.getColumnName()))
        // .forEach(columnEntity -> {
        // String columnName = columnEntity.getColumnName();
        // Object value = mapResult.get(columnName);
        //
        // if (value != null) {
        // MaskRuleUtil.MaskRule maskRule = MaskRuleUtil.mapToMaskRule(columnEntity);
        // Object object = MaskRuleUtil.processRule(value, maskRule);
        // mapResult.put(columnName, object);
        // }
        // });

        return mapResult;
    }

    private DsApiDO shareCode(DsApiDO dataApiDto) {
        if (dataApiDto.getExecuteConfig() == null
                || org.apache.commons.lang3.StringUtils.isBlank(dataApiDto.getExecuteConfig().getApiServiceType())) {
            return dataApiDto;
        }
        String configType = dataApiDto.getExecuteConfig().getApiServiceType();
        if (ConfigType.FORM.getKey().equals(configType)) {
            try {
                dataApiDto.getExecuteConfig().setSqlText(sqlJdbcNamedParameterBuild(dataApiDto));
            } catch (JSQLParserException e) {
                throw new ServiceException("ds.error.sql.parse", "SQL syntax error, parsing failed");
            }
        } else if (ConfigType.SCRIPT.getKey().equals(configType)) {
        }
        return dataApiDto;
    }

    private String sqlJdbcNamedParameterBuild(DsApiDO dataApi) throws JSQLParserException {
        String tableName = dataApi.getExecuteConfig().getTableName();
        ExecuteConfig executeConfig = dataApi.getExecuteConfig();
        if (StringUtils.isEmpty(executeConfig.getDbType())) {
            //Get by data source ID.
            DaDatasourceRespDTO dataSource = iDaDatasourceApiService.getDatasourceById(Long.valueOf(executeConfig.getSourceId()));
            if (dataSource == null) {
                throw new ServiceException("ds.error.datasource.notfound", "Data source does not exist");
            }
            executeConfig.setDbType(dataSource.getDatasourceType());
            JSONObject dataSourceConfig = JSONObject.parseObject(dataSource.getDatasourceConfig());
            executeConfig.setDbName(dataSourceConfig.getString("dbname"));
            executeConfig.setSid(dataSourceConfig.getString("sid"));
        }
        DbType dbType = DbType.getDbType(executeConfig.getDbType());
        String dbName = executeConfig.getDbName();
        if (dbType == DbType.KINGBASE8
                || dbType == DbType.POSTGRE_SQL
                || dbType == DbType.SQL_SERVER
                || dbType == DbType.SQL_SERVER2008) {
            if (org.apache.commons.lang3.StringUtils.isNotBlank(dbName)) {
                tableName = DialectFactory.quoteNamespace(dbType, dbName) + "."
                        + DialectFactory.quoteNamespace(dbType, executeConfig.getSid()) + "." + tableName;
            }
        } else if (org.apache.commons.lang3.StringUtils.isNotBlank(dbName)) {
            tableName = DialectFactory.quoteNamespace(dbType, dbName) + "." + tableName;
        }
        Table table = new Table(tableName);
        String[] resParams = dataApi.getResParamsList().stream().map(s -> s.getFieldName()).toArray(String[]::new);
        Select select = SelectUtils.buildSelectFromTableAndExpressions(table, resParams);
        return SqlBuilderUtil.getInstance().buildHql(select.toString(), dataApi.getReqParamsList());
    }

    private void singleSqlParse(Statement stmt, List<Map<String, String>> cols, List<String> vars, String tableName,
                                DbQuery dbQuery) {
        stmt.accept(new StatementVisitorAdapter() {
            @Override
            public void visit(Select select) {
                select.getSelectBody().accept(new SelectVisitorAdapter() {
                    @Override
                    public void visit(PlainSelect plainSelect) {
                        plainSelect.getSelectItems().stream().forEach(selectItem -> {
                            selectItem.accept(new SelectItemVisitorAdapter() {
                                @Override
                                public void visit(SelectExpressionItem item) {
                                    Map<String, String> map = new HashMap<>();
                                    String columnName;
                                    SimpleNode node = item.getExpression().getASTNode();
                                    Object value = null;
                                    if (node != null) {
                                        value = node.jjtGetValue();
                                    }
                                    if (value == null) {
                                        Alias alias = item.getAlias();
                                        if (alias != null) {
                                            columnName = alias.getName();
                                        } else {
                                            columnName = String.valueOf(value);
                                            columnName = columnName.replace("'", "");
                                            columnName = columnName.replace("\"", "");
                                            columnName = columnName.replace("`", "");
                                        }
                                    } else if (value instanceof Column) {
                                        Column column = (Column) value;
                                        columnName = column.getColumnName();
                                        if (item.getAlias() != null) {
                                            map.put("columnAliasName", item.getAlias().getName());
                                        }
                                    } else if (value instanceof Function) {
                                        columnName = value.toString();
                                    } else {
                                        // Add support for select 'aaa' from table.
                                        columnName = String.valueOf(value);
                                        columnName = columnName.replace("'", "");
                                        columnName = columnName.replace("\"", "");
                                        columnName = columnName.replace("`", "");
                                    }
                                    columnName = columnName.replace("'", "");
                                    columnName = columnName.replace("\"", "");
                                    columnName = columnName.replace("`", "");
                                    map.put("tableName", tableName);
                                    map.put("columnName", columnName);
                                    cols.add(map);
                                }

                                @Override
                                public void visit(AllColumns allColumns) {
                                    List<DbColumn> columns = dbQuery.getTableColumns("", tableName);
                                    for (DbColumn column : columns) {
                                        Map<String, String> map = new HashMap<>();
                                        map.put("tableName", tableName);
                                        map.put("columnName", column.getColName());
                                        cols.add(map);
                                    }
                                }
                            });
                        });
                        Expression where = plainSelect.getWhere();
                        if (where != null) {
                            where.accept(new ExpressionVisitorAdapter() {
                                @Override
                                public void visit(JdbcNamedParameter jdbcNamedParameter) {
                                    vars.add(jdbcNamedParameter.getName());
                                }
                            });
                        }
                    }
                });
            }
        });
    }

    private void multipleSqlParse(Statement stmt, List<Map<String, String>> cols, List<String> vars, DbQuery dbQuery) {
        stmt.accept(new StatementVisitorAdapter() {
            @Override
            public void visit(Select select) {
                select.getSelectBody().accept(new SelectVisitorAdapter() {
                    @Override
                    public void visit(PlainSelect plainSelect) {
                        Map<String, String> aliasToTableMap = new HashMap<>();
                        FromItem fromItem = plainSelect.getFromItem();
                        if (fromItem instanceof Table) {
                            Table table = (Table) fromItem;
                            String tableName = table.getFullyQualifiedName();
                            if (table.getAlias() != null) {
                                aliasToTableMap.put(table.getAlias().getName(), tableName);
                            } else {
                                aliasToTableMap.put(table.getName(), tableName);
                            }
                        }

                        List<Join> joinList = plainSelect.getJoins();
                        if (joinList != null) {
                            for (Join join : joinList) {
                                FromItem joinItem = join.getRightItem();
                                if (joinItem instanceof Table) {
                                    Table table = (Table) joinItem;
                                    String tableName = table.getFullyQualifiedName();
                                    if (table.getAlias() != null) {
                                        aliasToTableMap.put(table.getAlias().getName(), tableName);
                                    } else {
                                        aliasToTableMap.put(table.getName(), tableName);
                                    }
                                }
                                if (join.getOnExpression() != null) {
                                    join.getOnExpression().accept(new ExpressionVisitorAdapter() {
                                        @Override
                                        public void visit(JdbcNamedParameter jdbcNamedParameter) {
                                            vars.add(jdbcNamedParameter.getName());
                                        }
                                    });
                                }
                            }
                        }

                        plainSelect.getSelectItems().forEach(selectItem -> {
                            selectItem.accept(new SelectItemVisitorAdapter() {
                                @Override
                                public void visit(SelectExpressionItem item) {
                                    Map<String, String> m = new HashMap<>();
                                    String columnName;
                                    String tableName = "";

                                    Expression expr = item.getExpression();
                                    if (expr instanceof Column) {
                                        Column column = (Column) expr;
                                        columnName = column.getColumnName();
                                        Table table = column.getTable();

                                        if (table != null && table.getName() != null) {
                                            // Resolve the alias to the actual table name when a table prefix is present.
                                            String tName = table.getName();
                                            tableName = aliasToTableMap.getOrDefault(tName, tName);
                                        } else if (aliasToTableMap.size() == 1) {
                                            // Use the only table for a single-table query without a table prefix.
                                            tableName = aliasToTableMap.values().iterator().next();
                                        } else {
                                            // Use unknown when the owning table cannot be determined for multi-table or no-FROM queries.
                                            tableName = "unknown";
                                        }

                                        if (item.getAlias() != null) {
                                            m.put("columnAliasName", item.getAlias().getName());
                                        }
                                    } else if (expr instanceof Function) {
                                        columnName = expr.toString();
                                        tableName = columnName;
                                    } else if (expr instanceof SubSelect) {
                                        columnName = item.getAlias() != null ? item.getAlias().getName() : "subSelect";
                                        tableName = columnName;
                                        m.put("sub", "1");
                                    } else {
                                        columnName = expr.toString().replaceAll("[\"'`]", "");
                                    }

                                    columnName = columnName.replaceAll("[\"'`]", "");
                                    m.put("tableName", tableName);
                                    m.put("columnName", columnName);
                                    cols.add(m);
                                }

                                @Override
                                public void visit(AllTableColumns allTableColumns) {
                                    String alias = allTableColumns.getTable().getName();
                                    if (!aliasToTableMap.containsKey(alias))
                                        return;

                                    String fullTableName = aliasToTableMap.get(alias);
                                    String[] parts = fullTableName.split("\\.");
                                    String dbName = parts.length > 1 ? parts[0] : null;
                                    String tableName = parts.length > 1 ? parts[1] : parts[0];

                                    List<DbColumn> columns = dbQuery.getTableColumns(dbName, tableName);
                                    for (DbColumn column : columns) {
                                        Map<String, String> map = new HashMap<>();
                                        map.put("tableName", fullTableName);
                                        map.put("columnName", column.getColName());
                                        cols.add(map);
                                    }
                                }

                                @Override
                                public void visit(AllColumns allColumns) {
                                    for (Map.Entry<String, String> entry : aliasToTableMap.entrySet()) {
                                        String alias = entry.getKey();
                                        String fullTableName = entry.getValue();
                                        String[] parts = fullTableName.split("\\.");
                                        String dbName = parts.length > 1 ? parts[0] : null;
                                        String tableName = parts.length > 1 ? parts[1] : parts[0];

                                        List<DbColumn> columns = dbQuery.getTableColumns(dbName, tableName);
                                        for (DbColumn column : columns) {
                                            Map<String, String> map = new HashMap<>();
                                            map.put("tableName", fullTableName);
                                            map.put("columnName", column.getColName());
                                            cols.add(map);
                                        }
                                    }
                                }
                            });
                        });

                        Expression where = plainSelect.getWhere();
                        if (where != null) {
                            where.accept(new ExpressionVisitorAdapter() {
                                @Override
                                public void visit(JdbcNamedParameter jdbcNamedParameter) {
                                    vars.add(jdbcNamedParameter.getName());
                                }
                            });
                        }
                    }
                });
            }
        });
    }

    /**
     * Parses subqueries.
     *
     * @param select
     * @param cols
     * @param vars
     */
    void subSelectWhere(SubSelect select, List<Map<String, String>> cols, List<String> vars) {
        select.getSelectBody().accept(new SelectVisitorAdapter() {
            @Override
            public void visit(PlainSelect plainSelect) {
                // Store the table name.
                Map<String, String> map = new HashMap<>();
                Table table = (Table) plainSelect.getFromItem();
                if (org.apache.commons.lang3.StringUtils.equals(table.getName().toUpperCase(Locale.ROOT), "DUAL")) {
                    return;
                }
                if (table.getAlias() != null) {
                    String tableName = table.getName();
                    if (org.apache.commons.lang3.StringUtils.isNotBlank(table.getSchemaName())) {
                        tableName = table.getSchemaName() + "." + tableName;
                    }
                    map.put(tableName, table.getAlias().getName());
                }
                if (plainSelect.getJoins() != null && plainSelect.getJoins().size() > 0) {
                    for (Join join : plainSelect.getJoins()) {
                        FromItem fromItem = join.getRightItem();
                        if (fromItem instanceof SubSelect) {
                            SubSelect subSelect = (SubSelect) fromItem;
                            subSelectWhere(subSelect, cols, vars);
                            continue;
                        }
                        join.getOnExpression().accept(new ExpressionVisitorAdapter() {
                            @Override
                            public void visit(JdbcNamedParameter jdbcNamedParameter) {
                                vars.add(jdbcNamedParameter.getName());
                            }
                        });
                        Table table1 = (Table) join.getRightItem();
                        if (table1.getAlias() != null) {
                            String tableName = table1.getName();
                            if (org.apache.commons.lang3.StringUtils.isNotBlank(table.getSchemaName())) {
                                tableName = table1.getSchemaName() + "." + tableName;
                            }
                            map.put(tableName, table1.getAlias().getName());
                        }
                    }
                }
                Expression where = plainSelect.getWhere();
                if (where != null) {
                    where.accept(new ExpressionVisitorAdapter() {
                        @Override
                        public void visit(JdbcNamedParameter jdbcNamedParameter) {
                            vars.add(jdbcNamedParameter.getName());
                        }
                    });
                }
            }
        });
    }

    @Override
    public PageResult<DsApiDO> getDsApiPage(DsApiPageReqVO pageReqVO) {
        return dsApiMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDsApi(DsApiSaveReqVO createReqVO) {
        DsApiDO dictType = BeanUtils.toBean(createReqVO, DsApiDO.class);
        dsApiMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDsApi(DsApiSaveReqVO updateReqVO) {
        // Perform related validation.

        // Updates an API service.
        DsApiDO updateObj = BeanUtils.toBean(updateReqVO, DsApiDO.class);
        return dsApiMapper.updateById(updateObj);
    }

    @Override
    public int removeDsApi(Collection<Long> idList) {
        // Deletes API services in batches.
        return dsApiMapper.deleteBatchIds(idList);
    }

    @Override
    public DsApiDO getDsApiById(Long id) {
        return dsApiMapper.selectById(id);
    }

    @Override
    public List<DsApiDO> getDsApiList() {
        return dsApiMapper.selectList();
    }

    @Override
    public Map<Long, DsApiDO> getDsApiMap() {
        List<DsApiDO> dsApiList = dsApiMapper.selectList();
        return dsApiList.stream()
                .collect(Collectors.toMap(
                        DsApiDO::getId,
                        dsApiDO -> dsApiDO,
                        // Preserve the existing value.
                        (existing, replacement) -> existing));
    }

    /**
     * Imports API service data.
     *
     * @param importExcelList API service data list
     * @param isUpdateSupport whether existing records should be updated
     * @param operName        Operator
     * @return the result
     */
    @Override
    public String importDsApi(List<DsApiRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("ds.error.import.empty", "Import data cannot be empty!");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DsApiRespVO respVO : importExcelList) {
            try {
                DsApiDO dsApiDO = BeanUtils.toBean(respVO, DsApiDO.class);
                Long dsApiId = respVO.getId();
                if (isUpdateSupport) {
                    if (dsApiId != null) {
                        DsApiDO existingDsApi = dsApiMapper.selectById(dsApiId);
                        if (existingDsApi != null) {
                            dsApiMapper.updateById(dsApiDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("ds.import.update.success",
                                    "Data update successful, ID {0} {1} record.", dsApiId, MessageUtils.messageWithFallback("ds.entity.api.service", "API service")));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("ds.import.update.fail",
                                    "Data update failed, ID {0} {1} record does not exist.", dsApiId, MessageUtils.messageWithFallback("ds.entity.api.service", "API service")));
                        }
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("ds.import.update.id.missing",
                                "Data update failed, record ID does not exist."));
                    }
                } else {
                    QueryWrapper<DsApiDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dsApiId);
                    DsApiDO existingDsApi = dsApiMapper.selectOne(queryWrapper);
                    if (existingDsApi == null) {
                        dsApiMapper.insert(dsApiDO);
                        successNum++;
                        successMessages.add(MessageUtils.messageWithFallback("ds.import.insert.success",
                                "Data insert successful, ID {0} {1} record.", dsApiId, MessageUtils.messageWithFallback("ds.entity.api.service", "API service")));
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("ds.import.insert.fail",
                                "Data insert failed, ID {0} {1} record already exists.", dsApiId, MessageUtils.messageWithFallback("ds.entity.api.service", "API service")));
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = MessageUtils.messageWithFallback("ds.import.error.detail",
                "Data import failed, error: {0}", e.getMessage());
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            String failureDetails = String.join("<br/>", failureMessages);
            resultMsg.append(MessageUtils.messageWithFallback("ds.import.result.fail",
                    "Import failed! {0} records have incorrect format, errors:<br/>{1}",
                    failureNum, failureDetails));
            throw new ServiceException("ds.error.import.fail", resultMsg.toString(), resultMsg.toString());
        } else {
            resultMsg.append(MessageUtils.messageWithFallback("ds.import.result.success",
                    "Congratulations! All data imported! Total: {0} records.", successNum));
        }
        return resultMsg.toString();
    }

    @Override
    public Long getCountByCatCode(String catCode) {
        return baseMapper.selectCount(Wrappers.lambdaQuery(DsApiDO.class)
                .likeRight(DsApiDO::getCatCode, catCode));
    }
}
