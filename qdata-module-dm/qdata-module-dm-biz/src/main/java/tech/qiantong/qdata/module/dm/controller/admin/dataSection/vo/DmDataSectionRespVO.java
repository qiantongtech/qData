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

package tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 数据板块 Response VO 对象 DM_DATA_SECTION
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "数据板块 Response VO")
@Data
public class DmDataSectionRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "板块名称")
    @Schema(description = "板块名称", example = "")
    private String name;

    @Excel(name = "板块英文名称")
    @Schema(description = "板块英文名称", example = "")
    private String engName;

    @Excel(name = "图标")
    @Schema(description = "图标", example = "")
    private String icon;

    @Excel(name = "板块架构师")
    @Schema(description = "板块架构师", example = "")
    private Long architectUserId;

    @Excel(name = "板块架构师-联系方式")
    @Schema(description = "板块架构师-联系方式", example = "")
    private String architectUserContactNumber;

    @Excel(name = "业务负责人，多个以逗号拼接(最多3人)")
    @Schema(description = "业务负责人，多个以逗号拼接(最多3人)", example = "")
    private String businessOwnerUserIds;

    @Excel(name = "数据负责人，多个以逗号拼接(最多3人)")
    @Schema(description = "数据负责人，多个以逗号拼接(最多3人)", example = "")
    private String dataOwnerUserIds;

    @Schema(description = "主题域数量")
    private Long themeDomainCount;

    @Schema(description = "业务对象数量")
    private Long businessObjectCount;

    @Schema(description = "业务活动数量")
    private Long businessActivityCount;

    @Schema(description = "命名规则")
    private List<DmDataSectionNamingRuleRespVO> namingRules;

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

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

}
