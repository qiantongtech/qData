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

package tech.qiantong.qdata.module.system.service.category;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategoryPageReqVO;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategoryRespVO;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategorySaveReqVO;
import tech.qiantong.qdata.module.system.dal.dataobject.category.SystemCategoryDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 系统分类Service接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface ISystemCategoryService extends IService<SystemCategoryDO> {

    /**
     * 获得系统分类分页列表
     *
     * @param pageReqVO 分页请求
     * @return 系统分类分页列表
     */
    PageResult<SystemCategoryDO> getSystemCategoryPage(SystemCategoryPageReqVO pageReqVO);

    /**
     * 创建系统分类
     *
     * @param createReqVO 系统分类信息
     * @return 系统分类编号
     */
    Long createSystemCategory(SystemCategorySaveReqVO createReqVO);

    /**
     * 更新系统分类
     *
     * @param updateReqVO 系统分类信息
     */
    int updateSystemCategory(SystemCategorySaveReqVO updateReqVO);

    /**
     * 删除系统分类
     *
     * @param idList 系统分类编号
     */
    int removeSystemCategory(Collection<Long> idList);

    /**
     * 获得系统分类详情
     *
     * @param id 系统分类编号
     * @return 系统分类
     */
    SystemCategoryDO getSystemCategoryById(Long id);

    /**
     * 获得全部系统分类列表
     *
     * @return 系统分类列表
     */
    List<SystemCategoryDO> getSystemCategoryList();

    /**
     * 获得全部系统分类 Map
     *
     * @return 系统分类 Map
     */
    Map<Long, SystemCategoryDO> getSystemCategoryMap();


    /**
     * 导入系统分类数据
     *
     * @param importExcelList 系统分类数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importSystemCategory(List<SystemCategoryRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 根据code查询分类字典树
     *
     * @param code
     * @return
     */
    List<TreeData> treeByCode(String code);
}
