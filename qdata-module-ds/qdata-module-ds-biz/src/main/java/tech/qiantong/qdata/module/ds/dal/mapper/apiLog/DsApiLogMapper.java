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

package tech.qiantong.qdata.module.ds.dal.mapper.apiLog;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.ds.controller.admin.apiLog.vo.DsApiLogPageReqVO;
import tech.qiantong.qdata.module.ds.dal.dataobject.api.DsApiDO;
import tech.qiantong.qdata.module.ds.dal.dataobject.apiLog.DsApiLogDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;

import java.util.Arrays;

/**
 * API service call log mapper interface
 *
 * @author lhs
 * @date 2025-02-12
 */
public interface DsApiLogMapper extends BaseMapperX<DsApiLogDO> {

    default PageResult<DsApiLogDO> selectPage(DsApiLogPageReqVO reqVO) {
        // Defines sortable fields to prevent SQL injection; values must match database column names.
        MPJLambdaWrapper<DsApiLogDO> wrapper = new MPJLambdaWrapper<>();
        wrapper.selectAll(DsApiLogDO.class)
                .select("t2.NAME AS apiName,t2.REQ_METHOD as reqMethod,t3.NAME as catName")
                .leftJoin("DS_API t2 on t.API_ID = t2.ID AND t2.DEL_FLAG = '0'")
                .leftJoin("ATT_API_CAT t3 on t.CAT_CODE = t3.CODE AND t3.DEL_FLAG = '0'")
                .like(StringUtils.isNotEmpty(reqVO.getApiName()), "t2.NAME", reqVO.getApiName())
                .likeRight(StringUtils.isNotBlank(reqVO.getCatCode()), DsApiLogDO::getCatCode, reqVO.getCatCode())
                .eq(reqVO.getApiId() != null, DsApiLogDO::getApiId, reqVO.getApiId())
                .eq(reqVO.getCallerId() != null, DsApiLogDO::getCallerId, reqVO.getCallerId())
                .eq(reqVO.getStatus() != null, DsApiLogDO::getStatus, reqVO.getStatus())
                .between(tech.qiantong.qdata.common.utils.StringUtils.isNotNull(reqVO.getParamByKey("beginCreateTime"))
                        &&tech.qiantong.qdata.common.utils.StringUtils.isNotNull(reqVO.getParamByKey("endCreateTime")),
                        DsApiDO::getCreateTime, reqVO.getParamByKey("beginCreateTime"), reqVO.getParamByKey("endCreateTime"))
                .eq(reqVO.getCreateTime() != null, DsApiLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()),
                        StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);

        // Build dynamic query conditions.
        return selectJoinPage(reqVO, DsApiLogDO.class, wrapper);
    }

    public DsApiLogDO selectDsApiLogByID(Long id);
}
