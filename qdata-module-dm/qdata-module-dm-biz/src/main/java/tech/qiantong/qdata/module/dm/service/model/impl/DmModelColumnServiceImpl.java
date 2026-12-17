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

package tech.qiantong.qdata.module.dm.service.model.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnLogicModelRelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelColumnMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.model.IDmModelColumnLogicModelRelService;
import tech.qiantong.qdata.module.dm.service.model.IDmModelColumnService;
import tech.qiantong.qdata.module.dm.service.model.IDmModelLogService;
import tech.qiantong.qdata.module.dm.utils.model.DmModelColumnSizeUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 逻辑模型属性信息Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmModelColumnServiceImpl  extends ServiceImpl<DmModelColumnMapper,DmModelColumnDO> implements IDmModelColumnService {
    @Resource
    private DmModelColumnMapper dmModelColumnMapper;
    @Resource
    private IDmModelColumnLogicModelRelService dimensionRelations;
    @Resource
    private DmModelMapper dmModelMapper;
    @Lazy
    @Resource
    private IDmModelLogService dmModelLogService;

    @Override
    public PageResult<DmModelColumnRespVO> getDmModelColumnPage(DmModelColumnPageReqVO pageReqVO) {
        PageResult<DmModelColumnRespVO> page = dmModelColumnMapper.selectPage(pageReqVO);
        if (page.getRows() != null && !page.getRows().isEmpty()) {
            // 列表页一次性回填所有字段的维度配置，保证表设计页面可直接展示已保存关联。
            Map<Long, List<tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogicModelRelRespVO>> relations =
                    dimensionRelations.loadDimensionRelations(page.getRows().stream().map(DmModelColumnRespVO::getId).collect(Collectors.toList()));
            page.getRows().forEach(column -> column.setDimensionRelations(relations.getOrDefault(column.getId(), new ArrayList<>())));
        }
        return page;
    }

    @Override
    public Long createDmModelColumn(DmModelColumnSaveReqVO createReqVO) {
        validateStandardReference(createReqVO);
        DmModelColumnDO column = BeanUtils.toBean(createReqVO, DmModelColumnDO.class);
        // 字段及版本日志统一保存，返回日志服务回填的新增字段ID。
        return applyModelColumnChanges(column.getModelId(), column, null, null);
    }

    @Override
    public int updateDmModelColumn(DmModelColumnSaveReqVO updateReqVO) {
        validateStandardReference(updateReqVO);

        DmModelColumnDO updateObj = BeanUtils.toBean(updateReqVO, DmModelColumnDO.class);
        DmModelColumnDO existingColumn = dmModelColumnMapper.selectById(updateObj.getId());
        if (existingColumn == null) {
            throw new ServiceException("修改字段不存在");
        }
        // 以原字段的模型归属组装快照，防止修改请求将字段迁移到其他模型。
        applyModelColumnChanges(existingColumn.getModelId(), null, updateObj, null);
        return 1;
    }

    private void validateStandardReference(DmModelColumnSaveReqVO reqVO) {
        if (reqVO.getDataElemId() != null && reqVO.getDataElemCodeId() != null) {
            throw new ServiceException("标准数据元和标准代码表不能同时选择");
        }
        String name = reqVO.getEngName();
        Long length = DmModelColumnSizeUtils.precision(reqVO.getColumnType(), reqVO.getColumnLength(), name);
        Long scale = DmModelColumnSizeUtils.scale(reqVO.getColumnType(), length, reqVO.getColumnScale(), name);
        reqVO.setColumnLength(length);
        reqVO.setColumnScale(scale);
    }

    @Override
    public int removeDmModelColumn(Collection<Long> idList) {
        if (idList == null || idList.isEmpty()) {
            return 0;
        }
        Set<Long> columnIds = new HashSet<>(idList);
        if (columnIds.contains(null)) {
            throw new ServiceException("删除字段ID不能为空");
        }
        List<DmModelColumnDO> deletedColumns = dmModelColumnMapper.selectBatchIds(columnIds);
        if (deletedColumns.size() != columnIds.size()) {
            throw new ServiceException("删除字段不存在");
        }
        Long modelId = deletedColumns.get(0).getModelId();
        // 完整快照仅对应一个模型，跨模型删除必须在写入前拒绝。
        for (DmModelColumnDO column : deletedColumns) {
            if (modelId == null || !modelId.equals(column.getModelId())) {
                throw new ServiceException("删除字段必须属于同一个模型");
            }
        }
        applyModelColumnChanges(modelId, null, null, deletedColumns);
        return deletedColumns.size();
    }

    @Override
    public DmModelColumnDO getDmModelColumnById(Long id) {
        DmModelColumnDO column = dmModelColumnMapper.selectById(id);
        return column;
    }

    @Override
    public List<DmModelColumnDO> getDmModelColumnList() {
        List<DmModelColumnDO> columns = dmModelColumnMapper.selectList();
        return columns;
    }

    @Override
    public List<DmModelColumnDO> getDmModelColumnList(DmModelColumnSaveReqVO reqVO) {
        DmModelColumnPageReqVO dpModelColumnPageReqVO = BeanUtils.toBean(reqVO, DmModelColumnPageReqVO.class);
        MPJLambdaWrapper<DmModelColumnDO> wrapper = new MPJLambdaWrapper<>();
        wrapper.selectAll(DmModelColumnDO.class)
                .select("t2.NAME AS dataElemName")
                .leftJoin("DP_DATA_ELEM t2 on t.DATA_ELEM_ID = t2.ID AND t2.DEL_FLAG = '0'")
                .eq(dpModelColumnPageReqVO.getModelId() != null, DmModelColumnDO::getModelId,
                        dpModelColumnPageReqVO.getModelId())
                .like(StringUtils.isNotBlank(dpModelColumnPageReqVO.getEngName()), DmModelColumnDO::getEngName,
                        dpModelColumnPageReqVO.getEngName())
                .like(StringUtils.isNotBlank(dpModelColumnPageReqVO.getCnName()), DmModelColumnDO::getCnName,
                        dpModelColumnPageReqVO.getCnName())
                .eq(StringUtils.isNotBlank(dpModelColumnPageReqVO.getColumnType()), DmModelColumnDO::getColumnType,
                        dpModelColumnPageReqVO.getColumnType())
                .eq(dpModelColumnPageReqVO.getColumnLength() != null, DmModelColumnDO::getColumnLength,
                        dpModelColumnPageReqVO.getColumnLength())
                .eq(dpModelColumnPageReqVO.getColumnScale() != null, DmModelColumnDO::getColumnScale,
                        dpModelColumnPageReqVO.getColumnScale())
                .eq(StringUtils.isNotBlank(dpModelColumnPageReqVO.getDefaultValue()), DmModelColumnDO::getDefaultValue,
                        dpModelColumnPageReqVO.getDefaultValue())
                .eq(dpModelColumnPageReqVO.getPkFlag() != null, DmModelColumnDO::getPkFlag,
                        dpModelColumnPageReqVO.getPkFlag())
                .eq(dpModelColumnPageReqVO.getNullableFlag() != null, DmModelColumnDO::getNullableFlag,
                        dpModelColumnPageReqVO.getNullableFlag())
                .eq(dpModelColumnPageReqVO.getSortOrder() != null, DmModelColumnDO::getSortOrder,
                        dpModelColumnPageReqVO.getSortOrder())
                .eq(dpModelColumnPageReqVO.getDataElemId() != null, DmModelColumnDO::getDataElemId,
                        dpModelColumnPageReqVO.getDataElemId())
                .eq(dpModelColumnPageReqVO.getCreateTime() != null, DmModelColumnDO::getCreateTime,
                        dpModelColumnPageReqVO.getCreateTime());
        List<DmModelColumnDO> columns = dmModelColumnMapper.selectJoinList(DmModelColumnDO.class, wrapper);
        return columns;
    }

    @Override
    public Map<Long, DmModelColumnDO> getDmModelColumnMap() {
        List<DmModelColumnDO> dmModelColumnList = dmModelColumnMapper.selectList();
        return dmModelColumnList.stream()
                .collect(Collectors.toMap(
                        DmModelColumnDO::getId,
                        dmModelColumnDO -> dmModelColumnDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入逻辑模型属性信息数据
         *
         * @param importExcelList 逻辑模型属性信息数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmModelColumn(List<DmModelColumnRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmModelColumnRespVO respVO : importExcelList) {
                try {
                    DmModelColumnDO dmModelColumnDO = BeanUtils.toBean(respVO, DmModelColumnDO.class);
                    Long dmModelColumnId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmModelColumnId != null) {
                            DmModelColumnDO existingDmModelColumn = dmModelColumnMapper.selectById(dmModelColumnId);
                            if (existingDmModelColumn != null) {
                                dmModelColumnMapper.updateById(dmModelColumnDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmModelColumnId + " 的逻辑模型属性信息记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmModelColumnId + " 的逻辑模型属性信息记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmModelColumnDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmModelColumnId);
                        DmModelColumnDO existingDmModelColumn = dmModelColumnMapper.selectOne(queryWrapper);
                        if (existingDmModelColumn == null) {
                            dmModelColumnMapper.insert(dmModelColumnDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmModelColumnId + " 的逻辑模型属性信息记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmModelColumnId + " 的逻辑模型属性信息记录已存在。");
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
    public void removeByModelIds(Collection<Long> idList) {
        this.remove(Wrappers.lambdaUpdate(DmModelColumnDO.class)
                .in(DmModelColumnDO::getModelId, idList));
    }

    /**
     * 将字段增删改参数合并为模型的完整字段快照，由日志服务统一保存变更及版本。
     * 修改字段按完整字段信息传入，维度关联未传时保留原配置。
     */
    private Long applyModelColumnChanges(Long modelId, DmModelColumnDO addColumn,
                                         DmModelColumnDO updateColumn, List<DmModelColumnDO> delColumnList) {
        if (modelId == null) {
            throw new ServiceException("模型ID不能为空");
        }
        DmModelDO model = dmModelMapper.selectById(modelId);
        if (model == null) {
            throw new ServiceException("逻辑模型不存在");
        }

        // 日志服务以完整列表识别删除，因此必须保留所有未涉及本次变更的字段。
        List<DmModelColumnDO> columns = dmModelColumnMapper.selectList(
                Wrappers.lambdaQuery(DmModelColumnDO.class)
                        .eq(DmModelColumnDO::getModelId, modelId));
        Map<Long, DmModelColumnDO> columnsById = new LinkedHashMap<>();
        Map<Long, List<DmModelColumnLogicModelRelDO>> relationsByColumnId = dimensionRelations.list(
                        Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class)
                                .eq(DmModelColumnLogicModelRelDO::getModelId, modelId)
                                .eq(DmModelColumnLogicModelRelDO::getValidFlag, Boolean.TRUE))
                .stream().collect(Collectors.groupingBy(DmModelColumnLogicModelRelDO::getColumnId));
        for (DmModelColumnDO column : columns) {
            column.setDimensionRelations(relationsByColumnId.getOrDefault(column.getId(), Collections.emptyList()));
            columnsById.put(column.getId(), column);
        }

        if (updateColumn != null) {
            DmModelColumnDO oldColumn = columnsById.get(updateColumn.getId());
            if (oldColumn == null || (updateColumn.getModelId() != null
                    && !modelId.equals(updateColumn.getModelId()))) {
                throw new ServiceException("修改字段不存在或不属于当前模型");
            }
            DmModelColumnDO replacement = BeanUtils.toBean(updateColumn, DmModelColumnDO.class);
            replacement.setModelId(modelId);
            if (replacement.getDimensionRelations() == null) {
                replacement.setDimensionRelations(oldColumn.getDimensionRelations());
            }
            columnsById.put(replacement.getId(), replacement);
        }

        if (delColumnList != null) {
            for (DmModelColumnDO deletedColumn : delColumnList) {
                if (deletedColumn == null || deletedColumn.getId() == null
                        || !columnsById.containsKey(deletedColumn.getId())
                        || (deletedColumn.getModelId() != null && !modelId.equals(deletedColumn.getModelId()))) {
                    throw new ServiceException("删除字段不存在或不属于当前模型");
                }
                if (updateColumn != null && deletedColumn.getId().equals(updateColumn.getId())) {
                    throw new ServiceException("同一字段不能同时修改和删除");
                }
            }
            for (DmModelColumnDO deletedColumn : delColumnList) {
                columnsById.remove(deletedColumn.getId());
            }
        }

        List<DmModelColumnDO> updatedColumns = new ArrayList<>(columnsById.values());
        DmModelColumnDO newColumn = null;
        if (addColumn != null) {
            if (addColumn.getModelId() != null && !modelId.equals(addColumn.getModelId())) {
                throw new ServiceException("新增字段不属于当前模型");
            }
            // 使用副本补齐模型归属，避免日志服务回填ID和版本时修改调用方参数。
            newColumn = BeanUtils.toBean(addColumn, DmModelColumnDO.class);
            newColumn.setId(null);
            newColumn.setModelId(modelId);
            updatedColumns.add(newColumn);
        }

        // 英文名称是日志服务的首选匹配键，重复名称会导致增删改被错误识别。
        Set<String> columnNames = new HashSet<>();
        for (DmModelColumnDO column : updatedColumns) {
            if (StringUtils.isBlank(column.getEngName()) || !columnNames.add(column.getEngName())) {
                throw new ServiceException("字段英文名称不能为空或重复");
            }
        }
        if (!Boolean.TRUE.equals(dmModelLogService.updateModelLog(model, updatedColumns, "2"))) {
            throw new ServiceException("更新模型版本日志失败");
        }
        return newColumn == null ? null : newColumn.getId();
    }

}
