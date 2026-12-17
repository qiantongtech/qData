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

package tech.qiantong.qdata.module.mdm.service.push.impl;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.mdm.api.push.enums.*;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.*;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushColumnMappingDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelMapper;
import tech.qiantong.qdata.module.mdm.dal.mapper.push.MdmPushMapper;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushColumnMappingService;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushInstanceLogService;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushInstanceService;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushService;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

/**
 * 主数据推送Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmPushServiceImpl extends ServiceImpl<MdmPushMapper, MdmPushDO> implements IMdmPushService {
    @Resource
    private MdmPushMapper mdmPushMapper;

    @Resource
    private IMdmPushColumnMappingService mdmPushColumnMappingService;

    @Resource
    private MdmModelMapper mdmModelMapper;

    @Resource
    private IMdmPushInstanceService mdmPushInstanceService;

    @Resource
    private IMdmPushInstanceLogService mdmPushInstanceLogService;

    @Resource
    private IDaDatasourceApiService daDatasourceApiService;

    @Resource
    private DataSourceFactory dataSourceFactory;

    @Override
    public PageResult<MdmPushRespVO> getMdmPushPage(MdmPushPageReqVO pageReqVO) {
        return mdmPushMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMdmPush(MdmPushSaveReqVO createReqVO) {
        MdmPushDO dictType = BeanUtils.toBean(createReqVO, MdmPushDO.class);
        mdmPushMapper.insert(dictType);
        //保存映射字段
        List<MdmPushColumnMappingDO> columnMappingDOList = BeanUtils.toBean(createReqVO.getColumnList(), MdmPushColumnMappingDO.class);
        for (MdmPushColumnMappingDO mdmPushColumnMappingDO : columnMappingDOList) {
            mdmPushColumnMappingDO.setPushId(dictType.getId());
            mdmPushColumnMappingDO.setModelId(createReqVO.getModelId());
            mdmPushColumnMappingDO.setModelCode(createReqVO.getModelCode());
        }
        mdmPushColumnMappingService.saveBatch(columnMappingDOList);
        return dictType.getId();
    }

    @Override
    public int updateMdmPush(MdmPushSaveReqVO updateReqVO) {
        // 相关校验

        // 更新主数据推送
        MdmPushDO updateObj = BeanUtils.toBean(updateReqVO, MdmPushDO.class);

        if (updateReqVO.getColumnList() != null && updateReqVO.getColumnList().size() > 0) {
            //删除原有映射字段
            mdmPushColumnMappingService.removeByPushId(updateReqVO.getId());

            //保存映射字段
            List<MdmPushColumnMappingDO> columnMappingDOList = BeanUtils.toBean(updateReqVO.getColumnList(), MdmPushColumnMappingDO.class);
            for (MdmPushColumnMappingDO mdmPushColumnMappingDO : columnMappingDOList) {
                mdmPushColumnMappingDO.setId(null);
                mdmPushColumnMappingDO.setPushId(updateObj.getId());
                mdmPushColumnMappingDO.setModelId(updateObj.getModelId());
                mdmPushColumnMappingDO.setModelCode(updateObj.getModelCode());
            }

            mdmPushColumnMappingService.saveBatch(columnMappingDOList);
        }
        return mdmPushMapper.updateById(updateObj);
    }

    @Override
    public int removeMdmPush(Collection<Long> idList) {
        // 批量删除主数据推送
        return mdmPushMapper.deleteBatchIds(idList);
    }

    @Override
    public MdmPushDO getMdmPushById(Long id) {
        MPJLambdaWrapperX<MdmPushDO> lambdaWrapper = new MPJLambdaWrapperX<>();

        String joinPushStr = "(SELECT\n"
                + "                ti1.PUSH_ID, ti1.CREATE_TIME, ti1.PUSH_SCOPE, ti1.PUSH_MODE,"
                + "                ti1.PUSH_TIME , ti1.PUSH_RESULT, ti1.TOTAL_COUNT, ti1.SUCCESS_COUNT , ti1.FAIL_COUNT , ti1.FAIL_CAUSE \n"
                + "            FROM\n"
                + "                MDM_PUSH_INSTANCE ti1\n"
                + "                JOIN (\n" + "                    SELECT\n"
                + "                        ti2.PUSH_ID,MAX(ti2.CREATE_TIME) AS CREATE_TIME\n"
                + "                    FROM\n"
                + "                        MDM_PUSH_INSTANCE ti2\n"
                + "                    WHERE\n"
                + "                        ti2.DEL_FLAG = '0'\n"
                + "                    GROUP BY ti2.PUSH_ID\n" + "                ) maxData ON maxData.PUSH_ID = ti1.PUSH_ID AND maxData.CREATE_TIME = ti1.CREATE_TIME\n"
                + "            WHERE\n"
                + "                ti1.DEL_FLAG = '0') ti ON ti.PUSH_ID = t.ID";

        lambdaWrapper.selectAll(MdmPushDO.class)
                .select("u.PHONENUMBER AS createPhoneNumber",
                        "ti.PUSH_TIME AS lastPushTime",
                        "ti.TOTAL_COUNT AS lastPushTotalCount",
                        "ti.SUCCESS_COUNT AS lastPushSuccessCount",
                        "ti.FAIL_COUNT AS lastPushFailCount",
                        "ti.FAIL_CAUSE AS lastPushFailCause",
                        "ti.PUSH_RESULT AS lastPushResult")
                .selectAs(MdmModelDO::getName, "modelName")
                .selectAs(MdmModelDO::getTableName, "tableName")
                .selectAs(MdmModelDO::getTableComment, "tableComment")
                .leftJoin("SYSTEM_USER u on t.CREATOR_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .leftJoin(joinPushStr)
                .leftJoin(MdmModelDO.class, "m", MdmModelDO::getId, MdmPushDO::getModelId)
                .eq(MdmPushDO::getId, id);
        return mdmPushMapper.selectOne(lambdaWrapper);
    }

    @Override
    public List<MdmPushDO> getMdmPushList() {
        return mdmPushMapper.selectList();
    }

    @Override
    public Map<Long, MdmPushDO> getMdmPushMap() {
        List<MdmPushDO> mdmPushList = mdmPushMapper.selectList();
        return mdmPushList.stream().collect(Collectors.toMap(MdmPushDO::getId, mdmPushDO -> mdmPushDO,
                // 保留已存在的值
                (existing, replacement) -> existing));
    }


    /**
     * 导入主数据推送数据
     *
     * @param importExcelList 主数据推送数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmPush(List<MdmPushRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmPushRespVO respVO : importExcelList) {
            try {
                MdmPushDO mdmPushDO = BeanUtils.toBean(respVO, MdmPushDO.class);
                Long mdmPushId = respVO.getId();
                if (isUpdateSupport) {
                    if (mdmPushId != null) {
                        MdmPushDO existingMdmPush = mdmPushMapper.selectById(mdmPushId);
                        if (existingMdmPush != null) {
                            mdmPushMapper.updateById(mdmPushDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmPushId + " 的主数据推送记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmPushId + " 的主数据推送记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmPushDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmPushId);
                    MdmPushDO existingMdmPush = mdmPushMapper.selectOne(queryWrapper);
                    if (existingMdmPush == null) {
                        mdmPushMapper.insert(mdmPushDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmPushId + " 的主数据推送记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmPushId + " 的主数据推送记录已存在。");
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
    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    public List<MdmPushDO> listByModelIdAndPushMode(Long modelId, String pushMode) {
        return this.list(Wrappers.lambdaQuery(MdmPushDO.class)
                .eq(MdmPushDO::getModelId, modelId)
                .eq(MdmPushDO::getPushMode, pushMode));
    }

    @Override
    public void push(Long id, MdmPushTriggerTypeEnum triggerType) {
        //获取推送信息
        MdmPushDO mdmPush = this.getMdmPushById(id);
        if (mdmPush == null) {
            throw new ServiceException("订阅信息不存在！");
        }
        //判断状态是否为无效
        if (!mdmPush.getValidFlag()) {
            throw new ServiceException("当前状态无法进行推送！");
        }
        //判断是否不为为推送模式
        if (!StringUtils.equals(MdmPushModeEnum.FULL.getValue(), mdmPush.getPushMode())) {
            throw new ServiceException("当前订阅的推送模式非全量！");
        }

        //获取映射字段
        List<MdmPushColumnMappingDO> columnMappingList = mdmPushColumnMappingService.listByPushId(mdmPush.getId());
        columnMappingList = columnMappingList.stream()
                .filter(e -> StringUtils.equals(MdmPushFlagEnum.YES.getValue(), e.getPushFlag()))
                .collect(Collectors.toList());
        if (columnMappingList.size() == 0) {
            throw new ServiceException("订阅映射可推送字段为空！");
        }

        //查询实体模型信息
        MdmModelDO mdmModel = mdmModelMapper.selectById(mdmPush.getModelId());
        if (mdmModel == null) {
            throw new ServiceException("订阅主数据对象不存在！");
        }

        //查询数据
        Long datasourceId = mdmModel.getDatasourceId();
        //获取数据源信息
        DaDatasourceRespDTO daDatasource = daDatasourceApiService.getDatasourceById(datasourceId);
        if (daDatasource == null) {
            throw new ServiceException("数据源信息不存在！");
        }
        DbDialect dbDialect = daDatasource.getDialect();
        DbQueryProperty dbQueryProperty = daDatasource.getDbQueryProperty();
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        //拼接查询sql
        String sql = dbDialect.buildQuerySqlFields(columnMappingList.stream()
                .map(e -> e.toDbColumn())
                .collect(Collectors.toList()), mdmModel.getTableName(), dbQueryProperty);

        // 添加 DEL_FLAG = '0' 固定条件
        sql += " WHERE " + MdmDataFlagEnum.DEL_FLAG.getColumn() + " = '0'";
        // 推送范围为启用数据时，添加 VALID_FLAG = '1' 条件
        if (StringUtils.equals(MdmPushScopeEnum.ENABLED.getValue(), mdmPush.getPushScope())) {
            sql += " AND " + MdmDataFlagEnum.VALID_FLAG.getColumn() + " = '1'";
        }
        List<Map<String, Object>> dataList = dbQuery.queryList(sql);
        //转为key忽略大小的list<map>
        if (dataList.size() > 0) {
            dataList = dataList.stream().map(oldMap -> {
                Map<String, Object> newMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
                newMap.putAll(oldMap); // 导入数据
                return newMap;
            }).collect(Collectors.toList());
        }
        push(mdmPush, triggerType, dataList, columnMappingList);
    }

    /**
     * 推送数据
     *
     * @param mdmPush
     * @param triggerType
     * @param dataList
     * @param columnMappingList
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void push(MdmPushDO mdmPush, MdmPushTriggerTypeEnum triggerType, List<Map<String, Object>> dataList, List<MdmPushColumnMappingDO> columnMappingList) {
        // 生成推送实例
        Long totalCount = Long.valueOf(dataList.size());
        Long instanceId = mdmPushInstanceService.createMdmPushInstance(mdmPush, triggerType.getValue(), totalCount);
        mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(),"创建推送实例成功，触发类型：" + triggerType.getName() + "，数据总量：" + totalCount);

        if (columnMappingList == null) {
            columnMappingList = mdmPushColumnMappingService.listByPushId(mdmPush.getId());
            if (columnMappingList.size() > 0) {
                columnMappingList = columnMappingList.stream()
                        .filter(e -> StringUtils.equals(MdmPushFlagEnum.YES.getValue(), e.getPushFlag()))
                        .collect(Collectors.toList());
            }
        }
        if (columnMappingList == null || columnMappingList.isEmpty()) {
            mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "推送失败：订阅映射可推送字段为空");
            mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), MdmPushInstanceLogServiceImpl.FINALIZE_TOKEN);
            mdmPushInstanceService.fail(instanceId, 0L, totalCount, "订阅映射可推送字段为空", 0L);
            return;
        }
        mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "获取映射字段成功，可推送字段数：" + columnMappingList.size());

        // 根据映射关系将数据转换为目标格式
        List<Map<String, Object>> masterData = new ArrayList<>();
        for (Map<String, Object> row : dataList) {
            Map<String, Object> rowObj = new HashMap<>();
            for (MdmPushColumnMappingDO mapping : columnMappingList) {
                JSONArray jsonArray = mapping.getDictArr();
                String sourceColumn = mapping.getSourceColumn();
                String targetColumn = mapping.getTargetColumn();
                Object value = row.get(sourceColumn);
                // 标准字典转换：在字典中查找原值对应的编码值
                if (StringUtils.equals(MdmPushTransformRuleEnum.DICT.getValue(), mapping.getTransformRule())
                        && jsonArray != null && !jsonArray.isEmpty() && value != null) {
                    String valueStr = String.valueOf(value);
                    for (int i = 0; i < jsonArray.size(); i++) {
                        JSONObject dictItem = jsonArray.getJSONObject(i);
                        if (StringUtils.equals(valueStr, dictItem.getString("key"))) {
                            value = dictItem.getString("value");
                            break;
                        }
                    }
                }
                if (value == null) {
                    value = mapping.getDefaultValue();
                }
                rowObj.put(targetColumn, value);
            }
            masterData.add(rowObj);
        }

        Map<String, Object> pushData = new HashMap<>();
        pushData.put("mdmCode", mdmPush.getModelCode());
        pushData.put("data", masterData);
        String bodyJson = JSONObject.toJSONString(pushData);
        mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "数据转换完成，data条数：" + masterData.size());

        // 重试配置
        boolean enableRetry = StringUtils.equals(MdmPushFlagEnum.YES.getValue(), mdmPush.getFailRetryFlag());
        int maxRetries = enableRetry && mdmPush.getFailRetryTimes() != null ? mdmPush.getFailRetryTimes()
                                                                              .intValue() : 0;
        //TODO 暂时不做重试
        maxRetries = 0;
        long retryIntervalMs = enableRetry && mdmPush.getFailRetryInterval() != null ? mdmPush.getFailRetryInterval() * 60 * 1000 : 0;
        if (enableRetry) {
            mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "失败重试已启用，最大重试次数：" + maxRetries + "，重试间隔：" + mdmPush.getFailRetryInterval() + "分钟");
        }

        //成功数量
        Long successCount = 0L;
        //失败数量
        Long failCount = 0L;
        Exception lastException = null;
        Long retryTimes = 0L;
        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            if (attempt > 0) {
                retryTimes = (long) attempt;
                mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "推送失败，第" + attempt + "次重试（等待" + mdmPush.getFailRetryInterval() + "分钟）");
                try {
                    Thread.sleep(retryIntervalMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            } else {
                mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "发起推送请求，URL：" + mdmPush.getReceiverUrl() + "，Method：" + mdmPush.getHttpMethod());
            }
            try {
                // 构建 HTTP 请求
                Method method = Method.valueOf(mdmPush.getHttpMethod());
                HttpRequest request = HttpUtil.createRequest(method, mdmPush.getReceiverUrl())
                        .header("Content-Type", "application/json")
                        .body(bodyJson);

                if (mdmPush.getTimeOut() != null && mdmPush.getTimeOut() > 0) {
                    request.timeout(mdmPush.getTimeOut().intValue() * 1000);
                }

                //TODO 认证暂时不做

                String responseBody = request.execute().body();

                if (StringUtils.isBlank(responseBody)) {
                    throw new ServiceException("推送响应为空");
                }
                JSONObject responseJson = JSONObject.parseObject(responseBody);
                Boolean success = responseJson.getBoolean("success");
                if (success != null && success) {
                    JSONObject data = responseJson.getJSONObject("data");
                    if (data != null) {
                        successCount = data.getLong("successCount") != null ? data.getLong("successCount") : totalCount;
                        failCount = data.getLong("failCount") != null ? data.getLong("failCount") : 0L;
                    } else {
                        successCount = totalCount;
                    }
                    mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "推送成功，下游返回成功数：" + successCount + "，失败数：" + failCount);
                    mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), MdmPushInstanceLogServiceImpl.FINALIZE_TOKEN);
                    mdmPushInstanceService.success(instanceId, successCount, failCount);
                    return;
                } else {
                    JSONObject data = responseJson.getJSONObject("data");
                    if (data != null) {
                        successCount = data.getLong("successCount") != null ? data.getLong("successCount") : 0L;
                        failCount = data.getLong("failCount") != null ? data.getLong("failCount") : totalCount;
                    } else {
                        failCount = totalCount;
                    }
                    String message = responseJson.getString("message");
                    lastException = new ServiceException(message);
                    mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "下游返回失败：" + message);
                }
            } catch (Exception e) {
                lastException = e;
                String errMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "推送异常：第" + (attempt + 1) + "次请求失败 - " + errMsg);
            }

            // 不可重试则直接退出
            if (!enableRetry) {
                break;
            }
        }

        // 所有重试均失败
        String failCause = lastException != null ? lastException.getMessage() : "推送失败";
        mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), "推送失败，已重试" + retryTimes + "次，原因：" + failCause);
        mdmPushInstanceLogService.pushLogAppend(instanceId, mdmPush.getId(), MdmPushInstanceLogServiceImpl.FINALIZE_TOKEN);
        mdmPushInstanceService.fail(instanceId, successCount, failCount, failCause, retryTimes);
    }
}
