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

package tech.qiantong.qdata.module.dg.service.sensitiveLevel.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dg.controller.admin.sensitiveLevel.vo.DgSensitiveLevelPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.sensitiveLevel.vo.DgSensitiveLevelSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.sensitiveLevel.DgSensitiveLevelDO;
import tech.qiantong.qdata.module.dg.dal.mapper.sensitiveLevel.DgSensitiveLevelMapper;
import tech.qiantong.qdata.module.dg.service.sensitiveLevel.IDgSensitiveLevelService;

import javax.annotation.Resource;
import java.util.Collection;

/**
 * Sensitive Level Service Business Layer Processing
 *
 * @author Chaos
 * @date 2025-01-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DgSensitiveLevelServiceImpl extends ServiceImpl<DgSensitiveLevelMapper, DgSensitiveLevelDO> implements IDgSensitiveLevelService {
    @Resource
    private DgSensitiveLevelMapper mapper;

    @Override
    public PageResult<DgSensitiveLevelDO> getDgSensitiveLevelPage(DgSensitiveLevelPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDgSensitiveLevel(DgSensitiveLevelSaveReqVO createReqVO) {
        DgSensitiveLevelDO dictType = BeanUtils.toBean(createReqVO, DgSensitiveLevelDO.class);
        mapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDgSensitiveLevel(DgSensitiveLevelSaveReqVO updateReqVO) {
        // Related validation

        // Update sensitive level
        DgSensitiveLevelDO updateObj = BeanUtils.toBean(updateReqVO, DgSensitiveLevelDO.class);
        return mapper.updateById(updateObj);
    }

    @Override
    public int removeDgSensitiveLevel(Collection<Long> idList) {
        // Batch delete sensitive levels
        return mapper.deleteBatchIds(idList);
    }

    @Override
    public DgSensitiveLevelDO getDgSensitiveLevelById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public Boolean updateStatus(Long id, Long status) {
        return this.update(Wrappers.lambdaUpdate(DgSensitiveLevelDO.class)
                .eq(DgSensitiveLevelDO::getId, id)
                .set(DgSensitiveLevelDO::getOnlineFlag, status));
    }
}
