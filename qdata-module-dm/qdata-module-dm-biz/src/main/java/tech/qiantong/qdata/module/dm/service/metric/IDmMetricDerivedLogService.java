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
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedLogDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 指标-派生指标-日志Service接口
 *
 * @author liuhaoyu
 * @date 2026-10-19
 */
public interface IDmMetricDerivedLogService extends IService<DmMetricDerivedLogDO> {

    /** 同一事务内创建派生指标、当前业务限定关系及首版日志，回填指标主键。 */
    Boolean createDerivedLog(DmMetricDerivedDO derived, List<Long> bizConditionIds);

    /** 普通查询后比较业务内容，有变化才递增版本并保存当前关系和完整版本日志。 */
    Boolean updateDerivedLog(DmMetricDerivedDO derived, List<Long> bizConditionIds, String updateType);

    /**
     * 获得指标-派生指标-日志分页列表
     *
     * @param pageReqVO 分页请求
     * @return 指标-派生指标-日志分页列表
     */
    PageResult<DmMetricDerivedLogRespVO> getDmMetricDerivedLogPage(DmMetricDerivedLogPageReqVO pageReqVO);

    /** 查询指定派生指标的全部版本选项，按版本倒序。 */
    List<DmMetricDerivedLogRespVO> getVersions(Long derivedId);

    /** 校验日志归属并组装该版本的基本信息、业务限定集合。 */
    DmMetricDerivedLogRespVO getDmMetricDerivedLogById(Long id, Long derivedId);

    /**
     * 创建指标-派生指标-日志
     *
     * @param createReqVO 指标-派生指标-日志信息
     * @return 指标-派生指标-日志编号
     */
    Long createDmMetricDerivedLog(DmMetricDerivedLogSaveReqVO createReqVO);

    /**
     * 更新指标-派生指标-日志
     *
     * @param updateReqVO 指标-派生指标-日志信息
     */
    int updateDmMetricDerivedLog(DmMetricDerivedLogSaveReqVO updateReqVO);

    /**
     * 删除指标-派生指标-日志
     *
     * @param idList 指标-派生指标-日志编号
     */
    int removeDmMetricDerivedLog(Collection<Long> idList);

    /**
     * 获得指标-派生指标-日志详情
     *
     * @param id 指标-派生指标-日志编号
     * @return 指标-派生指标-日志
     */
    DmMetricDerivedLogDO getDmMetricDerivedLogById(Long id);

    /**
     * 获得全部指标-派生指标-日志列表
     *
     * @return 指标-派生指标-日志列表
     */
    List<DmMetricDerivedLogDO> getDmMetricDerivedLogList();

    /**
     * 获得全部指标-派生指标-日志 Map
     *
     * @return 指标-派生指标-日志 Map
     */
    Map<Long, DmMetricDerivedLogDO> getDmMetricDerivedLogMap();


    /**
     * 导入指标-派生指标-日志数据
     *
     * @param importExcelList 指标-派生指标-日志数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmMetricDerivedLog(List<DmMetricDerivedLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
