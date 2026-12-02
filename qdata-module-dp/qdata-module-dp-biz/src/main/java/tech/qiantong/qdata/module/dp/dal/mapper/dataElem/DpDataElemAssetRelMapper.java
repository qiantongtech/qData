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

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dp.controller.admin.dataElem.vo.DpDataElemAssetRelPageReqVO;
import tech.qiantong.qdata.module.dp.dal.dataobject.dataElem.DpDataElemAssetRelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;

import java.util.Arrays;

/**
 * Data Element Asset Relationship Mapper Interface
 *
 * @author qdata
 * @date 2025-01-21
 */
public interface DpDataElemAssetRelMapper extends BaseMapperX<DpDataElemAssetRelDO> {

    default PageResult<DpDataElemAssetRelDO> selectPage(DpDataElemAssetRelPageReqVO reqVO) {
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
}
