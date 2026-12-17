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

package tech.qiantong.qdata.module.da.service.assetMartCat.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.YouBianCodeUtil;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartCat.AttAssetMartCatDO;
import tech.qiantong.qdata.module.da.dal.mapper.assetMartCat.AttAssetMartCatMapper;
import tech.qiantong.qdata.module.da.service.assetMart.IDaAssetMartService;
import tech.qiantong.qdata.module.da.service.assetMartCat.IAttAssetMartCatService;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据集市类目Service业务层处理
 *
 * @author qdata
 * @date 2026-05-15
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AttAssetMartCatServiceImpl  extends ServiceImpl<AttAssetMartCatMapper,AttAssetMartCatDO> implements IAttAssetMartCatService {
    @Resource
    private AttAssetMartCatMapper attAssetMartCatMapper;

    @Resource
    private IDaAssetMartService daAssetMartService;

    @Override
    public PageResult<AttAssetMartCatDO> getAttAssetMartCatPage(AttAssetMartCatPageReqVO pageReqVO) {
        return attAssetMartCatMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createAttAssetMartCat(AttAssetMartCatSaveReqVO createReqVO) {
        AttAssetMartCatDO dictType = BeanUtils.toBean(createReqVO, AttAssetMartCatDO.class);
        dictType.setCode(createCode(createReqVO.getParentId(), null));
        attAssetMartCatMapper.insert(dictType);
        return dictType.getId();
    }

    public String createCode(Long parentId, String parentCode) {
        String categoryCode = null;
        /*
         * 分成三种情况
         * 1.数据库无数据 调用YouBianCodeUtil.getNextYouBianCode(null);
         * 2.添加子节点，无兄弟元素 YouBianCodeUtil.getSubYouBianCode(parentCode,null);
         * 3.添加子节点有兄弟元素 YouBianCodeUtil.getNextYouBianCode(lastCode);
         * */
        //找同类 确定上一个最大的code值
        LambdaQueryWrapper<AttAssetMartCatDO> query = new LambdaQueryWrapper<AttAssetMartCatDO>()
                .eq(AttAssetMartCatDO::getParentId, parentId)
                .likeRight(StringUtils.isNotBlank(parentCode), AttAssetMartCatDO::getCode, parentCode)
                .isNotNull(AttAssetMartCatDO::getCode)
                .orderByDesc(AttAssetMartCatDO::getCode);
        List<AttAssetMartCatDO> list = attAssetMartCatMapper.selectList(query);
        if (list == null || list.size() == 0) {
            if (parentId == 0) {
                //情况1
                categoryCode = YouBianCodeUtil.getNextYouBianCode(null);
            } else {
                //情况2
                AttAssetMartCatDO parent = attAssetMartCatMapper.selectById(parentId);
                categoryCode = YouBianCodeUtil.getSubYouBianCode(parent.getCode(), null);
            }
        } else {
            //情况3
            categoryCode = YouBianCodeUtil.getNextYouBianCode(list.get(0).getCode());
        }
        return categoryCode;
    }

    @Override
    public int updateAttAssetMartCat(AttAssetMartCatSaveReqVO updateReqVO) {
        // 相关校验
        AttAssetMartCatDO catDO = attAssetMartCatMapper.selectById(updateReqVO.getId());
        if (catDO == null) {
            return 0;
        }
        //判断是否选择了他自己
        if (catDO.getId().equals(updateReqVO.getParentId())){
            throw new ServiceException("切换上级不能选择自身作为上级类目");
        }
        if (Boolean.FALSE.equals(updateReqVO.getValidFlag())) {
            Long countData = daAssetMartService.getCountByCatCode(catDO.getCode());
            if (countData > 0) {
                throw new ServiceException("当前类目存在数据集市，不允许禁用");
            }
            attAssetMartCatMapper.updateValidFlag(catDO.getCode(), updateReqVO.getValidFlag());
        } else if (Boolean.TRUE.equals(updateReqVO.getValidFlag())) {
            AttAssetMartCatDO parent = attAssetMartCatMapper.selectById(catDO.getParentId());
            if (parent != null && Boolean.FALSE.equals(parent.getValidFlag())) {
                throw new ServiceException("须先启用父级");
            }
        }
        // 更新数据集市类目
        AttAssetMartCatDO updateObj = BeanUtils.toBean(updateReqVO, AttAssetMartCatDO.class);
        return attAssetMartCatMapper.updateById(updateObj);
    }
    @Override
    public int removeAttAssetMartCat(Collection<Long> idList) {

        // 批量删除数据集市类目
        return attAssetMartCatMapper.deleteBatchIds(idList);
    }

    @Override
    public AttAssetMartCatDO getAttAssetMartCatById(Long id) {
        return attAssetMartCatMapper.selectById(id);
    }

    @Override
    public List<AttAssetMartCatDO> getAttAssetMartCatList() {
        return attAssetMartCatMapper.selectList();
    }

    @Override
    public List<AttAssetMartCatDO> getAttAssetMartCatList(AttAssetMartCatPageReqVO attAssetMartCat) {
        LambdaQueryWrapperX<AttAssetMartCatDO> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX.likeIfPresent(AttAssetMartCatDO::getName, attAssetMartCat.getName())
                .likeRightIfPresent(AttAssetMartCatDO::getCode, attAssetMartCat.getCode())
                .eqIfPresent(AttAssetMartCatDO::getValidFlag, attAssetMartCat.getValidFlag())
                .orderByAsc(AttAssetMartCatDO::getSortOrder);
        return attAssetMartCatMapper.selectList(queryWrapperX);
    }

    @Override
    public Integer removeAttAssetMartCat(Long id) {
        int count = 0;
        AttAssetMartCatDO cat = attAssetMartCatMapper.selectById(id);
        //判断是否存在数据
        if (daAssetMartService.getCountByCatCode(cat.getCode()) > 0) {
            throw new ServiceException("当前类目存在数据集市，不允许删除");
        }
        if (cat != null) {
            count += attAssetMartCatMapper.delete(Wrappers.lambdaQuery(AttAssetMartCatDO.class)
                    .likeRight(AttAssetMartCatDO::getCode, cat.getCode()));
        }
        return count;
    }

    @Override
    public Map<Long, AttAssetMartCatDO> getAttAssetMartCatMap() {
        List<AttAssetMartCatDO> attAssetMartCatList = attAssetMartCatMapper.selectList();
        return attAssetMartCatList.stream()
                .collect(Collectors.toMap(
                        AttAssetMartCatDO::getId,
                        attAssetMartCatDO -> attAssetMartCatDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入数据集市类目数据
         *
         * @param importExcelList 数据集市类目数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importAttAssetMartCat(List<AttAssetMartCatRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (AttAssetMartCatRespVO respVO : importExcelList) {
                try {
                    AttAssetMartCatDO attAssetMartCatDO = BeanUtils.toBean(respVO, AttAssetMartCatDO.class);
                    Long attAssetMartCatId = respVO.getId();
                    if (isUpdateSupport) {
                        if (attAssetMartCatId != null) {
                            AttAssetMartCatDO existingAttAssetMartCat = attAssetMartCatMapper.selectById(attAssetMartCatId);
                            if (existingAttAssetMartCat != null) {
                                attAssetMartCatMapper.updateById(attAssetMartCatDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + attAssetMartCatId + " 的数据集市类目记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + attAssetMartCatId + " 的数据集市类目记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<AttAssetMartCatDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", attAssetMartCatId);
                        AttAssetMartCatDO existingAttAssetMartCat = attAssetMartCatMapper.selectOne(queryWrapper);
                        if (existingAttAssetMartCat == null) {
                            attAssetMartCatMapper.insert(attAssetMartCatDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + attAssetMartCatId + " 的数据集市类目记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + attAssetMartCatId + " 的数据集市类目记录已存在。");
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
