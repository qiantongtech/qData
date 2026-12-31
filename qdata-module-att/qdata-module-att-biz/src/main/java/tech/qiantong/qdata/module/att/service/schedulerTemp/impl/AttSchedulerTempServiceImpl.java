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

package tech.qiantong.qdata.module.att.service.schedulerTemp.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.controller.admin.schedulerTemp.vo.AttSchedulerTempPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.schedulerTemp.vo.AttSchedulerTempSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.schedulerTemp.AttSchedulerTempDO;
import tech.qiantong.qdata.module.att.dal.mapper.schedulerTemp.AttSchedulerTempMapper;
import tech.qiantong.qdata.module.att.service.schedulerTemp.IAttSchedulerTempService;
import tech.qiantong.qdata.mybatis.core.util.MyBatisUtils;

import javax.annotation.Resource;
import java.util.Collection;

/**
 * Scheduler Temp Service Business Layer Processing
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class AttSchedulerTempServiceImpl extends ServiceImpl<AttSchedulerTempMapper, AttSchedulerTempDO> implements IAttSchedulerTempService {

    @Resource
    private AttSchedulerTempMapper attSchedulerTempMapper;

    @Override
    public PageResult<AttSchedulerTempDO> getAttSchedulerTempPage(AttSchedulerTempPageReqVO pageReqVO) {
        IPage<AttSchedulerTempDO> mpPage = attSchedulerTempMapper.getAttSchedulerTempPage(
                MyBatisUtils.buildPage(pageReqVO), pageReqVO);
        return new PageResult<>(mpPage.getRecords(), mpPage.getTotal());
    }

    @Override
    public Long createAttSchedulerTemp(AttSchedulerTempSaveReqVO createReqVO) {
        AttSchedulerTempDO schedulerTemp = BeanUtils.toBean(createReqVO, AttSchedulerTempDO.class);
        schedulerTemp.setId(null);
        validateAttSchedulerTemp(schedulerTemp);
        attSchedulerTempMapper.insert(schedulerTemp);
        return schedulerTemp.getId();
    }

    @Override
    public int updateAttSchedulerTemp(AttSchedulerTempSaveReqVO updateReqVO) {
        if (updateReqVO.getId() == null) {
            throw new ServiceException("缺少调度模板 ID");
        }
        AttSchedulerTempDO current = this.getOne(Wrappers.lambdaQuery(AttSchedulerTempDO.class)
                .select(AttSchedulerTempDO::getId, AttSchedulerTempDO::getValidFlag)
                .eq(AttSchedulerTempDO::getId, updateReqVO.getId())
                .last("FOR UPDATE"));
        if (current == null || !Boolean.FALSE.equals(current.getValidFlag())) {
            throw new ServiceException("调度模板已启用或不存在，请刷新后重试");
        }
        AttSchedulerTempDO updateObj = BeanUtils.toBean(updateReqVO, AttSchedulerTempDO.class);
        validateAttSchedulerTemp(updateObj);
        return attSchedulerTempMapper.updateById(updateObj);
    }

    private void validateAttSchedulerTemp(AttSchedulerTempDO schedulerTemp) {
        schedulerTemp.setName(schedulerTemp.getName().trim());
        schedulerTemp.setContent(schedulerTemp.getContent().trim());
        if (attSchedulerTempMapper.selectCount(Wrappers.<AttSchedulerTempDO>lambdaQuery()
                .eq(AttSchedulerTempDO::getName, schedulerTemp.getName())
                .ne(schedulerTemp.getId() != null, AttSchedulerTempDO::getId, schedulerTemp.getId())) > 0) {
            throw new ServiceException("调度名称已存在，请重新输入");
        }
    }

    @Override
    public Boolean updateAttSchedulerTempStatus(Long id, Boolean validFlag) {
        if (id == null || validFlag == null) {
            throw new ServiceException("调度模板 ID 或状态无效");
        }
        return this.update(Wrappers.lambdaUpdate(AttSchedulerTempDO.class)
                .eq(AttSchedulerTempDO::getId, id)
                .set(AttSchedulerTempDO::getValidFlag, validFlag));
    }

    @Override
    public Boolean removeAttSchedulerTemp(Collection<Long> idList) {
        if (idList.isEmpty() || idList.contains(null)) {
            throw new ServiceException("请选择要删除的调度模板");
        }
        // 锁定可删除的模板，避免校验后被并发启用导致部分删除。
        int count = this.list(Wrappers.lambdaQuery(AttSchedulerTempDO.class)
                .select(AttSchedulerTempDO::getId)
                .in(AttSchedulerTempDO::getId, idList)
                .eq(AttSchedulerTempDO::getValidFlag, false)
                .last("FOR UPDATE")).size();
        if (count != idList.size()) {
            throw new ServiceException("所选调度模板已启用或不存在，请刷新后重试");
        }
        return this.update(Wrappers.lambdaUpdate(AttSchedulerTempDO.class)
                .in(AttSchedulerTempDO::getId, idList)
                .eq(AttSchedulerTempDO::getValidFlag, false)
                .set(AttSchedulerTempDO::getDelFlag, true));
    }
}
