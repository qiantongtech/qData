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

package tech.qiantong.qdata.module.dg.service.dataLevel.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import javax.annotation.Resource;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataLevel.DgDataLevelDO;
import tech.qiantong.qdata.module.dg.dal.mapper.dataLevel.DgDataLevelMapper;
import tech.qiantong.qdata.module.dg.service.dataLevel.IDgDataLevelService;
/**
 * Data Level Service Business Layer Processing
 *
 * @author qdata
 * @date 2026-04-03
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DgDataLevelServiceImpl  extends ServiceImpl<DgDataLevelMapper,DgDataLevelDO> implements IDgDataLevelService {
    @Resource
    private DgDataLevelMapper dgDataLevelMapper;

    @Override
    public PageResult<DgDataLevelDO> getDgDataLevelPage(DgDataLevelPageReqVO pageReqVO) {
        return dgDataLevelMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDgDataLevel(DgDataLevelSaveReqVO createReqVO) {
        DgDataLevelDO dictType = BeanUtils.toBean(createReqVO, DgDataLevelDO.class);
        // Sensitive level cannot be duplicated
        if (dgDataLevelMapper.selectCount(new LambdaQueryWrapper<DgDataLevelDO>()
                .eq(DgDataLevelDO::getSensitiveLevel, dictType.getSensitiveLevel())) > 0) {
            throw new ServiceException("dg.error.duplicate.level", "Sensitive level cannot be duplicated");
        }
        dgDataLevelMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDgDataLevel(DgDataLevelSaveReqVO updateReqVO) {
        // Related validation

        // Update data level
        DgDataLevelDO updateObj = BeanUtils.toBean(updateReqVO, DgDataLevelDO.class);
        return dgDataLevelMapper.updateById(updateObj);
    }
    @Override
    public int removeDgDataLevel(Collection<Long> idList) {
        // Batch delete data levels
        return dgDataLevelMapper.deleteBatchIds(idList);
    }

    @Override
    public DgDataLevelDO getDgDataLevelById(Long id) {
        return dgDataLevelMapper.selectById(id);
    }

    @Override
    public List<DgDataLevelDO> getDgDataLevelList() {
        return dgDataLevelMapper.selectList();
    }

    @Override
    public Map<Long, DgDataLevelDO> getDgDataLevelMap() {
        List<DgDataLevelDO> dgDataLevelList = dgDataLevelMapper.selectList();
        return dgDataLevelList.stream()
                .collect(Collectors.toMap(
                        DgDataLevelDO::getId,
                        dgDataLevelDO -> dgDataLevelDO,
                        // Keep existing value
                        (existing, replacement) -> existing
                ));
    }


        /**
         * Import data level data
         *
         * @param importExcelList Data level data list
         * @param isUpdateSupport Whether to update support, if exists then update data
         * @param operName Operator user
         * @return Result
         */
        @Override
        public String importDgDataLevel(List<DgDataLevelRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("dg.error.import.empty", "Import data cannot be empty!");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DgDataLevelRespVO respVO : importExcelList) {
                try {
                    DgDataLevelDO dgDataLevelDO = BeanUtils.toBean(respVO, DgDataLevelDO.class);
                    Long dgDataLevelId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dgDataLevelId != null) {
                            DgDataLevelDO existingDgDataLevel = dgDataLevelMapper.selectById(dgDataLevelId);
                            if (existingDgDataLevel != null) {
                                dgDataLevelMapper.updateById(dgDataLevelDO);
                                successNum++;
                                successMessages.add(MessageUtils.messageWithFallback("dg.import.update.success",
                                        "Data update successful, ID {0} {1} record.", dgDataLevelId, MessageUtils.messageWithFallback("dg.entity.data.level", "Data level")));
                            } else {
                                failureNum++;
                                failureMessages.add(MessageUtils.messageWithFallback("dg.import.update.fail",
                                        "Data update failed, ID {0} {1} record does not exist.", dgDataLevelId, MessageUtils.messageWithFallback("dg.entity.data.level", "Data level")));
                            }
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("dg.import.update.id.missing",
                                    "Data update failed, record ID does not exist."));
                        }
                    } else {
                        QueryWrapper<DgDataLevelDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dgDataLevelId);
                        DgDataLevelDO existingDgDataLevel = dgDataLevelMapper.selectOne(queryWrapper);
                        if (existingDgDataLevel == null) {
                            dgDataLevelMapper.insert(dgDataLevelDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("dg.import.insert.success",
                                    "Data insert successful, ID {0} {1} record.", dgDataLevelId, MessageUtils.messageWithFallback("dg.entity.data.level", "Data level")));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("dg.import.insert.fail",
                                    "Data insert failed, ID {0} {1} record already exists.", dgDataLevelId, MessageUtils.messageWithFallback("dg.entity.data.level", "Data level")));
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
    public List<DgDataLevelDO> getDgDataLevelListAll(DgDataLevelPageReqVO dgDataLevel) {
        return dgDataLevelMapper.selectList();
    }
}
