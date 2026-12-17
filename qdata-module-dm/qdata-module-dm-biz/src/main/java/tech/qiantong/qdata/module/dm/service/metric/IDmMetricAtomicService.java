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

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 指标-原子指标Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmMetricAtomicService extends IService<DmMetricAtomicDO> {

    /**
     * 获得指标-原子指标分页列表
     *
     * @param pageReqVO 分页请求
     * @return 指标-原子指标分页列表
     */
    PageResult<DmMetricAtomicRespVO> getDmMetricAtomicPage(DmMetricAtomicPageReqVO pageReqVO);

    /**
     * 创建指标-原子指标
     *
     * @param createReqVO 指标-原子指标信息
     * @return 指标-原子指标编号
     */
    Long createDmMetricAtomic(DmMetricAtomicSaveReqVO createReqVO);

    /**
     * 更新基本信息，有变化时在同一事务中生成新版本。
     * 更新指标-原子指标
     *
     * @param updateReqVO 指标-原子指标信息，ID必填，可携带版本号检查并发冲突
     * @return 更新的记录数
     */
    int updateDmMetricAtomic(DmMetricAtomicSaveReqVO updateReqVO);

    /**
     * 删除指标-原子指标
     *
     * @param idList 指标-原子指标编号集合
     * @return 逻辑删除的记录数
     */
    int removeDmMetricAtomic(Collection<Long> idList);

    /**
     * 获得指标-原子指标详情
     *
     * @param id 指标-原子指标编号
     * @return 指标-原子指标
     */
    DmMetricAtomicRespVO getDmMetricAtomicById(Long id);

    /**
     * 获得全部指标-原子指标列表
     *
     * @return 指标-原子指标列表
     */
    List<DmMetricAtomicDO> getDmMetricAtomicList();

    /**
     * 获得全部指标-原子指标 Map
     *
     * @return 指标-原子指标 Map
     */
    Map<Long, DmMetricAtomicDO> getDmMetricAtomicMap();

    /**
     * 左侧类目树
     *
     * @return 数据板块、主题域和指标的类目树
     */
    List<TreeData> getCatTree();
}
