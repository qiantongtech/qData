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

package tech.qiantong.qdata.module.da.dal.mapper.asset;

import lombok.Data;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.asset.vo.DaAssetPageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.asset.DaAssetDO;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Data Asset Mapper Interface
 *
 * @author lhs
 * @date 2025-01-21
 */
public interface DaAssetMapper extends BaseMapperX<DaAssetDO> {

    default PageResult<DaAssetDO> selectPage(DaAssetPageReqVO reqVO) {
        return selectAssetPage(reqVO, false);
    }

    default PageResult<DaAssetDO> selectAssetPage(DaAssetPageReqVO reqVO, boolean useMartCategory) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        List<String> tableTypes = Arrays.stream(StringUtils.defaultString(reqVO.getTableType()).split(","))
                .map(String::trim).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        MPJLambdaWrapperX<DaAssetDO> lambdaWrapper = new MPJLambdaWrapperX();
        lambdaWrapper.selectAll(DaAssetDO.class)
                .select(
                        "t3.NAME AS dataLayerName",
                        "t3.ENG_NAME AS dataLayerEngName",
                        "t4.NAME AS businessCategoryName",
                        "t4.ENG_NAME AS businessCategoryEngName",
                        "t5.NAME AS dataDomainName",
                        "t5.ENG_NAME AS dataDomainEngName",
                        "t6.NAME AS themeDomainName",
                        "t6.ENG_NAME AS themeDomainEngName",
                        "t7.NAME AS dataSectionName",
                        "t7.ICON AS dataSectionIcon")

                .leftJoin("DM_DATA_LAYER t3 ON t.DATA_LAYER_ID = t3.id AND t3.DEL_FLAG = '0'")
                .leftJoin("DM_BUSINESS_CATEGORY t4 ON t.BUSINESS_CATEGORY_ID = t4.id AND t4.DEL_FLAG = '0'")
                .leftJoin("DM_DATA_DOMAIN t5 ON t.DATA_DOMAIN_ID = t5.id AND t5.DEL_FLAG = '0'")
                .leftJoin("DM_THEME_DOMAIN t6 ON t.THEME_DOMAIN_ID = t6.id AND t6.DEL_FLAG = '0'")
                .leftJoin("DM_DATA_SECTION t7 ON t.DATA_SECTION_ID = t7.ID AND t7.DEL_FLAG = '0'");

        if (useMartCategory) {
            lambdaWrapper.select("c.NAME AS catName")
                    .leftJoin("DA_ASSET_MART m ON m.ASSET_ID = t.ID AND m.DEL_FLAG = '0' AND m.STATUS <> '5'")
                    .leftJoin("ATT_ASSET_MART_CAT c ON c.CODE = m.CAT_CODE AND c.DEL_FLAG = '0'");
        } else {
            lambdaWrapper.select("t2.NAME AS catName")
                    .leftJoin("ATT_ASSET_CAT t2 on t.CAT_CODE = t2.CODE AND t2.DEL_FLAG = '0'");
        }

        // Add tag filtering
        if (CollectionUtils.isNotEmpty(reqVO.getTagIdList())) {
            String tagIds = reqVO.getTagIdList().stream()
                    .map(String::valueOf)
                    .collect(java.util.stream.Collectors.joining(","));

            lambdaWrapper.exists(
                    "SELECT 1 FROM ATT_TAG_ASSET_REL taRel WHERE t.id = taRel.ASSET_ID AND taRel.DEL_FLAG = '0' AND taRel.TAG_ID IN (" + tagIds + ")"
            );
        }

        // Build tag query sub-select
        String subSelectSql = "SELECT\n" +
                "'['|| WM_CONCAT(DISTINCT '{\"tagId\":\"' || d.ID || '\",\"tagName\":\"' || d.name || '\"}' ) ||']'\n" +
                "FROM \n" +
                "     ATT_TAG d \n" +
                "JOIN ATT_TAG_ASSET_REL rel ON d.ID = rel.TAG_ID AND rel.DEL_FLAG = '0'\n" +
                "WHERE \n" +
                "    d.DEL_FLAG ='0' \n" +
                "    AND rel.ASSET_ID = t.ID \n" +
                "HAVING COUNT(d.ID) > 0";

        if (StringUtils.equals("mysql", MasterDataSourceConfig.getDatabaseType())) {
            subSelectSql = "SELECT \n" +
                    "    CONCAT(\n" +
                    "        '[', \n" +
                    "        GROUP_CONCAT(\n" +
                    "            DISTINCT CONCAT(\n" +
                    "                '{\"tagId\":\"', d.ID, \n" +
                    "                '\",\"tagName\":\"', d.name, \n" +
                    "                '\"}'\n" +
                    "            )\n" +
                    "        ), \n" +
                    "        ']'\n" +
                    "    ) AS json_result\n" +
                    "FROM \n" +
                    "     ATT_TAG d \n" +
                    "JOIN ATT_TAG_ASSET_REL rel ON d.ID = rel.TAG_ID AND rel.DEL_FLAG = '0'\n" +
                    "WHERE \n" +
                    "    d.DEL_FLAG ='0' \n" +
                    "    AND rel.ASSET_ID = t.ID \n" +
                    "HAVING COUNT(d.ID) > 0";
        } else if (StringUtils.equals("kingbase8", MasterDataSourceConfig.getDatabaseType())) {
            subSelectSql = "SELECT \n" +
                    "    CONCAT_WS('','[' , STRING_AGG(DISTINCT CONCAT_WS('', '{\"tagId\":\"', d.ID, '\",\"tagName\":\"', d.name, '\"}'), ',') , ']')\n" +
                    "FROM \n" +
                    "     ATT_TAG d \n" +
                    "JOIN ATT_TAG_ASSET_REL rel ON d.ID = rel.TAG_ID AND rel.DEL_FLAG = '0'\n" +
                    "WHERE \n" +
                    "    d.DEL_FLAG ='0' \n" +
                    "    AND rel.ASSET_ID = t.ID \n" +
                    "HAVING COUNT(d.ID) > 0";
        }
        lambdaWrapper.select("(" + subSelectSql + ") AS tags");
        lambdaWrapper
                .likeRight(StringUtils.isNotBlank(reqVO.getCatCode()), DaAssetDO::getCatCode, reqVO.getCatCode())
                .like(StringUtils.isNotBlank(reqVO.getName()), DaAssetDO::getName, reqVO.getName())
                .eq(StringUtils.isNotBlank(reqVO.getDatasourceId()), DaAssetDO::getDatasourceId, reqVO.getDatasourceId())
                .eq(StringUtils.isNotBlank(reqVO.getType()), DaAssetDO::getType, reqVO.getType())
                .like(StringUtils.isNotBlank(reqVO.getTableName()), DaAssetDO::getTableName, reqVO.getTableName())
                .eq(StringUtils.isNotBlank(reqVO.getTableComment()), DaAssetDO::getTableComment, reqVO.getTableComment())
                .eq(StringUtils.isNotBlank(reqVO.getStatus()), DaAssetDO::getStatus, reqVO.getStatus())
                .eq(StringUtils.isNotBlank(reqVO.getDescription()), DaAssetDO::getDescription, reqVO.getDescription())
                .in(reqVO.getAssetIdList() != null && reqVO.getAssetIdList()
                        .size() > 0, DaAssetDO::getId, reqVO.getAssetIdList())
                .in(!tableTypes.isEmpty(), DaAssetDO::getTableType, tableTypes)
                .eq(reqVO.getDataSectionId() != null, DaAssetDO::getDataSectionId, reqVO.getDataSectionId())
                .eq(reqVO.getEntityId() != null, DaAssetDO::getEntityId, reqVO.getEntityId())
                .eq(reqVO.getSourceSystemId() != null, DaAssetDO::getSourceSystemId, reqVO.getSourceSystemId())
                .eq(StringUtils.isNotBlank(reqVO.getDataTimeliness()), DaAssetDO::getDataTimeliness, reqVO.getDataTimeliness())
                .eq(reqVO.getDataLayerId() != null, DaAssetDO::getDataLayerId, reqVO.getDataLayerId())
                .eq(reqVO.getBusinessCategoryId() != null, DaAssetDO::getBusinessCategoryId, reqVO.getBusinessCategoryId())
                .likeRight(StringUtils.isNotBlank(reqVO.getBusinessCategoryCode()), DaAssetDO::getBusinessCategoryCode, reqVO.getBusinessCategoryCode())
                .eq(reqVO.getDataDomainId() != null, DaAssetDO::getDataDomainId, reqVO.getDataDomainId())
                .eq(reqVO.getThemeDomainId() != null, DaAssetDO::getThemeDomainId, reqVO.getThemeDomainId())
                .likeRight(StringUtils.isNotBlank(reqVO.getThemeDomainCode()), DaAssetDO::getThemeDomainCode, reqVO.getThemeDomainCode())
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn()
                                                                                                                                                                                            .split(",")) : null);
        return selectJoinPage(reqVO, DaAssetDO.class, lambdaWrapper);
    }

    default PageResult<DaAssetDO> selectPageDpp(DaAssetPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapper<DaAssetDO> lambdaWrapper = new MPJLambdaWrapper();
        lambdaWrapper.selectAll(DaAssetDO.class)
                .select("t2.NAME AS catName")
                .select("t3.PROJECT_ID AS projectId,t3.PROJECT_CODE AS projectCode")
                .leftJoin("ATT_ASSET_CAT t2 on t.CAT_CODE = t2.CODE AND t2.DEL_FLAG = '0'")
                .leftJoin("DA_ASSET_PROJECT_REL t3 on t.id = t3.ASSET_ID AND t3.DEL_FLAG = '0'")
                .likeRight(StringUtils.isNotBlank(reqVO.getCatCode()), DaAssetDO::getCatCode, reqVO.getCatCode())
                .like(StringUtils.isNotBlank(reqVO.getName()), DaAssetDO::getName, reqVO.getName())
                .eq(StringUtils.isNotBlank(reqVO.getDatasourceId()), DaAssetDO::getDatasourceId, reqVO.getDatasourceId())
                .eq(StringUtils.isNotBlank(reqVO.getType()), DaAssetDO::getType, reqVO.getType())
                .like(StringUtils.isNotBlank(reqVO.getTableName()), DaAssetDO::getTableName, reqVO.getTableName())
                .eq(StringUtils.isNotBlank(reqVO.getTableComment()), DaAssetDO::getTableComment, reqVO.getTableComment())
                .eq(StringUtils.isNotBlank(reqVO.getStatus()), DaAssetDO::getStatus, reqVO.getStatus())
                .eq(StringUtils.isNotBlank(reqVO.getDescription()), DaAssetDO::getDescription, reqVO.getDescription())
                .in(reqVO.getThemeAssetIdList() != null && !reqVO.getThemeAssetIdList()
                        .isEmpty(), DaAssetDO::getId, reqVO.getThemeAssetIdList())
                .and(wrapper -> wrapper
                        .in(reqVO.getAssetIdList() != null && !reqVO.getAssetIdList()
                                .isEmpty(), DaAssetDO::getId, reqVO.getAssetIdList())
                        .or(inner -> inner
                                .eq(reqVO.getProjectId() != null, "t3.PROJECT_ID", reqVO.getProjectId())
                                .eq(StringUtils.isNotBlank(reqVO.getProjectCode()), "t3.PROJECT_CODE", reqVO.getProjectCode())
                        )
                )
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn()
                                                                                                                                                                                            .split(",")) : null);

        return selectJoinPage(reqVO, DaAssetDO.class, lambdaWrapper);
    }

    void deleteAssetById(Long id);

    default List<DaAssetDO> findByDatasourceIdAndTableName(Long datasourceId, String tableName) {
        LambdaQueryWrapper<DaAssetDO> queryWrapper = Wrappers.<DaAssetDO>lambdaQuery()
                .eq(DaAssetDO::getDatasourceId, datasourceId)
                .eq(DaAssetDO::getTableName, tableName);
        return selectList(queryWrapper);
    }

    Map<String, Object> getDaAssetOverviewStatistics();


    /**
     * Batch update old CAT_CODE to new CAT_CODE
     *
     * @param oldCatCode Old category code
     * @param newCatCode New category code
     * @return Number of affected rows
     */
    default int updateCatCode(String oldCatCode, String newCatCode) {
        return this.update(
                null,
                Wrappers.<DaAssetDO>lambdaUpdate()
                        .set(DaAssetDO::getCatCode, newCatCode)
                        .eq(DaAssetDO::getDelFlag, "0")
                        .eq(DaAssetDO::getCatCode, oldCatCode)
        );
    }

    @Data
    class SourceTable {
        private String tableName;
        private String dbName;
        private String schemaName;
    }

    // Older assets kept the physical name even after their catalog entry was retired.
    @Select("SELECT TABLE_NAME AS tableName, DB_NAME AS dbName, SCHEMA_NAME AS schemaName FROM MC_TABLE " +
            "WHERE ID = #{tableId} AND DATASOURCE_ID = #{datasourceId} AND (DEL_FLAG = '0' OR TABLE_NAME = #{assetTableName})")
    SourceTable selectSourceTable(@Param("tableId") Long tableId, @Param("datasourceId") Long datasourceId,
                                  @Param("assetTableName") String assetTableName);

    @Select("SELECT DATASOURCE_ID FROM MC_TABLE WHERE ID = #{tableId} AND STATUS = '1' AND DEL_FLAG = '0' FOR UPDATE")
    Long lockPublishedTableDatasource(@Param("tableId") Long tableId);

    @Select("SELECT MAX(ID) FROM MC_TABLE WHERE DATASOURCE_ID = #{datasourceId} AND UPPER(TABLE_NAME) = UPPER(#{tableName}) AND DEL_FLAG = '0'")
    Long findMetadataTable(@Param("datasourceId") Long datasourceId, @Param("tableName") String tableName);
}
