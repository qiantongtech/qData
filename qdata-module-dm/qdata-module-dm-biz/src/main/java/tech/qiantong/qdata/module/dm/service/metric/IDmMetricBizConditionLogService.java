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

package tech.qiantong.qdata.module.dm.service.metric;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogRespVO;

import java.util.List;

/** 历史版本只读服务；版本由主数据变更事务自动生成。 */
public interface IDmMetricBizConditionLogService {
    /**
     * 分页查询指定业务限定的基本信息历史版本，按版本号倒序返回。
     *
     * @param reqVO 分页与筛选参数，bizConditionId必填
     * @return 版本记录列表及总记录数
     */
    PageResult<DmMetricBizConditionLogRespVO> getDmMetricBizConditionLogPage(DmMetricBizConditionLogPageReqVO reqVO);
    /**
     * 查询历史版本详情，并校验该记录属于指定业务限定。
     *
     * @param id 日志记录ID
     * @param bizConditionId 所属业务限定ID
     * @return 日志基本信息；记录不存在或归属不符时抛出异常
     */
    DmMetricBizConditionLogRespVO getDmMetricBizConditionLogById(Long id, Long bizConditionId);
    /**
     * 查询版本下拉选项，按版本号倒序返回。
     *
     * @param bizConditionId 所属业务限定ID，不能为空
     * @return 仅包含日志ID、所属业务ID和版本号的列表
     */
    List<DmMetricBizConditionLogRespVO> getVersions(Long bizConditionId);
}
