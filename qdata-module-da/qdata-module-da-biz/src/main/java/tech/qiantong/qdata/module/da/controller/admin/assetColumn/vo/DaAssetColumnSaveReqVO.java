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

package tech.qiantong.qdata.module.da.controller.admin.assetColumn.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.common.core.domain.BaseEntity;
import tech.qiantong.qdata.module.da.dal.dataobject.discovery.DaDiscoveryColumnDO;

import javax.validation.constraints.Size;
import java.util.Set;

/**
 * Data Asset Column Save/Create/Modify Request VO DA_ASSET_COLUMN
 *
 * @author lhs
 * @date 2025-01-21
 */
@Schema(description = "数据资产字段 Response VO")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DaAssetColumnSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "资产id", example = "")
    @Size(max = 256, message = "资产id长度不能超过256个字符")
    private String assetId;

    private Long dataCategoryId;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @lombok.Setter(lombok.AccessLevel.NONE)
    private boolean dataCategorySpecified;

    public void setDataCategoryId(Long dataCategoryId) {
        this.dataCategoryId = dataCategoryId;
        this.dataCategorySpecified = true;
    }

    @Schema(description = "字段名称/英文名称", example = "")
    @Size(max = 256, message = "字段名称/英文名称长度不能超过256个字符")
    private String columnName;

    @Schema(description = "字段注释/中文名称", example = "")
    @Size(max = 256, message = "字段注释/中文名称长度不能超过256个字符")
    private String columnComment;

    @Schema(description = "数据类型", example = "")
    @Size(max = 256, message = "数据类型长度不能超过256个字符")
    private String columnType;

    @Schema(description = "长度", example = "")
    private Long columnLength;

    @Schema(description = "小数位", example = "")
    private Long columnScale;

    @Schema(description = "是否必填", example = "")
    @Size(max = 256, message = "是否必填长度不能超过256个字符")
    private String nullableFlag;

    @Schema(description = "是否主键", example = "")
    @Size(max = 256, message = "是否主键长度不能超过256个字符")
    private String pkFlag;

    @Schema(description = "默认值", example = "")
    @Size(max = 256, message = "默认值长度不能超过256个字符")
    private String defaultValue;

    @Schema(description = "是否代码", example = "")
    @Size(max = 256, message = "是否代码长度不能超过256个字符")
    private String dataElemCodeFlag;

    @Schema(description = "代码id", example = "")
    @Size(max = 256, message = "代码id长度不能超过256个字符")
    private String dataElemCodeId;

    @Schema(description = "敏感等级ID。编辑资产字段时，值为 null 表示解除绑定", example = "")
    @Size(max = 256, message = "敏感等级id长度不能超过256个字符")
    private String sensitiveLevelId;

    @Schema(description = "关联数据元", example = "")
    @Size(max = 256, message = "关联数据元长度不能超过256个字符")
    private String relDataElmeFlag;

    @Schema(description = "关联清洗规则", example = "")
    @Size(max = 256, message = "关联清洗规则长度不能超过256个字符")
    private String relCleanFlag;

    @Schema(description = "关联稽查规则", example = "")
    @Size(max = 256, message = "关联稽查规则长度不能超过256个字符")
    private String relAuditFlag;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;

    /**
     * Data element ID
     */
    @TableField(exist = false)
    private Set<Long> elementId;

    /**
     * Constructor, initializes data asset column save VO from DaDiscoveryColumnDO
     *
     * @param discoveryColumnDO Data discovery column DO object
     */
    public DaAssetColumnSaveReqVO(DaDiscoveryColumnDO discoveryColumnDO) {
        if (discoveryColumnDO != null) {
//            this.id = discoveryColumnDO.getId();
            // assetId mapping needs to be handled according to actual business logic, not mapped here
            this.columnName = discoveryColumnDO.getColumnName();
            this.columnComment = discoveryColumnDO.getColumnComment();
            this.columnType = discoveryColumnDO.getColumnType();
            this.columnLength = discoveryColumnDO.getColumnLength();
            this.columnScale = discoveryColumnDO.getColumnScale();
            this.nullableFlag = discoveryColumnDO.getNullableFlag();
            this.pkFlag = discoveryColumnDO.getPkFlag();
            this.defaultValue = discoveryColumnDO.getDefaultValue();
            // Other fields such as dataElemCodeFlag, dataElemCodeId, sensitiveLevelId, relDataElmeFlag,
            // relCleanFlag, relAuditFlag, description, remark, elementId, etc. can be supplemented with mapping logic as needed
        }
    }
}
