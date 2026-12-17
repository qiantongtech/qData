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

package tech.qiantong.qdata.module.da.dal.mapper.term;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermPageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.term.DaTermDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Collection;
import java.util.List;

public interface DaTermMapper extends BaseMapperX<DaTermDO> {
    default List<DaTermDO> selectForUpdate(Collection<Long> ids) {
        return selectList(Wrappers.<DaTermDO>lambdaQuery()
                .in(DaTermDO::getId, ids)
                .orderByAsc(DaTermDO::getId)
                .last("FOR UPDATE"));
    }

    default PageResult<DaTermDO> selectPage(DaTermPageReqVO reqVO) {
        MPJLambdaWrapperX<DaTermDO> lambdaWrapper = new MPJLambdaWrapperX<>();
        lambdaWrapper.selectAll(DaTermDO.class)
                .select("t2.NAME AS catName")
                .leftJoin("DA_TERM_CAT t2 on t.CAT_CODE = t2.CODE AND t2.DEL_FLAG = '0'")
                .likeRight(StringUtils.isNotBlank(reqVO.getCatCode()), DaTermDO::getCatCode, reqVO.getCatCode())
                .like(StringUtils.isNotBlank(reqVO.getName()), DaTermDO::getName, reqVO.getName())
                .like(StringUtils.isNotBlank(reqVO.getCreateBy()), DaTermDO::getCreateBy, reqVO.getCreateBy())
                .eq(StringUtils.isNotBlank(reqVO.getStatus()), DaTermDO::getStatus, reqVO.getStatus());
        lambdaWrapper.orderBy(StringUtils.isNotBlank(reqVO.getOrderByColumn()), "asc".equals(reqVO.getIsAsc()), DaTermDO::getCreateTime);
        return selectJoinPage(reqVO, DaTermDO.class, lambdaWrapper);
    }

    @Update("UPDATE DA_TERM SET AEEST_COUNT = (SELECT COUNT(*) FROM DA_TERM_COLUMN_REL WHERE TERM_ID = #{id} AND DEL_FLAG = '0') WHERE ID = #{id}")
    void refreshColumnCount(@Param("id") Long id);
}
