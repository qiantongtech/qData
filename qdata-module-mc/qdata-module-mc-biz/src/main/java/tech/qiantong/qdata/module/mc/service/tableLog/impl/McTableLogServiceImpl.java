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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    @Override
    public PageResult<McTableLogDO> getMcTableLogPage(McTableLogPageReqVO pageReqVO) {
        return mcTableLogMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMcTableLog(McTableLogSaveReqVO createReqVO) {
        McTableLogDO mcTableLogDO = BeanUtils.toBean(createReqVO, McTableLogDO.class);
        mcTableLogDO.setVersion(getVersion());
        mcTableLogMapper.insert(mcTableLogDO);
        return mcTableLogDO.getId();
    }

    @Override
    public int updateMcTableLog(McTableLogSaveReqVO updateReqVO) {
        // Related verification

        // Update metadata information - log
        McTableLogDO updateMcTableLogDO = BeanUtils.toBean(updateReqVO, McTableLogDO.class);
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

    /**
     * Generate version number Vyyyy.MM.ddHHmm based on time
     * @return version number
     */
    public  String getVersion(){
        return "V" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy.MM.ddHHmm"));
    }


    public McTableLogSaveReqVO convertMcTableLogSaveReqVO(McTableSaveReqVO mcTableLogDO){
        McTableLogSaveReqVO bean = BeanUtils.toBean(mcTableLogDO, McTableLogSaveReqVO.class);
        bean.setTableId(mcTableLogDO.getId());
        bean.setId(null);
        return bean;
    }

}
