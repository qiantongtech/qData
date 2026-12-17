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
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 实体Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmEntityService extends IService<DmEntityDO> {

    /**
     * 获得数据板块、主题域及业务实体目录树和节点数量（包含所有未删除实体状态）。
     *
     * @return 目录树
     */
    List<TreeData> getCatTree();

    /**
     * 获得实体分页列表
     *
     * @param pageReqVO 分页请求
     * @return 实体分页列表
     */
    PageResult<DmEntityDO> getDmEntityPage(DmEntityPageReqVO pageReqVO);

    /** 获得带继承、包含关系的实体树，按根节点分页。 */
    PageResult<DmEntityRespVO> getDmEntityRelationTree(DmEntityPageReqVO pageReqVO);

    /**
     * 创建实体
     *
     * @param createReqVO 实体信息
     * @return 实体编号
     */
    Long createDmEntity(DmEntitySaveReqVO createReqVO);

    /**
     * 更新实体
     *
     * @param updateReqVO 实体信息
     */
    int updateDmEntity(DmEntitySaveReqVO updateReqVO);

    /**
     * 删除实体
     *
     * @param idList 实体编号
     */
    int removeDmEntity(Collection<Long> idList);

    /**
     * 获得实体详情
     *
     * @param id 实体编号
     * @return 实体
     */
    DmEntityDO getDmEntityById(Long id);

    /**
     * 获得实体详情（含主表继承实体及三张 REL 表关联配置）
     * <p>继承实体来自主表 PARENT_ENTITY_ID，其余多选关系来自对应关系表。</p>
     *
     * @param id 实体编号
     * @return 含关联配置的详情 VO
     */
    DmEntityRespVO getDmEntityDetail(Long id);

    /**
     * 获取关系选择约束；编辑时排除当前实体自己已维护的关系。
     *
     * @param entityId 当前实体ID，新增时为空
     */
    DmEntityRelationConstraintRespVO getRelationConstraints(Long entityId);

    /**
     * 获得全部实体列表
     *
     * @return 实体列表
     */
    List<DmEntityDO> getDmEntityList();

    /**
     * 获得全部实体 Map
     *
     * @return 实体 Map
     */
    Map<Long, DmEntityDO> getDmEntityMap();


    /**
     * 导入实体数据
     *
     * @param importExcelList 实体数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmEntity(List<DmEntityRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 根据模型id查询字段列表
     * @param modelId
     * @return
     */
    List<DmEntityColumnRespVO> listColumnByModelId(Long modelId);

    /**
     * 更新实体状态（上线/下线）
     * <p>参考 /dm/model/updateStatus/{id}/{status} 的接口风格</p>
     *
     * @param id     实体ID
     * @param status 状态值："1"=上线(true)，"0"=下线(false)
     * @return 是否更新成功
     */
    Boolean updateEntityStatus(Long id, String status);

    /**
     * 查询是否已建模的列表
     *
     * @param dmEntity
     * @return
     */
    List<DmEntityRespVO> hasCreatedModelList(DmEntityPageReqVO dmEntity);
}
