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

package tech.qiantong.qdata.ai.core.service.impl;

import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.*;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlExecutorService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlNodeService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlSchedulerService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.api.Rel.dto.AttTagAssetRelReqDTO;
import tech.qiantong.qdata.module.att.api.Rel.dto.AttTagAssetRelRespDTO;
import tech.qiantong.qdata.module.att.api.Tag.dto.AttTagRespDTO;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectReqDTO;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectRespDTO;
import tech.qiantong.qdata.module.att.api.service.cat.tag.IAttTagApiService;
import tech.qiantong.qdata.module.att.api.service.cat.tagRel.IAttTagAssetRelApiService;
import tech.qiantong.qdata.module.att.api.sourceSystem.dto.AttSourceSystemRespDTO;
import tech.qiantong.qdata.module.att.api.sourceSystem.service.IAttSourceSystemApiService;
import tech.qiantong.qdata.module.dp.api.dataElem.dto.DpDataElemAssetRelReqDTO;
import tech.qiantong.qdata.module.dp.api.dataElem.dto.DpDataElemAssetRelRespDTO;
import tech.qiantong.qdata.module.dp.api.dataElem.dto.DpDataElemRespDTO;
import tech.qiantong.qdata.module.dp.api.dataElem.dto.DpDataElemRuleRelRespDTO;
import tech.qiantong.qdata.module.dp.api.model.dto.DpModelColumnRespDTO;
import tech.qiantong.qdata.module.dp.api.model.dto.DpModelRespDTO;
import tech.qiantong.qdata.module.dp.api.service.dataElem.IDataElemRuleRelService;
import tech.qiantong.qdata.module.dp.api.service.model.IDpModelApiService;
import tech.qiantong.qdata.module.dpp.api.etl.dto.*;
import tech.qiantong.qdata.module.dpp.api.service.etl.DppEtlTaskInstanceService;
import tech.qiantong.qdata.module.dpp.api.service.etl.DppEtlTaskService;

import java.util.*;

/**
 * <P>
 * Purpose: Pseudo implementation class
 * </p>
 *
 * @author: FXB
 * @create: 2026-04-09 15:38
 **/
@Service
public class DualServiceImpl implements IDsEtlExecutorService, IDsEtlNodeService, IDsEtlSchedulerService, IDsEtlTaskService, IAttProjectApi, IDataElemRuleRelService, IDpModelApiService, DppEtlTaskService, IAttTagAssetRelApiService, DppEtlTaskInstanceService, IAttTagApiService, IAttSourceSystemApiService {
    @Override
    public DsStatusRespDTO execute(DSExecuteDTO dsExecuteDTO, String s) {
        return null;
    }

    @Override
    public DsNodeGenCodeRespDTO genCode(Long aLong) {
        return null;
    }

    @Override
    public DsSchedulerRespDTO saveScheduler(DsSchedulerSaveReqDTO dsSchedulerSaveReqDTO, String s) {
        return null;
    }

    @Override
    public DsSchedulerRespDTO updateScheduler(DsSchedulerUpdateReqDTO dsSchedulerUpdateReqDTO, String s) {
        return null;
    }

    @Override
    public DsStatusRespDTO onlineScheduler(String s, Long aLong) {
        return null;
    }

    @Override
    public DsStatusRespDTO offlineScheduler(String s, Long aLong) {
        return null;
    }

    @Override
    public DsSchedulerRespDTO getByTaskCode(String s, String s1) {
        return null;
    }

    @Override
    public DsTaskSaveRespDTO createTask(DsTaskSaveReqDTO dsTaskSaveReqDTO, Long aLong) {
        return null;
    }

    @Override
    public DsTaskSaveRespDTO updateTask(DsTaskSaveReqDTO dsTaskSaveReqDTO, String s, String s1) {
        return null;
    }

    @Override
    public int getDatabaseSyncVersion(String projectCode, String taskCode, String nodeCode, int nodeVersion) {
        return 0;
    }

    @Override
    public DsStatusRespDTO releaseTask(String s, String s1, String s2) {
        return null;
    }

    @Override
    public DsStatusRespDTO deleteTask(String s, String s1) {
        return null;
    }

    @Override
    public DsStatusRespDTO startTask(DsStartTaskReqDTO dsStartTaskReqDTO, String s) {
        return null;
    }

    @Override
    public ProcessInstance getProcessInstanceById(String projectCode, Long processInstanceId) {
        return null;
    }

    @Override
    public ProcessInstance getLatestProcessInstance(String projectCode, String processCode) {
        return null;
    }

    @Override
    public String getShellWorkerLog(String projectCode, Long processInstanceId) {
        return "";
    }

    @Override
    public String getSeaTunnelWorkerLog(String projectCode, Long processInstanceId) {
        return "";
    }

    @Override
    public DsTaskSaveRespDTO batchCopy(String s, String s1) {
        return null;
    }

    @Override
    public Long getProjectIdByProjectCode(String s) {
        return null;
    }

    @Override
    public AttProjectRespDTO getProjectByProjectCode(String projectCode) {
        return null;
    }

    @Override
    public boolean hasCurrentUserProjectAccess(Long projectId) {
        return false;
    }

    @Override
    public PageResult<AttProjectRespDTO> getAttProjectPage(AttProjectReqDTO attProjectReqDTO) {
        return null;
    }

    @Override
    public List<DpDataElemRuleRelRespDTO> listByDataElemIdList(Collection<Long> collection, String s) {
        return null;
    }

    @Override
    public DpModelRespDTO getDpModelByIdApi(Long aLong) {
        return null;
    }

    @Override
    public List<DpModelColumnRespDTO> getDpModelColumnListByModelIdApi(Long aLong) {
        return null;
    }

    @Override
    public List<DpDataElemRespDTO> getDpDataElemListByIdsApi(Set<Long> set) {
        return null;
    }

    @Override
    public Set<Long> getDpDataElemListByAssetIdApi(Long aLong) {
        return null;
    }

    @Override
    public List<DpDataElemAssetRelRespDTO> getDpDataElemListByColumnIdInApi(Collection<Long> collection) {
        return null;
    }

    @Override
    public Set<Long> getDpDataElemListByAssetIdAndColumnId(Long aLong, Long aLong1) {
        return null;
    }

    @Override
    public boolean insertElementAssetRelation(List<DpDataElemAssetRelReqDTO> list) {
        return false;
    }

    @Override
    public Long getCountByCatCode(String s) {
        return null;
    }

    @Override
    public boolean updateElementAssetRelation(DpDataElemAssetRelReqDTO dpDataElemAssetRelReqDTO) {
        return false;
    }

    @Override
    public List<DpDataElemRespDTO> getDpDataElemListByAssetId(Long aLong, Set<Long> set) {
        return null;
    }

    @Override
    public List<DpModelColumnRespDTO> getModelIdColumnList(Long aLong) {
        return null;
    }

    @Override
    public int updateCatCode(String s, String s1) {
        return 0;
    }

    @Override
    public boolean hasTasksInProject(Long projectId) {
        return false;
    }

    @Override
    public int checkTaskIdInDatasource(List<Long> list, List<Long> list1) {
        return 0;
    }

    @Override
    public int checkTaskIdInAsset(List<Long> list) {
        return 0;
    }

    @Override
    public PageResult<DppEtlTaskRespDTO> getDppEtlTaskPage(DppEtlTaskReqDTO pageReqVO) {
        return null;
    }

    @Override
    public PageResult<DppEtlNodeInstanceRespDTO> getDppEtlNodeInstancePage(DppEtlNodeInstanceReqDTO pageReqVO) {
        return null;
    }

    @Override
    public List<Map<String, Object>> getTaskCategoryStatistics() {
        return Collections.emptyList();
    }

    @Override
    public List<Map<String, Object>> statisticsByType() {
        return Collections.emptyList();
    }

    @Override
    public Long getCountByCatCode(String s, List<String> list) {
        return null;
    }

    @Override
    public Map<String, Long> getCountByCatCodes(List<String> catCodeList, List<String> listType) {
        return Collections.emptyMap();
    }

    @Override
    public long getCountByCatId(Long aLong, List<String> list) {
        return 0;
    }

    @Override
    public int updateCatCode(String oldCatCode, String newCatCode, List<String> listType) {
        return 0;
    }

    @Override
    public List<AttTagAssetRelRespDTO> getApiList(AttTagAssetRelReqDTO attTagAssetRelReqDTO) {
        return null;
    }

    @Override
    public void deleteRelByUpdateTag(Long aLong) {

    }

    @Override
    public List<DppEtlTaskInstanceRespDTO> getLastTaskInstance(List<Long> list) {
        return null;
    }

    @Override
    public List<AttTagRespDTO> getApiList() {
        return null;
    }

    @Override
    public List<AttSourceSystemRespDTO> getValidSourceSystems() {
        return List.of();
    }
}
