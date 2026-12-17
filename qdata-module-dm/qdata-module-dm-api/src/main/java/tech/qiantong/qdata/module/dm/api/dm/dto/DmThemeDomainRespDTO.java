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

package tech.qiantong.qdata.module.dm.api.dm.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 主题域管理 DTO 对象 DM_THEME_DOMAIN
 *
 * @author FXB
 * @date 2026-03-24
 */
@Data
public class DmThemeDomainRespDTO {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 主题域业务编码
     */
    private String code;

    /** 系统维护的层级路径编码 */
    private String levelCode;

    /** 所属数据板块 ID */
    private Long dataSectionId;

    /** 负责人联系方式 */
    private String ownerUserContactNumber;

    /** 数据板块名称 */
    @TableField(exist = false)
    private String dataSectionName;

    /**
     * 名称
     */
    private String name;

    /**
     * 英文缩写
     */
    private String engName;

    /**
     * 关联上级ID
     */
    private Long parentId;

    /**
     * 负责人ID
     */
    private Long ownerUserId;

    /**
     * 数仓分层ID
     */
    private Long dataLayerId;

    /**
     * 描述
     */
    private String description;

    /**
     * 是否有效
     */
    private Boolean validFlag;
}
