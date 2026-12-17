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

package tech.qiantong.qdata.module.dm.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogicModelRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogicModelRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogicModelRelSaveReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnLogicModelRelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 逻辑模型-属性信息维度逻辑模型关联关系Service接口
 *
 * @author FXB
 * @date 2026-10-12
 */
public interface IDmModelColumnLogicModelRelService extends IService<DmModelColumnLogicModelRelDO> {

    /**
     * 获得逻辑模型-属性信息维度逻辑模型关联关系分页列表
     *
     * @param pageReqVO 分页请求
     * @return 逻辑模型-属性信息维度逻辑模型关联关系分页列表
     */
    PageResult<DmModelColumnLogicModelRelDO> getDmModelColumnLogicModelRelPage(DmModelColumnLogicModelRelPageReqVO pageReqVO);

    /**
     * 创建逻辑模型-属性信息维度逻辑模型关联关系
     *
     * @param createReqVO 逻辑模型-属性信息维度逻辑模型关联关系信息
     * @return 逻辑模型-属性信息维度逻辑模型关联关系编号
     */
    Long createDmModelColumnLogicModelRel(DmModelColumnLogicModelRelSaveReqVO createReqVO);

    /**
     * 更新逻辑模型-属性信息维度逻辑模型关联关系
     *
     * @param updateReqVO 逻辑模型-属性信息维度逻辑模型关联关系信息
     */
    int updateDmModelColumnLogicModelRel(DmModelColumnLogicModelRelSaveReqVO updateReqVO);

    /**
     * 删除逻辑模型-属性信息维度逻辑模型关联关系
     *
     * @param idList 逻辑模型-属性信息维度逻辑模型关联关系编号
     */
    int removeDmModelColumnLogicModelRel(Collection<Long> idList);

    /**
     * 获得逻辑模型-属性信息维度逻辑模型关联关系详情
     *
     * @param id 逻辑模型-属性信息维度逻辑模型关联关系编号
     * @return 逻辑模型-属性信息维度逻辑模型关联关系
     */
    DmModelColumnLogicModelRelDO getDmModelColumnLogicModelRelById(Long id);

    /**
     * 获得全部逻辑模型-属性信息维度逻辑模型关联关系列表
     *
     * @return 逻辑模型-属性信息维度逻辑模型关联关系列表
     */
    List<DmModelColumnLogicModelRelDO> getDmModelColumnLogicModelRelList();

    /**
     * 获得全部逻辑模型-属性信息维度逻辑模型关联关系 Map
     *
     * @return 逻辑模型-属性信息维度逻辑模型关联关系 Map
     */
    Map<Long, DmModelColumnLogicModelRelDO> getDmModelColumnLogicModelRelMap();


    /**
     * 导入逻辑模型-属性信息维度逻辑模型关联关系数据
     *
     * @param importExcelList 逻辑模型-属性信息维度逻辑模型关联关系数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmModelColumnLogicModelRel(List<DmModelColumnLogicModelRelRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /** 整体表设计保存时同步关联；请求与已保存字段列表顺序一致，关联配置缺省保留、空列表清空。 */
    boolean syncDimensionRelations(Long modelId, List<DmModelColumnDO> columns, List<DmModelColumnSaveReqVO> requests, Long version);
    /** 批量装配字段关联维度，返回值按字段 ID 分组供列表和详情回显。 */
    Map<Long, List<DmModelColumnLogicModelRelRespVO>> loadDimensionRelations(Collection<Long> columnIds);
    /** 删除字段时清理对应的维度关联记录。 */
    void removeByColumnIds(Collection<Long> ids);
    /** 删除逻辑表时清理其字段的维度关联记录。 */
    void removeByModelIds(Collection<Long> ids);
}
