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
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DSExecuteDTO;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskInstance;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlExecutorService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.api.seatunnel.api.job.StJobInfoRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StStopJobReqDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StStopJobRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StSubmitJobReqDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StSubmitJobRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.job.IDsSeatunnelJobService;
import tech.qiantong.qdata.api.seatunnel.api.log.StLogFileRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.log.IDsSeatunnelLogService;
import tech.qiantong.qdata.api.seatunnel.api.service.monitor.IDsSeatunnelMonitorService;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.*;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.DateUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.api.cat.dto.AttTaskCatReqDTO;
import tech.qiantong.qdata.module.att.api.cat.dto.AttTaskCatRespDTO;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.att.api.service.cat.IAttTaskCatApiService;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.api.etl.dto.*;
import tech.qiantong.qdata.module.dpp.api.service.etl.DppEtlTaskInstanceService;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlJobInstanceDetailRespVO.Node;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.convert.etl.DppEtlJobInstanceConvert;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.*;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskInstanceMapper;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskMapper;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ConfFeature;
import tech.qiantong.qdata.module.dpp.service.etl.*;
import tech.qiantong.qdata.module.dpp.service.etl.sync.RealtimeSyncConfig;
import tech.qiantong.qdata.module.dpp.service.etl.sync.RealtimeSyncPlanner;
import tech.qiantong.qdata.module.dpp.service.instance.IDppTaskInstanceStatService;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import tech.qiantong.qdata.module.dpp.utils.ds.component.dbSync.AllDBSyncComponent;
import tech.qiantong.qdata.redis.service.IRedisService;
import tech.qiantong.qdata.module.system.service.ISysUserService;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

import static tech.qiantong.qdata.common.core.domain.AjaxResult.error;
import static tech.qiantong.qdata.common.core.domain.AjaxResult.success;

/**
 * Data Integration Task Instance Service business layer processing
 *
 * @author qdata
 * @date 2025-02-13
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DppEtlTaskInstanceServiceImpl extends ServiceImpl<DppEtlTaskInstanceMapper, DppEtlTaskInstanceDO> implements IDppEtlTaskInstanceService, DppEtlTaskInstanceService {
    private static final Pattern SCHEDULER_NAME_IN_LOG = Pattern.compile("dolphin[ _-]?scheduler", Pattern.CASE_INSENSITIVE);
    private static final Pattern LOG_LINE_PATTERN = Pattern.compile("^(?:\\[)?(\\d{4}-\\d{2}-\\d{2}\\s+)?(\\d{2}:\\d{2}:\\d{2}(?:\\.\\d{3})?)(?:\\])?\\s*(?:-|\\s)?\\s*(?:(?:\\[)?(INFO|WARN|ERROR|DEBUG)(?:\\])?)?\\s*(?:\\[([^\\]]+)\\])?\\s*(.*)$");
    /**
     * DolphinScheduler worker 日志格式：[INFO] yyyy-MM-dd HH:mm:ss.SSS - 日志内容。
     */
    private static final Pattern DS_LOG_LINE_PATTERN = Pattern.compile(
            "^\\s*\\[(?<level>INFO|WARN|ERROR|DEBUG)]\\s+"
                    + "(?<time>\\d{4}-\\d{2}-\\d{2}\\s+\\d{2}:\\d{2}:\\d{2}(?:[.,]\\d{3})?)"
                    + "\\s*(?:-\\s*)?(?<content>.*)$");
    // SeaTunnel 使用逗号分隔毫秒，级别后的 logger 和线程信息属于正文。
    private static final Pattern SEATUNNEL_LOG_LINE_PATTERN = Pattern.compile(
            "^\\s*(?<time>\\d{4}-\\d{2}-\\d{2}\\s+\\d{2}:\\d{2}:\\d{2},\\d{3})\\s+"
                    + "(?<level>TRACE|DEBUG|INFO|WARN|ERROR|FATAL)(?:\\s+|$)(?<content>.*)$");
    private static final Pattern JOB_LOG_FULL_TIME_PATTERN = Pattern.compile("^(\\d{4}-\\d{2}-\\d{2}\\s+\\d{2}:\\d{2}:\\d{2})(?:\\.(\\d{1,3}))?$");
    private static final Pattern JOB_LOG_TIME_ONLY_PATTERN = Pattern.compile("^(\\d{2}:\\d{2}:\\d{2})(?:\\.(\\d{1,3}))?$");
    static final List<String> SYNC_STARTING_STATUSES = Collections.unmodifiableList(Arrays.asList("0", "12", "14", "17"));
    private static final Set<String> LOCAL_RUNNING_STATUSES = new HashSet<>(Arrays.asList("0", "1", "2", "4", "12", "14", "15", "17"));
    private static final long DS_STATUS_SYNC_INTERVAL_MILLIS = TimeUnit.SECONDS.toMillis(10);
    private static final int MAX_DS_STATUS_SYNC_COUNT_PER_PAGE = 20;
    private static final String JOB_METRICS_LOCK_KEY = "dpp:etl:job-metrics:refresh-lock";
    private static final long JOB_METRICS_LOCK_TTL_SECONDS = 120;
    private static final long JOB_METRICS_END_WINDOW_MILLIS = TimeUnit.SECONDS.toMillis(30);
    private static final long CONTROL_CONFIRM_MILLIS = TimeUnit.MINUTES.toMillis(1);
    private int pendingJobCursor;

    @Resource
    private DppEtlTaskInstanceMapper dppEtlTaskInstanceMapper;

    @Resource
    private IAttProjectApi attProjectApi;

    @Resource
    private IAttTaskCatApiService attTaskCatApiService;

    @Resource
    private ISysUserService sysUserService;

    @Resource
    private IDaDatasourceApiService daDatasourceApiService;

    @Resource
    private IDppEtlTaskService dppEtlTaskService;

    @Resource
    private IDppEtlTaskLogService dppEtlTaskLogService;

    @Resource
    private IDsEtlExecutorService dsEtlExecutorService;

    @Resource
    private IDsEtlTaskService dsEtlTaskService;

    @Resource
    private IDppEtlNodeInstanceService dppEtlTNodeInstanceService;

    @Resource
    private IRedisService redisService;

    @Resource
    private IDppEtlNodeLogService dppEtlNodeLogService;

    @Resource
    private DppEtlTaskMapper dppEtlTaskMapper;

    @Resource
    private IDppEtlTaskNodeRelService iDppEtlTaskNodeRelService;

    @Resource
    private IDppEtlTaskNodeRelLogService iDppEtlTaskNodeRelLogService;

    @Resource
    private RealtimeSyncPlanner realtimePlanner;

    @Resource
    private IDppTaskInstanceStatService dppTaskInstanceStatService;

    @Resource
    private IDsSeatunnelMonitorService seatunnelMonitorService;

    @Resource
    private IDsSeatunnelLogService seatunnelLogService;

    @Resource
    private IDsSeatunnelJobService seatunnelJobService;

    @Resource
    private IDppSeaTunnelConfService seaTunnelConfService;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Boolean pauseDBSyncTask(Long id) {
        return executeDBSyncTask(id, ExecuteType.PAUSE, "3");
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Boolean resumeDBSyncTask(Long id) {
        return executeDBSyncTask(id, ExecuteType.RECOVER_SUSPENDED_PROCESS, "1");
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Boolean stopDBSyncTask(Long id) {
        return executeDBSyncTask(id, ExecuteType.STOP, "5");
    }

    private boolean executeDBSyncTask(Long id, ExecuteType action, String status) {
        DppEtlTaskInstanceDO instance = getById(id);
        if (instance == null) {
            throw new ServiceException("dpp.sync.instance", "同步实例不存在或无权访问");
        }
        if (isStreamingInstance(instance)) {
            return controlRealtimeJob(instance, action);
        }
        checkSyncInstance(instance);
        if ("4".equals(instance.getTaskType())) {
            checkJobAccess(instance);
            if (!SecurityUtils.hasPermi("dpp:jobInstance:list") || !SecurityUtils.hasPermi("dpp:job:once")) {
                throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
            }
            if (action == ExecuteType.STOP && !StringUtils.equalsAny(instance.getStatus(), "0", "1", "2", "3", "12", "14")) {
                return false;
            }
        }
        boolean stopJob = "4".equals(instance.getTaskType()) && action == ExecuteType.STOP;
        DSExecuteDTO request = DSExecuteDTO.builder()
                .processInstanceId(stopJob && instance.getDsId() == null ? instance.getId() : instance.getDsId())
                .executeType(action)
                .build();
        DsStatusRespDTO response = dsEtlExecutorService.execute(request, instance.getProjectCode());
        if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
            return false;
        }
        // 作业停止请求被受理时，Master 仍可能在停止节点，终态由回调或 DS 状态同步确认。
        if (stopJob) {
            return true;
        }
        DppEtlTaskInstanceDO update = new DppEtlTaskInstanceDO();
        update.setId(id);
        update.setStatus(status);
        return updateById(update);
    }

    /** 同一作业恢复可能复用 JobId。控制与轮询均按读取时的实例、执行版本、轮次和状态更新。 */
    private LambdaUpdateWrapper<DppEtlTaskInstanceDO> executionCondition(DppEtlTaskInstanceDO instance, String status) {
        return Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getId, instance.getId())
                .eq(DppEtlTaskInstanceDO::getTaskVersion, instance.getTaskVersion())
                .eq(DppEtlTaskInstanceDO::getDsId, instance.getDsId())
                .eq(DppEtlTaskInstanceDO::getStatus, status)
                .eq(instance.getRunTimes() != null, DppEtlTaskInstanceDO::getRunTimes, instance.getRunTimes())
                .isNull(instance.getRunTimes() == null, DppEtlTaskInstanceDO::getRunTimes)
                .eq(instance.getJobId() != null, DppEtlTaskInstanceDO::getJobId, instance.getJobId())
                .isNull(instance.getJobId() == null, DppEtlTaskInstanceDO::getJobId);
    }

    static boolean validJobId(String jobId) {
        return jobId != null && jobId.matches("[1-9][0-9]{0,18}")
                && (jobId.length() < 19 || jobId.compareTo(String.valueOf(Long.MAX_VALUE)) <= 0);
    }

    private boolean controlRealtimeJob(DppEtlTaskInstanceDO instance, ExecuteType action) {
        realtimePlanner.checkProject(instance.getProjectId(), instance.getProjectCode());
        if (!SecurityUtils.hasPermi("dpp:realTimeDbSync:edit")
                && !SecurityUtils.hasPermi("dppSynchronizeTask:instance:actions")) {
            throw new ServiceException("dpp.sync.instance", "同步实例不存在或无权访问");
        }
        String status = instance.getStatus();
        boolean pause = action == ExecuteType.PAUSE;
        boolean resume = action == ExecuteType.RECOVER_SUSPENDED_PROCESS;
        boolean retryStop = action == ExecuteType.STOP && "4".equals(status) && confirmationDue(instance);
        if (instance.getDsId() == null || instance.getDsId() <= 0 || instance.getTaskVersion() == null
                || (pause && !"1".equals(status)) || (resume && !"3".equals(status))
                || (!pause && !resume && !retryStop && (action != ExecuteType.STOP || !StringUtils.equalsAny(status, "0", "1", "3", "12")))) {
            throw new ServiceException("dpp.sync.control", "当前实例状态不允许此操作，请刷新后重试");
        }
        String jobId = instance.getJobId();
        if (StringUtils.isBlank(jobId)) {
            if (action != ExecuteType.STOP || "3".equals(status)) {
                throw new ServiceException("dpp.sync.control", "当前实例状态不允许此操作，请刷新后重试");
            }
            return stopBeforeSubmission(instance);
        }
        if (!validJobId(jobId)) {
            throw new ServiceException("dpp.sync.control", "当前实例状态不允许此操作，请刷新后重试");
        }
        // 保存点已完成时引擎作业已结束，不再向引擎发送取消请求。
        if (action == ExecuteType.STOP && "3".equals(status)) {
            return changeRealtimeStatus(instance, "5");
        }
        // 恢复与原保存点共用 JobId。仅在确认本次已运行后接受并发停止或重试停止。
        if (retryStop || (action == ExecuteType.STOP && "0".equals(status))) {
            StJobInfoRespDTO info;
            try {
                info = seatunnelMonitorService.jobInfo(jobId);
            } catch (RuntimeException e) {
                log.warn("停止前未能核实引擎状态，实例={}，异常类型={}", instance.getId(), e.getClass().getSimpleName());
                throw new ServiceException("dpp.sync.remote", "无法确认引擎操作结果，请核对作业状态");
            }
            if (info == null || !jobId.equals(info.getJobId()) || !"RUNNING".equalsIgnoreCase(info.getJobStatus())) {
                throw new ServiceException("dpp.sync.control", "当前实例状态不允许此操作，请刷新后重试");
            }
        }
        StSubmitJobReqDTO config = resume ? resumeConfiguration(instance) : null;
        String pending = pause ? "2" : resume ? "0" : "4";
        DppEtlTaskInstanceDO transition = DppEtlTaskInstanceDO.builder().status(pending).build();
        if (!saveRealtimeSample(instance, transition, false)) {
            throw new ServiceException("dpp.sync.control", "当前实例状态不允许此操作，请刷新后重试");
        }
        return sendRealtimeControl(instance, transition, action, config);
    }

    private boolean confirmationDue(DppEtlTaskInstanceDO instance) {
        return instance.getUpdateTime() == null
                || System.currentTimeMillis() - instance.getUpdateTime().getTime() >= CONTROL_CONFIRM_MILLIS;
    }

    private boolean sendRealtimeControl(DppEtlTaskInstanceDO instance, DppEtlTaskInstanceDO transition,
                                        ExecuteType action, StSubmitJobReqDTO config) {
        String jobId = instance.getJobId();
        Long id = Long.valueOf(jobId);
        try {
            if (action == ExecuteType.RECOVER_SUSPENDED_PROCESS) {
                StSubmitJobRespDTO response = seatunnelJobService.resumeJob(id, config);
                if (response != null && jobId.equals(response.getJobId())) {
                    return true;
                }
            } else {
                StStopJobRespDTO response = action == ExecuteType.PAUSE ? seatunnelJobService.pauseJob(id)
                        : seatunnelJobService.stopJob(StStopJobReqDTO.builder().jobId(id).isStopWithSavePoint(false).force(false).build());
                if (response != null && id.equals(response.getJobId())) {
                    return true;
                }
            }
        } catch (HttpClientErrorException rejected) {
            // 仅在明确拒绝时还原。并发控制或轮询已推进状态的实例不能回退。
            rollbackRejectedControl(instance, transition, "4".equals(instance.getStatus()) ? "1" : instance.getStatus());
            throw new ServiceException("dpp.sync.rejected", "引擎已拒绝操作，请核对作业状态和权限");
        } catch (RuntimeException e) {
            log.warn("整库实时控制结果未确认，实例={}，操作={}，异常类型={}", instance.getId(), action, e.getClass().getSimpleName());
        }
        // 超时、空响应和不匹配的编号都交由原 JobId 的轮询确认，不能重发恢复。
        throw new ServiceException("dpp.sync.remote", "无法确认引擎操作结果，请核对作业状态");
    }

    private void rollbackRejectedControl(DppEtlTaskInstanceDO instance, DppEtlTaskInstanceDO transition, String previous) {
        update(DppEtlTaskInstanceDO.builder().status(previous).build(), executionCondition(instance, transition.getStatus())
                .eq(transition.getUpdateTime() != null, DppEtlTaskInstanceDO::getUpdateTime, transition.getUpdateTime()));
    }

    private boolean stopBeforeSubmission(DppEtlTaskInstanceDO instance) {
        ProcessInstance process = dsEtlTaskService.getProcessInstanceById(instance.getProjectCode(), instance.getDsId());
        if (!matchesExecution(instance, process)) {
            throw new ServiceException("dpp.sync.control", "当前实例状态不允许此操作，请刷新后重试");
        }
        DppEtlTaskInstanceDO transition = DppEtlTaskInstanceDO.builder().status("4").build();
        if (!saveRealtimeSample(instance, transition, false)) {
            // 回查 DS 时可能刚好补齐了 JobId。只允许转向同一次执行的真实引擎作业。
            DppEtlTaskInstanceDO current = getById(instance.getId());
            if (current != null && validJobId(current.getJobId()) && matchesExecution(current, process)
                    && Objects.equals(instance.getProjectId(), current.getProjectId())
                    && Objects.equals(instance.getRunTimes(), current.getRunTimes())
                    && Objects.equals(instance.getStartTime(), current.getStartTime()) && isStreamingInstance(current)) {
                return controlRealtimeJob(current, ExecuteType.STOP);
            }
            return false;
        }
        // 客户端已退出时保留停止意图，向调用方说明实际作业仍待确认。
        if (stoppingOrFinished(process)) {
            return true;
        }
        DSExecuteDTO request = DSExecuteDTO.builder().processInstanceId(instance.getDsId()).executeType(ExecuteType.STOP).build();
        try {
            DsStatusRespDTO result = dsEtlExecutorService.execute(request, instance.getProjectCode());
            if (result != null && Boolean.FALSE.equals(result.getSuccess())) {
                // 流程可能已在两次请求之间退出。此时仍需等候引擎作业编号，不能丢弃停止意图。
                ProcessInstance current = dsEtlTaskService.getProcessInstanceById(instance.getProjectCode(), instance.getDsId());
                if (!matchesExecution(instance, current)) {
                    return false;
                }
                if (stoppingOrFinished(current)) {
                    return true;
                }
                rollbackRejectedControl(instance, transition, instance.getStatus());
                return false;
            }
            return result != null && Boolean.TRUE.equals(result.getSuccess());
        } catch (ServiceException e) {
            throw e;
        } catch (RuntimeException e) {
            log.warn("停止调度流程结果未确认，实例={}，异常类型={}", instance.getId(), e.getClass().getSimpleName());
            return false;
        }
    }

    private boolean stoppingOrFinished(ProcessInstance process) {
        WorkflowExecutionStatus state = process.getState();
        if (state.isSuccess()) {
            throw new ServiceException("dpp.sync.stopPending", "已记录停止请求，调度端已完成提交，正在确认引擎作业编号");
        }
        return state.isReadyStop() || state.isStop() || state.isFailure();
    }

    private boolean matchesExecution(DppEtlTaskInstanceDO instance, ProcessInstance process) {
        return process != null && process.getState() != null && Objects.equals(instance.getDsId(), process.getId())
                && Objects.equals(instance.getTaskCode(), process.getProcessDefinitionCode())
                && (StringUtils.isBlank(process.getProjectCode()) || process.getProjectCode().equals(instance.getProjectCode()))
                && Objects.equals(instance.getTaskVersion(), process.getProcessDefinitionVersion())
                && (instance.getRunTimes() == null || Objects.equals(instance.getRunTimes(), process.getRunTimes()));
    }

    /** 仅读取该次执行的节点版本，不使用当前任务、客户端脚本或重新扫描的表清单。 */
    private StSubmitJobReqDTO resumeConfiguration(DppEtlTaskInstanceDO instance) {
        List<DppEtlNodeLogDO> nodes = dppEtlNodeLogService.listByTaskCode(instance.getTaskCode(), instance.getTaskVersion());
        if (nodes == null || nodes.size() != 1 || !isSyncNode(instance, nodes.get(0))
                || !Objects.equals(instance.getProjectId(), nodes.get(0).getProjectId())) {
            throw new ServiceException("dpp.sync.snapshot", "无法读取本次执行的整库实时配置，请核对版本和数据源权限");
        }
        try {
            JSONObject params = JSON.parseObject(nodes.get(0).getParameters());
            JSONObject identities = RealtimeSyncPlanner.savedIdentities(instance.getProjectId(), params);
            String script = seaTunnelConfService.generate(ConfFeature.DATABASE_SYNC,
                    AllDBSyncComponent.parseForm(params), identities);
            StSubmitJobReqDTO request = JSON.parseObject(JSON.toJSONString(ConfigFactory.parseString(script).root().unwrapped()),
                    StSubmitJobReqDTO.class);
            if (request.getEnv() == null || CollectionUtils.isEmpty(request.getSource()) || CollectionUtils.isEmpty(request.getSink())) {
                throw new IllegalArgumentException();
            }
            return request;
        } catch (RuntimeException e) {
            throw new ServiceException("dpp.sync.snapshot", "无法读取本次执行的整库实时配置，请核对版本和数据源权限");
        }
    }

    @Value("${ds.http_projectCode}")
    private String httpProjectCode;

    /**
     * 结束任务实例
     *
     * @param instanceId
     */
    void endTask(Long instanceId) {
        DppEtlTaskInstanceDO update = new DppEtlTaskInstanceDO();
        update.setId(instanceId);
        update.setStatus("7");
        if (!updateById(update)) {
            throw new ServiceException("更新 SeaTunnel 任务实例失败");
        }
    }


    /**
     * 定期保存运行中和刚结束的 SeaTunnel 作业指标。
     * 上一轮仍在执行时，跳过错过的触发时间，完成后等待下一个触发点。
     */
    @Scheduled(cron = "*/3 * * * * *")
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void refreshJobMetrics() {
        String lockToken = UUID.randomUUID().toString();
        // 集群内抢不到锁的节点直接跳过本轮刷新。
        if (!redisService.setIfAbsent(JOB_METRICS_LOCK_KEY, lockToken, JOB_METRICS_LOCK_TTL_SECONDS)) {
            return;
        }

        try {
            refreshLockedJobMetrics(lockToken);
        } finally {
            // 仅释放当前轮次的锁，避免误删其他节点取得的锁。
            redisService.deleteIfValue(JOB_METRICS_LOCK_KEY, lockToken);
        }
    }

    private void refreshLockedJobMetrics(String lockToken) {
        Date now = new Date();
        Date cutoff = new Date(now.getTime() - JOB_METRICS_END_WINDOW_MILLIS);
        String runningStatus = String.valueOf(WorkflowExecutionStatus.RUNNING_EXECUTION.getCode());
        // 在原有一次查询中识别执行版本。过渡状态也需要由作业回报确认。
        String streaming = DppEtlTaskInstanceMapper.etlProcessTypeCondition("DPP_ETL_TASK_INSTANCE", "5", "1");
        List<DppEtlTaskInstanceDO> instances = list(Wrappers.query(DppEtlTaskInstanceDO.class)
                .select("ID", "JOB_ID", "TASK_TYPE", "TASK_VERSION", "DS_ID", "STATUS", "RUN_TIMES", "END_TIME",
                        "TASK_CODE", "PROJECT_CODE", "PROJECT_ID", "UPDATE_TIME", "TABLE_METRICS_JSON",
                        "CASE WHEN TASK_TYPE = '5' AND " + streaming
                                + " THEN '1' ELSE '2' END AS processType")
                .lambda()
                .and(query -> query.nested(known -> known.isNotNull(DppEtlTaskInstanceDO::getJobId)
                        .ne(DppEtlTaskInstanceDO::getJobId, "")
                        .and(condition -> condition.eq(DppEtlTaskInstanceDO::getStatus, runningStatus)
                                .or(recent -> recent.between(DppEtlTaskInstanceDO::getEndTime, cutoff, now))))
                        .or(pending -> pending.eq(DppEtlTaskInstanceDO::getTaskType, "5")
                                .in(DppEtlTaskInstanceDO::getStatus, "0", "1", "2", "4", "12").apply(streaming))));

        List<DppEtlTaskInstanceDO> pendingJobs = new ArrayList<>();
        for (DppEtlTaskInstanceDO instance : instances) {
            String jobId = instance.getJobId();
            if (StringUtils.isBlank(jobId)) {
                if (isStreamingInstance(instance)) {
                    pendingJobs.add(instance);
                }
                continue;
            }
            if (!renewJobMetricsLock(lockToken)) {
                return;
            }
            try {
                boolean realtime = isStreamingInstance(instance);
                if (realtime && !validJobId(jobId)) {
                    continue;
                }
                StJobInfoRespDTO info;
                try {
                    info = seatunnelMonitorService.jobInfo(jobId);
                } catch (RuntimeException e) {
                    log.warn("读取作业指标失败，实例={}，异常类型={}", instance.getId(), e.getClass().getSimpleName());
                    info = null;
                }
                if (!renewJobMetricsLock(lockToken)) {
                    return;
                }
                if (realtime && "0".equals(instance.getStatus()) && info != null
                        && jobId.equals(info.getJobId()) && StringUtils.isBlank(info.getJobStatus())) {
                    // 引擎可能在分配编号后、注册作业前拒绝提交；空状态本身不能认定失败。
                    pendingJobs.add(instance);
                } else if (realtime) {
                    refreshRealtimeJob(instance, info, jobId);
                } else if (info != null) {
                    DppEtlTaskInstanceDO metrics = new DppEtlTaskInstanceDO();
                    applyJobMetrics(instance, metrics, jobId, info);
                    update(metrics, Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                            .eq(DppEtlTaskInstanceDO::getId, instance.getId())
                            .eq(DppEtlTaskInstanceDO::getJobId, jobId));
                }
            } catch (Exception e) {
                log.warn("刷新实例 {} 的 SeaTunnel 作业 {} 指标失败，异常类型={}", instance.getId(), jobId, e.getClass().getSimpleName());
            }
        }
        // 先采集已有作业，每轮最多补查一个待确认实例，慢日志不会逐个阻塞原来的离线和单表实时采集。
        if (!pendingJobs.isEmpty() && renewJobMetricsLock(lockToken)) {
            pendingJobs.sort(Comparator.comparing(DppEtlTaskInstanceDO::getId));
            DppEtlTaskInstanceDO pending = pendingJobs.get(Math.floorMod(pendingJobCursor++, pendingJobs.size()));
            try {
                if (redisService.setIfAbsent("dpp:instance:startup-status:" + pending.getId(), "1",
                        TimeUnit.MILLISECONDS.toSeconds(DS_STATUS_SYNC_INTERVAL_MILLIS))) {
                    recoverRealtimeJob(pending, lockToken);
                }
            } catch (RuntimeException e) {
                log.warn("整库实时作业补查失败，实例={}，异常类型={}", pending.getId(), e.getClass().getSimpleName());
            }
        }
        if (renewJobMetricsLock(lockToken)) {
            try {
                dppEtlTaskService.recoverRealtimeStart();
            } catch (RuntimeException e) {
                log.warn("整库实时启动补查失败，异常类型={}", e.getClass().getSimpleName());
            }
        }
    }

    private static final Pattern JOB_CANDIDATE = Pattern.compile("(?:Start submit job|Submit job finished), job id:\\s*([0-9]+)");

    private static final Pattern CLIENT_EXIT_ERROR = Pattern.compile("process has exited\\..*\\bexitStatusCode:1\\b");

    /** 同一份 Worker 日志出现多个不同编号时，不用最后一个编号猜测作业归属。 */
    static String findSubmittedJob(String workerLog, boolean submittedOnly) {
        if (StringUtils.isBlank(workerLog)) {
            return null;
        }
        Matcher matcher = JOB_CANDIDATE.matcher(workerLog);
        String id = null;
        while (matcher.find()) {
            String next = matcher.group(1);
            if (!validJobId(next) || (id != null && !id.equals(next))) {
                return null;
            }
            id = next;
        }
        return submittedOnly && !DppEtlNodeInstanceServiceImpl.SEATUNNEL_JOB_ID_PATTERN.matcher(workerLog).find() ? null : id;
    }

    /** 只补查当前调度执行，不按作业名猜测，也不重新提交。 */
    private void recoverRealtimeJob(DppEtlTaskInstanceDO instance, String lockToken) {
        if (instance.getDsId() == null || instance.getDsId() <= 0 || StringUtils.isBlank(instance.getProjectCode())) {
            return;
        }
        ProcessInstance process = dsEtlTaskService.getProcessInstanceById(instance.getProjectCode(), instance.getDsId());
        if (!matchesExecution(instance, process)) {
            return;
        }
        boolean bound = StringUtils.isNotBlank(instance.getJobId());
        if (bound && !process.getState().isFailure()) {
            return;
        }
        // 派发前即被终止的节点没有 Worker 日志，不能等日志下载成功后才处理。
        if (process.getState().isStop() && killedBeforeDispatch(instance, process)) {
            if (renewJobMetricsLock(lockToken)) {
                changeRealtimeStatus(instance, "5");
            }
            return;
        }
        String worker = dsEtlTaskService.getSeaTunnelWorkerLog(instance.getProjectCode(), instance.getDsId());
        String jobId = findSubmittedJob(worker, false);
        if (bound && !instance.getJobId().equals(jobId)) {
            return;
        }
        if (jobId == null) {
            if ((process.getState().isStop() || process.getState().isFailure())
                    && failedBeforeSubmission(worker, false) && renewJobMetricsLock(lockToken)) {
                String status = "4".equals(instance.getStatus()) ? "5" : String.valueOf(process.getState().getCode());
                changeRealtimeStatus(instance, status, process.getEndTime());
            }
            return;
        }
        StJobInfoRespDTO info = seatunnelMonitorService.jobInfo(jobId);
        if (info == null || !jobId.equals(info.getJobId()) || !renewJobMetricsLock(lockToken)) {
            return;
        }
        if (StringUtils.isBlank(info.getJobStatus())) {
            if (process.getState().isFailure() && failedBeforeSubmission(worker, true)) {
                changeRealtimeStatus(instance, "4".equals(instance.getStatus()) ? "5" : "6", process.getEndTime());
            }
            return;
        }
        // 提交中尚不能取消，继续保留未绑定的停止意图。首次确认运行并成功抢到空编号时才发送停止。
        boolean stopping = "4".equals(instance.getStatus());
        if (stopping && !StringUtils.equalsAnyIgnoreCase(info.getJobStatus(),
                "RUNNING", "FINISHED", "FAILED", "CANCELED", "CANCELLED", "SAVEPOINT_DONE")) {
            return;
        }
        refreshRealtimeJob(instance, info, jobId);
    }

    /** 仅确认首次执行中未分配 Worker 的单个 SeaTunnel 节点，不能用流程停止推断远端作业已停止。 */
    private boolean killedBeforeDispatch(DppEtlTaskInstanceDO instance, ProcessInstance process) {
        if (process.getEndTime() == null || !Integer.valueOf(1).equals(process.getRunTimes())) {
            return false;
        }
        TaskInstance node = dsEtlTaskService.getSeaTunnelTaskInstance(instance.getProjectCode(), instance.getDsId());
        return node != null && node.getState() == TaskExecutionStatus.KILL && node.getEndTime() != null
                && instance.getDsId().equals(node.getProcessInstanceId()) && instance.getProjectCode().equals(node.getProjectCode())
                && node.getRetryTimes() == 0 && node.getStartTime() == null
                && StringUtils.isAllBlank(node.getHost(), node.getExecutePath(), node.getLogPath());
    }

    /** 只认提交完成前的明确失败。空日志、普通退出或已提交成功时继续等引擎确认。 */
    private boolean failedBeforeSubmission(String worker, boolean hasJobId) {
        if (StringUtils.isBlank(worker) || worker.contains("Submit job finished")
                || (!hasJobId && worker.contains("Start submit job"))) {
            return false;
        }
        String command = "SeaTunnel task command:";
        int start = worker.indexOf(command);
        if (start >= 0) {
            Matcher exit = CLIENT_EXIT_ERROR.matcher(worker);
            if (start != worker.lastIndexOf(command) || !exit.find(start)) {
                return false;
            }
            String output = worker.substring(start, exit.start());
            if (hasJobId) {
                // JobMaster 注册作业前先检查目标表再建表，仅接受同一次提交的失败堆栈。
                return StringUtils.countMatches(output, "Start submit job") == 1
                        && output.contains("ErrorCode:[API-09]")
                        && output.contains("JobMaster.handleSaveMode(")
                        && StringUtils.containsAny(output, "DefaultSaveModeHandler.tableExists(", "JdbcSaveModeHandler.createTable(");
            }
            // JDK 检查及构建逻辑 DAG 均早于提交。
            return (output.contains("Error: SeaTunnel requires Java ") && output.contains(" or newer, but Java "))
                    || (output.contains("FactoryException: ErrorCode:[API-06]")
                    && output.contains("MultipleTableJobConfigParser.parseSource(")
                    && output.contains("ClientJobExecutionEnvironment.getLogicalDag("));
        }
        if (hasJobId) {
            return false;
        }
        return (worker.contains("TaskException: SeaTunnel task params is not valid") && worker.contains("SeaTunnelTask.init("))
                || (worker.contains("Task execute failed, due to meet an exception")
                && worker.contains("WorkerTaskExecutor.beforeExecute("));
    }

    private boolean changeRealtimeStatus(DppEtlTaskInstanceDO instance, String status) {
        return changeRealtimeStatus(instance, status, null);
    }

    private boolean changeRealtimeStatus(DppEtlTaskInstanceDO instance, String status, Date endTime) {
        DppEtlTaskInstanceDO result = new DppEtlTaskInstanceDO();
        result.setStatus(status);
        result.setEndTime(endTime);
        return saveRealtimeSample(instance, result, false);
    }

    /** 作业已提交时以引擎为准。查询不到状态不能推断作业成功，也不能撤销用户正在执行的控制。 */
    private boolean refreshRealtimeJob(DppEtlTaskInstanceDO instance, StJobInfoRespDTO info, String jobId) {
        if (info != null && StringUtils.isNotBlank(info.getJobId()) && !jobId.equals(info.getJobId())) {
            info = null;
        }
        String remote = info == null ? "" : StringUtils.trimToEmpty(info.getJobStatus()).toUpperCase(Locale.ROOT);
        String status = instance.getStatus();
        DppEtlTaskInstanceDO result = new DppEtlTaskInstanceDO();
        boolean binding = StringUtils.isBlank(instance.getJobId());
        if (binding) {
            result.setJobId(jobId);
        }
        boolean confirming = !binding && StringUtils.equalsAny(status, "0", "2", "4");
        if (isLocalRunningStatus(status) && info != null && jobId.equals(info.getJobId())) {
            switch (remote) {
                case "FINISHED":
                    status = "7";
                    break;
                case "FAILED":
                    status = "6";
                    break;
                case "CANCELED":
                case "CANCELLED":
                    status = "5";
                    break;
                case "SAVEPOINT_DONE":
                    // 恢复请求已受理后，旧保存点在新作业就绪前可能仍然可见。
                    if ("4".equals(status)) {
                        Date finished = DateUtils.parseDate(info.getFinishTime());
                        if (binding || (finished != null && instance.getUpdateTime() != null && finished.after(instance.getUpdateTime()))) {
                            status = "5";
                        }
                    } else if (!"0".equals(status)) {
                        status = "3";
                    }
                    break;
                case "RUNNING":
                    // 退回运行中会丢失停止意图。超时后允许用户核实运行状态再请求停止。
                    if (!"4".equals(status) && (!"2".equals(status) || confirmationDue(instance))) {
                        status = "1";
                    }
                    break;
                default:
                    break;
            }
        }
        // 过渡时已清空速率。旧状态和超时不能用一次空更新不断推迟确认时间。
        if (confirming && status.equals(instance.getStatus()) && instance.getUpdateTime() != null) {
            return false;
        }
        result.setStatus(status);
        if (info != null) {
            applyJobMetrics(instance, result, jobId, info);
            if (StringUtils.equalsAny(status, "5", "6", "7") && instance.getEndTime() == null) {
                result.setEndTime(DateUtils.parseDate(info.getFinishTime()));
            }
        }
        boolean saved = saveRealtimeSample(instance, result, "1".equals(status) && "RUNNING".equals(remote));
        if (saved && binding && "4".equals(status) && "RUNNING".equals(remote)) {
            // 仅抢到空编号的请求发送停止。拒绝时保留已确认的编号，未知结果继续按原作业核实。
            instance.setJobId(jobId);
            return sendRealtimeControl(instance, result, ExecuteType.STOP, null);
        }
        return saved;
    }

    private boolean saveRealtimeSample(DppEtlTaskInstanceDO instance, DppEtlTaskInstanceDO result, boolean running) {
        LambdaUpdateWrapper<DppEtlTaskInstanceDO> condition = executionCondition(instance, instance.getStatus())
                .eq(instance.getUpdateTime() != null, DppEtlTaskInstanceDO::getUpdateTime, instance.getUpdateTime());
        if (StringUtils.equalsAny(result.getStatus(), "5", "6", "7") && instance.getEndTime() == null && result.getEndTime() == null) {
            result.setEndTime(new Date());
        }
        if (!running) {
            result.setReceivedQps(null);
            result.setWriteQps(null);
            result.setCommittedQps(null);
            result.setReceivedBytesPerSecond(null);
            result.setWriteBytesPerSecond(null);
            result.setCommittedBytesPerSecond(null);
            result.setIntermediateQueueSize(null);
        }
        // MyBatis-Plus 默认跳过 null，速率和积压必须显式清空，累计值可保留最后有效值。
        condition.set(result.getReceivedQps() == null, DppEtlTaskInstanceDO::getReceivedQps, null)
                .set(result.getWriteQps() == null, DppEtlTaskInstanceDO::getWriteQps, null)
                .set(result.getCommittedQps() == null, DppEtlTaskInstanceDO::getCommittedQps, null)
                .set(result.getReceivedBytesPerSecond() == null, DppEtlTaskInstanceDO::getReceivedBytesPerSecond, null)
                .set(result.getWriteBytesPerSecond() == null, DppEtlTaskInstanceDO::getWriteBytesPerSecond, null)
                .set(result.getCommittedBytesPerSecond() == null, DppEtlTaskInstanceDO::getCommittedBytesPerSecond, null)
                .set(result.getIntermediateQueueSize() == null, DppEtlTaskInstanceDO::getIntermediateQueueSize, null);
        result.setTableMetricsJson(mergeRealtimeTables(instance.getTableMetricsJson(), result.getTableMetricsJson(), running));
        return update(result, condition);
    }

    /** 仅累计项跨采样保留，不能从离线快照回填上一轮速率。 */
    private String mergeRealtimeTables(String previous, String current, boolean running) {
        Map<String, JSONObject> tables = new LinkedHashMap<>();
        for (int iSample = 0; iSample < 2; iSample++) {
            String json = iSample == 0 ? previous : current;
            if (StringUtils.isBlank(json)) {
                continue;
            }
            try {
                JSONObject snapshot = readTableMetricsSnapshot(json);
                JSONArray rows = snapshot == null ? JSON.parseArray(json) : snapshot.getJSONArray("metrics");
                for (int i = 0; rows != null && i < rows.size(); i++) {
                    JSONObject row = rows.getJSONObject(i);
                    if (row == null || StringUtils.isBlank(row.getString("operatorAndTable"))) {
                        continue;
                    }
                    String key = row.getString("side") + ":" + row.getString("operatorAndTable");
                    JSONObject table = tables.computeIfAbsent(key, ignored -> new JSONObject());
                    table.putAll(row);
                    if (!running || iSample == 0) {
                        table.remove("rowsPerSecond");
                        table.remove("bytesPerSecond");
                        table.remove("committedRowsPerSecond");
                        table.remove("committedBytesPerSecond");
                    }
                }
            } catch (JSONException e) {
                log.debug("无法解析整库实时分表指标");
            }
        }
        return JSON.toJSONString(tables.values());
    }

    private boolean renewJobMetricsLock(String lockToken) {
        return redisService.expireIfValue(JOB_METRICS_LOCK_KEY, lockToken, JOB_METRICS_LOCK_TTL_SECONDS);
    }

    /** 引擎可能混合返回数字和数字字符串，单项无效时不丢弃同一作业的其他指标。 */
    private BigDecimal metricValue(JSONObject values, String key) {
        Object value = values.get(key);
        if (!(value instanceof Number) && !(value instanceof String)) {
            return null;
        }
        try {
            BigDecimal number = new BigDecimal(value.toString().trim());
            return number.signum() < 0 ? null : number;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long metricCount(JSONObject values, String key) {
        BigDecimal value = metricValue(values, key);
        try {
            return value == null ? null : value.longValueExact();
        } catch (ArithmeticException e) {
            return null;
        }
    }

    private void applyJobMetrics(DppEtlTaskInstanceDO instance, DppEtlTaskInstanceDO update,
                                 String jobId, StJobInfoRespDTO info) {
        JSONObject metrics = info.getMetrics();
        JSONArray tableMetrics = new JSONArray();
        if (metrics != null) {
            update.setReceivedBytes(metricCount(metrics, "SourceReceivedBytes"));
            update.setWriteBytes(metricCount(metrics, "SinkWriteBytes"));
            update.setReceivedCount(metricCount(metrics, "SourceReceivedCount"));
            update.setWriteCount(metricCount(metrics, "SinkWriteCount"));
            update.setReceivedQps(metricValue(metrics, "SourceReceivedQPS"));
            update.setWriteQps(metricValue(metrics, "SinkWriteQPS"));
            update.setReceivedBytesPerSecond(metricValue(metrics, "SourceReceivedBytesPerSeconds"));
            update.setWriteBytesPerSecond(metricValue(metrics, "SinkWriteBytesPerSeconds"));

            // checkpoint 成功后的已提交指标，与写入尝试指标分别记录。
            update.setCommittedCount(metricCount(metrics, "SinkCommittedCount"));
            update.setCommittedQps(metricValue(metrics, "SinkCommittedQPS"));
            update.setCommittedBytes(metricCount(metrics, "SinkCommittedBytes"));
            update.setCommittedBytesPerSecond(metricValue(metrics, "SinkCommittedBytesPerSeconds"));

            // 中间队列积压是当前条数，随每次轮询更新。
            update.setIntermediateQueueSize(metricCount(metrics, "IntermediateQueueSize"));

            appendTableMetrics(tableMetrics, metrics, "SOURCE", "TableSourceReceived");
            appendTableMetrics(tableMetrics, metrics, "SINK", "TableSinkWrite");
        }
        update.setTableMetricsJson("1".equals(instance.getProcessType()) && "5".equals(instance.getTaskType())
                ? tableMetrics.toJSONString() : buildTableMetricsSnapshot(instance, jobId, info.getJobDag(), tableMetrics));
    }

    @Override
    public boolean handleTaskInstanceDeadLetter(Map<String, Object> params) {
        if (params == null || params.get("jobId") == null || params.get("taskInstanceId") == null) {
            throw new ServiceException("SeaTunnel 轮询参数缺少 jobId 或 taskInstanceId");
        }
        String jobId = params.get("jobId").toString();
        Long instanceId = Long.valueOf(params.get("taskInstanceId").toString());
        DppEtlTaskInstanceDO instance = getById(instanceId);
        if (instance == null) {
            return true;
        }
        if (isStreamingInstance(instance)) {
            if (!jobId.equals(instance.getJobId()) || !isLocalRunningStatus(instance.getStatus())) {
                return true;
            }
            if (!validJobId(jobId) || !refreshRealtimeJob(instance, seatunnelMonitorService.jobInfo(jobId), jobId)) {
                return false;
            }
            DppEtlTaskInstanceDO latest = getById(instanceId);
            return latest == null || !isLocalRunningStatus(latest.getStatus());
        }
        StJobInfoRespDTO info = seatunnelMonitorService.jobInfo(jobId);
        if (info == null || StringUtils.isBlank(info.getJobStatus())) {
            if ("1".equals(instance.getTaskType())) {
                return !isLocalRunningStatus(instance.getStatus());
            }
            endTask(instanceId);
            return true;
        }
        String remoteStatus = info.getJobStatus().toUpperCase(Locale.ROOT);
        boolean terminal = Arrays.asList("FINISHED", "FAILED", "CANCELED").contains(remoteStatus);
        String status;
        switch (remoteStatus) {
            case "FINISHED":
                status = "7";
                break;
            case "FAILED":
                status = "6";
                break;
            case "CANCELED":
                status = "5";
                break;
            case "SAVEPOINT_DONE":
                if ("5".equals(instance.getStatus())) {
                    // 暂停后已被强制停止: 保持已停止并结束轮询, 不能被引擎的暂停态覆盖回去
                    status = "5";
                    terminal = true;
                } else {
                    //暂停
                    status = "3";
                }
                break;
            case "RUNNING":
                status = "1";
                break;
            case "PENDING":
                status = "0";
                break;
            default:
                // 初始化、调度和重启等中间态继续等待，避免误判为失败。
                status = instance.getStatus();
        }
        DppEtlTaskInstanceDO update = new DppEtlTaskInstanceDO();
        update.setId(instanceId);
        update.setJobId(jobId);
        update.setStatus(status);
        applyJobMetrics(instance, update, jobId, info);
        // 按实例状态判断是否结束，已有结束时间时不重复覆盖。
        if (Arrays.asList("5", "6", "7", "9").contains(status) && instance.getEndTime() == null) {
            update.setEndTime(new Date());
        }
        if ("1".equals(instance.getTaskType()) && "6".equals(instance.getStatus()) && !"6".equals(status)) {
            // 调度已确认失败，迟到的引擎轮询仍可归档日志。
            terminal = true;
        } else if (!updateReportedStatus(instance, update)) {
            throw new ServiceException("更新 SeaTunnel 任务实例失败");
        }

        List<StLogFileRespDTO> files = seatunnelLogService.logs(jobId, "json");
        if (files == null || files.isEmpty()) {
            // 终态日志尚未可见时继续重试，不能确认消息后丢失最终日志。
            return false;
        }
        StringBuilder snapshot = new StringBuilder();
        for (StLogFileRespDTO file : files) {
            if (file == null || StringUtils.isBlank(file.getLogLink())) {
                throw new ServiceException("SeaTunnel 节点日志缺少 logLink");
            }
            String content = seatunnelLogService.logContentByLink(file.getLogLink());
            if (content == null) {
                throw new ServiceException("SeaTunnel 节点日志获取失败");
            }
            snapshot.append(content).append('\n');
        }
        String logKey = TaskConverter.PROCESS_INSTANCE_LOG_KEY + instanceId;
        // 接口返回全文，每轮覆盖快照，避免五秒轮询重复累加日志。
        if (terminal) {
            // 终态保留短时缓存，之后从 SeaTunnel 读取。
            redisService.set(logKey, snapshot.toString(), 60 * 5);
        } else {
            redisService.set(logKey, snapshot.toString());
        }
        return terminal;
    }

    private void checkJobAccess(DppEtlTaskInstanceDO job) {
        if (job == null || !"4".equals(job.getTaskType()) || job.getProjectId() == null
                || (!SecurityUtils.hasPermi("dpp:jobInstance:list") && !SecurityUtils.hasPermi("dpp:job:instance:list"))
                || !attProjectApi.hasCurrentUserProjectAccess(job.getProjectId())) {
            throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
        }
    }

    @Override
    public DppEtlJobInstanceDetailRespVO getJobInstanceDetail(Long taskInstanceId) {
        DppEtlTaskInstanceDO job = getById(taskInstanceId);
        checkJobAccess(job);
        DppEtlJobInstanceDetailRespVO detail = loadJobSnapshot(job);
        List<AttTaskCatRespDTO> categories = fillJobCategory(job, detail);
        try {
            fillJobNodeMetadata(job, detail, categories);
        } catch (RuntimeException e) {
            // 子任务基础资料不可用时仍可查看本次运行的节点和依赖。
            log.warn("读取作业实例 {} 的子任务基础信息失败", job.getId(), e);
        }
        return detail;
    }

    private DppEtlJobInstanceDetailRespVO loadJobSnapshot(DppEtlTaskInstanceDO job) {
        String locations = null;
        List<DppEtlNodeLogDO> definitions = Collections.emptyList();
        List<DppEtlTaskNodeRelLogDO> relations = Collections.emptyList();
        String code = job.getTaskCode();
        DppEtlTaskLogRespVO history = jobHistory(job);
        ProcessInstance process = null;
        // 旧回调可能在重新发布后才到达。晚于本次执行的快照不能用作本次编排。
        boolean stale = history != null && history.getCreateTime() != null && job.getStartTime() != null
                && history.getCreateTime().after(job.getStartTime());
        boolean verifyVersion = history == null || stale || String.valueOf(CommandType.REPEAT_RUNNING.getCode()).equals(job.getCommandType());
        if (verifyVersion) {
            process = readDsProcess(job);
            if (process != null && process.getProcessDefinitionVersion() > 0) {
                job.setTaskVersion(process.getProcessDefinitionVersion());
                history = jobHistory(job);
            } else if (stale) {
                history = null;
                job.setTaskVersion(null);
            }
        }
        Integer version = job.getTaskVersion();
        if (history != null) {
            locations = history.getLocations();
            definitions = dppEtlNodeLogService.listByTaskCode(code, version).stream()
                    .filter(node -> job.getProjectId().equals(node.getProjectId())).collect(Collectors.toList());
            relations = iDppEtlTaskNodeRelLogService.list(Wrappers.lambdaQuery(DppEtlTaskNodeRelLogDO.class)
                    .eq(DppEtlTaskNodeRelLogDO::getProjectId, job.getProjectId())
                    .eq(DppEtlTaskNodeRelLogDO::getTaskCode, code)
                    .eq(DppEtlTaskNodeRelLogDO::getTaskVersion, version)
                    .eq(DppEtlTaskNodeRelLogDO::getDelFlag, false));
        }
        List<DppEtlNodeInstanceDO> runs = dppEtlTNodeInstanceService.list(Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                .eq(DppEtlNodeInstanceDO::getProjectId, job.getProjectId())
                .eq(DppEtlNodeInstanceDO::getTaskInstanceId, job.getId())
                .orderByDesc(DppEtlNodeInstanceDO::getId));
        List<DppEtlTaskInstanceDO> children = list(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getProjectId, job.getProjectId())
                .eq(DppEtlTaskInstanceDO::getParentTaskInstanceId, job.getId())
                .orderByDesc(DppEtlTaskInstanceDO::getCreateTime, DppEtlTaskInstanceDO::getId));
        children = completeJobChildren(job, runs, children);
        List<Long> displayIds = children.stream().filter(child -> "3".equals(child.getTaskType())
                        || DppEtlJobInstanceConvert.showsDatasource(child.getTaskType()))
                .map(DppEtlTaskInstanceDO::getId).collect(Collectors.toList());
        List<DppEtlNodeInstanceDO> childNodes = Collections.emptyList();
        if (!displayIds.isEmpty()) {
            childNodes = dppEtlTNodeInstanceService.list(Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                    .select(DppEtlNodeInstanceDO::getTaskInstanceId, DppEtlNodeInstanceDO::getNodeType,
                            DppEtlNodeInstanceDO::getNodeCode, DppEtlNodeInstanceDO::getNodeVersion)
                    .eq(DppEtlNodeInstanceDO::getProjectId, job.getProjectId())
                    .in(DppEtlNodeInstanceDO::getTaskInstanceId, displayIds));
        }
        DppEtlJobInstanceDetailRespVO detail = DppEtlJobInstanceConvert.detail(
                job, locations, definitions, relations, runs, children, childNodes);
        if (!detail.getDag().isSnapshotAvailable() && StringUtils.isNumeric(code)
                && StringUtils.isNumeric(job.getProjectCode())
                && job.getProjectId().equals(attProjectApi.getProjectIdByProjectCode(job.getProjectCode()))) {
            if (!verifyVersion && job.getDsId() != null) {
                process = dsEtlTaskService.getJobProcess(job.getProjectCode(), code, job.getDsId());
            }
            try {
                ProcessDefinition actual = process == null ? null : process.getProcessDefinition();
                if (process != null && process.getProcessDefinitionVersion() > 0) {
                    int executed = process.getProcessDefinitionVersion();
                    if (!Objects.equals(version, executed)) {
                        // 不保留其他版本的节点和连线。调度快照不可用时仅展示真实执行记录。
                        version = executed;
                        job.setTaskVersion(version);
                        detail = DppEtlJobInstanceConvert.detail(job, null, Collections.emptyList(),
                                Collections.emptyList(), runs, children, childNodes);
                    }
                }
                if (actual == null && version != null) {
                    actual = dsEtlTaskService.getJobDefinition(job.getProjectCode(), code);
                }
                if (actual != null && version != null && actual.getVersion() == version && actual.getTaskDefinitionList() != null
                        && actual.getTaskRelationList() != null && !actual.getTaskRelationList().isEmpty()) {
                    DppEtlJobInstanceDetailRespVO recovered = recoverJobDag(job, actual, runs, children, childNodes);
                    if (recovered.getDag().getTaskRelationJson().size() == actual.getTaskRelationList().size()) {
                        detail = recovered;
                    }
                }
            } catch (RuntimeException e) {
                log.warn("作业实例 {} 的调度定义不可用，保留本地记录", job.getId());
            }
        }
        fillJobNodeDisplay(detail, children, childNodes);
        return detail;
    }

    private DppEtlTaskLogRespVO jobHistory(DppEtlTaskInstanceDO job) {
        if (StringUtils.isBlank(job.getTaskCode()) || job.getTaskVersion() == null) {
            return null;
        }
        DppEtlTaskLogRespVO history = dppEtlTaskLogService.getDppEtlTaskLogById(
                DppEtlTaskLogPageReqVO.builder().code(job.getTaskCode()).version(job.getTaskVersion()).build());
        return history != null && job.getProjectId().equals(history.getProjectId()) ? history : null;
    }

    /** 只接受与本地实例、项目和任务定义一致的调度记录。 */
    private ProcessInstance readDsProcess(DppEtlTaskInstanceDO instance) {
        if (instance.getDsId() == null || instance.getDsId() <= 0 || !StringUtils.isNumeric(instance.getProjectCode())
                || !StringUtils.isNumeric(instance.getTaskCode()) || instance.getProjectId() == null
                || !instance.getProjectId().equals(attProjectApi.getProjectIdByProjectCode(instance.getProjectCode()))) {
            return null;
        }
        return dsEtlTaskService.getJobProcess(instance.getProjectCode(), instance.getTaskCode(), instance.getDsId());
    }

    private DppEtlJobInstanceDetailRespVO recoverJobDag(DppEtlTaskInstanceDO job, ProcessDefinition actual,
            List<DppEtlNodeInstanceDO> runs, List<DppEtlTaskInstanceDO> children, List<DppEtlNodeInstanceDO> childNodes) {
        List<DppEtlNodeLogDO> definitions = new ArrayList<>();
        for (TaskDefinition task : actual.getTaskDefinitionList()) {
            DppEtlNodeLogDO history = dppEtlNodeLogService.getByNodeCodeAndVersion(task.getCode(), task.getVersion());
            if (history == null || !job.getProjectId().equals(history.getProjectId())) {
                history = DppEtlNodeLogDO.builder().code(task.getCode()).name(task.getName())
                        .version((long) task.getVersion()).type(task.getTaskType()).taskType("4")
                        .componentType("SUB_PROCESS".equals(task.getTaskType()) ? TaskComponentTypeEnum.SUB_PROCESS.getCode() : null)
                        .description(task.getDescription()).parameters(task.getTaskParams()).build();
            }
            definitions.add(history);
        }
        List<DppEtlTaskNodeRelLogDO> relations = actual.getTaskRelationList().stream()
                .map(edge -> DppEtlTaskNodeRelLogDO.builder()
                        .preNodeCode(edge.getPreTaskCode()).preNodeVersion(edge.getPreTaskVersion())
                        .postNodeCode(edge.getPostTaskCode()).postNodeVersion(edge.getPostTaskVersion()).build())
                .collect(Collectors.toList());
        return DppEtlJobInstanceConvert.detail(job, actual.getLocations(), definitions, relations, runs, children, childNodes);
    }

    /** 历史实例或回调乱序时，仅补查最新一次子流程节点，按调度实例 ID 批量匹配本项目的记录。 */
    private List<DppEtlTaskInstanceDO> completeJobChildren(DppEtlTaskInstanceDO job, List<DppEtlNodeInstanceDO> runs,
                                                          List<DppEtlTaskInstanceDO> children) {
        Set<Long> linked = children.stream().map(DppEtlTaskInstanceDO::getParentNodeInstanceId).collect(Collectors.toSet());
        Set<String> seen = new HashSet<>();
        Set<Long> missing = new LinkedHashSet<>();
        for (DppEtlNodeInstanceDO run : runs) {
            if (job.getStartTime() != null && run.getEndTime() != null && run.getEndTime().before(job.getStartTime())) {
                continue;
            }
            if (StringUtils.isBlank(run.getNodeCode()) || !seen.add(run.getNodeCode())
                    || !"SUB_PROCESS".equals(run.getNodeType())) {
                continue;
            }
            Long nodeId = run.getDsId() == null ? run.getId() : run.getDsId();
            if (nodeId != null && !linked.contains(nodeId)) {
                missing.add(nodeId);
            }
        }
        if (missing.isEmpty() || !StringUtils.isNumeric(job.getProjectCode())
                || !job.getProjectId().equals(attProjectApi.getProjectIdByProjectCode(job.getProjectCode()))) {
            return children;
        }
        Map<Long, Long> parentByChild = new HashMap<>();
        for (Long nodeId : missing) {
            Long childId = dsEtlTaskService.getSubProcessInstanceId(job.getProjectCode(), nodeId);
            if (childId != null && childId > 0 && !childId.equals(job.getDsId())) {
                parentByChild.putIfAbsent(childId, nodeId);
            }
        }
        if (parentByChild.isEmpty()) {
            return children;
        }
        Map<Long, DppEtlTaskInstanceDO> result = new LinkedHashMap<>();
        children.forEach(child -> result.put(child.getId(), child));
        List<DppEtlTaskInstanceDO> matches = list(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getProjectId, job.getProjectId())
                .eq(DppEtlTaskInstanceDO::getProjectCode, job.getProjectCode())
                .in(DppEtlTaskInstanceDO::getDsId, parentByChild.keySet()));
        for (DppEtlTaskInstanceDO child : matches) {
            Long parent = child.getParentTaskInstanceId();
            Long node = child.getParentNodeInstanceId();
            Long nodeId = parentByChild.get(child.getDsId());
            // 批量重跑可能复用子流程实例，DS 已把它关联到同一作业的新节点。
            if (nodeId == null || job.getId().equals(child.getId()) || !job.getProjectId().equals(child.getProjectId())
                    || (parent != null && parent > 0 && !job.getId().equals(parent))
                    || (node != null && node > 0 && !nodeId.equals(node) && (!job.getId().equals(parent) || node > nodeId))) {
                continue;
            }
            child.setParentTaskInstanceId(job.getId());
            child.setParentNodeInstanceId(nodeId);
            result.put(child.getId(), child);
        }
        return new ArrayList<>(result.values());
    }

    /** 只为本次实际选中的子任务补充执行版本摘要，不读取当前配置。 */
    private void fillJobNodeDisplay(DppEtlJobInstanceDetailRespVO detail, List<DppEtlTaskInstanceDO> children,
                                    List<DppEtlNodeInstanceDO> childNodes) {
        Map<Long, DppEtlTaskInstanceDO> byId = children.stream()
                .collect(Collectors.toMap(DppEtlTaskInstanceDO::getId, child -> child, (first, second) -> first));
        Map<Long, List<DppEtlNodeInstanceDO>> runs = childNodes.stream()
                .filter(run -> run.getTaskInstanceId() != null)
                .collect(Collectors.groupingBy(DppEtlNodeInstanceDO::getTaskInstanceId));
        Map<String, List<DppEtlNodeLogDO>> snapshots = new HashMap<>();
        Map<String, Optional<DppEtlNodeLogDO>> executed = new HashMap<>();
        Map<String, Optional<DppEtlTaskLogRespVO>> taskLogs = new HashMap<>();
        for (Node node : detail.getTaskNodeList()) {
            DppEtlTaskInstanceDO child = byId.get(node.getSubTaskInstanceId());
            if (child == null || StringUtils.isBlank(child.getTaskCode())) {
                continue;
            }
            String code = child.getTaskCode();
            ProcessInstance process = child.getTaskVersion() == null || String.valueOf(CommandType.REPEAT_RUNNING.getCode()).equals(child.getCommandType())
                    ? readDsProcess(child) : null;
            Integer version = process != null && process.getProcessDefinitionVersion() > 0
                    ? Integer.valueOf(process.getProcessDefinitionVersion()) : child.getTaskVersion();
            if (version == null) {
                continue;
            }
            String description = null;
            try {
                if (DppEtlJobInstanceConvert.showsDatasource(node.getTaskType())) {
                    List<DppEtlNodeLogDO> history = snapshots.computeIfAbsent(code + ":" + version, key ->
                            dppEtlNodeLogService.listByTaskCode(code, version).stream()
                                    .filter(log -> child.getProjectId().equals(log.getProjectId()))
                                    .collect(Collectors.toList()));
                    fillInstanceDatasourcesFromHistory(child, history);
                    if (!hasInstanceDatasources(child)) {
                        List<DppEtlNodeLogDO> records = new ArrayList<>();
                        for (DppEtlNodeInstanceDO run : runs.getOrDefault(child.getId(), Collections.emptyList())) {
                            if (StringUtils.isBlank(run.getNodeCode()) || run.getNodeVersion() == null) {
                                continue;
                            }
                            executed.computeIfAbsent(run.getNodeCode() + ":" + run.getNodeVersion(), key ->
                                    Optional.ofNullable(dppEtlNodeLogService.getByNodeCodeAndVersion(
                                            run.getNodeCode(), run.getNodeVersion())))
                                    .filter(log -> child.getProjectId().equals(log.getProjectId())).ifPresent(records::add);
                        }
                        fillInstanceDatasourcesFromHistory(child, records);
                    }
                } else {
                    description = taskLogs.computeIfAbsent(code + ":" + version, key -> Optional.ofNullable(
                                    dppEtlTaskLogService.getDppEtlTaskLogById(DppEtlTaskLogPageReqVO.builder()
                                            .code(code).version(version).build())))
                            .filter(log -> child.getProjectId().equals(log.getProjectId()))
                            .map(DppEtlTaskLogRespVO::getDescription).orElse(null);
                }
            } catch (RuntimeException e) {
                log.warn("读取作业子任务实例 {} 的历史展示摘要失败", child.getId());
            }
            DppEtlJobInstanceConvert.fillNodeDisplay(detail, node, child, description);
        }
    }

    private List<AttTaskCatRespDTO> fillJobCategory(DppEtlTaskInstanceDO job, DppEtlJobInstanceDetailRespVO detail) {
        List<AttTaskCatRespDTO> categories = attTaskCatApiService.getAttTaskCatApiList(
                AttTaskCatReqDTO.builder().projectId(job.getProjectId()).build());
        Map<Long, AttTaskCatRespDTO> byId = categories.stream()
                .collect(Collectors.toMap(AttTaskCatRespDTO::getId, cat -> cat, (first, second) -> first));
        AttTaskCatRespDTO category = byId.get(job.getCatId());
        if (category == null && StringUtils.isNotBlank(job.getCatCode())) {
            category = categories.stream().filter(cat -> job.getCatCode().equals(cat.getCode()))
                    .max(Comparator.comparing(AttTaskCatRespDTO::getId)).orElse(null);
        }
        if (category != null) {
            detail.getBasicInfo().setCatName(category.getName());
            LinkedList<String> path = new LinkedList<>();
            while (category != null && byId.remove(category.getId()) != null) {
                path.addFirst(category.getName());
                category = byId.get(category.getParentId());
            }
            detail.getBasicInfo().setCatPath(String.join(" / ", path));
        }
        return categories;
    }

    private void fillJobNodeMetadata(DppEtlTaskInstanceDO job, DppEtlJobInstanceDetailRespVO detail,
                                     List<AttTaskCatRespDTO> categories) {
        Set<Long> ids = detail.getTaskNodeList().stream().map(Node::getSubTaskId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return;
        }
        MPJLambdaWrapper<DppEtlTaskDO> query = new MPJLambdaWrapper<>();
        query.select("t.ID", "t.CAT_CODE", "t.CREATE_BY", "t.CREATE_TIME", "t.CONTACT_NUMBER",
                        "owner.NICK_NAME AS personChargeName", "creator.PHONENUMBER AS createUserContactNumber",
                        "cat.NAME AS catName")
                .leftJoin("SYSTEM_USER owner ON t.PERSON_CHARGE = owner.USER_ID AND owner.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER creator ON t.CREATOR_ID = creator.USER_ID AND creator.DEL_FLAG = '0'")
                .leftJoin("ATT_TASK_CAT cat ON cat.ID = t.CAT_ID AND cat.PROJECT_ID = t.PROJECT_ID AND cat.DEL_FLAG = '0'")
                .eq(DppEtlTaskDO::getProjectId, job.getProjectId())
                .in(DppEtlTaskDO::getId, ids);
        Map<Long, DppEtlTaskRespVO> metadata = dppEtlTaskMapper.selectJoinList(DppEtlTaskRespVO.class, query).stream()
                .collect(Collectors.toMap(DppEtlTaskRespVO::getId, row -> row, (first, second) -> first));
        Map<String, AttTaskCatRespDTO> byCode = categories.stream().filter(cat -> StringUtils.isNotBlank(cat.getCode()))
                .collect(Collectors.toMap(AttTaskCatRespDTO::getCode, cat -> cat, (first, second) -> first));
        for (Node node : detail.getTaskNodeList()) {
            DppEtlTaskRespVO task = metadata.get(node.getSubTaskId());
            if (task != null) {
                AttTaskCatRespDTO category = byCode.get(task.getCatCode());
                node.setCatName(task.getCatName() == null && category != null ? category.getName() : task.getCatName());
                node.setPersonChargeName(task.getPersonChargeName());
                node.setContactNumber(task.getContactNumber());
                node.setCreateBy(task.getCreateBy());
                node.setCreateUserContactNumber(task.getCreateUserContactNumber());
                node.setCreateTime(task.getCreateTime());
            }
        }
    }


    @Override
    public PageResult<DppEtlTaskInstanceDO> getDppEtlTaskInstancePage(DppEtlTaskInstancePageReqVO pageReqVO) {
        pageReqVO.setTaskType(StringUtils.trim(pageReqVO.getTaskType()));
        pageReqVO.setProcessType(StringUtils.trim(pageReqVO.getProcessType()));
        if ("4".equals(pageReqVO.getTaskType()) && (pageReqVO.getProjectId() == null
                || (!SecurityUtils.hasPermi("dpp:jobInstance:list") && !SecurityUtils.hasPermi("dpp:job:instance:list"))
                || !attProjectApi.hasCurrentUserProjectAccess(pageReqVO.getProjectId()))) {
            throw new ServiceException("dpp.job.instance.project", "无权查看该项目作业实例");
        }
        if ("5".equals(pageReqVO.getTaskType())) {
            pageReqVO.setProjectId(realtimePlanner.checkQueryProject(pageReqVO.getProjectId(), pageReqVO.getProjectCode()));
            if ("1".equals(pageReqVO.getProcessType())) {
                checkInstancePermission();
                if (pageReqVO.getPageNum() == null || pageReqVO.getPageNum() < 1 || pageReqVO.getPageSize() == null
                        || pageReqVO.getPageSize() < 1 || pageReqVO.getPageSize() > 100) {
                    throw new ServiceException("dpp.sync.page", "页码必须为正整数，每页条数应在 1 到 100 之间");
                }
            }
        }
        PageResult<DppEtlTaskInstanceDO> pageResult = dppEtlTaskInstanceMapper.selectPage(pageReqVO);
        if (pageResult != null && pageResult.getRows() != null) {
            if ("5".equals(pageReqVO.getTaskType())) {
                String mode = "1".equals(pageReqVO.getProcessType()) ? "1" : "2";
                pageResult.getRows().forEach(row -> row.setProcessType(mode));
            }
            syncPageInstanceStatuses(pageResult.getRows(), false);
            pageResult.getRows().forEach(this::fillInstanceDisplayInfo);
            fillInstanceDatasources(pageResult.getRows(), false);
            pageResult.getRows().forEach(this::exposeTableMetrics);
        }
        return pageResult;
    }

    private void fillInstanceDisplayInfo(DppEtlTaskInstanceDO instance) {
        String status = instance.getStatus();
        boolean running = isRunningInstanceStatus(instance.getTaskType(), status);

        instance.setCurrentStatus(getInstanceCurrentStatus(instance.getTaskType(), status));
        instance.setCurrentStatusName("3".equals(status) ? "已暂停" : getInstanceStatusName(instance.getTaskType(), status));

        if (instance.getStartTime() != null) {
            Date endTime = running ? new Date() : instance.getEndTime();
            if (endTime != null) {
                instance.setDuration(DateUtils.format2Duration(endTime.getTime() - instance.getStartTime().getTime()));
            }
        }

        DppEtlNodeInstanceDO currentNode = getCurrentNodeInstance(instance.getId(), running);
        if (currentNode != null) {
            instance.setCurrentNode(currentNode.getName());
        }
    }

    private boolean isRunningInstanceStatus(String taskType, String status) {
        // 作业等待调度器确认停止时继续轮询，整库实时保留独立的 stopping 状态。
        return StringUtils.equalsAny(status, "0", "1", "12") || ("4".equals(taskType) && "4".equals(status));
    }

    private DppEtlNodeInstanceDO getCurrentNodeInstance(Long taskInstanceId, boolean running) {
        if (taskInstanceId == null) {
            return null;
        }
        Page<DppEtlNodeInstanceDO> page = new Page<>(1, 1);
        IPage<DppEtlNodeInstanceDO> nodePage = dppEtlTNodeInstanceService.page(page, Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                .eq(DppEtlNodeInstanceDO::getTaskInstanceId, taskInstanceId)
                .in(running, DppEtlNodeInstanceDO::getStatus, "0", "1", "12")
                .orderByDesc(DppEtlNodeInstanceDO::getStartTime));
        if (nodePage != null && nodePage.getRecords() != null && nodePage.getRecords().size() > 0) {
            return nodePage.getRecords().get(0);
        }
        if (!running) {
            return null;
        }
        IPage<DppEtlNodeInstanceDO> latestNodePage = dppEtlTNodeInstanceService.page(page, Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                .eq(DppEtlNodeInstanceDO::getTaskInstanceId, taskInstanceId)
                .orderByDesc(DppEtlNodeInstanceDO::getStartTime));
        if (latestNodePage != null && latestNodePage.getRecords() != null && latestNodePage.getRecords().size() > 0) {
            return latestNodePage.getRecords().get(0);
        }
        return null;
    }

    @Override
    public DppEtlTaskInstanceRespVO getDppEtlTaskInstanceById(DppEtlTaskInstancePageReqVO reqVO) {
        //        MPJLambdaWrapper<DppEtlTaskInstanceDO> wrapper = new MPJLambdaWrapper<>();
        //        wrapper.selectAll(DppEtlTaskInstanceDO.class)
        //                .eq(StringUtils.isNotBlank(reqVO.getTaskCode()), DppEtlTaskInstanceDO::getTaskCode, reqVO.getTaskCode())
        //                .orderByStr(true,
        //                       false,
        //                        Arrays.asList( "create_time","id"));
        //        List<DppEtlTaskInstanceDO> dppEtlTaskInstanceDOList = dppEtlTaskInstanceMapper.selectList(wrapper);
        //        if (CollectionUtils.isNotEmpty(dppEtlTaskInstanceDOList)){
        //            return BeanUtils.toBean(dppEtlTaskInstanceDOList.get(0), DppEtlTaskInstanceRespVO.class);
        //
        //        }
        DppEtlTaskInstanceDO dictType = BeanUtils.toBean(reqVO, DppEtlTaskInstanceDO.class);

        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = dppEtlTaskInstanceMapper.selectOneNew(dictType);
        if (dppEtlTaskInstanceDO == null) {
            return null;
        }
        checkSyncInstance(dppEtlTaskInstanceDO);
        exposeTableMetrics(dppEtlTaskInstanceDO);

        return BeanUtils.toBean(dppEtlTaskInstanceDO, DppEtlTaskInstanceRespVO.class);
    }




    @Override
    public DppEtlTaskInstanceDO getDppEtlTaskInstanceById(Long id) {
        DppEtlTaskInstanceDO instance = dppEtlTaskInstanceMapper.selectById(id);
        if (instance == null) {
            return null;
        }
        checkPythonInstanceAccess(instance);
        checkSyncInstance(instance);
        return fillInstanceDetail(instance);
    }

    private void checkInstancePermission() {
        if (!SecurityUtils.hasPermi("dpp:realTimeDbSync:instance")
                && !SecurityUtils.hasPermi("dppSynchronizeTask:instance:query")) {
            throw new ServiceException("dpp.sync.instance", "同步实例不存在或无权访问");
        }
    }

    private void checkSyncInstance(DppEtlTaskInstanceDO instance) {
        if ("5".equals(instance.getTaskType())) {
            realtimePlanner.checkQueryProject(instance.getProjectId(), instance.getProjectCode());
            if (isStreamingInstance(instance)) {
                checkInstancePermission();
            }
        }
    }

    @Override
    public boolean isStreamingInstance(DppEtlTaskInstanceDO instance) {
        if (!"5".equals(instance.getTaskType())) {
            return false;
        }
        if (instance.getProcessType() == null) {
            boolean streaming = dppEtlTaskInstanceMapper.selectCount(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                    .eq(DppEtlTaskInstanceDO::getId, instance.getId())
                    .apply(DppEtlTaskInstanceMapper.etlProcessTypeCondition("DPP_ETL_TASK_INSTANCE", "5", "1"))) > 0;
            instance.setProcessType(streaming ? "1" : "2");
        }
        return "1".equals(instance.getProcessType());
    }

    @Override
    public DppEtlTaskInstanceRespVO getRealtimeInstance(Long id) {
        checkInstancePermission();
        DppEtlTaskInstanceDO instance = dppEtlTaskInstanceMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getId, id)
                .eq(DppEtlTaskInstanceDO::getTaskType, "5")
                .apply(DppEtlTaskInstanceMapper.etlProcessTypeCondition("DPP_ETL_TASK_INSTANCE", "5", "1")));
        if (instance == null) {
            throw new ServiceException("dpp.sync.instance", "同步实例不存在或无权访问");
        }
        realtimePlanner.checkQueryProject(instance.getProjectId(), instance.getProjectCode());
        instance.setProcessType("1");
        return BeanUtils.toBean(fillInstanceDetail(instance), DppEtlTaskInstanceRespVO.class);
    }

    private DppEtlTaskInstanceDO fillInstanceDetail(DppEtlTaskInstanceDO instance) {
        boolean realtime = isStreamingInstance(instance);
        if (realtime) {
            fillInstanceDisplayInfo(instance);
        }
        fillInstanceDatasources(Collections.singletonList(instance), true);
        exposeTableMetrics(instance);
        SysUser creator = instance.getCreatorId() == null ? null : sysUserService.selectUserById(instance.getCreatorId());
        if (creator != null && "0".equals(creator.getDelFlag())) {
            instance.setCreatePhone(StringUtils.defaultIfBlank(creator.getPhonenumber(), null));
        }
        // 与实例列表一致，按本次执行的负责人取昵称，不读取任务当前配置。
        long ownerId = realtime ? NumberUtils.toLong(instance.getPersonCharge()) : 0;
        if (ownerId > 0) {
            SysUser owner = Long.valueOf(ownerId).equals(instance.getCreatorId()) ? creator : sysUserService.selectUserById(ownerId);
            if (owner != null && "0".equals(owner.getDelFlag())) {
                instance.setPersonChargeName(owner.getNickName());
            }
        }
        if (instance.getProjectId() == null || StringUtils.isBlank(instance.getCatCode())) {
            return instance;
        }

        AttTaskCatReqDTO categoryQuery = AttTaskCatReqDTO.builder()
                .projectId(instance.getProjectId())
                .code(instance.getCatCode())
                .build();
        attTaskCatApiService.getAttTaskCatApiList(categoryQuery)
                .stream()
                .max(Comparator.comparing(AttTaskCatRespDTO::getId))
                .ifPresent(category -> instance.setCatName(category.getName()));
        instance.setCurrentStatus(getInstanceCurrentStatus(instance.getTaskType(), instance.getStatus()));
        return instance;
    }

    private void fillInstanceDatasources(List<DppEtlTaskInstanceDO> instances, boolean includeTableMappings) {
        Map<String, List<DppEtlNodeLogDO>> nodeLogs = new HashMap<>();
        Map<Long, Optional<DppEtlTaskDO>> tasks = new HashMap<>();
        for (DppEtlTaskInstanceDO instance : instances) {
            if (!StringUtils.equalsAny(instance.getTaskType(), "5", "1", "2")) {
                continue;
            }
            if (StringUtils.isNotBlank(instance.getTaskCode()) && instance.getTaskVersion() != null) {
                String key = instance.getTaskCode() + ":" + instance.getTaskVersion();
                List<DppEtlNodeLogDO> nodes = nodeLogs.computeIfAbsent(key, ignored ->
                        dppEtlNodeLogService.listByTaskCode(instance.getTaskCode(), instance.getTaskVersion()));
                fillInstanceDatasourcesFromHistory(instance, nodes);
                if (includeTableMappings) {
                    fillTableMappings(instance, nodes);
                }
            }
            if (!hasInstanceDatasources(instance) && instance.getTaskId() != null && !"1".equals(instance.getProcessType())) {
                // 旧实例的执行版本可能没有节点快照。使用任务详情的数据源摘要补齐缺项。
                tasks.computeIfAbsent(instance.getTaskId(), id -> Optional.ofNullable(dppEtlTaskMapper.getDbSyncTaskById(id)))
                        .filter(task -> StringUtils.equals(instance.getTaskCode(), task.getCode())
                                && Objects.equals(instance.getProjectId(), task.getProjectId()))
                        .ifPresent(task -> fillInstanceDatasourcesFromTask(instance, task));
            }
        }
    }

    private boolean isSyncNode(DppEtlTaskInstanceDO instance, DppEtlNodeLogDO node) {
        return node != null && "ALL_DB_SYNC".equals(node.getComponentType()) && !Boolean.TRUE.equals(node.getDelFlag())
                && (node.getProjectId() == null || Objects.equals(instance.getProjectId(), node.getProjectId()));
    }

    private void fillInstanceDatasourcesFromHistory(DppEtlTaskInstanceDO instance, List<DppEtlNodeLogDO> nodes) {
        boolean readTableTotals = "5".equals(instance.getTaskType());
        for (DppEtlNodeLogDO node : nodes) {
            if ("5".equals(instance.getTaskType()) && !isSyncNode(instance, node)) {
                continue;
            }
            JSONObject params;
            try {
                params = JSON.parseObject(node.getParameters());
                if (params == null) {
                    continue;
                }
                if (readTableTotals && "STREAMING".equals(params.getString("executionMode"))) {
                    instance.setProcessType("1");
                    JSONObject summary = params.getJSONObject("syncTableSummary");
                    if (summary != null) {
                        instance.setSourceTableTotal(summary.getInteger("tableCount"));
                        instance.setTargetTableTotal(summary.getInteger("tableCount"));
                    }
                    readTableTotals = false;
                } else if (readTableTotals && ("BATCH".equals(params.getString("executionMode"))
                        || "BATCH".equals(params.getString("job.mode")))) {
                    readTableTotals = false;
                    try {
                        fillConfiguredTableTotals(instance, params);
                    } catch (JSONException e) {
                        log.debug("无法读取实例 {} 的表清单，节点编码 {}", instance.getId(), node.getCode());
                    }
                }
                fillInstanceDatasource(instance, params, true);
                fillInstanceDatasource(instance, params, false);
            } catch (JSONException e) {
                log.debug("无法读取实例 {} 的节点参数，节点编码 {}", instance.getId(), node.getCode());
                continue;
            }
            if (!readTableTotals && hasInstanceDatasources(instance)) {
                break;
            }
        }
    }

    private void fillConfiguredTableTotals(DppEtlTaskInstanceDO instance, JSONObject params) {
        JSONArray nodes = params.getJSONArray("nodes");
        List<JSONObject> sources = new ArrayList<>();
        List<JSONObject> sinks = new ArrayList<>();
        if (nodes == null) {
            sources.add(params.getJSONObject("source"));
            sinks.add(params.getJSONObject("sink"));
        } else {
            for (int index = 0; index < nodes.size(); index++) {
                JSONObject node = nodes.getJSONObject(index);
                if (node == null) {
                    return;
                }
                if ("SOURCE".equals(node.getString("type"))) {
                    sources.add(node);
                } else if ("SINK".equals(node.getString("type"))) {
                    sinks.add(node);
                }
            }
        }

        Set<List<String>> sourceTables = new HashSet<>();
        Set<String> sourceNames = new HashSet<>();
        for (JSONObject source : sources) {
            JSONObject config = source == null ? null : source.getJSONObject("config");
            JSONArray tables = config == null ? null : config.getJSONArray("table_list");
            if (tables == null || tables.isEmpty()) {
                return;
            }
            for (int index = 0; index < tables.size(); index++) {
                JSONObject table = tables.getJSONObject(index);
                if (table == null) {
                    return;
                }
                if (Boolean.TRUE.equals(table.getBoolean("use_regex"))) {
                    JSONObject snapshot = readTableMetricsSnapshot(instance.getTableMetricsJson());
                    if (snapshot != null) {
                        JSONObject totals = snapshot.getJSONObject("discoveredTableTotals");
                        instance.setSourceTableTotal(totals.getInteger("source"));
                        instance.setTargetTableTotal(totals.getInteger("target"));
                    }
                    return;
                }
                String path = StringUtils.trimToNull(table.getString("table_path"));
                if (path == null) {
                    String name = StringUtils.trimToNull(table.getString("table"));
                    String database = StringUtils.defaultIfBlank(table.getString("database"), config.getString("database"));
                    if (name == null || StringUtils.isBlank(database)) {
                        return;
                    }
                    path = database + "." + name;
                }
                sourceTables.add(Arrays.asList(source.getString("datasourceId"), path));
                sourceNames.add(path.substring(path.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT));
            }
        }
        if (sourceTables.isEmpty()) {
            return;
        }
        instance.setSourceTableTotal(sourceTables.size());

        // 标准整库配置按来源表路由。无法确认各来源会写入独立目标表时，仅回填来源表数。
        JSONObject businessConfig = params.getJSONObject("businessConfig");
        JSONObject businessSink = businessConfig == null ? null : businessConfig.getJSONObject("sink");
        String connector = businessSink == null ? null : businessSink.getString("connectorId");
        if (connector == null || sinks.isEmpty() || sourceNames.size() != sourceTables.size()) {
            return;
        }
        for (JSONObject sink : sinks) {
            JSONObject config = sink == null ? null : sink.getJSONObject("config");
            String table = config == null ? null : config.getString("table");
            if (StringUtils.isBlank(table)
                    || table.replace("${table_name}", "").replace("${schema_name}", "").contains("${")) {
                return;
            }
            String sinkType = sink.getString("connectorType");
            if (nodes == null) {
                if (!StringUtils.equalsAny(sinkType, "Jdbc", "Doris", "StarRocks")
                        || (sourceTables.size() > 1 && !table.contains("${table_name}"))) {
                    return;
                }
            } else {
                // 数仓整库编辑器按表拆分写入组，并在生成拓扑前校验目标表名唯一。
                if (!Objects.equals(1, params.getInteger("schemaVersion")) || params.getJSONArray("edges") == null
                        || !StringUtils.equalsAny(connector, "doris", "starrocks")
                        || !StringUtils.equalsIgnoreCase(connector, sinkType)) {
                    return;
                }
            }
        }
        instance.setTargetTableTotal(sourceTables.size());
    }

    private boolean hasInstanceDatasources(DppEtlTaskInstanceDO instance) {
        return StringUtils.isNotBlank(instance.getSourceLabel()) && StringUtils.isNotBlank(instance.getSourceType())
                && StringUtils.isNotBlank(instance.getSinkLabel()) && StringUtils.isNotBlank(instance.getSinkType());
    }

    private void fillInstanceDatasourcesFromTask(DppEtlTaskInstanceDO instance, DppEtlTaskDO task) {
        JSONObject draft;
        try {
            draft = JSON.parseObject(task.getDraftJson());
        } catch (JSONException e) {
            log.debug("无法读取同步任务 {} 的展示摘要", task.getId());
            draft = null;
        }
        String sourceName = task.getOriginDb();
        String sourceType = task.getOriginType();
        String sinkName = task.getTargetDb();
        String sinkType = task.getTargetType();
        if (draft != null) {
            sourceName = StringUtils.defaultIfBlank(sourceName, draft.getString("originDb"));
            sourceType = StringUtils.defaultIfBlank(sourceType, draft.getString("originType"));
            sinkName = StringUtils.defaultIfBlank(sinkName, draft.getString("targetDb"));
            sinkType = StringUtils.defaultIfBlank(sinkType, draft.getString("targetType"));
        }
        applyInstanceDatasource(instance, true, sourceName, sourceType);
        applyInstanceDatasource(instance, false, sinkName, sinkType);
    }

    private void fillInstanceDatasource(DppEtlTaskInstanceDO instance, JSONObject params, boolean source) {
        if (StringUtils.isNotBlank(source ? instance.getSourceLabel() : instance.getSinkLabel())
                && StringUtils.isNotBlank(source ? instance.getSourceType() : instance.getSinkType())) {
            return;
        }
        String key = source ? "source" : "sink";
        JSONObject businessConfig = params.getJSONObject("businessConfig");
        JSONObject endpoint = businessConfig == null ? null : businessConfig.getJSONObject(key);
        JSONObject config = endpoint == null ? null : endpoint.getJSONObject("config");
        JSONObject execution = params.getJSONObject(key);
        String name = config == null ? null : config.getString("datasourceName");
        String type = config == null ? null : config.getString("datasourceType");
        String datasourceId = config == null ? null : config.getString("datasourceId");
        if (StringUtils.isBlank(datasourceId) && execution != null) {
            datasourceId = execution.getString("datasourceId");
        }
        if (StringUtils.isNotBlank(datasourceId) && (StringUtils.isBlank(name) || StringUtils.isBlank(type))) {
            Long id;
            try {
                id = Long.valueOf(datasourceId);
            } catch (NumberFormatException e) {
                id = null;
            }
            DaDatasourceRespDTO datasource = id == null ? null : daDatasourceApiService.getDatasourceById(id);
            if (datasource != null) {
                name = StringUtils.defaultIfBlank(name, datasource.getDatasourceName());
                type = StringUtils.defaultIfBlank(type, datasource.getDatasourceType());
            }
        }
        if (endpoint != null) {
            type = StringUtils.defaultIfBlank(type, endpoint.getString("connectorId"));
        }
        if (execution != null) {
            type = StringUtils.defaultIfBlank(type, execution.getString("connectorType"));
        }
        applyInstanceDatasource(instance, source, name, type);
    }

    private void applyInstanceDatasource(DppEtlTaskInstanceDO instance, boolean source, String name, String type) {
        String label = StringUtils.defaultIfBlank(name, type);
        if (source) {
            instance.setSourceLabel(StringUtils.defaultIfBlank(instance.getSourceLabel(), label));
            instance.setSourceType(StringUtils.defaultIfBlank(instance.getSourceType(), type));
        } else {
            instance.setSinkLabel(StringUtils.defaultIfBlank(instance.getSinkLabel(), label));
            instance.setSinkType(StringUtils.defaultIfBlank(instance.getSinkType(), type));
        }
    }

    @Override
    public List<DppEtlTaskInstanceDO> getDppEtlTaskInstanceList() {
        return dppEtlTaskInstanceMapper.selectList();
    }

    @Override
    public Map<Long, DppEtlTaskInstanceDO> getDppEtlTaskInstanceMap() {
        List<DppEtlTaskInstanceDO> dppEtlTaskInstanceList = dppEtlTaskInstanceMapper.selectList();
        return dppEtlTaskInstanceList.stream()
                .collect(Collectors.toMap(DppEtlTaskInstanceDO::getId, dppEtlTaskInstanceDO -> dppEtlTaskInstanceDO,
                        // Keep existing value
                        (existing, replacement) -> existing));
    }



    @Override
    public Boolean createTaskInstance(ProcessInstance processInstance) {
        log.info(JSONObject.toJSONString(processInstance));
        //判断是否是数据发现 是直接抛弃
        if (StringUtils.equals(httpProjectCode, String.valueOf(processInstance.getProjectCode()))) {
            return true;
        }
        String dsProcessDefinitionCode = String.valueOf(processInstance.getProcessDefinitionCode());
        DppEtlTaskRespDTO dppEtlTaskRespDTO = dppEtlTaskService.getTaskByTaskCode(dsProcessDefinitionCode);
        if (dppEtlTaskRespDTO == null) {
            log.warn("收到DS流程实例消息但未匹配到DPP任务，processInstanceId={}, processDefinitionCode={}, projectCode={}", processInstance.getId(), processInstance.getProcessDefinitionCode(), processInstance.getProjectCode());
            //判断是否是子任务
            if (processInstance.getIsSubProcess()
                    .getCode() == Flag.YES.getCode() && StringUtils.isNotEmpty(processInstance.getCommandParam())) {
                //redis存储一下这个数据
                redisService.set(TaskConverter.PARENT_PROCESS_INSTANCE_COMMAND_PARAM_KEY + processInstance.getId(), processInstance.getCommandParam(), 60 * 60 * 24);
            }
            return true;
        }
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = DppEtlTaskInstanceDO.builder()
                .id(processInstance.getId())
                .catId(dppEtlTaskRespDTO.getCatId())
                .catCode(dppEtlTaskRespDTO.getCatCode())
                .taskType(dppEtlTaskRespDTO.getType())
                .name(processInstance.getName())
                .taskId(dppEtlTaskRespDTO.getId())
                // 实例必须保存 qData 任务编码，任务列表和实例查询均通过 TASK_CODE = DPP_ETL_TASK.CODE 关联。
                .taskCode(dppEtlTaskRespDTO.getCode())
                .taskVersion(processInstance.getProcessDefinitionVersion())
                .projectId(attProjectApi.getProjectIdByProjectCode(String.valueOf(processInstance.getProjectCode())))
                .projectCode(String.valueOf(processInstance.getProjectCode()))
                .scheduleTime(processInstance.getCommandStartTime())
                .startTime(processInstance.getStartTime())
                .endTime(processInstance.getEndTime())
                .runTimes(processInstance.getRunTimes())
                .commandType(String.valueOf(processInstance.getCommandType().getCode()))
                .maxTryTimes(processInstance.getMaxTryTimes())
                .failureStrategy(String.valueOf(processInstance.getFailureStrategy().getCode()))
                .subTaskFlag(String.valueOf(processInstance.getIsSubProcess().getCode()))
                .status(String.valueOf(processInstance.getState().getCode()))
                .statusHistory(processInstance.getStateHistory())
                .personCharge(dppEtlTaskRespDTO.getPersonCharge())
                .contactNumber(dppEtlTaskRespDTO.getContactNumber())
                .dsId(processInstance.getProcessInstanceId() != null ? processInstance.getProcessInstanceId() : processInstance.getId())
                .build();

        dppEtlTaskInstanceDO.setCreateBy(dppEtlTaskRespDTO.getCreateBy());
        dppEtlTaskInstanceDO.setCreatorId(dppEtlTaskRespDTO.getCreatorId());
        dppEtlTaskInstanceDO.setCreateTime(DateUtils.getNowDate());

        dppEtlTaskInstanceDO.setUpdateBy(dppEtlTaskRespDTO.getCreateBy());
        dppEtlTaskInstanceDO.setUpdatorId(dppEtlTaskRespDTO.getCreatorId());
        dppEtlTaskInstanceDO.setUpdateTime(DateUtils.getNowDate());

        JSONObject commandParam = null;
        if (processInstance.getProcessInstanceId() != null && redisService.hasKey(TaskConverter.PARENT_PROCESS_INSTANCE_COMMAND_PARAM_KEY + processInstance.getProcessInstanceId())) {
            commandParam = JSONObject.parseObject(redisService.get(TaskConverter.PARENT_PROCESS_INSTANCE_COMMAND_PARAM_KEY + processInstance.getProcessInstanceId()));
        } else if (processInstance.getIsSubProcess()
                .getCode() == Flag.YES.getCode() && StringUtils.isNotEmpty(processInstance.getCommandParam())) {
            commandParam = JSONObject.parseObject(processInstance.getCommandParam());
        }
        if (commandParam != null) {
            if (commandParam.containsKey("parentProcessInstanceId")) {
                dppEtlTaskInstanceDO.setParentTaskInstanceId(commandParam.getLong("parentProcessInstanceId"));
            }
            if (commandParam.containsKey("parentTaskInstanceId")) {
                dppEtlTaskInstanceDO.setParentNodeInstanceId(commandParam.getLong("parentTaskInstanceId"));
            }
        }
        boolean saved = this.save(dppEtlTaskInstanceDO);
        if (saved) {
            syncTaskInstanceStat(dppEtlTaskInstanceDO, dppEtlTaskRespDTO, processInstance);
        }
        return saved;
    }

    @Override
    public Boolean updateTaskInstance(ProcessInstance processInstance) {
        log.info(JSONObject.toJSONString(processInstance));
        //判断是否是数据发现 是直接抛弃
        if (StringUtils.equals(httpProjectCode, String.valueOf(processInstance.getProjectCode()))) {
            return true;
        }
        DppEtlTaskInstanceDO old = this.getById(processInstance.getId());
        // 同步任务可能在 SeaTunnel 提交作业前失败，此时不会收到引擎的状态通知。
        if (old != null && Arrays.asList("5", "1", "2").contains(old.getTaskType())) {
            boolean offlineRunning = "1".equals(old.getTaskType()) && isLocalRunningStatus(old.getStatus());
            if (processInstance.getState() == WorkflowExecutionStatus.FAILURE
                    && (offlineRunning || isRealtimeAwaitingSubmission(old))) {
                applyDsInstanceStatus(old, processInstance);
            }
            return true;
        } else if (old == null) {
            //判断是否是子任务
            if (processInstance.getIsSubProcess()
                    .getCode() == Flag.YES.getCode() && StringUtils.isNotEmpty(processInstance.getCommandParam())) {
                //redis存储一下这个数据
                redisService.set(TaskConverter.PARENT_PROCESS_INSTANCE_COMMAND_PARAM_KEY + processInstance.getId(), processInstance.getCommandParam(), 60 * 60 * 24);
            }
            //判断是否是停止任务
            if (processInstance.getCommandType() == CommandType.STOP) {
                //根据ds流程实例id获取获取任务信息
                Long dsProcessInstanceId = processInstance.getId();
                if (dsProcessInstanceId != null) {
                    DppEtlTaskInstanceDO dppEtlTaskInstanceDO = this.getOne(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                            .eq(DppEtlTaskInstanceDO::getDsId, dsProcessInstanceId));
                    if (dppEtlTaskInstanceDO != null) {
                        dppEtlTaskInstanceDO.setEndTime(processInstance.getEndTime());
                        dppEtlTaskInstanceDO.setUpdateTime(DateUtils.getNowDate());
                        dppEtlTaskInstanceDO.setStatus("7");
                        this.updateById(dppEtlTaskInstanceDO);
                        String processInstanceLogKey = TaskConverter.PROCESS_INSTANCE_LOG_KEY + dppEtlTaskInstanceDO.getId();
                        String processInstanceLog = StringUtils.defaultString(redisService.get(processInstanceLogKey));
                        String time = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS");
                        redisService.set(processInstanceLogKey, processInstanceLog + time + " - 任务手动终止", 60 * 5);
                    }
                }
            }
            return true;
        }
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = DppEtlTaskInstanceDO.builder()
                .id(old.getId())
                .scheduleTime(processInstance.getCommandStartTime())
                .startTime(processInstance.getStartTime())
                .endTime(processInstance.getEndTime())
                .status(String.valueOf(processInstance.getState().getCode()))
                .statusHistory(processInstance.getStateHistory())
                .subTaskFlag(String.valueOf(processInstance.getIsSubProcess().getCode()))
                .runTimes(processInstance.getRunTimes())
                .commandType(processInstance.getCommandType() != null ? String.valueOf(processInstance.getCommandType()
                                                                                       .getCode()) : null)
                .build();

        dppEtlTaskInstanceDO.setUpdateTime(DateUtils.getNowDate());

        JSONObject commandParam = null;
        if (processInstance.getProcessInstanceId() != null && redisService.hasKey(TaskConverter.PARENT_PROCESS_INSTANCE_COMMAND_PARAM_KEY + processInstance.getProcessInstanceId())) {
            commandParam = JSONObject.parseObject(redisService.get(TaskConverter.PARENT_PROCESS_INSTANCE_COMMAND_PARAM_KEY + processInstance.getProcessInstanceId()));
        } else if (processInstance.getIsSubProcess()
                .getCode() == Flag.YES.getCode() && StringUtils.isNotEmpty(processInstance.getCommandParam())) {
            commandParam = JSONObject.parseObject(processInstance.getCommandParam());
        }
        if (commandParam != null) {
            if (commandParam.containsKey("parentProcessInstanceId")) {
                dppEtlTaskInstanceDO.setParentTaskInstanceId(commandParam.getLong("parentProcessInstanceId"));
            }
            if (commandParam.containsKey("parentTaskInstanceId")) {
                dppEtlTaskInstanceDO.setParentNodeInstanceId(commandParam.getLong("parentTaskInstanceId"));
            }
        }

        boolean saved = this.saveOrUpdate(dppEtlTaskInstanceDO);
        if (saved) {
            DppEtlTaskInstanceDO updated = this.getById(old.getId());
            DppEtlTaskRespDTO task = dppEtlTaskService.getTaskByTaskCode(old.getTaskCode());
            syncTaskInstanceStat(updated, task, processInstance);
        }
        return saved;
    }

    @Override
    public DppEtlTaskInstanceDO getByDsId(Long dsId) {
        return baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getDsId, dsId));
    }

    @Override
    public Long getIdByDsId(Long dsId) {
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getDsId, dsId));
        if (dppEtlTaskInstanceDO != null) {
            return dppEtlTaskInstanceDO.getId();
        }
        return null;
    }

    @Override
    public PageResult<DppEtlTaskInstanceTreeListRespVO> treeList(DppEtlTaskInstanceTreeListReqVO reqVO) {
        if (StringUtils.isNotEmpty(reqVO.getStartTime())) {
            reqVO.setStartTime(reqVO.getStartTime() + " 00:00:00");
        }
        if (StringUtils.isNotEmpty(reqVO.getEndTime())) {
            reqVO.setEndTime(reqVO.getEndTime() + " 23:59:59");
        }
        IPage<DppEtlTaskInstanceTreeListRespVO> page = baseMapper.treeList(new Page(reqVO.getPageNum(), reqVO.getPageSize()), reqVO);
        if (page != null && page.getRecords() != null && page.getRecords().size() > 0) {
            for (DppEtlTaskInstanceTreeListRespVO record : page.getRecords()) {
                record.setDataId("1_" + record.getId());
                if (record.getStartTime() != null && record.getEndTime() != null) {
                    record.setDuration(DateUtils.format2Duration(record.getEndTime().getTime() - record.getStartTime()
                            .getTime()));
                }
                if (record.getChildren() != null && record.getChildren().size() > 0) {
                    for (DppEtlTaskInstanceTreeListRespVO child : record.getChildren()) {
                        child.setDataId(child.getDataType() + "_" + child.getId());
                        if (child.getStartTime() != null && child.getEndTime() != null) {
                            child.setDuration(DateUtils.format2Duration(child.getEndTime()
                                    .getTime() - child.getStartTime().getTime()));
                        }
                        //Check if it is a sub-task
                        if (StringUtils.equals(String.valueOf(TaskComponentTypeEnum.SUB_PROCESS), child.getNodeType())) {
                            child.setHasChildren(true);
                        }
                    }

                }
            }
        }
        return new PageResult<>(page.getRecords(), page.getTotal());
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public AjaxResult execute(Long taskInstanceId, ExecuteType executeType) {
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = this.getById(taskInstanceId);

        if (dppEtlTaskInstanceDO == null
                || !attProjectApi.hasCurrentUserProjectAccess(dppEtlTaskInstanceDO.getProjectId())) {
            return error("任务实例不存在，请刷新后重试！");
        }
        checkPythonInstanceAccess(dppEtlTaskInstanceDO);
        if ("4".equals(dppEtlTaskInstanceDO.getTaskType())
                && (!SecurityUtils.hasPermi("dpp:jobInstance:list") || !SecurityUtils.hasPermi("dpp:job:once"))) {
            throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
        }
        if (isStreamingInstance(dppEtlTaskInstanceDO)) {
            return controlRealtimeJob(dppEtlTaskInstanceDO, executeType) ? success() : error("操作失败");
        }
        String status = dppEtlTaskInstanceDO.getStatus();
        if (ExecuteType.REPEAT_RUNNING.getCode() == executeType.getCode() && !StringUtils.equals(status, "3") && !StringUtils.equals(status, "5") && !StringUtils.equals(status, "6") && !StringUtils.equals(status, "7")) {
            return error("当前状态无法重跑，请刷新后重试！");
        }
        if (ExecuteType.STOP.getCode() == executeType.getCode() && !StringUtils.equals(status, "0") && !StringUtils.equals(status, "1") && !StringUtils.equals(status, "2") && !StringUtils.equals(status, "3") && !StringUtils.equals(status, "12") && !StringUtils.equals(status, "14")) {
            return error("当前状态无法停止，请刷新后重试！");
        }
        //判断ds流程id是否不为空
        if (dppEtlTaskInstanceDO.getDsId() != null) {
            taskInstanceId = dppEtlTaskInstanceDO.getDsId();
        }
        DsStatusRespDTO dsStatusRespDTO = dsEtlExecutorService.execute(DSExecuteDTO.builder()
                .processInstanceId(taskInstanceId)
                .executeType(executeType)
                .build(), dppEtlTaskInstanceDO.getProjectCode());
        return dsStatusRespDTO.getSuccess() ? success() : error(dsStatusRespDTO.getMsg());
    }

    @Override
    public List<DppEtlTaskInstanceTreeListRespVO> subNodelist(Long taskInstanceId, Long nodeInstanceId) {
        List<DppEtlTaskInstanceTreeListRespVO> list = baseMapper.listSubNodeInstance(taskInstanceId, nodeInstanceId);
        if (list != null && list.size() > 0) {
            list.stream().forEach(e -> {
                e.setDataId("3_" + e.getId());
                if (e.getStartTime() != null && e.getEndTime() != null) {
                    e.setDuration(DateUtils.format2Duration(e.getEndTime().getTime() - e.getStartTime().getTime()));
                }
            });
        }
        return list;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public String getLogByTaskInstanceId(Long taskInstanceId) {
        DppEtlTaskInstanceDO instance = getById(taskInstanceId);
        if (instance == null) {
            throw new ServiceException("任务实例不存在");
        }
        if (isStreamingInstance(instance)) {
            realtimePlanner.checkQueryProject(instance.getProjectId(), instance.getProjectCode());
            if (!SecurityUtils.hasPermi("dppSynchronizeTask:instance:downloadLog")) {
                throw new ServiceException("dpp.sync.instance", "同步实例不存在或无权访问");
            }
            return readTaskInstanceLogWithStatusSync(instance, null, false);
        }
        checkSyncInstance(instance);
        return StringUtils.defaultString(readTaskInstanceLog(instance, true).getLog());
    }

    /**
     * 读取任务级日志并同步实例状态，作业关联的节点限定在已授权项目内。
     */
    private String readTaskInstanceLogWithStatusSync(DppEtlTaskInstanceDO dppEtlTaskInstanceDO, Long jobProjectId, boolean preview) {
        Long taskInstanceId = dppEtlTaskInstanceDO.getId();
        dppEtlTaskInstanceDO = syncRunningTaskInstanceStatus(dppEtlTaskInstanceDO);
        String taskType = dppEtlTaskInstanceDO.getTaskType();
        String taskLog = "";
        if (StringUtils.equalsAny(taskType, "1", "2", "5")) {
            // 查看和下载共用展示文本，原始日志保留在执行端。
            taskLog = SCHEDULER_NAME_IN_LOG.matcher(getSyncInstanceLog(dppEtlTaskInstanceDO)).replaceAll("[执行服务]");
            // 运行中暂未产生可用日志时仍返回实例信息，供弹窗继续刷新。
            if (StringUtils.isNotBlank(taskLog) || (preview && isLocalRunningStatus(dppEtlTaskInstanceDO.getStatus())
                    && isStreamingInstance(dppEtlTaskInstanceDO))) {
                return taskLog;
            }
            throw new ServiceException("节点日志已过期或被清理，无法查看", 601);
        }

        List<DppEtlNodeInstanceDO> dppEtlNodeInstanceDOList = dppEtlTNodeInstanceService.list(Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                .select(DppEtlNodeInstanceDO::getId, DppEtlNodeInstanceDO::getDsId, DppEtlNodeInstanceDO::getNodeCode)
                .eq(jobProjectId != null, DppEtlNodeInstanceDO::getProjectId, jobProjectId)
                .eq(DppEtlNodeInstanceDO::getTaskInstanceId, taskInstanceId)
                .orderByAsc(DppEtlNodeInstanceDO::getStartTime, DppEtlNodeInstanceDO::getId));

        // 优先按实例的任务编码和版本获取快照，用于恢复节点定义顺序；文件入库实例可能没有任务日志快照。
        DppEtlTaskLogRespVO taskSnapshot = dppEtlTaskLogService.getDppEtlTaskLogById(DppEtlTaskLogPageReqVO.builder()
                    .code(dppEtlTaskInstanceDO.getTaskCode())
                    .version(dppEtlTaskInstanceDO.getTaskVersion())
                    .build());

        List<DppEtlNodeInstanceDO> orderedNodeInstances = orderNodeInstancesByTaskSnapshot(taskSnapshot, dppEtlNodeInstanceDOList, taskInstanceId);
        StringBuilder logBuilder = new StringBuilder();
        for (DppEtlNodeInstanceDO nodeInstance : orderedNodeInstances) {
            String nodeLog = dppEtlTNodeInstanceService.getFullNodeInstanceLog(nodeInstance);
            if (StringUtils.isNotBlank(nodeLog)) {
                logBuilder.append(nodeLog);
                if (!nodeLog.endsWith("\n")) {
                    logBuilder.append('\n');
                }
            }
        }
        if (logBuilder.length() > 0) {
            taskLog = logBuilder.toString();
        }

        return taskLog;
    }

    /**
     * 精确版本快照存在时优先使用快照顺序；快照缺失、异常或遗漏的节点按实际运行顺序追加。
     */
    private List<DppEtlNodeInstanceDO> orderNodeInstancesByTaskSnapshot(DppEtlTaskLogRespVO taskSnapshot, List<DppEtlNodeInstanceDO> nodeInstances, Long taskInstanceId) {
        if (taskSnapshot == null || StringUtils.isBlank(taskSnapshot.getLocations())) {
            return nodeInstances;
        }

        JSONArray locations;
        try {
            locations = JSONArray.parseArray(taskSnapshot.getLocations());
        } catch (Exception e) {
            log.warn("解析任务快照节点位置失败，改用实际节点实例顺序，taskInstanceId={}", taskInstanceId, e);
            return nodeInstances;
        }

        Map<String, Deque<DppEtlNodeInstanceDO>> nodeInstancesByCode = new HashMap<>();
        for (DppEtlNodeInstanceDO nodeInstance : nodeInstances) {
            nodeInstancesByCode.computeIfAbsent(nodeInstance.getNodeCode(), key -> new ArrayDeque<>())
                    .addLast(nodeInstance);
        }

        List<DppEtlNodeInstanceDO> orderedNodeInstances = new ArrayList<>(nodeInstances.size());
        Set<Long> addedNodeInstanceIds = new HashSet<>();
        for (Object item : locations) {
            if (!(item instanceof JSONObject)) {
                continue;
            }
            Object taskCode = ((JSONObject) item).get("taskCode");
            Deque<DppEtlNodeInstanceDO> matchedNodeInstances = taskCode == null ? null : nodeInstancesByCode.get(String.valueOf(taskCode));
            if (matchedNodeInstances != null && !matchedNodeInstances.isEmpty()) {
                DppEtlNodeInstanceDO nodeInstance = matchedNodeInstances.removeFirst();
                orderedNodeInstances.add(nodeInstance);
                addedNodeInstanceIds.add(nodeInstance.getId());
            }
        }
        for (DppEtlNodeInstanceDO nodeInstance : nodeInstances) {
            if (addedNodeInstanceIds.add(nodeInstance.getId())) {
                orderedNodeInstances.add(nodeInstance);
            }
        }
        return orderedNodeInstances;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public DppEtlTaskInstanceLogDetailRespVO getLogDetailByTaskInstanceId(Long taskInstanceId) {
        return readTaskInstanceLog(getLogInstance(taskInstanceId), false);
    }

    private DppEtlTaskInstanceDO getLogInstance(Long id) {
        DppEtlTaskInstanceDO instance = getById(id);
        if (instance == null) {
            throw new ServiceException("任务实例不存在");
        }
        checkSyncInstance(instance);
        return instance;
    }

    private DppEtlTaskInstanceLogDetailRespVO readLogDetail(DppEtlTaskInstanceDO instance, Long jobProjectId) {
        String log = readTaskInstanceLogWithStatusSync(instance, jobProjectId, true);
        // 日志查询可能补写调度状态和结束时间。
        instance = getById(instance.getId());
        return buildTaskInstanceLogDetail(instance, log);
    }

    private DppEtlTaskInstanceLogDetailRespVO buildTaskInstanceLogDetail(DppEtlTaskInstanceDO taskInstance, String log) {
        DppEtlTaskInstanceLogDetailRespVO respVO = new DppEtlTaskInstanceLogDetailRespVO();
        respVO.setTaskInstanceId(taskInstance.getId());
        respVO.setTaskName(taskInstance.getName());
        respVO.setStatus(taskInstance.getStatus());
        respVO.setStatusName(getInstanceStatusName(taskInstance.getTaskType(), taskInstance.getStatus()));
        respVO.setCurrentStatus(getInstanceCurrentStatus(taskInstance.getTaskType(), taskInstance.getStatus()));
        respVO.setStartTime(taskInstance.getStartTime());
        respVO.setRefreshTime(new Date());
        respVO.setDuration(getTaskInstanceDuration(taskInstance));
        respVO.setLogList(parseLogLines(log, null, 0));
        respVO.setLog(log);

        return respVO;
    }

    /** 运行中日志每次全量拉取，只返回最近部分，避免长时间运行的实时任务把接口拖慢。 */
    private static final int LIVE_LOG_MAX_CHARS = 2 * 1024 * 1024;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public DppEtlTaskInstanceLogDetailRespVO getSeaTunnelLiveLogDetail(Long taskInstanceId) {
        return trimLiveLog(getLogDetailByTaskInstanceId(taskInstanceId));
    }

    private DppEtlTaskInstanceLogDetailRespVO trimLiveLog(DppEtlTaskInstanceLogDetailRespVO detail) {
        String log = detail.getLog();
        if (log != null && log.length() > LIVE_LOG_MAX_CHARS) {
            String tail = tailLiveLog(log);
            detail.setLog(tail);
            detail.setLogList(parseLogLines(tail, null, 0));
        }
        return detail;
    }

    /**
     * 只读拉取运行中日志：优先 SeaTunnel 作业日志，作业尚未提交时退回调度 Worker 日志。
     * 不写 Redis、不改实例，避免与 MQ 轮询链路互相影响。
     */
    private String readSeaTunnelLog(DppEtlTaskInstanceDO instance) {
        String jobId = instance.getJobId();
        String workerLog = null;
        if (StringUtils.isBlank(jobId) && StringUtils.isNotBlank(instance.getProjectCode())) {
            Long processId = instance.getDsId() != null ? instance.getDsId() : instance.getId();
            try {
                workerLog = dsEtlTaskService.getSeaTunnelWorkerLog(instance.getProjectCode(), processId);
            } catch (RuntimeException e) {
                log.debug("运行中读取调度 Worker 日志失败，taskInstanceId={}", instance.getId(), e);
            }
            if (StringUtils.isNotBlank(workerLog)) {
                Matcher matcher = DppEtlNodeInstanceServiceImpl.SEATUNNEL_JOB_ID_PATTERN.matcher(workerLog);
                while (matcher.find()) {
                    jobId = matcher.group(1);
                }
            }
        }
        String engineLog = StringUtils.isBlank(jobId) ? null : readSeaTunnelJobLog(instance.getId(), jobId);
        return StringUtils.isNotBlank(engineLog) ? engineLog : workerLog;
    }

    private String readSeaTunnelJobLog(Long taskInstanceId, String jobId) {
        try {
            List<StLogFileRespDTO> files = seatunnelLogService.logs(jobId, "json");
            if (files == null || files.isEmpty()) {
                return null;
            }
            StringBuilder content = new StringBuilder();
            for (StLogFileRespDTO file : files) {
                if (file == null || StringUtils.isBlank(file.getLogLink())) {
                    continue;
                }
                String part = seatunnelLogService.logContentByLink(file.getLogLink());
                if (StringUtils.isNotBlank(part)) {
                    content.append(part);
                    if (!part.endsWith("\n")) {
                        content.append('\n');
                    }
                }
            }
            return content.toString();
        } catch (RuntimeException e) {
            log.warn("运行中读取 SeaTunnel 作业日志失败，taskInstanceId={}, jobId={}", taskInstanceId, jobId, e);
            return null;
        }
    }

    private String tailLiveLog(String content) {
        if (content == null || content.length() <= LIVE_LOG_MAX_CHARS) {
            return content;
        }
        String tail = content.substring(content.length() - LIVE_LOG_MAX_CHARS);
        int lineStart = tail.indexOf('\n');
        if (lineStart >= 0 && lineStart < tail.length() - 1) {
            tail = tail.substring(lineStart + 1);
        }
        return "...（日志较长，仅展示最近部分）\n" + tail;
    }

    @Override
    public DppEtlTaskInstanceLogDetailRespVO getJobNodeLog(Long jobInstanceId, Long nodeInstanceId, Long childId) {
        if (jobInstanceId == null || nodeInstanceId == null || childId == null || jobInstanceId.equals(childId)) {
            throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
        }
        DppEtlTaskInstanceDO job = getById(jobInstanceId);
        checkJobAccess(job);
        DppEtlNodeInstanceDO node = dppEtlTNodeInstanceService.getById(nodeInstanceId);
        DppEtlTaskInstanceDO child = getById(childId);
        if (node == null || !"SUB_PROCESS".equals(node.getNodeType()) || !jobInstanceId.equals(node.getTaskInstanceId())
                || !job.getProjectId().equals(node.getProjectId()) || child == null
                || !job.getProjectId().equals(child.getProjectId()) || !Objects.equals(job.getProjectCode(), child.getProjectCode())) {
            throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
        }
        Long parentNodeId = node.getDsId() == null ? node.getId() : node.getDsId();
        if (!jobInstanceId.equals(child.getParentTaskInstanceId()) || !parentNodeId.equals(child.getParentNodeInstanceId())) {
            // 老数据或乱序回调尚未落库时，重新核对详情中使用的 DS 映射。查询失败不能降级为普通任务。
            List<DppEtlTaskInstanceDO> matches = completeJobChildren(job, Collections.singletonList(node), Collections.emptyList());
            if (matches.stream().noneMatch(item -> childId.equals(item.getId()) && parentNodeId.equals(item.getParentNodeInstanceId()))) {
                throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
            }
        }
        checkPythonInstanceAccess(child);
        return readLogDetail(child, job.getProjectId());
    }

    @Override
    public DppEtlTaskInstanceLogDetailRespVO getJobLogDetailByTaskInstanceId(Long taskInstanceId) {
        DppEtlTaskInstanceDO rootInstance = this.getById(taskInstanceId);
        checkJobAccess(rootInstance);
        rootInstance = syncRunningTaskInstanceStatus(rootInstance);
        List<DppEtlTaskInstanceDO> taskInstances = listJobTaskInstances(rootInstance);
        List<Long> taskInstanceIds = taskInstances.stream()
                .map(DppEtlTaskInstanceDO::getId)
                .collect(Collectors.toList());
        List<DppEtlNodeInstanceDO> nodeInstances = taskInstanceIds.isEmpty() ? Collections.emptyList()
                : dppEtlTNodeInstanceService.list(Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                        .eq(DppEtlNodeInstanceDO::getProjectId, rootInstance.getProjectId())
                        .in(DppEtlNodeInstanceDO::getTaskInstanceId, taskInstanceIds)
                        .orderByAsc(DppEtlNodeInstanceDO::getStartTime)
                        .orderByAsc(DppEtlNodeInstanceDO::getId));

        // 汇总日志会直接读取缓存，包括尚未产生节点日志的子任务。
        taskInstances.forEach(this::checkPythonInstanceAccess);
        Map<Long, DppEtlTaskInstanceDO> taskInstanceMap = taskInstances.stream()
                .collect(Collectors.toMap(DppEtlTaskInstanceDO::getId, value -> value));
        Set<Long> instantiatedSubProcessNodeIds = taskInstances.stream()
                .map(DppEtlTaskInstanceDO::getParentNodeInstanceId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> taskLogs = taskInstances.stream()
                .collect(Collectors.toMap(DppEtlTaskInstanceDO::getId, instance -> StringUtils.defaultString(readStoredTaskInstanceLog(instance.getId()))));
        Map<Long, List<DppEtlNodeInstanceDO>> nodesByTaskInstance = nodeInstances.stream()
                .collect(Collectors.groupingBy(DppEtlNodeInstanceDO::getTaskInstanceId));
        Map<Long, String> nodeLogs = nodeInstances.stream()
                .collect(Collectors.toMap(DppEtlNodeInstanceDO::getId, dppEtlTNodeInstanceService::getFullNodeInstanceLog));
        Map<Long, String> supplementalTaskLogs = taskInstances.stream()
                .collect(Collectors.toMap(DppEtlTaskInstanceDO::getId, instance -> buildSupplementalTaskLog(taskLogs.get(instance.getId()), nodesByTaskInstance.getOrDefault(instance.getId(), Collections.emptyList()), nodeLogs)));

        List<JobLogSection> sections = new ArrayList<>();
        sections.add(JobLogSection.fromTask("作业", rootInstance, null, supplementalTaskLogs.get(rootInstance.getId())));
        for (DppEtlTaskInstanceDO taskInstance : taskInstances) {
            if (!Objects.equals(taskInstance.getId(), rootInstance.getId())) {
                DppEtlTaskInstanceDO parent = taskInstanceMap.get(taskInstance.getParentTaskInstanceId());
                sections.add(JobLogSection.fromTask("子流程", taskInstance, parent == null ? null : parent.getName(), supplementalTaskLogs.get(taskInstance.getId())));
            }
        }
        for (DppEtlNodeInstanceDO nodeInstance : nodeInstances) {
            if (StringUtils.equals("SUB_PROCESS", nodeInstance.getNodeType()) && instantiatedSubProcessNodeIds.contains(nodeInstance.getId())) {
                continue;
            }
            DppEtlTaskInstanceDO owner = taskInstanceMap.get(nodeInstance.getTaskInstanceId());
            String ownerName = owner != null && !Objects.equals(owner.getId(), rootInstance.getId()) ? owner.getName() : null;
            sections.add(JobLogSection.fromNode(nodeInstance, ownerName, nodeLogs.get(nodeInstance.getId())));
        }

        sections.sort((left, right) -> {
            if (left.root) {
                return right.root ? 0 : -1;
            }
            if (right.root) {
                return 1;
            }
            Date leftTime = left.startTime != null ? left.startTime : left.submitTime;
            Date rightTime = right.startTime != null ? right.startTime : right.submitTime;
            int timeCompare = Comparator.nullsLast(Date::compareTo).compare(leftTime, rightTime);
            return timeCompare != 0 ? timeCompare : Long.compare(left.id, right.id);
        });

        JobErrorInfo errorInfo = findJobErrorInfo(sections, taskLogs);

        List<DppEtlTaskInstanceLogLineRespVO> logList = new ArrayList<>();
        for (JobLogSection section : sections) {
            appendJobSection(section, logList);
        }
        sortJobLogLines(logList);

        // 同步后重新查询，使页头状态和时间使用最新值。
        rootInstance = this.getById(taskInstanceId);
        DppEtlTaskInstanceLogDetailRespVO respVO = new DppEtlTaskInstanceLogDetailRespVO();
        respVO.setTaskInstanceId(taskInstanceId);
        respVO.setTaskName(rootInstance.getName());
        respVO.setStatus(rootInstance.getStatus());
        respVO.setStatusName(getInstanceStatusName(rootInstance.getTaskType(), rootInstance.getStatus()));
        respVO.setCurrentStatus(getInstanceCurrentStatus(rootInstance.getTaskType(), rootInstance.getStatus()));
        respVO.setStartTime(rootInstance.getStartTime());
        respVO.setRefreshTime(new Date());
        respVO.setDuration(getTaskInstanceDuration(rootInstance));
        if (errorInfo != null) {
            respVO.setErrorReason(errorInfo.reason);
            respVO.setErrorDetail(errorInfo.detail);
            respVO.setFailedStage(errorInfo.failedStage);
            respVO.setFailedNodeInstanceId(errorInfo.nodeInstanceId);
            respVO.setFailedNodeName(errorInfo.nodeName);
        }
        respVO.setLogList(logList);
        respVO.setLog(buildFlatJobLog(logList));
        return respVO;
    }

    private List<DppEtlTaskInstanceDO> listJobTaskInstances(DppEtlTaskInstanceDO rootInstance) {
        List<DppEtlTaskInstanceDO> result = new ArrayList<>();
        result.add(rootInstance);
        Set<Long> visited = new HashSet<>();
        visited.add(rootInstance.getId());
        List<Long> parentIds = Collections.singletonList(rootInstance.getId());
        while (!parentIds.isEmpty()) {
            List<DppEtlTaskInstanceDO> children = this.list(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                    .eq(DppEtlTaskInstanceDO::getProjectId, rootInstance.getProjectId())
                    .in(DppEtlTaskInstanceDO::getParentTaskInstanceId, parentIds)
                    .eq(DppEtlTaskInstanceDO::getTaskType, "4")
                    .orderByAsc(DppEtlTaskInstanceDO::getStartTime)
                    .orderByAsc(DppEtlTaskInstanceDO::getId));
            List<Long> nextParentIds = new ArrayList<>();
            for (DppEtlTaskInstanceDO child : children) {
                if (visited.add(child.getId())) {
                    result.add(child);
                    nextParentIds.add(child.getId());
                }
            }
            parentIds = nextParentIds;
        }
        return result;
    }

    private String getSyncInstanceLog(DppEtlTaskInstanceDO instance) {
        if (isStreamingInstance(instance)) {
            String jobId = instance.getJobId();
            String content = validJobId(jobId) ? readSeaTunnelJobLog(instance.getId(), jobId) : null;
            if (StringUtils.isBlank(content)) {
                content = readRealtimeWorkerLog(instance);
            }
            return DppEtlNodeInstanceServiceImpl.maskSyncLog(content);
        }
        String cachedLog = readStoredTaskInstanceLog(instance.getId());
        if (StringUtils.isNotBlank(cachedLog)) {
            return cachedLog;
        }
        return StringUtils.defaultString(readSeaTunnelLog(instance));
    }


    /** 只回退到同次调度执行，恢复前的 Worker 日志不能串到新作业。 */
    private String readRealtimeWorkerLog(DppEtlTaskInstanceDO instance) {
        String projectCode = instance.getProjectCode();
        Long processId = instance.getDsId();
        if (processId == null || processId <= 0 || StringUtils.isBlank(projectCode)) {
            return null;
        }
        try {
            if (!matchesExecution(instance, dsEtlTaskService.getProcessInstanceById(projectCode, processId))) {
                return null;
            }
            String worker = dsEtlTaskService.getSeaTunnelWorkerLog(projectCode, processId);
            String jobId = instance.getJobId();
            return StringUtils.isBlank(jobId) || jobId.equals(findSubmittedJob(worker, true)) ? worker : null;
        } catch (RuntimeException e) {
            log.warn("读取整库实时 Worker 日志失败，实例={}，异常类型={}", instance.getId(), e.getClass().getSimpleName());
            return null;
        }
    }

    /**
     * 整场日志会重复包含节点输出，扣除已读取的节点日志后仅保留调度信息和缺失的异常片段。
     */
    private String buildSupplementalTaskLog(String taskLog, List<DppEtlNodeInstanceDO> ownedNodes, Map<Long, String> nodeLogs) {
        String supplementalLog = StringUtils.defaultString(taskLog);
        for (DppEtlNodeInstanceDO node : ownedNodes) {
            String nodeLog = nodeLogs.get(node.getId());
            if (StringUtils.isNotBlank(nodeLog)) {
                supplementalLog = StringUtils.replace(supplementalLog, nodeLog, "");
            }
        }
        return supplementalLog.trim();
    }

    private void appendJobSection(JobLogSection section, List<DppEtlTaskInstanceLogLineRespVO> logList) {
        String stage = section.type + "：" + section.name;
        Date headerTime = section.submitTime != null ? section.submitTime : section.startTime;
        appendJobLogLine(logList, headerTime, "INFO", stage, "========== " + stage + " ==========", null);
        appendJobLogLine(logList, headerTime, "INFO", stage, "实例ID：" + section.id, null);
        if (section.submitTime != null) {
            appendJobLogLine(logList, section.submitTime, "INFO", stage, "提交时间：" + formatJobLogTime(section.submitTime), null);
        }
        if (section.startTime != null) {
            appendJobLogLine(logList, section.startTime, "INFO", stage, "开始时间：" + formatJobLogTime(section.startTime), null);
        }
        Date statusTime = section.endTime != null ? section.endTime : (section.startTime != null ? section.startTime : section.submitTime);
        appendJobLogLine(logList, statusTime, statusLogLevel(section.status), stage, section.type + "状态：" + getInstanceStatusName("4", section.status), null);
        if (section.endTime != null) {
            appendJobLogLine(logList, section.endTime, "INFO", stage, "结束时间：" + formatJobLogTime(section.endTime), null);
        }
        if (StringUtils.isNotBlank(section.duration)) {
            appendJobLogLine(logList, statusTime, "INFO", stage, "运行时长：" + section.duration, null);
        }
        if (StringUtils.isNotBlank(section.ownerName)) {
            appendJobLogLine(logList, section.submitTime, "INFO", stage, "所属子流程：" + section.ownerName, null);
        }
        if (StringUtils.isNotBlank(section.log)) {
            Date fallbackTime = section.startTime != null ? section.startTime : section.submitTime;
            List<DppEtlTaskInstanceLogLineRespVO> sectionLogList = parseLogLines(section.log, stage, logList.size());
            for (DppEtlTaskInstanceLogLineRespVO line : sectionLogList) {
                line.setStage(StringUtils.defaultIfBlank(line.getStage(), stage));
                line.setLogTime(normalizeJobLogTime(line.getLogTime(), fallbackTime));
            }
            logList.addAll(sectionLogList);
        }
    }

    private void appendJobLogLine(List<DppEtlTaskInstanceLogLineRespVO> logList, Date time, String level, String stage, String content, String detailContent) {
        DppEtlTaskInstanceLogLineRespVO line = new DppEtlTaskInstanceLogLineRespVO();
        line.setLineNo(logList.size() + 1);
        line.setLogTime(formatJobLogTimeWithMillis(time));
        line.setLevel(level);
        line.setStage(stage);
        line.setContent(content);
        line.setDetailContent(StringUtils.defaultIfBlank(detailContent, content));
        logList.add(line);
    }

    private String normalizeJobLogTime(String logTime, Date fallbackTime) {
        String normalizedTime = StringUtils.trim(logTime);
        Matcher fullTimeMatcher = JOB_LOG_FULL_TIME_PATTERN.matcher(normalizedTime);
        if (fullTimeMatcher.matches()) {
            return fullTimeMatcher.group(1) + "." + normalizeMillis(fullTimeMatcher.group(2));
        }
        Matcher timeOnlyMatcher = JOB_LOG_TIME_ONLY_PATTERN.matcher(normalizedTime);
        if (timeOnlyMatcher.matches() && fallbackTime != null) {
            return DateUtil.format(fallbackTime, "yyyy-MM-dd") + " " + timeOnlyMatcher.group(1) + "." + normalizeMillis(timeOnlyMatcher.group(2));
        }
        return formatJobLogTimeWithMillis(fallbackTime);
    }

    private String normalizeMillis(String millis) {
        return StringUtils.rightPad(StringUtils.defaultIfBlank(millis, "0"), 3, '0');
    }

    private void sortJobLogLines(List<DppEtlTaskInstanceLogLineRespVO> logList) {
        logList.sort(Comparator.comparing(DppEtlTaskInstanceLogLineRespVO::getLogTime, Comparator.nullsLast(String::compareTo)));
        for (int index = 0; index < logList.size(); index++) {
            logList.get(index).setLineNo(index + 1);
        }
    }

    private String buildFlatJobLog(List<DppEtlTaskInstanceLogLineRespVO> logList) {
        StringBuilder fullLog = new StringBuilder();
        for (DppEtlTaskInstanceLogLineRespVO line : logList) {
            if (StringUtils.isNotBlank(line.getLogTime())) {
                fullLog.append('[').append(line.getLogTime()).append("] ");
            }
            fullLog.append('[').append(StringUtils.defaultIfBlank(line.getLevel(), "INFO")).append("] ");
            if (StringUtils.isNotBlank(line.getStage())) {
                fullLog.append('[').append(line.getStage()).append("] ");
            }
            String logContent = StringUtils.defaultIfBlank(line.getDetailContent(), line.getContent());
            fullLog.append(logContent);
            if (!StringUtils.endsWith(logContent, "\n")) {
                fullLog.append('\n');
            }
        }
        return fullLog.toString();
    }

    private JobErrorInfo extractErrorInfo(JobLogSection section, String logContent) {
        if (StringUtils.isBlank(logContent)) {
            return null;
        }
        for (DppEtlTaskInstanceLogLineRespVO line : parseLogLines(logContent, null, 0)) {
            String content = StringUtils.defaultIfBlank(line.getContent(), line.getDetailContent()).trim();
            String detail = StringUtils.defaultIfBlank(line.getDetailContent(), content).trim();
            if (isSpecificErrorLine(line.getLevel(), content, detail)) {
                String firstLine = StringUtils.substringBefore(content, "\n").trim();
                JobErrorInfo info = new JobErrorInfo();
                info.reason = firstLine.length() > 500 ? firstLine.substring(0, 500) : firstLine;
                info.detail = detail;
                info.failedStage = section.node ? "节点执行" : (section.root ? "作业调度" : "子流程调度");
                if (section.node) {
                    info.nodeInstanceId = section.id;
                    info.nodeName = section.name;
                }
                return info;
            }
        }
        return null;
    }

    private JobErrorInfo findJobErrorInfo(List<JobLogSection> sections, Map<Long, String> taskLogs) {
        // 优先失败节点，避免被根作业的“执行失败”等通用说明覆盖。
        for (JobLogSection section : sections) {
            if (section.node && StringUtils.equals("6", section.status)) {
                JobErrorInfo info = extractErrorInfo(section, section.log);
                if (info != null) {
                    return info;
                }
            }
        }
        // 失败节点无日志时，从子流程、根作业的整场日志中提取调度异常。
        for (JobLogSection section : sections) {
            if (!section.node && StringUtils.equals("6", section.status)) {
                JobErrorInfo info = extractErrorInfo(section, taskLogs.get(section.id));
                if (info != null) {
                    return info;
                }
            }
        }
        // 状态同步可能滞后，最后扫描所有现有日志，但仍优先节点。
        for (JobLogSection section : sections) {
            JobErrorInfo info = extractErrorInfo(section, section.node ? section.log : taskLogs.get(section.id));
            if (info != null) {
                return info;
            }
        }
        return null;
    }

    private boolean isSpecificErrorLine(String level, String content, String detail) {
        boolean errorLike = StringUtils.equals("ERROR", level) || StringUtils.containsIgnoreCase(detail, "Exception") || StringUtils.containsIgnoreCase(detail, "Caused by") || StringUtils.containsIgnoreCase(detail, "SQLState") || StringUtils.containsIgnoreCase(detail, "exit code") || StringUtils.contains(content, "异常") || StringUtils.contains(content, "失败");
        if (!errorLike) {
            return false;
        }
        String normalized = StringUtils.remove(StringUtils.deleteWhitespace(content), "：");
        normalized = StringUtils.substringAfterLast(normalized, "]");
        return !Arrays.asList("失败", "执行失败", "任务失败", "任务执行失败", "节点失败", "节点执行失败", "作业执行失败")
                .contains(normalized);
    }

    private String statusLogLevel(String status) {
        if (StringUtils.equals("6", status)) {
            return "ERROR";
        }
        if (StringUtils.equals(status, "5") || StringUtils.equals(status, "9")) {
            return "WARN";
        }
        return "INFO";
    }

    private String formatJobLogTime(Date time) {
        return time == null ? "-" : DateUtil.format(time, "yyyy-MM-dd HH:mm:ss");
    }

    private String formatJobLogTimeWithMillis(Date time) {
        return time == null ? null : DateUtil.format(time, "yyyy-MM-dd HH:mm:ss.SSS");
    }

    private static final class JobLogSection {
        private Long id;
        private String type;
        private String name;
        private String ownerName;
        private String status;
        private Date submitTime;
        private Date startTime;
        private Date endTime;
        private String duration;
        private String log;
        private boolean root;
        private boolean node;

        private static JobLogSection fromTask(String type, DppEtlTaskInstanceDO instance, String ownerName, String log) {
            JobLogSection section = new JobLogSection();
            section.id = instance.getId();
            section.type = type;
            section.name = instance.getName();
            section.ownerName = ownerName;
            section.status = instance.getStatus();
            section.submitTime = instance.getScheduleTime();
            section.startTime = instance.getStartTime();
            section.endTime = instance.getEndTime();
            section.duration = duration(instance.getStartTime(), instance.getEndTime(), instance.getStatus());
            section.log = log;
            section.root = StringUtils.equals("作业", type);
            return section;
        }

        private static JobLogSection fromNode(DppEtlNodeInstanceDO instance, String ownerName, String log) {
            JobLogSection section = new JobLogSection();
            section.id = instance.getId();
            section.type = "节点";
            section.name = instance.getName();
            section.ownerName = ownerName;
            section.status = instance.getStatus();
            section.submitTime = instance.getSubmitTime();
            section.startTime = instance.getStartTime();
            section.endTime = instance.getEndTime();
            section.duration = duration(instance.getStartTime(), instance.getEndTime(), instance.getStatus());
            section.log = log;
            section.node = true;
            return section;
        }

        private static String duration(Date startTime, Date endTime, String status) {
            if (startTime == null) {
                return null;
            }
            Date actualEndTime = LOCAL_RUNNING_STATUSES.contains(status) ? new Date() : endTime;
            return actualEndTime == null ? null : DateUtils.format2Duration(actualEndTime.getTime() - startTime.getTime());
        }
    }

    private static final class JobErrorInfo {
        private String failedStage;
        private Long nodeInstanceId;
        private String nodeName;
        private String reason;
        private String detail;
    }

    private String getTaskInstanceDuration(DppEtlTaskInstanceDO taskInstance) {
        if (taskInstance == null || taskInstance.getStartTime() == null) {
            return null;
        }
        Date endTime = isRunningInstanceStatus(taskInstance.getTaskType(), taskInstance.getStatus()) ? new Date() : taskInstance.getEndTime();
        if (endTime == null) {
            return null;
        }
        return DateUtils.format2Duration(endTime.getTime() - taskInstance.getStartTime().getTime());
    }

    private List<DppEtlTaskInstanceLogLineRespVO> parseLogLines(String logContent, String defaultStage, int lineNoOffset) {
        List<DppEtlTaskInstanceLogLineRespVO> list = new ArrayList<>();
        if (StringUtils.isBlank(logContent)) {
            return list;
        }
        String[] lines = logContent.split("\\r?\\n");
        DppEtlTaskInstanceLogLineRespVO lastLine = null;
        for (String line : lines) {
            if (StringUtils.isBlank(line)) {
                continue;
            }
            Matcher dsMatcher = DS_LOG_LINE_PATTERN.matcher(line);
            boolean matched = dsMatcher.matches();
            if (!matched) {
                dsMatcher = SEATUNNEL_LOG_LINE_PATTERN.matcher(line);
                matched = dsMatcher.matches();
            }
            if (matched) {
                DppEtlTaskInstanceLogLineRespVO item = new DppEtlTaskInstanceLogLineRespVO();
                item.setLineNo(lineNoOffset + list.size() + 1);
                item.setLogTime(dsMatcher.group("time").replace(',', '.'));
                item.setLevel(dsMatcher.group("level"));
                item.setStage(defaultStage);
                item.setContent(dsMatcher.group("content"));
                item.setDetailContent(dsMatcher.group("content"));
                list.add(item);
                lastLine = item;
                continue;
            }
            Matcher matcher = LOG_LINE_PATTERN.matcher(line);
            if (matcher.matches()) {
                DppEtlTaskInstanceLogLineRespVO item = new DppEtlTaskInstanceLogLineRespVO();
                item.setLineNo(lineNoOffset + list.size() + 1);
                item.setLogTime((StringUtils.defaultString(matcher.group(1)) + matcher.group(2)).trim());
                String level = matcher.group(3);
                String stage = matcher.group(4);
                String content = matcher.group(5);
                if (StringUtils.startsWith(stage, "进度 ")) {
                    content = "[" + stage + "] " + content;
                    stage = defaultStage;
                }
                item.setLevel(StringUtils.isNotBlank(level) ? level : guessLogLevel(content));
                item.setStage(StringUtils.isNotBlank(stage) ? stage : defaultStage);
                item.setContent(content);
                item.setDetailContent(content);
                list.add(item);
                lastLine = item;
            } else if (lastLine != null) {
                lastLine.setDetailContent(lastLine.getDetailContent() + "\n" + line);
            } else {
                DppEtlTaskInstanceLogLineRespVO item = new DppEtlTaskInstanceLogLineRespVO();
                item.setLineNo(lineNoOffset + list.size() + 1);
                item.setLevel(guessLogLevel(line));
                item.setStage(defaultStage);
                item.setContent(line);
                item.setDetailContent(line);
                list.add(item);
                lastLine = item;
            }
        }
        return list;
    }

    private String guessLogLevel(String content) {
        if (StringUtils.isBlank(content)) {
            return "INFO";
        }
        if (StringUtils.containsIgnoreCase(content, "ERROR") || content.contains("失败") || content.contains("异常")) {
            return "ERROR";
        }
        if (StringUtils.containsIgnoreCase(content, "WARN") || content.contains("警告")) {
            return "WARN";
        }
        return "INFO";
    }

    private String getInstanceStatusName(String taskType, String status) {
        if ("5".equals(taskType) && "2".equals(status)) {
            return "暂停中";
        }
        if ("5".equals(taskType) && "4".equals(status)) {
            return "停止中";
        }
        if (isOptimizedStatusTaskType(taskType) && (StringUtils.equals(status, "0") || StringUtils.equals(status, "12"))) {
            return "等待";
        }
        if (isRunningInstanceStatus(taskType, status)) {
            return "运行中";
        }
        if ("5".equals(taskType) && "3".equals(status)) {
            return "已暂停";
        }
        if (StringUtils.equals(status, "7")) {
            return "成功";
        }
        if (StringUtils.equals(status, "6")) {
            return "失败";
        }
        if (isOptimizedStatusTaskType(taskType) && (StringUtils.equals(status, "5") || StringUtils.equals(status, "9"))) {
            return "停止";
        }
        return "空闲";
    }

    private String getInstanceCurrentStatus(String taskType, String status) {
        boolean running = isRunningInstanceStatus(taskType, status);
        if (isOptimizedStatusTaskType(taskType) && (StringUtils.equals(status, "0") || StringUtils.equals(status, "12"))) {
            return "waiting";
        } else if (running) {
            return "running";
        } else if (StringUtils.equals(status, "7")) {
            return "success";
        } else if (StringUtils.equals(status, "6")) {
            return "failed";
        } else if (isOptimizedStatusTaskType(taskType) && (StringUtils.equals(status, "5") || StringUtils.equals(status, "9"))) {
            return "stopped";
        } else if ("5".equals(taskType) && "2".equals(status)) {
            return "pausing";
        } else if ("5".equals(taskType) && "4".equals(status)) {
            return "stopping";
        } else if ("3".equals(status)) {
            return "pause";
        } else if ("0".equals(status)) {
            return "starting";
        } else {
            return "idle";
        }
    }

    private boolean isOptimizedStatusTaskType(String taskType) {
        return StringUtils.equalsAny(taskType, "1", "2", "3", "4", "5");
    }

    @Override
    public DppEtlTaskInstanceDO getRunTaskInstance(Long taskId, String startTime, Long triggerCode) {
        if (triggerCode != null) {
            DppEtlTaskDO task = dppEtlTaskMapper.selectById(taskId);
            if (task == null || !TaskConverter.isPythonScript(task.getType(), task.getDraftJson())) {
                throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
            }
            dppEtlTaskService.checkOfflineScriptAccess(task.getProjectId());
            if (triggerCode <= 0 || task.getVersion() == null) {
                return null;
            }
            ProcessInstance process = dsEtlTaskService.getPythonInstance(task.getProjectCode(), task.getCode(), triggerCode);
            if (process == null || process.getId() == null || process.getId() <= 0
                    || !Objects.equals(task.getProjectCode(), process.getProjectCode())
                    || !Objects.equals(task.getCode(), process.getProcessDefinitionCode())
                    || task.getVersion() != process.getProcessDefinitionVersion()) {
                return null;
            }
            DppEtlTaskInstanceDO instance = getByDsId(process.getId());
            if (instance == null || !Objects.equals(taskId, instance.getTaskId())
                    || !sameScript(task, instance)
                    || !Objects.equals(instance.getTaskVersion(), process.getProcessDefinitionVersion())) {
                return null;
            }
            return instance;
        }
        Date now = new Date();
        if (StringUtils.isNotBlank(startTime)) {
            now = DateUtil.parse(startTime, "yyyy-MM-dd HH:mm:ss");
        }
        List<DppEtlTaskInstanceDO> dppEtlTaskInstanceDOList = this.list(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getTaskId, taskId)
                .in(DppEtlTaskInstanceDO::getStatus, "0", "1", "12")
                .orderByDesc(DppEtlTaskInstanceDO::getStartTime));
        //如果查询结果为空，则查询scheduleTime大于等于指定时间的任务实例
        if (dppEtlTaskInstanceDOList.size() == 0) {
            dppEtlTaskInstanceDOList = this.list(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                    .eq(DppEtlTaskInstanceDO::getTaskId, taskId)
                    .ge(DppEtlTaskInstanceDO::getScheduleTime, now)
                    .orderByDesc(DppEtlTaskInstanceDO::getStartTime));
        }
        if (!dppEtlTaskInstanceDOList.isEmpty()) {
            DppEtlTaskInstanceDO instance = dppEtlTaskInstanceDOList.get(0);
            checkSyncInstance(instance);
            return instance;
        }
        return null;
    }

    @Override
    public List<DppEtlTaskInstanceDO> refreshSyncStartingInstances(Collection<Long> instanceIds) {
        List<DppEtlTaskInstanceDO> instances = listByIds(instanceIds);
        syncPageInstanceStatuses(instances, true);
        return instances;
    }

    private void syncPageInstanceStatuses(List<DppEtlTaskInstanceDO> taskInstanceList, boolean startupFailureOnly) {
        if (taskInstanceList == null || taskInstanceList.isEmpty()) {
            return;
        }
        int syncCount = 0;
        for (DppEtlTaskInstanceDO taskInstanceDO : taskInstanceList) {
            if (!shouldSyncRunningTaskInstanceStatus(taskInstanceDO, startupFailureOnly)) {
                continue;
            }
            if (syncCount >= MAX_DS_STATUS_SYNC_COUNT_PER_PAGE) {
                log.debug("本次列表查询运行中任务实例状态同步数量已达上限，max={}", MAX_DS_STATUS_SYNC_COUNT_PER_PAGE);
                break;
            }
            // 独立限频，避免引擎轮询更新的时间戳阻止启动失败补查。
            if (startupFailureOnly && (!("1".equals(taskInstanceDO.getTaskType()) || isRealtimeAwaitingSubmission(taskInstanceDO))
                    || !redisService.setIfAbsent("dpp:instance:startup-status:" + taskInstanceDO.getId(), "1",
                            TimeUnit.MILLISECONDS.toSeconds(DS_STATUS_SYNC_INTERVAL_MILLIS)))) {
                continue;
            }
            syncRunningTaskInstanceStatusFromDs(taskInstanceDO, startupFailureOnly);
            syncCount++;
        }
    }

    private DppEtlTaskInstanceDO syncRunningTaskInstanceStatus(DppEtlTaskInstanceDO taskInstanceDO) {
        return syncRunningTaskInstanceStatus(taskInstanceDO, false);
    }

    private DppEtlTaskInstanceDO syncRunningTaskInstanceStatus(DppEtlTaskInstanceDO taskInstanceDO, boolean forceSync) {
        if (!shouldSyncRunningTaskInstanceStatus(taskInstanceDO, forceSync)) {
            return taskInstanceDO;
        }
        syncRunningTaskInstanceStatusFromDs(taskInstanceDO, false);
        return taskInstanceDO;
    }

    private boolean shouldSyncRunningTaskInstanceStatus(DppEtlTaskInstanceDO taskInstanceDO, boolean forceSync) {
        if (taskInstanceDO == null || !isLocalRunningStatus(taskInstanceDO.getStatus()) || taskInstanceDO.getDsId() == null || StringUtils.isBlank(taskInstanceDO.getProjectCode())) {
            return false;
        }
        if (forceSync || taskInstanceDO.getUpdateTime() == null) {
            return true;
        }
        return System.currentTimeMillis() - taskInstanceDO.getUpdateTime().getTime() >= DS_STATUS_SYNC_INTERVAL_MILLIS;
    }

    private boolean isRealtimeAwaitingSubmission(DppEtlTaskInstanceDO instance) {
        return "2".equals(instance.getTaskType())
                && SYNC_STARTING_STATUSES.contains(instance.getStatus())
                && StringUtils.isBlank(instance.getJobId());
    }

    private void syncRunningTaskInstanceStatusFromDs(DppEtlTaskInstanceDO taskInstanceDO, boolean startupFailureOnly) {
        try {
            if (isStreamingInstance(taskInstanceDO)) {
                // 实时整库由统一轮询检查提交日志及引擎状态，页面访问不能抢先结束实例。
                return;
            }
            ProcessInstance processInstance = dsEtlTaskService.getProcessInstanceById(taskInstanceDO.getProjectCode(), taskInstanceDO.getDsId());
            // 调度提交成功时 SeaTunnel 作业可能仍在执行，任务列表只补写已确认的失败。
            if (processInstance != null && processInstance.getState() != null
                    && (!startupFailureOnly || processInstance.getState() == WorkflowExecutionStatus.FAILURE)) {
                // 独立作业列表不查询准备停止状态，仅在本次响应展示过渡态，保留后续轮询直到 DS 确认终态。
                if ("4".equals(taskInstanceDO.getTaskType()) && processInstance.getState() == WorkflowExecutionStatus.READY_STOP) {
                    taskInstanceDO.setStatus(String.valueOf(processInstance.getState().getCode()));
                    return;
                }
                applyDsInstanceStatus(taskInstanceDO, processInstance);
            }
        } catch (Exception e) {
            log.warn("同步DS任务实例状态失败，taskInstanceId={}, dsId={}", taskInstanceDO.getId(), taskInstanceDO.getDsId(), e);
        }
    }

    private void applyDsInstanceStatus(DppEtlTaskInstanceDO instance, ProcessInstance process) {
        DppEtlTaskInstanceDO update = DppEtlTaskInstanceDO.builder()
                .id(instance.getId())
                .status(String.valueOf(process.getState().getCode()))
                .startTime(process.getStartTime())
                .endTime(process.getEndTime())
                .statusHistory(process.getStateHistory())
                .runTimes(process.getRunTimes())
                .commandType(process.getCommandType() == null ? null : String.valueOf(process.getCommandType().getCode()))
                .build();
        if ("4".equals(instance.getTaskType()) && process.getProcessDefinitionVersion() > 0
                && Objects.equals(instance.getDsId(), process.getId())
                && Objects.equals(instance.getTaskCode(), process.getProcessDefinitionCode())
                && Objects.equals(instance.getProjectCode(), process.getProjectCode())) {
            update.setTaskVersion(process.getProcessDefinitionVersion());
        }
        update.setUpdateTime(DateUtils.getNowDate());
        boolean updated;
        if (process.getState() == WorkflowExecutionStatus.FAILURE && isRealtimeAwaitingSubmission(instance)) {
            // 查询 DS 期间，引擎可能已经回填了作业号或推进了实例状态。
            LambdaUpdateWrapper<DppEtlTaskInstanceDO> condition = Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                    .eq(DppEtlTaskInstanceDO::getId, instance.getId())
                    .in(DppEtlTaskInstanceDO::getStatus, SYNC_STARTING_STATUSES)
                    .isNull(instance.getJobId() == null, DppEtlTaskInstanceDO::getJobId)
                    .eq(instance.getJobId() != null, DppEtlTaskInstanceDO::getJobId, instance.getJobId());
            updated = update(update, condition);
        } else {
            updated = updateReportedStatus(instance, update);
        }
        if (updated) {
            if (update.getTaskVersion() != null) {
                instance.setTaskVersion(update.getTaskVersion());
            }
            instance.setStatus(update.getStatus());
            instance.setStartTime(update.getStartTime());
            instance.setEndTime(update.getEndTime());
            instance.setStatusHistory(update.getStatusHistory());
            instance.setRunTimes(update.getRunTimes());
            instance.setCommandType(update.getCommandType());
            instance.setUpdateTime(update.getUpdateTime());
        }
    }

    private boolean updateReportedStatus(DppEtlTaskInstanceDO instance, DppEtlTaskInstanceDO update) {
        if (!"1".equals(instance.getTaskType())) {
            return updateById(update);
        }
        LambdaUpdateWrapper<DppEtlTaskInstanceDO> condition = Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getId, instance.getId());
        // 失败事件可结束任一活动状态，轮询结果则按读取时的状态落库。
        if ("6".equals(update.getStatus()) && isLocalRunningStatus(instance.getStatus())) {
            condition.in(DppEtlTaskInstanceDO::getStatus, LOCAL_RUNNING_STATUSES);
        } else if (instance.getStatus() == null) {
            condition.isNull(DppEtlTaskInstanceDO::getStatus);
        } else {
            condition.eq(DppEtlTaskInstanceDO::getStatus, instance.getStatus());
        }
        return update(update, condition);
    }

    private String buildTableMetricsSnapshot(DppEtlTaskInstanceDO instance, String jobId,
                                            JSONObject jobDag, JSONArray metrics) {
        if (!"5".equals(instance.getTaskType())) {
            return metrics.isEmpty() ? null : metrics.toJSONString();
        }
        Object vertices = jobDag == null ? null : jobDag.get("vertexInfoMap");
        Collection<?> nodes = vertices instanceof Map ? ((Map<?, ?>) vertices).values()
                : vertices instanceof Collection ? (Collection<?>) vertices : Collections.emptyList();
        Integer source = countDiscoveredTables(nodes, "SOURCE");
        Integer target = countDiscoveredTables(nodes, "SINK");
        String previousJson = StringUtils.equals(instance.getJobId(), jobId) ? instance.getTableMetricsJson() : null;
        JSONObject previous = readTableMetricsSnapshot(previousJson);
        if (metrics.isEmpty() && source == null && target == null) {
            return null;
        }
        JSONObject totals = previous == null ? new JSONObject() : previous.getJSONObject("discoveredTableTotals");
        if (source != null) {
            totals.put("source", source);
        }
        if (target != null) {
            totals.put("target", target);
        }
        if (totals.isEmpty()) {
            return metrics.toJSONString();
        }
        if (metrics.isEmpty() && previous != null) {
            metrics = previous.getJSONArray("metrics");
        } else if (metrics.isEmpty() && StringUtils.startsWith(StringUtils.trim(previousJson), "[")) {
            try {
                metrics = JSON.parseArray(previousJson);
            } catch (JSONException e) {
                log.debug("无法读取实例 {} 的旧分表指标", instance.getId());
            }
        }
        JSONObject snapshot = new JSONObject();
        snapshot.put("discoveredTableTotals", totals);
        snapshot.put("metrics", metrics);
        return snapshot.toJSONString();
    }

    private Integer countDiscoveredTables(Collection<?> nodes, String side) {
        Set<String> paths = new HashSet<>();
        for (Object node : nodes) {
            if (!(node instanceof Map)) {
                return null;
            }
            Map<?, ?> vertex = (Map<?, ?>) node;
            if (!side.equals(vertex.get("type"))) {
                continue;
            }
            Object tablePaths = vertex.get("tablePaths");
            if (!(tablePaths instanceof Collection) || ((Collection<?>) tablePaths).isEmpty()) {
                return null;
            }
            for (Object value : (Collection<?>) tablePaths) {
                String path = value instanceof String ? StringUtils.trimToNull((String) value) : null;
                if (path == null || path.matches("(?i)default(?:\\.default)*") || path.contains("*")
                        || path.contains("${")) {
                    return null;
                }
                paths.add(path);
            }
        }
        return paths.isEmpty() ? null : paths.size();
    }

    private JSONObject readTableMetricsSnapshot(String json) {
        if (StringUtils.startsWith(StringUtils.trim(json), "{")) {
            try {
                JSONObject snapshot = JSON.parseObject(json);
                if (snapshot.get("discoveredTableTotals") instanceof JSONObject
                        && snapshot.get("metrics") instanceof JSONArray) {
                    return snapshot;
                }
            } catch (JSONException e) {
                log.debug("无法读取实例分表指标快照");
            }
        }
        return null;
    }

    private void exposeTableMetrics(DppEtlTaskInstanceDO instance) {
        JSONObject snapshot = instance == null ? null : readTableMetricsSnapshot(instance.getTableMetricsJson());
        if (snapshot != null) {
            instance.setTableMetricsJson(snapshot.getJSONArray("metrics").toJSONString());
        }
    }

    /**
     * 按实例执行版本的整库配置，对照分表指标中的来源表与目标表。
     */
    private void fillTableMappings(DppEtlTaskInstanceDO instance, List<DppEtlNodeLogDO> nodes) {
        if (!"5".equals(instance.getTaskType()) || (!"1".equals(instance.getProcessType())
                && StringUtils.isBlank(instance.getTableMetricsJson()))) {
            return;
        }
        try {
            for (DppEtlNodeLogDO node : nodes) {
                if (!isSyncNode(instance, node)) {
                    continue;
                }
                // 有历史配置时，空映射也要明确返回，避免页面自行配对。
                instance.setTableMappings(Collections.emptyList());
                JSONObject params = JSON.parseObject(node.getParameters());
                JSONObject snapshot = readTableMetricsSnapshot(instance.getTableMetricsJson());
                JSONArray metrics = snapshot == null ? JSON.parseArray(instance.getTableMetricsJson())
                        : snapshot.getJSONArray("metrics");
                if (params != null) {
                    instance.setTableMappings(resolveTableMappings(params, metrics == null ? new JSONArray() : metrics));
                    return;
                }
            }
        } catch (JSONException | PatternSyntaxException e) {
            log.debug("无法读取实例 {} 的表对照", instance.getId());
        }
    }

    private List<Map<String, String>> resolveTableMappings(JSONObject params, JSONArray metrics) {
        Set<String> sources = new LinkedHashSet<>();
        Set<String> targets = new LinkedHashSet<>();
        for (int index = 0; index < metrics.size(); index++) {
            JSONObject metric = metrics.getJSONObject(index);
            String key = metric == null ? null : metric.getString("operatorAndTable");
            if (StringUtils.isNotBlank(key)) {
                String path = key.replaceFirst("(?i)^(?:Source|Sink)\\[\\d+]\\.", "");
                if ("SOURCE".equals(metric.getString("side"))) {
                    sources.add(path);
                } else if ("SINK".equals(metric.getString("side"))) {
                    targets.add(path);
                }
            }
        }

        // 实时版本的表清单已排除无主键表并验证映射唯一性，未采到指标时也能展示。
        if ("STREAMING".equals(params.getString("executionMode"))) {
            JSONObject config = params.getJSONObject("businessConfig");
            JSONArray tables = config == null ? null : config.getJSONArray("sourceTables");
            List<Map<String, String>> mappings = new ArrayList<>();
            for (int i = 0; tables != null && i < tables.size(); i++) {
                JSONObject table = tables.getJSONObject(i);
                String source = table.getString("tableName");
                String target = table.getString("targetTable");
                if (StringUtils.isAnyBlank(source, target)) {
                    continue;
                }
                Map<String, String> mapping = new LinkedHashMap<>();
                mapping.put("source", metricPath(sources, source));
                mapping.put("target", metricPath(targets, target));
                mappings.add(mapping);
            }
            return mappings;
        }

        Map<String, String> matched = new LinkedHashMap<>();
        Map<String, Integer> targetUses = new HashMap<>();
        for (String source : sources) {
            Set<String> candidates = new HashSet<>();
            List<String> expectedNames = resolveTargetTableNames(params, source);
            for (String expected : expectedNames) {
                if (expected != null) {
                    candidates.addAll(findTablesByName(targets, expected));
                }
            }
            // 一张来源表对应多张目标表，或多张来源表写入同一目标表时，不作一对一对照。
            for (String target : candidates) {
                targetUses.merge(target, 1, Integer::sum);
            }
            if (expectedNames.size() == 1 && candidates.size() == 1) {
                matched.put(source, candidates.iterator().next());
            }
        }

        List<Map<String, String>> result = new ArrayList<>();
        matched.forEach((source, target) -> {
            if (targetUses.get(target) == 1) {
                Map<String, String> mapping = new LinkedHashMap<>();
                mapping.put("source", source);
                mapping.put("target", target);
                result.add(mapping);
            }
        });
        return result;
    }

    private String metricPath(Set<String> paths, String name) {
        List<String> matches = findTablesByName(paths, name);
        return matches.size() == 1 ? matches.get(0) : name;
    }

    /**
     * 目标库可能转换大小写，保留所有候选以识别同名冲突。
     */
    private List<String> findTablesByName(Set<String> paths, String name) {
        return paths.stream()
                .filter(path -> (name.contains(".") ? path : tableName(path)).equalsIgnoreCase(name))
                .collect(Collectors.toList());
    }

    private String tableName(String path) {
        return path.substring(path.lastIndexOf('.') + 1);
    }

    /**
     * 来源表按配置应写入的目标表名。多写入组的配置沿连线查找，并应用途经的表名过滤。
     */
    private List<String> resolveTargetTableNames(JSONObject params, String sourcePath) {
        String sourceTable = tableName(sourcePath);
        JSONArray nodes = params.getJSONArray("nodes");
        JSONArray edges = params.getJSONArray("edges");
        if (nodes == null) {
            String name = resolveTargetTableName(params.getJSONObject("sink"), sourceTable);
            return name == null ? Collections.emptyList() : Collections.singletonList(name);
        }
        if (edges == null) {
            return Collections.emptyList();
        }

        Map<String, JSONObject> nodesById = new HashMap<>();
        Deque<String> pending = new ArrayDeque<>();
        for (int index = 0; index < nodes.size(); index++) {
            JSONObject node = nodes.getJSONObject(index);
            String id = node == null ? null : node.getString("id");
            if (StringUtils.isBlank(id)) {
                continue;
            }
            nodesById.put(id, node);
            if ("SOURCE".equals(node.getString("type")) && readsTable(node, sourcePath)) {
                pending.add(id);
            }
        }

        List<String> names = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        while (!pending.isEmpty()) {
            String id = pending.poll();
            JSONObject node = nodesById.get(id);
            if (node == null || !visited.add(id)) {
                continue;
            }
            if ("SINK".equals(node.getString("type"))) {
                // 多条写入分支可能通向不同库的同名表，保留每条分支。
                names.add(resolveTargetTableName(node, sourceTable));
                continue;
            }
            JSONObject config = node.getJSONObject("config");
            String tablePattern = "TableFilter".equals(node.getString("connectorType")) && config != null
                    ? config.getString("table_pattern") : null;
            if (StringUtils.isNotBlank(tablePattern) && !Pattern.matches(tablePattern, sourceTable)) {
                continue;
            }
            if ("TableFilter".equals(node.getString("connectorType")) && config != null) {
                String databasePattern = config.getString("database_pattern");
                int separator = sourcePath.indexOf('.');
                String database = separator < 0 ? "" : sourcePath.substring(0, separator);
                if (StringUtils.isNotBlank(databasePattern) && !Pattern.matches(databasePattern, database)) {
                    continue;
                }
            }
            for (int index = 0; index < edges.size(); index++) {
                JSONObject edge = edges.getJSONObject(index);
                if (edge != null && id.equals(edge.getString("sourceNodeId"))) {
                    String targetId = edge.getString("targetNodeId");
                    if (StringUtils.isNotBlank(targetId)) {
                        pending.add(targetId);
                    }
                }
            }
        }
        return names;
    }

    private boolean readsTable(JSONObject source, String sourcePath) {
        JSONObject config = source.getJSONObject("config");
        JSONArray tables = config == null ? null : config.getJSONArray("table_list");
        if (tables == null) {
            return false;
        }
        for (int index = 0; index < tables.size(); index++) {
            JSONObject table = tables.getJSONObject(index);
            if (table == null) {
                continue;
            }
            String path = StringUtils.defaultIfBlank(table.getString("table_path"), table.getString("table"));
            if (StringUtils.isBlank(path)) {
                continue;
            }
            if (Boolean.TRUE.equals(table.getBoolean("use_regex"))) {
                if (Pattern.matches(path, sourcePath)) {
                    return true;
                }
                continue;
            }
            String database = StringUtils.defaultIfBlank(table.getString("database"), config.getString("database"));
            if (!path.contains(".") && StringUtils.isNotBlank(database)) {
                path = database + "." + path;
            }
            if (path.equals(sourcePath)) {
                return true;
            }
        }
        return false;
    }

    private String resolveTargetTableName(JSONObject sink, String sourceTable) {
        JSONObject config = sink == null ? null : sink.getJSONObject("config");
        String template = config == null ? null : config.getString("table");
        if (StringUtils.isBlank(template)) {
            return null;
        }
        String name = template.replace("${table_name}", sourceTable);
        return name.contains("${") ? null : name;
    }

    private void appendTableMetrics(JSONArray result, JSONObject metrics, String side, String prefix) {
        Map<String, JSONObject> tables = new LinkedHashMap<>();
        // 每项指标独立返回，按算子及表名归并，保留只出现在部分指标中的表。
        mergeTableMetric(tables, metrics.getJSONObject(prefix + "Count"), "processedRows");
        mergeTableMetric(tables, metrics.getJSONObject(prefix + "Bytes"), "processedBytes");
        mergeTableMetric(tables, metrics.getJSONObject(prefix + "QPS"), "rowsPerSecond");
        mergeTableMetric(tables, metrics.getJSONObject(prefix + "BytesPerSeconds"), "bytesPerSecond");
        if ("SINK".equals(side)) {
            mergeTableMetric(tables, metrics.getJSONObject("TableSinkCommittedCount"), "committedRows");
            mergeTableMetric(tables, metrics.getJSONObject("TableSinkCommittedBytes"), "committedBytes");
            mergeTableMetric(tables, metrics.getJSONObject("TableSinkCommittedQPS"), "committedRowsPerSecond");
            mergeTableMetric(tables, metrics.getJSONObject("TableSinkCommittedBytesPerSeconds"), "committedBytesPerSecond");
        }
        tables.forEach((key, table) -> {
            table.put("side", side);
            table.put("operatorAndTable", key);
            result.add(table);
        });
    }

    private void mergeTableMetric(Map<String, JSONObject> tables, JSONObject values, String field) {
        if (values == null) {
            return;
        }
        for (String key : values.keySet()) {
            // SeaTunnel 以字符串返回数值，使用 BigDecimal 保留计数和速率精度。
            BigDecimal value = metricValue(values, key);
            if (value != null) {
                JSONObject table = tables.computeIfAbsent(key, ignored -> new JSONObject());
                table.put(field, value);
            }
        }
    }

    private boolean isLocalRunningStatus(String status) {
        return StringUtils.isNotBlank(status) && LOCAL_RUNNING_STATUSES.contains(status);
    }

    private void syncTaskInstanceStat(DppEtlTaskInstanceDO taskInstance, DppEtlTaskRespDTO task, ProcessInstance processInstance) {
        try {
            dppTaskInstanceStatService.syncTaskInstanceStat(taskInstance, task, processInstance);
        } catch (Exception e) {
            log.error("同步任务实例统计失败，taskInstanceId={}, taskType={}", taskInstance == null ? null : taskInstance.getId(), taskInstance == null ? null : taskInstance.getTaskType(), e);
        }
    }

    @Override
    public DppEtlTaskUpdateQueryRespVO getTaskInfo(Long id) {
        //Get task info by task instance ID
        MPJLambdaWrapper<DppEtlTaskInstanceDO> lambdaWrapper = new MPJLambdaWrapper();
        lambdaWrapper.selectAll(DppEtlTaskInstanceDO.class)
                .select("t3.NICK_NAME AS personChargeName")
                .leftJoin("SYSTEM_USER t3 on t.PERSON_CHARGE = t3.USER_ID AND t3.DEL_FLAG = '0'")
                .eq(DppEtlTaskInstanceDO::getId, id);
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = dppEtlTaskInstanceMapper.selectJoinOne(DppEtlTaskInstanceDO.class, lambdaWrapper);

        if (dppEtlTaskInstanceDO == null) {
            throw new ServiceException("任务实例不存在");
        }
        checkPythonInstanceAccess(dppEtlTaskInstanceDO);
        checkSyncInstance(dppEtlTaskInstanceDO);
        if ("5".equals(dppEtlTaskInstanceDO.getTaskType())
                && !SecurityUtils.hasPermi("dpp:realTimeDbSync:detail") && !SecurityUtils.hasPermi("dpp:realTimeDbSync:edit")
                && isStreamingInstance(dppEtlTaskInstanceDO)) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }

        //Get task info
        DppEtlTaskLogRespVO dppEtlTaskLogRespVO = dppEtlTaskLogService.getDppEtlTaskLogById(DppEtlTaskLogPageReqVO.builder()
                .code(dppEtlTaskInstanceDO.getTaskCode())
                .version(dppEtlTaskInstanceDO.getTaskVersion())
                .build());
        if (dppEtlTaskLogRespVO == null) {
            throw new RuntimeException("任务不存在");
        }
        DppEtlTaskUpdateQueryRespVO bean = new DppEtlTaskUpdateQueryRespVO(BeanUtils.toBean(dppEtlTaskLogRespVO, DppEtlTaskDO.class));
        bean.setTaskInstance(dppEtlTaskInstanceDO);
        // 整库任务编辑后当前关系会被替换。旧任务没有关系日志时只回退到相同版本。
        List<DppEtlTaskNodeRelRespVO> relations = Collections.emptyList();
        if ("5".equals(dppEtlTaskInstanceDO.getTaskType())) {
            DppEtlTaskNodeRelLogPageReqVO query = new DppEtlTaskNodeRelLogPageReqVO();
            query.setTaskCode(dppEtlTaskInstanceDO.getTaskCode());
            query.setTaskVersion(dppEtlTaskInstanceDO.getTaskVersion());
            relations = BeanUtils.toBean(iDppEtlTaskNodeRelLogService.getDppEtlTaskNodeRelLogRespVOList(query),
                    DppEtlTaskNodeRelRespVO.class);
        }
        if (relations == null || relations.isEmpty()) {
            relations = iDppEtlTaskNodeRelService.getDppEtlTaskNodeRelRespVOList(DppEtlTaskNodeRelPageReqVO.builder()
                    .taskCode(bean.getCode()).taskVersion(bean.getVersion()).build());
        }
        bean.setTaskRelationJsonFromNodeRelList(relations);

        //Get node info
        List<DppEtlNodeLogDO> dppEtlNodeLogDOList = dppEtlNodeLogService.listByTaskCode(dppEtlTaskInstanceDO.getTaskCode(), dppEtlTaskInstanceDO.getTaskVersion());
        bean.setTaskDefinitionList(BeanUtils.toBean(dppEtlNodeLogDOList, DppEtlNodeRespVO.class));
        if ("5".equals(dppEtlTaskInstanceDO.getTaskType())) {
            RealtimeSyncConfig.fillNodeDefaults(bean.getTaskDefinitionList());
        }
        bean.createTaskConfig();
        return bean;
    }

    @Override
    public DppEtlTaskInstanceDO getLastTaskInstanceByTaskCode(String code) {
        IPage<DppEtlTaskInstanceDO> page = this.page(new Page(1, 1), Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getTaskCode, code)
                .orderByDesc(DppEtlTaskInstanceDO::getStartTime));
        if (page.getRecords().size() > 0) {
            return page.getRecords().get(0);
        }
        return null;
    }


    @Override
    public List<DppEtlTaskInstanceRespDTO> getLastTaskInstance(List<Long> taskIdList) {
        List<DppEtlTaskInstanceDO> dppEtlTaskInstanceDO = dppEtlTaskInstanceMapper.getLastTaskInstance(taskIdList);
        dppEtlTaskInstanceDO.forEach(this::exposeTableMetrics);
        return BeanUtils.toBean(dppEtlTaskInstanceDO, DppEtlTaskInstanceRespDTO.class);
    }

    @Override
    public DppEtlTaskInstanceStatisticsRespVO getStatistics(Long projectId, String projectCode, Long taskId, String taskType, String processType) {
        taskType = StringUtils.trim(taskType);
        processType = StringUtils.trim(processType);
        if ("5".equals(taskType)) {
            projectId = realtimePlanner.checkQueryProject(projectId, projectCode);
            // 任务详情弹窗只传任务 ID，不传处理类型。项目汇总未指定类型时统计两种模式。
            if (taskId != null && StringUtils.isBlank(processType)) {
                DppEtlTaskDO task = dppEtlTaskMapper.selectById(taskId);
                if (task == null || !"5".equals(task.getType()) || !projectId.equals(task.getProjectId())) {
                    throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
                }
                processType = dppEtlTaskMapper.selectStreamingSyncTaskIds(Collections.singletonList(taskId)).isEmpty() ? "2" : "1";
            }
            if (!"2".equals(processType)) {
                checkInstancePermission();
            }
        }
        Date beginOfDay = DateUtil.beginOfDay(new Date());
        Date endOfDay = DateUtil.endOfDay(new Date());
        String processTypeCondition = DppEtlTaskInstanceMapper.etlProcessTypeCondition("DPP_ETL_TASK_INSTANCE", taskType, processType);

        long allCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition));

        long runningCount;
        if (StringUtils.equals(taskType, "4")) {
            runningCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition).in(DppEtlTaskInstanceDO::getStatus, "1", "2", "4", "14", "15", "17"));
        } else if ("3".equals(taskType) || ("5".equals(taskType) && "1".equals(processType))) {
            runningCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition).eq(DppEtlTaskInstanceDO::getStatus, "1"));
        } else if ("5".equals(taskType) && processTypeCondition == null) {
            // 项目汇总时仅离线实例将启动中、等待中计入运行数。
            runningCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, null)
                    .and(query -> query.eq(DppEtlTaskInstanceDO::getStatus, "1").or()
                            .in(DppEtlTaskInstanceDO::getStatus, "0", "12")
                            .apply(DppEtlTaskInstanceMapper.etlProcessTypeCondition("DPP_ETL_TASK_INSTANCE", "5", "2"))));
        } else {
            runningCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition).in(DppEtlTaskInstanceDO::getStatus, "0", "1", "12"));
        }

        long successCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition).eq(DppEtlTaskInstanceDO::getStatus, "7"));

        long failCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition).eq(DppEtlTaskInstanceDO::getStatus, "6"));

        long todayExecuteCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition).ge(DppEtlTaskInstanceDO::getStartTime, beginOfDay)
                .le(DppEtlTaskInstanceDO::getStartTime, endOfDay));

        long todayErrorCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition).eq(DppEtlTaskInstanceDO::getStatus, "6")
                .ge(DppEtlTaskInstanceDO::getStartTime, beginOfDay)
                .le(DppEtlTaskInstanceDO::getStartTime, endOfDay));

        long todaySuccessCount = this.count(buildStatisticsQuery(projectId, projectCode, taskId, taskType, processTypeCondition).eq(DppEtlTaskInstanceDO::getStatus, "7")
                .ge(DppEtlTaskInstanceDO::getStartTime, beginOfDay)
                .le(DppEtlTaskInstanceDO::getStartTime, endOfDay));

        long successRateBaseCount = StringUtils.equalsAny(taskType, "3", "4") ? todaySuccessCount + todayErrorCount : todayExecuteCount;
        BigDecimal todaySuccessRate = successRateBaseCount == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(todaySuccessCount)
                                                                                    .multiply(BigDecimal.valueOf(100))
                                                                                    .divide(BigDecimal.valueOf(successRateBaseCount), 2, RoundingMode.HALF_UP);

        DppEtlTaskInstanceStatisticsRespVO respVO = new DppEtlTaskInstanceStatisticsRespVO();
        respVO.setAllCount(allCount);
        respVO.setRunningCount(runningCount);
        respVO.setSuccessCount(successCount);
        respVO.setFailCount(failCount);
        respVO.setTodayErrorCount(todayErrorCount);
        respVO.setTodayExecuteCount(todayExecuteCount);
        respVO.setTodaySuccessRate(todaySuccessRate);
        respVO.setRefreshTime(new Date());
        return respVO;
    }

    private LambdaQueryWrapper<DppEtlTaskInstanceDO> buildStatisticsQuery(
            Long projectId, String projectCode, Long taskId, String taskType, String processTypeCondition) {
        return Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(projectId != null, DppEtlTaskInstanceDO::getProjectId, projectId)
                .eq(StringUtils.isNotBlank(projectCode), DppEtlTaskInstanceDO::getProjectCode, projectCode)
                .eq(taskId != null, DppEtlTaskInstanceDO::getTaskId, taskId)
                .eq(StringUtils.isNotBlank(taskType), DppEtlTaskInstanceDO::getTaskType, taskType)
                .apply(processTypeCondition != null, processTypeCondition)
                .and(StringUtils.equals(taskType, "4"), wrapper -> wrapper.isNull(DppEtlTaskInstanceDO::getParentTaskInstanceId)
                        .or()
                        .eq(DppEtlTaskInstanceDO::getParentTaskInstanceId, 0L));
    }


    @Override
    public Map<String, String> getPythonOutputs(Long taskInstanceId) {
        DppEtlTaskInstanceDO instance = dppEtlTaskInstanceMapper.selectById(taskInstanceId);
        if (instance == null || !"3".equals(instance.getTaskType()) || instance.getTaskId() == null
                || instance.getProjectId() == null || !attProjectApi.hasCurrentUserProjectAccess(instance.getProjectId())) {
            throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
        }
        DppEtlTaskDO task = dppEtlTaskMapper.selectById(instance.getTaskId());
        if (task == null || !TaskConverter.isPythonScript(task.getType(), task.getDraftJson())
                || !sameScript(task, instance)) {
            throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
        }
        dppEtlTaskService.checkOfflineScriptAccess(task.getProjectId());
        if (!"7".equals(instance.getStatus()) || instance.getDsId() == null) {
            throw new ServiceException("dpp.python.outputUnavailable", "无法核对 Python 节点实例");
        }
        return dsEtlTaskService.getPythonOutputs(instance.getProjectCode(), instance.getDsId());
    }

    @Override
    public void checkPythonNodeAccess(Long taskInstanceId, Long projectId) {
        DppEtlTaskInstanceDO instance = taskInstanceId == null ? null : getById(taskInstanceId);
        if (instance == null || projectId == null || !projectId.equals(instance.getProjectId())) {
            throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
        }
        dppEtlTaskService.checkOfflineScriptAccess(projectId);
    }

    private boolean sameScript(DppEtlTaskDO task, DppEtlTaskInstanceDO instance) {
        return Objects.equals(task.getProjectId(), instance.getProjectId())
                && Objects.equals(task.getProjectCode(), instance.getProjectCode())
                && Objects.equals(task.getCode(), instance.getTaskCode());
    }

    private void checkPythonInstanceAccess(DppEtlTaskInstanceDO instance) {
        if (!"3".equals(instance.getTaskType())) {
            return;
        }
        DppEtlTaskDO task = dppEtlTaskMapper.selectById(instance.getTaskId());
        if (task == null) {
            // 正式任务被删除后按历史版本识别脚本，不能借缺失的当前定义绕过授权。
            if (instance.getProjectId() == null || !attProjectApi.hasCurrentUserProjectAccess(instance.getProjectId())) {
                throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
            }
            if (instance.getTaskVersion() != null && StringUtils.isNotBlank(instance.getTaskCode())
                    && dppEtlNodeLogService.listByTaskCode(instance.getTaskCode(), instance.getTaskVersion()).stream()
                    .anyMatch(node -> "PYTHON".equals(node.getType()))) {
                dppEtlTaskService.checkOfflineScriptAccess(instance.getProjectId());
            }
        } else if (TaskConverter.isPythonScript(task.getType(), task.getDraftJson())) {
            if (!sameScript(task, instance)) {
                throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
            }
            dppEtlTaskService.checkOfflineScriptAccess(task.getProjectId());
        }
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public DppEtlTaskInstanceLogDetailRespVO getTaskInstanceLog(Long taskInstanceId) {
        return readTaskInstanceLog(getLogInstance(taskInstanceId), true);
    }

    /** 通用日志仅接受本地已关联的作业，缺失归属的子任务走作业节点入口。 */
    private DppEtlTaskInstanceDO resolveJobForLog(DppEtlTaskInstanceDO instance) {
        Long parentId = instance.getParentTaskInstanceId();
        if (parentId != null && parentId > 0) {
            DppEtlTaskInstanceDO parent = getById(parentId);
            if (parent == null || parent.getProjectId() == null || !parent.getProjectId().equals(instance.getProjectId())) {
                throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
            }
            if ("4".equals(parent.getTaskType())) {
                return parent;
            }
            return "4".equals(instance.getTaskType()) ? instance : null;
        }
        if ("4".equals(instance.getTaskType())) {
            return instance;
        }
        if ("1".equals(instance.getSubTaskFlag())
                || (instance.getParentNodeInstanceId() != null && instance.getParentNodeInstanceId() > 0)) {
            // 缺失父实例的子任务只能经作业节点入口校验，不在通用日志入口反查调度器。
            throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
        }
        return null;
    }

    private DppEtlTaskInstanceLogDetailRespVO readTaskInstanceLog(DppEtlTaskInstanceDO taskInstance, boolean singleNode) {
        checkPythonInstanceAccess(taskInstance);
        if (isStreamingInstance(taskInstance)) {
            DppEtlTaskInstanceLogDetailRespVO detail = readLogDetail(taskInstance, null);
            return singleNode ? trimLiveLog(detail) : detail;
        }
        Long taskInstanceId = taskInstance.getId();
        DppEtlTaskInstanceDO job = resolveJobForLog(taskInstance);
        if (job != null) {
            checkJobAccess(job);
        } else if (StringUtils.equalsAny(taskInstance.getTaskType(), "1", "2", "3", "5")) {
            if (taskInstance.getProjectId() == null || !attProjectApi.hasCurrentUserProjectAccess(taskInstance.getProjectId())) {
                throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
            }
            // 未标记的旧实例仅在任务被作业引用时核对，独立任务不额外查询 DS。
            if (taskInstance.getDsId() != null && (taskInstance.getTaskId() == null
                    || dppEtlTaskMapper.checkTaskIdInSubTasks(taskInstance.getTaskId()) > 0)) {
                ProcessInstance process = readDsProcess(taskInstance);
                if (process == null || process.getIsSubProcess() != Flag.NO) {
                    throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
                }
            }
        }
        if (job == null && singleNode) {
            // 独立单节点任务保留原有日志入口，SeaTunnel 节点复用实时日志查询。
            List<DppEtlNodeInstanceDO> nodeInstances = dppEtlTNodeInstanceService.list(Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                    .eq(DppEtlNodeInstanceDO::getTaskInstanceId, taskInstanceId)
                    .orderByAsc(DppEtlNodeInstanceDO::getStartTime, DppEtlNodeInstanceDO::getId));
            if (!nodeInstances.isEmpty()) {
                DppEtlNodeInstanceDO nodeInstance = nodeInstances.get(0);
                if ("SEATUNNEL".equalsIgnoreCase(nodeInstance.getNodeType())) {
                    return trimLiveLog(readLogDetail(taskInstance, null));
                }
                return buildTaskInstanceLogDetail(taskInstance, dppEtlTNodeInstanceService.getFullNodeInstanceLog(nodeInstance));
            }
        }

        // 作业及其子任务查看、下载共用完整日志。同步运行状态后重新读取实例时间和状态。
        return readLogDetail(taskInstance, job == null ? null : job.getProjectId());
    }

    /**
     * 读取任务级日志快照，供运行状态查询和作业日志汇总使用。
     */
    private String readStoredTaskInstanceLog(Long taskInstanceId) {
        return redisService.get(TaskConverter.PROCESS_INSTANCE_LOG_KEY + taskInstanceId);
    }
}
