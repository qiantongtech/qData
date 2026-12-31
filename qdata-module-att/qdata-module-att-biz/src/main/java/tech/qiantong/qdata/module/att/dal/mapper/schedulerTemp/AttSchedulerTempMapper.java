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

package tech.qiantong.qdata.module.att.dal.mapper.schedulerTemp;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.module.att.controller.admin.schedulerTemp.vo.AttSchedulerTempPageReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.schedulerTemp.AttSchedulerTempDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;

/**
 * Scheduler Temp Mapper
 */
public interface AttSchedulerTempMapper extends BaseMapperX<AttSchedulerTempDO> {

    IPage<AttSchedulerTempDO> getAttSchedulerTempPage(Page<AttSchedulerTempDO> page,
                                                    @Param("params") AttSchedulerTempPageReqVO reqVO);
}
