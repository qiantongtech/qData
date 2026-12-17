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

package tech.qiantong.qdata.module.mdm.service.model.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnPresetPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnPresetRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnPresetSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnPresetDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelColumnPresetMapper;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelColumnPresetService;

/**
 * 实体模型-字段(预置)Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmModelColumnPresetServiceImpl extends ServiceImpl<MdmModelColumnPresetMapper, MdmModelColumnPresetDO> implements IMdmModelColumnPresetService {
    @Resource
    private MdmModelColumnPresetMapper mdmModelColumnPresetMapper;

    @Override
    public PageResult<MdmModelColumnPresetDO> getMdmModelColumnPresetPage(MdmModelColumnPresetPageReqVO pageReqVO) {
        return mdmModelColumnPresetMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMdmModelColumnPreset(MdmModelColumnPresetSaveReqVO createReqVO) {
        MdmModelColumnPresetDO dictType = BeanUtils.toBean(createReqVO, MdmModelColumnPresetDO.class);
        mdmModelColumnPresetMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateMdmModelColumnPreset(MdmModelColumnPresetSaveReqVO updateReqVO) {
        // 相关校验

        // 更新实体模型-字段(预置)
        MdmModelColumnPresetDO updateObj = BeanUtils.toBean(updateReqVO, MdmModelColumnPresetDO.class);
        return mdmModelColumnPresetMapper.updateById(updateObj);
    }

    @Override
    public int removeMdmModelColumnPreset(Collection<Long> idList) {
        // 批量删除实体模型-字段(预置)
        return mdmModelColumnPresetMapper.deleteBatchIds(idList);
    }

    @Override
    public MdmModelColumnPresetDO getMdmModelColumnPresetById(Long id) {
        return mdmModelColumnPresetMapper.selectById(id);
    }

    @Override
    public List<MdmModelColumnPresetDO> getMdmModelColumnPresetList() {
        return mdmModelColumnPresetMapper.selectList();
    }

    @Override
    public Map<Long, MdmModelColumnPresetDO> getMdmModelColumnPresetMap() {
        List<MdmModelColumnPresetDO> mdmModelColumnPresetList = mdmModelColumnPresetMapper.selectList();
        return mdmModelColumnPresetList.stream()
                .collect(Collectors.toMap(
                        MdmModelColumnPresetDO::getId,
                        mdmModelColumnPresetDO -> mdmModelColumnPresetDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入实体模型-字段(预置)数据
     *
     * @param importExcelList 实体模型-字段(预置)数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmModelColumnPreset(List<MdmModelColumnPresetRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmModelColumnPresetRespVO respVO : importExcelList) {
            try {
                MdmModelColumnPresetDO mdmModelColumnPresetDO = BeanUtils.toBean(respVO, MdmModelColumnPresetDO.class);
                Long mdmModelColumnPresetId = respVO.getId();
                if (isUpdateSupport) {
                    if (mdmModelColumnPresetId != null) {
                        MdmModelColumnPresetDO existingMdmModelColumnPreset = mdmModelColumnPresetMapper.selectById(mdmModelColumnPresetId);
                        if (existingMdmModelColumnPreset != null) {
                            mdmModelColumnPresetMapper.updateById(mdmModelColumnPresetDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmModelColumnPresetId + " 的实体模型-字段(预置)记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmModelColumnPresetId + " 的实体模型-字段(预置)记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmModelColumnPresetDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmModelColumnPresetId);
                    MdmModelColumnPresetDO existingMdmModelColumnPreset = mdmModelColumnPresetMapper.selectOne(queryWrapper);
                    if (existingMdmModelColumnPreset == null) {
                        mdmModelColumnPresetMapper.insert(mdmModelColumnPresetDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmModelColumnPresetId + " 的实体模型-字段(预置)记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmModelColumnPresetId + " 的实体模型-字段(预置)记录已存在。");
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
}
