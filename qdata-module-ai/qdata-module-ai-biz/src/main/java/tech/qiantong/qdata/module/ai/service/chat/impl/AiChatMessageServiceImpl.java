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

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessagePageReqVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessageRespVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessageSaveReqVO;
import tech.qiantong.qdata.module.ai.dal.dataobject.chat.AiChatMessageDO;
import tech.qiantong.qdata.module.ai.dal.mapper.chat.AiChatMessageMapper;
import tech.qiantong.qdata.module.ai.service.chat.IAiChatMessageService;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * ai chat message Service business layer processing
 *
 * @author FXB
 * @date 2026-04-01
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AiChatMessageServiceImpl extends ServiceImpl<AiChatMessageMapper, AiChatMessageDO> implements IAiChatMessageService {
    @Resource
    private AiChatMessageMapper aiChatMessageMapper;

    @Override
    public PageResult<AiChatMessageDO> getAiChatMessagePage(AiChatMessagePageReqVO pageReqVO) {
        return aiChatMessageMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createAiChatMessage(AiChatMessageSaveReqVO createReqVO) {
        AiChatMessageDO dictType = BeanUtils.toBean(createReqVO, AiChatMessageDO.class);
        aiChatMessageMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateAiChatMessage(AiChatMessageSaveReqVO updateReqVO) {
        // Related verification

        // Update ai chat message
        AiChatMessageDO updateObj = BeanUtils.toBean(updateReqVO, AiChatMessageDO.class);
        return aiChatMessageMapper.updateById(updateObj);
    }

    @Override
    public int removeAiChatMessage(Collection<Long> idList) {
// //Delete all replies
//        aiChatMessageMapper.delete(Wrappers.lambdaUpdate(AiChatMessageDO.class)
//                .notIn(AiChatMessageDO::getReplyId, idList));
        // Delete ai chat messages in batches
        return aiChatMessageMapper.deleteBatchIds(idList);
    }

    @Override
    public AiChatMessageDO getAiChatMessageById(Long id) {
        return aiChatMessageMapper.selectById(id);
    }

    @Override
    public List<AiChatMessageDO> getAiChatMessageList() {
        return aiChatMessageMapper.selectList();
    }

    @Override
    public Map<Long, AiChatMessageDO> getAiChatMessageMap() {
        List<AiChatMessageDO> aiChatMessageList = aiChatMessageMapper.selectList();
        return aiChatMessageList.stream()
                .collect(Collectors.toMap(
                        AiChatMessageDO::getId,
                        aiChatMessageDO -> aiChatMessageDO,
                        // Keep existing values
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public List<AiChatMessageDO> getChatMessageListByConversationId(Long conversationId) {
        return baseMapper.selectList(new LambdaQueryWrapperX<AiChatMessageDO>()
                .eq(AiChatMessageDO::getConversationId, conversationId)
                .orderByAsc(AiChatMessageDO::getId));
    }
}
