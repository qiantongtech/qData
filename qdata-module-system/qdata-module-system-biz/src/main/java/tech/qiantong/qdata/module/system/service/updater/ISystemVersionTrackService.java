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

package tech.qiantong.qdata.module.system.service.updater;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.system.controller.admin.updater.vo.SystemVersionTrackRespVO;
import tech.qiantong.qdata.module.system.controller.admin.updater.vo.SystemVersionTrackSaveReqVO;
import tech.qiantong.qdata.module.system.controller.admin.updater.vo.SystemVersionTrackPageReqVO;
import tech.qiantong.qdata.module.system.dal.dataobject.updater.SystemVersionTrackDO;
/**
 * 版本跟踪Service interface
 *
 * @author qdata
 * @date 2026-08-12
 */
public interface ISystemVersionTrackService extends IService<SystemVersionTrackDO> {

    /**
     * Get 版本跟踪 paginated list
     *
     * @param pageReqVO paging request
     * @return 版本跟踪paginated list
     */
    PageResult<SystemVersionTrackDO> getSystemVersionTrackPage(SystemVersionTrackPageReqVO pageReqVO);

    /**
     * Create 版本跟踪
     *
     * @param createReqVO 版本跟踪 information
     * @return 版本跟踪 number
     */
    Long createSystemVersionTrack(SystemVersionTrackSaveReqVO createReqVO);

    /**
     * Update 版本跟踪
     *
     * @param updateReqVO 版本跟踪 information
     */
    int updateSystemVersionTrack(SystemVersionTrackSaveReqVO updateReqVO);

    /**
     * Delete 版本跟踪
     *
     * @param idList 版本跟踪number
     */
    int removeSystemVersionTrack(Collection<Long> idList);

    /**
     * Get 版本跟踪 details
     *
     * @param id 版本跟踪 number
     * @return 版本跟踪
     */
    SystemVersionTrackDO getSystemVersionTrackById(Long id);

    /**
     * Get the list of all 版本跟踪
     *
     * @return 版本跟踪 list
     */
    List<SystemVersionTrackDO> getSystemVersionTrackList();

    /**
     * Get all 版本跟踪 Map
     *
     * @return 版本跟踪 Map
     */
    Map<Long, SystemVersionTrackDO> getSystemVersionTrackMap();


    /**
     * Import 版本跟踪 data
     *
     * @param importExcelList 版本跟踪data list
     * @param isUpdateSupport Whether to update support, if it already exists, update the data
     * @param operName operating user
     * @return result
     */
    String importSystemVersionTrack(List<SystemVersionTrackRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
