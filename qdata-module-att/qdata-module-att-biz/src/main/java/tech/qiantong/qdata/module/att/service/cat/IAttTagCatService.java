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

package tech.qiantong.qdata.module.att.service.cat;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTagCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTagCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTagCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttTagCatDO;

import java.util.List;
import java.util.Map;

/**
 * Tag Category Management Service Interface
 *
 * @author qdata
 * @date 2025-07-11
 */
public interface IAttTagCatService extends IService<AttTagCatDO> {

    /**
     * Get tag category management paginated list
     *
     * @param pageReqVO Page request
     * @return Tag category management paginated list
     */
    PageResult<AttTagCatDO> getAttTagCatPage(AttTagCatPageReqVO pageReqVO);

    /**
     * Create tag category management
     *
     * @param createReqVO Tag category management info
     * @return Tag category management ID
     */
    Long createAttTagCat(AttTagCatSaveReqVO createReqVO);

    /**
     * Update tag category management
     *
     * @param updateReqVO Tag category management info
     */
    int updateAttTagCat(AttTagCatSaveReqVO updateReqVO);

    /**
     * Delete tag category management
     *
     * @param idList Tag category management ID
     */
//    int removeAttTagCat(Collection<Long> idList);

    /**
     * Get tag category management details
     *
     * @param id Tag category management ID
     * @return Tag category management
     */
    AttTagCatDO getAttTagCatById(Long id);

    /**
     * Get all tag category management list
     *
     * @return Tag category management list
     */
    List<AttTagCatDO> getAttTagCatList();

    /**
     * Get all tag category management Map
     *
     * @return Tag category management Map
     */
    Map<Long, AttTagCatDO> getAttTagCatMap();


    /**
     * Import tag category management data
     *
     * @param importExcelList Tag category management data list
     * @param isUpdateSupport Whether to support updates; if already exists, update the data
     * @param operName Operating user
     * @return Result
     */
    String importAttTagCat(List<AttTagCatRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Get all data tag category management list
     *
     * @return Data tag category management list
     */
    List<AttTagCatDO> getAttTagCatLIst(AttTagCatPageReqVO attTagCat);

    /**
     * Generate code
     *
     * @param parentId
     * @param parentCode
     * @return
     */
    String createCode(Long parentId, String parentCode);

    /**
     * Change all codes under specified pid
     *
     * @param pid
     */
    void changeCodeByPid(Long pid, String parentCode);

    Integer removeAttTagCat(Long id);

}
