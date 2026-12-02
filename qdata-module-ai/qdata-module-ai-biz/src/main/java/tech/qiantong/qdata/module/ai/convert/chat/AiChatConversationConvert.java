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

package tech.qiantong.qdata.module.ai.convert.chat;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatConversationPageReqVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatConversationRespVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatConversationSaveReqVO;
import tech.qiantong.qdata.module.ai.dal.dataobject.chat.AiChatConversationDO;

/**
 * ai chat conversation Convert
 *
 * @author FXB
 * @date 2026-04-01
 */
@Mapper
public interface AiChatConversationConvert {
    AiChatConversationConvert INSTANCE = Mappers.getMapper(AiChatConversationConvert.class);

    /**
     * PageReqVO converted to DO
     * @param aiChatConversationPageReqVO request parameters
     * @return AiChatConversationDO
     */
     AiChatConversationDO convertToDO(AiChatConversationPageReqVO aiChatConversationPageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param aiChatConversationSaveReqVO save request parameters
     * @return AiChatConversationDO
     */
     AiChatConversationDO convertToDO(AiChatConversationSaveReqVO aiChatConversationSaveReqVO);

    /**
     * DO to RespVO
     * @param aiChatConversationDO entity object
     * @return AiChatConversationRespVO
     */
     AiChatConversationRespVO convertToRespVO(AiChatConversationDO aiChatConversationDO);

    /**
     * DOList to RespVOList
     * @param aiChatConversationDOList entity object list
     * @return List<AiChatConversationRespVO>
     */
     List<AiChatConversationRespVO> convertToRespVOList(List<AiChatConversationDO> aiChatConversationDOList);
}
