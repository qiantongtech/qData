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

package tech.qiantong.qdata.module.da.dal.mapper.assetMartApply;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyPageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartApply.DaAssetmartApplyDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 数据集市资产-申请Mapper接口
 *
 * @author qdata
 * @date 2026-05-19
 */
public interface DaAssetmartApplyMapper extends BaseMapperX<DaAssetmartApplyDO> {

    default PageResult<DaAssetmartApplyDO> selectPage(DaAssetmartApplyPageReqVO reqVO) {
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        MPJLambdaWrapper<DaAssetmartApplyDO> lambdaQueryWrapper = new MPJLambdaWrapper();
        lambdaQueryWrapper.selectAll(DaAssetmartApplyDO.class)
                .select("t2.NAME AS martName,t3.NAME AS catName,t3.CODE AS catCode,t2.MART_TYPE AS martType,t2.FREQUENCY AS frequency")
                .leftJoin("DA_ASSET_MART t2 on t.ASSET_MART_ID = t2.ID AND t2.DEL_FLAG = '0'")
                .leftJoin("ATT_ASSET_MART_CAT t3 on t2.CAT_CODE=t3.CODE AND t3.DEL_FLAG = '0'")
                .like(StringUtils.isNotBlank(reqVO.getMartName()), "t2.NAME", reqVO.getMartName())
                .eq(StringUtils.isNotBlank(reqVO.getCatCode()), "t2.CAT_CODE", reqVO.getCatCode())
                .like(StringUtils.isNotBlank(reqVO.getMartType()), "t2.MART_TYPE", reqVO.getMartType())
                .eq(reqVO.getApplyPersonId()!=null, DaAssetmartApplyDO::getApplyPersonId, reqVO.getApplyPersonId())
                .eq(reqVO.getStatus()!=null, DaAssetmartApplyDO::getStatus, reqVO.getStatus())
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);
         return selectJoinPage(reqVO, DaAssetmartApplyDO.class, lambdaQueryWrapper);
    }

    default List<DaAssetmartApplyDO> selectAllByDaAssetMart(Long userId, DaAssetMartPageReqVO daAssetMart) {
        MPJLambdaWrapper<DaAssetmartApplyDO> lambdaQueryWrapper = new MPJLambdaWrapper();
        lambdaQueryWrapper.selectAll(DaAssetmartApplyDO.class)
                .select("t2.NAME AS martName,t3.NAME AS catName,t3.CODE AS catCode")
                .leftJoin("DA_ASSET_MART t2 on t.ASSET_MART_ID = t2.ID AND t2.DEL_FLAG = '0'")
                .leftJoin("ATT_ASSET_MART_CAT t3 on t2.CAT_CODE=t3.CODE AND t3.DEL_FLAG = '0'")
                .like(StringUtils.isNotBlank(daAssetMart.getName()), "t2.NAME", daAssetMart.getName())
                .eq(StringUtils.isNotBlank(daAssetMart.getCatCode()), "t2.CAT_CODE", daAssetMart.getCatCode())
                .like(StringUtils.isNotBlank(daAssetMart.getMartType()), "t2.MART_TYPE", daAssetMart.getMartType())
                .eq(userId!=null, DaAssetmartApplyDO::getApplyPersonId, userId)
                .eq(daAssetMart.getStatus()!=null, DaAssetmartApplyDO::getStatus, daAssetMart.getStatus());
        return selectList(lambdaQueryWrapper);
    }

}
