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

package tech.qiantong.qdata.module.mc.controller.admin.metadata.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

import java.util.Date;
import java.util.List;

/**
 * Metadata retrieval uniformly returns entities
 * For MC_DB / MC_TABLE / MC_COLUMN UNION ALL queries
 */
@Data
@Schema(description = "元数据检索结果")
public class McMetaSearchRespDTO extends PageParam {

    private static final long serialVersionUID = 1L;

    // ================== Basic logo ==================

    @Schema(description = "元数据ID")
    private Long id;

    @Schema(description = "元数据类型(DB-1 / TABLE-2 / COLUMN-3)")
    private String type;

    private Long datasourceId;

    private String dbType;

    private String name;

    private String status;


    private Date updateTime;

    private McDbRespVO mdDbDO;
    private McTableRespVO mdTableRespVO;
    private McColumnRespVO mdColumnDO;



    //Query parameters
    @TableField(exist = false)
    private String keyword;

    //Metadata type (DB-1/TABLE-2/COLUMN-3)
    @TableField(exist = false)
    private List<String> types;

    //Data source type
    @TableField(exist = false)
    private List<String> dbTypes;

    //Time
    @TableField(exist = false)
    private Date startTime;
    @TableField(exist = false)
    private Date endTime;

    /**
     * Whether to display on the portal: 0-not displayed, 1-displayed
     */
    @Schema(description = "是否在门户展示：0-不展示，1-展示", example = "0")
    private String portalVisible;

}
