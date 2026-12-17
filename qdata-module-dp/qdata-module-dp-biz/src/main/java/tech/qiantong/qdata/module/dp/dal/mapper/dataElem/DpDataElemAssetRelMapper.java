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

package tech.qiantong.qdata.module.dp.dal.mapper.dataElem;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dp.controller.admin.dataElem.vo.DpDataElemAssetRelPageReqVO;
import tech.qiantong.qdata.module.dp.dal.dataobject.dataElem.DpDataElemAssetRelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.util.MyBatisUtils;

import java.util.Arrays;
import java.util.List;

/**
 * Data Element Asset Relationship Mapper Interface
 *
 * @author qdata
 * @date 2025-01-21
 */
public interface DpDataElemAssetRelMapper extends BaseMapperX<DpDataElemAssetRelDO> {

    default PageResult<DpDataElemAssetRelDO> selectPage(DpDataElemAssetRelPageReqVO reqVO) {
        if ("2".equals(reqVO.getDataElemType())) {
            // Code table bindings already stored on asset columns can be listed without backfilling the relation table.
            IPage<DpDataElemAssetRelDO> page = PageParam.PAGE_SIZE_NONE.equals(reqVO.getPageSize())
                    ? null : MyBatisUtils.buildPage(reqVO);
            Long columnId = reqVO.getColumnId() == null ? null : NumberUtils.toLong(reqVO.getColumnId(), -1L);
            List<DpDataElemAssetRelDO> rows = selectCodeTableAssets(page, reqVO, columnId);
            return new PageResult<>(rows, page == null ? (long) rows.size() : page.getTotal());
        }

        MPJLambdaWrapper<DpDataElemAssetRelDO> lambdaWrapper = new MPJLambdaWrapper<>();
        lambdaWrapper.selectAll(DpDataElemAssetRelDO.class)
                .select("t2.name AS assetName","t2.table_comment AS tableComment","t2.DESCRIPTION AS description")
                .leftJoin("DA_ASSET t2 on t.asset_id = t2.id AND t2.DEL_FLAG = '0'")
                .like(StringUtils.isNotBlank(reqVO.getTableName()), DpDataElemAssetRelDO::getTableName,
                        reqVO.getTableName())
                .like(StringUtils.isNotBlank(reqVO.getColumnName()), DpDataElemAssetRelDO::getColumnName,
                        reqVO.getColumnName())
                .eq(reqVO.getDataElemType() != null, DpDataElemAssetRelDO::getDataElemType, reqVO.getDataElemType())
                .eq(reqVO.getDataElemId() != null, DpDataElemAssetRelDO::getDataElemId, reqVO.getDataElemId())
                .eq(reqVO.getAssetId() != null, DpDataElemAssetRelDO::getAssetId, reqVO.getAssetId())
                .eq(reqVO.getColumnId() != null, DpDataElemAssetRelDO::getColumnId, reqVO.getColumnId())
                .eq(reqVO.getCreateTime() != null, DpDataElemAssetRelDO::getCreateTime, reqVO.getCreateTime())
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()),
                        StringUtils.equals("asc", reqVO.getIsAsc()),
                        StringUtils.isNotBlank(reqVO.getOrderByColumn())
                                ? Arrays.asList(reqVO.getOrderByColumn().split(","))
                                : null);

        return selectJoinPage(reqVO, DpDataElemAssetRelDO.class, lambdaWrapper);
    }

    List<DpDataElemAssetRelDO> selectCodeTableAssets(IPage<DpDataElemAssetRelDO> page,
            @Param("query") DpDataElemAssetRelPageReqVO query, @Param("columnId") Long columnId);
}
