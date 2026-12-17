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

package tech.qiantong.qdata.module.mdm.service.model.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.DateUtils;
import tech.qiantong.qdata.common.utils.PageUtil;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dp.dal.dataobject.dataElem.DpDataElemCodeDO;
import tech.qiantong.qdata.module.dp.dal.mapper.dataElem.DpDataElemCodeMapper;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMethodReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelCatDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelMaintainRecordDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelCatMapper;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelMaintainRecordMapper;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelMapper;
import tech.qiantong.qdata.module.mdm.dal.mapper.push.MdmPushMapper;
import tech.qiantong.qdata.module.mdm.enums.MdmColumnTypeEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmDataSourceEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmModelMaintainTypeEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmModelPresetFieldEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmPkFlagEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmPresetFlagEnum;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelColumnService;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelMaintainRecordService;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelService;
import tech.qiantong.qdata.module.mdm.service.push.IMdmIncrementalPushService;
import tech.qiantong.qdata.module.mdm.utils.MdmCodeGenerator;
import tech.qiantong.qdata.module.system.service.ISysUserService;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 实体模型Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmModelServiceImpl extends ServiceImpl<MdmModelMapper, MdmModelDO> implements IMdmModelService {
    @Resource
    private MdmModelMapper mdmModelMapper;

    @Resource
    private IMdmModelColumnService mdmModelColumnService;

    @Resource
    private MdmModelCatMapper mdmModelCatMapper;

    @Resource
    private IDaDatasourceApiService ddaDatasourceApiService;

    @Resource
    private DataSourceFactory dataSourceFactory;

    @Resource
    private IMdmModelMaintainRecordService maintainRecordService;

    @Resource
    private IMdmIncrementalPushService mdmIncrementalPushService;

    @Resource
    private DpDataElemCodeMapper dpDataElemCodeMapper;

    @Resource
    private MdmModelMaintainRecordMapper mdmModelMaintainRecordMapper;

    @Resource
    private MdmPushMapper mdmPushMapper;

    @Resource
    private ISysUserService sysUserService;

    @Override
    public PageResult<MdmModelDO> getMdmModelPage(MdmModelPageReqVO pageReqVO) {
        return mdmModelMapper.selectPages(pageReqVO);
    }

    @Override
    public Long createMdmModel(MdmModelSaveReqVO createReqVO) {
        MdmModelDO dictType = BeanUtils.toBean(createReqVO, MdmModelDO.class);
        prepareModelColumns(dictType.getColumnList());
        dictType.setFieldCount((long) dictType.getColumnList().size());
        dictType.setTableComment( dictType.getName() );
        mdmModelMapper.insert(dictType);
        //判断是否有字段列表，循环字段列表，将dictType的ID和编码保存到字段中MODEL_ID和MODEL_CODE字段，将字段列表保存到数据库
        if (dictType.getColumnList() != null && !dictType.getColumnList().isEmpty()) {
          //循环字段列表，将字段中的MODEL_ID和MODEL_CODE字段设置为dictType的ID和编码
          for (MdmModelColumnDO column : dictType.getColumnList()) {
            column.setModelId(dictType.getId());
            column.setModelCode(dictType.getCode());
              //判断是否为 预制字段,并且关联元数据ID
            if("1".equals(column.getPresetFlag())&&column.getDataElemId()!=null){
                column.setDataElemFlag("1");//启用标识
            }
          }
          //将字段列表保存到数据库
          mdmModelColumnService.saveBatch(dictType.getColumnList());
        }
        return dictType.getId();
    }

    @Override
    public Long getCountByCatCode(String code) {
        return mdmModelMapper.selectCount(Wrappers.lambdaQuery(MdmModelDO.class)
                .likeRight(MdmModelDO::getCatCode, code));
    }

    @Override
    public int updateMdmModel(MdmModelSaveReqVO updateReqVO) {
        MdmModelDO updateObj = BeanUtils.toBean(updateReqVO, MdmModelDO.class);
        prepareModelColumns(updateObj.getColumnList());
        //判断是否需要删除字段
        if(updateReqVO.getColumnList()!=null && updateReqVO.getColumnList().size() >0){
            // 先通过ID删除旧的字段列表
            mdmModelColumnService.remove(Wrappers.lambdaQuery(MdmModelColumnDO.class)
                    .eq(MdmModelColumnDO::getModelId, updateReqVO.getId()));
        }
        // 更新实体模型
        //判断是否有字段列表，循环字段列表，将dictType的ID和编码保存到字段中MODEL_ID和MODEL_CODE字段，将字段列表保存到数据库
        if (updateObj.getColumnList() != null && !updateObj.getColumnList().isEmpty()) {
          //循环字段列表，将字段中的MODEL_ID和MODEL_CODE字段设置为updateObj的ID和编码
          for (MdmModelColumnDO column : updateObj.getColumnList()) {
            column.setModelId(updateObj.getId());
            column.setModelCode(updateObj.getCode());
          }
          //将字段列表保存到数据库
          mdmModelColumnService.saveBatch(updateObj.getColumnList());
        }
        return mdmModelMapper.updateById(updateObj);
    }

    private void prepareModelColumns(List<MdmModelColumnDO> columns) {
        for (MdmModelColumnDO column : CollectionUtils.emptyIfNull(columns)) {
            // 预置字段沿用模型模板配置。
            if (!MdmPresetFlagEnum.isYes(column.getPresetFlag()) && "0".equals(column.getDataElemFlag())) {
                column.setDataElemId(null);
            }
            mdmModelColumnService.validateColumnConfiguration(column);
        }
    }

    @Override
    public int removeMdmModel(Collection<Long> idList) {
        //判断是否有维护记录
        Long count = mdmModelMaintainRecordMapper.selectCount(Wrappers.lambdaQuery(MdmModelMaintainRecordDO.class)
                .in(MdmModelMaintainRecordDO::getModelId, idList));

        //判断是否有推送记录
        Long pushCount = mdmPushMapper.selectCount(Wrappers.lambdaQuery(MdmPushDO.class)
                .in(MdmPushDO::getModelId, idList));

        if(pushCount > 0){
            throw new RuntimeException("删除失败,原因:存在推送记录");
        }

        if(count > 0){
            throw new RuntimeException("删除失败,原因:存在维护记录");
        }
        // 先通过ID删除旧的字段列表
        mdmModelColumnService.remove(Wrappers.lambdaQuery(MdmModelColumnDO.class)
                .in(MdmModelColumnDO::getModelId, idList));
        // 批量删除实体模型
        return mdmModelMapper.deleteBatchIds(idList);
    }

    @Override
    public MdmModelDO getMdmModelById(Long id) {
        MdmModelDO mdmModelDO = mdmModelMapper.selectById(id);
        if (mdmModelDO == null) {
            return null;
        }
        if (mdmModelDO.getCreatorId() != null) {
            SysUser creator = sysUserService.selectUserById(mdmModelDO.getCreatorId());
            if (creator != null && "0".equals(creator.getDelFlag())) {
                mdmModelDO.setCreatePhone(StringUtils.defaultIfBlank(creator.getPhonenumber(), null));
            }
        }
        //根据MdmModelDO的catcode查询类目名称
        MdmModelCatDO mdmModelCatDO = mdmModelCatMapper.selectById(mdmModelDO.getCatId());
        if (mdmModelCatDO != null) {
            mdmModelDO.setCatName(mdmModelCatDO.getName() != null ? mdmModelCatDO.getName() : "");
        }
        if (mdmModelDO.getDatasourceId() != null) {
            DaDatasourceRespDTO datasource = ddaDatasourceApiService.getDatasourceById(mdmModelDO.getDatasourceId());
            if (datasource != null) {
                mdmModelDO.setDatasourceName(datasource.getDatasourceName());
                mdmModelDO.setDatasourceType(datasource.getDatasourceType());
                mdmModelDO.setDatasourceIp(datasource.getIp());
                mdmModelDO.setDatasourcePort(datasource.getPort());
            }
        }
        //根据ID查询字段列表
        List<MdmModelColumnDO> columnList = mdmModelColumnService.listByModelId(id);
        mdmModelDO.setColumnList(columnList);
        // 查询最近维护时间
        MdmModelMaintainRecordDO latestRecord = maintainRecordService.getOne(
                Wrappers.<MdmModelMaintainRecordDO>lambdaQuery()
                        .select(MdmModelMaintainRecordDO::getMaintainTime)
                        .eq(MdmModelMaintainRecordDO::getModelId, id)
                        .orderByDesc(MdmModelMaintainRecordDO::getMaintainTime)
                        .last("LIMIT 1"));
        if (latestRecord != null) {
            mdmModelDO.setLastMaintainTime(latestRecord.getMaintainTime());
        }
        return mdmModelDO;
    }
    @Override
    public Long createMdmMaterializedTable(MdmModelMethodReqVO mdmModelMaterialized) {
        //取出模型id
        List<Long> modelIdList = mdmModelMaterialized.getModelId();
        if (CollectionUtils.isEmpty(modelIdList)) {
            throw new RuntimeException("获取信息失败,原因:发布信息为空");
        }
        Map<Long, List<MdmModelColumnDO>> columnsByModelId = new HashMap<>();
        for (Long modelId : modelIdList) {
            List<MdmModelColumnDO> columns = checkAndGetModelColumns(modelId);
            columns.forEach(mdmModelColumnService::validateColumnConfiguration);
            columnsByModelId.put(modelId, columns);
        }
        DbQueryProperty dbQueryProperty = new DbQueryProperty(mdmModelMaterialized.getDatasourceType(), mdmModelMaterialized.getIp(), mdmModelMaterialized.getPort(), mdmModelMaterialized.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        //测试链接
        if (!dbQuery.valid()) {
            throw new RuntimeException("数据库连接失败！");
        }

        for (Long modelId : modelIdList) {
           int creatInt= this.anotherAsyncTaskSingleMdmModel(modelId, columnsByModelId.get(modelId), dbQuery, dbQueryProperty);
           if (creatInt <=0) {
               throw new RuntimeException("创建实体模型modelId="+modelId+"失败");
           }
           //发布后 更新状态和数据库名称
            MdmModelDO mdmModelDO = new MdmModelDO();
            mdmModelDO.setId( modelId );
            mdmModelDO.setStatus("3");
            mdmModelDO.setDbName(dbQueryProperty.getDbName());
            mdmModelDO.setSchemaName(dbQueryProperty.getSid());
            mdmModelDO.setDatasourceId(mdmModelMaterialized.getDatasourceId());
            mdmModelMapper.updateById(mdmModelDO);
        }
        dbQuery.close();
        return 1L;
    }

    private int anotherAsyncTaskSingleMdmModel(Long modelId, List<MdmModelColumnDO> columnList, DbQuery dbQuery, DbQueryProperty dbQueryProperty) {
        int creatInt = 0;
            // 1. 查询模型/字段，若校验不通过则抛异常
            MdmModelDO dpModelDO = checkAndGetModel(modelId);
            // 2. 转换为DB列列表
            List<DbColumn> dbColumns = this.setColumnsListFromDpModelColumns(columnList);
            String tableName = dpModelDO.getTableName();
            int tableStatus = dbQuery.generateCheckTableExistsSQL(dbQueryProperty, tableName);
            if (tableStatus >0) {
                int total = dbQuery.countNew(dpModelDO.getTableName(), dbQueryProperty, "");
                if(total>0){
                    throw new RuntimeException("当前表中存在"+total+"条数据,无法创建新表");
                }else{
                   //先删除旧表,再创建新表
                    Boolean b = dbQuery.deleteTable(dbQueryProperty, tableName);
                    if(b){
                        creatInt = dbQuery.createCollectionWithSchema(dbQueryProperty, tableName, dpModelDO.getName(), dbColumns);
                    }else{
                        throw new RuntimeException("删除表失败,无法创建新表");
                    }
                }
            }else{
                creatInt = dbQuery.createCollectionWithSchema(dbQueryProperty, tableName, dpModelDO.getName(), dbColumns);
            }

        return  creatInt;
    }

    public List<DbColumn> setColumnsListFromDpModelColumns(List<MdmModelColumnDO> columnList) {
        return columnList.stream()
                .map(dpColumn -> DbColumn.builder()
                        .colName(dpColumn.getEngName())
                        .dataType(dpColumn.getColumnType())
                        .dataLength(dpColumn.getColumnLength() != null ? dpColumn.getColumnLength().toString() : null)
                        .dataScale(dpColumn.getColumnScale() != null ? dpColumn.getColumnScale().toString() : null)
                        .colKey(MdmPkFlagEnum.isYes(dpColumn.getPkFlag()))
                        .nullable("0".equals(dpColumn.getNullableFlag()))
                        .colPosition(dpColumn.getSortOrder() == null ? 1 : dpColumn.getSortOrder().intValue())
                        .dataDefault(dpColumn.getDefaultValue())
                        .colComment(dpColumn.getCnName())  // 或者使用其它字段填充
                        .build())
                .collect(Collectors.toList());
    }


    private MdmModelDO checkAndGetModel(Long modelId) {
        MdmModelDO mdmModelDO = mdmModelMapper.selectById(modelId);
        if (mdmModelDO == null) {
            throw new RuntimeException("模型不存在, modelId=" + modelId);
        }
        return mdmModelDO;
    }

    /**
     * 查询并校验字段列表，不存在则抛异常
     */
    private List<MdmModelColumnDO> checkAndGetModelColumns(Long modelId) {
        List<MdmModelColumnDO> columnList = mdmModelColumnService.list(Wrappers.lambdaQuery(MdmModelColumnDO.class)
                .eq(MdmModelColumnDO::getModelId, modelId));
        if (CollectionUtils.isEmpty(columnList)) {
            throw new RuntimeException("模型无字段，无法建表, modelId=" + modelId);
        }
        return columnList;
    }


    //定时计算模型对应表的数量
    public void countMdmModelNum(){
        List<MdmModelDO> mdmModelList = mdmModelMapper.selectList();
        //循环每个模型通过sourceId查询数据库连接
        for (MdmModelDO mdmModelDO : mdmModelList) {
            DaDatasourceRespDTO daDatasourceDO = ddaDatasourceApiService.getDatasourceById(mdmModelDO.getDatasourceId());
            if (daDatasourceDO != null) {
                DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceDO.getDatasourceType(), daDatasourceDO.getIp(), daDatasourceDO.getPort(), daDatasourceDO.getDatasourceConfig());
                DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
                //测试链接
                if (dbQuery.valid()) {
                    int total = dbQuery.countNew(mdmModelDO.getTableName(), dbQueryProperty, "");
                    //数量变化
                    if(total != mdmModelDO.getDataCount()){
                        //只更新dataCount字段，mdmModelDO中其他字段不动
                        MdmModelDO md = new MdmModelDO();
                        md.setId(mdmModelDO.getId());
                        md.setDataCount(Long.valueOf(total));
                        mdmModelMapper.updateById(md);
                    }
                }
                dbQuery.close();
            }

        }
    }

    @Override
    public List<MdmModelDO> getMdmModelList() {
        return mdmModelMapper.selectList();
    }

    @Override
    public Map<Long, MdmModelDO> getMdmModelMap() {
        List<MdmModelDO> mdmModelList = mdmModelMapper.selectList();
        return mdmModelList.stream()
                .collect(Collectors.toMap(
                        MdmModelDO::getId,
                        mdmModelDO -> mdmModelDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入实体模型数据
     *
     * @param importExcelList 实体模型数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmModel(List<MdmModelRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmModelRespVO respVO : importExcelList) {
            try {
                MdmModelDO mdmModelDO = BeanUtils.toBean(respVO, MdmModelDO.class);
                Long mdmModelId = respVO.getId();
                if (isUpdateSupport) {
                    if (mdmModelId != null) {
                        MdmModelDO existingMdmModel = mdmModelMapper.selectById(mdmModelId);
                        if (existingMdmModel != null) {
                            mdmModelMapper.updateById(mdmModelDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmModelId + " 的实体模型记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmModelId + " 的实体模型记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmModelDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmModelId);
                    MdmModelDO existingMdmModel = mdmModelMapper.selectOne(queryWrapper);
                    if (existingMdmModel == null) {
                        mdmModelMapper.insert(mdmModelDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmModelId + " 的实体模型记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmModelId + " 的实体模型记录已存在。");
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            resultMsg.append("很抱歉，导入失败！共 ").append(failureNum).append(" 条数据格式不正确，错误如下：");
            resultMsg.append("<br/>").append(String.join("<br/>", failureMessages));
            throw new ServiceException(resultMsg.toString());
        } else {
            resultMsg.append("恭喜您，数据已全部导入成功！共 ").append(successNum).append(" 条。");
        }
        return resultMsg.toString();
    }

    @Override
    public Map<String, Object> getModelData(Long modelId, Integer pageNum, Integer pageSize, String filter, List<Map> orderBy) {
        // 1. 参数校验
        if (modelId == null) {
            throw new ServiceException("模型ID不能为空");
        }
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        // 2. 获取模型信息
        MdmModelDO model = mdmModelMapper.selectById(modelId);
        if (model == null) {
            throw new ServiceException("模型不存在，ID: " + modelId);
        }

        // 3. 获取数据源连接信息
        Long datasourceId = model.getDatasourceId();
        if (datasourceId == null) {
            throw new ServiceException("模型未配置数据源");
        }

        DaDatasourceRespDTO datasource = ddaDatasourceApiService.getDatasourceById(datasourceId);
        if (datasource == null) {
            throw new ServiceException("数据源不存在，ID: " + datasourceId);
        }

        // 4. 创建数据库查询对象
        DbQueryProperty dbQueryProperty = new DbQueryProperty(
                datasource.getDatasourceType(),
                datasource.getIp(),
                datasource.getPort(),
                datasource.getDatasourceConfig()
        );
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);

        try {
            // 5. 验证数据库连接
            if (!dbQuery.valid()) {
                throw new DataQueryException("数据库连接失败");
            }

            // 6. 检查表是否存在
            String tableName = model.getTableName();
            int existsSQL = dbQuery.generateCheckTableExistsSQL(dbQueryProperty, tableName);
            if (existsSQL == 0) {
                throw new DataQueryException("数据库中未找到该表，请确认表是否存在: " + tableName);
            }

            // 7. 获取模型的字段定义
            List<MdmModelColumnDO> modelColumns = mdmModelColumnService.listByModelId(modelId);
            if (modelColumns == null || modelColumns.isEmpty()) {
                throw new ServiceException("模型未配置字段信息");
            }

            // 8. 注入逻辑删除过滤条件：del_flag = '0'
            String delFlagFilter = MdmModelPresetFieldEnum.DEL_FLAG.getFieldName() + " = '0'";
            if (StringUtils.isEmpty(filter)) {
                filter = delFlagFilter;
            } else {
                filter = filter + " AND " + delFlagFilter;
            }

            // 9. 构建列信息（用于返回给前端）
            List<Map<String, Object>> columnTable = Lists.newArrayList();
            for (MdmModelColumnDO column : modelColumns) {
                Map<String, Object> columnMap = Maps.newHashMap();
                columnMap.put("field", column.getEngName());      // 字段英文名
                columnMap.put("en", column.getEngName());          // 英文标识
                columnMap.put("cn", column.getCnName());           // 中文名称
                columnMap.put("columnNullable", column.getNullableFlag());  // 是否可空
                columnMap.put("columnKey", column.getPkFlag());    // 是否主键
                columnTable.add(columnMap);
            }

            // 9. 从数据库中获取实际的表字段信息（用于查询）
            List<DbColumn> dbColumns = dbQuery.getTableColumns(dbQueryProperty, tableName);
            if (dbColumns == null || dbColumns.isEmpty()) {
                throw new DataQueryException("获取表字段信息失败");
            }

            // 10. 执行分页查询
            PageUtil pageUtil = new PageUtil(pageNum, pageSize);
            List<Map<String, Object>> queryList = dbQuery.queryDbColumnByList(
                    dbColumns,
                    tableName,
                    dbQueryProperty,
                    filter,
                    orderBy,
                    pageUtil.getOffset(),
                    pageSize
            );

            // 11. 查询总记录数
            int total = dbQuery.countNew(tableName, dbQueryProperty, filter);

            // 11.5 解析数据元字典标签（有dataElemId的字段，将codeValue转为codeName）
            Map<String, Map<String, String>> dictLabelMap = buildDataElemDictLabelMap(modelColumns);
            if (!dictLabelMap.isEmpty()) {
                for (Map<String, Object> row : queryList) {
                    for (Map.Entry<String, Map<String, String>> entry : dictLabelMap.entrySet()) {
                        String fieldName = entry.getKey();
                        Map<String, String> valueLabelMap = entry.getValue();
                        Object codeValue = row.get(fieldName);
                        if (codeValue != null) {
                            String label = valueLabelMap.get(String.valueOf(codeValue));
                            if (label != null) {
                                row.put(fieldName + "_dictLabel", label);
                            }
                        }
                    }
                }
            }

            // 11.6 将雪花ID转为字符串，避免前端JavaScript精度丢失
            String idFieldName = MdmModelPresetFieldEnum.ID.getFieldName();
            for (Map<String, Object> row : queryList) {
                Object idValue = row.get(idFieldName);
                if (idValue instanceof Number) {
                    row.put(idFieldName, String.valueOf(idValue));
                }
            }

            // 12. 组装返回结果
            Map<String, Object> result = Maps.newHashMap();
            result.put("columns", columnTable);    // 列定义信息
            result.put("rows", queryList);         // 数据列表
            result.put("total", total);            // 总记录数

            return result;

        } finally {
            // 13. 关闭数据库连接
            dbQuery.close();
        }
    }

    /**
     * 构建字段类型映射
     * key: 字段英文名（大写）, value: 字段类型
     */
    private Map<String, String> buildColumnTypeMap(List<MdmModelColumnDO> columns) {
        Map<String, String> map = new HashMap<>();
        for (MdmModelColumnDO col : columns) {
            if (col.getEngName() != null && col.getColumnType() != null) {
                map.put(col.getEngName(), col.getColumnType());
            }
        }
        return map;
    }

    /**
     * 根据字段类型格式化SQL值
     * 前端传递的都是字符串，需要根据字段定义的类型来决定是否加引号
     */
    private String formatSqlValue(Object value, String columnType) {
        if (value == null) {
            return "NULL";
        }
        String strValue = value.toString().trim();
        if (strValue.isEmpty()) {
            return "NULL";
        }
        // 数字类型：不加引号
        if (MdmColumnTypeEnum.isNumberType(columnType)) {
            return strValue;
        }
        // 日期类型：转换为数据库格式
        if (MdmColumnTypeEnum.isDateType(columnType)) {
            try {
                return "'" + DateUtil.parse(strValue).toString(DateUtils.YYYY_MM_DD_HH_MM_SS) + "'";
            } catch (Exception e) {
                log.warn("日期格式转换失败，使用原值: {}", strValue);
                return "'" + strValue.replace("'", "''") + "'";
            }
        }
        // 默认字符串类型：加引号，转义单引号
        return "'" + strValue.replace("'", "''") + "'";
    }

    /**
     * 构建数据元字典标签映射
     * key: 字段英文名, value: { codeValue -> codeName }
     */
    private Map<String, Map<String, String>> buildDataElemDictLabelMap(List<MdmModelColumnDO> modelColumns) {
        Map<String, Map<String, String>> result = new HashMap<>();
        // 收集有dataElemId的字段
        List<MdmModelColumnDO> dictFields = modelColumns.stream()
                .filter(col -> col.getDataElemId() != null)
                .collect(Collectors.toList());
        if (dictFields.isEmpty()) {
            return result;
        }
        // 收集所有dataElemId
        Set<Long> elemIds = dictFields.stream()
                .map(MdmModelColumnDO::getDataElemId)
                .collect(Collectors.toSet());
        // 批量查询数据元码表
        List<DpDataElemCodeDO> codeList = dpDataElemCodeMapper.selectList(
                new LambdaQueryWrapperX<DpDataElemCodeDO>()
                        .inIfPresent(DpDataElemCodeDO::getDataElemId, elemIds)
        );
        // 按dataElemId分组，构建 codeValue -> codeName 映射
        Map<String, Map<String, String>> elemCodeMap = codeList.stream()
                .collect(Collectors.groupingBy(
                        DpDataElemCodeDO::getDataElemId,
                        Collectors.toMap(DpDataElemCodeDO::getCodeValue, DpDataElemCodeDO::getCodeName, (a, b) -> a)
                ));
        // 将字段名映射到对应的字典
        for (MdmModelColumnDO col : dictFields) {
            Map<String, String> codeMap = elemCodeMap.get(String.valueOf(col.getDataElemId()));
            if (codeMap != null && !codeMap.isEmpty()) {
                result.put(col.getEngName(), codeMap);
            }
        }
        return result;
    }

    @Override
    public int addModelData(Long modelId, Map<String, Object> data, Long operatorId, String operatorName) {
        // 1. 参数校验
        if (modelId == null) {
            throw new ServiceException("模型ID不能为空");
        }
        if (data == null || data.isEmpty()) {
            throw new ServiceException("新增数据不能为空");
        }

        // 2. 获取模型信息
        MdmModelDO model = mdmModelMapper.selectById(modelId);
        if (model == null) {
            throw new ServiceException("模型不存在，ID: " + modelId);
        }

        // 3. 创建并验证数据库查询对象
        DbQuery dbQuery = createAndValidateDbQuery(model);

        try {
            // 4. 获取模型字段配置
            List<MdmModelColumnDO> columns = mdmModelColumnService.listByModelId(modelId);

            // 5. 自动生成编码字段值
            String tableName = model.getTableName();
            Map<String, Object> autoCodes = MdmCodeGenerator.generateAutoCodes(columns, dbQuery, tableName);
            data.putAll(autoCodes);

            // 7. 自动设置预制字段（创建人、创建时间等）
            setPresetFieldsForCreate(data, columns, operatorId, operatorName);

            // 8. 构建INSERT SQL并执行
            Map<String, String> columnTypeMap = buildColumnTypeMap(columns);

            validateFieldLengths(columns, data);
            validatePrimaryKeyUniqueness(columns, data, dbQuery, tableName, null, columnTypeMap);
            StringJoiner colsJoiner = new StringJoiner(",");
            StringJoiner valsJoiner = new StringJoiner(",");

            for (Map.Entry<String, Object> entry : data.entrySet()) {
                String colName = entry.getKey();
                Object value = entry.getValue();

                colsJoiner.add(quoteModelDataColumn(dbQuery, columnTypeMap, colName));
                String colType = columnTypeMap.get(colName);
                valsJoiner.add(formatSqlValue(value, colType));
            }

            String insertSql = String.format("INSERT INTO %s (%s) VALUES (%s)",
                    tableName, colsJoiner.toString(), valsJoiner.toString());

            int result = dbQuery.update(insertSql);

            // 9. 成功后记录维护日志
            if (result > 0) {
                MdmModelMaintainRecordDO record = new MdmModelMaintainRecordDO();
                record.setModelId(modelId);
                record.setModelCode(model.getCode());
                record.setMaintainType(MdmModelMaintainTypeEnum.MANUAL.getType()); // 手工维护
                record.setMaintainBy(operatorName);
                record.setMaintainTime(DateUtils.getNowDate());
                record.setDescription(String.format("新增数据 - 表名: %s, 数据: %s", tableName, data));
                record.setCreatorId(operatorId);
                record.setCreateBy(operatorName);
                record.setCreateTime(DateUtils.getNowDate());

                maintainRecordService.save(record);

                // 10. 维护事务提交后推送增量数据
                mdmIncrementalPushService.pushAfterCommit(modelId, data);

                // 11. 更新模型数据量统计
                updateModelDataCount(model, dbQuery);
            }

            return result;

        } finally {
            // 12. 关闭数据库连接
            dbQuery.close();
        }
    }

    @Override
    public int deleteModelData(Long modelId, String dataId, Long operatorId, String operatorName) {
        // 1. 参数校验
        if (modelId == null) {
            throw new ServiceException("模型ID不能为空");
        }
        if (StringUtils.isEmpty(dataId)) {
            throw new ServiceException("数据主键不能为空");
        }

        // 2. 获取模型信息
        MdmModelDO model = mdmModelMapper.selectById(modelId);
        if (model == null) {
            throw new ServiceException("模型不存在，ID: " + modelId);
        }

        // 3. 创建并验证数据库查询对象
        DbQuery dbQuery = createAndValidateDbQuery(model);

        try {
            // 4. 获取模型表和字段配置
            String tableName = model.getTableName();
            List<MdmModelColumnDO> columns = mdmModelColumnService.listByModelId(modelId);
            Map<String, String> columnTypeMap = buildColumnTypeMap(columns);

            // 5. 逻辑删除：设置 del_flag = '1'
            String idColType = columnTypeMap.get(MdmModelPresetFieldEnum.ID.getFieldName());
            String timeColType = columnTypeMap.get(MdmModelPresetFieldEnum.UPDATE_TIME.getFieldName());
            String deleteSql = String.format("UPDATE %s SET %s = '1', %s = %s, %s = %s, %s = %s WHERE %s = %s",
                    tableName,
                    MdmModelPresetFieldEnum.DEL_FLAG.getFieldName(),
                    MdmModelPresetFieldEnum.UPDATOR_ID.getFieldName(), formatSqlValue(operatorId, columnTypeMap.get(MdmModelPresetFieldEnum.UPDATOR_ID.getFieldName())),
                    MdmModelPresetFieldEnum.UPDATE_BY.getFieldName(), formatSqlValue(operatorName, columnTypeMap.get(MdmModelPresetFieldEnum.UPDATE_BY.getFieldName())),
                    MdmModelPresetFieldEnum.UPDATE_TIME.getFieldName(), formatSqlValue(DateUtils.getNowDate(), timeColType),
                    MdmModelPresetFieldEnum.ID.getFieldName(), formatSqlValue(dataId, idColType));
            int result = dbQuery.update(deleteSql);

            // 6. 成功后记录维护日志
            if (result > 0) {
                MdmModelMaintainRecordDO record = new MdmModelMaintainRecordDO();
                record.setModelId(modelId);
                record.setModelCode(model.getCode());
                record.setMaintainType(MdmModelMaintainTypeEnum.MANUAL.getType());
                record.setMaintainBy(operatorName);
                record.setMaintainTime(DateUtils.getNowDate());
                record.setDescription(String.format("删除数据 - 表名: %s, 删除主键: %s, 影响行数: %d", tableName, dataId, result));
                record.setCreatorId(operatorId);
                record.setCreateBy(operatorName);
                record.setCreateTime(DateUtils.getNowDate());

                maintainRecordService.save(record);

                String querySql = String.format("SELECT * FROM %s WHERE %s = %s",
                        tableName, MdmModelPresetFieldEnum.ID.getFieldName(), dataId);
                List<Map<String, Object>> existingRows = dbQuery.queryList(querySql);
                // 7. 维护事务提交后推送删除后的数据
                if (existingRows != null && !existingRows.isEmpty()) {
                    mdmIncrementalPushService.pushAfterCommit(modelId, existingRows.get(0));
                }

                // 更新模型数据量统计
                updateModelDataCount(model, dbQuery);
            }

            return result;

        } finally {
            dbQuery.close();
        }
    }

    @Override
    public int updateModelData(Long modelId, Map<String, Object> data, Long operatorId, String operatorName) {
        // 1. 参数校验
        if (modelId == null) {
            throw new ServiceException("模型ID不能为空");
        }
        if (data == null || data.isEmpty()) {
            throw new ServiceException("修改数据不能为空");
        }

        if (!data.containsKey(MdmModelPresetFieldEnum.ID.getFieldName())) {
            throw new ServiceException("修改数据必须包含主键" + MdmModelPresetFieldEnum.ID.getFieldName());
        }

        // 2. 获取模型信息
        MdmModelDO model = mdmModelMapper.selectById(modelId);
        if (model == null) {
            throw new ServiceException("模型不存在，ID: " + modelId);
        }

        // 3. 创建并验证数据库查询对象
        DbQuery dbQuery = createAndValidateDbQuery(model);

        try {
            // 4. 获取模型字段配置
            List<MdmModelColumnDO> columns = mdmModelColumnService.listByModelId(modelId);
            Map<String, String> columnTypeMap = buildColumnTypeMap(columns);

            // 5. 提取主键ID（预制字段，用于WHERE条件）
            Object dataId = data.remove(MdmModelPresetFieldEnum.ID.getFieldName());
            if (dataId == null) {
                throw new ServiceException("修改数据必须包含主键id");
            }

            // 6. 自动设置更新人和更新时间
            setPresetFieldsForUpdate(data, operatorId, operatorName);

            String tableName = model.getTableName();
            validateFieldLengths(columns, data);
            validatePrimaryKeyUniqueness(columns, data, dbQuery, tableName, dataId, columnTypeMap);

            // 7. 构建UPDATE SQL并执行
            StringBuilder updateSql = new StringBuilder();
            updateSql.append("UPDATE ").append(tableName).append(" SET ");

            List<String> setClauses = new ArrayList<>();
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                String colName = entry.getKey();
                Object value = entry.getValue();

                String colType = columnTypeMap.get(colName);
                String formattedValue = formatSqlValue(value, colType);
                setClauses.add(quoteModelDataColumn(dbQuery, columnTypeMap, colName) + " = " + formattedValue);
            }

            updateSql.append(String.join(", ", setClauses));
            String idColType = columnTypeMap.get(MdmModelPresetFieldEnum.ID.getFieldName());
            updateSql.append(" WHERE ").append(dbQuery.quoteIdentifier(MdmModelPresetFieldEnum.ID.getFieldName()))
                    .append(" = ").append(formatSqlValue(dataId, idColType));

            int result = dbQuery.update(updateSql.toString());

            // 6. 成功后记录维护日志
            if (result > 0) {
                MdmModelMaintainRecordDO record = new MdmModelMaintainRecordDO();
                record.setModelId(modelId);
                record.setModelCode(model.getCode());
                record.setMaintainType(MdmModelMaintainTypeEnum.MANUAL.getType()); // 手工维护
                record.setMaintainBy(operatorName);
                record.setMaintainTime(DateUtils.getNowDate());
                record.setDescription(String.format("修改数据 - 表名: %s, 主键: %s, 数据: %s", tableName, dataId, data));
                record.setCreatorId(operatorId);
                record.setCreateBy(operatorName);
                record.setCreateTime(DateUtils.getNowDate());

                maintainRecordService.save(record);

                // 维护事务提交后推送修改后的完整数据
                String querySql = String.format("SELECT * FROM %s WHERE %s = %s",
                        tableName, MdmModelPresetFieldEnum.ID.getFieldName(), dataId);
                List<Map<String, Object>> updatedRows = dbQuery.queryList(querySql);
                if (updatedRows != null && !updatedRows.isEmpty()) {
                    mdmIncrementalPushService.pushAfterCommit(modelId, updatedRows.get(0));
                }

                // 更新模型数据量统计
                updateModelDataCount(model, dbQuery);
            }

            return result;

        } finally {
            dbQuery.close();
        }
    }

    @Override
    public int updateModelDataStatus(Long modelId, String dataId, String status, Long operatorId, String operatorName) {
        // 1. 参数校验
        if (modelId == null) {
            throw new ServiceException("模型ID不能为空");
        }
        if (StringUtils.isEmpty(dataId)) {
            throw new ServiceException("数据主键不能为空");
        }
        if (StringUtils.isEmpty(status)) {
            throw new ServiceException("状态不能为空");
        }

        // 2. 获取模型信息
        MdmModelDO model = mdmModelMapper.selectById(modelId);
        if (model == null) {
            throw new ServiceException("模型不存在，ID: " + modelId);
        }

        // 3. 创建并验证数据库查询对象
        DbQuery dbQuery = createAndValidateDbQuery(model);

        try {
            // 4. 构建UPDATE SQL
            String tableName = model.getTableName();
            List<MdmModelColumnDO> columns = mdmModelColumnService.listByModelId(modelId);
            Map<String, String> columnTypeMap = buildColumnTypeMap(columns);
            String idColType = columnTypeMap.get(MdmModelPresetFieldEnum.ID.getFieldName());
            String updateSql = String.format("UPDATE %s SET %s = '%s', %s = %s, %s = %s, %s = '%s' WHERE %s = %s",
                    tableName,
                    MdmModelPresetFieldEnum.STATUS.getFieldName(),
                    status.replace("'", "''"),
                    MdmModelPresetFieldEnum.UPDATOR_ID.getFieldName(), formatSqlValue(operatorId, columnTypeMap.get(MdmModelPresetFieldEnum.UPDATOR_ID.getFieldName())),
                    MdmModelPresetFieldEnum.UPDATE_BY.getFieldName(), formatSqlValue(operatorName, columnTypeMap.get(MdmModelPresetFieldEnum.UPDATE_BY.getFieldName())),
                    MdmModelPresetFieldEnum.UPDATE_TIME.getFieldName(), DateUtils.getTime(),
                    MdmModelPresetFieldEnum.ID.getFieldName(), formatSqlValue(dataId, idColType));

            int result = dbQuery.update(updateSql);

            // 5. 成功后记录维护日志
            if (result > 0) {
                MdmModelMaintainRecordDO record = new MdmModelMaintainRecordDO();
                record.setModelId(modelId);
                record.setModelCode(model.getCode());
                record.setMaintainType(MdmModelMaintainTypeEnum.MANUAL.getType());
                record.setMaintainBy(operatorName);
                record.setMaintainTime(DateUtils.getNowDate());
                String statusName = "1".equals(status) ? "启用" : "停用";
                record.setDescription(String.format("%s数据 - 表名: %s, 主键: %s", statusName, tableName, dataId));
                record.setCreatorId(operatorId);
                record.setCreateBy(operatorName);
                record.setCreateTime(DateUtils.getNowDate());

                maintainRecordService.save(record);

                // 维护事务提交后推送状态变更后的完整数据
                String querySql = String.format("SELECT * FROM %s WHERE %s = %s",
                        tableName, MdmModelPresetFieldEnum.ID.getFieldName(), dataId);
                List<Map<String, Object>> updatedRows = dbQuery.queryList(querySql);
                if (updatedRows != null && !updatedRows.isEmpty()) {
                    mdmIncrementalPushService.pushAfterCommit(modelId, updatedRows.get(0));
                }
            }

            return result;

        } finally {
            dbQuery.close();
        }
    }

    @Override
    public Map<String, Object> generateAutoCodes(Long modelId) {
        if (modelId == null) {
            throw new ServiceException("模型ID不能为空");
        }

        MdmModelDO model = mdmModelMapper.selectById(modelId);
        if (model == null) {
            throw new ServiceException("模型不存在，ID: " + modelId);
        }

        DbQuery dbQuery = createAndValidateDbQuery(model);
        try {
            List<MdmModelColumnDO> columns = mdmModelColumnService.listByModelId(modelId);
            String tableName = model.getTableName();
            return MdmCodeGenerator.generateAutoCodes(columns, dbQuery, tableName);
        } finally {
            dbQuery.close();
        }
    }

    /**
     * 为新增操作自动设置预制字段
     * 包括创建信息及模型配置的更新时间
     *
     * @param data         数据Map
     * @param columns      模型字段配置
     * @param operatorId   操作人ID
     * @param operatorName 操作人姓名
     */
    private void setPresetFieldsForCreate(Map<String, Object> data, List<MdmModelColumnDO> columns,
                                          Long operatorId, String operatorName) {
        Date now = DateUtils.getNowDate();
        // 主键ID使用雪花算法生成
        if (!data.containsKey(MdmModelPresetFieldEnum.ID.getFieldName())) {
            data.put(MdmModelPresetFieldEnum.ID.getFieldName(), IdUtil.getSnowflakeNextId());
        }
        // 只在字段不存在时设置，允许用户显式指定
        if (!data.containsKey(MdmModelPresetFieldEnum.CREATOR_ID.getFieldName())) {
            data.put(MdmModelPresetFieldEnum.CREATOR_ID.getFieldName(), operatorId);
        }
        if (!data.containsKey(MdmModelPresetFieldEnum.CREATE_BY.getFieldName())) {
            data.put(MdmModelPresetFieldEnum.CREATE_BY.getFieldName(), operatorName);
        }
        if (!data.containsKey(MdmModelPresetFieldEnum.CREATE_TIME.getFieldName())) {
            data.put(MdmModelPresetFieldEnum.CREATE_TIME.getFieldName(), now);
        }
        columns.stream()
                .map(MdmModelColumnDO::getEngName)
                .filter(MdmModelPresetFieldEnum.UPDATE_TIME.getFieldName()::equalsIgnoreCase)
                .findFirst()
                .ifPresent(fieldName -> data.putIfAbsent(fieldName, now));
        if (!data.containsKey(MdmModelPresetFieldEnum.STATUS.getFieldName())) {
            data.put(MdmModelPresetFieldEnum.STATUS.getFieldName(), "0");
        }
        if (!data.containsKey(MdmModelPresetFieldEnum.DATA_SOURCE.getFieldName())) {
            data.put(MdmModelPresetFieldEnum.DATA_SOURCE.getFieldName(), MdmDataSourceEnum.MANUAL.getValue());
        }
    }

    /**
     * 校验主键字段唯一性（排除MDM_ID系统主键）
     *
     * @param columns    字段配置
     * @param data       要保存的数据
     * @param dbQuery    数据库查询对象
     * @param tableName     表名
     * @param excludeId     排除的记录ID（修改时排除自身），新增传null
     * @param columnTypeMap 字段类型映射
     */
    private void validatePrimaryKeyUniqueness(List<MdmModelColumnDO> columns,
                                               Map<String, Object> data,
                                               DbQuery dbQuery,
                                               String tableName,
                                               Object excludeId,
                                               Map<String, String> columnTypeMap) {
        // 筛选出主键字段（排除系统主键MDM_ID）
        List<MdmModelColumnDO> pkColumns = columns.stream()
                .filter(col -> MdmPkFlagEnum.isYes(col.getPkFlag()))
                .filter(col -> !MdmModelPresetFieldEnum.ID.getFieldName().equals(col.getEngName()))
                .collect(Collectors.toList());

        if (pkColumns.isEmpty()) {
            return;
        }

        // 联合主键：所有PK字段组合在一起判断唯一性
        StringBuilder whereClause = new StringBuilder();
        List<String> pkFieldNames = new ArrayList<>();
        for (MdmModelColumnDO pkCol : pkColumns) {
            Object value = data.get(pkCol.getEngName());
            if (value == null || value.toString().trim().isEmpty()) {
                return; // 主键字段有空值，跳过校验
            }
            if (whereClause.length() > 0) {
                whereClause.append(" AND ");
            }
            String colType = columnTypeMap.get(pkCol.getEngName());
            whereClause.append(String.format("%s = %s",
                    dbQuery.quoteIdentifier(pkCol.getEngName()), formatSqlValue(value, colType)));
            pkFieldNames.add(pkCol.getCnName() != null ? pkCol.getCnName() : pkCol.getEngName());
        }

        if (excludeId != null) {
            String idColType = columnTypeMap.get(MdmModelPresetFieldEnum.ID.getFieldName());
            whereClause.append(String.format(" AND %s != %s",
                    dbQuery.quoteIdentifier(MdmModelPresetFieldEnum.ID.getFieldName()), formatSqlValue(excludeId, idColType)));
        }

        String sql = String.format("SELECT COUNT(*) AS cnt FROM %s WHERE %s", tableName, whereClause);
        List<Map<String, Object>> result = dbQuery.queryList(sql);
        if (result != null && !result.isEmpty()) {
            Object cnt = result.get(0).get("cnt");
            long count = cnt instanceof Number ? ((Number) cnt).longValue() : 0;
            if (count > 0) {
                String fieldNames = String.join(", ", pkFieldNames);
                throw new ServiceException(String.format("主键字段[%s]的组合值已存在，不允许重复", fieldNames));
            }
        }
    }

    private String quoteModelDataColumn(DbQuery dbQuery, Map<String, String> columnTypes, String columnName) {
        if (!columnTypes.containsKey(columnName) && !MdmModelPresetFieldEnum.getAllPresetFieldNames().contains(columnName)) {
            throw new ServiceException("模型中不存在字段[" + columnName + "]");
        }
        return dbQuery.quoteIdentifier(columnName);
    }

    /**
     * 校验字段值长度是否超过字段定义长度
     *
     * @param columns 字段配置列表
     * @param data    要保存的数据
     */
    private void validateFieldLengths(List<MdmModelColumnDO> columns, Map<String, Object> data) {
        for (MdmModelColumnDO col : columns) {
            // 跳过预置字段，预置字段columnLength为0
            if (MdmPresetFlagEnum.isYes(col.getPresetFlag())) {
                continue;
            }
            Object value = data.get(col.getEngName());
            if (value == null || col.getColumnLength() == null) {
                continue;
            }
            String strValue = value.toString();
            if (strValue.length() > col.getColumnLength().intValue()) {
                String fieldName = col.getCnName() != null ? col.getCnName() : col.getEngName();
                throw new ServiceException(String.format("字段[%s]的值长度为%d，超过最大允许长度%d",
                        fieldName, strValue.length(), col.getColumnLength().intValue()));
            }
        }
    }

    /**
     * 为修改操作自动设置更新人和更新时间
     *
     * @param data         数据Map
     * @param operatorId   操作人ID
     * @param operatorName 操作人姓名
     */
    private void setPresetFieldsForUpdate(Map<String, Object> data, Long operatorId, String operatorName) {
        // 强制覆盖，确保记录最新的修改信息
        data.put(MdmModelPresetFieldEnum.UPDATOR_ID.getFieldName(), operatorId);
        data.put(MdmModelPresetFieldEnum.UPDATE_BY.getFieldName(), operatorName);
        data.put(MdmModelPresetFieldEnum.UPDATE_TIME.getFieldName(), DateUtils.getNowDate());
    }

    /**
     * 更新模型的数据量统计
     */
    private void updateModelDataCount(MdmModelDO model, DbQuery dbQuery) {
        try {
            String tableName = model.getTableName();
            String countSql = String.format("SELECT COUNT(*) AS cnt FROM %s WHERE %s = '0'",
                    tableName, MdmModelPresetFieldEnum.DEL_FLAG.getFieldName());
            List<Map<String, Object>> result = dbQuery.queryList(countSql);
            long count = 0;
            if (result != null && !result.isEmpty()) {
                Object cnt = result.get(0).get("cnt");
                if (cnt instanceof Number) {
                    count = ((Number) cnt).longValue();
                }
            }
            model.setDataCount(count);
            mdmModelMapper.updateById(model);
        } catch (Exception e) {
            log.warn("更新模型数据量统计失败, modelId={}: {}", model.getId(), e.getMessage());
        }
    }

    /**
     * 创建并验证数据库查询对象
     *
     * @param model 模型信息
     * @return 已验证的数据库查询对象
     */
    private DbQuery createAndValidateDbQuery(MdmModelDO model) {
        // 1. 获取数据源连接信息
        Long datasourceId = model.getDatasourceId();
        if (datasourceId == null) {
            throw new ServiceException("模型未配置数据源");
        }

        DaDatasourceRespDTO datasource = ddaDatasourceApiService.getDatasourceById(datasourceId);
        if (datasource == null) {
            throw new ServiceException("数据源不存在，ID: " + datasourceId);
        }

        // 2. 创建数据库查询对象
        DbQueryProperty dbQueryProperty = new DbQueryProperty(
                datasource.getDatasourceType(),
                datasource.getIp(),
                datasource.getPort(),
                datasource.getDatasourceConfig()
        );
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);

        // 3. 验证数据库连接
        if (!dbQuery.valid()) {
            throw new DataQueryException("数据库连接失败");
        }

        // 4. 检查表是否存在
        String tableName = model.getTableName();
        int existsSQL = dbQuery.generateCheckTableExistsSQL(dbQueryProperty, tableName);
        if (existsSQL == 0) {
            throw new DataQueryException("数据库中未找到该表，请确认表是否存在: " + tableName);
        }

        return dbQuery;
    }

}
