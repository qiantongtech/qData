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

package tech.qiantong.qdata.module.dpp.service.etl.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.*;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessTaskRelation;
import tech.qiantong.qdata.api.ds.api.etl.ds.Schedule;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskDefinition;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlNodeService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlSchedulerService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.common.constant.ScheduleConstants;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.TaskCatEnum;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.*;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.uuid.IdUtils;
import tech.qiantong.qdata.module.att.api.cat.IAttCatService;
import tech.qiantong.qdata.module.att.api.cat.dto.AttDataDevCatReqDTO;
import tech.qiantong.qdata.module.att.api.cat.dto.AttDataDevCatRespDTO;
import tech.qiantong.qdata.module.att.api.cat.dto.AttTaskCatReqDTO;
import tech.qiantong.qdata.module.att.api.cat.dto.AttTaskCatRespDTO;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.att.api.service.cat.IAttDataDevCatApiService;
import tech.qiantong.qdata.module.att.api.service.cat.IAttTaskCatApiService;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlTaskRespDTO;
import tech.qiantong.qdata.module.dpp.api.service.etl.DppEtlTaskService;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.*;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskMapper;
import tech.qiantong.qdata.module.dpp.service.etl.task.DppEtlTaskDataIntegrationRunner;
import tech.qiantong.qdata.module.dpp.service.etl.task.DataDevelopmentJdbcTaskRunner;
import tech.qiantong.qdata.module.dpp.service.etl.*;
import tech.qiantong.qdata.module.dpp.service.scheduler.DppTaskQuartzService;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import tech.qiantong.qdata.module.dpp.utils.log.LogUtils;
import tech.qiantong.qdata.module.dpp.utils.model.DsResource;
import tech.qiantong.qdata.mybatis.core.util.MyBatisUtils;
import tech.qiantong.qdata.quartz.domain.ScheduleCommand;
import tech.qiantong.qdata.quartz.scheduler.ISchedulerAdapter;
import tech.qiantong.qdata.redis.service.IRedisService;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toSet;
import static tech.qiantong.qdata.common.core.domain.AjaxResult.error;
import static tech.qiantong.qdata.common.core.domain.AjaxResult.success;

/**
 * Data integration task Service business layer processing
 *
 * @author qdata
 * @date 2025-02-13
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DppEtlTaskServiceImpl extends ServiceImpl<DppEtlTaskMapper, DppEtlTaskDO> implements IDppEtlTaskService, DppEtlTaskService {

    @Resource
    private DppEtlTaskMapper dppEtlTaskMapper;

    @Resource
    private IDppEtlSchedulerService iDppEtlSchedulerService;

    @Resource
    private IDsEtlSchedulerService iDsEtlSchedulerService;

    @Resource
    private IDsEtlNodeService dsEtlNodeService;
    @Resource
    private IDsEtlTaskService dsEtlTaskService;
    @Resource
    private IDppEtlNodeService iDppEtlNodeService;

    @Resource
    private IDppEtlTaskLogService iDppEtlTaskLogService;
    @Resource
    private IDppEtlNodeLogService iDppEtlNodeLogService;
    @Resource
    private IDppEtlTaskNodeRelService iDppEtlTaskNodeRelService;
    @Resource
    private IDppEtlTaskNodeRelLogService iDppEtlTaskNodeRelLogService;
    @Resource
    private IDppEtlTaskInstanceService dppEtlTaskInstanceService;
    @Resource
    private IAttCatService attCatService;
    @Resource
    private IAttProjectApi attProjectApi;
    @Resource
    private IAttTaskCatApiService iAttTaskCatApiService;
    @Resource
    private IAttDataDevCatApiService iAttDataDevCatApiService;
    @Resource
    private IDppEtlTaskExtService dppEtlTaskExtService;
    @Resource
    private IRedisService redisService;
    @Resource
    private ISchedulerAdapter schedulerAdapter;
    @Resource
    private DppTaskQuartzService dppTaskQuartzService;
    @Resource
    private DppEtlTaskDataIntegrationRunner dppEtlTaskDataIntegrationRunner;
    @Resource
    private DataDevelopmentJdbcTaskRunner dataDevelopmentJdbcTaskRunner;

    @Override
    public PageResult<DppEtlTaskDO> getDppEtlTaskPage(DppEtlTaskPageReqVO pageReqVO) {
        return dppEtlTaskMapper.selectPage(pageReqVO);
    }

    public List<DppEtlTaskNodeRelRespVO> getTaskNodeRelList(DppEtlTaskRespVO bean) {
        DppEtlTaskNodeRelPageReqVO reqVO = new DppEtlTaskNodeRelPageReqVO();
        reqVO.setTaskId(bean.getId());
        reqVO.setTaskCode(bean.getCode());
        reqVO.setTaskVersion(bean.getVersion());
        return iDppEtlTaskNodeRelService.getDppEtlTaskNodeRelRespVOList(reqVO);
    }

    @Override
    public PageResult<DppEtlTaskRespVO> getDppEtlTaskPageList(DppEtlTaskPageReqVO dppEtlTask) {
        IPage<DppEtlTaskRespVO> mpPage = dppEtlTaskMapper.getDppEtlTaskPage(MyBatisUtils.buildPage(dppEtlTask), dppEtlTask);//BeanUtils.toBean(dppEtlTaskDOPageResult, DppEtlTaskRespVO.class);
        mpPage.getRecords().forEach(this::fillCurrentStatusAndDuration);
        return new PageResult(mpPage.getRecords(), mpPage.getTotal());
    }

    @Override
    public DppEtlTaskStatisticsRespVO getStatistics(
            Long projectId, String projectCode, String taskType) {
        Date beginOfDay = DateUtil.beginOfDay(new Date());
        Date endOfDay = DateUtil.endOfDay(new Date());
        DppEtlTaskStatisticsRespVO result = dppEtlTaskMapper.getDppEtlTaskStatistics(
                projectId, projectCode, taskType, beginOfDay, endOfDay);
        if (result == null) {
            result = new DppEtlTaskStatisticsRespVO();
            result.setRunningCount(0L);
            result.setTodayErrorCount(0L);
            result.setTodayExecuteCount(0L);
            result.setTodaySuccessRate(BigDecimal.ZERO);
        } else if (result.getTodaySuccessRate() == null) {
            result.setTodaySuccessRate(BigDecimal.ZERO);
        } else {
            result.setTodaySuccessRate(result.getTodaySuccessRate().setScale(2, RoundingMode.HALF_UP));
        }
        result.setStatisticsTime(new Date());
        return result;
    }

    private void fillCurrentStatusAndDuration(DppEtlTaskRespVO task) {
        String status = task.getLastExecuteStatus();
        boolean running = "0".equals(status) || "1".equals(status) || "12".equals(status);
        if (running) {
            task.setCurrentStatus("running");
            task.setCurrentStatusName("Running");
        } else if ("7".equals(status)) {
            task.setCurrentStatus("success");
            task.setCurrentStatusName("Success");
        } else if ("6".equals(status)) {
            task.setCurrentStatus("failed");
            task.setCurrentStatusName("Failed");
        } else {
            task.setCurrentStatus("idle");
            task.setCurrentStatusName("Idle");
        }
        if (task.getLastExecuteTime() != null) {
            Date endTime = running ? new Date() : task.getLastExecuteEndTime();
            if (endTime != null) {
                task.setDuration(DateUtils.format2Duration(
                        Math.max(0L, endTime.getTime() - task.getLastExecuteTime().getTime())));
            }
        }
    }

    @Override
    public Long createDppEtlTask(DppEtlTaskSaveReqVO createReqVO) {
        DppEtlTaskDO dppEtlTaskDO = BeanUtils.toBean(createReqVO, DppEtlTaskDO.class);
        if (StringUtils.isNotEmpty(dppEtlTaskDO.getCatCode()) && StringUtils.isNotEmpty(createReqVO.getType())) {
            dppEtlTaskDO.setCatId(attCatService.getCatIdByTableNameAndCatCode(TaskCatEnum.findEnumByType(createReqVO.getType()).toString(), dppEtlTaskDO.getCatCode()));
        }
        dppEtlTaskMapper.insert(dppEtlTaskDO);
        return dppEtlTaskDO.getId();
    }

    @Override
    public int updateDppEtlTask(DppEtlTaskSaveReqVO updateReqVO) {
        // Related validation

        // Update data integration task
        if (StringUtils.isNotEmpty(updateReqVO.getCatCode()) && StringUtils.isNotEmpty(updateReqVO.getType())) {
            updateReqVO.setCatId(attCatService.getCatIdByTableNameAndCatCode(TaskCatEnum.findEnumByType(updateReqVO.getType()).toString(), updateReqVO.getCatCode()));
        }
        DppEtlTaskDO updateObj = BeanUtils.toBean(updateReqVO, DppEtlTaskDO.class);
        return dppEtlTaskMapper.updateById(updateObj);
    }

    @Override
    public int removeDppEtlTask(Collection<Long> idList) {
        int sum = 0;
        for (Long id : idList) {
            DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(id);
            if (dppEtlTaskDO == null) {
                sum++;
                continue;
            }
            //1: Offline task 2: Real-time task 3: Data development task 4: Job task
            String type = dppEtlTaskDO.getType();
            // Check if it is an offline task; if so, get the task code from extended info for API call
            DppEtlTaskExtDO taskExt = null;
            if (StringUtils.equals("1", type) && !StringUtils.equals("-1", dppEtlTaskDO.getStatus())) {
                // Get extended info
                taskExt = dppEtlTaskExtService.getByTaskId(dppEtlTaskDO.getId());
                if (taskExt == null) {
                    throw new ServiceException("dpp.error.data.empty", "No data available");
                }
                dppEtlTaskDO.setCode(taskExt.getEtlTaskCode());
            }
            if (StringUtils.equals("1", dppEtlTaskDO.getStatus())) {
                throw new ServiceException("dpp.error.task.online.delete", "Online task cannot be deleted, please offline first!");
            }
            if (dppEtlTaskDO.getDsId() != null && dppEtlTaskDO.getQuartzId() != null || (taskExt != null && StringUtils.isNotEmpty(taskExt.getEtlTaskCode()))) {
                if (dppEtlTaskDO.getQuartzId() > 0 && ScheduleConstants.QUARTZ.equals(dppEtlTaskDO.getScheduler())) {
                    schedulerAdapter.delete(ScheduleCommand.builder().jobName(dppEtlTaskDO.getName()).id(dppEtlTaskDO.getQuartzId()).build());
                } else if (dppEtlTaskDO.getDsId() != null && dppEtlTaskDO.getDsId() > 0)
                    dsEtlTaskService.deleteTask(dppEtlTaskDO.getProjectCode(), dppEtlTaskDO.getCode());
                sum += dppEtlTaskMapper.deleteById(id);
            } else {
                sum += dppEtlTaskMapper.deleteById(id);
            }
        }
        // Batch delete data integration tasks
        return sum;
    }

    public List<DppEtlNodeRespVO> removeDuplicateById(List<DppEtlNodeRespVO> etlNodeLogRespVOList, String type) {
        // Use LinkedHashMap to preserve original order after deduplication
        Map<Long, DppEtlNodeRespVO> map = etlNodeLogRespVOList.stream()
                .filter(itam -> itam != null && itam.getId() != null)
                .collect(Collectors.toMap(DppEtlNodeRespVO::getId, vo -> vo, (existing, replacement) -> existing));

        // Get deduplicated list
        ArrayList<DppEtlNodeRespVO> dppEtlNodeRespVOS = new ArrayList<>(map.values());
        if (StringUtils.equals("4", type) && CollectionUtils.isNotEmpty(dppEtlNodeRespVOS)) {
            for (DppEtlNodeRespVO dppEtlNodeRespVO : dppEtlNodeRespVOS) {
                String parameters = dppEtlNodeRespVO.getParameters();
                Map<String, Object> stringObjectMap = JSONUtils.convertTaskDefinitionJsonMap(parameters);
                long subTaskId = MapUtils.getLongValue(stringObjectMap, "subTaskId");
                DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(subTaskId);
                dppEtlNodeRespVO.setReleaseState(dppEtlTaskDO.getStatus());
            }
        }
        return dppEtlNodeRespVOS;
    }

    @Override
    public List<DppEtlTaskDO> getDppEtlTaskList() {
        return dppEtlTaskMapper.selectList();
    }

    @Override
    public Map<Long, DppEtlTaskDO> getDppEtlTaskMap() {
        List<DppEtlTaskDO> dppEtlTaskList = dppEtlTaskMapper.selectList();
        return dppEtlTaskList.stream()
                .collect(Collectors.toMap(
                        DppEtlTaskDO::getId,
                        dppEtlTaskDO -> dppEtlTaskDO,
                        // Keep existing values
                        (existing, replacement) -> existing
                ));
    }


    /**
     * Import data integration task data
     *
     * @param importExcelList Data integration task data list
     * @param isUpdateSupport Whether to support update; if already exists, update the data
     * @param operName        Operating user
     * @return Result
     */
    @Override
    public String importDppEtlTask(List<DppEtlTaskRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("dpp.error.import.empty", "Import data cannot be empty!");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DppEtlTaskRespVO respVO : importExcelList) {
            try {
                DppEtlTaskDO dppEtlTaskDO = BeanUtils.toBean(respVO, DppEtlTaskDO.class);
                Long dppEtlTaskId = respVO.getId();
                if (isUpdateSupport) {
                    if (dppEtlTaskId != null) {
                        DppEtlTaskDO existingDppEtlTask = dppEtlTaskMapper.selectById(dppEtlTaskId);
                        if (existingDppEtlTask != null) {
                            dppEtlTaskMapper.updateById(dppEtlTaskDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("dpp.import.update.success",
                                    "Data update successful, ID {0} {1} record.", dppEtlTaskId, MessageUtils.messageWithFallback("dpp.entity.etl.task", "Data integration task")));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("dpp.import.update.fail",
                                    "Data update failed, ID {0} {1} record does not exist.", dppEtlTaskId, MessageUtils.messageWithFallback("dpp.entity.etl.task", "Data integration task")));
                        }
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("dpp.import.update.id.missing",
                                "Data update failed, record ID does not exist."));
                    }
                } else {
                    QueryWrapper<DppEtlTaskDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dppEtlTaskId);
                    DppEtlTaskDO existingDppEtlTask = dppEtlTaskMapper.selectOne(queryWrapper);
                    if (existingDppEtlTask == null) {
                        dppEtlTaskMapper.insert(dppEtlTaskDO);
                        successNum++;
                        successMessages.add(MessageUtils.messageWithFallback("dpp.import.insert.success",
                                "Data insert successful, ID {0} {1} record.", dppEtlTaskId, MessageUtils.messageWithFallback("dpp.entity.etl.task", "Data integration task")));
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("dpp.import.insert.fail",
                                "Data insert failed, ID {0} {1} record already exists.", dppEtlTaskId, MessageUtils.messageWithFallback("dpp.entity.etl.task", "Data integration task")));
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = MessageUtils.messageWithFallback("dpp.import.error.detail",
                "Data import failed, error: {0}", e.getMessage());
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            String failureDetails = String.join("<br/>", failureMessages);
            resultMsg.append(MessageUtils.messageWithFallback("dpp.import.result.fail",
                    "Import failed! {0} records have incorrect format, errors:<br/>{1}",
                    failureNum, failureDetails));
            throw new ServiceException("dpp.error.import.fail", resultMsg.toString(), resultMsg.toString());
        } else {
            resultMsg.append(MessageUtils.messageWithFallback("dpp.import.result.success",
                    "Congratulations! All data imported! Total: {0} records.", successNum));
        }
        return resultMsg.toString();
    }


    @Override
    public Long getNodeUniqueKey(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        if (ScheduleConstants.QUARTZ.equals(dppEtlNewNodeSaveReqVO.getScheduler())) {
            return dppTaskQuartzService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
        }
        DsNodeGenCodeRespDTO dsNodeGenCodeRespDTO = dsEtlNodeService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
        return dsNodeGenCodeRespDTO.getData().get(0);
    }

    @Override
    public List<DppEtlTaskRespVO> getSubTaskStatusList(DppEtlTaskPageReqVO dppEtlTask) {
        DppEtlTaskRespVO dppEtlTaskById = this.getDppEtlTaskById(dppEtlTask.getId());
        List<DppEtlNodeRespVO> taskDefinitionList = dppEtlTaskById.getTaskDefinitionList();

        List<DppEtlTaskRespVO> dppEtlNewNodeSaveReqVOS = new ArrayList<>();
        // Loop to get custom tasks
        for (DppEtlNodeRespVO dppEtlNodeRespVO : taskDefinitionList) {
            String parameters = dppEtlNodeRespVO.getParameters();
            Map<String, Object> stringObjectMap = JSONUtils.convertTaskDefinitionJsonMap(parameters);
            long subTaskId = MapUtils.getLongValue(stringObjectMap, "subTaskId");
            DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(subTaskId);
            if (dppEtlTaskDO != null) {
                dppEtlNewNodeSaveReqVOS.add(BeanUtils.toBean(dppEtlTaskDO, DppEtlTaskRespVO.class));
            }
        }
        return dppEtlNewNodeSaveReqVOS;
    }

    @Override
    public Map<String, Object> updateReleaseJobTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskId(dppEtlTaskDO.getId());
        dppEtlSchedulerPageReqVO.setTaskCode(dppEtlTaskDO.getCode());
        //1: Offline task 2: Real-time task 3: Data development task 4: Job task
        String type = dppEtlTaskDO.getType();
        DppEtlSchedulerDO dppEtlSchedulerById = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);
        // If task status has not changed, return directly
        if (StringUtils.equals(dppEtlTaskDO.getStatus(), dppEtlNewNodeSaveReqVO.getReleaseState())) {
            return new HashMap<>();
        }

        if (StringUtils.equals("-2", dppEtlTaskDO.getStatus()) && StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            return new HashMap<>();
        }

        if (StringUtils.equals("-3", dppEtlTaskDO.getStatus()) && StringUtils.equals("1", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            return new HashMap<>();
        }


        if (StringUtils.equals("4", type) && StringUtils.equals("1", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            wrapCustomNodeStatus(dppEtlTaskDO.getId(), dppEtlNewNodeSaveReqVO.getReleaseState());
        }

        if (StringUtils.equals("1", dppEtlSchedulerById.getStatus()) && StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            throw new ServiceException("dpp.error.scheduler.online.conflict",
                    "The scheduler is online; take it offline first");
        }

        // Check if it is an offline task; if so, get the task code from extended info for API call
        if (StringUtils.equals("1", type)) {
            // Get extended info
            DppEtlTaskExtDO taskExt = dppEtlTaskExtService.getByTaskId(Long.parseLong(dppEtlNewNodeSaveReqVO.getId()));
            if (taskExt == null) {
                throw new ServiceException("dpp.error.data.empty", "No data available");
            }
            dppEtlTaskDO.setCode(taskExt.getEtlTaskCode());
        }

        if (ScheduleConstants.DOLPHINSCHEDULER.equals(dppEtlTaskDO.getScheduler())) {
            // Offline operation
            if (StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
                DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.releaseTask("OFFLINE", String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
                if (dsStatusRespDTO == null || !dsStatusRespDTO.getSuccess()) {
                    throw new ServiceException("dpp.error.task.publish.fail", "Failed to publish or offline task!");
                }

                // Update task status
                if (!StringUtils.equals("-2", dppEtlTaskDO.getStatus()) && !StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
                    updateTaskStatus(dppEtlTaskDO.getId(), dppEtlNewNodeSaveReqVO.getReleaseState());
                } else {
                    updateTaskStatus(dppEtlTaskDO.getId(), "-2");
                }
                return new HashMap<>();
            }

            // Online operation
            DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.releaseTask("ONLINE", String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            String responseMsg = dsStatusRespDTO.getMsg();
            if (responseMsg.contains("SubWorkflowDefinition") && responseMsg.contains("is not online")) {
                throw new RuntimeException(MessageUtils.messageWithFallback(
                        "dpp.error.workflow.child.offline", "Some child workflows are offline; bring them online first"));
            }
            if (dsStatusRespDTO == null || !dsStatusRespDTO.getSuccess()) {
                throw new ServiceException("dpp.error.task.publish.only.fail", "Failed to publish task");
            }
        }

        // Update task status
        if (!StringUtils.equals("-2", dppEtlTaskDO.getStatus()) && !StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
            updateTaskStatus(dppEtlTaskDO.getId(), dppEtlNewNodeSaveReqVO.getReleaseState());
        } else {
            updateTaskStatus(dppEtlTaskDO.getId(), "-3");
        }

        return null;
    }

    @Override
    public Map<String, Object> updateReleaseSchedule(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskId(dppEtlTaskDO.getId());
        dppEtlSchedulerPageReqVO.setTaskCode(dppEtlTaskDO.getCode());
        DppEtlSchedulerDO dppEtlSchedulerById = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);
        dppEtlTaskDO.setCronExpression(dppEtlSchedulerById.getCronExpression());

        // If task status has not changed, return directly
        if (StringUtils.equals(dppEtlSchedulerById.getStatus(), dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            return new HashMap<>();
        }

        if ((StringUtils.equals("0", dppEtlTaskDO.getStatus()) || StringUtils.equals("-2", dppEtlTaskDO.getStatus()))
                && StringUtils.equals("1", dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            throw new ServiceException("dpp.error.task.offline", "The task is offline; bring it online first");
        }

        //1: Offline task 2: Real-time task 3: Data development task 4: Job task
        String type = dppEtlTaskDO.getType();

        // Check if it is an offline task; if so, get the task code from extended info for API call
        if (StringUtils.equals("1", type)) {
            // Get extended info
            DppEtlTaskExtDO taskExt = dppEtlTaskExtService.getByTaskId(Long.parseLong(dppEtlNewNodeSaveReqVO.getId()));
            if (taskExt == null) {
                throw new ServiceException("dpp.error.data.empty", "No data available");
            }
            dppEtlTaskDO.setCode(taskExt.getEtlTaskCode());
        }

        if (StringUtils.equals("4", type) && StringUtils.equals("1", dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            wrapCustomNodeStatus(dppEtlTaskDO.getId(), "1");
        }

        // Offline operation
        if (StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            if (ScheduleConstants.QUARTZ.equals(dppEtlTaskDO.getScheduler())) {
                dppTaskQuartzService.offline(dppEtlSchedulerById.getQuartzId());
            } else {
                if (dppEtlSchedulerById.getDsId() != null && dppEtlSchedulerById.getDsId() > 0) {
                    DsStatusRespDTO dsStatusRespDTO1 = iDsEtlSchedulerService.offlineScheduler(dppEtlTaskDO.getProjectCode(), dppEtlSchedulerById.getDsId());
                    if (!dsStatusRespDTO1.getData()) {
                        throw new ServiceException("dpp.error.scheduler.offline", "Failed to offline scheduler!");
                    }
                }
            }

            // Update scheduler and bring online
            DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = new DppEtlSchedulerSaveReqVO();
            dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());
            dppEtlSchedulerSaveReqVO.setStatus(dppEtlNewNodeSaveReqVO.getSchedulerState());
            // Update scheduler
            iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);
            return null;
        }

        DsSchedulerRespDTO dsSchedulerRespDTO;
        // Update and activate the scheduler.
        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO;
        if (ScheduleConstants.QUARTZ.equals(dppEtlTaskDO.getScheduler())) {
            Long quartzId;
            dppEtlSchedulerSaveReqVO = new DppEtlSchedulerSaveReqVO();
            if (dppEtlSchedulerById.getQuartzId() == null || dppEtlSchedulerById.getQuartzId() < 1) {
                quartzId = dppTaskQuartzService.create(dppEtlTaskDO, "dppQuartzJob.dataIntegration(%sL)");
                dppEtlSchedulerSaveReqVO.setQuartzId(quartzId);
            } else {
                quartzId = dppEtlSchedulerById.getQuartzId();
            }
            dppTaskQuartzService.online(quartzId);
        } else {
            if (dppEtlSchedulerById.getDsId() == null || dppEtlSchedulerById.getDsId() < 1) {
                dsSchedulerRespDTO = createOrUpdateScheduler(dppEtlSchedulerById, dppEtlTaskDO);
            } else {
                dsSchedulerRespDTO = updateExistingScheduler(dppEtlSchedulerById, dppEtlTaskDO);
            }
            dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dsSchedulerRespDTO, dppEtlTaskDO);

            DsStatusRespDTO dsStatusRespDTO1 = iDsEtlSchedulerService.onlineScheduler(dppEtlTaskDO.getProjectCode(), dppEtlSchedulerSaveReqVO.getDsId());
            if (!dsStatusRespDTO1.getData()) {
                throw new ServiceException("dpp.error.scheduler.online", "Failed to online scheduler!");
            }
        }

        dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());
        dppEtlSchedulerSaveReqVO.setStatus(dppEtlNewNodeSaveReqVO.getSchedulerState());
        // Update scheduler
        iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);
        return null;
    }

    /**
     * @param dppEtlNewNodeSaveReqVO
     * @return
     */
    @Override
    public DppEtlTaskSaveReqVO createEtlTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        if (ScheduleConstants.QUARTZ.equals(dppEtlNewNodeSaveReqVO.getScheduler())) {
            return createLocalDataXEtlTask(dppEtlNewNodeSaveReqVO);
        }
        return createSparkEtlTask(dppEtlNewNodeSaveReqVO, false);
    }

    /**
     * Creates a DolphinScheduler workflow using the qData task and node codes, then saves
     * those records and the workflow binding locally. Shared by task setup and cloning.
     *
     * @param dppEtlNewNodeSaveReqVO task configuration, with an ID when completing an existing draft
     * @param cloned whether to preserve the copied draft and initialize qData's task history at version 1
     * @return the saved qData task
     */
    private DppEtlTaskSaveReqVO createSparkEtlTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, boolean cloned) {
        // Compatible with creating task first, then enriching details later
        String saveReqVOId = dppEtlNewNodeSaveReqVO.getId();
        boolean isUpdate = StringUtils.isNotEmpty(saveReqVOId);
        String taskCode = getDsTaskGenCode(dppEtlNewNodeSaveReqVO, isUpdate);

        // Generate node code
        DsNodeGenCodeRespDTO dsNodeGenCodeRespDTO = dsEtlNodeService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
        String nodeCode = String.valueOf(dsNodeGenCodeRespDTO.getData().get(0));
        // Generate node name
        String nodeName = dppEtlNewNodeSaveReqVO.getName() + "-" + DateUtil.today();

        // Create response entity
        DsTaskSaveReqDTO dsTaskSaveReqDTO = new DsTaskSaveReqDTO();
        // Wrap basic parameters
        dsTaskSaveReqDTO.setName(dppEtlNewNodeSaveReqVO.getName());
        dsTaskSaveReqDTO.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        dsTaskSaveReqDTO.setExecutionType(dppEtlNewNodeSaveReqVO.getExecutionType());

        // Build task info
        Map<String, Object> taskInfo = new HashMap<>();
        taskInfo.put("projectCode", dppEtlNewNodeSaveReqVO.getProjectCode());
        taskInfo.put("taskCode", taskCode);
        taskInfo.put("taskVersion", 1);
        taskInfo.put("name", dppEtlNewNodeSaveReqVO.getName());

        List<DsResource> resourceList = new ArrayList<>();
        // Build ETL program required data
        Map<String, Object> mainArgs = TaskConverter.buildEtlTaskParams(dppEtlNewNodeSaveReqVO.getTaskDefinitionList(), new HashMap<>(), taskInfo, resourceList);

        // Wrap node info DATAX, SPARK
        String taskDefinition = TaskConverter.buildEtlTaskDefinitionJson(null, nodeName, nodeCode, 0, mainArgs, dppEtlNewNodeSaveReqVO.getDraftJson());

        // Node relations
        String taskRelation = TaskConverter.buildEtlTaskRelationJson(null, nodeCode);

        // Location info
        List<Map<String, Object>> canvasLocations = dppEtlNewNodeSaveReqVO.getLocations();
        String locations = TaskConverter.buildEtlTaskLocationsJson(
                CollectionUtils.isEmpty(canvasLocations)
                        ? Collections.singletonList(Collections.emptyMap()) : canvasLocations, nodeCode);

        dsTaskSaveReqDTO.setTaskDefinitionJson(taskDefinition);
        dsTaskSaveReqDTO.setTaskRelationJson(taskRelation);
        dsTaskSaveReqDTO.setLocations(locations);
        DsTaskSaveRespDTO task = dsEtlTaskService.createTask(dsTaskSaveReqDTO, dppEtlNewNodeSaveReqVO.getProjectCode());

        if (task == null || !Boolean.TRUE.equals(task.getSuccess())) {
            throw new ServiceException("dpp.error.task.create.fail", "Failed to create task: {0}",
                    task == null ? "No response from DolphinScheduler" : String.valueOf(task.getMsg()));
        }
        ProcessDefinition data = task.getData();
        if (data == null || CollectionUtils.isEmpty(data.getTaskDefinitionList())
                || CollectionUtils.isEmpty(data.getTaskRelationList())) {
            throw new ServiceException("DolphinScheduler did not return a complete workflow definition");
        }

        // Convert task save request object
        DppEtlTaskSaveReqVO taskSaveReqVO = TaskConverter.convertToDppEtlTaskSaveReqVO(dppEtlNewNodeSaveReqVO, data);
        taskSaveReqVO.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
        taskSaveReqVO.setCode(taskCode);
        if (cloned) {
            taskSaveReqVO.setDraftJson(dppEtlNewNodeSaveReqVO.getDraftJson());
            taskSaveReqVO.setQuartzId(0L);
            taskSaveReqVO.setVersion(1);
        }

        Long dppEtlTask;
        try {
            if (isUpdate) {
                taskSaveReqVO.setId(JSONUtils.convertToLong(dppEtlNewNodeSaveReqVO.getId()));
                this.updateDppEtlTask(taskSaveReqVO);
                dppEtlTask = taskSaveReqVO.getId();
            } else {
                dppEtlTask = this.createDppEtlTask(taskSaveReqVO);
                taskSaveReqVO.setId(dppEtlTask);
            }

            // Build scheduler object
            DppEtlSchedulerSaveReqVO schedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(
                    dppEtlTask, taskSaveReqVO.getCode(), dppEtlNewNodeSaveReqVO
            );

            if (isUpdate) {
                DppEtlSchedulerDO schedulerDO = getDppEtlScheduler(taskSaveReqVO.getCode(), taskSaveReqVO.getId());
                schedulerSaveReqVO.setTaskCode(taskSaveReqVO.getCode());
                schedulerSaveReqVO.setTaskId(taskSaveReqVO.getId());
                schedulerSaveReqVO.setId(schedulerDO.getId());
                iDppEtlSchedulerService.updateDppEtlScheduler(schedulerSaveReqVO);
            } else {
                iDppEtlSchedulerService.createDppEtlScheduler(schedulerSaveReqVO);
            }

            DppEtlTaskLogSaveReqVO dppEtlTaskLogSaveReqVO = cloned
                    ? TaskConverter.fromDppEtlTaskLogSaveReqVO(dppEtlNewNodeSaveReqVO, taskSaveReqVO)
                    : TaskConverter.fromDppEtlTaskLogSaveReqVO(dppEtlNewNodeSaveReqVO, data);
            if (cloned) {
                dppEtlTaskLogSaveReqVO.setDsId(data.getId());
            }
            dppEtlTaskLogSaveReqVO.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
            dppEtlTaskLogSaveReqVO.setCode(taskCode);
            Long dppEtlTaskLog = iDppEtlTaskLogService.createDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
            dppEtlTaskLogSaveReqVO.setId(dppEtlTaskLog);

            // Create ETL task extended data
            dppEtlTaskExtService.createDppEtlTaskExt(DppEtlTaskExtSaveReqVO.builder()
                    .taskId(dppEtlTask)
                    .etlTaskCode(data.getCode())
                    .etlTaskVersion(data.getVersion())
                    .etlNodeId(data.getTaskDefinitionList().get(0).getId())
                    .etlNodeName(nodeName)
                    .etlNodeCode(nodeCode)
                    .etlNodeVersion(data.getTaskDefinitionList().get(0).getVersion())
                    .etlRelationId(data.getTaskRelationList().get(0).getId())
                    .build());

            List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(dppEtlNewNodeSaveReqVO, dppEtlNewNodeSaveReqVO.getTaskDefinitionList());
            List<DppEtlNodeDO> dppEtlNodeBatch = iDppEtlNodeService.createDppEtlNodeBatch(dppEtlNodeSaveReqVOList);

            List<DppEtlNodeLogSaveReqVO> dppEtlNodeLogSaveReqVOS = TaskConverter.convertToDppEtlNodeLogSaveReqVOList(dppEtlNodeSaveReqVOList);
            iDppEtlNodeLogService.createDppEtlNodeLogBatch(dppEtlNodeLogSaveReqVOS);

            List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(dppEtlNodeBatch, dppEtlNewNodeSaveReqVO, taskSaveReqVO);
            iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);

            List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(dppEtlTaskNodeRelSaveReqVOS);
            iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLogBatch(dppEtlTaskNodeRelLogSaveReqVOS);
        } catch (Exception e) {
            // The workflow has already been created in DolphinScheduler while the local
            // transaction is not; remove it so a retry does not fail with
            // "process definition name already exists".
            // Invariant: createTask always hits the DS *create* endpoint (even when
            // completing a draft, isUpdate reuses the qData task code but DS mints a new
            // definition code), so data.getCode() is never a pre-existing definition.
            // If createTask is ever changed to update-in-place, revisit this cleanup.
            try {
                dsEtlTaskService.deleteTask(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()),
                        String.valueOf(data.getCode()));
            } catch (Exception cleanupEx) {
                log.error("Failed to delete DolphinScheduler process definition {} after local save failure",
                        data.getCode(), cleanupEx);
            }
            throw e;
        }

        return taskSaveReqVO; // Return creation result
    }

    /**
     * Creates a Quartz and DataX data integration task.
     */
    private DppEtlTaskSaveReqVO createLocalDataXEtlTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        String saveReqVOId = dppEtlNewNodeSaveReqVO.getId();
        boolean isUpdate = StringUtils.isNotEmpty(saveReqVOId);

        // Create the scheduler.
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(Long.valueOf(saveReqVOId));
        dppEtlTaskDO.setCronExpression(dppEtlNewNodeSaveReqVO.getCrontab());
        Long quartzId = dppTaskQuartzService.create(dppEtlTaskDO, "dppQuartzJob.dataIntegration(%sL)");

        // Generate the node name.
        String taskCode = String.valueOf(dppEtlTaskDO.getCode());
        String nodeName = dppEtlNewNodeSaveReqVO.getName() + "-" + DateUtil.today();

        // Create or update scheduler information.
        Long taskId = JSONUtils.convertToLong(saveReqVOId);
        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = BeanUtil.copyProperties(dppEtlNewNodeSaveReqVO, DppEtlTaskSaveReqVO.class);
        dppEtlTaskSaveReqVO.setVersion(1);
        dppEtlTaskSaveReqVO.setCode(taskCode);
        dppEtlTaskSaveReqVO.setStatus("0");
        dppEtlTaskSaveReqVO.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
        if (isUpdate) {
            dppEtlTaskSaveReqVO.setQuartzId(quartzId);
            this.updateDppEtlTask(dppEtlTaskSaveReqVO);
        } else {
            taskId = this.createDppEtlTask(dppEtlTaskSaveReqVO);
        }
        dppEtlTaskSaveReqVO.setId(taskId);
        dppEtlTaskSaveReqVO.setDsId((long) -1);

        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(taskId, dppEtlTaskSaveReqVO.getCode(), dppEtlNewNodeSaveReqVO);
        if (isUpdate) {
            // Reuse the existing scheduling record and refresh the scheduler, execution engine, and related settings.
            DppEtlSchedulerDO dppEtlSchedulerById = getDppEtlScheduler(dppEtlTaskSaveReqVO.getCode(), dppEtlTaskSaveReqVO.getId());
            dppEtlSchedulerSaveReqVO.setTaskCode(taskCode);
            dppEtlSchedulerSaveReqVO.setTaskId(dppEtlTaskSaveReqVO.getId());
            dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());
            dppEtlSchedulerSaveReqVO.setQuartzId(quartzId);
            iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);
        } else {
            // Create the DPP scheduling configuration when a new task is saved for the first time.
            iDppEtlSchedulerService.createDppEtlScheduler(dppEtlSchedulerSaveReqVO);
        }

        // Save a task log snapshot for version tracking and execution history.
        DppEtlTaskLogSaveReqVO dppEtlTaskLogSaveReqVO = TaskConverter.fromDppEtlTaskSaveReqVO(dppEtlTaskSaveReqVO);
        dppEtlTaskLogSaveReqVO.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
        dppEtlTaskLogSaveReqVO.setCode(taskCode);
        Long dppEtlTaskLog = iDppEtlTaskLogService.createDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
        dppEtlTaskLogSaveReqVO.setId(dppEtlTaskLog);

        if (isUpdate) {
            // When updating a local DataX task, remove old nodes and relationships before saving the current canvas.
            List<String> nodeCodeList = getLocalNodeCodeList(dppEtlNewNodeSaveReqVO);
            if (CollectionUtils.isNotEmpty(nodeCodeList)) {
                // Delete old nodes only when node codes exist to avoid SQL generated from an empty collection.
                iDppEtlNodeService.removeOldDppEtlNode(nodeCodeList);
            }
            iDppEtlTaskNodeRelService.removeOldDppEtlTaskNodeRel(taskCode);
        }

        // Create ETL task extension data.
        dppEtlTaskExtService.createDppEtlTaskExt(DppEtlTaskExtSaveReqVO.builder()
                .taskId(taskId)
                .etlTaskCode(taskCode)
                .etlNodeCode(taskCode)
                .etlNodeName(nodeName)
                .build());

        // Save canvas nodes to the DPP node table so DataX can read them when generating job.json.
        List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(dppEtlNewNodeSaveReqVO, 1);
        List<DppEtlNodeDO> dppEtlNodeBatch = iDppEtlNodeService.createDppEtlNodeBatch(dppEtlNodeSaveReqVOList);

        // Save the nodes to the node log table for historical version inspection.
        List<DppEtlNodeLogSaveReqVO> dppEtlNodeLogSaveReqVOS = TaskConverter.convertToDppEtlNodeLogSaveReqVOList(dppEtlNodeSaveReqVOList);
        iDppEtlNodeLogService.createDppEtlNodeLogBatch(dppEtlNodeLogSaveReqVOS);

        // Save node relationships so task details and execution flows can reconstruct the task structure.
        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(dppEtlNodeBatch, dppEtlNewNodeSaveReqVO, dppEtlTaskSaveReqVO);
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);

        // Save relationship logs for historical tracking, just like node logs.
        List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(dppEtlTaskNodeRelSaveReqVOS);
        iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLogBatch(dppEtlTaskNodeRelLogSaveReqVOS);
        return dppEtlTaskSaveReqVO;
    }

    /**
     * Builds the save object for a local DataX task.
     */
    private DppEtlTaskSaveReqVO buildLocalDataXTaskSaveReqVO(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskSaveReqVO createReqVO = new DppEtlTaskSaveReqVO();
        createReqVO.setType(dppEtlNewNodeSaveReqVO.getType());
        createReqVO.setName(dppEtlNewNodeSaveReqVO.getName());
        createReqVO.setVersion(1);
        createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId());
        createReqVO.setProjectCode(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()));
        createReqVO.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        createReqVO.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
        createReqVO.setDsId((long) -1);
        createReqVO.setStatus(resolveLocalTaskStatus(dppEtlNewNodeSaveReqVO.getReleaseState()));
        createReqVO.setRemark("");
        createReqVO.setExecutionType(dppEtlNewNodeSaveReqVO.getExecutionType());
        createReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId());
        createReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy());
        createReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime());
        createReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId());
        createReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy());
        createReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime());
        createReqVO.setPersonCharge(dppEtlNewNodeSaveReqVO.getPersonCharge());
        createReqVO.setContactNumber(dppEtlNewNodeSaveReqVO.getContactNumber());
        createReqVO.setCatCode(dppEtlNewNodeSaveReqVO.getCatCode());
        createReqVO.setScheduler(ScheduleConstants.QUARTZ);
        createReqVO.setActuator(dppEtlNewNodeSaveReqVO.getActuator());
        createReqVO.setTimeout(dppEtlNewNodeSaveReqVO.getTimeout());
        createReqVO.setDraftJson(dppEtlNewNodeSaveReqVO.getDraftJson());
        return createReqVO;
    }

    private String resolveLocalTaskStatus(String releaseState) {
        if (StringUtils.equals("-2", releaseState) || StringUtils.equals("-3", releaseState)) {
            // Preserve the existing special activation states -2 and -3 unchanged.
            return releaseState;
        }
        // Keep a new local DataX task inactive until the user explicitly activates the task and schedule.
        return "0";
    }

    /**
     * Extracts node codes from the canvas nodes.
     * These codes identify old nodes to delete when updating a local DataX task.
     */
    private List<String> getLocalNodeCodeList(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        List<DppEtlNodeSaveReqVO> nodeList = JSON.parseArray(dppEtlNewNodeSaveReqVO.getTaskDefinitionList(), DppEtlNodeSaveReqVO.class);
        if (CollectionUtils.isEmpty(nodeList)) {
            // Return an empty list when there are no nodes so the caller skips deletion and avoids an empty IN clause.
            return Collections.emptyList();
        }
        return nodeList.stream()
                .map(DppEtlNodeSaveReqVO::getCode)
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toList());
    }

    @Override
    public DppEtlTaskSaveReqVO updateEtlTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        if (StringUtils.equals("1", dppEtlTaskDO.getStatus()) || StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
            throw new ServiceException("dpp.error.task.online.modify",
                    "Online tasks cannot be modified; take the task offline first");
        }

        // Create ETL task extended data
        DppEtlTaskExtDO taskExt = dppEtlTaskExtService.getByTaskId(Long.parseLong(dppEtlNewNodeSaveReqVO.getId()));

        this.releaseTaskCrontab(dppEtlNewNodeSaveReqVO);

        // Generate task code
        String taskCode = taskExt.getEtlTaskCode();
        // Generate node code
        String nodeCode = taskExt.getEtlNodeCode();
        // Generate node name
        String nodeName = taskExt.getEtlNodeName();

        // Create response entity
        DsTaskSaveReqDTO dsTaskSaveReqDTO = new DsTaskSaveReqDTO();
        // Wrap basic parameters
        dsTaskSaveReqDTO.setName(dppEtlNewNodeSaveReqVO.getName());
        dsTaskSaveReqDTO.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        dsTaskSaveReqDTO.setExecutionType(dppEtlNewNodeSaveReqVO.getExecutionType());

        // Build task info
        Map<String, Object> taskInfo = new HashMap<>();
        taskInfo.put("projectCode", dppEtlNewNodeSaveReqVO.getProjectCode());
        taskInfo.put("taskCode", dppEtlTaskDO.getCode());
        taskInfo.put("name", dppEtlNewNodeSaveReqVO.getName());

        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = BeanUtils.toBean(dppEtlTaskDO, DppEtlTaskSaveReqVO.class);
        dppEtlTaskSaveReqVO.setName(dppEtlNewNodeSaveReqVO.getName());
        dppEtlTaskSaveReqVO.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
        dppEtlTaskSaveReqVO.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        dppEtlTaskSaveReqVO.setCatCode(dppEtlNewNodeSaveReqVO.getCatCode());


        // Process node data
        List<DppEtlNodeSaveReqVO> newTaskDefinitionLogs = new ArrayList<>();
        List<DppEtlNodeSaveReqVO> updateTaskDefinitionLogs = new ArrayList<>();

        // Extract input parameter info
        List<DppEtlNodeSaveReqVO> nodeList = JSON.parseArray(dppEtlNewNodeSaveReqVO.getTaskDefinitionList(), DppEtlNodeSaveReqVO.class);

        List<DppEtlNodeDO> dppEtlNodeDOList = new ArrayList<>();

        Map<String, DppEtlNodeSaveReqVO> nodeMap = nodeList.stream().collect(Collectors.toMap(DppEtlNodeSaveReqVO::getCode, node -> node));

        // Iterate taskDefinitionList in ProcessDefinition
        for (DppEtlNodeSaveReqVO createReqVO : nodeList) {
            // 1. Task related info
            createReqVO.setType(createReqVO.getTaskType());// Node type
            createReqVO.setTaskType(dppEtlNewNodeSaveReqVO.getType());// Task type
            if (createReqVO.getVersion() == 0) {
                createReqVO.setVersion(1);
            }
            createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
            createReqVO.setProjectCode(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode())); // Project code
            createReqVO.setParameters(JSON.toJSONString(createReqVO.getTaskParams()));

            DppEtlNodeLogDO nodeCodeAndVersion = iDppEtlNodeLogService.getByNodeCodeAndVersion(
                    createReqVO.getCode(), createReqVO.getVersion());
            if (nodeCodeAndVersion == null) {
                createReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assume project ID as creator ID (adjust as needed)
                createReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assume task name as creator (adjust as needed)
                createReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
                newTaskDefinitionLogs.add(createReqVO);
                continue;
            } else {
                // Apply Redis cursor reconciliation only to DB readers in ID incremental mode.
                if (StringUtils.equals(TaskComponentTypeEnum.DB_READER.getCode(), String.valueOf(createReqVO.getTaskParams().get("type"))) &&
                        StringUtils.equals("2", String.valueOf(createReqVO.getTaskParams().get("readModeType")))) {
                    JSONObject idIncrementConfig = JSONObject.parseObject(String.valueOf(createReqVO.getTaskParams().get("idIncrementConfig")));
                    String incrementColumn = idIncrementConfig.getString("incrementColumn");
                    String incrementStart = idIncrementConfig.getString("incrementStart");
                    String cacheKey = TaskConverter.ETL_READER_ID_KEY + createReqVO.getCode() + ":" + incrementColumn;
                    // Delete a stale cursor when the user explicitly changes the configured start ID.
                    if (redisService.hasKey(cacheKey)) {
                        String cachedIncrementId = redisService.get(cacheKey);
                        // BigInteger prevents overflow for IDs beyond the Java integer/long range.
                        if (incrementStart == null || cachedIncrementId == null
                                || !new BigInteger(cachedIncrementId).equals(new BigInteger(incrementStart))) {
                            redisService.delete(cacheKey);
                        }
                    }
                }
                createReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assume project ID as updater ID (adjust as needed)
                createReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assume task name as updater (adjust as needed)
                createReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time
            }

            // Check if data is the same
            if (createReqVO.equals(nodeCodeAndVersion)) {
                DppEtlNodeDO dictType = BeanUtils.toBean(createReqVO, DppEtlNodeDO.class);
                dppEtlNodeDOList.add(dictType);
                continue;
            }

            // Get the current maximum version
            Integer version = iDppEtlNodeLogService.getMaxVersionByNodeCode(createReqVO.getCode());
            createReqVO.setVersion(version + 1);
            updateTaskDefinitionLogs.add(createReqVO);
        }

        // Add node logs
        List<DppEtlNodeSaveReqVO> newInsertTaskDefinitionLogs = newTaskDefinitionLogs.stream()
                .filter(taskDefinitionLog -> !updateTaskDefinitionLogs.contains(taskDefinitionLog))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(newInsertTaskDefinitionLogs)) {
            List<DppEtlNodeLogSaveReqVO> saveNodeList = TaskConverter.convertToDppEtlNodeLogSaveReqVOList(newInsertTaskDefinitionLogs);
            saveNodeList.stream().forEach(dppEtlNodeLogSaveReqVO -> {
                dppEtlNodeLogSaveReqVO.setId(null);
            });
            iDppEtlNodeLogService.createDppEtlNodeLogBatch(TaskConverter.convertToDppEtlNodeLogSaveReqVOList(newInsertTaskDefinitionLogs));
        }
        if (CollectionUtils.isNotEmpty(updateTaskDefinitionLogs)) {
            List<DppEtlNodeLogSaveReqVO> saveNodeList = TaskConverter.convertToDppEtlNodeLogSaveReqVOList(newInsertTaskDefinitionLogs);
            saveNodeList.stream().forEach(dppEtlNodeLogSaveReqVO -> {
                dppEtlNodeLogSaveReqVO.setId(null);
            });
            iDppEtlNodeLogService.createDppEtlNodeLogBatch(TaskConverter.convertToDppEtlNodeLogSaveReqVOList(updateTaskDefinitionLogs));
        }

        // Add node data
        if (CollectionUtils.isNotEmpty(newTaskDefinitionLogs)) {
            dppEtlNodeDOList.addAll(iDppEtlNodeService.createDppEtlNodeBatch(newTaskDefinitionLogs));
        }

        // Modify node data
        if (CollectionUtils.isNotEmpty(updateTaskDefinitionLogs)) {
            log.info("update task definition>>>>>>>>>>>");
            for (DppEtlNodeSaveReqVO taskDefinitionLog : updateTaskDefinitionLogs) {
                DppEtlNodeDO dppEtlNodeDO = BeanUtils.toBean(taskDefinitionLog, DppEtlNodeDO.class);
                dppEtlNodeDOList.add(dppEtlNodeDO);
                iDppEtlNodeService.update(dppEtlNodeDO,
                        Wrappers.lambdaUpdate(DppEtlNodeDO.class)
                                .eq(DppEtlNodeDO::getCode, taskDefinitionLog.getCode()));
            }
        }


        // Process relation data
        List<DppEtlTaskNodeRelSaveReqVO> taskRelationList = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(dppEtlNodeDOList, dppEtlNewNodeSaveReqVO, dppEtlTaskSaveReqVO);

        boolean isChange = false;
        // Get relation log data by task code and version
        List<DppEtlTaskNodeRelLogDO> dppEtlTaskNodeRelLogDOList = iDppEtlTaskNodeRelLogService.list(Wrappers.lambdaQuery(DppEtlTaskNodeRelLogDO.class)
                .eq(DppEtlTaskNodeRelLogDO::getTaskCode, dppEtlTaskDO.getCode())
                .eq(DppEtlTaskNodeRelLogDO::getTaskVersion, dppEtlTaskDO.getVersion())
        );
        List<DppEtlTaskNodeRelSaveReqVO> processTaskRelationLogList = new ArrayList<>();
        if (dppEtlTaskNodeRelLogDOList.size() > 0) {
            for (DppEtlTaskNodeRelLogDO dppEtlTaskNodeRelLogDO : dppEtlTaskNodeRelLogDOList) {
                processTaskRelationLogList.add(BeanUtils.toBean(dppEtlTaskNodeRelLogDO, DppEtlTaskNodeRelSaveReqVO.class));
            }
        }

        if (taskRelationList.size() == processTaskRelationLogList.size()) {
            Set<DppEtlTaskNodeRelLogDO> taskRelationSet = new HashSet(taskRelationList);
            Set<DppEtlTaskNodeRelLogDO> processTaskRelationLogSet = new HashSet(processTaskRelationLogList);
            if (taskRelationSet.size() == processTaskRelationLogSet.size()) {
                taskRelationSet.removeAll(processTaskRelationLogSet);
                if (!taskRelationSet.isEmpty()) {
                    isChange = true;
                }
            } else {
                isChange = true;
            }
        } else {
            isChange = true;
        }
        Integer taskVersion = 0;
        if (isChange) {
            // Get the maximum version
            taskVersion = iDppEtlTaskLogService.queryMaxVersionByCode(dppEtlTaskDO.getCode());
            taskVersion += 1;
            dppEtlTaskSaveReqVO.setVersion(taskVersion);

            // Add or update task log
            DppEtlTaskLogSaveReqVO dppEtlTaskLogSaveReqVO = TaskConverter.fromDppEtlTaskLogSaveReqVO(dppEtlNewNodeSaveReqVO, dppEtlTaskSaveReqVO);
            dppEtlTaskLogSaveReqVO.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
            dppEtlTaskLogSaveReqVO.setCode(dppEtlTaskDO.getCode());
            dppEtlTaskLogSaveReqVO.setVersion(taskVersion);
            taskInfo.put("taskVersion", taskVersion);
            iDppEtlTaskLogService.createDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
        }
        this.updateDppEtlTask(dppEtlTaskSaveReqVO);

        Set<Integer> taskRelationSet = taskRelationList.stream().map(Objects::hashCode).collect(toSet());
        Set<Integer> processTaskRelationLogSet = processTaskRelationLogList.stream().map(Objects::hashCode).collect(toSet());

        boolean result = CollectionUtils.isEqualCollection(processTaskRelationLogSet, taskRelationSet);
        if (result) {
            return dppEtlTaskSaveReqVO;
        }

        // Delete relations first, then add new ones
        iDppEtlTaskNodeRelService.removeOldDppEtlTaskNodeRel(dppEtlTaskDO.getCode());

        // Add relations
        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(dppEtlNodeDOList, dppEtlNewNodeSaveReqVO, dppEtlTaskSaveReqVO);
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);

        // Add relation logs
        List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(dppEtlTaskNodeRelSaveReqVOS);
        for (DppEtlTaskNodeRelLogSaveReqVO dppEtlTaskNodeRelLogSaveReqVO : dppEtlTaskNodeRelLogSaveReqVOS) {
            dppEtlTaskNodeRelLogSaveReqVO.setTaskVersion(taskVersion);
            dppEtlTaskNodeRelLogSaveReqVO.setId(null);
        }
        iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLogBatch(dppEtlTaskNodeRelLogSaveReqVOS);

        List<DsResource> resourceList = new ArrayList<>();
        // Build ETL program required data
        Map<String, Object> mainArgs = TaskConverter.buildEtlTaskParams(dppEtlNewNodeSaveReqVO.getTaskDefinitionList(), nodeMap, taskInfo, resourceList);

        // Wrap node info DATAX, SPARK
        String taskDefinition = TaskConverter.buildEtlTaskDefinitionJson(taskExt.getEtlNodeId(), nodeName, nodeCode, 0, mainArgs, dppEtlNewNodeSaveReqVO.getDraftJson());

        // Node relations
        String taskRelation = TaskConverter.buildEtlTaskRelationJson(taskExt.getEtlRelationId(), nodeCode);

        // Location info
        String locations = TaskConverter.buildEtlTaskLocationsJson(dppEtlNewNodeSaveReqVO.getLocations(), nodeCode);

        dsTaskSaveReqDTO.setTaskDefinitionJson(taskDefinition);
        dsTaskSaveReqDTO.setTaskRelationJson(taskRelation);
        dsTaskSaveReqDTO.setLocations(locations);

        if (ScheduleConstants.DOLPHINSCHEDULER.equals(dppEtlTaskSaveReqVO.getScheduler())) {
            DsTaskSaveRespDTO task = dsEtlTaskService.updateTask(dsTaskSaveReqDTO, String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()), taskCode);

            if (!task.getSuccess()) {
                throw new ServiceException("dpp.error.task.update.fail", "Failed to update task: {0}",
                        task.getMsg().toString()); // Throw exception for task definition creation error
            }

            ProcessDefinition data = task.getData();

            // Update extended data
            taskExt.setEtlTaskVersion(data.getVersion());
            taskExt.setEtlNodeVersion(data.getTaskDefinitionList().get(0).getVersion());
            taskExt.setEtlRelationId(data.getTaskRelationList().get(0).getId());
            dppEtlTaskExtService.updateById(taskExt);
        }
        return dppEtlTaskSaveReqVO; // Return creation result
    }

    @Override
    public Map<String, Object> updateReleaseTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskId(dppEtlTaskDO.getId());
        dppEtlSchedulerPageReqVO.setTaskCode(dppEtlTaskDO.getCode());
        DppEtlSchedulerDO dppEtlSchedulerById = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);

        if (dppEtlSchedulerById == null) {
            throw new ServiceException("dpp.error.template.scheduler.missing", "Task template error, scheduler info not found!");
        }

        // If task status has not changed, return directly
        if (StringUtils.equals(dppEtlTaskDO.getStatus(), dppEtlNewNodeSaveReqVO.getReleaseState())) {
            return new HashMap<>();
        }

        if (StringUtils.equals("-2", dppEtlTaskDO.getStatus()) && StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            return new HashMap<>();
        }

        if (StringUtils.equals("-3", dppEtlTaskDO.getStatus()) && StringUtils.equals("1", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            return new HashMap<>();
        }

        //1: Offline task 2: Real-time task 3: Data development task 4: Job task
        String type = dppEtlTaskDO.getType();
        if (StringUtils.equals("4", type)) {
            wrapCustomNodeStatus(dppEtlTaskDO.getId(), dppEtlNewNodeSaveReqVO.getReleaseState());
        }

//        try{
        collectMainTaskIdsForStatusChange(dppEtlNewNodeSaveReqVO, dppEtlTaskDO, dppEtlSchedulerById);
//        }catch (Exception e){
//            if(StringUtils.equals("4",type)){
//                String releaseState = dppEtlNewNodeSaveReqVO.getReleaseState();
//                wrapCustomNodeStatus(dppEtlTaskDO.getId(),StringUtils.equals("1",releaseState) ? "0":"1");
//            }
//            throw e;
//        }
        return new HashMap<>();
    }

    private void collectMainTaskIdsForStatusChange(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, DppEtlTaskDO dppEtlTaskDO, DppEtlSchedulerDO dppEtlSchedulerById) {

        // Offline operation
        if (StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            if (dppEtlSchedulerById.getDsId() != null && dppEtlSchedulerById.getDsId() > 0) {
                DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.releaseTask("OFFLINE", String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
                if (dsStatusRespDTO == null || !dsStatusRespDTO.getSuccess()) {
                    throw new ServiceException("dpp.error.task.publish.fail", "Failed to publish or offline task!");
                }
                DsStatusRespDTO dsStatusRespDTO1 = iDsEtlSchedulerService.offlineScheduler(dppEtlTaskDO.getProjectCode(), dppEtlSchedulerById.getDsId());
                if (!dsStatusRespDTO1.getData()) {
                    throw new ServiceException("dpp.error.scheduler.offline", "Failed to offline scheduler!");
                }
            }
            // Update task status
            if (!StringUtils.equals("-2", dppEtlTaskDO.getStatus()) && !StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
                updateTaskStatus(dppEtlTaskDO.getId(), dppEtlNewNodeSaveReqVO.getReleaseState());
            } else {
                updateTaskStatus(dppEtlTaskDO.getId(), "-2");
            }
        }

        // Online operation
        DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.releaseTask("ONLINE", String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
        String responseMsg = dsStatusRespDTO.getMsg();
        if (responseMsg.contains("SubWorkflowDefinition") && responseMsg.contains("is not online")) {
            throw new RuntimeException(MessageUtils.messageWithFallback(
                    "dpp.error.workflow.child.offline", "Some child workflows are offline; bring them online first"));
        }
        if (dsStatusRespDTO == null || !dsStatusRespDTO.getSuccess()) {
            throw new ServiceException("dpp.error.task.publish.only.fail", "Failed to publish task");
        }

        DsSchedulerRespDTO dsSchedulerRespDTO;
        if (dppEtlSchedulerById.getDsId() == null || dppEtlSchedulerById.getDsId() < 1) {
            dsSchedulerRespDTO = createOrUpdateScheduler(dppEtlSchedulerById, dppEtlTaskDO);
        } else {
            dsSchedulerRespDTO = updateExistingScheduler(dppEtlSchedulerById, dppEtlTaskDO);
        }

        // Update scheduler and bring online
        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dsSchedulerRespDTO, dppEtlTaskDO);
        dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());

        DsStatusRespDTO dsStatusRespDTO1 = iDsEtlSchedulerService.onlineScheduler(dppEtlTaskDO.getProjectCode(), dppEtlSchedulerSaveReqVO.getDsId());
        if (!dsStatusRespDTO1.getData()) {
            throw new ServiceException("dpp.error.scheduler.online", "Failed to online scheduler!");
        }

        // Update scheduler
        iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);

        // Update task status
        if (!StringUtils.equals("-2", dppEtlTaskDO.getStatus()) && !StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
            updateTaskStatus(dppEtlTaskDO.getId(), dppEtlNewNodeSaveReqVO.getReleaseState());
        } else {
            updateTaskStatus(dppEtlTaskDO.getId(), "-3");
        }
    }

    /**
     * @param releaseState // Upper/lower limit 0: not online, 1: online
     */
    private void wrapCustomNodeStatus(Long id, String releaseState) {
        DppEtlTaskRespVO dppEtlTaskById = this.getDppEtlTaskById(id);
        List<DppEtlNodeRespVO> taskDefinitionList = dppEtlTaskById.getTaskDefinitionList();

        // Loop to get custom tasks
        for (DppEtlNodeRespVO dppEtlNodeRespVO : taskDefinitionList) {
            buildSubCustomTaskIdList(dppEtlNodeRespVO, releaseState);
        }
    }

    private DppEtlNewNodeSaveReqVO buildSubCustomTaskIdList(DppEtlNodeRespVO dppEtlNodeRespVO, String releaseState) {
        String parameters = dppEtlNodeRespVO.getParameters();
        Map<String, Object> stringObjectMap = JSONUtils.convertTaskDefinitionJsonMap(parameters);
        long subTaskId = MapUtils.getLongValue(stringObjectMap, "subTaskId");
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(subTaskId);
        if ((StringUtils.equals("0", dppEtlTaskDO.getStatus()) || StringUtils.equals("-2", dppEtlTaskDO.getStatus()))
                && StringUtils.equals("1", releaseState)) {
            throw new RuntimeException(MessageUtils.messageWithFallback(
                    "dpp.error.workflow.child.offline", "Some child workflows are offline; bring them online first"));
        }
//
//
//        if(StringUtils.equals("-2",dppEtlTaskDO.getStatus()) || StringUtils.equals("-3",dppEtlTaskDO.getStatus())){
//            DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO = new DppEtlNewNodeSaveReqVO();
//            dppEtlNewNodeSaveReqVO.setId(String.valueOf(dppEtlTaskDO.getId()));
//            return dppEtlNewNodeSaveReqVO;
//        }
        return null;
    }

    // Update task status
    private void updateTaskStatus(Long taskId, String releaseState) {
        DppEtlTaskSaveReqVO updateReqVO = new DppEtlTaskSaveReqVO();
        updateReqVO.setId(taskId);
        updateReqVO.setStatus(releaseState);
        this.updateDppEtlTask(updateReqVO);
    }

    // Create or update scheduler
    private DsSchedulerRespDTO createOrUpdateScheduler(DppEtlSchedulerDO dppEtlSchedulerById, DppEtlTaskDO dppEtlTaskDO) {
        DsSchedulerSaveReqDTO dsSchedulerSaveReqDTO = TaskConverter.createSchedulerRequest(dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
        DsSchedulerRespDTO dsSchedulerRespDTO = iDsEtlSchedulerService.saveScheduler(dsSchedulerSaveReqDTO, String.valueOf(dppEtlTaskDO.getProjectCode()));
        if (dsSchedulerRespDTO == null || !dsSchedulerRespDTO.getSuccess()) {
            DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            if (byTaskCode == null || !byTaskCode.getSuccess()) {
                throw new ServiceException("dpp.error.scheduler.create", "Failed to create scheduler!");
            }
            Schedule data = byTaskCode.getData();
            DsSchedulerUpdateReqDTO schedulerUpdateRequest = TaskConverter.createSchedulerUpdateRequest(data.getId(), dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
            dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(schedulerUpdateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
            if (dsSchedulerRespDTO == null || !dsSchedulerRespDTO.getSuccess()) {
                throw new ServiceException("dpp.error.scheduler.update", "Failed to update scheduler!");
            }
        }
        return dsSchedulerRespDTO;
    }

    // Update existing scheduler
    private DsSchedulerRespDTO updateExistingScheduler(DppEtlSchedulerDO dppEtlSchedulerById, DppEtlTaskDO dppEtlTaskDO) {
        DsSchedulerUpdateReqDTO schedulerUpdateRequest = TaskConverter.createSchedulerUpdateRequest(dppEtlSchedulerById.getDsId(), dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
        DsSchedulerRespDTO dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(schedulerUpdateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
        if (dsSchedulerRespDTO == null || !dsSchedulerRespDTO.getSuccess()) {
            DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            if (byTaskCode == null || !byTaskCode.getSuccess()) {
                DsSchedulerSaveReqDTO dsSchedulerSaveReqDTO = TaskConverter.createSchedulerRequest(dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
                DsSchedulerRespDTO saveScheduler = iDsEtlSchedulerService.saveScheduler(dsSchedulerSaveReqDTO, String.valueOf(dppEtlTaskDO.getProjectCode()));
                if (saveScheduler == null || !saveScheduler.getSuccess()) {
                    throw new ServiceException("dpp.error.scheduler.create", "Failed to create scheduler!");
                }
                return byTaskCode;
            }
            Schedule data = byTaskCode.getData();
            DsSchedulerUpdateReqDTO updateRequest = TaskConverter.createSchedulerUpdateRequest(data.getId(), dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
            dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(updateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
            if (dsSchedulerRespDTO == null || !dsSchedulerRespDTO.getSuccess()) {
                throw new ServiceException("dpp.error.scheduler.update", "Failed to update scheduler");
            }
        }
        return dsSchedulerRespDTO;
    }


    @Override
    public DppEtlTaskRespVO getDppEtlTaskById(Long id) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(id);
        DppEtlTaskRespVO bean = BeanUtils.toBean(dppEtlTaskDO, DppEtlTaskRespVO.class);

        List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList = this.getTaskNodeRelList(bean);
        bean.setTaskRelationJson(dppEtlTaskNodeRelRespVOList);
        String type = bean.getType();

        List<DppEtlNodeRespVO> etlNodeLogRespVOList = this.getNodeRespListByTaskNodeRelList(dppEtlTaskNodeRelRespVOList);

        bean.setTaskDefinitionList(removeDuplicateById(etlNodeLogRespVOList, type));
        return bean;
    }


    @Override
    @Transactional
    public DppEtlTaskSaveReqVO createProcessDefinition(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        if (ScheduleConstants.QUARTZ.equals(dppEtlNewNodeSaveReqVO.getScheduler())) {
            return createProcessDefinitionQuartz(dppEtlNewNodeSaveReqVO);
        }
        // Compatible with creating task first, then enriching details later
        String saveReqVOId = dppEtlNewNodeSaveReqVO.getId();
        boolean isUpdate = StringUtils.isNotEmpty(saveReqVOId);

        DsTaskSaveReqDTO dsTaskSaveReqDTO = TaskConverter.buildDsTaskSaveReq(dppEtlNewNodeSaveReqVO);
        //
        DsTaskSaveRespDTO task = dsEtlTaskService.createTask(dsTaskSaveReqDTO, dppEtlNewNodeSaveReqVO.getProjectCode());

        if (!task.getSuccess()) {
            throw new ServiceException("dpp.error.task.create.fail", "Failed to create task: {0}",
                    task.getMsg().toString()); // Throw exception for task definition creation error
        }
        ProcessDefinition data = task.getData();

        // Save
        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = TaskConverter.convertToDppEtlTaskSaveReqVO(dppEtlNewNodeSaveReqVO, data);
        Long dppEtlTask;
        try {
            if (isUpdate) {
                dppEtlTask = JSONUtils.convertToLong(saveReqVOId);
                dppEtlTaskSaveReqVO.setId(dppEtlTask);
                this.updateDppEtlTask(dppEtlTaskSaveReqVO);
            } else {
                dppEtlTask = this.createDppEtlTask(dppEtlTaskSaveReqVO);
            }
            dppEtlTaskSaveReqVO.setId(dppEtlTask);

            DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dppEtlTask, dppEtlTaskSaveReqVO.getCode(), dppEtlNewNodeSaveReqVO);
            if (isUpdate) {
                DppEtlSchedulerDO dppEtlSchedulerById = getDppEtlScheduler(dppEtlTaskSaveReqVO.getCode(), dppEtlTaskSaveReqVO.getId());
                dppEtlSchedulerSaveReqVO.setTaskCode(dppEtlTaskSaveReqVO.getCode());
                dppEtlSchedulerSaveReqVO.setTaskId(dppEtlTaskSaveReqVO.getId());
                dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());
                iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);
            } else {
                iDppEtlSchedulerService.createDppEtlScheduler(dppEtlSchedulerSaveReqVO);
            }

            DppEtlTaskLogSaveReqVO dppEtlTaskLogSaveReqVO = TaskConverter.fromDppEtlTaskLogSaveReqVO(dppEtlNewNodeSaveReqVO, data);
            Long dppEtlTaskLog = iDppEtlTaskLogService.createDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
            dppEtlTaskLogSaveReqVO.setId(dppEtlTaskLog);

            List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(data, dppEtlNewNodeSaveReqVO);
            List<DppEtlNodeDO> dppEtlNodeBatch = iDppEtlNodeService.createDppEtlNodeBatch(dppEtlNodeSaveReqVOList);

            List<DppEtlNodeLogSaveReqVO> dppEtlNodeLogSaveReqVOS = TaskConverter.convertToDppEtlNodeLogSaveReqVOList(data, dppEtlNewNodeSaveReqVO);

            List<DppEtlNodeLogDO> dppEtlNodeLogBatch = iDppEtlNodeLogService.createDppEtlNodeLogBatch(dppEtlNodeLogSaveReqVOS);

            List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(data.getTaskRelationList(), dppEtlNewNodeSaveReqVO, dppEtlNodeBatch, dppEtlTaskSaveReqVO, data.getCode(), data.getVersion());
            iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);

            List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(data.getTaskRelationList(), dppEtlNewNodeSaveReqVO, dppEtlNodeLogBatch, dppEtlTaskLogSaveReqVO, data.getCode(), data.getVersion());
            iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLogBatch(dppEtlTaskNodeRelLogSaveReqVOS);
        } catch (Exception e) {
            // Same rollback-compensation as createSparkEtlTask: the workflow was already
            // created in DolphinScheduler while the local transaction is not. Remove it
            // so a retry does not fail with "process definition name already exists".
            // Invariant: createTask always hits the DS *create* endpoint and returns the
            // freshly created definition, so data.getCode() is never a pre-existing one.
            // If createTask is ever changed to update-in-place, revisit this cleanup.
            try {
                dsEtlTaskService.deleteTask(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()),
                        String.valueOf(data.getCode()));
            } catch (Exception cleanupEx) {
                log.error("Failed to delete DolphinScheduler process definition {} after local save failure",
                        data.getCode(), cleanupEx);
            }
            throw e;
        }

        return dppEtlTaskSaveReqVO; // Return creation result
    }

    /**
     * Creates a task.
     *
     * @param dppEtlNewNodeSaveReqVO
     * @return
     */
    private DppEtlTaskSaveReqVO createProcessDefinitionQuartz(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        // Support creating a task before completing its details.
        String saveReqVOId = dppEtlNewNodeSaveReqVO.getId();
        boolean isUpdate = StringUtils.isNotEmpty(saveReqVOId);
        // Create the scheduler.
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(Long.valueOf(saveReqVOId));
        dppEtlTaskDO.setCronExpression(dppEtlNewNodeSaveReqVO.getCrontab());
        Long quartzId = dppTaskQuartzService.create(dppEtlTaskDO, "dppQuartzJob.dataDevelopment(%sL)");

        // Create or update scheduler information.
        Long taskId = JSONUtils.convertToLong(saveReqVOId);
        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = BeanUtil.copyProperties(dppEtlNewNodeSaveReqVO, DppEtlTaskSaveReqVO.class);
        dppEtlTaskSaveReqVO.setStatus("0");
        dppEtlTaskSaveReqVO.setLocations(JSON.toJSONString(dppEtlNewNodeSaveReqVO.getLocations()));
        if (isUpdate) {
            dppEtlTaskSaveReqVO.setQuartzId(quartzId);
            this.updateDppEtlTask(dppEtlTaskSaveReqVO);
        } else {
            taskId = this.createDppEtlTask(dppEtlTaskSaveReqVO);
        }
        dppEtlTaskSaveReqVO.setId(taskId);

        // Create scheduling information.
        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(taskId, dppEtlTaskSaveReqVO.getCode(), dppEtlNewNodeSaveReqVO);
        if (isUpdate) {
            DppEtlSchedulerDO dppEtlSchedulerById = getDppEtlScheduler(dppEtlTaskSaveReqVO.getCode(), dppEtlTaskSaveReqVO.getId());
            dppEtlSchedulerSaveReqVO.setTaskCode(dppEtlTaskSaveReqVO.getCode());
            dppEtlSchedulerSaveReqVO.setTaskId(dppEtlTaskSaveReqVO.getId());
            dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());
            dppEtlSchedulerSaveReqVO.setQuartzId(quartzId);
            iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);
        } else {
            iDppEtlSchedulerService.createDppEtlScheduler(dppEtlSchedulerSaveReqVO);
        }

        // Create the task log.
        DppEtlTaskLogSaveReqVO dppEtlTaskLogSaveReqVO = BeanUtils.toBean(dppEtlNewNodeSaveReqVO, DppEtlTaskLogSaveReqVO.class);
        dppEtlTaskLogSaveReqVO.setId(null);
        dppEtlTaskLogSaveReqVO.setDsId(0L);
        Long dppEtlTaskLog = iDppEtlTaskLogService.createDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
        dppEtlTaskLogSaveReqVO.setId(dppEtlTaskLog);

        // Create nodes.
        List<Map<String, Object>> list = JSONUtils.convertTaskDefinitionJson(dppEtlNewNodeSaveReqVO.getTaskDefinitionList());
        List<TaskDefinition> taskDefinitionList = BeanUtil.copyToList(list, TaskDefinition.class);
        List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(taskDefinitionList, dppEtlNewNodeSaveReqVO);
        List<DppEtlNodeDO> dppEtlNodeBatch = iDppEtlNodeService.createDppEtlNodeBatch(dppEtlNodeSaveReqVOList);

        // Create node logs.
        List<DppEtlNodeLogSaveReqVO> dppEtlNodeLogSaveReqVOS = BeanUtil.copyToList(dppEtlNodeSaveReqVOList, DppEtlNodeLogSaveReqVO.class);
        List<DppEtlNodeLogDO> dppEtlNodeLogBatch = iDppEtlNodeLogService.createDppEtlNodeLogBatch(dppEtlNodeLogSaveReqVOS);

        Integer version = dppEtlNewNodeSaveReqVO.getVersion();
        String code = dppEtlNewNodeSaveReqVO.getCode();

        // Create node relationship information.
        list = JSONUtils.convertTaskDefinitionJson(dppEtlNewNodeSaveReqVO.getTaskRelationJson());
        List<ProcessTaskRelation> processTaskRelations = BeanUtil.copyToList(list, ProcessTaskRelation.class);
        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(processTaskRelations, dppEtlNewNodeSaveReqVO, dppEtlNodeBatch, dppEtlTaskSaveReqVO, code, version);
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);

        // Create node relationship logs.
        List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(processTaskRelations, dppEtlNewNodeSaveReqVO, dppEtlNodeLogBatch, dppEtlTaskLogSaveReqVO, code, version);
        iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLogBatch(dppEtlTaskNodeRelLogSaveReqVOS);

        return dppEtlTaskSaveReqVO; // Return the creation result.
    }

    @Override
    public DppEtlTaskSaveReqVO updateProcessDefinition(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        if (StringUtils.equals("1", dppEtlTaskDO.getStatus()) || StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
            throw new ServiceException("dpp.error.task.online.modify",
                    "Online tasks cannot be modified; take the task offline first");
        }

        // Support creating a task before completing its details.
        if (ScheduleConstants.QUARTZ.equals(dppEtlTaskDO.getScheduler())) {
            return updateProcessDefinitionQuartz(dppEtlNewNodeSaveReqVO, dppEtlTaskDO);
        }

        DsTaskSaveReqDTO dsTaskSaveReqDTO = TaskConverter.buildDsTaskSaveReq(dppEtlNewNodeSaveReqVO);
        DsTaskSaveRespDTO task = dsEtlTaskService.updateTask(dsTaskSaveReqDTO
                , String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()), String.valueOf(dppEtlTaskDO.getCode()));

        if (!task.getSuccess()) {
            throw new ServiceException("dpp.error.task.update.fail", "Failed to update task: {0}",
                    task.getMsg().toString()); // Throw exception for task definition creation error
        }
        ProcessDefinition data = task.getData();

        this.releaseTaskCrontab(dppEtlNewNodeSaveReqVO);

        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = TaskConverter.convertToDppEtlTaskSaveReqVO(dppEtlNewNodeSaveReqVO, data);
        dppEtlTaskSaveReqVO.setId(dppEtlTaskDO.getId());
        this.updateDppEtlTask(dppEtlTaskSaveReqVO);


        // Delete relations first, then add new ones
        List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList = iDppEtlTaskNodeRelService.removeOldDppEtlTaskNodeRel(dppEtlTaskDO.getCode());
        // Delete nodes first, then add new ones
        iDppEtlNodeService.removeOldDppEtlNode(TaskConverter.getPreAndPostNodeCodeList(dppEtlTaskNodeRelRespVOList));

        // Add new
        List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(data, dppEtlNewNodeSaveReqVO);
        List<DppEtlNodeDO> dppEtlNodeBatch = iDppEtlNodeService.createDppEtlNodeBatch(dppEtlNodeSaveReqVOList);
        // Add new
        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(data.getTaskRelationList(), dppEtlNewNodeSaveReqVO, dppEtlNodeBatch, dppEtlTaskSaveReqVO, data.getCode(), data.getVersion());
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);


        DppEtlTaskLogSaveReqVO dppEtlTaskLogSaveReqVO = TaskConverter.fromDppEtlTaskLogSaveReqVO(dppEtlNewNodeSaveReqVO, data);
        DppEtlTaskLogRespVO dppEtlTaskLogByRequest = this.getDppEtlTaskLogByRequest(dppEtlTaskLogSaveReqVO);
        if (dppEtlTaskLogByRequest == null) {
            Long dppEtlTaskLog = iDppEtlTaskLogService.createDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
            dppEtlTaskLogSaveReqVO.setId(dppEtlTaskLog);
        } else {
            dppEtlTaskLogSaveReqVO.setId(dppEtlTaskLogByRequest.getId());
            iDppEtlTaskLogService.updateDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
        }


        List<DppEtlNodeLogSaveReqVO> dppEtlNodeLogSaveReqVOS = TaskConverter.convertToDppEtlNodeLogSaveReqVOList(data, dppEtlNewNodeSaveReqVO);
        List<DppEtlNodeLogDO> dppEtlNodeLogBatch = new ArrayList<>();
        for (DppEtlNodeLogSaveReqVO dppEtlNodeLogSaveReqVO : dppEtlNodeLogSaveReqVOS) {
            DppEtlNodeLogDO dppEtlNodeLogRespVOByReqVO = this.getDppEtlNodeLogByCodeAndVersion(dppEtlNodeLogSaveReqVO);
            if (dppEtlNodeLogRespVOByReqVO == null) {
                dppEtlNodeLogRespVOByReqVO = iDppEtlNodeLogService.createDppEtlNodeLogNew(dppEtlNodeLogSaveReqVO);
            }
            dppEtlNodeLogBatch.add(dppEtlNodeLogRespVOByReqVO);
        }

        List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(data.getTaskRelationList(), dppEtlNewNodeSaveReqVO, dppEtlNodeLogBatch, dppEtlTaskLogSaveReqVO, data.getCode(), data.getVersion());
        for (DppEtlTaskNodeRelLogSaveReqVO dppEtlTaskNodeRelLogSaveReqVO : dppEtlTaskNodeRelLogSaveReqVOS) {
            DppEtlTaskNodeRelLogRespVO dppEtlTaskNodeRelLogById = this.getDppEtlTaskNodeRelLogByRequest(dppEtlTaskNodeRelLogSaveReqVO);
            if (dppEtlTaskNodeRelLogById == null) {
                iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLog(dppEtlTaskNodeRelLogSaveReqVO);

            }
        }
        return dppEtlTaskSaveReqVO;
    }

    private DppEtlTaskSaveReqVO updateProcessDefinitionQuartz(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, DppEtlTaskDO dppEtlTaskDO) {

        this.releaseTaskCrontab(dppEtlNewNodeSaveReqVO);

        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = BeanUtil.copyProperties(dppEtlNewNodeSaveReqVO, DppEtlTaskSaveReqVO.class);
        dppEtlTaskSaveReqVO.setId(dppEtlTaskDO.getId());
        dppEtlTaskSaveReqVO.setLocations(JSONUtils.toJson(dppEtlNewNodeSaveReqVO.getLocations()));
        this.updateDppEtlTask(dppEtlTaskSaveReqVO);

        // Delete relationships before inserting replacements.
        List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList = iDppEtlTaskNodeRelService.removeOldDppEtlTaskNodeRel(dppEtlTaskDO.getCode());
        // Delete nodes before inserting replacements.
        iDppEtlNodeService.removeOldDppEtlNode(TaskConverter.getPreAndPostNodeCodeList(dppEtlTaskNodeRelRespVOList));

        // Create nodes.
        List<Map<String, Object>> list = JSONUtils.convertTaskDefinitionJson(dppEtlNewNodeSaveReqVO.getTaskDefinitionList());
        List<TaskDefinition> taskDefinitionList = BeanUtil.copyToList(list, TaskDefinition.class);
        List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(taskDefinitionList, dppEtlNewNodeSaveReqVO);
        List<DppEtlNodeDO> dppEtlNodeBatch = iDppEtlNodeService.createDppEtlNodeBatch(dppEtlNodeSaveReqVOList);

        // Create node relationship information.
        Integer version = dppEtlNewNodeSaveReqVO.getVersion();
        String code = dppEtlNewNodeSaveReqVO.getCode();
        list = JSONUtils.convertTaskDefinitionJson(dppEtlNewNodeSaveReqVO.getTaskRelationJson());
        List<ProcessTaskRelation> processTaskRelations = BeanUtil.copyToList(list, ProcessTaskRelation.class);
        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(processTaskRelations, dppEtlNewNodeSaveReqVO, dppEtlNodeBatch, dppEtlTaskSaveReqVO, code, version);
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);

        // Create the task log.
        DppEtlTaskLogSaveReqVO dppEtlTaskLogSaveReqVO = BeanUtils.toBean(dppEtlNewNodeSaveReqVO, DppEtlTaskLogSaveReqVO.class);
        DppEtlTaskLogRespVO dppEtlTaskLogByRequest = this.getDppEtlTaskLogByRequest(dppEtlTaskLogSaveReqVO);
        if (dppEtlTaskLogByRequest == null) {
            Long dppEtlTaskLog = iDppEtlTaskLogService.createDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
            dppEtlTaskLogSaveReqVO.setId(dppEtlTaskLog);
        } else {
            dppEtlTaskLogSaveReqVO.setId(dppEtlTaskLogByRequest.getId());
            iDppEtlTaskLogService.updateDppEtlTaskLog(dppEtlTaskLogSaveReqVO);
        }

        // Create node logs.
        List<DppEtlNodeLogSaveReqVO> dppEtlNodeLogSaveReqVOS = BeanUtil.copyToList(dppEtlNodeSaveReqVOList, DppEtlNodeLogSaveReqVO.class);
        List<DppEtlNodeLogDO> dppEtlNodeLogBatch = new ArrayList<>();
        for (DppEtlNodeLogSaveReqVO dppEtlNodeLogSaveReqVO : dppEtlNodeLogSaveReqVOS) {
            DppEtlNodeLogDO dppEtlNodeLogRespVOByReqVO = this.getDppEtlNodeLogByCodeAndVersion(dppEtlNodeLogSaveReqVO);
            if (dppEtlNodeLogRespVOByReqVO == null) {
                dppEtlNodeLogRespVOByReqVO = iDppEtlNodeLogService.createDppEtlNodeLogNew(dppEtlNodeLogSaveReqVO);
            }
            dppEtlNodeLogBatch.add(dppEtlNodeLogRespVOByReqVO);
        }

        // Create node relationship logs.
        List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(processTaskRelations, dppEtlNewNodeSaveReqVO, dppEtlNodeLogBatch, dppEtlTaskLogSaveReqVO, code, version);
        for (DppEtlTaskNodeRelLogSaveReqVO dppEtlTaskNodeRelLogSaveReqVO : dppEtlTaskNodeRelLogSaveReqVOS) {
            DppEtlTaskNodeRelLogRespVO dppEtlTaskNodeRelLogById = this.getDppEtlTaskNodeRelLogByRequest(dppEtlTaskNodeRelLogSaveReqVO);
            if (dppEtlTaskNodeRelLogById == null) {
                iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLog(dppEtlTaskNodeRelLogSaveReqVO);

            }
        }
        return dppEtlTaskSaveReqVO;
    }

    @Override
    public Map<String, Object> releaseTaskCrontab(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskId(dppEtlTaskDO.getId());
        dppEtlSchedulerPageReqVO.setTaskCode(dppEtlTaskDO.getCode());
        DppEtlSchedulerDO dppEtlSchedulerById = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);
        // Compensation
        if (dppEtlSchedulerById == null) {
            DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dppEtlTaskDO.getId(), dppEtlTaskDO.getCode(), dppEtlNewNodeSaveReqVO);
            dppEtlSchedulerById = iDppEtlSchedulerService.createDppEtlSchedulerNew(dppEtlSchedulerSaveReqVO);
        }

        if (StringUtils.equals("1", dppEtlSchedulerById.getStatus())) {
            throw new ServiceException("dpp.error.scheduler.online.modify",
                    "The scheduler is online and cannot be modified; take it offline first");
        }

        if (StringUtils.isEmpty(dppEtlNewNodeSaveReqVO.getCrontab()) ||
                StringUtils.equals(dppEtlSchedulerById.getCronExpression(), dppEtlNewNodeSaveReqVO.getCrontab())) {
            return new HashMap<>();
        }
        DsSchedulerRespDTO dsSchedulerRespDTO = null;
        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = new DppEtlSchedulerSaveReqVO();
        if (dppEtlSchedulerById.getDsId() != null && dppEtlSchedulerById.getDsId() > 0) {
            //     * Update scheduler (only callable after task is published)
            DsSchedulerUpdateReqDTO schedulerUpdateRequest = TaskConverter.createSchedulerUpdateRequest(dppEtlSchedulerById.getDsId(), dppEtlNewNodeSaveReqVO.getCrontab(), dppEtlTaskDO.getCode());
            dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(schedulerUpdateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
            if (dsSchedulerRespDTO == null || !dsSchedulerRespDTO.getSuccess()) {
                DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
                if (byTaskCode != null && byTaskCode.getSuccess()) {
                    Schedule data = byTaskCode.getData();
                    DsSchedulerUpdateReqDTO updateRequest = TaskConverter.createSchedulerUpdateRequest(data.getId(), dppEtlNewNodeSaveReqVO.getCrontab(), dppEtlTaskDO.getCode());
                    dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(updateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
                    if (dsSchedulerRespDTO == null || !dsSchedulerRespDTO.getSuccess()) {
                        throw new ServiceException("dpp.error.scheduler.update", "Failed to update scheduler");
                    }
                }
            }
            dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dsSchedulerRespDTO, dppEtlTaskDO);
        } else {
            dppEtlSchedulerSaveReqVO = new DppEtlSchedulerSaveReqVO();
            dppEtlSchedulerSaveReqVO.setCronExpression(dppEtlNewNodeSaveReqVO.getCrontab());
        }
        // Update the Quartz scheduled task.
        if (dppEtlSchedulerById.getQuartzId() != null && dppEtlSchedulerById.getQuartzId() > 0) {
            dppTaskQuartzService.update(dppEtlSchedulerById.getQuartzId(), dppEtlNewNodeSaveReqVO.getCrontab());
        }
        dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());
        iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);


        return new HashMap<>();
    }

    @Override
    public DppEtlTaskUpdateQueryRespVO getuUpdateQueryInfo(Long id) {
        MPJLambdaWrapper<DppEtlTaskDO> lambdaWrapper = new MPJLambdaWrapper();
        lambdaWrapper.selectAll(DppEtlTaskDO.class)
                .select("t3.NICK_NAME AS personChargeName")
                .leftJoin("SYSTEM_USER t3 on t.PERSON_CHARGE = t3.USER_ID AND t3.DEL_FLAG = '0'")
                .eq(DppEtlTaskDO::getId, id);

        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectJoinOne(DppEtlTaskDO.class, lambdaWrapper);
        List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList = this.getTaskNodeRelList(BeanUtils.toBean(dppEtlTaskDO, DppEtlTaskRespVO.class));

        DppEtlTaskUpdateQueryRespVO bean = new DppEtlTaskUpdateQueryRespVO(dppEtlTaskDO);
        bean.setTaskRelationJsonFromNodeRelList(dppEtlTaskNodeRelRespVOList);
        String type = bean.getType();

        // Get scheduler info
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskCode(bean.getCode());
        dppEtlSchedulerPageReqVO.setTaskId(bean.getId());
        DppEtlSchedulerDO dppEtlSchedulerById = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);
        dppEtlSchedulerById = dppEtlSchedulerById == null ? new DppEtlSchedulerDO() : dppEtlSchedulerById;
        bean.setCrontab(dppEtlSchedulerById.getCronExpression());
        bean.setSchedulerState(dppEtlSchedulerById.getStatus());

        // Get the last execution instance
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = dppEtlTaskInstanceService.getLastTaskInstanceByTaskCode(bean.getCode());
        if (dppEtlTaskInstanceDO != null) {
            bean.setLastExecuteTime(dppEtlTaskInstanceDO.getStartTime());
            bean.setLastExecuteStatus(dppEtlTaskInstanceDO.getStatus());
        }
        List<DppEtlNodeRespVO> etlNodeLogRespVOList = this.getNodeRespListByTaskNodeRelList(dppEtlTaskNodeRelRespVOList);
        if (etlNodeLogRespVOList.size() > 0) {
            for (DppEtlNodeRespVO dppEtlNodeRespVO : etlNodeLogRespVOList) {
                if (StringUtils.equals(TaskComponentTypeEnum.DB_READER.getCode(), dppEtlNodeRespVO.getComponentType())) {
                    String nodeCode = dppEtlNodeRespVO.getCode();
                    JSONObject taskParams = JSONObject.parse(dppEtlNodeRespVO.getParameters());
                    // Read mode 1: Full 2: ID increment 3: Time range increment, default Full
                    String readModeType = taskParams.getString("readModeType");
                    if (StringUtils.equals("2", readModeType)) {
                        JSONObject idIncrementConfig = taskParams.getJSONObject("idIncrementConfig");
                        String incrementColumn = idIncrementConfig.getString("incrementColumn");
                        String cacheKey = TaskConverter.ETL_READER_ID_KEY + nodeCode + ":" + incrementColumn;
                        if (redisService.hasKey(cacheKey)) {
                            // Redis stores the greatest completed ID; the next inclusive start is cursor + 1.
                            BigInteger completedCursor = new BigInteger(redisService.get(cacheKey));
                            idIncrementConfig.put("incrementStart",
                                    completedCursor.add(BigInteger.ONE).toString());
                        }
                    } else if (StringUtils.equals("3", readModeType)) {
                        JSONObject dateIncrementConfig = taskParams.getJSONObject("dateIncrementConfig");
                        List<JSONObject> columnList = dateIncrementConfig.getJSONArray("column").stream().map(e -> {
                            return (JSONObject) e;
                        }).collect(Collectors.toList());
                        for (int i = 0; i < columnList.size(); i++) {
                            JSONObject jsonObject = columnList.get(i);
                            // Type 1: Fixed value 2: Time range 3: SQL expression
                            if (!StringUtils.equals("2", jsonObject.getString("type"))) {
                                continue;
                            }
                            // Increment column
                            String incrementColumn = jsonObject.getString("incrementColumn");
                            String cacheKey = TaskConverter.ETL_READER_DATE_KEY + nodeCode + ":" + incrementColumn;
                            if (redisService.hasKey(cacheKey)) {
                                jsonObject.put("cursorTime", redisService.get(cacheKey));
                            }
                        }
                    }
                    dppEtlNodeRespVO.setParameters(taskParams.toJSONString());
                }
            }
        }
        bean.setTaskDefinitionList(removeDuplicateById(etlNodeLogRespVOList, type));
        bean.createTaskConfig();
        return bean;
    }


    public List<DppEtlNodeRespVO> getNodeRespListByTaskNodeRelList(List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList) {

        if (CollectionUtils.isEmpty(dppEtlTaskNodeRelRespVOList)) {
            return new ArrayList<>();
        }

        // Collect all preNodeCode and postNodeCode
        Set<String> nodeCodeSet = new HashSet<>();
        for (DppEtlTaskNodeRelRespVO relVO : dppEtlTaskNodeRelRespVOList) {
            if (relVO.getPreNodeCode() != null) {
                nodeCodeSet.add(relVO.getPreNodeCode());
            }
            if (relVO.getPostNodeCode() != null) {
                nodeCodeSet.add(relVO.getPostNodeCode());
            }
        }

        if (CollectionUtils.isEmpty(nodeCodeSet)) {
            return new ArrayList<>();
        }

        // Query node info
        DppEtlNodePageReqVO pageReqVO = new DppEtlNodePageReqVO();
        pageReqVO.setCodeList(new ArrayList<>(nodeCodeSet));
        return iDppEtlNodeService.getDppEtlNodeRespList(pageReqVO);
    }

    @Override
    public Long getTaskIdByTaskCode(String taskCode) {
        DppEtlTaskDO dppEtlTaskDO = baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getCode, taskCode)
                .select(DppEtlTaskDO::getId));
        if (dppEtlTaskDO != null) {
            return dppEtlTaskDO.getId();
        }
        return null;
    }

    @Override
    public DppEtlTaskRespDTO getTaskByTaskCode(String taskCode) {
        DppEtlTaskDO dppEtlTaskDO = baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getCode, taskCode));
        if (dppEtlTaskDO != null) {
            return BeanUtils.toBean(dppEtlTaskDO, DppEtlTaskRespDTO.class);
        }
        return null;
    }

    /**
     * Create request object and get node log by dsId
     *
     * @param dppEtlNodeLogSaveReqVO Node log save request object
     * @return DppEtlNodeLogDO Return node log info
     */
    public DppEtlNodeLogDO getDppEtlNodeLogByDsId(DppEtlNodeLogSaveReqVO dppEtlNodeLogSaveReqVO) {
        // Create request object
        DppEtlNodeLogPageReqVO reqVO = new DppEtlNodeLogPageReqVO();
        reqVO.setDsId(dppEtlNodeLogSaveReqVO.getDsId());

        // Call service method to get node log info
        return iDppEtlNodeLogService.getDppEtlNodeLogRespVOByReqVO(reqVO);
    }

    public DppEtlNodeLogDO getDppEtlNodeLogByCodeAndVersion(DppEtlNodeLogSaveReqVO dppEtlNodeLogSaveReqVO) {
        // Create request object
        DppEtlNodeLogPageReqVO reqVO = new DppEtlNodeLogPageReqVO();
        reqVO.setCode(dppEtlNodeLogSaveReqVO.getCode());
        reqVO.setVersion(dppEtlNodeLogSaveReqVO.getVersion());

        // Call service method to get node log info
        return iDppEtlNodeLogService.getDppEtlNodeLogRespVOByReqVO(reqVO);
    }

    /**
     * Create request object and get log by task node log info
     *
     * @param dppEtlTaskNodeRelLogSaveReqVO Task node log save request object
     * @return DppEtlTaskNodeRelLogRespVO Return task node log response object
     */
    public DppEtlTaskNodeRelLogRespVO getDppEtlTaskNodeRelLogByRequest(DppEtlTaskNodeRelLogSaveReqVO dppEtlTaskNodeRelLogSaveReqVO) {
        // Create request object
        DppEtlTaskNodeRelLogPageReqVO reqVO = new DppEtlTaskNodeRelLogPageReqVO();
        reqVO.setTaskCode(dppEtlTaskNodeRelLogSaveReqVO.getTaskCode());
        reqVO.setTaskVersion(dppEtlTaskNodeRelLogSaveReqVO.getTaskVersion());

        List<DppEtlTaskNodeRelLogRespVO> dppEtlTaskNodeRelLogRespVOList = iDppEtlTaskNodeRelLogService.getDppEtlTaskNodeRelLogRespVOList(reqVO);
        if (CollectionUtils.isNotEmpty(dppEtlTaskNodeRelLogRespVOList)) {
            for (DppEtlTaskNodeRelLogRespVO dppEtlTaskNodeRelLogRespVO : dppEtlTaskNodeRelLogRespVOList) {
                if (dppEtlTaskNodeRelLogRespVO != null) {
                    return dppEtlTaskNodeRelLogRespVO;
                }
            }
        }

        // Call service method to get task node log info
        return null;
    }

    /**
     * Create request object and get task by task log info
     *
     * @param dppEtlTaskLogSaveReqVO Task log save request object
     * @return DppEtlTaskLogRespVO Return task log response object
     */
    public DppEtlTaskLogRespVO getDppEtlTaskLogByRequest(DppEtlTaskLogSaveReqVO dppEtlTaskLogSaveReqVO) {
        // Create request object
        DppEtlTaskLogPageReqVO reqVO = new DppEtlTaskLogPageReqVO();
        reqVO.setCode(dppEtlTaskLogSaveReqVO.getCode());
        reqVO.setVersion(dppEtlTaskLogSaveReqVO.getVersion());

        // Call service method to get task log info
        return iDppEtlTaskLogService.getDppEtlTaskLogById(reqVO);
    }

    @Override
    public AjaxResult startDppEtlTask(Long id) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(id);
        if (dppEtlTaskDO == null
                || !attProjectApi.hasCurrentUserProjectAccess(dppEtlTaskDO.getProjectId())) {
            return error(MessageUtils.messageWithFallback(
                    "dpp.error.task.notfound.refresh", "Task does not exist; refresh and try again"));
        }
        if (!StringUtils.equals("1", dppEtlTaskDO.getStatus())) {
            DppEtlNewNodeSaveReqVO nodeSaveReqVO = new DppEtlNewNodeSaveReqVO();
            nodeSaveReqVO.setId(String.valueOf(id));
            nodeSaveReqVO.setReleaseState("1");
            this.updateReleaseJobTask(nodeSaveReqVO);
//            return error("Task status error, please refresh and try again!");
        }
        if (StringUtils.equals(dppEtlTaskDO.getScheduler(), ScheduleConstants.QUARTZ)) {
            // Quartz and DataX execute locally and no longer call DS startTask.
            return startLocalDataXTask(dppEtlTaskDO);
        }

        //1: Offline task 2: Real-time task 3: Data development task 4: Job task
        String type = dppEtlTaskDO.getType();

        // Check if it is an offline task; if so, get the task code from extended info for API call
        if (StringUtils.equals("1", type)) {
            // Get extended info
            DppEtlTaskExtDO taskExt = dppEtlTaskExtService.getByTaskId(dppEtlTaskDO.getId());
            if (taskExt == null) {
                throw new ServiceException("dpp.error.data.empty", "No data available");
            }
            dppEtlTaskDO.setCode(taskExt.getEtlTaskCode());
        }


        DsStartTaskReqDTO dsStartTaskReqDTO = TaskConverter.createDsStartTaskReqDTO(dppEtlTaskDO.getCode());

        try {
            DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.startTask(dsStartTaskReqDTO, dppEtlTaskDO.getProjectCode());
            return dsStatusRespDTO.getSuccess() ? success() : error(dsStatusRespDTO.getMsg());
        } catch (Exception e) {
            throw new ServiceException("dpp.error.scheduler.start", "Executing the scheduler, failed!");
        }
    }

    /**
     * Starts a local Quartz and DataX task.
     * A manual UI execution generates DataX JSON, invokes datax.py, collects logs, and updates the task instance status.
     */
    private AjaxResult startLocalDataXTask(DppEtlTaskDO dppEtlTaskDO) {
        try {
            schedulerAdapter.trigger(ScheduleCommand.builder().id(dppEtlTaskDO.getQuartzId()).build());
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }
        return success(MessageUtils.messageWithFallback(
                "dpp.datax.execute.success", "DataX task executed successfully"));
    }

    /**
     * Starts a data integration task.
     *
     * @param id
     */
    @Override
    public void startDppEtlTaskDataIntegration(Long id) {
        // The local datax.py executor handles data integration, so load the complete task and node configuration first.
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(id);
        if (dppEtlTaskDO == null) {
            throw new ServiceException("dpp.error.task.notfound.refresh",
                    "Task does not exist; refresh and try again");
        }

        // Create the task instance first so subsequent status updates and logs reference the same execution.
        DppEtlTaskInstanceDO instance = dppEtlTaskDataIntegrationRunner.createLocalDataXTaskInstance(dppEtlTaskDO);
        StringBuilder taskLog = new StringBuilder();
        LogUtils.appendLocalLogLine(taskLog, "***********************************************************************************************");
        LogUtils.appendLocalLogLine(taskLog, "********************************* Initialize DataX task context *******************************");
        LogUtils.appendLocalLogLine(taskLog, "***********************************************************************************************");
        LogUtils.appendLocalLogLine(taskLog, "Begin to initialize task");
        LogUtils.appendLocalLogLine(taskLog, "Set task startTime: " + instance.getStartTime().getTime());
        LogUtils.appendLocalLogLine(taskLog, "Set task appId: " + dppEtlTaskDO.getId() + "_" + instance.getId());

        // Start the data integration task.
        dppEtlTaskDataIntegrationRunner.startDppEtlTaskDataIntegration(dppEtlTaskDO, instance, taskLog);
    }

    /**
     * Starts a data development task.
     *
     * @param id task ID
     */
    @Override
    public void startDppEtlTaskDataDevelopment(Long id) {
        // The local JDBC executor handles data development, so load the complete task and node configuration first.
        DppEtlTaskDO task = dppEtlTaskMapper.selectById(id);
        // Return an error when the task does not exist to prevent the executor from creating an invalid instance.
        if (task == null) {
            error(MessageUtils.messageWithFallback(
                    "dpp.error.task.notfound.refresh", "Task does not exist; refresh and try again"));
            return;
        }
        // Encapsulate JDBC execution, instance persistence, and logging details in the dpp.jdbc package.
        // Persist the task instance before execution so every subsequent log has an instance to reference.
        DppEtlTaskInstanceDO instance = dataDevelopmentJdbcTaskRunner.createDataDevelopmentTaskInstance(task);
        StringBuilder taskLog = new StringBuilder();
        LogUtils.appendLocalLogLine(taskLog, "***********************************************************************************************");
        LogUtils.appendLocalLogLine(taskLog, "********************************* Initialize task context ***********************************");
        LogUtils.appendLocalLogLine(taskLog, "***********************************************************************************************");
        LogUtils.appendLocalLogLine(taskLog, "Begin to initialize task");
        LogUtils.appendLocalLogLine(taskLog, "Set task startTime: " + instance.getStartTime().getTime());
        LogUtils.appendLocalLogLine(taskLog, "Set task appId: " + task.getId() + "_" + instance.getId());
        LogUtils.appendLocalLogLine(taskLog, "End initialize task " + JSONUtils.formatJson(JSONUtils.toJson(task)));
        LogUtils.appendLocalLogLine(taskLog, "End initialize instance " + JSONUtils.formatJson(JSONUtils.toJson(instance)));

        dataDevelopmentJdbcTaskRunner.run(task, instance, taskLog);
    }

    @Override
    public List<DppEtlTaskTreeRespVO> getDppEtlTaskListTree(DppEtlTaskPageReqVO reqVO) {
        MPJLambdaWrapper<DppEtlTaskDO> wrapper = new MPJLambdaWrapper<>();
        wrapper.selectAll(DppEtlTaskDO.class)
                .ne(DppEtlTaskDO::getStatus, "-2")
                .ne(DppEtlTaskDO::getStatus, "-3")
                .eq(reqVO.getProjectId() != null, DppEtlTaskDO::getProjectId, reqVO.getProjectId())
                .eq(StringUtils.isNotEmpty(reqVO.getProjectCode()), DppEtlTaskDO::getProjectCode, reqVO.getProjectCode())
                .ne(DppEtlTaskDO::getType, "4");
        List<DppEtlTaskDO> dppEtlTaskDOS = dppEtlTaskMapper.selectList(wrapper);
        List<DppEtlTaskRespVO> dppEtlTaskRespVOList = BeanUtils.toBean(dppEtlTaskDOS, DppEtlTaskRespVO.class);

        List<AttTaskCatRespDTO> attTaskCatApiList = iAttTaskCatApiService.getAttTaskCatApiList(new AttTaskCatReqDTO());
        List<AttDataDevCatRespDTO> attDataDevCatApiList = iAttDataDevCatApiService.getAttDataDevCatApiList(new AttDataDevCatReqDTO());

        List<DppEtlTaskTreeRespVO> result = new ArrayList<>();
        DppEtlTaskTreeRespVO builtTaskCatTree = buildTaskCatTree(dppEtlTaskRespVOList, attTaskCatApiList);
        DppEtlTaskTreeRespVO builtTaskDevCaTree = buildTaskDevCaTree(dppEtlTaskRespVOList, attDataDevCatApiList);


        result.add(builtTaskCatTree);
        result.add(builtTaskDevCaTree);
        return result;
    }

    private DppEtlTaskTreeRespVO buildTaskDevCaTree(List<DppEtlTaskRespVO> dppEtlTaskRespVOList, List<AttDataDevCatRespDTO> attDataDevCatApiList) {

        // 1. Create top-level directory node
        DppEtlTaskTreeRespVO root = new DppEtlTaskTreeRespVO();
        root.setId(IdUtils.generateArtificialId());
        root.setTreeId(IdUtils.generateArtificialId());
        root.setLabel(MessageUtils.messageWithFallback("dpp.label.data.development", "Data Development"));
        root.setChildren(new ArrayList<>());

        // 2. Organize category list: convert each AttTaskCatRespDTO to DppEtlTaskTreeRespVO node and put into map (key is category id)
        Map<Long, DppEtlTaskTreeRespVO> catNodeMap = new HashMap<>();
        for (AttDataDevCatRespDTO cat : attDataDevCatApiList) {
            DppEtlTaskTreeRespVO node = new DppEtlTaskTreeRespVO();
            // Regenerate an ID
            node.setTreeId(IdUtils.generateArtificialId());
            node.setId(cat.getId());
            node.setLabel(cat.getName());
            node.setCode(cat.getCode());
            node.setChildren(new ArrayList<>());
            // Category node's dppEtlTaskCount will be assigned later
            catNodeMap.put(cat.getId(), node);
        }

        // 3. Build category hierarchy, construct tree structure based on parentId
        List<DppEtlTaskTreeRespVO> catRoots = new ArrayList<>();
        for (AttDataDevCatRespDTO cat : attDataDevCatApiList) {
            DppEtlTaskTreeRespVO node = catNodeMap.get(cat.getId());
            if (cat.getParentId() != null && catNodeMap.containsKey(cat.getParentId())) {
                // If parent category exists, add to parent's children
                DppEtlTaskTreeRespVO parentNode = catNodeMap.get(cat.getParentId());
                parentNode.getChildren().add(node);
            } else {
                // No parent category, it is a root-level category
                catRoots.add(node);
            }
        }

        // 4. Filter tasks with type "3" from the task list
        List<DppEtlTaskRespVO> filteredTasks = dppEtlTaskRespVOList.stream()
                .filter(task -> "3".equals(task.getType()))
                .collect(Collectors.toList());

        root.setDppEtlTaskCount(filteredTasks.size());

        // For easy lookup of category nodes by category code, build a code-to-node mapping
        Map<String, DppEtlTaskTreeRespVO> catCodeMap = new HashMap<>();
        for (DppEtlTaskTreeRespVO catNode : catNodeMap.values()) {
            catCodeMap.put(catNode.getCode(), catNode);
        }

        // 5. Iterate tasks, mount each task under the corresponding category node (match condition: task's catCode equals category node's code)
        for (DppEtlTaskRespVO task : filteredTasks) {
            String taskCatCode = task.getCatCode();
            if (taskCatCode == null) {
                continue;
            }
            DppEtlTaskTreeRespVO categoryNode = catCodeMap.get(taskCatCode);
            if (categoryNode != null) {
                // Convert task to tree node
                DppEtlTaskTreeRespVO taskNode = new DppEtlTaskTreeRespVO();
                taskNode.setTreeId(IdUtils.generateArtificialId());
                taskNode.setId(task.getId());
                taskNode.setLabel(task.getName());
                taskNode.setType(task.getType());
                taskNode.setName(task.getName());
                taskNode.setCode(task.getCode());
                taskNode.setVersion(task.getVersion());
                taskNode.setProjectId(task.getProjectId());
                taskNode.setProjectCode(task.getProjectCode());
                taskNode.setPersonCharge(task.getPersonCharge());
                taskNode.setContactNumber(task.getContactNumber());
                taskNode.setLocations(task.getLocations());
                taskNode.setDescription(task.getDescription());
                taskNode.setExecutionType(task.getExecutionType());
                taskNode.setStatus(task.getStatus());
                taskNode.setDsId(task.getDsId());
                taskNode.setChildren(new ArrayList<>());

                // Add task node to the corresponding category node's children
                categoryNode.getChildren().add(taskNode);
            }
        }
//
//        // 6. Assign task count for each category node (dppEtlTaskCount only counts directly mounted tasks)
//        for (DppEtlTaskTreeRespVO catNode : catNodeMap.values()) {
//            int taskCount = 0;
//            // Here, among child nodes, those with non-null type are treated as task nodes
//            for (DppEtlTaskTreeRespVO child : catNode.getChildren()) {
//                if (child.getType() != null) {
//                    taskCount++;
//                }
//            }
//            catNode.setDppEtlTaskCount(taskCount);
//        }

        // 6. Mount the organized category tree under the top-level directory
        root.getChildren().addAll(catRoots);

        // 7. Recursively compute task count for each node (including all tasks in child nodes)
        computeTaskCount(root);
        // Return top-level directory node list (only one root node)
        return root;
    }

    /**
     * Build data integration task tree
     *
     * @param dppEtlTaskRespVOList Task list (where catCode stores the code from AttTaskCatRespDTO)
     * @param attTaskCatApiList    Category list, AttTaskCatRespDTO has parent-child relationships, example: parent code “A01”, first child code “A01A01”
     * @return List<DppEtlTaskTreeRespVO> Constructed task tree, top-level directory is “Data Integration”
     */
    public DppEtlTaskTreeRespVO buildTaskCatTree(List<DppEtlTaskRespVO> dppEtlTaskRespVOList,
                                                 List<AttTaskCatRespDTO> attTaskCatApiList) {
        // 1. Create top-level directory node
        DppEtlTaskTreeRespVO root = new DppEtlTaskTreeRespVO();
        // Regenerate an ID
        root.setTreeId(IdUtils.generateArtificialId());
        root.setId(IdUtils.generateArtificialId());
        root.setLabel(MessageUtils.messageWithFallback("dpp.label.data.integration", "Data Integration"));
        root.setChildren(new ArrayList<>());

        // 2. Organize category list: convert each AttTaskCatRespDTO to DppEtlTaskTreeRespVO node and put into map (key is category id)
        Map<Long, DppEtlTaskTreeRespVO> catNodeMap = new HashMap<>();
        for (AttTaskCatRespDTO cat : attTaskCatApiList) {
            DppEtlTaskTreeRespVO node = new DppEtlTaskTreeRespVO();
            // Regenerate an ID
            node.setTreeId(IdUtils.generateArtificialId());
            node.setId(cat.getId());
            node.setLabel(cat.getName());
            node.setCode(cat.getCode());
            node.setChildren(new ArrayList<>());
            // Category node's dppEtlTaskCount will be assigned later
            catNodeMap.put(cat.getId(), node);
        }

        // 3. Build category hierarchy, construct tree structure based on parentId
        List<DppEtlTaskTreeRespVO> catRoots = new ArrayList<>();
        for (AttTaskCatRespDTO cat : attTaskCatApiList) {
            DppEtlTaskTreeRespVO node = catNodeMap.get(cat.getId());
            if (cat.getParentId() != null && catNodeMap.containsKey(cat.getParentId())) {
                // If parent category exists, add to parent's children
                DppEtlTaskTreeRespVO parentNode = catNodeMap.get(cat.getParentId());
                parentNode.getChildren().add(node);
            } else {
                // No parent category, it is a root-level category
                catRoots.add(node);
            }
        }

        // 4. Filter tasks with type "1" or "2" from the task list
        List<DppEtlTaskRespVO> filteredTasks = dppEtlTaskRespVOList.stream()
                .filter(task -> "1".equals(task.getType()) || "2".equals(task.getType()))
                .collect(Collectors.toList());

        root.setDppEtlTaskCount(filteredTasks.size());

        // For easy lookup of category nodes by category code, build a code-to-node mapping
        Map<String, DppEtlTaskTreeRespVO> catCodeMap = new HashMap<>();
        for (DppEtlTaskTreeRespVO catNode : catNodeMap.values()) {
            catCodeMap.put(catNode.getCode(), catNode);
        }

        // 5. Iterate tasks, mount each task under the corresponding category node (match condition: task's catCode equals category node's code)
        for (DppEtlTaskRespVO task : filteredTasks) {
            String taskCatCode = task.getCatCode();
            if (taskCatCode == null) {
                continue;
            }
            DppEtlTaskTreeRespVO categoryNode = catCodeMap.get(taskCatCode);
            if (categoryNode != null) {
                DppEtlTaskExtDO etlTaskExtDO = dppEtlTaskExtService.getByTaskId(task.getId());
                // Convert task to tree node
                DppEtlTaskTreeRespVO taskNode = new DppEtlTaskTreeRespVO();
                // Regenerate an ID
                taskNode.setTreeId(IdUtils.generateArtificialId());
                taskNode.setId(task.getId());
                taskNode.setLabel(task.getName());
                taskNode.setType(task.getType());
                taskNode.setName(task.getName());
                taskNode.setCode(task.getCode());
                if (etlTaskExtDO != null) {
                    taskNode.setExtCode(etlTaskExtDO.getEtlTaskCode());
                }
                taskNode.setVersion(task.getVersion());
                taskNode.setProjectId(task.getProjectId());
                taskNode.setProjectCode(task.getProjectCode());
                taskNode.setPersonCharge(task.getPersonCharge());
                taskNode.setContactNumber(task.getContactNumber());
                taskNode.setLocations(task.getLocations());
                taskNode.setDescription(task.getDescription());
                taskNode.setExecutionType(task.getExecutionType());
                taskNode.setStatus(task.getStatus());
                taskNode.setDsId(task.getDsId());
                taskNode.setChildren(new ArrayList<>());

                // Add task node to the corresponding category node's children
                categoryNode.getChildren().add(taskNode);
            }
        }
//
//        // 6. Assign task count for each category node (dppEtlTaskCount only counts directly mounted tasks)
//        for (DppEtlTaskTreeRespVO catNode : catNodeMap.values()) {
//            int taskCount = 0;
//            // Here, among child nodes, those with non-null type are treated as task nodes
//            for (DppEtlTaskTreeRespVO child : catNode.getChildren()) {
//                if (child.getType() != null) {
//                    taskCount++;
//                }
//            }
//            catNode.setDppEtlTaskCount(taskCount);
//        }

        // 6. Mount the organized category tree under the top-level directory
        root.getChildren().addAll(catRoots);

        // 7. Recursively compute task count for each node (including all tasks in child nodes)
        computeTaskCount(root);

        // Return top-level directory node list (only one root node)
        return root;
    }


    /**
     * Recursively compute the task count for a node and assign it to dppEtlTaskCount
     * If the node is a task node (type != null), count is 1;
     * If the node is a category node (type == null), count is the sum of all child node task counts
     *
     * @param node Current node
     * @return Total task count for current node and its child nodes
     */
    private static int computeTaskCount(DppEtlTaskTreeRespVO node) {
        int count = 0;
        // If it is a task node, count is 1
        if (node.getType() != null) {
            count = 1;
        }
        // If child nodes exist, recursively accumulate
        if (node.getChildren() != null && !node.getChildren().isEmpty()) {
            for (DppEtlTaskTreeRespVO child : node.getChildren()) {
                count += computeTaskCount(child);
            }
        }
        node.setDppEtlTaskCount(count);
        return count;
    }

    @Override
    public int checkTaskIdInDatasource(List<Long> datasourceIdList, List<Long> projectIdList) {
        return dppEtlTaskMapper.checkTaskIdInDatasource(datasourceIdList, projectIdList);
    }

    @Override
    public int checkTaskIdInAsset(List<Long> assetIdList) {
        return dppEtlTaskMapper.checkTaskIdInAsset(assetIdList);
    }

    @Override
    public long getCountByCatCode(String catCode, List<String> taskTypes) {
        return this.lambdaQuery()
                .likeRight(DppEtlTaskDO::getCatCode, catCode)
                .in(taskTypes != null && !taskTypes.isEmpty(), DppEtlTaskDO::getType, taskTypes)
                .count();
    }

    @Override
    public long getCountByCatId(Long catId, List<String> taskTypes) {
        return this.lambdaQuery()
                .eq(DppEtlTaskDO::getCatId, catId)
                .in(taskTypes != null && !taskTypes.isEmpty(), DppEtlTaskDO::getType, taskTypes)
                .count();
    }

    @Override
    public DppEtlNewNodeSaveReqVO createEtlTaskFront(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {

        // Generate task code
        String taskCode = String.valueOf(schedulerAdapter.generateTaskCode(dppEtlNewNodeSaveReqVO.getProjectCode()));
        if (ScheduleConstants.DOLPHINSCHEDULER.equals(dppEtlNewNodeSaveReqVO.getScheduler())) {
            DsNodeGenCodeRespDTO dsTaskGenCodeRespDTO = dsEtlNodeService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
            taskCode = String.valueOf(dsTaskGenCodeRespDTO.getData().get(0));
        }

        DppEtlTaskSaveReqVO createReqVO = new DppEtlTaskSaveReqVO();
        createReqVO.setName(dppEtlNewNodeSaveReqVO.getName());
        createReqVO.setType(dppEtlNewNodeSaveReqVO.getType());
        createReqVO.setCatCode(dppEtlNewNodeSaveReqVO.getCatCode());
        createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId());
        createReqVO.setProjectCode(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()));
        createReqVO.setPersonCharge(dppEtlNewNodeSaveReqVO.getPersonCharge());
        createReqVO.setContactNumber(dppEtlNewNodeSaveReqVO.getContactNumber());
        createReqVO.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        createReqVO.setExecutionType(dppEtlNewNodeSaveReqVO.getExecutionType());
        createReqVO.setDraftJson(dppEtlNewNodeSaveReqVO.getDraftJson());
        createReqVO.setScheduler(dppEtlNewNodeSaveReqVO.getScheduler());
        createReqVO.setActuator(dppEtlNewNodeSaveReqVO.getActuator());

        // Default
        createReqVO.setCode(taskCode);
        createReqVO.setStatus("-1");// Draft
        createReqVO.setLocations("");
        createReqVO.setTimeout(0L);
        createReqVO.setDsId(0L);
        createReqVO.setQuartzId(0L);

        Long dppEtlTask = this.createDppEtlTask(createReqVO);

        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = new DppEtlSchedulerSaveReqVO();
        dppEtlSchedulerSaveReqVO.setTaskId(dppEtlTask);
        dppEtlSchedulerSaveReqVO.setTaskCode(taskCode);
        // Get time 100 years later
        long currentTime = System.currentTimeMillis();
        Date date = new Date(currentTime + 100L * 365 * 24 * 60 * 60 * 1000);
        dppEtlSchedulerSaveReqVO.setStartTime(new Date());
        dppEtlSchedulerSaveReqVO.setEndTime(date);
        dppEtlSchedulerSaveReqVO.setTimezoneId("Asia/Shanghai"); // Default timezone
        // Draft creation (UI "new task" / Excel upload) regularly arrives with a blank
        // crontab; CRON_EXPRESSION is NOT NULL so default it like the other flows
        dppEtlSchedulerSaveReqVO.setCronExpression(TaskConverter.resolveCrontab(dppEtlNewNodeSaveReqVO.getCrontab()));
        dppEtlSchedulerSaveReqVO.setFailureStrategy("1");
        dppEtlSchedulerSaveReqVO.setStatus("0");
        dppEtlSchedulerSaveReqVO.setDsId((long) -1);
        iDppEtlSchedulerService.createDppEtlScheduler(dppEtlSchedulerSaveReqVO);

        dppEtlNewNodeSaveReqVO.setId(String.valueOf(dppEtlTask));
        dppEtlNewNodeSaveReqVO.setStatus("-1");
        dppEtlNewNodeSaveReqVO.setCode(taskCode);
        return dppEtlNewNodeSaveReqVO;
    }

    /**
     * @param dppEtlNewNodeSaveReqVO
     * @return
     */
    @Override
    public DppEtlTaskSaveReqVO createEtlTaskFrontPostposition(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        // Task type; 1: Offline task 2: Real-time task 3: Data development task 4: Job task
        String type = dppEtlNewNodeSaveReqVO.getType();
        if (StringUtils.equals("1", type)) {
            return createEtlTask(dppEtlNewNodeSaveReqVO);
        } else if (StringUtils.equals("2", type)) {
            return createEtlTaskFrontPostpositionRealTime(dppEtlNewNodeSaveReqVO);
        } else if (StringUtils.equals("3", type)) {
            return createProcessDefinition(dppEtlNewNodeSaveReqVO);
        } else if (StringUtils.equals("4", type)) {
            return createProcessDefinition(dppEtlNewNodeSaveReqVO);
        }
        return null;
    }

    private DppEtlTaskSaveReqVO createEtlTaskFrontPostpositionRealTime(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        return null;
    }


    /**
     * Get task code
     *
     * @param dppEtlNewNodeSaveReqVO
     * @param isUpdate
     * @return
     */
    private String getDsTaskGenCode(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, boolean isUpdate) {
        if (isUpdate) {
            DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
            return dppEtlTaskDO.getCode();
        }
        // Generate task code
        DsNodeGenCodeRespDTO dsTaskGenCodeRespDTO = dsEtlNodeService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
        return String.valueOf(dsTaskGenCodeRespDTO.getData().get(0));
    }


    @Override
    public DppEtlTaskUpdateQueryRespVO getupdateQueryFront(Long id) {

        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(id);
        DppEtlTaskUpdateQueryRespVO bean = new DppEtlTaskUpdateQueryRespVO(dppEtlTaskDO);

        DppEtlSchedulerDO dppEtlSchedulerById = getDppEtlScheduler(bean.getCode(), bean.getId());
        bean.setCrontab(dppEtlSchedulerById.getCronExpression());
        return bean;
    }

    public DppEtlSchedulerDO getDppEtlScheduler(String taskCode, Long taskId) {
        DppEtlSchedulerPageReqVO reqVO = new DppEtlSchedulerPageReqVO();
        reqVO.setTaskCode(taskCode);
        reqVO.setTaskId(taskId);
        DppEtlSchedulerDO result = iDppEtlSchedulerService.getDppEtlSchedulerById(reqVO);
        return result == null ? new DppEtlSchedulerDO() : result;
    }

    /**
     * Creates a separate copy of a saved data integration task using its scheduler's save flow.
     * A cloned Quartz task is left paused.
     *
     * @param request request containing the source task ID
     * @return the newly saved task
     */
    @Override
    public DppEtlTaskSaveReqVO copyCreateEtl(DppEtlNewNodeSaveReqVO request) {
        Long sourceId = JSONUtils.convertToLong(request.getId());
        DppEtlTaskDO source = dppEtlTaskMapper.selectById(sourceId);
        if (source == null) {
            throw new ServiceException("Source task does not exist");
        }
        if (!"1".equals(source.getType())) {
            throw new ServiceException("Cloning is currently supported only for data integration tasks");
        }

        boolean quartz = ScheduleConstants.QUARTZ.equals(source.getScheduler());
        DppEtlNewNodeSaveReqVO copy = buildEtlCloneRequest(source);
        if (!quartz) {
            copy.setScheduler(ScheduleConstants.DOLPHINSCHEDULER);
            return createSparkEtlTask(copy, true);
        }

        // The local DataX save flow needs a new draft ID and Quartz binding.
        createEtlTaskFront(copy);
        DppEtlTaskSaveReqVO saved = createLocalDataXEtlTask(copy);
        if (saved.getQuartzId() != null && saved.getQuartzId() > 0) {
            dppTaskQuartzService.offline(saved.getQuartzId());
        }
        return saved;
    }

    /**
     * Builds a new save request from persisted task settings and applies the clone's name,
     * audit fields, and offline draft state.
     *
     * @param source the persisted source task
     * @return a save request with its own node codes and no source task ID
     */
    private DppEtlNewNodeSaveReqVO buildEtlCloneRequest(DppEtlTaskDO source) {
        List<DppEtlTaskNodeRelRespVO> sourceRelations =
                getTaskNodeRelList(BeanUtils.toBean(source, DppEtlTaskRespVO.class));
        // Read saved configuration directly, without overlaying the source task's Redis cursors.
        List<DppEtlNodeRespVO> sourceNodes = removeDuplicateById(
                getNodeRespListByTaskNodeRelList(sourceRelations), source.getType());
        if (CollectionUtils.isEmpty(sourceNodes)) {
            throw new ServiceException("The source task has no saved nodes to clone");
        }

        DppEtlTaskUpdateQueryRespVO config = new DppEtlTaskUpdateQueryRespVO(source);
        config.setTaskDefinitionList(sourceNodes);
        config.setCrontab(getDppEtlScheduler(source.getCode(), source.getId()).getCronExpression());
        DppEtlNewNodeSaveReqVO copy = new DppEtlNewNodeSaveReqVO(config);

        Date now = new Date();
        String suffix = "_copy_" + DateUtil.format(now, "yyyyMMddHHmmssSSS");
        String name = source.getName();
        copy.setName(name.substring(0, Math.min(name.length(), 128 - suffix.length())) + suffix);
        copy.setCreatorId(SecurityUtils.getUserId());
        copy.setCreateBy(SecurityUtils.getUsername());
        copy.setCreateTime(now);
        copy.setUpdatorId(copy.getCreatorId());
        copy.setUpdateBy(copy.getCreateBy());
        copy.setUpdateTime(now);

        if (StringUtils.isNotEmpty(copy.getDraftJson())) {
            JSONObject draft = JSON.parseObject(copy.getDraftJson());
            draft.put("name", copy.getName());
            draft.put("releaseState", "0");
            draft.put("schedulerState", "0");
            draft.put("status", "0");
            draft.remove("id");
            draft.remove("code");
            draft.remove("quartzId");
            draft.remove("dsId");
            copy.setDraftJson(draft.toJSONString());
        }
        remapCloneGraph(copy, sourceRelations);
        return copy;
    }

    /**
     * Assigns fresh version-1 node codes and applies the same mapping to dependency edges
     * and canvas coordinates. The synthetic start node keeps code and version 0.
     *
     * @param copy the clone request to update in place
     * @param sourceRelations the source task's saved dependency edges
     */
    private void remapCloneGraph(DppEtlNewNodeSaveReqVO copy, List<DppEtlTaskNodeRelRespVO> sourceRelations) {
        List<DppEtlNodeSaveReqVO> nodes = JSON.parseArray(copy.getTaskDefinitionList(), DppEtlNodeSaveReqVO.class);
        Map<String, String> codes = new HashMap<>();
        boolean quartz = ScheduleConstants.QUARTZ.equals(copy.getScheduler());
        for (DppEtlNodeSaveReqVO node : nodes) {
            String oldCode = node.getCode();
            if (StringUtils.isEmpty(oldCode) || codes.containsKey(oldCode)) {
                throw new ServiceException("The source task contains missing or duplicate node codes");
            }
            String newCode = quartz ? String.valueOf(IdUtils.generateArtificialId()) : getDsTaskGenCode(copy, false);
            codes.put(oldCode, newCode);
            node.setCode(newCode);
            node.setId(null);
            node.setDsId(null);
            node.setVersion(1);
        }
        copy.setTaskDefinitionList(JSON.toJSONString(nodes));

        List<ProcessTaskRelation> relations = new ArrayList<>();
        for (DppEtlTaskNodeRelRespVO source : sourceRelations) {
            String sourcePreCode = source.getPreNodeCode();
            boolean root = "0".equals(sourcePreCode);
            String preCode = root ? "0" : codes.get(sourcePreCode);
            String postCode = codes.get(source.getPostNodeCode());
            if (preCode == null || postCode == null) {
                throw new ServiceException("A source task relation references a missing node");
            }
            ProcessTaskRelation relation = new ProcessTaskRelation();
            relation.setPreTaskCode(preCode);
            relation.setPreTaskVersion(root ? 0 : 1);
            relation.setPostTaskCode(postCode);
            relation.setPostTaskVersion(1);
            relations.add(relation);
        }
        copy.setTaskRelationJson(JSON.toJSONString(relations));

        if (copy.getLocations() != null) {
            copy.getLocations().removeIf(location -> !codes.containsKey(MapUtils.getString(location, "taskCode")));
            for (Map<String, Object> location : copy.getLocations()) {
                location.put("taskCode", codes.get(MapUtils.getString(location, "taskCode")));
            }
        }
    }
}
