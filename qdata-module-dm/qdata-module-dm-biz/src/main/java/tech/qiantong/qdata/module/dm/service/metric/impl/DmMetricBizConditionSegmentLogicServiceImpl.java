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

package tech.qiantong.qdata.module.dm.service.metric.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionSegmentLogicPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionSegmentLogicRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionSegmentLogicSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionSegmentLogicDO;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricBizConditionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricBizConditionSegmentLogicMapper;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricBizConditionSegmentLogicService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricBizConditionService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 指标-业务限定-时段逻辑Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmMetricBizConditionSegmentLogicServiceImpl  extends ServiceImpl<DmMetricBizConditionSegmentLogicMapper,DmMetricBizConditionSegmentLogicDO> implements IDmMetricBizConditionSegmentLogicService {
    @Resource
    private IDmMetricBizConditionService dmMetricBizConditionService;

    @Resource
    private DmMetricBizConditionMapper dmMetricBizConditionMapper;

    @Resource
    private DmMetricBizConditionSegmentLogicMapper dmMetricBizConditionSegmentLogicMapper;

    @Override
    public PageResult<DmMetricBizConditionSegmentLogicDO> getDmMetricBizConditionSegmentLogicPage(DmMetricBizConditionSegmentLogicPageReqVO pageReqVO) {
        return dmMetricBizConditionSegmentLogicMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmMetricBizConditionSegmentLogic(DmMetricBizConditionSegmentLogicSaveReqVO createReqVO) {
        DmMetricBizConditionSegmentLogicDO dictType = BeanUtils.toBean(createReqVO, DmMetricBizConditionSegmentLogicDO.class);
        DmMetricBizConditionDO before = lockCondition(createReqVO.getBizConditionId());
        dmMetricBizConditionService.validateDefinitionMutable(before.getId());
        dictType.setId(null);
        dictType.setVersion(before.getVersion());
        dmMetricBizConditionSegmentLogicMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmMetricBizConditionSegmentLogic(DmMetricBizConditionSegmentLogicSaveReqVO updateReqVO) {
        // 相关校验

        // 更新指标-业务限定-时段逻辑
        DmMetricBizConditionSegmentLogicDO updateObj = BeanUtils.toBean(updateReqVO, DmMetricBizConditionSegmentLogicDO.class);
        DmMetricBizConditionSegmentLogicDO existing = dmMetricBizConditionSegmentLogicMapper.selectById(updateReqVO.getId());
        if (existing == null) {
            throw new ServiceException("限定逻辑不存在");
        }
        if (updateObj.getBizConditionId() != null && !Objects.equals(existing.getBizConditionId(), updateObj.getBizConditionId())) {
            throw new ServiceException("不能更换逻辑所属业务限定");
        }
        DmMetricBizConditionDO before = lockCondition(existing.getBizConditionId());
        existing = dmMetricBizConditionSegmentLogicMapper.selectById(updateReqVO.getId());
        if (existing == null) throw new ServiceException("限定逻辑不存在");
        if (existing.changesDefinition(updateObj)) {
            dmMetricBizConditionService.validateDefinitionMutable(before.getId());
        }
        updateObj.setVersion(before.getVersion());
        int count = dmMetricBizConditionSegmentLogicMapper.updateById(updateObj);
        return count;
    }
    @Override
    public int removeDmMetricBizConditionSegmentLogic(Collection<Long> idList) {
        // 批量删除指标-业务限定-时段逻辑
        List<DmMetricBizConditionSegmentLogicDO> records = dmMetricBizConditionSegmentLogicMapper.selectBatchIds(idList);
        records.stream().map(DmMetricBizConditionSegmentLogicDO::getBizConditionId).distinct().sorted()
                .forEach(id -> {
                    lockCondition(id);
                    dmMetricBizConditionService.validateDefinitionMutable(id);
                });
        int count = dmMetricBizConditionSegmentLogicMapper.deleteBatchIds(idList);
        return count;
    }

    @Override
    public DmMetricBizConditionSegmentLogicDO getDmMetricBizConditionSegmentLogicById(Long id) {
        return dmMetricBizConditionSegmentLogicMapper.selectById(id);
    }

    @Override
    public List<DmMetricBizConditionSegmentLogicDO> getDmMetricBizConditionSegmentLogicList() {
        return dmMetricBizConditionSegmentLogicMapper.selectList();
    }

    @Override
    public Map<Long, DmMetricBizConditionSegmentLogicDO> getDmMetricBizConditionSegmentLogicMap() {
        List<DmMetricBizConditionSegmentLogicDO> dmMetricBizConditionSegmentLogicList = dmMetricBizConditionSegmentLogicMapper.selectList();
        return dmMetricBizConditionSegmentLogicList.stream()
                .collect(Collectors.toMap(
                        DmMetricBizConditionSegmentLogicDO::getId,
                        dmMetricBizConditionSegmentLogicDO -> dmMetricBizConditionSegmentLogicDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入指标-业务限定-时段逻辑数据
         *
         * @param importExcelList 指标-业务限定-时段逻辑数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmMetricBizConditionSegmentLogic(List<DmMetricBizConditionSegmentLogicRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmMetricBizConditionSegmentLogicRespVO respVO : importExcelList) {
                try {
                    DmMetricBizConditionSegmentLogicDO dmMetricBizConditionSegmentLogicDO = BeanUtils.toBean(respVO, DmMetricBizConditionSegmentLogicDO.class);
                    Long dmMetricBizConditionSegmentLogicId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmMetricBizConditionSegmentLogicId != null) {
                            DmMetricBizConditionSegmentLogicDO existingDmMetricBizConditionSegmentLogic = dmMetricBizConditionSegmentLogicMapper.selectById(dmMetricBizConditionSegmentLogicId);
                            if (existingDmMetricBizConditionSegmentLogic != null) {
                                updateDmMetricBizConditionSegmentLogic(BeanUtils.toBean(respVO, DmMetricBizConditionSegmentLogicSaveReqVO.class));
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmMetricBizConditionSegmentLogicId + " 的指标-业务限定-时段逻辑记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmMetricBizConditionSegmentLogicId + " 的指标-业务限定-时段逻辑记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmMetricBizConditionSegmentLogicDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmMetricBizConditionSegmentLogicId);
                        DmMetricBizConditionSegmentLogicDO existingDmMetricBizConditionSegmentLogic = dmMetricBizConditionSegmentLogicMapper.selectOne(queryWrapper);
                        if (existingDmMetricBizConditionSegmentLogic == null) {
                            createDmMetricBizConditionSegmentLogic(BeanUtils.toBean(respVO, DmMetricBizConditionSegmentLogicSaveReqVO.class));
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmMetricBizConditionSegmentLogicId + " 的指标-业务限定-时段逻辑记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmMetricBizConditionSegmentLogicId + " 的指标-业务限定-时段逻辑记录已存在。");
                        }
                    }
                } catch (Exception e) {
                    failureNum++;
                    String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                    failureMessages.add(errorMsg);
                    log.error(errorMsg, e);
                    throw new ServiceException(errorMsg);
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

    private DmMetricBizConditionDO lockCondition(Long id) {
        if (id == null) {
            throw new ServiceException("业务限定ID不能为空");
        }
        DmMetricBizConditionDO before = dmMetricBizConditionMapper.selectOne(Wrappers.lambdaQuery(DmMetricBizConditionDO.class)
                .eq(DmMetricBizConditionDO::getId, id).last("FOR UPDATE"));
        if (before == null) {
            throw new ServiceException("业务限定不存在");
        }
        return before;
    }
}
