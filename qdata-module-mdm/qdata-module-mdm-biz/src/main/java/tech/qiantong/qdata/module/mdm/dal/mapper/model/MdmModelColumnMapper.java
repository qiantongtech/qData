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

package tech.qiantong.qdata.module.mdm.dal.mapper.model;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;

import java.util.Arrays;
import java.util.List;

import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;

import java.util.HashSet;
import java.util.Set;

import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 实体模型-字段Mapper接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface MdmModelColumnMapper extends BaseMapperX<MdmModelColumnDO> {

    /**
     * 根据模型 ID 查询字段，并补充关联的标准数据元信息。
     *
     * <p>使用左连接保证未绑定标准数据元或关联数据元已删除时，模型字段仍会返回。</p>
     */
    default List<MdmModelColumnDO> selectListByModelId(Long modelId) {
        MPJLambdaWrapper<MdmModelColumnDO> lambdaQueryWrapper = new MPJLambdaWrapper<>();
        lambdaQueryWrapper.selectAll(MdmModelColumnDO.class)
                .select("t2.NAME AS dataElemName")
                .leftJoin("DP_DATA_ELEM t2 on t.DATA_ELEM_ID = t2.ID AND t2.DEL_FLAG = '0'")
                .eq(MdmModelColumnDO::getModelId, modelId);
        return selectJoinList(MdmModelColumnDO.class, lambdaQueryWrapper);
    }

    default PageResult<MdmModelColumnDO> selectPage(MdmModelColumnPageReqVO reqVO) {
        MPJLambdaWrapper<MdmModelColumnDO> lambdaQueryWrapper = new MPJLambdaWrapper();
        lambdaQueryWrapper.selectAll(MdmModelColumnDO.class)
                .select("t2.NAME AS dataElemName,t2.CODE AS dataElemCode")
                .leftJoin("DP_DATA_ELEM t2 on t.DATA_ELEM_ID = t2.ID AND t2.DEL_FLAG = '0'")
                .eqIfExists(MdmModelColumnDO::getModelId, reqVO.getModelId())
                .eqIfExists(MdmModelColumnDO::getModelCode, reqVO.getModelCode())
                .likeIfExists(MdmModelColumnDO::getEngName, reqVO.getEngName())
                .likeIfExists(MdmModelColumnDO::getCnName, reqVO.getCnName())
                .eqIfExists(MdmModelColumnDO::getColumnType, reqVO.getColumnType())
                .eqIfExists(MdmModelColumnDO::getColumnLength, reqVO.getColumnLength())
                .eqIfExists(MdmModelColumnDO::getColumnScale, reqVO.getColumnScale())
                .eqIfExists(MdmModelColumnDO::getDefaultValue, reqVO.getDefaultValue())
                .eqIfExists(MdmModelColumnDO::getPkFlag, reqVO.getPkFlag())
                .eqIfExists(MdmModelColumnDO::getNullableFlag, reqVO.getNullableFlag())
                .eqIfExists(MdmModelColumnDO::getDataElemId, reqVO.getDataElemId())
                .eqIfExists(MdmModelColumnDO::getSortOrder, reqVO.getSortOrder())
                .eqIfExists(MdmModelColumnDO::getCodeFlag, reqVO.getCodeFlag())
                .eqIfExists(MdmModelColumnDO::getCodeGenType, reqVO.getCodeGenType())
                .eqIfExists(MdmModelColumnDO::getCodeFixedPrefix, reqVO.getCodeFixedPrefix())
                .eqIfExists(MdmModelColumnDO::getCodeDateFormat, reqVO.getCodeDateFormat())
                .eqIfExists(MdmModelColumnDO::getCodeSerialLength, reqVO.getCodeSerialLength())
                .eqIfExists(MdmModelColumnDO::getCodeRestType, reqVO.getCodeRestType())
                .eqIfExists(MdmModelColumnDO::getPresetFlag, reqVO.getPresetFlag())
                .eqIfExists(MdmModelColumnDO::getValidFlag, reqVO.getValidFlag())
                .eqIfExists(MdmModelColumnDO::getCreateTime, reqVO.getCreateTime())
                .eqIfExists(MdmModelColumnDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(MdmModelColumnDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);
        // 构造动态查询条件
        return selectJoinPage(reqVO, MdmModelColumnDO.class, lambdaQueryWrapper);
    }

    default PageResult<MdmModelColumnDO> selectDataElemPage(MdmModelColumnPageReqVO reqVO){
        MPJLambdaWrapper<MdmModelColumnDO> lambdaQueryWrapper = new MPJLambdaWrapper();
        lambdaQueryWrapper.selectAll(MdmModelColumnDO.class)
                .select("t2.NAME AS dataElemName,t2.CODE AS dataElemCode,t2.DESCRIPTION AS dataElemDesc,t2.ENG_NAME AS dataElemEngName,t3.NAME AS modelName")
                .leftJoin("MDM_MODEL t3 on t.MODEL_ID = t3.ID AND t3.DEL_FLAG = '0'")
                .innerJoin("DP_DATA_ELEM t2 on t.DATA_ELEM_ID = t2.ID AND t2.DEL_FLAG = '0'")
                .eq(MdmModelColumnDO::getPresetFlag, "0")
                .eq( StringUtils.isNotBlank(reqVO.getModelCode()),MdmModelColumnDO::getModelCode, reqVO.getModelCode())
                .like( StringUtils.isNotBlank(reqVO.getDataElemName()),"t2.NAME", reqVO.getDataElemName())
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);
        // 构造动态查询条件
        return selectJoinPage(reqVO, MdmModelColumnDO.class, lambdaQueryWrapper);

    }

    /**
     * 显式更新标准数据元关联。
     *
     * <p>全局 MyBatis-Plus 更新策略为 NOT_NULL，因此解除关联时必须通过显式 SQL 写入 NULL。</p>
     */
    @Update("UPDATE MDM_MODEL_COLUMN " +
            "SET DATA_ELEM_FLAG = #{dataElemFlag}, " +
            "DATA_ELEM_ID = #{dataElemId,jdbcType=BIGINT}, " +
            "DEFAULT_VALUE = #{defaultValue,jdbcType=VARCHAR}, " +
            "UPDATE_TIME = CURRENT_TIMESTAMP " +
            "WHERE ID = #{id}")
    int updateDataElemBindingById(@Param("id") Long id,
                                  @Param("dataElemFlag") String dataElemFlag,
                                  @Param("dataElemId") Long dataElemId,
                                  @Param("defaultValue") String defaultValue);

}
