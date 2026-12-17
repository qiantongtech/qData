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

package tech.qiantong.qdata.module.dpp.api.service.etl;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlNodeInstanceReqDTO;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlNodeInstanceRespDTO;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlTaskReqDTO;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlTaskRespDTO;

import java.util.List;
import java.util.Map;

public interface DppEtlTaskService {

    /** 判断项目是否存在未删除的研发任务或开发节点，不限制类型及发布状态。 */
    boolean hasTasksInProject(Long projectId);

    /**
     * Check if datasource primary key set is referenced
     * @param datasourceIdList Datasource ID list
     * @return Count
     */
    int checkTaskIdInDatasource(List<Long> datasourceIdList,List<Long> projectIdList);

    /**
     * Check if asset primary key set is referenced
     * @param assetIdList Asset primary key list
     * @return Count
     */
    int checkTaskIdInAsset(List<Long> assetIdList);

    /**
     * 获得数据集成任务分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据集成任务分页列表
     */
    PageResult<DppEtlTaskRespDTO> getDppEtlTaskPage(DppEtlTaskReqDTO pageReqVO);

    /**
     * 离线集成和数据开发任务实例
     */
    PageResult<DppEtlNodeInstanceRespDTO> getDppEtlNodeInstancePage(DppEtlNodeInstanceReqDTO pageReqVO);


    /**
     * 首页接口
     * @return
     */
    List<Map<String, Object>> getTaskCategoryStatistics();
    List<Map<String, Object>> statisticsByType();

    Long getCountByCatCode(String catCode,List<String> listType);

    /**
     * 批量统计末级类目下的任务数量，避免按类目逐个查询。
     */
    Map<String, Long> getCountByCatCodes(List<String> catCodeList, List<String> listType);
    long getCountByCatId(Long catId, List<String> taskTypes);

    /**
     * 将老的 CAT_CODE 批量更新成新的 CAT_CODE
     *
     * @param oldCatCode 旧分类编码
     * @param newCatCode 新分类编码
     * @return 受影响行数
     */
    int updateCatCode(String oldCatCode, String newCatCode, List<String> listType);
}
