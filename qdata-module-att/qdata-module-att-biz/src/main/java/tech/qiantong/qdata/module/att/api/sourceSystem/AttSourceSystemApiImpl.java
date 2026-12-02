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

package tech.qiantong.qdata.module.att.api.sourceSystem;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.api.sourceSystem.dto.AttSourceSystemRespDTO;
import tech.qiantong.qdata.module.att.api.sourceSystem.service.IAttSourceSystemApiService;
import tech.qiantong.qdata.module.att.dal.dataobject.sourceSystem.AttSourceSystemDO;
import tech.qiantong.qdata.module.att.service.sourceSystem.IAttSourceSystemService;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Source System API Implementation
 *
 * @author qdata
 * @date 2026-04-30
 */
@Slf4j
@Service
public class AttSourceSystemApiImpl implements IAttSourceSystemApiService {

    @Resource
    private IAttSourceSystemService attSourceSystemService;

    @Override
    public List<AttSourceSystemRespDTO> getValidSourceSystems() {
        // Get all valid source systems
        List<AttSourceSystemDO> validSourceSystems = attSourceSystemService.getAttSourceSystemListByValidFlag(true);

        // Convert to DTO objects
        return validSourceSystems.stream()
                .map(sourceSystem -> BeanUtils.toBean(sourceSystem, AttSourceSystemRespDTO.class))
                .collect(Collectors.toList());
    }
}
