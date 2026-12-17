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

package tech.qiantong.qdata.module.dm.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.*;
import java.util.List;

/**
 * 物化方法 创建/修改 Request VO
 *
 * 用于 createMaterializedTable
 *
 * @author qdata
 * @date 2025-01-21
 */
@Schema(description = "物化方法 Request VO")
@Data
public class DmMaterializedMethodReqVO extends BaseEntity {

    @Schema(description = "模型ID列表", example = "[1, 2, 3]", required = true)
    @NotEmpty(message = "模型ID列表不能为空")
    private List<Long> modelId;

    @Schema(description = "数据源ID", example = "1", required = true)
    @NotNull(message = "数据源ID不能为空")
    private Long datasourceId;

    @Schema(description = "数据源名称", example = "DataSource1")
    @NotBlank(message = "数据源名称不能为空")
    @Size(max = 128, message = "数据源名称长度不能超过128个字符")
    private String datasourceName;

    /**
     * 后端流转，非前端传递字段
     */
    private String dbName;

    @Schema(description = "数据源类型", example = "MySQL")
    @NotBlank(message = "数据源类型不能为空")
    @Size(max = 32, message = "数据源类型长度不能超过32个字符")
    private String datasourceType;

    @Schema(description = "数据源配置(json字符串)", example = "{\"username\":\"root\",\"password\":\"123456\"}")
    private String datasourceConfig;

    @Schema(description = "IP地址", example = "192.168.1.1")
    private String ip;

    @Schema(description = "端口号", example = "3306")
    private Long port;

    /**  发布模式 1：删除重建  2：增量发布 */
    @NotBlank(message = "发布模式不能为空")
    @Pattern(regexp = "[12]", message = "发布模式只能为1或2")
    private String releaseMode;
}
