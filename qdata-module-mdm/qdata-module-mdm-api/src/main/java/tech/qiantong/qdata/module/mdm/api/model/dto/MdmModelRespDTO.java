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

package tech.qiantong.qdata.module.mdm.api.model.dto;

import lombok.*;

/**
 * 实体模型 DTO 对象 MDM_MODEL
 *
 * @author FXB
 * @date 2026-05-22
 */
@Data
public class MdmModelRespDTO {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * 类目id
     */
    private Long catId;

    /**
     * 类目编码
     */
    private String catCode;

    /**
     * 名称
     */
    private String name;

    /**
     * 编码
     */
    private String code;

    /**
     * 状态;1:草稿 2:已停用 9:已发布;字典：mdm_model_status
     */
    private String status;

    /**
     * 数据源id
     */
    private Long datasourceId;

    /**
     * 数据库名
     */
    private String dbName;

    /**
     * 模式名;可空
     */
    private String schemaName;

    /**
     * 表名称
     */
    private String tableName;

    /**
     * 表注释/表描述
     */
    private String tableComment;

    /**
     * 数据量
     */
    private Long dataCount;

    /**
     * 字段量
     */
    private Long fieldCount;

    /**
     * 是否有效;0：无效，1：有效
     */
    private Boolean validFlag;

    /**
     * 删除标志;1：已删除，0：未删除
     */
    private Boolean delFlag;

    /**
     * 描述
     */
    private String description;


}
