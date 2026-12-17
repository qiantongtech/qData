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

package tech.qiantong.qdata.module.dm.api.dataSection.dto;

import lombok.Data;

/**
 * 数据板块 DTO 对象 DM_DATA_SECTION
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
public class DmDataSectionRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 板块名称 */
    private String name;

    /** 板块英文名称 */
    private String engName;

    /** 图标 */
    private String icon;

    /** 板块架构师 */
    private Long architectUserId;

    /** 板块架构师-联系方式 */
    private String architectUserContactNumber;

    /** 业务负责人，多个以逗号拼接(最多3人) */
    private String businessOwnerUserIds;

    /** 数据负责人，多个以逗号拼接(最多3人) */
    private String dataOwnerUserIds;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    private Boolean delFlag;

    /** 描述 */
    private String description;


}
