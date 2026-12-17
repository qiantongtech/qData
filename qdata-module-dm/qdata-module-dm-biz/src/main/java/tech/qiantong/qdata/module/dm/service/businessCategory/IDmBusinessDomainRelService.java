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

package tech.qiantong.qdata.module.dm.service.businessCategory;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessDomainRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessDomainRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessDomainRelSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.businessCategory.DmBusinessDomainRelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 业务分类数据域关联关系Service接口
 *
 * @author qdata
 * @date 2026-04-12
 */
public interface IDmBusinessDomainRelService extends IService<DmBusinessDomainRelDO> {

    /**
     * 获得业务分类数据域关联关系分页列表
     *
     * @param pageReqVO 分页请求
     * @return 业务分类数据域关联关系分页列表
     */
    PageResult<DmBusinessDomainRelDO> getDmBusinessDomainRelPage(DmBusinessDomainRelPageReqVO pageReqVO);

    /**
     * 创建业务分类数据域关联关系
     *
     * @param createReqVO 业务分类数据域关联关系信息
     * @return 业务分类数据域关联关系编号
     */
    Long createDmBusinessDomainRel(DmBusinessDomainRelSaveReqVO createReqVO);

    /**
     * 更新业务分类数据域关联关系
     *
     * @param updateReqVO 业务分类数据域关联关系信息
     */
    int updateDmBusinessDomainRel(DmBusinessDomainRelSaveReqVO updateReqVO);

    /**
     * 删除业务分类数据域关联关系
     *
     * @param idList 业务分类数据域关联关系编号
     */
    int removeDmBusinessDomainRel(Collection<Long> idList);

    /**
     * 获得业务分类数据域关联关系详情
     *
     * @param id 业务分类数据域关联关系编号
     * @return 业务分类数据域关联关系
     */
    DmBusinessDomainRelDO getDmBusinessDomainRelById(Long id);

    /**
     * 获得全部业务分类数据域关联关系列表
     *
     * @return 业务分类数据域关联关系列表
     */
    List<DmBusinessDomainRelDO> getDmBusinessDomainRelList();

    /**
     * 获得全部业务分类数据域关联关系 Map
     *
     * @return 业务分类数据域关联关系 Map
     */
    Map<Long, DmBusinessDomainRelDO> getDmBusinessDomainRelMap();


    /**
     * 导入业务分类数据域关联关系数据
     *
     * @param importExcelList 业务分类数据域关联关系数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmBusinessDomainRel(List<DmBusinessDomainRelRespVO> importExcelList, boolean isUpdateSupport, String operName);

    Integer removeDmBusinessDomainRelByDomainId(Long domainId, Long businessCategoryId);
}
