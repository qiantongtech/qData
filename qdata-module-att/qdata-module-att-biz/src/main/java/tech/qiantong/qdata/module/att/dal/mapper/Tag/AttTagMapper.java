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

package tech.qiantong.qdata.module.att.dal.mapper.Tag;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.tag.vo.AttTagPageReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.Tag.AttTagDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tag Management Mapper Interface
 *
 * @author qdata
 * @date 2025-07-11
 */
public interface AttTagMapper extends BaseMapperX<AttTagDO> {

    default PageResult<AttTagDO> selectPage(AttTagPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time", "aeest_count"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<AttTagDO>()
                .likeIfPresent(AttTagDO::getName, reqVO.getName())
                .eqIfPresent(AttTagDO::getDescription, reqVO.getDescription())
                .eqIfPresent(AttTagDO::getCatCode, reqVO.getCatCode())
                .eqIfPresent(AttTagDO::getAeestCount, reqVO.getAeestCount())
                .eqIfPresent(AttTagDO::getStatus, reqVO.getStatus())
                .eqIfPresent(AttTagDO::getAlias, reqVO.getAlias())
                .eqIfPresent(AttTagDO::getNearSynonyms, reqVO.getNearSynonyms())
                .eqIfPresent(AttTagDO::getSynonyms, reqVO.getSynonyms())
                .eqIfPresent(AttTagDO::getCreateTime, reqVO.getCreateTime())
                .likeIfPresent(AttTagDO::getCreateBy, reqVO.getCreateBy())
                .notInIfPresent(AttTagDO::getId, reqVO.getIds())
                // If reqVO.getName() is not empty, add exact match condition for name (name = '<name>')
                // .likeIfPresent(AttTagDO::getName, reqVO.getName())
                // Sort by createTime in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(),allowedColumns));
    }


    /**
     * Batch update old CAT_CODE to new CAT_CODE
     *
     * @param oldCatCode old category code
     * @param newCatCode new category code
     * @return number of affected rows
     */
    default int updateCatCode(String oldCatCode, String newCatCode) {
        return this.update(
                null,
                Wrappers.<AttTagDO>lambdaUpdate()
                        .set(AttTagDO::getCatCode, newCatCode)
                        .eq(AttTagDO::getDelFlag, "0")
                        .eq(AttTagDO::getCatCode, oldCatCode)
        );
    }

    @Update("UPDATE ATT_TAG SET AEEST_COUNT = (SELECT COUNT(DISTINCT a.ID) FROM ATT_TAG_ASSET_REL r "
            + "JOIN DA_ASSET a ON a.ID = r.ASSET_ID AND a.DEL_FLAG = '0' "
            + "WHERE r.TAG_ID = #{id} AND r.DEL_FLAG = '0') WHERE ID = #{id} AND DEL_FLAG = '0'")
    void refreshAssetCount(@Param("id") String id);
}
