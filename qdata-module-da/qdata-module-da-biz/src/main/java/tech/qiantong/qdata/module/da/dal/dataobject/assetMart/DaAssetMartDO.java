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

package tech.qiantong.qdata.module.da.dal.dataobject.assetMart;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;
import tech.qiantong.qdata.module.da.controller.admin.asset.vo.DaAssetRespVO;

/**
 * 数据资产集市 DO 对象 DA_ASSET_MART
 *
 * @author qdata
 * @date 2026-05-18
 */
@Data
@TableName(value = "DA_ASSET_MART")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DA_ASSET_MART_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DaAssetMartDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 资产展示名称 */
    private String name;

    /** 类目编码 */
    private String catCode;

    /** 资产ID */
    private Long assetId;

    /** 文件形态;1:数据库表  2:外部API 3: 文件资源 */
    private String martType;

    /** 审核人ID */
    private Long contactId;

    /** 联系电话;表注释 */
    private String contactNumber;

    /** 状态;1:未发布 2:已发布 3:审核中 4:已退回 */
    private String status;

    /** 排序 */
    private Long sortOrder;

    /** 收藏;1:未收藏 2:已收藏 */
    private Long favorite;

    /** 频率 */
    private String frequency;

    /** 关联API */
    private String relatedApi;

    /** 描述 */
    private String description;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;
    @TableField(exist = false)
    private DaAssetRespVO assetRespVO;

    /** 类目名称 */
    @TableField(exist = false)
    private String catName;

    /** 申请人ID */
    @TableField(exist = false)
    private long applyPersonID;

    /** 申请人状态 */
    @TableField(exist = false)
    private String applyStatus;

    //图标
    private String martIcon;

}
