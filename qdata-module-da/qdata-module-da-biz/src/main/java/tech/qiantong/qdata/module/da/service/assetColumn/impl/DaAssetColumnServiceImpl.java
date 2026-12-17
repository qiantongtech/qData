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

package tech.qiantong.qdata.module.da.service.assetColumn.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import tech.qiantong.qdata.module.da.dal.mapper.termColumnRel.DaTermColumnRelMapper;
import tech.qiantong.qdata.module.da.dal.mapper.term.DaTermMapper;
import tech.qiantong.qdata.module.da.dal.dataobject.term.DaTermDO;
import tech.qiantong.qdata.module.da.dal.dataobject.termColumnRel.DaTermColumnRelDO;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeList.DgDesensitizeAssetcolumnDO;
import tech.qiantong.qdata.module.dg.service.desensitizeList.IDgDesensitizeAssetcolumnService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.controller.admin.assetColumn.vo.DaAssetColumnPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetColumn.vo.DaAssetColumnRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetColumn.vo.DaAssetColumnSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.asset.DaAssetDO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetColumn.DaAssetColumnDO;
import tech.qiantong.qdata.module.da.dal.mapper.assetColumn.DaAssetColumnMapper;
import tech.qiantong.qdata.module.da.service.asset.IDaAssetService;
import tech.qiantong.qdata.module.da.service.assetColumn.IDaAssetColumnService;
import tech.qiantong.qdata.module.dp.api.dataElem.dto.DpDataElemAssetRelReqDTO;
import tech.qiantong.qdata.module.dp.api.dataElem.dto.DpDataElemRespDTO;
import tech.qiantong.qdata.module.dp.api.service.dataElem.IDataElemRuleRelService;
import tech.qiantong.qdata.module.dp.api.service.model.IDpModelApiService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Data Asset Column Service Business Layer Processing
 *
 * @author lhs
 * @date 2025-01-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DaAssetColumnServiceImpl extends ServiceImpl<DaAssetColumnMapper, DaAssetColumnDO> implements IDaAssetColumnService {
    @Resource
    private DaAssetColumnMapper daAssetColumnMapper;
    @Resource
    private IDpModelApiService iDpModelApiService;
    @Resource
    private IDataElemRuleRelService dataElemRuleRelService;
    @Resource
    private IDaAssetService daAssetService;
    @Resource
    private DaTermColumnRelMapper termRelationMapper;
    @Resource
    private DaTermMapper termMapper;
    @Resource
    private IDgDesensitizeAssetcolumnService categoryRelations;

    @Override
    public void replaceTerms(String columnId, List<String> termIds) {
        if (StringUtils.isBlank(columnId) || termIds == null) {
            throw new ServiceException("请指定资产字段和术语");
        }
        DaAssetColumnDO column = daAssetColumnMapper.selectOne(Wrappers.<DaAssetColumnDO>lambdaQuery()
                .eq(DaAssetColumnDO::getId, Long.valueOf(columnId)).last("FOR UPDATE"));
        if (column == null) {
            throw new ServiceException("资产字段不存在");
        }
        Set<Long> requested = termIds.stream().map(Long::valueOf).collect(Collectors.toSet());
        List<DaTermColumnRelDO> previous = termRelationMapper.selectList("column_id", columnId);
        Set<Long> affected = previous.stream().map(rel -> Long.valueOf(rel.getTermId())).collect(Collectors.toSet());
        affected.addAll(requested);
        if (!affected.isEmpty()) {
            List<DaTermDO> terms = termMapper.selectForUpdate(affected);
            if (!terms.stream().map(DaTermDO::getId).collect(Collectors.toSet()).containsAll(requested)) {
                throw new ServiceException("所选术语不存在");
            }
        }
        termRelationMapper.delete(Wrappers.<DaTermColumnRelDO>lambdaQuery().eq(DaTermColumnRelDO::getColumnId, columnId));
        for (Long termId : requested) {
            DaTermColumnRelDO relation = new DaTermColumnRelDO();
            relation.setAssetId(String.valueOf(column.getAssetId()));
            relation.setColumnId(columnId);
            relation.setTermId(termId.toString());
            termRelationMapper.insert(relation);
        }
        affected.forEach(termMapper::refreshColumnCount);
    }


    @Override
    public AjaxResult getColumnByAssetId(DaAssetColumnPageReqVO pageReqVO) {
        if (StringUtils.isEmpty(pageReqVO.getAssetId())) {//Asset ID cannot be empty
            return AjaxResult.error(MessageUtils.messageWithFallback("da.error.asset.id.empty", "Asset ID cannot be empty"));
        }
        List<DaAssetColumnDO> list = this.lambdaQuery()
                .eq(DaAssetColumnDO::getAssetId, pageReqVO.getAssetId())
                .eq(DaAssetColumnDO::getDelFlag, 0)
                .orderByAsc(DaAssetColumnDO::getId)
                .list();

        for (DaAssetColumnDO daAssetColumnDO : list) {
            Set<Long> dpDataElemListByAssetIdApi = iDpModelApiService.getDpDataElemListByAssetIdAndColumnId(daAssetColumnDO.getAssetId(), daAssetColumnDO.getId());
            daAssetColumnDO.setElementId(dpDataElemListByAssetIdApi);
            if (dpDataElemListByAssetIdApi.size() > 0) {
                daAssetColumnDO.setCleanRuleList(dataElemRuleRelService.listByDataElemIdList(new ArrayList<>(dpDataElemListByAssetIdApi), "2"));
            }
        }
        return AjaxResult.success(list);
    }

    @Override
    public List<DaAssetColumnDO> getDaAssetColumnList(DaAssetColumnPageReqVO pageReqVO) {
        MPJLambdaWrapper<DaAssetColumnDO> lambdaWrapper = new MPJLambdaWrapper();
        lambdaWrapper.eq(StringUtils.isNotEmpty(pageReqVO.getAssetId()), DaAssetColumnDO::getAssetId, pageReqVO.getAssetId())
                .eq(StringUtils.isNotEmpty(pageReqVO.getSensitiveLevelId()), DaAssetColumnDO::getSensitiveLevelId, pageReqVO.getSensitiveLevelId());
        return daAssetColumnMapper.selectList(lambdaWrapper);
    }

    @Override
    public PageResult<DaAssetColumnDO> getDaAssetColumnPageByTermId(DaAssetColumnPageReqVO query) {
        if (query.getTermId() == null) {
            return PageResult.empty();
        }
        return daAssetColumnMapper.selectPageByTermId(query);
    }

    @Override
    public PageResult<DaAssetColumnDO> getDaAssetColumnPage(DaAssetColumnPageReqVO pageReqVO) {
        if (StringUtils.isEmpty(pageReqVO.getAssetId())) {
            return PageResult.empty();
        }
        PageResult<DaAssetColumnDO> daAssetColumnDOPageResult = daAssetColumnMapper.selectPage(pageReqVO);
        List<DaAssetColumnDO> rows = daAssetColumnDOPageResult.getRows();
        if (rows.isEmpty()) {
            return daAssetColumnDOPageResult;
        }
        List<Long> columnIds = rows.stream().map(DaAssetColumnDO::getId).collect(Collectors.toList());
        Map<String, List<DaTermColumnRelDO>> terms = termRelationMapper.selectTerms(columnIds).stream()
                .collect(Collectors.groupingBy(DaTermColumnRelDO::getColumnId));
        for (DaAssetColumnDO column : rows) {
            List<DaTermColumnRelDO> relations = terms.getOrDefault(column.getId().toString(), Collections.emptyList());
            column.setTermIds(relations.stream().map(DaTermColumnRelDO::getTermId).collect(Collectors.toList()));
            column.setTerms(relations.stream().map(DaTermColumnRelDO::getTermName).collect(Collectors.toList()));
        }
        Set<Long> ids = rows.stream().map(DaAssetColumnDO::getDataElemCodeId).collect(Collectors.toSet());
        List<DpDataElemRespDTO> dpDataElemListByAssetId = iDpModelApiService.getDpDataElemListByAssetId(Long.valueOf(pageReqVO.getAssetId()), ids);
        for (DaAssetColumnDO daAssetColumnDO : rows) {
            String elementName = "";
            for (DpDataElemRespDTO dpDataElemRespDTO : dpDataElemListByAssetId) {
                if (dpDataElemRespDTO.getId().equals(daAssetColumnDO.getDataElemCodeId())) {
                    daAssetColumnDO.setDataElemCodeName(dpDataElemRespDTO.getName());
                }
                if (dpDataElemRespDTO.getColumnId() != null && dpDataElemRespDTO.getColumnId().contains(daAssetColumnDO.getId())) {
            elementName = MessageUtils.messageWithFallback(
                    "da.label.multiple.items", "{0} and others", dpDataElemRespDTO.getName());
                }
            }
            daAssetColumnDO.setRelDataElmeName(elementName);
        }
        return daAssetColumnDOPageResult;
    }

    @Override
    public Long createDaAssetColumn(DaAssetColumnSaveReqVO createReqVO) {
        DaAssetColumnDO column = BeanUtils.toBean(createReqVO, DaAssetColumnDO.class);
        normalizeCodeTableBinding(column);
        daAssetColumnMapper.insert(column);
        if (column.getDataElemCodeId() != null
                || ("1".equals(column.getRelDataElmeFlag()) && createReqVO.getElementId() != null)) {
            DaAssetDO asset = daAssetService.getById(column.getAssetId());
            if (asset == null) {
                throw new ServiceException("da.error.asset.notfound", "Data asset does not exist");
            }
            syncElementAssetRelation(createReqVO, asset, column);
        }
        return column.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateDaAssetColumn(DaAssetColumnSaveReqVO updateReqVO) {
        DaAssetDO daAssetDO = daAssetService.getById(updateReqVO.getAssetId());
        if (daAssetDO == null) {
            throw new ServiceException("da.error.asset.notfound", "Data asset does not exist");
        }
        DaAssetColumnDO existing = daAssetColumnMapper.selectById(updateReqVO.getId());
        if (existing == null || !Objects.equals(existing.getAssetId(), daAssetDO.getId())) {
            throw new ServiceException("资产字段不存在或不属于当前资产");
        }
        DaAssetColumnDO updateObj = BeanUtils.toBean(updateReqVO, DaAssetColumnDO.class);
        if (updateObj.getColumnName() == null) {
            updateObj.setColumnName(existing.getColumnName());
        }
        normalizeCodeTableBinding(updateObj);
        int updated = daAssetColumnMapper.updateDaAssetColumn(updateObj);
        if (updated > 0) {
            syncElementAssetRelation(updateReqVO, daAssetDO, updateObj);
        }
        if (updated > 0 && updateReqVO.isDataCategorySpecified()) {
            categoryRelations.remove(Wrappers.<DgDesensitizeAssetcolumnDO>lambdaQuery()
                    .eq(DgDesensitizeAssetcolumnDO::getAssetcolumnId, updateObj.getId()));
            if (updateReqVO.getDataCategoryId() != null) {
                DgDesensitizeAssetcolumnDO relation = new DgDesensitizeAssetcolumnDO();
                relation.setAssetId(daAssetDO.getId());
                relation.setAssetcolumnId(updateObj.getId());
                relation.setDataCategoryId(updateReqVO.getDataCategoryId());
                categoryRelations.save(relation);
            }
        }
        return updated;
    }

    private void normalizeCodeTableBinding(DaAssetColumnDO column) {
        if (!"1".equals(column.getDataElemCodeFlag())) {
            column.setDataElemCodeId(null);
        } else if (column.getDataElemCodeId() == null || column.getDataElemCodeId() <= 0) {
            throw new ServiceException("请选择有效的代码表");
        }
    }

    private void syncElementAssetRelation(DaAssetColumnSaveReqVO request, DaAssetDO asset, DaAssetColumnDO column) {
        DpDataElemAssetRelReqDTO relation = new DpDataElemAssetRelReqDTO();
        relation.setAssetId(asset.getId());
        relation.setTableName(asset.getTableName());
        relation.setColumnId(column.getId());
        relation.setColumnName(column.getColumnName());
        relation.setDataElemCodeId(column.getDataElemCodeId());
        relation.setElementIds("0".equals(request.getRelDataElmeFlag()) ? Collections.emptySet() : request.getElementId());
        if (!iDpModelApiService.updateElementAssetRelation(relation)) {
            throw new ServiceException("数据元和代码表资产关系更新失败");
        }
    }

    @Override
    public int removeDaAssetColumn(Collection<Long> idList) {
        // Batch delete data asset columns
        return daAssetColumnMapper.deleteBatchIds(idList);
    }

    @Override
    public DaAssetColumnDO getDaAssetColumnById(Long id) {
        DaAssetColumnDO daAssetColumnDO = daAssetColumnMapper.selectById(id);
        if (daAssetColumnDO == null) {
            return null;
        }
        DgDesensitizeAssetcolumnDO relation = categoryRelations.getDgDesensitizeAssetcolumnByAid(id);
        daAssetColumnDO.setDataCategoryId(relation == null ? null : relation.getDataCategoryId());
        // Query data element id
        Set<Long> dpDataElemListByAssetIdApi = iDpModelApiService.getDpDataElemListByAssetIdApi(daAssetColumnDO.getId());
        daAssetColumnDO.setElementId(dpDataElemListByAssetIdApi);
        return daAssetColumnDO;
    }

    @Override
    public List<DaAssetColumnDO> getDaAssetColumnList() {
        return daAssetColumnMapper.selectList();
    }

    @Override
    public Map<Long, DaAssetColumnDO> getDaAssetColumnMap() {
        List<DaAssetColumnDO> daAssetColumnList = daAssetColumnMapper.selectList();
        return daAssetColumnList.stream()
                .collect(Collectors.toMap(
                        DaAssetColumnDO::getId,
                        daAssetColumnDO -> daAssetColumnDO,
                        // Keep existing value
                        (existing, replacement) -> existing
                ));
    }


    /**
     * Import data asset column data
     *
     * @param importExcelList Data asset column data list
     * @param isUpdateSupport Whether to update if already exists
     * @param operName        Operator user
     * @return Result
     */
    @Override
    public String importDaAssetColumn(List<DaAssetColumnRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("da.error.import.empty", "Import data cannot be empty!");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DaAssetColumnRespVO respVO : importExcelList) {
            try {
                DaAssetColumnDO daAssetColumnDO = BeanUtils.toBean(respVO, DaAssetColumnDO.class);
                Long daAssetColumnId = respVO.getId();
                if (isUpdateSupport) {
                    if (daAssetColumnId != null) {
                        DaAssetColumnDO existingDaAssetColumn = daAssetColumnMapper.selectById(daAssetColumnId);
                        if (existingDaAssetColumn != null) {
                            daAssetColumnMapper.updateById(daAssetColumnDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("da.import.update.success",
                                    "Data update successful, ID {0} {1} record.", daAssetColumnId, MessageUtils.messageWithFallback("da.entity.asset.column", "Data asset column")));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("da.import.update.fail",
                                    "Data update failed, ID {0} {1} record does not exist.", daAssetColumnId, MessageUtils.messageWithFallback("da.entity.asset.column", "Data asset column")));
                        }
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("da.import.update.id.missing",
                                "Data update failed, record ID does not exist."));
                    }
                } else {
                    QueryWrapper<DaAssetColumnDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", daAssetColumnId);
                    DaAssetColumnDO existingDaAssetColumn = daAssetColumnMapper.selectOne(queryWrapper);
                    if (existingDaAssetColumn == null) {
                        daAssetColumnMapper.insert(daAssetColumnDO);
                        successNum++;
                        successMessages.add(MessageUtils.messageWithFallback("da.import.insert.success",
                                "Data insert successful, ID {0} {1} record.", daAssetColumnId, MessageUtils.messageWithFallback("da.entity.asset.column", "Data asset column")));
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("da.import.insert.fail",
                                "Data insert failed, ID {0} {1} record already exists.", daAssetColumnId, MessageUtils.messageWithFallback("da.entity.asset.column", "Data asset column")));
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = MessageUtils.messageWithFallback("da.import.error.detail",
                "Data import failed, error: {0}", e.getMessage());
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            String failureDetails = String.join("<br/>", failureMessages);
            resultMsg.append(MessageUtils.messageWithFallback("da.import.result.fail",
                    "Import failed! {0} records have incorrect format, errors:<br/>{1}",
                    failureNum, failureDetails));
            throw new ServiceException("da.error.import.fail", resultMsg.toString(), resultMsg.toString());
        } else {
            resultMsg.append(MessageUtils.messageWithFallback("da.import.result.success",
                    "Congratulations! All data imported! Total: {0} records.", successNum));
        }
        return resultMsg.toString();
    }
}
