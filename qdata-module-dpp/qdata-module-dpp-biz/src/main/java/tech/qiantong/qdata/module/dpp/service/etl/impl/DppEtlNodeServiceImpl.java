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

package tech.qiantong.qdata.module.dpp.service.etl.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlNodeRespDTO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodePageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskNodeRelDO;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlNodeMapper;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlNodeService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Data Integration Node Service Business Layer Processing
 *
 * @author qdata
 * @date 2025-02-13
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DppEtlNodeServiceImpl extends ServiceImpl<DppEtlNodeMapper, DppEtlNodeDO> implements IDppEtlNodeService {
    @Resource
    private DppEtlNodeMapper dppEtlNodeMapper;

    @Override
    public PageResult<DppEtlNodeDO> getDppEtlNodePage(DppEtlNodePageReqVO pageReqVO) {
        return dppEtlNodeMapper.selectPage(pageReqVO);
    }

    @Override
    public List<DppEtlNodeRespVO> getDppEtlNodeRespList(DppEtlNodePageReqVO reqVO) {

        MPJLambdaWrapper<DppEtlNodeDO> wrapper = new MPJLambdaWrapper<>();
        wrapper.selectAll(DppEtlNodeDO.class)
                .in(CollectionUtils.isNotEmpty(reqVO.getCodeList()), DppEtlNodeDO::getCode, reqVO.getCodeList());
        List<DppEtlNodeDO> dppEtlTaskNodeRelDOS = dppEtlNodeMapper.selectList(wrapper);
        return BeanUtils.toBean(dppEtlTaskNodeRelDOS, DppEtlNodeRespVO.class);
    }

    @Override
    public List<DppEtlNodeRespVO> listNodeByTaskId(Long taskId) {
        MPJLambdaWrapper<DppEtlNodeDO> wrapper = new MPJLambdaWrapper();
        wrapper.selectAll(DppEtlNodeDO.class)
                .innerJoin(DppEtlTaskNodeRelDO.class, DppEtlTaskNodeRelDO::getPostNodeCode, DppEtlNodeDO::getCode)
                .eq(DppEtlTaskNodeRelDO::getTaskId, taskId);
        List<DppEtlNodeDO> dppEtlTaskNodeRelDOS = dppEtlNodeMapper.selectList(wrapper);
        return BeanUtils.toBean(dppEtlTaskNodeRelDOS, DppEtlNodeRespVO.class);
    }

    @Override
    public DppEtlNodeRespVO getDppEtlNodeRespVOByReqVO(DppEtlNodePageReqVO reqVO) {
        MPJLambdaWrapper<DppEtlNodeDO> wrapper = new MPJLambdaWrapper<>();
        wrapper.selectAll(DppEtlNodeDO.class)
                .eq(StringUtils.isNotEmpty(reqVO.getCode()), DppEtlNodeDO::getCode, reqVO.getCode())
                .eq(reqVO.getVersion() != null, DppEtlNodeDO::getVersion, reqVO.getVersion());
//        DppEtlNodeDO dppEtlNodeLogDO = dppEtlNodeMapper.selectOne(wrapper);
        List<DppEtlNodeDO> dppEtlTaskNodeRelDOS = dppEtlNodeMapper.selectList(wrapper);
        if (CollectionUtils.isNotEmpty(dppEtlTaskNodeRelDOS)) {
            return BeanUtils.toBean(dppEtlTaskNodeRelDOS.get(0), DppEtlNodeRespVO.class);
        }
        return BeanUtils.toBean(new DppEtlNodeDO(), DppEtlNodeRespVO.class);
    }

    @Override
    public Long createDppEtlNode(DppEtlNodeSaveReqVO createReqVO) {
        DppEtlNodeDO dictType = BeanUtils.toBean(createReqVO, DppEtlNodeDO.class);
        dppEtlNodeMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public List<DppEtlNodeDO> createDppEtlNodeBatch(List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList) {
        List<DppEtlNodeDO> dppEtlNodeDOList = new ArrayList<>();
        for (DppEtlNodeSaveReqVO dppEtlNodeSaveReqVO : dppEtlNodeSaveReqVOList) {
            DppEtlNodeDO dictType = BeanUtils.toBean(dppEtlNodeSaveReqVO, DppEtlNodeDO.class);
            dppEtlNodeMapper.insert(dictType);
            dppEtlNodeDOList.add(dictType);
        }
        return dppEtlNodeDOList;
    }

    @Override
    public List<DppEtlNodeDO> saveDppEtlNodeBatch(List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList) {
        List<DppEtlNodeDO> list = BeanUtils.toBean(dppEtlNodeSaveReqVOList, DppEtlNodeDO.class);
        List<DppEtlNodeDO> inserts = list.stream().filter(i -> i.getId() == null).collect(Collectors.toList());
        List<DppEtlNodeDO> updates = list.stream().filter(i -> i.getId() != null).collect(Collectors.toList());
        if (!inserts.isEmpty()) {
            dppEtlNodeMapper.insertBatch(inserts);
        }
        if (!updates.isEmpty()) {
            dppEtlNodeMapper.updateBatch(updates);
        }
        return list;
    }

    @Override
    public int updateDppEtlNode(DppEtlNodeSaveReqVO updateReqVO) {
        // Related validation

        // Update data integration node
        DppEtlNodeDO updateObj = BeanUtils.toBean(updateReqVO, DppEtlNodeDO.class);
        return dppEtlNodeMapper.updateById(updateObj);
    }

    @Override
    public int removeDppEtlNode(Collection<Long> idList) {
        // Batch delete data integration node
        return dppEtlNodeMapper.deleteBatchIds(idList);
    }

    @Override
    public DppEtlNodeDO getDppEtlNodeById(Long id) {
        return dppEtlNodeMapper.selectById(id);
    }

    @Override
    public List<DppEtlNodeDO> getDppEtlNodeList() {
        return dppEtlNodeMapper.selectList();
    }

    @Override
    public Map<Long, DppEtlNodeDO> getDppEtlNodeMap() {
        List<DppEtlNodeDO> dppEtlNodeList = dppEtlNodeMapper.selectList();
        return dppEtlNodeList.stream()
                .collect(Collectors.toMap(
                        DppEtlNodeDO::getId,
                        dppEtlNodeDO -> dppEtlNodeDO,
                        // Keep existing value
                        (existing, replacement) -> existing
                ));
    }


    /**
     * Import data integration node data
     *
     * @param importExcelList data integration node data list
     * @param isUpdateSupport whether update is supported, if already exists, update the data
     * @param operName        operator name
     * @return result
     */
    @Override
    public String importDppEtlNode(List<DppEtlNodeRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DppEtlNodeRespVO respVO : importExcelList) {
            try {
                DppEtlNodeDO dppEtlNodeDO = BeanUtils.toBean(respVO, DppEtlNodeDO.class);
                Long dppEtlNodeId = respVO.getId();
                if (isUpdateSupport) {
                    if (dppEtlNodeId != null) {
                        DppEtlNodeDO existingDppEtlNode = dppEtlNodeMapper.selectById(dppEtlNodeId);
                        if (existingDppEtlNode != null) {
                            dppEtlNodeMapper.updateById(dppEtlNodeDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + dppEtlNodeId + " 的数据集成节点记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + dppEtlNodeId + " 的数据集成节点记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<DppEtlNodeDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dppEtlNodeId);
                    DppEtlNodeDO existingDppEtlNode = dppEtlNodeMapper.selectOne(queryWrapper);
                    if (existingDppEtlNode == null) {
                        dppEtlNodeMapper.insert(dppEtlNodeDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + dppEtlNodeId + " 的数据集成节点记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + dppEtlNodeId + " 的数据集成节点记录已存在。");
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
    public void removeOldDppEtlNode(List<String> code) {
        dppEtlNodeMapper.removeOldDppEtlNode(code);
    }

    @Override
    public Long getNodeIdByNodeCode(String nodeCode) {
        DppEtlNodeDO dppEtlNodeDO = baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlNodeDO.class)
                .eq(DppEtlNodeDO::getCode, nodeCode));
        if (dppEtlNodeDO != null) {
            return dppEtlNodeDO.getId();
        }
        return null;
    }

    @Override
    public DppEtlNodeRespDTO getNodeByNodeCode(String nodeCode) {
        DppEtlNodeDO dppEtlNodeDO = baseMapper.selectOne(Wrappers.lambdaQuery(DppEtlNodeDO.class)
                .eq(DppEtlNodeDO::getCode, nodeCode));
        if (dppEtlNodeDO != null) {
            return BeanUtils.toBean(dppEtlNodeDO, DppEtlNodeRespDTO.class);
        }
        return null;
    }

}
