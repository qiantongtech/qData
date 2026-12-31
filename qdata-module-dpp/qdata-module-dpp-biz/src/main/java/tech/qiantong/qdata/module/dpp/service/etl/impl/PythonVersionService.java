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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dpp.config.PythonEnvironmentConfig;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.PythonVersionRespVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlPythonVersionDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlSchedulerDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlPythonVersionMapper;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/** 仅由离线任务服务在授权后调用。快照和正式保存共用平台事务。 */
@Slf4j
@Service
public class PythonVersionService {
    @Resource
    private DppEtlPythonVersionMapper versions;

    private LambdaQueryWrapper<DppEtlPythonVersionDO> scope(DppEtlTaskDO task) {
        return Wrappers.lambdaQuery(DppEtlPythonVersionDO.class)
                .eq(DppEtlPythonVersionDO::getProjectId, task.getProjectId())
                .eq(DppEtlPythonVersionDO::getTaskId, task.getId());
    }

    PageResult<PythonVersionRespVO> page(DppEtlTaskDO task, PageParam page) {
        PageResult<DppEtlPythonVersionDO> records = versions.selectPage(page, scope(task)
                .select(DppEtlPythonVersionDO::getVersionNo, DppEtlPythonVersionDO::getRemark,
                        DppEtlPythonVersionDO::getTaskVersion, DppEtlPythonVersionDO::getNodeVersion,
                        DppEtlPythonVersionDO::getCreateBy, DppEtlPythonVersionDO::getCreateTime)
                .orderByDesc(DppEtlPythonVersionDO::getVersionNo));
        List<PythonVersionRespVO> rows = BeanUtils.toBean(records.getRows(), PythonVersionRespVO.class);
        if (page.getPageNum() == 1 && !rows.isEmpty()) {
            rows.get(0).setCurrent(true);
            rows.get(0).setOnline("1".equals(task.getStatus()));
        }
        return new PageResult<>(rows, records.getTotal());
    }

    PythonVersionRespVO detail(DppEtlTaskDO task, int versionNo) {
        DppEtlPythonVersionDO row = versions.selectOne(scope(task).eq(DppEtlPythonVersionDO::getVersionNo, versionNo));
        if (row == null) {
            throw new ServiceException("dpp.python.versionMissing", "脚本版本不存在或无权查看");
        }
        PythonVersionRespVO detail = BeanUtils.toBean(row, PythonVersionRespVO.class);
        detail.setSnapshot(JSON.parseObject(row.getSnapshotJson()));
        return detail;
    }

    DppEtlPythonVersionDO latest(DppEtlTaskDO task) {
        List<DppEtlPythonVersionDO> rows = versions.selectPage(new Page<DppEtlPythonVersionDO>(1, 1, false),
                scope(task).orderByDesc(DppEtlPythonVersionDO::getVersionNo)).getRecords();
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** 只取编辑器可恢复的业务字段，不能保存 DS 包装脚本、调试参数或整个草稿。 */
    static DppEtlPythonVersionDO capture(DppEtlTaskDO task, DppEtlNodeDO node, DppEtlSchedulerDO plan) {
        if (node == null || !"PYTHON".equals(node.getType()) || node.getVersion() == null
                || StringUtils.isBlank(node.getCode()) || !JSON.isValidObject(node.getParameters())
                || StringUtils.isAnyBlank(plan.getCronExpression(), plan.getTimezoneId(), task.getExecutionType())) {
            return null;
        }
        try {
            return snapshot(task, node, plan);
        } catch (JSONException | ClassCastException | IllegalArgumentException ex) {
            // 存量配置结构不完整时不拼凑基线，正式保存后仍要求快照完整。
            return null;
        }
    }

    private static DppEtlPythonVersionDO snapshot(DppEtlTaskDO task, DppEtlNodeDO node, DppEtlSchedulerDO plan) {
        JSONObject params = JSON.parseObject(node.getParameters());
        JSONObject draft = JSON.parseObject(task.getDraftJson());
        if (!"BATCH".equals(draft.getString("processType"))
                || !(params.get("sql") instanceof String) || StringUtils.isBlank(params.getString("sql"))) {
            return null;
        }
        JSONObject snapshot = new JSONObject();
        snapshot.put("sql", params.getString("sql"));
        snapshot.put("taskPriority", node.getPriority());
        snapshot.put("failRetryTimes", node.getFailRetryTimes());
        snapshot.put("failRetryInterval", node.getFailRetryInterval());
        snapshot.put("delayTime", node.getDelayTime());
        snapshot.put("localParams", rows(params, "localParams", "prop", "type", "direct", "source", "value"));
        snapshot.put("scriptArgs", rows(params, "scriptArgs", "source", "value"));
        snapshot.put("scheduleParams", rows(draft.getJSONObject("schedulePanel"), "scheduleParams",
                "name", "type", "value", "allowOverride"));
        if (draft.containsKey("pythonEnvironment")) {
            snapshot.put("pythonEnvironment", fields(draft.getJSONObject("pythonEnvironment"),
                    "code", "name", "version", "workerGroup"));
        }
        JSONArray resources = draft.getJSONArray("pythonResources");
        JSONObject requirements = draft.getJSONObject("pythonRequirements");
        if (resources != null && resources.stream().anyMatch(path ->
                !(path instanceof String) || !PythonEnvironmentConfig.isResourcePath((String) path))) {
            return null;
        }
        if (requirements != null && requirements.values().stream().anyMatch(value -> !(value instanceof String))) {
            return null;
        }
        snapshot.put("pythonResources", resources == null ? new JSONArray() : resources);
        snapshot.put("pythonRequirements", requirements == null ? new JSONObject() : requirements);
        snapshot.put("runMode", StringUtils.defaultIfBlank(task.getRunMode(), "1"));
        snapshot.put("executionType", task.getExecutionType());
        snapshot.put("crontab", plan.getCronExpression());
        snapshot.put("timezoneId", plan.getTimezoneId());

        DppEtlPythonVersionDO row = new DppEtlPythonVersionDO();
        row.setTaskId(task.getId());
        row.setProjectId(task.getProjectId());
        row.setTaskCode(task.getCode());
        row.setTaskVersion(task.getVersion());
        row.setNodeCode(node.getCode());
        row.setNodeVersion(node.getVersion());
        row.setSnapshotJson(snapshot.toJSONString());
        return row;
    }

    private static JSONArray rows(JSONObject parent, String key, String... keys) {
        JSONArray result = new JSONArray();
        if (parent != null && parent.get(key) != null) {
            JSONArray values = parent.getJSONArray(key);
            for (int i = 0; i < values.size(); i++) {
                result.add(fields(values.getJSONObject(i), keys));
            }
        }
        return result;
    }

    private static JSONObject fields(JSONObject source, String... keys) {
        if (source == null) {
            throw new IllegalArgumentException();
        }
        JSONObject result = new JSONObject(source);
        result.keySet().retainAll(Arrays.asList(keys));
        return result;
    }

    /** 旧脚本首次变更时才补记基线。对象按字段比较，数组保留位置和顺序。 */
    void record(DppEtlPythonVersionDO previous, DppEtlPythonVersionDO saved, boolean cronOnly) {
        if (saved == null) {
            throw new ServiceException("dpp.python.versionFailed", "无法保存脚本版本，请核对平台与调度端的任务定义");
        }
        int number = 0;
        if (previous != null) {
            if (JSON.parseObject(previous.getSnapshotJson()).equals(JSON.parseObject(saved.getSnapshotJson()))) {
                return;
            }
            if (previous.getVersionNo() == null) {
                insert(previous, ++number, "BASELINE");
            } else {
                number = previous.getVersionNo();
            }
        }
        insert(saved, number + 1, number == 0 ? "CREATE" : cronOnly ? "CRON" : "UPDATE");
    }

    private void insert(DppEtlPythonVersionDO row, int number, String remark) {
        row.setVersionNo(number);
        row.setRemark(remark);
        row.setCreatorId(SecurityUtils.getUserId());
        row.setCreateBy(SecurityUtils.getUsername());
        row.setCreateTime(new Date());
        try {
            if (versions.insert(row) == 1) {
                return;
            }
        } catch (DataAccessException ex) {
            log.error("Python 版本写入失败 taskId={} version={} error={}", row.getTaskId(), number, ex.getClass().getSimpleName());
        }
        throw new ServiceException("dpp.python.versionFailed", "无法保存脚本版本，请核对平台与调度端的任务定义");
    }
}
