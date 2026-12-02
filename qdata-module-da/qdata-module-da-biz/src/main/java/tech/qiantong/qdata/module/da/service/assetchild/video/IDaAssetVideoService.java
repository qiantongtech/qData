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

package tech.qiantong.qdata.module.da.service.assetchild.video;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.video.vo.DaAssetVideoPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.video.vo.DaAssetVideoReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.video.vo.DaAssetVideoRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.video.vo.DaAssetVideoSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.video.DaAssetVideoDO;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Asset - Video Data Service Interface
 *
 * @author qdata
 * @date 2025-04-14
 */
public interface IDaAssetVideoService extends IService<DaAssetVideoDO> {

    /**
     * Get data asset video data page list
     *
     * @param pageReqVO page request
     * @return data asset video data page list
     */
    PageResult<DaAssetVideoDO> getDaAssetVideoPage(DaAssetVideoPageReqVO pageReqVO);

    DaAssetVideoRespVO getDaAssetVideoByAssetId(Long assetId);

    /**
     * Create data asset video data
     *
     * @param createReqVO data asset video data info
     * @return data asset video data ID
     */
    Long createDaAssetVideo(DaAssetVideoSaveReqVO createReqVO);

    /**
     * Update data asset video data
     *
     * @param updateReqVO data asset video data info
     */
    int updateDaAssetVideo(DaAssetVideoSaveReqVO updateReqVO);

    /**
     * Delete data asset video data
     *
     * @param idList data asset video data ID list
     */
    int removeDaAssetVideo(Collection<Long> idList);

    /**
     * Get data asset video data details
     *
     * @param id data asset video data ID
     * @return data asset video data
     */
    DaAssetVideoDO getDaAssetVideoById(Long id);

    /**
     * Get all data asset video data list
     *
     * @return data asset video data list
     */
    List<DaAssetVideoDO> getDaAssetVideoList();

    /**
     * Get all data asset video data Map
     *
     * @return data asset video data Map
     */
    Map<Long, DaAssetVideoDO> getDaAssetVideoMap();


    /**
     * Import data asset video data
     *
     * @param importExcelList data asset video data list
     * @param isUpdateSupport whether to support update; if exists, update the data
     * @param operName operator user
     * @return result
     */
    String importDaAssetVideo(List<DaAssetVideoRespVO> importExcelList, boolean isUpdateSupport, String operName);

    void queryServiceForwarding(HttpServletResponse response, DaAssetVideoReqVO daAssetVideoReqVO);
}
