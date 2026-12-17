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

package tech.qiantong.qdata.module.da.dal.mapper.datasource;

import cn.hutool.core.date.DateUtil;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.DaDatasourcePageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.datasource.DaDatasourceDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Datasource Mapper Interface
 *
 * @author lhs
 * @date 2025-01-21
 */
public interface DaDatasourceMapper extends BaseMapperX<DaDatasourceDO> {

    default PageResult<DaDatasourceDO> selectPage(DaDatasourcePageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        MPJLambdaWrapperX<DaDatasourceDO> query = new MPJLambdaWrapperX<>();
        query.selectAll(DaDatasourceDO.class);
        query.inIfPresent(DaDatasourceDO::getDatasourceType, reqVO.getDatasourceTypeList())
                .likeIfPresent(DaDatasourceDO::getDatasourceName, reqVO.getDatasourceName())
                .inIfPresent(DaDatasourceDO::getDatasourceType, StringUtils.isNotEmpty(reqVO.getDatasourceType()) ? reqVO.getDatasourceType().split(",") : null)
                .eqIfPresent(DaDatasourceDO::getDatasourceConfig, reqVO.getDatasourceConfig())
                .eqIfPresent(DaDatasourceDO::getIp, reqVO.getIp())
                .eqIfPresent(DaDatasourceDO::getPort, reqVO.getPort())
                .eqIfPresent(DaDatasourceDO::getListCount, reqVO.getListCount())
                .eqIfPresent(DaDatasourceDO::getSyncCount, reqVO.getSyncCount())
                .eqIfPresent(DaDatasourceDO::getDataSize, reqVO.getDataSize())
                .eqIfPresent(DaDatasourceDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DaDatasourceDO::getCreateTime, reqVO.getCreateTime())
                .inIfPresent(DaDatasourceDO::getId, reqVO.getIdList());
        query
                .exists(StringUtils.isNotBlank(reqVO.getProjectCode()), "SELECT rel.id FROM DA_DATASOURCE_PROJECT_REL rel WHERE rel.DATASOURCE_ID = t.id AND rel.PROJECT_CODE = '" + reqVO.getProjectCode() + "'")

                .and(StringUtils.isBlank(reqVO.getProjectCode()), wr -> wr.notExists("SELECT rel.id FROM DA_DATASOURCE_PROJECT_REL rel WHERE rel.DATASOURCE_ID = t.id")
                        .or(wro -> wro.lt(DaDatasourceDO::getCreateTime, DateUtil.parse("2026-08-01"))));

        // 项目列表仅查关联数据源；全局列表保留未关联项和历史数据源。
        String relation = "SELECT rel.ID FROM DA_DATASOURCE_PROJECT_REL rel WHERE rel.DATASOURCE_ID = t.ID";
        if (StringUtils.isNotBlank(reqVO.getProjectCode())) {
            query.apply("EXISTS (" + relation + " AND rel.PROJECT_CODE = {0})", reqVO.getProjectCode());
        } else {
            query.and(scope -> scope.notExists(relation)
                    .or().lt(DaDatasourceDO::getCreateTime, DateUtil.parseDate("2026-08-01")));
        }

        String databaseType = MasterDataSourceConfig.getDatabaseType();
        if (StringUtils.isNotBlank(reqVO.getAllowOperate())) {
            if ("mysql".equals(databaseType)) {
                query.apply("COALESCE(JSON_UNQUOTE(JSON_EXTRACT(t.DATASOURCE_CONFIG, '$.allowOperate')), {0}) = {0}",
                        reqVO.getAllowOperate());
            } else if ("dm8".equals(databaseType)) {
                query.apply("COALESCE(JSON_VALUE(t.DATASOURCE_CONFIG, '$.allowOperate'), {0}) = {0}",
                        reqVO.getAllowOperate());
            } else if ("gbase8s".equals(databaseType)) {
                query.apply("(t.DATASOURCE_CONFIG LIKE {0} OR t.DATASOURCE_CONFIG LIKE {1})",
                        "%\"allowOperate\":\"" + reqVO.getAllowOperate() + "\"%",
                        "%\"allowOperate\":" + reqVO.getAllowOperate() + "%");
            }
        }
        if (StringUtils.isBlank(reqVO.getOrderByColumn())) {
            query.orderByDesc(DaDatasourceDO::getCreateTime);
        } else {
            query.orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns);
        }
        return selectJoinPage(reqVO, DaDatasourceDO.class, query);
    }

    public List<DaDatasourceDO> getDataSourceByAsset();
}
