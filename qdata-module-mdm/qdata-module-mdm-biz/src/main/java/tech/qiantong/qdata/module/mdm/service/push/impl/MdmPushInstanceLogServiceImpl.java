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

package tech.qiantong.qdata.module.mdm.service.push.impl;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import org.springframework.context.annotation.Lazy;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceLogPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceLogRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceLogSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushInstanceLogDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.push.MdmPushInstanceLogMapper;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushInstanceLogService;
import tech.qiantong.qdata.redis.service.IRedisService;

/**
 * 主数据推送-实例-日志Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmPushInstanceLogServiceImpl extends ServiceImpl<MdmPushInstanceLogMapper, MdmPushInstanceLogDO> implements IMdmPushInstanceLogService {
    public static final String MDM_PUSH_LOG_KEY_PREFIX = "MDM_PUSH:LOG:TASK:";
    public static final String FINALIZE_TOKEN = "FINALIZE_SESSION";

    @Resource
    @Lazy
    private IRedisService redisService;

    @Resource
    private MdmPushInstanceLogMapper mdmPushInstanceLogMapper;

    @Override
    public PageResult<MdmPushInstanceLogDO> getMdmPushInstanceLogPage(MdmPushInstanceLogPageReqVO pageReqVO) {
        return mdmPushInstanceLogMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMdmPushInstanceLog(MdmPushInstanceLogSaveReqVO createReqVO) {
        MdmPushInstanceLogDO dictType = BeanUtils.toBean(createReqVO, MdmPushInstanceLogDO.class);
        mdmPushInstanceLogMapper.insert(dictType);
        return null;
    }

    @Override
    public int updateMdmPushInstanceLog(MdmPushInstanceLogSaveReqVO updateReqVO) {
        // 相关校验

        // 更新主数据推送-实例-日志
        MdmPushInstanceLogDO updateObj = BeanUtils.toBean(updateReqVO, MdmPushInstanceLogDO.class);
        return mdmPushInstanceLogMapper.updateById(updateObj);
    }

    @Override
    public int removeMdmPushInstanceLog(Collection<Long> idList) {
        // 批量删除主数据推送-实例-日志
        return mdmPushInstanceLogMapper.deleteBatchIds(idList);
    }

    @Override
    public MdmPushInstanceLogDO getMdmPushInstanceLogById(Long id) {
        return mdmPushInstanceLogMapper.selectById(id);
    }

    @Override
    public List<MdmPushInstanceLogDO> getMdmPushInstanceLogList() {
        return mdmPushInstanceLogMapper.selectList();
    }

    @Override
    public Map<Long, MdmPushInstanceLogDO> getMdmPushInstanceLogMap() {
        List<MdmPushInstanceLogDO> mdmPushInstanceLogList = mdmPushInstanceLogMapper.selectList();
        return null;
    }


    /**
     * 导入主数据推送-实例-日志数据
     *
     * @param importExcelList 主数据推送-实例-日志数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmPushInstanceLog(List<MdmPushInstanceLogRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmPushInstanceLogRespVO respVO : importExcelList) {
            try {
                MdmPushInstanceLogDO mdmPushInstanceLogDO = BeanUtils.toBean(respVO, MdmPushInstanceLogDO.class);
                Long mdmPushInstanceLogId = null;
                if (isUpdateSupport) {
                    if (mdmPushInstanceLogId != null) {
                        MdmPushInstanceLogDO existingMdmPushInstanceLog = mdmPushInstanceLogMapper.selectById(mdmPushInstanceLogId);
                        if (existingMdmPushInstanceLog != null) {
                            mdmPushInstanceLogMapper.updateById(mdmPushInstanceLogDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmPushInstanceLogId + " 的主数据推送-实例-日志记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmPushInstanceLogId + " 的主数据推送-实例-日志记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmPushInstanceLogDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmPushInstanceLogId);
                    MdmPushInstanceLogDO existingMdmPushInstanceLog = mdmPushInstanceLogMapper.selectOne(queryWrapper);
                    if (existingMdmPushInstanceLog == null) {
                        mdmPushInstanceLogMapper.insert(mdmPushInstanceLogDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmPushInstanceLogId + " 的主数据推送-实例-日志记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmPushInstanceLogId + " 的主数据推送-实例-日志记录已存在。");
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
    public int saveOrUpdateByPk(MdmPushInstanceLogDO entity) {
        MdmPushInstanceLogDO old = this.getOne(Wrappers.lambdaQuery(MdmPushInstanceLogDO.class)
                .eq(MdmPushInstanceLogDO::getPushInstanceId, entity.getPushInstanceId()));
        if (old != null) {
            old.setLogContent(entity.getLogContent());
            old.setValidFlag(entity.getValidFlag());
            old.setDelFlag(entity.getDelFlag());
            old.setUpdateBy(entity.getUpdateBy());
            old.setUpdatorId(entity.getUpdatorId());
            old.setRemark(entity.getRemark());
            return mdmPushInstanceLogMapper.update(old, Wrappers.lambdaUpdate(MdmPushInstanceLogDO.class)
                    .eq(MdmPushInstanceLogDO::getPushInstanceId, entity.getPushInstanceId()));
        } else {
            return mdmPushInstanceLogMapper.insert(entity);
        }
    }

    @Override
    public void pushLogAppend(Long pushInstanceId,Long pushId, String logStr) {
        // 1. 基本校验
        if (pushInstanceId == null || org.apache.commons.lang.StringUtils.isBlank(logStr)) {
            return;
        }

        final String pushLogKey = MDM_PUSH_LOG_KEY_PREFIX + pushInstanceId;

        // 2. 读取 Redis 既有日志（没有则置空串）
        String taskLog = redisService.get(pushLogKey);
        if (taskLog == null) {
            taskLog = "";
        }
        String time = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS");
        logStr = time + " - " + logStr+ "\n";

        // 3. 追加本次增量（若没有换行，以换行收尾）
        taskLog += logStr + (logStr.matches(".*\\r?\\n.*") ? "" : "\n");
        redisService.set(pushLogKey, taskLog, 60 * 60);

        // 4. 如检测到会话结束标记，则一次性入库，并做 5 分钟缓存
        if (org.apache.commons.lang.StringUtils.contains(logStr, FINALIZE_TOKEN)) {
            // 入库：复合主键 (taskId, tm)；tm 取当前时间
            MdmPushInstanceLogDO entity = MdmPushInstanceLogDO.builder()
                    .pushInstanceId(pushInstanceId)
                    .pushId(pushId)
                    .time(new Date())
                    .logContent(taskLog)
                    .validFlag(Boolean.TRUE)
                    .delFlag(Boolean.FALSE)
                    .build();

            // 复用你之前实现的复合主键保存/更新语义
            this.saveOrUpdateByPk(entity);

            // 重置并短期缓存，便于前端“会话结束后”仍可查询
            redisService.delete(pushLogKey);
            redisService.set(pushLogKey, taskLog, 60 * 5);
        }
    }
}
