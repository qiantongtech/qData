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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 数据板块-命名规则 Request VO 对象 DM_DATA_SECTION_NAMING_RULE
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "数据板块-命名规则 Request VO")
@Data
public class DmDataSectionNamingRulePageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "数据版本ID", example = "")
    private Long dataSectionId;

    @Schema(description = "类型;1：维度逻辑表 2：事实-流程 3：事实-事件  4：汇总逻辑表；字典：dm_data_section_naming_rule_type", example = "")
    private Long type;

    @Schema(description = "表前缀", example = "")
    private String tableNamePrefix;

    @Schema(description = "天", example = "")
    private String dayPrefix;

    @Schema(description = "小时", example = "")
    private String hourPrefix;

    @Schema(description = "分钟", example = "")
    private String minutesPrefix;

    @Schema(description = "主题域缩写;可空；0：否，1：是", example = "")
    private String themeDomainFlag;



    @Schema(description = "描述", example = "")
    private String description;


}
