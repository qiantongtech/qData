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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dataSection.DmDataSectionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmThemeDomainMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricBizConditionLogMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricBizConditionLogService;
import tech.qiantong.qdata.module.system.service.ISysUserService;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** 业务限定历史版本查询实现，不提供日志修改接口。 */
@Service
public class DmMetricBizConditionLogServiceImpl implements IDmMetricBizConditionLogService {
    @Resource
    private DmMetricBizConditionLogMapper mapper;

    @Resource
    private ISysUserService sysUserService;

    @Resource
    private DmDataSectionMapper dataSectionMapper;

    @Resource
    private DmThemeDomainMapper themeDomainMapper;

    @Resource
    private DmEntityMapper entityMapper;

    @Resource
    private DmModelMapper modelMapper;

    @Override
    public PageResult<DmMetricBizConditionLogRespVO> getDmMetricBizConditionLogPage(DmMetricBizConditionLogPageReqVO reqVO) {
        if (reqVO.getBizConditionId() == null) {
            throw new ServiceException("所属指标ID不能为空");
        }
        PageResult<DmMetricBizConditionLogDO> page = mapper.selectPage(reqVO);
        return new PageResult<>(page.getRows().stream().map(this::toResponse).collect(Collectors.toList()), page.getTotal());
    }

    @Override
    public DmMetricBizConditionLogRespVO getDmMetricBizConditionLogById(Long id, Long bizConditionId) {
        DmMetricBizConditionLogDO record = mapper.selectById(id);
        if (record == null || !Objects.equals(record.getBizConditionId(), bizConditionId)) {
            throw new ServiceException("该指标的版本记录不存在");
        }
        return toResponse(record);
    }

    @Override
    public List<DmMetricBizConditionLogRespVO> getVersions(Long bizConditionId) {
        if (bizConditionId == null) {
            throw new ServiceException("所属业务限定ID不能为空");
        }
        return mapper.selectList(Wrappers.lambdaQuery(DmMetricBizConditionLogDO.class)
                .select(DmMetricBizConditionLogDO::getId, DmMetricBizConditionLogDO::getVersion, DmMetricBizConditionLogDO::getBizConditionId)
                .eq(DmMetricBizConditionLogDO::getBizConditionId, bizConditionId)
                .orderByDesc(DmMetricBizConditionLogDO::getVersion)).stream()
                .map(record -> BeanUtils.toBean(record, DmMetricBizConditionLogRespVO.class)).collect(Collectors.toList());
    }

    /**
     * 由原日志字段组装基本信息详情，并根据历史关联ID补充当前名称。
     *
     * @param record 历史日志记录
     * @return 历史版本响应
     */
    private DmMetricBizConditionLogRespVO toResponse(DmMetricBizConditionLogDO record) {
        DmMetricBizConditionLogRespVO response = BeanUtils.toBean(record, DmMetricBizConditionLogRespVO.class);
        if (record.getDataSectionId() != null) {
            DmDataSectionDO section = dataSectionMapper.selectById(record.getDataSectionId());
            if (section != null) {
                response.setDataSectionName(section.getName());
                response.setDataSectionIcon(section.getIcon());
            }
        }
        if (record.getThemeDomainId() != null) {
            DmThemeDomainDO domain = themeDomainMapper.selectById(record.getThemeDomainId());
            if (domain != null) {
                response.setThemeDomainName(domain.getName());
            }
        }
        if (record.getEntityId() != null) {
            DmEntityDO entity = entityMapper.selectById(record.getEntityId());
            if (entity != null) {
                response.setEntityName(entity.getName());
                response.setEntityEngName(entity.getEngName());
            }
        }
        if (record.getModelId() != null) {
            DmModelDO model = modelMapper.selectById(record.getModelId());
            if (model != null) {
                response.setModelName(model.getModelName());
                response.setModelComment(model.getModelComment());
                response.setTableNameNotation(model.getTableNameNotation());
            }
        }
        if (record.getOwnerUserId() != null) {
            SysUser owner = sysUserService.selectUserById(record.getOwnerUserId());
            if (owner != null) {
                response.setOwnerUserName(owner.getNickName());
            }
        }
        if (record.getCreatorId() != null) {
            SysUser creator = sysUserService.selectUserById(record.getCreatorId());
            if (creator != null) {
                response.setCreateUserContactNumber(creator.getPhonenumber());
            }
        }
        JSONObject snapshot = JSON.parseObject(JSON.toJSONString(response));
        response.setSnapshot(snapshot);
        response.setOperatorName(record.getCreateBy());
        response.setOperatorPhone(response.getCreateUserContactNumber());
        return response;
    }
}
