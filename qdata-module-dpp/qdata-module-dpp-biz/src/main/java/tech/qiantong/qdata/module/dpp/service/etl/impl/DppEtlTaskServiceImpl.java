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

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.quartz.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.*;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessTaskRelation;
import tech.qiantong.qdata.api.ds.api.etl.ds.Schedule;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlNodeService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlSchedulerService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.api.seatunnel.api.job.StJobInfoRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.monitor.IDsSeatunnelMonitorService;
import tech.qiantong.qdata.common.enums.WorkflowExecutionStatus;
import tech.qiantong.qdata.common.core.base.EtlBase;
import tech.qiantong.qdata.common.core.classLoader.ClassLoaderUtil;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.entity.SysMenu;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.CommandType;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.enums.TaskExecutionStatus;
import tech.qiantong.qdata.common.enums.WorkflowExecutionStatus;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.common.utils.DateUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.api.cat.IAttCatService;
import tech.qiantong.qdata.module.att.api.cat.dto.AttTaskCatReqDTO;
import tech.qiantong.qdata.module.att.api.cat.dto.AttTaskCatRespDTO;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.att.api.service.cat.IAttTaskCatApiService;
import tech.qiantong.qdata.module.dpp.api.etl.dto.*;
import tech.qiantong.qdata.module.dpp.api.service.etl.DppEtlTaskService;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.*;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlNodeMapper;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskMapper;
import tech.qiantong.qdata.module.dpp.service.etl.*;
import tech.qiantong.qdata.module.dpp.service.instance.IDppTaskInstanceStatService;
import tech.qiantong.qdata.module.dpp.config.PythonEnvironmentConfig;
import tech.qiantong.qdata.module.dpp.utils.PythonScheduleParams;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import tech.qiantong.qdata.module.system.service.ISysMenuService;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;
import tech.qiantong.qdata.mybatis.core.util.MyBatisUtils;
import tech.qiantong.qdata.redis.service.IRedisService;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static tech.qiantong.qdata.common.core.domain.AjaxResult.error;
import static tech.qiantong.qdata.common.core.domain.AjaxResult.success;
import static tech.qiantong.qdata.module.dpp.service.etl.impl.DppEtlTaskInstanceServiceImpl.SYNC_STARTING_STATUSES;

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
    private static final int SCHEDULE_BY_CODE_NOT_EXISTS = 10207;

    private final Cache<Long, Pair<String, Date>> databaseSyncDisplayStatuses = CacheBuilder.newBuilder()
            .maximumSize(1024).expireAfterWrite(10, TimeUnit.SECONDS).build();
    @Resource
    private IDsSeatunnelMonitorService seatunnelMonitorService;
    @Resource
    private DppEtlTaskMapper dppEtlTaskMapper;
    @Resource
    private PythonVersionService pythonVersions;

    @Resource
    private DppEtlNodeMapper dppEtlNodeMapper;

    @Override
    public boolean hasTasksInProject(Long projectId) {
        if (projectId == null) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        return dppEtlTaskMapper.selectCount(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getProjectId, projectId)
                .eq(DppEtlTaskDO::getDelFlag, false)) > 0
                || dppEtlNodeMapper.selectCount(Wrappers.lambdaQuery(DppEtlNodeDO.class)
                .eq(DppEtlNodeDO::getProjectId, projectId)
                .eq(DppEtlNodeDO::getDelFlag, false)) > 0;
    }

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
    private IDppEtlNodeInstanceService dppEtlNodeInstanceService;
    @Resource
    private IAttCatService attCatService;
    @Resource
    private IAttProjectApi attProjectApi;

    @Resource
    private ISysMenuService sysMenuService;
    @Resource
    private PythonEnvironmentConfig pythonEnvironmentConfig;
    @Resource
    private IAttTaskCatApiService iAttTaskCatApiService;
    @Resource
    private IRedisService redisService;


    @Resource
    private IDppTaskInstanceStatService dppTaskInstanceStatService;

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
        fillTaskPageStatuses(mpPage.getRecords());
        return new PageResult(mpPage.getRecords(), mpPage.getTotal());
    }

    @Override
    public DppEtlTaskStatisticsRespVO getStatistics(Long projectId, String projectCode, String taskType, String processType) {
        Date beginOfDay = DateUtil.beginOfDay(new Date());
        Date endOfDay = DateUtil.endOfDay(new Date());

        DppEtlTaskStatisticsRespVO respVO = dppEtlTaskMapper.getDppEtlTaskStatistics(
                projectId, projectCode, taskType, beginOfDay, endOfDay, processType);
        if (respVO == null) {
            respVO = new DppEtlTaskStatisticsRespVO();
            respVO.setRunningCount(0L);
            respVO.setTodayErrorCount(0L);
            respVO.setTodayExecuteCount(0L);
            respVO.setTodaySuccessRate(BigDecimal.ZERO);
        } else if (respVO.getTodaySuccessRate() == null) {
            respVO.setTodaySuccessRate(BigDecimal.ZERO);
        } else {
            respVO.setTodaySuccessRate(respVO.getTodaySuccessRate().setScale(2, RoundingMode.HALF_UP));
        }
        respVO.setStatisticsTime(new Date());
        return respVO;
    }

    private void fillTaskPageStatuses(List<DppEtlTaskRespVO> rows) {
        Map<Long, List<DppEtlTaskRespVO>> starting = rows.stream()
                .filter(row -> StringUtils.equalsAny(row.getType(), "1", "2") && row.getTaskInstanceId() != null
                        && SYNC_STARTING_STATUSES.contains(row.getLastExecuteStatus()))
                .collect(Collectors.groupingBy(DppEtlTaskRespVO::getTaskInstanceId));
        if (!starting.isEmpty()) {
            for (DppEtlTaskInstanceDO instance : dppEtlTaskInstanceService.refreshSyncStartingInstances(starting.keySet())) {
                for (DppEtlTaskRespVO row : starting.get(instance.getId())) {
                    row.setLastExecuteStatus(instance.getStatus());
                    row.setLastExecuteEndTime(instance.getEndTime());
                }
            }
        }
        rows.forEach(this::fillCurrentStatusAndDuration);
    }

    private void fillCurrentStatusAndDuration(DppEtlTaskRespVO vo) {
        boolean syncTask = isSyncTask(vo.getType());
        boolean guardStart = syncTask || TaskConverter.isPythonScript(vo.getType(), vo.getDraftJson());
        if (guardStart && getPendingSyncStart(vo.getProjectCode(), vo.getId(), vo.getTaskInstanceId()) != null) {
            vo.setCurrentStatus("starting");
            vo.setCurrentStatusName("启动中");
            // 实例生成前，不把上次执行的日志、时间和结果展示为本次启动信息。
            vo.setTaskInstanceId(null);
            vo.setLastExecuteStatus(null);
            vo.setLastExecuteTime(null);
            vo.setLastExecuteEndTime(null);
            vo.setDuration(null);
            return;
        }
        String status = vo.getLastExecuteStatus();

        boolean active = "0".equals(status) || "1".equals(status) || "12".equals(status);

        if (syncTask && SYNC_STARTING_STATUSES.contains(status)) {
            vo.setCurrentStatus("starting");
            vo.setCurrentStatusName("启动中");
        } else if (isOptimizedStatusTaskType(vo.getType()) && ("0".equals(status) || "12".equals(status))) {
            vo.setCurrentStatus("waiting");
            vo.setCurrentStatusName("等待");
        } else if (active) {
            vo.setCurrentStatus("running");
            vo.setCurrentStatusName("运行中");
        } else if ("7".equals(status)) {
            vo.setCurrentStatus("success");
            vo.setCurrentStatusName("成功");
        } else if ("6".equals(status)) {
            vo.setCurrentStatus("failed");
            vo.setCurrentStatusName("失败");
        } else if ("5".equals(status) || "9".equals(status)) {
            // 任务列表不再展示"已终止": 强制停止/终止后任务回到未运行, 也不展示上次运行时长
            vo.setCurrentStatus("idle");
            vo.setCurrentStatusName("未运行");
            vo.setDuration(null);
            return;
        } else if ("3".equals(status)) {
            vo.setCurrentStatus("pause");
            vo.setCurrentStatusName("已暂停");
        } else if ("0".equals(status)) {
            vo.setCurrentStatus("starting");
            vo.setCurrentStatusName("启动中");
        } else {
            vo.setCurrentStatus("idle");
            vo.setCurrentStatusName("空闲");
        }

        if (vo.getLastExecuteTime() == null) {
            return;
        }

        Date endTime = active ? new Date() : vo.getLastExecuteEndTime();

        if (endTime != null) {
            vo.setDuration(DateUtils.format2Duration(
                    endTime.getTime() - vo.getLastExecuteTime().getTime()
            ));
        }
    }

    private boolean isSyncTask(String type) {
        return Arrays.asList("5", "1", "2").contains(type);
    }

    private String syncStartKey(String projectCode, Long taskId) {
        return "dpp:task:starting:" + projectCode + ":" + taskId;
    }

    private DppEtlTaskInstanceDO latestSyncInstance(String taskCode) {
        List<DppEtlTaskInstanceDO> rows = dppEtlTaskInstanceService.page(new Page<DppEtlTaskInstanceDO>(1, 1, false),
                Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                        .eq(DppEtlTaskInstanceDO::getTaskCode, taskCode)
                        .eq(DppEtlTaskInstanceDO::getDelFlag, false)
                        .orderByDesc(DppEtlTaskInstanceDO::getId)).getRecords();
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** 缓存值为提交前的最新实例 ID + 唯一 token；只让更新的实例接管，旧查询不能清掉新标记。 */
    private String getPendingSyncStart(String projectCode, Long taskId, Long latestInstanceId) {
        String key = syncStartKey(projectCode, taskId);
        String marker = redisService.get(key);
        if (marker != null && latestInstanceId != null
                && latestInstanceId > Long.parseLong(marker.substring(0, marker.indexOf(':')))) {
            // 若此时已有新的启动标记，不可将它当作已清理。
            return redisService.deleteIfValue(key, marker) ? null : redisService.get(key);
        }
        return marker;
    }

    private boolean isOptimizedStatusTaskType(String taskType) {
        return "3".equals(taskType) || "4".equals(taskType);
    }

    @Override
    public Long createDppEtlTask(DppEtlTaskSaveReqVO createReqVO) {
        DppEtlTaskDO dppEtlTaskDO = BeanUtils.toBean(createReqVO, DppEtlTaskDO.class);
        if (StringUtils.isNotEmpty(dppEtlTaskDO.getCatCode()) && StringUtils.isNotEmpty(createReqVO.getType())) {
            dppEtlTaskDO.setCatId(attCatService.getCatIdByTableNameAndCatCode("ATT_TASK_CAT", dppEtlTaskDO.getCatCode()));
        }
        dppEtlTaskMapper.insert(dppEtlTaskDO);
        return dppEtlTaskDO.getId();
    }

    @Override
    public int updateDppEtlTask(DppEtlTaskSaveReqVO updateReqVO) {
        // Related validation

        // Update data integration task
        DppEtlTaskDO updateObj = BeanUtils.toBean(updateReqVO, DppEtlTaskDO.class);
        if (StringUtils.isNotEmpty(updateReqVO.getCatCode()) && StringUtils.isNotEmpty(updateReqVO.getType())) {
            updateReqVO.setCatId(attCatService.getCatIdByTableNameAndCatCode("ATT_TASK_CAT", updateReqVO.getCatCode()));
        }
        return dppEtlTaskMapper.updateById(updateObj);
    }

    @Override
    public void renameDppEtlTask(Long id, String name) {
        if (id == null) {
            throw new ServiceException("任务ID不能为空");
        }
        String taskName = name == null ? "" : name.trim();
        if (StringUtils.isEmpty(taskName)) {
            throw new ServiceException("任务名称不能为空");
        }
        DppEtlTaskDO task = dppEtlTaskMapper.selectById(id);
        if (task == null) {
            throw new ServiceException("任务不存在");
        }
        checkPythonAccess(task);
        DppEtlTaskDO updateObj = new DppEtlTaskDO();
        updateObj.setId(id);
        updateObj.setName(taskName);
        dppEtlTaskMapper.updateById(updateObj);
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
            //1: Offline task 2: Real-time task 3: Data development task 4: Job task 5：整库同步
            String type = dppEtlTaskDO.getType();
            checkPythonAccess(dppEtlTaskDO);
            int i = dppEtlTaskMapper.checkTaskIdInSubTasks(id);
            if (i > 0) {
                throw new ServiceException("该任务已被作业引用，请解除引用后删除！");
            }

            if (StringUtils.equals("1", dppEtlTaskDO.getStatus())) {
                throw new ServiceException("上线任务，不允删除，请先下线！");
            }
            if (dppEtlTaskDO.getDsId() != null) {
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
        return dppEtlTaskList.stream().collect(Collectors.toMap(DppEtlTaskDO::getId, dppEtlTaskDO -> dppEtlTaskDO,
                // Keep existing values
                (existing, replacement) -> existing));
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
            throw new ServiceException("导入数据不能为空！");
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
                            successMessages.add("数据更新成功，ID为 " + dppEtlTaskId + " 的数据集成任务记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + dppEtlTaskId + " 的数据集成任务记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<DppEtlTaskDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dppEtlTaskId);
                    DppEtlTaskDO existingDppEtlTask = dppEtlTaskMapper.selectOne(queryWrapper);
                    if (existingDppEtlTask == null) {
                        dppEtlTaskMapper.insert(dppEtlTaskDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + dppEtlTaskId + " 的数据集成任务记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + dppEtlTaskId + " 的数据集成任务记录已存在。");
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
    public Long getNodeUniqueKey(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DsNodeGenCodeRespDTO dsNodeGenCodeRespDTO = dsEtlNodeService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
        return dsNodeGenCodeRespDTO.getData().get(0);
    }


    @Override
    public Map<String, Object> updateReleaseJobTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        checkPythonAccess(dppEtlTaskDO);
        if (TaskConverter.isPythonScript(dppEtlTaskDO.getType(), dppEtlTaskDO.getDraftJson())) {
            String releaseState = dppEtlNewNodeSaveReqVO.getReleaseState();
            if (!StringUtils.equalsAny(releaseState, "0", "1")
                    || ("1".equals(releaseState) && !StringUtils.equalsAny(dppEtlTaskDO.getStatus(), "0", "1"))) {
                throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
            }
            if ("1".equals(releaseState)) {
                checkStandalonePython(dppEtlTaskDO);
                resolvePythonSettings(dppEtlTaskDO.getProjectId(), dppEtlTaskDO.getDraftJson());
            }
        }
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskId(dppEtlTaskDO.getId());
        dppEtlSchedulerPageReqVO.setTaskCode(dppEtlTaskDO.getCode());
        //1: Offline task 2: Real-time task 3: Data development task 4: Job task 5：整库同步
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
            checkPythonReferences(dppEtlTaskDO);
            wrapCustomNodeStatus(dppEtlTaskDO.getId(), dppEtlNewNodeSaveReqVO.getReleaseState());
        }

        if (StringUtils.equals("1", dppEtlSchedulerById.getStatus()) && StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            throw new ServiceException("调度上线中，请先下线调度！");
        }

        if (StringUtils.equalsAny(type, "1", "7") && dppEtlSchedulerById != null) {
            dppEtlTaskDO.setCode(StringUtils.defaultIfBlank(dppEtlSchedulerById.getTaskCode(), dppEtlTaskDO.getCode()));
        }

        // Offline operation
        if (StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.releaseTask("OFFLINE", String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            if (dsStatusRespDTO == null || !dsStatusRespDTO.getSuccess()) {
                throw new ServiceException("发布或下线任务，失败！");
            }

            // Update task status
            if (!StringUtils.equals("-2", dppEtlTaskDO.getStatus()) && !StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
                updateTaskStatus(dppEtlTaskDO.getId(), dppEtlNewNodeSaveReqVO.getReleaseState());
            } else {
                updateTaskStatus(dppEtlTaskDO.getId(), "-2");
            }
            return new HashMap<>();
        }

        DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.releaseTask("ONLINE", String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
        String responseMsg = dsStatusRespDTO.getMsg();
        if (responseMsg.contains("SubWorkflowDefinition") && responseMsg.contains("is not online")) {
            throw new RuntimeException("存在未上线的子工作流，请先将所有子工作流上线");
        }
        if (!dsStatusRespDTO.getSuccess()) {
            throw new ServiceException("发布任务失败！");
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
        checkPythonAccess(dppEtlTaskDO);
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskId(dppEtlTaskDO.getId());
        dppEtlSchedulerPageReqVO.setTaskCode(dppEtlTaskDO.getCode());
        DppEtlSchedulerDO dppEtlSchedulerById = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);

        if (TaskConverter.isPythonScript(dppEtlTaskDO.getType(), dppEtlTaskDO.getDraftJson())) {
            String state = dppEtlNewNodeSaveReqVO.getSchedulerState();
            if (dppEtlSchedulerById == null || !StringUtils.equalsAny(state, "0", "1")) {
                throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
            }
            // 手动任务也有默认 Cron。只按已保存的执行方式判断，停调不依赖当前环境。
            if ("1".equals(state)) {
                if (!"1".equals(dppEtlTaskDO.getStatus())
                        || !"1".equals(StringUtils.defaultIfBlank(dppEtlTaskDO.getRunMode(), "1"))) {
                    throw new ServiceException("dpp.python.scheduleDenied", "仅已上线且执行方式为自动调度的 Python 脚本可启用调度");
                }
                checkPythonCron(dppEtlSchedulerById.getCronExpression());
                checkStandalonePython(dppEtlTaskDO);
                resolvePythonSettings(dppEtlTaskDO.getProjectId(), dppEtlTaskDO.getDraftJson());
            }
        }
        // If task status has not changed, return directly
        if (StringUtils.equals(dppEtlSchedulerById.getStatus(), dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            return new HashMap<>();
        }

        checkSyncScheduleEditable(dppEtlTaskDO);
        if ((StringUtils.equals("0", dppEtlTaskDO.getStatus()) || StringUtils.equals("-2", dppEtlTaskDO.getStatus())) && StringUtils.equals("1", dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            throw new ServiceException("任务未上线，请先上线！");
        }

        //1: Offline task 2: Real-time task 3: Data development task 4: Job task 5：整库同步
        String type = dppEtlTaskDO.getType();

        if (StringUtils.equalsAny(type, "1", "7") && dppEtlSchedulerById != null) {
            dppEtlTaskDO.setCode(StringUtils.defaultIfBlank(dppEtlSchedulerById.getTaskCode(), dppEtlTaskDO.getCode()));
        }

        if (StringUtils.equals("4", type) && StringUtils.equals("1", dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            checkPythonReferences(dppEtlTaskDO);
            wrapCustomNodeStatus(dppEtlTaskDO.getId(), "1");
        }

        // Offline operation
        if (StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            if (dppEtlSchedulerById.getDsId() != null && dppEtlSchedulerById.getDsId() > 0) {
                DsStatusRespDTO dsStatusRespDTO1 = iDsEtlSchedulerService.offlineScheduler(dppEtlTaskDO.getProjectCode(), dppEtlSchedulerById.getDsId());
                if (dsStatusRespDTO1 == null || !Boolean.TRUE.equals(dsStatusRespDTO1.getData())) {
                    throw new ServiceException("下线调度器，失败！");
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
        if (dppEtlSchedulerById.getDsId() == null || dppEtlSchedulerById.getDsId() < 1) {
            dsSchedulerRespDTO = createOrUpdateScheduler(dppEtlSchedulerById, dppEtlTaskDO);
        } else {
            dsSchedulerRespDTO = updateExistingScheduler(dppEtlSchedulerById, dppEtlTaskDO);
        }

        // 更新调度器并上线
        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dsSchedulerRespDTO, dppEtlTaskDO);
        dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());
        dppEtlSchedulerSaveReqVO.setStatus(dppEtlNewNodeSaveReqVO.getSchedulerState());

        DsStatusRespDTO dsStatusRespDTO1 = iDsEtlSchedulerService.onlineScheduler(dppEtlTaskDO.getProjectCode(), dppEtlSchedulerSaveReqVO.getDsId());
        if (dsStatusRespDTO1 == null || !Boolean.TRUE.equals(dsStatusRespDTO1.getData())) {
            throw new ServiceException("上线调度器，失败！");
        }

        // Update scheduler
        iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);
        return null;
    }


    private void collectMainTaskIdsForStatusChange(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, DppEtlTaskDO dppEtlTaskDO, DppEtlSchedulerDO dppEtlSchedulerById) {

        // Offline operation
        if (StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            if (dppEtlSchedulerById.getDsId() != null && dppEtlSchedulerById.getDsId() > 0) {
                DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.releaseTask("OFFLINE", String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
                if (dsStatusRespDTO == null || !dsStatusRespDTO.getSuccess()) {
                    throw new ServiceException("发布或下线任务，失败！");
                }
                DsStatusRespDTO dsStatusRespDTO1 = iDsEtlSchedulerService.offlineScheduler(dppEtlTaskDO.getProjectCode(), dppEtlSchedulerById.getDsId());
                if (!dsStatusRespDTO1.getData()) {
                    throw new ServiceException("下线调度器，失败！");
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
            throw new RuntimeException("存在未上线的子工作流，请先将所有子工作流上线");
        }
        if (dsStatusRespDTO == null || !dsStatusRespDTO.getSuccess()) {
            throw new ServiceException("发布任务失败！");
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
            throw new ServiceException("上线调度器，失败！");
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

        //Loop to get custom tasks
        for (DppEtlNodeRespVO dppEtlNodeRespVO : taskDefinitionList) {
            buildSubCustomTaskIdList(dppEtlNodeRespVO, releaseState);
        }
    }

    private DppEtlNewNodeSaveReqVO buildSubCustomTaskIdList(DppEtlNodeRespVO dppEtlNodeRespVO, String releaseState) {
        String parameters = dppEtlNodeRespVO.getParameters();
        Map<String, Object> stringObjectMap = JSONUtils.convertTaskDefinitionJsonMap(parameters);
        long subTaskId = MapUtils.getLongValue(stringObjectMap, "subTaskId");
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(subTaskId);
        if ((StringUtils.equals("0", dppEtlTaskDO.getStatus()) || StringUtils.equals("-2", dppEtlTaskDO.getStatus())) && StringUtils.equals("1", releaseState)) {
            throw new RuntimeException("存在未上线的子工作流，请先将所有子工作流上线");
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

    private boolean hasScheduler(DsSchedulerRespDTO response) {
        return response != null && Boolean.TRUE.equals(response.getSuccess()) && response.getData() != null
                && response.getData().getId() != null && response.getData().getId() > 0;
    }

    // Create or update scheduler
    private DsSchedulerRespDTO createOrUpdateScheduler(DppEtlSchedulerDO dppEtlSchedulerById, DppEtlTaskDO dppEtlTaskDO) {
        DsSchedulerSaveReqDTO dsSchedulerSaveReqDTO = TaskConverter.createSchedulerRequest(dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
        DsSchedulerRespDTO dsSchedulerRespDTO = iDsEtlSchedulerService.saveScheduler(dsSchedulerSaveReqDTO, String.valueOf(dppEtlTaskDO.getProjectCode()));
        if (!hasScheduler(dsSchedulerRespDTO)) {
            DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            if (!hasScheduler(byTaskCode)) {
                throw new ServiceException("创建调度器，失败！");
            }
            Schedule data = byTaskCode.getData();
            DsSchedulerUpdateReqDTO schedulerUpdateRequest = TaskConverter.createSchedulerUpdateRequest(data.getId(), dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
            dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(schedulerUpdateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
            if (!hasScheduler(dsSchedulerRespDTO)) {
                throw new ServiceException("更新调度器，失败！");
            }
        }
        return dsSchedulerRespDTO;
    }

    // Update existing scheduler
    private DsSchedulerRespDTO updateExistingScheduler(DppEtlSchedulerDO dppEtlSchedulerById, DppEtlTaskDO dppEtlTaskDO) {
        DsSchedulerUpdateReqDTO schedulerUpdateRequest = TaskConverter.createSchedulerUpdateRequest(dppEtlSchedulerById.getDsId(), dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
        DsSchedulerRespDTO dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(schedulerUpdateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
        if (!hasScheduler(dsSchedulerRespDTO)) {
            DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            // 仅 DS 明确返回流程没有调度时才重建，查询失败不能当作不存在。
            if (byTaskCode != null && Objects.equals(byTaskCode.getCode(), SCHEDULE_BY_CODE_NOT_EXISTS)) {
                DsSchedulerSaveReqDTO dsSchedulerSaveReqDTO = TaskConverter.createSchedulerRequest(dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
                DsSchedulerRespDTO saveScheduler = iDsEtlSchedulerService.saveScheduler(dsSchedulerSaveReqDTO, String.valueOf(dppEtlTaskDO.getProjectCode()));
                if (!hasScheduler(saveScheduler)) {
                    throw new ServiceException("创建调度器，失败！");
                }
                return saveScheduler;
            }
            if (!hasScheduler(byTaskCode)) {
                throw new ServiceException("修改调度器，失败！");
            }
            Schedule data = byTaskCode.getData();
            DsSchedulerUpdateReqDTO updateRequest = TaskConverter.createSchedulerUpdateRequest(data.getId(), dppEtlSchedulerById.getCronExpression(), dppEtlTaskDO.getCode());
            dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(updateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
            if (!hasScheduler(dsSchedulerRespDTO)) {
                throw new ServiceException("修改调度器，失败！");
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
        //Support creating a task before completing its details.
        String saveReqVOId = dppEtlNewNodeSaveReqVO.getId();
        boolean isUpdate = StringUtils.isNotEmpty(saveReqVOId);
        DppEtlTaskDO saved = isUpdate ? taskForSave(dppEtlNewNodeSaveReqVO) : null;
        PythonEnvironmentConfig.RuntimeSettings settings = checkPythonSave(dppEtlNewNodeSaveReqVO, saved);
        DppEtlSchedulerDO pythonSchedule = null;
        if (isUpdate && settings != null) {
            if (!"-1".equals(saved.getStatus())) {
                throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
            }
            pythonSchedule = scheduleForSave(dppEtlNewNodeSaveReqVO, saved, true);
        }

        checkPythonReferences(dppEtlNewNodeSaveReqVO);
        DsTaskSaveReqDTO dsTaskSaveReqDTO = TaskConverter.buildDsTaskSaveReq(dppEtlNewNodeSaveReqVO, settings);
        //
        DsTaskSaveRespDTO task = dsEtlTaskService.createTask(dsTaskSaveReqDTO, dppEtlNewNodeSaveReqVO.getProjectCode());

        if (!task.getSuccess()) {
            throw new ServiceException("创建任务错误:" + task.getMsg().toString()); // Throw exception for task definition creation error
        }
        ProcessDefinition data = task.getData();

        //Save
        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = TaskConverter.convertToDppEtlTaskSaveReqVO(dppEtlNewNodeSaveReqVO, data);
        try {
            Long dppEtlTask;
            if (isUpdate) {
                dppEtlTask = JSONUtils.convertToLong(saveReqVOId);
                dppEtlTaskSaveReqVO.setId(dppEtlTask);
                this.updateDppEtlTask(dppEtlTaskSaveReqVO);
            } else {
                dppEtlTask = this.createDppEtlTask(dppEtlTaskSaveReqVO);
            }
            dppEtlTaskSaveReqVO.setId(dppEtlTask);

            DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dppEtlTask, dppEtlTaskSaveReqVO.getCode(), dppEtlNewNodeSaveReqVO);
            if (isUpdate && (settings == null || pythonSchedule != null)) {
                DppEtlSchedulerDO dppEtlSchedulerById = settings != null ? pythonSchedule
                        : getDppEtlScheduler(dppEtlTaskSaveReqVO.getCode(), dppEtlTaskSaveReqVO.getId());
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

            List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(data, dppEtlNewNodeSaveReqVO, dppEtlNodeBatch, dppEtlTaskSaveReqVO);
            iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);

            List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(data, dppEtlNewNodeSaveReqVO, dppEtlNodeLogBatch, dppEtlTaskLogSaveReqVO);
            iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLogBatch(dppEtlTaskNodeRelLogSaveReqVOS);
            if (settings != null) {
                pythonVersions.record(null, pythonSnapshot(dppEtlTaskMapper.selectById(dppEtlTask)), false);
            }
        } catch (RuntimeException e) {
            // The workflow was created in DolphinScheduler before the local save.
            try {
                DsStatusRespDTO response = dsEtlTaskService.deleteTask(
                        String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()), String.valueOf(data.getCode()));
                if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
                    log.error("Failed to delete DolphinScheduler process definition {} after local save failure",
                            data.getCode());
                }
            } catch (RuntimeException cleanupEx) {
                log.error("Failed to delete DolphinScheduler process definition {} after local save failure",
                        data.getCode(), cleanupEx);
            }
            throw e;
        }
        return dppEtlTaskSaveReqVO; // Return the creation result.
    }


    @Override
    public DppEtlTaskSaveReqVO updateProcessDefinition(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = taskForSave(dppEtlNewNodeSaveReqVO);
        PythonEnvironmentConfig.RuntimeSettings settings = checkPythonSave(dppEtlNewNodeSaveReqVO, dppEtlTaskDO);
        if (StringUtils.equals("1", dppEtlTaskDO.getStatus()) || StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
            throw new ServiceException("上线任务，不允许修改，请先下线！");
        }

        DppEtlSchedulerDO pythonSchedule = null;
        if (settings != null) {
            pythonSchedule = scheduleForSave(dppEtlNewNodeSaveReqVO, dppEtlTaskDO, true);
            if (pythonSchedule != null && "1".equals(pythonSchedule.getStatus())) {
                throw new ServiceException("调度上线中，不允许改，请先下线！");
            }
        }
        checkPythonReferences(dppEtlNewNodeSaveReqVO);
        DsTaskSaveReqDTO dsTaskSaveReqDTO = TaskConverter.buildDsTaskSaveReq(dppEtlNewNodeSaveReqVO, settings);
        DppEtlPythonVersionDO previous = settings == null ? null : previousPythonVersion(dppEtlTaskDO);
        DsTaskSaveRespDTO task = dsEtlTaskService.updateTask(dsTaskSaveReqDTO, String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()), String.valueOf(dppEtlTaskDO.getCode()));

        if (!task.getSuccess()) {
            throw new ServiceException("修改任务错误:" + task.getMsg().toString()); // Throw exception for task definition creation error
        }
        ProcessDefinition data = task.getData();
        if (settings != null) {
            TaskConverter.alignPythonVersion(data);
        }

        // 完整保存只在节点和计划都更新后记一次版本。
        if (settings != null) {
            saveTaskCrontab(dppEtlNewNodeSaveReqVO, dppEtlTaskDO, pythonSchedule, false);
        } else {
            this.releaseTaskCrontab(dppEtlNewNodeSaveReqVO);
        }

        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = TaskConverter.convertToDppEtlTaskSaveReqVO(dppEtlNewNodeSaveReqVO, data);
        dppEtlTaskSaveReqVO.setId(dppEtlTaskDO.getId());
        this.updateDppEtlTask(dppEtlTaskSaveReqVO);


        //Delete relations first, then add new ones
        List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList = iDppEtlTaskNodeRelService.removeOldDppEtlTaskNodeRel(dppEtlTaskDO.getCode());
        //Delete nodes first, then add new ones
        iDppEtlNodeService.removeOldDppEtlNode(TaskConverter.getPreAndPostNodeCodeList(dppEtlTaskNodeRelRespVOList));

        //Add new
        List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(data, dppEtlNewNodeSaveReqVO);
        List<DppEtlNodeDO> dppEtlNodeBatch = iDppEtlNodeService.createDppEtlNodeBatch(dppEtlNodeSaveReqVOList);
        //Add new
        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(data, dppEtlNewNodeSaveReqVO, dppEtlNodeBatch, dppEtlTaskSaveReqVO);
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

        List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(data, dppEtlNewNodeSaveReqVO, dppEtlNodeLogBatch, dppEtlTaskLogSaveReqVO);
        for (DppEtlTaskNodeRelLogSaveReqVO dppEtlTaskNodeRelLogSaveReqVO : dppEtlTaskNodeRelLogSaveReqVOS) {
            DppEtlTaskNodeRelLogRespVO dppEtlTaskNodeRelLogById = this.getDppEtlTaskNodeRelLogByRequest(dppEtlTaskNodeRelLogSaveReqVO);
            if (dppEtlTaskNodeRelLogById == null) {
                iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLog(dppEtlTaskNodeRelLogSaveReqVO);

            }
        }
        if (settings != null) {
            pythonVersions.record(previous, pythonSnapshot(dppEtlTaskMapper.selectById(dppEtlTaskDO.getId())), false);
        }
        return dppEtlTaskSaveReqVO;
    }

    private void checkSyncScheduleEditable(DppEtlTaskDO task) {
        // 离线整库同步（5）和离线同步（1）按任务编码关联执行实例。
        if (!"5".equals(task.getType()) && !"1".equals(task.getType())) {
            return;
        }
        if (dppEtlTaskInstanceService.count(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getTaskCode, task.getCode())
                .eq(DppEtlTaskInstanceDO::getDelFlag, false)
                .in(DppEtlTaskInstanceDO::getStatus, "0", "1", "12")) > 0) {
            throw new ServiceException("任务运行中，无法更改调度");
        }
    }

    private void checkPythonCron(String cron) {
        if (StringUtils.isBlank(cron) || !CronExpression.isValidExpression(cron)) {
            throw new ServiceException("dpp.python.invalidCron", "请配置有效的 Python 脚本调度周期");
        }
    }

    @Override
    public Map<String, Object> releaseTaskCrontab(DppEtlNewNodeSaveReqVO req) {
        DppEtlTaskDO task = taskForSave(req);
        checkPythonAccess(task);
        boolean python = TaskConverter.isPythonScript(task.getType(), task.getDraftJson());
        if (python && req.getCrontab() != null) {
            checkPythonCron(req.getCrontab());
        }
        DppEtlSchedulerDO schedule = scheduleForSave(req, task, python);
        return saveTaskCrontab(req, task, schedule, python && !"-1".equals(task.getStatus()));
    }

    // 单独改周期不改变 DS 流程版本。两种保存都要在调用 DS 前核对页面读取的原值。
    private DppEtlSchedulerDO scheduleForSave(DppEtlNewNodeSaveReqVO req, DppEtlTaskDO task, boolean python) {
        if (python && (req.getExpectedCrontab() == null || !Objects.equals(req.getVersion(), task.getVersion()))) {
            throw new ServiceException("dpp.python.saveVersion", "任务版本已变化，请刷新后重新保存");
        }
        DppEtlSchedulerPageReqVO query = new DppEtlSchedulerPageReqVO();
        query.setTaskId(task.getId());
        query.setTaskCode(task.getCode());
        DppEtlSchedulerDO schedule = iDppEtlSchedulerService.getDppEtlSchedulerById(query);
        String currentCron = schedule == null ? "" : StringUtils.defaultString(schedule.getCronExpression());
        if (python && !req.getExpectedCrontab().equals(currentCron)) {
            throw new ServiceException("dpp.python.saveVersion", "任务版本已变化，请刷新后重新保存");
        }
        return schedule;
    }

    private Map<String, Object> saveTaskCrontab(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO,
                                                DppEtlTaskDO dppEtlTaskDO, DppEtlSchedulerDO dppEtlSchedulerById,
                                                boolean recordVersion) {
        if (dppEtlSchedulerById == null || (StringUtils.isNotEmpty(dppEtlNewNodeSaveReqVO.getCrontab())
                && !StringUtils.equals(dppEtlSchedulerById.getCronExpression(), dppEtlNewNodeSaveReqVO.getCrontab()))) {
            checkSyncScheduleEditable(dppEtlTaskDO);
        }
        // 存量任务缺少计划时，补建后已包含本次提交的周期。
        if (dppEtlSchedulerById == null) {
            log.warn("调度不存在，进行调度补充，任务id为：{}", dppEtlTaskDO.getId());
            DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dppEtlTaskDO.getId(), dppEtlTaskDO.getCode(), dppEtlNewNodeSaveReqVO);
            dppEtlSchedulerById = iDppEtlSchedulerService.createDppEtlSchedulerNew(dppEtlSchedulerSaveReqVO);
            if (recordVersion && StringUtils.isNotEmpty(dppEtlNewNodeSaveReqVO.getCrontab())) {
                pythonVersions.record(pythonVersions.latest(dppEtlTaskDO), pythonSnapshot(dppEtlTaskDO), true);
                return new HashMap<>();
            }
        }

        if (StringUtils.equals("1", dppEtlSchedulerById.getStatus())) {
            throw new ServiceException("调度上线中，不允许改，请先下线！");
        }

        if (StringUtils.isEmpty(dppEtlNewNodeSaveReqVO.getCrontab()) || StringUtils.equals(dppEtlSchedulerById.getCronExpression(), dppEtlNewNodeSaveReqVO.getCrontab())) {
            return new HashMap<>();
        }
        DppEtlPythonVersionDO previous = recordVersion ? previousPythonVersion(dppEtlTaskDO) : null;
        DsSchedulerRespDTO dsSchedulerRespDTO = null;
        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO;
        if (dppEtlSchedulerById.getDsId() != null && dppEtlSchedulerById.getDsId() > 0) {
            //     * Update scheduler (only callable after task is published)
            DsSchedulerUpdateReqDTO schedulerUpdateRequest = TaskConverter.createSchedulerUpdateRequest(dppEtlSchedulerById.getDsId(), dppEtlNewNodeSaveReqVO.getCrontab(), dppEtlTaskDO.getCode());
            dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(schedulerUpdateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
            if (!hasScheduler(dsSchedulerRespDTO)) {
                DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
                if (!hasScheduler(byTaskCode)) {
                    throw new ServiceException("修改调度器，失败！");
                }
                DsSchedulerUpdateReqDTO updateRequest = TaskConverter.createSchedulerUpdateRequest(byTaskCode.getData().getId(), dppEtlNewNodeSaveReqVO.getCrontab(), dppEtlTaskDO.getCode());
                dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(updateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
                if (!hasScheduler(dsSchedulerRespDTO)) {
                    throw new ServiceException("修改调度器，失败！");
                }
            }
            dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dsSchedulerRespDTO, dppEtlTaskDO);
        } else {
            dppEtlSchedulerSaveReqVO = new DppEtlSchedulerSaveReqVO();
            dppEtlSchedulerSaveReqVO.setCronExpression(dppEtlNewNodeSaveReqVO.getCrontab());
        }
        dppEtlSchedulerSaveReqVO.setId(dppEtlSchedulerById.getId());
        int updated = iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);
        if (updated != 1 && TaskConverter.isPythonScript(dppEtlTaskDO.getType(), dppEtlTaskDO.getDraftJson())) {
            throw new ServiceException("dpp.python.versionFailed", "无法保存脚本版本，请核对平台与调度端的任务定义");
        }
        if (recordVersion) {
            pythonVersions.record(previous, pythonSnapshot(dppEtlTaskDO), true);
        }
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

        checkPythonAccess(dppEtlTaskDO);
        String catName = attCatService.getCatNameByTableNameAndCatCode("ATT_TASK_CAT", dppEtlTaskDO.getCatCode());
        dppEtlTaskDO.setCatName(catName);

        List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList = this.getTaskNodeRelList(BeanUtils.toBean(dppEtlTaskDO, DppEtlTaskRespVO.class));

        DppEtlTaskUpdateQueryRespVO bean = new DppEtlTaskUpdateQueryRespVO(dppEtlTaskDO);
        if (TaskConverter.isPythonScript(dppEtlTaskDO.getType(), dppEtlTaskDO.getDraftJson())) {
            Long projectId = dppEtlTaskDO.getProjectId();
            bean.setPythonEnvironments(pythonEnvironmentConfig.listByProject(projectId));
            bean.setPythonResources(pythonEnvironmentConfig.getResources().getOrDefault(projectId, Collections.emptyList()));
            bean.setPythonPackages(pythonEnvironmentConfig.packagesByProject(projectId));
        }
        bean.setTaskRelationJsonFromNodeRelList(dppEtlTaskNodeRelRespVOList);
        String type = bean.getType();

        //Get scheduler info
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskCode(bean.getCode());
        dppEtlSchedulerPageReqVO.setTaskId(bean.getId());
        DppEtlSchedulerDO dppEtlSchedulerById = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);
        dppEtlSchedulerById = dppEtlSchedulerById == null ? new DppEtlSchedulerDO() : dppEtlSchedulerById;
        bean.setCrontab(dppEtlSchedulerById.getCronExpression());
        bean.setSchedulerState(dppEtlSchedulerById.getStatus());

        //Get the last execution instance
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = dppEtlTaskInstanceService.getLastTaskInstanceByTaskCode(bean.getCode());
        if (dppEtlTaskInstanceDO != null) {
            bean.setLastExecuteTime(dppEtlTaskInstanceDO.getStartTime());
            bean.setLastExecuteStatus(dppEtlTaskInstanceDO.getStatus());
        }
        List<DppEtlNodeRespVO> etlNodeLogRespVOList = this.getNodeRespListByTaskNodeRelList(dppEtlTaskNodeRelRespVOList);
        if (etlNodeLogRespVOList.size() > 0) {
            for (DppEtlNodeRespVO dppEtlNodeRespVO : etlNodeLogRespVOList) {
                if (StringUtils.equals(TaskComponentTypeEnum.DB_READER.getCode(), dppEtlNodeRespVO.getComponentType()) || StringUtils.equals(TaskComponentTypeEnum.HIVE_READER.getCode(), dppEtlNodeRespVO.getComponentType()) || StringUtils.equals(TaskComponentTypeEnum.MONGODB_READER.getCode(), dppEtlNodeRespVO.getComponentType()) || StringUtils.equals(TaskComponentTypeEnum.API_READER.getCode(), dppEtlNodeRespVO.getComponentType())) {
                    String nodeCode = dppEtlNodeRespVO.getCode();
                    JSONObject taskParams = JSONObject.parse(dppEtlNodeRespVO.getParameters());
                    //Read mode 1: Full 2: ID increment 3: Time range increment, default Full
                    String readModeType = taskParams.getString("readModeType");
                    if (StringUtils.equals("2", readModeType)) {
                        JSONObject idIncrementConfig = taskParams.getJSONObject("idIncrementConfig");
                        String incrementColumn = idIncrementConfig.getString("incrementColumn");
                        String cacheKey = TaskConverter.ETL_READER_ID_KEY + nodeCode + ":" + incrementColumn;
                        if (redisService.hasKey(cacheKey)) {
                            idIncrementConfig.put("incrementStart", redisService.get(cacheKey));
                        }
                    } else if (StringUtils.equals("3", readModeType)) {
                        JSONObject dateIncrementConfig = taskParams.getJSONObject("dateIncrementConfig");
                        List<JSONObject> columnList = dateIncrementConfig.getJSONArray("column").stream().map(e -> {
                            return (JSONObject) e;
                        }).collect(Collectors.toList());
                        for (int i = 0; i < columnList.size(); i++) {
                            JSONObject jsonObject = columnList.get(i);
                            //Type 1: Fixed value 2: Time range 3: SQL expression
                            if (!StringUtils.equals("2", jsonObject.getString("type"))) {
                                continue;
                            }
                            //Increment column
                            String incrementColumn = jsonObject.getString("incrementColumn");
                            String cacheKey = TaskConverter.ETL_READER_DATE_KEY + nodeCode + ":" + incrementColumn;
                            if (redisService.hasKey(cacheKey)) {
                                jsonObject.put("cursorTime", redisService.get(cacheKey));
                            }
                        }
                    }
                    dppEtlNodeRespVO.setParameters(taskParams.toJSONString());
                }

                //自增组件的处理
                if (StringUtils.equals(TaskComponentTypeEnum.ADD_SEQUENCE.getCode(), dppEtlNodeRespVO.getComponentType())) {
                    String nodeCode = dppEtlNodeRespVO.getCode();
                    JSONObject taskParams = JSONObject.parse(dppEtlNodeRespVO.getParameters());
                    String idGenerateType = MapUtils.getString(taskParams, "idGenerateType", "1");
                    if (StringUtils.equals("1", idGenerateType)) {
                        String cacheKey = TaskConverter.ETL_TRANSITION_ADDSEQUENCE_ID_KEY + nodeCode;
                        if (redisService.hasKey(cacheKey)) {
                            taskParams.put("sequenceStartValue", redisService.get(cacheKey));
                        }
                        dppEtlNodeRespVO.setParameters(taskParams.toJSONString());
                    }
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
    public AjaxResult startDppEtlTask(Long id, Long executorId, String executorName, DppEtlTaskStartReqVO request) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(id);
        if (dppEtlTaskDO == null
                || !attProjectApi.hasCurrentUserProjectAccess(dppEtlTaskDO.getProjectId())) {
            return error("任务不存在，请刷新后重试！");
        }
        boolean python = TaskConverter.isPythonScript(dppEtlTaskDO.getType(), dppEtlTaskDO.getDraftJson());
        if (python) {
            checkOfflineScriptAccess(dppEtlTaskDO.getProjectId());
            resolvePythonSettings(dppEtlTaskDO.getProjectId(), dppEtlTaskDO.getDraftJson());
            if (!"1".equals(dppEtlTaskDO.getStatus())) {
                throw new ServiceException("dpp.python.offline", "请先上线 Python 脚本再运行");
            }
        }
        // 校验已上线版本后再获取启动锁，错误输入不会占用本次执行机会。
        String startParams = request == null ? null : PythonScheduleParams.startParams(dppEtlTaskDO, request);
        if (python) {
            checkStandalonePython(dppEtlTaskDO);
        }
        checkPythonReferences(dppEtlTaskDO);
        boolean guardStart = python || isSyncTask(dppEtlTaskDO.getType());
        Long latestId = null;
        String startKey = syncStartKey(dppEtlTaskDO.getProjectCode(), id);
        String startMarker = null;
        if (guardStart) {
            DppEtlTaskInstanceDO latest = latestSyncInstance(dppEtlTaskDO.getCode());
            latestId = latest == null ? null : latest.getId();
            if (getPendingSyncStart(dppEtlTaskDO.getProjectCode(), id, latestId) != null) {
                return python ? error("任务正在启动，请勿重复操作") : success("任务正在启动，请勿重复操作");
            }
            startMarker = (latestId == null ? 0 : latestId) + ":" + UUID.randomUUID();
            if (!redisService.setIfAbsent(startKey, startMarker, 300)) {
                return python ? error("任务正在启动，请勿重复操作") : success("任务正在启动，请勿重复操作");
            }
        }
        boolean submitted = false;
        try {
            if (guardStart) {
                // 与任务列表一致：按任务编码取最大实例 ID，历史残留状态不能拦截本次启动。
                DppEtlTaskInstanceDO latest = latestSyncInstance(dppEtlTaskDO.getCode());
                if (python && !Objects.equals(latestId, latest == null ? null : latest.getId())) {
                    redisService.deleteIfValue(startKey, startMarker);
                    return error("任务实例已更新，请刷新后重试");
                }
                if (latest != null && Arrays.asList("0", "1", "2", "3", "4", "12", "14", "15", "17")
                        .contains(latest.getStatus())
                        && !("5".equals(dppEtlTaskDO.getType()) && isDatabaseSyncExecutionFinished(latest))) {
                    redisService.deleteIfValue(startKey, startMarker);
                    return error("任务最新实例仍在启动、运行或暂停中，请勿重复启动");
                }
            }
            if (!StringUtils.equals("1", dppEtlTaskDO.getStatus())) {
                DppEtlNewNodeSaveReqVO nodeSaveReqVO = new DppEtlNewNodeSaveReqVO();
                nodeSaveReqVO.setId(String.valueOf(id));
                nodeSaveReqVO.setReleaseState("1");
                this.updateReleaseJobTask(nodeSaveReqVO);
                //            return error("任务状态错误，请刷新后重试！");
            }
            DsStartTaskReqDTO dsStartTaskReqDTO = TaskConverter.createDsStartTaskReqDTO(dppEtlTaskDO.getCode());

            if (startParams != null) {
                dsStartTaskReqDTO.setStartParams(startParams);
            }
            // 统计实例创建时由统计服务补齐执行人 ID 和姓名。
            dppTaskInstanceStatService.cacheManualExecutor(
                    dppEtlTaskDO.getCode(), executorId, executorName);

            submitted = true;
            if (python) {
                Long trigger = dsEtlTaskService.startPythonTask(dsStartTaskReqDTO, dppEtlTaskDO.getProjectCode(), null);
                if (Long.valueOf(0).equals(trigger)) {
                    redisService.deleteIfValue(startKey, startMarker);
                    return error("执行失败");
                }
                // 缺少触发编码时保留启动锁，不按最新实例猜测本次运行。
                if (trigger == null) {
                    throw new ServiceException("dpp.python.startUnknown", "无法确认本次启动结果，请先查看运行实例");
                }
                AjaxResult result = success("启动请求已提交，正在启动任务");
                result.put("triggerCode", trigger.toString());
                return result;
            }
            DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.startTask(dsStartTaskReqDTO, dppEtlTaskDO.getProjectCode());

            if (dsStatusRespDTO == null) {
                return error("未收到调度服务的响应，请稍后查看任务实例，确认未启动后再重试。");
            }
            if (startMarker != null && Boolean.FALSE.equals(dsStatusRespDTO.getSuccess())) {
                redisService.deleteIfValue(startKey, startMarker);
            }
            if (!Boolean.TRUE.equals(dsStatusRespDTO.getSuccess())) {
                return error(StringUtils.isNotBlank(dsStatusRespDTO.getMsg()) ? dsStatusRespDTO.getMsg() : "执行失败");
            }
            return success(guardStart ? "启动请求已提交，正在启动任务" : "执行成功", dsStatusRespDTO);
        } catch (RuntimeException e) {
            // 提交前的本地失败可重试；调用调度后超时/断网则保留五分钟标记，避免重复提交。
            if (startMarker != null && !submitted) {
                redisService.deleteIfValue(startKey, startMarker);
            }
            throw e;
        }
    }


    @Override
    public List<DppEtlTaskTreeRespVO> getDppEtlTaskListTree(DppEtlTaskPageReqVO reqVO) {
        String projectCode = StringUtils.isNotBlank(reqVO.getProjectCode()) ? reqVO.getProjectCode() : null;
        // 开发任务和集成任务都挂到同一套任务类目里。
        List<AttTaskCatRespDTO> categories = iAttTaskCatApiService.getAttTaskCatList(AttTaskCatReqDTO.builder()
                .projectId(reqVO.getProjectId())
                .projectCode(projectCode)
                .build());

        String processType = reqVO.getProcessType();
        String draftCondition = developmentTaskDraftCondition();
        MPJLambdaWrapper<DppEtlTaskDO> wrapper = new MPJLambdaWrapper<>();
        wrapper.selectAll(DppEtlTaskDO.class)
                .selectAs("NULLIF(scheduler.TASK_CODE, '')", DppEtlTaskRespVO::getExtCode)
                .leftJoin("DPP_ETL_SCHEDULER scheduler ON t.TYPE IN ('1', '7') AND scheduler.TASK_ID = t.ID"
                        + " AND scheduler.DEL_FLAG = '0'"
                        + " AND scheduler.ID = (SELECT MAX(s.ID) FROM DPP_ETL_SCHEDULER s"
                        + " WHERE s.TASK_ID = t.ID AND s.DEL_FLAG = '0')")
                .notIn(DppEtlTaskDO::getStatus, "-2", "-3")
                .eq(reqVO.getProjectId() != null, DppEtlTaskDO::getProjectId, reqVO.getProjectId())
                .eq(StringUtils.isNotBlank(reqVO.getProjectCode()), DppEtlTaskDO::getProjectCode, reqVO.getProjectCode())
                .in(DppEtlTaskDO::getType, StringUtils.isNotBlank(reqVO.getTypes()) ? reqVO.getTypes().split(",") : new String[]{"3", "5", "1"})
                // 只有数据开发任务按草稿中的处理类型筛选。
                .and(draftCondition != null && StringUtils.equalsAny(processType, "BATCH", "STREAM"), query -> query
                        .ne(DppEtlTaskDO::getType, "3")
                        .or()
                        .apply(draftCondition, processType));

        String datasourceTypeExpression = developmentTaskDatasourceTypeExpression();
        if (datasourceTypeExpression != null) {
            // 按任务归并节点数据源，避免同一任务在树中出现多次。
            wrapper.leftJoin("DPP_ETL_TASK_NODE_REL rel ON t.TYPE = '3' AND rel.TASK_ID = t.ID"
                    + " AND rel.TASK_VERSION = t.VERSION AND rel.DEL_FLAG = '0'"
                    + " AND rel.ID = (SELECT MAX(dsRel.ID) FROM DPP_ETL_TASK_NODE_REL dsRel"
                    + " JOIN DPP_ETL_NODE n ON n.CODE = dsRel.POST_NODE_CODE"
                    + " AND n.VERSION = dsRel.POST_NODE_VERSION AND n.DEL_FLAG = '0'"
                    + " WHERE dsRel.TASK_ID = t.ID AND dsRel.TASK_VERSION = t.VERSION"
                    + " AND dsRel.DEL_FLAG = '0' AND " + datasourceTypeExpression + " IS NOT NULL)")
                    .leftJoin("DPP_ETL_NODE n ON n.CODE = rel.POST_NODE_CODE"
                            + " AND n.VERSION = rel.POST_NODE_VERSION AND n.DEL_FLAG = '0'")
                    .selectAs(datasourceTypeExpression, DppEtlTaskRespVO::getDatasourceType)
                    .and(StringUtils.isNotBlank(reqVO.getDatasourceType()), query -> query
                            .ne(DppEtlTaskDO::getType, "3")
                            .or()
                            .apply(datasourceTypeExpression + " = {0}", reqVO.getDatasourceType()));
        }
        return buildTaskCatTree(categories, dppEtlTaskMapper.selectJoinList(DppEtlTaskRespVO.class, wrapper));
    }

    /** 与分页查询使用相同的节点参数路径和数据库方言。 */
    private static String developmentTaskDatasourceTypeExpression() {
        switch (StringUtils.defaultString(MasterDataSourceConfig.getDatabaseType())) {
            case "dm8":
            case "oracle":
                return "JSON_VALUE(n.PARAMETERS, '$.datasources.datasourceType')";
            case "mysql":
                return "JSON_UNQUOTE(JSON_EXTRACT(n.PARAMETERS, '$.datasources.datasourceType'))";
            case "kingbase8":
                return "(n.PARAMETERS::json -> 'datasources' ->> 'datasourceType')";
            default:
                return null;
        }
    }

    /**
     * 按主数据源方言读取草稿中的 processType，处理类型由查询参数绑定。
     */
    private static String developmentTaskDraftCondition() {
        switch (StringUtils.defaultString(MasterDataSourceConfig.getDatabaseType())) {
            case "dm8":
                return "JSON_VALUE(t.DRAFT_JSON, '$.processType') = {0}";
            case "mysql":
                return "JSON_UNQUOTE(JSON_EXTRACT(t.DRAFT_JSON, '$.processType')) = {0}";
            case "kingbase8":
                return "(t.DRAFT_JSON::json ->> 'processType') = {0}";
            case "oracle":
                return "JSON_VALUE(t.DRAFT_JSON, '$.\"processType\"') = {0}";
            default:
                return null;
        }
    }

    /**
     * 把目录和任务拼成一棵树，最外层直接放真实目录。
     *
     * @param categories 已查出的任务类目
     * @param dppEtlTaskRespVOList 已按类型查出的任务
     */
    private static List<DppEtlTaskTreeRespVO> buildTaskCatTree(List<AttTaskCatRespDTO> categories,
                                                             List<DppEtlTaskRespVO> dppEtlTaskRespVOList) {
        List<DppEtlTaskTreeRespVO> categoryNodes = BeanUtils.toBean(categories, DppEtlTaskTreeRespVO.class);
        Map<Long, DppEtlTaskTreeRespVO> categoriesById = new HashMap<>();
        // 目录 ID 和任务 ID 可能一样，树上另编一个号。
        long treeId = 0;
        for (DppEtlTaskTreeRespVO category : categoryNodes) {
            category.setTreeId(++treeId);
            category.setLabel(category.getName());
            category.setChildren(new ArrayList<>());
            categoriesById.put(category.getId(), category);
        }

        // 先用 parentId 找父目录，找不到的就放到最外层。
        List<DppEtlTaskTreeRespVO> roots = new ArrayList<>();
        for (DppEtlTaskTreeRespVO category : categoryNodes) {
            DppEtlTaskTreeRespVO parent = categoriesById.get(category.getParentId());
            if (parent == null) {
                roots.add(category);
            } else {
                parent.getChildren().add(category);
            }
        }

        // 任务存的是类目编码，挂任务时用 catCode 找目录。
        Map<String, DppEtlTaskTreeRespVO> categoriesByCode = new HashMap<>();
        for (DppEtlTaskTreeRespVO category : categoriesById.values()) {
            categoriesByCode.put(category.getCode(), category);
        }

        for (DppEtlTaskRespVO task : dppEtlTaskRespVOList) {
            if (task.getCatCode() == null) {
                continue;
            }
            DppEtlTaskTreeRespVO category = categoriesByCode.get(task.getCatCode());
            if (category == null) {
                continue;
            }

            category.getChildren().add(buildTaskTreeNode(task, ++treeId));
        }
        return roots;
    }

    /**
     * 把一条任务转成树上的叶子节点，按任务类型补上对应字段。
     *
     * @param task 要挂到目录下的任务
     * @param treeId 这棵树里给节点分的编号
     */
    private static DppEtlTaskTreeRespVO buildTaskTreeNode(DppEtlTaskRespVO task, long treeId) {
        DppEtlTaskTreeRespVO node = new DppEtlTaskTreeRespVO();
        node.setTreeId(treeId);
        node.setId(task.getId());
        node.setLabel(task.getName());
        node.setName(task.getName());
        node.setType(task.getType());
        node.setCode(task.getCode());
        node.setCatCode(task.getCatCode());
        node.setVersion(task.getVersion());
        node.setProjectId(task.getProjectId());
        node.setProjectCode(task.getProjectCode());
        node.setPersonCharge(task.getPersonCharge());
        node.setContactNumber(task.getContactNumber());
        node.setLocations(task.getLocations());
        node.setDescription(task.getDescription());
        node.setExecutionType(task.getExecutionType());
        node.setStatus(task.getStatus());
        node.setDsId(task.getDsId());
        node.setChildren(new ArrayList<>());
        node.setDraftJson(task.getDraftJson());
        node.setExtCode(task.getExtCode());
        node.setDatasourceType(task.getDatasourceType());
        return node;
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
    public PageResult<DppEtlTaskRespDTO> getDppEtlTaskPage(DppEtlTaskReqDTO pageReqVO) {
        DppEtlTaskPageReqVO dppEtlTaskPageReqVO = BeanUtils.toBean(pageReqVO, DppEtlTaskPageReqVO.class);
        return BeanUtils.toBean(this.getDppEtlTaskPage(dppEtlTaskPageReqVO), DppEtlTaskRespDTO.class);
    }

    @Override
    public PageResult<DppEtlNodeInstanceRespDTO> getDppEtlNodeInstancePage(DppEtlNodeInstanceReqDTO pageReqVO) {
        DppEtlNodeInstancePageReqVO dppEtlNodeInstancePageReqVO = BeanUtils.toBean(pageReqVO, DppEtlNodeInstancePageReqVO.class);
        return BeanUtils.toBean(dppEtlNodeInstanceService.getDppEtlNodeInstancePage(dppEtlNodeInstancePageReqVO), DppEtlNodeInstanceRespDTO.class);
    }

    @Override
    public long getCountByCatId(Long catId, List<String> taskTypes) {
        return this.lambdaQuery()
                .eq(DppEtlTaskDO::getCatId, catId)
                .in(taskTypes != null && !taskTypes.isEmpty(), DppEtlTaskDO::getType, taskTypes)
                .count();
    }

    private DppEtlTaskDO taskForSave(DppEtlNewNodeSaveReqVO req) {
        // 单独改周期不传草稿。Python 保存先锁任务，避免可重复读在等待行锁前建立旧快照。
        boolean python = req.getExpectedCrontab() != null || TaskConverter.isPythonScript(req.getType(), req.getDraftJson());
        return python ? lockPythonTask(JSONUtils.convertToLong(req.getId())) : dppEtlTaskMapper.selectById(req.getId());
    }

    // 正式保存和单独修改周期共用任务行锁，避免同一脚本并发分配版本号。
    private DppEtlTaskDO lockPythonTask(Long id) {
        DppEtlTaskDO task = dppEtlTaskMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getId, id).last("FOR UPDATE"));
        if (task == null || !TaskConverter.isPythonScript(task.getType(), task.getDraftJson())) {
            throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
        }
        return task;
    }

    private DppEtlPythonVersionDO previousPythonVersion(DppEtlTaskDO task) {
        DppEtlPythonVersionDO latest = pythonVersions.latest(task);
        return latest == null ? pythonSnapshot(task) : latest;
    }

    private DppEtlPythonVersionDO pythonSnapshot(DppEtlTaskDO task) {
        if (task == null || task.getVersion() == null || StringUtils.isBlank(task.getCode())) {
            return null;
        }
        List<DppEtlTaskNodeRelRespVO> relations = getTaskNodeRelList(BeanUtils.toBean(task, DppEtlTaskRespVO.class));
        if (relations.size() != 1 || !Objects.equals(task.getProjectId(), relations.get(0).getProjectId())) {
            return null;
        }
        DppEtlTaskNodeRelRespVO relation = relations.get(0);
        DppEtlNodeDO node = dppEtlNodeMapper.selectOne(Wrappers.lambdaQuery(DppEtlNodeDO.class)
                .eq(DppEtlNodeDO::getProjectId, task.getProjectId())
                .eq(DppEtlNodeDO::getCode, relation.getPostNodeCode())
                .eq(DppEtlNodeDO::getVersion, relation.getPostNodeVersion()));
        return PythonVersionService.capture(task, node, getDppEtlScheduler(task.getCode(), task.getId()));
    }

    private DppEtlTaskDO pythonHistoryTask(Long id) {
        DppEtlTaskDO task = dppEtlTaskMapper.selectById(id);
        if (task == null || !TaskConverter.isPythonScript(task.getType(), task.getDraftJson())
                || !"BATCH".equals(JSON.parseObject(task.getDraftJson()).getString("processType"))) {
            throw new ServiceException("dpp.python.versionMissing", "脚本版本不存在或无权查看");
        }
        checkOfflineScriptAccess(task.getProjectId());
        return task;
    }

    @Override
    public PageResult<PythonVersionRespVO> getPythonVersionPage(Long id, PageParam page) {
        return pythonVersions.page(pythonHistoryTask(id), page);
    }

    @Override
    public PythonVersionRespVO getPythonVersion(Long id, int versionNo) {
        return pythonVersions.detail(pythonHistoryTask(id), versionNo);
    }

    @Override
    public void checkOfflineScriptAccess(Long projectId) {
        // 与数据研发导航 getRoutersDpp 一致，只认可当前项目的离线脚本菜单。
        if (projectId == null || !attProjectApi.hasCurrentUserProjectAccess(projectId)
                || !hasOfflineScriptMenu(sysMenuService.selectMenuTreeByUserIdAndProjectId(SecurityUtils.getUserId(), projectId))) {
            throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
        }
    }

    private boolean hasOfflineScriptMenu(List<SysMenu> menus) {
        if (menus == null || menus.isEmpty()) {
            return false;
        }
        for (SysMenu menu : menus) {
            if ("dpp/task/developTask/batch".equals(menu.getComponent()) || hasOfflineScriptMenu(menu.getChildren())) {
                return true;
            }
        }
        return false;
    }

    private void checkStandalonePython(DppEtlTaskDO task) {
        List<DppEtlNodeRespVO> nodes = getNodeRespListByTaskNodeRelList(
                getTaskNodeRelList(BeanUtils.toBean(task, DppEtlTaskRespVO.class)));
        if (nodes.size() != 1 || !"PYTHON".equals(nodes.get(0).getType())
                || !Objects.equals(task.getProjectId(), nodes.get(0).getProjectId())) {
            throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
        }
        JSONObject params = JSON.parseObject(nodes.get(0).getParameters());
        if (params == null) {
            throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
        }
        JSONArray rows = params.getJSONArray("localParams");
        if (rows != null) {
            for (int i = 0; i < rows.size(); i++) {
                if ("UPSTREAM".equals(rows.getJSONObject(i).getString("source"))) {
                    throw PythonScheduleParams.upstreamError();
                }
            }
        }
    }

    private void checkPythonReferences(DppEtlNewNodeSaveReqVO req) {
        if ("4".equals(req.getType())) {
            List<JSONObject> children = JSON.parseArray(req.getTaskDefinitionList(), JSONObject.class).stream()
                    .filter(node -> "SUB_PROCESS".equals(node.getString("taskType")))
                    .map(node -> node.getJSONObject("taskParams")).collect(Collectors.toList());
            checkPythonChildren(req.getProjectId(), String.valueOf(req.getProjectCode()), children);
        }
    }

    private void checkPythonReferences(DppEtlTaskDO task) {
        if ("4".equals(task.getType())) {
            List<JSONObject> children = getNodeRespListByTaskNodeRelList(
                    getTaskNodeRelList(BeanUtils.toBean(task, DppEtlTaskRespVO.class))).stream()
                    .filter(node -> "SUB_PROCESS".equals(node.getType()))
                    .map(node -> JSON.parseObject(node.getParameters())).collect(Collectors.toList());
            checkPythonChildren(task.getProjectId(), task.getProjectCode(), children);
        }
    }

    // 只核对引用，不根据画布声明的类型判断权限，也不改写原生子流程参数。
    private void checkPythonChildren(Long projectId, String projectCode, List<JSONObject> children) {
        if (children.isEmpty()) {
            return;
        }
        Set<String> codes = children.stream().map(child -> child.getString("processDefinitionCode"))
                .filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        Set<Long> ids = children.stream().map(child -> child.getLong("subTaskId"))
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty() && codes.isEmpty()) {
            return;
        }
        List<DppEtlTaskDO> scripts = dppEtlTaskMapper.selectList(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getType, "3")
                .and(query -> query.in(!ids.isEmpty(), DppEtlTaskDO::getId, ids)
                        .or(!ids.isEmpty() && !codes.isEmpty())
                        .in(!codes.isEmpty(), DppEtlTaskDO::getCode, codes)));
        Map<String, DppEtlTaskDO> byCode = new HashMap<>();
        Set<Long> pythonIds = new HashSet<>();
        for (DppEtlTaskDO script : scripts) {
            if (TaskConverter.isPythonScript(script.getType(), script.getDraftJson())) {
                if (!Objects.equals(projectId, script.getProjectId()) || !Objects.equals(projectCode, script.getProjectCode())) {
                    throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
                }
                byCode.put(script.getCode(), script);
                pythonIds.add(script.getId());
            }
        }
        if (byCode.isEmpty()) {
            return;
        }
        checkOfflineScriptAccess(projectId);
        for (JSONObject child : children) {
            DppEtlTaskDO script = byCode.get(child.getString("processDefinitionCode"));
            Long id = child.getLong("subTaskId");
            if (script == null ? pythonIds.contains(id) : !Objects.equals(script.getId(), id)) {
                throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
            }
        }
        byCode.values().forEach(this::checkStandalonePython);
    }

    private void checkPythonAccess(DppEtlTaskDO task) {
        if (task != null && TaskConverter.isPythonScript(task.getType(), task.getDraftJson())) {
            checkOfflineScriptAccess(task.getProjectId());
        }
    }

    private PythonEnvironmentConfig.RuntimeSettings resolvePythonSettings(Long projectId, String draftJson) {
        return pythonEnvironmentConfig.resolveSettings(projectId, draftJson,
                path -> dsEtlTaskService.getResourceFullName("default", path));
    }

    private PythonEnvironmentConfig.RuntimeSettings checkPythonSave(DppEtlNewNodeSaveReqVO req, DppEtlTaskDO saved) {
        boolean python = TaskConverter.isPythonScript(req.getType(), req.getDraftJson());
        boolean wasPython = saved != null && TaskConverter.isPythonScript(saved.getType(), saved.getDraftJson());
        if (!python && !wasPython) {
            return null;
        }
        String projectCode = String.valueOf(req.getProjectCode());
        boolean sameTask = saved == null
                ? Objects.equals(req.getProjectId(), attProjectApi.getProjectIdByProjectCode(projectCode))
                : wasPython && Objects.equals(req.getProjectId(), saved.getProjectId())
                    && projectCode.equals(saved.getProjectCode()) && Objects.equals(req.getCode(), saved.getCode());
        if (!python || !sameTask || req.getProjectId() == null
                || !"BATCH".equals(JSON.parseObject(req.getDraftJson()).getString("processType"))) {
            throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
        }
        checkOfflineScriptAccess(req.getProjectId());
        if (saved != null && StringUtils.isBlank(req.getRunMode())) {
            req.setRunMode(saved.getRunMode());
        }
        if (StringUtils.isNotBlank(req.getRunMode()) && !StringUtils.equalsAny(req.getRunMode(), "1", "2")) {
            throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
        }
        if (req.getCrontab() != null) {
            checkPythonCron(req.getCrontab());
        }
        return resolvePythonSettings(req.getProjectId(), req.getDraftJson());
    }

    @Override
    public DppEtlNewNodeSaveReqVO createEtlTaskFront(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        checkPythonSave(dppEtlNewNodeSaveReqVO, null);
        //为空时默认值的处理
        if(StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getExecutionType())){
            dppEtlNewNodeSaveReqVO.setExecutionType("SERIAL_DISCARD");
        }
        if (StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getCrontab())) {
            dppEtlNewNodeSaveReqVO.setCrontab("0 0 0 * * ?");
        }

        //生成任务编码
        DsNodeGenCodeRespDTO dsTaskGenCodeRespDTO = dsEtlNodeService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
        String taskCode = String.valueOf(dsTaskGenCodeRespDTO.getData().get(0));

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
        createReqVO.setRunMode(dppEtlNewNodeSaveReqVO.getRunMode());
        createReqVO.setDraftJson(dppEtlNewNodeSaveReqVO.getDraftJson());
        createReqVO.setRemark(dppEtlNewNodeSaveReqVO.getRemark());

        //Default
        createReqVO.setCode(taskCode);
        createReqVO.setStatus("-1");//Draft
        createReqVO.setLocations("");
        createReqVO.setTimeout(0L);
        createReqVO.setDsId(0L);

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
    @Transactional
    public DppEtlTaskSaveReqVO createEtlTaskFrontPostposition(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        //Task type; 1: Offline task 2: Real-time task 3: Data development task 4: Job task 5：整库同步
        String type = dppEtlNewNodeSaveReqVO.getType();
        if (StringUtils.equalsAny(type, "3", "4")) {
            return createProcessDefinition(dppEtlNewNodeSaveReqVO);
        }
        return null;
    }


    public DppEtlSchedulerDO getDppEtlScheduler(String taskCode, Long taskId) {
        DppEtlSchedulerPageReqVO reqVO = new DppEtlSchedulerPageReqVO();
        reqVO.setTaskCode(taskCode);
        reqVO.setTaskId(taskId);
        DppEtlSchedulerDO result = iDppEtlSchedulerService.getDppEtlSchedulerById(reqVO);
        return result == null ? new DppEtlSchedulerDO() : result;
    }

    @Override
    public DppEtlTaskSaveReqVO copyCreateEtl(DppEtlNewNodeSaveReqVO nodeSaveReqVO) {
        DppEtlTaskUpdateQueryRespVO dppEtlTaskUpdateQueryRespVO = this.getuUpdateQueryInfo(JSONUtils.convertToLong(nodeSaveReqVO.getId()));
        String type = dppEtlTaskUpdateQueryRespVO.getType();
        if (StringUtils.equalsAny(type, "3", "4")) {
            DsTaskSaveRespDTO task = dsEtlTaskService.batchCopy(dppEtlTaskUpdateQueryRespVO.getCode(), dppEtlTaskUpdateQueryRespVO.getProjectCode());
            if (!task.getSuccess()) {
                throw new ServiceException("copy任务错误:" + task.getMsg().toString());
            }
            return copyCreateProcessDefinition(dppEtlTaskUpdateQueryRespVO, task.getData());
        }
        return null;
    }

    @Override
    public DppEtlTaskSaveReqVO localUpdateEtlTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        if (TaskConverter.isPythonScript(dppEtlTaskDO.getType(), dppEtlTaskDO.getDraftJson())
                || TaskConverter.isPythonScript(dppEtlNewNodeSaveReqVO.getType(), dppEtlNewNodeSaveReqVO.getDraftJson())) {
            throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
        }
        if (StringUtils.equals("1", dppEtlTaskDO.getStatus()) || StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
            throw new ServiceException("上线任务，不允许修改，请先下线！");
        }

        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskId(dppEtlTaskDO.getId());
        dppEtlSchedulerPageReqVO.setTaskCode(dppEtlTaskDO.getCode());
        DppEtlSchedulerDO schedulerDO = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);
        if (StringUtils.equals("1", schedulerDO.getStatus())) {
            throw new ServiceException("调度上线中，不允许改，请先下线！");
        }

        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = BeanUtils.toBean(dppEtlTaskDO, DppEtlTaskSaveReqVO.class);
        dppEtlTaskSaveReqVO.merge(dppEtlNewNodeSaveReqVO);
        dppEtlTaskSaveReqVO.setStatus("-1");

        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = new DppEtlSchedulerSaveReqVO();
        dppEtlSchedulerSaveReqVO.setCronExpression(dppEtlNewNodeSaveReqVO.getCrontab());
        dppEtlSchedulerSaveReqVO.setId(schedulerDO.getId());
        iDppEtlSchedulerService.updateDppEtlScheduler(dppEtlSchedulerSaveReqVO);

        List<DppEtlNodeDO> dppEtlNodeDOList = new ArrayList<>();
        List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(dppEtlNewNodeSaveReqVO, null);
        List<DppEtlNodeSaveReqVO> newTaskDefinitionLogs = dppEtlNodeSaveReqVOList.stream()
                .filter(i -> i.getId() == null)
                .collect(Collectors.toList());
        List<DppEtlNodeSaveReqVO> updateTaskDefinitionLogs = dppEtlNodeSaveReqVOList.stream()
                .filter(i -> i.getId() != null)
                .collect(Collectors.toList());
        //新增节点数据
        if (CollectionUtils.isNotEmpty(newTaskDefinitionLogs)) {
            dppEtlNodeDOList.addAll(iDppEtlNodeService.createDppEtlNodeBatch(newTaskDefinitionLogs));
        }

        //修改节点数据
        if (CollectionUtils.isNotEmpty(updateTaskDefinitionLogs)) {
            log.info("update task definition: {}", updateTaskDefinitionLogs.size());
            for (DppEtlNodeSaveReqVO taskDefinitionLog : updateTaskDefinitionLogs) {
                DppEtlNodeDO dppEtlNodeDO = BeanUtils.toBean(taskDefinitionLog, DppEtlNodeDO.class);
                dppEtlNodeDOList.add(dppEtlNodeDO);
                iDppEtlNodeService.update(dppEtlNodeDO, Wrappers.lambdaUpdate(DppEtlNodeDO.class)
                        .eq(DppEtlNodeDO::getCode, taskDefinitionLog.getCode()));
            }
        }

        //rel 先删除，再新增
        iDppEtlTaskNodeRelService.removeOldDppEtlTaskNodeRel(dppEtlTaskDO.getCode());
        //新增关系
        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(dppEtlNodeDOList, dppEtlNewNodeSaveReqVO, dppEtlTaskSaveReqVO);
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);


        this.updateDppEtlTask(dppEtlTaskSaveReqVO);

        return null;
    }

    @Override
    public boolean existsTdengineConsumerGroup(Long datasourceId, String topic, String groupId, Long excludeTaskId) {
        if (datasourceId == null || StringUtils.isBlank(topic) || StringUtils.isBlank(groupId)) {
            return false;
        }
        List<String> parameters = dppEtlNodeMapper.selectActiveTdengineReaderParameters(excludeTaskId);
        for (String parameter : parameters) {
            if (StringUtils.isBlank(parameter)) {
                continue;
            }
            try {
                JSONObject taskParams = JSON.parseObject(parameter);
                JSONObject readerDatasource = taskParams.getJSONObject("readerDatasource");
                Long existingDatasourceId = readerDatasource == null ? null
                        : readerDatasource.getLong("datasourceId");
                String existingTopic = taskParams.getString("topic");
                String existingGroupId = taskParams.getString("groupId");
                if (StringUtils.isBlank(existingGroupId)) {
                    existingGroupId = taskParams.getString("group.id");
                }
                if (datasourceId.equals(existingDatasourceId)
                        && topic.equals(existingTopic)
                        && groupId.equals(existingGroupId)) {
                    return true;
                }
            } catch (Exception e) {
                log.warn("忽略无法解析的 TDengine 输入节点参数", e);
            }
        }
        return false;
    }

    @Override
    public DppEtlCompileCheckRespVO compileCheck(DppEtlCompileCheckReqDTO dppEtlCompileCheckReqDTO) {
        try {
            Object instance = ClassLoaderUtil.javaCodeToObject(
                    dppEtlCompileCheckReqDTO.getClassPath(),
                    dppEtlCompileCheckReqDTO.getCode(),
                    true);
            if (instance == null) {
                throw new ServiceException("Java脚本无法创建实例，请确认类为public且存在无参构造方法");
            }
            if (!(instance instanceof EtlBase)) {
                throw new ServiceException("Java脚本类必须实现EtlBase接口");
            }
            instance.getClass().getMethod("execute", JSONObject.class, Object.class);
            return buildCompileCheckResult(true, "INFO", "Java脚本编译检查通过");
        } catch (NoSuchMethodException e) {
            log.error("compileCheck error: {}", e.getMessage());
            return buildCompileCheckResult(false, "ERROR",
                    "Java脚本必须包含方法：public String execute(JSONObject data, Object logParams) throws Exception");
        } catch (ServiceException e) {
            log.error("compileCheck error: {}", e.getMessage());
            return buildCompileCheckResult(false, "ERROR", e.getMessage());
        } catch (Exception e) {
            log.error("compileCheck error: {}", e.getMessage());
            String message = StringUtils.isBlank(e.getMessage())
                    ? "Java脚本编译检查失败"
                    : e.getMessage();
            return buildCompileCheckResult(false, "ERROR", message);
        }
    }

    @Override
    public void dsEventHandle(String params) {
        List<JSONObject> events = JSON.parseArray(params, JSONObject.class);
        if (events == null) {
            throw new ServiceException("DolphinScheduler 回调参数必须为 JSON 数组");
        }
        for (JSONObject event : events) {
            saveDsEvent(event);
        }
    }

    private void saveDsEvent(JSONObject event) {
        if (event == null) {
            throw new ServiceException("DolphinScheduler 回调事件不能为空");
        }
        String processState = event.getString("processState");
        String taskState = event.getString("taskState");
        if (StringUtils.isBlank(processState) && StringUtils.isBlank(taskState)) {
            return;
        }
        boolean processEvent = StringUtils.isNotBlank(processState) || event.containsKey("jobId");
        String projectCode = event.getString("projectCode");
        String processCode = event.getString("processDefinitionCode");
        Long processId = event.getLong("processId");
        if (projectCode == null || processCode == null || processId == null || processId <= 0) {
            throw new ServiceException("DolphinScheduler 回调缺少项目或流程标识");
        }
        String jobId = event.getString("jobId");
        if (StringUtils.isNotBlank(jobId)) {
            //更新jobId
            dppEtlTaskInstanceService.update(DppEtlTaskInstanceDO.builder()
                    .jobId(jobId)
                    .build(), Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                    .eq(DppEtlTaskInstanceDO::getDsId, processId));
            return;
        }
        String nodeCode = event.getString("taskCode");
        Long nodeInstanceId = processEvent ? null : resolveDsNodeInstanceId(event, processId);
        String state = processEvent ? processState : taskState;
        if (!processEvent && (nodeCode == null || nodeInstanceId == null)) {
            throw new ServiceException("DolphinScheduler 回调缺少节点标识");
        }
        String timePrefix = processEvent ? "process" : "task";
        Date startTime = event.getDate(timePrefix + "StartTime");
        Date endTime = event.getDate(timePrefix + "EndTime");
        boolean startEvent = endTime == null && "RUNNING_EXECUTION".equals(state);

        // 锁定任务定义，避免同一流程的并发回调重复创建实例。
        DppEtlTaskDO task = baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getProjectCode, projectCode)
                .eq(DppEtlTaskDO::getCode, processCode)
                .last("FOR UPDATE"));
        if (task == null) {
            log.warn("DolphinScheduler 回调未匹配本地任务，项目编码={}，流程编码={}", projectCode, processCode);
            return;
        }
        DppEtlNodeDO node = processEvent ? null : iDppEtlNodeService.getOne(Wrappers.lambdaQuery(DppEtlNodeDO.class)
                .eq(DppEtlNodeDO::getProjectCode, projectCode)
                .eq(DppEtlNodeDO::getCode, nodeCode));
        if (!processEvent && node == null) {
            log.warn("DolphinScheduler 回调未匹配本地节点，项目编码={}，节点编码={}", projectCode, nodeCode);
            return;
        }

        DppEtlTaskInstanceDO taskInstance = dppEtlTaskInstanceService.getOne(
                Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                        .eq(DppEtlTaskInstanceDO::getProjectCode, projectCode)
                        .eq(DppEtlTaskInstanceDO::getDsId, processId)
                        .last("FOR UPDATE"));
        boolean newTaskInstance = taskInstance == null;
        if (newTaskInstance) {
            taskInstance = new DppEtlTaskInstanceDO();
            taskInstance.setId(processId);
            taskInstance.setCatId(task.getCatId());
            taskInstance.setCatCode(task.getCatCode());
            taskInstance.setTaskType(task.getType());
            taskInstance.setTaskId(task.getId());
            taskInstance.setTaskCode(processCode);
            taskInstance.setTaskVersion(task.getVersion().intValue());
            taskInstance.setPersonCharge(task.getPersonCharge());
            taskInstance.setPersonChargeName(task.getPersonChargeName());
            taskInstance.setContactNumber(task.getContactNumber());
            taskInstance.setProjectId(task.getProjectId());
            taskInstance.setProjectCode(projectCode);
            taskInstance.setDsId(processId);
            taskInstance.setValidFlag(true);
            taskInstance.setDelFlag(false);
            taskInstance.setCreateBy(task.getCreateBy());
            taskInstance.setCreatorId(task.getCreatorId());
            taskInstance.setCreateTime(DateUtils.getNowDate());
            taskInstance.setUpdateBy(task.getCreateBy());
            taskInstance.setUpdatorId(task.getCreatorId());
            taskInstance.setUpdateTime(DateUtils.getNowDate());
        }
        if (processEvent || newTaskInstance) {
            taskInstance.setName(event.getString("processName"));
            if (processEvent) {
                updateDsProcessInstance(event, taskInstance, newTaskInstance, startEvent, state, startTime, endTime);
                return;
            }
            // 节点事件可能先到，先创建流程记录供节点关联。
            taskInstance.setStatus(String.valueOf(WorkflowExecutionStatus.RUNNING_EXECUTION.getCode()));
            if (!dppEtlTaskInstanceService.save(taskInstance)) {
                throw new ServiceException("保存 DolphinScheduler 流程实例失败");
            }
        }

        saveDsNodeInstance(event, taskInstance, node, nodeInstanceId, startEvent, state, startTime, endTime);
    }

    private Long resolveDsNodeInstanceId(JSONObject event, Long processId) {
        Long instanceId = event.getLong("taskInstanceId");
        if (instanceId != null && instanceId > 0) {
            return instanceId;
        }
        // 部分节点回调的实例 ID 为 0，日志路径末尾仍包含流程和节点实例 ID。
        String logPath = event.getString("logPath");
        if (logPath == null) {
            return null;
        }
        String path = logPath.replace('\\', '/');
        String marker = "/" + processId + "/";
        int parent = path.lastIndexOf(marker);
        if (parent < 0 || !path.endsWith(".log")) {
            return null;
        }
        String logInstanceId = path.substring(parent + marker.length(), path.length() - ".log".length());
        if (!logInstanceId.matches("[1-9][0-9]{0,18}")) {
            return null;
        }
        return Long.valueOf(logInstanceId);
    }

    private void updateDsProcessInstance(JSONObject event, DppEtlTaskInstanceDO instance, boolean newInstance,
                                         boolean startEvent, String state, Date startTime, Date endTime) {
        Integer runTimes = event.getInteger("runTimes");
        Integer previousRuns = instance.getRunTimes();
        boolean newRun = runTimes != null && previousRuns != null && runTimes > previousRuns;
        // 同一次运行的开始回调可能晚于结束回调，保留结束状态。
        if ((runTimes != null && previousRuns != null && runTimes < previousRuns)
                || (startEvent && !newRun && instance.getEndTime() != null)) {
            return;
        }
        instance.setRunTimes(runTimes);
        instance.setStartTime(startTime);
        instance.setEndTime(endTime);
        instance.setStatus(String.valueOf(WorkflowExecutionStatus.valueOf(state).getCode()));
        String processType = event.getString("processType");
        if (processType != null) {
            instance.setCommandType(String.valueOf(CommandType.valueOf(processType).getCode()));
        }
        boolean saved;
        if (newInstance) {
            saved = dppEtlTaskInstanceService.save(instance);
        } else if (startEvent && newRun && endTime == null) {
            saved = dppEtlTaskInstanceService.update(instance, Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                    .eq(DppEtlTaskInstanceDO::getId, instance.getId())
                    .set(DppEtlTaskInstanceDO::getEndTime, null));
        } else {
            saved = dppEtlTaskInstanceService.updateById(instance);
        }
        if (!saved) {
            throw new ServiceException("保存 DolphinScheduler 流程实例失败");
        }
    }

    private void saveDsNodeInstance(JSONObject event, DppEtlTaskInstanceDO taskInstance, DppEtlNodeDO node,
                                    Long nodeInstanceId, boolean startEvent, String state, Date startTime, Date endTime) {
        // DS 节点实例用自身 ID 去重，所属流程通过本地实例主键关联。
        DppEtlNodeInstanceDO nodeInstance = dppEtlNodeInstanceService.getOne(
                Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                        .eq(DppEtlNodeInstanceDO::getTaskInstanceId, taskInstance.getId())
                        .eq(DppEtlNodeInstanceDO::getDsId, nodeInstanceId)
                        .last("FOR UPDATE"));
        boolean newNodeInstance = nodeInstance == null;
        // 同一节点的结束或失败回调可能先于开始回调送达。
        if (!newNodeInstance && startEvent && nodeInstance.getEndTime() != null) {
            return;
        }
        if (newNodeInstance) {
            nodeInstance = new DppEtlNodeInstanceDO();
            nodeInstance.setId(nodeInstanceId);
            nodeInstance.setTaskType(node.getTaskType());
            nodeInstance.setNodeId(node.getId());
            nodeInstance.setNodeCode(node.getCode());
            nodeInstance.setNodeVersion(node.getVersion().intValue());
            nodeInstance.setComponentType(node.getComponentType());
            nodeInstance.setParameters(node.getParameters());
            nodeInstance.setTaskInstanceId(taskInstance.getId());
            nodeInstance.setProjectId(taskInstance.getProjectId());
            nodeInstance.setProjectCode(taskInstance.getProjectCode());
            nodeInstance.setDsId(nodeInstanceId);
            nodeInstance.setDsTaskInstanceId(taskInstance.getDsId());
            nodeInstance.setCreateBy(event.getString("owner"));
            nodeInstance.setValidFlag(true);
            nodeInstance.setDelFlag(false);
        }
        nodeInstance.setName(event.getString("taskName"));
        nodeInstance.setNodeType(event.getString("taskType"));
        nodeInstance.setTaskInstanceName(taskInstance.getName());
        nodeInstance.setStartTime(startTime);
        nodeInstance.setEndTime(endTime);
        nodeInstance.setStatus(String.valueOf(TaskExecutionStatus.valueOf(state).getCode()));
        nodeInstance.setLogPath(event.getString("logPath"));
        boolean nodeSaved = newNodeInstance ? dppEtlNodeInstanceService.save(nodeInstance)
                : dppEtlNodeInstanceService.updateById(nodeInstance);
        if (!nodeSaved) {
            throw new ServiceException("保存 DolphinScheduler 节点实例失败");
        }
    }

    private DppEtlCompileCheckRespVO buildCompileCheckResult(boolean success, String level, String message) {
        String detailContent = normalizeCompileLogMessage(message);
        String logTime = DateUtil.format(new Date(), "HH:mm:ss.SSS");
        List<String> diagnosticMessages = splitCompileDiagnosticMessages(detailContent);
        List<DppEtlTaskInstanceLogLineRespVO> logList = new ArrayList<>();

        for (int index = 0; index < diagnosticMessages.size(); index++) {
            String diagnosticMessage = diagnosticMessages.get(index);
            int lineBreakIndex = diagnosticMessage.indexOf('\n');

            DppEtlTaskInstanceLogLineRespVO logLine = new DppEtlTaskInstanceLogLineRespVO();
            logLine.setLineNo(index + 1);
            logLine.setLogTime(logTime);
            logLine.setLevel(resolveCompileLogLevel(level, diagnosticMessage));
            logLine.setStage("Java脚本编译校验");
            logLine.setContent(lineBreakIndex >= 0
                    ? diagnosticMessage.substring(0, lineBreakIndex)
                    : diagnosticMessage);
            logLine.setDetailContent(diagnosticMessage);
            logList.add(logLine);
        }

        DppEtlCompileCheckRespVO result = new DppEtlCompileCheckRespVO();
        result.setSuccess(success);
        result.setLogList(logList);
        return result;
    }

    private String resolveCompileLogLevel(String defaultLevel, String diagnosticMessage) {
        String upperMessage = StringUtils.upperCase(diagnosticMessage);
        if (upperMessage.contains("类型:[ERROR]")) {
            return "ERROR";
        }
        if (upperMessage.contains("类型:[WARNING]")
                || upperMessage.contains("类型:[MANDATORY_WARNING]")) {
            return "WARN";
        }
        if (upperMessage.contains("类型:[NOTE]")) {
            return "INFO";
        }
        return defaultLevel;
    }

    private List<String> splitCompileDiagnosticMessages(String detailContent) {
        String[] diagnostics = detailContent.split("(?=代码:\\[)");
        List<String> result = new ArrayList<>();
        for (String diagnostic : diagnostics) {
            if (StringUtils.isNotBlank(diagnostic)) {
                result.add(diagnostic.trim());
            }
        }
        if (result.isEmpty()) {
            result.add(detailContent);
        }
        return result;
    }

    private String normalizeCompileLogMessage(String message) {
        if (StringUtils.isBlank(message)) {
            return "Java脚本编译检查失败";
        }
        return message
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replace("\r\n", "\n")
                .trim();
    }

    @Override
    @Transactional
    public DppEtlTaskSaveReqVO createDBSyncTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        // 兼容先创建任务，再补充流程定义。
        String saveReqVOId = dppEtlNewNodeSaveReqVO.getId();
        boolean isUpdate = StringUtils.isNotEmpty(saveReqVOId);

        // 调度返回的流程编码直接保存到任务主表，不再维护扩展表映射。
        DsNodeGenCodeRespDTO nodeCodeResp = dsEtlNodeService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
        String nodeCode = String.valueOf(nodeCodeResp.getData().get(0));
        String nodeName = dppEtlNewNodeSaveReqVO.getName() + "-" + DateUtil.today();

        // 保留整库同步的 SEATUNNEL 参数转换，并同步请求中的节点编码供本地转换器匹配。
        List<DppEtlNodeSaveReqVO> nodeList = JSON.parseArray(dppEtlNewNodeSaveReqVO.getTaskDefinitionList(), DppEtlNodeSaveReqVO.class);
        DppEtlNodeSaveReqVO nodeSaveReqVO = nodeList.get(0);
        nodeSaveReqVO.setCode(nodeCode);
        dppEtlNewNodeSaveReqVO.setTaskDefinitionList(JSON.toJSONString(nodeList));

        DsTaskSaveReqDTO dsTaskSaveReqDTO = new DsTaskSaveReqDTO();
        dsTaskSaveReqDTO.setName(dppEtlNewNodeSaveReqVO.getName());
        dsTaskSaveReqDTO.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        dsTaskSaveReqDTO.setExecutionType(dppEtlNewNodeSaveReqVO.getExecutionType());
        dsTaskSaveReqDTO.setTaskDefinitionJson(TaskConverter.buildEtlDBSyncTaskDefinitionJson(
                nodeSaveReqVO.getComponentType(), null, nodeName, nodeCode, 0,
                JSON.parseObject(JSON.toJSONString(nodeSaveReqVO), JSONObject.class)));
        dsTaskSaveReqDTO.setTaskRelationJson(TaskConverter.buildEtlTaskRelationJson(null, nodeCode));
        dsTaskSaveReqDTO.setLocations(TaskConverter.buildEtlTaskLocationsJson(dppEtlNewNodeSaveReqVO.getLocations(), nodeCode));
        DsTaskSaveRespDTO task = dsEtlTaskService.createTask(dsTaskSaveReqDTO, dppEtlNewNodeSaveReqVO.getProjectCode());

        if (!task.getSuccess()) {
            throw new ServiceException("创建任务错误:" + task.getMsg().toString()); // 抛出任务定义创建错误的异常
        }
        ProcessDefinition data = task.getData();

        // 使用调度返回的流程信息保存任务主表。
        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = TaskConverter.convertToDppEtlTaskSaveReqVO(dppEtlNewNodeSaveReqVO, data);
        Long dppEtlTask;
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

        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(data, dppEtlNewNodeSaveReqVO, dppEtlNodeBatch, dppEtlTaskSaveReqVO);
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(dppEtlTaskNodeRelSaveReqVOS);

        List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(data, dppEtlNewNodeSaveReqVO, dppEtlNodeLogBatch, dppEtlTaskLogSaveReqVO);
        iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLogBatch(dppEtlTaskNodeRelLogSaveReqVOS);

        return dppEtlTaskSaveReqVO;
    }


    @Override
    @Transactional
    public DppEtlTaskSaveReqVO updateDBSyncTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        if (StringUtils.equals("1", dppEtlTaskDO.getStatus()) || StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
            throw new ServiceException("上线任务，不允许修改，请先下线！");
        }

        // 从任务节点关系读取现有调度节点，替代扩展表中的节点映射。
        List<DppEtlNodeRespVO> existingNodes = this.getDppEtlTaskById(dppEtlTaskDO.getId()).getTaskDefinitionList();
        if (CollectionUtils.isEmpty(existingNodes)) {
            throw new ServiceException("整库同步任务节点不存在！");
        }
        DppEtlNodeRespVO existingNode = existingNodes.get(0);
        String nodeCode = existingNode.getCode();
        String nodeName = existingNode.getName();

        // 保留整库同步的 SEATUNNEL 参数转换，并同步请求中的节点编码供本地转换器匹配。
        List<DppEtlNodeSaveReqVO> nodeList = JSON.parseArray(dppEtlNewNodeSaveReqVO.getTaskDefinitionList(), DppEtlNodeSaveReqVO.class);
        DppEtlNodeSaveReqVO nodeSaveReqVO = nodeList.get(0);
        nodeSaveReqVO.setCode(nodeCode);
        dppEtlNewNodeSaveReqVO.setTaskDefinitionList(JSON.toJSONString(nodeList));

        DsTaskSaveReqDTO dsTaskSaveReqDTO = new DsTaskSaveReqDTO();
        dsTaskSaveReqDTO.setName(dppEtlNewNodeSaveReqVO.getName());
        dsTaskSaveReqDTO.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        dsTaskSaveReqDTO.setExecutionType(dppEtlNewNodeSaveReqVO.getExecutionType());
        dsTaskSaveReqDTO.setTaskDefinitionJson(TaskConverter.buildEtlDBSyncTaskDefinitionJson(
                nodeSaveReqVO.getComponentType(), existingNode.getDsId(), nodeName, nodeCode, existingNode.getVersion().intValue(),
                JSON.parseObject(JSON.toJSONString(nodeSaveReqVO), JSONObject.class)));
        dsTaskSaveReqDTO.setTaskRelationJson(TaskConverter.buildEtlTaskRelationJson(null, nodeCode));
        dsTaskSaveReqDTO.setLocations(TaskConverter.buildEtlTaskLocationsJson(dppEtlNewNodeSaveReqVO.getLocations(), nodeCode));
        DsTaskSaveRespDTO task = dsEtlTaskService.updateTask(dsTaskSaveReqDTO, String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()), String.valueOf(dppEtlTaskDO.getCode()));

        if (!task.getSuccess()) {
            throw new ServiceException("修改任务错误:" + task.getMsg().toString()); // 抛出任务定义创建错误的异常
        }
        ProcessDefinition data = task.getData();

        // 更新响应中的流程版本可能滞后；以调度端实际引用该节点的流程版本生成所有快照。
        ProcessTaskRelation relation = data.getTaskRelationList().get(0);
        int version = dsEtlTaskService.getDatabaseSyncVersion(dppEtlTaskDO.getProjectCode(), dppEtlTaskDO.getCode(),
                relation.getPostTaskCode(), relation.getPostTaskVersion());
        data.setVersion(version);
        data.getProcessDefinitionLog().setVersion(version);
        this.releaseTaskCrontab(dppEtlNewNodeSaveReqVO);
        DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO = TaskConverter.convertToDppEtlTaskSaveReqVO(dppEtlNewNodeSaveReqVO, data);
        dppEtlTaskSaveReqVO.setId(dppEtlTaskDO.getId());
        this.updateDppEtlTask(dppEtlTaskSaveReqVO);

        // 按原任务编码替换当前节点关系和节点，历史版本通过日志表保留。
        List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList = iDppEtlTaskNodeRelService.removeOldDppEtlTaskNodeRel(dppEtlTaskDO.getCode());
        iDppEtlNodeService.removeOldDppEtlNode(TaskConverter.getPreAndPostNodeCodeList(dppEtlTaskNodeRelRespVOList));

        List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList = TaskConverter.convertToDppEtlNodeSaveReqVOList(data, dppEtlNewNodeSaveReqVO);
        List<DppEtlNodeDO> dppEtlNodeBatch = iDppEtlNodeService.createDppEtlNodeBatch(dppEtlNodeSaveReqVOList);
        List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(data, dppEtlNewNodeSaveReqVO, dppEtlNodeBatch, dppEtlTaskSaveReqVO);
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

        List<DppEtlTaskNodeRelLogSaveReqVO> dppEtlTaskNodeRelLogSaveReqVOS = TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(data, dppEtlNewNodeSaveReqVO, dppEtlNodeLogBatch, dppEtlTaskLogSaveReqVO);
        for (DppEtlTaskNodeRelLogSaveReqVO dppEtlTaskNodeRelLogSaveReqVO : dppEtlTaskNodeRelLogSaveReqVOS) {
            long existing = iDppEtlTaskNodeRelLogService.count(Wrappers.lambdaQuery(DppEtlTaskNodeRelLogDO.class)
                    .eq(DppEtlTaskNodeRelLogDO::getTaskCode, dppEtlTaskNodeRelLogSaveReqVO.getTaskCode())
                    .eq(DppEtlTaskNodeRelLogDO::getTaskVersion, version)
                    .eq(DppEtlTaskNodeRelLogDO::getPreNodeCode, dppEtlTaskNodeRelLogSaveReqVO.getPreNodeCode())
                    .eq(DppEtlTaskNodeRelLogDO::getPreNodeVersion, dppEtlTaskNodeRelLogSaveReqVO.getPreNodeVersion())
                    .eq(DppEtlTaskNodeRelLogDO::getPostNodeCode, dppEtlTaskNodeRelLogSaveReqVO.getPostNodeCode())
                    .eq(DppEtlTaskNodeRelLogDO::getPostNodeVersion, dppEtlTaskNodeRelLogSaveReqVO.getPostNodeVersion()));
            if (existing == 0) {
                iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLog(dppEtlTaskNodeRelLogSaveReqVO);
            }
        }
        return dppEtlTaskSaveReqVO;
    }

    @Override
    public PageResult<DppEtlTaskRespVO> getDBSyncTaskPage(DppEtlTaskPageReqVO dppEtlTask) {
        IPage<DppEtlTaskRespVO> mpPage = dppEtlTaskMapper.selectDBSyncTaskPage(MyBatisUtils.buildPage(dppEtlTask), dppEtlTask);
        fillTaskPageStatuses(mpPage.getRecords());
        if ("5".equals(dppEtlTask.getType())) {
            fillStartingDatabaseSyncRows(mpPage.getRecords());
        }
        return new PageResult(mpPage.getRecords(), mpPage.getTotal());
    }

    /** 仅修正列表的最近执行信息，实例状态和运行控制仍由原有回调维护。 */
    private void fillStartingDatabaseSyncRows(List<DppEtlTaskRespVO> rows) {
        Map<Long, List<DppEtlTaskRespVO>> starting = rows.stream()
                .filter(row -> "5".equals(row.getType()) && "starting".equals(row.getCurrentStatus())
                        && row.getTaskInstanceId() != null)
                .collect(Collectors.groupingBy(DppEtlTaskRespVO::getTaskInstanceId));
        if (starting.isEmpty()) {
            return;
        }
        for (DppEtlTaskInstanceDO instance : dppEtlTaskInstanceService.listByIds(starting.keySet())) {
            Pair<String, Date> display = Pair.of(instance.getStatus(), instance.getEndTime());
            if (SYNC_STARTING_STATUSES.contains(instance.getStatus())) {
                try {
                    display = databaseSyncDisplayStatuses.get(instance.getId(), () -> readDatabaseSyncDisplayStatus(instance));
                } catch (Exception e) {
                    log.warn("补查整库同步实例状态失败，instanceId={}", instance.getId(), e);
                    continue;
                }
            }
            if (SYNC_STARTING_STATUSES.contains(display.getLeft())) {
                continue;
            }
            for (DppEtlTaskRespVO row : starting.get(instance.getId())) {
                row.setLastExecuteStatus(display.getLeft());
                row.setLastExecuteEndTime(display.getRight());
                row.setDuration(null);
                fillCurrentStatusAndDuration(row);
            }
        }
    }

    private boolean isDatabaseSyncExecutionFinished(DppEtlTaskInstanceDO instance) {
        try {
            String status = readDatabaseSyncDisplayStatus(instance).getLeft();
            return StringUtils.equalsAny(status, "5", "6", "7");
        } catch (Exception e) {
            log.warn("启动前复核整库同步实例状态失败，instanceId={}", instance.getId(), e);
            return false;
        }
    }

    private Pair<String, Date> readDatabaseSyncDisplayStatus(DppEtlTaskInstanceDO instance) {
        if (StringUtils.isNotBlank(instance.getJobId())) {
            StJobInfoRespDTO job = seatunnelMonitorService.jobInfo(instance.getJobId());
            if (job != null && StringUtils.isNotBlank(job.getJobStatus())) {
                switch (job.getJobStatus().toUpperCase(Locale.ROOT)) {
                    case "RUNNING": return Pair.of("1", null);
                    case "FINISHED": return Pair.of("7", DateUtils.parseDate(job.getFinishTime()));
                    case "FAILED": return Pair.of("6", DateUtils.parseDate(job.getFinishTime()));
                    case "CANCELED": return Pair.of("5", DateUtils.parseDate(job.getFinishTime()));
                    case "SAVEPOINT_DONE": return Pair.of("3", null);
                    default: break;
                }
            }
        } else if (instance.getDsId() != null && StringUtils.isNotBlank(instance.getProjectCode())) {
            ProcessInstance process = dsEtlTaskService.getProcessInstanceById(instance.getProjectCode(), instance.getDsId());
            // 调度流程成功只表示提交成功，提交前的失败可直接展示。
            if (process != null && process.getState() == WorkflowExecutionStatus.FAILURE) {
                return Pair.of("6", process.getEndTime());
            }
        }
        return Pair.of(instance.getStatus(), instance.getEndTime());
    }

    @Override
    public DppEtlDbSyncTaskRespVO getDbSyncTask(Long id) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.getDbSyncTaskById(id);

        List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList = this.getTaskNodeRelList(BeanUtils.toBean(dppEtlTaskDO, DppEtlTaskRespVO.class));

        DppEtlDbSyncTaskRespVO bean = new DppEtlDbSyncTaskRespVO(dppEtlTaskDO);
        bean.setTaskRelationJsonFromNodeRelList(dppEtlTaskNodeRelRespVOList);
        String type = bean.getType();

        //获取调度信息
        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskCode(bean.getCode());
        dppEtlSchedulerPageReqVO.setTaskId(bean.getId());
        DppEtlSchedulerDO dppEtlSchedulerById = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);
        dppEtlSchedulerById = dppEtlSchedulerById == null ? new DppEtlSchedulerDO() : dppEtlSchedulerById;
        bean.setCrontab(dppEtlSchedulerById.getCronExpression());
        bean.setSchedulerState(dppEtlSchedulerById.getStatus());

        //获取最后一次执行的实例
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = dppEtlTaskInstanceService.getLastTaskInstanceByTaskCode(bean.getCode());
        if (dppEtlTaskInstanceDO != null) {
            bean.setLastExecuteTime(dppEtlTaskInstanceDO.getStartTime());
            bean.setLastExecuteStatus(dppEtlTaskInstanceDO.getStatus());
        }
        List<DppEtlNodeRespVO> etlNodeLogRespVOList = this.getNodeRespListByTaskNodeRelList(dppEtlTaskNodeRelRespVOList);
        if (etlNodeLogRespVOList.size() > 0) {}
        bean.setTaskDefinitionList(removeDuplicateById(etlNodeLogRespVOList, type));
        bean.createTaskConfig();
        return bean;
    }

    @Override
    public Map<String, Object> checkBatchDelete(List<Long> idList) {
        // 接口可能传入 Arrays.asList 等定长集合；在内部副本上筛选，不修改调用方集合。
        Set<Long> remainingIds = new LinkedHashSet<>(idList);
        List<Long> canDeleteIds = new ArrayList<>();
        List<String> cannotDeleteReasons = new ArrayList<>();
        int cannotDeleteCount = 0;

        for (DppEtlTaskDO taskDO : remainingIds.isEmpty() ? Collections.<DppEtlTaskDO>emptyList() : baseMapper.selectBatchIds(remainingIds)) {
            if (StringUtils.equals("1", taskDO.getStatus())) {
                cannotDeleteCount++;
                cannotDeleteReasons.add("模型[" + taskDO.getId() + "]已上线，请先下线");
            } else {
                canDeleteIds.add(taskDO.getId());
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("canDeleteCount", canDeleteIds.size());
        result.put("cannotDeleteCount", cannotDeleteCount);
        result.put("cannotDeleteReasons", cannotDeleteReasons);
        result.put("canDeleteIds", canDeleteIds);
        return result;
    }

    private DppEtlTaskSaveReqVO copyCreateProcessDefinition(DppEtlTaskUpdateQueryRespVO dppEtlTaskUpdateQueryRespVO, ProcessDefinition data) {
        return null;
    }

    /**
     * @return
     */
    @Override
    public List<Map<String, Object>> getTaskCategoryStatistics() {
        //trend=UP 上升；trend=DOWN 下降；trend=FLAT 不变；
        //prev_count 上周；diff_count 增长；curr_count现在
        List<Map<String, Object>> mapList = dppEtlTaskMapper.getTaskCategoryStatistics();
        //封装信息
        for (Map<String, Object> map : mapList) {
            int diffCount = MapUtils.getIntValue(map, "diffCount");
            int prevCount = MapUtils.getIntValue(map, "prevCount");

            BigDecimal growthRate = BigDecimal.ZERO;
            if (prevCount > 0) {
                growthRate = BigDecimal.valueOf(diffCount)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(prevCount), 2, RoundingMode.HALF_UP);
            } else if (diffCount != 0) {
                growthRate = BigDecimal.valueOf(diffCount);
            }
            map.put("growthRate", growthRate);
        }

        return mapList;
    }

    @Override
    public List<Map<String, Object>> statisticsByType() {
        List<Map<String, Object>> mapList = dppEtlTaskMapper.statisticsByType();
        return mapList;
    }

    @Override
    public Long getCountByCatCode(String catCode, List<String> listType) {
        return baseMapper.selectCount(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .in(listType.size() >0 ,DppEtlTaskDO::getType, listType)
                .likeRight(DppEtlTaskDO::getCatCode, catCode));
    }

    @Override
    public Map<String, Long> getCountByCatCodes(List<String> catCodeList, List<String> listType) {
        if (CollectionUtils.isEmpty(catCodeList) || CollectionUtils.isEmpty(listType)) {
            return Collections.emptyMap();
        }

        // 末级类目编码可以精确匹配，一次 GROUP BY 即可替代原来的逐类目 COUNT。
        QueryWrapper<DppEtlTaskDO> wrapper = Wrappers.query();
        wrapper.select("CAT_CODE", "COUNT(*) AS TASK_COUNT")
                .in("TYPE", listType)
                .in("CAT_CODE", catCodeList)
                .groupBy("CAT_CODE");

        Map<String, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : baseMapper.selectMaps(wrapper)) {
            String catCode = getMapValueIgnoreCase(row, "CAT_CODE");
            String taskCount = getMapValueIgnoreCase(row, "TASK_COUNT");
            if (StringUtils.isNotBlank(catCode) && StringUtils.isNotBlank(taskCount)) {
                countMap.put(catCode, Long.valueOf(taskCount));
            }
        }
        return countMap;
    }

    private String getMapValueIgnoreCase(Map<String, Object> row, String key) {
        if (row == null || StringUtils.isBlank(key)) {
            return null;
        }
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (key.equalsIgnoreCase(entry.getKey()) && entry.getValue() != null) {
                return String.valueOf(entry.getValue());
            }
        }
        return null;
    }

    /**
     * 数据源类型优先使用节点配置，兼容调度器数据源对象中的两种字段命名。
     */
    static String resolveLineageDatasourceType(JSONObject parameters) {
        if (parameters == null) {
            return null;
        }
        String datasourceType = parameters.getString("typaCode");
        if (StringUtils.isNotBlank(datasourceType)) {
            return datasourceType;
        }
        JSONObject datasource = parameters.getJSONObject("datasources");
        return datasource == null ? null : StringUtils.defaultIfBlank(datasource.getString("datasourceType"), datasource.getString("type"));
    }

    @Override
    public int updateCatCode(String oldCatCode, String newCatCode, List<String> listType) {
        return dppEtlTaskMapper.updateCatCode(oldCatCode, newCatCode, listType);
    }

}
