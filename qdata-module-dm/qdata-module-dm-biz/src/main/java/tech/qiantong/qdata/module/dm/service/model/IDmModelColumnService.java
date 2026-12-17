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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 逻辑模型属性信息Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmModelColumnService extends IService<DmModelColumnDO> {

    /**
     * 获得逻辑模型属性信息分页列表
     *
     * @param pageReqVO 分页请求
     * @return 逻辑模型属性信息分页列表
     */
    PageResult<DmModelColumnRespVO> getDmModelColumnPage(DmModelColumnPageReqVO pageReqVO);

    /**
     * 创建逻辑模型属性信息
     *
     * @param createReqVO 逻辑模型属性信息信息
     * @return 逻辑模型属性信息编号
     */
    Long createDmModelColumn(DmModelColumnSaveReqVO createReqVO);

    /**
     * 更新逻辑模型属性信息
     *
     * @param updateReqVO 逻辑模型属性信息信息
     */
    int updateDmModelColumn(DmModelColumnSaveReqVO updateReqVO);

    /**
     * 删除逻辑模型属性信息
     *
     * @param idList 逻辑模型属性信息编号
     */
    int removeDmModelColumn(Collection<Long> idList);

    /**
     * 获得逻辑模型属性信息详情
     *
     * @param id 逻辑模型属性信息编号
     * @return 逻辑模型属性信息
     */
    DmModelColumnDO getDmModelColumnById(Long id);

    /**
     * 获得全部逻辑模型属性信息列表
     *
     * @return 逻辑模型属性信息列表
     */
    List<DmModelColumnDO> getDmModelColumnList();

    /**
     * 根据请求参数获取字段列表
     * @param createReqVO
     * @return
     */
    List<DmModelColumnDO> getDmModelColumnList(DmModelColumnSaveReqVO createReqVO);

    /**
     * 获得全部逻辑模型属性信息 Map
     *
     * @return 逻辑模型属性信息 Map
     */
    Map<Long, DmModelColumnDO> getDmModelColumnMap();


    /**
     * 导入逻辑模型属性信息数据
     *
     * @param importExcelList 逻辑模型属性信息数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmModelColumn(List<DmModelColumnRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 根据模型ids删除字段列表
     * @param idList
     */
    void removeByModelIds(Collection<Long> idList);
}
