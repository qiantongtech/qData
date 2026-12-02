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

package tech.qiantong.qdata.module.ai.service.chat.impl;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.domain.BaseEntity;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatConversationPageReqVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatConversationRespVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatConversationSaveReqVO;
import tech.qiantong.qdata.module.ai.dal.dataobject.chat.AiChatConversationDO;
import tech.qiantong.qdata.module.ai.dal.mapper.chat.AiChatConversationMapper;
import tech.qiantong.qdata.module.ai.service.chat.IAiChatConversationService;

/**
 * ai chat conversation service business layer processing
 *
 * @author FXB
 * @date 2026-04-01
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AiChatConversationServiceImpl extends ServiceImpl<AiChatConversationMapper, AiChatConversationDO> implements IAiChatConversationService {
    @Resource
    private AiChatConversationMapper aiChatConversationMapper;

    @Override
    public PageResult<AiChatConversationDO> getAiChatConversationPage(AiChatConversationPageReqVO pageReqVO) {
        return aiChatConversationMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createAiChatConversation(AiChatConversationSaveReqVO createReqVO) {
        AiChatConversationDO dictType = BeanUtils.toBean(createReqVO, AiChatConversationDO.class);
        aiChatConversationMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateAiChatConversation(AiChatConversationSaveReqVO updateReqVO) {
        // Related verification

        // Update ai chat conversation
        AiChatConversationDO updateObj = BeanUtils.toBean(updateReqVO, AiChatConversationDO.class);
        return aiChatConversationMapper.updateById(updateObj);
    }

    @Override
    public int removeAiChatConversation(Collection<Long> idList) {
        // Delete ai chat conversations in batches
        return aiChatConversationMapper.deleteBatchIds(idList);
    }

    @Override
    public AiChatConversationDO getAiChatConversationById(Long id) {
        return aiChatConversationMapper.selectById(id);
    }

    @Override
    public List<AiChatConversationDO> getAiChatConversationList() {
        return aiChatConversationMapper.selectList();
    }

    @Override
    public Map<Long, AiChatConversationDO> getAiChatConversationMap() {
        List<AiChatConversationDO> aiChatConversationList = aiChatConversationMapper.selectList();
        return aiChatConversationList.stream()
                .collect(Collectors.toMap(
                        AiChatConversationDO::getId,
                        aiChatConversationDO -> aiChatConversationDO,
                        // Keep existing values
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public List<AiChatConversationDO> getChatConversationListByUserId(Long userId) {
        return baseMapper.selectList(Wrappers.lambdaQuery(AiChatConversationDO.class)
                .eq(AiChatConversationDO::getUserId, userId)
                .orderByDesc(BaseEntity::getCreateTime));
    }
}
