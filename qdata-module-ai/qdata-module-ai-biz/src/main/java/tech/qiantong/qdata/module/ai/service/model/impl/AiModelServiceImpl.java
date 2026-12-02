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

package tech.qiantong.qdata.module.ai.service.model.impl;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.ai.controller.admin.model.vo.AiModelPageReqVO;
import tech.qiantong.qdata.module.ai.controller.admin.model.vo.AiModelRespVO;
import tech.qiantong.qdata.module.ai.controller.admin.model.vo.AiModelSaveReqVO;
import tech.qiantong.qdata.module.ai.dal.dataobject.model.AiModelDO;
import tech.qiantong.qdata.module.ai.dal.mapper.model.AiModelMapper;
import tech.qiantong.qdata.module.ai.service.model.IAiModelService;

/**
 * Model management service implementation
 *
 * @author FXB
 * @date 2026-04-01
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AiModelServiceImpl extends ServiceImpl<AiModelMapper, AiModelDO> implements IAiModelService {
    @Resource
    private AiModelMapper aiModelMapper;

    @Override
    public PageResult<AiModelDO> getAiModelPage(AiModelPageReqVO pageReqVO) {
        return aiModelMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createAiModel(AiModelSaveReqVO createReqVO) {
        AiModelDO dictType = BeanUtils.toBean(createReqVO, AiModelDO.class);
        aiModelMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateAiModel(AiModelSaveReqVO updateReqVO) {
        // validation

        // Update model management
        AiModelDO updateObj = BeanUtils.toBean(updateReqVO, AiModelDO.class);
        return aiModelMapper.updateById(updateObj);
    }

    @Override
    public int removeAiModel(Collection<Long> idList) {
        // Batch delete model management
        return aiModelMapper.deleteBatchIds(idList);
    }

    @Override
    public AiModelDO getAiModelById(Long id) {
        return aiModelMapper.selectById(id);
    }

    @Override
    public List<AiModelDO> getAiModelList() {
        return aiModelMapper.selectList();
    }

    @Override
    public Map<Long, AiModelDO> getAiModelMap() {
        List<AiModelDO> aiModelList = aiModelMapper.selectList();
        return aiModelList.stream()
                .collect(Collectors.toMap(
                        AiModelDO::getId,
                        aiModelDO -> aiModelDO,
                        // Keep existing values
                        (existing, replacement) -> existing
                ));
    }
}
