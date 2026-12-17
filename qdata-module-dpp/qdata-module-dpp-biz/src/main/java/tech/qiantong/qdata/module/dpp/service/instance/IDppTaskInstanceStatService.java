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

package tech.qiantong.qdata.module.dpp.service.instance;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlTaskRespDTO;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatPageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatSaveReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.instance.DppTaskInstanceStatDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 任务实例统计Service接口
 *
 * @author qdata
 * @date 2026-08-24
 */
public interface IDppTaskInstanceStatService extends IService<DppTaskInstanceStatDO> {

    /**
     * 获得任务实例统计分页列表
     *
     * @param pageReqVO 分页请求
     * @return 任务实例统计分页列表
     */
    PageResult<DppTaskInstanceStatDO> getDppTaskInstanceStatPage(DppTaskInstanceStatPageReqVO pageReqVO);

    /**
     * 创建任务实例统计
     *
     * @param createReqVO 任务实例统计信息
     * @return 任务实例统计编号
     */
    Long createDppTaskInstanceStat(DppTaskInstanceStatSaveReqVO createReqVO);

    /**
     * 更新任务实例统计
     *
     * @param updateReqVO 任务实例统计信息
     */
    int updateDppTaskInstanceStat(DppTaskInstanceStatSaveReqVO updateReqVO);

    /**
     * 删除任务实例统计
     *
     * @param idList 任务实例统计编号
     */
    int removeDppTaskInstanceStat(Collection<Long> idList);

    /**
     * 获得任务实例统计详情
     *
     * @param id 任务实例统计编号
     * @return 任务实例统计
     */
    DppTaskInstanceStatDO getDppTaskInstanceStatById(Long id);

    /**
     * 获得全部任务实例统计列表
     *
     * @return 任务实例统计列表
     */
    List<DppTaskInstanceStatDO> getDppTaskInstanceStatList();

    /**
     * 获得全部任务实例统计 Map
     *
     * @return 任务实例统计 Map
     */
    Map<Long, DppTaskInstanceStatDO> getDppTaskInstanceStatMap();


    /**
     * 导入任务实例统计数据
     *
     * @param importExcelList 任务实例统计数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDppTaskInstanceStat(List<DppTaskInstanceStatRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 暂存一次手动执行的发起人，供异步产生的流程实例消费。
     */
    void cacheManualExecutor(String taskCode, Long executorId, String executorName);

    /**
     * 清除未成功触发的手动执行上下文。
     */
    void clearManualExecutor(String taskCode);

    /**
     * 创建或更新数据集成、实时任务、数据开发、作业、整库同步任务的实例统计记录。
     */
    void syncTaskInstanceStat(DppEtlTaskInstanceDO taskInstance,
                              DppEtlTaskRespDTO task,
                              ProcessInstance processInstance);

    /**
     * 从执行日志中提取并更新抽取量、写入量。
     */
    void updateTaskInstanceMetrics(Long taskInstanceId, String logContent);

}
