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

package tech.qiantong.qdata.module.dm.dal.dataobject.dataSection;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 数据板块-命名规则 DO 对象 DM_DATA_SECTION_NAMING_RULE
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
@TableName(value = "DM_DATA_SECTION_NAMING_RULE")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_DATA_SECTION_NAMING_RULE_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmDataSectionNamingRuleDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 数据版本ID */
    private Long dataSectionId;

    /** 类型;1：维度逻辑表 2：事实-流程 3：事实-事件  4：汇总逻辑表；字典：dm_data_section_naming_rule_type */
    private Long type;

    /** 表前缀 */
    private String tableNamePrefix;

    /** 天（T+1） */
    private String dayPrefix;

    /** 小时（T+h） */
    private String hourPrefix;

    /** 分钟（T+h） */
    private String minutesPrefix;

    /** 主题域缩写;可空；0：否，1：是 */
    private String themeDomainFlag;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;


}
