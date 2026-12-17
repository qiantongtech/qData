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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityColumnRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedColumnRespVO;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 逻辑模型 Response VO 对象 DM_MODEL
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "逻辑模型 Response VO")
@Data
public class DmModelRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "版本号")
    @Schema(description = "版本号", example = "")
    private Long version;

    @Excel(name = "模型编码", readConverterExp = "逻=辑表名")
    @Schema(description = "模型编码", example = "")
    private String modelName;

    @Excel(name = "模型名称", readConverterExp = "中=文名称")
    @Schema(description = "模型名称", example = "")
    private String modelComment;

    @Excel(name = "数据源id")
    @Schema(description = "数据源id", example = "")
    private Long datasourceId;

    @Excel(name = "数据库类型")
    @Schema(description = "数据库类型", example = "")
    private String dbType;

    @Excel(name = "数据库名称")
    @Schema(description = "数据库名称", example = "")
    private String dbName;

    @Excel(name = "模式名")
    @Schema(description = "模式名;可空", example = "")
    private String schemaName;

    @Excel(name = "表类型;DIM:维度逻辑表 DWD: 事实逻辑表 DWS:汇总逻辑表", readConverterExp = "不=添加字典，使用DM_DATA_LAYER,表=")
    @Schema(description = "表类型;DIM:维度逻辑表 DWD: 事实逻辑表 DWS:汇总逻辑表", example = "")
    private String tableType;

    @Excel(name = "来源系统ID")
    @Schema(description = "来源系统ID", example = "")
    private Long sourceSystemId;

    @Excel(name = "数据板块ID")
    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Excel(name = "所属主题域id")
    @Schema(description = "所属主题域id", example = "")
    private Long themeDomainId;

    @Excel(name = "所属主题域层级编码")
    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Excel(name = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type")
    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    private String entityType;

    @Excel(name = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type")
    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    private String objType;

    @Excel(name = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type")
    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    private String businessType;

    @Excel(name = "实体ID")
    @Schema(description = "实体ID", example = "")
    private Long entityId;

    @Excel(name = "数据时效;1:天（T+1）2：小时（T+h） 3：分钟（T+h）；字典：dm_model_data_timeliness", readConverterExp = "T=+1")
    @Schema(description = "数据时效;1:天（T+1）2：小时（T+h） 3：分钟（T+h）；字典：dm_model_data_timeliness", example = "")
    private String dataTimeliness;

    @Excel(name = "表名大小写;1：大写 2：小写；字典：dm_model_table_case")
    @Schema(description = "表名大小写;1：大写 2：小写；字典：dm_model_table_case", example = "")
    private String tableCase;

    @Excel(name = "联系人", readConverterExp = "负=责人")
    @Schema(description = "联系人", example = "")
    private String contact;

    @Schema(description = "负责人姓名", example = "")
    private String ownerName;

    @Excel(name = "联系电话")
    @Schema(description = "联系电话", example = "")
    private String contactNumber;

    @Schema(description = "负责人电话", example = "")
    private String ownerPhone;

    @Excel(name = "表命名规范，自动拼接后的表名")
    @Schema(description = "表命名规范，自动拼接后的表名", example = "")
    private String tableNameNotation;

    @Excel(name = "状态;0:未发布，1:已发布")
    @Schema(description = "状态;0:未发布，1:已发布", example = "")
    private String status;

    @Schema(description = "发布状态：1未发布、2创建中、3成功、4失败")
    private String releaseStatus;

    @Excel(name = "是否有效;0：无效，1：有效")
    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志;1：已删除，0：未删除")
    @Schema(description = "删除标志;1：已删除，0：未删除", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Schema(description = "创建人姓名", example = "")
    private String creatorName;

    @Schema(description = "创建人电话", example = "")
    private String creatorPhone;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Schema(description = "更新人联系方式", example = "")
    private String updateUserPhoneNumber;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

    @Excel(name = "标准信息登记表id")
    @Schema(description = "标准信息登记表id", example = "")
    private Long documentId;

    @Schema(description = "字段数量")
    private Long columnCount;

    @Schema(description = "板块名称")
    private String dataSectionName;

    @Schema(description = "板块图标")
    private String dataSectionIcon;

    @Schema(description = "主题域名称")
    private String themeDomainName;

    @Schema(description = "业务实体名称")
    private String entityName;


    /*标准信息登记所需字段开始*/
    @Schema(description = "标准信息名称")
    private String documentName;

    @Schema(description = "标准信息编码")
    private String documentCode;

    @Schema(description = "标准信息类型")
    private String documentType;
    /*标准信息登记所需字段结束*/

    /*汇总表所需字段开始*/
    @Schema(description = "统计粒度,列表是名称多个以逗号隔开,详情是json字符串数组格式如下 [\"id\":1,\"name\":\"xxx\"]")
    private String statisticsStr;

    @Schema(description = "指标数量")
    private Long metricCount;

    @Schema(description = "粒度字段列表")
    private List<DmEntityColumnRespVO> statisticsColumnList;

    @Schema(description = "派生字段")
    private List<DmMetricDerivedColumnRespVO> metricColumnList;
    /*汇总表所需字段结束*/
}
