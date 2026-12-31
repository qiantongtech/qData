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

package tech.qiantong.qdata.module.att.service.Rel.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.core.text.Convert;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.api.Rel.dto.AttTagAssetRelReqDTO;
import tech.qiantong.qdata.module.att.api.Rel.dto.AttTagAssetRelRespDTO;
import tech.qiantong.qdata.module.att.api.service.cat.tagRel.IAttTagAssetRelApiService;
import tech.qiantong.qdata.module.att.controller.admin.tag.vo.AttTagRespVO;
import tech.qiantong.qdata.module.att.controller.admin.tag.vo.AttTagSaveReqVO;
import tech.qiantong.qdata.module.att.controller.admin.tagAssetRel.vo.AttTagAssetRelPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.tagAssetRel.vo.AttTagAssetRelRespVO;
import tech.qiantong.qdata.module.att.controller.admin.tagAssetRel.vo.AttTagAssetRelSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.Rel.AttTagAssetRelDO;
import tech.qiantong.qdata.module.att.dal.dataobject.Tag.AttTagDO;
import tech.qiantong.qdata.module.att.dal.mapper.Rel.AttTagAssetRelMapper;
import tech.qiantong.qdata.module.att.dal.mapper.Tag.AttTagMapper;
import tech.qiantong.qdata.module.att.service.Rel.IAttTagAssetRelService;
import tech.qiantong.qdata.module.att.service.Tag.IAttTagService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Tag and asset association relationship Service business layer processing
 *
 * @author qdata
 * @date 2025-07-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AttTagAssetRelServiceImpl  extends ServiceImpl<AttTagAssetRelMapper,AttTagAssetRelDO> implements IAttTagAssetRelService , IAttTagAssetRelApiService {
    @Resource
    private AttTagAssetRelMapper attTagAssetRelMapper;

    @Resource
    private IAttTagService attTagService;

    @Resource
    private AttTagMapper attTagMapper;

    @Override
    public PageResult<AttTagAssetRelDO> getAttTagAssetRelPage(AttTagAssetRelPageReqVO pageReqVO) {
        return attTagAssetRelMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createAttTagAssetRel(AttTagAssetRelSaveReqVO createReqVO) {

        Set<String> affectedTagIds = attTagAssetRelMapper.selectList("asset_id", createReqVO.getAssetId())
                .stream().map(AttTagAssetRelDO::getTagId).collect(Collectors.toSet());
        attTagAssetRelMapper.delete("asset_id", createReqVO.getAssetId());
        Set<String> tagIds = new LinkedHashSet<>(createReqVO.getTagIds());
        for (String tagId : tagIds) {
            AttTagAssetRelDO relDo = new AttTagAssetRelDO();
            relDo.setAssetId(createReqVO.getAssetId());
            relDo.setTagId(tagId);
            attTagAssetRelMapper.insert(relDo);
        }
        affectedTagIds.addAll(tagIds);
        affectedTagIds.forEach(attTagMapper::refreshAssetCount);
        return 1L;
    }

    @Override
    public int updateAttTagAssetRel(AttTagAssetRelSaveReqVO updateReqVO) {
        // Validation

        // Update tag and asset association relationship
        AttTagAssetRelDO updateObj = BeanUtils.toBean(updateReqVO, AttTagAssetRelDO.class);
        return attTagAssetRelMapper.updateById(updateObj);
    }
    @Override
    public int removeAttTagAssetRel(Collection<Long> idList) {
        // Batch delete tag and asset association relationship
        return attTagAssetRelMapper.deleteBatchIds(idList);
    }

    @Override
    public AttTagAssetRelDO getAttTagAssetRelById(Long id) {
        return attTagAssetRelMapper.selectById(id);
    }

    @Override
    public List<AttTagAssetRelDO> getAttTagAssetRelList() {
        return attTagAssetRelMapper.selectList();
    }

    @Override
    public Map<Long, AttTagAssetRelDO> getAttTagAssetRelMap() {
        List<AttTagAssetRelDO> attTagAssetRelList = attTagAssetRelMapper.selectList();
        return attTagAssetRelList.stream()
                .collect(Collectors.toMap(
                        AttTagAssetRelDO::getId,
                        attTagAssetRelDO -> attTagAssetRelDO,
                        // Keep existing value
                        (existing, replacement) -> existing
                ));
    }


        /**
         * Import tag and asset association relationship data
         *
         *  importExcelList tag and asset association relationship data list
         * @param isUpdateSupport Whether to support update; if already exists, update the data
         *  operName Operator
         *  Result
         */
        @Override
        public String importAttTagAssetRel(List<AttTagAssetRelRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("att.error.import.empty", "Import data cannot be empty!");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (AttTagAssetRelRespVO respVO : importExcelList) {
                try {
                    AttTagAssetRelDO attTagAssetRelDO = BeanUtils.toBean(respVO, AttTagAssetRelDO.class);
                    Long attTagAssetRelId = respVO.getId();
                    if (isUpdateSupport) {
                        if (attTagAssetRelId != null) {
                            AttTagAssetRelDO existingAttTagAssetRel = attTagAssetRelMapper.selectById(attTagAssetRelId);
                            if (existingAttTagAssetRel != null) {
                                attTagAssetRelMapper.updateById(attTagAssetRelDO);
                                successNum++;
                                successMessages.add(MessageUtils.messageWithFallback("att.import.update.success",
                                        "Update succeeded, record with ID " + attTagAssetRelId + " (tag and asset association).", attTagAssetRelId, "tag and asset association"));
                            } else {
                                failureNum++;
                                failureMessages.add(MessageUtils.messageWithFallback("att.import.update.fail",
                                        "Update failed, record with ID " + attTagAssetRelId + " (tag and asset association) does not exist.", attTagAssetRelId, "tag and asset association"));
                            }
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("att.import.update.id.missing",
                                    "Update failed, the ID of some record does not exist."));
                        }
                    } else {
                        QueryWrapper<AttTagAssetRelDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", attTagAssetRelId);
                        AttTagAssetRelDO existingAttTagAssetRel = attTagAssetRelMapper.selectOne(queryWrapper);
                        if (existingAttTagAssetRel == null) {
                            attTagAssetRelMapper.insert(attTagAssetRelDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("att.import.insert.success",
                                    "Insert succeeded, record with ID " + attTagAssetRelId + " (tag and asset association).", attTagAssetRelId, "tag and asset association"));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("att.import.insert.fail",
                                    "Insert failed, record with ID " + attTagAssetRelId + " (tag and asset association) already exists.", attTagAssetRelId, "tag and asset association"));
                        }
                    }
                } catch (Exception e) {
                    failureNum++;
                    String errorMsg = MessageUtils.messageWithFallback("att.import.error.detail",
                "Import failed, error: " + e.getMessage(), e.getMessage());
                    failureMessages.add(errorMsg);
                    log.error(errorMsg, e);
                }
            }
            StringBuilder resultMsg = new StringBuilder();
            if (failureNum > 0) {
                String failureDetails = String.join("<br/>", failureMessages);
                resultMsg.append(MessageUtils.messageWithFallback("att.import.result.fail",
                        "Import failed! " + failureNum + " records have incorrect format. Errors:<br/>" + failureDetails,
                        failureNum, failureDetails));
                throw new ServiceException("att.error.import.fail", resultMsg.toString(), resultMsg.toString());
            } else {
                resultMsg.append(MessageUtils.messageWithFallback("att.import.result.success",
                        "All data imported successfully! Total: " + successNum + " records.", successNum));
            }
            return resultMsg.toString();
        }

    @Override
    public int removeAttTagAssetRel(Long id, AttTagAssetRelPageReqVO attTagAssetRel) {
        AttTagRespVO attTagById = attTagService.getAttTagById(Convert.toLong(attTagAssetRel.getTagId()));
        attTagById.setAeestCount(attTagById.getAeestCount() - 1);
        AttTagSaveReqVO bean = BeanUtils.toBean(attTagById, AttTagSaveReqVO.class);
        attTagService.updateAttTag(bean);
        return attTagAssetRelMapper.deleteById(id);
    }

    @Override
    public List<AttTagAssetRelRespDTO> getApiList(AttTagAssetRelReqDTO attApiCatReqDTO) {
        List<AttTagAssetRelDO> attTagAssetRelDOS = attTagAssetRelMapper.selectList();
        return BeanUtils.toBean(attTagAssetRelDOS, AttTagAssetRelRespDTO.class);
    }

    @Override
    public void deleteRelByUpdateTag(Long assetId) {
        List<AttTagAssetRelDO> attTagAssetRelDOS = attTagAssetRelMapper.selectList("asset_id", assetId);
        Map<Long, AttTagDO> collect = attTagService.list().stream().collect(Collectors.toMap(s -> s.getId(), Function.identity()));
        for (AttTagAssetRelDO attTagAssetRelDO : attTagAssetRelDOS) {
            AttTagDO attTagDO1 = collect.get(Convert.toLong(attTagAssetRelDO.getTagId()));
            attTagDO1.setAeestCount(attTagDO1.getAeestCount() - 1);
            AttTagSaveReqVO bean = BeanUtils.toBean(attTagDO1, AttTagSaveReqVO.class);
            attTagService.updateAttTag(bean);
        }
    }
}
