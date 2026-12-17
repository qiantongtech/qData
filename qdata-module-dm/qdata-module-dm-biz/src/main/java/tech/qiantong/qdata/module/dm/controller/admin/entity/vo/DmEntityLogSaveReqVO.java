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
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * 业务实体-日志 创建/修改 Request VO DM_ENTITY_LOG
 *
 * @author liuhaoyu
 * @date 2026-10-12
 */
@Schema(description = "业务实体-日志 Response VO")
@Data
public class DmEntityLogSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "实体ID", example = "")
    private Long entityId;

    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Schema(description = "所属主题域ID", example = "")
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    @Size(max = 512, message = "所属主题域层级编码长度不能超过512个字符")
    private String themeDomainCode;

    @Schema(description = "名称", example = "")
    @Size(max = 512, message = "名称长度不能超过512个字符")
    private String name;

    @Schema(description = "英文名称", example = "")
    @Size(max = 512, message = "英文名称长度不能超过512个字符")
    private String engName;

    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    @Size(max = 512, message = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type长度不能超过512个字符")
    private String entityType;

    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    @Size(max = 512, message = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type长度不能超过512个字符")
    private String objType;

    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    @Size(max = 512, message = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type长度不能超过512个字符")
    private String businessType;

    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Schema(description = "联系电话", example = "")
    @Size(max = 512, message = "联系电话长度不能超过512个字符")
    private String ownerUserContactNumber;

    @Schema(description = "继承实体id(实体id)", example = "")
    private Long parentEntityId;

    @Schema(description = "关联实体ID", example = "")
    private Long relEntityId;

    @Schema(description = "前序业务流程ID(实体id)", example = "")
    private Long beforeEntityId;

    @Schema(description = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type", example = "")
    @Size(max = 512, message = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type长度不能超过512个字符")
    private String updateType;

    @Schema(description = "变更说明", example = "")
    @Size(max = 512, message = "变更说明长度不能超过512个字符")
    private String updateMsg;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
