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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelLogCompareRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelLogCompareVersionReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelLogPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelLogDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 逻辑模型-日志Service接口
 *
 * @author FXB
 * @date 2026-10-12
 */
public interface IDmModelLogService extends IService<DmModelLogDO> {

    /**
     * 逻辑数据修改及日志新增
     *
     * @param dmModel 当前模型信息
     * @param dmModelColumnList 已转换为标准类型的完整字段列表
     * @return 同步结果
     */
    Boolean createModelLog(DmModelDO dmModel, List<DmModelColumnDO> dmModelColumnList);

    /**
     * 逻辑数据创建及日志创建
     *
     * @param dmModel 当前模型信息
     * @param dmModelColumnList 已转换为标准类型的完整字段列表
     * @param updateType 变更类型;1:初次新增 2:手动修改；字典：dm_update_type
     * @return 同步结果
     */
    Boolean updateModelLog(DmModelDO dmModel, List<DmModelColumnDO> dmModelColumnList, String updateType);

    /**
     * 逻辑数据创建及日志创建
     *
     * @param dmModel 当前模型信息
     * @param dmModelColumnList 已转换为标准类型的完整字段列表
     * @param updateType 变更类型;1:初次新增 2:手动修改；字典：dm_update_type
     * @param changeColumn 是否更新字段
     * @return 同步结果
     */
    Boolean updateModelLog(DmModelDO dmModel, List<DmModelColumnDO> dmModelColumnList, String updateType,Boolean changeColumn);

    /**
     * 获得逻辑模型-日志分页列表
     *
     * @param pageReqVO 分页请求
     * @return 逻辑模型-日志分页列表
     */
    PageResult<DmModelLogDO> getDmModelLogPage(DmModelLogPageReqVO pageReqVO);

    /**
     * 删除逻辑模型-日志
     *
     * @param idList 逻辑模型-日志编号
     */
    int removeDmModelLog(Collection<Long> idList);

    /**
     * 获得逻辑模型-日志详情
     *
     * @param id 逻辑模型-日志编号
     * @return 逻辑模型-日志
     */
    DmModelLogDO getDmModelLogById(Long id);

    /**
     * 获得全部逻辑模型-日志列表
     *
     * @return 逻辑模型-日志列表
     */
    List<DmModelLogDO> getDmModelLogList();

    /**
     * 获得全部逻辑模型-日志 Map
     *
     * @return 逻辑模型-日志 Map
     */
    Map<Long, DmModelLogDO> getDmModelLogMap();


    /**
     * 日志比对
     * @param dmModelLogCompareVersionReqVO
     * @return
     */
    DmModelLogCompareRespVO compareLog(DmModelLogCompareVersionReqVO dmModelLogCompareVersionReqVO);
}
