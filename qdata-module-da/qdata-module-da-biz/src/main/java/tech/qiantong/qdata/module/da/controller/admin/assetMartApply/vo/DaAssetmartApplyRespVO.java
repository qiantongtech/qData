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

package tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;

/**
 * 数据集市资产-申请 Response VO 对象 DA_ASSETMART_APPLY
 *
 * @author qdata
 * @date 2026-05-19
 */
@Schema(description = "数据集市资产-申请 Response VO")
@Data
public class DaAssetmartApplyRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "资产ID")
    @Schema(description = "资产ID", example = "")
    private Long assetId;

    @Excel(name = "资产集市ID")
    @Schema(description = "资产集市ID", example = "")
    private Long assetMartId;

    @Excel(name = "申请人ID")
    @Schema(description = "申请人ID", example = "")
    private Long applyPersonId;

    @Excel(name = "周期类型;1:长期有效   2:自定义")
    @Schema(description = "周期类型;1:长期有效   2:自定义", example = "")
    private String applyType;

    @Excel(name = "开始时间;开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "开始时间;开始时间", example = "")
    private Date starttime;

    @Excel(name = "结束时间;结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "结束时间;结束时间", example = "")
    private Date endtime;

    @Excel(name = "状态;1未授权 2待授权 3已通过 4已驳回 5已下架")
    @Schema(description = "状态;1未授权 2待授权 3已通过 4已驳回 5已下架", example = "")
    private String status;

    @Excel(name = "排序")
    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Excel(name = "申请理由;1:未收藏 2:已收藏")
    @Schema(description = "申请理由;1:未收藏 2:已收藏", example = "")
    private String applyReason;

    @Excel(name = "审批理由")
    @Schema(description = "审批理由", example = "")
    private String approvalReason;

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

    @Excel(name = "集市名称")
    @Schema(description = "集市名称", example = "")
    private String martName;

    @Excel(name = "分类编码")
    @Schema(description = "分类编码", example = "")
    private String catCode;

    @Excel(name = "集市类型")
    @Schema(description = "集市类型", example = "")
    private String martType;

    @Excel(name = "分类名称")
    @Schema(description = "分类名称", example = "")
    private String catName;

    @Excel(name = "频率")
    @Schema(description = "频率", example = "")
    private String frequency;


}
