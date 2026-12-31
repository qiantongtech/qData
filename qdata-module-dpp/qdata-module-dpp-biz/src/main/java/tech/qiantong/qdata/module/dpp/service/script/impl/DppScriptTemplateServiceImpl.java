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
package tech.qiantong.qdata.module.dpp.service.script.impl;

import org.springframework.transaction.annotation.Propagation;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.dpp.controller.admin.script.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.script.DppScriptTemplateDO;
import tech.qiantong.qdata.module.dpp.dal.mapper.script.DppScriptTemplateMapper;
import tech.qiantong.qdata.module.dpp.service.script.IDppScriptTemplateService;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.utils.AesEncryptUtil;
import tech.qiantong.qdata.api.ds.api.etl.DsNodeGenCodeRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveReqDTO;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlNodeService;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNewNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional(rollbackFor = Exception.class)
public class DppScriptTemplateServiceImpl extends ServiceImpl<DppScriptTemplateMapper, DppScriptTemplateDO>
        implements IDppScriptTemplateService {

    private static final Pattern VARIABLE = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_]*)}");

    @Resource
    private IAttProjectApi attProjectApi;

    @Resource
    private TemplateRunManager runManager;
    @Resource
    private IDsEtlNodeService nodeService;
    @Resource
    private IDaDatasourceApiService datasourceService;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public String runOnce(DppScriptTemplateRunReqVO request, Long userId) {
        String code = request.getProjectCode();
        Long id = projectId(code);
        return runManager.start(code, userId, buildRunDefinition(id, request));
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Map<String, Object> runStatus(String projectCode, Long userId, String runId) {
        projectId(projectCode);
        return runManager.status(projectCode, userId, runId);
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public String runLog(String projectCode, Long userId, String runId) {
        projectId(projectCode);
        return runManager.runLog(projectCode, userId, runId);
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void stopRun(String projectCode, Long userId, String runId) {
        projectId(projectCode);
        runManager.stop(projectCode, userId, runId);
    }

    private Long projectId(String code) {
        Long id = attProjectApi.getProjectIdByProjectCode(code);
        if (id == null || !attProjectApi.hasCurrentUserProjectAccess(id)) {
            throw new ServiceException("项目不存在或无权访问");
        }
        return id;
    }

    @Override
    public PageResult<DppScriptTemplateRespVO> list(DppScriptTemplatePageReqVO query) {
        return baseMapper.selectJoinPage(query, DppScriptTemplateRespVO.class, templateQuery()
                .eq(DppScriptTemplateDO::getProjectId, projectId(query.getProjectCode()))
                .likeRight(StringUtils.isNotBlank(query.getCatCode()), DppScriptTemplateDO::getCatCode, query.getCatCode())
                .like(StringUtils.isNotBlank(query.getName()), DppScriptTemplateDO::getName, query.getName())
                .eq(StringUtils.isNotBlank(query.getType()), DppScriptTemplateDO::getType, query.getType())
                .eq(query.getValidFlag() != null, DppScriptTemplateDO::getValidFlag, query.getValidFlag())
                .orderBy("create_time".equals(query.getOrderByColumn()), "asc".equals(query.getIsAsc()), DppScriptTemplateDO::getCreateTime)
                .orderByDesc(DppScriptTemplateDO::getUpdateTime, DppScriptTemplateDO::getId));
    }

    @Override
    public DppScriptTemplateRespVO detail(String projectCode, Long id) {
        return baseMapper.selectJoinOne(DppScriptTemplateRespVO.class, templateQuery()
                .eq(DppScriptTemplateDO::getProjectId, projectId(projectCode))
                .eq(DppScriptTemplateDO::getId, id));
    }

    private MPJLambdaWrapper<DppScriptTemplateDO> templateQuery() {
        return new MPJLambdaWrapper<DppScriptTemplateDO>().selectAll(DppScriptTemplateDO.class)
                .select("responsible.NICK_NAME AS ownerName", "creator.PHONENUMBER AS createPhone", "updater.PHONENUMBER AS updatePhone")
                .leftJoin("SYSTEM_USER responsible ON t.OWNER_USER_ID = responsible.USER_ID AND responsible.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER creator ON t.CREATOR_ID = creator.USER_ID AND creator.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER updater ON t.UPDATER_ID = updater.USER_ID AND updater.DEL_FLAG = '0'");
    }

    @Override
    public Long create(DppScriptTemplateSaveReqVO request) {
        DppScriptTemplateDO row = BeanUtils.toBean(request, DppScriptTemplateDO.class);
        row.setId(null);
        row.setProjectId(projectId(request.getProjectCode()));
        row.setValidFlag(false);
        row.setContent(StringUtils.defaultString(row.getContent()));
        row.setParameters(StringUtils.defaultIfBlank(row.getParameters(), "[]"));
        validateSave(row);
        baseMapper.insert(row);
        return row.getId();
    }

    @Override
    public Integer updateTemplate(DppScriptTemplateSaveReqVO request) {
        DppScriptTemplateDO row = BeanUtils.toBean(request, DppScriptTemplateDO.class);
        DppScriptTemplateDO old = lock(request.getProjectCode(), Collections.singletonList(request.getId())).get(0);
        if (Boolean.TRUE.equals(old.getValidFlag())) {
            throw new ServiceException("启用中的模板不允许修改，请先禁用！");
        }
        row.setProjectId(old.getProjectId());
        row.setProjectCode(old.getProjectCode());
        row.setValidFlag(old.getValidFlag());
        row.setContent(StringUtils.defaultString(row.getContent(), old.getContent()));
        row.setParameters(StringUtils.defaultIfBlank(row.getParameters(), old.getParameters()));
        validateSave(row);
        return baseMapper.updateById(row);
    }

    private void validateSave(DppScriptTemplateDO row) {
        row.setName(StringUtils.trim(row.getName()));
        if (StringUtils.isBlank(row.getName())) {
            throw new ServiceException("请输入模板名称");
        }
        if (StringUtils.length(row.getDescription()) > 256) {
            throw new ServiceException("模板描述不能超过256个字符");
        }
        if (row.getCatId() == null) {
            throw new ServiceException("请选择任务类目");
        }
        if (baseMapper.selectCount(Wrappers.lambdaQuery(DppScriptTemplateDO.class)
                .eq(DppScriptTemplateDO::getProjectId, row.getProjectId())
                .ne(row.getId() != null, DppScriptTemplateDO::getId, row.getId())
                .apply("LOWER(NAME) = LOWER({0})", row.getName())) > 0) {
            throw new ServiceException("模板名称已存在");
        }
        validateParameters(row, Boolean.TRUE.equals(row.getValidFlag()));
    }

    static void validateParameters(DppScriptTemplateDO row, boolean enabled) {
        List<JSONObject> params;
        try {
            params = JSON.parseArray(row.getParameters(), JSONObject.class);
        } catch (RuntimeException ex) {
            throw new ServiceException("模板参数须为JSON数组");
        }
        if (params == null) {
            throw new ServiceException("模板参数须为JSON数组");
        }
        Set<String> names = new HashSet<>();
        for (JSONObject param : params) {
            String name = param == null ? null : param.getString("name");
            if (name == null || !name.matches("[A-Za-z_]\\w*")) {
                throw new ServiceException("参数名称须为有效标识符");
            }
            if (!names.add(name)) {
                throw new ServiceException("参数名称不能重复");
            }
        }
        if (!enabled) {
            return;
        }
        if (StringUtils.isBlank(row.getContent())) {
            throw new ServiceException(row.getName() + "：模板代码为空，不能启用");
        }
        Matcher matcher = VARIABLE.matcher(row.getContent());
        while (matcher.find()) {
            String name = matcher.group(1);
            if (!names.contains(name)) {
                throw new ServiceException(row.getName() + "：请先定义模板参数 " + name);
            }
        }
    }

    // 先锁定当前项目内的全部目标，防止校验与写入之间模板被编辑或删除。
    private List<DppScriptTemplateDO> lock(String code, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择脚本模板");
        }
        List<DppScriptTemplateDO> rows = baseMapper.selectList(Wrappers.lambdaQuery(DppScriptTemplateDO.class)
                .eq(DppScriptTemplateDO::getProjectId, projectId(code))
                .in(DppScriptTemplateDO::getId, ids)
                .orderByAsc(DppScriptTemplateDO::getId).last("FOR UPDATE"));
        if (rows.size() != new HashSet<>(ids).size()) {
            throw new ServiceException("脚本模板不存在或不属于当前项目");
        }
        return rows;
    }

    @Override
    public Boolean enable(String projectCode, List<Long> ids) {
        List<DppScriptTemplateDO> rows = lock(projectCode, ids);
        rows.forEach(row -> validateParameters(row, true));
        return changeValidFlag(rows, true);
    }

    @Override
    public Boolean disable(String projectCode, List<Long> ids) {
        return changeValidFlag(lock(projectCode, ids), false);
    }

    private Boolean changeValidFlag(List<DppScriptTemplateDO> rows, boolean enabled) {
        List<Long> changed = rows.stream().filter(row -> enabled != Boolean.TRUE.equals(row.getValidFlag()))
                .map(DppScriptTemplateDO::getId).collect(java.util.stream.Collectors.toList());
        if (!changed.isEmpty()) {
            int count = baseMapper.update(new DppScriptTemplateDO(), Wrappers.lambdaUpdate(DppScriptTemplateDO.class)
                    .eq(DppScriptTemplateDO::getProjectId, rows.get(0).getProjectId())
                    .in(DppScriptTemplateDO::getId, changed)
                    .set(DppScriptTemplateDO::getValidFlag, enabled));
            if (count != changed.size()) {
                throw new ServiceException("模板状态更新失败");
            }
        }
        return true;
    }

    @Override
    public Integer removeTemplates(String projectCode, List<Long> ids) {
        List<DppScriptTemplateDO> rows = lock(projectCode, ids);
        if (rows.stream().anyMatch(row -> Boolean.TRUE.equals(row.getValidFlag()))) {
            throw new ServiceException("启用中的模板不允许删除，请先禁用！");
        }
        int count = baseMapper.delete(Wrappers.lambdaQuery(DppScriptTemplateDO.class)
                .eq(DppScriptTemplateDO::getProjectId, rows.get(0).getProjectId())
                .in(DppScriptTemplateDO::getId, ids));
        if (count != rows.size()) {
            throw new ServiceException("模板删除失败");
        }
        return count;
    }

    /** 构造一次性单节点工作流，不写入任务或调度表。 */
    private DsTaskSaveReqDTO buildRunDefinition(Long projectId, DppScriptTemplateRunReqVO request) {
        String type = request.getType();
        String content = decrypt(request.getContent());
        if (StringUtils.isBlank(content)) {
            throw new ServiceException("请先输入脚本代码");
        }
        Map<String, Object> params = new HashMap<>();
        Map<String, Object> options = request.getOptions() == null ? Collections.emptyMap() : request.getOptions();
        String taskType;
        TaskComponentTypeEnum component;
        switch (type == null ? "" : type) {
            case "1":
            case "2":
            case "3":
                taskType = "SQL";
                component = TaskComponentTypeEnum.SQL_DEV;
                params.put("datasources", datasource(projectId, request.getDatasourceId(), type,
                        Objects.toString(options.get("dbName"), null)));
                if (StringUtils.isNotBlank(request.getPreStatements())) {
                    params.put("preStatements", JSON.parseArray(decrypt(request.getPreStatements()), String.class));
                }
                params.put("sqlType", "0".equals(String.valueOf(options.get("sqlType"))) ? "0" : "1");
                break;
            case "4":
                taskType = "SPARK";
                component = TaskComponentTypeEnum.SPARK_SQL_DEV;
                copyOptions(options, params, "driverCores", "driverMemory", "numExecutors",
                        "executorMemory", "executorCores", "yarnQueue");
                break;
            case "5":
                taskType = "FLINK";
                component = TaskComponentTypeEnum.FLINK_DEV;
                copyOptions(options, params, "jobManagerMemory", "taskManagerMemory", "slot",
                        "taskManager", "parallelism", "yarnQueue");
                params.put("executeMode", "BATCH");
                break;
            case "6":
            case "7":
                // 两种 DS 节点共用 rawScript、localParams、resourceList 结构，解释器由 taskType 决定。
                taskType = "6".equals(type) ? "SHELL" : "PYTHON";
                component = TaskComponentTypeEnum.SHELL_DEV;
                break;
            default:
                throw new ServiceException("不支持的脚本模板类型");
        }
        params.put(component == TaskComponentTypeEnum.SHELL_DEV ? "rawScript" : "sql", content);

        Long project = Long.valueOf(request.getProjectCode());
        DsNodeGenCodeRespDTO generated = nodeService.genCode(project);
        if (generated == null || !Boolean.TRUE.equals(generated.getSuccess())
                || generated.getData() == null || generated.getData().isEmpty() || generated.getData().get(0) == null) {
            throw new ServiceException("调度服务未返回节点编码");
        }
        Long code = generated.getData().get(0);
        String name = "template_run_" + UUID.randomUUID().toString().replace("-", "");
        JSONObject node = JSONObject.of("name", name, "code", code, "taskType", taskType,
                "componentType", component.getCode(), "taskParams", params);

        DppEtlNewNodeSaveReqVO workflow = new DppEtlNewNodeSaveReqVO();
        workflow.setName(name);
        workflow.setExecutionType("PARALLEL");
        workflow.setLocations(Collections.singletonList(Collections.singletonMap("taskCode", code)));
        workflow.setTaskRelationJson(JSON.toJSONString(Collections.singletonList(Collections.singletonMap("postTaskCode", code))));
        workflow.setTaskDefinitionList(JSON.toJSONString(Collections.singletonList(node)));
        return TaskConverter.buildDsTaskSaveReq(workflow);
    }

    private Map<String, Object> datasource(Long projectId, Long id, String type, String dbName) {
        if (id == null || baseMapper.countProjectDatasource(projectId, id) == 0) {
            throw new ServiceException("请选择当前项目的数据连接");
        }
        DaDatasourceRespDTO source = datasourceService.getDatasourceById(id);
        if (source == null || !Boolean.TRUE.equals(source.getValidFlag())) {
            throw new ServiceException("数据连接不存在或已禁用");
        }
        String dbType = source.getDatasourceType();
        if (("2".equals(type) && !"Doris".equalsIgnoreCase(dbType))
                || ("3".equals(type) && !"Hive".equalsIgnoreCase(dbType))) {
            throw new ServiceException("数据连接与模板类型不匹配");
        }
        String datasourceConfig = source.getDatasourceConfig();
        if (StringUtils.isNotBlank(dbName)) {
            List<DbName> databases = datasourceService.getDatabaseListByDatasourceId(id);
            if (databases == null || databases.stream().noneMatch(item -> dbName.equals(item.getDbName()))) {
                throw new ServiceException("所选数据库不属于当前数据连接");
            }
            JSONObject config = JSON.parseObject(datasourceConfig);
            config.put("dbname", dbName);
            datasourceConfig = config.toJSONString();
        }
        return JSONObject.of("datasourceType", dbType, "datasourceConfig", datasourceConfig,
                "ip", source.getIp(), "port", source.getPort());
    }

    private String decrypt(String value) {
        try {
            return AesEncryptUtil.desEncrypt(value);
        } catch (Exception ex) {
            throw new ServiceException("脚本解密失败");
        }
    }

    private void copyOptions(Map<String, Object> options, Map<String, Object> params, String... names) {
        for (String key : names) {
            Object value = options.get(key);
            if (value instanceof String || value instanceof Number) {
                params.put(key, value);
            }
        }
    }
}
