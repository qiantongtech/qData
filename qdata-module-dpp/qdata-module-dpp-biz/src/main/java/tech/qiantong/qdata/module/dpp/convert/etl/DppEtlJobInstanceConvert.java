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

package tech.qiantong.qdata.module.dpp.convert.etl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.beans.BeanUtils;
import tech.qiantong.qdata.common.utils.DateUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlJobInstanceDetailRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlJobInstanceDetailRespVO.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeInstanceDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeLogDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskNodeRelLogDO;

import java.util.*;

/** 将执行版本的编排和实际运行记录合并，画布和列表共用同一次执行结果。 */
public final class DppEtlJobInstanceConvert {

    private DppEtlJobInstanceConvert() {
    }

    public static DppEtlJobInstanceDetailRespVO detail(DppEtlTaskInstanceDO job, String locations,
            List<DppEtlNodeLogDO> definitions, List<DppEtlTaskNodeRelLogDO> relations,
            List<DppEtlNodeInstanceDO> runs, List<DppEtlTaskInstanceDO> children,
            List<DppEtlNodeInstanceDO> childNodes) {
        Date now = new Date();
        BasicInfo info = new BasicInfo();
        BeanUtils.copyProperties(job, info);
        Date businessDate = job.getScheduleTime() == null ? job.getStartTime() : job.getScheduleTime();
        if (businessDate != null) {
            info.setBusinessDate(DateUtil.formatDate(businessDate));
        }
        execution(info, job.getStatus(), job.getStartTime(), job.getEndTime(), now);

        Map<String, Node> nodes = new LinkedHashMap<>();
        Map<String, DppEtlNodeLogDO> byCode = new HashMap<>();
        for (DppEtlNodeLogDO definition : definitions) {
            if (StringUtils.isNotBlank(definition.getCode())) {
                byCode.put(definition.getCode(), definition);
                nodes.put(definition.getCode(), fromDefinition(definition));
            }
        }
        boolean complete = !nodes.isEmpty() && !relations.isEmpty();
        if (StringUtils.isNotBlank(locations)) {
            try {
                List<JSONObject> positions = JSON.parseArray(locations, JSONObject.class);
                for (JSONObject point : positions == null ? Collections.<JSONObject>emptyList() : positions) {
                    Node node = point == null ? null : nodes.get(point.getString("taskCode"));
                    if (node == null) {
                        complete = false;
                        continue;
                    }
                    node.setX(point.getDouble("x"));
                    node.setY(point.getDouble("y"));
                }
            } catch (JSONException | NumberFormatException e) {
                complete = false;
            }
        }

        Set<Relation> links = new LinkedHashSet<>();
        for (DppEtlTaskNodeRelLogDO rel : relations) {
            String from = StringUtils.defaultIfBlank(rel.getPreNodeCode(), "0");
            String to = rel.getPostNodeCode();
            if (nodes.containsKey(to) && ("0".equals(from) || nodes.containsKey(from))) {
                links.add(new Relation(from, to));
            } else {
                complete = false;
            }
        }

        // 两组记录都按新到旧查询。重试只展示最后一次，不能串用其他节点的子流程日志。
        Map<Long, DppEtlTaskInstanceDO> byParent = new HashMap<>();
        for (DppEtlTaskInstanceDO child : children) {
            if (child.getParentNodeInstanceId() != null) {
                byParent.putIfAbsent(child.getParentNodeInstanceId(), child);
            }
        }
        Map<String, Integer> attempts = new HashMap<>();
        for (DppEtlNodeInstanceDO run : runs) {
            // 社区版批量重跑复用实例主键。新批次未执行的节点不能显示上一次的成功状态或日志。
            if (job.getStartTime() != null && run.getEndTime() != null && run.getEndTime().before(job.getStartTime())) {
                continue;
            }
            String code = run.getNodeCode();
            if (StringUtils.isBlank(code)) {
                complete = false;
                continue;
            }
            Node node = nodes.get(code);
            if (node == null) {
                complete = false;
                node = new Node();
                node.setNodeCode(code);
                node.setNodeName(run.getName());
                node.setTaskType(run.getTaskType());
                nodes.put(code, node);
            }
            int count = run.getStartTime() == null ? attempts.getOrDefault(code, 0) : attempts.merge(code, 1, Integer::sum);
            if (run.getRetryTimes() != null) {
                count = Math.max(count, run.getRetryTimes() + (run.getStartTime() == null ? 0 : 1));
            }
            node.setExecuteCount(Math.max(node.getExecuteCount(), count));
            if (node.getNodeInstanceId() != null) {
                continue;
            }
            DppEtlNodeLogDO definition = byCode.get(code);
            if (definition != null && run.getNodeVersion() != null
                    && !Objects.equals(definition.getVersion(), run.getNodeVersion().longValue())) {
                complete = false;
            }
            node.setNodeInstanceId(run.getId());
            node.setRetryTimes(run.getRetryTimes() == null ? 0 : run.getRetryTimes());
            DppEtlTaskInstanceDO child = byParent.get(run.getDsId() == null ? run.getId() : run.getDsId());
            if (child != null) {
                node.setSubTaskInstanceId(child.getId());
                if (node.getSubTaskId() == null) {
                    node.setSubTaskId(child.getTaskId());
                }
                if (child.getTaskType() != null && !child.getTaskType().equals(node.getTaskType())) {
                    node.setTaskType(child.getTaskType());
                    node.setTaskTypeName(null);
                }
            }
            execution(node, run.getStatus(), run.getStartTime(), run.getEndTime(), now);
        }

        List<Node> rows = new ArrayList<>(nodes.values());
        rows.sort(Comparator.comparing(Node::getX, Comparator.nullsLast(Double::compareTo))
                .thenComparing(Node::getY, Comparator.nullsLast(Double::compareTo)));
        Map<Long, Set<String>> engines = new HashMap<>();
        for (DppEtlNodeInstanceDO childNode : childNodes) {
            if (StringUtils.isNotBlank(childNode.getNodeType())) {
                engines.computeIfAbsent(childNode.getTaskInstanceId(), key -> new HashSet<>()).add(childNode.getNodeType());
            }
        }
        List<Location> points = new ArrayList<>();
        List<TaskDefinition> tasks = new ArrayList<>();
        double nextY = rows.stream().filter(n -> n.getX() != null && n.getY() != null).mapToDouble(Node::getY)
                .max().orElse(-120) + 180;
        for (Node node : rows) {
            // 未执行节点也按相同口径过滤作业快照中的冗余字段。
            if (showsDatasource(node.getTaskType())) {
                node.setDescription(null);
                fillConnectionLabel(node);
            } else {
                node.setSourceLabel(null);
                node.setSourceType(null);
                node.setSinkLabel(null);
                node.setSinkType(null);
            }
            node.setTaskTypeName(typeName(node.getTaskType(), node.getTaskTypeName()));
            if ("3".equals(node.getTaskType())) {
                Set<String> types = engines.get(node.getSubTaskInstanceId());
                if (types != null && types.size() == 1 && "数据开发".equals(node.getTaskTypeName())) {
                    node.setTaskTypeName(typeName("3", types.iterator().next()));
                }
                fillScriptType(node);
            } else {
                node.setScriptType(null);
            }
            node.setSequence(tasks.size() + 1);
            if (node.getX() == null || node.getY() == null) {
                // 无历史坐标时只补布局，绝不根据执行顺序推测连线。
                complete = false;
                points.add(new Location(node.getNodeCode(), 60, nextY));
                nextY += 180;
            } else {
                points.add(new Location(node.getNodeCode(), node.getX(), node.getY()));
            }
            TaskDefinition task = new TaskDefinition();
            BeanUtils.copyProperties(node, task, NodeExecution.class);
            task.setName(node.getNodeName());
            task.setCode(node.getNodeCode());
            task.setTaskParams(new TaskParams(node.getTaskType(), node.getSubTaskId()));
            DppEtlNodeLogDO def = byCode.get(node.getNodeCode());
            if (def != null) {
                task.setTaskType(def.getType());
                task.setVersion(def.getVersion());
            }
            tasks.add(task);
        }
        return new DppEtlJobInstanceDetailRespVO(info, new Dag(points, tasks, new ArrayList<>(links), complete), rows);
    }

    /** 社区版单表离线、单表实时和整库同步展示来源与去向。 */
    public static boolean showsDatasource(String taskType) {
        return StringUtils.equalsAny(taskType, "1", "2", "5");
    }

    private static Node fromDefinition(DppEtlNodeLogDO def) {
        Node node = new Node();
        node.setNodeCode(def.getCode());
        node.setNodeName(def.getName());
        node.setComponentType(def.getComponentType());
        node.setDescription(def.getDescription());
        node.setTaskType(StringUtils.defaultIfBlank(def.getTaskType(), def.getType()));
        // 只取节点展示字段，不把脚本和连接配置带入响应。
        try {
            JSONObject params = JSON.parseObject(def.getParameters());
            if (params != null) {
                node.setTaskType(StringUtils.defaultIfBlank(params.getString("type"), node.getTaskType()));
                node.setSubTaskId(params.getLong("subTaskId"));
                node.setScriptType(params.getString("scriptType"));
                node.setTaskTypeName(StringUtils.defaultIfBlank(params.getString("typaCode"), params.getString("taskType")));
                node.setDescription(StringUtils.defaultIfBlank(def.getDescription(), params.getString("description")));
                node.setReleaseState(params.getString("releaseState") == null ? params.getString("status") : params.getString("releaseState"));
                node.setSourceLabel(StringUtils.defaultIfBlank(params.getString("sourceLabel"), params.getString("originDb")));
                node.setSourceType(StringUtils.defaultIfBlank(params.getString("sourceType"), params.getString("originType")));
                node.setSinkLabel(StringUtils.defaultIfBlank(params.getString("sinkLabel"), params.getString("targetDb")));
                node.setSinkType(StringUtils.defaultIfBlank(params.getString("sinkType"), params.getString("targetType")));
            }
        } catch (JSONException | NumberFormatException ignored) {
            // 旧版参数格式不兼容时保留节点名称及实际执行记录。
        }
        if (StringUtils.isNotBlank(node.getReleaseState())) {
            // 社区版旧版脚本用 -3 / -2 标记已上线 / 未上线。
            node.setEnabled(StringUtils.equalsAny(node.getReleaseState(), "1", "-3", "true"));
        }
        if (Boolean.FALSE.equals(node.getEnabled())) {
            state(node, "disabled", "已禁用");
        } else {
            state(node, "notExecuted", "未执行");
        }
        return node;
    }

    private static String typeName(String type, String engine) {
        switch (String.valueOf(type)) {
            case "1": return "单表离线";
            case "2": return "单表实时";
            case "3":
                if ("SparkSql".equalsIgnoreCase(engine) || "SPARK".equalsIgnoreCase(engine)) return "Spark SQL";
                if ("PYTHON".equalsIgnoreCase(engine)) return "Python";
                if ("SHELL".equalsIgnoreCase(engine)) return "Shell";
                if ("SQL".equalsIgnoreCase(engine) || "RdsSql".equalsIgnoreCase(engine)) return "RDS SQL";
                return StringUtils.defaultIfBlank(engine, "数据开发");
            case "4": return "作业";
            case "5": return "整库同步";
            default: return type;
        }
    }

    /** 仅识别社区版脚本字典已有类型，历史快照的脚本编码优先。 */
    private static void fillScriptType(Node node) {
        String[] names = {"RDS SQL", "Doris SQL", "Hive SQL", "Spark SQL", "Flink SQL", "Shell", "Python"};
        if (node.getScriptType() != null && node.getScriptType().matches("[1-7]")) {
            node.setTaskTypeName(names[Integer.parseInt(node.getScriptType()) - 1]);
            return;
        }
        node.setScriptType(null);
        for (int i = 0; i < names.length; i++) {
            if (names[i].equalsIgnoreCase(node.getTaskTypeName())) {
                node.setScriptType(String.valueOf(i + 1));
                break;
            }
        }
    }

    private static void fillConnectionLabel(Node node) {
        String source = StringUtils.defaultIfBlank(node.getSourceLabel(), node.getSourceType());
        String target = StringUtils.defaultIfBlank(node.getSinkLabel(), node.getSinkType());
        if (StringUtils.isNotBlank(source) || StringUtils.isNotBlank(target)) {
            node.setConnectionLabel(StringUtils.defaultIfBlank(source, "-") + " → " + StringUtils.defaultIfBlank(target, "-"));
        }
    }

    public static void fillNodeDisplay(DppEtlJobInstanceDetailRespVO detail, Node node,
                                       DppEtlTaskInstanceDO child, String description) {
        // 社区版画布和表格共用节点摘要。
        TaskDefinition task = detail.getDag().getTaskDefinitionList().get(node.getSequence() - 1);
        if (showsDatasource(node.getTaskType())) {
            node.setSourceLabel(StringUtils.defaultIfBlank(child.getSourceLabel(), node.getSourceLabel()));
            node.setSinkLabel(StringUtils.defaultIfBlank(child.getSinkLabel(), node.getSinkLabel()));
            node.setSourceType(StringUtils.defaultIfBlank(child.getSourceType(), node.getSourceType()));
            node.setSinkType(StringUtils.defaultIfBlank(child.getSinkType(), node.getSinkType()));
            fillConnectionLabel(node);
            task.setSourceLabel(node.getSourceLabel());
            task.setSinkLabel(node.getSinkLabel());
            task.setSourceType(node.getSourceType());
            task.setSinkType(node.getSinkType());
        } else {
            node.setDescription(StringUtils.defaultIfBlank(description, node.getDescription()));
            task.setDescription(node.getDescription());
        }
    }

    private static void state(Execution item, String code, String name) {
        item.setCurrentStatus(code);
        item.setCurrentStatusName(name);
    }

    private static void execution(Execution item, String status, Date start, Date end, Date now) {
        item.setStatus(status);
        item.setStartTime(start);
        item.setEndTime(end);
        switch (String.valueOf(status)) {
            case "0": case "12": state(item, "waiting", "等待"); break;
            case "1": case "2": case "4": case "14": case "15": case "17": state(item, "running", "运行中"); break;
            case "7": state(item, "success", "成功"); break;
            case "6": state(item, "failed", "失败"); break;
            case "5": case "9": state(item, "stopped", "停止"); break;
            case "3": state(item, "pause", "已暂停"); break;
            default: state(item, "unknown", "未知");
        }
        Date finish = "running".equals(item.getCurrentStatus()) ? now : end;
        if (start != null && finish != null && !finish.before(start)) {
            long millis = finish.getTime() - start.getTime();
            item.setDurationSeconds(millis / 1000);
            item.setDuration(DateUtils.format2Duration(millis));
        }
    }
}
