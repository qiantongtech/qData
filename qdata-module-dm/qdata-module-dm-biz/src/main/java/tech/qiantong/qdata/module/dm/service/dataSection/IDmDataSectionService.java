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

package tech.qiantong.qdata.module.dm.service.dataSection;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.api.dataSection.dto.DmDataSectionRespDTO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 数据板块Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmDataSectionService extends IService<DmDataSectionDO> {

    /**
     * 获得数据板块分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据板块分页列表
     */
    PageResult<DmDataSectionDO> getDmDataSectionPage(DmDataSectionPageReqVO pageReqVO);

    /**
     * 创建数据板块
     *
     * @param createReqVO 数据板块信息
     * @return 数据板块编号
     */
    Long createDmDataSection(DmDataSectionSaveReqVO createReqVO);

    /**
     * 更新数据板块
     *
     * @param updateReqVO 数据板块信息
     */
    int updateDmDataSection(DmDataSectionSaveReqVO updateReqVO);

    int updateDmDataSectionStatus(DmDataSectionStatusReqVO statusReqVO);

    void fillStatistics(List<DmDataSectionRespVO> dataSections);

    /**
     * 删除数据板块
     *
     * @param idList 数据板块编号
     */
    int removeDmDataSection(Collection<Long> idList);

    /**
     * 校验批量删除数据板块。
     *
     * @param idList 数据板块编号
     * @return 可删除数量、不可删除数量及可删除编号
     */
    Map<String, Object> checkBatchDelete(Collection<Long> idList);

    /**
     * 获得数据板块详情
     *
     * @param id 数据板块编号
     * @return 数据板块
     */
    DmDataSectionDO getDmDataSectionById(Long id);

    DmDataSectionRespVO getDmDataSectionDetailById(Long id);

    List<DmDataSectionNamingRuleRespVO> getLayerNamingRules();

    /**
     * 获得全部数据板块列表
     *
     * @return 数据板块列表
     */
    List<DmDataSectionDO> getDmDataSectionList();

    /**
     * 获得全部数据板块 Map
     *
     * @return 数据板块 Map
     */
    Map<Long, DmDataSectionDO> getDmDataSectionMap();


    /**
     * 导入数据板块数据
     *
     * @param importExcelList 数据板块数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmDataSection(List<DmDataSectionRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 获取所有有效板块列表
     *
     * @return
     */
    List<DmDataSectionRespDTO> listValid();
}
