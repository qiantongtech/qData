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
package tech.qiantong.qdata.module.dpp.dal.mapper.script;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qdata.module.dpp.dal.dataobject.script.DppScriptTemplateDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DppScriptTemplateMapper extends BaseMapperX<DppScriptTemplateDO> {

    @Select("SELECT COUNT(*) FROM DA_DATASOURCE_PROJECT_REL WHERE PROJECT_ID = #{projectId} "
            + "AND DATASOURCE_ID = #{datasourceId} AND VALID_FLAG = '1'")
    int countProjectDatasource(@Param("projectId") Long projectId, @Param("datasourceId") Long datasourceId);
}
