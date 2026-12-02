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

package tech.qiantong.qdata.module.ai.service.model;

import java.util.List;
import java.util.Map;
import java.util.Collection;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.ai.controller.admin.model.vo.AiModelRespVO;
import tech.qiantong.qdata.module.ai.controller.admin.model.vo.AiModelSaveReqVO;
import tech.qiantong.qdata.module.ai.controller.admin.model.vo.AiModelPageReqVO;
import tech.qiantong.qdata.module.ai.dal.dataobject.model.AiModelDO;

/**
 * Model management service interface
 *
 * @author FXB
 * @date 2026-04-01
 */
public interface IAiModelService extends IService<AiModelDO> {

    /**
     * Get the model management paginated list
     *
     * @param pageReqVO paging request
     * @return model management paginated list
     */
    PageResult<AiModelDO> getAiModelPage(AiModelPageReqVO pageReqVO);

    /**
     * Create model management
     *
     * @param createReqVO model management information
     * @return model ID
     */
    Long createAiModel(AiModelSaveReqVO createReqVO);

    /**
     * Update model management
     *
     * @param updateReqVO model management information
     */
    int updateAiModel(AiModelSaveReqVO updateReqVO);

    /**
     * Delete model management
     *
     * @param idList model IDs
     */
    int removeAiModel(Collection<Long> idList);

    /**
     * Get model management details
     *
     * @param id model ID
     * @return model management
     */
    AiModelDO getAiModelById(Long id);

    /**
     * Get a list of all model management
     *
     * @return model management list
     */
    List<AiModelDO> getAiModelList();

    /**
     * Get all model management maps
     *
     * @return model management map
     */
    Map<Long, AiModelDO> getAiModelMap();
}
