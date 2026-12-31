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
package tech.qiantong.qdata.module.dpp.controller.admin.script.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

@Data
@Schema(description = "脚本模板响应")
public class DppScriptTemplateRespVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "项目编码")
    private String projectCode;

    @Schema(description = "任务类目ID")
    private Long catId;

    @Schema(description = "任务类目编码")
    private String catCode;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "责任人用户ID")
    private Long ownerUserId;

    @Schema(description = "联系电话")
    private String contactNumber;

    @Schema(description = "责任人姓名")
    private String ownerName;

    @Schema(description = "模板类型（1RDS、2Doris、3Hive、4Spark、5Flink、6Shell、7Python）")
    private String type;

    @Schema(description = "模板代码")
    private String content;

    @Schema(description = "模板参数JSON数组")
    private String parameters;

    @Schema(description = "模板描述")
    private String description;

    @Schema(description = "是否启用")
    private Boolean validFlag;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建人手机号")
    private String createPhone;

    @Schema(description = "创建人ID")
    private Long creatorId;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "修改人手机号")
    private String updatePhone;

    @Schema(description = "更新人ID")
    private Long updaterId;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "备注")
    private String remark;
}
