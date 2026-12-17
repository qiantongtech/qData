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

package tech.qiantong.qdata.module.da.service.assetMartApply;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplySaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartApply.DaAssetmartApplyDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * 数据集市资产-申请Service接口
 *
 * @author qdata
 * @date 2026-05-19
 */
public interface IDaAssetmartApplyService extends IService<DaAssetmartApplyDO> {

    /**
     * 获得数据集市资产-申请分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据集市资产-申请分页列表
     */
    PageResult<DaAssetmartApplyDO> getDaAssetmartApplyPage(DaAssetmartApplyPageReqVO pageReqVO);

    /**
     * 创建数据集市资产-申请
     *
     * @param createReqVO 数据集市资产-申请信息
     * @return 数据集市资产-申请编号
     */
    Long createDaAssetmartApply(DaAssetmartApplySaveReqVO createReqVO);

    /**
     * 更新数据集市资产-申请
     *
     * @param updateReqVO 数据集市资产-申请信息
     */
    int updateDaAssetmartApply(DaAssetmartApplySaveReqVO updateReqVO);

    /**
     * 删除数据集市资产-申请
     *
     * @param idList 数据集市资产-申请编号
     */
    int removeDaAssetmartApply(Collection<Long> idList);

    /**
     * 获得数据集市资产-申请详情
     *
     * @param id 数据集市资产-申请编号
     * @return 数据集市资产-申请
     */
    DaAssetmartApplyDO getDaAssetmartApplyById(Long id);

    /**
     * 获得全部数据集市资产-申请列表
     *
     * @return 数据集市资产-申请列表
     */
    List<DaAssetmartApplyDO> getDaAssetmartApplyList();

    /**
     * 获得全部数据集市资产-申请 Map
     *
     * @return 数据集市资产-申请 Map
     */
    Map<Long, DaAssetmartApplyDO> getDaAssetmartApplyMap();


    /**
     * 导入数据集市资产-申请数据
     *
     * @param importExcelList 数据集市资产-申请数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDaAssetmartApply(List<DaAssetmartApplyRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
