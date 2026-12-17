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
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushTriggerTypeEnum;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushSaveReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushPageReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushColumnMappingDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;

/**
 * 主数据推送Service接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface IMdmPushService extends IService<MdmPushDO> {

    /**
     * 获得主数据推送分页列表
     *
     * @param pageReqVO 分页请求
     * @return 主数据推送分页列表
     */
    PageResult<MdmPushRespVO> getMdmPushPage(MdmPushPageReqVO pageReqVO);

    /**
     * 创建主数据推送
     *
     * @param createReqVO 主数据推送信息
     * @return 主数据推送编号
     */
    Long createMdmPush(MdmPushSaveReqVO createReqVO);

    /**
     * 更新主数据推送
     *
     * @param updateReqVO 主数据推送信息
     */
    int updateMdmPush(MdmPushSaveReqVO updateReqVO);

    /**
     * 删除主数据推送
     *
     * @param idList 主数据推送编号
     */
    int removeMdmPush(Collection<Long> idList);

    /**
     * 获得主数据推送详情
     *
     * @param id 主数据推送编号
     * @return 主数据推送
     */
    MdmPushDO getMdmPushById(Long id);

    /**
     * 获得全部主数据推送列表
     *
     * @return 主数据推送列表
     */
    List<MdmPushDO> getMdmPushList();

    /**
     * 获得全部主数据推送 Map
     *
     * @return 主数据推送 Map
     */
    Map<Long, MdmPushDO> getMdmPushMap();


    /**
     * 导入主数据推送数据
     *
     * @param importExcelList 主数据推送数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importMdmPush(List<MdmPushRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 根据模型id及推送模式获取推送数据列表
     *
     * @param modelId
     * @return
     */
    List<MdmPushDO> listByModelIdAndPushMode(Long modelId, String pushMode);

    /**
     * 手动推送
     *
     * @param id
     */
    void push(Long id, MdmPushTriggerTypeEnum triggerType);

    /**
     * 推送
     *
     * @param mdmPush
     * @param triggerType
     * @param dataList
     * @param columnMappingList
     */
    void push(MdmPushDO mdmPush, MdmPushTriggerTypeEnum triggerType, List<Map<String, Object>> dataList, List<MdmPushColumnMappingDO> columnMappingList);
}
