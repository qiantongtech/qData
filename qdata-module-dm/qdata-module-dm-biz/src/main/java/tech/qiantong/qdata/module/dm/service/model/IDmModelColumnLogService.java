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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnLogDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 逻辑模型属性信息-日志Service接口
 *
 * @author FXB
 * @date 2026-10-12
 */
public interface IDmModelColumnLogService extends IService<DmModelColumnLogDO> {

    /**
     * 获得逻辑模型属性信息-日志分页列表
     *
     * @param pageReqVO 分页请求
     * @return 逻辑模型属性信息-日志分页列表
     */
    PageResult<DmModelColumnLogDO> getDmModelColumnLogPage(DmModelColumnLogPageReqVO pageReqVO);

    /**
     * 创建逻辑模型属性信息-日志
     *
     * @param createReqVO 逻辑模型属性信息-日志信息
     * @return 逻辑模型属性信息-日志编号
     */
    Long createDmModelColumnLog(DmModelColumnLogSaveReqVO createReqVO);

    /**
     * 更新逻辑模型属性信息-日志
     *
     * @param updateReqVO 逻辑模型属性信息-日志信息
     */
    int updateDmModelColumnLog(DmModelColumnLogSaveReqVO updateReqVO);

    /**
     * 删除逻辑模型属性信息-日志
     *
     * @param idList 逻辑模型属性信息-日志编号
     */
    int removeDmModelColumnLog(Collection<Long> idList);

    /**
     * 获得逻辑模型属性信息-日志详情
     *
     * @param id 逻辑模型属性信息-日志编号
     * @return 逻辑模型属性信息-日志
     */
    DmModelColumnLogDO getDmModelColumnLogById(Long id);

    /**
     * 获得全部逻辑模型属性信息-日志列表
     *
     * @return 逻辑模型属性信息-日志列表
     */
    List<DmModelColumnLogDO> getDmModelColumnLogList();

    /**
     * 获得全部逻辑模型属性信息-日志 Map
     *
     * @return 逻辑模型属性信息-日志 Map
     */
    Map<Long, DmModelColumnLogDO> getDmModelColumnLogMap();


    /**
     * 导入逻辑模型属性信息-日志数据
     *
     * @param importExcelList 逻辑模型属性信息-日志数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmModelColumnLog(List<DmModelColumnLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 获取当前最大的版本
     * @param columnId
     * @return
     */
    Long getMaxVersionByColumnId(Long columnId);
}
