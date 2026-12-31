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

import tech.qiantong.qdata.module.att.api.resource.AttResolvedResource;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskTypeEnum;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONException;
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
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.*;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessTaskRelation;
import tech.qiantong.qdata.api.ds.api.etl.ds.Schedule;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskInstance;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlNodeService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlSchedulerService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.api.seatunnel.api.job.StJobInfoRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.monitor.IDsSeatunnelMonitorService;
import tech.qiantong.qdata.common.core.base.EtlBase;
import tech.qiantong.qdata.common.core.classLoader.ClassLoaderUtil;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.entity.SysMenu;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.CommandType;
import tech.qiantong.qdata.common.enums.Flag;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.enums.TaskExecutionStatus;
import tech.qiantong.qdata.common.enums.WorkflowExecutionStatus;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.DateUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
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
import tech.qiantong.qdata.module.dpp.service.etl.sync.RealtimeSyncConfig;
import tech.qiantong.qdata.module.dpp.service.etl.sync.RealtimeSyncPlanner;
import tech.qiantong.qdata.module.dpp.service.instance.IDppTaskInstanceStatService;
import tech.qiantong.qdata.module.dpp.config.PythonEnvironmentConfig;
import tech.qiantong.qdata.module.dpp.utils.PythonScheduleParams;
import tech.qiantong.qdata.module.dpp.utils.ds.DppShellProperties;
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
    // 保持数字前缀，旧节点仍可以按启动前的实例 ID 解析。
    private static final String EDIT_MARKER = Long.MAX_VALUE + ":edit-";
    private static final String PENDING_SYNC_STARTS = "dpp:task:pending-realtime-starts";
    private int pendingStartCursor;
    private static final List<String> ACTIVE_SYNC_STATUSES = Arrays.asList("0", "1", "2", "3", "4", "12", "14", "15", "17");

    @Resource
    private DppTaskResources taskResources;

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
    @Resource
    private RealtimeSyncPlanner realtimePlanner;
    @Resource
    private TransactionTemplate transactionTemplate;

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

    private void checkSyncTaskQuery(DppEtlTaskPageReqVO query) {
        query.setType(StringUtils.trim(query.getType()));
        query.setProcessType(StringUtils.trim(query.getProcessType()));
        if ("5".equals(query.getType())) {
            query.setProjectId(realtimePlanner.checkQueryProject(query.getProjectId(), query.getProjectCode()));
        }
    }

    @Override
    public List<DppEtlTaskRespVO> getReleasedTaskList(DppEtlTaskPageReqVO dppEtlTask) {
        checkSyncTaskQuery(dppEtlTask);
        List<DppEtlTaskDO> list = list(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getType, dppEtlTask.getType())
                .eq(DppEtlTaskDO::getStatus, "1")
                .ne(dppEtlTask.getId() != null, DppEtlTaskDO::getId, dppEtlTask.getId())
                .eq(dppEtlTask.getProjectId() != null, DppEtlTaskDO::getProjectId, dppEtlTask.getProjectId())
                .eq(StringUtils.isNotBlank(dppEtlTask.getProjectCode()), DppEtlTaskDO::getProjectCode, dppEtlTask.getProjectCode()));
        List<DppEtlTaskRespVO> rows = BeanUtils.toBean(list, DppEtlTaskRespVO.class);
        rows = filterSyncTasks(rows, dppEtlTask.getProcessType());
        restrictSyncTaskConfigs(rows, dppEtlTask.getProjectId());
        return rows;
    }

    @Override
    public PageResult<DppEtlTaskRespVO> getDppEtlTaskPageList(DppEtlTaskPageReqVO dppEtlTask) {
        checkSyncTaskQuery(dppEtlTask);
        IPage<DppEtlTaskRespVO> mpPage = dppEtlTaskMapper.getDppEtlTaskPage(MyBatisUtils.buildPage(dppEtlTask), dppEtlTask);//BeanUtils.toBean(dppEtlTaskDOPageResult, DppEtlTaskRespVO.class);
        restrictSyncTaskConfigs(mpPage.getRecords(), dppEtlTask.getProjectId());
        fillTaskPageStatuses(mpPage.getRecords());
        return new PageResult(mpPage.getRecords(), mpPage.getTotal());
    }

    @Override
    public DppEtlTaskStatisticsRespVO getStatistics(Long projectId, String projectCode, String taskType, String processType) {
        taskType = StringUtils.trim(taskType);
        if ("5".equals(taskType)) {
            realtimePlanner.checkProject(projectId, projectCode);
        }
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
        String pending = guardStart ? getPendingSyncStart(vo.getProjectCode(), vo.getId(), vo.getTaskInstanceId()) : null;
        if (pending != null && !isEditMarker(pending) && isStartAccepted(vo.getType(), pending)) {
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
        } else if ("5".equals(vo.getType()) && "2".equals(status)) {
            vo.setCurrentStatus("pausing");
            vo.setCurrentStatusName("暂停中");
        } else if ("5".equals(vo.getType()) && "4".equals(status)) {
            vo.setCurrentStatus("stopping");
            vo.setCurrentStatusName("停止中");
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

    // 整库同步的防重标记在校验前写入，只有调度器确认受理后才展示启动中。
    private boolean isStartAccepted(String type, String marker) {
        return !"5".equals(type) || redisService.get("dpp:task:accepted:" + marker) != null;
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
        return pendingSyncStart(key, marker, latestInstanceId);
    }

    private boolean isEditMarker(String marker) {
        return StringUtils.startsWithAny(marker, EDIT_MARKER, "edit:");
    }

    private String pendingSyncStart(String key, String marker, Long latestInstanceId) {
        if (marker != null && !isEditMarker(marker) && latestInstanceId != null
                && latestInstanceId > Long.parseLong(marker.substring(0, marker.indexOf(':')))) {
            // 若此时已有新的启动标记，不可将它当作已清理。
            return redisService.deleteIfValue(key, marker) ? null : redisService.get(key);
        }
        return marker;
    }

    /** 仅为整库实时的并发复核读取最新提交，沿用其他任务原有的事务隔离级别。 */
    private boolean checkCurrentSyncTask(DppEtlTaskDO task) {
        TransactionTemplate currentRead = new TransactionTemplate(transactionTemplate.getTransactionManager());
        currentRead.setPropagationBehavior(Propagation.NOT_SUPPORTED.value());
        return Boolean.TRUE.equals(currentRead.execute(status -> {
            checkCurrentDefinition(task);
            return hasActiveSyncInstance(task);
        }));
    }

    private void checkCurrentDefinition(DppEtlTaskDO task) {
        DppEtlTaskDO current = dppEtlTaskMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getId, task.getId()));
        if (current == null || !Objects.equals(current.getVersion(), task.getVersion())
                || !Objects.equals(current.getStatus(), task.getStatus()) || !Objects.equals(current.getDsId(), task.getDsId())
                || !Objects.equals(current.getProjectId(), task.getProjectId()) || !Objects.equals(current.getCode(), task.getCode())
                || !Objects.equals(current.getProjectCode(), task.getProjectCode()) || !Objects.equals(current.getType(), task.getType())
                || !Objects.equals(current.getDraftJson(), task.getDraftJson()) || !Objects.equals(current.getUpdateTime(), task.getUpdateTime())) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
    }

    private boolean hasPendingSyncOperation(DppEtlTaskDO task) {
        String marker = redisService.get(syncStartKey(task.getProjectCode(), task.getId()));
        if (marker == null || isEditMarker(marker)) {
            return marker != null;
        }
        DppEtlTaskInstanceDO latest = latestSyncInstance(task.getCode());
        return latest == null || pendingSyncStart(syncStartKey(task.getProjectCode(), task.getId()), marker, latest.getId()) != null;
    }

    private boolean hasActiveSyncInstance(DppEtlTaskDO task) {
        // 调度已受理但首条回调尚未落库时，即使五分钟启动标记到期也不能再提交或修改定义。
        return redisService.hashGetAll(PENDING_SYNC_STARTS).containsValue(task.getId().toString())
                || dppEtlTaskInstanceService.count(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getProjectId, task.getProjectId())
                .eq(DppEtlTaskInstanceDO::getTaskId, task.getId())
                .eq(DppEtlTaskInstanceDO::getDelFlag, false)
                .in(DppEtlTaskInstanceDO::getStatus, ACTIVE_SYNC_STATUSES)) > 0;
    }

    /** 与启动共用同一任务的互斥标记，提交或回滚后才允许其他请求读新版本。不持有数据库行锁调用调度器。 */
    private String guardSyncChange(DppEtlTaskDO task) {
        String key = syncStartKey(task.getProjectCode(), task.getId());
        String token = EDIT_MARKER + UUID.randomUUID();
        if (hasPendingSyncOperation(task) || !redisService.setIfAbsent(key, token, 300)) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void beforeCommit(boolean readOnly) {
                renewSyncOperation(key, token);
            }

            @Override
            public void afterCompletion(int status) {
                redisService.deleteIfValue(key, token);
            }
        });
        if (checkCurrentSyncTask(task)) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        return token;
    }

    private void renewSyncOperation(String key, String token) {
        if (!redisService.expireIfValue(key, token, 300)) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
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
        return updateDppEtlTask(updateReqVO, null);
    }

    private int updateDppEtlTask(DppEtlTaskSaveReqVO updateReqVO, DppEtlTaskDO expected) {
        // 实时暂存只传变更字段，不带任务类型。类目 ID 始终按本次提交的类目编码解析。
        if (StringUtils.isNotEmpty(updateReqVO.getCatCode())) {
            updateReqVO.setCatId(attCatService.getCatIdByTableNameAndCatCode("ATT_TASK_CAT", updateReqVO.getCatCode()));
        }
        DppEtlTaskDO updateObj = BeanUtils.toBean(updateReqVO, DppEtlTaskDO.class);
        if (expected == null) {
            return dppEtlTaskMapper.updateById(updateObj);
        }
        // 远端调用期间任务可能已被其他请求修改。首次保存也要匹配尚未分配版本的原草稿。
        int rows = dppEtlTaskMapper.update(updateObj, Wrappers.lambdaUpdate(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getId, expected.getId())
                .eq(DppEtlTaskDO::getProjectId, expected.getProjectId())
                .eq(DppEtlTaskDO::getStatus, expected.getStatus())
                .eq(expected.getVersion() != null, DppEtlTaskDO::getVersion, expected.getVersion())
                .isNull(expected.getVersion() == null, DppEtlTaskDO::getVersion)
                .eq(expected.getDsId() != null, DppEtlTaskDO::getDsId, expected.getDsId())
                .isNull(expected.getDsId() == null, DppEtlTaskDO::getDsId)
                .eq(expected.getUpdateTime() != null, DppEtlTaskDO::getUpdateTime, expected.getUpdateTime()));
        if (rows != 1) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        return rows;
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
        if (checkSyncTaskAccess(task, "edit")) {
            guardSyncChange(task);
        }
        checkShellProjectAccess(task);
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
            dppEtlTaskDO = lockShellTask(dppEtlTaskDO);
            //1: Offline task 2: Real-time task 3: Data development task 4: Job task 5：整库同步
            String type = dppEtlTaskDO.getType();
            checkPythonAccess(dppEtlTaskDO);
            if (checkSyncTaskAccess(dppEtlTaskDO, "remove")) {
                guardSyncChange(dppEtlTaskDO);
            }
            int i = dppEtlTaskMapper.checkTaskIdInSubTasks(id);
            if (i > 0) {
                throw new ServiceException("该任务已被作业引用，请解除引用后删除！");
            }

            if (StringUtils.equals("1", dppEtlTaskDO.getStatus())) {
                throw new ServiceException("上线任务，不允删除，请先下线！");
            }
            if (dppEtlTaskDO.getDsId() != null && dppEtlTaskDO.getDsId() > 0) {
                dsEtlTaskService.deleteTask(dppEtlTaskDO.getProjectCode(), dppEtlTaskDO.getCode());
                sum += dppEtlTaskMapper.deleteById(id);
            } else {
                sum += dppEtlTaskMapper.deleteById(id);
            }
            if (DppTaskTypeEnum.DATA_DEVELOPMENT.getValue().equals(type)) {
                taskResources.delete(id);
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
        DsNodeGenCodeRespDTO result = dsEtlNodeService.genCode(dppEtlNewNodeSaveReqVO.getProjectCode());
        Long code = result == null || CollectionUtils.isEmpty(result.getData()) ? null : result.getData().get(0);
        if (code == null || code <= 0 || Boolean.FALSE.equals(result.getSuccess())) {
            throw new ServiceException("dpp.task.nodeCode", "无法获取调度节点编码");
        }
        return code;
    }


    @Override
    public Map<String, Object> updateReleaseJobTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.selectById(dppEtlNewNodeSaveReqVO.getId());
        dppEtlTaskDO = lockShellTask(dppEtlTaskDO);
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
        if (checkSyncTaskAccess(dppEtlTaskDO, "edit")) {
            guardSyncChange(dppEtlTaskDO);
        }
        if ("5".equals(dppEtlTaskDO.getType()) && isRealtimeTask(dppEtlTaskDO)
                && (!StringUtils.equalsAny(dppEtlNewNodeSaveReqVO.getReleaseState(), "0", "1")
                || !StringUtils.equalsAny(dppEtlTaskDO.getStatus(), "0", "1") || dppEtlTaskDO.getDsId() == null
                || dppEtlTaskDO.getDsId() <= 0 || StringUtils.isBlank(dppEtlTaskDO.getCode()))) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        if ("1".equals(dppEtlNewNodeSaveReqVO.getReleaseState())) {
            validateTaskResources(dppEtlTaskDO, new HashSet<>());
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
            checkWorkflowChildren(dppEtlTaskDO);
        }

        if (dppEtlSchedulerById != null && StringUtils.equals("1", dppEtlSchedulerById.getStatus())
                && StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            throw new ServiceException("调度上线中，请先下线调度！");
        }

        if (StringUtils.equalsAny(type, "1", "7") && dppEtlSchedulerById != null) {
            dppEtlTaskDO.setCode(StringUtils.defaultIfBlank(dppEtlSchedulerById.getTaskCode(), dppEtlTaskDO.getCode()));
        }

        // Offline operation
        if (StringUtils.equals("0", dppEtlNewNodeSaveReqVO.getReleaseState())) {
            DsStatusRespDTO dsStatusRespDTO = dsEtlTaskService.releaseTask("OFFLINE", String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            if (dsStatusRespDTO == null || !Boolean.TRUE.equals(dsStatusRespDTO.getSuccess())) {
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
        String responseMsg = dsStatusRespDTO == null ? "" : StringUtils.defaultString(dsStatusRespDTO.getMsg());
        if (responseMsg.contains("SubWorkflowDefinition") && responseMsg.contains("is not online")) {
            throw new RuntimeException("存在未上线的子工作流，请先将所有子工作流上线");
        }
        if (dsStatusRespDTO == null || !Boolean.TRUE.equals(dsStatusRespDTO.getSuccess())) {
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
        dppEtlTaskDO = lockShellTask(dppEtlTaskDO);
        // 实时整库仅手动启动。允许下线已有调度，避免历史调度无法解除。
        boolean realtime = checkSyncTaskAccess(dppEtlTaskDO, "scheduler");
        if (realtime && !"0".equals(dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        if ("1".equals(dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            validateTaskResources(dppEtlTaskDO, new HashSet<>());
        }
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
        } else if (dppEtlSchedulerById == null) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        // If task status has not changed, return directly
        if (StringUtils.equals(dppEtlSchedulerById.getStatus(), dppEtlNewNodeSaveReqVO.getSchedulerState())) {
            return new HashMap<>();
        }

        if (!realtime) {
            checkSyncScheduleEditable(dppEtlTaskDO);
        }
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
            checkWorkflowChildren(dppEtlTaskDO);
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
        if (DppShellTaskService.isShellTask(dppEtlTaskDO)) {
            dppEtlSchedulerSaveReqVO.setFailureStrategy(dppEtlSchedulerById.getFailureStrategy());
        }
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

    /** 发布和执行已有作业时，以保存的节点为准，不信任请求中的子任务类型和状态。 */
    private void checkWorkflowChildren(DppEtlTaskDO task) {
        List<DppEtlTaskNodeRelRespVO> relations = getTaskNodeRelList(BeanUtils.toBean(task, DppEtlTaskRespVO.class));
        List<Map<String, Object>> parameters = getNodeRespListByTaskNodeRelList(relations).stream()
                .map(node -> JSONUtils.convertTaskDefinitionJsonMap(node.getParameters()))
                .collect(Collectors.toList());
        checkWorkflowChildren(parameters, true);
    }

    private void checkWorkflowDefinition(String definition) {
        if (StringUtils.isBlank(definition)) {
            return;
        }
        List<Map<String, Object>> parameters = new ArrayList<>();
        for (JSONObject node : JSON.parseArray(definition, JSONObject.class)) {
            if ("SUB_PROCESS".equals(node.getString("taskType"))
                    || TaskComponentTypeEnum.SUB_PROCESS.getCode().equals(node.getString("componentType"))) {
                parameters.add(node.getJSONObject("taskParams"));
            }
        }
        checkWorkflowChildren(parameters, false);
    }

    /** 页面使用平台 ID，DS 使用流程编码。两者均须检查，兼容只有编码的历史定义和调度扩展编码。 */
    private void checkWorkflowChildren(List<Map<String, Object>> parameters, boolean online) {
        Set<Long> ids = new HashSet<>();
        Set<String> codes = new HashSet<>();
        for (Map<String, Object> params : parameters) {
            long id = MapUtils.getLongValue(params, "subTaskId");
            long code = JSONUtils.convertToLong(MapUtils.getString(params, "processDefinitionCode"));
            if (id > 0) {
                ids.add(id);
            }
            if (code > 0) {
                codes.add(String.valueOf(code));
            }
        }
        if (ids.isEmpty() && codes.isEmpty()) {
            return;
        }
        List<DppEtlTaskDO> children = dppEtlTaskMapper.selectList(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .select(DppEtlTaskDO::getId, DppEtlTaskDO::getType, DppEtlTaskDO::getStatus)
                .in(!ids.isEmpty(), DppEtlTaskDO::getId, ids)
                .or(!ids.isEmpty() && !codes.isEmpty())
                .in(!codes.isEmpty(), DppEtlTaskDO::getCode, codes));
        List<Long> syncIds = children.stream().filter(child -> "5".equals(child.getType()))
                .map(DppEtlTaskDO::getId).collect(Collectors.toList());
        if (!syncIds.isEmpty() && !dppEtlTaskMapper.selectStreamingSyncTaskIds(syncIds).isEmpty()) {
            throw new ServiceException("dpp.sync.workflow", "整库实时任务不能作为离线作业的子任务");
        }
        for (DppEtlTaskDO child : children) {
            if (online && ids.remove(child.getId()) && StringUtils.equalsAny(child.getStatus(), "0", "-2")) {
                throw new ServiceException("存在未上线的子工作流，请先将所有子工作流上线");
            }
        }
        if (online && !ids.isEmpty()) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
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
    @Resource
    private DppShellProperties shellProperties;

    private String shellSchedule(DppEtlSchedulerDO schedule) {
        java.time.ZoneId zone = java.time.ZoneId.of(schedule.getTimezoneId());
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                .ofPattern("uuuu-MM-dd HH:mm:ss").withZone(zone);
        return JSONObject.of("startTime", formatter.format(schedule.getStartTime().toInstant()),
                "endTime", formatter.format(schedule.getEndTime().toInstant()),
                "crontab", schedule.getCronExpression(), "timezoneId", schedule.getTimezoneId()).toJSONString();
    }

    private DsSchedulerSaveReqDTO schedulerRequest(DppEtlSchedulerDO schedule, DppEtlTaskDO task) {
        DsSchedulerSaveReqDTO request = TaskConverter.createSchedulerRequest(schedule.getCronExpression(), task.getCode());
        if (DppShellTaskService.isShellTask(task)) {
            request.setSchedule(shellSchedule(schedule));
            request.setWorkerGroup(shellProperties.getWorkerGroup());
            request.setFailureStrategy("0".equals(schedule.getFailureStrategy()) ? "END" : "CONTINUE");
        }
        return request;
    }

    private DsSchedulerUpdateReqDTO schedulerUpdateRequest(Long id, DppEtlSchedulerDO schedule, DppEtlTaskDO task) {
        DsSchedulerUpdateReqDTO request = TaskConverter.createSchedulerUpdateRequest(id, schedule.getCronExpression(), task.getCode());
        if (DppShellTaskService.isShellTask(task)) {
            request.setSchedule(shellSchedule(schedule));
            request.setWorkerGroup(shellProperties.getWorkerGroup());
            request.setFailureStrategy("0".equals(schedule.getFailureStrategy()) ? "END" : "CONTINUE");
        }
        return request;
    }

    private DsSchedulerRespDTO createOrUpdateScheduler(DppEtlSchedulerDO dppEtlSchedulerById, DppEtlTaskDO dppEtlTaskDO) {
        DsSchedulerSaveReqDTO dsSchedulerSaveReqDTO = schedulerRequest(dppEtlSchedulerById, dppEtlTaskDO);
        DsSchedulerRespDTO dsSchedulerRespDTO = iDsEtlSchedulerService.saveScheduler(dsSchedulerSaveReqDTO, String.valueOf(dppEtlTaskDO.getProjectCode()));
        if (!hasScheduler(dsSchedulerRespDTO)) {
            DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            if (!hasScheduler(byTaskCode)) {
                throw new ServiceException("创建调度器，失败！");
            }
            Schedule data = byTaskCode.getData();
            DsSchedulerUpdateReqDTO schedulerUpdateRequest = schedulerUpdateRequest(data.getId(), dppEtlSchedulerById, dppEtlTaskDO);
            dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(schedulerUpdateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
            if (!hasScheduler(dsSchedulerRespDTO)) {
                throw new ServiceException("更新调度器，失败！");
            }
        }
        return dsSchedulerRespDTO;
    }

    // Update existing scheduler
    private DsSchedulerRespDTO updateExistingScheduler(DppEtlSchedulerDO dppEtlSchedulerById, DppEtlTaskDO dppEtlTaskDO) {
        DsSchedulerUpdateReqDTO schedulerUpdateRequest = schedulerUpdateRequest(dppEtlSchedulerById.getDsId(), dppEtlSchedulerById, dppEtlTaskDO);
        DsSchedulerRespDTO dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(schedulerUpdateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
        if (!hasScheduler(dsSchedulerRespDTO)) {
            DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(String.valueOf(dppEtlTaskDO.getProjectCode()), dppEtlTaskDO.getCode());
            // 仅 DS 明确返回流程没有调度时才重建，查询失败不能当作不存在。
            if (byTaskCode != null && Objects.equals(byTaskCode.getCode(), SCHEDULE_BY_CODE_NOT_EXISTS)) {
                DsSchedulerSaveReqDTO dsSchedulerSaveReqDTO = schedulerRequest(dppEtlSchedulerById, dppEtlTaskDO);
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
            DsSchedulerUpdateReqDTO updateRequest = schedulerUpdateRequest(data.getId(), dppEtlSchedulerById, dppEtlTaskDO);
            dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(updateRequest, String.valueOf(dppEtlTaskDO.getProjectCode()));
            if (!hasScheduler(dsSchedulerRespDTO)) {
                throw new ServiceException("修改调度器，失败！");
            }
        }
        return dsSchedulerRespDTO;
    }


    @Override
    public DppEtlTaskRespVO getDppEtlTaskById(Long id) {
        DppEtlTaskDO task = dppEtlTaskMapper.selectById(id);
        checkSyncTaskDetail(task);
        return buildTaskDetail(task);
    }

    private DppEtlTaskRespVO buildTaskDetail(DppEtlTaskDO dppEtlTaskDO) {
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
    public DppEtlTaskSaveReqVO createProcessDefinition(DppEtlNewNodeSaveReqVO request) {
        DppEtlTaskDO draft = StringUtils.isBlank(request.getId()) ? null : getTaskForDefinitionSave(request);
        if (checkSyncDefinition(request, draft, true)) {
            throw new ServiceException("dpp.sync.entry", "整库实时任务请通过整库同步接口保存");
        }
        if (draft != null && StringUtils.equalsAny(draft.getStatus(), "1", "-3")) {
            throw new ServiceException("上线任务，不允许修改，请先下线！");
        }
        if ("4".equals(request.getType()) || (draft != null && "4".equals(draft.getType()))) {
            checkWorkflowDefinition(request.getTaskDefinitionList());
        }
        PythonEnvironmentConfig.RuntimeSettings settings = checkPythonSave(request, draft);
        DppEtlSchedulerDO pythonSchedule = null;
        if (draft != null && settings != null) {
            if (!"-1".equals(draft.getStatus())) {
                throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
            }
            pythonSchedule = scheduleForSave(request, draft, true);
        }
        checkPythonReferences(request);
        checkShellDefinitionAccess(request);
        Map<String, List<AttResolvedResource>> pinned = taskResources.resolve(request, draft);
        DsTaskSaveRespDTO result = dsEtlTaskService.createTask(TaskConverter.buildDsTaskSaveReq(request, pinned, false, settings, null),
                request.getProjectCode());
        if (!result.getSuccess()) {
            throw new ServiceException("创建任务错误:" + result.getMsg().toString());
        }
        ProcessDefinition data = result.getData();
        registerDefinitionRollback(request.getProjectCode(), data);
        DppEtlTaskSaveReqVO task = TaskConverter.convertToDppEtlTaskSaveReqVO(request, data);
        saveNewLocalDefinition(request, data, task, null, settings != null, pythonSchedule);
        taskResources.save(task.getId(), request, pinned);
        if (settings != null) {
            pythonVersions.record(null, pythonSnapshot(dppEtlTaskMapper.selectById(task.getId())), false);
        }
        return task;
    }

    /** 仅清理本次已确认创建的定义，覆盖本地写入和提交前校验失败。事务结果未知时保留远端定义。 */
    private void registerDefinitionRollback(Long projectCode, ProcessDefinition data) {
        String logCode = data == null || data.getProcessDefinitionLog() == null ? null : data.getProcessDefinitionLog().getCode();
        if (data == null || projectCode == null || !projectCode.toString().equals(data.getProjectCode())
                || JSONUtils.convertToLong(data.getCode()) <= 0
                || (StringUtils.isNotBlank(logCode) && !logCode.equals(data.getCode()))) {
            throw new ServiceException("dpp.task.definition", "无法确认新建的调度流程定义，请核对调度端状态");
        }
        String code = data.getCode();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_ROLLED_BACK) {
                    return;
                }
                try {
                    DsStatusRespDTO response = dsEtlTaskService.deleteTask(projectCode.toString(), code);
                    if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
                        log.error("本地事务回滚，清理调度流程定义失败，项目编码={}，流程编码={}", projectCode, code);
                    }
                } catch (RuntimeException e) {
                    log.error("本地事务回滚，清理调度流程定义失败，项目编码={}，流程编码={}，异常类型={}",
                            projectCode, code, e.getClass().getSimpleName());
                }
            }
        });
    }

    /** 首次保存调度定义，兼容先创建任务草稿再配置节点。实时草稿按预检前的版本更新。 */
    private void saveNewLocalDefinition(DppEtlNewNodeSaveReqVO request, ProcessDefinition data,
                                        DppEtlTaskSaveReqVO task, DppEtlTaskDO expected,
                                        boolean python, DppEtlSchedulerDO pythonSchedule) {
        boolean hasDraft = StringUtils.isNotBlank(request.getId());
        if (hasDraft) {
            task.setId(JSONUtils.convertToLong(request.getId()));
            updateDppEtlTask(task, expected);
        } else {
            task.setId(createDppEtlTask(task));
        }

        DppEtlSchedulerSaveReqVO scheduler = TaskConverter.convertToDppEtlSchedulerSaveReqVO(
                task.getId(), task.getCode(), request);
        if (hasDraft && (!python || pythonSchedule != null)) {
            DppEtlSchedulerDO current = python ? pythonSchedule : getDppEtlScheduler(task.getCode(), task.getId());
            scheduler.setId(current.getId());
            iDppEtlSchedulerService.updateDppEtlScheduler(scheduler);
        } else {
            iDppEtlSchedulerService.createDppEtlScheduler(scheduler);
        }

        DppEtlTaskLogSaveReqVO taskLog = TaskConverter.fromDppEtlTaskLogSaveReqVO(request, data);
        taskLog.setId(iDppEtlTaskLogService.createDppEtlTaskLog(taskLog));
        List<DppEtlNodeDO> nodes = iDppEtlNodeService.createDppEtlNodeBatch(
                TaskConverter.convertToDppEtlNodeSaveReqVOList(data, request));
        List<DppEtlNodeLogDO> nodeLogs = iDppEtlNodeLogService.createDppEtlNodeLogBatch(
                TaskConverter.convertToDppEtlNodeLogSaveReqVOList(data, request));
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(
                TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(data, request, nodes, task));
        iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLogBatch(
                TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(data, request, nodeLogs, taskLog));
    }

    @Override
    public DppEtlTaskSaveReqVO updateProcessDefinition(DppEtlNewNodeSaveReqVO request) {
        DppEtlTaskDO existing = getTaskForDefinitionSave(request);
        if (checkSyncDefinition(request, existing, false)) {
            throw new ServiceException("dpp.sync.entry", "整库实时任务请通过整库同步接口保存");
        }
        if (StringUtils.equalsAny(existing.getStatus(), "1", "-3")) {
            throw new ServiceException("上线任务，不允许修改，请先下线！");
        }

        if ("4".equals(existing.getType())) {
            checkWorkflowDefinition(request.getTaskDefinitionList());
        }
        checkShellDefinitionAccess(request);
        PythonEnvironmentConfig.RuntimeSettings settings = checkPythonSave(request, existing);
        DppEtlSchedulerDO pythonSchedule = null;
        if (settings != null) {
            pythonSchedule = scheduleForSave(request, existing, true);
            if (pythonSchedule != null && "1".equals(pythonSchedule.getStatus())) {
                throw new ServiceException("调度上线中，不允许改，请先下线！");
            }
        }
        checkPythonReferences(request);
        DppEtlPythonVersionDO previous = settings == null ? null : previousPythonVersion(existing);
        Map<String, List<AttResolvedResource>> pinned = taskResources.resolve(request, existing);
        DsTaskSaveRespDTO result = dsEtlTaskService.updateTask(TaskConverter.buildDsTaskSaveReq(request, pinned, false, settings, null),
                String.valueOf(request.getProjectCode()), String.valueOf(existing.getCode()));
        if (!result.getSuccess()) {
            throw new ServiceException("修改任务错误:" + result.getMsg().toString());
        }
        ProcessDefinition data = result.getData();
        if (settings != null) {
            TaskConverter.alignPythonVersion(data);
            saveTaskCrontab(request, existing, pythonSchedule, false);
        } else {
            releaseTaskCrontab(request);
        }
        DppEtlTaskSaveReqVO task = TaskConverter.convertToDppEtlTaskSaveReqVO(request, data);
        task.setId(existing.getId());
        updateDppEtlTask(task);
        taskResources.save(task.getId(), request, pinned);

        replaceTaskNodes(existing.getCode(), request, data, task);
        if (settings != null) {
            pythonVersions.record(previous, pythonSnapshot(dppEtlTaskMapper.selectById(existing.getId())), false);
        }
        return task;
    }

    /** 替换当前节点和关系，保留历史版本。 */
    private void replaceTaskNodes(String taskCode, DppEtlNewNodeSaveReqVO request,
                                  ProcessDefinition data, DppEtlTaskSaveReqVO task) {
        List<DppEtlTaskNodeRelRespVO> oldRelations = iDppEtlTaskNodeRelService.removeOldDppEtlTaskNodeRel(taskCode);
        iDppEtlNodeService.removeOldDppEtlNode(TaskConverter.getPreAndPostNodeCodeList(oldRelations));
        List<DppEtlNodeDO> nodes = iDppEtlNodeService.createDppEtlNodeBatch(
                TaskConverter.convertToDppEtlNodeSaveReqVOList(data, request));
        iDppEtlTaskNodeRelService.createDppEtlTaskNodeRelBatch(
                TaskConverter.convertToDppEtlTaskNodeRelSaveReqVOList(data, request, nodes, task));

        DppEtlTaskLogSaveReqVO taskLog = TaskConverter.fromDppEtlTaskLogSaveReqVO(request, data);
        DppEtlTaskLogRespVO existingLog = getDppEtlTaskLogByRequest(taskLog);
        if (existingLog == null) {
            taskLog.setId(iDppEtlTaskLogService.createDppEtlTaskLog(taskLog));
        } else {
            taskLog.setId(existingLog.getId());
            iDppEtlTaskLogService.updateDppEtlTaskLog(taskLog);
        }

        List<DppEtlNodeLogDO> nodeLogs = new ArrayList<>();
        for (DppEtlNodeLogSaveReqVO node : TaskConverter.convertToDppEtlNodeLogSaveReqVOList(data, request)) {
            DppEtlNodeLogDO nodeLog = getDppEtlNodeLogByCodeAndVersion(node);
            if (nodeLog == null) {
                nodeLog = iDppEtlNodeLogService.createDppEtlNodeLogNew(node);
            }
            nodeLogs.add(nodeLog);
        }

        // 同一流程版本内，关系日志按前后节点的编码和版本判重，不能只保留第一条关系。
        Set<DppEtlTaskNodeRelLogDO> saved = new HashSet<>(iDppEtlTaskNodeRelLogService.list(
                Wrappers.lambdaQuery(DppEtlTaskNodeRelLogDO.class)
                        .select(DppEtlTaskNodeRelLogDO::getPreNodeCode, DppEtlTaskNodeRelLogDO::getPreNodeVersion,
                                DppEtlTaskNodeRelLogDO::getPostNodeCode, DppEtlTaskNodeRelLogDO::getPostNodeVersion)
                        .eq(DppEtlTaskNodeRelLogDO::getTaskCode, data.getCode())
                        .eq(DppEtlTaskNodeRelLogDO::getTaskVersion, data.getVersion())));
        for (DppEtlTaskNodeRelLogSaveReqVO relation : TaskConverter.convertToDppEtlTaskNodeRelLogSaveReqVOList(
                data, request, nodeLogs, taskLog)) {
            if (saved.add(BeanUtils.toBean(relation, DppEtlTaskNodeRelLogDO.class))) {
                iDppEtlTaskNodeRelLogService.createDppEtlTaskNodeRelLog(relation);
            }
        }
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
        checkShellProjectAccess(task);
        if (checkSyncTaskAccess(task, "edit")) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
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

    private Map<String, Object> releaseTaskCrontab(DppEtlNewNodeSaveReqVO req, DppEtlTaskDO task) {
        return saveTaskCrontab(req, task, scheduleForSave(req, task, false), false);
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
        DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO = new DppEtlSchedulerSaveReqVO();
        String cron = dppEtlNewNodeSaveReqVO.getCrontab();
        dppEtlSchedulerSaveReqVO.setCronExpression(cron);
        Long schedulerId = dppEtlSchedulerById.getDsId();
        if (schedulerId != null && schedulerId > 0) {
            dppEtlSchedulerById.setCronExpression(cron);
            String projectCode = dppEtlTaskDO.getProjectCode();
            DsSchedulerRespDTO dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(
                    schedulerUpdateRequest(schedulerId, dppEtlSchedulerById, dppEtlTaskDO), projectCode);
            if (dsSchedulerRespDTO == null || !Boolean.TRUE.equals(dsSchedulerRespDTO.getSuccess())) {
                DsSchedulerRespDTO byTaskCode = iDsEtlSchedulerService.getByTaskCode(projectCode, dppEtlTaskDO.getCode());
                if (hasScheduler(byTaskCode)) {
                    dsSchedulerRespDTO = iDsEtlSchedulerService.updateScheduler(
                            schedulerUpdateRequest(byTaskCode.getData().getId(), dppEtlSchedulerById, dppEtlTaskDO), projectCode);
                }
            }
            if (!hasScheduler(dsSchedulerRespDTO)) {
                throw new ServiceException("dpp.shell.scheduleUpdateFailed", "Could not update the schedule.");
            }
            dppEtlSchedulerSaveReqVO = TaskConverter.convertToDppEtlSchedulerSaveReqVO(dsSchedulerRespDTO, dppEtlTaskDO);
            if (DppShellTaskService.isShellTask(dppEtlTaskDO)) {
                dppEtlSchedulerSaveReqVO.setFailureStrategy(dppEtlSchedulerById.getFailureStrategy());
            }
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
        checkSyncTaskDetail(dppEtlTaskDO);
        checkShellProjectAccess(dppEtlTaskDO);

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
        boolean realtime = "5".equals(dppEtlTaskDO.getType()) && isRealtimeTask(dppEtlTaskDO);
        if (realtime) {
            realtimePlanner.checkProject(dppEtlTaskDO.getProjectId(), dppEtlTaskDO.getProjectCode());
            if ((!SecurityUtils.hasPermi("dpp:realTimeDbSync:once")
                    && !SecurityUtils.hasPermi("dppSynchronizeTask:instance:actions"))
                    || !"1".equals(dppEtlTaskDO.getStatus()) || dppEtlTaskDO.getDsId() == null
                    || dppEtlTaskDO.getDsId() <= 0 || StringUtils.isBlank(dppEtlTaskDO.getCode())) {
                throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
            }
        } else if ("5".equals(dppEtlTaskDO.getType())) {
            realtimePlanner.checkQueryProject(dppEtlTaskDO.getProjectId(), dppEtlTaskDO.getProjectCode());
        }
        if ("4".equals(dppEtlTaskDO.getType())) {
            if (!SecurityUtils.hasPermi("dpp:job:once")) {
                throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
            }
            if (!"1".equals(dppEtlTaskDO.getStatus())) {
                return error(MessageUtils.messageWithFallback("dpp.job.instance.offline", "任务未上线，请在配置页调试或先手动上线"));
            }
            checkWorkflowChildren(dppEtlTaskDO);
        }
        if (DppShellTaskService.isShellTask(dppEtlTaskDO) && !"1".equals(dppEtlTaskDO.getStatus())) {
            return error(MessageUtils.messageWithFallback("dpp.shell.publishFirst", "Save the Shell task and bring it online first."));
        }
        validateTaskResources(dppEtlTaskDO, new HashSet<>());
        boolean syncTask = isSyncTask(dppEtlTaskDO.getType());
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
        boolean guardStart = python || syncTask;
        Long latestId = null;
        String startKey = syncStartKey(dppEtlTaskDO.getProjectCode(), id);
        String startMarker = null;
        if (guardStart) {
            DppEtlTaskInstanceDO latest = latestSyncInstance(dppEtlTaskDO.getCode());
            latestId = latest == null ? null : latest.getId();
            String pending = getPendingSyncStart(dppEtlTaskDO.getProjectCode(), id, latestId);
            if (isEditMarker(pending)) {
                throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
            }
            if (pending != null) {
                if (!isStartAccepted(dppEtlTaskDO.getType(), pending)) {
                    return error("尚未确认调度服务是否受理，请查看任务实例，避免重复提交");
                }
                return python ? error("任务正在启动，请勿重复操作") : success("任务正在启动，请勿重复操作");
            }
            startMarker = (latestId == null ? 0 : latestId) + ":" + UUID.randomUUID();
            if (!redisService.setIfAbsent(startKey, startMarker, 300)) {
                if (realtime && isEditMarker(redisService.get(startKey))) {
                    throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
                }
                if ("5".equals(dppEtlTaskDO.getType())) {
                    return error("已有执行请求，请勿重复提交");
                }
                return python ? error("任务正在启动，请勿重复操作") : success("任务正在启动，请勿重复操作");
            }
        }
        boolean submitted = false;
        try {
            if (guardStart && !realtime) {
                // 与任务列表一致：按任务编码取最大实例 ID，历史残留状态不能拦截本次启动。
                DppEtlTaskInstanceDO latest = latestSyncInstance(dppEtlTaskDO.getCode());
                if (python && !Objects.equals(latestId, latest == null ? null : latest.getId())) {
                    redisService.deleteIfValue(startKey, startMarker);
                    return error("任务实例已更新，请刷新后重试");
                }
                if (latest != null && ACTIVE_SYNC_STATUSES.contains(latest.getStatus())
                        && (!"5".equals(dppEtlTaskDO.getType()) || !isDatabaseSyncExecutionFinished(latest))) {
                    redisService.deleteIfValue(startKey, startMarker);
                    return error("任务最新实例仍在启动、运行或暂停中，请勿重复启动");
                }
            }
            if (realtime) {
                if (checkCurrentSyncTask(dppEtlTaskDO)) {
                    redisService.deleteIfValue(startKey, startMarker);
                    return error("任务仍在启动、运行或暂停中，请勿重复启动");
                }
                Long version = dppEtlTaskDO.getVersion();
                List<DppEtlNodeLogDO> nodes = version == null ? null
                        : iDppEtlNodeLogService.listByTaskCode(dppEtlTaskDO.getCode(), version.intValue());
                if (CollectionUtils.size(nodes) != 1 || !"ALL_DB_SYNC".equals(nodes.get(0).getComponentType())
                        || Boolean.TRUE.equals(nodes.get(0).getDelFlag()) || StringUtils.isBlank(nodes.get(0).getParameters())
                        || !Objects.equals(dppEtlTaskDO.getProjectId(), nodes.get(0).getProjectId())) {
                    throw new ServiceException("dpp.sync.snapshot", "无法读取本次执行的整库实时配置，请核对版本和数据源权限");
                }
                DppEtlNodeLogDO node = nodes.get(0);
                realtimePlanner.checkDatasources(dppEtlTaskDO.getProjectId(), JSON.parseObject(node.getParameters()));
                // 调度器按流程编码启动。上次远端更新成功、本地回滚时，两边版本可能已不一致。
                if (StringUtils.isBlank(node.getCode()) || node.getVersion() == null
                        || dsEtlTaskService.getDatabaseSyncVersion(dppEtlTaskDO.getProjectCode(), dppEtlTaskDO.getCode(),
                        node.getCode(), node.getVersion().intValue()) != version) {
                    throw new ServiceException("dpp.sync.snapshot", "无法读取本次执行的整库实时配置，请核对版本和数据源权限");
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
            if (DppShellTaskService.isShellTask(dppEtlTaskDO)) {
                dsStartTaskReqDTO.setWorkerGroup(shellProperties.getWorkerGroup());
                DppEtlSchedulerDO settings = getDppEtlScheduler(dppEtlTaskDO.getCode(), id);
                dsStartTaskReqDTO.setFailureStrategy("0".equals(settings.getFailureStrategy()) ? "END" : "CONTINUE");
            }

            if (startParams != null) {
                dsStartTaskReqDTO.setStartParams(startParams);
            }
            // 统计实例创建时由统计服务补齐执行人 ID 和姓名。
            dppTaskInstanceStatService.cacheManualExecutor(
                    dppEtlTaskDO.getCode(), executorId, executorName);

            if (realtime) {
                renewSyncOperation(startKey, startMarker);
                dsStartTaskReqDTO.setStartParams(JSONObject.of("qdataSyncStart", startMarker).toJSONString());
                redisService.hashPut(PENDING_SYNC_STARTS, startMarker, id.toString());
            }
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

            // 整库实时提交结果不明确时保留待确认标记，避免重复启动。
            if (dsStatusRespDTO == null || (realtime && dsStatusRespDTO.getSuccess() == null
                    && !Boolean.TRUE.equals(dsStatusRespDTO.getFailed()))) {
                return error("未收到调度服务的响应，请稍后查看任务实例，确认未启动后再重试。");
            }
            boolean accepted = Boolean.TRUE.equals(dsStatusRespDTO.getSuccess());
            if ("5".equals(dppEtlTaskDO.getType())) {
                accepted = accepted && !Boolean.TRUE.equals(dsStatusRespDTO.getFailed());
                if (accepted) {
                    redisService.set("dpp:task:accepted:" + startMarker, "1", 300);
                }
            }
            if (startMarker != null && !accepted) {
                if (realtime) {
                    redisService.hashDelete(PENDING_SYNC_STARTS, startMarker);
                }
                redisService.deleteIfValue(startKey, startMarker);
            }
            return accepted
                    ? success(syncTask ? "启动请求已提交，正在启动任务" : "执行成功", dsStatusRespDTO)
                    : error(StringUtils.isNotBlank(dsStatusRespDTO.getMsg()) ? dsStatusRespDTO.getMsg() : "执行失败");
        } catch (RuntimeException e) {
            // 提交前的本地失败可重试，调用调度后超时则保留待确认请求，禁止重复提交。
            if (startMarker != null && !submitted) {
                redisService.deleteIfValue(startKey, startMarker);
            }
            throw e;
        }
    }


    @Override
    public List<DppEtlTaskTreeRespVO> getDppEtlTaskListTree(DppEtlTaskPageReqVO reqVO) {
        String projectCode = StringUtils.isNotBlank(reqVO.getProjectCode()) ? reqVO.getProjectCode() : null;
        String[] types = StringUtils.isNotBlank(reqVO.getTypes())
                ? Arrays.stream(reqVO.getTypes().split(",")).map(String::trim).toArray(String[]::new)
                : new String[]{"3", "5", "1"};
        if (Arrays.asList(types).contains("5")) {
            reqVO.setProjectId(realtimePlanner.checkQueryProject(reqVO.getProjectId(), projectCode));
        }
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
                .in(DppEtlTaskDO::getType, types)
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
        List<DppEtlTaskRespVO> tasks = dppEtlTaskMapper.selectJoinList(DppEtlTaskRespVO.class, wrapper);
        tasks = filterSyncTasks(tasks, processType);
        restrictSyncTaskConfigs(tasks, reqVO.getProjectId());
        return buildTaskCatTree(categories, tasks);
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
        checkShellDefinitionAccess(dppEtlNewNodeSaveReqVO);
        //为空时默认值的处理
        if(StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getExecutionType())){
            dppEtlNewNodeSaveReqVO.setExecutionType("SERIAL_DISCARD");
        }
        if (StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getCrontab())) {
            dppEtlNewNodeSaveReqVO.setCrontab("0 0 0 * * ?");
        }

        boolean realtime = "5".equals(dppEtlNewNodeSaveReqVO.getType())
                && isRealtimeConfig(syncDraft(dppEtlNewNodeSaveReqVO.getDraftJson()));
        if ("5".equals(dppEtlNewNodeSaveReqVO.getType())) {
            realtimePlanner.checkProject(dppEtlNewNodeSaveReqVO.getProjectId(), String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode()));
            if (realtime) {
                if (!SecurityUtils.hasPermi("dpp:realTimeDbSync:add")) {
                    throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
                }
                dppEtlNewNodeSaveReqVO = realtimePlanner.prepare(dppEtlNewNodeSaveReqVO, true);
            }
        }

        //生成任务编码
        String taskCode = String.valueOf(getNodeUniqueKey(dppEtlNewNodeSaveReqVO));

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
            if ("4".equals(type)) {
                checkWorkflowDefinition(JSON.toJSONString(dppEtlTaskUpdateQueryRespVO.getTaskDefinitionList()));
            }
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
        boolean realtime = checkSyncDefinition(dppEtlNewNodeSaveReqVO, dppEtlTaskDO, false);
        if ("4".equals(dppEtlTaskDO.getType())) {
            checkWorkflowDefinition(dppEtlNewNodeSaveReqVO.getTaskDefinitionList());
        }
        checkShellProjectAccess(dppEtlTaskDO);
        if (DppShellTaskService.isShellTask(dppEtlTaskDO)) {
            throw new ServiceException("dpp.shell.draftEditorRequired", "Save the draft from the Shell editor.");
        }
        if (StringUtils.equals("1", dppEtlTaskDO.getStatus()) || StringUtils.equals("-3", dppEtlTaskDO.getStatus())) {
            throw new ServiceException("上线任务，不允许修改，请先下线！");
        }

        DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO = new DppEtlSchedulerPageReqVO();
        dppEtlSchedulerPageReqVO.setTaskId(dppEtlTaskDO.getId());
        dppEtlSchedulerPageReqVO.setTaskCode(dppEtlTaskDO.getCode());
        DppEtlSchedulerDO schedulerDO = iDppEtlSchedulerService.getDppEtlSchedulerById(dppEtlSchedulerPageReqVO);
        if (schedulerDO != null && StringUtils.equals("1", schedulerDO.getStatus())) {
            throw new ServiceException("调度上线中，不允许改，请先下线！");
        }

        if (realtime) {
            // 暂存不覆盖上一次发布的节点、关系或版本日志，下一次正式保存时再扫描来源。
            DppEtlNewNodeSaveReqVO task = realtimePlanner.prepare(dppEtlNewNodeSaveReqVO, true);
            guardSyncChange(dppEtlTaskDO);
            DppEtlTaskSaveReqVO draft = new DppEtlTaskSaveReqVO();
            draft.setId(dppEtlTaskDO.getId());
            draft.merge(task);
            draft.setPersonCharge(task.getPersonCharge());
            draft.setContactNumber(task.getContactNumber());
            draft.setStatus("-1");
            updateDppEtlTask(draft, dppEtlTaskDO);
            return draft;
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
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void recoverRealtimeStart() {
        Map<String, Object> pending = redisService.hashGetAll(PENDING_SYNC_STARTS);
        if (pending.isEmpty()) {
            return;
        }
        // 每轮只补查一个请求，先执行已有作业的正常采集。按请求号清理，旧轮询不能删除新启动。
        List<String> markers = new ArrayList<>(pending.keySet());
        Collections.sort(markers);
        String marker = markers.get(Math.floorMod(pendingStartCursor++, markers.size()));
        Long id = Long.valueOf(pending.get(marker).toString());
        DppEtlTaskDO task = dppEtlTaskMapper.selectById(id);
        if (task == null || !"5".equals(task.getType()) || !isRealtimeTask(task)) {
            redisService.hashDelete(PENDING_SYNC_STARTS, marker);
            return;
        }
        String key = syncStartKey(task.getProjectCode(), id);
        DppEtlTaskInstanceDO latest = latestSyncInstance(task.getCode());
        if (latest == null || !id.equals(latest.getTaskId())
                || latest.getId() <= Long.parseLong(StringUtils.substringBefore(marker, ":"))) {
            redisService.expireIfValue(key, marker, 300);
            ProcessInstance process = dsEtlTaskService.findSyncProcess(task.getProjectCode(), task.getCode(), marker);
            if (process == null || process.getId() == null || process.getState() == null
                    || !Objects.equals(task.getVersion(), (long) process.getProcessDefinitionVersion())) {
                return;
            }
            JSONObject event = JSONObject.of("projectCode", task.getProjectCode(), "processDefinitionCode", task.getCode(),
                    "processId", process.getId(), "processState", process.getState().name());
            if (!applyRealtimeProcess(event, task, process)) {
                return;
            }
            transactionTemplate.executeWithoutResult(status -> saveDsEvent(event, id, null, Collections.emptyMap(), Collections.emptyList()));
            DppEtlTaskInstanceDO saved = dppEtlTaskInstanceService.getById(process.getId());
            if (saved == null || !id.equals(saved.getTaskId()) || !task.getProjectId().equals(saved.getProjectId())) {
                return;
            }
        }
        redisService.hashDelete(PENDING_SYNC_STARTS, marker);
        redisService.deleteIfValue(key, marker);
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void dsEventHandle(String params) {
        List<JSONObject> events = JSON.parseArray(params, JSONObject.class);
        if (events == null) {
            throw new ServiceException("DolphinScheduler 回调参数必须为 JSON 数组");
        }
        // 回调入口允许调度端匿名访问。先通过已配置的 DS 客户端核实，再进入原有实例落库事务。
        Map<JSONObject, Long> verified = new IdentityHashMap<>();
        Map<String, ProcessInstance> processes = new HashMap<>();
        Map<String, Long> children = new HashMap<>();
        for (JSONObject event : events) {
            if (event == null) {
                throw new ServiceException("DolphinScheduler 回调事件不能为空");
            }
            String project = event.getString("projectCode");
            String code = event.getString("processDefinitionCode");
            if (StringUtils.isAnyBlank(project, code)) {
                continue;
            }
            DppEtlTaskDO task = baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                    .eq(DppEtlTaskDO::getProjectCode, project).eq(DppEtlTaskDO::getCode, code));
            if (task != null && "5".equals(task.getType()) && isRealtimeTask(task)) {
                try {
                    if (verifyRealtimeEvent(event, task)) {
                        verified.put(event, task.getId());
                    }
                } catch (RuntimeException e) {
                    // 反查不可用时保留启动标记，不能让同批其他流程的合法回调一起丢失。
                    log.warn("无法确认调度回调，任务={}，异常类型={}", task.getId(), e.getClass().getSimpleName());
                }
                continue;
            }
            Long processId = event.getLong("processId");
            if (task == null || processId == null || processId <= 0 || StringUtils.isNotBlank(event.getString("jobId"))) {
                continue;
            }
            // 作业和子任务按实际执行版本处理，调度查询在加锁前按流程实例去重。
            String key = project + ":" + code + ":" + processId;
            if (!processes.containsKey(key)) {
                boolean job = "4".equals(task.getType())
                        || (task.getId() != null && baseMapper.checkTaskIdInSubTasks(task.getId()) > 0);
                processes.put(key, job ? dsEtlTaskService.getJobProcess(project, code, processId) : null);
            }
            if ("4".equals(task.getType()) && "SUB_PROCESS".equals(event.getString("taskType"))
                    && StringUtils.isNotBlank(event.getString("taskState"))) {
                Long nodeId = resolveDsNodeInstanceId(event, processId);
                String nodeKey = project + ":" + nodeId;
                if (nodeId != null && !children.containsKey(nodeKey)) {
                    children.put(nodeKey, dsEtlTaskService.getSubProcessInstanceId(project, nodeId));
                }
            }
        }
        transactionTemplate.executeWithoutResult(status -> {
            List<Runnable> links = new ArrayList<>();
            for (JSONObject event : events) {
                String key = event.getString("projectCode") + ":" + event.getString("processDefinitionCode")
                        + ":" + event.getLong("processId");
                saveDsEvent(event, verified.get(event), processes.get(key), children, links);
            }
            // 父节点事件可能先于子流程事件，必须等同批实例全部保存后再更新。
            links.forEach(Runnable::run);
        });
    }

    /** 回调只能提示哪个执行发生变化，实例、节点及作业归属以调度端记录为准。 */
    private boolean verifyRealtimeEvent(JSONObject event, DppEtlTaskDO task) {
        Long id = event.getLong("processId");
        if (id == null || id <= 0 || !Objects.equals(task.getProjectCode(), event.getString("projectCode"))
                || !Objects.equals(task.getCode(), event.getString("processDefinitionCode"))) {
            return false;
        }
        return applyRealtimeProcess(event, task, dsEtlTaskService.getProcessInstanceById(task.getProjectCode(), id));
    }

    private boolean applyRealtimeProcess(JSONObject event, DppEtlTaskDO task, ProcessInstance process) {
        Long id = event.getLong("processId");
        if (process == null || !id.equals(process.getId()) || process.getState() == null
                || !task.getCode().equals(process.getProcessDefinitionCode()) || process.getProcessDefinitionVersion() <= 0
                || (StringUtils.isNotBlank(process.getProjectCode()) && !task.getProjectCode().equals(process.getProjectCode()))
                || (event.getInteger("processDefinitionVersion") != null
                && event.getInteger("processDefinitionVersion") != process.getProcessDefinitionVersion())
                || (event.getInteger("runTimes") != null && !event.getInteger("runTimes").equals(process.getRunTimes()))) {
            return false;
        }
        event.put("processName", process.getName());
        event.put("processDefinitionVersion", process.getProcessDefinitionVersion());
        event.put("processStartTime", process.getStartTime());
        event.put("processEndTime", process.getEndTime());
        event.put("runTimes", process.getRunTimes());
        event.put("processType", process.getCommandType() == null ? null : process.getCommandType().name());
        String jobId = event.getString("jobId");
        if (StringUtils.isNotBlank(jobId) || StringUtils.isNotBlank(event.getString("processState"))) {
            event.put("processState", process.getState().name());
            if (StringUtils.isNotBlank(jobId)) {
                if (!DppEtlTaskInstanceServiceImpl.validJobId(jobId)) {
                    return false;
                }
                String logText = null;
                try {
                    logText = dsEtlTaskService.getSeaTunnelWorkerLog(task.getProjectCode(), id);
                } catch (RuntimeException e) {
                    log.warn("回调时未取得 Worker 日志，流程实例={}，异常类型={}", id, e.getClass().getSimpleName());
                }
                if (!jobId.equals(DppEtlTaskInstanceServiceImpl.findSubmittedJob(logText, true))) {
                    // Worker 日志可能尚未刷出，先保留真实流程实例，作业编号由统一轮询补查。
                    event.remove("jobId");
                }
            }
            return true;
        }
        TaskInstance node = dsEtlTaskService.getSeaTunnelTaskInstance(task.getProjectCode(), id);
        if (node == null || node.getState() == null || node.getId() == null || !id.equals(node.getProcessInstanceId())
                || !node.getId().equals(resolveDsNodeInstanceId(event, id))
                || !Objects.equals(node.getTaskCode(), event.getString("taskCode"))) {
            return false;
        }
        event.put("taskInstanceId", node.getId());
        event.put("taskDefinitionVersion", node.getTaskDefinitionVersion());
        event.put("taskState", node.getState().name());
        event.put("taskStartTime", node.getStartTime());
        event.put("taskEndTime", node.getEndTime());
        event.put("taskName", node.getName());
        event.put("taskType", node.getTaskType());
        event.put("logPath", node.getLogPath());
        event.put("owner", task.getCreateBy());
        return true;
    }

    private void saveDsEvent(JSONObject event, Long verifiedTaskId, ProcessInstance process,
                             Map<String, Long> children, List<Runnable> links) {
        String processState = event.getString("processState");
        String taskState = event.getString("taskState");
        String jobId = event.getString("jobId");
        if (StringUtils.isBlank(processState) && StringUtils.isBlank(taskState) && StringUtils.isBlank(jobId)) {
            return;
        }
        boolean processEvent = StringUtils.isNotBlank(processState) || StringUtils.isNotBlank(jobId);
        String projectCode = event.getString("projectCode");
        String processCode = event.getString("processDefinitionCode");
        Long processId = event.getLong("processId");
        if (projectCode == null || processCode == null || processId == null || processId <= 0) {
            throw new ServiceException("DolphinScheduler 回调缺少项目或流程标识");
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
        boolean realtime = "5".equals(task.getType()) && isRealtimeTask(task);
        if (realtime ? !task.getId().equals(verifiedTaskId) : verifiedTaskId != null) {
            log.warn("整库实时回调未通过调度端校验，项目={}，流程实例={}", projectCode, processId);
            return;
        }
        if (!realtime && StringUtils.isNotBlank(jobId)) {
            dppEtlTaskInstanceService.update(DppEtlTaskInstanceDO.builder().jobId(jobId).build(),
                    Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                            .eq(DppEtlTaskInstanceDO::getProjectCode, projectCode)
                            .eq(DppEtlTaskInstanceDO::getTaskCode, processCode)
                            .eq(DppEtlTaskInstanceDO::getProjectId, task.getProjectId())
                            .eq(DppEtlTaskInstanceDO::getTaskId, task.getId())
                            .eq(DppEtlTaskInstanceDO::getDsId, processId));
            return;
        }
        if (process != null && !processCode.equals(process.getProcessDefinitionCode())) {
            throw new ServiceException("DolphinScheduler 回调流程编码不一致");
        }
        ProcessDefinition definition = process == null ? null : process.getProcessDefinition();
        DppEtlNodeDO node = processEvent ? null : executionNode(task, nodeCode, definition);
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
        // 先按调度实例锁定已有记录，再校验归属。不能把不匹配的记录当成首次回调。
        if (!newTaskInstance && (!Objects.equals(task.getId(), taskInstance.getTaskId())
                || !Objects.equals(task.getCode(), taskInstance.getTaskCode())
                || !Objects.equals(task.getProjectId(), taskInstance.getProjectId())
                || !Objects.equals(task.getType(), taskInstance.getTaskType())
                || (!realtime && "5".equals(taskInstance.getTaskType())
                && dppEtlTaskInstanceService.isStreamingInstance(taskInstance)))) {
            log.warn("调度实例与任务不匹配，项目={}，流程实例={}", projectCode, processId);
            return;
        }
        // DS 执行快照已校验节点归属。缺失快照时仍按本地执行版本核对，不能直接信任回调。
        if (!processEvent && !realtime && (definition == null || CollectionUtils.isEmpty(definition.getTaskDefinitionList()))) {
            Integer version = newTaskInstance ? event.getInteger("processDefinitionVersion") : taskInstance.getTaskVersion();
            if (process != null && process.getProcessDefinitionVersion() > 0) {
                version = process.getProcessDefinitionVersion();
            }
            if (!belongsToTask(task, version, nodeCode)) {
                log.warn("节点不属于本次执行，流程实例={}，节点编码={}", processId, nodeCode);
                return;
            }
        }
        if (newTaskInstance) {
            taskInstance = new DppEtlTaskInstanceDO();
            taskInstance.setId(processId);
            taskInstance.setCatId(task.getCatId());
            taskInstance.setCatCode(task.getCatCode());
            taskInstance.setTaskType(task.getType());
            taskInstance.setTaskId(task.getId());
            taskInstance.setTaskCode(processCode);
            if (!realtime) {
                taskInstance.setTaskVersion(task.getVersion().intValue());
            }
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
        if (process != null && process.getProcessDefinitionVersion() > 0) {
            taskInstance.setTaskVersion(process.getProcessDefinitionVersion());
            if (process.getIsSubProcess() == Flag.YES || (process.getIsSubProcess() == null && StringUtils.isNotBlank(process.getCommandParam()))) {
                addChildLink(process, taskInstance, links);
            }
        }
        if (realtime) {
            if (!saveRealtimeEvent(event, task, taskInstance, newTaskInstance, node) || processEvent) {
                return;
            }
        } else if (processEvent || newTaskInstance) {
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
        Long childId = children.get(projectCode + ":" + nodeInstanceId);
        if ("4".equals(taskInstance.getTaskType()) && "SUB_PROCESS".equals(event.getString("taskType"))
                && childId != null && childId > 0 && !childId.equals(taskInstance.getDsId())) {
            DppEtlTaskInstanceDO parent = taskInstance;
            links.add(() -> linkChild(parent, nodeInstanceId, childId));
        }
    }

    /** 跨批迟到的子流程按调度命令恢复归属。命令缺失时仍保存执行记录，等待父节点关联。 */
    private void addChildLink(ProcessInstance process, DppEtlTaskInstanceDO child, List<Runnable> links) {
        if (process.getIsSubProcess() == Flag.YES) {
            child.setSubTaskFlag("1");
        }
        if (StringUtils.isBlank(process.getCommandParam())) {
            return;
        }
        try {
            JSONObject params = JSONObject.parseObject(process.getCommandParam());
            Long parentDsId = params == null ? null : params.getLong("parentProcessInstanceId");
            Long nodeId = params == null ? null : params.getLong("parentTaskInstanceId");
            if (parentDsId == null || parentDsId <= 0 || nodeId == null || nodeId <= 0) {
                return;
            }
            child.setSubTaskFlag("1");
            links.add(() -> {
                DppEtlNodeInstanceDO node = dppEtlNodeInstanceService.getByDsId(nodeId);
                if (node == null || !"SUB_PROCESS".equals(node.getNodeType())
                        || !parentDsId.equals(node.getDsTaskInstanceId()) || !child.getProjectId().equals(node.getProjectId())) {
                    return;
                }
                DppEtlTaskInstanceDO parent = dppEtlTaskInstanceService.getById(node.getTaskInstanceId());
                if (parent != null && parentDsId.equals(parent.getDsId()) && child.getProjectId().equals(parent.getProjectId())
                        && child.getProjectCode().equals(parent.getProjectCode())) {
                    linkChild(parent, nodeId, child.getDsId());
                }
            });
        } catch (JSONException | NumberFormatException e) {
            log.warn("子流程实例 {} 的调度关联参数不可用", child.getDsId());
        }
    }

    private DppEtlNodeDO executionNode(DppEtlTaskDO task, String nodeCode, ProcessDefinition definition) {
        if (definition != null && CollectionUtils.isNotEmpty(definition.getTaskDefinitionList())) {
            for (TaskDefinition executed : definition.getTaskDefinitionList()) {
                if (!nodeCode.equals(executed.getCode())) {
                    continue;
                }
                DppEtlNodeLogDO history = iDppEtlNodeLogService.getByNodeCodeAndVersion(nodeCode, executed.getVersion());
                if (history != null && task.getProjectId().equals(history.getProjectId())) {
                    return BeanUtils.toBean(history, DppEtlNodeDO.class);
                }
                // 已删除节点仍可根据本次调度定义接收回调，不能借用新版本的参数。
                return DppEtlNodeDO.builder().code(nodeCode).version((long) executed.getVersion())
                        .taskType(task.getType()).type(executed.getTaskType()).parameters(executed.getTaskParams()).build();
            }
            return null;
        }
        return iDppEtlNodeService.getOne(Wrappers.lambdaQuery(DppEtlNodeDO.class)
                .eq(DppEtlNodeDO::getProjectCode, task.getProjectCode())
                .eq(DppEtlNodeDO::getCode, nodeCode));
    }

    private void linkChild(DppEtlTaskInstanceDO taskInstance, Long nodeInstanceId, Long childId) {
        if (taskInstance == null || !"4".equals(taskInstance.getTaskType()) || childId == null || childId.equals(taskInstance.getDsId())) {
            return;
        }
        Long parentId = taskInstance.getId();
        dppEtlTaskInstanceService.update(Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getProjectId, taskInstance.getProjectId())
                .eq(DppEtlTaskInstanceDO::getProjectCode, taskInstance.getProjectCode())
                .eq(DppEtlTaskInstanceDO::getDsId, childId)
                .ne(DppEtlTaskInstanceDO::getId, parentId)
                .and(w -> w.isNull(DppEtlTaskInstanceDO::getParentTaskInstanceId)
                        .or().eq(DppEtlTaskInstanceDO::getParentTaskInstanceId, 0L)
                        .or().eq(DppEtlTaskInstanceDO::getParentTaskInstanceId, parentId))
                // 批量重跑会复用子流程，迟到的旧回调不能覆盖新节点。
                .and(w -> w.isNull(DppEtlTaskInstanceDO::getParentNodeInstanceId)
                        .or().le(DppEtlTaskInstanceDO::getParentNodeInstanceId, nodeInstanceId))
                .set(DppEtlTaskInstanceDO::getParentTaskInstanceId, parentId)
                .set(DppEtlTaskInstanceDO::getParentNodeInstanceId, nodeInstanceId)
                .set(DppEtlTaskInstanceDO::getSubTaskFlag, "1"));
    }

    /**
     * 调度端的流程成功只表示客户端已结束。作业事件可能早于流程事件，先绑定执行版本和 JobId，
     * 运行及终态由统一轮询确认。调用方已按项目和流程锁定定义及已有实例。
     */
    private boolean saveRealtimeEvent(JSONObject event, DppEtlTaskDO task, DppEtlTaskInstanceDO instance,
                                      boolean create, DppEtlNodeDO node) {
        String name = event.getString("processName");
        Integer version = event.getInteger("processDefinitionVersion");
        Integer runs = event.getInteger("runTimes");
        if (version == null || version <= 0 || (!create && !version.equals(instance.getTaskVersion()))
                || (runs != null && instance.getRunTimes() != null && !runs.equals(instance.getRunTimes()))) {
            return false;
        }
        String jobId = event.getString("jobId");
        Date taskStart = event.getDate("taskStartTime");
        if (StringUtils.isNotBlank(jobId) && (!DppEtlTaskInstanceServiceImpl.validJobId(jobId)
                || (taskStart != null && instance.getStartTime() != null && taskStart.before(instance.getStartTime()))
                || StringUtils.isNotBlank(instance.getJobId()))) {
            return false;
        }
        List<DppEtlNodeLogDO> logs = iDppEtlNodeLogService.listByTaskCode(instance.getTaskCode(), version);
        if (logs == null || logs.size() != 1) {
            return false;
        }
        DppEtlNodeLogDO snapshot = logs.get(0);
        if (!"ALL_DB_SYNC".equals(snapshot.getComponentType()) || Boolean.TRUE.equals(snapshot.getDelFlag())
                || !Objects.equals(task.getProjectId(), snapshot.getProjectId())
                || (event.getString("taskCode") != null && !Objects.equals(event.getString("taskCode"), snapshot.getCode()))
                || StringUtils.isBlank(snapshot.getParameters())
                || !"STREAMING".equals(JSON.parseObject(snapshot.getParameters()).getString("executionMode"))) {
            return false;
        }
        if (node != null) {
            if (snapshot.getVersion() == null || snapshot.getVersion().intValue() != event.getIntValue("taskDefinitionVersion")) {
                return false;
            }
            node.setVersion(snapshot.getVersion());
            node.setParameters(snapshot.getParameters());
            node.setComponentType(snapshot.getComponentType());
        }
        if (create) {
            instance.setName(name);
            instance.setTaskVersion(version);
            instance.setStatus("0");
        }
        if (StringUtils.isNotBlank(jobId)) {
            // 日志晚于调度端的停止或失败，重新核实该次执行。已绑定过作业的终态在前面已拦截。
            if (StringUtils.equalsAny(instance.getStatus(), "5", "6")) {
                boolean stopped = "5".equals(instance.getStatus());
                return dppEtlTaskInstanceService.update(DppEtlTaskInstanceDO.builder()
                                .status(stopped ? "4" : "0").jobId(stopped ? null : jobId).build(),
                        Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                                .eq(DppEtlTaskInstanceDO::getId, instance.getId())
                                .eq(DppEtlTaskInstanceDO::getStatus, instance.getStatus())
                                .set(DppEtlTaskInstanceDO::getEndTime, null));
            }
            // 停止中迟到的编号由统一轮询核对并取消，避免只补编号却遗失停止意图。
            if (!StringUtils.equalsAny(instance.getStatus(), "0", "1", "12")) {
                return false;
            }
            instance.setJobId(jobId);
        }
        if (runs != null) {
            instance.setRunTimes(runs);
        }
        Date processStart = event.getDate("processStartTime");
        if (processStart != null) {
            instance.setStartTime(processStart);
        } else if (instance.getStartTime() == null) {
            instance.setStartTime(taskStart);
        }
        String command = event.getString("processType");
        if (StringUtils.isNotBlank(command)) {
            instance.setCommandType(String.valueOf(CommandType.valueOf(command).getCode()));
        }
        // 已确认的执行不会因重复回调重置控制时间。DS 客户端退出时仍可能有远端作业。
        if (!create && StringUtils.isBlank(jobId)) {
            return true;
        }
        if (!(create ? dppEtlTaskInstanceService.save(instance) : dppEtlTaskInstanceService.updateById(instance))) {
            throw new ServiceException("保存 DolphinScheduler 流程实例失败");
        }
        return true;
    }

    private boolean belongsToTask(DppEtlTaskDO task, Integer version, String nodeCode) {
        if (version != null && !Objects.equals(task.getVersion(), version.longValue())) {
            return iDppEtlNodeLogService.listByTaskCode(task.getCode(), version).stream()
                    .anyMatch(node -> nodeCode.equals(node.getCode()) && task.getProjectId().equals(node.getProjectId()));
        }
        return getTaskNodeRelList(BeanUtils.toBean(task, DppEtlTaskRespVO.class)).stream()
                .anyMatch(rel -> nodeCode.equals(rel.getPreNodeCode()) || nodeCode.equals(rel.getPostNodeCode()));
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
                        .eq(DppEtlNodeInstanceDO::getProjectCode, taskInstance.getProjectCode())
                        .eq(DppEtlNodeInstanceDO::getDsId, nodeInstanceId)
                        .last("FOR UPDATE"));
        boolean newNodeInstance = nodeInstance == null;
        if (!newNodeInstance && (!Objects.equals(nodeInstance.getTaskInstanceId(), taskInstance.getId())
                || !Objects.equals(nodeInstance.getNodeCode(), node.getCode())
                || !Objects.equals(nodeInstance.getProjectId(), taskInstance.getProjectId())
                || (nodeInstance.getDsTaskInstanceId() != null && !Objects.equals(nodeInstance.getDsTaskInstanceId(), taskInstance.getDsId())))) {
            return;
        }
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
    public DppEtlTaskSaveReqVO createDBSyncTask(DppEtlNewNodeSaveReqVO request) {
        return saveDBSyncTask(request, true);
    }

    @Override
    public DppEtlTaskSaveReqVO updateDBSyncTask(DppEtlNewNodeSaveReqVO request, boolean localSave) {
        if (StringUtils.isBlank(request.getId())) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        return localSave ? localUpdateEtlTask(request) : saveDBSyncTask(request, false);
    }

    /** 两种同步方式共用节点、调度定义和本地版本保存。实时节点按本次预检结果生成。 */
    private DppEtlTaskSaveReqVO saveDBSyncTask(DppEtlNewNodeSaveReqVO request, boolean create) {
        DppEtlTaskDO existing = StringUtils.isBlank(request.getId()) ? null : dppEtlTaskMapper.selectById(request.getId());
        boolean realtime = checkSyncDefinition(request, existing, create);
        if (!create && StringUtils.equalsAny(existing.getStatus(), "1", "-3")) {
            throw new ServiceException("上线任务，不允许修改，请先下线！");
        }

        // 实时向导重新打开预建草稿后走修改入口，首次正式保存仍需创建调度定义。
        boolean firstSave = create || (realtime && !hasSyncDefinition(existing));
        if (realtime) {
            request = realtimePlanner.prepare(request, false);
        }
        DppEtlTaskDO expected = realtime ? existing : null;
        String token = expected == null ? null : guardSyncChange(expected);
        DppEtlNodeSaveReqVO input = TaskConverter.getDBSyncNode(request);
        DsTaskSaveReqDTO definition;
        if (firstSave) {
            definition = TaskConverter.buildDBSyncTaskSaveReq(request, input, null,
                    request.getName() + "-" + DateUtil.today(), String.valueOf(getNodeUniqueKey(request)), 0);
        } else {
            List<DppEtlNodeRespVO> nodes = buildTaskDetail(existing).getTaskDefinitionList();
            DppEtlNodeRespVO node = CollectionUtils.isEmpty(nodes) ? null : nodes.get(0);
            if (node == null || JSONUtils.convertToLong(node.getCode()) <= 0 || node.getVersion() == null) {
                throw new ServiceException("dpp.task.node", "任务节点或节点参数无效");
            }
            definition = TaskConverter.buildDBSyncTaskSaveReq(request, input, node.getDsId(),
                    node.getName(), node.getCode(), node.getVersion().intValue());
        }

        ProcessDefinition data = saveDBSyncDefinition(definition, request.getProjectCode(), existing, firstSave, realtime, token);
        DppEtlTaskSaveReqVO task = TaskConverter.convertToDppEtlTaskSaveReqVO(request, data);
        if (firstSave) {
            saveNewLocalDefinition(request, data, task, expected, false, null);
        } else {
            releaseTaskCrontab(request, existing);
            task.setId(existing.getId());
            updateDppEtlTask(task, expected);
            replaceTaskNodes(existing.getCode(), request, data, task);
        }
        return task;
    }

    /** 保存一个整库流程。调度响应可能包含带连接信息的脚本，实时任务不透传远端报错。 */
    private ProcessDefinition saveDBSyncDefinition(DsTaskSaveReqDTO request, Long projectCode,
                                                    DppEtlTaskDO existing, boolean create, boolean realtime, String token) {
        String key = token == null ? null : syncStartKey(existing.getProjectCode(), existing.getId());
        if (key != null) {
            renewSyncOperation(key, token);
        }
        try {
            DsTaskSaveRespDTO result = create ? dsEtlTaskService.createTask(request, projectCode)
                    : dsEtlTaskService.updateTask(request, String.valueOf(projectCode), existing.getCode());
            if (!Boolean.TRUE.equals(result.getSuccess())) {
                throw new ServiceException((create ? "创建任务错误:" : "修改任务错误:") + result.getMsg());
            }
            ProcessDefinition data = result.getData();
            if (create) {
                registerDefinitionRollback(projectCode, data);
            }
            if (realtime && (data == null || data.getProcessDefinitionLog() == null
                    || CollectionUtils.size(data.getTaskDefinitionList()) != 1 || CollectionUtils.size(data.getTaskRelationList()) != 1)) {
                throw new IllegalStateException("整库实时同步定义应包含一个节点和一条关系");
            }
            if (!create) {
                // 更新响应中的流程版本可能滞后，以调度端实际引用该节点的版本生成所有快照。
                ProcessTaskRelation relation = data.getTaskRelationList().get(0);
                int version = dsEtlTaskService.getDatabaseSyncVersion(existing.getProjectCode(), existing.getCode(),
                        relation.getPostTaskCode(), relation.getPostTaskVersion());
                data.setVersion(version);
                data.getProcessDefinitionLog().setVersion(version);
            }
            if (key != null) {
                renewSyncOperation(key, token);
            }
            return data;
        } catch (RuntimeException e) {
            if (!realtime) {
                throw e;
            }
            log.warn("整库实时同步定义保存结果未确认，项目编码={}，异常类型={}", projectCode, e.getClass().getSimpleName());
            throw new ServiceException("dpp.sync.schedule", "无法确认整库实时同步定义的保存结果，请核对调度端状态");
        }
    }

    @Override
    public PageResult<DppEtlTaskRespVO> getDBSyncTaskPage(DppEtlTaskPageReqVO dppEtlTask) {
        checkSyncTaskQuery(dppEtlTask);
        IPage<DppEtlTaskRespVO> mpPage = dppEtlTaskMapper.selectDBSyncTaskPage(MyBatisUtils.buildPage(dppEtlTask), dppEtlTask);
        restrictSyncTaskConfigs(mpPage.getRecords(), dppEtlTask.getProjectId());
        fillTaskPageStatuses(mpPage.getRecords());
        if ("5".equals(dppEtlTask.getType()) && !"1".equals(dppEtlTask.getProcessType())) {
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

    private boolean canViewRealtimeConfig() {
        return SecurityUtils.hasPermi("dpp:realTimeDbSync:detail") || SecurityUtils.hasPermi("dpp:realTimeDbSync:edit");
    }

    private JSONObject syncDraft(String json) {
        try {
            return StringUtils.isBlank(json) ? null : JSON.parseObject(json);
        } catch (JSONException e) {
            // 不输出原始草稿，损坏的配置不能作为列表摘要返回。
            return null;
        }
    }

    /** 任务树和下拉列表按整库节点的执行模式区分，同一批任务只查一次。 */
    private List<DppEtlTaskRespVO> filterSyncTasks(List<DppEtlTaskRespVO> rows, String processType) {
        if (!StringUtils.equalsAny(processType, "BATCH", "STREAM")) {
            return rows;
        }
        List<Long> ids = rows.stream().filter(row -> "5".equals(row.getType()))
                .map(DppEtlTaskRespVO::getId).collect(Collectors.toList());
        if (ids.isEmpty()) {
            return rows;
        }
        Set<Long> streaming = new HashSet<>(dppEtlTaskMapper.selectStreamingSyncTaskIds(ids));
        return rows.stream().filter(row -> !"5".equals(row.getType())
                || streaming.contains(row.getId()) == "STREAM".equals(processType)).collect(Collectors.toList());
    }

    private boolean isRealtimeConfig(JSONObject draft) {
        if (draft == null) {
            return false;
        }
        String type = draft.getString("type");
        String processType = draft.getString("processType");
        if ("2".equals(type) || "1".equals(processType)) {
            return true;
        }
        // 历史整库离线表单在节点中。缺少类型的预建草稿含有 formState 时也要保护。
        return draft.containsKey("formState") && !"1".equals(type) && !"2".equals(processType);
    }

    /** 分页、下拉和任务树共用详情权限。只投影展示字段，不能将表单、节点或扩展参数带出。 */
    private void restrictSyncTaskConfigs(List<DppEtlTaskRespVO> rows, Long projectId) {
        if (rows.stream().noneMatch(row -> "5".equals(row.getType()))) {
            return;
        }
        boolean canView = canViewRealtimeConfig();
        for (DppEtlTaskRespVO row : rows) {
            if (!"5".equals(row.getType())) {
                continue;
            }
            if (projectId == null || !projectId.equals(row.getProjectId())) {
                throw new ServiceException("dpp.sync.project", "项目不存在或无权访问");
            }
            if (canView) {
                continue;
            }
            JSONObject draft = syncDraft(row.getDraftJson());
            if (draft == null) {
                row.setDraftJson(null);
            }
            if (draft != null && !isRealtimeConfig(draft) && "1".equals(draft.getString("type"))) {
                continue;
            }
            JSONObject summary = summaryFields(draft, "taskType", "type", "processType",
                    "origin", "originDb", "originType", "target", "targetDb", "targetType");
            row.setDraftJson(summary == null ? null : summary.toJSONString());
            row.setBusinessConfig(summaryFields(row.getBusinessConfig(), "read_mode", "syncScope",
                    "selectedTableCount", "tableCount", "excludedTableCount", "tableCountSource"));
            row.setTaskDefinitionList(null);
            row.setTaskRelationJson(null);
            row.setLocations(null);
        }
    }

    private JSONObject summaryFields(JSONObject config, String... fields) {
        if (config == null) {
            return null;
        }
        JSONObject result = new JSONObject();
        for (String field : fields) {
            Object value = config.get(field);
            if (value instanceof String || value instanceof Number) {
                result.put(field, value);
            }
        }
        return result;
    }

    private boolean isRealtimeTask(DppEtlTaskDO task) {
        return isRealtimeConfig(syncDraft(task.getDraftJson()))
                || !dppEtlTaskMapper.selectStreamingSyncTaskIds(Collections.singletonList(task.getId())).isEmpty();
    }

    /** 校验项目和按钮权限，返回是否为需要额外运行保护的实时整库任务。 */
    private boolean checkSyncTaskAccess(DppEtlTaskDO task, String action) {
        if (task == null) {
            throw new ServiceException("任务不存在");
        }
        if ("5".equals(task.getType())) {
            realtimePlanner.checkQueryProject(task.getProjectId(), task.getProjectCode());
            if (isRealtimeTask(task)) {
                if (!SecurityUtils.hasPermi("dpp:realTimeDbSync:" + action)) {
                    throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
                }
                return true;
            }
        }
        return false;
    }

    /** 通用入口也可能收到整库实时节点，不能只靠草稿标识判断保存权限。 */
    private boolean containsRealtimeSyncNode(String definition) {
        if (StringUtils.isBlank(definition)) {
            return false;
        }
        try {
            List<JSONObject> nodes = JSON.parseArray(definition, JSONObject.class);
            if (nodes == null || nodes.contains(null)) {
                throw new ServiceException("dpp.task.node", "任务节点或节点参数无效");
            }
            for (JSONObject node : nodes) {
                if (!TaskComponentTypeEnum.ALL_DB_SYNC.getCode().equals(node.getString("componentType"))) {
                    continue;
                }
                JSONObject params = node.getJSONObject("taskParams");
                if (params != null && ("STREAMING".equalsIgnoreCase(StringUtils.trim(params.getString("executionMode")))
                        || "STREAMING".equalsIgnoreCase(StringUtils.trim(params.getString("job.mode"))))) {
                    return true;
                }
            }
            return false;
        } catch (JSONException | IllegalArgumentException e) {
            throw new ServiceException("dpp.task.node", "任务节点或节点参数无效");
        }
    }

    /** 新建入口只可补齐预建草稿。项目、模式和编辑权限以已保存记录为准。 */
    private boolean checkSyncDefinition(DppEtlNewNodeSaveReqVO request, DppEtlTaskDO task, boolean create) {
        if ((task == null && (!create || StringUtils.isNotBlank(request.getId())))
                || (task != null && "5".equals(task.getType()) && !"5".equals(request.getType()))) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        boolean sync = "5".equals(request.getType());
        if (sync) {
            realtimePlanner.checkProject(request.getProjectId(), String.valueOf(request.getProjectCode()));
            if (task != null && (!"5".equals(task.getType()) || !request.getProjectId().equals(task.getProjectId())
                    || !Objects.equals(task.getProjectCode(), String.valueOf(request.getProjectCode()))
                    || (create && !"-1".equals(task.getStatus())))) {
                throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
            }
        }
        boolean streaming = (sync && isRealtimeConfig(syncDraft(request.getDraftJson())))
                || containsRealtimeSyncNode(request.getTaskDefinitionList());
        boolean savedRealtime = task != null && sync && isRealtimeTask(task);
        if (!streaming && !savedRealtime) {
            return false;
        }
        if (!sync) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        boolean canEdit = task != null && SecurityUtils.hasPermi("dpp:realTimeDbSync:edit");
        if (!canEdit && (!SecurityUtils.hasPermi("dpp:realTimeDbSync:add")
                || (task != null && !Objects.equals(task.getCreatorId(), SecurityUtils.getUserId())))) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        if (task == null) {
            return true;
        }
        // 首次创建和仅有新增权限的操作都只能补齐无节点的预建草稿。
        if ((create || !canEdit || (savedRealtime && !hasSyncDefinition(task))) && !isUnconfiguredDraft(task)) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        // 确认项目及操作权限后再提示模式不符，避免通过错误信息探测其他任务。
        if (streaming != savedRealtime) {
            throw new ServiceException("dpp.sync.modeMismatch", "同步方式与原任务不一致，请从对应的整库实时或整库离线入口重新打开任务");
        }
        return true;
    }

    private boolean hasSyncDefinition(DppEtlTaskDO task) {
        return task.getDsId() != null && task.getDsId() != 0L;
    }

    private boolean isUnconfiguredDraft(DppEtlTaskDO task) {
        return "-1".equals(task.getStatus()) && !hasSyncDefinition(task)
                && CollectionUtils.isEmpty(getTaskNodeRelList(BeanUtils.toBean(task, DppEtlTaskRespVO.class)));
    }

    private void checkSyncTaskDetail(DppEtlTaskDO task) {
        if (task == null) {
            throw new ServiceException("任务不存在");
        }
        if ("5".equals(task.getType())) {
            realtimePlanner.checkQueryProject(task.getProjectId(), task.getProjectCode());
            if (!canViewRealtimeConfig() && isRealtimeTask(task)
                    && !(SecurityUtils.hasPermi("dpp:realTimeDbSync:add")
                    && Objects.equals(task.getCreatorId(), SecurityUtils.getUserId()) && isUnconfiguredDraft(task))) {
                throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
            }
        }
    }

    @Override
    public DppEtlDbSyncTaskRespVO getDbSyncTask(Long id) {
        DppEtlTaskDO dppEtlTaskDO = dppEtlTaskMapper.getDbSyncTaskById(id);
        checkSyncTaskDetail(dppEtlTaskDO);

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
        bean.setTaskDefinitionList(removeDuplicateById(etlNodeLogRespVOList, type));
        if ("5".equals(type)) {
            JSONObject draft = syncDraft(bean.getDraftJson());
            if (isRealtimeConfig(draft) && draft.get("formState") instanceof JSONObject) {
                RealtimeSyncConfig.fillInputDefaults(draft.getJSONObject("formState"));
                bean.setDraftJson(draft.toJSONString());
            }
            RealtimeSyncConfig.fillNodeDefaults(bean.getTaskDefinitionList());
        }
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
        Set<Long> checkedProjects = new HashSet<>();
        for (DppEtlTaskDO taskDO : remainingIds.isEmpty() ? Collections.<DppEtlTaskDO>emptyList() : baseMapper.selectBatchIds(remainingIds)) {
            if ("5".equals(taskDO.getType()) && checkedProjects.add(taskDO.getProjectId())) {
                realtimePlanner.checkQueryProject(taskDO.getProjectId(), taskDO.getProjectCode());
            }
            if ("5".equals(taskDO.getType()) && isRealtimeTask(taskDO)) {
                if (!SecurityUtils.hasPermi("dpp:realTimeDbSync:remove")
                        || hasPendingSyncOperation(taskDO)
                        || hasActiveSyncInstance(taskDO)) {
                    throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
                }
            }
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

    private DppEtlTaskDO lockShellTask(DppEtlTaskDO task) {
        if (!DppShellTaskService.isShellTask(task)) {
            return task;
        }
        DppEtlTaskDO locked = dppEtlTaskMapper.selectByIdForUpdate(task.getId());
        if (locked == null) {
            throw new ServiceException("dpp.shell.taskMissing", "The Shell task does not exist.");
        }
        checkShellProjectAccess(locked);
        return locked;
    }

    private void checkShellDefinitionAccess(DppEtlNewNodeSaveReqVO request) {
        if (TaskConverter.isPythonScript(request.getType(), request.getDraftJson())) {
            return;
        }
        String draft = request.getDraftJson();
        boolean shell = JSON.isValidObject(draft) && "6".equals(JSON.parseObject(draft).getString("datasourceType"));
        if (!shell && StringUtils.isNotBlank(request.getTaskDefinitionList())) {
            shell = JSON.parseArray(request.getTaskDefinitionList()).stream().map(JSONObject.class::cast)
                    .anyMatch(node -> "SHELL".equalsIgnoreCase(node.getString("taskType"))
                            || TaskComponentTypeEnum.SHELL_DEV.getCode().equals(node.getString("componentType")));
        }
        if (shell && (request.getProjectId() == null || request.getProjectCode() == null
                || !attProjectApi.hasCurrentUserProjectAccess(request.getProjectId())
                || !request.getProjectId().equals(attProjectApi.getProjectIdByProjectCode(request.getProjectCode().toString())))) {
            throw new ServiceException("dpp.shell.projectInaccessible", "The Shell project does not exist or you do not have access.");
        }
    }

    private void checkShellProjectAccess(DppEtlTaskDO task) {
        if (DppShellTaskService.isShellTask(task) && !attProjectApi.hasCurrentUserProjectAccess(task.getProjectId())) {
            throw new ServiceException("dpp.shell.taskInaccessible", "The Shell task does not exist or you do not have access.");
        }
    }

    private DppEtlTaskDO getTaskForDefinitionSave(DppEtlNewNodeSaveReqVO request) {
        // Python 并发保存须先锁任务，再读取计划和版本快照。
        if (TaskConverter.isPythonScript(request.getType(), request.getDraftJson())) {
            return lockPythonTask(JSONUtils.convertToLong(request.getId()));
        }
        Long id = JSONUtils.convertToLong(request.getId());
        DppEtlTaskDO task = dppEtlTaskMapper.selectById(id);
        if (task == null) {
            throw new ServiceException("任务不存在");
        }
        checkShellProjectAccess(task);
        String scriptType = DppTaskTypeEnum.DATA_DEVELOPMENT.getValue();
        if (scriptType.equals(task.getType()) || scriptType.equals(request.getType())) {
            task = dppEtlTaskMapper.selectByIdForUpdate(id);
            if (task == null) {
                throw new ServiceException("数据开发任务不存在");
            }
            if (!scriptType.equals(task.getType())
                    || (request.getType() != null && !scriptType.equals(request.getType()))
                    || (request.getProjectId() != null && !Objects.equals(task.getProjectId(), request.getProjectId()))
                    || (request.getProjectCode() != null
                            && !Objects.equals(task.getProjectCode(), request.getProjectCode().toString()))) {
                throw new ServiceException("不能变更数据开发任务的类型或所属项目");
            }
            request.setType(scriptType);
            request.setProjectId(task.getProjectId());
            request.setProjectCode(JSONUtils.convertToLong(task.getProjectCode()));
        }
        return task;
    }

    private void validateTaskResources(DppEtlTaskDO task, Set<Long> checked) {
        if (task == null || !checked.add(task.getId())) {
            return;
        }
        if (DppTaskTypeEnum.DATA_DEVELOPMENT.getValue().equals(task.getType())) {
            taskResources.validate(task);
        } else if (DppTaskTypeEnum.JOB.getValue().equals(task.getType())) {
            for (DppEtlNodeRespVO node : getDppEtlTaskById(task.getId()).getTaskDefinitionList()) {
                JSONObject params = JSONObject.parseObject(node.getParameters());
                Long subTaskId = params == null ? null : params.getLong("subTaskId");
                if (subTaskId != null) {
                    validateTaskResources(dppEtlTaskMapper.selectById(subTaskId), checked);
                }
            }
        }
    }

}
