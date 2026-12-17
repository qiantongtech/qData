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
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessCategoryPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessCategoryRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessCategorySaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.businessCategory.DmBusinessCategoryDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 业务分类Service接口
 *
 * @author qdata
 * @date 2026-04-08
 */
public interface IDmBusinessCategoryService extends IService<DmBusinessCategoryDO> {

    /**
     * 获得业务分类分页列表
     *
     * @param pageReqVO 分页请求
     * @return 业务分类分页列表
     */
    PageResult<DmBusinessCategoryDO> getDmBusinessCategoryPage(DmBusinessCategoryPageReqVO pageReqVO);

    /**
     * 创建业务分类
     *
     * @param createReqVO 业务分类信息
     * @return 业务分类编号
     */
    Long createDmBusinessCategory(DmBusinessCategorySaveReqVO createReqVO);

    /**
     * 更新业务分类
     *
     * @param updateReqVO 业务分类信息
     */
    int updateDmBusinessCategory(DmBusinessCategorySaveReqVO updateReqVO);

    /**
     * 删除业务分类
     *
     * @param idList 业务分类编号
     */
    int removeDmBusinessCategory(Collection<Long> idList);

    /**
     * 获得业务分类详情
     *
     * @param id 业务分类编号
     * @return 业务分类
     */
    DmBusinessCategoryDO getDmBusinessCategoryById(Long id);

    /**
     * 获得全部业务分类列表
     *
     * @return 业务分类列表
     */
    List<DmBusinessCategoryDO> getDmBusinessCategoryList(DmBusinessCategoryPageReqVO dmBusinessCategory);

    /**
     * 获得全部业务分类 Map
     *
     * @return 业务分类 Map
     */
    Map<Long, DmBusinessCategoryDO> getDmBusinessCategoryMap();


    /**
     * 导入业务分类数据
     *
     * @param importExcelList 业务分类数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmBusinessCategory(List<DmBusinessCategoryRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 生成code
     *
     * @param parentId
     * @param parentCode
     * @return
     */
    String createCode(Long parentId, String parentCode);

    /**
     * 更改指定pid下的所有code
     *
     * @param pid
     */
    void changeCodeByPid(Long pid, String parentCode);
}
