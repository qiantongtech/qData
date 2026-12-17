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

package tech.qiantong.qdata.module.da.service.assetMartApply.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplySaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMart.DaAssetMartDO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartApply.DaAssetmartApplyDO;
import tech.qiantong.qdata.module.da.dal.mapper.assetMart.DaAssetMartMapper;
import tech.qiantong.qdata.module.da.dal.mapper.assetMartApply.DaAssetmartApplyMapper;
import tech.qiantong.qdata.module.da.service.assetMartApply.IDaAssetmartApplyService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据集市资产-申请Service业务层处理
 *
 * @author qdata
 * @date 2026-05-19
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DaAssetmartApplyServiceImpl  extends ServiceImpl<DaAssetmartApplyMapper,DaAssetmartApplyDO> implements IDaAssetmartApplyService {
    @Resource
    private DaAssetmartApplyMapper daAssetmartApplyMapper;

    @Resource
    private DaAssetMartMapper daAssetMartMapper;

    @Override
    public PageResult<DaAssetmartApplyDO> getDaAssetmartApplyPage(DaAssetmartApplyPageReqVO pageReqVO) {
        return daAssetmartApplyMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDaAssetmartApply(DaAssetmartApplySaveReqVO createReqVO) {
        DaAssetmartApplyDO dictType = BeanUtils.toBean(createReqVO, DaAssetmartApplyDO.class);
        //通过集市id和当前等人id和状态查询是否已存在记录
        DaAssetmartApplyDO applyDO = daAssetmartApplyMapper.selectOne(new LambdaQueryWrapper<DaAssetmartApplyDO>()
                .eq(DaAssetmartApplyDO::getAssetMartId, dictType.getAssetMartId())
                .eq(DaAssetmartApplyDO::getApplyPersonId, dictType.getApplyPersonId())
                .in(DaAssetmartApplyDO::getStatus, 2,3));
        if(applyDO != null) {
            throw new RuntimeException("该资产集市已存在申请记录");
        }
        daAssetmartApplyMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDaAssetmartApply(DaAssetmartApplySaveReqVO updateReqVO) {
        // 相关校验

        // 更新数据集市资产-申请
        DaAssetmartApplyDO updateObj = BeanUtils.toBean(updateReqVO, DaAssetmartApplyDO.class);
        return daAssetmartApplyMapper.updateById(updateObj);
    }
    @Override
    public int removeDaAssetmartApply(Collection<Long> idList) {
        // 批量删除数据集市资产-申请
        return daAssetmartApplyMapper.deleteBatchIds(idList);
    }

    @Override
    public DaAssetmartApplyDO getDaAssetmartApplyById(Long id) {
        //将查询到的 DaAssetmartApplyDO 对象中的 asset_mark_id 转换为集市名称
        DaAssetmartApplyDO daAssetmartApplyDO = daAssetmartApplyMapper.selectById(id);
        if (daAssetmartApplyDO !=null && daAssetmartApplyDO.getAssetMartId() != null) {
            DaAssetMartDO daAssetMartDO = daAssetMartMapper.selectOne(new LambdaQueryWrapper<DaAssetMartDO>().eq(DaAssetMartDO::getId, daAssetmartApplyDO.getAssetMartId()));
            if(daAssetMartDO != null) {
                daAssetmartApplyDO.setMartName(daAssetMartDO.getName());
            }
        }
        return daAssetmartApplyDO;
    }

    @Override
    public List<DaAssetmartApplyDO> getDaAssetmartApplyList() {
        return daAssetmartApplyMapper.selectList();
    }

    @Override
    public Map<Long, DaAssetmartApplyDO> getDaAssetmartApplyMap() {
        List<DaAssetmartApplyDO> daAssetmartApplyList = daAssetmartApplyMapper.selectList();
        return daAssetmartApplyList.stream()
                .collect(Collectors.toMap(
                        DaAssetmartApplyDO::getId,
                        daAssetmartApplyDO -> daAssetmartApplyDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入数据集市资产-申请数据
         *
         * @param importExcelList 数据集市资产-申请数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDaAssetmartApply(List<DaAssetmartApplyRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DaAssetmartApplyRespVO respVO : importExcelList) {
                try {
                    DaAssetmartApplyDO daAssetmartApplyDO = BeanUtils.toBean(respVO, DaAssetmartApplyDO.class);
                    Long daAssetmartApplyId = respVO.getId();
                    if (isUpdateSupport) {
                        if (daAssetmartApplyId != null) {
                            DaAssetmartApplyDO existingDaAssetmartApply = daAssetmartApplyMapper.selectById(daAssetmartApplyId);
                            if (existingDaAssetmartApply != null) {
                                daAssetmartApplyMapper.updateById(daAssetmartApplyDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + daAssetmartApplyId + " 的数据集市资产-申请记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + daAssetmartApplyId + " 的数据集市资产-申请记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DaAssetmartApplyDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", daAssetmartApplyId);
                        DaAssetmartApplyDO existingDaAssetmartApply = daAssetmartApplyMapper.selectOne(queryWrapper);
                        if (existingDaAssetmartApply == null) {
                            daAssetmartApplyMapper.insert(daAssetmartApplyDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + daAssetmartApplyId + " 的数据集市资产-申请记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + daAssetmartApplyId + " 的数据集市资产-申请记录已存在。");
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
