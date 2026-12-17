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

package tech.qiantong.qdata.module.mdm.service.push;

import java.util.List;
import java.util.Map;
import java.util.Collection;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingSaveReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingPageReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushColumnMappingDO;

/**
 * 主数据推送字段映射明细Service接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface IMdmPushColumnMappingService extends IService<MdmPushColumnMappingDO> {

    /**
     * 获得主数据推送字段映射明细分页列表
     *
     * @param pageReqVO 分页请求
     * @return 主数据推送字段映射明细分页列表
     */
    PageResult<MdmPushColumnMappingDO> getMdmPushColumnMappingPage(MdmPushColumnMappingPageReqVO pageReqVO);

    /**
     * 创建主数据推送字段映射明细
     *
     * @param createReqVO 主数据推送字段映射明细信息
     * @return 主数据推送字段映射明细编号
     */
    Long createMdmPushColumnMapping(MdmPushColumnMappingSaveReqVO createReqVO);

    /**
     * 更新主数据推送字段映射明细
     *
     * @param updateReqVO 主数据推送字段映射明细信息
     */
    int updateMdmPushColumnMapping(MdmPushColumnMappingSaveReqVO updateReqVO);

    /**
     * 删除主数据推送字段映射明细
     *
     * @param idList 主数据推送字段映射明细编号
     */
    int removeMdmPushColumnMapping(Collection<Long> idList);

    /**
     * 获得主数据推送字段映射明细详情
     *
     * @param id 主数据推送字段映射明细编号
     * @return 主数据推送字段映射明细
     */
    MdmPushColumnMappingDO getMdmPushColumnMappingById(Long id);

    /**
     * 获得全部主数据推送字段映射明细列表
     *
     * @return 主数据推送字段映射明细列表
     */
    List<MdmPushColumnMappingDO> getMdmPushColumnMappingList();

    /**
     * 获得全部主数据推送字段映射明细 Map
     *
     * @return 主数据推送字段映射明细 Map
     */
    Map<Long, MdmPushColumnMappingDO> getMdmPushColumnMappingMap();


    /**
     * 导入主数据推送字段映射明细数据
     *
     * @param importExcelList 主数据推送字段映射明细数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importMdmPushColumnMapping(List<MdmPushColumnMappingRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 根据推送id删除映射字段
     *
     * @param pushId
     */
    void removeByPushId(Long pushId);

    /**
     * 根据推送id获取映射字段
     *
     * @param pushId
     * @return
     */
    List<MdmPushColumnMappingDO> listByPushId(Long pushId);

}
