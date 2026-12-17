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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.entity.dto.DmEntityLogReqDTO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.*;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.*;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityLogService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 业务实体-日志Service业务层处理
 *
 * @author liuhaoyu
 * @date 2026-10-12
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmEntityLogServiceImpl  extends ServiceImpl<DmEntityLogMapper,DmEntityLogDO> implements IDmEntityLogService {
    @Resource
    private DmEntityLogMapper dmEntityLogMapper;
    @Resource
    private DmEntityMapper dmEntityMapper;
    @Resource
    private DmEntityRelMapper dmEntityRelMapper;
    @Resource
    private DmEntityProcessRelMapper dmEntityProcessRelMapper;
    @Resource
    private DmEntityFlowEventRelMapper dmEntityFlowEventRelMapper;
    @Resource
    private DmEntityRelLogMapper dmEntityRelLogMapper;
    @Resource
    private DmEntityProcessRelLogMapper dmEntityProcessRelLogMapper;
    @Resource
    private DmEntityFlowEventRelLogMapper dmEntityFlowEventRelLogMapper;

    @Override
    public Long getLatestVersion(Long entityId) {
        if (entityId == null) {
            return 0L;
        }
        return dmEntityLogMapper.selectList(Wrappers.lambdaQuery(DmEntityLogDO.class)
                        .eq(DmEntityLogDO::getEntityId,entityId))
                .stream()
                .map(DmEntityLogDO::getVersion)
                .filter(java.util.Objects::nonNull)
                .max(Long::compareTo)
                .orElse(0L);
    }

    @Override
    public Long saveVersionSnapshot(DmEntityLogReqDTO reqDTO) {
        if (reqDTO == null || reqDTO.getEntityId() == null || reqDTO.getVersion() == null) {
            throw new ServiceException("实体ID和版本号不能为空");
        }
        Long entityId = reqDTO.getEntityId();
        Long version = reqDTO.getVersion();
        Long operatorId = reqDTO.getOperatorId();
        String operatorName = reqDTO.getOperatorName();
        Date operationTime = reqDTO.getOperationTime();
        DmEntityDO entity = dmEntityMapper.selectById(entityId);
        if (entity == null) {
            throw new ServiceException("业务实体不存在");
        }
        Date snapshotTime = operationTime == null ? new Date() : operationTime;
        Long snapshotOperatorId = operatorId != null ? operatorId
                : (entity.getUpdatorId() != null ? entity.getUpdatorId() : entity.getCreatorId());
        String snapshotOperatorName = StringUtils.isNotBlank(operatorName) ? operatorName
                : (StringUtils.isNotBlank(entity.getUpdateBy()) ? entity.getUpdateBy() : entity.getCreateBy());

        DmEntityLogDO logDO = BeanUtils.toBean(entity, DmEntityLogDO.class);
        logDO.setId(null);
        logDO.setEntityId(entityId);
        logDO.setVersion(version);
        logDO.setUpdateType(reqDTO.getUpdateType());
        logDO.setUpdateMsg(reqDTO.getUpdateMsg());
        fillAuditFields(logDO, snapshotOperatorId, snapshotOperatorName, snapshotTime);
        dmEntityLogMapper.insert(logDO);

        List<DmEntityRelDO> rels = dmEntityRelMapper.selectBySourceEntityId(entityId);
        List<DmEntityRelLogDO> relLogs = rels.stream().map(rel -> {
            DmEntityRelLogDO item = BeanUtils.toBean(rel, DmEntityRelLogDO.class);
            item.setId(null);
            item.setVersion(version);
            fillAuditFields(item, snapshotOperatorId, snapshotOperatorName, snapshotTime);
            return item;
        }).collect(Collectors.toList());
        if (!relLogs.isEmpty()) {
            dmEntityRelLogMapper.insertBatch(relLogs);
        }

        List<DmEntityProcessRelDO> processRels = dmEntityProcessRelMapper.selectByEntityId(entityId);
        List<DmEntityProcessRelLogDO> processLogs = processRels.stream().map(rel -> {
            DmEntityProcessRelLogDO item = BeanUtils.toBean(rel, DmEntityProcessRelLogDO.class);
            item.setId(null);
            item.setVersion(version);
            fillAuditFields(item, snapshotOperatorId, snapshotOperatorName, snapshotTime);
            return item;
        }).collect(Collectors.toList());
        if (!processLogs.isEmpty()) {
            dmEntityProcessRelLogMapper.insertBatch(processLogs);
        }

        List<DmEntityFlowEventRelDO> flowRels = dmEntityFlowEventRelMapper.selectByFlowEntityId(entityId);
        List<DmEntityFlowEventRelLogDO> flowLogs = flowRels.stream().map(rel -> {
            DmEntityFlowEventRelLogDO item = BeanUtils.toBean(rel, DmEntityFlowEventRelLogDO.class);
            item.setId(null);
            item.setVersion(version);
            fillAuditFields(item, snapshotOperatorId, snapshotOperatorName, snapshotTime);
            return item;
        }).collect(Collectors.toList());
        if (!flowLogs.isEmpty()) {
            dmEntityFlowEventRelLogMapper.insertBatch(flowLogs);
        }
        return logDO.getId();
    }

    private void fillAuditFields(tech.qiantong.qdata.common.core.domain.BaseEntity target,
                                 Long operatorId, String operatorName, Date operationTime) {
        target.setCreatorId(operatorId);
        target.setCreateBy(operatorName);
        target.setCreateTime(operationTime);
        target.setUpdatorId(operatorId);
        target.setUpdateBy(operatorName);
        target.setUpdateTime(operationTime);
    }

    @Override
    public PageResult<DmEntityLogDO> getDmEntityLogPage(DmEntityLogPageReqVO pageReqVO) {
        return dmEntityLogMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmEntityLog(DmEntityLogSaveReqVO createReqVO) {
        DmEntityLogDO dictType = BeanUtils.toBean(createReqVO, DmEntityLogDO.class);
        dmEntityLogMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmEntityLog(DmEntityLogSaveReqVO updateReqVO) {
        // 相关校验

        // 更新业务实体-日志
        DmEntityLogDO updateObj = BeanUtils.toBean(updateReqVO, DmEntityLogDO.class);
        return dmEntityLogMapper.updateById(updateObj);
    }
    @Override
    public int removeDmEntityLog(Collection<Long> idList) {
        // 批量删除业务实体-日志
        return dmEntityLogMapper.deleteBatchIds(idList);
    }

    @Override
    public List<DmEntityLogDO> getDmEntityLogsByEntityId(Long entityId) {
        return dmEntityLogMapper.selectListByEntityIdWithNames(entityId);
    }

    @Override
    public List<DmEntityLogDO> getDmEntityLogList() {
        return dmEntityLogMapper.selectList();
    }

    @Override
    public Map<Long, DmEntityLogDO> getDmEntityLogMap() {
        List<DmEntityLogDO> dmEntityLogList = dmEntityLogMapper.selectList();
        return dmEntityLogList.stream()
                .collect(Collectors.toMap(
                        DmEntityLogDO::getId,
                        dmEntityLogDO -> dmEntityLogDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入业务实体-日志数据
         *
         * @param importExcelList 业务实体-日志数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmEntityLog(List<DmEntityLogRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmEntityLogRespVO respVO : importExcelList) {
                try {
                    DmEntityLogDO dmEntityLogDO = BeanUtils.toBean(respVO, DmEntityLogDO.class);
                    Long dmEntityLogId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmEntityLogId != null) {
                            DmEntityLogDO existingDmEntityLog = dmEntityLogMapper.selectById(dmEntityLogId);
                            if (existingDmEntityLog != null) {
                                dmEntityLogMapper.updateById(dmEntityLogDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmEntityLogId + " 的业务实体-日志记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmEntityLogId + " 的业务实体-日志记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmEntityLogDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmEntityLogId);
                        DmEntityLogDO existingDmEntityLog = dmEntityLogMapper.selectOne(queryWrapper);
                        if (existingDmEntityLog == null) {
                            dmEntityLogMapper.insert(dmEntityLogDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmEntityLogId + " 的业务实体-日志记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmEntityLogId + " 的业务实体-日志记录已存在。");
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
