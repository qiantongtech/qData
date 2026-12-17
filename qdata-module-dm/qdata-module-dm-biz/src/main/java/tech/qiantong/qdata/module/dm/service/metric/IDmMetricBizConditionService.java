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
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 指标-业务限定Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmMetricBizConditionService extends IService<DmMetricBizConditionDO> {

    /**
     * 校验计算逻辑使用的字段是否属于来源逻辑表及表达式是否合法。
     *
     * @param modelId 来源逻辑表ID
     * @param computationalLogic 待校验的计算逻辑
     * @throws tech.qiantong.qdata.common.exception.ServiceException 模型无效或表达式不合法
     */
    void validateComputationalLogic(Long modelId, String computationalLogic);

    /**
     * 获得指标-业务限定分页列表
     *
     * @param pageReqVO 分页请求
     * @return 指标-业务限定分页列表
     */
    PageResult<DmMetricBizConditionRespVO> getDmMetricBizConditionPage(DmMetricBizConditionPageReqVO pageReqVO);

    /**
     * 创建指标-业务限定
     *
     * @param createReqVO 指标-业务限定信息
     * @return 指标-业务限定编号
     */
    Long createDmMetricBizCondition(DmMetricBizConditionSaveReqVO createReqVO);

    /**
     * 校验业务实体在指定数据时效下是否已有来源逻辑表。
     *
     * @param entityId 业务实体ID
     * @param dataTimeliness 数据时效字典编码
     * @return 是否存在、来源模型ID、表名及提示信息
     */
    Map<String, Object> checkModelByEntityAndTimeliness(Long entityId, String dataTimeliness);

    /**
     * 更新基本信息，有变化时在同一事务中生成新版本。
     * 更新指标-业务限定
     *
     * @param updateReqVO 指标-业务限定信息，ID必填，可携带版本号检查并发冲突
     * @return 更新的记录数
     */
    int updateDmMetricBizCondition(DmMetricBizConditionSaveReqVO updateReqVO);

    /**
     * 启用或禁用指标-业务限定。
     *
     * @param id 业务限定编号
     * @param validFlag 是否启用
     * @return 是否更新成功
     */
    Boolean updateStatus(Long id, Boolean validFlag);

    /**
     * 校验限定语义是否允许变更。调用方应先在当前事务锁定业务限定，再修改其子配置。
     *
     * @param id 业务限定ID
     * @throws tech.qiantong.qdata.common.exception.ServiceException 已被派生指标或其他业务限定引用
     */
    void validateDefinitionMutable(Long id);


    /**
     * 删除指标-业务限定
     *
     * @param idList 指标-业务限定编号集合
     * @return 逻辑删除的记录数
     */
    int removeDmMetricBizCondition(Collection<Long> idList);

    /**
     * 校验批量删除范围，已启用或被其他指标配置引用的业务限定不可删除。
     *
     * @param idList 待删除的业务限定ID集合
     * @return 可删除数量、不可删除数量及可删除ID列表
     */
    Map<String, Object> checkBatchDelete(Collection<Long> idList);

    /**
     * 获得指标-业务限定详情
     *
     * @param id 指标-业务限定编号
     * @return 指标-业务限定
     */
    DmMetricBizConditionRespVO getDmMetricBizConditionById(Long id);

    /**
     * 获得全部指标-业务限定列表
     *
     * @return 指标-业务限定列表
     */
    List<DmMetricBizConditionDO> getDmMetricBizConditionList();

    /**
     * 获得全部指标-业务限定 Map
     *
     * @return 指标-业务限定 Map
     */
    Map<Long, DmMetricBizConditionDO> getDmMetricBizConditionMap();

    /** 获得业务板块-主题域-来源逻辑表树。 */
    List<TreeData> getBizConditionTree();


    /**
     * 导入指标-业务限定数据
     *
     * @param importExcelList 指标-业务限定数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmMetricBizCondition(List<DmMetricBizConditionRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
