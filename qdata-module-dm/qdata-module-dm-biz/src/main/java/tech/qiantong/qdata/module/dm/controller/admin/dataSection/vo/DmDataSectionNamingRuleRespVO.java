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

/**
 * 数据板块-命名规则 Response VO 对象 DM_DATA_SECTION_NAMING_RULE
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "数据板块-命名规则 Response VO")
@Data
public class DmDataSectionNamingRuleRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "数据版本ID")
    @Schema(description = "数据版本ID", example = "")
    private Long dataSectionId;

    @Excel(name = "类型;1：维度逻辑表 2：事实-流程 3：事实-事件  4：汇总逻辑表；字典：dm_data_section_naming_rule_type")
    @Schema(description = "类型;1：维度逻辑表 2：事实-流程 3：事实-事件  4：汇总逻辑表；字典：dm_data_section_naming_rule_type", example = "")
    private Long type;

    @Schema(description = "逻辑表名称")
    private String typeName;

    @Excel(name = "表前缀")
    @Schema(description = "表前缀", example = "")
    private String tableNamePrefix;

    @Excel(name = "天", readConverterExp = "T=+1")
    @Schema(description = "天", example = "")
    private String dayPrefix;

    @Excel(name = "小时", readConverterExp = "T=+h")
    @Schema(description = "小时", example = "")
    private String hourPrefix;

    @Excel(name = "分钟", readConverterExp = "T=+h")
    @Schema(description = "分钟", example = "")
    private String minutesPrefix;

    @Excel(name = "主题域缩写;可空；0：否，1：是")
    @Schema(description = "主题域缩写;可空；0：否，1：是", example = "")
    private String themeDomainFlag;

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
