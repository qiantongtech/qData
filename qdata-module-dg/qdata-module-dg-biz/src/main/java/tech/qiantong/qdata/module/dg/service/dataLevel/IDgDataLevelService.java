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

package tech.qiantong.qdata.module.dg.service.dataLevel;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelSaveReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelPageReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataLevel.DgDataLevelDO;
/**
 * Data Level Service Interface
 *
 * @author qdata
 * @date 2026-04-03
 */
public interface IDgDataLevelService extends IService<DgDataLevelDO> {

    /**
     * Get data level paginated list
     *
     * @param pageReqVO Pagination request
     * @return Data level paginated list
     */
    PageResult<DgDataLevelDO> getDgDataLevelPage(DgDataLevelPageReqVO pageReqVO);

    /**
     * Create data level
     *
     * @param createReqVO Data level information
     * @return Data level ID
     */
    Long createDgDataLevel(DgDataLevelSaveReqVO createReqVO);

    /**
     * Update data level
     *
     * @param updateReqVO Data level information
     */
    int updateDgDataLevel(DgDataLevelSaveReqVO updateReqVO);

    /**
     * Delete data level
     *
     * @param idList Data level IDs
     */
    int removeDgDataLevel(Collection<Long> idList);

    /**
     * Get data level details
     *
     * @param id Data level ID
     * @return Data level
     */
    DgDataLevelDO getDgDataLevelById(Long id);

    /**
     * Get all data level list
     *
     * @return Data level list
     */
    List<DgDataLevelDO> getDgDataLevelList();

    /**
     * Get all data level Map
     *
     * @return Data level Map
     */
    Map<Long, DgDataLevelDO> getDgDataLevelMap();


    /**
     * Import data level data
     *
     * @param importExcelList Data level data list
     * @param isUpdateSupport Whether to update support, if exists then update data
     * @param operName Operator user
     * @return Result
     */
    String importDgDataLevel(List<DgDataLevelRespVO> importExcelList, boolean isUpdateSupport, String operName);

    List<DgDataLevelDO> getDgDataLevelListAll(DgDataLevelPageReqVO dgDataLevel);
}
