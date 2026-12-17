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

package tech.qiantong.qdata.module.dm.service.metric;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.*;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelDwsMatchRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 指标-派生指标Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmMetricDerivedService extends IService<DmMetricDerivedDO> {

    /** 按统计粒度和时效匹配直接逻辑表并扩展一层关联；失效状态不排除，已删除数据排除。 */
    DmMetricDerivedOptionsRespVO getOptionsByGrains(List<Long> statisticsEntityIds, String dataTimeliness);

    /** 查询当前指标粒度和时效对应的逻辑表及其一层关联表集合，去重后返回。 */
    List<DmModelRespVO> getUpstreamDependencies(Long id);

    /**
     * 获得指标-派生指标分页列表
     *
     * @param pageReqVO 分页请求
     * @return 指标-派生指标分页列表
     */
    PageResult<DmMetricDerivedRespVO> getDmMetricDerivedPage(DmMetricDerivedPageReqVO pageReqVO);

    /** 新增表单英文名校验，保存时仍会重新核对。 */
    boolean isEngNameAvailable(String engName);

    boolean isEngNameAvailable(String engName, Long excludeId);

    /** 启用或禁用派生指标。 */
    Boolean updateStatus(Long id, Boolean validFlag);

    /** 列表筛选使用的DWS汇总表选项。 */
    List<DmModelDwsMatchRespVO> getSummaryTableOptions();

    /** 派生指标左侧类目树，末级为DWS汇总逻辑表。 */
    List<TreeData> getCatTree();

    /**
     * 创建指标-派生指标
     *
     * @param createReqVO 指标-派生指标信息
     * @return 指标-派生指标编号
     */
    Long createDmMetricDerived(DmMetricDerivedSaveReqVO createReqVO);

    /**
     * 更新指标-派生指标
     *
     * @param updateReqVO 指标-派生指标信息
     */
    int updateDmMetricDerived(DmMetricDerivedSaveReqVO updateReqVO);

    /**
     * 删除指标-派生指标
     *
     * @param idList 指标-派生指标编号
     */
    int removeDmMetricDerived(Collection<Long> idList);

    /**
     * 获得指标-派生指标详情
     *
     * @param id 指标-派生指标编号
     * @return 指标-派生指标
     */
    DmMetricDerivedDO getDmMetricDerivedById(Long id);

    /**
     * 获得全部指标-派生指标列表
     *
     * @return 指标-派生指标列表
     */
    List<DmMetricDerivedDO> getDmMetricDerivedList();

    /**
     * 获得全部指标-派生指标 Map
     *
     * @return 指标-派生指标 Map
     */
    Map<Long, DmMetricDerivedDO> getDmMetricDerivedMap();


    /**
     * 导入指标-派生指标数据
     *
     * @param importExcelList 指标-派生指标数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmMetricDerived(List<DmMetricDerivedRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 根据逻辑模型id查询派生字段列表
     *
     * @return
     */
    List<DmMetricDerivedColumnRespVO> listColumnByModelId(Long modelId);
}
