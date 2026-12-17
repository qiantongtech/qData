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

package tech.qiantong.qdata.module.da.service.assetchild.collectStatistics.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.collectStatistics.vo.DaAssetCollectStatisticsRelSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.collectStatistics.DaAssetCollectStatisticsRelDO;
import tech.qiantong.qdata.module.da.dal.mapper.assetchild.collectStatistics.DaAssetCollectStatisticsRelMapper;
import tech.qiantong.qdata.module.da.service.assetchild.collectStatistics.IDaAssetCollectStatisticsRelService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据资产-统计粒度关联关系Service业务层处理
 *
 * @author qdata
 * @date 2026-09-24
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DaAssetCollectStatisticsRelServiceImpl
        extends ServiceImpl<DaAssetCollectStatisticsRelMapper, DaAssetCollectStatisticsRelDO>
        implements IDaAssetCollectStatisticsRelService {

    @Resource
    private DaAssetCollectStatisticsRelMapper daAssetCollectStatisticsRelMapper;

    @Override
    public void saveCollectStatisticsRelList(String statisticsGranularity, Long assetId) {
        if (assetId == null) {
            return;
        }
        // 先删除该资产已有的关联关系
        this.removeCollectStatisticsRelByAssetId(assetId);

        if (StringUtils.isBlank(statisticsGranularity)) {
            return;
        }

        // 按逗号拆分实体id
        List<String> entityIdStrList = Arrays.stream(statisticsGranularity.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());

        for (String entityIdStr : entityIdStrList) {
            DaAssetCollectStatisticsRelSaveReqVO saveReqVO = new DaAssetCollectStatisticsRelSaveReqVO();
            saveReqVO.setAssetId(assetId);
            try {
                saveReqVO.setEntityId(Long.valueOf(entityIdStr));
            } catch (NumberFormatException e) {
                log.warn("统计粒度实体id转换失败，跳过: {}", entityIdStr);
                continue;
            }
            DaAssetCollectStatisticsRelDO relDO = BeanUtils.toBean(saveReqVO, DaAssetCollectStatisticsRelDO.class);
            daAssetCollectStatisticsRelMapper.insert(relDO);
        }
    }

    @Override
    public void removeCollectStatisticsRelByAssetId(Long assetId) {
        daAssetCollectStatisticsRelMapper.deleteDaAssetCollectStatisticsRelByAssetId(assetId);
    }

    @Override
    public List<Long> getEntityIdListByAssetId(Long assetId) {
        return daAssetCollectStatisticsRelMapper.selectEntityIdListByAssetId(assetId);
    }

    @Override
    public Map<Long, String> getStatisticsGranularityMap(Collection<Long> assetIds) {
        if (assetIds == null || assetIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<DaAssetCollectStatisticsRelDO> relList = daAssetCollectStatisticsRelMapper.selectListByAssetIds(assetIds);
        if (relList == null || relList.isEmpty()) {
            return Collections.emptyMap();
        }
        // 按资产id分组，将实体id用逗号拼接
        return relList.stream()
                .filter(rel -> rel.getAssetId() != null && rel.getEntityId() != null)
                .collect(Collectors.groupingBy(
                        DaAssetCollectStatisticsRelDO::getAssetId,
                        Collectors.mapping(
                                rel -> String.valueOf(rel.getEntityId()),
                                Collectors.joining(","))));
    }
}
