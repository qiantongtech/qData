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

package tech.qiantong.qdata.module.system.convert.updater;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.system.controller.admin.updater.vo.SystemVersionTrackPageReqVO;
import tech.qiantong.qdata.module.system.controller.admin.updater.vo.SystemVersionTrackRespVO;
import tech.qiantong.qdata.module.system.controller.admin.updater.vo.SystemVersionTrackSaveReqVO;
import tech.qiantong.qdata.module.system.dal.dataobject.updater.SystemVersionTrackDO;

/**
 * 版本跟踪 Convert
 *
 * @author qdata
 * @date 2026-08-12
 */
@Mapper
public interface SystemVersionTrackConvert {
    SystemVersionTrackConvert INSTANCE = Mappers.getMapper(SystemVersionTrackConvert.class);

    /**
     * PageReqVO converted to DO
     * @param systemVersionTrackPageReqVO request parameters
     * @return SystemVersionTrackDO
     */
     SystemVersionTrackDO convertToDO(SystemVersionTrackPageReqVO systemVersionTrackPageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param systemVersionTrackSaveReqVO Save request parameters
     * @return SystemVersionTrackDO
     */
     SystemVersionTrackDO convertToDO(SystemVersionTrackSaveReqVO systemVersionTrackSaveReqVO);

    /**
     * DO to RespVO
     * @param systemVersionTrackDO entity object
     * @return SystemVersionTrackRespVO
     */
     SystemVersionTrackRespVO convertToRespVO(SystemVersionTrackDO systemVersionTrackDO);

    /**
     * DOList to RespVOList
     * @param systemVersionTrackDOList entity object list
     * @return List<SystemVersionTrackRespVO>
     */
     List<SystemVersionTrackRespVO> convertToRespVOList(List<SystemVersionTrackDO> systemVersionTrackDOList);
}
