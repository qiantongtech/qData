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

package tech.qiantong.qdata.module.dp.service.dataElem.impl;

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
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dp.controller.admin.dataElem.vo.DpDataElemCodePageReqVO;
import tech.qiantong.qdata.module.dp.controller.admin.dataElem.vo.DpDataElemCodeRespVO;
import tech.qiantong.qdata.module.dp.controller.admin.dataElem.vo.DpDataElemCodeSaveReqVO;
import tech.qiantong.qdata.module.dp.dal.dataobject.dataElem.DpDataElemCodeDO;
import tech.qiantong.qdata.module.dp.dal.mapper.dataElem.DpDataElemCodeMapper;
import tech.qiantong.qdata.module.dp.service.dataElem.IDpDataElemCodeService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Data Element Code Service Business Layer Processing
 *
 * @author qdata
 * @date 2025-01-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DpDataElemCodeServiceImpl extends ServiceImpl<DpDataElemCodeMapper, DpDataElemCodeDO> implements IDpDataElemCodeService {
    @Resource
    private DpDataElemCodeMapper dpDataElemCodeMapper;

    @Override
    public PageResult<DpDataElemCodeDO> getDpDataElemCodePage(DpDataElemCodePageReqVO pageReqVO) {
        return dpDataElemCodeMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDpDataElemCode(DpDataElemCodeSaveReqVO createReqVO) {
        DpDataElemCodeDO dictType = BeanUtils.toBean(createReqVO, DpDataElemCodeDO.class);
        dpDataElemCodeMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDpDataElemCode(DpDataElemCodeSaveReqVO updateReqVO) {
        // Related validation

        // Update data element code
        DpDataElemCodeDO updateObj = BeanUtils.toBean(updateReqVO, DpDataElemCodeDO.class);
        return dpDataElemCodeMapper.updateById(updateObj);
    }

    @Override
    public int removeDpDataElemCode(Collection<Long> idList) {
        // Batch delete data element code
        return dpDataElemCodeMapper.deleteBatchIds(idList);
    }

    @Override
    public DpDataElemCodeDO getDpDataElemCodeById(Long id) {
        return dpDataElemCodeMapper.selectById(id);
    }

    @Override
    public List<DpDataElemCodeDO> getDpDataElemCodeList() {
        return dpDataElemCodeMapper.selectList();
    }

    @Override
    public Map<Long, DpDataElemCodeDO> getDpDataElemCodeMap() {
        List<DpDataElemCodeDO> dpDataElemCodeList = dpDataElemCodeMapper.selectList();
        return dpDataElemCodeList.stream()
                .collect(Collectors.toMap(
                        DpDataElemCodeDO::getId,
                        dpDataElemCodeDO -> dpDataElemCodeDO,
                        // Keep existing value
                        (existing, replacement) -> existing
                ));
    }


    /**
     * Import data element code data
     *
     * @param importExcelList Data element code data list
     * @param isUpdateSupport Whether to support update, if exists then update the data
     * @param operName        Operator
     * @return Result
     */
    @Override
    public String importDpDataElemCode(List<DpDataElemCodeRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("dp.error.import.empty", "Import data cannot be empty!");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DpDataElemCodeRespVO respVO : importExcelList) {
            try {
                DpDataElemCodeDO dpDataElemCodeDO = BeanUtils.toBean(respVO, DpDataElemCodeDO.class);
                Long dpDataElemCodeId = respVO.getId();
                if (isUpdateSupport) {
                    if (dpDataElemCodeId != null) {
                        DpDataElemCodeDO existingDpDataElemCode = dpDataElemCodeMapper.selectById(dpDataElemCodeId);
                        if (existingDpDataElemCode != null) {
                            dpDataElemCodeMapper.updateById(dpDataElemCodeDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("dp.import.update.success",
                                    "Data update successful, ID {0} {1} record.", dpDataElemCodeId, MessageUtils.messageWithFallback("dp.entity.data.element.code", "Data element code")));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("dp.import.update.fail",
                                    "Data update failed, ID {0} {1} record does not exist.", dpDataElemCodeId, MessageUtils.messageWithFallback("dp.entity.data.element.code", "Data element code")));
                        }
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("dp.import.update.id.missing",
                                "Data update failed, record ID does not exist."));
                    }
                } else {
                    QueryWrapper<DpDataElemCodeDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dpDataElemCodeId);
                    DpDataElemCodeDO existingDpDataElemCode = dpDataElemCodeMapper.selectOne(queryWrapper);
                    if (existingDpDataElemCode == null) {
                        dpDataElemCodeMapper.insert(dpDataElemCodeDO);
                        successNum++;
                        successMessages.add(MessageUtils.messageWithFallback("dp.import.insert.success",
                                "Data insert successful, ID {0} {1} record.", dpDataElemCodeId, MessageUtils.messageWithFallback("dp.entity.data.element.code", "Data element code")));
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("dp.import.insert.fail",
                                "Data insert failed, ID {0} {1} record already exists.", dpDataElemCodeId, MessageUtils.messageWithFallback("dp.entity.data.element.code", "Data element code")));
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = MessageUtils.messageWithFallback("dp.import.error.detail",
                "Data import failed, error: {0}", e.getMessage());
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            String failureDetails = String.join("<br/>", failureMessages);
            resultMsg.append(MessageUtils.messageWithFallback("dp.import.result.fail",
                    "Import failed! {0} records have incorrect format, errors:<br/>{1}",
                    failureNum, failureDetails));
            throw new ServiceException("dp.error.import.fail", resultMsg.toString(), resultMsg.toString());
        } else {
            resultMsg.append(MessageUtils.messageWithFallback("dp.import.result.success",
                    "Congratulations! All data imported! Total: {0} records.", successNum));
        }
        return resultMsg.toString();
    }

    @Override
    public Integer validateCodeValue(String dataElemId, String codeValue, String id) {
        return baseMapper.selectCount(Wrappers.lambdaQuery(DpDataElemCodeDO.class)
                .ne(StringUtils.isNotBlank(id), DpDataElemCodeDO::getId, id)
                .eq(DpDataElemCodeDO::getDataElemId, dataElemId)
                .eq(DpDataElemCodeDO::getCodeValue, codeValue)) > 0 ? 0 : 1;
    }
}
