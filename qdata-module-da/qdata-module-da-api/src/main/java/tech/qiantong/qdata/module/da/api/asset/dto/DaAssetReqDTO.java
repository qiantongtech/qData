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

package tech.qiantong.qdata.module.da.api.asset.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 数据资产 DTO 对象 DA_ASSET
 *
 * @author lhs
 * @date 2025-01-21
 */
@Data
public class DaAssetReqDTO extends PageParam {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 资产名称 */
    private String name;

    @Schema(description = "资产类型", example = "")
    private String type;

    /** 类目编码 */
    private String catCode;

    /**
     * 表类型;1:明细表 2:汇总表 3:维度表 4:应用表
     */
    private String tableType;
    /**
     * 数仓分层id
     */
    private Long dataLayerId;
    /** 数据板块 ID */
    private Long dataSectionId;
    /**
     * 业务分类id;只有表类型为非应用表是才有值
     */
    private Long businessCategoryId;
    /**
     * 业务分类层级编码
     */
    private String businessCategoryCode;
    /**
     * 数据分域id;只有表类型为非应用表是才有值
     */
    private Long dataDomainId;
    /**
     * 所属主题id（主题规划）;只有表类型为应用表是才有值
     */
    private Long themeDomainId;
    /**
     * 所属主题层级编码
     */
    private String themeDomainCode;
    /**
     * 表名大小写;1：大写 2：小写
     */
    private String tableCase;

    /**
     * 元数据表id
     */
    private Long tableId;

    /**
     * 元数据文件id
     */
    private Long fileId;

    /** 数据连接id */
    private Long datasourceId;

    /** 表名称 */
    private String tableName;

    /** 表描述 */
    private String tableComment;

    /** 数据量 */
    private Long dataCount;

    /** 字段量 */
    private Long fieldCount;

    /** 数据时效（字典 dm_model_data_timeliness） */
    private String dataTimeliness;

    /** 统计粒度（逗号分隔的实体ID） */
    private String statisticsGranularity;

    /** 来源;1:数据发现；2:数据模型； */
    private String source;

    /** 状态 */
    private String status;

    /** 描述 */
    private String description;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    private Boolean delFlag;

    @TableField(exist = false)
    /** 模型ID */
    private Long modelId;




}
