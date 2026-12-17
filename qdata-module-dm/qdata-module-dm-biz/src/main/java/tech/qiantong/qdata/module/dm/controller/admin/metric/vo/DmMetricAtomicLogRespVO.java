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

package tech.qiantong.qdata.module.dm.controller.admin.metric.vo;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/** 指标-原子指标-日志 响应 */
@Data
@Schema(description = "指标-原子指标-日志 Response VO")
public class DmMetricAtomicLogRespVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "由日志表字段组装的基本信息版本详情（非数据库字段）")
    private JSONObject snapshot;

    @Schema(description = "操作人")
    private String operatorName;

    @Schema(description = "操作人联系电话")
    private String operatorPhone;


    @Schema(description = "ID")
    private Long id;

    @Schema(description = "原子指标ID")
    private Long atomicId;

    @Schema(description = "版本号")
    private Integer version;

    @Schema(description = "中文名称")
    private String name;

    @Schema(description = "英文名称")
    private String engName;

    @Schema(description = "数据板块ID")
    private Long dataSectionId;

    @Schema(description = "数据板块名称")
    private String dataSectionName;

    @Schema(description = "板块图标")
    private String dataSectionIcon;

    @Schema(description = "所属主题域ID")
    private Long themeDomainId;

    @Schema(description = "主题域名称")
    private String themeDomainName;

    @Schema(description = "所属主题域层级编码")
    private String themeDomainCode;

    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type")
    private String entityType;

    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type")
    private String objType;

    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type")
    private String businessType;

    @Schema(description = "实体ID")
    private Long entityId;

    @Schema(description = "业务实体名称")
    private String entityName;

    @Schema(description = "业务实体英文名称")
    private String entityEngName;

    @Schema(description = "负责人ID")
    private Long ownerUserId;

    @Schema(description = "负责人名称")
    private String ownerUserName;

    @Schema(description = "联系电话")
    private String ownerUserContactNumber;

    @Schema(description = "数据时效;1:天（T+1）2：小时（T+h） 3：分钟（T+h）；字典：dm_model_data_timeliness")
    private String dataTimeliness;

    @Schema(description = "逻辑模型ID（来源逻辑表ID）")
    private Long modelId;

    @Schema(description = "来源逻辑表编码")
    private String modelName;

    @Schema(description = "来源逻辑表中文名称")
    private String modelComment;

    @Schema(description = "表命名规范，自动拼接后的表名")
    private String tableNameNotation;

    @Schema(description = "聚合方式;count():计算 count(distinct):去重计数 sum():求和 max():最大值 min():最小值 avg():平均值；字典：dm_metric_atomic_aggregate_fun")
    private String aggregateFun;

    @Schema(description = "计算字段ID")
    private Long calculateColumnId;

    @Schema(description = "计算字段")
    private String calculateColumn;

    @Schema(description = "指标表达式")
    private String exoression;

    @Schema(description = "统计时间字段ID")
    private Long timeColumnId;

    @Schema(description = "统计时间字段")
    private String timeColumn;

    @Schema(description = "数据类型")
    private String dataType;

    @Schema(description = "度量单位类型ID")
    private Long unitTypeId;

    @Schema(description = "度量单位类型编码")
    private String unitTypeCode;

    @Schema(description = "度量单位ID")
    private Long unitId;

    @Schema(description = "度量单位编码")
    private String unitCode;

    @Schema(description = "度量单位名称")
    private String unitName;

    @Schema(description = "指标口径")
    private String caliber;

    @Schema(description = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type")
    private String updateType;

    @Schema(description = "变更说明")
    private String updateMsg;

    @Schema(description = "是否有效;0：无效，1：有效")
    private String validFlag;

    @Schema(description = "删除标志;1：已删除，0：未删除")
    private Boolean delFlag;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建人id")
    private Long creatorId;

    @Schema(description = "创建人手机号")
    private String createUserContactNumber;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新人id")
    private Long updaterId;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "备注")
    private String remark;
}
