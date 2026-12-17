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

package tech.qiantong.qdata.module.dm.controller.admin.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 实体 Request VO 对象 DM_ENTITY
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "实体 Request VO")
@Data
public class DmEntityPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Schema(description = "所属主题域ID", example = "")
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Schema(description = "名称", example = "")
    private String name;

    @Schema(description = "英文名称", example = "")
    private String engName;

    @Schema(description = "实体名称或英文名称关键词")
    private String keyword;

    @Schema(description = "是否有效：true 启用，false 禁用")
    private Boolean validFlag;

    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    private String entityType;

    @Schema(description = "实体子类型，多选时逗号分隔：object-normal、object-hierarchy、activity-event、activity-process")
    private String entitySubtypes;

    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    private String objType;

    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    private String businessType;

    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Schema(description = "联系电话", example = "")
    private String ownerUserContactNumber;

    @Schema(description = "继承实体id(实体id)", example = "")
    private Long parentEntityId;

    @Schema(description = "关联实体ID", example = "")
    private Long relEntityId;

    @Schema(description = "前序业务流程ID(实体id)", example = "")
    private Long beforeEntityId;

    @Schema(description = "列表展示模式：flat 平铺，relationTree 继承/包含关系树")
    private String view;


    @Schema(description = "描述", example = "")
    private String description;

}
