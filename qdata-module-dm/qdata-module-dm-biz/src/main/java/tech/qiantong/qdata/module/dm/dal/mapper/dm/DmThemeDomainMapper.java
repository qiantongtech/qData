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

package tech.qiantong.qdata.module.dm.dal.mapper.dm;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.category.DmCategoryCountDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 主题域管理Mapper接口
 *
 * @author FXB
 * @date 2026-03-24
 */
public interface DmThemeDomainMapper extends BaseMapperX<DmThemeDomainDO> {

    /**
     * @return 按板块筛选并组树后的根节点数量，排除已删除的父节点
     */
    default List<DmCategoryCountDO> selectCategoryRootCounts() {
        MPJLambdaWrapper<DmThemeDomainDO> wrapper = categoryRootQuery(true)
                .select(DmThemeDomainDO::getDataSectionId)
                .selectCount(DmThemeDomainDO::getId, DmCategoryCountDO::getCount)
                .groupBy(DmThemeDomainDO::getDataSectionId);
        return selectJoinList(DmCategoryCountDO.class, wrapper);
    }

    /**
     * @return 全部主题域组树后的根节点总数
     */
    default Long selectCategoryRootTotal() {
        return selectJoinCount(categoryRootQuery(false));
    }

    /**
     * 构建根节点统计条件。父节点不存在或已删除时，当前节点计为根节点。
     *
     * @param sameSection 是否仅识别同板块父节点；板块列表先筛选再组树
     * @return 根节点查询对象
     */
    static MPJLambdaWrapper<DmThemeDomainDO> categoryRootQuery(boolean sameSection) {
        MPJLambdaWrapper<DmThemeDomainDO> wrapper = new MPJLambdaWrapper<>(DmThemeDomainDO.class);
        // 父节点逻辑删除条件必须放在 ON 中，以保留无父节点的记录。
        wrapper.enableSubLogicDel().logicDelToOn()
                .leftJoin(DmThemeDomainDO.class, "parent", on -> {
                    on.eq("parent", DmThemeDomainDO::getId, "t", DmThemeDomainDO::getParentId);
                    if (sameSection) {
                        on.and(section -> section
                                .eq("parent", DmThemeDomainDO::getDataSectionId,
                                        "t", DmThemeDomainDO::getDataSectionId)
                                .or(bothNull -> bothNull
                                        .isNull("parent", DmThemeDomainDO::getDataSectionId)
                                        .isNull("t", DmThemeDomainDO::getDataSectionId)));
                    }
                    return on;
                })
                .isNull("parent", DmThemeDomainDO::getId);
        return wrapper;
    }

    default List<DmThemeDomainDO> selectActiveForBizConditionTree() {
        return selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DmThemeDomainDO>()
                .eq(DmThemeDomainDO::getValidFlag, true)
                .orderByAsc(DmThemeDomainDO::getLevelCode)
                .orderByAsc(DmThemeDomainDO::getId));
    }

    default PageResult<DmThemeDomainDO> selectPage(DmThemeDomainPageReqVO reqVO) {
        MPJLambdaWrapperX<DmThemeDomainDO> lambdaWrapper = new MPJLambdaWrapperX<>();

        lambdaWrapper.selectAll(DmThemeDomainDO.class)
                .select("u.NICK_NAME AS ownerUserName", "u.PHONENUMBER AS ownerUserPhoneNumber",
                        "cu.PHONENUMBER AS createUserContactNumber")
                .leftJoin("SYSTEM_USER u on t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cu on t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'");

        lambdaWrapper.eqIfPresent(DmThemeDomainDO::getCode, reqVO.getCode())
                .likeIfPresent(DmThemeDomainDO::getName, reqVO.getName())
                .likeIfPresent(DmThemeDomainDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmThemeDomainDO::getParentId, reqVO.getParentId())
                .eqIfPresent(DmThemeDomainDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmThemeDomainDO::getDataLayerId, reqVO.getDataLayerId())
                .eqIfPresent(DmThemeDomainDO::getDataSectionId, reqVO.getDataSectionId())
                .likeIfPresent(DmThemeDomainDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DmThemeDomainDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmThemeDomainDO::getValidFlag, reqVO.getValidFlag())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmThemeDomainDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()),
                        StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(","))
                                .stream().map(e -> "t." +LambdaQueryWrapperX.camelToUnderline(e))
                                .collect(Collectors.toList()) : null);

        return selectJoinPage(reqVO, DmThemeDomainDO.class, lambdaWrapper);
    }

    @Update("update DM_THEME_DOMAIN set VALID_FLAG=#{validFlag} "
            + "where DATA_SECTION_ID=#{dataSectionId} and LEVEL_CODE like concat(#{prefixCode}, '%') "
            + "and DEL_FLAG='0'")
    int updateValidFlag(@Param("dataSectionId") Long dataSectionId,
                        @Param("prefixCode") String prefixCode, @Param("validFlag") Boolean validFlag);
}
