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

package tech.qiantong.qdata.module.dm.service.model.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRelLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRelLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRelLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnRelLogDO;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelColumnRelLogMapper;
import tech.qiantong.qdata.module.dm.service.model.IDmModelColumnRelLogService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 逻辑模型-逻辑模型属性信息关联关系-日志Service业务层处理
 *
 * @author qdata
 * @date 2026-10-12
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmModelColumnRelLogServiceImpl  extends ServiceImpl<DmModelColumnRelLogMapper,DmModelColumnRelLogDO> implements IDmModelColumnRelLogService {
    @Resource
    private DmModelColumnRelLogMapper dmModelColumnRelLogMapper;

    @Override
    public PageResult<DmModelColumnRelLogDO> getDmModelColumnRelLogPage(DmModelColumnRelLogPageReqVO pageReqVO) {
        return dmModelColumnRelLogMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmModelColumnRelLog(DmModelColumnRelLogSaveReqVO createReqVO) {
        DmModelColumnRelLogDO dictType = BeanUtils.toBean(createReqVO, DmModelColumnRelLogDO.class);
        dmModelColumnRelLogMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmModelColumnRelLog(DmModelColumnRelLogSaveReqVO updateReqVO) {
        // 相关校验

        // 更新逻辑模型-逻辑模型属性信息关联关系-日志
        DmModelColumnRelLogDO updateObj = BeanUtils.toBean(updateReqVO, DmModelColumnRelLogDO.class);
        return dmModelColumnRelLogMapper.updateById(updateObj);
    }
    @Override
    public int removeDmModelColumnRelLog(Collection<Long> idList) {
        // 批量删除逻辑模型-逻辑模型属性信息关联关系-日志
        return dmModelColumnRelLogMapper.deleteBatchIds(idList);
    }

    @Override
    public DmModelColumnRelLogDO getDmModelColumnRelLogById(Long id) {
        return dmModelColumnRelLogMapper.selectById(id);
    }

    @Override
    public List<DmModelColumnRelLogDO> getDmModelColumnRelLogList() {
        return dmModelColumnRelLogMapper.selectList();
    }

    @Override
    public Map<Long, DmModelColumnRelLogDO> getDmModelColumnRelLogMap() {
        List<DmModelColumnRelLogDO> dmModelColumnRelLogList = dmModelColumnRelLogMapper.selectList();
        return dmModelColumnRelLogList.stream()
                .collect(Collectors.toMap(
                        DmModelColumnRelLogDO::getId,
                        dmModelColumnRelLogDO -> dmModelColumnRelLogDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入逻辑模型-逻辑模型属性信息关联关系-日志数据
         *
         * @param importExcelList 逻辑模型-逻辑模型属性信息关联关系-日志数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmModelColumnRelLog(List<DmModelColumnRelLogRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmModelColumnRelLogRespVO respVO : importExcelList) {
                try {
                    DmModelColumnRelLogDO dmModelColumnRelLogDO = BeanUtils.toBean(respVO, DmModelColumnRelLogDO.class);
                    Long dmModelColumnRelLogId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmModelColumnRelLogId != null) {
                            DmModelColumnRelLogDO existingDmModelColumnRelLog = dmModelColumnRelLogMapper.selectById(dmModelColumnRelLogId);
                            if (existingDmModelColumnRelLog != null) {
                                dmModelColumnRelLogMapper.updateById(dmModelColumnRelLogDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmModelColumnRelLogId + " 的逻辑模型-逻辑模型属性信息关联关系-日志记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmModelColumnRelLogId + " 的逻辑模型-逻辑模型属性信息关联关系-日志记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmModelColumnRelLogDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmModelColumnRelLogId);
                        DmModelColumnRelLogDO existingDmModelColumnRelLog = dmModelColumnRelLogMapper.selectOne(queryWrapper);
                        if (existingDmModelColumnRelLog == null) {
                            dmModelColumnRelLogMapper.insert(dmModelColumnRelLogDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmModelColumnRelLogId + " 的逻辑模型-逻辑模型属性信息关联关系-日志记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmModelColumnRelLogId + " 的逻辑模型-逻辑模型属性信息关联关系-日志记录已存在。");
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
