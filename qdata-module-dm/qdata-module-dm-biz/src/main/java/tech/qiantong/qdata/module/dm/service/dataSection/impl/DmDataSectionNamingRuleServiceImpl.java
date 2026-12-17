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

package tech.qiantong.qdata.module.dm.service.dataSection.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRulePageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRuleRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRuleSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionNamingRuleDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dataSection.DmDataSectionNamingRuleMapper;
import tech.qiantong.qdata.module.dm.service.dataSection.IDmDataSectionNamingRuleService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据板块-命名规则Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmDataSectionNamingRuleServiceImpl  extends ServiceImpl<DmDataSectionNamingRuleMapper,DmDataSectionNamingRuleDO> implements IDmDataSectionNamingRuleService {
    @Resource
    private DmDataSectionNamingRuleMapper dmDataSectionNamingRuleMapper;

    @Override
    public PageResult<DmDataSectionNamingRuleDO> getDmDataSectionNamingRulePage(DmDataSectionNamingRulePageReqVO pageReqVO) {
        return dmDataSectionNamingRuleMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmDataSectionNamingRule(DmDataSectionNamingRuleSaveReqVO createReqVO) {
        DmDataSectionNamingRuleDO dictType = BeanUtils.toBean(createReqVO, DmDataSectionNamingRuleDO.class);
        dmDataSectionNamingRuleMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmDataSectionNamingRule(DmDataSectionNamingRuleSaveReqVO updateReqVO) {
        // 相关校验

        // 更新数据板块-命名规则
        DmDataSectionNamingRuleDO updateObj = BeanUtils.toBean(updateReqVO, DmDataSectionNamingRuleDO.class);
        return dmDataSectionNamingRuleMapper.updateById(updateObj);
    }
    @Override
    public int removeDmDataSectionNamingRule(Collection<Long> idList) {
        // 批量删除数据板块-命名规则
        return dmDataSectionNamingRuleMapper.deleteBatchIds(idList);
    }

    @Override
    public DmDataSectionNamingRuleDO getDmDataSectionNamingRuleById(Long id) {
        return dmDataSectionNamingRuleMapper.selectById(id);
    }

    @Override
    public List<DmDataSectionNamingRuleDO> getDmDataSectionNamingRuleList() {
        return dmDataSectionNamingRuleMapper.selectList();
    }

    @Override
    public Map<Long, DmDataSectionNamingRuleDO> getDmDataSectionNamingRuleMap() {
        List<DmDataSectionNamingRuleDO> dmDataSectionNamingRuleList = dmDataSectionNamingRuleMapper.selectList();
        return dmDataSectionNamingRuleList.stream()
                .collect(Collectors.toMap(
                        DmDataSectionNamingRuleDO::getId,
                        dmDataSectionNamingRuleDO -> dmDataSectionNamingRuleDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入数据板块-命名规则数据
         *
         * @param importExcelList 数据板块-命名规则数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmDataSectionNamingRule(List<DmDataSectionNamingRuleRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmDataSectionNamingRuleRespVO respVO : importExcelList) {
                try {
                    DmDataSectionNamingRuleDO dmDataSectionNamingRuleDO = BeanUtils.toBean(respVO, DmDataSectionNamingRuleDO.class);
                    Long dmDataSectionNamingRuleId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmDataSectionNamingRuleId != null) {
                            DmDataSectionNamingRuleDO existingDmDataSectionNamingRule = dmDataSectionNamingRuleMapper.selectById(dmDataSectionNamingRuleId);
                            if (existingDmDataSectionNamingRule != null) {
                                dmDataSectionNamingRuleMapper.updateById(dmDataSectionNamingRuleDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmDataSectionNamingRuleId + " 的数据板块-命名规则记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmDataSectionNamingRuleId + " 的数据板块-命名规则记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmDataSectionNamingRuleDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmDataSectionNamingRuleId);
                        DmDataSectionNamingRuleDO existingDmDataSectionNamingRule = dmDataSectionNamingRuleMapper.selectOne(queryWrapper);
                        if (existingDmDataSectionNamingRule == null) {
                            dmDataSectionNamingRuleMapper.insert(dmDataSectionNamingRuleDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmDataSectionNamingRuleId + " 的数据板块-命名规则记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmDataSectionNamingRuleId + " 的数据板块-命名规则记录已存在。");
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
