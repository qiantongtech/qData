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

package tech.qiantong.qdata.module.mdm.dal.dataobject.push;

import com.alibaba.fastjson2.JSONArray;
import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.common.core.domain.BaseEntity;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.utils.StringUtils;

/**
 * 主数据推送字段映射明细 DO 对象 MDM_PUSH_COLUMN_MAPPING
 *
 * @author FXB
 * @date 2026-05-22
 */
@Data
@TableName(value = "MDM_PUSH_COLUMN_MAPPING")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("MDM_PUSH_COLUMN_MAPPING_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MdmPushColumnMappingDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 推送id
     */
    private Long pushId;

    /**
     * 模型id
     */
    private Long modelId;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 实体模型字段id
     */
    private Long columnId;

    /**
     * qData 字段名
     */
    private String sourceColumn;

    /**
     * 下游字段名
     */
    private String targetColumn;

    /**
     * 转换规则;1:原值 2：标准字典转换;字典：mdm_push_column_mapping_transform_rule
     */
    private String transformRule;

    /**
     * 默认值
     */
    private String defaultValue;

    /**
     * 排序
     */
    private Long sortOrder;

    /**
     * 是否推送;0：否，1：是
     */
    private String pushFlag;

    /**
     * 是否有效;0：无效，1：有效
     */
    private Boolean validFlag;

    /**
     * 删除标志;1：已删除，0：未删除
     */
    @TableLogic
    private Boolean delFlag;

    /**
     * 描述
     */
    private String description;

    /**
     * 字典 josn
     */
    @TableField(exist = false)
    private String dicts;


    public DbColumn toDbColumn() {
        return DbColumn.builder().colName(this.sourceColumn).build();
    }

    /**
     * 获取字典json数组
     *
     * @return
     */
    public JSONArray getDictArr() {
        if (StringUtils.isNotBlank(this.dicts)) {
            try {
                return JSONArray.parse(dicts);
            } catch (Exception e) {
            }
        }
        return null;
    }
}
