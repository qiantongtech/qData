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

package tech.qiantong.qdata.module.mdm.service.model.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelMaintainRecordDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelMaintainRecordMapper;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelMaintainRecordService;

/**
 * 实体模型-维护记录Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmModelMaintainRecordServiceImpl extends ServiceImpl<MdmModelMaintainRecordMapper, MdmModelMaintainRecordDO> implements IMdmModelMaintainRecordService {
    @Resource
    private MdmModelMaintainRecordMapper mdmModelMaintainRecordMapper;

    @Override
    public PageResult<MdmModelMaintainRecordDO> getMdmModelMaintainRecordPage(MdmModelMaintainRecordPageReqVO pageReqVO) {
        return mdmModelMaintainRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMdmModelMaintainRecord(MdmModelMaintainRecordSaveReqVO createReqVO) {
        MdmModelMaintainRecordDO dictType = BeanUtils.toBean(createReqVO, MdmModelMaintainRecordDO.class);
        mdmModelMaintainRecordMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateMdmModelMaintainRecord(MdmModelMaintainRecordSaveReqVO updateReqVO) {
        // 相关校验

        // 更新实体模型-维护记录
        MdmModelMaintainRecordDO updateObj = BeanUtils.toBean(updateReqVO, MdmModelMaintainRecordDO.class);
        return mdmModelMaintainRecordMapper.updateById(updateObj);
    }

    @Override
    public int removeMdmModelMaintainRecord(Collection<Long> idList) {
        // 批量删除实体模型-维护记录
        return mdmModelMaintainRecordMapper.deleteBatchIds(idList);
    }

    @Override
    public MdmModelMaintainRecordDO getMdmModelMaintainRecordById(Long id) {
        return mdmModelMaintainRecordMapper.selectById(id);
    }

    @Override
    public List<MdmModelMaintainRecordDO> getMdmModelMaintainRecordList() {
        return mdmModelMaintainRecordMapper.selectList();
    }

    @Override
    public Map<Long, MdmModelMaintainRecordDO> getMdmModelMaintainRecordMap() {
        List<MdmModelMaintainRecordDO> mdmModelMaintainRecordList = mdmModelMaintainRecordMapper.selectList();
        return mdmModelMaintainRecordList.stream()
                .collect(Collectors.toMap(
                        MdmModelMaintainRecordDO::getId,
                        mdmModelMaintainRecordDO -> mdmModelMaintainRecordDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入实体模型-维护记录数据
     *
     * @param importExcelList 实体模型-维护记录数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmModelMaintainRecord(List<MdmModelMaintainRecordRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmModelMaintainRecordRespVO respVO : importExcelList) {
            try {
                MdmModelMaintainRecordDO mdmModelMaintainRecordDO = BeanUtils.toBean(respVO, MdmModelMaintainRecordDO.class);
                Long mdmModelMaintainRecordId = respVO.getId();
                if (isUpdateSupport) {
                    if (mdmModelMaintainRecordId != null) {
                        MdmModelMaintainRecordDO existingMdmModelMaintainRecord = mdmModelMaintainRecordMapper.selectById(mdmModelMaintainRecordId);
                        if (existingMdmModelMaintainRecord != null) {
                            mdmModelMaintainRecordMapper.updateById(mdmModelMaintainRecordDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmModelMaintainRecordId + " 的实体模型-维护记录记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmModelMaintainRecordId + " 的实体模型-维护记录记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmModelMaintainRecordDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmModelMaintainRecordId);
                    MdmModelMaintainRecordDO existingMdmModelMaintainRecord = mdmModelMaintainRecordMapper.selectOne(queryWrapper);
                    if (existingMdmModelMaintainRecord == null) {
                        mdmModelMaintainRecordMapper.insert(mdmModelMaintainRecordDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmModelMaintainRecordId + " 的实体模型-维护记录记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmModelMaintainRecordId + " 的实体模型-维护记录记录已存在。");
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
