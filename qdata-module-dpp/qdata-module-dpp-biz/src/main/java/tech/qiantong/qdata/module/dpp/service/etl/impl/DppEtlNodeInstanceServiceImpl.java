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

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.api.ds.api.etl.DsNodeInstanceLogPageRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskInstance;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.TaskExecutionStatus;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.httpClient.constants.QianTongDCApiType;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeInstancePageReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.*;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlNodeInstanceMapper;
import tech.qiantong.qdata.module.dpp.service.etl.*;
import tech.qiantong.qdata.module.dpp.service.instance.IDppTaskInstanceStatService;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import tech.qiantong.qdata.redis.service.IRedisService;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Data Integration Node Instance Service business layer processing
 *
 * @author qdata
 * @date 2025-02-13
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DppEtlNodeInstanceServiceImpl extends ServiceImpl<DppEtlNodeInstanceMapper, DppEtlNodeInstanceDO> implements IDppEtlNodeInstanceService {

    static final Pattern SEATUNNEL_JOB_ID_PATTERN = Pattern.compile("Submit job finished, job id:\\s*(\\d+)");

    // Worker 也会整行打印嵌套的 JSON / HOCON 配置，连同包含凭据的配置行一起屏蔽。
    private static final Pattern WORKER_CREDENTIAL_LINE = Pattern.compile(
            "(?im)^[^\\r\\n]*?(?:password|passwd|pwd\\b|secret|access[._-]?key|token|authorization|jdbc:|://[^\\s/]+@)[^\\r\\n]*");

    static String maskSyncLog(String content) {
        return WORKER_CREDENTIAL_LINE.matcher(StringUtils.defaultString(content)).replaceAll("[***]");
    }

    @Resource
    private DppEtlNodeInstanceMapper dppEtlNodeInstanceMapper;

    @Resource
    private IDppEtlNodeService dppEtlNodeService;

    @Resource
    private IDppEtlNodeLogService dppEtlNodeLogService;

    @Resource
    private IDppEtlTaskInstanceService dppEtlTaskInstanceService;

    @Resource
    private IAttProjectApi attProjectApi;

    @Resource
    private IRedisService redisService;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private IDppTaskInstanceStatService dppTaskInstanceStatService;

    @Value("${ds.base_url}")
    private String dsBaseUrl;

    @Value("${ds.token}")
    private String dsToken;

    @Value("${ds.http_projectCode}")
    private String httpProjectCode;

    @Override
    public PageResult<DppEtlNodeInstanceDO> getDppEtlNodeInstancePage(DppEtlNodeInstancePageReqVO pageReqVO) {
        return dppEtlNodeInstanceMapper.selectPage(pageReqVO);
    }




    @Override
    public DppEtlNodeInstanceDO getDppEtlNodeInstanceById(Long id) {
        DppEtlNodeInstanceDO node = dppEtlNodeInstanceMapper.selectById(id);
        if (node != null && "4".equals(node.getTaskType())
                && ((!SecurityUtils.hasPermi("dpp:jobInstance:list") && !SecurityUtils.hasPermi("dpp:job:instance:list"))
                || node.getProjectId() == null || !attProjectApi.hasCurrentUserProjectAccess(node.getProjectId()))) {
            throw new ServiceException("dpp.job.instance.access", "作业实例不存在或无权访问");
        }
        return node;
    }

    @Override
    public List<DppEtlNodeInstanceDO> getDppEtlNodeInstanceList() {
        return dppEtlNodeInstanceMapper.selectList();
    }

    @Override
    public Map<Long, DppEtlNodeInstanceDO> getDppEtlNodeInstanceMap() {
        List<DppEtlNodeInstanceDO> dppEtlNodeInstanceList = dppEtlNodeInstanceMapper.selectList();
        return dppEtlNodeInstanceList.stream()
                .collect(Collectors.toMap(DppEtlNodeInstanceDO::getId, dppEtlNodeInstanceDO -> dppEtlNodeInstanceDO,
                        // Keep existing value
                        (existing, replacement) -> existing));
    }



    @Override
    public Boolean createNodeInstance(TaskInstance taskInstance) {
        log.info(JSONObject.toJSONString(taskInstance));
        //判断是否是数据发现 是直接抛弃
        if (StringUtils.equals(httpProjectCode, String.valueOf(taskInstance.getProjectCode()))) {
            return true;
        }
        DppEtlNodeLogDO dppEtlNodeRespDTO = dppEtlNodeLogService.getByNodeCodeAndVersion(taskInstance.getTaskCode(), taskInstance.getTaskDefinitionVersion());
        if (dppEtlNodeRespDTO == null) {
            return true;
        }
        DppEtlNodeInstanceDO dppEtlTaskInstanceDO = DppEtlNodeInstanceDO.builder()
                .id(taskInstance.getId())
                .taskType(dppEtlNodeRespDTO.getTaskType())
                .name(taskInstance.getName())
                .nodeType(taskInstance.getTaskType())
                .nodeId(dppEtlNodeRespDTO.getId())
                .nodeCode(taskInstance.getTaskCode())
                .nodeVersion(taskInstance.getTaskDefinitionVersion())
                .taskInstanceId(taskInstance.getProcessInstanceId())
                .taskInstanceName(taskInstance.getProcessInstanceName())
                .projectId(attProjectApi.getProjectIdByProjectCode(String.valueOf(taskInstance.getProjectCode())))
                .projectCode(String.valueOf(taskInstance.getProjectCode()))
                .submitTime(taskInstance.getSubmitTime())
                .startTime(taskInstance.getStartTime())
                .executePath(taskInstance.getExecutePath())
                .parameters(dppEtlNodeRespDTO.getParameters())
                .priority(String.valueOf(taskInstance.getTaskInstancePriority().getCode()))
                .retryTimes(taskInstance.getRetryTimes())
                .delayTime(taskInstance.getDelayTime())
                .cpuQuota(taskInstance.getCpuQuota())
                .memoryMax(taskInstance.getMemoryMax())
                .status(String.valueOf(taskInstance.getState().getCode()))
                .componentType(dppEtlNodeRespDTO.getComponentType())
                .dsId(taskInstance.getId())
                .dsTaskInstanceId(taskInstance.getProcessInstanceId())
                .executePath(taskInstance.getExecutePath())
                .logPath(taskInstance.getLogPath())
                .build();
        return this.save(dppEtlTaskInstanceDO);
    }

    @Override
    public Boolean updateNodeInstance(TaskInstance taskInstance) {
        log.info(JSONObject.toJSONString(taskInstance));
        //判断是否是数据发现 是直接抛弃
        if (StringUtils.equals(httpProjectCode, String.valueOf(taskInstance.getProjectCode()))) {
            return true;
        }
        DppEtlNodeInstanceDO old = this.getById(taskInstance.getId());
        if (old == null) {
            return true;
        }
        DppEtlNodeInstanceDO dppEtlTaskInstanceDO = DppEtlNodeInstanceDO.builder()
                .id(old.getId())
                .startTime(taskInstance.getStartTime())
                .endTime(taskInstance.getEndTime())
                .executePath(taskInstance.getExecutePath())
                .logPath(taskInstance.getLogPath())
                .status(taskInstance.getState()
                        .getCode() == TaskExecutionStatus.KILL.getCode() ? "7" : String.valueOf(taskInstance.getState()
                                                                                                .getCode()))
                .build();
        return this.saveOrUpdate(dppEtlTaskInstanceDO);
    }

    @Override
    public DppEtlNodeInstanceDO getByDsId(Long dsId) {
        return baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlNodeInstanceDO.class)
                .eq(DppEtlNodeInstanceDO::getDsId, dsId));
    }

    @Override
    public void taskInstanceLogInsert(String processInstanceId, String logStr) {
        String processInstanceLogKey = TaskConverter.PROCESS_INSTANCE_LOG_KEY + processInstanceId;
        String processInstanceRunKey = TaskConverter.PROCESS_INSTANCE_RUN_KEY + processInstanceId;

        //Check if current task instance exists
        if (processInstanceId == null || StringUtils.equals("null", processInstanceId)) {
            return;
        }

        //是否存在实例日志key
        Boolean hasProcessInstanceLogKey = redisService.hasKey(processInstanceLogKey);
        //是否存在实例在运行
        Boolean hasProcessInstanceRunKey= redisService.hasKey(processInstanceRunKey);
        //是否存在实例数据
        Long count = dppEtlTaskInstanceService.count(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getId, Long.parseLong(processInstanceId)));

        //不存在hasProcessInstanceLogKey、也没有实例、也没有实例在运行就直接结束这个消息
        if (!hasProcessInstanceLogKey && count == 0 && !hasProcessInstanceRunKey) {
            return;
        }

        //不存在hasProcessInstanceLogKey、也没有实例 但是有实例在运行这个消息就需要重新消费
        if (!hasProcessInstanceLogKey && count == 0 && hasProcessInstanceRunKey) {
            throw new ServiceException("暂时还没有实例生成需等待实例创建后再进行消费");
        }

        if (processInstanceId == null || StringUtils.equals("null", processInstanceId)
                || (!redisService.hasKey(processInstanceLogKey) && dppEtlTaskInstanceService.count(Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                .eq(DppEtlTaskInstanceDO::getId, Long.parseLong(processInstanceId))) == 0)) {
            return;
        }
        if (processInstanceId != null) {
            //获取实例信息
            DppEtlTaskInstanceDO dppEtlTaskInstanceDO = dppEtlTaskInstanceService.getById(Long.parseLong(processInstanceId));
            //判断是否是数据集成
            if (dppEtlTaskInstanceDO != null && StringUtils.equalsAny(dppEtlTaskInstanceDO.getTaskType(), "1", "2", "5")) {
                // 整库实时只接受与执行版本匹配的提交回调，不允许日志中的旧编号覆盖 JobId。
                if (dppEtlTaskInstanceService.isStreamingInstance(dppEtlTaskInstanceDO)) {
                    return;
                }
                Matcher matcher = SEATUNNEL_JOB_ID_PATTERN.matcher(logStr);
                if (matcher.find()) {
                    //更新实例数据
                    dppEtlTaskInstanceService.update(Wrappers.lambdaUpdate(DppEtlTaskInstanceDO.class)
                            .eq(DppEtlTaskInstanceDO::getId, Long.parseLong(processInstanceId))
                            .set(DppEtlTaskInstanceDO::getJobId, matcher.group(1)));
                    //开启定时任务（使用rabbitmq实现）
                    Map<String, Object> deadLetterParams = new HashMap<>();
                    deadLetterParams.put("jobId", matcher.group(1));
                    deadLetterParams.put("taskInstanceId", processInstanceId);
                    rabbitTemplate.convertAndSend("ds.exchange.taskInstance.dead",
                            "ds.queue.taskInstance.dead", deadLetterParams);
                }
                return;
            }
        }
        String processInstanceLog = redisService.get(processInstanceLogKey);
        if (processInstanceLog == null) {
            processInstanceLog = "";
        }
        if (logStr.indexOf("PROCESS_FINALIZE") == -1) {
            processInstanceLog += logStr + (logStr.matches(".*\r?\n.*") ? "" : "\n");
            redisService.set(processInstanceLogKey, processInstanceLog);
        } else {
            //Check if current task instance is finished
            DppEtlTaskInstanceDO dppEtlTaskInstanceDO = dppEtlTaskInstanceService.getById(Long.parseLong(processInstanceId));
            String finalizedProcessLog = processInstanceLog + logStr
                    + (logStr.matches(".*\r?\n.*") ? "" : "\n");
            try {
                dppTaskInstanceStatService.updateTaskInstanceMetrics(
                        dppEtlTaskInstanceDO.getId(), finalizedProcessLog);
            } catch (Exception e) {
                log.error("更新任务实例抽取/写入量失败，taskInstanceId={}",
                        dppEtlTaskInstanceDO.getId(), e);
            }
            // 作业的停止状态还包括 9；PROCESS_FINALIZE 到达时状态消息可能尚未完成同步，作业仍需保存整场日志。
            boolean jobTask = StringUtils.equals("4", dppEtlTaskInstanceDO.getTaskType());
            if (jobTask || Arrays.asList("5", "6", "7", "9").contains(dppEtlTaskInstanceDO.getStatus())) {
                // 数据集成和作业保留整场日志，用于补充节点启动前的调度异常。
                if (StringUtils.equalsAny(dppEtlTaskInstanceDO.getTaskType(), "1", "5") || jobTask) {
                    redisService.set(processInstanceLogKey, finalizedProcessLog, 60 * 5);
                } else {
                    redisService.delete(processInstanceLogKey);
                }
            }
        }
    }

    @Override
    public DsNodeInstanceLogPageRespDTO getLogByNodeInstanceId(Long nodeInstanceId, int skipLineNum, int limit) {
        String path = QianTongDCApiType.GET_TASK_INSTANCE_LOG.getUrl();
        try (HttpResponse response = HttpRequest.get(dsBaseUrl + path)
                .header("token", dsToken)
                .timeout(10000)
                .form("taskInstanceId", nodeInstanceId)
                .form("skipLineNum", skipLineNum)
                .form("limit", limit)
                .execute()) {
            if (!response.isOk()) {
                throw new ServiceException("节点日志已过期或被清理，无法查看", 601);
            }
            JSONObject result = JSONObject.parseObject(response.body());
            if (result == null || !Integer.valueOf(0).equals(result.getInteger("code"))
                    || result.getJSONObject("data") == null) {
                throw new ServiceException("节点日志已过期或被清理，无法查看", 601);
            }
            JSONObject data = result.getJSONObject("data");
            // 仅对日志正文脱敏，保留 DS 返回的分页行数。
            String message = StringUtils.defaultString(data.getString("message"));
            return new DsNodeInstanceLogPageRespDTO(data.getInteger("lineNum"), message);
        }
    }

    @Override
    public String getFullNodeInstanceLog(DppEtlNodeInstanceDO nodeInstance) {
        // 节点日志、最近一次日志及下载共用此入口，不能绕过 Python 所属项目的授权。
        if ("PYTHON".equals(nodeInstance.getNodeType())) {
            dppEtlTaskInstanceService.checkPythonNodeAccess(nodeInstance.getTaskInstanceId(), nodeInstance.getProjectId());
        }
        // 整库实时的作业日志仅通过任务实例入口读取，避免泄露 Worker 脚本及连接信息。
        if ("ALL_DB_SYNC".equals(nodeInstance.getComponentType())) {
            DppEtlTaskInstanceDO instance = dppEtlTaskInstanceService.getById(nodeInstance.getTaskInstanceId());
            if (instance == null || dppEtlTaskInstanceService.isStreamingInstance(instance)) {
                throw new ServiceException("dpp.sync.instance", "同步实例不存在或无权访问");
            }
        }
        // 早期调度实例将 DS 节点实例 ID 保存为 DPP 主键，可能没有单独保存 dsId。
        Long nodeInstanceId = nodeInstance.getDsId() == null ? nodeInstance.getId() : nodeInstance.getDsId();
        int pageSize = 1000;
        int offset = 0;
        StringBuilder logContent = new StringBuilder();
        while (true) {
            String message = getLogByNodeInstanceId(nodeInstanceId, offset, pageSize).getMessage();
            if (StringUtils.isEmpty(message)) {
                break;
            }
            logContent.append(message);

            // DS 首页附加日志路径和主机信息，分页偏移只计算文件中的行。
            int lines = (int) message.chars().filter(character -> character == '\n').count();
            if (!message.endsWith("\n")) {
                lines++;
            }
            if (offset == 0 && message.startsWith("[LOG-PATH]:")) {
                lines--;
            }
            if (lines < pageSize) {
                break;
            }
            offset += lines;
        }
        return logContent.toString();
    }

}
