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

package tech.qiantong.qdata.module.att.service.cat.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.YouBianCodeUtil;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttDataElemCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttDataElemCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttDataElemCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttDataElemCatDO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttTaskCatDO;
import tech.qiantong.qdata.module.att.dal.mapper.cat.AttDataElemCatMapper;
import tech.qiantong.qdata.module.att.service.cat.IAttDataElemCatService;
import tech.qiantong.qdata.module.dp.api.service.dataElem.IDataElemApiService;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Data Element Category Management - Service business layer processing
 *
 * @author qdata
 * @date 2025-01-20
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AttDataElemCatServiceImpl extends ServiceImpl<AttDataElemCatMapper, AttDataElemCatDO> implements IAttDataElemCatService {
    @Resource
    private AttDataElemCatMapper attDataElemCatMapper;
    @Resource
    private IDataElemApiService dataElemApiService;

    @Override
    public PageResult<AttDataElemCatDO> getAttDataElemCatPage(AttDataElemCatPageReqVO pageReqVO) {
        return attDataElemCatMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createAttDataElemCat(AttDataElemCatSaveReqVO createReqVO) {
        AttDataElemCatDO dictType = BeanUtils.toBean(createReqVO, AttDataElemCatDO.class);
        dictType.setCode(createCode(createReqVO.getParentId(), null));
        attDataElemCatMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateAttDataElemCat(AttDataElemCatSaveReqVO updateReqVO) {
        AttDataElemCatDO attDataElemCatDO = attDataElemCatMapper.selectById(updateReqVO.getId());
        if (attDataElemCatDO == null) {
            return 0;
        }
        // Update Data Element Category Management
        AttDataElemCatDO updateObj = BeanUtils.toBean(updateReqVO, AttDataElemCatDO.class);
        if (Boolean.FALSE.equals(updateReqVO.getValidFlag())) {
            Long countData = dataElemApiService.getCountByCatCode(attDataElemCatDO.getCode());
            if (countData > 0) {
                throw new ServiceException("att.error.disable.elem", "Data elements exist, disable not allowed");
            }
            attDataElemCatMapper.updateValidFlag(attDataElemCatDO.getCode(), updateReqVO.getValidFlag());
        } else if (Boolean.TRUE.equals(updateReqVO.getValidFlag())) {
            AttDataElemCatDO parent = attDataElemCatMapper.selectById(attDataElemCatDO.getParentId());
            if (parent != null && Boolean.FALSE.equals(parent.getValidFlag())) {
                throw new ServiceException("att.error.parent.disabled", "Parent must be enabled first");
            }
        }
        return attDataElemCatMapper.updateById(updateObj);
    }

    @Override
    public int removeAttDataElemCat(Collection<Long> idList) {
        int count = 0;
        for (Long id : idList) {
            AttDataElemCatDO cat = baseMapper.selectById(id);
            // Check if data assets exist
            if (dataElemApiService.getCountByCatCode(cat.getCode()) > 0) {
                throw new ServiceException("att.error.delete.elem", "Data elements exist, Delete not allowed");
            }
            if (cat != null) {
                count += baseMapper.delete(Wrappers.lambdaQuery(AttDataElemCatDO.class)
                        .likeRight(AttDataElemCatDO::getCode, cat.getCode()));
            }
        }
        return count;
    }

    @Override
    public AttDataElemCatDO getAttDataElemCatById(Long id) {
        return attDataElemCatMapper.selectById(id);
    }

    @Override
    public List<AttDataElemCatDO> getAttDataElemCatList() {
        return attDataElemCatMapper.selectList();
    }

    @Override
    public List<AttDataElemCatDO> getAttDataElemCatList(AttDataElemCatPageReqVO reqVO) {
        LambdaQueryWrapperX<AttDataElemCatDO> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX.likeIfPresent(AttDataElemCatDO::getName, reqVO.getName())
                .eqIfPresent(AttDataElemCatDO::getParentId, reqVO.getParentId())
                .eqIfPresent(AttDataElemCatDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(AttDataElemCatDO::getSortOrder, reqVO.getSortOrder())
                .eqIfPresent(AttDataElemCatDO::getDescription, reqVO.getDescription())
                .likeRightIfPresent(AttDataElemCatDO::getCode, reqVO.getCode())
                .eqIfPresent(AttDataElemCatDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(AttDataElemCatDO::getValidFlag,reqVO.getValidFlag())
                .orderByAsc(AttDataElemCatDO::getSortOrder);
        return attDataElemCatMapper.selectList(queryWrapperX);
    }

    @Override
    public Map<Long, AttDataElemCatDO> getAttDataElemCatMap() {
        List<AttDataElemCatDO> attDataElemCatList = attDataElemCatMapper.selectList();
        return attDataElemCatList.stream()
                .collect(Collectors.toMap(
                        AttDataElemCatDO::getId,
                        attDataElemCatDO -> attDataElemCatDO,
                        // Keep existing value
                        (existing, replacement) -> existing
                ));
    }


    /**
     * Import Data Element Category Management data
     *
     *  importExcelList Data Element Category Management data list
     * @param isUpdateSupport Whether to support update; if already exists, update the data
     *  operName Operator
     *  Result
     */
    @Override
    public String importAttDataElemCat(List<AttDataElemCatRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("att.error.import.empty", "Import data cannot be empty!");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (AttDataElemCatRespVO respVO : importExcelList) {
            try {
                AttDataElemCatDO attDataElemCatDO = BeanUtils.toBean(respVO, AttDataElemCatDO.class);
                Long attDataElemCatId = respVO.getId();
                if (isUpdateSupport) {
                    if (attDataElemCatId != null) {
                        AttDataElemCatDO existingAttDataElemCat = attDataElemCatMapper.selectById(attDataElemCatId);
                        if (existingAttDataElemCat != null) {
                            attDataElemCatMapper.updateById(attDataElemCatDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("att.import.update.success",
                                    "Data update successful, ID {0} {1} record.", attDataElemCatId, MessageUtils.messageWithFallback("att.entity.data.element.category", "Data element category")));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("att.import.update.fail",
                                    "Data update failed, ID {0} {1} record does not exist.", attDataElemCatId, MessageUtils.messageWithFallback("att.entity.data.element.category", "Data element category")));
                        }
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("att.import.update.id.missing",
                                "Data update failed, record ID does not exist."));
                    }
                } else {
                    QueryWrapper<AttDataElemCatDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", attDataElemCatId);
                    AttDataElemCatDO existingAttDataElemCat = attDataElemCatMapper.selectOne(queryWrapper);
                    if (existingAttDataElemCat == null) {
                        attDataElemCatMapper.insert(attDataElemCatDO);
                        successNum++;
                        successMessages.add(MessageUtils.messageWithFallback("att.import.insert.success",
                                "Data insert successful, ID {0} {1} record.", attDataElemCatId, MessageUtils.messageWithFallback("att.entity.data.element.category", "Data element category")));
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("att.import.insert.fail",
                                "Data insert failed, ID {0} {1} record already exists.", attDataElemCatId, MessageUtils.messageWithFallback("att.entity.data.element.category", "Data element category")));
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = MessageUtils.messageWithFallback("att.import.error.detail",
                "Data import failed, error: {0}", e.getMessage());
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            String failureDetails = String.join("<br/>", failureMessages);
            resultMsg.append(MessageUtils.messageWithFallback("att.import.result.fail",
                    "Import failed! {0} records have incorrect format, errors:<br/>{1}",
                    failureNum, failureDetails));
            throw new ServiceException("att.error.import.fail", resultMsg.toString(), resultMsg.toString());
        } else {
            resultMsg.append(MessageUtils.messageWithFallback("att.import.result.success",
                    "Congratulations! All data imported successfully! Total: {0} records.", successNum));
        }
        return resultMsg.toString();
    }

    @Override
    public String createCode(Long parentId, String parentCode) {
        String categoryCode = null;
        /*
         * Three cases
         * 1. No data in database, call YouBianCodeUtil.getNextYouBianCode(null);
         * 2. Adding child node with no sibling elements: YouBianCodeUtil.getSubYouBianCode(parentCode, null);
         * 3. Adding child node with sibling elements: YouBianCodeUtil.getNextYouBianCode(lastCode);
         * */
        // Find siblings to determine the last largest code value
        LambdaQueryWrapper<AttDataElemCatDO> query = new LambdaQueryWrapper<AttDataElemCatDO>()
                .eq(AttDataElemCatDO::getParentId, parentId)
                .likeRight(StringUtils.isNotBlank(parentCode), AttDataElemCatDO::getCode, parentCode)
                .isNotNull(AttDataElemCatDO::getCode)
                .orderByDesc(AttDataElemCatDO::getCode);
        List<AttDataElemCatDO> list = baseMapper.selectList(query);
        if (list == null || list.size() == 0) {
            if (parentId == 0) {
                // Case 1
                categoryCode = YouBianCodeUtil.getNextYouBianCode(null);
            } else {
                // Case 2
                AttDataElemCatDO parent = baseMapper.selectById(parentId);
                categoryCode = YouBianCodeUtil.getSubYouBianCode(parent.getCode(), null);
            }
        } else {
            // Case 3
            categoryCode = YouBianCodeUtil.getNextYouBianCode(list.get(0).getCode());
        }
        return categoryCode;
    }
}
