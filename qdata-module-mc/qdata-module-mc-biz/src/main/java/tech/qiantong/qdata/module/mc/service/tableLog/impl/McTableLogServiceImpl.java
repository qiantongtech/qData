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

package tech.qiantong.qdata.module.mc.service.tableLog.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.mc.dal.dataobject.metadata.McTableDO;
import tech.qiantong.qdata.module.mc.dal.mapper.metadata.McTableMapper;
import tech.qiantong.qdata.module.mc.dal.dataobject.columnLog.McColumnLogDO;
import tech.qiantong.qdata.module.mc.dal.mapper.columnLog.McColumnLogMapper;
import java.util.Objects;
import java.util.function.Function;
import java.util.ArrayList;
import tech.qiantong.qdata.module.mc.controller.admin.tableLog.vo.McTableLogRespVO;
import tech.qiantong.qdata.module.mc.controller.admin.tableLog.vo.McTableLogCompareRespVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.mc.controller.admin.metadata.vo.McTableSaveReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.tableLog.vo.McTableLogPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.tableLog.vo.McTableLogSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.tableLog.McTableLogDO;
import tech.qiantong.qdata.module.mc.dal.mapper.tableLog.McTableLogMapper;
import tech.qiantong.qdata.module.mc.service.tableLog.IMcTableLogService;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Metadata information - Log Service business layer processing
 *
 * @author qdata
 * @date 2026-03-10
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class McTableLogServiceImpl  extends ServiceImpl<McTableLogMapper,McTableLogDO> implements IMcTableLogService {
    @Resource
    private McTableLogMapper mcTableLogMapper;
    @Resource
    private McTableMapper mcTableMapper;
    @Resource
    private McColumnLogMapper mcColumnLogMapper;

    @Override
    public PageResult<McTableLogDO> getMcTableLogPage(McTableLogPageReqVO pageReqVO) {
        return mcTableLogMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMcTableLog(McTableLogSaveReqVO createReqVO) {
        McTableLogDO mcTableLogDO = BeanUtils.toBean(createReqVO, McTableLogDO.class);
        Long tableId = createReqVO.getTableId();
        lockTable(tableId);
        int version = getVersions(tableId);
        mcTableLogDO.setVersion("V1.0." + version);
        mcTableLogDO.setFinalFlag("0");
        mcTableMapper.update(null, Wrappers.lambdaUpdate(McTableDO.class)
                .eq(McTableDO::getId, tableId).set(McTableDO::getVersion, version));
        mcTableLogMapper.insert(mcTableLogDO);
        return mcTableLogDO.getId();
    }

    @Override
    public int updateMcTableLog(McTableLogSaveReqVO updateReqVO) {
        // Related verification

        // Update metadata information - log
        McTableLogDO updateMcTableLogDO = BeanUtils.toBean(updateReqVO, McTableLogDO.class);
        // Finalization is maintained together with MC_TABLE by updateFinalFlag.
        updateMcTableLogDO.setFinalFlag(null);
        return mcTableLogMapper.updateById(updateMcTableLogDO);
    }
    @Override
    public int removeMcTableLog(Collection<Long> idList) {
        // Delete metadata information in batches - Log
        return mcTableLogMapper.deleteBatchIds(idList);
    }

    @Override
    public McTableLogDO getMcTableLogById(Long id) {
        return mcTableLogMapper.selectById(id);
    }

    @Override
    public List<McTableLogDO> getMcTableLogList() {
        return mcTableLogMapper.selectList();
    }

    /**
     * Add metadata version change log based on metadata table information
     * @param table metadata table information
     * @return metadata version change log id
     */
    @Override
    public Long createMcTableLog(McTableSaveReqVO table) {
        McTableLogSaveReqVO mcTableLogSaveReqVO = this.convertMcTableLogSaveReqVO(table);
        return this.createMcTableLog(mcTableLogSaveReqVO);
    }

    @Override
    public Map<Long, McTableLogDO> getMcTableLogMap() {
        List<McTableLogDO> mcTableLogList = mcTableLogMapper.selectList();
        return mcTableLogList.stream()
                .collect(Collectors.toMap(
                        McTableLogDO::getId,
                        mcTableLogDO -> mcTableLogDO,
                        // Keep existing values
                        (existing, replacement) -> existing
                ));
    }

    private McTableDO lockTable(Long tableId) {
        McTableDO table = mcTableMapper.selectOne(Wrappers.lambdaQuery(McTableDO.class)
                .eq(McTableDO::getId, tableId).last("FOR UPDATE"));
        if (table == null) {
            throw new ServiceException("元数据表不存在");
        }
        return table;
    }

    private int getVersions(Long tableId) {
        McTableLogDO latest = mcTableLogMapper.selectOne(Wrappers.lambdaQuery(McTableLogDO.class)
                .eq(McTableLogDO::getTableId, tableId)
                .orderByDesc(McTableLogDO::getId).last("LIMIT 1"));
        return latest == null ? 1 : versionNumber(latest) + 1;
    }

    private int versionNumber(McTableLogDO log) {
        String version = log.getVersion();
        if (version != null && version.matches("V1[.]0[.][0-9]+")) {
            return Integer.parseInt(version.substring(5));
        }
        // Legacy timestamps are labels, not numeric revision counters.
        return mcTableLogMapper.selectCount(Wrappers.lambdaQuery(McTableLogDO.class)
                .eq(McTableLogDO::getTableId, log.getTableId())
                .le(McTableLogDO::getId, log.getId())).intValue();
    }

    public McTableLogSaveReqVO convertMcTableLogSaveReqVO(McTableSaveReqVO mcTableLogDO){
        McTableLogSaveReqVO bean = BeanUtils.toBean(mcTableLogDO, McTableLogSaveReqVO.class);
        bean.setTableId(mcTableLogDO.getId());
        bean.setId(null);
        return bean;
    }

    @Override
    public List<McTableLogRespVO> listByTableId(Long tableId) {
        return BeanUtils.toBean(mcTableLogMapper.selectList(Wrappers.lambdaQuery(McTableLogDO.class)
                .select(McTableLogDO::getId, McTableLogDO::getVersion)
                .eq(McTableLogDO::getTableId, tableId)
                .orderByDesc(McTableLogDO::getId)), McTableLogRespVO.class);
    }

    private McTableLogRespVO queryMcTableLogById(Long tableId, Long id) {
        McTableLogDO log = mcTableLogMapper.selectOne(Wrappers.lambdaQuery(McTableLogDO.class)
                .eq(McTableLogDO::getTableId, tableId)
                .eq(id != null, McTableLogDO::getId, id)
                .eq(id == null, McTableLogDO::getFinalFlag, "1"));
        if (log == null) {
            throw new ServiceException("未找到对应的元数据版本");
        }
        McTableLogRespVO bean = BeanUtils.toBean(log, McTableLogRespVO.class);
        bean.setColumnLogList(mcColumnLogMapper.selectList(Wrappers.lambdaQuery(McColumnLogDO.class)
                .eq(McColumnLogDO::getTableId, log.getId()).orderByAsc(McColumnLogDO::getId)));
        return bean;
    }

    @Override
    public McTableLogRespVO finalVersionByTableId(Long tableId) {
        return queryMcTableLogById(tableId, null);
    }

    @Override
    public McTableLogCompareRespVO compareMcTableLog(Long tableId, Long id, Long compareId) {
        McTableLogRespVO current = queryMcTableLogById(tableId, id);
        McTableLogRespVO compare = queryMcTableLogById(tableId, compareId);
        compareColumnChangeType(current, compare);
        McTableLogCompareRespVO result = new McTableLogCompareRespVO();
        result.setCurrent(current);
        result.setCompare(compare);
        return result;
    }

    @Override
    public Integer updateFinalFlag(McTableLogSaveReqVO request) {
        Long tableId = request.getTableId();
        McTableDO table = lockTable(tableId);
        boolean confirm = "1".equals(request.getFinalFlag());
        if (confirm && (request.getId() == null || table.getFinalVersion() != null)) {
            throw new ServiceException("请选择未定版表的历史版本");
        }
        McTableLogDO log = mcTableLogMapper.selectOne(Wrappers.lambdaQuery(McTableLogDO.class)
                .eq(McTableLogDO::getTableId, tableId)
                .eq(request.getId() != null, McTableLogDO::getId, request.getId())
                .eq(!confirm, McTableLogDO::getFinalFlag, "1"));
        if (log == null || (!confirm && !"0".equals(request.getFinalFlag()))) {
            throw new ServiceException("版本状态已变化，请刷新后重试");
        }
        if (!confirm && request.getVersion() != null && !request.getVersion().equals("V1.0." + table.getFinalVersion())) {
            throw new ServiceException("版本状态已变化，请刷新后重试");
        }
        mcTableMapper.update(new McTableDO(), Wrappers.lambdaUpdate(McTableDO.class)
                .eq(McTableDO::getId, tableId)
                .set(McTableDO::getFinalVersion, confirm ? versionNumber(log) : null));
        boolean fillTech = confirm && table.getTechLeader() != null
                && (log.getTechLeader() == null || Objects.equals(log.getTechLeader(), table.getTechLeader()))
                && StringUtils.isBlank(log.getTechLeaderPhone());
        boolean fillBusiness = confirm && table.getBusinessLeader() != null
                && (log.getBusinessLeader() == null || Objects.equals(log.getBusinessLeader(), table.getBusinessLeader()))
                && StringUtils.isBlank(log.getBusinessLeaderPhone());
        int count = mcTableLogMapper.update(new McTableLogDO(), Wrappers.lambdaUpdate(McTableLogDO.class)
                .eq(McTableLogDO::getId, log.getId())
                .set(fillTech, McTableLogDO::getTechLeader, table.getTechLeader())
                .set(fillTech, McTableLogDO::getTechLeaderPhone, table.getTechLeaderPhone())
                .set(fillBusiness, McTableLogDO::getBusinessLeader, table.getBusinessLeader())
                .set(fillBusiness, McTableLogDO::getBusinessLeaderPhone, table.getBusinessLeaderPhone())
                .set(McTableLogDO::getFinalFlag, request.getFinalFlag()));
        if (count != 1) {
            throw new ServiceException("定版状态更新失败");
        }
        return count;
    }

    private void compareColumnChangeType(McTableLogRespVO current, McTableLogRespVO compare) {
        List<McColumnLogDO> currentList = current != null && current.getColumnLogList() != null
                ? current.getColumnLogList() : new ArrayList<>();
        List<McColumnLogDO> compareList = compare != null && compare.getColumnLogList() != null
                ? compare.getColumnLogList() : new ArrayList<>();

        Map<String, McColumnLogDO> currentMap = currentList.stream()
                .filter(Objects::nonNull)
                .filter(item -> item.getColumnName() != null)
                .collect(Collectors.toMap(McColumnLogDO::getColumnName, Function.identity(), (a, b) -> a));

        Map<String, McColumnLogDO> compareMap = compareList.stream()
                .filter(Objects::nonNull)
                .filter(item -> item.getColumnName() != null)
                .collect(Collectors.toMap(McColumnLogDO::getColumnName, Function.identity(), (a, b) -> a));

        // current：新增 / 修改 / 无变化
        for (McColumnLogDO currentColumn : currentList) {
            if (currentColumn == null || currentColumn.getColumnName() == null) {
                continue;
            }

            McColumnLogDO historyColumn = compareMap.get(currentColumn.getColumnName());
            if (historyColumn == null) {
                buildAdd(currentColumn);
            } else {
                buildUpdateOrNot(currentColumn, historyColumn);
            }
        }

        // compare：删除
        for (McColumnLogDO historyColumn : compareList) {
            if (historyColumn == null || historyColumn.getColumnName() == null) {
                continue;
            }

            McColumnLogDO currentColumn = currentMap.get(historyColumn.getColumnName());
            if (currentColumn == null) {
                buildDelete(historyColumn);
            }
        }
    }

    /**
     * 新增
     */
    private void buildAdd(McColumnLogDO column) {
        column.setChangeType("1");
    }

    /**
     * 删除（历史存在，当前不存在）
     */
    private void buildDelete(McColumnLogDO column) {
        column.setChangeType("3");
    }

    /**
     * 修改 or 无变化
     */
    private void buildUpdateOrNot(McColumnLogDO current, McColumnLogDO history) {
        if (isColumnChanged(current, history)) {
            current.setChangeType("2");
        } else {
            current.setChangeType("0");
        }
    }

    private boolean isColumnChanged(McColumnLogDO current, McColumnLogDO history) {
        if (current == null || history == null) {
            return false;
        }

        return !Objects.equals(
                StringUtils.defaultString(current.getColumnComment()),
                StringUtils.defaultString(history.getColumnComment())
        )
                || !Objects.equals(
                StringUtils.defaultString(current.getColumnType()),
                StringUtils.defaultString(history.getColumnType())
        )
                || !Objects.equals(current.getColumnLength(), history.getColumnLength())
                || !Objects.equals(current.getColumnPrecision(), history.getColumnPrecision())
                || !Objects.equals(current.getColumnScale(), history.getColumnScale())
                || !Objects.equals(
                StringUtils.defaultString(current.getDefaultValue()),
                StringUtils.defaultString(history.getDefaultValue())
        )
                || !Objects.equals(
                StringUtils.defaultString(current.getPkFlag()),
                StringUtils.defaultString(history.getPkFlag())
        )
                || !Objects.equals(
                StringUtils.defaultString(current.getFkFlag()),
                StringUtils.defaultString(history.getFkFlag())
        )
                || !Objects.equals(
                StringUtils.defaultString(current.getNullableFlag()),
                StringUtils.defaultString(history.getNullableFlag())
        );
    }
}
