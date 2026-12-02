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

package tech.qiantong.qdata.module.da.service.assetchild.files;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.files.vo.DaAssetFilesPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.files.vo.DaAssetFilesRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.files.vo.DaAssetFilesSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.files.DaAssetFilesDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Asset - File Service Interface
 *
 * @author qdata
 * @date 2025-06-26
 */
public interface IDaAssetFilesService extends IService<DaAssetFilesDO> {

    /**
     * Get data asset file service page list
     *
     * @param pageReqVO page request
     * @return data asset file service page list
     */
    PageResult<DaAssetFilesDO> getDaAssetFilesPage(DaAssetFilesPageReqVO pageReqVO);

    /**
     * Create data asset file service
     *
     * @param createReqVO data asset file service info
     * @return data asset file service ID
     */
    Long createDaAssetFiles(DaAssetFilesSaveReqVO createReqVO);

    /**
     * Update data asset file service
     *
     * @param updateReqVO data asset file service info
     */
    int updateDaAssetFiles(DaAssetFilesSaveReqVO updateReqVO);

    /**
     * Delete data asset file service
     *
     * @param idList data asset file service ID list
     */
    int removeDaAssetFiles(Collection<Long> idList);

    /**
     * Get data asset file service details
     *
     * @param id data asset file service ID
     * @return data asset file service
     */
    DaAssetFilesDO getDaAssetFilesById(Long id);

    /**
     * Get all data asset file service list
     *
     * @return data asset file service list
     */
    List<DaAssetFilesDO> getDaAssetFilesList();

    /**
     * Get all data asset file service Map
     *
     * @return data asset file service Map
     */
    Map<Long, DaAssetFilesDO> getDaAssetFilesMap();


    /**
     * Import data asset file service data
     *
     * @param importExcelList data asset file service data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaAssetFiles(List<DaAssetFilesRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
