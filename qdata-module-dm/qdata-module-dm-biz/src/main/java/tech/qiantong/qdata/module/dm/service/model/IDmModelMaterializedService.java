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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelMaterializedDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 物化模型记录Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmModelMaterializedService extends IService<DmModelMaterializedDO> {

    /**
     * 获得物化模型记录分页列表
     *
     * @param pageReqVO 分页请求
     * @return 物化模型记录分页列表
     */
    PageResult<DmModelMaterializedDO> getDmModelMaterializedPage(DmModelMaterializedPageReqVO pageReqVO);

    /**
     * 创建物化模型记录
     *
     * @param createReqVO 物化模型记录信息
     * @return 物化模型记录编号
     */
    Long createDmModelMaterialized(DmModelMaterializedSaveReqVO createReqVO);

    /**
     * 更新物化模型记录
     *
     * @param updateReqVO 物化模型记录信息
     */
    int updateDmModelMaterialized(DmModelMaterializedSaveReqVO updateReqVO);

    /**
     * 删除物化模型记录
     *
     * @param idList 物化模型记录编号
     */
    int removeDmModelMaterialized(Collection<Long> idList);

    /**
     * 获得物化模型记录详情
     *
     * @param id 物化模型记录编号
     * @return 物化模型记录
     */
    DmModelMaterializedDO getDmModelMaterializedById(Long id);

    /**
     * 获得全部物化模型记录列表
     *
     * @return 物化模型记录列表
     */
    List<DmModelMaterializedDO> getDmModelMaterializedList();

    /**
     * 获得全部物化模型记录 Map
     *
     * @return 物化模型记录 Map
     */
    Map<Long, DmModelMaterializedDO> getDmModelMaterializedMap();


    /**
     * 导入物化模型记录数据
     *
     * @param importExcelList 物化模型记录数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importDmModelMaterialized(List<DmModelMaterializedRespVO> importExcelList, boolean isUpdateSupport, String operName);

    Long createMaterializedTable(DmMaterializedMethodReqVO dmModelMaterialized);

    DmBatchPublishRespVO batchPublish(DmMaterializedMethodReqVO request);

}
