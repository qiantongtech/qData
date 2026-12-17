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

package tech.qiantong.qdata.module.da.controller.admin.assetMart.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;
import tech.qiantong.qdata.module.da.controller.admin.asset.vo.DaAssetRespVO;

import java.io.Serializable;
import java.util.Date;

/**
 * 数据资产集市 Response VO 对象 DA_ASSET_MART
 *
 * @author qdata
 * @date 2026-05-18
 */
@Schema(description = "数据资产集市 Response VO")
@Data
public class DaAssetMartRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "资产展示名称")
    @Schema(description = "资产展示名称", example = "")
    private String name;

    @Excel(name = "类目编码")
    @Schema(description = "类目编码", example = "")
    private String catCode;

    @Excel(name = "资产ID")
    @Schema(description = "资产ID", example = "")
    private Long assetId;

    @Excel(name = "文件形态;1:数据库表  2:外部API 3: 文件资源")
    @Schema(description = "文件形态;1:数据库表  2:外部API 3: 文件资源", example = "")
    private String martType;

    @Excel(name = "审核人ID")
    @Schema(description = "审核人ID", example = "")
    private Long contactId;

    @Excel(name = "联系电话;表注释")
    @Schema(description = "联系电话;表注释", example = "")
    private String contactNumber;

    @Excel(name = "状态;1:未发布 2:已发布 3:审核中 4:已退回")
    @Schema(description = "状态;1:未发布 2:已发布 3:审核中 4:已退回", example = "")
    private String status;

    @Excel(name = "排序")
    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Excel(name = "收藏;1:未收藏 2:已收藏")
    @Schema(description = "收藏;1:未收藏 2:已收藏", example = "")
    private Long favorite;

    @Excel(name = "频率")
    @Schema(description = "频率", example = "")
    private String frequency;

    @Excel(name = "关联API")
    @Schema(description = "关联API", example = "")
    private String relatedApi;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Excel(name = "是否有效;0：无效，1：有效")
    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志;1：已删除，0：未删除")
    @Schema(description = "删除标志;1：已删除，0：未删除", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

    @Excel(name = "资产详情")
    @Schema(description = "资产详情", example = "")
    private DaAssetRespVO assetRespVO;

    @Excel(name = "类目名称")
    @Schema(description = "类目名称", example = "")
    private String catName;

    @Excel(name = "申请人ID")
    @Schema(description = "申请人ID", example = "")
    private long applyPersonID;
    @Excel(name = "申请人状态")
    @Schema(description = "申请人状态", example = "")
    private String applyStatus;

    /** 图标 */
    @Excel(name = "图标")
    @Schema(description = "图标", example = "")
    private String martIcon;

}
