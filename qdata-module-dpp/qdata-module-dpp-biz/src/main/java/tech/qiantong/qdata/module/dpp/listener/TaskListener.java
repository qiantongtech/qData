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

package tech.qiantong.qdata.module.dpp.listener;

import com.alibaba.fastjson2.JSON;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskInstance;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlNodeInstanceService;

import javax.annotation.Resource;
import java.util.Map;

/**
 * <P>
 * Purpose:
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-24 14:26
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskListener {

    @Resource
    private IDppEtlNodeInstanceService dppEtlNodeInstanceService;

    @SneakyThrows
    @RabbitListener(bindings = @QueueBinding(exchange = @Exchange(name = "ds.exchange.taskInstance", type = "direct", durable = "true", autoDelete = "false"),
            key = {"ds.queue.taskInstance.insert"},
            value = @Queue(value = "ds.queue.taskInstance.insert", durable = "true", exclusive = "false", autoDelete = "false")))
    public void taskInstanceInsert(Map map, Channel channel, Message message) {
        log.info("Task instance creation message started >>>>>>>>>>>>>>>>>>>>>>>>>>>");
        TaskInstance taskInstance = JSON.parseObject(JSON.toJSONString(map), TaskInstance.class);
        try {
            dppEtlNodeInstanceService.createNodeInstance(taskInstance);
        } catch (ServiceException serviceException) {
            log.error("Failed to create task instance: {}", serviceException.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Manual acknowledgment
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        log.info("Task instance creation message ended >>>>>>>>>>>>>>>>>>>>>>>>>>>");
    }


    @SneakyThrows
    @RabbitListener(bindings = @QueueBinding(exchange = @Exchange(name = "ds.exchange.taskInstance", type = "direct", durable = "true", autoDelete = "false"),
            key = {"ds.queue.taskInstance.update"},
            value = @Queue(value = "ds.queue.taskInstance.update", durable = "true", exclusive = "false", autoDelete = "false")))
    public void taskInstanceUpdate(Map map, Channel channel, Message message) {
        log.info("Task instance update message started >>>>>>>>>>>>>>>>>>>>>>>>>>>");
        TaskInstance taskInstance = JSON.parseObject(JSON.toJSONString(map), TaskInstance.class);
        Boolean flag = false;
        try {
            flag = dppEtlNodeInstanceService.updateNodeInstance(taskInstance);
        } catch (ServiceException serviceException) {
            log.error("Failed to update task instance: {}", serviceException.getMessage());
        } catch (Exception e) {
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            e.printStackTrace();
            return;
        }
        if (flag) {
            // Manual acknowledgment
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
        log.info(taskInstance.getId() + " Task instance update message ended >>>>>>>>>>>>>>>>>>>>>>>>>>>" + flag);
    }
}
