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

package tech.qiantong.qdata.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.domain.model.LoginUser;
import tech.qiantong.qdata.module.system.controller.admin.system.message.vo.MessageSaveReqVO;
import tech.qiantong.qdata.module.system.dal.dataobject.message.MessageDO;
import tech.qiantong.qdata.module.system.dal.dataobject.message.MessageTemplateDO;
import tech.qiantong.qdata.module.system.dal.mapper.message.MessageMapper;
import tech.qiantong.qdata.module.system.dal.mapper.message.MessageTemplateMapper;
import tech.qiantong.qdata.module.system.service.message.impl.MessageServiceImpl;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SystemMessageTest {
    @Mock
    private MessageMapper messageMapper;

    @Mock
    private MessageTemplateMapper messageTemplateMapper;

    @InjectMocks
    private MessageServiceImpl messageService;

    @AfterEach
    void clearLogin() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void testInternalMessageSend() {
        ReflectionTestUtils.setField(messageService, "baseMapper", messageMapper);

        SysUser user = new SysUser(1L);
        user.setNickName("Test Sender");
        LoginUser loginUser = new LoginUser(user.getUserId(), 10L, user, Collections.emptySet());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, Collections.emptyList()));

        MessageTemplateDO template = MessageTemplateDO.builder().content("Message: ${text}").build();
        when(messageTemplateMapper.selectById(1L)).thenReturn(template);
        when(messageMapper.insert(any(MessageDO.class))).thenReturn(1);

        MessageSaveReqVO message = new MessageSaveReqVO();
        message.setSenderId(user.getUserId());
        message.setReceiverId(731L);
        String text = "àáâäǎæãåā";
        assertTrue(messageService.send(1L, message, Collections.singletonMap("text", text)));

        ArgumentCaptor<MessageDO> insertedMessage = ArgumentCaptor.forClass(MessageDO.class);
        verify(messageMapper).insert(insertedMessage.capture());
        MessageDO savedMessage = insertedMessage.getValue();
        assertEquals("Message: " + text, savedMessage.getContent());
        assertEquals(message.getReceiverId(), savedMessage.getReceiverId());
        assertEquals(user.getUserId(), savedMessage.getCreatorId());
        assertEquals(user.getNickName(), savedMessage.getCreateBy());
    }
}
