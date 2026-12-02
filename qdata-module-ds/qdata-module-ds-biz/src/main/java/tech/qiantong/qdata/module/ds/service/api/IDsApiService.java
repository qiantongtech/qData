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

package tech.qiantong.qdata.module.ds.service.api;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.ds.controller.admin.api.vo.*;
import tech.qiantong.qdata.module.ds.dal.dataobject.api.DsApiDO;
import tech.qiantong.qdata.module.ds.dal.dataobject.api.SqlParseDto;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * API service service interface
 *
 * @author lhs
 * @date 2025-02-12
 */
public interface IDsApiService extends IService<DsApiDO> {

    /**
     * Returns a paginated API service list.
     *
     * @param pageReqVO pagination request
     * @return the paginated API service list
     */
    PageResult<DsApiDO> getDsApiPage(DsApiPageReqVO pageReqVO);

    /**
     * Creates an API service.
     *
     * @param createReqVO API service information
     * @return the API service ID
     */
    Long createDsApi(DsApiSaveReqVO createReqVO);

    /**
     * Updates an API service.
     *
     * @param updateReqVO API service information
     */
    int updateDsApi(DsApiSaveReqVO updateReqVO);

    /**
     * Deletes an API service.
     *
     * @param idList API service IDs
     */
    int removeDsApi(Collection<Long> idList);

    /**
     * Returns API service details.
     *
     * @param id API service ID
     * @return the API service
     */
    DsApiDO getDsApiById(Long id);

    /**
     * Returns all API services.
     *
     * @return the API service list
     */
    List<DsApiDO> getDsApiList();

    /**
     * Returns all API services as a map.
     *
     * @return API services as a map
     */
    Map<Long, DsApiDO> getDsApiMap();


    /**
     * Imports API service data.
     *
     * @param importExcelList API service data list
     * @param isUpdateSupport whether existing records should be updated
     * @param operName operator
     * @return the result
     */
    String importDsApi(List<DsApiRespVO> importExcelList, boolean isUpdateSupport, String operName);


    SqlParseVo sqlParse(SqlParseDto sqlParseDto);


    Object serviceTesting(DsApiDO dataApi);


    AjaxResult saveDataApi(DsApiDO dataApi);


    AjaxResult updateDataApi(DsApiDO dataApi);


    void releaseDataApi(String id,Long updateId, String updateBy);

    void cancelDataApi(String id,Long updateId, String updateBy);

    DsApiDO repeatFlag(JSONObject jsonObject);

    void queryServiceForwarding(HttpServletResponse response, DsApiReqVO dsApiReqVO);
}
