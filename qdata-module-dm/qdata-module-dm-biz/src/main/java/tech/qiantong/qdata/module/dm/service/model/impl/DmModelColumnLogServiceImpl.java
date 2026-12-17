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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnLogDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnRelLogDO;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelColumnLogMapper;
import tech.qiantong.qdata.module.dm.service.model.IDmModelColumnLogService;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 逻辑模型属性信息-日志Service业务层处理
 *
 * @author FXB
 * @date 2026-10-12
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmModelColumnLogServiceImpl  extends ServiceImpl<DmModelColumnLogMapper,DmModelColumnLogDO> implements IDmModelColumnLogService {
    @Resource
    private DmModelColumnLogMapper dmModelColumnLogMapper;

    @Override
    public PageResult<DmModelColumnLogDO> getDmModelColumnLogPage(DmModelColumnLogPageReqVO pageReqVO) {
        return dmModelColumnLogMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmModelColumnLog(DmModelColumnLogSaveReqVO createReqVO) {
        DmModelColumnLogDO dictType = BeanUtils.toBean(createReqVO, DmModelColumnLogDO.class);
        dmModelColumnLogMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmModelColumnLog(DmModelColumnLogSaveReqVO updateReqVO) {
        // 相关校验

        // 更新逻辑模型属性信息-日志
        DmModelColumnLogDO updateObj = BeanUtils.toBean(updateReqVO, DmModelColumnLogDO.class);
        return dmModelColumnLogMapper.updateById(updateObj);
    }
    @Override
    public int removeDmModelColumnLog(Collection<Long> idList) {
        // 批量删除逻辑模型属性信息-日志
        return dmModelColumnLogMapper.deleteBatchIds(idList);
    }

    @Override
    public DmModelColumnLogDO getDmModelColumnLogById(Long id) {
        return dmModelColumnLogMapper.selectById(id);
    }

    @Override
    public List<DmModelColumnLogDO> getDmModelColumnLogList() {
        return dmModelColumnLogMapper.selectList();
    }

    @Override
    public Map<Long, DmModelColumnLogDO> getDmModelColumnLogMap() {
        List<DmModelColumnLogDO> dmModelColumnLogList = dmModelColumnLogMapper.selectList();
        return dmModelColumnLogList.stream()
                .collect(Collectors.toMap(
                        DmModelColumnLogDO::getId,
                        dmModelColumnLogDO -> dmModelColumnLogDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入逻辑模型属性信息-日志数据
         *
         * @param importExcelList 逻辑模型属性信息-日志数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmModelColumnLog(List<DmModelColumnLogRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmModelColumnLogRespVO respVO : importExcelList) {
                try {
                    DmModelColumnLogDO dmModelColumnLogDO = BeanUtils.toBean(respVO, DmModelColumnLogDO.class);
                    Long dmModelColumnLogId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmModelColumnLogId != null) {
                            DmModelColumnLogDO existingDmModelColumnLog = dmModelColumnLogMapper.selectById(dmModelColumnLogId);
                            if (existingDmModelColumnLog != null) {
                                dmModelColumnLogMapper.updateById(dmModelColumnLogDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmModelColumnLogId + " 的逻辑模型属性信息-日志记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmModelColumnLogId + " 的逻辑模型属性信息-日志记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmModelColumnLogDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmModelColumnLogId);
                        DmModelColumnLogDO existingDmModelColumnLog = dmModelColumnLogMapper.selectOne(queryWrapper);
                        if (existingDmModelColumnLog == null) {
                            dmModelColumnLogMapper.insert(dmModelColumnLogDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmModelColumnLogId + " 的逻辑模型属性信息-日志记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmModelColumnLogId + " 的逻辑模型属性信息-日志记录已存在。");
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

    @Override
    public Long getMaxVersionByColumnId(Long columnId) {
        // 通过字段关联日志将模型版本与字段版本一次关联查询，保证字段快照和模型版本一致。
        MPJLambdaWrapperX<DmModelColumnRelLogDO> wrapper = new MPJLambdaWrapperX<>();
        //DmModelColumnLogDO modelColumnLogDO = baseMapper.selectOne(Wrappers.query(DmModelColumnLogDO.class)
        //        .select(" MAX(VERSION) AS VERSION")
        //        .eq("COLUMN_ID", columnId));
        DmModelColumnLogDO modelColumnLogDO = baseMapper.selectOne(Wrappers.<DmModelColumnLogDO>query()
                .select(" MAX(VERSION) AS VERSION")
                .eq("COLUMN_ID", columnId));
        return modelColumnLogDO == null ? 0L : modelColumnLogDO.getVersion();
    }
}
