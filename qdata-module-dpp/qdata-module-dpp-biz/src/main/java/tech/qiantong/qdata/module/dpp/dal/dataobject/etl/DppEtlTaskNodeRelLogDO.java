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

package tech.qiantong.qdata.module.dpp.dal.dataobject.etl;

import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.util.Objects;

/**
 * Data Integration Task Node Relation-Log DO - DPP_ETL_TASK_NODE_REL_LOG
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
@TableName(value = "DPP_ETL_TASK_NODE_REL_LOG")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Can be omitted for MySQL and similar databases.
// @KeySequence("DPP_ETL_TASK_NODE_REL_LOG_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DppEtlTaskNodeRelLogDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Project ID
     */
    private Long projectId;

    /**
     * Project code
     */
    private String projectCode;

    /**
     * Task ID
     */
    private Long taskId;

    /**
     * Task code
     */
    private String taskCode;

    /**
     * Task version
     */
    private Long taskVersion;

    /**
     * Pre-node ID
     */
    private Long preNodeId;

    /**
     * Pre-node code
     */
    private String preNodeCode;

    /**
     * Pre-node version
     */
    private Integer preNodeVersion;

    /**
     * Post-node ID
     */
    private Long postNodeId;

    /**
     * Post-node code
     */
    private String postNodeCode;

    /**
     * Post-node version
     */
    private Integer postNodeVersion;

    /**
     * Valid flag
     */
    private Boolean validFlag;

    /**
     * Delete flag
     */
    @TableLogic
    private Boolean delFlag;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DppEtlTaskNodeRelLogDO that = (DppEtlTaskNodeRelLogDO) o;
        return Objects.equals(preNodeCode, that.preNodeCode)
                && Objects.equals(preNodeVersion, that.preNodeVersion)
                && Objects.equals(postNodeCode, that.postNodeCode)
                && Objects.equals(postNodeVersion, that.postNodeVersion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(preNodeCode, preNodeVersion, postNodeCode, postNodeVersion);
    }
}
