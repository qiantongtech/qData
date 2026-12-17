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

package tech.qiantong.qdata.module.dm.service.recentActivity.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivityPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivitySaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.recentActivity.DmRecentActivityDO;
import tech.qiantong.qdata.module.dm.dal.mapper.recentActivity.DmRecentActivityMapper;
import tech.qiantong.qdata.module.dm.service.recentActivity.IDmRecentActivityService;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/** 最近动态记录与基础增删改查实现，写操作沿用调用方事务。 */
@Service
@Validated
@Transactional(rollbackFor = Exception.class)
public class DmRecentActivityServiceImpl extends ServiceImpl<DmRecentActivityMapper, DmRecentActivityDO>
        implements IDmRecentActivityService {
    private static final int MAX_DESCRIPTION_LENGTH = 512;

    @Resource
    private DmRecentActivityMapper mapper;

    @Override
    public Long recordActivity(DmRecentActivitySaveReqVO reqVO) {
        Long operatorId = reqVO.getCreatorId();
        String operatorName = reqVO.getCreateBy();
        // 当前登录人优先；后台任务无登录上下文时保留调用方显式传入的操作人。
        try {
            operatorId = SecurityUtils.getUserId();
            operatorName = SecurityUtils.getLoginUser().getUser().getNickName();
        } catch (Exception ignored) {
            // 未提供操作人时保留为空，不伪造用户名。
        }
        // 描述与审计字段使用同一个实际操作人，页面可直接展示完整动态描述。
        String description = (StringUtils.isBlank(operatorName) ? "" : operatorName) + reqVO.getDescription();
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            int end = MAX_DESCRIPTION_LENGTH;
            if (Character.isHighSurrogate(description.charAt(end - 1))) end--;
            description = description.substring(0, end);
        }
        reqVO.setDescription(description);
        Date now = new Date();
        reqVO.setCreatorId(operatorId);
        reqVO.setCreateBy(operatorName);
        reqVO.setCreateTime(now);
        reqVO.setUpdatorId(operatorId);
        reqVO.setUpdateBy(operatorName);
        reqVO.setUpdateTime(now);
        return createDmRecentActivity(reqVO);
    }

    @Override
    public PageResult<DmRecentActivityDO> getDmRecentActivityPage(DmRecentActivityPageReqVO reqVO) {
        return mapper.selectPage(reqVO);
    }

    @Override
    public List<DmRecentActivityDO> getLatestDmRecentActivity(int limit) {
        return mapper.selectPage(new Page<DmRecentActivityDO>(1, limit, false),
                Wrappers.lambdaQuery(DmRecentActivityDO.class)
                        .eq(DmRecentActivityDO::getValidFlag, true)
                        .orderByDesc(DmRecentActivityDO::getCreateTime)
                        .orderByDesc(DmRecentActivityDO::getId)).getRecords();
    }

    @Override
    public DmRecentActivityDO getDmRecentActivityById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public Long createDmRecentActivity(DmRecentActivitySaveReqVO reqVO) {
        DmRecentActivityDO data = BeanUtils.toBean(reqVO, DmRecentActivityDO.class);
        data.setId(null);
        if (data.getValidFlag() == null) {
            data.setValidFlag(true);
        }
        data.setDelFlag(false);
        if (mapper.insert(data) <= 0 || data.getId() == null) {
            throw new ServiceException("保存最近动态失败");
        }
        return data.getId();
    }

    @Override
    public int updateDmRecentActivity(DmRecentActivitySaveReqVO reqVO) {
        if (reqVO.getId() == null || mapper.selectById(reqVO.getId()) == null) {
            throw new ServiceException("最近动态不存在");
        }
        DmRecentActivityDO data = BeanUtils.toBean(reqVO, DmRecentActivityDO.class);
        data.setCreatorId(null);
        data.setCreateBy(null);
        data.setCreateTime(null);
        return mapper.updateById(data);
    }

    @Override
    public int removeDmRecentActivity(Collection<Long> ids) {
        return mapper.deleteBatchIds(ids);
    }
}
