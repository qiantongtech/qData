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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelCollectStatisticsRelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dataSection.DmDataSectionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmThemeDomainMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.*;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelCollectStatisticsRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricDerivedLogService;
import tech.qiantong.qdata.module.system.service.ISysUserService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 指标-派生指标-日志Service业务层处理
 *
 * @author liuhaoyu
 * @date 2026-10-19
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmMetricDerivedLogServiceImpl extends ServiceImpl<DmMetricDerivedLogMapper, DmMetricDerivedLogDO> implements IDmMetricDerivedLogService {
    @Resource
    private DmMetricDerivedLogMapper dmMetricDerivedLogMapper;

    @Resource
    private DmMetricDerivedMapper dmMetricDerivedMapper;

    @Resource
    private DmMetricDerivedBizConditionRelLogMapper relationLogMapper;

    @Resource
    private DmMetricDerivedBizConditionRelMapper relationMapper;

    @Resource
    private DmMetricBizConditionMapper bizConditionMapper;

    @Resource
    private DmMetricAtomicMapper atomicMapper;

    @Resource
    private DmDataSectionMapper dataSectionMapper;

    @Resource
    private DmThemeDomainMapper themeDomainMapper;

    @Resource
    private DmModelMapper modelMapper;

    @Resource
    private DmModelCollectStatisticsRelMapper statisticsRelMapper;

    @Resource
    private DmEntityMapper entityMapper;

    @Resource
    private ISysUserService sysUserService;

    /**
     * 参考逻辑模型的保存流程，在一个事务中创建当前数据和首版日志。
     * 主键、版本、删除状态由服务端决定，客户端不能指定初始版本。
     */
    @Override
    public Boolean createDerivedLog(DmMetricDerivedDO derived, List<Long> bizConditionIds) {
        List<Long> conditionIds = normalizeConditionIds(bizConditionIds);
        derived.setId(null);
        derived.setVersion(1L);
        derived.setDelFlag(false);
        derived.setUpdatorId(null);
        derived.setUpdateBy(null);
        derived.setUpdateTime(null);
        if (dmMetricDerivedMapper.insert(derived) <= 0) {
            throw new ServiceException("创建派生指标失败");
        }
        saveCurrentConditions(derived, conditionIds);
        writeVersion(derived, conditionIds, "1", "初次新增");
        return Boolean.TRUE;
    }

    /**
     * 与逻辑模型一致，使用普通查询取得旧内容，不增加显式行锁。
     * 业务字段和限定集合均未变化时直接返回成功，不修改审计信息或重建关系。
     */
    @Override
    public Boolean updateDerivedLog(DmMetricDerivedDO derived, List<Long> bizConditionIds, String updateType) {
        validateDerivedId(derived.getId());
        DmMetricDerivedDO before = dmMetricDerivedMapper.selectById(derived.getId());
        if (before == null) {
            throw new ServiceException("派生指标不存在");
        }
        List<Long> beforeConditionIds = getCurrentConditionIds(derived.getId());
        List<Long> conditionIds = normalizeConditionIds(bizConditionIds);
        // 创建审计、删除标记属于原记录，编辑请求不能覆盖。
        derived.setCreatorId(before.getCreatorId());
        derived.setCreateBy(before.getCreateBy());
        derived.setCreateTime(before.getCreateTime());
        derived.setDelFlag(before.getDelFlag());
        if (derived.getRemark() == null) {
            derived.setRemark(before.getRemark());
        }
        boolean baseChanged = !businessValues(before).equals(businessValues(derived));
        boolean conditionsChanged = !beforeConditionIds.equals(conditionIds);
        if (!baseChanged && !conditionsChanged) {
            return Boolean.TRUE;
        }

        Long nextVersion = before.getVersion() == null ? 1L : before.getVersion() + 1;
        derived.setVersion(nextVersion);
        derived.setUpdateTime(new Date());
        updateCurrentDerived(derived);
        // 每个新版本保存完整关系集合，即使本次只修改了名称或描述。
        saveCurrentConditions(derived, conditionIds);
        List<String> changes = new ArrayList<>();
        if (baseChanged) {
            changes.add("修改基本信息");
        }
        if (conditionsChanged) {
            changes.add("修改业务限定");
        }
        writeVersion(derived, conditionIds, updateType, String.join(" / ", changes));
        return Boolean.TRUE;
    }

    /** 只比较持久化业务字段，排除版本、审计时间、操作人和旧单选关联字段。 */
    private List<Object> businessValues(DmMetricDerivedDO derived) {
        return Arrays.asList(
                derived.getName(),
                derived.getEngName(),
                derived.getDataSectionId(),
                derived.getThemeDomainId(),
                derived.getThemeDomainCode(),
                derived.getModelId(),
                derived.getDataTimeliness(),
                derived.getOwnerUserId(),
                derived.getOwnerUserContactNumber(),
                derived.getAtomicId(),
                derived.getStatisticPeriod(),
                derived.getDataType(),
                derived.getUnitTypeId(),
                derived.getUnitTypeCode(),
                derived.getUnitId(),
                derived.getUnitCode(),
                derived.getUnitName(),
                derived.getCaliber(),
                derived.getDescription() == null ? "" : derived.getDescription(),
                derived.getValidFlag(),
                derived.getRemark() == null ? "" : derived.getRemark());
    }

    /** 显式更新可空业务字段，保证清空负责人、单位、描述时不会被NOT_NULL策略忽略。 */
    private void updateCurrentDerived(DmMetricDerivedDO derived) {
        // BaseEntity的属性为updaterId，但getter名为getUpdatorId，不能通过Lambda解析该列。
        // 更新人使用固定列名，其余字段继续使用Lambda，并保留显式写入空值的行为。
        int updated = dmMetricDerivedMapper.update(null, Wrappers.<DmMetricDerivedDO>update()
                .set("UPDATER_ID", derived.getUpdatorId())
                .lambda()
                .eq(DmMetricDerivedDO::getId, derived.getId())
                .set(DmMetricDerivedDO::getVersion, derived.getVersion())
                .set(DmMetricDerivedDO::getName, derived.getName())
                .set(DmMetricDerivedDO::getEngName, derived.getEngName())
                .set(DmMetricDerivedDO::getDataSectionId, derived.getDataSectionId())
                .set(DmMetricDerivedDO::getThemeDomainId, derived.getThemeDomainId())
                .set(DmMetricDerivedDO::getThemeDomainCode, derived.getThemeDomainCode())
                .set(DmMetricDerivedDO::getModelId, derived.getModelId())
                .set(DmMetricDerivedDO::getDataTimeliness, derived.getDataTimeliness())
                .set(DmMetricDerivedDO::getOwnerUserId, derived.getOwnerUserId())
                .set(DmMetricDerivedDO::getOwnerUserContactNumber, derived.getOwnerUserContactNumber())
                .set(DmMetricDerivedDO::getAtomicId, derived.getAtomicId())
                .set(DmMetricDerivedDO::getStatisticPeriod, derived.getStatisticPeriod())
                .set(DmMetricDerivedDO::getDataType, derived.getDataType())
                .set(DmMetricDerivedDO::getUnitTypeId, derived.getUnitTypeId())
                .set(DmMetricDerivedDO::getUnitTypeCode, derived.getUnitTypeCode())
                .set(DmMetricDerivedDO::getUnitId, derived.getUnitId())
                .set(DmMetricDerivedDO::getUnitCode, derived.getUnitCode())
                .set(DmMetricDerivedDO::getUnitName, derived.getUnitName())
                .set(DmMetricDerivedDO::getCaliber, derived.getCaliber())
                .set(DmMetricDerivedDO::getDescription, derived.getDescription())
                .set(DmMetricDerivedDO::getValidFlag, derived.getValidFlag())
                .set(DmMetricDerivedDO::getRemark, derived.getRemark())
                .set(DmMetricDerivedDO::getUpdateBy, derived.getUpdateBy())
                .set(DmMetricDerivedDO::getUpdateTime, derived.getUpdateTime()));
        if (updated <= 0) {
            throw new ServiceException("更新派生指标失败");
        }
    }

    /** 集合去重、排序后比较，调整选择顺序不会生成新版本。 */
    private List<Long> normalizeConditionIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        if (ids.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ServiceException("业务限定ID无效");
        }
        return ids.stream().distinct().sorted().collect(Collectors.toList());
    }

    private List<Long> getCurrentConditionIds(Long derivedId) {
        List<Long> ids = relationMapper.selectList(
                Wrappers.lambdaQuery(DmMetricDerivedBizConditionRelDO.class)
                        .eq(DmMetricDerivedBizConditionRelDO::getDerivedId, derivedId)
                        .eq(DmMetricDerivedBizConditionRelDO::getValidFlag, Boolean.TRUE))
                .stream()
                .map(DmMetricDerivedBizConditionRelDO::getBizConditionId)
                .collect(Collectors.toList());
        return normalizeConditionIds(ids);
    }

    /** 当前关系按新版本重建；历史关系只追加到日志表，不受本次删除影响。 */
    private void saveCurrentConditions(DmMetricDerivedDO derived, List<Long> conditionIds) {
        relationMapper.delete(Wrappers.lambdaQuery(DmMetricDerivedBizConditionRelDO.class)
                .eq(DmMetricDerivedBizConditionRelDO::getDerivedId, derived.getId()));
        for (Long conditionId : conditionIds) {
            DmMetricDerivedBizConditionRelDO relation = new DmMetricDerivedBizConditionRelDO();
            relation.setDerivedId(derived.getId());
            relation.setBizConditionId(conditionId);
            relation.setVersion(derived.getVersion());
            relation.setValidFlag(true);
            relation.setDelFlag(false);
            relation.setCreatorId(derived.getUpdatorId() != null ? derived.getUpdatorId() : derived.getCreatorId());
            relation.setCreateBy(derived.getUpdateBy() != null ? derived.getUpdateBy() : derived.getCreateBy());
            relation.setCreateTime(new Date());
            if (relationMapper.insert(relation) <= 0) {
                throw new ServiceException("保存派生指标业务限定关系失败");
            }
        }
    }

    /** 主日志和关系日志共用指标ID、版本号及版本操作人，任意写入失败由事务统一回滚。 */
    private void writeVersion(DmMetricDerivedDO derived, List<Long> conditionIds, String updateType, String message) {
        DmMetricDerivedLogDO logRecord = BeanUtils.toBean(derived, DmMetricDerivedLogDO.class);
        Date now = new Date();
        logRecord.setId(null);
        logRecord.setDerivedId(derived.getId());
        logRecord.setUpdateType(updateType);
        logRecord.setUpdateMsg(message);
        logRecord.setDelFlag(false);
        logRecord.setCreatorId(derived.getUpdatorId() != null ? derived.getUpdatorId() : derived.getCreatorId());
        logRecord.setCreateBy(derived.getUpdateBy() != null ? derived.getUpdateBy() : derived.getCreateBy());
        logRecord.setCreateTime(now);
        logRecord.setUpdatorId(null);
        logRecord.setUpdateBy(null);
        logRecord.setUpdateTime(null);
        if (dmMetricDerivedLogMapper.insert(logRecord) <= 0) {
            throw new ServiceException("保存派生指标版本日志失败");
        }
        for (Long conditionId : conditionIds) {
            DmMetricDerivedBizConditionRelLogDO relationLog = new DmMetricDerivedBizConditionRelLogDO();
            relationLog.setDerivedId(derived.getId());
            relationLog.setVersion(derived.getVersion());
            relationLog.setBizConditionId(conditionId);
            relationLog.setValidFlag(true);
            relationLog.setDelFlag(false);
            relationLog.setCreatorId(logRecord.getCreatorId());
            relationLog.setCreateBy(logRecord.getCreateBy());
            relationLog.setCreateTime(now);
            if (relationLogMapper.insert(relationLog) <= 0) {
                throw new ServiceException("保存派生指标业务限定关系日志失败");
            }
        }
    }

    /** 版本列表只查询主日志，避免一对多关系展开影响分页记录和总数。 */
    @Override
    @Transactional(readOnly = true)
    public PageResult<DmMetricDerivedLogRespVO> getDmMetricDerivedLogPage(DmMetricDerivedLogPageReqVO pageReqVO) {
        validateDerivedId(pageReqVO.getDerivedId());
        PageResult<DmMetricDerivedLogDO> page = dmMetricDerivedLogMapper.selectPage(pageReqVO);
        List<DmMetricDerivedLogRespVO> rows = new ArrayList<>();
        // 同一页可能多次出现相同操作人，缓存查询结果，包括已经不存在的用户。
        Map<Long, SysUser> operators = new HashMap<>();
        for (DmMetricDerivedLogDO record : page.getRows()) {
            DmMetricDerivedLogRespVO response = BeanUtils.toBean(record, DmMetricDerivedLogRespVO.class);
            Long operatorId = record.getCreatorId();
            if (operatorId != null) {
                if (!operators.containsKey(operatorId)) {
                    operators.put(operatorId, sysUserService.selectUserById(operatorId));
                }
                SysUser operator = operators.get(operatorId);
                if (operator != null) {
                    response.setContactNumber(operator.getPhonenumber());
                }
            }
            rows.add(response);
        }
        return new PageResult<>(rows, page.getTotal());
    }

    /** 返回全部真实版本，不受分页大小限制；选项中的 ID 是日志记录 ID。 */
    @Override
    @Transactional(readOnly = true)
    public List<DmMetricDerivedLogRespVO> getVersions(Long derivedId) {
        validateDerivedId(derivedId);
        List<DmMetricDerivedLogDO> records = dmMetricDerivedLogMapper.selectList(
                Wrappers.lambdaQuery(DmMetricDerivedLogDO.class)
                        .select(DmMetricDerivedLogDO::getId, DmMetricDerivedLogDO::getDerivedId,
                                DmMetricDerivedLogDO::getVersion)
                        .eq(DmMetricDerivedLogDO::getDerivedId, derivedId)
                        .orderByDesc(DmMetricDerivedLogDO::getVersion)
                        .orderByDesc(DmMetricDerivedLogDO::getId));
        return records.stream()
                .map(record -> BeanUtils.toBean(record, DmMetricDerivedLogRespVO.class))
                .collect(Collectors.toList());
    }

    /** 基本信息读取主日志，业务限定读取同一版本的关系日志，展示名称查询当前关联对象。 */
    @Override
    @Transactional(readOnly = true)
    public DmMetricDerivedLogRespVO getDmMetricDerivedLogById(Long id, Long derivedId) {
        validateDerivedId(derivedId);
        if (id == null || id <= 0) {
            throw new ServiceException("版本记录ID无效");
        }
        DmMetricDerivedLogDO record = dmMetricDerivedLogMapper.selectOne(
                Wrappers.lambdaQuery(DmMetricDerivedLogDO.class)
                        .eq(DmMetricDerivedLogDO::getId, id)
                        .eq(DmMetricDerivedLogDO::getDerivedId, derivedId));
        if (record == null) {
            throw new ServiceException("该派生指标的版本记录不存在");
        }

        DmMetricDerivedLogRespVO response = BeanUtils.toBean(record, DmMetricDerivedLogRespVO.class);
        JSONObject snapshot = JSON.parseObject(JSON.toJSONString(record));
        // 快照表示指标本身；日志编号和版本操作人信息保留在外层响应中。
        snapshot.put("id", derivedId);
        snapshot.remove("updateType");
        snapshot.remove("updateMsg");
        fillBelongInfo(record, snapshot);
        fillModelInfo(record, snapshot);
        fillAtomicInfo(record, snapshot);
        fillVersionConditions(record, snapshot);
        fillPeopleInfo(record, snapshot, response);
        response.setSnapshot(snapshot);
        return response;
    }

    private void validateDerivedId(Long derivedId) {
        if (derivedId == null || derivedId <= 0) {
            throw new ServiceException("派生指标ID不能为空且必须大于0");
        }
    }

    /** 关联对象已删除时保留日志中的 ID，不使用当前主表覆盖历史业务字段。 */
    private void fillBelongInfo(DmMetricDerivedLogDO record, JSONObject snapshot) {
        if (record.getDataSectionId() != null) {
            DmDataSectionDO section = dataSectionMapper.selectById(record.getDataSectionId());
            if (section != null) {
                snapshot.put("dataSectionName", section.getName());
                snapshot.put("dataSectionIcon", section.getIcon());
            }
        }
        if (record.getThemeDomainId() != null) {
            DmThemeDomainDO domain = themeDomainMapper.selectById(record.getThemeDomainId());
            if (domain != null) {
                snapshot.put("themeDomainName", domain.getName());
            }
        }
    }

    /** 按约定使用历史 modelId 查询当前汇总表名称及粒度，不额外持久化展示快照。 */
    private void fillModelInfo(DmMetricDerivedLogDO record, JSONObject snapshot) {
        snapshot.put("statisticsEntityIds", Collections.emptyList());
        snapshot.put("grains", Collections.emptyList());
        if (record.getModelId() == null) {
            return;
        }
        DmModelDO model = modelMapper.selectById(record.getModelId());
        if (model == null) {
            return;
        }
        snapshot.put("summaryTableName", model.getTableNameNotation());
        snapshot.put("summaryTableComment", model.getModelComment());
        List<Long> entityIds = statisticsRelMapper.selectList(
                Wrappers.lambdaQuery(DmModelCollectStatisticsRelDO.class)
                        .eq(DmModelCollectStatisticsRelDO::getModelId, record.getModelId()))
                .stream()
                .map(DmModelCollectStatisticsRelDO::getEntityId)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        snapshot.put("statisticsEntityIds", entityIds);
        if (entityIds.isEmpty()) {
            return;
        }
        Map<Long, DmEntityDO> entities = entityMapper.selectList(
                Wrappers.lambdaQuery(DmEntityDO.class).in(DmEntityDO::getId, entityIds))
                .stream()
                .collect(Collectors.toMap(DmEntityDO::getId, entity -> entity));
        List<String> grains = entityIds.stream()
                .map(entities::get)
                .filter(Objects::nonNull)
                .map(DmEntityDO::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        snapshot.put("grains", grains);
    }

    private void fillAtomicInfo(DmMetricDerivedLogDO record, JSONObject snapshot) {
        if (record.getAtomicId() == null) {
            return;
        }
        DmMetricAtomicDO atomic = atomicMapper.selectById(record.getAtomicId());
        if (atomic != null) {
            snapshot.put("atomicName", atomic.getName());
            snapshot.put("atomicEngName", atomic.getEngName());
        }
    }

    /** 没有关系日志即为空集合，不能回退到当前关系表或旧单选字段。 */
    private void fillVersionConditions(DmMetricDerivedLogDO record, JSONObject snapshot) {
        if (record.getVersion() == null) {
            throw new ServiceException("版本记录缺少版本号");
        }
        List<Long> conditionIds = relationLogMapper.selectList(
                Wrappers.lambdaQuery(DmMetricDerivedBizConditionRelLogDO.class)
                        .eq(DmMetricDerivedBizConditionRelLogDO::getDerivedId, record.getDerivedId())
                        .eq(DmMetricDerivedBizConditionRelLogDO::getVersion, record.getVersion())
                        .eq(DmMetricDerivedBizConditionRelLogDO::getValidFlag, Boolean.TRUE))
                .stream()
                .map(DmMetricDerivedBizConditionRelLogDO::getBizConditionId)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        snapshot.put("bizConditionIds", conditionIds);
        snapshot.put("conditions", Collections.emptyList());
        snapshot.put("bizConditionName", "");
        if (conditionIds.isEmpty()) {
            return;
        }
        Map<Long, DmMetricBizConditionDO> conditions = bizConditionMapper.selectList(
                Wrappers.lambdaQuery(DmMetricBizConditionDO.class)
                        .in(DmMetricBizConditionDO::getId, conditionIds))
                .stream()
                .collect(Collectors.toMap(DmMetricBizConditionDO::getId, condition -> condition));
        List<String> names = conditionIds.stream()
                .map(conditions::get)
                .filter(Objects::nonNull)
                .map(DmMetricBizConditionDO::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        snapshot.put("conditions", names);
        snapshot.put("bizConditionName", String.join("、", names));
    }

    /** 日志创建人是版本操作人，指标原始创建人只从主表补充，避免二者混淆。 */
    private void fillPeopleInfo(DmMetricDerivedLogDO record, JSONObject snapshot,
                                DmMetricDerivedLogRespVO response) {
        if (record.getOwnerUserId() != null) {
            SysUser owner = sysUserService.selectUserById(record.getOwnerUserId());
            if (owner != null) {
                snapshot.put("ownerUserName", owner.getNickName());
            }
        }
        if (record.getCreatorId() != null) {
            SysUser operator = sysUserService.selectUserById(record.getCreatorId());
            if (operator != null) {
                response.setContactNumber(operator.getPhonenumber());
            }
        }
        snapshot.remove("creatorId");
        snapshot.remove("createBy");
        snapshot.remove("createTime");
        DmMetricDerivedDO derived = dmMetricDerivedMapper.selectById(record.getDerivedId());
        if (derived == null) {
            return;
        }
        snapshot.put("creatorId", derived.getCreatorId());
        snapshot.put("createBy", derived.getCreateBy());
        snapshot.put("createTime", derived.getCreateTime());
        if (derived.getCreatorId() != null) {
            SysUser creator = sysUserService.selectUserById(derived.getCreatorId());
            if (creator != null) {
                snapshot.put("createUserContactNumber", creator.getPhonenumber());
            }
        }
    }

    @Override
    public Long createDmMetricDerivedLog(DmMetricDerivedLogSaveReqVO createReqVO) {
        DmMetricDerivedLogDO dictType = BeanUtils.toBean(createReqVO, DmMetricDerivedLogDO.class);
        dmMetricDerivedLogMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmMetricDerivedLog(DmMetricDerivedLogSaveReqVO updateReqVO) {
        // 相关校验

        // 更新指标-派生指标-日志
        DmMetricDerivedLogDO updateObj = BeanUtils.toBean(updateReqVO, DmMetricDerivedLogDO.class);
        return dmMetricDerivedLogMapper.updateById(updateObj);
    }
    @Override
    public int removeDmMetricDerivedLog(Collection<Long> idList) {
        // 批量删除指标-派生指标-日志
        return dmMetricDerivedLogMapper.deleteBatchIds(idList);
    }

    @Override
    public DmMetricDerivedLogDO getDmMetricDerivedLogById(Long id) {
        return dmMetricDerivedLogMapper.selectById(id);
    }

    @Override
    public List<DmMetricDerivedLogDO> getDmMetricDerivedLogList() {
        return dmMetricDerivedLogMapper.selectList();
    }

    @Override
    public Map<Long, DmMetricDerivedLogDO> getDmMetricDerivedLogMap() {
        List<DmMetricDerivedLogDO> dmMetricDerivedLogList = dmMetricDerivedLogMapper.selectList();
        return dmMetricDerivedLogList.stream()
                .collect(Collectors.toMap(
                        DmMetricDerivedLogDO::getId,
                        dmMetricDerivedLogDO -> dmMetricDerivedLogDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入指标-派生指标-日志数据
         *
         * @param importExcelList 指标-派生指标-日志数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmMetricDerivedLog(List<DmMetricDerivedLogRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmMetricDerivedLogRespVO respVO : importExcelList) {
                try {
                    DmMetricDerivedLogDO dmMetricDerivedLogDO = BeanUtils.toBean(respVO, DmMetricDerivedLogDO.class);
                    Long dmMetricDerivedLogId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmMetricDerivedLogId != null) {
                            DmMetricDerivedLogDO existingDmMetricDerivedLog = dmMetricDerivedLogMapper.selectById(dmMetricDerivedLogId);
                            if (existingDmMetricDerivedLog != null) {
                                dmMetricDerivedLogMapper.updateById(dmMetricDerivedLogDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmMetricDerivedLogId + " 的指标-派生指标-日志记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmMetricDerivedLogId + " 的指标-派生指标-日志记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmMetricDerivedLogDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmMetricDerivedLogId);
                        DmMetricDerivedLogDO existingDmMetricDerivedLog = dmMetricDerivedLogMapper.selectOne(queryWrapper);
                        if (existingDmMetricDerivedLog == null) {
                            dmMetricDerivedLogMapper.insert(dmMetricDerivedLogDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmMetricDerivedLogId + " 的指标-派生指标-日志记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmMetricDerivedLogId + " 的指标-派生指标-日志记录已存在。");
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
