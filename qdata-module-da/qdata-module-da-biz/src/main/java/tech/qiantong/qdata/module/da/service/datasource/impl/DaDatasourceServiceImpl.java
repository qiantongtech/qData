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

package tech.qiantong.qdata.module.da.service.datasource.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.serializer.ValueFilter;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.*;
import tech.qiantong.qdata.common.database.dialect.TDengineDialect;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.AesEncryptUtil;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.DateUtils;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectReqDTO;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectRespDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceReqDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaSyncTableRespDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DatasourceCreaTeTableListReqDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DatasourceCreaTeTableReqDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourcePageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourcePrimaryKeysListReqVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceRespVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourceSaveReqVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryColumnPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTablePageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTaskLogSaveReqVO;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryTaskRespVO;
import tech.qiantong.qdata.module.da.dal.dataobject.asset.DaAssetDO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetColumn.DaAssetColumnDO;
import tech.qiantong.qdata.module.da.dal.dataobject.datasource.DaDatasourceDO;
import tech.qiantong.qdata.module.da.dal.dataobject.datasource.DaDatasourceProjectRelDO;
import tech.qiantong.qdata.module.da.dal.dataobject.discovery.DaDiscoveryColumnDO;
import tech.qiantong.qdata.module.da.dal.dataobject.discovery.DaDiscoveryTableDO;
import tech.qiantong.qdata.module.da.dal.mapper.datasource.DaDatasourceMapper;
import tech.qiantong.qdata.module.da.service.asset.IDaAssetService;
import tech.qiantong.qdata.module.da.service.datasource.IDaDatasourceProjectRelService;
import tech.qiantong.qdata.module.da.service.datasource.IDaDatasourceService;
import tech.qiantong.qdata.module.da.service.discovery.*;
import tech.qiantong.qdata.module.da.utils.ToTableColumnsUtils;
import tech.qiantong.qdata.module.dp.api.model.dto.DpModelColumnReqDTO;
import tech.qiantong.qdata.module.dp.api.model.dto.DpModelColumnRespDTO;
import tech.qiantong.qdata.module.dp.api.service.model.IDpModelApiService;
import tech.qiantong.qdata.module.dpp.api.service.etl.DppEtlTaskService;
import tech.qiantong.qdata.module.system.service.ISysMessageService;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.redis.service.IRedisService;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Datasource Service business layer processing
 *
 * @author lhs
 * @date 2025-01-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DaDatasourceServiceImpl extends ServiceImpl<DaDatasourceMapper, DaDatasourceDO> implements IDaDatasourceService, IDaDatasourceApiService {
    @Value("${qdata.datasource.cache.init:true}")
    private boolean cacheInitEnabled;

    @Resource
    private DaDatasourceMapper daDatasourceMapper;

    @Autowired
    private DataSourceFactory dataSourceFactory;

    @Autowired
    private ISysMessageService iSysMessageService;

    @Autowired
    @Lazy
    private IDaDiscoveryTaskService iDaDiscoveryTaskService;

    @Autowired
    @Lazy
    private IDaDiscoveryTableService iDaDiscoveryTableService;

    @Autowired
    @Lazy
    private IDaDiscoveryColumnService iDaDiscoveryColumnService;

    @Autowired
    @Lazy
    private IDaDiscoveryTaskLogService iDaDiscoveryTaskLogService;

    @Autowired
    private IRedisService redisService;

    @Resource
    private IDpModelApiService dpModelApiService;

    @Resource
    private IDaDatasourceProjectRelService daDatasourceProjectRelService;
    @Resource
    private IDaDiscoveryLogBodyService iDaDiscoveryLogBodyService;

    @Resource
    private IAttProjectApi attProjectApi;

    @Resource
    private DppEtlTaskService dppEtlTaskService;

    @Resource
    private IDaAssetService daAssetService;


    // 本地文件路径前缀
    private static String prefixUrl;
    private static String tempDataSource;

    //    @Value("${file.job.log.task_prefix_url}")
    //    private void setPrefixUrl(String prefixUrl) {
    //        this.prefixUrl = prefixUrl;
    //    }


    //    @Value("${ds.temp_table_data_source}")
    //    private void setTempDataSource(String tempDataSource) {
    //        this.tempDataSource = tempDataSource;
    //    }

    /**
     * Initialize the datasource cache in Redis after project startup.
     * <p>
     * Functionality:
     * 1. Load all datasource records from the database;
     * 2. Extract key fields using the DaDatasourceDO.simplify() method;
     * 3. Write the results to a Redis Hash:
     * <p>
     * Scenarios:
     * - After project startup, warm up the datasource cache so that task scheduling
     *   and Worker nodes can directly obtain configuration info from Redis;
     * - Avoid strong runtime dependencies on the database or middle-platform services.
     * <p>
     * Note:
     * - Optional: the existing "datasource" cache in Redis can be cleared before initialization.
     */
    @PostConstruct
    public void initDatasourceCache() {
        if (!cacheInitEnabled) {
            log.info("【数据源缓存初始化】配置已禁用，跳过初始化。");
            return;
        }
        try {
            List<DaDatasourceDO> list = daDatasourceMapper.selectList();
            if (list == null || list.isEmpty()) {
                log.info("【数据源缓存初始化】无数据源记录，跳过初始化。");
                return;
            }

            // Optional: clear cache before initialization
            // redisService.del("datasource");

            for (DaDatasourceDO ds : list) {
                if (ds == null || ds.getId() == null) {
                    continue;
                }

                // Latest datasource connection info
                String field = String.valueOf(ds.getId());
                String value = com.alibaba.fastjson2.JSONObject.toJSONString(ds.simplify());
                redisService.hashPut("datasource", field, value);

                // todo 历史数据源连接信息 （临时处理，后续可以移除）
                try {
                    DbQueryProperty property = new DbQueryProperty(ds.getDatasourceType(), ds.getIp(), ds.getPort(), ds.getDatasourceConfig());
                    String key = property.trainToJdbcUrl();

                    // Check if already exists
                    Boolean exists = redisService.hashHasKey("datasource-old", key);
                    if (Boolean.FALSE.equals(exists)) {
                        redisService.hashPut("datasource-old", key, ds.getId().toString());
                        log.info("存入新历史数据源: key={}, value={}", key, ds.getId().toString());
                    } else {
                        log.info("已存在历史数据源: key={}，跳过存入", key);
                    }
                } catch (Exception e) {
                    log.warn("不支持转化的数据源");
                }
            }

            log.info("【数据源缓存初始化】成功加载 {} 条数据源到 Redis。", list.size());
        } catch (Exception e) {
            log.error("【数据源缓存初始化】加载 Redis 缓存失败：", e);
        }
    }

    /**
     * Query datasource connection info for a data asset
     *
     * @param daAsset
     * @return
     */
    @Override
    public List<DaDatasourceDO> getDataSourceByAsset(DaDatasourceRespVO daAsset) {
        return daDatasourceMapper.selectList();
    }

    @Override
    public PageResult<DaDatasourceDO> getDaDatasourcePage(DaDatasourcePageReqVO pageReqVO) {
        return daDatasourceMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<DaDatasourceDO> getDaDatasourceDppPage(DaDatasourcePageReqVO pageReqVO) {
        if (StringUtils.isEmpty(pageReqVO.getProjectCode())) {
            return new PageResult<DaDatasourceDO>();
        }
        DaDatasourceProjectRelDO daDatasourceProjectRelDO = new DaDatasourceProjectRelDO();
        daDatasourceProjectRelDO.setProjectCode(pageReqVO.getProjectCode());
        List<DaDatasourceProjectRelDO> daDatasourceProjectRelList = daDatasourceProjectRelService.getJoinProjectAndDatasource(daDatasourceProjectRelDO);
        if (daDatasourceProjectRelList.isEmpty()) {
            return new PageResult<DaDatasourceDO>();
        }
        Map<Long, DaDatasourceProjectRelDO> datasourceProjectRelDOMap = daDatasourceProjectRelList.stream()
                .collect(Collectors.toMap(DaDatasourceProjectRelDO::getDatasourceId, daDatasourceProjectRelDO1 -> daDatasourceProjectRelDO1));
        List<Long> idList = datasourceProjectRelDOMap.keySet().stream().collect(Collectors.toList());
        pageReqVO.setIdList(idList);
        PageResult<DaDatasourceDO> daDatasourceDOPageResult = daDatasourceMapper.selectPage(pageReqVO);
        for (Object row : daDatasourceDOPageResult.getRows()) {
            DaDatasourceDO daDatasourceDO = (DaDatasourceDO) row;
            DaDatasourceProjectRelDO datasourceProjectRelDO = datasourceProjectRelDOMap.get(daDatasourceDO.getId()) == null ? new DaDatasourceProjectRelDO() : datasourceProjectRelDOMap.get(daDatasourceDO.getId());
            if (idList.contains(daDatasourceDO.getId()) && !datasourceProjectRelDO.getDppAssigned()) {
                daDatasourceDO.setIsAdminAddTo(false);
                daDatasourceDO.setProjectName(datasourceProjectRelDO.getProjectName());
            }
        }
        return daDatasourceDOPageResult;
    }

    @Override
    public List<DaDatasourceDO> getDaDatasourceList(DaDatasourcePageReqVO reqVO) {
        LambdaQueryWrapperX<DaDatasourceDO> daDatasourceDOLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        daDatasourceDOLambdaQueryWrapperX.likeIfPresent(DaDatasourceDO::getDatasourceName, reqVO.getDatasourceName())
                .in(CollectionUtils.isNotEmpty(reqVO.getDatasourceTypeList()), DaDatasourceDO::getDatasourceType, reqVO.getDatasourceTypeList())
                .notIn(CollectionUtils.isNotEmpty(reqVO.getDatasourceNotTypeList()), DaDatasourceDO::getDatasourceType, reqVO.getDatasourceNotTypeList())
                .like(StringUtils.isNotEmpty(reqVO.getDatasourceType()), DaDatasourceDO::getDatasourceType, reqVO.getDatasourceType())
                .eq(StringUtils.isNotEmpty(reqVO.getDatasourceConfig()), DaDatasourceDO::getDatasourceConfig, reqVO.getDatasourceConfig())
                .eq(StringUtils.isNotEmpty(reqVO.getIp()), DaDatasourceDO::getIp, reqVO.getIp());

        List<DaDatasourceDO> daDatasourceDOS = daDatasourceMapper.selectList(daDatasourceDOLambdaQueryWrapperX);

        return daDatasourceDOS;
    }

    @Override
    public Long createDaDatasource(DaDatasourceSaveReqVO createReqVO) {
//        boolean checked = checkRepeatDataSource(createReqVO);
//        if (checked) {
//            throw new ServiceException("已存在相同连接信息的数据源，请勿重复创建");
//        }

        DbQueryProperty dbQueryProperty = new DbQueryProperty(createReqVO.getDatasourceType(), createReqVO.getIp(), createReqVO.getPort(), createReqVO.getDatasourceConfig());

        //判断是否为开启,并且连接测试未通过
        if (createReqVO.getValidFlag() && !clientTest(dbQueryProperty)) {
            throw new ServiceException("连接测试未通过，暂无法启用。请检查连接配置后重试。", 10001);
        }
        DaDatasourceDO dictType = BeanUtils.toBean(createReqVO, DaDatasourceDO.class);
        daDatasourceMapper.insert(dictType);
        delAndSaveDaDataSourceProject(dictType);

        redisService.hashPut("datasource", dictType.getId()
                .toString(), com.alibaba.fastjson2.JSONObject.toJSONString(this.getDaDatasourceById(dictType.getId())
                .simplify()));

        return dictType.getId();
    }

    @Override
    public int updateDaDatasource(DaDatasourceSaveReqVO updateReqVO) {

//        boolean checked = checkRepeatDataSource(updateReqVO);
//        if (checked) {
//            throw new ServiceException("已存在相同连接信息的数据源，请勿重复创建");
//        }
        Long datasourceId = updateReqVO.getId();
        DbQueryProperty dbQueryProperty = new DbQueryProperty(updateReqVO.getDatasourceType(), updateReqVO.getIp(), updateReqVO.getPort(), updateReqVO.getDatasourceConfig());
        //判断是否为开启,并且连接测试未通过
        if (updateReqVO.getValidFlag() && !clientTest(dbQueryProperty)) {
            throw new ServiceException("连接测试未通过，暂无法启用。请检查连接配置后重试。", 10001);
        }
        // Update datasource
        DaDatasourceDO updateObj = BeanUtils.toBean(updateReqVO, DaDatasourceDO.class);
        delAndSaveDaDataSourceProject(updateObj);

        int i = daDatasourceMapper.updateById(updateObj);
        redisService.hashPut("datasource", datasourceId.toString(), com.alibaba.fastjson2.JSONObject.toJSONString(this.getDaDatasourceById(datasourceId)
                .simplify()));
        return i;
    }

    /*
        校验相同重复数据源，连接类型 + IP/域名 + 端口 + 库名/实例
     */

    private boolean checkRepeatDataSource(DaDatasourceSaveReqVO updateReqVO) {
        // 1. 取出前端传入的dbname
        JSONObject configObj = JSONUtil.parseObj(updateReqVO.getDatasourceConfig());
        String targetDbName = configObj.getStr("dbname");
        if (StrUtil.isBlank(targetDbName)) {
            return false;
        }

        // 2. 仅用通用等值条件查询，无任何数据库特殊JSON语法
        LambdaQueryWrapper<DaDatasourceDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DaDatasourceDO::getDatasourceType, updateReqVO.getDatasourceType())
                .eq(DaDatasourceDO::getIp, updateReqVO.getIp())
                .eq(DaDatasourceDO::getPort, updateReqVO.getPort());

        // 修改场景排除自身这条数据
        if (updateReqVO.getId() != null) {
            wrapper.ne(DaDatasourceDO::getId, updateReqVO.getId());
        }

        // 只查询必要字段，减少内存开销
        wrapper.select(DaDatasourceDO::getId, DaDatasourceDO::getDatasourceConfig);
        List<DaDatasourceDO> sameConnectList = this.list(wrapper);

        // 3. 内存循环解析JSON对比dbname
        for (DaDatasourceDO data : sameConnectList) {
            String configJson = data.getDatasourceConfig();
            if (StrUtil.isBlank(configJson) || !JSONUtil.isJsonObj(configJson)) {
                continue;
            }
            JSONObject dbConfig = JSONUtil.parseObj(configJson);
            String existDbName = dbConfig.getStr("dbname");
            if (targetDbName.equals(existDbName)) {
                // 存在重复记录
                return true;
            }
        }
        // 无重复
        return false;
    }

    private void delAndSaveDaDataSourceProject(DaDatasourceDO daDatasourceDO) {
        QueryWrapper<DaDatasourceProjectRelDO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("DATASOURCE_ID", daDatasourceDO.getId());
        daDatasourceProjectRelService.remove(queryWrapper);
        if (!daDatasourceDO.getProjectList().isEmpty()) {
            for (DaDatasourceProjectRelDO daDatasourceProjectRelDO : daDatasourceDO.getProjectList()) {
                daDatasourceProjectRelDO.setDatasourceId(daDatasourceDO.getId());
                daDatasourceProjectRelDO.setId(null);
            }
            daDatasourceProjectRelService.saveBatch(daDatasourceDO.getProjectList());
        }
    }

    @Override
    public int removeDaDatasource(Collection<Long> idList) {
        // Batch delete datasources
        return daDatasourceMapper.deleteBatchIds(idList);
    }

    @Override
    public int removeDaDatasourceDppOrDa(List<Long> idList, Long type) {
        int datasource = dppEtlTaskService.checkTaskIdInDatasource(idList, null);
        if (datasource > 0) {
            throw new ServiceException("删除失败,数据源被项目引用!");
        }
        if (!idList.isEmpty()) {
            QueryWrapper<DaDatasourceProjectRelDO> queryWrapper = new QueryWrapper<>();
            queryWrapper.in("DATASOURCE_ID", idList);
            daDatasourceProjectRelService.remove(queryWrapper);
        }
        // Batch delete datasources
        return daDatasourceMapper.deleteBatchIds(idList);
    }


    @Override
    public DaDatasourceRespDTO getDatasourceById(Long id) {
        DaDatasourceRespDTO dto = new DaDatasourceRespDTO();
        DaDatasourceDO daDatasourceDO = daDatasourceMapper.selectById(id);
        if (daDatasourceDO == null) {
            return null;
        }
        org.springframework.beans.BeanUtils.copyProperties(daDatasourceDO, dto);
        return dto;
    }

    @Override
    public DaDatasourceDO getDaDatasourceById(Long id) {
        DaDatasourceDO daDatasourceDO = daDatasourceMapper.selectById(id);
        if (daDatasourceDO == null) {
            return null;
        }
        DaDatasourceProjectRelDO daDatasourceProjectRelDO = new DaDatasourceProjectRelDO();
        daDatasourceProjectRelDO.setDatasourceId(daDatasourceDO.getId());
        List<DaDatasourceProjectRelDO> daDatasourceProjectRelList = daDatasourceProjectRelService.getJoinProjectAndDatasource(daDatasourceProjectRelDO);
        daDatasourceDO.setProjectList(daDatasourceProjectRelList);
        return daDatasourceDO;
    }

    @Override
    public DaDatasourceRespVO getDaDatasourceByIdSimple(Long id) {
        return BeanUtils.toBean(daDatasourceMapper.selectById(id), DaDatasourceRespVO.class);
    }

    @Override
    public List<DaDatasourceDO> getDaDatasourceList() {
        return daDatasourceMapper.selectList();
    }

    @Override
    public Map<Long, DaDatasourceDO> getDaDatasourceMap() {
        List<DaDatasourceDO> daDatasourceList = daDatasourceMapper.selectList();
        return daDatasourceList.stream()
                .collect(Collectors.toMap(DaDatasourceDO::getId, daDatasourceDO -> daDatasourceDO,
                        // Preserve existing value
                        (existing, replacement) -> existing));
    }


    /**
     * Import datasource data
     *
     * @param importExcelList list of datasource data
     * @param isUpdateSupport whether to update existing records
     * @param operName        operator name
     * @return result
     */
    @Override
    public String importDaDatasource(List<DaDatasourceRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DaDatasourceRespVO respVO : importExcelList) {
            try {
                DaDatasourceDO daDatasourceDO = BeanUtils.toBean(respVO, DaDatasourceDO.class);
                Long daDatasourceId = respVO.getId();
                if (isUpdateSupport) {
                    if (daDatasourceId != null) {
                        DaDatasourceDO existingDaDatasource = daDatasourceMapper.selectById(daDatasourceId);
                        if (existingDaDatasource != null) {
                            daDatasourceMapper.updateById(daDatasourceDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + daDatasourceId + " 的数据源记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + daDatasourceId + " 的数据源记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<DaDatasourceDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", daDatasourceId);
                    DaDatasourceDO existingDaDatasource = daDatasourceMapper.selectOne(queryWrapper);
                    if (existingDaDatasource == null) {
                        daDatasourceMapper.insert(daDatasourceDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + daDatasourceId + " 的数据源记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + daDatasourceId + " 的数据源记录已存在。");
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
    public AjaxResult clientsTest(Long id) {
        DaDatasourceDO datasource = this.getDaDatasourceById(id);
        Boolean dialectResult = clientTestByDialect(toDbQueryProperty(datasource));
        if (dialectResult != null) {
            return dialectResult ? AjaxResult.success("数据库连接成功") : AjaxResult.error("数据库连接失败");
        }
        DbQuery dbQuery = this.buildDbQuery(id);
        if (dbQuery.valid()) {
            dbQuery.close();
            return AjaxResult.success("数据库连接成功");
        }
        dbQuery.close();
        return AjaxResult.error("数据库连接失败");
    }

    @Override
    public Boolean clientTest(Long id) {
        DaDatasourceDO datasource = this.getDaDatasourceById(id);
        Boolean dialectResult = clientTestByDialect(toDbQueryProperty(datasource));
        if (dialectResult != null) {
            return dialectResult;
        }
        DbQuery dbQuery = null;
        try {
            dbQuery = this.buildDbQuery(id);
            if (!dbQuery.valid()) {
                return false;
            }
        } catch (DataQueryException exception) {
            return false;
        } finally {
            if (dbQuery != null) {
                dbQuery.close();
            }
        }
        return true;
    }

    @Override
    public Boolean clientTest(DbQueryProperty dbQueryProperty) {
        Boolean dialectResult = clientTestByDialect(dbQueryProperty);
        if (dialectResult != null) {
            return dialectResult;
        }

        DbQuery dbQuery = null;

        try {
            dbQuery = this.dataSourceFactory.createDbQuery(dbQueryProperty);
            if (!dbQuery.valid()) {
                return false;
            }
        } catch (DataQueryException exception) {
            return false;
        } finally {
            if (dbQuery != null) {
                dbQuery.close();
            }
        }
        return true;
    }

    private DbQueryProperty toDbQueryProperty(DaDatasourceDO datasource) {
        if (datasource == null) {
            return null;
        }
        return new DbQueryProperty(datasource.getDatasourceType(), datasource.getIp(), datasource.getPort(), datasource.getDatasourceConfig());
    }

    private Boolean clientTestByDialect(DbQueryProperty dbQueryProperty) {
        if (dbQueryProperty == null || StrUtil.isBlank(dbQueryProperty.getDbType())) {
            return null;
        }
        DbType dbType = DbType.getDbType(dbQueryProperty.getDbType());
        if (dbType != DbType.KAFKA && dbType != DbType.RABBITMQ && dbType != DbType.ROCKETMQ
                && dbType != DbType.TDENGINE && dbType != DbType.INFLUXDB) {
            return null;
        }
        try {
            return Boolean.TRUE.equals(DialectFactory.getDialect(dbType)
                    .validConnection(null, dbQueryProperty));
        } catch (DataQueryException exception) {
            return false;
        }
    }

    @Override
    public AjaxResult clientsTest(DaDatasourceSaveReqVO daDatasource) {
        DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasource.getDatasourceType(), daDatasource.getIp(), daDatasource.getPort(), daDatasource.getDatasourceConfig());
        Boolean dialectResult = clientTestByDialect(dbQueryProperty);
        if (dialectResult != null) {
            return dialectResult ? AjaxResult.success("数据库连接成功") : AjaxResult.error("数据库连接失败");
        }
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);


        if (dbQuery.valid()) {
            dbQuery.close();
            return AjaxResult.success("数据库连接成功");
        }
        dbQuery.close();
        return AjaxResult.error("数据库连接失败");
    }

    public DbQuery buildDbQuery(Long id) {
        DaDatasourceDO daDatasourceBy = this.getDaDatasourceById(id);
        if (daDatasourceBy == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }
        DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceBy.getDatasourceType(), daDatasourceBy.getIp(), daDatasourceBy.getPort(), daDatasourceBy.getDatasourceConfig());
        return dataSourceFactory.createDbQuery(dbQueryProperty);
    }

    /**
     * @param id datasource id
     * @return
     */
    @Override
    public List<DbTable> getDbTables(Long id, String tableName, Long limit) {
        return getDbTables(id, null, null, tableName, limit, false, false);
    }

    @Override
    public List<DbTable> getDbTables(Long id,String dbName, String schemaName, String tableName,  Long limit, Boolean includeView,Boolean includeColumnCount) {
        DaDatasourceDO daDatasourceBy = this.getDaDatasourceById(id);
        if (daDatasourceBy == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }

        DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceBy.getDatasourceType(), daDatasourceBy.getIp(), daDatasourceBy.getPort(), daDatasourceBy.getDatasourceConfig());
        //添加指定数据库及模式
        if (StringUtils.isNotBlank(dbName)) {
            dbQueryProperty.setDbName(dbName);
        }
        if (StringUtils.isNotBlank(schemaName)) {
            dbQueryProperty.setSid(schemaName);
        }
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        try {
            if (!dbQuery.valid()) {
                throw new DataQueryException("数据库连接失败");
            }
            List<DbTable> tables = dbQuery.getTables(dbQueryProperty, Boolean.TRUE.equals(includeView), Boolean.TRUE.equals(includeColumnCount));
            if (StringUtils.isNotEmpty(tableName)) {
                tables = tables.stream()
                        .filter(dbTable -> org.apache.commons.lang3.StringUtils.indexOfIgnoreCase(dbTable.getTableName(), tableName) > -1)
                        .collect(Collectors.toList());
            }
            if (limit != null && limit != -1) {
                tables = tables.stream().limit(limit).collect(Collectors.toList());
            }
            return tables;
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public List<Map<String, Object>> getTdengineTopics(Long id, String topicName, Long limit) {
        DbQuery dbQuery = buildTdengineDbQuery(id);
        try (Connection connection = dbQuery.getConnection()) {
            return getTdengineDialect().getTopics(connection, topicName, limit);
        } catch (SQLException e) {
            throw new DataQueryException("关闭 TDengine 数据库连接失败：" + e.getMessage(), e);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public List<DaAssetColumnDO> getTdengineTopicColumns(Long id, String topicName) {
        DbQuery dbQuery = buildTdengineDbQuery(id);
        try (Connection connection = dbQuery.getConnection()) {
            List<DbColumn> columns = getTdengineDialect().getTopicColumns(connection, topicName);
            return convertDbColumns(columns);
        } catch (SQLException e) {
            throw new DataQueryException("关闭 TDengine 数据库连接失败：" + e.getMessage(), e);
        } finally {
            dbQuery.close();
        }
    }

    private DbQuery buildTdengineDbQuery(Long id) {
        DaDatasourceDO datasource = this.getDaDatasourceById(id);
        if (datasource == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }
        if (!DbType.TDENGINE.getDb().equalsIgnoreCase(datasource.getDatasourceType())) {
            throw new DataQueryException("当前数据源不是 TDengine 数据源");
        }
        DbQuery dbQuery = buildDbQuery(id);
        if (!dbQuery.valid()) {
            dbQuery.close();
            throw new DataQueryException("数据库连接失败");
        }
        return dbQuery;
    }

    /** 获取已注册的 TDengine 方言，Topic 相关 SQL 统一由方言负责。 */
    private TDengineDialect getTdengineDialect() {
        DbDialect dialect = DialectFactory.getDialect(DbType.TDENGINE);
        if (!(dialect instanceof TDengineDialect)) {
            throw new DataQueryException("TDengine 方言未注册");
        }
        return (TDengineDialect) dialect;
    }

    /**
     * @param id        datasource id
     * @param tableName table name
     * @return
     */
    @Override
    public List<DbColumn> getDbTableColumns(Long id, String tableName) {
        if (StringUtils.isEmpty(tableName)) {
            throw new DataQueryException("表名不能为空");
        }

        DaDatasourceDO daDatasourceBy = this.getDaDatasourceById(id);
        if (daDatasourceBy == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }

        DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceBy.getDatasourceType(), daDatasourceBy.getIp(), daDatasourceBy.getPort(), daDatasourceBy.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        if (!dbQuery.valid()) {
            throw new DataQueryException("数据库连接失败");
        }
        List<DbColumn> tableColumns = dbQuery.getTableColumns(dbQueryProperty, tableName);
        dbQuery.close();

        return tableColumns;
    }


    @Override
    public List<DbColumn> getDbTableColumns(Long id, String datasourceConfig, String tableName) {
        if(datasourceConfig==null){
            return this.getDbTableColumns(id, tableName);
        }
        if (StringUtils.isEmpty(tableName)) {
            throw new DataQueryException("表名不能为空");
        }

        DaDatasourceDO daDatasourceBy = this.getDaDatasourceById(id);
        if (daDatasourceBy == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }

        DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceBy.getDatasourceType(), daDatasourceBy.getIp(), daDatasourceBy.getPort(), datasourceConfig);
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        if (!dbQuery.valid()) {
            throw new DataQueryException("数据库连接失败");
        }
        List<DbColumn> tableColumns = dbQuery.getTableColumns(dbQueryProperty, tableName);
        dbQuery.close();

        return tableColumns;
    }


    @Override
    public DbTable getDbTable(Long datasourceId, String tableName) {
        DaDatasourceDO daDatasourceBy = this.getDaDatasourceById(datasourceId);
        if (daDatasourceBy == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }

        DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceBy.getDatasourceType(), daDatasourceBy.getIp(), daDatasourceBy.getPort(), daDatasourceBy.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        if (!dbQuery.valid()) {
            throw new DataQueryException("数据库连接失败");
        }
        List<DbTable> tables = dbQuery.getTables(dbQueryProperty);
        if (StringUtils.isNotEmpty(tableName)) {
            tables = tables.stream()
                    .filter(dbTable -> org.apache.commons.lang3.StringUtils.indexOfIgnoreCase(dbTable.getTableName(), tableName) > -1)
                    .collect(Collectors.toList());
        }
        dbQuery.close();
        if (tables.size() > 0) {
            return tables.get(0);
        }
        return null;
    }

    /**
     * @param id
     */
    @Override
    public void detectTableSchemaUpdates(Long id) {
        String key = "detectTableSchemaUpdates-" + id;
        String status = redisService.get(key);
        if (StringUtils.isEmpty(status) && StringUtils.equals("1", status)) {
            throw new RuntimeException("历史任务未执行完毕，请稍后重试");
        }
        DaDiscoveryTaskRespVO daDiscoveryTaskById = iDaDiscoveryTaskService.getDaDiscoveryTaskById(id);
        if (daDiscoveryTaskById == null) {
            throw new DataQueryException("任务执行-根据发现任务编号，获取发现任务详细信息 失败!");
        }
        redisService.set(key, "1", 1200);
        //Create a log record table
        DaDiscoveryTaskLogSaveReqVO createReqVO = new DaDiscoveryTaskLogSaveReqVO();
        Date executionDate = DateUtils.getExecutionDate();
        createReqVO.setStartTime(executionDate);
        createReqVO.populateFromTask(daDiscoveryTaskById);
        Long daDiscoveryTaskLog = iDaDiscoveryTaskLogService.createDaDiscoveryTaskLog(createReqVO);
        createReqVO.setId(daDiscoveryTaskLog);
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据发现任务编号，获取发现任务详细信息成功");

        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务开始执行");

        try {
            daDiscoveryTaskById.setLastExecuteTime(executionDate);
            //
            Map<String, Object> map = runJobTableSchemaUpdates(daDiscoveryTaskById, daDiscoveryTaskLog);

            int newTables = MapUtils.getIntValue(map, "newTables");
            int modifiedTables = MapUtils.getIntValue(map, "modifiedTables");
            int deletedTables = MapUtils.getIntValue(map, "deletedTables");
            createReqVO.setNewTableCount((long) newTables);
            createReqVO.setModifiedTableCount((long) modifiedTables);
            createReqVO.setDeletedTableCount((long) deletedTables);

            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据任务执行信息，开始对本次任务发放站内信");
            iSysMessageService.sendDbChangeMessage(daDiscoveryTaskById.getContactId(), map);
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据任务执行信息，对本次任务站内信发放 完毕");
            createReqVO.setStatus("2");
        } catch (Exception e) {
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务失败");
            createReqVO.setStatus("3");
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, e.getMessage().toString());
            redisService.set(key, "3", 300);
        } finally {
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "FINALIZE_SESSION");
            createReqVO.setPath("");
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务结束");
            createReqVO.setEndTime(DateUtils.getExecutionDate());
            iDaDiscoveryTaskLogService.updateDaDiscoveryTaskLog(createReqVO);
            redisService.set(key, "2", 300);
        }
    }

    /**
     * Get the data fields inside a data table
     *
     * @param jsonObject datasource id and data table
     * @return
     */
    @Override
    public List<DpModelColumnReqDTO> getColumnsList(JSONObject jsonObject) {
        List<DpModelColumnRespDTO> modelIdColumnList = new ArrayList<>();
        Boolean isOld = jsonObject.getStr("isOld") == null ? null : Boolean.valueOf(jsonObject.getStr("isOld"));
        if (isOld != null && !isOld && jsonObject.getStr("modelId") != null) {
            modelIdColumnList = dpModelApiService.getModelIdColumnList(Long.valueOf(jsonObject.getStr("modelId")));
        }
        if (modelIdColumnList.size() > 0) {
            List<DpModelColumnReqDTO> columnReqDTOList = BeanUtils.toBean(modelIdColumnList, DpModelColumnReqDTO.class);
            return columnReqDTOList;
        }
        Long datasourceId = Long.valueOf(jsonObject.getStr("id"));
        DaDatasourceRespDTO daDatasource = this.getDatasourceById(datasourceId);
        if (daDatasource == null) {
            throw new ServiceException("数据源信息不存在！");
        }
        DbDialect dbDialect = daDatasource.getDialect();
        if (dbDialect == null) {
            throw new ServiceException("当前数据源类型暂不支持字段类型标准化：" + daDatasource.getDatasourceType());
        }
        JSONObject dbConfig = JSONUtil.parseObj(daDatasource.getDatasourceConfig());
        if (jsonObject.containsKey("dbname")) {
            dbConfig.put("dbname", jsonObject.get("dbname"));
        }
        if (jsonObject.containsKey("sid")) {
            dbConfig.put("sid", jsonObject.get("sid"));
        }
        List<DbColumn> columnList = this.getDbTableColumns(datasourceId, dbConfig.toString(), jsonObject.getStr("tableName"));
        return standardizeColumns(dbDialect, columnList);
    }

    @Override
    public Map<String, Object> getWarehouseTableMetadata(JSONObject request) {
        String databaseName = request.getStr("dbname");
        String tableName = request.getStr("tableName");
        Long datasourceId = request.getLong("id");
        if (datasourceId == null || StrUtil.isBlank(databaseName) || StrUtil.isBlank(tableName)) {
            throw new ServiceException("请指定目标数据源、数据库和数据表");
        }
        DaDatasourceRespDTO datasource = getDatasourceById(datasourceId);
        if (datasource == null) {
            throw new ServiceException("目标数据源不存在");
        }
        String type = datasource.getDatasourceType();
        if (!DbType.DORIS.getDb().equals(type) && !DbType.STAR_ROCKS.getDb().equals(type)) {
            throw new ServiceException("仅支持读取 Doris 和 StarRocks 的目标表模型");
        }
        DbDialect dialect = datasource.getDialect();
        DbQuery query = null;
        try {
            JSONObject config = JSONUtil.parseObj(datasource.getDatasourceConfig());
            config.set("dbname", databaseName);
            DbQueryProperty property = new DbQueryProperty(type, datasource.getIp(), datasource.getPort(), config.toString());
            query = dataSourceFactory.createDbQuery(property);
            if (query == null || !query.valid()) {
                throw new ServiceException("目标数据库连接失败，请检查数据源连接");
            }
            WarehouseTableMetadata metadata = query.getWarehouseTableMetadata(property, tableName);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("tableModel", metadata.getTableModel());
            result.put("keyFields", metadata.getKeyFields());
            result.put("columns", standardizeColumns(dialect, metadata.getColumns()));
            return result;
        } catch (ServiceException e) {
            throw e;
        } catch (DataQueryException e) {
            if (e.getCause() == null) {
                throw new ServiceException(e.getMessage());
            }
            log.warn("读取目标表元数据失败，数据源 ID {}", datasourceId, e);
            throw new ServiceException("无法读取目标表结构，请检查数据库连接、目标表和读取权限");
        } catch (DataAccessException e) {
            log.warn("读取目标表元数据失败，数据源 ID {}", datasourceId, e);
            throw new ServiceException("无法读取目标表结构，请确认目标表存在且当前账号具有读取权限");
        } finally {
            if (query != null) {
                query.close();
            }
        }
    }

    private List<DpModelColumnReqDTO> standardizeColumns(DbDialect dbDialect, List<DbColumn> columnList) {
        List<DpModelColumnReqDTO> columnReqDTOList = new ArrayList<>();
        for (DbColumn column : columnList) {
            DbColumn standardColumn = dbDialect.toStandardColumn(column);
            DpModelColumnReqDTO dpModelColumnReqDTO = new DpModelColumnReqDTO(standardColumn);
            columnReqDTOList.add(dpModelColumnReqDTO);
        }
        return columnReqDTOList;
    }

    @Override
    public List<DaAssetColumnDO> columnsAsAssetColumnList(Long id, String tableName) {
        List<DbColumn> columnsList = this.getDbTableColumns(id, tableName);
        return convertDbColumns(columnsList);
    }


    /**
     * Convert List<DpModelColumnReqDTO> to List<DaAssetColumnDO>
     *
     * @param columnsList list of DbColumn objects
     * @return converted DaAssetColumnDO list; returns an empty ArrayList if input is empty or null
     */
    public static List<DaAssetColumnDO> convertDbColumns(List<DbColumn> columnsList) {
        if (columnsList == null || columnsList.isEmpty()) {
            return new ArrayList<>();
        }
        List<DaAssetColumnDO> assetColumns = new ArrayList<>(columnsList.size());
        for (DbColumn dbColumn : columnsList) {
            // Use DpModelColumnReqDTO constructor to wrap DbColumn into a DTO object
            DpModelColumnReqDTO dto = new DpModelColumnReqDTO(dbColumn);
            // Use DTO data mapping to generate a DaAssetColumnDO object
            DaAssetColumnDO assetColumn = DaAssetColumnDO.builder()
                    // engName maps to field name
                    .columnName(dto.getEngName())
                    // cnName maps to field comment
                    .columnComment(dto.getCnName())
                    .columnType(dto.getColumnType())
                    .columnLength(dto.getColumnLength())
                    .columnScale(dto.getColumnScale())
                    .nullableFlag(dto.getNullableFlag())
                    .pkFlag(dto.getPkFlag())
                    .defaultValue(dto.getDefaultValue())
                    .build();
            assetColumns.add(assetColumn);
        }
        return assetColumns;
    }

    private Map<String, Object> runJobTableSchemaUpdates(DaDiscoveryTaskRespVO daDiscoveryTaskById, Long daDiscoveryTaskLog) {

        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据数据源编号，获取发现任务的 数据源详细信息");
        DaDatasourceDO daDatasourceBy = this.getDaDatasourceById(daDiscoveryTaskById.getDatasourceId());
        if (daDatasourceBy == null) {
            throw new DataQueryException("任务执行-根据数据源编号，获取发现任务的 数据源详情信息查询失败！");
        }
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据数据源编号，获取发现任务的 数据源详细信息成功");
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据数据源链接信息，建立实时数据源链接");
        DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceBy.getDatasourceType(), daDatasourceBy.getIp(), daDatasourceBy.getPort(), daDatasourceBy.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        if (!dbQuery.valid()) {
            throw new DataQueryException("任务执行-根据数据源链接信息，建立实时数据源链接 失败！");
        }
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据数据源链接信息，建立实时数据源链接 成功");

        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据数据源链接，开始进入获取实时库中信息方法");
        try {
            Map<String, Object> map = logSchemaModifications(dbQueryProperty, dbQuery, daDiscoveryTaskById, daDiscoveryTaskLog);
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-根据数据源链接，获取实时库中信息方法结束");
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "任务执行-信息如下 map:" + map.toString());
            iDaDiscoveryTaskService.updateDaDiscoveryTask(daDiscoveryTaskById);
            return map;
        } catch (Exception e) {
            throw e;
        } finally {
            dbQuery.close();
        }
    }

    private List<DaDiscoveryTableDO> fetchDiscoveryTableList(DaDiscoveryTaskRespVO daDiscoveryTaskDO, Long daDiscoveryTaskLog) {
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "开始从本地库中获取发现任务表快照列表，任务ID：" + daDiscoveryTaskDO.getId());
        DaDiscoveryTablePageReqVO daDiscoveryTablePageReqVO = new DaDiscoveryTablePageReqVO();
        daDiscoveryTablePageReqVO.setTaskId(daDiscoveryTaskDO.getId());

        List<DaDiscoveryTableDO> result = iDaDiscoveryTableService.getDaDiscoveryTableList(daDiscoveryTablePageReqVO);
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "从本地库中获取发现任务表快照列表成功，表数量：" + (result != null ? result.size() : 0));
        return result;
    }

    private List<DaDiscoveryColumnDO> fetchDaDiscoveryColumnDOList(DaDiscoveryTableDO matchedTable, Long daDiscoveryTaskLog) {
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "开始从本地库中获取表的列快照信息，表ID：" + matchedTable.getId() + "，任务ID：" + matchedTable.getTaskId());

        DaDiscoveryColumnPageReqVO daDiscoveryTablePageReqVO = new DaDiscoveryColumnPageReqVO();
        daDiscoveryTablePageReqVO.setTaskId(matchedTable.getTaskId());
        daDiscoveryTablePageReqVO.setTableId(matchedTable.getId());

        List<DaDiscoveryColumnDO> result = iDaDiscoveryColumnService.getDaDiscoveryColumnList(daDiscoveryTablePageReqVO);
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "从本地库中获取表的列快照信息成功，列数量：" + (result != null ? result.size() : 0));
        return result;
    }

    private Map<String, Object> logSchemaModifications(DbQueryProperty dbQueryProperty, DbQuery dbQuery, DaDiscoveryTaskRespVO daDiscoveryTaskById, Long daDiscoveryTaskLog) {
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "开始执行模式修改操作，任务ID：" + daDiscoveryTaskById.getId());

        int newTables = 0;
        int modifiedTables = 0;
        int deletedTables = 0;
        int totalTables = 0;

        List<DaDiscoveryTableDO> daDiscoveryTableDOList = this.fetchDiscoveryTableList(daDiscoveryTaskById, daDiscoveryTaskLog);
        daDiscoveryTableDOList = daDiscoveryTableDOList == null ? new ArrayList<>() : daDiscoveryTableDOList;

        List<DbTable> tables = dbQuery.getTables(dbQueryProperty);
        List<DaDiscoveryTableDO> metadataTableEntityList = new ArrayList<>();
        if (CollUtil.isNotEmpty(tables)) {
            totalTables = tables.size();
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "从数据源中，实时获取表列数量信息：" + totalTables);

            metadataTableEntityList = mapToMetadataTableList(tables, daDiscoveryTaskById.getId());
            if (CollUtil.isNotEmpty(metadataTableEntityList)) {
                for (DaDiscoveryTableDO table : metadataTableEntityList) {
                    DaDiscoveryTableDO matchedTable = findMatchedTable(table, daDiscoveryTableDOList);
                    iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "正在处理表：" + table.getTableName());

                    List<DbColumn> columns = dbQuery.getTableColumns(dbQueryProperty, table.getTableName());

                    columns = columns == null ? new ArrayList<>() : columns;
                    iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "从数据源中，实时获取列数量信息：" + columns.size());
                    if (matchedTable == null) {
                        newTables++;
                        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "新表发现，表：" + table.getTableName() + "，开始保存");
                        saveNewTable(table, columns, dbQuery, dbQueryProperty, daDiscoveryTaskLog);
                    } else {
                        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "查看表[ " + table.getTableName() + " ]库中配置信息");
                        //Whether to ignore; 0: no, 1: yes
                        String ignoreFlag = matchedTable.getIgnoreFlag();
                        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "查看表[ " + table.getTableName() + " ]库中配置信息,发现配置ignoreFlag为：" + ignoreFlag);
                        if (StringUtils.equals("1", ignoreFlag)) {
                            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "查看表[ " + table.getTableName() + " ]库中配置信息,发现配置为：忽略。该表结束扫描！");
                            continue;
                        }
                        table.setId(matchedTable.getId());
                        modifiedTables += updateExistingTable(dbQuery, matchedTable, table, columns, daDiscoveryTaskLog);
                        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "已存在表更新，表：" + table.getTableName());

                    }
                }
            }
        }

        deletedTables = deleteUnmatchedTables(daDiscoveryTableDOList, metadataTableEntityList, daDiscoveryTaskLog);
        String executionTime = DateUtils.getExecutionTime();

        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "模式修改操作完成，总表数：" + totalTables + "。其中，新增表数：" + newTables + "，修改表数：" + modifiedTables + "，删除表数：" + deletedTables);

        Map<String, Object> map = new HashMap<>();
        map.put("taskName", daDiscoveryTaskById.getName());
        map.put("executionTime", executionTime);
        map.put("totalTables", totalTables);
        map.put("newTables", newTables);
        map.put("modifiedTables", modifiedTables);
        map.put("deletedTables", deletedTables);

        daDiscoveryTaskById.setLastTableCount((long) (newTables + modifiedTables + deletedTables));
        return map;
    }

    public DaDiscoveryTableDO findMatchedTable(DaDiscoveryTableDO table, List<DaDiscoveryTableDO> daDiscoveryTableDOList) {
        return daDiscoveryTableDOList.stream()
                .filter(existingTable -> existingTable.getTableName()
                        .equals(table.getTableName()) && existingTable.getTaskId().equals(table.getTaskId()))
                .findFirst()
                .orElse(null);  // Return null if no match found
    }


    public DaDiscoveryColumnDO findMatchedColumn(DaDiscoveryColumnDO table, List<DaDiscoveryColumnDO> daDiscoveryTableDOList) {
        return daDiscoveryTableDOList.stream()
                .filter(existingTable -> StringUtils.equals(existingTable.getColumnName(), table.getColumnName()))
                .findFirst()
                .orElse(null);  // Return null if no match found
    }

    public List<DaDiscoveryTableDO> findNotInMetadataTable(List<DaDiscoveryTableDO> daDiscoveryTableDOList, List<DaDiscoveryTableDO> metadataTableEntityList) {
        return daDiscoveryTableDOList.stream()
                .filter(table -> metadataTableEntityList.stream()
                        .noneMatch(existingTable -> existingTable.getTableName()
                                .equals(table.getTableName()) && existingTable.getTaskId().equals(table.getTaskId())))
                .collect(Collectors.toList()); // Return tables in daDiscoveryTableDOList that are not present in metadataTableEntityList
    }

    public List<DaDiscoveryColumnDO> findNotInDaDiscoveryColumn(List<DaDiscoveryColumnDO> discoveryColumnDOList, List<DaDiscoveryColumnDO> metadataTableEntityList) {
        return discoveryColumnDOList.stream()
                .filter(table -> metadataTableEntityList.stream().noneMatch(existingTable -> {
                    return StringUtils.equals(existingTable.getColumnName(), table.getColumnName());
                }))
                .collect(Collectors.toList()); // Return tables in daDiscoveryTableDOList that are not present in metadataTableEntityList
    }

    private List<DaDiscoveryTableDO> mapToMetadataTableList(List<DbTable> tables, Long taskId) {
        return tables.stream().map(table -> {
            DaDiscoveryTableDO metadataTable = new DaDiscoveryTableDO();
            metadataTable.setTaskId(taskId);
            metadataTable.setTableName(table.getTableName());
            metadataTable.setTableComment(table.getTableComment());
            return metadataTable;
        }).collect(Collectors.toList());
    }

    private void saveNewTable(DaDiscoveryTableDO table, List<DbColumn> columns, DbQuery dbQuery, DbQueryProperty dbQueryProperty, Long daDiscoveryTaskLog) {
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "保存新表：" + table.getTableName());

        updateTableDataCount(dbQuery, table, columns.size());

        //1: new, 2: modified, 3: deleted, 4: unchanged
        table.setChangeFlag("1");
        iDaDiscoveryTableService.createDaDiscoveryTable(table);

        if (CollUtil.isNotEmpty(columns)) {
            List<DaDiscoveryColumnDO> metadataColumnEntityList = columns.stream()
                    .map(column -> new DaDiscoveryColumnDO(table.getTaskId(), table.getId(), column))
                    .collect(Collectors.toList());
            metadataColumnEntityList.forEach(iDaDiscoveryColumnService::createDaDiscoveryColumn);
        }
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "保存完毕");
    }

    private int updateExistingTable(DbQuery dbQuery, DaDiscoveryTableDO matchedTable, DaDiscoveryTableDO table, List<DbColumn> columns, Long daDiscoveryTaskLog) {
        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "更新表：" + table.getTableName());

        boolean modifiedTablesBoolean = false;
        //Query the snapshot field structure stored in the table
        List<DaDiscoveryColumnDO> discoveryColumnDOList = this.fetchDaDiscoveryColumnDOList(matchedTable, daDiscoveryTaskLog);
        discoveryColumnDOList = discoveryColumnDOList == null ? new ArrayList<>() : discoveryColumnDOList;

        if (isTableCommentModified(table, matchedTable)) {
            modifiedTablesBoolean = true;
        }

        List<DaDiscoveryColumnDO> metadataColumnEntityList = generateMetadataColumnList(columns, matchedTable);

        modifiedTablesBoolean |= compareColumnsAndUpdate(metadataColumnEntityList, discoveryColumnDOList);

        modifiedTablesBoolean |= deleteUnmatchedColumns(discoveryColumnDOList, metadataColumnEntityList);

        updateTableDataCount(dbQuery, table, columns.size());

        return updateTableStatus(matchedTable, table, modifiedTablesBoolean, daDiscoveryTaskLog);
    }

    private int deleteUnmatchedTables(List<DaDiscoveryTableDO> daDiscoveryTableDOList, List<DaDiscoveryTableDO> metadataTableEntityList, Long daDiscoveryTaskLog) {
        List<DaDiscoveryTableDO> notInMetadataTable = findNotInMetadataTable(daDiscoveryTableDOList, metadataTableEntityList);
        if (CollectionUtils.isEmpty(notInMetadataTable))
            return 0;

        for (DaDiscoveryTableDO daDiscoveryTableDO : notInMetadataTable) {
            daDiscoveryTableDO.setUpdateBy("超级管理员");
            daDiscoveryTableDO.setUpdatorId(1L);
            //1: new, 2: modified, 3: deleted, 4: unchanged
            daDiscoveryTableDO.setChangeFlag("3");
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "删除未匹配表：" + daDiscoveryTableDO.getTableName());
            iDaDiscoveryTableService.updateDaDiscoveryTable(daDiscoveryTableDO);
        }

        iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "删除完毕");
        return notInMetadataTable.size();
    }

    private boolean isTableCommentModified(DaDiscoveryTableDO table, DaDiscoveryTableDO matchedTable) {
        return !StringUtils.equals(table.getTableComment(), matchedTable.getTableComment());
    }

    private List<DaDiscoveryColumnDO> generateMetadataColumnList(List<DbColumn> columns, DaDiscoveryTableDO matchedTable) {
        if (CollUtil.isEmpty(columns)) {
            return new ArrayList<>();
        }

        return columns.stream()
                .map(column -> new DaDiscoveryColumnDO(matchedTable.getTaskId(), matchedTable.getId(), column))
                .collect(Collectors.toList());
    }

    private boolean compareColumnsAndUpdate(List<DaDiscoveryColumnDO> metadataColumnEntityList, List<DaDiscoveryColumnDO> discoveryColumnDOList) {
        boolean modifiedTablesBoolean = false;

        for (DaDiscoveryColumnDO column : metadataColumnEntityList) {
            DaDiscoveryColumnDO matchedColumn = findMatchedColumn(column, discoveryColumnDOList);
            if (matchedColumn == null) {
                modifiedTablesBoolean = true;
                iDaDiscoveryColumnService.createDaDiscoveryColumn(column);
            } else if (!column.isEqual(matchedColumn)) {
                modifiedTablesBoolean = true;
                iDaDiscoveryColumnService.updateDaDiscoveryColumn(column);
            }
        }
        return modifiedTablesBoolean;
    }


    private boolean deleteUnmatchedColumns(List<DaDiscoveryColumnDO> discoveryColumnDOList, List<DaDiscoveryColumnDO> metadataColumnEntityList) {
        List<DaDiscoveryColumnDO> notInMetadataTable = findNotInDaDiscoveryColumn(discoveryColumnDOList, metadataColumnEntityList);
        if (CollectionUtils.isEmpty(notInMetadataTable)) {
            return false;
        }

        Collection<Long> idList = notInMetadataTable.stream()
                .map(DaDiscoveryColumnDO::getId)
                .collect(Collectors.toList());

        iDaDiscoveryColumnService.removeDaDiscoveryColumn(idList);
        return true;
    }

    private void updateTableDataCount(DbQuery dbQuery, DaDiscoveryTableDO table, int fieldCount) {
        int dataCount = dbQuery.countNew(table.getTableName(), new HashMap<>());
        table.setDataCount((long) dataCount);
        table.setFieldCount((long) fieldCount);
        table.setCreateBy("超级管理员");
        table.setCreatorId(1L);
    }


    private int updateTableStatus(DaDiscoveryTableDO matchedTable, DaDiscoveryTableDO table, boolean modifiedTablesBoolean, Long daDiscoveryTaskLog) {
        if (modifiedTablesBoolean) {
            //1: new, 2: modified, 3: deleted, 4: unchanged
            table.setChangeFlag("2");
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "更新表状态为修改：" + matchedTable.getTableName());

            iDaDiscoveryTableService.updateDaDiscoveryTable(table);
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "更新完毕");
            return 1;
        } else {
            //1: new, 2: modified, 3: deleted, 4: unchanged
            matchedTable.setChangeFlag("4");
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "更新表状态为无变化：" + matchedTable.getTableName());

            iDaDiscoveryTableService.updateDaDiscoveryTable(matchedTable);
            iDaDiscoveryLogBodyService.taskLogAppend(daDiscoveryTaskLog, "更新完毕");
            return 0;
        }

    }

    @Override
    public boolean creaDatasourceTeTable(DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO) {
        DbQueryProperty dbQueryProperty = new DbQueryProperty(datasourceCreaTeTableReqDTO.getDatasourceType(), datasourceCreaTeTableReqDTO.getIp(), datasourceCreaTeTableReqDTO.getPort(), datasourceCreaTeTableReqDTO.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        if (!dbQuery.valid()) {
            throw new DataQueryException("数据库连接失败");
        }

        int tableStatus = dbQuery.generateCheckTableExistsSQL(dbQueryProperty, datasourceCreaTeTableReqDTO.getTableName());
        if (tableStatus > 0) {
            dbQuery.close();
            return false;
        }

        List<String> tableSQLList = dbQuery.generateCreateTableSQL(dbQueryProperty, datasourceCreaTeTableReqDTO.getTableName(), datasourceCreaTeTableReqDTO.getTableComment(), datasourceCreaTeTableReqDTO.getColumnsList());

        for (String sql : tableSQLList) {
            dbQuery.execute(sql);
        }
        dbQuery.close();

        return true;
    }


    @Override
    public boolean creaDatasourceTeTable(DbQuery dbQuery, DbQueryProperty dbQueryProperty, DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO) {

        int tableStatus = dbQuery.generateCheckTableExistsSQL(dbQueryProperty, datasourceCreaTeTableReqDTO.getTableName());
        if (tableStatus > 0) {
            return false;
        }

        List<String> tableSQLList = dbQuery.generateCreateTableSQL(dbQueryProperty, datasourceCreaTeTableReqDTO.getTableName(), datasourceCreaTeTableReqDTO.getTableComment(), datasourceCreaTeTableReqDTO.getColumnsList());

        for (String sql : tableSQLList) {
            dbQuery.execute(sql);
        }
        return true;
    }


    @Override
    public boolean creaDatasourceTeTableApi(DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO) {
        return this.creaDatasourceTeTable(datasourceCreaTeTableReqDTO);
    }


    @Override
    public boolean creaDatasourceTeTableApi(DbQuery dbQuery, DbQueryProperty dbQueryProperty, DatasourceCreaTeTableReqDTO creaTeTableReqDTO) {
        return this.creaDatasourceTeTable(dbQuery, dbQueryProperty, creaTeTableReqDTO);
    }


    @Override
    public boolean creaDatasourceTeTableListApi(DatasourceCreaTeTableListReqDTO datasourceCreaTeTableReqDTO) {

        DbQueryProperty dbQueryProperty = new DbQueryProperty(datasourceCreaTeTableReqDTO.getDatasourceType(), datasourceCreaTeTableReqDTO.getIp(), datasourceCreaTeTableReqDTO.getPort(), datasourceCreaTeTableReqDTO.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        List<DatasourceCreaTeTableReqDTO> dtoList = datasourceCreaTeTableReqDTO.getDtoList();
        if (CollectionUtils.isNotEmpty(dtoList)) {
            for (DatasourceCreaTeTableReqDTO creaTeTableReqDTO : dtoList) {
                this.creaDatasourceTeTable(dbQuery, dbQueryProperty, creaTeTableReqDTO);
            }
        }
        return true;
    }

    @Override
    public PageResult<DaDatasourceRespDTO> getDaDatasourcePage(DaDatasourceReqDTO pageReqVO) {
        DaDatasourcePageReqVO daDatasourcePageReqVO = BeanUtils.toBean(pageReqVO, DaDatasourcePageReqVO.class);
        return BeanUtils.toBean(this.getDaDatasourcePage(daDatasourcePageReqVO), DaDatasourceRespDTO.class);
    }

    @Override
    public Long getDatasourceApiListCount() {
        DaDatasourcePageReqVO reqVO = new DaDatasourcePageReqVO();
        LambdaQueryWrapperX<DaDatasourceDO> daDatasourceDOLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        daDatasourceDOLambdaQueryWrapperX.likeIfPresent(DaDatasourceDO::getDatasourceName, reqVO.getDatasourceName())
                .in(CollectionUtils.isNotEmpty(reqVO.getDatasourceTypeList()), DaDatasourceDO::getDatasourceType, reqVO.getDatasourceTypeList())
                .notIn(CollectionUtils.isNotEmpty(reqVO.getDatasourceNotTypeList()), DaDatasourceDO::getDatasourceType, reqVO.getDatasourceNotTypeList())
                .like(StringUtils.isNotEmpty(reqVO.getDatasourceType()), DaDatasourceDO::getDatasourceType, reqVO.getDatasourceType())
                .eq(StringUtils.isNotEmpty(reqVO.getDatasourceConfig()), DaDatasourceDO::getDatasourceConfig, reqVO.getDatasourceConfig())
                .eq(StringUtils.isNotEmpty(reqVO.getIp()), DaDatasourceDO::getIp, reqVO.getIp());

        Long daDatasourceDOS = daDatasourceMapper.selectCount(daDatasourceDOLambdaQueryWrapperX);
        return daDatasourceDOS;
    }


    @Override
    public DatasourceCreaTeTableReqDTO createTaskTempTable(Map<String, Object> taskParams) {
        DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO = buildJobDatasource(taskParams);
        creaDatasourceTeTable(datasourceCreaTeTableReqDTO);
        datasourceCreaTeTableReqDTO.setColumnsList(null);
        return datasourceCreaTeTableReqDTO;
    }

    @Override
    public DatasourceCreaTeTableReqDTO createTaskTempTableByExcel(Map<String, Object> taskParams) {
        DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO = buildJobDatasourceByType(ToTableColumnsUtils.Type.EXCEL.getType(), taskParams);
        creaDatasourceTeTable(datasourceCreaTeTableReqDTO);
        datasourceCreaTeTableReqDTO.setColumnsList(null);
        return datasourceCreaTeTableReqDTO;
    }

    @Override
    public PageResult<AttProjectRespDTO> getNoDppAddList(AttProjectReqDTO pageReqVO) {
        PageResult<AttProjectRespDTO> attProjectPage = attProjectApi.getAttProjectPage(pageReqVO);
        Map<Long, DaDatasourceProjectRelDO> datasourceProjectRelDOMap = new HashMap<>();
        if (pageReqVO.getDatasourceId() != null) {
            DaDatasourceProjectRelDO daDatasourceProjectRelDO = new DaDatasourceProjectRelDO();
            daDatasourceProjectRelDO.setDatasourceId(pageReqVO.getDatasourceId());
            List<DaDatasourceProjectRelDO> daDatasourceProjectRelList = daDatasourceProjectRelService.getDaDatasourceProjectRelList(daDatasourceProjectRelDO);
            datasourceProjectRelDOMap = daDatasourceProjectRelList.stream()
                    .collect(Collectors.toMap(DaDatasourceProjectRelDO::getProjectId, daDatasourceProjectRelDO1 -> daDatasourceProjectRelDO1));
        }
        for (Object row : attProjectPage.getRows()) {
            AttProjectRespDTO attProjectRespDTO = (AttProjectRespDTO) row;
            Boolean dppAssigned = datasourceProjectRelDOMap.get(attProjectRespDTO.getId()) != null && datasourceProjectRelDOMap.get(attProjectRespDTO.getId())
                    .getDppAssigned();
            attProjectRespDTO.setDppAssigned(dppAssigned);
        }
        return attProjectPage;
    }

    @Override
    public DatasourceCreaTeTableReqDTO createTaskTempTableByType(Integer type, Map<String, Object> taskParams) {
        DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO = buildJobDatasourceByType(type, taskParams);
        creaDatasourceTeTable(datasourceCreaTeTableReqDTO);
        datasourceCreaTeTableReqDTO.setColumnsList(null);
        return datasourceCreaTeTableReqDTO;
    }

    @Override
    public List<DaDatasourceDO> getDaDatasourceDppNoKafka(DaDatasourcePageReqVO daDatasource) {
        if (StringUtils.isEmpty(daDatasource.getProjectCode())) {
            return new ArrayList<>();
        }
        DaDatasourceProjectRelDO daDatasourceProjectRelDO = new DaDatasourceProjectRelDO();
        daDatasourceProjectRelDO.setProjectCode(daDatasource.getProjectCode());
        List<DaDatasourceProjectRelDO> daDatasourceProjectRelList = daDatasourceProjectRelService.getJoinProjectAndDatasource(daDatasourceProjectRelDO);
        if (daDatasourceProjectRelList.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, DaDatasourceProjectRelDO> datasourceProjectRelDOMap = daDatasourceProjectRelList.stream()
                .collect(Collectors.toMap(DaDatasourceProjectRelDO::getDatasourceId, daDatasourceProjectRelDO1 -> daDatasourceProjectRelDO1));
        List<Long> idList = datasourceProjectRelDOMap.keySet().stream().collect(Collectors.toList());
        daDatasource.setIdList(idList);
        LambdaQueryWrapperX<DaDatasourceDO> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX.inIfPresent(DaDatasourceDO::getId, idList)
                .neIfPresent(DaDatasourceDO::getDatasourceType, "Kafka")
                .inIfPresent(DaDatasourceDO::getDatasourceType, daDatasource.getDatasourceTypeList())
                .notInIfPresent(DaDatasourceDO::getDatasourceType, daDatasource.getDatasourceNotTypeList())
                .likeIfPresent(DaDatasourceDO::getDatasourceType, daDatasource.getDatasourceType())
                .likeIfPresent(DaDatasourceDO::getDatasourceName, daDatasource.getDatasourceName());
        List<DaDatasourceDO> datasourceDOList = daDatasourceMapper.selectList(queryWrapperX);
        for (DaDatasourceDO daDatasourceDO : datasourceDOList) {
            DaDatasourceProjectRelDO datasourceProjectRelDO = datasourceProjectRelDOMap.get(daDatasourceDO.getId()) == null ? new DaDatasourceProjectRelDO() : datasourceProjectRelDOMap.get(daDatasourceDO.getId());
            if (idList.contains(daDatasourceDO.getId()) && !datasourceProjectRelDO.getDppAssigned()) {
                daDatasourceDO.setIsAdminAddTo(false);
                daDatasourceDO.setProjectName(datasourceProjectRelDO.getProjectName());
            }
        }
        return datasourceDOList;
    }

    /**
     * 创建对象
     *
     * @param taskParams
     * @return
     */
    private static DatasourceCreaTeTableReqDTO buildJobDatasource(Map<String, Object> taskParams) {
        Map<String, Object> datasource = JSONUtils.convertTaskDefinitionJsonMap(tempDataSource);

        //        Map<String, Object> datasource = (Map<String, Object>) MapUtils.getObject(taskParams, "readerDatasource");
        DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO = new DatasourceCreaTeTableReqDTO();
        String ip = MapUtils.getString(datasource, "ip");
        long port = MapUtils.getLong(datasource, "port");
        String datasourceConfig = MapUtils.getString(datasource, "datasourceConfig");
        String datasourceType = MapUtils.getString(datasource, "datasourceType");

        datasourceCreaTeTableReqDTO.setDatasourceType(datasourceType);
        datasourceCreaTeTableReqDTO.setDatasourceConfig(datasourceConfig);
        datasourceCreaTeTableReqDTO.setIp(ip);
        datasourceCreaTeTableReqDTO.setPort(port);
        datasourceCreaTeTableReqDTO.setDbname(JSON.parseObject(datasourceConfig).getString("dbname"));

        //
        String table_name = "task_" + StringUtils.generateRandomString();


        datasourceCreaTeTableReqDTO.setTableName(table_name);

        List<Map<String, Object>> tableColumns = (List<Map<String, Object>>) MapUtils.getObject(taskParams, "tableFields");
        List<DbColumn> columnsList = convertToDbColumnList(tableColumns);
        datasourceCreaTeTableReqDTO.setColumnsList(columnsList);


        return datasourceCreaTeTableReqDTO;
    }

    /**
     * 创建对象
     *
     * @param taskParams
     * @return
     */
    private static DatasourceCreaTeTableReqDTO buildJobDatasourceByType(Integer type, Map<String, Object> taskParams) {
        Map<String, Object> datasource = JSONUtils.convertTaskDefinitionJsonMap(tempDataSource);

        DatasourceCreaTeTableReqDTO datasourceCreaTeTableReqDTO = new DatasourceCreaTeTableReqDTO();
        String ip = MapUtils.getString(datasource, "ip");
        long port = MapUtils.getLong(datasource, "port");
        String datasourceConfig = MapUtils.getString(datasource, "datasourceConfig");
        String datasourceType = MapUtils.getString(datasource, "datasourceType");

        datasourceCreaTeTableReqDTO.setDatasourceType(datasourceType);
        datasourceCreaTeTableReqDTO.setDatasourceConfig(datasourceConfig);
        datasourceCreaTeTableReqDTO.setIp(ip);
        datasourceCreaTeTableReqDTO.setPort(port);
        datasourceCreaTeTableReqDTO.setDbname(JSON.parseObject(datasourceConfig).getString("dbname"));

        String table_name = "task_" + StringUtils.generateRandomString();

        datasourceCreaTeTableReqDTO.setTableName(table_name);

        List<Map<String, Object>> tableColumns = (List<Map<String, Object>>) MapUtils.getObject(taskParams, "tableFields");
        List<DbColumn> columnsList = convertToDbColumnListByType(type, tableColumns);
        datasourceCreaTeTableReqDTO.setColumnsList(columnsList);
        return datasourceCreaTeTableReqDTO;
    }


    public static List<DbColumn> convertToDbColumnList(List<Map<String, Object>> tableColumns) {
        return tableColumns.stream().map(columnMap -> {
            DbColumn dbColumn = new DbColumn();


            // 遍历 columnMap，将其映射到 DbColumn
            dbColumn.setColName(MapUtils.getString(columnMap, "columnName"));
            dbColumn.setDataType(MapUtils.getString(columnMap, "columnType"));
            dbColumn.setDataLength(MapUtils.getString(columnMap, "columnLength"));
            dbColumn.setDataPrecision(MapUtils.getString(columnMap, "columnPrecision"));
            dbColumn.setDataScale(MapUtils.getString(columnMap, "columnScale"));

            // 转换 pkFlag 和 nullableFlag 字段
            dbColumn.setColKey("1".equals(columnMap.get("pkFlag")));  // "1" 是主键，"0" 不是
            dbColumn.setNullable("1".equals(columnMap.get("nullableFlag")));  // "1" 是可空，"0" 不是

            dbColumn.setColPosition((Integer) columnMap.get("colPosition"));
            dbColumn.setDataDefault(MapUtils.getString(columnMap, "defaultValue"));
            dbColumn.setColComment(MapUtils.getString(columnMap, "columnComment"));

            return dbColumn;
        }).collect(Collectors.toList());
    }


    public static List<DbColumn> convertToDbColumnListByType(Integer type, List<Map<String, Object>> tableColumns) {
        AtomicReference<Integer> i = new AtomicReference<>(0);
        return tableColumns.stream().map(columnMap -> {
            DbColumn dbColumn = new DbColumn();
            // 遍历 columnMap，将其映射到 DbColumn
            dbColumn.setColName(MapUtils.getString(columnMap, "columnName"));
            String columnType = MapUtils.getString(columnMap, "columnType");
            switch (type) {
                case 1:
                    ToTableColumnsUtils.excel(columnType, dbColumn);
                    break;
                case 2:
                    ToTableColumnsUtils.kafka(columnType, dbColumn);
                    break;
                default:
                    throw new ServiceException("暂不支持该类型！");
            }
            // 转换 pkFlag 和 nullableFlag 字段
            dbColumn.setColKey(false);  // "1" 是主键，"0" 不是
            dbColumn.setNullable(true);  // "1" 是可空，"0" 不是
            dbColumn.setColPosition(i.get());
            i.getAndSet(i.get() + 1);
            return dbColumn;
        }).collect(Collectors.toList());
    }

    @Override
    public tech.qiantong.qdata.common.database.core.PageResult<JSONObject> executeSqlQuery(DaDatasourcePageReqVO daDatasource) {
        String sqlText = decryptSqlText(daDatasource.getSqlText());
        DbQuery dbQuery = getDbQuery(daDatasource);
        int[] paging = getPagingParameters(daDatasource);
        // paging 数组中：paging[0] 为 offset，paging[1] 为 pageSize
        tech.qiantong.qdata.common.database.core.PageResult<Map<String, Object>> mapPageResult = dbQuery.queryByPage(sqlText, paging[0], paging[1]);
        dbQuery.close();
        List<JSONObject> data = com.alibaba.fastjson.JSONArray.parseArray(com.alibaba.fastjson.JSON.toJSONString(mapPageResult.getData(), new ValueFilter() {
            @Override
            public Object process(Object o, String s, Object o1) {
                if (o1 instanceof Long) {
                    return String.valueOf(o1);
                }
                return o1;
            }
        }), JSONObject.class);


        return new tech.qiantong.qdata.common.database.core.PageResult(mapPageResult.getTotal(), data);
    }

    @SneakyThrows
    @Override
    public void exportSqlQueryResult(HttpServletResponse response, DaDatasourcePageReqVO daDatasource) {
        String sqlText = decryptSqlText(daDatasource.getSqlText());
        DbQuery dbQuery = getDbQuery(daDatasource);
        int[] paging = getPagingParameters(daDatasource);
        tech.qiantong.qdata.common.database.core.PageResult<Map<String, Object>> result = dbQuery.queryByPage(sqlText, paging[0], paging[1]);
        dbQuery.close();
        List<Map<String, Object>> dataList = result.getData();
        // Remove the ROW_ID field from each record
        dataList.forEach(map -> map.remove("ROW_ID"));
        String schemeName = "导出第" + paging[2] + "页数据-" + IdUtil.simpleUUID();
        exportByList(response, dataList, schemeName);
    }

    @Override
    public List<DbColumn> sqlParse(String sourceId, String sqlText) {
//        Statement stmt;
//        try {
//            stmt = CCJSqlParserUtil.parse(sqlText);
//        } catch (JSQLParserException e) {
//            throw new ServiceException("SQL语法有问题，解析出错");
//        }
        sqlText = "SELECT qdata_sql_parse.* FROM ( " + sqlText + " ) qdata_sql_parse WHERE 1=0";
        // Query datasource info
        DaDatasourceRespDTO datasourceById = this.getDatasourceById(Long.valueOf(sourceId));
        DbQueryProperty dbQueryProperty = new DbQueryProperty(datasourceById.getDatasourceType(), datasourceById.getIp(), datasourceById.getPort(), datasourceById.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        try {
            return dbQuery.getColumnsByQuerySql(sqlText);
        } catch (Exception e) {
            // 捕获数据库原生语法异常，统一对外返回提示
            throw new ServiceException("SQL语法有问题，解析出错");
        }
    }

    @Override
    public List<FileInfo> getAssetFiles(Long datasourceId, String path, Boolean isDirectory) {
        DbQuery dbQuery = this.buildDbQuery(datasourceId);
        try {
            return dbQuery.getFiles(path, isDirectory);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public FileStatistics getFileStatistics(Long datasourceId, String rootPath) {
        DbQuery dbQuery = this.buildDbQuery(datasourceId);
        try {
            return dbQuery.getFileStatistics(rootPath);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public void uploadFile(Long datasourceId, String path, MultipartFile file) {
        DbQuery dbQuery = this.buildDbQuery(datasourceId);
        try {
            dbQuery.uploadFile(path, file);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public void downloadFile(Long datasourceId, String path, OutputStream outputStream) {
        DbQuery dbQuery = this.buildDbQuery(datasourceId);
        try {
            dbQuery.downloadFile(path, outputStream);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public void deleteFile(Long datasourceId, String path, Boolean directory) {
        DbQuery dbQuery = this.buildDbQuery(datasourceId);
        try {
            dbQuery.deleteFile(path, directory);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public void renameFile(Long datasourceId, String oldPath, String newPath) {
        DbQuery dbQuery = this.buildDbQuery(datasourceId);
        try {
            dbQuery.renameFile(oldPath, newPath);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public void createDirectory(Long datasourceId, String path) {
        DbQuery dbQuery = this.buildDbQuery(datasourceId);
        try {
            dbQuery.createDirectory(path);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public Long getRemainingStorage(Long datasourceId) {
        DbQuery dbQuery = this.buildDbQuery(datasourceId);
        try {
            return dbQuery.getRemainingStorage();
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public Boolean editDatasourceStatus(Long datasourceId, Long status) {
        //判断是否为启用
        if (status == 1 && !clientTest(datasourceId)) {
            throw new ServiceException("连接测试未通过，暂无法启用。请检查连接配置后重试。",10001);
        }
        return this.update(Wrappers.lambdaUpdate(DaDatasourceDO.class)
                .eq(DaDatasourceDO::getId, datasourceId)
                .set(DaDatasourceDO::getValidFlag, status));
    }

    @Override
    public tech.qiantong.qdata.common.database.core.PageResult<JSONObject> executeSqlQuery(DaDatasourcePageReqVO daDatasource, Long userId) {
        String sqlText = decryptSqlText(daDatasource.getSqlText());
        DbQuery dbQuery = getDbQuery(daDatasource);
        int[] paging = getPagingParameters(daDatasource);
        // paging 数组中：paging[0] 为 offset，paging[1] 为 pageSize
        tech.qiantong.qdata.common.database.core.PageResult<Map<String, Object>> mapPageResult = dbQuery.queryByPage(sqlText, paging[0], paging[1]);
        dbQuery.close();
        //截取 sqlText 点后所有内容
        String tableName = sqlText.substring(sqlText.lastIndexOf(".") + 1);
        List<DaAssetDO> daAssetDOList = daAssetService.getDaAssetByDataSourceId(daDatasource.getId(), tableName);
        //判断是否存在资产
        if (!CollectionUtils.isEmpty(daAssetDOList)) {
            Long assetId = daAssetDOList.get(0).getId();
            //"1.数据资产 2.数据查询 3.数据服务"
            List<Map<String, Object>> maps = daAssetService.dataMaskings(assetId, mapPageResult.getData(), userId, "2");
            mapPageResult.setData(maps);
        }
        List<JSONObject> data = com.alibaba.fastjson.JSONArray.parseArray(com.alibaba.fastjson.JSON.toJSONString(mapPageResult.getData(), new ValueFilter() {
            @Override
            public Object process(Object o, String s, Object o1) {
                if (o1 instanceof Long) {
                    return String.valueOf(o1);
                }
                return o1;
            }
        }), JSONObject.class);

        return new tech.qiantong.qdata.common.database.core.PageResult(mapPageResult.getTotal(), data);
    }

    @Override
    public tech.qiantong.qdata.common.database.core.PageResult<JSONObject> executeQuery(DaDatasourcePageReqVO datasourcePageReqVO) {
        if (datasourcePageReqVO == null || datasourcePageReqVO.getId() == null) {
            throw new DataQueryException("数据源ID不能为空");
        }
        if (StringUtils.isBlank(datasourcePageReqVO.getTableName())) {
            throw new DataQueryException("表名不能为空");
        }
        if ((datasourcePageReqVO.getPageNum() != null && datasourcePageReqVO.getPageNum() < 1)
                || (datasourcePageReqVO.getPageSize() != null && datasourcePageReqVO.getPageSize() < 1)) {
            throw new DataQueryException("页码和每页条数必须大于零");
        }
        DaDatasourceRespDTO datasource = this.getDatasourceById(datasourcePageReqVO.getId());
        if (datasource == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }
        DbQueryProperty property = new DbQueryProperty(datasource.getDatasourceType(), datasource.getIp(),
                datasource.getPort(), datasource.getDatasourceConfig());
        // 与表列表接口保持一致：库名映射 dbName，模式名映射 sid。
        if (StringUtils.isNotBlank(datasourcePageReqVO.getDbName())) {
            property.setDbName(datasourcePageReqVO.getDbName());
        }
        if (StringUtils.isNotBlank(datasourcePageReqVO.getSchemaName())) {
            property.setSid(datasourcePageReqVO.getSchemaName());
        }
        DbDialect dialect = datasource.getDialect();
        if (dialect == null) {
            throw new DataQueryException("数据源未配置数据库类型");
        }
        String tableName = dialect.getTableName(property, datasourcePageReqVO.getTableName());
        // 部分方言的 getTableName 不读取 sid，显式限定模式以避免查询默认模式下的同名表。
        if (StringUtils.isNotBlank(datasourcePageReqVO.getSchemaName())) {
            tableName = dialect.quoteIdentifier(datasourcePageReqVO.getSchemaName()) + "."
                    + dialect.quoteIdentifier(datasourcePageReqVO.getTableName());
        }
        int pageSize = datasourcePageReqVO.getPageSize() == null ? 20 : datasourcePageReqVO.getPageSize();
        int pageNum = datasourcePageReqVO.getPageNum() == null ? 1 : datasourcePageReqVO.getPageNum();
        long offset = (long) (pageNum - 1) * pageSize;
        DbQuery dbQuery = dataSourceFactory.createDbQuery(property);
        try {
            if (!dbQuery.valid()) {
                throw new DataQueryException("数据库连接失败");
            }
            tech.qiantong.qdata.common.database.core.PageResult<Map<String, Object>> mapPageResult =
                    dbQuery.queryByPage("SELECT * FROM " + tableName, offset, pageSize);
            // 沿用 SQL 查询接口的序列化规则，避免前端丢失 Long 类型数值精度。
            List<JSONObject> data = com.alibaba.fastjson.JSONArray.parseArray(
                    com.alibaba.fastjson.JSON.toJSONString(mapPageResult.getData(), (ValueFilter) (object, name, value) -> {
                        if (value instanceof Long) {
                            return String.valueOf(value);
                        }
                        return value;
                    }), JSONObject.class);
            return new tech.qiantong.qdata.common.database.core.PageResult<>(mapPageResult.getTotal(), data);
        } finally {
            dbQuery.close();
        }
    }

    @Override
    public DaDatasourceRespDTO getDppDatasource(Long projectId, Long datasourceId) {
        if (projectId == null || datasourceId == null) {
            return null;
        }
        DaDatasourceProjectRelDO relation = new DaDatasourceProjectRelDO();
        relation.setProjectId(projectId);
        relation.setDatasourceId(datasourceId);
        if (daDatasourceProjectRelService.getJoinProjectAndDatasource(relation).stream()
                .noneMatch(row -> Boolean.TRUE.equals(row.getValidFlag()))) {
            return null;
        }
        DaDatasourceRespDTO datasource = getDatasourceById(datasourceId);
        return datasource != null && Boolean.TRUE.equals(datasource.getValidFlag()) ? datasource : null;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Map<String, DaSyncTableRespDTO> getSyncTableMetadata(Long projectId, Long datasourceId, String database,
                                                              String schema, List<String> tableNames) {
        DaDatasourceRespDTO datasource = getDppDatasource(projectId, datasourceId);
        if (datasource == null || !DatabaseUtil.isSyncIdentifier(database)
                || (schema != null && !DatabaseUtil.isSyncIdentifier(schema))) {
            throw new DataQueryException("数据源不可用或库、模式名称无效");
        }
        if (tableNames != null && !tableNames.stream().allMatch(DatabaseUtil::isSyncIdentifier)) {
            throw new DataQueryException("表名不受支持");
        }
        DbQueryProperty property = datasource.getDbQueryProperty();
        DbType type = DbType.getDbType(property.getDbType());
        // Oracle、达梦等方言按属主查询，连接服务名仍取平台配置。
        boolean owner = type == DbType.ORACLE || type == DbType.ORACLE_12C || type == DbType.DM8
                || type == DbType.OCEAN_BASE_ORACLE;
        if (!owner) {
            // openGauss 方言优先使用完整 JDBC 地址，跨库时同时修正地址中的库名。
            if (type == DbType.OPEN_GAUSS && StringUtils.isNotBlank(property.getJdbcUrl())
                    && !database.equals(property.getDbName())) {
                String url = property.getJdbcUrl();
                int properties = url.indexOf('?');
                property.setJdbcUrl("jdbc:opengauss://" + property.getHost() + ":" + property.getPort() + "/" + database
                        + (properties < 0 ? "" : url.substring(properties)));
            }
            property.setDbName(database);
        }
        if (schema != null && !owner) {
            property.setSid(schema);
            property.setSchema(schema);
        }
        DbQuery query = dataSourceFactory.createDbQuery(property);
        try {
            if (!query.valid()) {
                throw new DataQueryException("数据库连接失败");
            }
            if (owner) {
                property.setDbName(schema == null ? database : schema);
            }
            Set<String> selected = tableNames == null ? null : new HashSet<>(tableNames);
            List<String> names = query.getTables(property, false, false).stream()
                    .filter(table -> !"VIEW".equalsIgnoreCase(table.getTableType()))
                    .map(DbTable::getTableName)
                    .filter(name -> selected == null || selected.contains(name))
                    .distinct().sorted().collect(Collectors.toList());
            Map<String, DaSyncTableRespDTO> result = new LinkedHashMap<>();
            // 避免超过方言的 IN 参数数量上限，查询失败不能当作无主键处理。
            for (int from = 0; from < names.size(); from += 500) {
                List<String> batch = names.subList(from, Math.min(from + 500, names.size()));
                Map<String, List<String>> keys = query.getPrimaryKeys(property, batch);
                for (String name : batch) {
                    if (keys.get(name) == null) {
                        throw new DataQueryException("表主键信息读取不完整");
                    }
                    DaSyncTableRespDTO table = new DaSyncTableRespDTO();
                    table.setPrimaryKeys(keys.get(name));
                    result.put(name, table);
                }
            }
            List<String> keyed = names.stream().filter(name -> !result.get(name).getPrimaryKeys().isEmpty())
                    .collect(Collectors.toList());
            if (keyed.isEmpty()) {
                return result;
            }
            if (!keyed.stream().allMatch(DatabaseUtil::isSyncIdentifier)) {
                throw new DataQueryException("表名不受支持");
            }
            // 整库按方言批量查列。仅选单表或方言未实现整库列查询时使用已核验的实际表名。
            if (keyed.size() > 1 && StringUtils.isNotBlank(DialectFactory.getDialect(type).getDbColumns(property))) {
                for (DbColumn column : query.getDbColumns(property)) {
                    DaSyncTableRespDTO table = result.get(column.getTableName());
                    if (table != null && !table.getPrimaryKeys().isEmpty()) {
                        table.getColumns().add(column);
                    }
                }
            }
            for (String name : keyed) {
                DaSyncTableRespDTO table = result.get(name);
                if (table.getColumns().isEmpty()) {
                    table.setColumns(query.getTableColumns(property, name));
                }
                if (table.getColumns() == null || table.getColumns().isEmpty()) {
                    throw new DataQueryException("表字段信息读取不完整");
                }
            }
            return result;
        } finally {
            query.close();
        }
    }

    @Override
    public List<List<String>> listQueryPrimaryKeys(DaDatasourcePrimaryKeysListReqVO daDatasourcePkListReqVO) {
        if (daDatasourcePkListReqVO == null || daDatasourcePkListReqVO.getId() == null) {
            throw new DataQueryException("数据源ID不能为空");
        }
        List<String> tableNames = daDatasourcePkListReqVO.getTableNameList();
        if (CollectionUtils.isEmpty(tableNames)) {
            return Collections.emptyList();
        }
        for (String tableName : tableNames) {
            if (StringUtils.isBlank(tableName)) {
                throw new DataQueryException("表名不能为空");
            }
        }
        DaDatasourceDO datasource = this.getDaDatasourceById(daDatasourcePkListReqVO.getId());
        if (datasource == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }
        DbQueryProperty property = new DbQueryProperty(datasource.getDatasourceType(), datasource.getIp(),
                datasource.getPort(), datasource.getDatasourceConfig());
        // 与表列表查询保持一致，使用请求指定的数据库和模式。
        if (StringUtils.isNotBlank(daDatasourcePkListReqVO.getDbName())) {
            property.setDbName(daDatasourcePkListReqVO.getDbName());
        }
        if (StringUtils.isNotBlank(daDatasourcePkListReqVO.getSchemaName())) {
            property.setSid(daDatasourcePkListReqVO.getSchemaName());
        }
        DbQuery dbQuery = dataSourceFactory.createDbQuery(property);
        try {
            if (!dbQuery.valid()) {
                throw new DataQueryException("数据库连接失败");
            }
            Map<String, List<String>> primaryKeys = dbQuery.getPrimaryKeys(property, tableNames);
            List<List<String>> result = new ArrayList<>(tableNames.size());
            // 保留请求中的表顺序，无主键的表也保留位置。
            for (String tableName : tableNames) {
                List<String> keys = primaryKeys.get(tableName);
                result.add(keys == null ? Collections.emptyList() : keys);
            }
            return result;
        } finally {
            dbQuery.close();
        }
    }

    /**
     * Decrypt the incoming SQL statement
     */
    private String decryptSqlText(String encryptedSqlText) {
        String sqlText = "";
        try {
            //            sqlText =  encryptedSqlText;
            sqlText = AesEncryptUtil.desEncrypt(encryptedSqlText).trim();
        } catch (Exception e) {
            throw new RuntimeException("执行语句解密异常，请联系管理员！", e);
        }

        if (sqlText == null || sqlText.isEmpty()) {
            throw new DataQueryException("SQL语句不能为空");
        }

        // Check if the separator ';' is present
        int semicolonCount = sqlText.length() - sqlText.replace(";", "").length();
        if (semicolonCount > 0) {
            int firstIndex = sqlText.indexOf(";");
            int lastIndex = sqlText.lastIndexOf(";");
            // If ';' does not appear only at the end, consider it as multiple SQL statements
            if (firstIndex != lastIndex || lastIndex != sqlText.length() - 1) {
                throw new DataQueryException("仅支持单个查询SQL语句，不允许存在多个语句或中间使用';'分隔");
            }
            // Remove the trailing ';'
            sqlText = sqlText.substring(0, sqlText.length() - 1).trim();
            if (sqlText.contains(";")) {
                throw new DataQueryException("仅支持单个查询SQL语句，不允许存在多个语句或中间使用';'分隔");
            }
        }

        // Ensure the SQL starts with "select" (case-insensitive)
        if (!sqlText.toLowerCase().startsWith("select")) {
            throw new DataQueryException("仅允许执行查询操作的SQL语句");
        }

        // Further check for non-query SQL identifiers
        validateQueryOnly(sqlText);

        return sqlText;
    }


    /**
     * Check the SQL statement for non-query operation keywords.
     * To avoid false positives, strip string literals from the SQL first, then check via regex.
     */
    private void validateQueryOnly(String sqlText) {
        // Remove string constants from the SQL to avoid false positives caused by sensitive words in strings
        String withoutStringLiterals = sqlText.replaceAll("'[^']*'", "");
        // Define disallowed keywords (whole-word match, case-insensitive)
        String[] forbiddenKeywords = {"insert", "update", "delete", "create", "drop", "alter", "truncate", "exec", "execute", "merge"};
        String lowerSql = withoutStringLiterals.toLowerCase();

        for (String keyword : forbiddenKeywords) {
            // \b ensures keyword boundary matching, avoiding partial field name matches
            if (Pattern.compile("\\b" + keyword + "\\b").matcher(lowerSql).find()) {
                throw new DataQueryException("SQL语句中包含非查询操作标识: " + keyword);
            }
        }
    }

    /**
     * Get a DbQuery object based on the datasource ID in the request
     */
    private DbQuery getDbQuery(DaDatasourcePageReqVO daDatasource) {
        DaDatasourceDO datasource = this.getDaDatasourceById(daDatasource.getId());
        if (datasource == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }
        DbQueryProperty property = new DbQueryProperty(datasource.getDatasourceType(), datasource.getIp(), datasource.getPort(), datasource.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(property);
        if (!dbQuery.valid()) {
            throw new DataQueryException("数据库连接失败");
        }
        return dbQuery;
    }

    /**
     * Get paging parameters: returns an int array where
     * paging[0] is offset,
     * paging[1] is pageSize,
     * paging[2] is pageNum (used for displaying page number during export)
     */
    private int[] getPagingParameters(DaDatasourcePageReqVO daDatasource) {
        int pageSize = daDatasource.getPageSize() != null ? daDatasource.getPageSize() : 20;
        int pageNum = daDatasource.getPageNum() != null ? daDatasource.getPageNum() : 1;
        int offset = pageNum > 0 ? (pageNum - 1) * pageSize : 0;
        return new int[]{offset, pageSize, pageNum};
    }

    @SneakyThrows
    private static void exportByList(HttpServletResponse response, List<Map<String, Object>> dataList, String tableName) {
        if (dataList == null) {
            throw new RuntimeException("暂无表单信息");
        }

        // （新增）生成水印文案：数据水印：UUID
        String watermarkText = "数据水印：" + UUID.randomUUID();

        // Get all column names from the first row as the order
        Map<String, Object> firstRow = dataList.get(0);
        // Use a Set to ensure column name uniqueness
        List<String> order = new ArrayList<>(firstRow.keySet());

        //1. Create workbook
        XSSFWorkbook workbook = new XSSFWorkbook();

        //Header field font
        XSSFFont headFont = workbook.createFont();
        //Font height
        headFont.setFontHeightInPoints((short) 24);
        //Font
        headFont.setFontName("宋体");
        headFont.setBold(true);
        // Set cell style
        XSSFCellStyle headCellStyle = workbook.createCellStyle();
        headCellStyle.setFont(headFont);
        //Horizontal alignment: center
        headCellStyle.setAlignment(HorizontalAlignment.CENTER);
        //Vertical alignment: center
        headCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headCellStyle.setWrapText(true);

        //Annotation/markup font
        XSSFFont font = workbook.createFont();
        //Font height
        font.setFontHeightInPoints((short) 11);
        //Font
        font.setFontName("宋体");

        //Column style
        XSSFCellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setFont(font);
        //Horizontal alignment: center
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        //Vertical alignment: center
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellStyle.setWrapText(true);

        //2. Create worksheet
        XSSFSheet sheet = workbook.createSheet(tableName);
        // （新增）应用背景水印 + 基础保护
        applySheetWatermarkAndProtect(sheet, workbook, watermarkText);

        //Freeze the first row
        sheet.createFreezePane(0, 1, 0, 1);

        //3. Create header row
        XSSFRow row = sheet.createRow(0);
        row.setHeight((short) (2 * 200));

        int index = 0;
        for (String key : order) {
            //Set default width
            sheet.setColumnWidth(index, 25 * 256);
            XSSFCell labelCell = row.createCell(index);
            labelCell.setCellStyle(cellStyle);
            labelCell.setCellValue(key);
            index++;
        }

        //4. Data rows
        for (int i = 0; i < dataList.size(); i++) {
            Map<String, Object> map = dataList.get(i);
            //Data row
            XSSFRow dataRow = sheet.createRow(i + 1);
            dataRow.setHeight((short) (4 * 200));
            int columnIndex = 0;
            for (String key : order) {
                Object valueObj = map.get(key);
                String value = "";
                if (valueObj instanceof Date) {
                    // If it is a date type, convert to a fixed-format string
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    value = dateFormat.format((Date) valueObj);
                } else {
                    value = String.valueOf(valueObj);
                }
                XSSFCell labelCell = dataRow.createCell(columnIndex);
                labelCell.setCellStyle(cellStyle);
                labelCell.setCellValue(value);
                columnIndex++;
            }
        }

        if (response != null) {
            //5. Output stream - write to output
            ByteArrayOutputStream baos = null;
            try {
                baos = new ByteArrayOutputStream();
                workbook.write(baos);
                baos.flush();
                byte[] aa = baos.toByteArray();
                response.setCharacterEncoding("UTF-8");
                response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(tableName + ".xls", "UTF-8"));
                response.setHeader("Content-Type", "application/vnd.ms-excel");
                response.setCharacterEncoding("UTF-8");
                response.getOutputStream().write(aa);
                response.setContentLength(aa.length);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("系统错误");
            } finally {
                if (response.getOutputStream() != null) {
                    response.getOutputStream().flush();
                }
                //6. Flush the stream and release resources
                if (baos != null) {
                    baos.flush();
                    baos.close();
                }
                //Close resources
                workbook.close();
            }
        }
    }

    private static void applySheetWatermarkAndProtect(XSSFSheet sheet, XSSFWorkbook workbook, String watermarkText) {
        try {
            // 生成水印图片
            byte[] png = createWatermarkPng(watermarkText, 400, 300);

            // 添加图片到 workbook
            int pictureIdx = workbook.addPicture(png, Workbook.PICTURE_TYPE_PNG);

            // 创建绘图管理器
            XSSFDrawing drawing = sheet.createDrawingPatriarch();

            // 循环平铺添加（约3x3铺满整个表格）
            for (int x = 0; x < 3; x++) {
                for (int y = 0; y < 3; y++) {
                    XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, (short) (x * 5), y * 20, (short) ((x + 1) * 5), (y + 1) * 20);
                    drawing.createPicture(anchor, pictureIdx);
                }
            }

            // 启用保护（防止轻易删除水印）
            sheet.protectSheet("wm");
            sheet.lockSelectLockedCells(true);
            sheet.lockSelectUnlockedCells(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static byte[] createWatermarkPng(String text, int width, int height) throws IOException {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 背景透明
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, width, height);
        g.setComposite(AlphaComposite.SrcOver);

        // 灰色半透明
        Color color = new Color(0, 0, 0, 38);
        g.setColor(color);
        Font font = new Font("宋体", Font.BOLD | Font.ITALIC, 15);
        g.setFont(font);

        // 旋转 -30°
        g.rotate(-Math.toRadians(30), width / 2.0, height / 2.0);
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(text);
        int textH = fm.getHeight();

        // 居中绘制
        g.drawString(text, (width - textW) / 2, (height + textH) / 2);
        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }

    @Override
    public List<DbName> getDatabaseListByDatasourceId(Long id) {
        DaDatasourceRespDTO datasource = this.getDatasourceById(id);
        if (datasource == null) {
            throw new DataQueryException("数据源详情信息查询失败");
        }

        DbQueryProperty baseProperty = new DbQueryProperty(datasource.getDatasourceType(), datasource.getIp(), datasource.getPort(), datasource.getDatasourceConfig());

        // 1. First get the top-level databases
        List<DbName> dbNames;
        DbQuery rootQuery = dataSourceFactory.createDbQuery(baseProperty);
        try {
            if (!rootQuery.valid()) {
                throw new DataQueryException("数据库连接失败");
            }
            dbNames = rootQuery.getDbNames(null);
        } finally {
            rootQuery.close();
        }

        if (CollectionUtils.isEmpty(dbNames)) {
            return dbNames;
        }

        // Single-level structure, return directly
        if (dbNames.get(0).getLevel() == 1 && dbNames.get(0).getTotalLevels() == 1) {
            return dbNames;
        }

        // 2. Iteratively load child databases
        for (DbName dbName : dbNames) {

            // Kingbase / PostgreSQL need to switch dbName
            DbQueryProperty childProperty = baseProperty;
            if (isDatabaseSchemaType(baseProperty.getDbType())) {

                childProperty = baseProperty.copy();
                childProperty.setDbName(dbName.getDbName());
            }

            DbQuery childQuery = dataSourceFactory.createDbQuery(childProperty);
            try {
                if (!childQuery.valid()) {
                    // Does not affect the whole, skip current node directly
                    continue;
                }
                List<DbName> children = childQuery.getDbNames(dbName);
                dbName.setChildren(children);
            } catch (Exception e) {
                // Optional: log the error
                // log.warn("获取数据库 {} 子级失败", dbName.getDbName(), e);
            } finally {
                childQuery.close();
            }
        }

        return dbNames;
    }

    @Override
    public List<DaDatasourceRespDTO> getDatabaseListByIds(List<Long> ids) {
        List<DaDatasourceDO> daDatasourceDOS = daDatasourceMapper.selectBatchIds(ids);
        return BeanUtils.toBean(daDatasourceDOS, DaDatasourceRespDTO.class);
    }


    private boolean isDatabaseSchemaType(String dbType) {
        return DbType.KINGBASE8.getDb().equals(dbType)
                || DbType.POSTGRE_SQL.getDb().equals(dbType)
                || DbType.SQL_SERVER.getDb().equals(dbType)
                || DbType.SQL_SERVER2008.getDb().equals(dbType)
                || DbType.DB2.getDb().equals(dbType)
                || DbType.OSCAR.getDb().equals(dbType)
                || DbType.GBase.getDb().equals(dbType);
    }

}
