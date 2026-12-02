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

package tech.qiantong.qdata.module.dp.controller.admin.document.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <P>
 * Purpose: Standard Search Response VO
 * </p>
 *
 * @author: FXB
 * @create: 2025-08-22 10:08
 **/
@Data
public class DpDocumentSearchRespVO implements Serializable {

    private static final long serialVersionUID = -4634002019134354679L;

    /**
     * Data type 1: Standard, 2: Logical Model, 3: Data Element, 4: Code Table
     */
    private String dataType;

    /**
     * ID
     */
    private Long id;

    /**
     * Code
     */
    private String code;

    /**
     * Standard Name
     */
    private String name;

    /**
     * Category Name
     */
    private String catName;

    /**
     * Document standard type; 1-National Standard, 2-Industry Standard, 3-Local Standard, 4-Group Standard. Dictionary: dp_document_type
     */
    private String type;

    /**
     * Document status (Standard Status), Dictionary: dp_document_status
     */
    private String status;

    /**
     * Release Date
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date releaseDate;

    /**
     * Implementation Date
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date implementationDate;

    /**
     * File URL
     */
    private String fileUrl;

    /**
     * File Name
     */
    private String fileName;
}
