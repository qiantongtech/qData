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

package tech.qiantong.qdata.module.dm.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityFlowEventRelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityFlowEventRelMapper;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityFlowEventRelService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 实体-流程事件关联关系Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmEntityFlowEventRelServiceImpl  extends ServiceImpl<DmEntityFlowEventRelMapper,DmEntityFlowEventRelDO> implements IDmEntityFlowEventRelService {
    @Resource
    private DmEntityFlowEventRelMapper dmEntityFlowEventRelMapper;

    @Override
    public PageResult<DmEntityFlowEventRelDO> getDmEntityFlowEventRelPage(DmEntityFlowEventRelPageReqVO pageReqVO) {
        return dmEntityFlowEventRelMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmEntityFlowEventRel(DmEntityFlowEventRelSaveReqVO createReqVO) {
        DmEntityFlowEventRelDO dictType = BeanUtils.toBean(createReqVO, DmEntityFlowEventRelDO.class);
        dmEntityFlowEventRelMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmEntityFlowEventRel(DmEntityFlowEventRelSaveReqVO updateReqVO) {
        // 相关校验

        // 更新实体-流程事件关联关系
        DmEntityFlowEventRelDO updateObj = BeanUtils.toBean(updateReqVO, DmEntityFlowEventRelDO.class);
        return dmEntityFlowEventRelMapper.updateById(updateObj);
    }
    @Override
    public int removeDmEntityFlowEventRel(Collection<Long> idList) {
        // 批量删除实体-流程事件关联关系
        return dmEntityFlowEventRelMapper.deleteBatchIds(idList);
    }

    @Override
    public DmEntityFlowEventRelDO getDmEntityFlowEventRelById(Long id) {
        return dmEntityFlowEventRelMapper.selectById(id);
    }

    @Override
    public List<DmEntityFlowEventRelDO> getDmEntityFlowEventRelList() {
        return dmEntityFlowEventRelMapper.selectList();
    }

    @Override
    public Map<Long, DmEntityFlowEventRelDO> getDmEntityFlowEventRelMap() {
        List<DmEntityFlowEventRelDO> dmEntityFlowEventRelList = dmEntityFlowEventRelMapper.selectList();
        return dmEntityFlowEventRelList.stream()
                .collect(Collectors.toMap(
                        DmEntityFlowEventRelDO::getId,
                        dmEntityFlowEventRelDO -> dmEntityFlowEventRelDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入实体-流程事件关联关系数据
         *
         * @param importExcelList 实体-流程事件关联关系数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmEntityFlowEventRel(List<DmEntityFlowEventRelRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmEntityFlowEventRelRespVO respVO : importExcelList) {
                try {
                    DmEntityFlowEventRelDO dmEntityFlowEventRelDO = BeanUtils.toBean(respVO, DmEntityFlowEventRelDO.class);
                    Long dmEntityFlowEventRelId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmEntityFlowEventRelId != null) {
                            DmEntityFlowEventRelDO existingDmEntityFlowEventRel = dmEntityFlowEventRelMapper.selectById(dmEntityFlowEventRelId);
                            if (existingDmEntityFlowEventRel != null) {
                                dmEntityFlowEventRelMapper.updateById(dmEntityFlowEventRelDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmEntityFlowEventRelId + " 的实体-流程事件关联关系记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmEntityFlowEventRelId + " 的实体-流程事件关联关系记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmEntityFlowEventRelDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmEntityFlowEventRelId);
                        DmEntityFlowEventRelDO existingDmEntityFlowEventRel = dmEntityFlowEventRelMapper.selectOne(queryWrapper);
                        if (existingDmEntityFlowEventRel == null) {
                            dmEntityFlowEventRelMapper.insert(dmEntityFlowEventRelDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmEntityFlowEventRelId + " 的实体-流程事件关联关系记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmEntityFlowEventRelId + " 的实体-流程事件关联关系记录已存在。");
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
