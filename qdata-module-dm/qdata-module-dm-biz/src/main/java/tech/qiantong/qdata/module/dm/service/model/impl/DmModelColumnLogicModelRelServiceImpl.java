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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogicModelRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogicModelRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogicModelRelSaveReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnLogicModelRelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelColumnLogicModelRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.model.IDmModelColumnLogicModelRelService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 逻辑模型-属性信息维度逻辑模型关联关系Service业务层处理
 *
 * @author FXB
 * @date 2026-10-12
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmModelColumnLogicModelRelServiceImpl  extends ServiceImpl<DmModelColumnLogicModelRelMapper,DmModelColumnLogicModelRelDO> implements IDmModelColumnLogicModelRelService {
    @Resource
    private DmModelColumnLogicModelRelMapper dmModelColumnLogicModelRelMapper;
    @Resource private DmModelMapper modelMapper;
    @Resource private DmEntityMapper entityMapper;

    @Override
    public PageResult<DmModelColumnLogicModelRelDO> getDmModelColumnLogicModelRelPage(DmModelColumnLogicModelRelPageReqVO pageReqVO) {
        return dmModelColumnLogicModelRelMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmModelColumnLogicModelRel(DmModelColumnLogicModelRelSaveReqVO createReqVO) {
        DmModelColumnLogicModelRelDO dictType = BeanUtils.toBean(createReqVO, DmModelColumnLogicModelRelDO.class);
        dmModelColumnLogicModelRelMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmModelColumnLogicModelRel(DmModelColumnLogicModelRelSaveReqVO updateReqVO) {
        // 相关校验

        // 更新逻辑模型-属性信息维度逻辑模型关联关系
        DmModelColumnLogicModelRelDO updateObj = BeanUtils.toBean(updateReqVO, DmModelColumnLogicModelRelDO.class);
        return dmModelColumnLogicModelRelMapper.updateById(updateObj);
    }
    @Override
    public int removeDmModelColumnLogicModelRel(Collection<Long> idList) {
        // 批量删除逻辑模型-属性信息维度逻辑模型关联关系
        return dmModelColumnLogicModelRelMapper.deleteBatchIds(idList);
    }

    @Override
    public DmModelColumnLogicModelRelDO getDmModelColumnLogicModelRelById(Long id) {
        return dmModelColumnLogicModelRelMapper.selectById(id);
    }

    @Override
    public List<DmModelColumnLogicModelRelDO> getDmModelColumnLogicModelRelList() {
        return dmModelColumnLogicModelRelMapper.selectList();
    }

    @Override
    public Map<Long, DmModelColumnLogicModelRelDO> getDmModelColumnLogicModelRelMap() {
        List<DmModelColumnLogicModelRelDO> dmModelColumnLogicModelRelList = dmModelColumnLogicModelRelMapper.selectList();
        return dmModelColumnLogicModelRelList.stream()
                .collect(Collectors.toMap(
                        DmModelColumnLogicModelRelDO::getId,
                        dmModelColumnLogicModelRelDO -> dmModelColumnLogicModelRelDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入逻辑模型-属性信息维度逻辑模型关联关系数据
         *
         * @param importExcelList 逻辑模型-属性信息维度逻辑模型关联关系数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmModelColumnLogicModelRel(List<DmModelColumnLogicModelRelRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmModelColumnLogicModelRelRespVO respVO : importExcelList) {
                try {
                    DmModelColumnLogicModelRelDO dmModelColumnLogicModelRelDO = BeanUtils.toBean(respVO, DmModelColumnLogicModelRelDO.class);
                    Long dmModelColumnLogicModelRelId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmModelColumnLogicModelRelId != null) {
                            DmModelColumnLogicModelRelDO existingDmModelColumnLogicModelRel = dmModelColumnLogicModelRelMapper.selectById(dmModelColumnLogicModelRelId);
                            if (existingDmModelColumnLogicModelRel != null) {
                                dmModelColumnLogicModelRelMapper.updateById(dmModelColumnLogicModelRelDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmModelColumnLogicModelRelId + " 的逻辑模型-属性信息维度逻辑模型关联关系记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmModelColumnLogicModelRelId + " 的逻辑模型-属性信息维度逻辑模型关联关系记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmModelColumnLogicModelRelDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmModelColumnLogicModelRelId);
                        DmModelColumnLogicModelRelDO existingDmModelColumnLogicModelRel = dmModelColumnLogicModelRelMapper.selectOne(queryWrapper);
                        if (existingDmModelColumnLogicModelRel == null) {
                            dmModelColumnLogicModelRelMapper.insert(dmModelColumnLogicModelRelDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmModelColumnLogicModelRelId + " 的逻辑模型-属性信息维度逻辑模型关联关系记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmModelColumnLogicModelRelId + " 的逻辑模型-属性信息维度逻辑模型关联关系记录已存在。");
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
    public boolean syncDimensionRelations(Long modelId, List<DmModelColumnDO> columns, List<DmModelColumnSaveReqVO> requests, Long version) {
        // 整体保存时字段与请求列表保持相同顺序；缺少任一列表表示本次未提交关联配置，不覆盖已有关系。
        if (columns == null) return false;
        if (requests == null) return false;
        List<DmModelColumnLogicModelRelDO> old = dmModelColumnLogicModelRelMapper.selectList(Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class)
                .eq(DmModelColumnLogicModelRelDO::getModelId, modelId));
        Map<Long, List<DmModelColumnLogicModelRelDO>> byColumn = old.stream().collect(Collectors.groupingBy(DmModelColumnLogicModelRelDO::getColumnId));
        Set<Long> liveIds = columns.stream().map(DmModelColumnDO::getId).collect(Collectors.toSet());
        boolean changed = false;
        // 先清理由字段删除造成的孤儿关系，再逐字段按前端提交的完整关联清单同步。
        for (DmModelColumnLogicModelRelDO relation : old) {
            if (!liveIds.contains(relation.getColumnId())) {
                requireWrite(dmModelColumnLogicModelRelMapper.deleteById(relation.getId()), "清理已删除字段的关联维度失败");
                changed = true;
            }
        }
        if (requests != null && requests.size() != columns.size()) throw new ServiceException("字段及关联配置数量不一致");
        for (int index = 0; index < columns.size(); index++) {
            DmModelColumnDO column = columns.get(index);
            List<DmModelColumnLogicModelRelSaveReqVO> inputs = requests == null ? null : requests.get(index).getDimensionRelations();
            // 属性缺省兼容历史客户端；空数组明确清空。
            if (inputs == null) continue;
            if (column.getId() == null) throw new ServiceException("关联维度对应字段尚未保存");
            // 每个字段的关联清单是整体替换语义；空清单代表用户明确清空该字段的关联维度。
            List<DmModelColumnLogicModelRelDO> desired = new ArrayList<>();
            Set<String> keys = new HashSet<>();
            for (DmModelColumnLogicModelRelSaveReqVO input : inputs) {
                if (input == null || input.getDimModelId() == null || input.getDimEntityId() == null) throw new ServiceException("关联维度的业务实体和逻辑表不能为空");
                DmModelDO target = modelMapper.selectById(input.getDimModelId());
                DmEntityDO entity = entityMapper.selectById(input.getDimEntityId());
                // 支持业务对象和业务活动的逻辑表；校验目标存在、未删除且实体归属匹配。
                if (target == null
                        || !Objects.equals(target.getEntityId(), input.getDimEntityId())
                        || entity == null || !("1".equals(entity.getEntityType()) || "2".equals(entity.getEntityType()))) {
                    throw new ServiceException("关联维度不存在、已删除或与业务实体不匹配");
                }
                String role = input.getDimensionRole() == null ? "" : input.getDimensionRole().trim();
                if (role.length() > 512) throw new ServiceException("维度角色名称不能超过512个字符");
                String key = input.getDimModelId() + ":" + role;
                if (!keys.add(key)) throw new ServiceException("字段存在重复的维度和角色配置：" + column.getEngName());
                desired.add(DmModelColumnLogicModelRelDO.builder().modelId(modelId).columnId(column.getId())
                        .logicModelId(String.valueOf(input.getDimModelId())).logicModelName(role)
                        .version(version).validFlag(true).delFlag(false).build());
            }
            List<DmModelColumnLogicModelRelDO> existing = byColumn.getOrDefault(column.getId(), Collections.emptyList());
            if (signatures(existing).equals(signatures(desired))) continue;
            for (DmModelColumnLogicModelRelDO relation : existing) requireWrite(dmModelColumnLogicModelRelMapper.deleteById(relation.getId()), "移除关联维度失败");
            for (DmModelColumnLogicModelRelDO relation : desired) requireWrite(dmModelColumnLogicModelRelMapper.insert(relation), "保存关联维度失败");
            changed = true;
        }
        return changed;
    }

    private List<String> signatures(List<DmModelColumnLogicModelRelDO> relations) {
        return relations.stream().map(r -> r.getLogicModelId() + ":" + (r.getLogicModelName() == null ? "" : r.getLogicModelName())
                + ":" + Boolean.TRUE.equals(r.getValidFlag())).sorted().collect(Collectors.toList());
    }

    @Override
    public Map<Long, List<DmModelColumnLogicModelRelRespVO>> loadDimensionRelations(Collection<Long> columnIds) {
        if (columnIds.isEmpty()) return Collections.emptyMap();
        // 分页字段统一批量读取关联和目标模型/实体，避免逐字段查询造成 N+1 请求。
        List<DmModelColumnLogicModelRelDO> relations = dmModelColumnLogicModelRelMapper.selectList(Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class)
                .in(DmModelColumnLogicModelRelDO::getColumnId, columnIds).eq(DmModelColumnLogicModelRelDO::getValidFlag, true)
                .orderByAsc(DmModelColumnLogicModelRelDO::getId));
        Set<Long> modelIds = new HashSet<>();
        for (DmModelColumnLogicModelRelDO relation : relations) {
            try { modelIds.add(Long.valueOf(relation.getLogicModelId())); }
            catch (NumberFormatException ex) { throw new ServiceException("历史关联维度ID格式错误：" + relation.getLogicModelId()); }
        }
        Map<Long, DmModelDO> models = modelIds.isEmpty() ? Collections.emptyMap() : modelMapper.selectBatchIds(modelIds).stream().collect(Collectors.toMap(DmModelDO::getId, m -> m));
        Set<Long> entityIds = models.values().stream().map(DmModelDO::getEntityId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, DmEntityDO> entities = entityIds.isEmpty() ? Collections.emptyMap() : entityMapper.selectBatchIds(entityIds).stream().collect(Collectors.toMap(DmEntityDO::getId, e -> e));
        Map<Long, List<DmModelColumnLogicModelRelRespVO>> result = new HashMap<>();
        for (DmModelColumnLogicModelRelDO relation : relations) {
            Long targetId = Long.valueOf(relation.getLogicModelId());
            DmModelDO target = models.get(targetId);
            DmModelColumnLogicModelRelRespVO vo = new DmModelColumnLogicModelRelRespVO();
            vo.setDimModelId(targetId); vo.setDimensionRole(relation.getLogicModelName());
            if (target != null) {
                vo.setDimEntityId(target.getEntityId()); vo.setDimensionName(target.getModelComment());
                DmEntityDO entity = entities.get(target.getEntityId());
                if (entity != null) vo.setEntityName(entity.getName());
            }
            result.computeIfAbsent(relation.getColumnId(), key -> new ArrayList<>()).add(vo);
        }
        return result;
    }

    @Override
    public void removeByColumnIds(Collection<Long> ids) {
        // 字段删除时同步清除关联记录，防止 DM_MODEL_COLUMN_LOGIC_MODEL_REL 留下孤儿数据。
        if (!ids.isEmpty()) dmModelColumnLogicModelRelMapper.delete(Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class).in(DmModelColumnLogicModelRelDO::getColumnId, ids));
    }

    @Override
    public void removeByModelIds(Collection<Long> ids) {
        // 删除逻辑表时清理其字段关联关系。
        if (!ids.isEmpty()) dmModelColumnLogicModelRelMapper.delete(Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class).in(DmModelColumnLogicModelRelDO::getModelId, ids));
    }

    private void requireWrite(int count, String message) {
        if (count <= 0) throw new ServiceException(message);
    }
}
