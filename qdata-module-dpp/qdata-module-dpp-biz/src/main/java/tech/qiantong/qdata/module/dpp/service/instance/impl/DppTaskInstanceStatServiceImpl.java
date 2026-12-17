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

package tech.qiantong.qdata.module.dpp.service.instance.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.CommandType;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectRespDTO;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlTaskRespDTO;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskExecuteEngineEnum;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskSchedulerEnum;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskTriggerTypeEnum;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskTypeEnum;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatPageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatSaveReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.instance.DppTaskInstanceStatDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskInstanceMapper;
import tech.qiantong.qdata.module.dpp.dal.mapper.instance.DppTaskInstanceStatMapper;
import tech.qiantong.qdata.module.dpp.service.instance.IDppTaskInstanceStatService;
import tech.qiantong.qdata.redis.service.IRedisService;

import javax.annotation.Resource;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 任务实例统计Service业务层处理
 *
 * @author qdata
 * @date 2026-08-24
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DppTaskInstanceStatServiceImpl  extends ServiceImpl<DppTaskInstanceStatMapper,DppTaskInstanceStatDO> implements IDppTaskInstanceStatService {
    private static final String MANUAL_EXECUTOR_CACHE_PREFIX = "dpp:task-instance-stat:manual-executor:";
    private static final long MANUAL_EXECUTOR_CACHE_SECONDS = 300L;
    private static final String METRICS_CACHE_PREFIX = "dpp:task-instance-stat:metrics:";
    private static final long METRICS_CACHE_SECONDS = 60 * 60L;
    private static final Pattern READ_COUNT_PATTERN = Pattern.compile(
            "(?:输入数据量为|输入节点数据量为|Redis\\s*输入节点数据量为|Input\\s+row\\s+count|ODPS\\s+reader\\s+count|FTP\\s+file\\s+loaded\\s+to\\s+memory\\s+records)\\s*(?:[：:]\\s*)?([\\d,]+)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern WRITE_COUNT_PATTERN = Pattern.compile(
            "(?:输出数据量为|输出节点数据量为|写入完成[，,]\\s*总条数|write\\s+finished[，,]?\\s*(?:total|rows))\\s*(?:[：:]\\s*)?([\\d,]+)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern INPUT_MARKER_PATTERN = Pattern.compile(
            "METRIC_INPUT_COUNT\\s*[=:：]\\s*([\\d,]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern OUTPUT_MARKER_PATTERN = Pattern.compile(
            "METRIC_OUTPUT_COUNT\\s*[=:：]\\s*([\\d,]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOTAL_INPUT_MARKER_PATTERN = Pattern.compile(
            "METRIC_INPUT_COUNT_TOTAL\\s*[=:：]\\s*([\\d,]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOTAL_OUTPUT_MARKER_PATTERN = Pattern.compile(
            "METRIC_OUTPUT_COUNT_TOTAL\\s*[=:：]\\s*([\\d,]+)", Pattern.CASE_INSENSITIVE);

    @Resource
    private DppTaskInstanceStatMapper dppTaskInstanceStatMapper;

    @Resource
    private DppEtlTaskInstanceMapper dppEtlTaskInstanceMapper;

    @Resource
    private IAttProjectApi attProjectApi;

    @Resource
    private IRedisService redisService;

    @Override
    public PageResult<DppTaskInstanceStatDO> getDppTaskInstanceStatPage(DppTaskInstanceStatPageReqVO pageReqVO) {
        return dppTaskInstanceStatMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDppTaskInstanceStat(DppTaskInstanceStatSaveReqVO createReqVO) {
        DppTaskInstanceStatDO dictType = BeanUtils.toBean(createReqVO, DppTaskInstanceStatDO.class);
        dppTaskInstanceStatMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDppTaskInstanceStat(DppTaskInstanceStatSaveReqVO updateReqVO) {
        // 相关校验

        // 更新任务实例统计
        DppTaskInstanceStatDO updateObj = BeanUtils.toBean(updateReqVO, DppTaskInstanceStatDO.class);
        return dppTaskInstanceStatMapper.updateById(updateObj);
    }
    @Override
    public int removeDppTaskInstanceStat(Collection<Long> idList) {
        // 批量删除任务实例统计
        return dppTaskInstanceStatMapper.deleteBatchIds(idList);
    }

    @Override
    public DppTaskInstanceStatDO getDppTaskInstanceStatById(Long id) {
        return dppTaskInstanceStatMapper.selectById(id);
    }

    @Override
    public List<DppTaskInstanceStatDO> getDppTaskInstanceStatList() {
        return dppTaskInstanceStatMapper.selectList();
    }

    @Override
    public Map<Long, DppTaskInstanceStatDO> getDppTaskInstanceStatMap() {
        List<DppTaskInstanceStatDO> dppTaskInstanceStatList = dppTaskInstanceStatMapper.selectList();
        return dppTaskInstanceStatList.stream()
                .collect(Collectors.toMap(
                        DppTaskInstanceStatDO::getId,
                        dppTaskInstanceStatDO -> dppTaskInstanceStatDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public void cacheManualExecutor(String taskCode, Long executorId, String executorName) {
        if (StringUtils.isBlank(taskCode) || (executorId == null && StringUtils.isBlank(executorName))) {
            return;
        }
        JSONObject executor = new JSONObject();
        executor.put("executorId", executorId);
        executor.put("executorName", executorName);
        redisService.set(manualExecutorCacheKey(taskCode), executor.toJSONString(), MANUAL_EXECUTOR_CACHE_SECONDS);
    }

    @Override
    public void clearManualExecutor(String taskCode) {
        if (StringUtils.isNotBlank(taskCode)) {
            redisService.delete(manualExecutorCacheKey(taskCode));
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void syncTaskInstanceStat(DppEtlTaskInstanceDO taskInstance,
                                     DppEtlTaskRespDTO task,
                                     ProcessInstance processInstance) {
        if (taskInstance == null) {
            return;
        }
        DppTaskTypeEnum taskType = DppTaskTypeEnum.getByValue(taskInstance.getTaskType());
        if (taskType == null || !taskType.supportsInstanceStatistics()) {
            return;
        }

        // 统计表统一使用 DPP 任务实例主键：执行器型任务为本地长 ID，DS 原生任务为 DS 实例 ID。
        String instanceId = String.valueOf(taskInstance.getId());
        DppTaskInstanceStatDO existing = findExistingStat(taskInstance, instanceId);
        DppTaskInstanceStatDO legacy = findLegacyStat(taskInstance, instanceId, existing);
        mergeMissingFields(existing, legacy);

        DppTaskInstanceStatDO stat = new DppTaskInstanceStatDO();
        stat.setProjectId(taskInstance.getProjectId() == null ? null : String.valueOf(taskInstance.getProjectId()));
        stat.setProjectName(resolveProjectName(taskInstance, processInstance));
        stat.setTaskId(taskInstance.getTaskId() == null ? null : String.valueOf(taskInstance.getTaskId()));
        stat.setTaskName(task == null ? taskInstance.getName() : task.getName());
        stat.setTaskType(taskType.getValue());
        stat.setInstanceId(instanceId);
        // 状态回调可能乱序到达。一次执行的开始/结束时间只允许单向补齐，
        // 不能用后来的 DS 查询结果把已经记录的本次执行时间覆盖掉。
        Date startTime = existing != null && existing.getStartTime() != null
                ? existing.getStartTime() : taskInstance.getStartTime();
        Date endTime = existing != null && existing.getEndTime() != null
                ? existing.getEndTime() : taskInstance.getEndTime();
        stat.setStartTime(startTime);
        stat.setEndTime(endTime);
        stat.setDuration(calculateDurationSeconds(startTime, endTime));
        // 数据开发和作业是 DS 原生流程，不经过 Spark/Flink/DataX 执行器，执行引擎应保持为空，不能用 Spark 默认值冒充。
        String executeEngine = resolveExecuteEngine(taskType, task);
        stat.setExecuteEngine(executeEngine);
        stat.setScheduler(DppTaskSchedulerEnum.DOLPHIN_SCHEDULER.getValue());
        stat.setTriggerType(resolveTriggerType(processInstance, taskInstance.getCommandType()).getValue());
        JSONObject cachedMetrics = readCachedMetrics(instanceId);
        Long cachedReadCount = cachedMetrics == null ? null : cachedMetrics.getLong("readCount");
        Long cachedWriteCount = cachedMetrics == null ? null : cachedMetrics.getLong("writeCount");
        stat.setReadCount(existing != null && existing.getReadCount() != null
                ? existing.getReadCount() : cachedReadCount);
        stat.setWriteCount(existing != null && existing.getWriteCount() != null
                ? existing.getWriteCount() : cachedWriteCount);
        stat.setDescription(task == null ? null : task.getDescription());
        fillExecutor(stat, existing, taskInstance, processInstance);
        stat.setUpdateTime(new Date());
        stat.setUpdateBy(taskInstance.getUpdateBy());
        stat.setUpdatorId(taskInstance.getUpdatorId());

        if (existing != null) {
            stat.setId(existing.getId());
            dppTaskInstanceStatMapper.updateById(stat);
            // MyBatis 默认不更新 null 字段，显式清除旧版本误写的 Spark 值。
            if (executeEngine == null) {
                dppTaskInstanceStatMapper.update(null, Wrappers.lambdaUpdate(DppTaskInstanceStatDO.class)
                        .set(DppTaskInstanceStatDO::getExecuteEngine, null)
                        .eq(DppTaskInstanceStatDO::getId, existing.getId()));
            }
            removeLegacyDuplicate(taskInstance, instanceId, existing.getId());
            if (cachedMetrics != null) {
                clearCachedMetrics(instanceId);
            }
            refreshRelatedJobMetrics(taskInstance);
            return;
        }

        stat.setValidFlag(Boolean.TRUE);
        stat.setDelFlag(Boolean.FALSE);
        stat.setCreateTime(taskInstance.getCreateTime() == null ? new Date() : taskInstance.getCreateTime());
        stat.setCreateBy(taskInstance.getCreateBy());
        stat.setCreatorId(taskInstance.getCreatorId());
        dppTaskInstanceStatMapper.insert(stat);
        if (cachedMetrics != null) {
            clearCachedMetrics(instanceId);
        }
        refreshRelatedJobMetrics(taskInstance);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void updateTaskInstanceMetrics(Long schedulerInstanceId, String logContent) {
        if (schedulerInstanceId == null || StringUtils.isBlank(logContent)) {
            return;
        }
        Long readCount = sumMetric(logContent, READ_COUNT_PATTERN);
        Long writeCount = sumMetric(logContent, WRITE_COUNT_PATTERN);
        // 新版执行器会写入明确的指标标记；存在标记时优先使用标记，避免与兼容性日志重复累加。
        Long markedReadCount = sumMetric(logContent, INPUT_MARKER_PATTERN);
        Long markedWriteCount = sumMetric(logContent, OUTPUT_MARKER_PATTERN);
        Long totalMarkedReadCount = sumMetric(logContent, TOTAL_INPUT_MARKER_PATTERN);
        Long totalMarkedWriteCount = sumMetric(logContent, TOTAL_OUTPUT_MARKER_PATTERN);
        if (markedReadCount != null) {
            readCount = markedReadCount;
        }
        if (markedWriteCount != null) {
            writeCount = markedWriteCount;
        }
        // 整库同步并行表日志可能乱序或丢片段，执行器结束时发送一次权威总量。
        if (totalMarkedReadCount != null) {
            readCount = totalMarkedReadCount;
        }
        if (totalMarkedWriteCount != null) {
            writeCount = totalMarkedWriteCount;
        }
        if (readCount == null && writeCount == null) {
            log.warn("未从流程日志提取输入/输出数据量，schedulerInstanceId={}, logLength={}",
                    schedulerInstanceId, logContent.length());
            return;
        }
        String instanceId = String.valueOf(schedulerInstanceId);
        List<DppTaskInstanceStatDO> stats = dppTaskInstanceStatMapper.selectByInstanceId(instanceId);
        if (stats.isEmpty()) {
            JSONObject metrics = new JSONObject();
            metrics.put("readCount", readCount);
            metrics.put("writeCount", writeCount);
            redisService.set(metricsCacheKey(instanceId), metrics.toJSONString(), METRICS_CACHE_SECONDS);
            log.warn("任务实例统计记录尚未创建，暂存输入/输出数据量，schedulerInstanceId={}, readCount={}, writeCount={}",
                    schedulerInstanceId, readCount, writeCount);
            return;
        }
        DppTaskInstanceStatDO metrics = new DppTaskInstanceStatDO();
        // 某些组件只上报输入或输出其中一项，不能用 null 覆盖另一项已有值。
        if (readCount != null) {
            metrics.setReadCount(readCount);
        }
        if (writeCount != null) {
            metrics.setWriteCount(writeCount);
        }
        metrics.setUpdateTime(new Date());
        dppTaskInstanceStatMapper.update(metrics, Wrappers.lambdaUpdate(DppTaskInstanceStatDO.class)
                .eq(DppTaskInstanceStatDO::getInstanceId, instanceId));
        DppEtlTaskInstanceDO taskInstance = dppEtlTaskInstanceMapper.selectById(schedulerInstanceId);
        refreshRelatedJobMetrics(taskInstance);
    }

    /**
     * 作业是编排任务，自身没有输入/输出组件。其数据量按所有非作业子流程实例汇总，
     * 并在任一子实例指标变化时向上刷新父作业，避免只在根作业结束时取到旧值。
     */
    private void refreshRelatedJobMetrics(DppEtlTaskInstanceDO taskInstance) {
        if (taskInstance == null) {
            return;
        }
        if (DppTaskTypeEnum.JOB.getValue().equals(taskInstance.getTaskType())) {
            refreshJobMetrics(taskInstance.getId());
        }
        Long parentInstanceId = taskInstance.getParentTaskInstanceId();
        Set<Long> visited = new HashSet<>();
        while (parentInstanceId != null && visited.add(parentInstanceId)) {
            DppEtlTaskInstanceDO parent = dppEtlTaskInstanceMapper.selectById(parentInstanceId);
            if (parent == null) {
                return;
            }
            if (DppTaskTypeEnum.JOB.getValue().equals(parent.getTaskType())) {
                refreshJobMetrics(parent.getId());
            }
            parentInstanceId = parent.getParentTaskInstanceId();
        }
    }

    private void refreshJobMetrics(Long jobInstanceId) {
        if (jobInstanceId == null) {
            return;
        }
        ArrayDeque<Long> pending = new ArrayDeque<>();
        Set<Long> visited = new HashSet<>();
        List<DppEtlTaskInstanceDO> descendants = new ArrayList<>();
        pending.add(jobInstanceId);
        visited.add(jobInstanceId);
        while (!pending.isEmpty()) {
            Long parentId = pending.removeFirst();
            List<DppEtlTaskInstanceDO> children = dppEtlTaskInstanceMapper.selectList(
                    Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                            .eq(DppEtlTaskInstanceDO::getParentTaskInstanceId, parentId));
            for (DppEtlTaskInstanceDO child : children) {
                if (child.getId() != null && visited.add(child.getId())) {
                    descendants.add(child);
                    pending.addLast(child.getId());
                }
            }
        }

        long readCount = 0L;
        long writeCount = 0L;
        boolean hasReadCount = false;
        boolean hasWriteCount = false;
        for (DppEtlTaskInstanceDO descendant : descendants) {
            // 嵌套作业会继续遍历其子流程；跳过作业自身的汇总记录，避免重复累加。
            if (DppTaskTypeEnum.JOB.getValue().equals(descendant.getTaskType())) {
                continue;
            }
            List<DppTaskInstanceStatDO> childStats = dppTaskInstanceStatMapper.selectByInstanceId(
                    String.valueOf(descendant.getId()));
            if (childStats.isEmpty()) {
                continue;
            }
            DppTaskInstanceStatDO childStat = childStats.get(0);
            if (childStat.getReadCount() != null) {
                readCount += childStat.getReadCount();
                hasReadCount = true;
            }
            if (childStat.getWriteCount() != null) {
                writeCount += childStat.getWriteCount();
                hasWriteCount = true;
            }
        }
        if (!hasReadCount && !hasWriteCount) {
            return;
        }
        DppTaskInstanceStatDO metrics = new DppTaskInstanceStatDO();
        if (hasReadCount) {
            metrics.setReadCount(readCount);
        }
        if (hasWriteCount) {
            metrics.setWriteCount(writeCount);
        }
        metrics.setUpdateTime(new Date());
        dppTaskInstanceStatMapper.update(metrics, Wrappers.lambdaUpdate(DppTaskInstanceStatDO.class)
                .eq(DppTaskInstanceStatDO::getInstanceId, String.valueOf(jobInstanceId)));
    }

    private String resolveProjectName(DppEtlTaskInstanceDO taskInstance, ProcessInstance processInstance) {
        if (processInstance != null && StringUtils.isNotBlank(processInstance.getProjectName())) {
            return processInstance.getProjectName();
        }
        if (StringUtils.isBlank(taskInstance.getProjectCode())) {
            return null;
        }
        AttProjectRespDTO project = attProjectApi.getProjectByProjectCode(taskInstance.getProjectCode());
        return project == null ? null : project.getName();
    }

    private String resolveExecuteEngine(DppTaskTypeEnum taskType, DppEtlTaskRespDTO task) {
        if (taskType == DppTaskTypeEnum.DATA_DEVELOPMENT || taskType == DppTaskTypeEnum.JOB) {
            return null;
        }
        DppTaskExecuteEngineEnum defaultEngine = taskType == DppTaskTypeEnum.REAL_TIME
                ? DppTaskExecuteEngineEnum.FLINK : DppTaskExecuteEngineEnum.SPARK;
        if (task == null || StringUtils.isBlank(task.getDraftJson())) {
            return defaultEngine.getValue();
        }
        try {
            String executeEngine = JSONObject.parseObject(task.getDraftJson()).getString("taskType");
            DppTaskExecuteEngineEnum engine = DppTaskExecuteEngineEnum.getByValue(executeEngine);
            if (engine != null) {
                return engine.getValue();
            }
            log.warn("任务执行引擎未配置或不支持，使用默认引擎，taskId={}, taskType={}, executeEngine={}, defaultEngine={}",
                    task.getId(), taskType.getValue(), executeEngine, defaultEngine.getValue());
            return defaultEngine.getValue();
        } catch (Exception e) {
            log.warn("解析任务执行引擎失败，taskId={}, taskType={}",
                    task.getId(), taskType.getValue(), e);
            return defaultEngine.getValue();
        }
    }

    private DppTaskTriggerTypeEnum resolveTriggerType(ProcessInstance processInstance, String commandTypeCode) {
        CommandType commandType = processInstance == null ? null : processInstance.getCommandType();
        if (commandType == null && StringUtils.isNotBlank(commandTypeCode)) {
            try {
                commandType = CommandType.of(Integer.valueOf(commandTypeCode));
            } catch (Exception ignored) {
                return DppTaskTriggerTypeEnum.UNKNOWN;
            }
        }
        return DppTaskTriggerTypeEnum.fromCommandType(commandType);
    }

    private void fillExecutor(DppTaskInstanceStatDO stat,
                              DppTaskInstanceStatDO existing,
                              DppEtlTaskInstanceDO taskInstance,
                              ProcessInstance processInstance) {
        if (processInstance != null
                && (processInstance.getExecutorId() != null || StringUtils.isNotBlank(processInstance.getExecutorName()))) {
            stat.setExecutorId(processInstance.getExecutorId() == null
                    ? existing == null ? null : existing.getExecutorId()
                    : String.valueOf(processInstance.getExecutorId()));
            stat.setExecutorName(StringUtils.isBlank(processInstance.getExecutorName())
                    ? existing == null ? null : existing.getExecutorName()
                    : processInstance.getExecutorName());
            return;
        }
        if (existing != null && (StringUtils.isNotBlank(existing.getExecutorId())
                || StringUtils.isNotBlank(existing.getExecutorName()))) {
            stat.setExecutorId(existing.getExecutorId());
            stat.setExecutorName(existing.getExecutorName());
            return;
        }
        if (!isManualTrigger(processInstance, taskInstance.getCommandType())) {
            return;
        }
        String executorJson = redisService.get(manualExecutorCacheKey(taskInstance.getTaskCode()));
        if (StringUtils.isBlank(executorJson)) {
            return;
        }
        try {
            JSONObject executor = JSONObject.parseObject(executorJson);
            Long executorId = executor.getLong("executorId");
            stat.setExecutorId(executorId == null ? null : String.valueOf(executorId));
            stat.setExecutorName(executor.getString("executorName"));
        } finally {
            clearManualExecutor(taskInstance.getTaskCode());
        }
    }

    private boolean isManualTrigger(ProcessInstance processInstance, String commandTypeCode) {
        return resolveTriggerType(processInstance, commandTypeCode) == DppTaskTriggerTypeEnum.MANUAL;
    }

    private Long calculateDurationSeconds(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            return null;
        }
        return Math.max(0L, (endTime.getTime() - startTime.getTime()) / 1000L);
    }

    /**
     * 兼容历史数据：先按规范 ID 查找，再按旧版本写入的本地回调 ID 查找。
     */
    private DppTaskInstanceStatDO findExistingStat(DppEtlTaskInstanceDO taskInstance, String instanceId) {
        List<DppTaskInstanceStatDO> existingList = dppTaskInstanceStatMapper.selectByInstanceId(instanceId);
        if (!existingList.isEmpty()) {
            return existingList.get(0);
        }
        String legacyInstanceId = taskInstance.getDsId() == null ? null : String.valueOf(taskInstance.getDsId());
        if (StringUtils.isNotBlank(legacyInstanceId) && !StringUtils.equals(instanceId, legacyInstanceId)) {
            existingList = dppTaskInstanceStatMapper.selectByInstanceId(legacyInstanceId);
            if (!existingList.isEmpty()) {
                return existingList.get(0);
            }
        }
        return null;
    }

    private DppTaskInstanceStatDO findLegacyStat(DppEtlTaskInstanceDO taskInstance,
                                                 String instanceId,
                                                 DppTaskInstanceStatDO existing) {
        String legacyInstanceId = String.valueOf(taskInstance.getId());
        if (StringUtils.equals(instanceId, legacyInstanceId)) {
            return null;
        }
        List<DppTaskInstanceStatDO> legacyList = dppTaskInstanceStatMapper.selectByInstanceId(legacyInstanceId);
        for (DppTaskInstanceStatDO legacy : legacyList) {
            if (existing == null || !legacy.getId().equals(existing.getId())) {
                return legacy;
            }
        }
        return null;
    }

    /** 两条历史记录合并时，优先保留已有数据量和执行人。 */
    private void mergeMissingFields(DppTaskInstanceStatDO target, DppTaskInstanceStatDO source) {
        if (target == null || source == null) {
            return;
        }
        if (target.getReadCount() == null) {
            target.setReadCount(source.getReadCount());
        }
        if (target.getWriteCount() == null) {
            target.setWriteCount(source.getWriteCount());
        }
        if (StringUtils.isBlank(target.getExecutorId())) {
            target.setExecutorId(source.getExecutorId());
        }
        if (StringUtils.isBlank(target.getExecutorName())) {
            target.setExecutorName(source.getExecutorName());
        }
    }

    /**
     * 同一次执行历史上可能已经产生过规范 ID 和本地回调 ID 两条记录，保留规范记录并删除旧记录。
     */
    private void removeLegacyDuplicate(DppEtlTaskInstanceDO taskInstance, String instanceId, Long retainedId) {
        String legacyInstanceId = String.valueOf(taskInstance.getId());
        if (StringUtils.equals(instanceId, legacyInstanceId)) {
            return;
        }
        List<DppTaskInstanceStatDO> legacyList = dppTaskInstanceStatMapper.selectByInstanceId(legacyInstanceId);
        for (DppTaskInstanceStatDO legacy : legacyList) {
            if (!legacy.getId().equals(retainedId)) {
                dppTaskInstanceStatMapper.deleteById(legacy.getId());
            }
        }
    }

    private Long sumMetric(String logContent, Pattern pattern) {
        Matcher matcher = pattern.matcher(logContent);
        long total = 0L;
        boolean found = false;
        while (matcher.find()) {
            found = true;
            total += Long.parseLong(matcher.group(1).replace(",", ""));
        }
        return found ? total : null;
    }

    private JSONObject readCachedMetrics(String instanceId) {
        String value = redisService.get(metricsCacheKey(instanceId));
        return StringUtils.isBlank(value) ? null : JSONObject.parseObject(value);
    }

    private void clearCachedMetrics(String instanceId) {
        redisService.delete(metricsCacheKey(instanceId));
    }

    private String metricsCacheKey(String instanceId) {
        return METRICS_CACHE_PREFIX + instanceId;
    }

    private String manualExecutorCacheKey(String taskCode) {
        return MANUAL_EXECUTOR_CACHE_PREFIX + taskCode;
    }


        /**
         * 导入任务实例统计数据
         *
         * @param importExcelList 任务实例统计数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDppTaskInstanceStat(List<DppTaskInstanceStatRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DppTaskInstanceStatRespVO respVO : importExcelList) {
                try {
                    DppTaskInstanceStatDO dppTaskInstanceStatDO = BeanUtils.toBean(respVO, DppTaskInstanceStatDO.class);
                    Long dppTaskInstanceStatId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dppTaskInstanceStatId != null) {
                            DppTaskInstanceStatDO existingDppTaskInstanceStat = dppTaskInstanceStatMapper.selectById(dppTaskInstanceStatId);
                            if (existingDppTaskInstanceStat != null) {
                                dppTaskInstanceStatMapper.updateById(dppTaskInstanceStatDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dppTaskInstanceStatId + " 的任务实例统计记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dppTaskInstanceStatId + " 的任务实例统计记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DppTaskInstanceStatDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dppTaskInstanceStatId);
                        DppTaskInstanceStatDO existingDppTaskInstanceStat = dppTaskInstanceStatMapper.selectOne(queryWrapper);
                        if (existingDppTaskInstanceStat == null) {
                            dppTaskInstanceStatMapper.insert(dppTaskInstanceStatDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dppTaskInstanceStatId + " 的任务实例统计记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dppTaskInstanceStatId + " 的任务实例统计记录已存在。");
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
}
