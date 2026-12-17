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

package tech.qiantong.qdata.module.dm.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityFlowEventRelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 实体-流程事件关联关系Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmEntityFlowEventRelService extends IService<DmEntityFlowEventRelDO> {

    /**
     * 获得实体-流程事件关联关系分页列表
     *
     * @param pageReqVO 分页请求
     * @return 实体-流程事件关联关系分页列表
     */
    PageResult<DmEntityFlowEventRelDO> getDmEntityFlowEventRelPage(DmEntityFlowEventRelPageReqVO pageReqVO);

    /**
     * 创建实体-流程事件关联关系
     *
     * @param createReqVO 实体-流程事件关联关系信息
     * @return 实体-流程事件关联关系编号
     */
    Long createDmEntityFlowEventRel(DmEntityFlowEventRelSaveReqVO createReqVO);

    /**
     * 更新实体-流程事件关联关系
     *
     * @param updateReqVO 实体-流程事件关联关系信息
     */
    int updateDmEntityFlowEventRel(DmEntityFlowEventRelSaveReqVO updateReqVO);

    /**
     * 删除实体-流程事件关联关系
     *
     * @param idList 实体-流程事件关联关系编号
     */
    int removeDmEntityFlowEventRel(Collection<Long> idList);

    /**
     * 获得实体-流程事件关联关系详情
     *
     * @param id 实体-流程事件关联关系编号
     * @return 实体-流程事件关联关系
     */
    DmEntityFlowEventRelDO getDmEntityFlowEventRelById(Long id);

    /**
     * 获得全部实体-流程事件关联关系列表
     *
     * @return 实体-流程事件关联关系列表
     */
    List<DmEntityFlowEventRelDO> getDmEntityFlowEventRelList();

    /**
     * 获得全部实体-流程事件关联关系 Map
     *
     * @return 实体-流程事件关联关系 Map
     */
    Map<Long, DmEntityFlowEventRelDO> getDmEntityFlowEventRelMap();


    /**
     * 导入实体-流程事件关联关系数据
     *
     * @param importExcelList 实体-流程事件关联关系数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmEntityFlowEventRel(List<DmEntityFlowEventRelRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
