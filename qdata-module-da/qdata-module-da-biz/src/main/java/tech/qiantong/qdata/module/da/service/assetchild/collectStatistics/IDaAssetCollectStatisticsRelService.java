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

package tech.qiantong.qdata.module.da.service.assetchild.collectStatistics;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.collectStatistics.DaAssetCollectStatisticsRelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 数据资产-统计粒度关联关系Service接口
 *
 * @author qdata
 * @date 2026-09-24
 */
public interface IDaAssetCollectStatisticsRelService extends IService<DaAssetCollectStatisticsRelDO> {

    /**
     * 保存资产的统计粒度关联关系（先删除旧的，再批量插入新的）
     *
     * @param statisticsGranularity 统计粒度字符串，逗号分隔的实体id，如 "1,2,3"
     * @param assetId               资产id
     */
    void saveCollectStatisticsRelList(String statisticsGranularity, Long assetId);

    /**
     * 根据资产id删除关联关系（逻辑删除）
     *
     * @param assetId 资产id
     */
    void removeCollectStatisticsRelByAssetId(Long assetId);

    /**
     * 根据资产id查询关联的实体id列表
     *
     * @param assetId 资产id
     * @return 实体id列表
     */
    List<Long> getEntityIdListByAssetId(Long assetId);

    /**
     * 批量查询多个资产的统计粒度
     *
     * @param assetIds 资产id集合
     * @return key=资产id，value=逗号分隔的实体id字符串（如 "1,2,3"）
     */
    Map<Long, String> getStatisticsGranularityMap(Collection<Long> assetIds);
}
