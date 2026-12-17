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
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 逻辑模型Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmModelService extends IService<DmModelDO> {
    /** 预览默认字段及关联维度，不落库、不包含主键。 */
    DmModelGenerateColumnsRespVO generateDefaultColumns(DmModelGenerateColumnsReqVO reqVO);

    /**
     * 获得逻辑模型分页列表
     *
     * @param pageReqVO 分页请求
     * @return 逻辑模型分页列表
     */
    PageResult<DmModelRespVO> getDmModelPage(DmModelPageReqVO pageReqVO);

    /** 发布模型分页列表，附带最近一次物化发布信息。 */
    PageResult<DmModelReleaseRespVO> getReleaseListPage(DmModelPageReqVO pageReqVO);

    /**
     * 创建逻辑模型
     *
     * @param createReqVO 逻辑模型信息
     * @return 逻辑模型编号
     */
    Long createDmModel(DmModelSaveReqVO createReqVO);

    /**
     * 在同一事务中创建逻辑模型及字段。
     *
     * @param reqVO 模型及字段
     * @return 逻辑模型编号
     */
    Long createDmModelWithColumns(DmModelSaveWithColumnsReqVO reqVO);

    /**
     * 更新逻辑模型
     *
     * @param updateReqVO 逻辑模型信息
     */
    int updateDmModel(DmModelSaveReqVO updateReqVO);

    /**
     * 删除逻辑模型
     *
     * @param idList 逻辑模型编号
     */
    int removeDmModel(Collection<Long> idList);

    /** 校验批量删除范围，已启用模型不可删除。 */
    Map<String, Object> checkBatchDelete(Collection<Long> idList);

    /**
     * 获得逻辑模型详情
     *
     * @param id 逻辑模型编号
     * @return 逻辑模型
     */
    DmModelRespVO getDmModelById(Long id);

    /**
     * 获得全部逻辑模型列表
     *
     * @return 逻辑模型列表
     */
    List<DmModelDO> getDmModelList();

    /**
     * 获得全部逻辑模型 Map
     *
     * @return 逻辑模型 Map
     */
    Map<Long, DmModelDO> getDmModelMap();

    /**
     * 更改状态
     *
     * @param id
     * @param status
     * @return
     */
    Boolean updateStatus(Long id, String status);

    /**
     * 解除逻辑模型与数据标准的关联（将 DOCUMENT_ID 置空）。
     *
     * @param id         逻辑模型ID
     * @param documentId 当前数据标准ID，用于防御性校验，确保只解除当前标准的关联
     * @param updatorId  更新人ID
     * @param updateBy   更新人名称
     * @param updateTime 更新时间
     * @return 是否成功
     */
    Boolean unbindDocument(Long id, Long documentId, Long updatorId, String updateBy, Date updateTime);

    /**
     * 获取汇总层左侧类目树
     * @return
     */
    List<TreeData> getDwsCatTree();

    /**
     * 获取维度层左侧类目树
     * @return 类目树
     */
    List<TreeData> getDimCatTree();

    /**
     * 获取事实层左侧类目树
     * @return 类目树
     */
    List<TreeData> getDwdCatTree();

    /** 获取按数据板块和数仓分层组织的模型目录树。 */
    List<TreeData> getTree();

    Long saveDws(@Valid DmModelDwsSaveReqVO reqVO);

    DmModelDwsMatchRespVO matchDws(DmModelDwsMatchReqVO reqVO);

    /**
     * 判断业务实体在指定分层、指定数据时效下是否已创建逻辑模型。
     *
     * @param tableType      表类型；DIM、DWD、DWS
     * @param entityId       业务实体ID
     * @param dataTimeliness 数据时效；1：天 2：小时 3：分钟
     * @param id             当前编辑的逻辑模型ID，可空；编辑场景下排除自身
     * @return true：已建模；false：未建模
     */
    Boolean hasCreatedModel(String tableType, Long entityId, String dataTimeliness, Long id);
}
