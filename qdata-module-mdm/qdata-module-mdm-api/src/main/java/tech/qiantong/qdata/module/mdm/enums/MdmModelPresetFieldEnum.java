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

package tech.qiantong.qdata.module.mdm.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 模型数据预制字段枚举
 * 这些字段由系统自动管理，用户不应直接操作
 *
 * @author qData
 */
@Getter
@AllArgsConstructor
public enum MdmModelPresetFieldEnum {

    /**
     * 主键ID
     */
    ID("MDM_ID", "主键ID", true, true, true),

    /**
     * 创建人ID
     */
    CREATOR_ID("CREATOR_ID", "创建人ID", true, false, false),

    /**
     * 创建人姓名
     */
    CREATE_BY("CREATE_BY", "创建人姓名", true, false, false),

    /**
     * 创建时间
     */
    CREATE_TIME("CREATE_TIME", "创建时间", true, false, false),

    /**
     * 更新人ID
     */
    UPDATOR_ID("UPDATE_ID", "更新人ID", false, true, false),

    /**
     * 更新人姓名
     */
    UPDATE_BY("UPDATE_BY", "更新人姓名", false, true, false),

    /**
     * 更新时间
     */
    UPDATE_TIME("UPDATE_TIME", "更新时间", false, true, false),

    /**
     * 是否有效;0：无效，1：有效
     */
    VALID_FLAG("STATUS", "状态", true, false, false),
    /**
     * 状态;0：停用，1：启用
     */
    STATUS("STATUS", "状态", true, false, false),

    /**
     * 数据来源;0：手工录入，1：导入
     */
    DATA_SOURCE("DATA_SOURCE", "数据来源", true, false, false),

    /**
     * 删除标志;0：未删除，1：已删除
     */
    DEL_FLAG("DEL_FLAG", "删除标志", false, false, true);

    /**
     * 字段名
     */
    private final String fieldName;

    /**
     * 字段描述
     */
    private final String description;

    /**
     * 是否在新增时自动设置
     */
    private final boolean autoSetOnCreate;

    /**
     * 是否在修改时自动设置
     */
    private final boolean autoSetOnUpdate;

    /**
     * 是否用于WHERE条件（如删除、查询）
     */
    private final boolean usedInWhereClause;

    /**
     * 获取所有预制字段名集合
     *
     * @return 预制字段名集合
     */
    public static Set<String> getAllPresetFieldNames() {
        return Arrays.stream(values())
                .map(MdmModelPresetFieldEnum::getFieldName)
                .collect(Collectors.toSet());
    }

    /**
     * 获取需要在新增时自动设置的字段名集合
     *
     * @return 字段名集合
     */
    public static Set<String> getAutoSetOnCreateFields() {
        return Arrays.stream(values())
                .filter(MdmModelPresetFieldEnum::isAutoSetOnCreate)
                .map(MdmModelPresetFieldEnum::getFieldName)
                .collect(Collectors.toSet());
    }

    /**
     * 获取需要在修改时自动设置的字段名集合
     *
     * @return 字段名集合
     */
    public static Set<String> getAutoSetOnUpdateFields() {
        return Arrays.stream(values())
                .filter(MdmModelPresetFieldEnum::isAutoSetOnUpdate)
                .map(MdmModelPresetFieldEnum::getFieldName)
                .collect(Collectors.toSet());
    }

    /**
     * 判断是否为预制字段
     *
     * @param fieldName 字段名
     * @return 是否为预制字段
     */
    public static boolean isPresetField(String fieldName) {
        return getAllPresetFieldNames().contains(fieldName);
    }

    /**
     * 根据字段名获取枚举
     *
     * @param fieldName 字段名
     * @return 枚举对象，不存在则返回null
     */
    public static MdmModelPresetFieldEnum getByFieldName(String fieldName) {
        return Arrays.stream(values())
                .filter(e -> e.getFieldName().equals(fieldName))
                .findFirst()
                .orElse(null);
    }
}
