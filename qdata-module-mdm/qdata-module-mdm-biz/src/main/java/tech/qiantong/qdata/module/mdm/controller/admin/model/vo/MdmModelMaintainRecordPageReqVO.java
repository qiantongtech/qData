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

package tech.qiantong.qdata.module.mdm.controller.admin.model.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 实体模型-维护记录 Request VO 对象 MDM_MODEL_MAINTAIN_RECORD
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "实体模型-维护记录 Request VO")
@Data
public class MdmModelMaintainRecordPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;
    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Schema(description = "模型编码", example = "")
    private String modelCode;

    @Schema(description = "维护类型;1：手工维护 2:Excel导入 3:接口采集;字典：mdm_model_maintain_type", example = "")
    private String maintainType;

    @Schema(description = "维护人", example = "")
    private String maintainBy;

    @Schema(description = "维护时间", example = "")
    private Date maintainTime;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;


    @Schema(description = "描述", example = "")
    private String description;


}
