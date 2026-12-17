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

package tech.qiantong.qdata.module.mdm.dal.dataobject.push;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 主数据推送-实例 DO 对象 MDM_PUSH_INSTANCE
 *
 * @author FXB
 * @date 2026-05-22
 */
@Data
@TableName(value = "MDM_PUSH_INSTANCE")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("MDM_PUSH_INSTANCE_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MdmPushInstanceDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 推送id
     */
    private Long pushId;

    /**
     * 模型id
     */
    private Long modelId;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 触发类型;1:自动触发 2:手动推送 3:补推 4:重试;字典：dmd_push_trigger_type
     */
    private String triggerType;

    /**
     * 推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope
     */
    private String pushScope;

    /**
     * 推送模式;1:增量 2:全量;字典：dmd_push_mode
     */
    private String pushMode;

    /**
     * 推送时间
     */
    private Date pushTime;

    /**
     * 推送结果;1:推送中 2:失败 9:成功;字典：dmd_push_result
     */
    private String pushResult;

    /**
     * 推送数量
     */
    private Long totalCount;

    /**
     * 成功数量
     */
    private Long successCount;

    /**
     * 失败数量
     */
    private Long failCount;

    /**
     * 失败原因
     */
    private String failCause;

    /**
     * 重试次数
     */
    private Long retryTimes;

    /**
     * 补推主数据id;暂无用的字段
     */
    private String pushForwardDataId;

    /**
     * 补推说明
     */
    private String pushForwardMsg;

    /**
     * 是否有效;0：无效，1：有效
     */
    private Boolean validFlag;

    /**
     * 删除标志;1：已删除，0：未删除
     */
    @TableLogic
    private Boolean delFlag;

    /**
     * 描述
     */
    private String description;


}
