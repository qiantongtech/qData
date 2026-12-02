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
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessagePageReqVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessageRespVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessageSaveReqVO;
import tech.qiantong.qdata.module.ai.dal.dataobject.chat.AiChatMessageDO;

/**
 * ai chat message Convert
 *
 * @author FXB
 * @date 2026-04-01
 */
@Mapper
public interface AiChatMessageConvert {
    AiChatMessageConvert INSTANCE = Mappers.getMapper(AiChatMessageConvert.class);

    /**
     * PageReqVO converted to DO
     * @param aiChatMessagePageReqVO request parameters
     * @return AiChatMessageDO
     */
     AiChatMessageDO convertToDO(AiChatMessagePageReqVO aiChatMessagePageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param aiChatMessageSaveReqVO save request parameters
     * @return AiChatMessageDO
     */
     AiChatMessageDO convertToDO(AiChatMessageSaveReqVO aiChatMessageSaveReqVO);

    /**
     * DO to RespVO
     * @param aiChatMessageDO entity object
     * @return AiChatMessageRespVO
     */
     AiChatMessageRespVO convertToRespVO(AiChatMessageDO aiChatMessageDO);

    /**
     * DOList to RespVOList
     * @param aiChatMessageDOList entity object list
     * @return List<AiChatMessageRespVO>
     */
     List<AiChatMessageRespVO> convertToRespVOList(List<AiChatMessageDO> aiChatMessageDOList);
}
