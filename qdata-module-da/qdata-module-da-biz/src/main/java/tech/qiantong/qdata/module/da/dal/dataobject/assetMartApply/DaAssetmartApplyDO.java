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

package tech.qiantong.qdata.module.da.dal.dataobject.assetMartApply;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 数据集市资产-申请 DO 对象 DA_ASSETMART_APPLY
 *
 * @author qdata
 * @date 2026-05-19
 */
@Data
@TableName(value = "DA_ASSETMART_APPLY")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DA_ASSETMART_APPLY_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DaAssetmartApplyDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 资产ID */
    private Long assetId=0L;

    /** 资产集市ID */
    private Long assetMartId;

    /** 申请人ID */
    private Long applyPersonId;

    /** 周期类型;1:长期有效   2:自定义 */
    private String applyType;

    /** 开始时间;开始时间 */
    private Date starttime;

    /** 结束时间;结束时间 */
    private Date endtime;

    /** 状态;1未授权 2待授权 3已通过 4已驳回 5已下架 */
    private String status;

    /** 排序 */
    private Long sortOrder;

    /** 申请理由;1:未收藏 2:已收藏 */
    private String applyReason;

    /** 审批理由 */
    private String approvalReason;

    /** 描述 */
    private String description;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    @TableField(exist = false)
    private String martName;

    @TableField(exist = false)
    private String catCode;

    @TableField(exist = false)
    private String martType;

    @TableField(exist = false)
    private String catName;

    @TableField(exist = false)
    private String frequency;



}
