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

package tech.qiantong.qdata.module.da.service.assetchild.gis;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.gis.vo.DaAssetGisPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.gis.vo.DaAssetGisReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.gis.vo.DaAssetGisRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.gis.vo.DaAssetGisSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.gis.DaAssetGisDO;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Asset - Geospatial Service Interface
 *
 * @author qdata
 * @date 2025-04-14
 */
public interface IDaAssetGisService extends IService<DaAssetGisDO> {

    /**
     * Get data asset geospatial service page list
     *
     * @param pageReqVO page request
     * @return data asset geospatial service page list
     */
    PageResult<DaAssetGisDO> getDaAssetGisPage(DaAssetGisPageReqVO pageReqVO);

    DaAssetGisRespVO getDaAssetGisByAssetId(Long assetId);

    /**
     * Create data asset geospatial service
     *
     * @param createReqVO data asset geospatial service info
     * @return data asset geospatial service ID
     */
    Long createDaAssetGis(DaAssetGisSaveReqVO createReqVO);

    /**
     * Update data asset geospatial service
     *
     * @param updateReqVO data asset geospatial service info
     */
    int updateDaAssetGis(DaAssetGisSaveReqVO updateReqVO);

    /**
     * Delete data asset geospatial service
     *
     * @param idList data asset geospatial service ID list
     */
    int removeDaAssetGis(Collection<Long> idList);

    /**
     * Get data asset geospatial service details
     *
     * @param id data asset geospatial service ID
     * @return data asset geospatial service
     */
    DaAssetGisDO getDaAssetGisById(Long id);

    /**
     * Get all data asset geospatial service list
     *
     * @return data asset geospatial service list
     */
    List<DaAssetGisDO> getDaAssetGisList();

    /**
     * Get all data asset geospatial service Map
     *
     * @return data asset geospatial service Map
     */
    Map<Long, DaAssetGisDO> getDaAssetGisMap();


    /**
     * Import data asset geospatial service data
     *
     * @param importExcelList data asset geospatial service data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaAssetGis(List<DaAssetGisRespVO> importExcelList, boolean isUpdateSupport, String operName);

    void queryServiceForwarding(HttpServletResponse response, DaAssetGisReqVO daAssetGisReqVO);
}
