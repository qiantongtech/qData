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
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRulePageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRuleRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRuleSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionNamingRuleDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 数据板块-命名规则Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface IDmDataSectionNamingRuleService extends IService<DmDataSectionNamingRuleDO> {

    /**
     * 获得数据板块-命名规则分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据板块-命名规则分页列表
     */
    PageResult<DmDataSectionNamingRuleDO> getDmDataSectionNamingRulePage(DmDataSectionNamingRulePageReqVO pageReqVO);

    /**
     * 创建数据板块-命名规则
     *
     * @param createReqVO 数据板块-命名规则信息
     * @return 数据板块-命名规则编号
     */
    Long createDmDataSectionNamingRule(DmDataSectionNamingRuleSaveReqVO createReqVO);

    /**
     * 更新数据板块-命名规则
     *
     * @param updateReqVO 数据板块-命名规则信息
     */
    int updateDmDataSectionNamingRule(DmDataSectionNamingRuleSaveReqVO updateReqVO);

    /**
     * 删除数据板块-命名规则
     *
     * @param idList 数据板块-命名规则编号
     */
    int removeDmDataSectionNamingRule(Collection<Long> idList);

    /**
     * 获得数据板块-命名规则详情
     *
     * @param id 数据板块-命名规则编号
     * @return 数据板块-命名规则
     */
    DmDataSectionNamingRuleDO getDmDataSectionNamingRuleById(Long id);

    /**
     * 获得全部数据板块-命名规则列表
     *
     * @return 数据板块-命名规则列表
     */
    List<DmDataSectionNamingRuleDO> getDmDataSectionNamingRuleList();

    /**
     * 获得全部数据板块-命名规则 Map
     *
     * @return 数据板块-命名规则 Map
     */
    Map<Long, DmDataSectionNamingRuleDO> getDmDataSectionNamingRuleMap();


    /**
     * 导入数据板块-命名规则数据
     *
     * @param importExcelList 数据板块-命名规则数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmDataSectionNamingRule(List<DmDataSectionNamingRuleRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
