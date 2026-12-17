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

package tech.qiantong.qdata.module.da.service.assetMartCat;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartCat.AttAssetMartCatDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * 数据集市类目Service接口
 *
 * @author qdata
 * @date 2026-05-15
 */
public interface IAttAssetMartCatService extends IService<AttAssetMartCatDO> {

    /**
     * 获得数据集市类目分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据集市类目分页列表
     */
    PageResult<AttAssetMartCatDO> getAttAssetMartCatPage(AttAssetMartCatPageReqVO pageReqVO);

    /**
     * 创建数据集市类目
     *
     * @param createReqVO 数据集市类目信息
     * @return 数据集市类目编号
     */
    Long createAttAssetMartCat(AttAssetMartCatSaveReqVO createReqVO);

    /**
     * 更新数据集市类目
     *
     * @param updateReqVO 数据集市类目信息
     */
    int updateAttAssetMartCat(AttAssetMartCatSaveReqVO updateReqVO);

    /**
     * 删除数据集市类目
     *
     * @param idList 数据集市类目编号
     */
    int removeAttAssetMartCat(Collection<Long> idList);

    /**
     * 获得数据集市类目详情
     *
     * @param id 数据集市类目编号
     * @return 数据集市类目
     */
    AttAssetMartCatDO getAttAssetMartCatById(Long id);

    /**
     * 获得全部数据集市类目列表
     *
     * @return 数据集市类目列表
     */
    List<AttAssetMartCatDO> getAttAssetMartCatList();

    /**
     * 获得全部数据集市类目 Map
     *
     * @return 数据集市类目 Map
     */
    Map<Long, AttAssetMartCatDO> getAttAssetMartCatMap();


    /**
     * 导入数据集市类目数据
     *
     * @param importExcelList 数据集市类目数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importAttAssetMartCat(List<AttAssetMartCatRespVO> importExcelList, boolean isUpdateSupport, String operName);

    List<AttAssetMartCatDO> getAttAssetMartCatList(AttAssetMartCatPageReqVO attAssetMartCat);

    Integer removeAttAssetMartCat(Long id);
}
