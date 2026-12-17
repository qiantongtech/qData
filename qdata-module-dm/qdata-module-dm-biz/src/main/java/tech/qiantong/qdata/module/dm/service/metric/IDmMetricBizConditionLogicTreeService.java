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
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogicTreePageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogicTreeRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogicTreeSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogicTreeDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 指标-业务限定-计算逻辑-组合计算Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmMetricBizConditionLogicTreeService extends IService<DmMetricBizConditionLogicTreeDO> {

    /**
     * 获得指标-业务限定-计算逻辑-组合计算分页列表
     *
     * @param pageReqVO 分页请求
     * @return 指标-业务限定-计算逻辑-组合计算分页列表
     */
    PageResult<DmMetricBizConditionLogicTreeDO> getDmMetricBizConditionLogicTreePage(DmMetricBizConditionLogicTreePageReqVO pageReqVO);

    /**
     * 创建指标-业务限定-计算逻辑-组合计算
     *
     * @param createReqVO 指标-业务限定-计算逻辑-组合计算信息
     * @return 指标-业务限定-计算逻辑-组合计算编号
     */
    Long createDmMetricBizConditionLogicTree(DmMetricBizConditionLogicTreeSaveReqVO createReqVO);

    /**
     * 更新指标-业务限定-计算逻辑-组合计算
     *
     * @param updateReqVO 指标-业务限定-计算逻辑-组合计算信息
     */
    int updateDmMetricBizConditionLogicTree(DmMetricBizConditionLogicTreeSaveReqVO updateReqVO);

    /**
     * 删除指标-业务限定-计算逻辑-组合计算
     *
     * @param idList 指标-业务限定-计算逻辑-组合计算编号
     */
    int removeDmMetricBizConditionLogicTree(Collection<Long> idList);

    /**
     * 获得指标-业务限定-计算逻辑-组合计算详情
     *
     * @param id 指标-业务限定-计算逻辑-组合计算编号
     * @return 指标-业务限定-计算逻辑-组合计算
     */
    DmMetricBizConditionLogicTreeDO getDmMetricBizConditionLogicTreeById(Long id);

    /**
     * 获得全部指标-业务限定-计算逻辑-组合计算列表
     *
     * @return 指标-业务限定-计算逻辑-组合计算列表
     */
    List<DmMetricBizConditionLogicTreeDO> getDmMetricBizConditionLogicTreeList();

    /**
     * 获得全部指标-业务限定-计算逻辑-组合计算 Map
     *
     * @return 指标-业务限定-计算逻辑-组合计算 Map
     */
    Map<Long, DmMetricBizConditionLogicTreeDO> getDmMetricBizConditionLogicTreeMap();


    /**
     * 导入指标-业务限定-计算逻辑-组合计算数据
     *
     * @param importExcelList 指标-业务限定-计算逻辑-组合计算数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmMetricBizConditionLogicTree(List<DmMetricBizConditionLogicTreeRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
