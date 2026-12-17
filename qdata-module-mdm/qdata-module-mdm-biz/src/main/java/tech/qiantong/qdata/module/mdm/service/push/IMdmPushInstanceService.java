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
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceSaveReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstancePageReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushInstanceDO;

/**
 * 主数据推送-实例Service接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface IMdmPushInstanceService extends IService<MdmPushInstanceDO> {

    /**
     * 获得主数据推送-实例分页列表
     *
     * @param pageReqVO 分页请求
     * @return 主数据推送-实例分页列表
     */
    PageResult<MdmPushInstanceDO> getMdmPushInstancePage(MdmPushInstancePageReqVO pageReqVO);

    /**
     * 创建主数据推送-实例
     *
     * @param createReqVO 主数据推送-实例信息
     * @return 主数据推送-实例编号
     */
    Long createMdmPushInstance(MdmPushInstanceSaveReqVO createReqVO);

    /**
     * 更新主数据推送-实例
     *
     * @param updateReqVO 主数据推送-实例信息
     */
    int updateMdmPushInstance(MdmPushInstanceSaveReqVO updateReqVO);

    /**
     * 删除主数据推送-实例
     *
     * @param idList 主数据推送-实例编号
     */
    int removeMdmPushInstance(Collection<Long> idList);

    /**
     * 获得主数据推送-实例详情
     *
     * @param id 主数据推送-实例编号
     * @return 主数据推送-实例
     */
    MdmPushInstanceDO getMdmPushInstanceById(Long id);

    /**
     * 获得全部主数据推送-实例列表
     *
     * @return 主数据推送-实例列表
     */
    List<MdmPushInstanceDO> getMdmPushInstanceList();

    /**
     * 获得全部主数据推送-实例 Map
     *
     * @return 主数据推送-实例 Map
     */
    Map<Long, MdmPushInstanceDO> getMdmPushInstanceMap();


    /**
     * 导入主数据推送-实例数据
     *
     * @param importExcelList 主数据推送-实例数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importMdmPushInstance(List<MdmPushInstanceRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 创建主数据推送-实例
     *
     * @param mdmPush
     * @param triggerType
     * @param totalCount
     * @return 主数据推送-实例编号
     */
    Long createMdmPushInstance(MdmPushDO mdmPush, String triggerType, Long totalCount);


    /**
     * 更新实例状态为成功
     *
     * @param instanceId   实例id
     * @param successCount 成功数量
     * @param failCount    失败数量
     */
    void success(Long instanceId, Long successCount, Long failCount);

    /**
     * 更新实例状态为失败
     *
     * @param instanceId   实例id
     * @param successCount 成功数量
     * @param failCount    失败数量
     * @param failCause    失败原因
     * @param retryTimes   重试次数
     */
    void fail(Long instanceId, Long successCount, Long failCount, String failCause, Long retryTimes);
}
