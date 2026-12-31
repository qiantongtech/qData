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

package tech.qiantong.qdata.module.att.service.resource;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRefPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRefSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import javax.validation.Valid;
import java.util.Collection;

/**
 * 资源任务引用 Service 接口
 */
public interface IAttResourceRefService extends IService<AttResourceRefDO> {

    PageResult<AttResourceRefDO> getAttResourceRefPage(AttResourceRefPageReqVO pageReqVO);

    AttResourceRefDO getAttResourceRefById(Long id);

    Long createAttResourceRef(@Valid AttResourceRefSaveReqVO createReqVO);

    int updateAttResourceRef(@Valid AttResourceRefSaveReqVO updateReqVO);

    int removeAttResourceRef(Collection<Long> ids);
}
