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

package tech.qiantong.qdata.module.dm.service.dm.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSpecificationSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerSpecificationDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmDataLayerSpecificationMapper;
import tech.qiantong.qdata.module.dm.service.dm.IDmDataLayerSpecificationService;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数仓分层-规范管理Service业务层处理
 *
 * @author FXB
 * @date 2026-03-24
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmDataLayerSpecificationServiceImpl extends ServiceImpl<DmDataLayerSpecificationMapper, DmDataLayerSpecificationDO> implements IDmDataLayerSpecificationService {
    @Resource
    private DmDataLayerSpecificationMapper dmDataLayerSpecificationMapper;

    @Override
    public PageResult<DmDataLayerSpecificationDO> getDmDataLayerSpecificationPage(DmDataLayerSpecificationPageReqVO pageReqVO) {
        return dmDataLayerSpecificationMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmDataLayerSpecification(DmDataLayerSpecificationSaveReqVO createReqVO) {
        DmDataLayerSpecificationDO dictType = BeanUtils.toBean(createReqVO, DmDataLayerSpecificationDO.class);
        dmDataLayerSpecificationMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmDataLayerSpecification(DmDataLayerSpecificationSaveReqVO updateReqVO) {
        // 相关校验

        // 更新数仓分层-规范管理
        DmDataLayerSpecificationDO updateObj = BeanUtils.toBean(updateReqVO, DmDataLayerSpecificationDO.class);
        return dmDataLayerSpecificationMapper.updateById(updateObj);
    }

    @Override
    public int removeDmDataLayerSpecification(Collection<Long> idList) {
        // 批量删除数仓分层-规范管理
        return dmDataLayerSpecificationMapper.deleteBatchIds(idList);
    }

    @Override
    public DmDataLayerSpecificationDO getDmDataLayerSpecificationById(Long id) {
        MPJLambdaWrapperX<DmDataLayerSpecificationDO> lambdaWrapper = new MPJLambdaWrapperX<>();

        lambdaWrapper.selectAll(DmDataLayerSpecificationDO.class)
                .select("u.NICK_NAME AS ownerUserName","u.PHONENUMBER AS ownerUserPhoneNumber")
                .leftJoin("SYSTEM_USER u on t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .eq(DmDataLayerSpecificationDO::getId, id);
        return dmDataLayerSpecificationMapper.selectOne(lambdaWrapper);
    }

    @Override
    public List<DmDataLayerSpecificationDO> getDmDataLayerSpecificationPage() {
        return dmDataLayerSpecificationMapper.selectList();
    }

    @Override
    public Map<Long, DmDataLayerSpecificationDO> getDmDataLayerSpecificationMap() {
        List<DmDataLayerSpecificationDO> dmDataLayerSpecificationList = dmDataLayerSpecificationMapper.selectList();
        return dmDataLayerSpecificationList.stream()
                .collect(Collectors.toMap(
                        DmDataLayerSpecificationDO::getId,
                        dmDataLayerSpecificationDO -> dmDataLayerSpecificationDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入数仓分层-规范管理数据
     *
     * @param importExcelList 数仓分层-规范管理数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importDmDataLayerSpecification(List<DmDataLayerSpecificationRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DmDataLayerSpecificationRespVO respVO : importExcelList) {
            try {
                DmDataLayerSpecificationDO dmDataLayerSpecificationDO = BeanUtils.toBean(respVO, DmDataLayerSpecificationDO.class);
                Long dmDataLayerSpecificationId = respVO.getId();
                if (isUpdateSupport) {
                    if (dmDataLayerSpecificationId != null) {
                        DmDataLayerSpecificationDO existingDmDataLayerSpecification = dmDataLayerSpecificationMapper.selectById(dmDataLayerSpecificationId);
                        if (existingDmDataLayerSpecification != null) {
                            dmDataLayerSpecificationMapper.updateById(dmDataLayerSpecificationDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + dmDataLayerSpecificationId + " 的数仓分层-规范管理记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + dmDataLayerSpecificationId + " 的数仓分层-规范管理记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<DmDataLayerSpecificationDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dmDataLayerSpecificationId);
                    DmDataLayerSpecificationDO existingDmDataLayerSpecification = dmDataLayerSpecificationMapper.selectOne(queryWrapper);
                    if (existingDmDataLayerSpecification == null) {
                        dmDataLayerSpecificationMapper.insert(dmDataLayerSpecificationDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + dmDataLayerSpecificationId + " 的数仓分层-规范管理记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + dmDataLayerSpecificationId + " 的数仓分层-规范管理记录已存在。");
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            resultMsg.append("很抱歉，导入失败！共 ").append(failureNum).append(" 条数据格式不正确，错误如下：");
            resultMsg.append("<br/>").append(String.join("<br/>", failureMessages));
            throw new ServiceException(resultMsg.toString());
        } else {
            resultMsg.append("恭喜您，数据已全部导入成功！共 ").append(successNum).append(" 条。");
        }
        return resultMsg.toString();
    }
}
