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

package tech.qiantong.qdata.module.dm.service.recentActivity;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityBizType;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityOperationType;
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivitySaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;

import javax.annotation.Resource;

/** 统一构造动态描述并调用本模块记录接口；始终加入业务事务，失败时一起回滚。 */
@Component
@Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
public class DmRecentActivityRecorder {
    private static final int MAX_DESCRIPTION_LENGTH = 512;

    @Resource
    private IDmRecentActivityService recentActivityService;

    /** 逻辑模型新增、修改、删除动态统一使用英文模型名称。 */
    public void recordModel(DmModelDO model, DmRecentActivityOperationType operation) {
        record(model.getId(), DmRecentActivityBizType.fromModelTableType(model.getTableType()),
                operation, model.getModelName());
    }

    /**
     * 记录发布成功的逻辑模型：业务类型为模型发布，描述中保留具体逻辑表类型及中文名称。
     *
     * @param model 发布成功的模型，使用modelComment作为中文名称
     */
    public void recordModelPublish(DmModelDO model) {
        DmRecentActivityBizType modelType = DmRecentActivityBizType.fromModelTableType(model.getTableType());
        record(model.getId(), DmRecentActivityBizType.MODEL_RELEASE, DmRecentActivityOperationType.PUBLISH,
                model.getModelComment(), modelType.getDescription());
    }

    /**
     * 记录成功的业务操作；业务类型及操作名称统一从代码枚举读取，操作人由记录服务补齐。
     *
     * @param bizId 业务记录ID
     * @param bizType 业务类型枚举
     * @param operation 操作类型枚举
     * @param name 业务名称，删除时使用删除前的名称
     */
    public void record(Long bizId, DmRecentActivityBizType bizType,
                       DmRecentActivityOperationType operation, String name) {
        record(bizId, bizType, operation, name, bizType.getDescription());
    }

    /** 发布记录的业务类型与描述中的具体逻辑表类型不同，显式传入展示名称。 */
    private void record(Long bizId, DmRecentActivityBizType bizType,
                        DmRecentActivityOperationType operation, String name, String bizLabel) {
        String operationLabel = operation.getDescription();
        String description = "【" + operationLabel + "】" + bizLabel + "：" + (StringUtils.isBlank(name) ? String.valueOf(bizId) : name);
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            int end = MAX_DESCRIPTION_LENGTH;
            if (Character.isHighSurrogate(description.charAt(end - 1))) {
                end--;
            }
            description = description.substring(0, end);
        }
        DmRecentActivitySaveReqVO request = new DmRecentActivitySaveReqVO();
        request.setBizId(bizId);
        request.setBizType(bizType.getCode());
        request.setOperationType(operation.getCode());
        request.setDescription(description);
        recentActivityService.recordActivity(request);
    }
}
