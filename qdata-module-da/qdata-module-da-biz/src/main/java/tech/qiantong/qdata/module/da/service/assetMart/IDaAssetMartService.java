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

package tech.qiantong.qdata.module.da.service.assetMart;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetDownLoadFile;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMart.DaAssetMartDO;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 数据资产集市Service接口
 *
 * @author qdata
 * @date 2026-05-18
 */
public interface IDaAssetMartService extends IService<DaAssetMartDO> {

    /**
     * 获得数据资产集市分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据资产集市分页列表
     */
    PageResult<DaAssetMartDO> getDaAssetMartPage(DaAssetMartPageReqVO pageReqVO);

    /**
     * 创建数据资产集市
     *
     * @param createReqVO 数据资产集市信息
     * @return 数据资产集市编号
     */
    Long createDaAssetMart(DaAssetMartSaveReqVO createReqVO);

    /**
     * 更新数据资产集市
     *
     * @param updateReqVO 数据资产集市信息
     */
    int updateDaAssetMart(DaAssetMartSaveReqVO updateReqVO);

    /**
     * 删除数据资产集市
     *
     * @param idList 数据资产集市编号
     */
    int removeDaAssetMart(Collection<Long> idList);

    /**
     * 获得数据资产集市详情
     *
     * @param id 数据资产集市编号
     * @return 数据资产集市
     */
    DaAssetMartDO getDaAssetMartById(Long id);
    DaAssetMartDO getDaAssetMartById(Long id,Long userId,Long applyId);

    /**
     * 获得全部数据资产集市列表
     *
     * @return 数据资产集市列表
     */
    List<DaAssetMartDO> getDaAssetMartList();

    /**
     * 获得全部数据资产集市 Map
     *
     * @return 数据资产集市 Map
     */
    Map<Long, DaAssetMartDO> getDaAssetMartMap();


    /**
     * 导入数据资产集市数据
     *
     * @param importExcelList 数据资产集市数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDaAssetMart(List<DaAssetMartRespVO> importExcelList, boolean isUpdateSupport, String operName);

    void assetFileDownload(DaAssetDownLoadFile file, Long userId, HttpServletResponse response);

    JSONObject countByStatus(Long userId, DaAssetMartPageReqVO daAssetMart);

    Long getCountByCatCode(String catCode);

    Integer removeDaAssetMart(Long id);
}
