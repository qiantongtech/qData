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

package tech.qiantong.qdata.quality.service.qa;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityTaskObjPageReqVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityTaskObjRespVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityTaskObjSaveReqVO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppQualityTaskObjDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Data quality task-audit object Service interface
 *
 * @author Chaos
 * @date 2025-07-21
 */
public interface IDppQualityTaskObjService extends IService<DppQualityTaskObjDO> {

    /**
     * Obtain data quality task-audit object paging list
     *
     * @param pageReqVO paging request
     * @return Data quality task-paginated list of audit objects
     */
    PageResult<DppQualityTaskObjDO> getDppQualityTaskObjPage(DppQualityTaskObjPageReqVO pageReqVO);

    /**
     * Create data quality task-audit object
     *
     * @param createReqVO Data quality task-audit object information
     * @return Data quality task-audit object number
     */
    Long createDppQualityTaskObj(DppQualityTaskObjSaveReqVO createReqVO);

    /**
     * Update data quality task-audit object
     *
     * @param updateReqVO Data quality task-audit object information
     */
    int updateDppQualityTaskObj(DppQualityTaskObjSaveReqVO updateReqVO);

    /**
     * Delete data quality task-audit object
     *
     * @param idList Data quality task-audit object number
     */
    int removeDppQualityTaskObj(Collection<Long> idList);

    /**
     * Obtain data quality task-audit object details
     *
     * @param id data quality task-audit object number
     * @return Data quality task-audit object
     */
    DppQualityTaskObjDO getDppQualityTaskObjById(Long id);

    List<DppQualityTaskObjDO> getDppQualityTaskObjList(String taskId);

    /**
     * Obtain all data quality tasks-audit object list
     *
     * @return Data quality task-audit object list
     */
    List<DppQualityTaskObjDO> getDppQualityTaskObjList();

    /**
     * Obtain all data quality tasks-audit object map
     *
     * @return Data quality task-audit object Map
     */
    Map<Long, DppQualityTaskObjDO> getDppQualityTaskObjMap();


    /**
     * Import data quality tasks-audit object data
     *
     * @param importExcelList Data quality task-audit object data list
     * @param isUpdateSupport Whether to update support, if it already exists, update the data
     * @param operName operating user
     * @return result
     */
    String importDppQualityTaskObj(List<DppQualityTaskObjRespVO> importExcelList, boolean isUpdateSupport, String operName);
}
