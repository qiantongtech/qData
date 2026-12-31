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

package tech.qiantong.qdata.module.att.dal.dataobject.resource;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 资源版本 DO 对象 ATT_RESOURCE_VERSION
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("ATT_RESOURCE_VERSION")
public class AttResourceVersionDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 资源ID */
    private Long resourceId;

    /** 版本号 */
    private Integer versionNo;

    /** 文件名 */
    private String fileName;

    /** 存储路径 */
    private String storagePath;

    /** 文件大小（字节） */
    private Long fileSize;

    /** SHA-256 摘要 */
    private String sha256;

    /** 主类名 */
    private String mainClass;

    /** 版本状态 */
    private String status;

    /** 版本说明 */
    private String changeNote;

    /** 是否启用 */
    private Boolean validFlag;

    @TableLogic
    private Boolean delFlag;

    private String fileType;

    private String fileSource;

}
