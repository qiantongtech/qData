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

package tech.qiantong.qdata.module.dm.service.recentActivity;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivityPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivitySaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.recentActivity.DmRecentActivityDO;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;

public interface IDmRecentActivityService {
    /**
     * 本模块业务变更后记录最近动态，沿用调用方事务。
     * 操作人取当前登录用户并拼入动态描述，记录时间由服务生成；保存失败抛出异常。
     *
     * @param reqVO 最近动态信息，bizId、bizType、operationType、description必填；description不包含操作人前缀
     * @return 新增最近动态记录的主键ID
     */
    Long recordActivity(@Valid @NotNull DmRecentActivitySaveReqVO reqVO);

    /**
     * 分页查询最近动态。
     *
     * @param reqVO 分页参数及业务ID、业务类型、操作类型等查询条件
     * @return 最近动态列表及总记录数
     */
    PageResult<DmRecentActivityDO> getDmRecentActivityPage(DmRecentActivityPageReqVO reqVO);

    /**
     * 查询最新的有效最近动态，按创建时间和ID倒序，逻辑删除记录自动排除。
     *
     * @param limit 返回条数，范围1至100
     * @return 最近动态列表，数量最多为limit
     */
    List<DmRecentActivityDO> getLatestDmRecentActivity(@Min(1) @Max(100) int limit);

    /**
     * 根据ID查询最近动态详情。
     *
     * @param id 最近动态记录ID
     * @return 最近动态记录，不存在或已删除时返回null
     */
    DmRecentActivityDO getDmRecentActivityById(Long id);

    /**
     * 新增最近动态。
     *
     * @param reqVO 最近动态创建信息
     * @return 新增最近动态记录的主键ID
     */
    Long createDmRecentActivity(DmRecentActivitySaveReqVO reqVO);

    /**
     * 修改最近动态。
     *
     * @param reqVO 最近动态修改信息，必须包含记录ID
     * @return 更新的记录数
     */
    int updateDmRecentActivity(DmRecentActivitySaveReqVO reqVO);

    /**
     * 批量逻辑删除最近动态。
     *
     * @param ids 待删除的最近动态记录ID集合
     * @return 删除的记录数
     */
    int removeDmRecentActivity(Collection<Long> ids);
}
