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

package tech.qiantong.qdata.module.att.convert.resource;

import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionSaveReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionRespVO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import java.util.List;

public final class AttResourceFunctionConvert {

    public static final AttResourceFunctionConvert INSTANCE = new AttResourceFunctionConvert();

    private AttResourceFunctionConvert() {
    }

    public AttResourceFunctionDO convertToDO(AttResourceFunctionSaveReqVO reqVO) {
        return BeanUtils.toBean(reqVO, AttResourceFunctionDO.class);
    }

    public AttResourceFunctionRespVO convertToRespVO(AttResourceFunctionDO data) {
        return BeanUtils.toBean(data, AttResourceFunctionRespVO.class);
    }

    public List<AttResourceFunctionRespVO> convertToRespVOList(List<AttResourceFunctionDO> data) {
        return BeanUtils.toBean(data, AttResourceFunctionRespVO.class);
    }
}
