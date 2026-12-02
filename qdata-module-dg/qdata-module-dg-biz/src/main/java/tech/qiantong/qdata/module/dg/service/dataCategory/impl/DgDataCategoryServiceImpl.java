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

package tech.qiantong.qdata.module.dg.service.dataCategory.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategory.vo.DgDataCategoryPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategory.vo.DgDataCategoryRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategory.vo.DgDataCategorySaveReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategory.vo.DgDataCategoryTreeRespVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataCategory.DgDataCategoryDO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataCategoryCat.DgDataCategoryCatDO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataLevel.DgDataLevelDO;
import tech.qiantong.qdata.module.dg.dal.mapper.dataCategory.DgDataCategoryMapper;
import tech.qiantong.qdata.module.dg.dal.mapper.dataCategoryCat.DgDataCategoryCatMapper;
import tech.qiantong.qdata.module.dg.service.dataCategory.IDgDataCategoryService;
import tech.qiantong.qdata.module.dg.service.desensitizeRules.IDgDesensitizeRuleService;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

/**
 * Data Category Service Business Layer Processing
 *
 * @author qdata
 * @date 2026-04-07
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DgDataCategoryServiceImpl extends ServiceImpl<DgDataCategoryMapper, DgDataCategoryDO> implements IDgDataCategoryService {
    @Resource
    private DgDataCategoryMapper dgDataCategoryMapper;

    @Resource
    private DgDataCategoryCatMapper dgDataCategoryCatMapper;

    @Resource
    private IDgDesensitizeRuleService dgDesensitizeRuleService;

    @Override
    public PageResult<DgDataCategoryDO> getDgDataCategoryPage(DgDataCategoryPageReqVO pageReqVO) {
        return dgDataCategoryMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDgDataCategory(DgDataCategorySaveReqVO createReqVO) {
        DgDataCategoryDO dictType = BeanUtils.toBean(createReqVO, DgDataCategoryDO.class);
        dgDataCategoryMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDgDataCategory(DgDataCategorySaveReqVO updateReqVO) {
        // Related validation

        // Update data category
        DgDataCategoryDO updateObj = BeanUtils.toBean(updateReqVO, DgDataCategoryDO.class);
        return dgDataCategoryMapper.updateById(updateObj);
    }

    @Override
    public int removeDgDataCategory(Collection<Long> idList) {
        //Check if it is used in rules
        Long count = dgDesensitizeRuleService.getCountByCategoryIds(idList);
        if (count > 0) {
            throw new ServiceException("dg.error.delete.sensitive", "Contains sensitive rules, deletion is not allowed");
        }
        // Batch delete data categories
        return dgDataCategoryMapper.deleteBatchIds(idList);
    }

    @Override
    public DgDataCategoryDO getDgDataCategoryById(Long id) {
        MPJLambdaWrapperX<DgDataCategoryDO> lambdaWrapper = new MPJLambdaWrapperX<>();
        lambdaWrapper
                .select("l.short_name AS dataLevelShortName", "c.name AS catName", "(CASE WHEN r.id IS NOT NULL THEN '1' ELSE '0' END) AS desensitizationRulesFlag")
                .leftJoin("DG_DESENSITIZE_RULE r on t.id = r.DATA_CATEGORY_ID AND r.DEL_FLAG = '0'")
                .leftJoin(DgDataLevelDO.class, "l", DgDataLevelDO::getId, DgDataCategoryDO::getDataLevelId)
                .leftJoin(DgDataCategoryCatDO.class, "c", DgDataCategoryCatDO::getCode, DgDataCategoryDO::getCatCode);
        lambdaWrapper.selectAll(DgDataCategoryDO.class)
                .inIfPresent(DgDataCategoryDO::getId, id);
        return dgDataCategoryMapper.selectOne(lambdaWrapper);
    }

    @Override
    public List<DgDataCategoryDO> getDgDataCategoryList() {
        return dgDataCategoryMapper.selectList();
    }

    @Override
    public Map<Long, DgDataCategoryDO> getDgDataCategoryMap() {
        List<DgDataCategoryDO> dgDataCategoryList = dgDataCategoryMapper.selectList();
        return dgDataCategoryList.stream()
                .collect(Collectors.toMap(
                        DgDataCategoryDO::getId,
                        dgDataCategoryDO -> dgDataCategoryDO,
                        // Keep existing value
                        (existing, replacement) -> existing
                ));
    }


    /**
     * Import data category data
     *
     * @param importExcelList Data category data list
     * @param isUpdateSupport Whether to update support, if exists then update data
     * @param operName        Operator user
     * @return Result
     */
    @Override
    public String importDgDataCategory(List<DgDataCategoryRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("dg.error.import.empty", "Import data cannot be empty!");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DgDataCategoryRespVO respVO : importExcelList) {
            try {
                DgDataCategoryDO dgDataCategoryDO = BeanUtils.toBean(respVO, DgDataCategoryDO.class);
                Long dgDataCategoryId = respVO.getId();
                if (isUpdateSupport) {
                    if (dgDataCategoryId != null) {
                        DgDataCategoryDO existingDgDataCategory = dgDataCategoryMapper.selectById(dgDataCategoryId);
                        if (existingDgDataCategory != null) {
                            dgDataCategoryMapper.updateById(dgDataCategoryDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("dg.import.update.success",
                                    "Data update successful, ID {0} {1} record.", dgDataCategoryId, MessageUtils.messageWithFallback("dg.entity.data.category", "Data category")));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("dg.import.update.fail",
                                    "Data update failed, ID {0} {1} record does not exist.", dgDataCategoryId, MessageUtils.messageWithFallback("dg.entity.data.category", "Data category")));
                        }
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("dg.import.update.id.missing",
                                "Data update failed, record ID does not exist."));
                    }
                } else {
                    QueryWrapper<DgDataCategoryDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dgDataCategoryId);
                    DgDataCategoryDO existingDgDataCategory = dgDataCategoryMapper.selectOne(queryWrapper);
                    if (existingDgDataCategory == null) {
                        dgDataCategoryMapper.insert(dgDataCategoryDO);
                        successNum++;
                        successMessages.add(MessageUtils.messageWithFallback("dg.import.insert.success",
                                "Data insert successful, ID {0} {1} record.", dgDataCategoryId, MessageUtils.messageWithFallback("dg.entity.data.category", "Data category")));
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("dg.import.insert.fail",
                                "Data insert failed, ID {0} {1} record already exists.", dgDataCategoryId, MessageUtils.messageWithFallback("dg.entity.data.category", "Data category")));
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = MessageUtils.messageWithFallback("dg.import.error.detail",
                "Data import failed, error: {0}", e.getMessage());
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            String failureDetails = String.join("<br/>", failureMessages);
            resultMsg.append(MessageUtils.messageWithFallback("dg.import.result.fail",
                    "Import failed! {0} records have incorrect format, errors:<br/>{1}",
                    failureNum, failureDetails));
            throw new ServiceException("dg.error.import.fail", resultMsg.toString(), resultMsg.toString());
        } else {
            resultMsg.append(MessageUtils.messageWithFallback("dg.import.result.success",
                    "Congratulations! All data imported successfully! Total: {0} records.", successNum));
        }
        return resultMsg.toString();
    }

    @Override
    public List<DgDataCategoryTreeRespVO> selectTree(String type) {
        //Get category data
        List<DgDataCategoryCatDO> dataCategoryCatDOList = dgDataCategoryCatMapper.selectList();
        List<DgDataCategoryTreeRespVO> dataCategoryTreeRespVOList = dataCategoryCatDOList.stream()
                .map(dataCategoryCatDO -> {
                    return DgDataCategoryTreeRespVO.builder()
                            .id(dataCategoryCatDO.getId())
                            .parentId(dataCategoryCatDO.getParentId())
                            .name(dataCategoryCatDO.getName())
                            .type("1")
                            .catCode(dataCategoryCatDO.getCode())
                            .build();
                })
                .collect(Collectors.toList());

        Map<Long, DgDataCategoryTreeRespVO> dataCategoryCatIdMap = dataCategoryTreeRespVOList.stream().collect(Collectors.toMap(k -> k.getId(), v -> v));

        for (DgDataCategoryTreeRespVO dgDataCategoryTreeRespVO : dataCategoryTreeRespVOList) {
            DgDataCategoryTreeRespVO parent = dataCategoryCatIdMap.get(dgDataCategoryTreeRespVO.getParentId());
            if (parent != null) {
                List<DgDataCategoryTreeRespVO> children = parent.getChildren();
                if (children == null) {
                    children = new ArrayList<>();
                    parent.setChildren(children);
                }
                children.add(dgDataCategoryTreeRespVO);
            }
        }
        Map<String, DgDataCategoryTreeRespVO> dataCategoryCatCodeMap = dataCategoryTreeRespVOList.stream().collect(Collectors.toMap(k -> k.getCatCode(), v -> v));

        //Get all valid categories


        MPJLambdaWrapperX<DgDataCategoryDO> lambdaWrapper = new MPJLambdaWrapperX<>();

        String subQuery = "(CASE WHEN r.id IS NOT NULL THEN '1' ELSE '0' END) AS desensitizationRulesFlag";
        if (StringUtils.equals("2", type)) {
            subQuery = "(CASE WHEN w.id IS NOT NULL THEN '1' ELSE '0' END) AS desensitizationRulesFlag";
        }
        lambdaWrapper.selectAll(DgDataCategoryDO.class)
                .select(subQuery)
                .leftJoin("DG_DESENSITIZE_RULE r on t.id = r.DATA_CATEGORY_ID AND r.DEL_FLAG = '0'")
                .leftJoin("DG_DESENSITIZE_WHITELIST w on t.id = w.DATA_CATEGORY_ID AND w.DEL_FLAG = '0'")
                .eq(DgDataCategoryDO::getValidFlag, true);
        List<DgDataCategoryDO> dataCategoryDOList = dgDataCategoryMapper.selectList(lambdaWrapper);

        for (DgDataCategoryDO dgDataCategoryDO : dataCategoryDOList) {
            DgDataCategoryTreeRespVO dgDataCategoryTreeRespVO = dataCategoryCatCodeMap.get(dgDataCategoryDO.getCatCode());
            if (dgDataCategoryTreeRespVO != null) {
                List<DgDataCategoryTreeRespVO> child = dgDataCategoryTreeRespVO.getChildren();
                if (child == null) {
                    child = new ArrayList<>();
                    dgDataCategoryTreeRespVO.setChildren(child);
                }
                child.add(DgDataCategoryTreeRespVO.builder()
                        .id(dgDataCategoryDO.getId())
                        .name(dgDataCategoryDO.getName())
                        .type("2")
                        .desensitizationRulesFlag(dgDataCategoryDO.getDesensitizationRulesFlag())
                        .build());
            }
        }

        return dataCategoryTreeRespVOList.stream()
                .filter(dataCategoryTreeRespVO -> dataCategoryTreeRespVO.getParentId() == 0)
                .collect(Collectors.toList());
    }

    @Override
    public Long getCountByCatCode(String catCode) {
        return baseMapper.selectCount(Wrappers.lambdaQuery(DgDataCategoryDO.class)
                .likeRight(DgDataCategoryDO::getCatCode, catCode));
    }

    @Override
    public int updateCatCode(String oldCatCode, String newCatCode) {
        return baseMapper.update(
                null,
                Wrappers.<DgDataCategoryDO>lambdaUpdate()
                        .set(DgDataCategoryDO::getCatCode, newCatCode)
                        .eq(DgDataCategoryDO::getCatCode, oldCatCode)
        );
    }

    @Override
    public List<DgDataCategoryDO> getDgDataCategoryList(DgDataCategoryPageReqVO dgDataCategory) {
         //Query only data categories with validFlag=true based on dgDataCategory parameter, no pagination
       List<DgDataCategoryDO> dataCategoryDOList = dgDataCategoryMapper.selectList(Wrappers.lambdaQuery(DgDataCategoryDO.class)
                .eq(DgDataCategoryDO::getValidFlag, true));
       return dataCategoryDOList;

    }
}
