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

package tech.qiantong.qdata.module.dm.controller.admin.metric.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.*;
import javax.validation.groups.Default;
import java.util.List;

/**
 * 指标-派生指标 创建/修改 Request VO DM_METRIC_DERIVED
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-派生指标 Response VO")
@Data
public class DmMetricDerivedSaveReqVO extends BaseEntity {

    /** 新增和完整编辑使用相同的业务字段校验，编辑额外要求指标ID。 */
    public interface Create extends Default {}

    public interface Update extends Create {}

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    @NotNull(message = "派生指标ID不能为空", groups = Update.class)
    @Positive(message = "派生指标ID必须大于0", groups = Update.class)
    private Long id;

    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "中文名称", example = "")
    @NotBlank(message = "指标中文名不能为空", groups = Create.class)
    @Size(max = 50, message = "中文名称长度不能超过50个字符")
    private String name;

    @Schema(description = "英文名称", example = "")
    @NotBlank(message = "指标英文名不能为空", groups = Create.class)
    @Pattern(regexp = "[A-Za-z0-9_]+", message = "指标英文名只能包含字母、数字和下划线", groups = Create.class)
    @Size(max = 50, message = "英文名称长度不能超过50个字符")
    private String engName;

    @Schema(description = "数据板块ID", example = "")
    @NotNull(message = "请选择数据板块", groups = Create.class)
    @Positive(message = "数据板块ID必须大于0", groups = Create.class)
    private Long dataSectionId;

    @Schema(description = "所属主题域id", example = "")
    @NotNull(message = "请选择主题域", groups = Create.class)
    @Positive(message = "主题域ID必须大于0", groups = Create.class)
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    @Size(max = 512, message = "所属主题域层级编码长度不能超过512个字符")
    private String themeDomainCode;

    @Schema(description = "逻辑模型ID", example = "")
    @NotNull(message = "请选择归属DWS汇总表", groups = Create.class)
    @Positive(message = "汇总表ID必须大于0", groups = Create.class)
    private Long modelId;

    @Schema(description = "统计粒度实体ID集合，用于保存时核对DWS匹配结果")
    @NotEmpty(message = "请选择统计粒度", groups = Create.class)
    private List<@NotNull(message = "统计粒度ID不能为空", groups = Create.class)
            @Positive(message = "统计粒度ID必须大于0", groups = Create.class) Long> statisticsEntityIds;

    @Schema(description = "数据时效", example = "")
    @NotBlank(message = "请选择统计时效", groups = Create.class)
    @Size(max = 512, message = "数据时效长度不能超过512个字符")
    private String dataTimeliness;

    @Schema(description = "负责人ID", example = "")
    @Positive(message = "负责人ID必须大于0", groups = Create.class)
    private Long ownerUserId;

    @Schema(description = "联系电话", example = "")
    @Size(max = 512, message = "联系电话长度不能超过512个字符")
    private String ownerUserContactNumber;

    @Schema(description = "原子指标ID", example = "")
    @NotNull(message = "请选择原子指标", groups = Create.class)
    @Positive(message = "原子指标ID必须大于0", groups = Create.class)
    private Long atomicId;

    @Schema(description = "业务限定ID集合，空集合或未传表示不关联业务限定")
    private List<@NotNull @Positive Long> bizConditionIds;

    @Schema(description = "统计周期，字典dm_metric_derived_statistic_period")
    @NotBlank(message = "请选择统计周期", groups = Create.class)
    @Size(max = 512, message = "统计周期长度不能超过512个字符")
    private String statisticPeriod;

    @Schema(description = "数据类型", example = "")
    @NotBlank(message = "请选择数据类型", groups = Create.class)
    @Size(max = 512, message = "数据类型长度不能超过512个字符")
    private String dataType;

    @Schema(description = "度量单位类型ID", example = "")
    private Long unitTypeId;

    @Schema(description = "度量单位类型编码", example = "")
    @Size(max = 512, message = "度量单位类型编码长度不能超过512个字符")
    private String unitTypeCode;

    @Schema(description = "度量单位ID", example = "")
    @Positive(message = "度量单位ID必须大于0", groups = Create.class)
    private Long unitId;

    @Schema(description = "度量单位编码", example = "")
    @Size(max = 512, message = "度量单位编码长度不能超过512个字符")
    private String unitCode;

    @Schema(description = "度量单位名称", example = "")
    @Size(max = 512, message = "度量单位名称长度不能超过512个字符")
    private String unitName;

    @Schema(description = "指标口径", example = "")
    @NotBlank(message = "指标口径不能为空", groups = Create.class)
    @Size(max = 256, message = "指标口径长度不能超过256个字符")
    private String caliber;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "是否启用")
    @NotNull(message = "请选择状态", groups = Create.class)
    private Boolean validFlag;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
