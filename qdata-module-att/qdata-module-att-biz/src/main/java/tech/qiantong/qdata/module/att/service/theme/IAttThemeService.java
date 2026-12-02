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

package tech.qiantong.qdata.module.att.service.theme;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.theme.vo.AttThemePageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.theme.vo.AttThemeRespVO;
import tech.qiantong.qdata.module.att.controller.admin.theme.vo.AttThemeSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.theme.AttThemeDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Theme Service Interface
 *
 * @author qdata
 * @date 2025-01-20
 */
public interface IAttThemeService extends IService<AttThemeDO> {

    /**
     * Get Theme paginated list
     *
     *  pageReqVO Page request
     *  Theme paginated list
     */
    PageResult<AttThemeDO> getAttThemePage(AttThemePageReqVO pageReqVO);

    /**
     * Create Theme
     *
     *  createReqVO Theme info
     *  Theme ID
     */
    Long createAttTheme(AttThemeSaveReqVO createReqVO);

    /**
     * Update Theme
     *
     *  updateReqVO Theme info
     */
    int updateAttTheme(AttThemeSaveReqVO updateReqVO);

    /**
     * Delete Theme
     *
     *  idList Theme ID list
     */
    int removeAttTheme(Collection<Long> idList);

    /**
     * Get Theme details
     *
     *  id Theme ID
     *  Theme
     */
    AttThemeDO getAttThemeById(Long id);

    /**
     * Get all Theme list
     *
     *  Theme list
     */
    List<AttThemeDO> getAttThemeList();

    /**
     * Get all Theme Map
     *
     *  Theme Map
     */
    Map<Long, AttThemeDO> getAttThemeMap();


    /**
     * Import Theme data
     *
     *  importExcelList Theme data list
     * @param isUpdateSupport Whether update is supported; if already exists, update the data
     *  operName Operator
     *  Result
     */
    String importAttTheme(List<AttThemeRespVO> importExcelList, boolean isUpdateSupport, String operName);

    List<AttThemeDO> getAttThemeListByReqVO(AttThemePageReqVO attTheme);
}
