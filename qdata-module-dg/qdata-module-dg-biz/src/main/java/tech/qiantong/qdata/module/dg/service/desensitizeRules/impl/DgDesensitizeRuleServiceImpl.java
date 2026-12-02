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

package tech.qiantong.qdata.module.dg.service.desensitizeRules.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import javax.annotation.Resource;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRulePageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRuleRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRuleSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataCategory.DgDataCategoryDO;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeRules.DgDesensitizeIntervalDO;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeRules.DgDesensitizeRuleDO;
import tech.qiantong.qdata.module.dg.dal.dataobject.whitelist.DgDesensitizeUserRelDO;
import tech.qiantong.qdata.module.dg.dal.mapper.dataCategory.DgDataCategoryMapper;
import tech.qiantong.qdata.module.dg.dal.mapper.dataCategoryCat.DgDataCategoryCatMapper;
import tech.qiantong.qdata.module.dg.dal.mapper.desensitizeRules.DgDesensitizeIntervalMapper;
import tech.qiantong.qdata.module.dg.dal.mapper.desensitizeRules.DgDesensitizeRuleMapper;
import tech.qiantong.qdata.module.dg.service.desensitizeRules.IDgDesensitizeRuleService;
/**
 * Desensitization Rule Service - Business Layer Processing
 *
 * @author qdata
 * @date 2026-04-10
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DgDesensitizeRuleServiceImpl  extends ServiceImpl<DgDesensitizeRuleMapper,DgDesensitizeRuleDO> implements IDgDesensitizeRuleService {
    @Resource
    private DgDesensitizeRuleMapper dgDesensitizeRuleMapper;

    @Resource
    private DgDesensitizeIntervalMapper dgDesensitizeIntervalMapper;

    @Resource
    private DgDataCategoryMapper dgDataCategoryMapper;


    @Override
    public PageResult<DgDesensitizeRuleDO> getDgDesensitizeRulePage(DgDesensitizeRulePageReqVO pageReqVO) {
        return dgDesensitizeRuleMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDgDesensitizeRule(DgDesensitizeRuleSaveReqVO createReqVO) {
        DgDesensitizeRuleDO dictType = BeanUtils.toBean(createReqVO, DgDesensitizeRuleDO.class);
        // Check if the data category already exists under the current rule
        if (dgDesensitizeRuleMapper.selectCount(new LambdaQueryWrapper<DgDesensitizeRuleDO>()
                .eq(DgDesensitizeRuleDO::getDataCategoryId, dictType.getDataCategoryId())) > 0) {
            throw new ServiceException("dg.error.duplicate.category", "Data category already exists");
        }

        dgDesensitizeRuleMapper.insert(dictType);
        List<DgDesensitizeIntervalDO> intervalList = createReqVO.getIntervalList();
        if (StringUtils.isNotNull(intervalList)) {
            intervalList.forEach(interval -> {
                interval.setDesensitizeRuleId(dictType.getId());
            });
            dgDesensitizeIntervalMapper.insertBatch(intervalList);
        }
        return dictType.getId();
    }

    @Override
    public int updateDgDesensitizeRule(DgDesensitizeRuleSaveReqVO updateReqVO) {
        // Update desensitization rule
        DgDesensitizeRuleDO updateObj = BeanUtils.toBean(updateReqVO, DgDesensitizeRuleDO.class);

       // Check if the old intervals exist, delete them if they do
        if (StringUtils.isNotNull(updateObj.getIntervalList())) {
            // First delete the old intervals
            dgDesensitizeIntervalMapper.delete(
                    Wrappers.lambdaQuery(DgDesensitizeIntervalDO.class)
                            .eq(DgDesensitizeIntervalDO::getDesensitizeRuleId, updateObj.getId())
            );
        }
        // Then insert the new intervals
        List<DgDesensitizeIntervalDO> intervalList = updateReqVO.getIntervalList();
        if (StringUtils.isNotNull(intervalList)) {
            intervalList.forEach(interval -> {
                interval.setDesensitizeRuleId(updateObj.getId());
                interval.setId(null);// Prevent insertion error if ID already exists
            });
            dgDesensitizeIntervalMapper.insertBatch(intervalList);
        }
        return dgDesensitizeRuleMapper.updateById(updateObj);
    }
    @Override
    public int removeDgDesensitizeRule(Collection<Long> idList) {
        // Batch delete desensitization rules and interval data
        dgDesensitizeIntervalMapper.delete(
                Wrappers.lambdaQuery(DgDesensitizeIntervalDO.class)
                        .in(DgDesensitizeIntervalDO::getDesensitizeRuleId, idList)
        );
        //dgDesensitizeIntervalMapper.delete(new QueryWrapper<DgDesensitizeIntervalDO>().in("desensitize_id", idList));
        return dgDesensitizeRuleMapper.deleteBatchIds(idList);
    }
    @Override
    public DgDesensitizeRuleDO getDgDesensitizeRuleById(Long id) {
        DgDesensitizeRuleDO rule = dgDesensitizeRuleMapper.selectById(id);
        // Convert the category ID in the rule to category name
        if(rule.getDataCategoryId() != null){
            DgDataCategoryDO dgDataCategoryDO = dgDataCategoryMapper.selectById(rule.getDataCategoryId());
            if(dgDataCategoryDO!=null) {
                rule.setDataCategoryName(dgDataCategoryDO.getName());
            }
        }
        // Query interval list by desensitization rule ID and store in DgDesensitizeRuleDO
        rule.setIntervalList(dgDesensitizeIntervalMapper.selectList(new LambdaQueryWrapper<DgDesensitizeIntervalDO>().eq(DgDesensitizeIntervalDO::getDesensitizeRuleId, id)));
        return rule;
    }

    @Override
    public DgDesensitizeRuleDO getDgDesensitizeRuleByDataCategoryId(Long dataCategoryId) {
        DgDesensitizeRuleDO rule =  dgDesensitizeRuleMapper.selectOne(new LambdaQueryWrapper<DgDesensitizeRuleDO>().eq(DgDesensitizeRuleDO::getDataCategoryId, dataCategoryId));
        if(rule!=null){
            rule.setIntervalList(dgDesensitizeIntervalMapper.selectList(new LambdaQueryWrapper<DgDesensitizeIntervalDO>().eq(DgDesensitizeIntervalDO::getDesensitizeRuleId, rule.getId())));
        }
        return rule;
    }

    @Override
    public List<DgDesensitizeRuleDO> getDgDesensitizeRuleList() {
        return dgDesensitizeRuleMapper.selectList();
    }

    @Override
    public Map<Long, DgDesensitizeRuleDO> getDgDesensitizeRuleMap() {
        List<DgDesensitizeRuleDO> dgDesensitizeRuleList = dgDesensitizeRuleMapper.selectList();
        return dgDesensitizeRuleList.stream()
                .collect(Collectors.toMap(
                        DgDesensitizeRuleDO::getId,
                        dgDesensitizeRuleDO -> dgDesensitizeRuleDO,
                        // Keep existing values
                        (existing, replacement) -> existing
                ));
    }


        /**
         * Import desensitize rule data
         *
         * @param importExcelList Desensitize rule data list
         * @param isUpdateSupport Whether to update support, if already exists, update the data
         * @param operName        Operator user
         * @return Result
         */
        @Override
        public String importDgDesensitizeRule(List<DgDesensitizeRuleRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("dg.error.import.empty", "Imported data cannot be empty!");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DgDesensitizeRuleRespVO respVO : importExcelList) {
                try {
                    DgDesensitizeRuleDO dgDesensitizeRuleDO = BeanUtils.toBean(respVO, DgDesensitizeRuleDO.class);
                    Long dgDesensitizeRuleId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dgDesensitizeRuleId != null) {
                            DgDesensitizeRuleDO existingDgDesensitizeRule = dgDesensitizeRuleMapper.selectById(dgDesensitizeRuleId);
                            if (existingDgDesensitizeRule != null) {
                                dgDesensitizeRuleMapper.updateById(dgDesensitizeRuleDO);
                                successNum++;
                                successMessages.add(MessageUtils.messageWithFallback("dg.import.update.success",
                                        "Data updated successfully, desensitization rule record with ID " + dgDesensitizeRuleId + ".", dgDesensitizeRuleId, "Desensitization Rule"));
                            } else {
                                failureNum++;
                                failureMessages.add(MessageUtils.messageWithFallback("dg.import.update.fail",
                                        "Data update failed, desensitization rule record with ID " + dgDesensitizeRuleId + " does not exist.", dgDesensitizeRuleId, "Desensitization Rule"));
                            }
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("dg.import.update.id.missing",
                                    "Data update failed, a record's ID does not exist."));
                        }
                    } else {
                        QueryWrapper<DgDesensitizeRuleDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dgDesensitizeRuleId);
                        DgDesensitizeRuleDO existingDgDesensitizeRule = dgDesensitizeRuleMapper.selectOne(queryWrapper);
                        if (existingDgDesensitizeRule == null) {
                            dgDesensitizeRuleMapper.insert(dgDesensitizeRuleDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("dg.import.insert.success",
                                    "Data inserted successfully, desensitization rule record with ID " + dgDesensitizeRuleId + ".", dgDesensitizeRuleId, "Desensitization Rule"));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("dg.import.insert.fail",
                                    "Data insertion failed, desensitization rule record with ID " + dgDesensitizeRuleId + " already exists.", dgDesensitizeRuleId, "Desensitization Rule"));
                        }
                    }
                } catch (Exception e) {
                    failureNum++;
                    String errorMsg = MessageUtils.messageWithFallback("dg.import.error.detail",
                "Data import failed, error message: " + e.getMessage(), e.getMessage());
                    failureMessages.add(errorMsg);
                    log.error(errorMsg, e);
                }
            }
            StringBuilder resultMsg = new StringBuilder();
            if (failureNum > 0) {
                String failureDetails = String.join("<br/>", failureMessages);
                resultMsg.append(MessageUtils.messageWithFallback("dg.import.result.fail",
                        "Sorry, import failed! A total of " + failureNum + " records have incorrect format, errors as follows:<br/>" + failureDetails,
                        failureNum, failureDetails));
                throw new ServiceException("dg.error.import.fail", resultMsg.toString(), resultMsg.toString());
            } else {
                resultMsg.append(MessageUtils.messageWithFallback("dg.import.result.success",
                        "Congratulations, all data imported successfully! Total: " + successNum + " records.", successNum));
            }
            return resultMsg.toString();
        }

    @Override
    public Long getCountByCategoryIds(Collection<Long> idList) {
        return baseMapper.selectCount(Wrappers
                .lambdaQuery(DgDesensitizeRuleDO.class)
                .in(DgDesensitizeRuleDO::getDataCategoryId, idList));
    }
}
