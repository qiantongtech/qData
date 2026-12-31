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
package tech.qiantong.qdata.module.dpp.dal.dataobject.script;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

@Data
@TableName("DPP_SCRIPT_TEMPLATE")
public class DppScriptTemplateDO extends BaseEntity {

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 项目编码 */
    private String projectCode;

    /** 任务类目ID */
    private Long catId;

    /** 任务类目编码 */
    private String catCode;

    /** 模板名称 */
    private String name;

    /** 责任人用户ID */
    private Long ownerUserId;

    /** 联系电话 */
    private String contactNumber;

    /** 模板类型（1RDS、2Doris、3Hive、4Spark、5Flink、6Shell、7Python） */
    private String type;

    /** 模板代码 */
    private String content;

    /** 模板参数JSON数组 */
    private String parameters;

    /** 模板描述 */
    private String description;

    /** 是否启用 */
    private Boolean validFlag;

    /** 删除标志 */
    @TableLogic
    private Boolean delFlag;

    public Long getUpdaterId() {
        return getUpdatorId();
    }

    public void setUpdaterId(Long updaterId) {
        setUpdatorId(updaterId);
    }
}
