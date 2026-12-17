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

package tech.qiantong.qdata.module.mdm.service.push.impl;

import java.util.*;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushResultEnum;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstancePageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushInstanceDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.push.MdmPushInstanceMapper;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushInstanceService;

/**
 * 主数据推送-实例Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmPushInstanceServiceImpl extends ServiceImpl<MdmPushInstanceMapper, MdmPushInstanceDO> implements IMdmPushInstanceService {
    @Resource
    private MdmPushInstanceMapper mdmPushInstanceMapper;

    @Override
    public PageResult<MdmPushInstanceDO> getMdmPushInstancePage(MdmPushInstancePageReqVO pageReqVO) {
        return mdmPushInstanceMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMdmPushInstance(MdmPushInstanceSaveReqVO createReqVO) {
        MdmPushInstanceDO dictType = BeanUtils.toBean(createReqVO, MdmPushInstanceDO.class);
        mdmPushInstanceMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateMdmPushInstance(MdmPushInstanceSaveReqVO updateReqVO) {
        // 相关校验

        // 更新主数据推送-实例
        MdmPushInstanceDO updateObj = BeanUtils.toBean(updateReqVO, MdmPushInstanceDO.class);
        return mdmPushInstanceMapper.updateById(updateObj);
    }

    @Override
    public int removeMdmPushInstance(Collection<Long> idList) {
        // 批量删除主数据推送-实例
        return mdmPushInstanceMapper.deleteBatchIds(idList);
    }

    @Override
    public MdmPushInstanceDO getMdmPushInstanceById(Long id) {
        return mdmPushInstanceMapper.selectById(id);
    }

    @Override
    public List<MdmPushInstanceDO> getMdmPushInstanceList() {
        return mdmPushInstanceMapper.selectList();
    }

    @Override
    public Map<Long, MdmPushInstanceDO> getMdmPushInstanceMap() {
        List<MdmPushInstanceDO> mdmPushInstanceList = mdmPushInstanceMapper.selectList();
        return mdmPushInstanceList.stream()
                .collect(Collectors.toMap(
                        MdmPushInstanceDO::getId,
                        mdmPushInstanceDO -> mdmPushInstanceDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入主数据推送-实例数据
     *
     * @param importExcelList 主数据推送-实例数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmPushInstance(List<MdmPushInstanceRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmPushInstanceRespVO respVO : importExcelList) {
            try {
                MdmPushInstanceDO mdmPushInstanceDO = BeanUtils.toBean(respVO, MdmPushInstanceDO.class);
                Long mdmPushInstanceId = respVO.getId();
                if (isUpdateSupport) {
                    if (mdmPushInstanceId != null) {
                        MdmPushInstanceDO existingMdmPushInstance = mdmPushInstanceMapper.selectById(mdmPushInstanceId);
                        if (existingMdmPushInstance != null) {
                            mdmPushInstanceMapper.updateById(mdmPushInstanceDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmPushInstanceId + " 的主数据推送-实例记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmPushInstanceId + " 的主数据推送-实例记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmPushInstanceDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmPushInstanceId);
                    MdmPushInstanceDO existingMdmPushInstance = mdmPushInstanceMapper.selectOne(queryWrapper);
                    if (existingMdmPushInstance == null) {
                        mdmPushInstanceMapper.insert(mdmPushInstanceDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmPushInstanceId + " 的主数据推送-实例记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmPushInstanceId + " 的主数据推送-实例记录已存在。");
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            resultMsg.append("很抱歉，导入失败！共 ").append(failureNum).append(" 条数据格式不正确，错误如下：");
            resultMsg.append("<br/>").append(String.join("<br/>", failureMessages));
            throw new ServiceException(resultMsg.toString());
        } else {
            resultMsg.append("恭喜您，数据已全部导入成功！共 ").append(successNum).append(" 条。");
        }
        return resultMsg.toString();
    }

    @Override
    public Long createMdmPushInstance(MdmPushDO mdmPush, String triggerType, Long totalCount) {
        MdmPushInstanceSaveReqVO mdmPushInstanceSaveReqVO = MdmPushInstanceSaveReqVO.builder()
                .pushId(mdmPush.getId())
                .modelId(mdmPush.getModelId())
                .modelCode(mdmPush.getModelCode())
                .triggerType(triggerType)
                .pushScope(mdmPush.getPushScope())
                .pushMode(mdmPush.getPushMode())
                .pushTime(new Date())
                .totalCount(totalCount)
                .pushResult(MdmPushResultEnum.PUSHING.getValue())
                .build();
        return this.createMdmPushInstance(mdmPushInstanceSaveReqVO);
    }

    @Override
    public void success(Long instanceId, Long successCount, Long failCount) {
        this.update(MdmPushInstanceDO.builder()
                .pushResult(MdmPushResultEnum.SUCCESS.getValue())
                .successCount(successCount)
                .failCount(failCount)
                .build(), Wrappers.lambdaUpdate(MdmPushInstanceDO.class)
                .eq(MdmPushInstanceDO::getId, instanceId));
    }

    @Override
    public void fail(Long instanceId, Long successCount, Long failCount, String failCause, Long retryTimes) {
        this.update(MdmPushInstanceDO.builder()
                .pushResult(MdmPushResultEnum.FAIL.getValue())
                .successCount(successCount)
                .failCount(failCount)
                .failCause(failCause)
                .retryTimes(retryTimes)
                .build(), Wrappers.lambdaUpdate(MdmPushInstanceDO.class)
                .eq(MdmPushInstanceDO::getId, instanceId));
    }
}
