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

package tech.qiantong.qdata.module.dm.service.dm;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerSpecificationDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 数仓分层-规范管理Service接口
 *
 * @author FXB
 * @date 2026-03-24
 */
public interface IDmDataLayerSpecificationService extends IService<DmDataLayerSpecificationDO> {

    /**
     * 获得数仓分层-规范管理分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数仓分层-规范管理分页列表
     */
    PageResult<DmDataLayerSpecificationDO> getDmDataLayerSpecificationPage(DmDataLayerSpecificationPageReqVO pageReqVO);

    /**
     * 创建数仓分层-规范管理
     *
     * @param createReqVO 数仓分层-规范管理信息
     * @return 数仓分层-规范管理编号
     */
    Long createDmDataLayerSpecification(DmDataLayerSpecificationSaveReqVO createReqVO);

    /**
     * 更新数仓分层-规范管理
     *
     * @param updateReqVO 数仓分层-规范管理信息
     */
    int updateDmDataLayerSpecification(DmDataLayerSpecificationSaveReqVO updateReqVO);

    /**
     * 删除数仓分层-规范管理
     *
     * @param idList 数仓分层-规范管理编号
     */
    int removeDmDataLayerSpecification(Collection<Long> idList);

    /**
     * 获得数仓分层-规范管理详情
     *
     * @param id 数仓分层-规范管理编号
     * @return 数仓分层-规范管理
     */
    DmDataLayerSpecificationDO getDmDataLayerSpecificationById(Long id);

    /**
     * 获得全部数仓分层-规范管理列表
     *
     * @return 数仓分层-规范管理列表
     */
    List<DmDataLayerSpecificationDO> getDmDataLayerSpecificationPage();

    /**
     * 获得全部数仓分层-规范管理 Map
     *
     * @return 数仓分层-规范管理 Map
     */
    Map<Long, DmDataLayerSpecificationDO> getDmDataLayerSpecificationMap();


    /**
     * 导入数仓分层-规范管理数据
     *
     * @param importExcelList 数仓分层-规范管理数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmDataLayerSpecification(List<DmDataLayerSpecificationRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
