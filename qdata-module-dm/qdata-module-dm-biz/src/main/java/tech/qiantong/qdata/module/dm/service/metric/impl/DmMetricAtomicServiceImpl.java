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

package tech.qiantong.qdata.module.dm.service.metric.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.dataSection.dto.DmDataSectionRespDTO;
import tech.qiantong.qdata.module.dm.api.dm.dto.DmThemeDomainRespDTO;
import tech.qiantong.qdata.module.dm.api.metric.enums.DmMetricUpdateType;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityBizType;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityOperationType;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicSaveReqVO;
import tech.qiantong.qdata.module.dm.convert.metric.DmMetricAtomicConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicLogDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricAtomicLogMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricAtomicMapper;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.dataSection.IDmDataSectionService;
import tech.qiantong.qdata.module.dm.service.dm.IDmThemeDomainService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricAtomicService;
import tech.qiantong.qdata.module.dm.service.recentActivity.DmRecentActivityRecorder;
import tech.qiantong.qdata.module.dm.utils.category.DmCategoryCountUtils;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 指标-原子指标Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmMetricAtomicServiceImpl extends ServiceImpl<DmMetricAtomicMapper, DmMetricAtomicDO> implements IDmMetricAtomicService {
    @Resource
    private DmRecentActivityRecorder activityRecorder;

    @Resource
    private DmMetricAtomicLogMapper dmMetricAtomicLogMapper;

    @Resource
    private IDmCategoryCountService categoryCountService;

    @Resource
    private DmMetricAtomicMapper dmMetricAtomicMapper;

    @Resource
    private IDmDataSectionService dmDataSectionService;

    @Resource
    private IDmThemeDomainService dmThemeDomainService;

    @Override
    public PageResult<DmMetricAtomicRespVO> getDmMetricAtomicPage(DmMetricAtomicPageReqVO pageReqVO) {
        return dmMetricAtomicMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmMetricAtomic(DmMetricAtomicSaveReqVO createReqVO) {
        //判断英文名称及中文名称是否存在重复数据
        if (this.count(Wrappers.lambdaQuery(DmMetricAtomicDO.class)
                .eq(DmMetricAtomicDO::getEngName, createReqVO.getEngName())) > 0) {
            throw new ServiceException("指标英文名已存在！");
        }
        if (this.count(Wrappers.lambdaQuery(DmMetricAtomicDO.class)
                .eq(DmMetricAtomicDO::getName, createReqVO.getName())) > 0) {
            throw new ServiceException("指标中文名已存在！");
        }
        DmMetricAtomicDO dictType = BeanUtils.toBean(createReqVO, DmMetricAtomicDO.class);
        if (dictType.getValidFlag() == null) dictType.setValidFlag(Boolean.FALSE);
        dictType.setId(null);
        dictType.setVersion(1L);
        dmMetricAtomicMapper.insert(dictType);
        writeAtomic(dmMetricAtomicMapper.selectById(dictType.getId()), DmMetricUpdateType.INITIAL, null);
        activityRecorder.record(dictType.getId(), DmRecentActivityBizType.ATOMIC, DmRecentActivityOperationType.CREATE, dictType.getName());
        return dictType.getId();
    }

    @Override
    public int updateDmMetricAtomic(DmMetricAtomicSaveReqVO updateReqVO) {
        if (updateReqVO.getId() == null) {
            throw new ServiceException("原子指标ID不能为空");
        }
        DmMetricAtomicDO before = dmMetricAtomicMapper.selectOne(Wrappers.lambdaQuery(DmMetricAtomicDO.class)
                .eq(DmMetricAtomicDO::getId, updateReqVO.getId()).last("FOR UPDATE"));
        if (before == null) {
            throw new ServiceException("原子指标不存在");
        }
        long currentVersion = before.getVersion() == null || before.getVersion() < 1 ? 1L : before.getVersion();
        if (updateReqVO.getVersion() != null && !Objects.equals(currentVersion, updateReqVO.getVersion())) {
            throw new ServiceException("数据已被其他人修改，请刷新后重新编辑");
        }
        // 相关校验
        //判断英文名称及中文名称是否存在重复数据
        if (StringUtils.isNotBlank(updateReqVO.getEngName()) && this.count(Wrappers.lambdaQuery(DmMetricAtomicDO.class)
                .ne(DmMetricAtomicDO::getId, updateReqVO.getId())
                .eq(DmMetricAtomicDO::getEngName, updateReqVO.getEngName())) > 0) {
            throw new ServiceException("指标英文名已存在！");
        }
        if (StringUtils.isNotBlank(updateReqVO.getName()) && this.count(Wrappers.lambdaQuery(DmMetricAtomicDO.class)
                .ne(DmMetricAtomicDO::getId, updateReqVO.getId())
                .eq(DmMetricAtomicDO::getName, updateReqVO.getName())) > 0) {
            throw new ServiceException("指标中文名已存在！");
        }

        // 更新指标-原子指标
        DmMetricAtomicDO updateObj = BeanUtils.toBean(updateReqVO, DmMetricAtomicDO.class);
        updateObj.setVersion(null);
        updateObj.setCreatorId(null);
        updateObj.setCreateBy(null);
        updateObj.setCreateTime(null);
        int count = dmMetricAtomicMapper.updateById(updateObj);
        DmMetricAtomicDO saved = dmMetricAtomicMapper.selectById(updateObj.getId());
        // 审计字段由自动填充处理；只有基本信息不相等才新增当前版本。
        if (!DmMetricAtomicConvert.INSTANCE.convertToLogDO(before).equals(DmMetricAtomicConvert.INSTANCE.convertToLogDO(saved))) {
            saved.setVersion(currentVersion + 1);
            DmMetricAtomicDO versionUpdate = new DmMetricAtomicDO();
            versionUpdate.setId(saved.getId());
            versionUpdate.setVersion(saved.getVersion());
            dmMetricAtomicMapper.updateById(versionUpdate);
            writeAtomic(saved, DmMetricUpdateType.MANUAL, updateReqVO.getUpdateMsg());
        }
        if (count > 0) {
            activityRecorder.record(saved.getId(), DmRecentActivityBizType.ATOMIC, DmRecentActivityOperationType.UPDATE, saved.getName());
        }
        return count;
    }

    @Override
    public int removeDmMetricAtomic(Collection<Long> idList) {
        // 批量删除指标-原子指标
        List<DmMetricAtomicDO> records = idList.stream().distinct().sorted()
                .map(id -> {
                    DmMetricAtomicDO record = dmMetricAtomicMapper.selectOne(Wrappers.lambdaQuery(DmMetricAtomicDO.class)
                            .eq(DmMetricAtomicDO::getId, id).last("FOR UPDATE"));
                    if (record == null) throw new ServiceException("原子指标不存在");
                    return record;
                }).collect(Collectors.toList());
        int deleted = 0;
        for (DmMetricAtomicDO record : records) {
            record.setVersion((record.getVersion() == null || record.getVersion() < 1 ? 1L : record.getVersion()) + 1);
            record.setDelFlag(true);
            writeAtomic(record, DmMetricUpdateType.MANUAL, "删除原子指标");
            int count = dmMetricAtomicMapper.deleteById(record.getId());
            if (count > 0) activityRecorder.record(record.getId(), DmRecentActivityBizType.ATOMIC,
                    DmRecentActivityOperationType.DELETE, record.getName());
            deleted += count;
        }
        return deleted;
    }

    @Override
    public DmMetricAtomicRespVO getDmMetricAtomicById(Long id) {
        MPJLambdaWrapperX<DmMetricAtomicDO> lambdaWrapper = new MPJLambdaWrapperX();
        //查询字段数量
        lambdaWrapper
                .selectAll(DmMetricAtomicDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .selectAs(DmEntityDO::getName, "entityName")
                .selectAs(DmEntityDO::getEngName, "entityEngName")
                .selectAs(DmModelDO::getModelName, "modelName")
                .selectAs(DmModelDO::getModelComment, "modelComment")
                .select("(SELECT COUNT(dmd.id) FROM DM_METRIC_DERIVED dmd WHERE dmd.ATOMIC_ID = t.id AND dmd.DEL_FLAG = '0') AS metricDerivedCount");

        lambdaWrapper.leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmMetricAtomicDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmMetricAtomicDO::getThemeDomainId)
                .leftJoin(DmModelDO.class, DmModelDO::getId, DmMetricAtomicDO::getModelId)
                .leftJoin(DmEntityDO.class, DmEntityDO::getId, DmMetricAtomicDO::getEntityId);


        lambdaWrapper.eq(DmMetricAtomicDO::getId, id);
        return dmMetricAtomicMapper.selectJoinOne(DmMetricAtomicRespVO.class, lambdaWrapper);
    }

    @Override
    public List<DmMetricAtomicDO> getDmMetricAtomicList() {
        return dmMetricAtomicMapper.selectList();
    }

    @Override
    public Map<Long, DmMetricAtomicDO> getDmMetricAtomicMap() {
        List<DmMetricAtomicDO> dmMetricAtomicList = dmMetricAtomicMapper.selectList();
        return dmMetricAtomicList.stream()
                .collect(Collectors.toMap(DmMetricAtomicDO::getId, dmMetricAtomicDO -> dmMetricAtomicDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing));
    }

    @Override
    public List<TreeData> getCatTree() {
        //获取所有有效的版本
        List<DmDataSectionRespDTO> dataSectionList = dmDataSectionService.listValid();
        if (CollectionUtils.isEmpty(dataSectionList)) {
            return Lists.newArrayList();
        }
        //组装来源系统数据分类树
        Map<Long, TreeData> treeDataMap = dataSectionList.stream()
                .collect(Collectors.toMap(k -> k.getId(), v -> TreeData.builder()
                        .name(v.getName())
                        .otherData(JSONObject.of("dataSectionId", v.getId()))
                        .type("1")
                        .build()));
        //获取所有有效的主题域
        List<DmThemeDomainRespDTO> dataDomainList = dmThemeDomainService.listValid();

        //主题域map
        Map<Long, TreeData> treeDataDomainIdMap = dataDomainList.stream()
                .collect(Collectors.toMap(k -> k.getId(), v -> TreeData.builder()
                        .name(v.getName())
                        .otherData(JSONObject.of("dataSectionId", v.getDataSectionId(), "themeDomainId", v.getId(), "themeDomainCode", v.getLevelCode(), "themeDomainParentId", v.getParentId()))
                        .type("2")
                        .build()));

        //组装主题域数据
        if (dataDomainList.size() > 0) {
            for (DmThemeDomainRespDTO dmThemeDomainRespDTO : dataDomainList) {
                TreeData treeData = treeDataDomainIdMap.get(dmThemeDomainRespDTO.getParentId());
                if (treeData == null) {
                    //如果为根目录的主题域则将主题域组装到板块上
                    TreeData dataSectionTreeData = treeDataMap.get(dmThemeDomainRespDTO.getDataSectionId());
                    if(dataSectionTreeData!=null){
                        List<TreeData> dataSectionChildren = dataSectionTreeData.getChildren();
                        if (dataSectionChildren == null) {
                            dataSectionChildren = new ArrayList<>();
                            dataSectionTreeData.setChildren(dataSectionChildren);
                        }
                        dataSectionChildren.add(treeDataDomainIdMap.get(dmThemeDomainRespDTO.getId()));
                    }
                    continue;
                }
                List<TreeData> children = treeData.getChildren();
                if (children == null) {
                    children = new ArrayList<>();
                    treeData.setChildren(children);
                }
                children.add(treeDataDomainIdMap.get(dmThemeDomainRespDTO.getId()));
            }
        }

        //查询所有逻辑模型数据
        MPJLambdaWrapperX<DmMetricAtomicDO> lambdaWrapper = new MPJLambdaWrapperX();
        lambdaWrapper
                .select(DmMetricAtomicDO::getModelId)
                .select(DmMetricAtomicDO::getThemeDomainId)
                .select(DmModelDO::getModelName)
                .select(DmModelDO::getModelComment)
                .select(DmModelDO::getTableNameNotation)
                .groupBy(DmMetricAtomicDO::getThemeDomainId)
                .groupBy(DmMetricAtomicDO::getModelId)
                .groupBy("m", DmModelDO::getModelName)
                .groupBy("m", DmModelDO::getModelComment)
                .groupBy("m", DmModelDO::getTableNameNotation);

        lambdaWrapper.innerJoin(DmModelDO.class,"m", DmModelDO::getId, DmMetricAtomicDO::getModelId);

        List<DmMetricAtomicRespVO> dmMetricAtomicRespVOList = dmMetricAtomicMapper.selectJoinList(DmMetricAtomicRespVO.class,lambdaWrapper);

        //组装逻辑模型数据
        for (DmMetricAtomicRespVO dmMetricAtomicRespVO : dmMetricAtomicRespVOList) {
            TreeData treeData = treeDataDomainIdMap.get(dmMetricAtomicRespVO.getThemeDomainId());
            if (treeData == null) {
                continue;
            }
            List<TreeData> children = treeData.getChildren();
            if (children == null) {
                children = new ArrayList<>();
                treeData.setChildren(children);
            }
            children.add(TreeData.builder()
                    .name(dmMetricAtomicRespVO.getTableNameNotation())
                    .otherData(JSONObject.of("modelId", dmMetricAtomicRespVO.getModelId()))
                    .type("3")
                    .build());
        }
        DmCategoryCountUtils.fill(treeDataMap.values(), categoryCountService.countAtomicMetrics(), null);
        TreeData.generateCatTreeIds(treeDataMap.values());
        return new ArrayList<>(treeDataMap.values());
    }



    /** 保存当前基本信息版本，审计字段由 MyBatis 自动填充。 */
    private void writeAtomic(DmMetricAtomicDO data, DmMetricUpdateType type, String message) {
        DmMetricAtomicLogDO record = DmMetricAtomicConvert.INSTANCE.convertToLogDO(data);
        record.setId(null);
        record.setAtomicId(data.getId());
        record.setVersion(Math.toIntExact(data.getVersion()));
        record.setDelFlag(false);
        record.setUpdateType(type.getCode());
        record.setUpdateMsg(message);
        dmMetricAtomicLogMapper.insert(record);
    }
}
